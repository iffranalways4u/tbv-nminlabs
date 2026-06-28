package com.tbv.totalrecovery.ui.activity.landing

import com.tbv.totalrecovery.ui.util.di.ActivityScoped
import dagger.Module
import dagger.Provides

@Module
class LandingModule(val view: Landing.View) {

    @Provides
    @ActivityScoped
    fun provideView(): Landing.View = view
}
