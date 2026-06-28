package com.tbv.totalrecovery.domain.model

import android.os.Parcelable
import com.tbv.totalrecovery.R
import kotlinx.android.parcel.IgnoredOnParcel
import kotlinx.android.parcel.Parcelize

@Parcelize
data class Validation(
    private val status: ValidationStatus,
    private val invalidReasons: List<ValidationInvalidReason>
) : Parcelable {

    @IgnoredOnParcel val title = status.text
    @IgnoredOnParcel val titleColor = status.color
    @IgnoredOnParcel val reason = when (status) {
        ValidationStatus.VERIFIED -> R.string.status_reason_verified
        ValidationStatus.UNVERIFIED ->
            if (invalidReasons.isNotEmpty()) invalidReasons.first().text else R.string.status_reason_invalid
        ValidationStatus.PENDING -> R.string.status_reason_pending
    }
}
