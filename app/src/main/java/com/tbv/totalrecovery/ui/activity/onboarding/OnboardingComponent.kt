package com.tbv.totalrecovery.ui.activity.onboarding

import com.tbv.totalrecovery.ui.util.di.ActivityScoped
import dagger.Subcomponent

@ActivityScoped
@Subcomponent(modules = [OnboardingModule::class])
interface OnboardingComponent {
    fun inject(activity: OnboardingActivity)
}
