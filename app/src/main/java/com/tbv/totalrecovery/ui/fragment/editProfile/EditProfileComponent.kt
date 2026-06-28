package com.tbv.totalrecovery.ui.fragment.editProfile

import com.tbv.totalrecovery.ui.util.di.ActivityScoped
import dagger.Subcomponent

@ActivityScoped
@Subcomponent(modules = [EditProfileModule::class])
interface EditProfileComponent {
    fun inject(fragment: EditProfileFragment)
}
