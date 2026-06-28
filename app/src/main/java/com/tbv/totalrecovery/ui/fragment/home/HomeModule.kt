package com.tbv.totalrecovery.ui.fragment.home

import com.tbv.totalrecovery.ui.util.di.ActivityScoped
import dagger.Module
import dagger.Provides

@Module
class HomeModule(val view: Home.View) {

    @Provides
    @ActivityScoped
    fun provideView(): Home.View = view
}
