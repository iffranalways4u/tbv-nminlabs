package com.tbv.totalrecovery.ui.activity.onboarding

import android.content.SharedPreferences
import javax.inject.Inject

class OnboardingPresenter @Inject constructor(
    private val view: Onboarding.View,
    private val sharedPrefs: SharedPreferences
) : Onboarding.Presenter {

    companion object {
        const val HAS_SEEN_EULA = "com.tbv.hasSeenEula"
    }

    override fun init() {
        if (sharedPrefs.getBoolean(HAS_SEEN_EULA, false)) {
            view.startLogin()
        } else {
            view.startEula()
        }
    }
}
