package com.tbv.totalrecovery.ui.fragment.changePassword

import com.tbv.totalrecovery.domain.exception.authentication.ReauthenticateException
import com.tbv.totalrecovery.domain.exception.authentication.WeakPasswordException
import com.tbv.totalrecovery.domain.exception.networking.NetworkException
import com.tbv.totalrecovery.domain.exception.networking.TooManyRequestsException
import com.tbv.totalrecovery.infrastructure.manager.interfaces.AuthenticationManager
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.addTo
import javax.inject.Inject

class ChangePasswordPresenter @Inject constructor(
    private val view: ChangePassword.View,
    private val authenticationManager: AuthenticationManager
) : ChangePassword.Presenter {

    val disposables = CompositeDisposable()

    override fun onOldPasswordTextChanged() {
        view.hideOldPasswordErrors()
    }

    override fun onNewPasswordTextChanged() {
        view.hideNewPasswordErrors()
    }

    override fun onSaveClicked(newPassword: String, oldPassword: String) {
        authenticationManager.changePassword(newPassword, oldPassword)
            .observeOn(AndroidSchedulers.mainThread())
            .doOnSubscribe { view.showProgressBar() }
            .doFinally { view.hideProgressBar() }
            .subscribe({
                view.finishScreen()
            }, { exception ->
                when (exception) {
                    is ReauthenticateException -> view.showWrongOldPassword()
                    is WeakPasswordException -> view.showInvalidPassword()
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
