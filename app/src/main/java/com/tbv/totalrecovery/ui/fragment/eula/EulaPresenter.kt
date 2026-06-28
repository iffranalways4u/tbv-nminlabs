package com.tbv.totalrecovery.ui.fragment.eula

import android.content.SharedPreferences
import com.tbv.totalrecovery.application.AppConstants
import com.tbv.totalrecovery.ui.activity.onboarding.OnboardingPresenter
import javax.inject.Inject

class EulaPresenter @Inject constructor(
    private val view: Eula.View,
    private val sharedPrefs: SharedPreferences
) : Eula.Presenter {

    override fun init() {
        view.showEulaUrl(AppConstants.TERMS_OF_SERVICE_URL)
    }

    override fun onAgreeClicked() {
        sharedPrefs.edit()
            .putBoolean(OnboardingPresenter.HAS_SEEN_EULA, true)
            .apply()

        view.startLogin()
    }
}
