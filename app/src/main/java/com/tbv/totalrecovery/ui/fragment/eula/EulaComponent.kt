package com.tbv.totalrecovery.ui.fragment.eula

import com.tbv.totalrecovery.ui.util.di.ActivityScoped
import dagger.Subcomponent

@ActivityScoped
@Subcomponent(modules = [EulaModule::class])
interface EulaComponent {
    fun inject(activity: EulaFragment)
}
