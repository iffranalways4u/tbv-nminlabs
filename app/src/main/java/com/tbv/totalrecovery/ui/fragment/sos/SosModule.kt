package com.tbv.totalrecovery.ui.fragment.sos

import com.tbv.totalrecovery.ui.util.di.ActivityScoped
import dagger.Module
import dagger.Provides

@Module
class SosModule(val view: Sos.View) {

    @Provides
    @ActivityScoped
    fun provideView(): Sos.View = view
}
