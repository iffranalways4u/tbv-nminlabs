package com.tbv.totalrecovery.ui.activity.meetingDetails

import com.tbv.totalrecovery.ui.util.di.ActivityScoped
import dagger.Module
import dagger.Provides

@Module
class MeetingDetailsModule(val view: MeetingDetails.View) {

    @Provides
    @ActivityScoped
    fun provideView(): MeetingDetails.View = view
}
