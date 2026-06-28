package com.tbv.totalrecovery.ui.fragment.login

import com.tbv.totalrecovery.ui.util.di.ActivityScoped
import dagger.Subcomponent

@ActivityScoped
@Subcomponent(modules = [LoginModule::class])
interface LoginComponent {
    fun inject(fragment: LoginFragment)
}
