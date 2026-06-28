package com.tbv.totalrecovery.ui.activity.meetingDetails

import android.app.Activity.RESULT_CANCELED
import android.app.Activity.RESULT_OK
import android.content.pm.PackageManager
import com.google.android.gms.common.api.ResolvableApiException
import com.google.android.gms.maps.model.LatLng
import com.tbv.totalrecovery.RxTrampolineSchedulerRule
import com.tbv.totalrecovery.domain.model.Address
import com.tbv.totalrecovery.domain.model.Attendance
import com.tbv.totalrecovery.domain.model.CheckInMode
import com.tbv.totalrecovery.domain.model.Location
import com.tbv.totalrecovery.domain.model.Meeting
import com.tbv.totalrecovery.domain.model.Program
import com.tbv.totalrecovery.domain.model.Validation
import com.tbv.totalrecovery.domain.model.ValidationInvalidReason
import com.tbv.totalrecovery.domain.model.ValidationStatus
import com.tbv.totalrecovery.domain.util.DateUtils
import com.tbv.totalrecovery.infrastructure.manager.interfaces.CalendarManager
import com.tbv.totalrecovery.infrastructure.manager.interfaces.LocalCheckInManager
import com.tbv.totalrecovery.infrastructure.manager.interfaces.LocationManager
import com.tbv.totalrecovery.infrastructure.manager.interfaces.PermissionsManager
import com.tbv.totalrecovery.infrastructure.repository.MeetingsRepository
import com.tbv.totalrecovery.ui.activity.meetingDetails.MeetingDetailsPresenter.Companion.CAMERA_ZOOM
import com.tbv.totalrecovery.ui.activity.meetingDetails.MeetingDetailsPresenter.Companion.LOCATION_PERMISSIONS_REQUEST_CODE
import com.tbv.totalrecovery.ui.activity.meetingDetails.MeetingDetailsPresenter.Companion.START_RESOLUTION_REQUEST_CODE
import io.reactivex.Completable
import io.reactivex.Observable
import io.reactivex.Single
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.ArgumentMatchers.anyString
import org.mockito.BDDMockito.given
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.Mockito.mock
import org.mockito.Mockito.never
import org.mockito.Mockito.times
import org.mockito.Mockito.verify
import org.mockito.junit.MockitoJUnit
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.threeten.bp.Duration
import org.threeten.bp.LocalDateTime

@RunWith(RobolectricTestRunner::class)
class MeetingDetailsPresenterTest {

    @get:Rule
    val testSchedulerRule = RxTrampolineSchedulerRule()
    @get:Rule
    val rule = MockitoJUnit.rule()

    @Mock
    lateinit var view: MeetingDetails.View
    @Mock
    lateinit var dateUtils: DateUtils
    @Mock
    lateinit var locationManager: LocationManager
    @Mock
    lateinit var permissionsManager: PermissionsManager
    @Mock
    lateinit var meetingsRepository: MeetingsRepository
    @Mock
    lateinit var calendarManager: CalendarManager
    @Mock
    lateinit var localCheckinManager: LocalCheckInManager
    @InjectMocks
    lateinit var presenter: MeetingDetailsPresenter

    private val activity = Robolectric.buildActivity(MeetingDetailsActivity::class.java).get()
    private val meetingDate = LocalDateTime.of(2018, 7, 25, 23, 15)
    private val checkInDate = LocalDateTime.of(2018, 7, 25, 23, 0)
    private val address = Address("street", "city", "state", "postalCode")
    private val meeting = Meeting(
        "id",
        "name",
        address,
        meetingDate,
        "America/New_York",
        Duration.ofHours(1),
        Location(1.0, 2.0, 10.0),
        Program.AA,
        false,
        null,
        null,
        false
    )
    private val validation = Validation(ValidationStatus.UNVERIFIED, listOf(ValidationInvalidReason.LEFT_EARLY))
    private val attendance = Attendance("id", checkInDate, meeting, "notes", 2, validation)

    @Before
    fun setUp() {
        given(meetingsRepository.isFavorite(meeting.id)).willReturn(Single.just(true))
    }

    @Test
    fun itShouldShowAttendanceInformation() {
        given(dateUtils.getTimeString(checkInDate)).willReturn("11:15pm")
        given(dateUtils.getDateTimeString(checkInDate, "America/New_York")).willReturn("Wednesday, July 25, 11:00pm")

        presenter.init(attendance)

        verify(view).hideButtons()
        verify(view).showAttendanceInformation(validation, "notes", 2)
        verify(view).showMeetingInformation(
            "name", "11:15pm", "Wednesday, July 25, 11:00pm", "street", "city", "state",
            null, Program.AA, false
        )
        verify(view).loadMap()
    }

