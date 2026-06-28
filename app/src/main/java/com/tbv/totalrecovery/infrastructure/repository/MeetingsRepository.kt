package com.tbv.totalrecovery.infrastructure.repository

import com.google.android.gms.maps.model.LatLng
import com.tbv.totalrecovery.domain.model.Attendance
import com.tbv.totalrecovery.domain.model.BiometricVerificationType
import com.tbv.totalrecovery.domain.model.CheckInMode
import com.tbv.totalrecovery.domain.model.Filter
import com.tbv.totalrecovery.domain.model.Location
import com.tbv.totalrecovery.domain.model.Meeting
import io.reactivex.Completable
import io.reactivex.Maybe
import io.reactivex.Observable
import io.reactivex.Single

interface MeetingsRepository {
    fun getFavoriteMeetings(): Single<List<Meeting>>
    fun getPastMeetings(): Single<List<Attendance>>
    fun getVerifiedAttendedMeetings(): Single<List<Attendance>>
    fun addMeeting(meetingId: String): Single<Meeting>
    fun removeMeeting(meetingId: String): Completable
    fun getNearestMeeting(): Maybe<Meeting>
    fun getMeetingById(meetingId: String): Single<Meeting>
    fun getNearbyMeetings(
        filter: Filter,
        lat: Double? = null,
        lng: Double? = null,
        limit: Int? = null
    ): Single<List<Meeting>>

    fun checkIn(
        meetingId: String,
        biometricVerificationType: BiometricVerificationType,
        needsLocationReview: Boolean,
        overrideLocation: Location?,
        checkInMode: CheckInMode
    ): Single<Attendance>

    fun checkIn(
        meetingId: String,
        photoUrl: String,
        needsLocationReview: Boolean,
        overrideLocation: Location?,
        checkInMode: CheckInMode
    ): Single<Attendance>

    fun checkOut(
        attendanceId: String,
        notes: String?,
        rating: Int?,
        biometricVerificationType: BiometricVerificationType
    ): Completable

    fun checkOut(
        attendanceId: String,
        notes: String?,
        rating: Int?,
        photoUrl: String
    ): Completable

    fun checkOut(attendanceId: String): Completable

    fun addMeetingNotes(attendanceId: String, notes: String?): Completable

    fun isCheckedIn(meetingId: String): Boolean
    fun isCheckedIn(): Boolean
    fun getCheckedIn(): Attendance?
    fun isFavorite(meetingId: String): Single<Boolean>

    fun createMeeting(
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
    ): Single<String>

    fun automaticCheckoutEventStream(): Observable<Unit>
    fun publishAutomaticCheckout()
}
