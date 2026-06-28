package com.tbv.totalrecovery.infrastructure.repository

import android.app.Application
import com.tbv.totalrecovery.application.AppModule
import com.tbv.totalrecovery.domain.util.DateUtils
import com.tbv.totalrecovery.domain.util.UtilsModule
import com.tbv.totalrecovery.infrastructure.manager.di.ManagersModule
import com.tbv.totalrecovery.infrastructure.manager.interfaces.GeofencesManager
import com.tbv.totalrecovery.infrastructure.manager.interfaces.LocalCheckInManager
import com.tbv.totalrecovery.infrastructure.manager.interfaces.LocalRecentSearchesManager
import com.tbv.totalrecovery.infrastructure.manager.interfaces.LocationManager
import com.tbv.totalrecovery.infrastructure.networking.di.NetworkingModule
import com.tbv.totalrecovery.infrastructure.networking.request.MeetingsService
import com.tbv.totalrecovery.infrastructure.networking.request.SearchService
import com.tbv.totalrecovery.infrastructure.networking.request.UserService
import dagger.Module
import dagger.Provides
import javax.inject.Singleton

@Module(includes = [AppModule::class, NetworkingModule::class, ManagersModule::class, UtilsModule::class])
class RepositoryModule {

    @Provides
    @Singleton
    fun provideMeetingsRepository(
        meetingsService: MeetingsService,
        localCheckInManager: LocalCheckInManager,
        locationManager: LocationManager,
        dateUtils: DateUtils,
        geofencesManager: GeofencesManager
    ): MeetingsRepository = MeetingsRepositoryImpl(
        meetingsService,
        localCheckInManager,
        locationManager,
        dateUtils,
        geofencesManager
    )

    @Provides
    @Singleton
    fun provideSearchRepository(
        searchService: SearchService,
        locationManager: LocationManager,
        localRecentSearchesManager: LocalRecentSearchesManager
    ): SearchRepository = SearchRepositoryImpl(searchService, locationManager, localRecentSearchesManager)

    @Provides
    @Singleton
    fun provideTaglineRepository(
        application: Application,
        dateUtils: DateUtils,
        userService: UserService
    ): TaglineRepository = TaglineRepositoryImpl(application, dateUtils, userService)
}
