package com.tbv.totalrecovery.ui.activity.checkIn

import com.tbv.totalrecovery.ui.util.di.ActivityScoped
import dagger.Module
import dagger.Provides

@Module
class CheckInModule(val view: CheckIn.View) {

    @Provides
    @ActivityScoped
    fun provideView(): CheckIn.View = view
}
