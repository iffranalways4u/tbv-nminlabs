package com.tbv.totalrecovery.ui.util.permissions

import android.Manifest.permission.ACCESS_BACKGROUND_LOCATION
import android.Manifest.permission.ACCESS_COARSE_LOCATION
import android.Manifest.permission.ACCESS_FINE_LOCATION
import android.Manifest.permission.POST_NOTIFICATIONS
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment

fun getLocationPermissions() = arrayOf(
    ACCESS_FINE_LOCATION,
    ACCESS_COARSE_LOCATION
)

fun Activity.openAppSettings() {
    val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
    val uri: Uri = Uri.fromParts("package", this.packageName, null)
    intent.data = uri
    startActivity(intent)
}

fun Fragment.openAppSettings() {
    requireActivity().openAppSettings()
}

/**
 * Checks if app has all necessary location permissions (precise location and background location).
 */
fun Context.hasLocationPermissions(): Boolean {
    if (!hasPermission(ACCESS_FINE_LOCATION)) return false
    if (!hasBackgroundLocationPermission()) return false
    return true
}

fun Context.hasBackgroundLocationPermission(): Boolean {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && !hasPermission(ACCESS_BACKGROUND_LOCATION)) return false
    return true
}

/**
 * Checks if app has notification permission (required for Android 13+).
 * Returns true for Android versions below 13 as notification permission is not required.
 */
fun Context.hasNotificationPermission(): Boolean {
    return Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU || hasPermission(POST_NOTIFICATIONS)
}

private fun Context.hasPermission(permission: String): Boolean =
    ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED
