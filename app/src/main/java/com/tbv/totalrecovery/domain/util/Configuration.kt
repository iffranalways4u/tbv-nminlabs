package com.tbv.totalrecovery.domain.util

import com.tbv.totalrecovery.BuildConfig
import org.threeten.bp.Duration

object Configuration {
    val GEOFENCE_MIN_DURATION_MILLIS = Duration.ofHours(2).toMillis()
    val GEOFENCE_LATENCY_MILLIS = Duration.ofMinutes(5).toMillis()
    val LOCATION_UPDATES_INTERVAL = Duration.ofSeconds(10).toMillis()
    val LOCATION_UPDATES_FASTEST_INTERVAL = Duration.ofSeconds(5).toMillis()
    val CHECK_IN_TIME_DIFFERENCE: Duration = Duration.ofMinutes(30)
    val CHECK_OUT_DISABLED_TIME_DIFFERENCE: Duration = Duration.ofMinutes(30)

    const val APPROACHING_OUT_OF_RANGE_CHECKOUT_RADIUS_PERCENTAGE = 0.75

    const val APP_URL = "http://onelink.to/76g7de"
    const val TERMS_OF_SERVICE_URL = "https://app.tbvme.com/terms"
    const val PRIVACY_POLICY_URL = "https://app.tbvme.com/privacy"

    const val IS_MOCK_LOCATION_ALLOWED = BuildConfig.MOCK_LOCATION_ALLOWED

    const val SHARED_PREFERENCES_NAME = "com.tbv.totalrecovery.sharedPreferences"
}