    @Test
    fun itShouldShowMeetingInformation() {
        given(dateUtils.getTimeString(meetingDate)).willReturn("11:15pm")
        given(dateUtils.getDateTimeString(meetingDate, "America/New_York")).willReturn("Wednesday, July 25, 11:15pm")

        presenter.init(meeting)

        verify(view).showMeetingInformation(
            "name", "11:15pm", "Wednesday, July 25, 11:15pm", "street", "city", "state",
            null, Program.AA, false
        )
        verify(view).loadMap()
        verify(view).showMeetingAddedToFavorites()
    }

    @Test
    fun itShouldNotShowAddedToFavoritesForPastMeetings() {
        presenter.init(attendance)

        verify(view, never()).showMeetingAddedToFavorites()
    }

    @Test
    fun itShouldShowRemovedFromFavorites() {
        given(meetingsRepository.isFavorite(meeting.id)).willReturn(Single.just(false))

        presenter.init(meeting)

        verify(view).showMeetingRemovedFromFavorites()
    }

    @Test
    fun itShouldRequestLocationUpdates() {
        given(locationManager.startLocationUpdates()).willReturn(Observable.just(LatLng(10.0, 20.0)))
        given(
            locationManager.distanceBetween(
                LatLng(1.0, 2.0), LatLng(10.0, 20.0), LocationManager.DistanceUnit.METERS
            )
        ).willReturn(11.01)
        given(locationManager.formatDistance(11.01)).willReturn("11.01 mi")
        given(dateUtils.timeDifference(meetingDate)).willReturn(Duration.ofMinutes(10))

        presenter.init(meeting)
        presenter.onResume(activity)

        verify(view).showUserLocation()
        verify(view).updateDistance("11.01 mi")
        verify(view).showTooFarAwayHint()
    }

    @Test
    fun itShouldNotRequestLocationUpdatesIfItIsAPastMeeting() {
        presenter.init(attendance)
        presenter.onResume(activity)

        verify(locationManager, never()).startLocationUpdates()
    }

    @Test
    fun itShouldShowCheckInHint() {
        given(meetingsRepository.isCheckedIn()).willReturn(false)
        given(locationManager.startLocationUpdates()).willReturn(Observable.just(LatLng(10.0, 20.0)))
        given(
            locationManager.distanceBetween(
                LatLng(1.0, 2.0), LatLng(10.0, 20.0), LocationManager.DistanceUnit.METERS
            )
        ).willReturn(9.0)
        given(locationManager.formatDistance(9.0)).willReturn("9.09 mi")
        given(dateUtils.timeDifference(meetingDate)).willReturn(Duration.ofMinutes(10))

        presenter.init(meeting)
        presenter.onResume(activity)

        verify(view).showUserLocation()
        verify(view).updateDistance("9.09 mi")
        verify(view).showCheckInHint(meeting.name)
    }

    @Test
    fun itShouldRequestLocationPermission() {
        given(locationManager.startLocationUpdates()).willReturn(Observable.error(SecurityException()))

        presenter.init(meeting)
        presenter.onResume(activity)

        verify(view, never()).updateDistance(anyString())
        verify(permissionsManager).requestLocationPermission(activity, LOCATION_PERMISSIONS_REQUEST_CODE)
    }

    @Test
    fun itShouldShowSettingsDialog() {
        val exception = mock(ResolvableApiException::class.java)
        given(locationManager.startLocationUpdates()).willReturn(Observable.error(exception))

        presenter.init(meeting)
        presenter.onResume(activity)

        verify(view, never()).updateDistance(anyString())
        verify(exception).startResolutionForResult(activity, START_RESOLUTION_REQUEST_CODE)
    }

    @Test
    fun itShouldInitMapUi() {
        presenter.init(meeting)
        presenter.onMapLoaded()

        verify(view).initMapUi()
        verify(view).changeCameraPosition(LatLng(1.0, 2.0), CAMERA_ZOOM)
        verify(view).addMarker(LatLng(1.0, 2.0))
    }

    @Test
    fun itShouldStartNavigationScreen() {
        presenter.init(meeting)
        presenter.onGetDirectionsClicked()

        verify(view).startNavigationScreen(LatLng(1.0, 2.0))
    }

    @Test
    fun itShouldStartNavigationScreenWhenMapIsClicked() {
        presenter.init(meeting)
        presenter.onMapClicked()

        verify(view).startNavigationScreen(LatLng(1.0, 2.0))
    }

    @Test
    fun itShouldDoNothingWhenMapIsClickedInAPastMeeting() {
        presenter.init(attendance)
        presenter.onMapClicked()

        verify(view, never()).startCheckInScreen("id", null, CheckInMode.IN_PERSON)
        verify(view, never()).startNavigationScreen(LatLng(1.0, 2.0))
    }

