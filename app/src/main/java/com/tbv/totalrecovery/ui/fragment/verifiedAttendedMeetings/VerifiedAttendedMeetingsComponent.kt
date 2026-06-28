package com.tbv.totalrecovery.ui.fragment.verifiedAttendedMeetings

import com.tbv.totalrecovery.ui.util.di.ActivityScoped
import dagger.Subcomponent

@ActivityScoped
@Subcomponent(modules = [VerifiedAttendedMeetingsModule::class])
interface VerifiedAttendedMeetingsComponent {
    fun inject(fragment: VerifiedAttendedMeetingsFragment)
}
