package com.tbv.totalrecovery.infrastructure.networking.graphql.request

import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.exception.ApolloException
import com.apollographql.apollo.rx2.Rx2Apollo
import com.google.android.gms.maps.model.LatLng
import com.tbv.totalrecovery.domain.model.Address
import com.tbv.totalrecovery.domain.model.Attendance
import com.tbv.totalrecovery.domain.model.CheckInMode
import com.tbv.totalrecovery.domain.model.DayOfWeek
import com.tbv.totalrecovery.domain.model.DistanceFilter
import com.tbv.totalrecovery.domain.model.Location
import com.tbv.totalrecovery.domain.model.Meeting
import com.tbv.totalrecovery.domain.model.Program
import com.tbv.totalrecovery.domain.model.TimeOfDay
import com.tbv.totalrecovery.domain.model.Validation
import com.tbv.totalrecovery.domain.model.ValidationInvalidReason
import com.tbv.totalrecovery.domain.model.ValidationStatus
import com.tbv.totalrecovery.domain.util.BatteryUtil
import com.tbv.totalrecovery.infrastructure.networking.graphql.request.type.AddressInput
import com.tbv.totalrecovery.infrastructure.networking.graphql.request.type.AttendanceDateInput
import com.tbv.totalrecovery.infrastructure.networking.graphql.request.type.AttendanceValidationStatus
import com.tbv.totalrecovery.infrastructure.networking.graphql.request.type.CheckInMeetingInput
import com.tbv.totalrecovery.infrastructure.networking.graphql.request.type.CheckOutMeetingInput
import com.tbv.totalrecovery.infrastructure.networking.graphql.request.type.LocationInput
import com.tbv.totalrecovery.infrastructure.networking.graphql.request.type.MeetingCreateInput
import com.tbv.totalrecovery.infrastructure.networking.graphql.request.type.MeetingFeedbackInput
import com.tbv.totalrecovery.infrastructure.networking.graphql.request.type.MeetingIdInput
import com.tbv.totalrecovery.infrastructure.networking.graphql.request.type.NearbyMeetingsInput
import com.tbv.totalrecovery.infrastructure.networking.graphql.request.type.PastAttendanceInput
import com.tbv.totalrecovery.infrastructure.networking.graphql.request.type.UserMeetingAddInput
import com.tbv.totalrecovery.infrastructure.networking.graphql.request.type.UserMeetingRemoveInput
import com.tbv.totalrecovery.infrastructure.networking.request.MeetingsService
import io.reactivex.Completable
import io.reactivex.Single
import io.reactivex.schedulers.Schedulers
import org.threeten.bp.Duration
import org.threeten.bp.LocalDateTime
import timber.log.Timber
import java.util.Calendar
import com.tbv.totalrecovery.infrastructure.networking.graphql.request.type.DayOfWeek as ApolloDayOfWeek
import com.tbv.totalrecovery.infrastructure.networking.graphql.request.type.Program as ApolloProgram
import com.tbv.totalrecovery.infrastructure.networking.graphql.request.type.TimeOfDay as ApolloTimeOfDay

class ApolloMeetingsService(private val apolloClient: ApolloClient) : MeetingsService {

    override fun getFavoriteMeetings(): Single<List<Meeting>> {
        val query = UpcomingMeetingsQuery.builder().build()

        return Rx2Apollo.from(apolloClient.query(query))
            .singleOrError()
            .flatMap { response ->
                if (response.errors?.isNotEmpty() == true) {
                    val message = response.errors?.first()?.customAttributes!!["code"].toString()
                    Timber.w(message)
                    return@flatMap Single.error<List<Meeting>>(ApolloException(message))
                }

                val meetings = response.data?.upcomingMeetings?.map {
                    Meeting(
                        it.id,
                        it.name,
                        Address(
                            it.address.street ?: "",
                            it.address.city ?: "",
                            it.address.state ?: "",
                            it.address.postalCode ?: ""
                        ),
                        it.nextMeeting,
                        it.timeZoneId,
                        Duration.ofMinutes(it.durationMinutes.toLong()),
                        Location(it.location.lat, it.location.lng, it.location.radius),
                        Program.fromString(it.program.name),
                        it.allowsVirtual,
                        it.virtualUrl(),
                        it.meetingPassword(),
                        it.isDemoMeeting() ?: false,
                        it.temporarilySuspended,
                        it.notes
                    )
                }

                Single.just(meetings ?: listOf())
            }
            .subscribeOn(Schedulers.io())
    }

