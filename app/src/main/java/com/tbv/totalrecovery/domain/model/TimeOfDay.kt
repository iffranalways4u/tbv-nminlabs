package com.tbv.totalrecovery.domain.model

import androidx.annotation.StringRes
import com.tbv.totalrecovery.R

enum class TimeOfDay(@StringRes val text: Int) {
    MORNING(R.string.morning),
    AFTERNOON(R.string.afternoon),
    EVENING(R.string.evening),
    ALL(R.string.filters_all);

    companion object {
        fun list(): List<TimeOfDay> {
            return TimeOfDay.values().toList()
        }
    }
}
