package com.tbv.totalrecovery.ui.activity.inviteSupportTeam

import com.tbv.totalrecovery.ui.util.di.ActivityScoped
import dagger.Module
import dagger.Provides

@Module
class InviteSupportTeamModule(val view: InviteSupportTeam.View) {

    @Provides
    @ActivityScoped
    fun provideView(): InviteSupportTeam.View = view
}
