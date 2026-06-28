package com.tbv.totalrecovery.infrastructure.manager.interfaces

import android.location.Address
import com.google.android.gms.maps.model.LatLng
import io.reactivex.Observable
import io.reactivex.Single

interface LocationManager {
    fun startLocationUpdates(): Observable<LatLng>
    fun getLastLocation(): Single<LatLng>
    fun getLastLocationOrEmpty(): Single<LatLng>
    fun distanceBetween(startLatLng: LatLng, endLatLng: LatLng, unit: DistanceUnit): Double
    fun getLocationFromName(locationName: String): Single<LatLng>
    fun getAddressFromLocation(location: LatLng): Single<Address>

    enum class DistanceUnit(val multiplier: Double) {
        METERS(1.0),
        MILES(0.000621371),
        FEET(3.28084)
    }

    fun formatDistance(distanceInMeters: Double): String
}
