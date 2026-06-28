package com.tbv.totalrecovery.ui.fragment.login

import android.util.Patterns
import com.tbv.totalrecovery.R
import com.tbv.totalrecovery.domain.exception.authentication.InvalidCredentialsException
import com.tbv.totalrecovery.domain.exception.authentication.InvalidUserException
import com.tbv.totalrecovery.domain.exception.networking.NetworkException
import com.tbv.totalrecovery.domain.exception.networking.TooManyRequestsException
import com.tbv.totalrecovery.infrastructure.manager.interfaces.AuthenticationManager
import com.tbv.totalrecovery.infrastructure.networking.request.UserService
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.addTo
import javax.inject.Inject

class LoginPresenter @Inject constructor(
    private val view: Login.View,
    private val authenticationManager: AuthenticationManager,
    private val userService: UserService
) : Login.Presenter {

    private val disposables = CompositeDisposable()

    override fun init() {
        view.disableNextButton()
    }

    override fun onEmailTextChanged() {
        view.hideEmailError()
        checkRequiredFields()
    }

    override fun onPasswordTextChanged() {
        view.hidePasswordError()
        checkRequiredFields()
    }

    override fun onForgotPasswordClicked() {
        view.showForgotPasswordDialog()
    }

    override fun onDoneClicked() {
        if (fieldsAreFilled()) onNextClicked()
    }

    override fun onNextClicked() {
        if (!Patterns.EMAIL_ADDRESS.matcher(view.getEmail()).matches()) {
            view.showEmailError(R.string.login_email_invalid)
            return
        }

        authenticationManager.logIn(view.getEmail(), view.getPassword())
            .andThen(userService.getUser())
            .observeOn(AndroidSchedulers.mainThread())
            .doOnSubscribe { view.showProgressBar() }
            .doAfterTerminate { view.hideProgressBar() }
            .subscribe({ user ->
                if (user.photoUrl != null) {
                    // User already finished onboarding
                    view.startMainScreen()
                    view.finishScreen()
                } else {
                    view.startSobrietyBirthdayScreen()
                }
            }, { exception ->
                when (exception) {
                    is InvalidUserException -> view.showEmailError(R.string.login_email_not_found)
                    is InvalidCredentialsException -> view.showPasswordError(R.string.login_password_incorrect)
                    is NetworkException -> view.showEmailError(R.string.global_network_error)
                    is TooManyRequestsException -> view.showEmailError(R.string.global_too_many_requests)
                }
            })
            .addTo(disposables)
    }

    private fun checkRequiredFields() {
        if (fieldsAreFilled()) {
            view.enableNextButton()
        } else {
            view.disableNextButton()
        }
    }

    private fun fieldsAreFilled() = !view.getEmail().isBlank() && !view.getPassword().isBlank()

    override fun onDestroy() {
    }
}
