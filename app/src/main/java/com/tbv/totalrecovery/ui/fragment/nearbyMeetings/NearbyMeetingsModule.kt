package com.tbv.totalrecovery.ui.fragment.nearbyMeetings

import com.tbv.totalrecovery.ui.util.di.ActivityScoped
import dagger.Module
import dagger.Provides

@Module
class NearbyMeetingsModule(val view: NearbyMeetings.View) {

    @Provides
    @ActivityScoped
    fun provideView(): NearbyMeetings.View = view
}
