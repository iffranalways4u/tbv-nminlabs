package com.tbv.totalrecovery.ui.activity.meetingDetails

import android.app.Activity
import android.content.Context
import com.google.android.gms.maps.model.LatLng
import com.tbv.totalrecovery.domain.model.Attendance
import com.tbv.totalrecovery.domain.model.CheckInMode
import com.tbv.totalrecovery.domain.model.Meeting
import com.tbv.totalrecovery.domain.model.Program
import com.tbv.totalrecovery.domain.model.Validation
import com.tbv.totalrecovery.ui.fragment.base.AddMeeting
import com.tbv.totalrecovery.ui.fragment.base.Map

interface MeetingDetails {
    interface View : Map.View, AddMeeting.View {
        fun showAttendanceInformation(validation: Validation, notes: String?, rating: Int?)
        fun showMeetingInformation(
            name: String,
            time: String,
            dateTime: String,
            street: String,
            city: String,
            state: String,
            distance: String?,
            program: Program,
            allowsVirtual: Boolean
        )

        fun updateDistance(distance: String?)

        fun hideButtons()

        fun showAlreadyCheckedInHint()
        fun showTooFarAwayHint()
        fun showTooEarlyHint(timeRemaining: String)
        fun showTooLateHint()
        fun showCheckInHint(meetingName: String)

        fun showAlreadyCheckedInDialog()
        fun showTooEarlyDialog(timeRemaining: String)
        fun showTooFarAwayDialog()
        fun showVirtualMeetingDialog(password: String?)

        fun startNavigationScreen(latLng: LatLng)
        fun startCheckInScreen(meetingId: String, overrideLocation: LatLng?, checkInMode: CheckInMode)
        fun startCheckedInScreen(attendance: Attendance)

        fun showProgressBar()
        fun hideProgressBar()
        fun finishScreen()

        fun sendEmail(recipient: String, subject: String, body: String)
    }

    interface Presenter : Map.Presenter, AddMeeting.Presenter {
        fun init(attendance: Attendance)
        fun init(meeting: Meeting)

        fun onMapClicked()
        fun onGetDirectionsClicked()
        fun onCheckInClicked()
        fun onAddToCalendarClicked(context: Context)
        fun onReportProblemClicked()
        fun onCheckInWithOverriddenLocation()
        fun onCheckInVirtual()

        fun onRequestPermissionsResult(activity: Activity, requestCode: Int, grantResults: IntArray)
        fun onActivityResult(activity: Activity, requestCode: Int, resultCode: Int)

        fun onResume(activity: Activity)
        fun onDestroy()
    }
}
