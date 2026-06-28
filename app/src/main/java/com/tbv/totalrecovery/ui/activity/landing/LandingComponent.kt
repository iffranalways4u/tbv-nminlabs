package com.tbv.totalrecovery.ui.activity.landing

import com.tbv.totalrecovery.ui.util.di.ActivityScoped
import dagger.Subcomponent

@ActivityScoped
@Subcomponent(modules = [LandingModule::class])
interface LandingComponent {
    fun inject(activity: LandingActivity)
}
