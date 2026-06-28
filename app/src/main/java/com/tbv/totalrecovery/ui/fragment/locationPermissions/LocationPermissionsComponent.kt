package com.tbv.totalrecovery.ui.fragment.locationPermissions

import com.tbv.totalrecovery.ui.util.di.ActivityScoped
import dagger.Subcomponent

@ActivityScoped
@Subcomponent(modules = [LocationPermissionsModule::class])
interface LocationPermissionsComponent {
    fun inject(fragment: LocationPermissionsFragment)
}
