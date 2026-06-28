package com.tbv.totalrecovery.infrastructure.repository

import com.tbv.totalrecovery.RxTrampolineSchedulerRule
import com.tbv.totalrecovery.TestFactory.attendance
import com.tbv.totalrecovery.TestFactory.attendanceList
import com.tbv.totalrecovery.TestFactory.lastLocation
import com.tbv.totalrecovery.TestFactory.meeting
import com.tbv.totalrecovery.TestFactory.meetings
import com.tbv.totalrecovery.TestFactory.offset
import com.tbv.totalrecovery.domain.model.BiometricVerificationType
import com.tbv.totalrecovery.domain.model.CheckInMode
import com.tbv.totalrecovery.domain.model.DayOfWeek
import com.tbv.totalrecovery.domain.model.DistanceFilter
import com.tbv.totalrecovery.domain.model.Filter
import com.tbv.totalrecovery.domain.model.Program
import com.tbv.totalrecovery.domain.model.TimeOfDay
import com.tbv.totalrecovery.domain.model.ValidationStatus
import com.tbv.totalrecovery.domain.util.Constants
import com.tbv.totalrecovery.domain.util.DateUtils
import com.tbv.totalrecovery.infrastructure.manager.interfaces.GeofencesManager
import com.tbv.totalrecovery.infrastructure.manager.interfaces.LocalCheckInManager
import com.tbv.totalrecovery.infrastructure.manager.interfaces.LocationManager
import com.tbv.totalrecovery.infrastructure.networking.request.MeetingsService
import io.reactivex.Completable
import io.reactivex.Single
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.BDDMockito.given
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.Mockito.never
import org.mockito.Mockito.verify
import org.mockito.junit.MockitoJUnitRunner
import org.threeten.bp.LocalDateTime

@RunWith(MockitoJUnitRunner::class)
class MeetingsRepositoryTest {

    @get:Rule
    val testSchedulerRule = RxTrampolineSchedulerRule()

    @Mock
    lateinit var meetingsService: MeetingsService
    @Mock
    lateinit var localCheckInManager: LocalCheckInManager
    @Mock
    lateinit var locationManager: LocationManager
    @Mock
    lateinit var dateUtils: DateUtils
    @Mock
    lateinit var geofencesManager: GeofencesManager
    @InjectMocks
    lateinit var repository: MeetingsRepositoryImpl

    @Before
    fun setUp() {
        given(locationManager.getLastLocationOrEmpty()).willReturn(Single.just(lastLocation))
        given(
            locationManager.distanceBetween(
                lastLocation, meeting.location.latLng,
                LocationManager.DistanceUnit.METERS
            )
        ).willReturn(9.0)
        given(dateUtils.getCurrentTimeZoneOffset()).willReturn(offset)

        meeting.location.distance = null
    }

    @Test
    fun itShouldGetFavoriteMeetingsAndUpdateDistance() {
        given(meetingsService.getFavoriteMeetings()).willReturn(Single.just(meetings))

        repository.getFavoriteMeetings()
            .test()
            .assertResult(meetings)
            .assertValue { it.first().location.distance == 9.0 }
    }

    @Test
    fun itShouldGetFavoriteMeetingsAndNotUpdateDistance() {
        given(meetingsService.getFavoriteMeetings()).willReturn(Single.just(meetings))
        given(locationManager.getLastLocationOrEmpty()).willReturn(Single.just(Constants.EMPTY_LOCATION))

        repository.getFavoriteMeetings()
            .test()
            .assertResult(meetings)
            .assertValue { it.first().location.distance == null }
    }

    @Test
    fun itShouldGetPastMeetings() {
        given(meetingsService.getPastMeetings(ValidationStatus.values().toList()))
            .willReturn(Single.just(attendanceList))

        repository.getPastMeetings()
            .test()
            .assertResult(attendanceList)
    }

    @Test
    fun itShouldGetVerifiedAttendedMeetings() {
        val startDate = LocalDateTime.of(2018, 7, 1, 0, 0)
        val endDate = LocalDateTime.of(2018, 7, 15, 0, 0)
        given(dateUtils.getFirstDayOfMonth()).willReturn(startDate)
        given(dateUtils.getCurrentDateTime()).willReturn(endDate)
        given(meetingsService.getAttendanceByDate(startDate, endDate, listOf(ValidationStatus.VERIFIED)))
            .willReturn(Single.just(attendanceList))

        repository.getVerifiedAttendedMeetings()
            .test()
            .assertResult(attendanceList)
    }

    @Test
    fun itShouldAddMeeting() {
        given(meetingsService.addMeeting("id")).willReturn(Single.just(meeting))

        repository.addMeeting("id")
            .test()
            .assertResult(meeting)
    }

