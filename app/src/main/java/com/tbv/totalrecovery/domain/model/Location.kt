package com.tbv.totalrecovery.domain.model

import android.os.Parcelable
import com.google.android.gms.maps.model.LatLng
import kotlinx.android.parcel.IgnoredOnParcel
import kotlinx.android.parcel.Parcelize

@Parcelize
data class Location(val lat: Double, val lng: Double, val radius: Double, var distance: Double? = null) : Parcelable {
    @IgnoredOnParcel val latLng: LatLng = LatLng(lat, lng)
}
