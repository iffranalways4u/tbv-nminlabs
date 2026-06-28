package com.tbv.totalrecovery.ui.fragment.changeEmail

import com.tbv.totalrecovery.ui.fragment.base.LoadingView

interface ChangeEmail {
    interface View : LoadingView {
        fun showEmail(email: String?)

        fun showInvalidEmail()
        fun showNetworkError()
        fun showTooManyRequestsError()
        fun showWrongPassword()
        fun hideEmailErrors()
        fun hidePasswordErrors()

        fun finishScreen()
    }

    interface Presenter {
        fun init()
        fun onEmailTextChanged()
        fun onPasswordTextChanged()
        fun onSaveClicked(newEmail: String, password: String)
        fun onDestroy()
    }
}
