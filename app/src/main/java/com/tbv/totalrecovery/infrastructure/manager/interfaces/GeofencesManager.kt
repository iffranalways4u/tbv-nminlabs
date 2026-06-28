package com.tbv.totalrecovery.infrastructure.manager.interfaces

import com.tbv.totalrecovery.domain.model.Geofence
import io.reactivex.Completable

interface GeofencesManager {
    fun addGeofence(geofence: Geofence, transitionType: TransitionType): Completable
    fun addGeofences(geofences: List<Geofence>, transitionType: TransitionType): Completable
    fun removeGeofence(id: String): Completable
    fun removeGeofences(): Completable

    companion object {
        const val INNER_CHECKOUT_GEOFENCE_SUFIX = "_inner_"
        const val OUTER_CHECKOUT_GEOFENCE_SUFIX = "_outer_"
    }

    enum class TransitionType {
        EXIT,
        ENTER
    }
}
