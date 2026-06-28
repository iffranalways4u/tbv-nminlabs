package com.tbv.totalrecovery.ui.fragment.login

import com.tbv.totalrecovery.R
import com.tbv.totalrecovery.RxTrampolineSchedulerRule
import com.tbv.totalrecovery.domain.exception.authentication.InvalidCredentialsException
import com.tbv.totalrecovery.domain.exception.authentication.InvalidUserException
import com.tbv.totalrecovery.domain.exception.networking.NetworkException
import com.tbv.totalrecovery.domain.exception.networking.TooManyRequestsException
import com.tbv.totalrecovery.domain.model.Address
import com.tbv.totalrecovery.domain.model.User
import com.tbv.totalrecovery.infrastructure.manager.interfaces.AuthenticationManager
import com.tbv.totalrecovery.infrastructure.networking.graphql.request.type.SobrietyDateType
import com.tbv.totalrecovery.infrastructure.networking.request.UserService
import io.reactivex.Completable
import io.reactivex.Single
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.ArgumentMatchers
import org.mockito.BDDMockito.given
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.Mockito.never
import org.mockito.Mockito.verify
import org.mockito.junit.MockitoJUnit
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class LoginPresenterTest {

    @get:Rule val testSchedulerRule = RxTrampolineSchedulerRule()
    @get:Rule val rule = MockitoJUnit.rule()

    @Mock lateinit var view: Login.View
    @Mock lateinit var authenticationManager: AuthenticationManager
    @Mock lateinit var userService: UserService
    @InjectMocks lateinit var presenter: LoginPresenter

    private val user =
        User(
            "first", "last", "0123", null, Address("street", "city", "state", "zip"), null, SobrietyDateType.SOBER,
            0, 0, 0, 0, emptyList(), null, null
        )

    @Test
    fun itShouldDisableNextButtonOnStart() {
        presenter.init()
        verify(view).disableNextButton()
    }

    @Test
    fun itShouldHideEmailError() {
        given(view.getEmail()).willReturn("test")
        given(view.getPassword()).willReturn("password")

        presenter.onEmailTextChanged()
        verify(view).hideEmailError()
    }

    @Test
    fun itShouldHidePasswordError() {
        given(view.getEmail()).willReturn("test")
        given(view.getPassword()).willReturn("password")

        presenter.onPasswordTextChanged()
        verify(view).hidePasswordError()
    }

    @Test
    fun itShouldEnableNextButton() {
        given(view.getEmail()).willReturn("test")
        given(view.getPassword()).willReturn("password")

        presenter.onPasswordTextChanged()
        verify(view).enableNextButton()
    }

    @Test
    fun itShouldDisableNextButton() {
        given(view.getEmail()).willReturn("test")
        given(view.getPassword()).willReturn("")

        presenter.onPasswordTextChanged()
        verify(view).disableNextButton()
    }

    @Test
    fun itShouldShowEmailError() {
        given(view.getEmail()).willReturn("test@test")
        presenter.onNextClicked()
        verify(view).showEmailError(R.string.login_email_invalid)
    }

    @Test
    fun itShouldStartMainScreenIfUserHasProfilePhoto() {
        given(view.getEmail()).willReturn("test@test.com")
        given(view.getPassword()).willReturn("password")
        val userWithPhoto = User(
            "first", "last", "0123", "photoUrl", Address("street", "city", "state", "zip"),
            null, SobrietyDateType.SOBER, 0, 0, 0, 0, emptyList(), null, null
        )
        given(userService.getUser()).willReturn(Single.just(userWithPhoto))
        given(authenticationManager.logIn("test@test.com", "password")).willReturn(Completable.complete())
        presenter.onNextClicked()

        verify(view).startMainScreen()
        verify(view).finishScreen()
    }

    @Test
    fun itShouldShowSobrietyBirthdayScreen() {
        given(view.getEmail()).willReturn("test@test.com")
        given(view.getPassword()).willReturn("password")
        given(userService.getUser()).willReturn(Single.just(user))
        given(authenticationManager.logIn("test@test.com", "password")).willReturn(Completable.complete())
        presenter.onNextClicked()

        verify(view).startSobrietyBirthdayScreen()
    }

    @Test
    fun itShouldStartSobrietyBirthdayWhenDoneIsClicked() {
        given(view.getEmail()).willReturn("test@test.com")
        given(view.getPassword()).willReturn("password")
        given(userService.getUser()).willReturn(Single.just(user))
        given(authenticationManager.logIn("test@test.com", "password")).willReturn(Completable.complete())
        presenter.onDoneClicked()

        verify(view).startSobrietyBirthdayScreen()
    }

    @Test
    fun itShouldShowInvalidUserError() {
        given(view.getEmail()).willReturn("test@test.com")
        given(view.getPassword()).willReturn("password")
        given(userService.getUser()).willReturn(Single.just(user))
        given(authenticationManager.logIn("test@test.com", "password"))
            .willReturn(Completable.error(InvalidUserException()))
        presenter.onNextClicked()

        verify(view).showEmailError(R.string.login_email_not_found)
        verify(view, never()).startSobrietyBirthdayScreen()
    }

    @Test
    fun itShouldShowInvalidCredentialsError() {
        given(view.getEmail()).willReturn("test@test.com")
        given(view.getPassword()).willReturn("password")
        given(userService.getUser()).willReturn(Single.just(user))
        given(authenticationManager.logIn("test@test.com", "password"))
            .willReturn(Completable.error(InvalidCredentialsException()))
        presenter.onNextClicked()

        verify(view).showPasswordError(R.string.login_password_incorrect)
        verify(view, never()).startSobrietyBirthdayScreen()
    }

    @Test
    fun itShouldShowNetworkError() {
        given(view.getEmail()).willReturn("test@test.com")
        given(view.getPassword()).willReturn("password")
        given(userService.getUser()).willReturn(Single.just(user))
        given(authenticationManager.logIn("test@test.com", "password"))
            .willReturn(Completable.error(NetworkException()))
        presenter.onNextClicked()

        verify(view).showEmailError(R.string.global_network_error)
        verify(view, never()).startSobrietyBirthdayScreen()
    }

    @Test
    fun itShouldShowTooManyAttemptsError() {
        given(view.getEmail()).willReturn("test@test.com")
        given(view.getPassword()).willReturn("password")
        given(userService.getUser()).willReturn(Single.just(user))
        given(authenticationManager.logIn("test@test.com", "password"))
            .willReturn(Completable.error(TooManyRequestsException()))
        presenter.onNextClicked()

        verify(view).showEmailError(R.string.global_too_many_requests)
        verify(view, never()).startSobrietyBirthdayScreen()
    }

    @Test
    fun itShouldDoNothingIfDoneIsClickedButFieldsAreNotFilled() {
        given(view.getEmail()).willReturn("test@test.com")
        given(view.getPassword()).willReturn("")
        presenter.onDoneClicked()

        verify(authenticationManager, never()).logIn(ArgumentMatchers.anyString(), ArgumentMatchers.anyString())
        verify(view, never()).startSobrietyBirthdayScreen()
    }

    @Test
    fun itShouldShowForgotPasswordDialog() {
        presenter.onForgotPasswordClicked()
        verify(view).showForgotPasswordDialog()
    }
}
