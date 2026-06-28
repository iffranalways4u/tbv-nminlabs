package com.tbv.totalrecovery.ui.fragment.editProfile

import com.tbv.totalrecovery.ui.util.di.ActivityScoped
import dagger.Module
import dagger.Provides

@Module
class EditProfileModule(val view: EditProfile.View) {

    @Provides
    @ActivityScoped
    fun provideView(): EditProfile.View = view
}