    override fun getPastMeetings(statuses: List<ValidationStatus>): Single<List<Attendance>> {
        val query = PastMeetingsQuery(
            PastAttendanceInput.builder()
                .validationStatuses(statuses.map { AttendanceValidationStatus.valueOf(it.name) })
                .build()
        )
        return Rx2Apollo.from(apolloClient.query(query))
            .singleOrError()
            .flatMap { response ->
                if (response.errors?.isNotEmpty() == true) {
                    val message = response.errors?.first()?.customAttributes!!["code"].toString()
                    Timber.w(message)
                    return@flatMap Single.error<List<Attendance>>(ApolloException(message))
                }

                val attendance = response.data?.pastAttendance?.map { attendance ->
                    val apolloMeeting = attendance.meeting
                    val meeting = Meeting(
                        apolloMeeting.id,
                        apolloMeeting.name,
                        Address(
                            apolloMeeting.address.street ?: "",
                            apolloMeeting.address.city ?: "",
                            apolloMeeting.address.state ?: "",
                            apolloMeeting.address.postalCode ?: ""
                        ),
                        apolloMeeting.nextMeeting,
                        apolloMeeting.timeZoneId,
                        Duration.ofMinutes(apolloMeeting.durationMinutes.toLong()),
                        Location(apolloMeeting.location.lat, apolloMeeting.location.lng, apolloMeeting.location.radius),
                        Program.fromString(apolloMeeting.program.name),
                        apolloMeeting.allowsVirtual,
                        apolloMeeting.virtualUrl(),
                        apolloMeeting.meetingPassword(),
                        apolloMeeting.isDemoMeeting() ?: false,
                        apolloMeeting.temporarilySuspended,
                        apolloMeeting.notes
                    )

                    val validation = Validation(
                        ValidationStatus.fromString(attendance.validation.status.name),
                        attendance.validation.invalidReasons.map { ValidationInvalidReason.fromString(it.name) }
                    )

                    Attendance(
                        attendance.id, attendance.checkIn, meeting, attendance.notes, attendance.rating,
                        validation
                    )
                }

                Single.just(attendance ?: listOf())
            }
            .subscribeOn(Schedulers.io())
    }

    override fun getAttendanceByDate(
        startDate: LocalDateTime,
        endDate: LocalDateTime,
        statuses: List<ValidationStatus>
    ): Single<List<Attendance>> {
        val query = AttendanceByDateQuery(
            AttendanceDateInput.builder()
                .startDate(startDate)
                .endDate(endDate)
                .validationStatuses(statuses.map { AttendanceValidationStatus.valueOf(it.name) })
                .build()
        )

        return Rx2Apollo.from(apolloClient.query(query))
            .singleOrError()
            .flatMap { response ->
                if (response.errors?.isNotEmpty() == true) {
                    val message = response.errors?.first()?.customAttributes!!["code"].toString()
                    Timber.w(message)
                    return@flatMap Single.error<List<Attendance>>(ApolloException(message))
                }

                val attendance = response.data?.attendanceByDate?.map { attendance ->
                    val apolloMeeting = attendance.meeting
                    val meeting = Meeting(
                        apolloMeeting.id,
                        apolloMeeting.name,
                        Address(
                            apolloMeeting.address.street ?: "",
                            apolloMeeting.address.city ?: "",
                            apolloMeeting.address.state ?: "",
                            apolloMeeting.address.postalCode ?: ""
                        ),
                        apolloMeeting.nextMeeting,
                        apolloMeeting.timeZoneId,
                        Duration.ofMinutes(apolloMeeting.durationMinutes.toLong()),
                        Location(apolloMeeting.location.lat, apolloMeeting.location.lng, apolloMeeting.location.radius),
                        Program.fromString(apolloMeeting.program.name),
                        apolloMeeting.allowsVirtual,
                        apolloMeeting.virtualUrl(),
                        apolloMeeting.meetingPassword(),
                        apolloMeeting.isDemoMeeting() ?: false,
                        apolloMeeting.temporarilySuspended,
                        apolloMeeting.notes
                    )

                    val validation = Validation(
                        ValidationStatus.fromString(attendance.validation.status.name),
                        attendance.validation.invalidReasons.map { ValidationInvalidReason.fromString(it.name) }
                    )

                    Attendance(
                        attendance.id, attendance.checkIn, meeting, attendance.notes, attendance.rating,
                        validation
                    )
                }

                Single.just(attendance ?: listOf())
            }
            .subscribeOn(Schedulers.io())
    }

