package com.tbv.totalrecovery.ui.fragment.forgotPassword

import com.tbv.totalrecovery.domain.exception.authentication.InvalidCredentialsException
import com.tbv.totalrecovery.domain.exception.authentication.InvalidUserException
import com.tbv.totalrecovery.domain.exception.networking.NetworkException
import com.tbv.totalrecovery.domain.exception.networking.TooManyRequestsException
import com.tbv.totalrecovery.infrastructure.manager.interfaces.AuthenticationManager
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.addTo
import javax.inject.Inject

class ForgotPasswordPresenter @Inject constructor(
    private val view: ForgotPassword.View,
    private val authenticationManager: AuthenticationManager
) : ForgotPassword.Presenter {

    private var disposables = CompositeDisposable()

    override fun init() {
        view.disableSubmitButton()
    }

    override fun onEmailTextChanged(email: String) {
        if (email.isBlank()) {
            view.disableSubmitButton()
        } else {
            view.enableSubmitButton()
        }
    }

    override fun onSubmitClicked(email: String) {
        authenticationManager.sendPasswordResetEmail(email)
            .observeOn(AndroidSchedulers.mainThread())
            .doOnSubscribe { view.disableSubmitButton() }
            .doFinally { view.enableSubmitButton() }
            .subscribe({
                view.finishScreen()
            }, { exception ->
                when (exception) {
                    is InvalidUserException, is InvalidCredentialsException -> view.showEmailError()
                    is NetworkException -> view.showNetworkError()
                    is TooManyRequestsException -> view.showTooManyRequestsError()
                }
            })
            .addTo(disposables)
    }

    override fun onDestroy() {
        disposables.clear()
    }
}
