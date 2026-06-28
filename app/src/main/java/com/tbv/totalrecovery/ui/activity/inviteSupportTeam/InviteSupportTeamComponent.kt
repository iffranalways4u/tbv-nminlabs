package com.tbv.totalrecovery.ui.activity.inviteSupportTeam

import com.tbv.totalrecovery.ui.util.di.ActivityScoped
import dagger.Subcomponent

@ActivityScoped
@Subcomponent(modules = [InviteSupportTeamModule::class])
interface InviteSupportTeamComponent {
    fun inject(activity: InviteSupportTeamActivity)
}
