package com.tbv.totalrecovery.ui.activity.createMeeting

interface CreateMeeting {
    interface View {
        fun prepopulateLocation(street: String?, city: String?, state: String?, zip: String?)
        fun setOrgOnlyVisible(visible: Boolean)
        fun finish(meetingId: String)
        fun showProgressBar()
        fun hideProgressBar()
        fun showGenericError()
    }

    interface Presenter {
        fun init()
        fun fetchLocationAndAddress()
        fun save(
            name: String,
            program: String,
            startTime: String,
            endTime: String,
            street: String,
            city: String,
            state: String,
            zip: String,
            orgOnly: Boolean?
        )

        fun onDestroy()
    }
}
