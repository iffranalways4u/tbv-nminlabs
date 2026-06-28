package com.tbv.totalrecovery.ui.fragment.login

import com.tbv.totalrecovery.ui.util.di.ActivityScoped
import dagger.Module
import dagger.Provides

@Module
class LoginModule(val view: Login.View) {

    @Provides
    @ActivityScoped
    fun provideView(): Login.View = view
}
