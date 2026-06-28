package com.tbv.totalrecovery.ui.fragment.forgotPassword

import com.tbv.totalrecovery.ui.util.di.ActivityScoped
import dagger.Subcomponent

@ActivityScoped
@Subcomponent(modules = [ForgotPasswordModule::class])
interface ForgotPasswordComponent {
    fun inject(dialog: ForgotPasswordDialog)
}
