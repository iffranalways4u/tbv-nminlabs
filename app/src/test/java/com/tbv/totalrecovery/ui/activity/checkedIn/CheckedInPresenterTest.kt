package com.tbv.totalrecovery.ui.activity.checkedIn

import android.app.Activity.RESULT_CANCELED
import android.app.Activity.RESULT_OK
import android.content.pm.PackageManager
import android.net.Uri
import com.google.android.gms.common.api.ResolvableApiException
import com.google.android.gms.maps.model.LatLng
import com.tbv.totalrecovery.RxTrampolineSchedulerRule
import com.tbv.totalrecovery.domain.exception.biometrics.BiometricCancelledException
import com.tbv.totalrecovery.domain.exception.biometrics.BiometricsNotAvailableException
import com.tbv.totalrecovery.domain.model.Address
import com.tbv.totalrecovery.domain.model.Attendance
import com.tbv.totalrecovery.domain.model.BiometricVerificationType
import com.tbv.totalrecovery.domain.model.Geofence
import com.tbv.totalrecovery.domain.model.Location
import com.tbv.totalrecovery.domain.model.Meeting
import com.tbv.totalrecovery.domain.model.Program
import com.tbv.totalrecovery.domain.model.Validation
import com.tbv.totalrecovery.domain.model.ValidationInvalidReason
import com.tbv.totalrecovery.domain.model.ValidationStatus
import com.tbv.totalrecovery.domain.util.DateUtils
import com.tbv.totalrecovery.infrastructure.manager.interfaces.AlarmManager
import com.tbv.totalrecovery.infrastructure.manager.interfaces.BiometricsManager
import com.tbv.totalrecovery.infrastructure.manager.interfaces.GeofencesManager
import com.tbv.totalrecovery.infrastructure.manager.interfaces.LocationManager
import com.tbv.totalrecovery.infrastructure.manager.interfaces.NotificationManager
import com.tbv.totalrecovery.infrastructure.manager.interfaces.PermissionsManager
import com.tbv.totalrecovery.infrastructure.manager.interfaces.StorageManager
import com.tbv.totalrecovery.infrastructure.repository.MeetingsRepository
import com.tbv.totalrecovery.ui.activity.checkedIn.CheckedInPresenter.Companion.CHECK_OUT_LOCATION_PERMISSIONS_REQUEST_CODE
import com.tbv.totalrecovery.ui.activity.checkedIn.CheckedInPresenter.Companion.CHECK_OUT_START_RESOLUTION_REQUEST_CODE
import io.reactivex.Completable
import io.reactivex.Observable
import io.reactivex.Single
import io.reactivex.subjects.PublishSubject
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.BDDMockito.given
import org.mockito.BDDMockito.never
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.Mockito.mock
import org.mockito.Mockito.verify
import org.mockito.junit.MockitoJUnit
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.threeten.bp.Duration
import org.threeten.bp.LocalDateTime

@RunWith(RobolectricTestRunner::class)
class CheckedInPresenterTest {

    @get:Rule
    val testSchedulerRule = RxTrampolineSchedulerRule()
    @get:Rule
    val rule = MockitoJUnit.rule()

    @Mock
    lateinit var view: CheckedIn.View
    @Mock
    lateinit var permissionsManager: PermissionsManager
    @Mock
    lateinit var locationManager: LocationManager
    @Mock
    lateinit var meetingsRepository: MeetingsRepository
    @Mock
    lateinit var geofencesManager: GeofencesManager
    @Mock
    lateinit var biometricsManager: BiometricsManager
    @Mock
    lateinit var storageManager: StorageManager
    @Mock
    lateinit var notificationManager: NotificationManager
    @Mock
    lateinit var dateUtils: DateUtils
    @Mock
    lateinit var alarmManager: AlarmManager
    @InjectMocks
    lateinit var presenter: CheckedInPresenter

