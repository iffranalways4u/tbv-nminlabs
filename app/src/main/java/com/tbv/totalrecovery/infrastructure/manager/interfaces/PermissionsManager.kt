package com.tbv.totalrecovery.infrastructure.manager.interfaces

import android.app.Activity
import android.content.Context
import androidx.fragment.app.Fragment
import io.reactivex.Completable

interface PermissionsManager {
    fun isPermissionGranted(grantResults: IntArray): Boolean
    fun hasReadContactsPermission(context: Context): Boolean
    fun requestReadContactsPermission(activity: Activity, requestCode: Int)
    fun hasLocationPermission(context: Context): Boolean
    fun checkLocationPermission(context: Context): Completable
    fun requestLocationPermission(fragment: Fragment, requestCode: Int)
    fun requestLocationPermission(activity: Activity, requestCode: Int)
}
