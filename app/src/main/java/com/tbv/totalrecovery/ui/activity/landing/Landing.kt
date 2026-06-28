package com.tbv.totalrecovery.ui.activity.landing

import com.tbv.totalrecovery.domain.dto.LandingScreen

interface Landing {
    interface View {
        fun showLandingScreens(screens: List<LandingScreen>)
        fun startOnboarding()
        fun startMainScreen()
        fun startPhotoScreen()
        fun finishScreen()
        fun sendRequestAccessEmail(receipient: String)
    }

    interface Presenter {
        fun init()
        fun onLoginClicked()
        fun onRequestAccessClicked()
    }
}
