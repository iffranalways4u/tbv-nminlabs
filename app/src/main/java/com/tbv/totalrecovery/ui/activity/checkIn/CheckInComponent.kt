package com.tbv.totalrecovery.ui.activity.checkIn

import com.tbv.totalrecovery.ui.util.di.ActivityScoped
import dagger.Subcomponent

@ActivityScoped
@Subcomponent(modules = [CheckInModule::class])
interface CheckInComponent {
    fun inject(activity: CheckInActivity)
}
