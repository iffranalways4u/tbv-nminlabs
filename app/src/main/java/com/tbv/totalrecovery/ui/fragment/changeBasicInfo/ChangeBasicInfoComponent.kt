package com.tbv.totalrecovery.ui.fragment.changeBasicInfo

import com.tbv.totalrecovery.ui.util.di.ActivityScoped
import dagger.Subcomponent

@ActivityScoped
@Subcomponent(modules = [ChangeBasicInfoModule::class])
interface ChangeBasicInfoComponent {
    fun inject(fragment: ChangeBasicInfoFragment)
}
