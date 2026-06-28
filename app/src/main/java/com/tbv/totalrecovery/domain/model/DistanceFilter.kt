package com.tbv.totalrecovery.domain.model

import androidx.annotation.StringRes
import com.tbv.totalrecovery.R

enum class DistanceFilter(@StringRes val text: Int, val value: Int) {
    ONE(R.string.distance_1, 1),
    FIVE(R.string.distance_5, 5),
    TEN(R.string.distance_10, 10);

    companion object {
        fun list(): List<DistanceFilter> {
            return DistanceFilter.values().toList()
        }
    }
}
