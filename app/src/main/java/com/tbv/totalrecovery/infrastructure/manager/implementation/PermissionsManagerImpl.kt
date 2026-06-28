package com.tbv.totalrecovery.infrastructure.manager.implementation

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager.PERMISSION_GRANTED
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.tbv.totalrecovery.infrastructure.manager.interfaces.PermissionsManager
import io.reactivex.Completable

// TODO Inject Activity, make it @ActivityScoped
class PermissionsManagerImpl : PermissionsManager {

    override fun isPermissionGranted(grantResults: IntArray): Boolean {
        return grantResults.firstOrNull() == PERMISSION_GRANTED
    }

    override fun hasReadContactsPermission(context: Context): Boolean {
        return hasPermission(context, Manifest.permission.READ_CONTACTS)
    }

    override fun requestReadContactsPermission(activity: Activity, requestCode: Int) {
        ActivityCompat.requestPermissions(activity, arrayOf(Manifest.permission.READ_CONTACTS), requestCode)
    }

    override fun hasLocationPermission(context: Context): Boolean {
        return hasPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)
    }

    override fun checkLocationPermission(context: Context): Completable {
        return Completable.create { emitter ->
            if (hasLocationPermission(context)) {
                emitter.onComplete()
            } else {
                emitter.onError(SecurityException())
            }
        }
    }

    override fun requestLocationPermission(fragment: Fragment, requestCode: Int) {
        fragment.requestPermissions(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION), requestCode)
    }

    override fun requestLocationPermission(activity: Activity, requestCode: Int) {
        ActivityCompat.requestPermissions(activity, arrayOf(Manifest.permission.ACCESS_FINE_LOCATION), requestCode)
    }

    private fun hasPermission(context: Context, permission: String): Boolean {
        return ContextCompat.checkSelfPermission(context, permission) == PERMISSION_GRANTED
    }
}
