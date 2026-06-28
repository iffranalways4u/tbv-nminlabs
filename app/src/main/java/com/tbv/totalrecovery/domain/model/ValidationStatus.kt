package com.tbv.totalrecovery.domain.model

import androidx.annotation.ColorRes
import androidx.annotation.StringRes
import com.tbv.totalrecovery.R

enum class ValidationStatus(@StringRes val text: Int, @ColorRes val color: Int) {
    VERIFIED(R.string.status_title_verified, R.color.aquamarine),
    UNVERIFIED(R.string.status_title_unverified, R.color.red_indian),
    PENDING(R.string.status_title_pending, R.color.red_indian);

    companion object {
        fun fromString(name: String): ValidationStatus {
            return ValidationStatus.values().find { it.name == name } ?: ValidationStatus.UNVERIFIED
        }
    }
}
