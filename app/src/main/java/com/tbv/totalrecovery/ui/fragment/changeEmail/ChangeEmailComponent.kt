package com.tbv.totalrecovery.ui.fragment.changeEmail

import com.tbv.totalrecovery.ui.util.di.ActivityScoped
import dagger.Subcomponent

@ActivityScoped
@Subcomponent(modules = [ChangeEmailModule::class])
interface ChangeEmailComponent {
    fun inject(fragment: ChangeEmailFragment)
}
