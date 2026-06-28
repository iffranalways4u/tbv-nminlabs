package com.tbv.totalrecovery.ui.activity.meetingNotes

interface MeetingNotes {

    interface View {
        fun goToMeeting(url: String)
    }

    interface Presenter {
        fun setNotes(notes: String)
    }
}
