package com.tbv.totalrecovery.ui.fragment.sos

import com.tbv.totalrecovery.ui.util.di.ActivityScoped
import dagger.Subcomponent

@ActivityScoped
@Subcomponent(modules = [SosModule::class])
interface SosComponent {
    fun inject(dialog: SosDialog)
}
