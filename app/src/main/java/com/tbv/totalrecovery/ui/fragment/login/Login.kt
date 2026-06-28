package com.tbv.totalrecovery.ui.fragment.login

import androidx.annotation.StringRes

interface Login {
    interface View {
        fun enableNextButton()
        fun disableNextButton()

        fun getEmail(): String
        fun showEmailError(@StringRes string: Int)
        fun hideEmailError()
        fun showPasswordError(@StringRes string: Int)
        fun getPassword(): String
        fun hidePasswordError()
        fun showForgotPasswordDialog()

        fun startSobrietyBirthdayScreen()
        fun startMainScreen()

        fun showProgressBar()
        fun hideProgressBar()
        fun finishScreen()
    }

    interface Presenter {
        fun init()
        fun onEmailTextChanged()
        fun onPasswordTextChanged()
        fun onDoneClicked()
        fun onForgotPasswordClicked()
        fun onNextClicked()
        fun onDestroy()
    }
}
