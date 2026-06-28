package com.tbv.totalrecovery.ui.activity.checkedIn

import android.app.Activity
import android.net.Uri
import androidx.fragment.app.FragmentActivity
import com.tbv.totalrecovery.domain.model.Attendance
import com.tbv.totalrecovery.ui.fragment.base.LoadingView
import com.tbv.totalrecovery.ui.fragment.base.Map
import org.threeten.bp.LocalDateTime

interface CheckedIn {
    interface View : Map.View, LoadingView {
        fun showVirtualMeeting()
        fun setUpActionBar(title: String)

        fun showVerifiedCheckoutDialog(
            meetingId: String,
            meetingName: String,
            meetingDate: LocalDateTime,
            timeZoneId: String
        )
        fun showTooFarCheckoutDialog(meetingName: String, meetingDate: LocalDateTime, timeZoneId: String)
        fun showTooEarlyCheckoutDialog(meetingName: String, meetingDate: LocalDateTime, timeZoneId: String)
        fun showTooLateCheckOutDialog(meetingName: String, meetingDate: LocalDateTime, timeZoneId: String)
        fun showPhotoAuthenticationDialog()
        fun showBiometricAuthenticationCancelledError()
        fun showCheckoutErrorToast()

        fun enableCheckOutButton()
        fun disableCheckOutButton()
        fun showMeetingInProgressStatus()
        fun showMeetingInProgressStatusVirtual(password: String?)
        fun showMeetingIsOverStatus()

        fun goToVirtualMeeting(virtualUrl: String?)
        fun goToMeetingNotes(virtualUrl: String?, meetingNotes: String)

        fun finishScreen()
        fun showWrongMeetingUrlMessage()
    }

    interface Presenter : Map.Presenter {
        fun init(activity: Activity, attendance: Attendance)

        fun onCheckOutClicked(activity: FragmentActivity)
        fun onVerifiedCheckoutFinished(notes: String?, rating: Int?)
        fun onTooFarCheckoutDialogFinished(notes: String?)
        fun onTooEarlyCheckoutDialogFinished(notes: String?)
        fun onTooLateCheckoutDialogFinished(notes: String?)
        fun onPhotoAuthenticationDialogFinished(activity: Activity, imageUri: Uri)
        fun onPhotoAuthenticationDialogClosed()

        fun onRequestPermissionsResult(activity: FragmentActivity, requestCode: Int, grantResults: IntArray)
        fun onActivityResult(activity: FragmentActivity, requestCode: Int, resultCode: Int)
        fun onResume()
        fun onPause()
        fun onDestroy()

        fun onGoToVirtualMeeting()
    }
}
