package com.tbv.totalrecovery.ui.fragment.verifiedAttendedMeetings

import com.tbv.totalrecovery.domain.model.Attendance
import com.tbv.totalrecovery.ui.fragment.base.LoadingView
import org.threeten.bp.LocalDateTime

interface VerifiedAttendedMeetings {
    interface View : LoadingView {
        fun showVerifiedAttendedMeetings(attendance: List<Attendance>)
        fun startPastMeetingDetail(attendance: Attendance)
        fun startSearchScreen()
    }

    interface Presenter {
        fun refresh()

        fun formatTime(date: LocalDateTime): String
        fun formatDateTime(date: LocalDateTime, timeZoneId: String): String
        fun onPastMeetingClicked(attendance: Attendance)
        fun onSearchMeetingsClicked()

        fun onDestroy()
    }
}
