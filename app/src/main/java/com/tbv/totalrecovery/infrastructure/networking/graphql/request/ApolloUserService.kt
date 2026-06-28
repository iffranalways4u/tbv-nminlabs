package com.tbv.totalrecovery.infrastructure.networking.graphql.request

import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.exception.ApolloException
import com.apollographql.apollo.rx2.Rx2Apollo
import com.tbv.totalrecovery.domain.model.Address
import com.tbv.totalrecovery.domain.model.User
import com.tbv.totalrecovery.infrastructure.networking.graphql.request.type.AddressInput
import com.tbv.totalrecovery.infrastructure.networking.graphql.request.type.SobrietyDateType
import com.tbv.totalrecovery.infrastructure.networking.graphql.request.type.UserUpdateInput
import com.tbv.totalrecovery.infrastructure.networking.request.UserService
import io.reactivex.Completable
import io.reactivex.Single
import io.reactivex.schedulers.Schedulers
import org.threeten.bp.LocalDate
import org.threeten.bp.ZoneId
import org.threeten.bp.ZoneOffset
import timber.log.Timber

class ApolloUserService(private val apolloClient: ApolloClient) : UserService {

    override fun getUser(): Single<User> {
        val query = UserQuery.builder().build()
        return Rx2Apollo.from(apolloClient.query(query))
            .singleOrError()
            .flatMap { response ->
                if (response.errors()?.isNotEmpty() == true) {
                    val message = response.errors()?.first()?.customAttributes()!!["code"].toString()
                    Timber.w(message)
                    return@flatMap Single.error<User>(ApolloException(message))
                }

                val user = response.data()?.me()
                val weeklyAttendance = user?.weeklyAttendanceCountByStatus
                val attendance = listOf(
                    weekdayAttendnace(
                        weeklyAttendance?.mon?.pendingCount ?: 0,
                        weeklyAttendance?.mon?.verifiedCount ?: 0,
                        weeklyAttendance?.mon?.unverifiedCount ?: 0
                    ),
                    weekdayAttendnace(
                        weeklyAttendance?.tue?.pendingCount ?: 0,
                        weeklyAttendance?.tue?.verifiedCount ?: 0,
                        weeklyAttendance?.tue?.unverifiedCount ?: 0
                    ),
                    weekdayAttendnace(
                        weeklyAttendance?.wed?.pendingCount ?: 0,
                        weeklyAttendance?.wed?.verifiedCount ?: 0,
                        weeklyAttendance?.wed?.unverifiedCount ?: 0
                    ),
                    weekdayAttendnace(
                        weeklyAttendance?.thu?.pendingCount ?: 0,
                        weeklyAttendance?.thu?.verifiedCount ?: 0,
                        weeklyAttendance?.thu?.unverifiedCount ?: 0
                    ),
                    weekdayAttendnace(
                        weeklyAttendance?.fri?.pendingCount ?: 0,
                        weeklyAttendance?.fri?.verifiedCount ?: 0,
                        weeklyAttendance?.fri?.unverifiedCount ?: 0
                    ),
                    weekdayAttendnace(
                        weeklyAttendance?.sat?.pendingCount ?: 0,
                        weeklyAttendance?.sat?.verifiedCount ?: 0,
                        weeklyAttendance?.sat?.unverifiedCount ?: 0
                    ),
                    weekdayAttendnace(
                        weeklyAttendance?.sun?.pendingCount ?: 0,
                        weeklyAttendance?.sun?.verifiedCount ?: 0,
                        weeklyAttendance?.sun?.unverifiedCount ?: 0
                    )
                )

                Single.just(
                    User(
                        user?.firstName?.capitalize() ?: "",
                        user?.lastName?.capitalize() ?: "",
                        user?.phone ?: "",
                        user?.photoUrl,
                        Address(
                            user?.address?.street ?: "",
                            user?.address?.city ?: "",
                            user?.address?.state ?: "",
                            user?.address?.postalCode ?: ""
                        ),
                        user?.sobrietyDate?.atZone(ZoneId.systemDefault())?.withZoneSameInstant(ZoneOffset.UTC)
                            ?.toLocalDate() /* Convert to UTC Date */,
                        user?.sobrietyDateType,
                        user?.daysSober ?: 0,
                        user?.unverifiedMeetings ?: 0,
                        user?.meetingsAttended ?: 0,
                        user?.meetingsRequiredPerMonth ?: 0,
                        attendance,
                        user?.organization?.name,
                        user?.organization?.logoUrl
                    )
                )
            }
            .subscribeOn(Schedulers.io())
    }

