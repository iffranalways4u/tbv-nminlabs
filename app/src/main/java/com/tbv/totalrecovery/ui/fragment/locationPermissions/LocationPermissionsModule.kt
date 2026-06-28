package com.tbv.totalrecovery.ui.fragment.locationPermissions

import com.tbv.totalrecovery.ui.util.di.ActivityScoped
import dagger.Module
import dagger.Provides

@Module
class LocationPermissionsModule(val view: LocationPermissions.View) {

    @Provides
    @ActivityScoped
    fun provideView(): LocationPermissions.View = view
}
