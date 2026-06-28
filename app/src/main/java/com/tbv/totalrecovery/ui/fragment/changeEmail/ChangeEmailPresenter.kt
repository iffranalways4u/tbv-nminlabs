package com.tbv.totalrecovery.ui.fragment.changeEmail

import com.tbv.totalrecovery.domain.exception.authentication.InvalidCredentialsException
import com.tbv.totalrecovery.domain.exception.authentication.ReauthenticateException
import com.tbv.totalrecovery.domain.exception.networking.NetworkException
import com.tbv.totalrecovery.domain.exception.networking.TooManyRequestsException
import com.tbv.totalrecovery.infrastructure.manager.interfaces.AuthenticationManager
import com.tbv.totalrecovery.infrastructure.networking.request.UserService
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.addTo
import javax.inject.Inject

class ChangeEmailPresenter @Inject constructor(
    private val view: ChangeEmail.View,
    private val authenticationManager: AuthenticationManager,
    private val userService: UserService
) : ChangeEmail.Presenter {

    private val disposables = CompositeDisposable()

    override fun init() {
        view.showEmail(authenticationManager.getUserEmail())
    }

    override fun onEmailTextChanged() {
        view.hideEmailErrors()
    }

    override fun onPasswordTextChanged() {
        view.hidePasswordErrors()
    }

    override fun onSaveClicked(newEmail: String, password: String) {
        authenticationManager.changeEmail(newEmail, password)
            .andThen(userService.updateEmail(newEmail))
            .observeOn(AndroidSchedulers.mainThread())
            .doOnSubscribe { view.showProgressBar() }
            .doFinally { view.hideProgressBar() }
            .subscribe({
                view.finishScreen()
            }, { exception ->
                when (exception) {
                    is ReauthenticateException -> view.showWrongPassword()
                    is InvalidCredentialsException -> view.showInvalidEmail()
                    is NetworkException -> view.showNetworkError()
                    is TooManyRequestsException -> view.showTooManyRequestsError()
                    else -> view.showNetworkError()
                }
            })
            .addTo(disposables)
    }

    override fun onDestroy() {
        disposables.clear()
    }
}