    private fun weekdayAttendnace(pending: Int, verified: Int, unverified: Int): User.WeekdayAttendance {
        if (verified > 1) {
            return User.WeekdayAttendance.EXCEEDED
        } else if (verified > 0) {
            return User.WeekdayAttendance.VERIFIED
        } else if (pending > 0) {
            return User.WeekdayAttendance.PENDING
        } else if (unverified > 0) {
            return User.WeekdayAttendance.UNVERIFIED
        } else {
            return User.WeekdayAttendance.EMPTY
        }
    }

    override fun updateBasicInfo(
        firstName: String,
        lastName: String,
        phone: String,
        street: String,
        city: String,
        state: String,
        zip: String
    ): Completable {
        val address = AddressInput.builder()
            .street(street)
            .city(city)
            .state(state)
            .postalCode(zip)
            .build()

        val mutation = UpdateUserMutation(
            UserUpdateInput.builder()
                .firstName(firstName)
                .lastName(lastName)
                .phone(phone)
                .address(address)
                .build()
        )

        return Rx2Apollo.from(apolloClient.mutate(mutation))
            .flatMapCompletable { response ->
                if (response.hasErrors()) {
                    Completable.error(ApolloException(response.errors()?.first()?.message() ?: ""))
                } else {
                    Completable.complete()
                }
            }
            .subscribeOn(Schedulers.io())
    }

    override fun updateSobrietyBirthday(date: LocalDate, dateType: SobrietyDateType): Completable {
        val mutation = UpdateUserMutation(
            UserUpdateInput.builder()
                .sobrietyDate(date.atStartOfDay())
                .sobrietyDateType(dateType)
                .build()
        )
        return Rx2Apollo.from(apolloClient.mutate(mutation))
            .flatMapCompletable { response ->
                if (response.hasErrors()) {
                    Completable.error(ApolloException(response.errors()?.first()?.message() ?: ""))
                } else {
                    Completable.complete()
                }
            }
            .subscribeOn(Schedulers.io())
    }

    override fun updatePhotoUrl(photoUrl: String): Single<String> {
        val mutation = UpdateUserMutation(UserUpdateInput.builder().photoUrl(photoUrl).build())
        return Rx2Apollo.from(apolloClient.mutate(mutation))
            .singleOrError()
            .flatMap { response ->
                if (response.errors()?.isNotEmpty() == true) {
                    val message = response.errors()?.first()?.customAttributes()!!["code"].toString()
                    Timber.w(message)
                    return@flatMap Single.error<String>(ApolloException(message))
                }

                Single.just(response.data()?.updateUser()?.photoUrl ?: "")
            }
            .subscribeOn(Schedulers.io())
    }

    override fun updateEmail(newEmail: String): Completable {
        val mutation = UpdateUserMutation(UserUpdateInput.builder().email(newEmail).build())
        return Rx2Apollo.from(apolloClient.mutate(mutation))
            .flatMapCompletable { response ->
                if (response.hasErrors()) {
                    Completable.error(ApolloException(response.errors()?.first()?.message() ?: ""))
                } else {
                    Completable.complete()
                }
            }
            .subscribeOn(Schedulers.io())
    }
}
