package com.tbv.totalrecovery.infrastructure.repository

import com.google.android.gms.maps.model.LatLng
import com.tbv.totalrecovery.domain.model.Attendance
import com.tbv.totalrecovery.domain.model.BiometricVerificationType
import com.tbv.totalrecovery.domain.model.CheckInMode
import com.tbv.totalrecovery.domain.model.Filter
import com.tbv.totalrecovery.domain.model.Location
import com.tbv.totalrecovery.domain.model.Meeting
import com.tbv.totalrecovery.domain.model.ValidationStatus
import com.tbv.totalrecovery.domain.util.Constants
import com.tbv.totalrecovery.domain.util.DateUtils
import com.tbv.totalrecovery.infrastructure.manager.interfaces.GeofencesManager
import com.tbv.totalrecovery.infrastructure.manager.interfaces.LocalCheckInManager
import com.tbv.totalrecovery.infrastructure.manager.interfaces.LocationManager
import com.tbv.totalrecovery.infrastructure.networking.request.MeetingsService
import io.reactivex.Completable
import io.reactivex.Maybe
import io.reactivex.Observable
import io.reactivex.Single
import io.reactivex.subjects.PublishSubject
import io.reactivex.rxkotlin.Singles

class MeetingsRepositoryImpl(
    private val meetingsService: MeetingsService,
    private val localCheckInManager: LocalCheckInManager,
    private val locationManager: LocationManager,
    private val dateUtils: DateUtils,
    private val geofencesManager: GeofencesManager
) : MeetingsRepository {

    private val automaticCheckoutSubject = PublishSubject.create<Unit>()

    override fun getFavoriteMeetings(): Single<List<Meeting>> {
        return Singles.zip(
            meetingsService.getFavoriteMeetings(),
            locationManager.getLastLocationOrEmpty()
        ) { meetings, lastLocation ->
            if (lastLocation != Constants.EMPTY_LOCATION) {
                for (meeting in meetings) {
                    meeting.location.distance = locationManager.distanceBetween(
                        meeting.location.latLng,
                        lastLocation,
                        LocationManager.DistanceUnit.METERS
                    )
                }
            }
            meetings
        }
    }

    override fun getPastMeetings(): Single<List<Attendance>> {
        return meetingsService.getPastMeetings(ValidationStatus.values().toList())
    }

    override fun getVerifiedAttendedMeetings(): Single<List<Attendance>> {
        return meetingsService.getAttendanceByDate(
            dateUtils.getFirstDayOfMonth(),
            dateUtils.getCurrentDateTime(),
            listOf(ValidationStatus.VERIFIED)
        )
    }

    override fun addMeeting(meetingId: String): Single<Meeting> {
        return meetingsService.addMeeting(meetingId)
    }

    override fun removeMeeting(meetingId: String): Completable {
        return meetingsService.removeMeeting(meetingId)
            .andThen(getCheckedIn()?.let { checkOut(it.id) } ?: Completable.complete())
            .andThen(geofencesManager.removeGeofence(meetingId))
    }

    override fun getNearestMeeting(): Maybe<Meeting> {
        return getNearbyMeetings(Filter.default, lat = null, lng = null, limit = 1)
            .filter { !it.isEmpty() }
            .map { it.first() }
    }

    override fun getMeetingById(meetingId: String): Single<Meeting> {
        return meetingsService.getMeetingById(meetingId)
    }

    override fun getNearbyMeetings(filter: Filter, lat: Double?, lng: Double?, limit: Int?): Single<List<Meeting>> {
        return locationManager.getLastLocationOrEmpty()
            .flatMap {
                val myLocation = if (it == Constants.EMPTY_LOCATION) null else it
                meetingsService.getNearbyMeetings(
                    filter.programs,
                    filter.dayOfWeek,
                    filter.timeOfDay,
                    filter.distance,
                    filter.virtualOnly,
                    dateUtils.getCurrentTimeZoneOffset(),
                    lat ?: myLocation?.latitude,
                    lng ?: myLocation?.longitude,
                    limit
                )
                    .doOnSuccess { meetings ->
                        if (myLocation == null) {
                            return@doOnSuccess
                        }

                        for (meeting in meetings) {
                            meeting.location.distance = locationManager.distanceBetween(
                                meeting.location.latLng,
                                myLocation,
                                LocationManager.DistanceUnit.METERS
                            )
                        }
                    }
            }
    }

    override fun checkIn(
        meetingId: String,
        biometricVerificationType: BiometricVerificationType,
        needsLocationReview: Boolean,
        overrideLocation: Location?,
        checkInMode: CheckInMode
    ): Single<Attendance> {
        return locationManager.getLastLocationOrEmpty()
            .flatMap {
                val location = if (it == Constants.EMPTY_LOCATION) null else it
                meetingsService.checkIn(
                    meetingId,
                    biometricVerificationType = biometricVerificationType.name,
                    lat = location?.latitude,
                    lng = location?.longitude,
                    needsLocationReview = needsLocationReview,
                    checkInMode = checkInMode
                )
            }
            .doOnSuccess {
                val attendance = it
                attendance.overriddenLocation = overrideLocation
                attendance.checkInMode = checkInMode
                localCheckInManager.checkIn(attendance)
            }
    }

    override fun checkIn(
        meetingId: String,
        photoUrl: String,
        needsLocationReview: Boolean,
        overrideLocation: Location?,
        checkInMode: CheckInMode
    ): Single<Attendance> {
        return locationManager.getLastLocationOrEmpty()
            .flatMap {
                val location = if (it == Constants.EMPTY_LOCATION) null else it
                meetingsService.checkIn(
                    meetingId,
                    photoUrl = photoUrl,
                    lat = location?.latitude,
                    lng = location?.longitude,
                    needsLocationReview = needsLocationReview,
                    checkInMode = checkInMode
                )
            }
            .doOnSuccess {
                val attendance = it
                attendance.overriddenLocation = overrideLocation
                attendance.checkInMode = checkInMode
                localCheckInManager.checkIn(attendance)
            }
    }

    override fun checkOut(
        attendanceId: String,
        notes: String?,
        rating: Int?,
        biometricVerificationType: BiometricVerificationType
    ): Completable {
        val checkInMode = localCheckInManager.getCheckedIn()?.checkInMode ?: CheckInMode.IN_PERSON
        return locationManager.getLastLocationOrEmpty()
            .flatMap { location ->
                meetingsService.addMeetingFeedback(attendanceId, notes, rating)
                Single.just(location)
            }
            .flatMapCompletable {
                val location = if (it == Constants.EMPTY_LOCATION) null else it
                meetingsService.checkOut(
                    attendanceId,
                    biometricVerificationType = biometricVerificationType.name,
                    lat = location?.latitude,
                    lng = location?.longitude,
                    checkInMode = checkInMode
                )
            }
            .andThen(localCheckInManager.checkOut())
    }

    override fun checkOut(
        attendanceId: String,
        notes: String?,
        rating: Int?,
        photoUrl: String
    ): Completable {
        val checkInMode = localCheckInManager.getCheckedIn()?.checkInMode ?: CheckInMode.IN_PERSON
        return locationManager.getLastLocationOrEmpty()
            .flatMap { location ->
                meetingsService.addMeetingFeedback(attendanceId, notes, rating)
                Single.just(location)
            }
            .flatMapCompletable {
                val location = if (it == Constants.EMPTY_LOCATION) null else it
                meetingsService.checkOut(
                    attendanceId,
                    photoUrl = photoUrl,
                    lat = location?.latitude,
                    lng = location?.longitude,
                    checkInMode = checkInMode
                )
            }
            .andThen(localCheckInManager.checkOut())
    }

    override fun checkOut(attendanceId: String): Completable {
        val checkInMode = localCheckInManager.getCheckedIn()?.checkInMode ?: CheckInMode.IN_PERSON
        return locationManager.getLastLocationOrEmpty()
            .flatMapCompletable {
                val location = if (it == Constants.EMPTY_LOCATION) null else it
                meetingsService.checkOut(
                    attendanceId,
                    lat = location?.latitude,
                    lng = location?.longitude,
                    checkInMode = checkInMode
                )
            }
            .andThen(localCheckInManager.checkOut())
    }

    override fun addMeetingNotes(attendanceId: String, notes: String?): Completable {
        return meetingsService.addMeetingFeedback(attendanceId, notes)
    }

    override fun isCheckedIn(meetingId: String): Boolean {
        return localCheckInManager.isCheckedIn(meetingId)
    }

    override fun isCheckedIn(): Boolean {
        return localCheckInManager.isCheckedIn()
    }

    override fun getCheckedIn(): Attendance? {
        return localCheckInManager.getCheckedIn()
    }

    override fun isFavorite(meetingId: String): Single<Boolean> {
        return meetingsService.getFavoriteMeetings()
            .map { meetings ->
                meetings.any { it.id == meetingId }
            }
    }

    override fun createMeeting(
        name: String,
        program: String,
        startTime: String,
        endTime: String,
        street: String,
        city: String,
        state: String,
        zip: String,
        latLng: LatLng,
        orgOnly: Boolean?
    ):
        Single<String> {
        return meetingsService.createMeeting(
            name, program, startTime, endTime, street, city, state,
            zip, latLng, orgOnly
        )
    }

    override fun automaticCheckoutEventStream(): Observable<Unit> = automaticCheckoutSubject

    override fun publishAutomaticCheckout() {
        automaticCheckoutSubject.onNext(Unit)
    }
}
