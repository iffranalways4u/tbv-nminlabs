package com.tbv.totalrecovery.ui.activity.createMeeting

import com.tbv.totalrecovery.ui.util.di.ActivityScoped
import dagger.Module
import dagger.Provides

@Module
class CreateMeetingModule(val view: CreateMeeting.View) {

    @Provides
    @ActivityScoped
    fun provideView(): CreateMeeting.View = view
}
