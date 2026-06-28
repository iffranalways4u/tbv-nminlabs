package com.tbv.totalrecovery.ui.fragment.more

import com.tbv.totalrecovery.ui.util.di.ActivityScoped
import dagger.Subcomponent

@ActivityScoped
@Subcomponent(modules = [MoreModule::class])
interface MoreComponent {
    fun inject(moreFragment: MoreFragment)
}
