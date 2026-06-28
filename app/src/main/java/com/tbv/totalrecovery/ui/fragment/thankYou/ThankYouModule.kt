package com.tbv.totalrecovery.ui.fragment.thankYou

import com.tbv.totalrecovery.ui.util.di.ActivityScoped
import dagger.Module
import dagger.Provides

@Module
class ThankYouModule(val view: ThankYou.View) {

    @Provides
    @ActivityScoped
    fun provideView(): ThankYou.View = view
}
