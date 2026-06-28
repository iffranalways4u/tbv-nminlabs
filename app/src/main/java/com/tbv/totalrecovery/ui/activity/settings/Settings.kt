package com.tbv.totalrecovery.ui.activity.settings

interface Settings {
    interface View {
        fun showEditProfile()
    }

    interface Presenter {
        fun init()
    }
}
