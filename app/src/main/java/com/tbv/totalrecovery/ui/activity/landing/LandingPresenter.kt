package com.tbv.totalrecovery.ui.activity.landing

import com.tbv.totalrecovery.R
import com.tbv.totalrecovery.application.AppConstants
import com.tbv.totalrecovery.domain.dto.LandingScreen
import com.tbv.totalrecovery.infrastructure.manager.interfaces.AuthenticationManager
import com.tbv.totalrecovery.infrastructure.networking.request.UserService
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.addTo
import javax.inject.Inject

class LandingPresenter @Inject constructor(
    private val view: Landing.View,
    private val authenticationManager: AuthenticationManager,
    private val userService: UserService
) : Landing.Presenter { //

    private val disposables = CompositeDisposable()

    override fun init() {
        view.showLandingScreens(getLandingScreens())

        userService.getUser()
            .observeOn(AndroidSchedulers.mainThread())
            .subscribe({ user ->

                if (authenticationManager.isLoggedIn()) {
                    if (user.photoUrl == null) {
                        view.startPhotoScreen()
                        view.finishScreen()
                    } else {
                        view.startMainScreen()
                        view.finishScreen()
                    }
                }
            }, { _ ->
                view.startPhotoScreen()
                view.finishScreen()
            })
            .addTo(disposables)
    }

    override fun onRequestAccessClicked() {
        view.sendRequestAccessEmail(AppConstants.EMAIL_SUPPORT)
    }

    private fun getLandingScreens(): List<LandingScreen> = listOf(
        LandingScreen(
            R.drawable.ic_logo,
            R.string.landing_screen_1_title,
            R.string.landing_screen_1_description
        ),
        LandingScreen(
            R.drawable.ic_logo,
            R.string.landing_screen_2_title,
            R.string.landing_screen_2_description
        ),
        LandingScreen(
            R.drawable.ic_logo,
            R.string.landing_screen_3_title,
            R.string.landing_screen_3_description
        ),
        LandingScreen(
            R.drawable.ic_logo,
            R.string.landing_screen_4_title,
            R.string.landing_screen_4_description
        )
    )

    override fun onLoginClicked() {
        view.startOnboarding()
        view.finishScreen()
    }
}
