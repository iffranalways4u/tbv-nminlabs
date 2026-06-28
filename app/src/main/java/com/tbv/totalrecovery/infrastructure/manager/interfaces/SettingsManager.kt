package com.tbv.totalrecovery.infrastructure.manager.interfaces

import com.google.android.gms.location.LocationRequest
import io.reactivex.Completable

interface SettingsManager {
    fun checkLocationSettings(locationRequest: LocationRequest): Completable
}
