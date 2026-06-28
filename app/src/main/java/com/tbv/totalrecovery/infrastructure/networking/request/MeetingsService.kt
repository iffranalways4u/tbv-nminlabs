package com.tbv.totalrecovery.infrastructure.networking.request

import com.google.android.gms.maps.model.LatLng
import com.tbv.totalrecovery.domain.model.Attendance
import com.tbv.totalrecovery.domain.model.CheckInMode
import com.tbv.totalrecovery.domain.model.DayOfWeek
import com.tbv.totalrecovery.domain.model.DistanceFilter
import com.tbv.totalrecovery.domain.model.Meeting
import com.tbv.totalrecovery.domain.model.Program
import com.tbv.totalrecovery.domain.model.TimeOfDay
import com.tbv.totalrecovery.domain.model.ValidationStatus
import io.reactivex.Completable
import io.reactivex.Single
import org.threeten.bp.LocalDateTime

interface MeetingsService {
    fun getFavoriteMeetings(): Single<List<Meeting>>
    fun getPastMeetings(statuses: List<ValidationStatus>): Single<List<Attendance>>
    fun getAttendanceByDate(
        startDate: LocalDateTime,
        endDate: LocalDateTime,
        statuses: List<ValidationStatus>
    ): Single<List<Attendance>>
    fun addMeeting(meetingId: String): Single<Meeting>
    fun removeMeeting(meetingId: String): Completable
    fun getNearbyMeetings(
        programs: List<Program>,
        dayOfWeek: DayOfWeek,
        timeOfDay: TimeOfDay,
        distance: DistanceFilter,
        virtualOnly: Boolean,
        timezoneOffset: Int,
        lat: Double?,
        lng: Double?,
        limit: Int? = null
    ): Single<List<Meeting>>

    fun getMeetingById(meetingId: String): Single<Meeting>

    fun checkIn(
        meetingId: String,
        biometricVerificationType: String? = null,
        photoUrl: String? = null,
        lat: Double?,
        lng: Double?,
        needsLocationReview: Boolean,
        checkInMode: CheckInMode
    ): Single<Attendance>

    fun checkOut(
        attendanceId: String,
        biometricVerificationType: String? = null,
        photoUrl: String? = null,
        lat: Double?,
        lng: Double?,
        checkInMode: CheckInMode
    ): Completable

    fun addMeetingFeedback(attendanceId: String, notes: String?, rating: Int? = null): Completable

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
}
