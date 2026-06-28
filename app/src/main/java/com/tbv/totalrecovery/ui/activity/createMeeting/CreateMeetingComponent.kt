package com.tbv.totalrecovery.ui.activity.createMeeting

import com.tbv.totalrecovery.ui.util.di.ActivityScoped
import dagger.Subcomponent

@ActivityScoped
@Subcomponent(modules = [CreateMeetingModule::class])
interface CreateMeetingComponent {
    fun inject(activity: CreateMeetingActivity)
}