    private val activity = Robolectric.buildActivity(CheckedInActivity::class.java).get()
    private val date = LocalDateTime.of(2018, 7, 25, 23, 15)
    private val checkInDate = LocalDateTime.of(2018, 7, 25, 23, 0)
    private val address = Address("street", "city", "state", "postalCode")
    private val meeting = Meeting(
        "id",
        "name",
        address,
        date,
        "America/New_York",
        Duration.ofHours(1),
        Location(1.0, 2.0, 10.0),
        Program.NA,
        false,
        null,
        null,
        false
    )
    private val validation = Validation(ValidationStatus.UNVERIFIED, listOf(ValidationInvalidReason.LEFT_EARLY))
    private val attendance = Attendance("attendanceId", checkInDate, meeting, "notes", 5, validation)
    private val lastLocation = LatLng(10.0, 20.0)

    private val outerGeofence = Geofence(
        "${meeting.id}${GeofencesManager.OUTER_CHECKOUT_GEOFENCE_SUFIX}",
        meeting.name, date, 1.0, 2.0, 10.0, Duration.ofHours(3).toMillis()
    )
    private val innerGeofence = Geofence(
        "${meeting.id}${GeofencesManager.INNER_CHECKOUT_GEOFENCE_SUFIX}",
        meeting.name, date, 1.0, 2.0, 7.5, Duration.ofHours(3).toMillis()
    )
    private val geofences = listOf(innerGeofence, outerGeofence)

    @Before
    fun setUp() {
        given(dateUtils.timer()).willReturn(Observable.just(1))
    }

    @Test
    fun itShouldAddGeofenceAndScheduleAlarm() {
        given(meetingsRepository.isCheckedIn()).willReturn(true)
        given(geofencesManager.addGeofences(geofences, GeofencesManager.TransitionType.EXIT))
            .willReturn(Completable.complete())

        presenter.init(activity, attendance)

        verify(view).setUpActionBar("name")
        verify(geofencesManager).addGeofences(geofences, GeofencesManager.TransitionType.EXIT)
        verify(alarmManager).scheduleMeetingEndedAlarm(meeting.endDate)
        verify(view).loadMap()
    }

    @Test
    fun itShouldNotAddGeofenceIfUserIsNotCheckedIn() {
        given(meetingsRepository.isCheckedIn()).willReturn(false)

        presenter.init(activity, attendance)

        verify(view).setUpActionBar("name")
        verify(geofencesManager, never()).addGeofences(geofences, GeofencesManager.TransitionType.EXIT)
        verify(alarmManager, never()).scheduleMeetingEndedAlarm(meeting.endDate)
        verify(view, never()).loadMap()
    }

    @Test
    fun itShouldInitMapUi() {
        presenter.init(activity, attendance)
        presenter.onMapLoaded()

        verify(view).initMapUi()
        verify(view).changeCameraPosition(LatLng(1.0, 2.0), CheckedInPresenter.CAMERA_ZOOM)
        verify(view).addMarker(LatLng(1.0, 2.0))
        verify(view).showUserLocation()
    }

    @Test
    fun itShouldShowVerifiedCheckoutDialog() {
        given(biometricsManager.authenticate(activity)).willReturn(Completable.complete())
        given(locationManager.getLastLocation()).willReturn(Single.just(lastLocation))
        // Distance < Radius
        given(
            locationManager.distanceBetween(
                LatLng(1.0, 2.0), lastLocation, LocationManager.DistanceUnit.METERS
            )
        ).willReturn(9.0)
        given(dateUtils.timeDifference(meeting.endDate)).willReturn(Duration.ofMinutes(-10)) // Meeting has ended

        presenter.init(activity, attendance)
        presenter.onCheckOutClicked(activity)

        verify(view).showVerifiedCheckoutDialog(meeting.id, meeting.name, meeting.nextMeeting, meeting.timezoneId)
    }

    @Test
    fun itShouldShowPhotoAuthenticationDialog() {
        given(biometricsManager.authenticate(activity)).willReturn(Completable.error(BiometricsNotAvailableException()))
        given(locationManager.getLastLocation()).willReturn(Single.just(lastLocation))
        given(
            locationManager.distanceBetween(
                LatLng(1.0, 2.0), lastLocation, LocationManager.DistanceUnit.METERS
            )
        ).willReturn(9.0)
        given(dateUtils.timeDifference(meeting.endDate)).willReturn(Duration.ofMinutes(-10))

        presenter.init(activity, attendance)
        presenter.onCheckOutClicked(activity)

        verify(view).showPhotoAuthenticationDialog()
    }

