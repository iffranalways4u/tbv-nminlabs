package com.tbv.totalrecovery.infrastructure.manager.implementation

import android.annotation.SuppressLint
import android.content.Context
import com.google.android.gms.location.GeofencingClient
import com.google.android.gms.location.GeofencingRequest
import com.google.android.gms.location.LocationRequest
import com.tbv.totalrecovery.domain.model.Geofence
import com.tbv.totalrecovery.domain.util.Configuration
import com.tbv.totalrecovery.infrastructure.manager.interfaces.GeofencesManager
import com.tbv.totalrecovery.infrastructure.manager.interfaces.PermissionsManager
import com.tbv.totalrecovery.infrastructure.manager.interfaces.SettingsManager
import com.tbv.totalrecovery.infrastructure.service.GeofenceTransitionsIntentService
import io.reactivex.Completable
import timber.log.Timber
import com.google.android.gms.location.Geofence as AndroidGeofence

class GeofencesManagerImpl(
    private val context: Context,
    private val geofencingClient: GeofencingClient,
    private val permissionsManager: PermissionsManager,
    private val settingsManager: SettingsManager
) : GeofencesManager {

    private val locationRequest = LocationRequest().apply {
        interval = Configuration.LOCATION_UPDATES_INTERVAL
        fastestInterval = Configuration.LOCATION_UPDATES_FASTEST_INTERVAL
        priority = LocationRequest.PRIORITY_HIGH_ACCURACY
    }

    /**
     * Removes current geofences and ads a new geofence.
     */
    override fun addGeofence(
        geofence: Geofence,
        transitionType: GeofencesManager.TransitionType
    ): Completable {
        return addGeofences(listOf(geofence), transitionType)
    }

    /**
     * Removes current geofences and ads new geofences.
     */
    override fun addGeofences(
        geofences: List<Geofence>,
        transitionType: GeofencesManager.TransitionType
    ): Completable {
        return permissionsManager.checkLocationPermission(context)
            .andThen(settingsManager.checkLocationSettings(locationRequest))
            .andThen(removeGeofences())
            .andThen(requestToAddGeofences(geofences, transitionType))
    }

    @SuppressLint("MissingPermission")
    private fun requestToAddGeofences(
        geofences: List<Geofence>,
        transitionType: GeofencesManager.TransitionType
    ): Completable {
        return Completable.create { emitter ->
            if (geofences.isEmpty()) {
                Timber.d("Trying to add empty geofences")
                emitter.onComplete()
                return@create
            }

            geofencingClient.addGeofences(
                getGeofencingRequest(geofences, transitionType),
                GeofenceTransitionsIntentService.getPendingIntent(context, geofences)
            )?.run {
                addOnSuccessListener {
                    Timber.w("Geofences $geofences added, transitionType: $transitionType")
                    emitter.onComplete()
                }
                addOnFailureListener { exception ->
                    Timber.e(exception)
                    emitter.onError(exception)
                }
            }
        }
    }

    override fun removeGeofence(id: String): Completable {
        return Completable.create { emitter ->
            geofencingClient.removeGeofences(listOf(id))?.run {
                addOnSuccessListener {
                    Timber.w("Geofence $id removed")
                    emitter.onComplete()
                }
                addOnFailureListener { exception ->
                    Timber.e(exception)
                    emitter.onError(exception)
                }
            }
        }
    }

    override fun removeGeofences(): Completable {
        return Completable.create { emitter ->
            val pendingIntent = GeofenceTransitionsIntentService.getPendingIntent(context, listOf())
            geofencingClient.removeGeofences(pendingIntent)?.run {
                addOnSuccessListener {
                    Timber.w("Geofences removed")
                    emitter.onComplete()
                }
                addOnFailureListener { exception ->
                    Timber.e(exception)
                    emitter.onError(exception)
                }
            }
        }
    }

    private fun getGeofencingRequest(
        geofences: List<Geofence>,
        transitionType: GeofencesManager.TransitionType
    ): GeofencingRequest {
        val geofenceTransition = when (transitionType) {
            GeofencesManager.TransitionType.EXIT -> AndroidGeofence.GEOFENCE_TRANSITION_EXIT
            GeofencesManager.TransitionType.ENTER -> AndroidGeofence.GEOFENCE_TRANSITION_ENTER
        }

        val locationGeofences = geofences.map {
            AndroidGeofence.Builder()
                .setRequestId(it.id)
                .setCircularRegion(it.lat, it.lng, it.radius.toFloat())
                .setExpirationDuration(it.duration ?: AndroidGeofence.NEVER_EXPIRE)
                .setNotificationResponsiveness(Configuration.GEOFENCE_LATENCY_MILLIS.toInt())
                .setTransitionTypes(geofenceTransition)
                .build()
        }

        return GeofencingRequest.Builder()
            .setInitialTrigger(geofenceTransition)
            .addGeofences(locationGeofences)
            .build()
    }
}
