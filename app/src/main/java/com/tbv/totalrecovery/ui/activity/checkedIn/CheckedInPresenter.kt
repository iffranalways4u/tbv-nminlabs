package com.tbv.totalrecovery.ui.activity.checkedIn

import android.annotation.SuppressLint
import android.app.Activity
import android.net.Uri
import androidx.fragment.app.FragmentActivity
import com.google.android.gms.common.api.ResolvableApiException
import com.tbv.totalrecovery.domain.exception.biometrics.BiometricCancelledException
import com.tbv.totalrecovery.domain.exception.biometrics.BiometricsNotAvailableException
import com.tbv.totalrecovery.domain.model.*
import com.tbv.totalrecovery.domain.util.Configuration
import com.tbv.totalrecovery.domain.util.Configuration.GEOFENCE_MIN_DURATION_MILLIS
import com.tbv.totalrecovery.domain.util.DateUtils
import com.tbv.totalrecovery.infrastructure.manager.interfaces.*
import com.tbv.totalrecovery.infrastructure.repository.MeetingsRepository
import io.reactivex.Completable
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.disposables.Disposable
import io.reactivex.rxkotlin.addTo
import org.threeten.bp.Duration
import timber.log.Timber
import javax.inject.Inject

class CheckedInPresenter @Inject constructor(
        private val view: CheckedIn.View,
        private val permissionsManager: PermissionsManager,
        private val locationManager: LocationManager,
        private val meetingsRepository: MeetingsRepository,
        private val geofencesManager: GeofencesManager,
        private val biometricsManager: BiometricsManager,
        private val storageManager: StorageManager,
        private val notificationManager: NotificationManager,
        private val dateUtils: DateUtils,
        private val alarmManager: AlarmManager
) : CheckedIn.Presenter {

    companion object {
        const val GEOFENCE_LOCATION_PERMISSIONS_REQUEST_CODE = 1
        const val GEOFENCE_START_RESOLUTION_REQUEST_CODE = 2
        const val CHECK_OUT_LOCATION_PERMISSIONS_REQUEST_CODE = 3
        const val CHECK_OUT_START_RESOLUTION_REQUEST_CODE = 4
        const val CAMERA_ZOOM = 16f
    }

    private lateinit var attendance: Attendance
    private var disposables = CompositeDisposable()
    private var automaticCheckoutDisposable: Disposable? = null

    private var photoUrl: String? = null

    override fun init(activity: Activity, attendance: Attendance) {
        this.attendance = attendance

        // Check if an automatic checkout happened
        // In that case an error dialog will be shown in onResume()
        view.setUpActionBar(attendance.meeting.name)
        if (meetingsRepository.isCheckedIn()) {
            when (attendance.checkInMode) {
                CheckInMode.IN_PERSON -> addGeofences(activity, attendance)
                CheckInMode.VIRTUAL -> {
                    view.showVirtualMeeting()

                    val notes = attendance.meeting.notes
                    if (notes != null) {
                        view.goToMeetingNotes(attendance.meeting.virtualUrl, notes)
                    } else {
                        attendance.meeting.virtualUrl.let { virtualMeetingUrl ->
                            if (virtualMeetingUrl == null) {
                                view.showWrongMeetingUrlMessage()
                            } else {
                                view.goToVirtualMeeting(attendance.meeting.virtualUrl)
                            }
                        }

                    }
                }
            }

            alarmManager.scheduleMeetingEndedAlarm(attendance.meeting.endDate)
        }

        startTimer(attendance.meeting)
    }

    private fun startTimer(meeting: Meeting) {
        dateUtils.timer()
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe({
                    val timeDifference = dateUtils.timeDifference(meeting.endDate)
                    if (timeDifference.negated() > Configuration.CHECK_OUT_DISABLED_TIME_DIFFERENCE) {
                        // Current time > Meeting end time + CHECK_OUT_DISABLED_TIME_DIFFERENCE
                        view.disableCheckOutButton()
                        view.showMeetingIsOverStatus()
                        view.showTooLateCheckOutDialog(
                                attendance.meeting.name,
                                attendance.meeting.nextMeeting,
                                attendance.meeting.timezoneId
                        )
                        return@subscribe
                    }

                    if (timeDifference.isNegative) {
                        // Current time > Meeting end time
                        view.enableCheckOutButton()
                        view.showMeetingIsOverStatus()
                        return@subscribe
                    }

                    //  Current time < Meeting end time + CHECK_OUT_DISABLED_TIME_DIFFERENCE
                    view.enableCheckOutButton()
                    when (attendance.checkInMode) {
                        CheckInMode.IN_PERSON -> view.showMeetingInProgressStatus()
                        CheckInMode.VIRTUAL -> view.showMeetingInProgressStatusVirtual(meeting.virtualMeetingPassword)
                    }
                }, { exception ->
                    Timber.w(exception)
                })
                .addTo(disposables)
    }

    private fun addGeofences(activity: Activity, attendance: Attendance) {
        val innerGeofence = Geofence(
                "${attendance.meeting.id}${GeofencesManager.INNER_CHECKOUT_GEOFENCE_SUFIX}",
                attendance.meeting.name,
                attendance.meeting.nextMeeting,
                attendance.location.lat,
                attendance.location.lng,
                attendance.location.radius * Configuration.APPROACHING_OUT_OF_RANGE_CHECKOUT_RADIUS_PERCENTAGE,
                attendance.meeting.duration.plusMillis(GEOFENCE_MIN_DURATION_MILLIS).toMillis()
        )
        val outerGeofence = Geofence(
                "${attendance.meeting.id}${GeofencesManager.OUTER_CHECKOUT_GEOFENCE_SUFIX}",
                attendance.meeting.name,
                attendance.meeting.nextMeeting,
                attendance.location.lat,
                attendance.location.lng,
                attendance.location.radius,
                attendance.meeting.duration.plusMillis(GEOFENCE_MIN_DURATION_MILLIS).toMillis()
        )

        geofencesManager.addGeofences(
                listOf(innerGeofence, outerGeofence),
                GeofencesManager.TransitionType.EXIT
        )
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe({
                    view.loadMap()
                }, { exception ->
                    when (exception) {
                        is SecurityException -> permissionsManager.requestLocationPermission(
                                activity,
                                GEOFENCE_LOCATION_PERMISSIONS_REQUEST_CODE
                        )

                        is ResolvableApiException -> exception.startResolutionForResult(
                                activity,
                                GEOFENCE_START_RESOLUTION_REQUEST_CODE
                        )

                        else -> view.finishScreen()
                    }
                })
                .addTo(disposables)
    }

    override fun onMapLoaded() {
        view.initMapUi()
        view.changeCameraPosition(attendance.location.latLng, CAMERA_ZOOM)
        view.addMarker(attendance.location.latLng)
        view.showUserLocation()
    }

    override fun onCheckOutClicked(activity: FragmentActivity) {
        Timber.d("Starting check out with biometrics")
        subscribeCheckoutCompletable(
                activity,
                biometricsManager.authenticate(activity)
        )
    }

    override fun onPhotoAuthenticationDialogFinished(activity: Activity, imageUri: Uri) {
        Timber.d("Saving check out photo")
        subscribeCheckoutCompletable(
                activity,
                storageManager.saveCheckOutImage(attendance.meeting.id, imageUri)
                        .doOnSuccess { photoUrl = it }
                        .ignoreElement()
        )
    }

    @SuppressLint("BinaryOperationInTimber")
    private fun subscribeCheckoutCompletable(activity: Activity, completable: Completable) {
        completable
                .andThen(locationManager.getLastLocation())
                .map { location ->
                    locationManager.distanceBetween(
                            attendance.location.latLng,
                            location,
                            LocationManager.DistanceUnit.METERS
                    )
                }
                .observeOn(AndroidSchedulers.mainThread())
                .doOnSubscribe { view.showProgressBar() }
                .doFinally { view.hideProgressBar() }
                .subscribe({ distanceInMeters ->
                    val meetingId = attendance.meeting.id
                    val meetingName = attendance.meeting.name
                    val meetingDate = attendance.meeting.nextMeeting
                    val timeZoneId = attendance.meeting.timezoneId

                    val timeDifference = dateUtils.timeDifference(attendance.meeting.endDate)
                    if (timeDifference > Duration.ofSeconds(0)) {
                        Timber.w("Checkout early. Time difference minutes: ${timeDifference.toMinutes()}")
                        view.showTooEarlyCheckoutDialog(meetingName, meetingDate, timeZoneId)
                        return@subscribe
                    }

                    if (distanceInMeters > attendance.location.radius) {
                        view.showTooFarCheckoutDialog(meetingName, meetingDate, timeZoneId)
                        Timber.w(
                                "You can no longer checkout. " +
                                        "Distance: $distanceInMeters , Radius: ${attendance.location.radius}"
                        )
                        return@subscribe
                    }

                    view.showVerifiedCheckoutDialog(meetingId, meetingName, meetingDate, timeZoneId)
                }, { exception ->
                    when (exception) {
                        is BiometricsNotAvailableException -> {
                            Timber.w("Biometrics not available, starting photo authentication")
                            view.showPhotoAuthenticationDialog()
                        }

                        is BiometricCancelledException -> {
                            Timber.e(exception)
                            view.showBiometricAuthenticationCancelledError()
                        }

                        is SecurityException -> permissionsManager.requestLocationPermission(
                                activity,
                                CHECK_OUT_LOCATION_PERMISSIONS_REQUEST_CODE
                        )

                        is ResolvableApiException -> exception.startResolutionForResult(
                                activity,
                                CHECK_OUT_START_RESOLUTION_REQUEST_CODE
                        )

                        else -> {
                            Timber.w(exception)
                            view.showCheckoutErrorToast()
                        }
                    }
                })
                .addTo(disposables)
    }

    override fun onVerifiedCheckoutFinished(notes: String?, rating: Int?) {
        (
                if (photoUrl == null)
                    meetingsRepository.checkOut(
                            attendance.id,
                            notes,
                            rating,
                            BiometricVerificationType.FINGERPRINT
                    ) else
                    meetingsRepository.checkOut(
                            attendance.id,
                            notes,
                            rating,
                            photoUrl!!
                    )
                )
                .doOnComplete { alarmManager.cancelScheduledAlarm() }
                .observeOn(AndroidSchedulers.mainThread())
                .doOnSubscribe { view.showProgressBar() }
                .doFinally { view.hideProgressBar() }
                .subscribe({
                    view.finishScreen()
                }, { _ ->
                    view.showCheckoutErrorToast()
                })
                .addTo(disposables)
    }

    override fun onRequestPermissionsResult(activity: FragmentActivity, requestCode: Int, grantResults: IntArray) {
        when (requestCode) {
            GEOFENCE_LOCATION_PERMISSIONS_REQUEST_CODE -> {
                if (permissionsManager.isPermissionGranted(grantResults)) {
                    addGeofences(activity, attendance)
                } else {
                    view.finishScreen()
                }
            }

            CHECK_OUT_LOCATION_PERMISSIONS_REQUEST_CODE -> {
                if (permissionsManager.isPermissionGranted(grantResults)) {
                    onCheckOutClicked(activity)
                }
            }
        }
    }

    override fun onActivityResult(activity: FragmentActivity, requestCode: Int, resultCode: Int) {
        when (requestCode) {
            GEOFENCE_START_RESOLUTION_REQUEST_CODE -> {
                if (resultCode == Activity.RESULT_OK) {
                    addGeofences(activity, attendance)
                } else {
                    view.finishScreen()
                }
            }

            CHECK_OUT_START_RESOLUTION_REQUEST_CODE -> {
                if (resultCode == Activity.RESULT_OK) {
                    onCheckOutClicked(activity)
                }
            }
        }
    }

    override fun onResume() {
        notificationManager.cancelMeetingEndedNotification()
        notificationManager.cancelApproachingOutOfRangeCheckOutNotification()

        // Check if automatic checkout happened
        if (!meetingsRepository.isCheckedIn()) {
            handleAutomaticCheckout()
            return
        }

        observeAutomaticCheckoutEvent()
    }

    override fun onPause() {
        automaticCheckoutDisposable?.dispose()
    }

    private fun observeAutomaticCheckoutEvent() {
        // Dispose existing subscription if any (to prevent duplicates on multiple resume calls)
        automaticCheckoutDisposable?.dispose()

        // Subscribe to automatic checkout events
        automaticCheckoutDisposable = meetingsRepository
            .automaticCheckoutEventStream()
            .observeOn(AndroidSchedulers.mainThread())
            .subscribe({
                handleAutomaticCheckout()
            }, { exception ->
                Timber.w(exception)
            })
    }

    private fun handleAutomaticCheckout() {
            Timber.w("User is not checked in for attendance ${attendance.id}")
            notificationManager.cancelAutomaticCheckOutNotification()
            view.showTooFarCheckoutDialog(
                    attendance.meeting.name,
                    attendance.meeting.nextMeeting,
                    attendance.meeting.timezoneId
            )
    }

    override fun onTooFarCheckoutDialogFinished(notes: String?) {
        // Automatic checkout already happened, do not call check out again
        meetingsRepository.addMeetingNotes(attendance.id, notes)
                .doOnComplete { alarmManager.cancelScheduledAlarm() }
                .observeOn(AndroidSchedulers.mainThread())
                .doOnSubscribe { view.showProgressBar() }
                .doFinally { view.hideProgressBar() }
                .subscribe({
                    view.finishScreen()
                }, { exception ->
                    Timber.w(exception)
                    view.showCheckoutErrorToast()
                })
                .addTo(disposables)
    }

    override fun onTooEarlyCheckoutDialogFinished(notes: String?) {
        unverifiedCheckout(notes)
    }

    override fun onTooLateCheckoutDialogFinished(notes: String?) {
        unverifiedCheckout(notes)
    }

    private fun unverifiedCheckout(notes: String?) {
        meetingsRepository.checkOut(attendance.id)
                .andThen(meetingsRepository.addMeetingNotes(attendance.id, notes))
                .andThen(geofencesManager.removeGeofence(attendance.meeting.id))
                .doOnComplete { alarmManager.cancelScheduledAlarm() }
                .observeOn(AndroidSchedulers.mainThread())
                .doOnSubscribe { view.showProgressBar() }
                .doFinally { view.hideProgressBar() }
                .subscribe({
                    view.finishScreen()
                }, { exception ->
                    Timber.w(exception)
                    view.showCheckoutErrorToast()
                })
                .addTo(disposables)
    }

    override fun onPhotoAuthenticationDialogClosed() {
        // Do nothing, the user can tap on check out again
        Timber.d("Photo authentication dialog closed")
    }

    override fun onDestroy() {
        automaticCheckoutDisposable?.dispose()
        disposables.clear()
    }

    override fun onGoToVirtualMeeting() {
        val notes = attendance.meeting.notes
        val virtualMeeting = attendance.meeting.virtualUrl
        if (notes != null) {
            view.goToMeetingNotes(virtualMeeting, notes)
        } else {
            if (virtualMeeting == null) {
                view.showWrongMeetingUrlMessage()
            } else {
                view.goToVirtualMeeting(virtualMeeting)
            }
        }
    }
}
