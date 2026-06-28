package com.tbv.totalrecovery.ui.fragment.profilePhoto

import com.tbv.totalrecovery.ui.util.di.ActivityScoped
import dagger.Module
import dagger.Provides

@Module
class ProfilePhotoModule(val view: ProfilePhoto.View) {

    @Provides
    @ActivityScoped
    fun provideView(): ProfilePhoto.View = view
}
