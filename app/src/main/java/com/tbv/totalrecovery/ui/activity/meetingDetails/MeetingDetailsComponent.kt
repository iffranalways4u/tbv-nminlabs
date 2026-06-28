package com.tbv.totalrecovery.ui.activity.meetingDetails

import com.tbv.totalrecovery.ui.util.di.ActivityScoped
import dagger.Subcomponent

@ActivityScoped
@Subcomponent(modules = [MeetingDetailsModule::class])
interface MeetingDetailsComponent {
    fun inject(activity: MeetingDetailsActivity)
}
