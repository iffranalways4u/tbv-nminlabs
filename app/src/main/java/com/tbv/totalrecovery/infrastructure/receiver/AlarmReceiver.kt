package com.tbv.totalrecovery.infrastructure.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.tbv.totalrecovery.application.TBVApplication
import com.tbv.totalrecovery.infrastructure.manager.interfaces.NotificationManager
import com.tbv.totalrecovery.infrastructure.repository.MeetingsRepository
import javax.inject.Inject

class AlarmReceiver : BroadcastReceiver() {

    @Inject lateinit var meetingsRepository: MeetingsRepository
    @Inject lateinit var notificationManager: NotificationManager

    override fun onReceive(context: Context?, intent: Intent?) {
        if (context == null) return
        (context.applicationContext as TBVApplication).appComponent.inject(this)

        val attendance = meetingsRepository.getCheckedIn()
        notificationManager.showMeetingEndedNotification(context, attendance ?: return)
    }
}
