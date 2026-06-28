package com.tbv.totalrecovery.infrastructure.networking.request

import com.tbv.totalrecovery.domain.model.User
import com.tbv.totalrecovery.infrastructure.networking.graphql.request.type.SobrietyDateType
import io.reactivex.Completable
import io.reactivex.Single
import org.threeten.bp.LocalDate

interface UserService {
    fun getUser(): Single<User>
    fun updateSobrietyBirthday(date: LocalDate, dateType: SobrietyDateType): Completable
    fun updatePhotoUrl(photoUrl: String): Single<String>
    fun updateEmail(newEmail: String): Completable
    fun updateBasicInfo(
        firstName: String,
        lastName: String,
        phone: String,
        street: String,
        city: String,
        state: String,
        zip: String
    ): Completable
}
