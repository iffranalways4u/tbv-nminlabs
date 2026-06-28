package com.tbv.totalrecovery.ui.fragment.forgotPassword

import com.tbv.totalrecovery.RxTrampolineSchedulerRule
import com.tbv.totalrecovery.domain.exception.authentication.InvalidUserException
import com.tbv.totalrecovery.domain.exception.networking.NetworkException
import com.tbv.totalrecovery.domain.exception.networking.TooManyRequestsException
import com.tbv.totalrecovery.infrastructure.manager.interfaces.AuthenticationManager
import io.reactivex.Completable
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner
import org.mockito.kotlin.given
import org.mockito.kotlin.verify

@RunWith(MockitoJUnitRunner::class)
class ForgotPasswordPresenterTest {

    @get:Rule val testSchedulerRule = RxTrampolineSchedulerRule()

    @Mock lateinit var view: ForgotPassword.View
    @Mock lateinit var authenticationManager: AuthenticationManager
    @InjectMocks lateinit var presenter: ForgotPasswordPresenter

    @Test
    fun itShouldDisableSubmitButtonOnStart() {
        presenter.init()
        verify(view).disableSubmitButton()
    }

    @Test
    fun itShouldDisableSubmitButtonIfEmailIsEmpty() {
        presenter.onEmailTextChanged(" ")
        verify(view).disableSubmitButton()
    }

    @Test
    fun itShouldEnableSubmitButton() {
        presenter.onEmailTextChanged("email@test.com")
        verify(view).enableSubmitButton()
    }

    @Test
    fun itShouldSendResetPasswordEmail() {
        given(authenticationManager.sendPasswordResetEmail("email@test.com")).willReturn(Completable.complete())

        presenter.onSubmitClicked("email@test.com")
        verify(view).finishScreen()
    }

    @Test
    fun itShouldShowEmailError() {
        given(authenticationManager.sendPasswordResetEmail("email")).willReturn(
            Completable.error(InvalidUserException())
        )

        presenter.onSubmitClicked("email")
        verify(view).showEmailError()
    }

    @Test
    fun itShouldShowNetworkError() {
        given(authenticationManager.sendPasswordResetEmail("email")).willReturn(
            Completable.error(NetworkException())
        )

        presenter.onSubmitClicked("email")
        verify(view).showNetworkError()
    }

    @Test
    fun itShouldShowTooManyRequestsError() {
        given(authenticationManager.sendPasswordResetEmail("email")).willReturn(
            Completable.error(TooManyRequestsException())
        )

        presenter.onSubmitClicked("email")
        verify(view).showTooManyRequestsError()
    }
}
