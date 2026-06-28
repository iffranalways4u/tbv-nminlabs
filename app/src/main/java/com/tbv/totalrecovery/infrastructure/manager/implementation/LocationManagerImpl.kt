package com.tbv.totalrecovery.infrastructure.manager.implementation

import android.annotation.SuppressLint
import android.app.Application
import android.location.Address
import android.location.Geocoder
import android.location.Location
import android.os.Looper
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.maps.model.LatLng
import com.tbv.totalrecovery.R
import com.tbv.totalrecovery.domain.exception.networking.NetworkException
import com.tbv.totalrecovery.domain.util.Configuration
import com.tbv.totalrecovery.domain.util.Constants
import com.tbv.totalrecovery.infrastructure.manager.interfaces.LocationManager
import com.tbv.totalrecovery.infrastructure.manager.interfaces.PermissionsManager
import com.tbv.totalrecovery.infrastructure.manager.interfaces.SettingsManager
import io.reactivex.Observable
import io.reactivex.Single
import io.reactivex.schedulers.Schedulers
import timber.log.Timber
import java.io.IOException
import java.lang.ref.WeakReference
import java.util.Locale

class LocationManagerImpl(
    private val locationClient: FusedLocationProviderClient,
    private val settingsManager: SettingsManager,
    private val permissionsManager: PermissionsManager,
    private val context: Application
) : LocationManager {

    private val locationRequest = LocationRequest().apply {
        interval = Configuration.LOCATION_UPDATES_INTERVAL
        fastestInterval = Configuration.LOCATION_UPDATES_FASTEST_INTERVAL
        priority = LocationRequest.PRIORITY_HIGH_ACCURACY
    }

    override fun getLastLocation(): Single<LatLng> {
        return startLocationUpdates().take(1).singleOrError()
    }

    override fun getLastLocationOrEmpty(): Single<LatLng> {
        return startLocationUpdates().take(1).singleOrError().onErrorReturn { Constants.EMPTY_LOCATION }
    }

    override fun startLocationUpdates(): Observable<LatLng> {
        return permissionsManager.checkLocationPermission(context)
            .andThen(settingsManager.checkLocationSettings(locationRequest))
            .andThen(requestLocationUpdates())
    }

    @SuppressLint("MissingPermission")
    private fun requestLocationUpdates(): Observable<LatLng> {
        return Observable.create<LatLng> { emitter ->
            val locationCallback = object : LocationCallback() {
                override fun onLocationResult(locationResult: LocationResult) {
                    val lastLocation = locationResult.lastLocation
                    if (lastLocation == null) {
                        Timber.w("Null Location")
                        emitter.onError(Throwable("Last Location is null"))
                        return
                    }

                    Timber.d("Last location - lat:${lastLocation.latitude} lng: ${lastLocation.longitude}")
                    if (!Configuration.IS_MOCK_LOCATION_ALLOWED && lastLocation.isFromMockProvider) {
                        Timber.w("Mock location not allowed")
                        emitter.onError(Throwable("Mock location not allowed"))
                        return
                    }

                    emitter.onNext(LatLng(lastLocation.latitude, lastLocation.longitude))
                }
            }

            val locationCallbackRef = LocationCallbackReference(locationCallback)
            locationClient.requestLocationUpdates(
                locationRequest,
                locationCallbackRef,
                Looper.getMainLooper()
            )
            emitter.setCancellable { locationClient.removeLocationUpdates(locationCallbackRef) }
        }
    }

    override fun distanceBetween(startLatLng: LatLng, endLatLng: LatLng, unit: LocationManager.DistanceUnit): Double {
        val distanceInMeters = FloatArray(1)
        Location.distanceBetween(
            startLatLng.latitude,
            startLatLng.longitude,
            endLatLng.latitude,
            endLatLng.longitude,
            distanceInMeters
        )

        return distanceInMeters[0] * unit.multiplier
    }

    override fun getLocationFromName(locationName: String): Single<LatLng> {
        return Single.create<LatLng> { emitter ->
            val geocoder = Geocoder(context, Locale.getDefault())
            var locations: List<Address> = emptyList()
            try {
                locations = geocoder.getFromLocationName(locationName, 1) ?: emptyList()
            } catch (ioException: IOException) {
                emitter.onError(NetworkException())
            }

            if (locations.isNotEmpty() && locations[0].hasLatitude() && locations[0].hasLongitude()) {
                emitter.onSuccess(LatLng(locations[0].latitude, locations[0].longitude))
            } else {
                emitter.onError(Exception("Location not found"))
            }
        }.subscribeOn(Schedulers.io())
    }

    override fun getAddressFromLocation(location: LatLng): Single<Address> {
        return Single.create<Address> { emitter ->
            val geocoder = Geocoder(context, Locale.getDefault())
            var addresses: List<Address> = emptyList()
            try {
                addresses = geocoder.getFromLocation(location.latitude, location.longitude, 1) ?: emptyList()
            } catch (ioException: IOException) {
                emitter.onError(NetworkException())
            }

            if (addresses.isNotEmpty() && addresses[0].hasLatitude() && addresses[0].hasLongitude()) {
                emitter.onSuccess(addresses[0])
            } else {
                emitter.onError(Exception("Location not found"))
            }
        }.subscribeOn(Schedulers.io())
    }

    override fun formatDistance(distanceInMeters: Double): String {
        val miles = distanceInMeters * LocationManager.DistanceUnit.MILES.multiplier
        return if (miles >= 0.1) {
            context.getString(R.string.meetings_miles, miles)
        } else {
            val feet = distanceInMeters * LocationManager.DistanceUnit.FEET.multiplier
            context.getString(R.string.meetings_feet, feet)
        }
    }

    /**
     * Location API has a memory leak, use a WeakReference to avoid that.
     * <p>
     * val locationCallbackRef = LocationCallbackReference(locationCallback)
     * locationClient.requestLocationUpdates(locationRequest, locationCallbackRef, null)
     */
    private class LocationCallbackReference(locationCallback: LocationCallback) : LocationCallback() {
        private val locationCallbackRef: WeakReference<LocationCallback> = WeakReference(locationCallback)

        override fun onLocationResult(locationResult: LocationResult) {
            super.onLocationResult(locationResult)
            locationCallbackRef.get()?.onLocationResult(locationResult)
        }
    }
}
