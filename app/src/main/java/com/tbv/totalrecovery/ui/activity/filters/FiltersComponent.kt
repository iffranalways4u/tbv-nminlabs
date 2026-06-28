package com.tbv.totalrecovery.ui.activity.filters

import com.tbv.totalrecovery.ui.util.di.ActivityScoped
import dagger.Subcomponent

@ActivityScoped
@Subcomponent(modules = [FiltersModule::class])
interface FiltersComponent {
    fun inject(activity: FiltersActivity)
}
