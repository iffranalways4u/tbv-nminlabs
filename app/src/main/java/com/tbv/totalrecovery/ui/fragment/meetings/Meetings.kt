package com.tbv.totalrecovery.ui.fragment.meetings

import androidx.fragment.app.Fragment
import com.tbv.totalrecovery.domain.model.Attendance
import com.tbv.totalrecovery.domain.model.Meeting
import com.tbv.totalrecovery.ui.fragment.base.LoadingView
import org.threeten.bp.LocalDateTime

interface Meetings {
    interface View : LoadingView {
        fun showFavoriteMeetings(meetings: List<Meeting>)
        fun showPastMeetings(attendance: List<Attendance>)
        fun startFavoriteMeetingDetail(meeting: Meeting)
        fun startPastMeetingDetail(attendance: Attendance)
        fun removeMeeting(meetingId: String)
        fun startSearchScreen()

        fun showFavoriteMeetingsRefreshView()
        fun hideFavoriteMeetingsRefreshView()
        fun showPastMeetingsRefreshView()
        fun hidePastMeetingsRefreshView()
    }

    interface Presenter {
        fun onFavoriteMeetingClicked(meeting: Meeting)
        fun onPastMeetingClicked(attendance: Attendance)
        fun loadPastMeetings()
        fun loadFavoriteMeetings(fragment: Fragment)

        fun formatTime(date: LocalDateTime): String
        fun formatDateTime(date: LocalDateTime, timeZoneId: String): String
        fun formatDistance(distance: Double): String
        fun onRemoveClicked(meetingId: String)
        fun onSearchMeetingsClicked()

        fun onRequestPermissionsResult(fragment: Fragment, requestCode: Int, grantResults: IntArray)
        fun onActivityResult(fragment: Fragment, requestCode: Int, resultCode: Int)
        fun onDestroy()
    }
}
