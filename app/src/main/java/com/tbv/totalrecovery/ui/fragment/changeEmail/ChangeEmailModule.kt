package com.tbv.totalrecovery.ui.fragment.changeEmail

import com.tbv.totalrecovery.ui.util.di.ActivityScoped
import dagger.Module
import dagger.Provides

@Module
class ChangeEmailModule(val view: ChangeEmail.View) {

    @Provides
    @ActivityScoped
    fun provideView(): ChangeEmail.View = view
}
