package com.tbv.totalrecovery.infrastructure.service

import android.app.IntentService
import android.app.PendingIntent
import android.app.PendingIntent.FLAG_MUTABLE
import android.app.PendingIntent.FLAG_UPDATE_CURRENT
import android.content.Context
import android.content.Intent
import com.google.android.gms.location.GeofenceStatusCodes
import com.google.android.gms.location.GeofencingEvent
import com.google.gson.Gson
import com.tbv.totalrecovery.application.TBVApplication
import com.tbv.totalrecovery.domain.model.Geofence
import com.tbv.totalrecovery.domain.util.Configuration
import com.tbv.totalrecovery.domain.util.DateUtils
import com.tbv.totalrecovery.domain.util.fromJson
import com.tbv.totalrecovery.infrastructure.manager.interfaces.GeofencesManager
import com.tbv.totalrecovery.infrastructure.manager.interfaces.GeofencesManager.Companion.INNER_CHECKOUT_GEOFENCE_SUFIX
import com.tbv.totalrecovery.infrastructure.manager.interfaces.GeofencesManager.Companion.OUTER_CHECKOUT_GEOFENCE_SUFIX
import com.tbv.totalrecovery.infrastructure.manager.interfaces.LocationManager
import com.tbv.totalrecovery.infrastructure.manager.interfaces.NotificationManager
import com.tbv.totalrecovery.infrastructure.repository.MeetingsRepository
import timber.log.Timber
import javax.inject.Inject
import com.google.android.gms.location.Geofence as AndroidGeofence

class GeofenceTransitionsIntentService : IntentService(GeofenceTransitionsIntentService::class.java.simpleName) {

    @Inject lateinit var geofencesManager: GeofencesManager
    @Inject lateinit var meetingsRepository: MeetingsRepository
    @Inject lateinit var notificationManager: NotificationManager
    @Inject lateinit var locationManager: LocationManager
    @Inject lateinit var dateUtils: DateUtils

    companion object {
        private const val EXTRA_GEOFENCES = "EXTRA_GEOFENCES"

        fun getPendingIntent(context: Context, geofences: List<Geofence>): PendingIntent {
            val intent = Intent(context, GeofenceTransitionsIntentService::class.java)
            // It does not support Parcelable extras. https://stackoverflow.com/questions/24571529/geofence-pendingintent-with-extras
            intent.putExtra(EXTRA_GEOFENCES, Gson().toJson(geofences))

            val flags = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
                // Android 12+ requires either MUTABLE or IMMUTABLE
                // Use MUTABLE for geofencing as Google Play Services needs to modify the intent
                FLAG_MUTABLE or FLAG_UPDATE_CURRENT
            } else {
                FLAG_UPDATE_CURRENT
            }

            return PendingIntent.getService(
                context,
                0,
                intent,
                flags
            )
        }
    }

    override fun onHandleIntent(intent: Intent?) {
        val geofencingEvent = intent?.let { GeofencingEvent.fromIntent(it) } ?: return
        if (geofencingEvent.hasError()) {
            val errorMessage = GeofenceStatusCodes.getStatusCodeString(geofencingEvent.errorCode)
            Timber.e(errorMessage)
            return
        }

        val geofenceTransition = geofencingEvent.geofenceTransition
        val triggeredGeofenceIds = geofencingEvent.triggeringGeofences?.map { it.requestId } ?: return
        Timber.d("Geofence transition: $geofenceTransition, triggeredIds: $triggeredGeofenceIds")
        Timber.d("Geofences triggered size: ${triggeredGeofenceIds.size}")
        Timber.d("Geofence triggered location: ${geofencingEvent.triggeringLocation}")

        val registeredGeofences = Gson().fromJson<List<Geofence>>(intent?.getStringExtra(EXTRA_GEOFENCES) ?: return)
        Timber.d("Geofences registered: $registeredGeofences")
        val filteredGeofences = registeredGeofences.filter { triggeredGeofenceIds.contains(it.id) }

        when (geofenceTransition) {
            AndroidGeofence.GEOFENCE_TRANSITION_ENTER ->
                showCheckInNotification(filteredGeofences)
            AndroidGeofence.GEOFENCE_TRANSITION_EXIT ->
                showCheckoutNotifications(triggeredGeofenceIds)
        }
    }

    private fun showCheckoutNotifications(geofenceIds: List<String>) {
        val attendance = meetingsRepository.getCheckedIn()
        if (attendance == null) {
            Timber.e("There is no meeting to checkout. ids: $geofenceIds")
            for (geofenceId in geofenceIds) {
                geofencesManager.removeGeofence(geofenceId)
            }
            return
        }

        geofenceIds.find { it.contains(OUTER_CHECKOUT_GEOFENCE_SUFIX) }?.let {
            // Automatic Checkout
            // Do not dispose in onDestroy because it is called before this Observable ends
            meetingsRepository.checkOut(attendance.id)
                .andThen(geofencesManager.removeGeofence(it))
                .subscribe({
                    notificationManager.cancelApproachingOutOfRangeCheckOutNotification()
                    notificationManager.showAutomaticCheckOutNotification(this, attendance)
                    meetingsRepository.publishAutomaticCheckout()
                }, { exception ->
                    Timber.e(exception)
                })
            return
        }

        geofenceIds.find { it.contains(INNER_CHECKOUT_GEOFENCE_SUFIX) }?.let {
            // Do not do automatic checkout, just alert the user
            geofencesManager.removeGeofence(it)
                .subscribe({
                    notificationManager.showApproachingOutOfRangeCheckOutNotification(this, attendance)
                }, { exception ->
                    Timber.e(exception)
                })
        }
    }

    private fun showCheckInNotification(geofences: List<Geofence>) {
        if (meetingsRepository.isCheckedIn()) {
            Timber.e("Enter geofence but user is already checked in, why does this geofence exist?")
            return
        }

        for (geofence in geofences) {
            val timeDifference = dateUtils.timeDifference(geofence.startDate)
            if (timeDifference > Configuration.CHECK_IN_TIME_DIFFERENCE) {
                Timber.d("Enter geofence too early, notification won't be shown")
                continue
            }

            if (timeDifference.negated() > Configuration.CHECK_IN_TIME_DIFFERENCE) {
                Timber.d("Enter geofence too late, notification won't be shown")
                continue
            }

            // Only show one notification. Does the user ever add 2 meetings at the same time and location?
            notificationManager.showCheckInNotification(this, geofence.id, geofence.name)
            break
        }
    }

    override fun onCreate() {
        super.onCreate()
        injectDependencies()
    }

    private fun injectDependencies() {
        (application as TBVApplication).appComponent
            .inject(this)
    }
}
