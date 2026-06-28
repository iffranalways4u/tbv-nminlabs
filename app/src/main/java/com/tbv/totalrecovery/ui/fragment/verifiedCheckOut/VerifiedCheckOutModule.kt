package com.tbv.totalrecovery.ui.fragment.verifiedCheckOut

import com.tbv.totalrecovery.ui.util.di.ActivityScoped
import dagger.Module
import dagger.Provides

@Module
class VerifiedCheckOutModule(val view: VerifiedCheckOut.View) {

    @Provides
    @ActivityScoped
    fun provideView(): VerifiedCheckOut.View = view
}
