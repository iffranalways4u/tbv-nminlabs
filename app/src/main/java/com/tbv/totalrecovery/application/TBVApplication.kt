package com.tbv.totalrecovery.application

import android.content.Context
import androidx.multidex.MultiDexApplication
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.perf.FirebasePerformance
import com.jakewharton.threetenabp.AndroidThreeTen
import com.tbv.totalrecovery.BuildConfig
import com.tbv.totalrecovery.domain.util.CrashlyticsReportingTree
import timber.log.Timber

class TBVApplication : MultiDexApplication() {

    companion object {
        lateinit var appContext: Context
    }

    val appComponent: AppComponent by lazy {
        DaggerAppComponent.builder()
            .appModule(AppModule(this))
            .build()
    }

    override fun onCreate() {
        super.onCreate()

        appContext = this

        appComponent.inject(this)

        AndroidThreeTen.init(this)
        initializeFirebase()
        initializeTimber()
    }

    private fun initializeFirebase() {

        // Initialize Firebase Performance Monitoring
        FirebasePerformance.getInstance().isPerformanceCollectionEnabled = BuildConfig.PERFORMANCE_MONITORING_ENABLED

        // Initialize Firebase Analytics
        FirebaseAnalytics.getInstance(this).setAnalyticsCollectionEnabled(BuildConfig.ANALYTICS_ENABLED)
    }

    private fun initializeTimber() {
        if (BuildConfig.LOGCAT_ENABLED) {
            Timber.plant(Timber.DebugTree())
        }

        if (BuildConfig.CRASHLYTICS_ENABLED) {
            Timber.plant(CrashlyticsReportingTree())
        }
    }
}
