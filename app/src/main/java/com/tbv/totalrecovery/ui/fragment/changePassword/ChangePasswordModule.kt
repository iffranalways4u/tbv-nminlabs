package com.tbv.totalrecovery.ui.fragment.changePassword

import com.tbv.totalrecovery.ui.util.di.ActivityScoped
import dagger.Module
import dagger.Provides

@Module
class ChangePasswordModule(val view: ChangePassword.View) {

    @Provides
    @ActivityScoped
    fun provideView(): ChangePassword.View = view
}
