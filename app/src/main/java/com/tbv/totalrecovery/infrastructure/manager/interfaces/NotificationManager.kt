package com.tbv.totalrecovery.infrastructure.manager.interfaces

import android.content.Context
import com.tbv.totalrecovery.domain.model.Attendance

interface NotificationManager {

    fun showCheckInNotification(context: Context, meetingId: String, meetingName: String)
    fun showAutomaticCheckOutNotification(context: Context, attendance: Attendance)
    fun showApproachingOutOfRangeCheckOutNotification(context: Context, attendance: Attendance)
    fun showMeetingEndedNotification(context: Context, attendance: Attendance)
    fun cancelCheckInNotification()
    fun cancelAutomaticCheckOutNotification()
    fun cancelApproachingOutOfRangeCheckOutNotification()
    fun cancelMeetingEndedNotification()
    fun cancelAll()
}
