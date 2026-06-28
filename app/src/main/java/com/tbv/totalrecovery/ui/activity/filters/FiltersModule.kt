package com.tbv.totalrecovery.ui.activity.filters

import com.tbv.totalrecovery.ui.util.di.ActivityScoped
import dagger.Module
import dagger.Provides

@Module
class FiltersModule(val view: Filters.View) {

    @Provides
    @ActivityScoped
    fun provideView(): Filters.View = view
}
