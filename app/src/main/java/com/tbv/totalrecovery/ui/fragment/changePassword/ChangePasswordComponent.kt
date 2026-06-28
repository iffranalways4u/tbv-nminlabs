package com.tbv.totalrecovery.ui.fragment.changePassword

import com.tbv.totalrecovery.ui.util.di.ActivityScoped
import dagger.Subcomponent

@ActivityScoped
@Subcomponent(modules = [ChangePasswordModule::class])
interface ChangePasswordComponent {
    fun inject(fragment: ChangePasswordFragment)
}
