package com.tbv.totalrecovery.domain.dto

import android.os.Parcelable
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
//import kotlinx.android.parcel.Parcelize
import kotlinx.parcelize.Parcelize

@Parcelize
data class LandingScreen(
    @DrawableRes val image: Int,
    @StringRes val title: Int,
    @StringRes val description: Int
) : Parcelable
