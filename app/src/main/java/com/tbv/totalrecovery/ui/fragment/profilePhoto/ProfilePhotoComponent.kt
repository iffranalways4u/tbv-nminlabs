package com.tbv.totalrecovery.ui.fragment.profilePhoto

import com.tbv.totalrecovery.ui.util.di.ActivityScoped
import dagger.Subcomponent

@ActivityScoped
@Subcomponent(modules = [ProfilePhotoModule::class])
interface ProfilePhotoComponent {
    fun inject(fragment: ProfilePhotoFragment)
}
