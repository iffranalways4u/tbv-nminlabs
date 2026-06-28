package com.tbv.totalrecovery.ui.fragment.changePassword

import com.tbv.totalrecovery.RxTrampolineSchedulerRule
import com.tbv.totalrecovery.domain.exception.authentication.ReauthenticateException
import com.tbv.totalrecovery.domain.exception.authentication.WeakPasswordException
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
class ChangePasswordPresenterTest {

    @get:Rule val testSchedulerRule = RxTrampolineSchedulerRule()

    @Mock lateinit var view: ChangePassword.View
    @Mock lateinit var authenticationManager: AuthenticationManager
    @InjectMocks lateinit var presenter: ChangePasswordPresenter

    @Test
    fun itShouldChangePassword() {
        given(authenticationManager.changePassword("newPassword", "oldPassword")).willReturn(Completable.complete())

        presenter.onSaveClicked("newPassword", "oldPassword")
        verify(view).finishScreen()
    }

    @Test
    fun itShouldHideOldPasswordErrors() {
        presenter.onOldPasswordTextChanged()
        verify(view).hideOldPasswordErrors()
    }

    @Test
    fun itShouldHideNewPasswordErrors() {
        presenter.onNewPasswordTextChanged()
        verify(view).hideNewPasswordErrors()
    }

    @Test
    fun itShouldShowWrongOldPassword() {
        given(authenticationManager.changePassword("newPassword", "oldPassword")).willReturn(
            Completable.error(ReauthenticateException())
        )

        presenter.onSaveClicked("newPassword", "oldPassword")
        verify(view).showWrongOldPassword()
    }

    @Test
    fun itShouldShowInvalidPassword() {
        given(authenticationManager.changePassword("newPassword", "oldPassword")).willReturn(
            Completable.error(WeakPasswordException())
        )

        presenter.onSaveClicked("newPassword", "oldPassword")
        verify(view).showInvalidPassword()
    }

    @Test
    fun itShouldShowNetworkError() {
        given(authenticationManager.changePassword("newPassword", "oldPassword")).willReturn(
            Completable.error(NetworkException())
        )

        presenter.onSaveClicked("newPassword", "oldPassword")
        verify(view).showNetworkError()
    }

    @Test
    fun itShouldShowTooManyRequestsException() {
        given(authenticationManager.changePassword("newPassword", "oldPassword")).willReturn(
            Completable.error(TooManyRequestsException())
        )

        presenter.onSaveClicked("newPassword", "oldPassword")
        verify(view).showTooManyRequestsError()
    }
}
