package com.tbv.totalrecovery.ui.activity.checkedIn

import com.tbv.totalrecovery.ui.util.di.ActivityScoped
import dagger.Subcomponent

@ActivityScoped
@Subcomponent(modules = [CheckedInModule::class])
interface CheckedInComponent {
    fun inject(activity: CheckedInActivity)
}
