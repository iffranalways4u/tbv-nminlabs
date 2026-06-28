package com.tbv.totalrecovery.ui.fragment.forgotPassword

interface ForgotPassword {
    interface View {
        fun enableSubmitButton()
        fun disableSubmitButton()

        fun showEmailError()
        fun showNetworkError()
        fun showTooManyRequestsError()

        fun finishScreen()
    }

    interface Presenter {
        fun init()
        fun onSubmitClicked(email: String)
        fun onEmailTextChanged(email: String)
        fun onDestroy()
    }
}
