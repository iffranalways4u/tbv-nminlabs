package com.tbv.totalrecovery.ui.fragment.home

import android.content.Context
import android.widget.ImageView
import com.tbv.totalrecovery.domain.model.Meeting
import com.tbv.totalrecovery.domain.model.Program
import com.tbv.totalrecovery.domain.model.User
import com.tbv.totalrecovery.ui.fragment.base.LoadingView

interface Home {
    interface View : LoadingView {
        fun showTagline(tagline: String)
        fun showOrganization(logoUrl: String?, orgName: String)
        fun showUserData(user: User)
        fun showNearestMeeting(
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
        fun hideNearestMeeting()
        fun startMeetingDetail(meeting: Meeting)
        fun startVerifiedAttendedMeetings()
        fun startCreateMeeting()
    }

    interface Presenter {
        fun refresh()
        fun loadImage(context: Context, photoUrl: String?, profileImageView: ImageView)

        fun onNearestMeetingClicked()
        fun onMeetingsAttendedClicked()
        fun onCreateMeetingClicked()
        fun onCreatedMeeting(meetingId: String)

        fun onDestroy()
    }
}
