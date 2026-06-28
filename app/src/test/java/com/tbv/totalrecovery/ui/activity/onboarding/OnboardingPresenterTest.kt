package com.tbv.totalrecovery.ui.activity.onboarding

import android.content.SharedPreferences
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.Mockito.verify
import org.mockito.junit.MockitoJUnitRunner
import org.mockito.kotlin.whenever

@RunWith(MockitoJUnitRunner::class)
class OnboardingPresenterTest {

    @Mock lateinit var view: Onboarding.View
    @Mock lateinit var prefs: SharedPreferences
    @InjectMocks lateinit var presenter: OnboardingPresenter

    @Test
    fun itShouldStartLogin() {
        whenever(prefs.getBoolean(OnboardingPresenter.HAS_SEEN_EULA, false)).thenReturn(true)
        presenter.init()
        verify(view).startLogin()
    }

    @Test
    fun itShouldStartEula() {
        whenever(prefs.getBoolean(OnboardingPresenter.HAS_SEEN_EULA, false)).thenReturn(false)
        presenter.init()
        verify(view).startEula()
    }
}
