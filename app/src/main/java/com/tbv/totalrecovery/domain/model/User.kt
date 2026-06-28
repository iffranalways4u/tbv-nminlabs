package com.tbv.totalrecovery.domain.model

import com.tbv.totalrecovery.infrastructure.networking.graphql.request.type.SobrietyDateType
import org.threeten.bp.LocalDate

data class User(
    val firstName: String,
    val lastName: String,
    val phone: String,
    val photoUrl: String?,
    val address: Address,
    val sobrietyDate: LocalDate?,
    val sobrietyDateType: SobrietyDateType?,
    val daysSober: Int,
    val unverifiedMeetings: Int,
    val meetingsAttended: Int,
    val meetingsRequiredPerMonth: Int,
    val weeklyAttendance: List<WeekdayAttendance>, /* 7 values from Monday to Sunday */
    val orgName: String?,
    val orgLogoUrl: String?
) {
    enum class WeekdayAttendance {
        EMPTY,
        UNVERIFIED,
        PENDING,
        VERIFIED,
        EXCEEDED
    }
}