    @Test
    fun itShouldShowBiometricCancelledError() {
        given(biometricsManager.authenticate(activity)).willReturn(Completable.error(BiometricCancelledException()))
        given(locationManager.getLastLocation()).willReturn(Single.just(lastLocation))
        given(
            locationManager.distanceBetween(
                LatLng(1.0, 2.0), lastLocation, LocationManager.DistanceUnit.METERS
            )
        ).willReturn(9.0)
        given(dateUtils.timeDifference(meeting.endDate)).willReturn(Duration.ofMinutes(-10))

        presenter.init(activity, attendance)
        presenter.onCheckOutClicked(activity)

        verify(view).showBiometricAuthenticationCancelledError()
    }

    @Test
    fun itShouldShowTooEarlyCheckoutDialog() {
        given(biometricsManager.authenticate(activity)).willReturn(Completable.complete())
        given(locationManager.getLastLocation()).willReturn(Single.just(lastLocation))
        // Distance < Radius
        given(
            locationManager.distanceBetween(
                LatLng(1.0, 2.0), lastLocation, LocationManager.DistanceUnit.METERS
            )
        ).willReturn(9.0)
        given(dateUtils.timeDifference(meeting.endDate)).willReturn(Duration.ofMinutes(10)) // Meeting has not ended

        presenter.init(activity, attendance)
        presenter.onCheckOutClicked(activity)

        verify(view).showTooEarlyCheckoutDialog(meeting.name, meeting.nextMeeting, meeting.timezoneId)
    }

    @Test
    fun itShouldShowTooFarCheckOutDialog() {
        given(biometricsManager.authenticate(activity)).willReturn(Completable.complete())
        given(locationManager.getLastLocation()).willReturn(Single.just(lastLocation))
        // Distance > Radius
        given(
            locationManager.distanceBetween(
                LatLng(1.0, 2.0), lastLocation, LocationManager.DistanceUnit.METERS
            )
        ).willReturn(11.0)
        given(dateUtils.timeDifference(meeting.endDate)).willReturn(Duration.ofMinutes(-10)) // Meeting has ended

        presenter.init(activity, attendance)
        presenter.onCheckOutClicked(activity)

        verify(view).showTooFarCheckoutDialog(meeting.name, meeting.nextMeeting, meeting.timezoneId)
    }

    @Test
    fun itShouldCheckoutWithBiometrics() {
        given(meetingsRepository.checkOut("attendanceId", "notes", 2, BiometricVerificationType.FINGERPRINT))
            .willReturn(Completable.complete())

        presenter.init(activity, attendance)
        presenter.onVerifiedCheckoutFinished("notes", 2)

        verify(alarmManager).cancelScheduledAlarm()
        verify(view).finishScreen()
    }

    @Test
    fun itShouldCheckoutWithPhoto() {
        val uri = mock(Uri::class.java)
        given(locationManager.getLastLocation()).willReturn(Single.just(lastLocation))
        // Distance < Radius
        given(
            locationManager.distanceBetween(
                LatLng(1.0, 2.0), lastLocation, LocationManager.DistanceUnit.METERS
            )
        ).willReturn(9.0)
        given(storageManager.saveCheckOutImage("id", uri)).willReturn(Single.just("path"))
        given(meetingsRepository.checkOut("attendanceId", "notes", 2, "path"))
            .willReturn(Completable.complete())
        given(dateUtils.timeDifference(meeting.endDate)).willReturn(Duration.ofMinutes(-10)) // Meeting has ended

        presenter.init(activity, attendance)
        presenter.onPhotoAuthenticationDialogFinished(activity, uri)
        presenter.onVerifiedCheckoutFinished("notes", 2)

        verify(alarmManager).cancelScheduledAlarm()
        verify(view).finishScreen()
    }

