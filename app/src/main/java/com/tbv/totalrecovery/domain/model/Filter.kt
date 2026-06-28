package com.tbv.totalrecovery.domain.model

import android.os.Parcelable
import kotlinx.android.parcel.Parcelize

@Parcelize
data class Filter(
    val programs: List<Program>,
    val dayOfWeek: DayOfWeek,
    val timeOfDay: TimeOfDay,
    val distance: DistanceFilter,
    val virtualOnly: Boolean
) : Parcelable {
    companion object {
        val default = Filter(Program.list(), DayOfWeek.ALL, TimeOfDay.ALL, DistanceFilter.TEN, false)
    }
}
