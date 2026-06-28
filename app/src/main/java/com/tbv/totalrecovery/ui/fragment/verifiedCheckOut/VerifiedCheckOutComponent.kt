package com.tbv.totalrecovery.ui.fragment.verifiedCheckOut

import com.tbv.totalrecovery.ui.util.di.ActivityScoped
import dagger.Subcomponent

@ActivityScoped
@Subcomponent(modules = [VerifiedCheckOutModule::class])
interface VerifiedCheckOutComponent {
    fun inject(fragment: VerifiedCheckoutFragment)
}