    @Test
    fun itShouldRemoveMeetingAndCheckout() {
        given(meetingsService.removeMeeting("id")).willReturn(Completable.complete())
        given(
            meetingsService.checkOut(
                attendance.id,
                lat = lastLocation.latitude,
                lng = lastLocation.longitude,
                checkInMode = CheckInMode.IN_PERSON
            )
        ).willReturn(Completable.complete())
        given(localCheckInManager.getCheckedIn()).willReturn(attendance)
        given(localCheckInManager.checkOut()).willReturn(Completable.complete())
        given(geofencesManager.removeGeofence("id")).willReturn(Completable.complete())

        repository.removeMeeting("id")
            .test()
            .assertComplete()

        verify(meetingsService).removeMeeting("id")
        verify(localCheckInManager).checkOut()
    }

    @Test
    fun itShouldRemoveMeetingAndNotCheckout() {
        given(meetingsService.removeMeeting("id")).willReturn(Completable.complete())
        given(localCheckInManager.getCheckedIn()).willReturn(null)
        given(geofencesManager.removeGeofence("id")).willReturn(Completable.complete())

        repository.removeMeeting("id")
            .test()
            .assertComplete()

        verify(meetingsService).removeMeeting("id")
        verify(localCheckInManager, never()).checkOut()
    }

    @Test
    fun itShouldGetNearestMeeting() {
        given(
            meetingsService.getNearbyMeetings(
                Program.list(), DayOfWeek.ALL, TimeOfDay.ALL, DistanceFilter.TEN,
                false, offset, lastLocation.latitude, lastLocation.longitude, 1
            )
        ).willReturn(Single.just(meetings))

        repository.getNearestMeeting()
            .test()
            .assertResult(meeting)
            .assertValue { it.location.distance == 9.0 }
    }

    @Test
    fun itShouldSearchFilteredMeetingsAndUpdateDistance() {
        meeting.location.distance = null
        given(
            meetingsService.getNearbyMeetings(
                Program.list(),
                DayOfWeek.ALL,
                TimeOfDay.ALL,
                DistanceFilter.TEN,
                false,
                offset,
                10.0,
                20.0
            )
        )
            .willReturn(Single.just(meetings))
        given(locationManager.getLastLocationOrEmpty()).willReturn(Single.just(lastLocation))
        given(
            locationManager.distanceBetween(
                lastLocation, meeting.location.latLng,
                LocationManager.DistanceUnit.METERS
            )
        ).willReturn(9.0)

        repository.getNearbyMeetings(
            Filter.default,
            10.0,
            20.0
        )
            .test()
            .assertResult(meetings)
            .assertValue { it.first().location.distance == 9.0 }
    }

    @Test
    fun itShouldSearchMeetingsAndNotUpdateDistance() {
        meeting.location.distance = null
        given(
            meetingsService.getNearbyMeetings(
                Program.list(),
                DayOfWeek.ALL,
                TimeOfDay.ALL,
                DistanceFilter.TEN,
                false,
                offset,
                10.0,
                20.0
            )
        ).willReturn(Single.just(meetings))
        given(locationManager.getLastLocationOrEmpty()).willReturn(Single.just(Constants.EMPTY_LOCATION))

        repository.getNearbyMeetings(Filter.default, 10.0, 20.0)
            .test()
            .assertResult(meetings)
            .assertValue { it.first().location.distance == null }
    }

    @Test
    fun itShouldUseUserLocationIfInitialLocationIsNull() {
        meeting.location.distance = null
        given(
            meetingsService.getNearbyMeetings(
                Program.list(),
                DayOfWeek.ALL,
                TimeOfDay.ALL,
                DistanceFilter.TEN,
                false,
                offset,
                lastLocation.latitude,
                lastLocation.longitude
            )
        )
            .willReturn(Single.just(meetings))
        given(locationManager.getLastLocationOrEmpty()).willReturn(Single.just(lastLocation))
        given(
            locationManager.distanceBetween(
                lastLocation, meeting.location.latLng,
                LocationManager.DistanceUnit.METERS
            )
        ).willReturn(9.0)

        repository.getNearbyMeetings(Filter.default)
            .test()
            .assertResult(meetings)
            .assertValue { it.first().location.distance == 9.0 }
    }

    @Test
    fun itShouldCompleteIfNearestMeetingDoesNotExist() {
        given(
            meetingsService.getNearbyMeetings(
                Program.list(), DayOfWeek.ALL, TimeOfDay.ALL, DistanceFilter.TEN,
                false, offset, lastLocation.latitude, lastLocation.longitude, 1
            )
        ).willReturn(Single.just(emptyList()))

        repository.getNearestMeeting()
            .test()
            .assertComplete()
    }

    @Test
    fun itShouldCheckInWithBiometrics() {
        given(
            meetingsService.checkIn(
                "id",
                biometricVerificationType = BiometricVerificationType.FINGERPRINT.name,
                lat = lastLocation.latitude,
                lng = lastLocation.longitude,
                needsLocationReview = false,
                checkInMode = CheckInMode.IN_PERSON
            )
        ).willReturn(Single.just(attendance))

        repository.checkIn(
            "id", BiometricVerificationType.FINGERPRINT, false,
            null, CheckInMode.IN_PERSON
        )
            .test()
            .assertResult(attendance)

        verify(localCheckInManager).checkIn(attendance)
    }

