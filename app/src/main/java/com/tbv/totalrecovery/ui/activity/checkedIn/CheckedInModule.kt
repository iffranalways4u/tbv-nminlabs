package com.tbv.totalrecovery.ui.activity.checkedIn

import com.tbv.totalrecovery.ui.util.di.ActivityScoped
import dagger.Module
import dagger.Provides

@Module
class CheckedInModule(val view: CheckedIn.View) {

    @Provides
    @ActivityScoped
    fun provideView(): CheckedIn.View = view
}
