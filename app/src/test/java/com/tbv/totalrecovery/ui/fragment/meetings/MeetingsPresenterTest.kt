package com.tbv.totalrecovery.ui.fragment.meetings

import android.app.Activity
import android.content.pm.PackageManager
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import com.google.android.gms.common.api.ResolvableApiException
import com.tbv.totalrecovery.RxTrampolineSchedulerRule
import com.tbv.totalrecovery.domain.model.Address
import com.tbv.totalrecovery.domain.model.Attendance
import com.tbv.totalrecovery.domain.model.Geofence
import com.tbv.totalrecovery.domain.model.Location
import com.tbv.totalrecovery.domain.model.Meeting
import com.tbv.totalrecovery.domain.model.Program
import com.tbv.totalrecovery.domain.model.Validation
import com.tbv.totalrecovery.domain.model.ValidationInvalidReason
import com.tbv.totalrecovery.domain.model.ValidationStatus
import com.tbv.totalrecovery.domain.util.DateUtils
import com.tbv.totalrecovery.infrastructure.manager.interfaces.GeofencesManager
import com.tbv.totalrecovery.infrastructure.manager.interfaces.LocationManager
import com.tbv.totalrecovery.infrastructure.manager.interfaces.PermissionsManager
import com.tbv.totalrecovery.infrastructure.repository.MeetingsRepository
import com.tbv.totalrecovery.ui.fragment.meetings.MeetingsPresenter.Companion.GEOFENCE_LOCATION_PERMISSIONS_REQUEST_CODE
import com.tbv.totalrecovery.ui.fragment.meetings.MeetingsPresenter.Companion.GEOFENCE_START_RESOLUTION_REQUEST_CODE
import io.reactivex.Completable
import io.reactivex.Single
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.BDDMockito.given
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.Mockito
import org.mockito.Mockito.mock
import org.mockito.Mockito.never
import org.mockito.Mockito.times
import org.mockito.Mockito.verify
import org.mockito.junit.MockitoJUnit
import org.robolectric.RobolectricTestRunner
import org.threeten.bp.Duration
import org.threeten.bp.LocalDateTime

@RunWith(RobolectricTestRunner::class)
class MeetingsPresenterTest {

    @get:Rule
    val testSchedulerRule = RxTrampolineSchedulerRule()
    @get:Rule
    val rule = MockitoJUnit.rule()

    @Mock
    lateinit var view: Meetings.View
    @Mock
    lateinit var meetingsRepository: MeetingsRepository
    @Mock
    lateinit var dateUtils: DateUtils
    @Mock
    lateinit var geofencesManager: GeofencesManager
    @Mock
    lateinit var permissionsManager: PermissionsManager
    @Mock
    lateinit var locationManager: LocationManager
    @InjectMocks
    lateinit var presenter: MeetingsPresenter

