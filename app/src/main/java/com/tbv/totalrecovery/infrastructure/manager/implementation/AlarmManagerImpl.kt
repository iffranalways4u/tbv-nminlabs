package com.tbv.totalrecovery.infrastructure.manager.implementation

import android.app.Application
import android.app.PendingIntent
import android.app.PendingIntent.FLAG_CANCEL_CURRENT
import android.app.PendingIntent.FLAG_IMMUTABLE
import android.content.Intent
import com.tbv.totalrecovery.domain.util.DateUtils
import com.tbv.totalrecovery.infrastructure.manager.interfaces.AlarmManager
import com.tbv.totalrecovery.infrastructure.receiver.AlarmReceiver
import org.threeten.bp.LocalDateTime

class AlarmManagerImpl(
    val context: Application,
    private val alarmManager: android.app.AlarmManager,
    private val dateUtils: DateUtils
) : AlarmManager {

    companion object {
        const val NUM_CHECKOUT_REMINDERS = 12
        const val CHECKOUT_REMINDER_INTERVAL_MS = (1000L * 15L)
    }

    private fun pendingIntent(reqCode: Int): PendingIntent {
        return PendingIntent.getBroadcast(
            context,
            reqCode,
            Intent(context, AlarmReceiver::class.java),
            FLAG_IMMUTABLE or FLAG_CANCEL_CURRENT
        )
    }

    override fun scheduleMeetingEndedAlarm(endDate: LocalDateTime) {
        cancelScheduledAlarm()

        repeat(NUM_CHECKOUT_REMINDERS) {
            val index = it
            val intent = pendingIntent(index)
            alarmManager.set(
                android.app.AlarmManager.RTC_WAKEUP,
                dateUtils.toEpochMillis(endDate) + (index * CHECKOUT_REMINDER_INTERVAL_MS),
                intent
            )
        }
    }

    override fun cancelScheduledAlarm() {
        repeat(NUM_CHECKOUT_REMINDERS) {
            val index = it
            val intent = pendingIntent(index)
            alarmManager.cancel(intent)
        }
    }
}
