package com.tbv.totalrecovery.infrastructure.manager.interfaces

import android.content.Context
import com.tbv.totalrecovery.domain.model.Meeting

interface CalendarManager {
    fun addToCalendar(context: Context, meeting: Meeting)
}