    @Test
    fun itShouldFinishScreenAfterTooLateCheckoutDialog() {
        given(meetingsRepository.checkOut("attendanceId")).willReturn(Completable.complete())
        given(meetingsRepository.addMeetingNotes("attendanceId", "notes")).willReturn(Completable.complete())
        given(geofencesManager.removeGeofence("id")).willReturn(Completable.complete())

        presenter.init(activity, attendance)
        presenter.onTooLateCheckoutDialogFinished("notes")

        verify(alarmManager).cancelScheduledAlarm()
        verify(view).finishScreen()
    }

    @Test
    fun itShouldFinishScreenAfterTooEarlyCheckoutDialog() {
        given(meetingsRepository.checkOut("attendanceId")).willReturn(Completable.complete())
        given(meetingsRepository.addMeetingNotes("attendanceId", "notes")).willReturn(Completable.complete())
        given(geofencesManager.removeGeofence("id")).willReturn(Completable.complete())

        presenter.init(activity, attendance)
        presenter.onTooEarlyCheckoutDialogFinished("notes")

        verify(alarmManager).cancelScheduledAlarm()
        verify(view).finishScreen()
    }

    @Test
    fun itShouldTooFarCheckoutDialogIfAutomaticCheckoutHappened() {
        given(meetingsRepository.isCheckedIn()).willReturn(false)

        presenter.init(activity, attendance)
        presenter.onResume()

        verify(view).showTooFarCheckoutDialog(
            attendance.meeting.name, attendance.meeting.nextMeeting,
            attendance.meeting.timezoneId
        )
        verify(notificationManager).cancelAutomaticCheckOutNotification()
        verify(notificationManager).cancelApproachingOutOfRangeCheckOutNotification()
        verify(notificationManager).cancelMeetingEndedNotification()
    }

    @Test
    fun itShouldNotShowTooFarCheckoutDialogIfAutomaticCheckoutDoesNotHappened() {
        given(meetingsRepository.isCheckedIn()).willReturn(true)
        given(meetingsRepository.automaticCheckoutEventStream()).willReturn(Observable.empty())
        given(geofencesManager.addGeofences(geofences, GeofencesManager.TransitionType.EXIT))
            .willReturn(Completable.complete())

        presenter.init(activity, attendance)
        presenter.onResume()

        verify(view, never()).showTooFarCheckoutDialog(
            attendance.meeting.name, attendance.meeting.nextMeeting,
            attendance.meeting.timezoneId
        )
        verify(notificationManager, never()).cancelAutomaticCheckOutNotification()
        verify(notificationManager).cancelApproachingOutOfRangeCheckOutNotification()
        verify(notificationManager).cancelMeetingEndedNotification()
    }

    @Test
    fun itShouldShowTooFarCheckoutDialogWhenAutomaticCheckoutEventIsReceived() {
        val automaticCheckoutSubject = PublishSubject.create<Unit>()
        given(meetingsRepository.isCheckedIn()).willReturn(true)
        given(meetingsRepository.automaticCheckoutEventStream()).willReturn(automaticCheckoutSubject)
        given(geofencesManager.addGeofences(geofences, GeofencesManager.TransitionType.EXIT))
            .willReturn(Completable.complete())

        presenter.init(activity, attendance)
        presenter.onResume()

        // Simulate automatic checkout event
        automaticCheckoutSubject.onNext(Unit)

        verify(view).showTooFarCheckoutDialog(
            attendance.meeting.name, attendance.meeting.nextMeeting,
            attendance.meeting.timezoneId
        )
    }

    @Test
    fun itShouldDisposeSubscriptionWhenOnPauseIsCalled() {
        val automaticCheckoutSubject = PublishSubject.create<Unit>()
        given(meetingsRepository.isCheckedIn()).willReturn(true)
        given(meetingsRepository.automaticCheckoutEventStream()).willReturn(automaticCheckoutSubject)
        given(geofencesManager.addGeofences(geofences, GeofencesManager.TransitionType.EXIT))
            .willReturn(Completable.complete())

        presenter.init(activity, attendance)
        presenter.onResume()
        presenter.onPause()

        // Verify subscription is disposed by checking that events after pause don't trigger actions
        automaticCheckoutSubject.onNext(Unit)

        // Should not show dialog because subscription was disposed
        verify(view, never()).showTooFarCheckoutDialog(
            attendance.meeting.name, attendance.meeting.nextMeeting,
            attendance.meeting.timezoneId
        )
    }