    override fun addMeeting(meetingId: String): Single<Meeting> {
        val mutation = AddMeetingMutation(
            UserMeetingAddInput.builder()
                .meetingId(meetingId)
                .build()
        )

        return Rx2Apollo.from(apolloClient.mutate(mutation))
            .singleOrError()
            .flatMap { response ->
                if (response.hasErrors()) {
                    // TODO Backend should return an specific error code if meeting is already added
                    val message = response.errors?.first()?.customAttributes!!["code"].toString()
                    Timber.w(message)
                    return@flatMap Single.error<AddMeetingMutation.Data>(ApolloException(message))
                }

                return@flatMap Single.just(response.data)
            }
            .flatMap { data ->
                val apolloMeeting = data.addUserMeeting!!

                val meeting = Meeting(
                    apolloMeeting.id,
                    apolloMeeting.name,
                    Address(
                        apolloMeeting.address.street ?: "",
                        apolloMeeting.address.city ?: "",
                        apolloMeeting.address.state ?: "",
                        apolloMeeting.address.postalCode ?: ""
                    ),
                    apolloMeeting.nextMeeting,
                    apolloMeeting.timeZoneId,
                    Duration.ofMinutes(apolloMeeting.durationMinutes.toLong()),
                    Location(apolloMeeting.location.lat, apolloMeeting.location.lng, apolloMeeting.location.radius),
                    Program.fromString(apolloMeeting.program.name),
                    apolloMeeting.allowsVirtual,
                    apolloMeeting.virtualUrl,
                    apolloMeeting.meetingPassword,
                    apolloMeeting.isDemoMeeting ?: false,
                    apolloMeeting.temporarilySuspended,
                    apolloMeeting.notes
                )

                Single.just(meeting)
            }
            .subscribeOn(Schedulers.io())
    }

    override fun removeMeeting(meetingId: String): Completable {
        val mutation = RemoveMeetingMutation(
            UserMeetingRemoveInput.builder()
                .meetingId(meetingId)
                .build()
        )

        return Rx2Apollo.from(apolloClient.mutate(mutation))
            .flatMapCompletable { response ->
                if (response.hasErrors()) {
                    Completable.error(ApolloException(response.errors?.first()?.message ?: ""))
                } else {
                    Completable.complete()
                }
            }
            .subscribeOn(Schedulers.io())
    }

