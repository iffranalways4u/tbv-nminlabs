package com.tbv.totalrecovery.ui.fragment.thankYou

import com.tbv.totalrecovery.ui.util.di.ActivityScoped
import dagger.Subcomponent

@ActivityScoped
@Subcomponent(modules = [ThankYouModule::class])
interface ThankYouComponent {
    fun inject(fragment: ThankYouFragment)
}
