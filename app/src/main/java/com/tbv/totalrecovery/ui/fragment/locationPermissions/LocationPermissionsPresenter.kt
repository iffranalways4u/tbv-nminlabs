package com.tbv.totalrecovery.ui.fragment.locationPermissions

import android.content.Context
import androidx.fragment.app.Fragment
import com.tbv.totalrecovery.infrastructure.manager.interfaces.PermissionsManager
import javax.inject.Inject

class LocationPermissionsPresenter @Inject constructor(
    private val view: LocationPermissions.View,
    private val permissionsManager: PermissionsManager
) : LocationPermissions.Presenter {

    companion object {
        const val LOCATION_PERMISSION_REQUEST_CODE = 1
    }

    override fun init(context: Context) {
        if (permissionsManager.hasLocationPermission(context)) {
            view.finishScreen()
            view.startProfilePhotoScreen()
        }
    }

    override fun onAllowClicked(fragment: Fragment) {
        permissionsManager.requestLocationPermission(fragment, LOCATION_PERMISSION_REQUEST_CODE)
    }

    override fun onRequestPermissionsResult() {
        // Don't care if the user denies the permission, it will be requested again when needed
        view.finishScreen()
        view.startProfilePhotoScreen()
    }
}