    override fun getNearbyMeetings(
        programs: List<Program>,
        dayOfWeek: DayOfWeek,
        timeOfDay: TimeOfDay,
        distance: DistanceFilter,
        virtualOnly: Boolean,
        timezoneOffset: Int,
        lat: Double?,
        lng: Double?,
        limit: Int?
    ): Single<List<Meeting>> {
        val query = NearbyMeetingsQuery(
            NearbyMeetingsInput.builder()
                .program(programs.map { ApolloProgram.valueOf(it.name) })
                .days(if (dayOfWeek == DayOfWeek.ALL) listOf() else listOf(ApolloDayOfWeek.valueOf(dayOfWeek.name)))
                .times(if (timeOfDay == TimeOfDay.ALL) listOf() else listOf(ApolloTimeOfDay.valueOf(timeOfDay.name)))
                .distanceMi(distance.value)
                .onlyIncludesVirtual(virtualOnly)
                .timezoneOffset(timezoneOffset)
                .lat(lat)
                .lng(lng)
                .limit(limit)
                .offset(0)
                .build()
        )

        return Rx2Apollo.from(apolloClient.query(query))
            .singleOrError()
            .flatMap { response ->
                if (response.errors?.isNotEmpty() == true) {
                    val message = response.errors?.first()?.customAttributes!!["code"].toString()
                    Timber.w(message)
                    return@flatMap Single.error<List<Meeting>>(ApolloException(message))
                }

                val meetings = response.data?.nearbyMeetings?.map {
                    Meeting(
                        it.id,
                        it.name,
                        Address(
                            it.address.street ?: "",
                            it.address.city ?: "",
                            it.address.state ?: "",
                            it.address.postalCode ?: ""
                        ),
                        it.nextMeeting,
                        it.timeZoneId,
                        Duration.ofMinutes(it.durationMinutes.toLong()),
                        Location(it.location.lat, it.location.lng, it.location.radius),
                        Program.fromString(it.program.name),
                        it.allowsVirtual,
                        it.virtualUrl,
                        it.meetingPassword,
                        it.isDemoMeeting ?: false,
                        it.temporarilySuspended,
                        it.notes
                    )
                }

                Single.just(meetings ?: listOf())
            }
            .subscribeOn(Schedulers.io())
    }

    override fun getMeetingById(meetingId: String): Single<Meeting> {
        val input = MeetingIdInput.builder().id(meetingId).build()
        val query = MeetingDetailQuery(input)
        return Rx2Apollo.from(apolloClient.query(query))
            .singleOrError()
            .flatMap {
                val meeting = it.data?.meeting
                if (meeting != null) {
                    val meetingModel = Meeting(
                        meeting.id,
                        meeting.name,
                        Address(
                            meeting.address.street ?: "",
                            meeting.address.city ?: "",
                            meeting.address.state ?: "",
                            meeting.address.postalCode ?: ""
                        ),
                        meeting.nextMeeting,
                        meeting.timeZoneId,
                        Duration.ofMinutes(meeting.durationMinutes.toLong()),
                        Location(meeting.location.lat, meeting.location.lng, meeting.location.radius),
                        Program.fromString(meeting.program.name),
                        meeting.allowsVirtual,
                        meeting.virtualUrl,
                        meeting.meetingPassword,
                        meeting.isDemoMeeting ?: false,
                        meeting.temporarilySuspended,
                        meeting.notes
                    )

                    Single.just(meetingModel)
                } else {
                    Single.error(Exception("Meeting not found"))
                }
            }
    }

    override fun checkIn(
        meetingId: String,
        biometricVerificationType: String?,
        photoUrl: String?,
        lat: Double?,
        lng: Double?,
        needsLocationReview: Boolean,
        checkInMode: CheckInMode
    ): Single<Attendance> {
        val battery = BatteryUtil.getBatteryLevel().toString()
        val mutation = CheckInMutation(
            CheckInMeetingInput.builder()
                .meetingId(meetingId)
                .biometricVerificationType(biometricVerificationType)
                .photoUrl(photoUrl)
                .lat(lat)
                .lng(lng)
                .needsLocationReview(needsLocationReview)
                .checkInBatteryLevel(battery)
                .isVirtual(checkInMode == CheckInMode.VIRTUAL)
                .build()
        )

        return Rx2Apollo.from(apolloClient.mutate(mutation))
            .singleOrError()
            .flatMap { response ->
                if (response.hasErrors()) {
                    val message = response.errors?.first()?.customAttributes!!["code"].toString()
                    Timber.w(message)
                    return@flatMap Single.error<CheckInMutation.Data>(ApolloException(message))
                }

                return@flatMap Single.just(response.data)
            }
            .flatMap { data ->
                val apolloAttendance = data.checkIn
                val apolloMeeting = data.checkIn.meeting

                val meeting = Meeting(
                    apolloMeeting.id,
                    apolloMeeting.name,
                    Address(
                        apolloMeeting.address.street ?: "",
                        apolloMeeting.address.city ?: "",
                        apolloMeeting.address.state ?: "",
                        apolloMeeting.address.postalCode ?: ""
                    ),
                    apolloMeeting.nextMeeting,
                    apolloMeeting.timeZoneId,
                    Duration.ofMinutes(apolloMeeting.durationMinutes.toLong()),
                    Location(apolloMeeting.location.lat, apolloMeeting.location.lng, apolloMeeting.location.radius),
                    Program.fromString(apolloMeeting.program.name),
                    apolloMeeting.allowsVirtual,
                    apolloMeeting.virtualUrl,
                    apolloMeeting.meetingPassword,
                    apolloMeeting.isDemoMeeting ?: false,
                    apolloMeeting.temporarilySuspended,
                    apolloMeeting.notes
                )

                val validation = Validation(
                    ValidationStatus.fromString(apolloAttendance.validation.status.name),
                    apolloAttendance.validation.invalidReasons.map { ValidationInvalidReason.fromString(it.name) }
                )

                Single.just(Attendance(apolloAttendance.id, apolloAttendance.checkIn, meeting, null, null, validation))
            }
            .subscribeOn(Schedulers.io())
    }