    @Test
    fun itShouldStartNavigationScreenWhenMapIsClickedAndMeetingIsNotAdded() {
        presenter.init(meeting)
        presenter.onMapClicked()

        verify(view).startNavigationScreen(LatLng(1.0, 2.0))
    }

    @Test
    fun itShouldStartLocationUpdatesIfPermissionIsGranted() {
        given(permissionsManager.isPermissionGranted(intArrayOf(PackageManager.PERMISSION_GRANTED))).willReturn(true)
        given(locationManager.startLocationUpdates()).willReturn(Observable.just(LatLng(10.0, 20.0)))
        given(
            locationManager.distanceBetween(
                LatLng(1.0, 2.0), LatLng(10.0, 20.0), LocationManager.DistanceUnit.METERS
            )
        ).willReturn(9.01)
        given(locationManager.formatDistance(9.01)).willReturn("9.01 mi")
        given(dateUtils.timeDifference(meetingDate)).willReturn(Duration.ofMinutes(10))

        presenter.init(meeting)
        presenter.onRequestPermissionsResult(
            activity, LOCATION_PERMISSIONS_REQUEST_CODE,
            intArrayOf(PackageManager.PERMISSION_GRANTED)
        )

        verify(view).showUserLocation()
        verify(view).updateDistance("9.01 mi")
    }

    @Test
    fun itShouldFinishIfPermissionIsDenied() {
        given(permissionsManager.isPermissionGranted(intArrayOf(PackageManager.PERMISSION_DENIED))).willReturn(false)

        presenter.onRequestPermissionsResult(
            activity, LOCATION_PERMISSIONS_REQUEST_CODE,
            intArrayOf(PackageManager.PERMISSION_DENIED)
        )

        verify(view).finishScreen()
    }

    @Test
    fun itShouldStartLocationUpdatesIfLocationSettingsIsGranted() {
        given(locationManager.startLocationUpdates()).willReturn(Observable.just(LatLng(10.0, 20.0)))
        given(
            locationManager.distanceBetween(
                LatLng(1.0, 2.0), LatLng(10.0, 20.0), LocationManager.DistanceUnit.METERS
            )
        ).willReturn(9.01)
        given(locationManager.formatDistance(9.01)).willReturn("9.01 mi")
        given(dateUtils.timeDifference(meetingDate)).willReturn(Duration.ofMinutes(10))

        presenter.init(meeting)
        presenter.onActivityResult(activity, START_RESOLUTION_REQUEST_CODE, RESULT_OK)

        verify(view).showUserLocation()
        verify(view).updateDistance("9.01 mi")
    }

    @Test
    fun itShouldFinishIfSettingsIsDenied() {
        presenter.onActivityResult(activity, START_RESOLUTION_REQUEST_CODE, RESULT_CANCELED)

        verify(view).finishScreen()
    }

    @Test
    fun itShouldStartCheckedInScreenIfMeetingIsCheckedIn() {
        val attendance = mock(Attendance::class.java)
        given(meetingsRepository.isCheckedIn("id")).willReturn(true)
        given(meetingsRepository.getCheckedIn()).willReturn(attendance)

        presenter.init(meeting)
        presenter.onResume(activity)

        verify(view).startCheckedInScreen(attendance)
        verify(view).finishScreen()
    }

    @Test
    fun itShouldStartCheckIn() {
        given(meetingsRepository.isCheckedIn()).willReturn(false)
        given(locationManager.startLocationUpdates()).willReturn(Observable.just(LatLng(10.0, 20.0)))
        given(
            locationManager.distanceBetween(
                LatLng(1.0, 2.0), LatLng(10.0, 20.0), LocationManager.DistanceUnit.METERS
            )
        ).willReturn(9.0)
        given(locationManager.formatDistance(9.0)).willReturn("9.0 mi")
        given(dateUtils.timeDifference(meetingDate)).willReturn(Duration.ofMinutes(0))

        presenter.init(meeting)
        presenter.onResume(activity)
        presenter.onCheckInClicked()

        verify(view).startCheckInScreen("id", null, CheckInMode.IN_PERSON)
        verify(view).finishScreen()
    }

    @Test
    fun itShouldCheckInIfItIsTooLate() {
        given(meetingsRepository.isCheckedIn()).willReturn(false)
        given(locationManager.startLocationUpdates()).willReturn(Observable.just(LatLng(10.0, 20.0)))
        given(
            locationManager.distanceBetween(
                LatLng(1.0, 2.0), LatLng(10.0, 20.0), LocationManager.DistanceUnit.METERS
            )
        ).willReturn(9.0)
        given(locationManager.formatDistance(9.0)).willReturn("9.0 mi")
        given(dateUtils.timeDifference(meetingDate)).willReturn(Duration.ofMinutes(31).negated())

        presenter.init(meeting)
        presenter.onResume(activity)
        presenter.onCheckInClicked()

        verify(view).showTooLateHint()
        verify(view).startCheckInScreen("id", null, CheckInMode.IN_PERSON)
    }

