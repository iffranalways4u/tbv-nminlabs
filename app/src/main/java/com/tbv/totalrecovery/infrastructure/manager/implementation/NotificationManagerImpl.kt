package com.tbv.totalrecovery.infrastructure.manager.implementation

import android.app.NotificationChannel
import android.app.PendingIntent
import android.app.PendingIntent.FLAG_IMMUTABLE
import android.app.PendingIntent.FLAG_UPDATE_CURRENT
import android.content.Context
import android.content.Intent
import android.media.RingtoneManager
import android.media.RingtoneManager.TYPE_NOTIFICATION
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationCompat.PRIORITY_MAX
import androidx.core.content.ContextCompat
import com.tbv.totalrecovery.R
import com.tbv.totalrecovery.domain.model.Attendance
import com.tbv.totalrecovery.domain.model.CheckInMode
import com.tbv.totalrecovery.infrastructure.manager.interfaces.NotificationManager
import com.tbv.totalrecovery.ui.activity.checkIn.CheckInActivity
import com.tbv.totalrecovery.ui.activity.checkedIn.CheckedInActivity

class NotificationManagerImpl(private val notificationManager: android.app.NotificationManager) : NotificationManager {

    companion object {
        private const val NOTIFICATION_CHANNEL_ID = "TBV"
        private const val NOTIFICATION_CHANNEL_NAME = "TBV"

        private const val CHECK_IN_NOTIFICATION_ID = 1
        private const val AUTOMATIC_CHECK_OUT_NOTIFICATION_ID = 2
        private const val APPROACHING_OUT_OF_RANGE_CHECK_OUT_NOTIFICATION_ID = 3
        private const val MEETING_ENDED_NOTIFICATION_ID = 4
    }

    private val notificationChannelId: String by lazy {
        createNotificationChannel()
        NOTIFICATION_CHANNEL_ID
    }

    override fun showCheckInNotification(context: Context, meetingId: String, meetingName: String) {
        val activity = CheckInActivity.newInstance(
            context, meetingId, null, null,
            CheckInMode.IN_PERSON
        )
        val resultPendingIntent = createPendingIntent(context, activity)
        showNotification(
            context,
            CHECK_IN_NOTIFICATION_ID,
            context.getString(R.string.check_in_notification_title),
            context.getString(R.string.check_in_notification_description, meetingName),
            false,
            resultPendingIntent
        )
    }

    override fun showAutomaticCheckOutNotification(context: Context, attendance: Attendance) {
        val resultPendingIntent = createPendingIntent(context, CheckedInActivity.newInstance(context, attendance))
        showNotification(
            context,
            AUTOMATIC_CHECK_OUT_NOTIFICATION_ID,
            context.getString(R.string.check_out_automatic_notification_title),
            context.getString(R.string.check_out_automatic_notification_content, attendance.meeting.name),
            true,
            resultPendingIntent
        )
    }

    override fun showApproachingOutOfRangeCheckOutNotification(context: Context, attendance: Attendance) {
        val resultPendingIntent = createPendingIntent(context, CheckedInActivity.newInstance(context, attendance))
        showNotification(
            context,
            APPROACHING_OUT_OF_RANGE_CHECK_OUT_NOTIFICATION_ID,
            context.getString(R.string.check_out_approaching_out_of_range_notification_title),
            context.getString(R.string.check_out_approaching_out_of_range_notification_content),
            false,
            resultPendingIntent
        )
    }

    override fun showMeetingEndedNotification(context: Context, attendance: Attendance) {
        val resultPendingIntent = createPendingIntent(context, CheckedInActivity.newInstance(context, attendance))
        showNotification(
            context,
            MEETING_ENDED_NOTIFICATION_ID,
            context.getString(R.string.checked_in_meeting_ended_notification_title),
            context.getString(R.string.checked_in_meeting_ended_notification_description),
            false,
            resultPendingIntent
        )
    }

    private fun showNotification(
        context: Context,
        notificationId: Int,
        title: String,
        text: String,
        ongoing: Boolean,
        intent: PendingIntent
    ) {
        val builder = NotificationCompat.Builder(context, notificationChannelId)
            .setSmallIcon(R.drawable.ic_notification_logo)
            .setColor(ContextCompat.getColor(context, R.color.gray_dark))
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText(text)
            )
            .setAutoCancel(true)
            .setOngoing(ongoing)
            .setSound(RingtoneManager.getDefaultUri(TYPE_NOTIFICATION))
            .setPriority(PRIORITY_MAX)
            .setContentIntent(intent)

        notificationManager.notify(notificationId, builder.build())
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            return
        }

        val notificationChannel = NotificationChannel(
            NOTIFICATION_CHANNEL_ID,
            NOTIFICATION_CHANNEL_NAME,
            android.app.NotificationManager.IMPORTANCE_HIGH
        )
        notificationManager.createNotificationChannel(notificationChannel)
    }

    override fun cancelCheckInNotification() {
        notificationManager.cancel(CHECK_IN_NOTIFICATION_ID)
    }

    override fun cancelAutomaticCheckOutNotification() {
        notificationManager.cancel(AUTOMATIC_CHECK_OUT_NOTIFICATION_ID)
    }

    override fun cancelApproachingOutOfRangeCheckOutNotification() {
        notificationManager.cancel(APPROACHING_OUT_OF_RANGE_CHECK_OUT_NOTIFICATION_ID)
    }

    override fun cancelMeetingEndedNotification() {
        notificationManager.cancel(MEETING_ENDED_NOTIFICATION_ID)
    }

    override fun cancelAll() {
        notificationManager.cancelAll()
    }

    private fun createPendingIntent(context: Context, intent: Intent): PendingIntent {
        intent.flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        return PendingIntent.getActivity(
            context,
            0,
            intent,
            FLAG_IMMUTABLE or FLAG_UPDATE_CURRENT
        )
    }
}
