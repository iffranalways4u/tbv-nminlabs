package com.tbv.totalrecovery.ui.fragment.verifiedAttendedMeetings

import com.tbv.totalrecovery.ui.util.di.ActivityScoped
import dagger.Module
import dagger.Provides

@Module
class VerifiedAttendedMeetingsModule(val view: VerifiedAttendedMeetings.View) {

    @Provides
    @ActivityScoped
    fun provideView(): VerifiedAttendedMeetings.View = view
}
