package com.tbv.totalrecovery.ui.fragment.supportTeam

import com.tbv.totalrecovery.ui.util.di.ActivityScoped
import dagger.Module
import dagger.Provides

@Module
class SupportTeamModule(val view: SupportTeam.View) {

    @Provides
    @ActivityScoped
    fun provideView(): SupportTeam.View = view
}