    @Test
    fun itShouldCheckInWithPhoto() {
        given(
            meetingsService.checkIn(
                "id",
                photoUrl = "url",
                lat = lastLocation.latitude,
                lng = lastLocation.longitude,
                needsLocationReview = false,
                checkInMode = CheckInMode.IN_PERSON
            )
        ).willReturn(Single.just(attendance))

        repository.checkIn(
            "id", "url", false,
            null, CheckInMode.IN_PERSON
        )
            .test()
            .assertResult(attendance)

        verify(localCheckInManager).checkIn(attendance)
    }

    @Test
    fun itShouldCheckOutWithBiometrics() {
        given(meetingsService.addMeetingFeedback("attendanceId", "notes", 1)).willReturn(Completable.complete())
        given(
            meetingsService.checkOut(
                "attendanceId",
                biometricVerificationType = BiometricVerificationType.FINGERPRINT.name,
                lat = lastLocation.latitude,
                lng = lastLocation.longitude,
                checkInMode = CheckInMode.IN_PERSON
            )
        ).willReturn(Completable.complete())
        given(localCheckInManager.checkOut()).willReturn(Completable.complete())

        repository.checkOut("attendanceId", "notes", 1, BiometricVerificationType.FINGERPRINT)
            .test()
            .assertComplete()

        verify(meetingsService).addMeetingFeedback("attendanceId", "notes", 1)
        verify(localCheckInManager).checkOut()
    }

    @Test
    fun itShouldCheckOutWithPhoto() {
        given(meetingsService.addMeetingFeedback("attendanceId", "notes", 1)).willReturn(Completable.complete())
        given(
            meetingsService.checkOut(
                "attendanceId",
                photoUrl = "url",
                lat = lastLocation.latitude,
                lng = lastLocation.longitude,
                checkInMode = CheckInMode.IN_PERSON
            )
        ).willReturn(Completable.complete())
        given(localCheckInManager.checkOut()).willReturn(Completable.complete())

        repository.checkOut("attendanceId", "notes", 1, "url")
            .test()
            .assertComplete()

        verify(meetingsService).addMeetingFeedback("attendanceId", "notes", 1)
        verify(localCheckInManager).checkOut()
    }

    @Test
    fun itShouldCheckoutUnverified() {
        given(
            meetingsService.checkOut(
                "attendanceId",
                lat = lastLocation.latitude,
                lng = lastLocation.longitude,
                checkInMode = CheckInMode.IN_PERSON
            )
        ).willReturn(Completable.complete())
        given(localCheckInManager.checkOut()).willReturn(Completable.complete())

        repository.checkOut("attendanceId")
            .test()
            .assertComplete()

        verify(localCheckInManager).checkOut()
    }

    @Test
    fun itShouldAddMeetingNotes() {
        given(meetingsService.addMeetingFeedback("attendanceId", "notes")).willReturn(Completable.complete())

        repository.addMeetingNotes("attendanceId", "notes")
            .test()
            .assertComplete()
    }

    @Test
    fun itShouldReturnIsCheckedInWithMeetingId() {
        given(localCheckInManager.isCheckedIn("id")).willReturn(true)
        assertTrue(repository.isCheckedIn("id"))
    }

    @Test
    fun itShouldReturnIsCheckedIn() {
        given(localCheckInManager.isCheckedIn()).willReturn(true)
        assertTrue(repository.isCheckedIn())
    }

    @Test
    fun itShouldReturnCheckedInMeeting() {
        given(localCheckInManager.getCheckedIn()).willReturn(attendance)
        assertEquals(attendance, repository.getCheckedIn())
    }

    @Test
    fun itShouldReturnIsFavorite() {
        given(meetingsService.getFavoriteMeetings()).willReturn(Single.just(meetings))

        repository.isFavorite(meeting.id)
            .test()
            .assertValue(true)
    }

    @Test
    fun itShouldReturnIsNotFavorite() {
        given(meetingsService.getFavoriteMeetings()).willReturn(Single.just(emptyList()))

        repository.isFavorite("id")
            .test()
            .assertValue(false)
    }

    @Test
    fun itShouldEmitEventWhenAutomaticCheckoutEventHappens() {
        val testObserver = repository.automaticCheckoutEventStream().test()
        val testObserver2 = repository.automaticCheckoutEventStream().test()

        repository.publishAutomaticCheckout()
        repository.publishAutomaticCheckout()
        repository.publishAutomaticCheckout()

        testObserver.assertValueCount(3)
        testObserver2.assertValueCount(3)
        testObserver.dispose()
        testObserver2.dispose()
    }
}
