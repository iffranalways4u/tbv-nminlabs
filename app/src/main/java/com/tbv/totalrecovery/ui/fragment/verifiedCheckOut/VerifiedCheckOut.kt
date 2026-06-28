package com.tbv.totalrecovery.ui.fragment.verifiedCheckOut

import com.tbv.totalrecovery.ui.fragment.base.AddMeeting
import org.threeten.bp.LocalDateTime

interface VerifiedCheckOut {
    interface View : AddMeeting.View {
        fun showMeetingInformation(meetingName: String, meetingDate: String)
        fun enableDoneButton()
        fun disableDoneButton()
        fun getRating(): Int?

        fun startAddNoteScreen()
        fun changeToEditNoteButton()
        fun changeToAddNoteButton()
        fun getNotes(): String?
        fun share()

        fun finishScreen(notes: String?, rating: Int?)
        fun finishScreen()
    }

    interface Presenter : AddMeeting.Presenter {
        fun init(meetingId: String, meetingName: String, meetingDate: LocalDateTime, timeZoneId: String)

        fun onRatingSelected()
        fun onAddNoteClicked()
        fun onNotesAdded(notes: String?)
        fun onDoneClicked()
        fun onCloseClicked()
        fun onShareClicked()

        fun onDestroy()
    }
}
