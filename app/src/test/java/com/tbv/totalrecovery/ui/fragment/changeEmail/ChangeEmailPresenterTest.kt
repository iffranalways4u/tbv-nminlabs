package com.tbv.totalrecovery.ui.fragment.changeEmail

import com.tbv.totalrecovery.RxTrampolineSchedulerRule
import com.tbv.totalrecovery.domain.exception.authentication.InvalidCredentialsException
import com.tbv.totalrecovery.domain.exception.authentication.ReauthenticateException
import com.tbv.totalrecovery.domain.exception.networking.NetworkException
import com.tbv.totalrecovery.domain.exception.networking.TooManyRequestsException
import com.tbv.totalrecovery.infrastructure.manager.interfaces.AuthenticationManager
import com.tbv.totalrecovery.infrastructure.networking.request.UserService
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
class ChangeEmailPresenterTest {

    @get:Rule val testSchedulerRule = RxTrampolineSchedulerRule()

    @Mock lateinit var view: ChangeEmail.View
    @Mock lateinit var authenticationManager: AuthenticationManager
    @Mock lateinit var userService: UserService
    @InjectMocks lateinit var presenter: ChangeEmailPresenter

    @Test
    fun itShouldShowEmail() {
        given(authenticationManager.getUserEmail()).willReturn("email")

        presenter.init()
        verify(view).showEmail("email")
    }

    @Test
    fun itShouldHideEmailErrors() {
        presenter.onEmailTextChanged()
        verify(view).hideEmailErrors()
    }

    @Test
    fun itShouldHidePasswordErrors() {
        presenter.onPasswordTextChanged()
        verify(view).hidePasswordErrors()
    }

    @Test
    fun itShouldChangeEmail() {
        given(authenticationManager.changeEmail("newEmail", "password")).willReturn(Completable.complete())
        given(userService.updateEmail("newEmail")).willReturn(Completable.complete())

        presenter.onSaveClicked("newEmail", "password")
        verify(view).finishScreen()
    }

    @Test
    fun itShouldShowWrongPassword() {
        given(authenticationManager.changeEmail("newEmail", "password")).willReturn(
            Completable.error(ReauthenticateException())
        )
        given(userService.updateEmail("newEmail")).willReturn(Completable.complete())

        presenter.onSaveClicked("newEmail", "password")
        verify(view).showWrongPassword()
    }

    @Test
    fun itShouldShowInvalidEmail() {
        given(authenticationManager.changeEmail("newEmail", "password")).willReturn(
            Completable.error(InvalidCredentialsException())
        )
        given(userService.updateEmail("newEmail")).willReturn(Completable.complete())

        presenter.onSaveClicked("newEmail", "password")
        verify(view).showInvalidEmail()
    }

    @Test
    fun itShouldShowNetworkError() {
        given(authenticationManager.changeEmail("newEmail", "password")).willReturn(
            Completable.error(NetworkException())
        )
        given(userService.updateEmail("newEmail")).willReturn(Completable.complete())

        presenter.onSaveClicked("newEmail", "password")
        verify(view).showNetworkError()
    }

    @Test
    fun itShouldShowTooManyRequestsError() {
        given(authenticationManager.changeEmail("newEmail", "password")).willReturn(
            Completable.error(TooManyRequestsException())
        )
        given(userService.updateEmail("newEmail")).willReturn(Completable.complete())

        presenter.onSaveClicked("newEmail", "password")
        verify(view).showTooManyRequestsError()
    }
}
