package com.tbv.totalrecovery.ui.activity.meetingDetails

import android.app.Activity
import android.app.Activity.RESULT_OK
import android.content.Context
import com.google.android.gms.common.api.ResolvableApiException
import com.tbv.totalrecovery.application.AppConstants
import com.tbv.totalrecovery.domain.model.AlreadyCheckedIn
import com.tbv.totalrecovery.domain.model.Attendance
import com.tbv.totalrecovery.domain.model.CheckInMode
import com.tbv.totalrecovery.domain.model.CheckInStatus
import com.tbv.totalrecovery.domain.model.Meeting
import com.tbv.totalrecovery.domain.model.Ok
import com.tbv.totalrecovery.domain.model.TooEarly
import com.tbv.totalrecovery.domain.model.TooFarAway
import com.tbv.totalrecovery.domain.model.TooLate
import com.tbv.totalrecovery.domain.model.Unknown
import com.tbv.totalrecovery.domain.util.Configuration
import com.tbv.totalrecovery.domain.util.DateUtils
import com.tbv.totalrecovery.infrastructure.manager.interfaces.CalendarManager
import com.tbv.totalrecovery.infrastructure.manager.interfaces.LocalCheckInManager
import com.tbv.totalrecovery.infrastructure.manager.interfaces.LocationManager
import com.tbv.totalrecovery.infrastructure.manager.interfaces.PermissionsManager
import com.tbv.totalrecovery.infrastructure.repository.MeetingsRepository
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.disposables.SerialDisposable
import io.reactivex.rxkotlin.addTo
import org.threeten.bp.LocalDateTime
import timber.log.Timber
import javax.inject.Inject

