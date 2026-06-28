package com.tbv.totalrecovery.domain.model

import android.os.Parcelable
import kotlinx.android.parcel.Parcelize

@Parcelize
data class Address(val street: String, val city: String, val state: String, val postalCode: String) : Parcelable
