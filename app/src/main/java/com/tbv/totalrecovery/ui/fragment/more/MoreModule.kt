package com.tbv.totalrecovery.ui.fragment.more

import com.tbv.totalrecovery.ui.util.di.ActivityScoped
import dagger.Module
import dagger.Provides

@Module
class MoreModule(val view: More.View) {

    @Provides
    @ActivityScoped
    fun provideView(): More.View = view
}