    @Test
    fun itShouldFinishScreenAfterTooFarCheckoutDialog() {
        given(meetingsRepository.addMeetingNotes(attendance.id, "notes")).willReturn(Completable.complete())

        presenter.init(activity, attendance)
        presenter.onTooFarCheckoutDialogFinished("notes")

        verify(alarmManager).cancelScheduledAlarm()
        verify(view).finishScreen()
    }

    @Test
    fun itShouldRequestLocationPermissionWhenCheckoutIsClicked() {
        given(biometricsManager.authenticate(activity)).willReturn(Completable.complete())
        given(locationManager.getLastLocation()).willReturn(Single.error(SecurityException()))

        presenter.init(activity, attendance)
        presenter.onCheckOutClicked(activity)

        verify(permissionsManager).requestLocationPermission(activity, CHECK_OUT_LOCATION_PERMISSIONS_REQUEST_CODE)
    }

    @Test
    fun itShouldShowVerifiedCheckoutDialogIfLocationPermissionIsGranted() {
        given(biometricsManager.authenticate(activity)).willReturn(Completable.complete())
        given(permissionsManager.isPermissionGranted(intArrayOf(PackageManager.PERMISSION_GRANTED))).willReturn(true)
        given(locationManager.getLastLocation()).willReturn(Single.just(lastLocation))
        // Distance < Radius
        given(
            locationManager.distanceBetween(
                LatLng(1.0, 2.0), lastLocation, LocationManager.DistanceUnit.METERS
            )
        ).willReturn(9.0)
        given(dateUtils.timeDifference(meeting.endDate)).willReturn(Duration.ofMinutes(-10)) // Meeting has ended

        presenter.init(activity, attendance)
        presenter.onRequestPermissionsResult(
            activity, CHECK_OUT_LOCATION_PERMISSIONS_REQUEST_CODE,
            intArrayOf(PackageManager.PERMISSION_GRANTED)
        )

        verify(view).showVerifiedCheckoutDialog(meeting.id, meeting.name, meeting.nextMeeting, meeting.timezoneId)
    }

    @Test
    fun itShouldShowSettingsDialogWhenCheckoutIsClicked() {
        val exception = mock(ResolvableApiException::class.java)
        given(biometricsManager.authenticate(activity)).willReturn(Completable.complete())
        given(locationManager.getLastLocation()).willReturn(Single.error(exception))

        presenter.init(activity, attendance)
        presenter.onCheckOutClicked(activity)

        verify(exception).startResolutionForResult(activity, CHECK_OUT_START_RESOLUTION_REQUEST_CODE)
    }

    @Test
    fun itShouldShowVerifiedCheckoutDialogIfLocationSettingIsGranted() {
        given(biometricsManager.authenticate(activity)).willReturn(Completable.complete())
        given(locationManager.getLastLocation()).willReturn(Single.just(lastLocation))
        // Distance < Radius
        given(
            locationManager.distanceBetween(
                LatLng(1.0, 2.0), lastLocation, LocationManager.DistanceUnit.METERS
            )
        ).willReturn(9.0)
        given(dateUtils.timeDifference(meeting.endDate)).willReturn(Duration.ofMinutes(-10)) // Meeting has ended

        presenter.init(activity, attendance)
        presenter.onActivityResult(activity, CHECK_OUT_START_RESOLUTION_REQUEST_CODE, RESULT_OK)

        verify(view).showVerifiedCheckoutDialog(meeting.id, meeting.name, meeting.nextMeeting, meeting.timezoneId)
    }

