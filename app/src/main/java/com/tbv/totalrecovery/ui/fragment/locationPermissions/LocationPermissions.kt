package com.tbv.totalrecovery.ui.fragment.locationPermissions

import android.content.Context
import androidx.fragment.app.Fragment

interface LocationPermissions {
    interface View {
        fun startProfilePhotoScreen()
        fun finishScreen()
    }

    interface Presenter {
        fun init(context: Context)
        fun onAllowClicked(fragment: Fragment)
        fun onRequestPermissionsResult()
    }
}
