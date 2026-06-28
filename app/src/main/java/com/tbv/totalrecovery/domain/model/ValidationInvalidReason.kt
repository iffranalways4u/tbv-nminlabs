package com.tbv.totalrecovery.domain.model

import androidx.annotation.StringRes
import com.tbv.totalrecovery.R

enum class ValidationInvalidReason(@StringRes val text: Int) {
    LEFT_EARLY(R.string.status_reason_left_early),
    ARRIVED_LATE(R.string.status_reason_arrived_late),
    NO_BIOMETRICS_CHECKIN(R.string.status_reason_no_biometrics_check_in),
    NO_BIOMETRICS_CHECKOUT(R.string.status_reason_no_biometrics_check_out),
    NO_LOCATION_CHECKIN(R.string.status_reason_no_location_check_in),
    NO_LOCATION_CHECKOUT(R.string.status_reason_no_location_check_out),
    DURATION_TOO_SHORT(R.string.status_reason_duration_too_short),
    INVALID_LOCATION_CHECKIN(R.string.status_reason_invalid_location_check_in),
    INVALID_LOCATION_CHECKOUT(R.string.status_reason_invalid_location_check_out),
    UNKNOWN(R.string.status_reason_invalid);

    companion object {
        fun fromString(name: String): ValidationInvalidReason {
            return ValidationInvalidReason.values().find { it.name == name } ?: ValidationInvalidReason.UNKNOWN
        }
    }
}
