package com.tbv.totalrecovery.infrastructure.manager.di

import android.app.Application
import android.content.Context
import com.google.android.gms.location.LocationServices
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase
import com.google.firebase.storage.FirebaseStorage
import com.tbv.totalrecovery.application.AppModule
import com.tbv.totalrecovery.domain.util.DateUtils
import com.tbv.totalrecovery.domain.util.UtilsModule
import com.tbv.totalrecovery.infrastructure.manager.implementation.AlarmManagerImpl
import com.tbv.totalrecovery.infrastructure.manager.implementation.BiometricsManagerImpl
import com.tbv.totalrecovery.infrastructure.manager.implementation.CalendarManagerImpl
import com.tbv.totalrecovery.infrastructure.manager.implementation.FileManagerImpl
import com.tbv.totalrecovery.infrastructure.manager.implementation.FirebaseAuthenticationManager
import com.tbv.totalrecovery.infrastructure.manager.implementation.FirebaseGlideImageManager
import com.tbv.totalrecovery.infrastructure.manager.implementation.FirebaseStorageManager
import com.tbv.totalrecovery.infrastructure.manager.implementation.GeofencesManagerImpl
import com.tbv.totalrecovery.infrastructure.manager.implementation.LocationManagerImpl
import com.tbv.totalrecovery.infrastructure.manager.implementation.NotificationManagerImpl
import com.tbv.totalrecovery.infrastructure.manager.implementation.PermissionsManagerImpl
import com.tbv.totalrecovery.infrastructure.manager.implementation.SettingsManagerImpl
import com.tbv.totalrecovery.infrastructure.manager.implementation.SharedPreferencesCheckInManager
import com.tbv.totalrecovery.infrastructure.manager.implementation.SharedPreferencesRecentSearchesManager
import com.tbv.totalrecovery.infrastructure.manager.interfaces.AlarmManager
import com.tbv.totalrecovery.infrastructure.manager.interfaces.AuthenticationManager
import com.tbv.totalrecovery.infrastructure.manager.interfaces.BiometricsManager
import com.tbv.totalrecovery.infrastructure.manager.interfaces.CalendarManager
import com.tbv.totalrecovery.infrastructure.manager.interfaces.FileManager
import com.tbv.totalrecovery.infrastructure.manager.interfaces.GeofencesManager
import com.tbv.totalrecovery.infrastructure.manager.interfaces.ImageManager
import com.tbv.totalrecovery.infrastructure.manager.interfaces.LocalCheckInManager
import com.tbv.totalrecovery.infrastructure.manager.interfaces.LocalRecentSearchesManager
import com.tbv.totalrecovery.infrastructure.manager.interfaces.LocationManager
import com.tbv.totalrecovery.infrastructure.manager.interfaces.NotificationManager
import com.tbv.totalrecovery.infrastructure.manager.interfaces.PermissionsManager
import com.tbv.totalrecovery.infrastructure.manager.interfaces.SettingsManager
import com.tbv.totalrecovery.infrastructure.manager.interfaces.StorageManager
import dagger.Module
import dagger.Provides
import javax.inject.Singleton

@Module(includes = [AppModule::class, UtilsModule::class])
class ManagersModule {

    @Provides
    @Singleton
    fun providesAuthenticationManager(): AuthenticationManager =
        FirebaseAuthenticationManager(Firebase.auth)

    @Provides
    @Singleton
    fun providesStorageManager(authenticationManager: AuthenticationManager): StorageManager =
        FirebaseStorageManager(FirebaseStorage.getInstance(), authenticationManager)

    @Provides
    @Singleton
    fun providesPermissionsManager(): PermissionsManager = PermissionsManagerImpl()

    @Provides
    @Singleton
    fun providesImageManager(): ImageManager = FirebaseGlideImageManager(FirebaseStorage.getInstance())

    @Provides
    @Singleton
    fun providesLocationManager(
        application: Application,
        permissionsManager: PermissionsManager,
        settingsManager: SettingsManager
    ): LocationManager =
        LocationManagerImpl(
            LocationServices.getFusedLocationProviderClient(application),
            settingsManager,
            permissionsManager,
            application
        )

    @Provides
    @Singleton
    fun providesLocalCheckInManager(application: Application): LocalCheckInManager =
        SharedPreferencesCheckInManager(application)

    @Provides
    @Singleton
    fun providesGeofencesManager(
        application: Application,
        permissionsManager: PermissionsManager,
        settingsManager: SettingsManager
    ): GeofencesManager =
        GeofencesManagerImpl(
            application,
            LocationServices.getGeofencingClient(application),
            permissionsManager,
            settingsManager
        )

    @Provides
    @Singleton
    fun providesNotificationManager(application: Application): NotificationManager =
        NotificationManagerImpl(
            application.getSystemService(Context.NOTIFICATION_SERVICE)
                as android.app.NotificationManager
        )

    @Provides
    @Singleton
    fun providesSettingsManager(application: Application): SettingsManager =
        SettingsManagerImpl(LocationServices.getSettingsClient(application))

    @Provides
    @Singleton
    fun providesBiometricsManager(): BiometricsManager = BiometricsManagerImpl()

    @Provides
    @Singleton
    fun providesCalendarManager(dateUtils: DateUtils): CalendarManager = CalendarManagerImpl(dateUtils)

    @Provides
    @Singleton
    fun providesAlarmManager(application: Application, dateUtils: DateUtils): AlarmManager =
        AlarmManagerImpl(
            application,
            application.getSystemService(Context.ALARM_SERVICE) as android.app.AlarmManager,
            dateUtils
        )

    @Provides
    @Singleton
    fun providesFileManager(): FileManager = FileManagerImpl()

    @Provides
    @Singleton
    fun providesRecentSearchesManager(application: Application): LocalRecentSearchesManager =
        SharedPreferencesRecentSearchesManager(application)
}
