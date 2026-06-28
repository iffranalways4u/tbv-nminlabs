package com.tbv.totalrecovery.domain.model

import android.os.Parcelable
import kotlinx.android.parcel.Parcelize
import org.threeten.bp.Duration
import org.threeten.bp.LocalDateTime

@Parcelize
data class Meeting(
    val id: String,
    val name: String,
    val address: Address,
    val nextMeeting: LocalDateTime,
    val timezoneId: String,
    val duration: Duration,
    val location: Location,
    val program: Program,
    val allowsVirtual: Boolean,
    val virtualUrl: String?,
    val virtualMeetingPassword: String?,
    val isDemoMeeting: Boolean,
    val temporarilySuspended: Boolean? = false,
    val notes: String? = null
) : Parcelable {

    val endDate: LocalDateTime
        get() = nextMeeting.plus(duration)
}
