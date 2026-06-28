package com.tbv.totalrecovery.ui.fragment.forgotPassword

import com.tbv.totalrecovery.ui.util.di.ActivityScoped
import dagger.Module
import dagger.Provides

@Module
class ForgotPasswordModule(val view: ForgotPassword.View) {

    @Provides
    @ActivityScoped
    fun provideView(): ForgotPassword.View = view
}