class MeetingDetailsPresenter @Inject constructor(
    private val view: MeetingDetails.View,
    private val dateUtils: DateUtils,
    private val locationManager: LocationManager,
    private val permissionsManager: PermissionsManager,
    private val meetingsRepository: MeetingsRepository,
    private val localCheckInManager: LocalCheckInManager,
    private val calendarManager: CalendarManager
) : MeetingDetails.Presenter {

    companion object {
        const val START_RESOLUTION_REQUEST_CODE = 1
        const val LOCATION_PERMISSIONS_REQUEST_CODE = 2
        const val CAMERA_ZOOM = 16f
    }

    private lateinit var meeting: Meeting
    private var isPastMeeting: Boolean = false
    private var checkInStatus: CheckInStatus = Unknown

    private var compositeDisposable = CompositeDisposable()
    private val serialDisposable = SerialDisposable()

    override fun init(attendance: Attendance) {
        isPastMeeting = true

        view.hideButtons()
        view.showAttendanceInformation(attendance.validation, attendance.notes, attendance.rating)

        init(attendance.meeting, attendance.checkInDate)
    }

    override fun init(meeting: Meeting) {
        init(meeting, meeting.nextMeeting)
    }

    private fun init(meeting: Meeting, date: LocalDateTime) {
        this.meeting = meeting

        if (!isPastMeeting) showFavoriteState(meeting)

        view.showMeetingInformation(
            meeting.name,
            dateUtils.getTimeString(date),
            dateUtils.getDateTimeString(date, meeting.timezoneId),
            meeting.address.street,
            meeting.address.city,
            meeting.address.state,
            null,
            meeting.program,
            meeting.allowsVirtual
        )

        view.loadMap()
    }

    private fun showFavoriteState(meeting: Meeting) {
        meetingsRepository.isFavorite(meeting.id)
            .observeOn(AndroidSchedulers.mainThread())
            .doOnSubscribe { view.showProgressBar() }
            .doFinally { view.hideProgressBar() }
            .subscribe({
                if (it) view.showMeetingAddedToFavorites() else view.showMeetingRemovedFromFavorites()
            }, { exception ->
                Timber.w(exception)
            })
            .addTo(compositeDisposable)
    }

    override fun onResume(activity: Activity) {
        if (isPastMeeting) {
            // Don't show distance for past meetings
            return
        }

        if (meetingsRepository.isCheckedIn(meeting.id)) {
            // The user can check-in from a notification, so we should always verify onResume()
            view.startCheckedInScreen(meetingsRepository.getCheckedIn()!!)
            view.finishScreen()
            return
        }

        startLocationUpdates(activity)
    }

    private fun startLocationUpdates(activity: Activity) {
        locationManager.startLocationUpdates()
            .map { location ->
                locationManager.distanceBetween(
                    meeting.location.latLng,
                    location,
                    LocationManager.DistanceUnit.METERS
                )
            }
            .observeOn(AndroidSchedulers.mainThread())
            .subscribe({ distanceInMeters ->
                updateHints(distanceInMeters)

                view.showUserLocation()
                view.updateDistance(locationManager.formatDistance(distanceInMeters))
            }, { exception ->
                when (exception) {
                    is SecurityException ->
                        permissionsManager.requestLocationPermission(activity, LOCATION_PERMISSIONS_REQUEST_CODE)
                    is ResolvableApiException ->
                        exception.startResolutionForResult(activity, START_RESOLUTION_REQUEST_CODE)
                    else ->
                        Timber.w(exception)
                }
            })
            .apply { serialDisposable.set(this) }
    }

    private fun updateHints(distanceInMeters: Double) {
        if (meetingsRepository.isCheckedIn()) {
            checkInStatus = AlreadyCheckedIn
            view.showAlreadyCheckedInHint()
            return
        }

        val timeDifference = dateUtils.timeDifference(meeting.nextMeeting)
        if (timeDifference > Configuration.CHECK_IN_TIME_DIFFERENCE && !meeting.isDemoMeeting) {
            // Current timeRemaining < Meeting start timeRemaining - CHECK_IN_TIME_DIFFERENCE
            val timeRemaining = dateUtils.getTimeString(timeDifference)
            checkInStatus = TooEarly(timeRemaining)
            view.showTooEarlyHint(timeRemaining)
            return
        }

        if (timeDifference.negated() > Configuration.CHECK_IN_TIME_DIFFERENCE && !meeting.isDemoMeeting) {
            // Current timeRemaining > Meeting start timeRemaining + CHECK_IN_TIME_DIFFERENCE
            checkInStatus = TooLate
            view.showTooLateHint()
            return
        }

        if (distanceInMeters > meeting.location.radius) {
            checkInStatus = TooFarAway
            view.showTooFarAwayHint()
            return
        }

        // Meeting start timeRemaining - CHECK_IN_TIME_DIFFERENCE < Current timeRemaining < Meeting start timeRemaining + CHECK_IN_TIME_DIFFERENCE
        checkInStatus = Ok
        view.showCheckInHint(meeting.name)
    }

    override fun onRequestPermissionsResult(activity: Activity, requestCode: Int, grantResults: IntArray) {
        if (requestCode == LOCATION_PERMISSIONS_REQUEST_CODE) {
            if (permissionsManager.isPermissionGranted(grantResults)) {
                startLocationUpdates(activity)
            } else {
                view.finishScreen()
            }
        }
    }

    override fun onActivityResult(activity: Activity, requestCode: Int, resultCode: Int) {
        if (requestCode == START_RESOLUTION_REQUEST_CODE) {
            if (resultCode == RESULT_OK) {
                startLocationUpdates(activity)
            } else {
                view.finishScreen()
            }
        }
    }

    override fun onMapLoaded() {
        view.initMapUi()
        view.changeCameraPosition(meeting.location.latLng, CAMERA_ZOOM)
        view.addMarker(meeting.location.latLng)
    }

    override fun onMapClicked() {
        if (!isPastMeeting) {
            onGetDirectionsClicked()
        }
    }

    override fun onGetDirectionsClicked() {
        view.startNavigationScreen(meeting.location.latLng)
    }

    override fun onCheckInClicked() {
        when (checkInStatus) {
            AlreadyCheckedIn -> {
                view.showAlreadyCheckedInDialog()
                localCheckInManager.checkOut()
                    .subscribe({
                        // No-op
                    }, { exception ->
                        Timber.w(exception)
                    })
                    .addTo(compositeDisposable)
            }
            TooFarAway ->
                if (meeting.allowsVirtual) {
                    view.showVirtualMeetingDialog(meeting.virtualMeetingPassword)
                } else {
                    view.showTooFarAwayDialog()
                }
            is TooEarly -> view.showTooEarlyDialog((checkInStatus as TooEarly).timeRemaining)
            Unknown -> Timber.w("Check in clicked but state is not known yet")
            else -> {
                // Allow to check in if meeting has started
                view.startCheckInScreen(meeting.id, null, CheckInMode.IN_PERSON)
                view.finishScreen()
            }
        }
    }

    override fun onCheckInWithOverriddenLocation() {
        locationManager.getLastLocation()
            .observeOn(AndroidSchedulers.mainThread())
            .subscribe({ location ->
                view.startCheckInScreen(meeting.id, location, CheckInMode.VIRTUAL)
                view.finishScreen()
            }, { exception ->
                Timber.e(exception)
            })
            .apply { serialDisposable.set(this) }
    }

    override fun onCheckInVirtual() {
        view.startCheckInScreen(meeting.id, null, CheckInMode.VIRTUAL)
        view.finishScreen()
    }

    override fun onAddToCalendarClicked(context: Context) {
        calendarManager.addToCalendar(context, meeting)
    }

    override fun onAddToFavoritesClicked() {
        meetingsRepository.addMeeting(meeting.id)
            .observeOn(AndroidSchedulers.mainThread())
            .doOnSubscribe { view.showProgressBar() }
            .doFinally { view.hideProgressBar() }
            .subscribe({
                view.showMeetingAddedToFavorites()
            }, { exception ->
                Timber.w(exception)
                view.showAddToFavoritesError()
            })
            .addTo(compositeDisposable)
    }

    override fun onRemoveFromFavoritesClicked() {
        meetingsRepository.removeMeeting(meeting.id)
            .observeOn(AndroidSchedulers.mainThread())
            .doOnSubscribe { view.showProgressBar() }
            .doFinally { view.hideProgressBar() }
            .subscribe({
                view.showMeetingRemovedFromFavorites()
            }, { exception ->
                Timber.w(exception)
                view.showRemoveFromFavoritesError()
            })
            .addTo(compositeDisposable)
    }

    override fun onReportProblemClicked() {
        view.sendEmail(
            AppConstants.EMAIL_SUPPORT,
            "[Meeting Problem] ID ${meeting.id} - ${meeting.name}",
            "Please describe the problem you encountered below:\n\n"
        )
    }

    override fun onDestroy() {
        compositeDisposable.clear()
        serialDisposable.dispose()
    }
}
