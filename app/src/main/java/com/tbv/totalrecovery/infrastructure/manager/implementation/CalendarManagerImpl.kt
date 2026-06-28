package com.tbv.totalrecovery.infrastructure.manager.implementation

import android.content.Context
import android.content.Intent
import android.provider.CalendarContract
import com.tbv.totalrecovery.R
import com.tbv.totalrecovery.domain.model.Meeting
import com.tbv.totalrecovery.domain.util.DateUtils
import com.tbv.totalrecovery.infrastructure.manager.interfaces.CalendarManager

class CalendarManagerImpl(private val dateUtils: DateUtils) : CalendarManager {

    override fun addToCalendar(context: Context, meeting: Meeting) {
        val startDate = dateUtils.toEpochMillis(meeting.nextMeeting)
        val endDate = startDate.plus(meeting.duration.toMillis())
        val address = context.getString(
            R.string.meetings_address,
            meeting.address.street,
            meeting.address.city,
            meeting.address.state
        )

        val intent = Intent(Intent.ACTION_INSERT)
            .setData(CalendarContract.Events.CONTENT_URI)
            .putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, startDate)
            .putExtra(CalendarContract.EXTRA_EVENT_END_TIME, endDate)
            .putExtra(CalendarContract.Events.RRULE, "FREQ=WEEKLY")
            .putExtra(CalendarContract.Events.TITLE, meeting.name)
            .putExtra(CalendarContract.Events.EVENT_LOCATION, address)
            .putExtra(CalendarContract.Events.AVAILABILITY, CalendarContract.Events.AVAILABILITY_BUSY)

        context.startActivity(intent)
    }
}