    // TODO Use real fragments once Robolectric supports androidx Fragments
    private val fragment = mock(Fragment::class.java)
    private val activity = mock(FragmentActivity::class.java)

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
        Location(1.0, 2.0, 3.0),
        Program.AA,
        false,
        null,
        null,
        false
    )
    private val validation = Validation(ValidationStatus.UNVERIFIED, listOf(ValidationInvalidReason.LEFT_EARLY))
    private val meetings = listOf(meeting)
    private val attendance = Attendance("atendanceId", checkInDate, meeting, "notes", 2, validation)

    @Before
    fun init() {
        given(fragment.requireActivity()).willReturn(activity)
        given(meetingsRepository.getFavoriteMeetings()).willReturn(Single.just(meetings))
    }

    @Test
    fun itShouldAddEnterGeofences() {
        given(meetingsRepository.isCheckedIn()).willReturn(false)
        given(
            geofencesManager.addGeofences(
                listOf(Geofence("id", "name", date, 1.0, 2.0, 3.0)),
                GeofencesManager.TransitionType.ENTER
            )
        ).willReturn(Completable.complete())

        presenter.loadFavoriteMeetings(fragment)

        verify(geofencesManager).addGeofences(
            listOf(Geofence("id", "name", date, 1.0, 2.0, 3.0)),
            GeofencesManager.TransitionType.ENTER
        )
        verify(view).showFavoriteMeetings(meetings)
    }

    @Test
    fun itShouldNotAddEnterGeofencesIfUserIsCheckedIn() {
        given(meetingsRepository.isCheckedIn()).willReturn(true)
        given(
            geofencesManager.addGeofences(
                listOf(Geofence("id", "name", date, 1.0, 2.0, 3.0)),
                GeofencesManager.TransitionType.ENTER
            )
        ).willReturn(Completable.complete())

        presenter.loadFavoriteMeetings(fragment)

        verify(geofencesManager, never()).addGeofences(
            listOf(
                Geofence("id", "name", date, 1.0, 2.0, 3.0)
            ),
            GeofencesManager.TransitionType.ENTER
        )
        verify(view).showFavoriteMeetings(meetings)
    }

    @Test
    fun itShouldShowPastMeetings() {
        given(meetingsRepository.getPastMeetings()).willReturn(Single.just(listOf(attendance)))

        presenter.loadPastMeetings()
        verify(view).showPastMeetings(listOf(attendance))
    }

    @Test
    fun itShouldRefreshMeetings() {
        given(meetingsRepository.isCheckedIn()).willReturn(false)
        given(
            geofencesManager.addGeofences(
                listOf(Geofence("id", "name", date, 1.0, 2.0, 3.0)),
                GeofencesManager.TransitionType.ENTER
            )
        ).willReturn(Completable.complete())

        presenter.loadFavoriteMeetings(fragment)

        verify(geofencesManager).addGeofences(
            listOf(Geofence("id", "name", date, 1.0, 2.0, 3.0)),
            GeofencesManager.TransitionType.ENTER
        )
        verify(view).showFavoriteMeetings(meetings)
    }

    @Test
    fun itShouldFormatTime() {
        given(dateUtils.getTimeString(date)).willReturn("11:15pm")
        assertEquals("11:15pm", presenter.formatTime(date))
    }

    @Test
    fun itShouldFormatDate() {
        given(dateUtils.getDateTimeString(date, "America/New_York")).willReturn("Wednesday, July 25, 11:15pm")
        assertEquals("Wednesday, July 25, 11:15pm", presenter.formatDateTime(date, "America/New_York"))
    }

    @Test
    fun itShouldFormatDistance() {
        given(locationManager.formatDistance(1.444)).willReturn("1.122 mi")
        assertEquals("1.122 mi", presenter.formatDistance(1.444))
    }

    @Test
    fun itShouldRemoveMeeting() {
        given(meetingsRepository.removeMeeting("id")).willReturn(Completable.complete())
        given(geofencesManager.removeGeofence("id")).willReturn(Completable.complete())

        presenter.onRemoveClicked("id")
        verify(view).removeMeeting("id")
    }

    @Test
    fun itShouldStartFavoriteMeetingDetail() {
        presenter.onFavoriteMeetingClicked(meeting)
        verify(view).startFavoriteMeetingDetail(meeting)
    }

    @Test
    fun itShouldStartPastMeetingDetail() {
        presenter.onPastMeetingClicked(attendance)
        verify(view).startPastMeetingDetail(attendance)
    }

    @Test
    fun itShouldStartSearchScreen() {
        presenter.onSearchMeetingsClicked()
        verify(view).startSearchScreen()
    }

    @Test
    fun itShouldRequestLocationPermissions() {
        given(meetingsRepository.isCheckedIn()).willReturn(false)
        given(
            geofencesManager.addGeofences(
                listOf(Geofence("id", "name", date, 1.0, 2.0, 3.0)),
                GeofencesManager.TransitionType.ENTER
            )
        ).willReturn(Completable.error(SecurityException()))

        presenter.loadFavoriteMeetings(fragment)

        verify(permissionsManager).requestLocationPermission(fragment, GEOFENCE_LOCATION_PERMISSIONS_REQUEST_CODE)
        verify(view).showFavoriteMeetings(meetings)
    }

    @Test
    fun itShouldShowSettingsDialog() {
        val exception = mock(ResolvableApiException::class.java)
        given(meetingsRepository.isCheckedIn()).willReturn(false)
        given(
            geofencesManager.addGeofences(
                listOf(Geofence("id", "name", date, 1.0, 2.0, 3.0)),
                GeofencesManager.TransitionType.ENTER
            )
        ).willReturn(Completable.error(exception))

        presenter.loadFavoriteMeetings(fragment)

        verify(exception).startResolutionForResult(fragment.requireActivity(), GEOFENCE_START_RESOLUTION_REQUEST_CODE)
        verify(view).showFavoriteMeetings(meetings)
    }

    @Test
    fun itShouldAddGeofencesIfPermissionIsGranted() {
        given(permissionsManager.isPermissionGranted(intArrayOf(PackageManager.PERMISSION_GRANTED))).willReturn(true)
        given(
            geofencesManager.addGeofences(
                listOf(Geofence("id", "name", date, 1.0, 2.0, 3.0)),
                GeofencesManager.TransitionType.ENTER
            )
        ).willReturn(Completable.error(SecurityException()))

        presenter.loadFavoriteMeetings(fragment)
        presenter.onRequestPermissionsResult(
            fragment, GEOFENCE_LOCATION_PERMISSIONS_REQUEST_CODE,
            intArrayOf(PackageManager.PERMISSION_GRANTED)
        )

        verify(geofencesManager, times(2)).addGeofences(
            listOf(Geofence("id", "name", date, 1.0, 2.0, 3.0)),
            GeofencesManager.TransitionType.ENTER
        )
    }

    @Test
    fun itShouldAddGeofencesIfLocationSettingsIsGranted() {
        val exception = Mockito.mock(ResolvableApiException::class.java)
        given(permissionsManager.isPermissionGranted(intArrayOf(PackageManager.PERMISSION_GRANTED))).willReturn(true)
        given(
            geofencesManager.addGeofences(
                listOf(Geofence("id", "name", date, 1.0, 2.0, 3.0)),
                GeofencesManager.TransitionType.ENTER
            )
        ).willReturn(Completable.error(exception))

        presenter.loadFavoriteMeetings(fragment)
        presenter.onActivityResult(fragment, GEOFENCE_START_RESOLUTION_REQUEST_CODE, Activity.RESULT_OK)

        verify(geofencesManager, times(2)).addGeofences(
            listOf(Geofence("id", "name", date, 1.0, 2.0, 3.0)),
            GeofencesManager.TransitionType.ENTER
        )
    }
}
