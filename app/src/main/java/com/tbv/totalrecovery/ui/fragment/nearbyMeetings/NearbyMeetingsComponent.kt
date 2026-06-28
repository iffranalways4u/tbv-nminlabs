package com.tbv.totalrecovery.ui.fragment.nearbyMeetings

import com.tbv.totalrecovery.ui.util.di.ActivityScoped
import dagger.Subcomponent

@ActivityScoped
@Subcomponent(modules = [NearbyMeetingsModule::class])
interface NearbyMeetingsComponent {
    fun inject(fragment: NearbyMeetingsFragment)
}