    @Test
    fun itShouldRequestLocationPermissionWhenGeofenceIsAdded() {
        given(meetingsRepository.isCheckedIn()).willReturn(true)
        given(geofencesManager.addGeofences(geofences, GeofencesManager.TransitionType.EXIT))
            .willReturn(Completable.error(SecurityException()))

        presenter.init(activity, attendance)

        verify(permissionsManager).requestLocationPermission(
            activity,
            CheckedInPresenter.GEOFENCE_LOCATION_PERMISSIONS_REQUEST_CODE
        )
    }

    @Test
    fun itShouldShowSettingsDialogWhenGeofenceIsAdded() {
        given(meetingsRepository.isCheckedIn()).willReturn(true)
        val exception = mock(ResolvableApiException::class.java)
        given(geofencesManager.addGeofences(geofences, GeofencesManager.TransitionType.EXIT))
            .willReturn(Completable.error(exception))

        presenter.init(activity, attendance)

        verify(exception).startResolutionForResult(
            activity,
            CheckedInPresenter.GEOFENCE_START_RESOLUTION_REQUEST_CODE
        )
    }

    @Test
    fun itShouldAddGeofenceIfPermissionIsGranted() {
        given(permissionsManager.isPermissionGranted(intArrayOf(PackageManager.PERMISSION_GRANTED))).willReturn(true)
        given(geofencesManager.addGeofences(geofences, GeofencesManager.TransitionType.EXIT))
            .willReturn(Completable.complete())

        presenter.init(activity, attendance)
        presenter.onRequestPermissionsResult(
            activity, CheckedInPresenter.GEOFENCE_LOCATION_PERMISSIONS_REQUEST_CODE,
            intArrayOf(PackageManager.PERMISSION_GRANTED)
        )

        verify(geofencesManager).addGeofences(geofences, GeofencesManager.TransitionType.EXIT)
        verify(view).loadMap()
    }

    @Test
    fun itShouldFinishScreenIfGeofencePermissionIsDenied() {
        presenter.init(activity, attendance)
        presenter.onRequestPermissionsResult(
            activity, CheckedInPresenter.GEOFENCE_LOCATION_PERMISSIONS_REQUEST_CODE,
            intArrayOf(PackageManager.PERMISSION_DENIED)
        )

        verify(view).finishScreen()
    }

    @Test
    fun itShouldAddGeofenceIfLocationSettingsIsGranted() {
        given(geofencesManager.addGeofences(geofences, GeofencesManager.TransitionType.EXIT))
            .willReturn(Completable.complete())

        presenter.init(activity, attendance)
        presenter.onActivityResult(activity, CheckedInPresenter.GEOFENCE_START_RESOLUTION_REQUEST_CODE, RESULT_OK)

        verify(geofencesManager).addGeofences(geofences, GeofencesManager.TransitionType.EXIT)
        verify(view).loadMap()
    }

    @Test
    fun itShouldFinishScreenIfGeofenceLocationSettingsIsDenied() {
        presenter.init(activity, attendance)
        presenter.onActivityResult(activity, CheckedInPresenter.GEOFENCE_START_RESOLUTION_REQUEST_CODE, RESULT_CANCELED)

        verify(view).finishScreen()
    }

    @Test
    fun itShouldShowMeetingInProgress() {
        given(dateUtils.timeDifference(meeting.endDate)).willReturn(Duration.ofMinutes(30))

        presenter.init(activity, attendance)

        verify(view).enableCheckOutButton()
        verify(view).showMeetingInProgressStatus()
    }

    @Test
    fun itShouldShowMeetingIsOver() {
        given(dateUtils.timeDifference(meeting.endDate)).willReturn(Duration.ofMinutes(-30))

        presenter.init(activity, attendance)

        verify(view).enableCheckOutButton()
        verify(view).showMeetingIsOverStatus()
    }

    @Test
    fun itShouldShowTooLateCheckoutDialogIfMeetingHasEndedTimeAgo() {
        given(dateUtils.timeDifference(meeting.endDate)).willReturn(Duration.ofMinutes(-31)) // 31 minutes after end

        presenter.init(activity, attendance)

        verify(view).disableCheckOutButton()
        verify(view).showMeetingIsOverStatus()
        verify(view).showTooLateCheckOutDialog("name", date, "America/New_York")
    }
}
