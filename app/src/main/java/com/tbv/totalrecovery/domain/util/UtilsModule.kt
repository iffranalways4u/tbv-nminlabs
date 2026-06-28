package com.tbv.totalrecovery.domain.util

import android.app.Application
import com.tbv.totalrecovery.application.AppModule
import dagger.Module
import dagger.Provides
import javax.inject.Singleton

@Module(includes = [AppModule::class])
class UtilsModule {

    @Provides
    @Singleton
    fun provideDateUtils(application: Application): DateUtils = DateUtils(application)
}
