package com.tbv.totalrecovery.ui.activity.settings

import com.tbv.totalrecovery.ui.util.di.ActivityScoped
import dagger.Module
import dagger.Provides

@Module
class SettingsModule(val view: Settings.View) {

    @Provides
    @ActivityScoped
    fun provideView(): Settings.View = view
}