    @Test
    fun itShouldShowAlreadyCheckedInDialog() {
        given(meetingsRepository.isCheckedIn()).willReturn(true)
        given(locationManager.startLocationUpdates()).willReturn(Observable.just(LatLng(10.0, 20.0)))
        given(
            locationManager.distanceBetween(
                LatLng(1.0, 2.0), LatLng(10.0, 20.0), LocationManager.DistanceUnit.METERS
            )
        ).willReturn(9.0)
        given(locationManager.formatDistance(9.0)).willReturn("9.0 mi")
        given(localCheckinManager.checkOut()).willReturn(Completable.complete())

        presenter.init(meeting)
        presenter.onResume(activity)
        presenter.onCheckInClicked()

        verify(view).showAlreadyCheckedInHint()
        verify(view).showAlreadyCheckedInDialog()
        verify(view, never()).startCheckInScreen("id", null, CheckInMode.IN_PERSON)
    }

    @Test
    fun itShouldShowTooFarAwayDialog() {
        given(meetingsRepository.isCheckedIn()).willReturn(false)
        given(locationManager.startLocationUpdates()).willReturn(Observable.just(LatLng(10.0, 20.0)))
        given(
            locationManager.distanceBetween(
                LatLng(1.0, 2.0), LatLng(10.0, 20.0), LocationManager.DistanceUnit.METERS
            )
        ).willReturn(11.01)
        given(locationManager.formatDistance(11.01)).willReturn("11.01 mi")
        given(dateUtils.timeDifference(meetingDate)).willReturn(Duration.ofMinutes(0))

        presenter.init(meeting)
        presenter.onResume(activity)
        presenter.onCheckInClicked()

        verify(view).showTooFarAwayHint()
        verify(view).showTooFarAwayDialog()
        verify(view, never()).startCheckInScreen("id", null, CheckInMode.IN_PERSON)
    }

    @Test
    fun itShouldShowTooEarlyDialog() {
        given(meetingsRepository.isCheckedIn()).willReturn(false)
        given(locationManager.startLocationUpdates()).willReturn(Observable.just(LatLng(10.0, 20.0)))
        given(
            locationManager.distanceBetween(
                LatLng(1.0, 2.0), LatLng(10.0, 20.0), LocationManager.DistanceUnit.METERS
            )
        ).willReturn(9.0)
        given(locationManager.formatDistance(9.0)).willReturn("9.0 mi")
        given(dateUtils.timeDifference(meetingDate)).willReturn(Duration.ofMinutes(31))
        given(dateUtils.getTimeString(Duration.ofMinutes(31))).willReturn("31 min")

        presenter.init(meeting)
        presenter.onResume(activity)
        presenter.onCheckInClicked()

        verify(view).showTooEarlyHint("31 min")
        verify(view).showTooEarlyDialog("31 min")
        verify(view, never()).startCheckInScreen("id", null, CheckInMode.IN_PERSON)
    }

    @Test
    fun itShouldNotCheckInIfThereIsNotEnoughInformation() {
        // RequestLocationUpdates never called
        presenter.init(meeting)
        presenter.onCheckInClicked()

        verify(view, never()).startCheckInScreen("id", null, CheckInMode.IN_PERSON)
    }

    @Test
    fun itShouldAddMeetingToFavorites() {
        given(meetingsRepository.addMeeting("id")).willReturn(Single.just(meeting))

        presenter.init(meeting)
        presenter.onAddToFavoritesClicked()

        verify(view, times(2)).showMeetingAddedToFavorites()
    }

    @Test
    fun itShouldShowAddToFavoritesError() {
        given(meetingsRepository.addMeeting("id")).willReturn(Single.error(Exception()))

        presenter.init(meeting)
        presenter.onAddToFavoritesClicked()

        verify(view).showAddToFavoritesError()
    }

    @Test
    fun itShouldRemoveMeetingFromFavorites() {
        given(meetingsRepository.removeMeeting("id")).willReturn(Completable.complete())

        presenter.init(meeting)
        presenter.onRemoveFromFavoritesClicked()

        verify(view).showMeetingRemovedFromFavorites()
    }

    @Test
    fun itShouldShowRemoveFromFavoritesError() {
        given(meetingsRepository.removeMeeting("id")).willReturn(Completable.error(java.lang.Exception()))

        presenter.init(meeting)
        presenter.onRemoveFromFavoritesClicked()

        verify(view).showRemoveFromFavoritesError()
    }

    @Test
    fun itShouldAddMeetingToCalendar() {
        presenter.init(meeting)
        presenter.onAddToCalendarClicked(activity)

        verify(calendarManager).addToCalendar(activity, meeting)
    }
}
