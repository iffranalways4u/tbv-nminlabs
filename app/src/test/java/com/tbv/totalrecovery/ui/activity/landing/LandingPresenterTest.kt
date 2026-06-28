package com.tbv.totalrecovery.ui.activity.landing

import com.tbv.totalrecovery.infrastructure.manager.interfaces.AuthenticationManager
import com.tbv.totalrecovery.infrastructure.networking.request.UserService
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class LandingPresenterTest {

    @Mock lateinit var view: Landing.View
    @Mock lateinit var authenticationManager: AuthenticationManager
    @Mock lateinit var userService: UserService
    @InjectMocks lateinit var presenter: LandingPresenter

    @Test
    fun noOp() {
    }

//    @Test
//    fun itShouldShowOnboardingScreens() {
//        val screens = listOf(
//            LandingScreen(R.drawable.ic_logo,
//                R.string.landing_screen_1_title,
//                R.string.landing_screen_1_description),
//            LandingScreen(R.drawable.ic_logo,
//                R.string.landing_screen_2_title,
//                R.string.landing_screen_2_description),
//            LandingScreen(R.drawable.ic_logo,
//                R.string.landing_screen_3_title,
//                R.string.landing_screen_3_description),
//            LandingScreen(R.drawable.ic_logo,
//                R.string.landing_screen_4_title,
//                R.string.landing_screen_4_description))
//
//        presenter.init()
//
//        verify(view).showLandingScreens(screens)
//        verify(view, never()).startMainScreen()
//    }

//    @Test
//    fun itShouldStartMainScreenIfUserIsAuthenticated() {
    // TODO: Fix test
//        given(authenticationManager.isLoggedIn()).willReturn(true)
//        given(authenticationManager.hasProfilePhoto()).willReturn(true)
//
//        presenter.init()
//
//        verify(view).startMainScreen()
//    }

//    @Test
//    fun itShouldStartOnboarding() {
//        presenter.onLoginClicked()
//
//        verify(view).startOnboarding()
//        verify(view).finishScreen()
//    }
}
