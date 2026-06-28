package com.tbv.totalrecovery.ui.fragment.meetings

import com.tbv.totalrecovery.ui.util.di.ActivityScoped
import dagger.Module
import dagger.Provides

@Module
class MeetingsModule(val view: Meetings.View) {

    @Provides
    @ActivityScoped
    fun provideView(): Meetings.View = view
}
