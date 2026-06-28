package com.tbv.totalrecovery.ui.fragment.changeBasicInfo

import com.tbv.totalrecovery.ui.util.di.ActivityScoped
import dagger.Module
import dagger.Provides

@Module
class ChangeBasicInfoModule(val view: ChangeBasicInfo.View) {

    @Provides
    @ActivityScoped
    fun provideView(): ChangeBasicInfo.View = view
}
