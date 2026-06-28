package com.tbv.totalrecovery.ui.fragment.home

import com.tbv.totalrecovery.ui.util.di.ActivityScoped
import dagger.Subcomponent

@ActivityScoped
@Subcomponent(modules = [HomeModule::class])
interface HomeComponent {
    fun inject(fragment: HomeFragment)
}
