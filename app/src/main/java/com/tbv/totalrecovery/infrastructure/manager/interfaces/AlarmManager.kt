package com.tbv.totalrecovery.infrastructure.manager.interfaces

import org.threeten.bp.LocalDateTime

interface AlarmManager {
    fun scheduleMeetingEndedAlarm(endDate: LocalDateTime)
    fun cancelScheduledAlarm()
}
