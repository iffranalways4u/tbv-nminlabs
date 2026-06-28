package com.tbv.totalrecovery.ui.activity.checkIn

import android.content.Context
import android.net.Uri
import android.widget.ImageView
import androidx.annotation.RawRes
import androidx.fragment.app.FragmentActivity
import com.tbv.totalrecovery.domain.model.Attendance
import com.tbv.totalrecovery.domain.model.CheckInMode

interface CheckIn {
    interface View {
        fun startAnimation()

        fun showPhotoAuthenticationDialog()
        fun showBiometricAuthenticationCancelledError()
        fun showCheckInError()

        fun startCheckedInScreen(attendance: Attendance)
        fun finishScreen()
    }

    interface Presenter {
        fun init(
            activity: FragmentActivity,
            meetingId: String,
            overrideLocationLat: Double,
            overrideLocationLng: Double,
            checkInMode: CheckInMode
        )
        fun loadGif(context: Context, @RawRes gif: Int, imageView: ImageView)

        fun onPhotoVerificationDialogClosed()
        fun onPhotoVerificationDialogFinished(imageUri: Uri)

        fun onDestroy()
    }
}
