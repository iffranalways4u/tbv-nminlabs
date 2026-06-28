package com.tbv.totalrecovery.ui.fragment.supportTeam

import com.tbv.totalrecovery.ui.util.di.ActivityScoped
import dagger.Subcomponent

@ActivityScoped
@Subcomponent(modules = [SupportTeamModule::class])
interface SupportTeamComponent {
    fun inject(fragment: SupportTeamFragment)
}
