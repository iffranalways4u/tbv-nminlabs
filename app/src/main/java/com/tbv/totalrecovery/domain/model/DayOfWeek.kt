package com.tbv.totalrecovery.domain.model

import androidx.annotation.StringRes
import com.tbv.totalrecovery.R

enum class DayOfWeek(@StringRes val text: Int) {
    MON(R.string.monday),
    TUE(R.string.tuesday),
    WED(R.string.wednesday),
    THU(R.string.thursday),
    FRI(R.string.friday),
    SAT(R.string.saturday),
    SUN(R.string.sunday),
    ALL(R.string.filters_all);

    companion object {
        fun list(): List<DayOfWeek> {
            return DayOfWeek.values().toList()
        }
    }
}