    override fun checkOut(
        attendanceId: String,
        biometricVerificationType: String?,
        photoUrl: String?,
        lat: Double?,
        lng: Double?,
        checkInMode: CheckInMode
    ): Completable {
        val mutation = CheckOutMutation(
            CheckOutMeetingInput.builder()
                .attendanceId(attendanceId)
                .biometricVerificationType(biometricVerificationType)
                .photoUrl(photoUrl)
                .lat(lat)
                .lng(lng)
                .isVirtual(checkInMode == CheckInMode.VIRTUAL)
                .build()
        )
        return Rx2Apollo.from(apolloClient.mutate(mutation))
            .flatMapCompletable { response ->
                if (response.hasErrors()) {
                    Completable.error(ApolloException(response.errors?.first()?.message ?: ""))
                } else {
                    Completable.complete()
                }
            }
            .subscribeOn(Schedulers.io())
    }

    override fun addMeetingFeedback(attendanceId: String, notes: String?, rating: Int?): Completable {
        if (notes.isNullOrEmpty() && rating == null) {
            // Nothing to update, GraphQL will throw an error
            return Completable.complete()
        }

        val mutation = AddMeetingFeedbackMutation(
            MeetingFeedbackInput.builder().apply {
                attendanceId(attendanceId)
                if (!notes.isNullOrEmpty()) notes(notes)
                rating?.let { rating(it) }
            }.build()
        )

        return Rx2Apollo.from(apolloClient.mutate(mutation))
            .flatMapCompletable { response ->
                if (response.hasErrors()) {
                    Completable.error(ApolloException(response.errors?.first()?.message ?: ""))
                } else {
                    Completable.complete()
                }
            }
            .subscribeOn(Schedulers.io())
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
        val address = AddressInput.builder()
            .street(street)
            .city(city)
            .state(state)
            .postalCode(zip)
            .build()
        val location = LocationInput.builder()
            .lat(latLng.latitude)
            .lng(latLng.longitude)
            .build()

        val calendar = Calendar.getInstance()
        val day = calendar.get(Calendar.DAY_OF_WEEK) - 1

        val create = MeetingCreateInput.builder()
            .name(name)
            .type(program)
            .weekDay(day)
            .startTime(startTime)
            .endTime(endTime)
            .address(address)
            .location(location)
            .isOrgMeeting(orgOnly)
            .build()

        val mutation = CreateMeetingMutation(create)

        return Rx2Apollo.from(apolloClient.mutate(mutation))
            .singleOrError()
            .flatMap {
                if (it.hasErrors()) {
                    Single.error(ApolloException(it.errors?.first()?.message ?: ""))
                } else {
                    Single.just(it.data?.createMeeting?.id ?: "")
                }
            }
    }
}
