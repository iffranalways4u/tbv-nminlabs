package com.tbv.totalrecovery.ui.activity.onboarding

import com.tbv.totalrecovery.ui.util.di.ActivityScoped
import dagger.Module
import dagger.Provides

@Module
class OnboardingModule(val view: Onboarding.View) {

    @Provides
    @ActivityScoped
    fun provideView(): Onboarding.View = view
}
