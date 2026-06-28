package com.tbv.totalrecovery.ui.activity.main

import com.tbv.totalrecovery.ui.util.di.ActivityScoped
import dagger.Module
import dagger.Provides

@Module
class MainModule(val view: Main.View) {

    @Provides
    @ActivityScoped
    fun provideView(): Main.View = view
}
