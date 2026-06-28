package com.tbv.totalrecovery.ui.fragment.meetings

import com.tbv.totalrecovery.ui.util.di.ActivityScoped
import dagger.Subcomponent

@ActivityScoped
@Subcomponent(modules = [MeetingsModule::class])
interface MeetingsComponent {
    fun inject(fragment: MeetingsFragment)
}
