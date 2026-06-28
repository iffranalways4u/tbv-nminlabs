package com.tbv.totalrecovery.domain.model

import android.os.Parcelable
import kotlinx.android.parcel.Parcelize
import org.threeten.bp.LocalDateTime

@Parcelize
data class Attendance(
    val id: String,
    val checkInDate: LocalDateTime,
    val meeting: Meeting,
    val notes: String?,
    val rating: Int?,
    val validation: Validation,
    var overriddenLocation: Location? = null,
    var checkInMode: CheckInMode = CheckInMode.IN_PERSON
) : Parcelable {

    val location: Location
        get() {
            return overriddenLocation ?: meeting.location
        }
}
