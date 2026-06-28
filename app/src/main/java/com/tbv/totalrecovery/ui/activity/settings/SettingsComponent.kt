package com.tbv.totalrecovery.ui.activity.settings

import com.tbv.totalrecovery.ui.util.di.ActivityScoped
import dagger.Subcomponent

@ActivityScoped
@Subcomponent(modules = [SettingsModule::class])
interface SettingsComponent {
    fun inject(activity: SettingsActivity)
}
