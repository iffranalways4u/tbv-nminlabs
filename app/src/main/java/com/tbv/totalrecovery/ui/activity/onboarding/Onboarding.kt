package com.tbv.totalrecovery.ui.activity.onboarding

interface Onboarding {
    interface View {
        fun startEula()
        fun startLogin()
    }

    interface Presenter {
        fun init()
    }
}
