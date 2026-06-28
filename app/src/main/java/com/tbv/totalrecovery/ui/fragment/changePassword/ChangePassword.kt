package com.tbv.totalrecovery.ui.fragment.changePassword

import com.tbv.totalrecovery.ui.fragment.base.LoadingView

interface ChangePassword {
    interface View : LoadingView {
        fun showWrongOldPassword()
        fun showInvalidPassword()
        fun showNetworkError()
        fun showTooManyRequestsError()

        fun hideNewPasswordErrors()
        fun hideOldPasswordErrors()

        fun finishScreen()
    }

    interface Presenter {
        fun onOldPasswordTextChanged()
        fun onNewPasswordTextChanged()
        fun onSaveClicked(newPassword: String, oldPassword: String)
        fun onDestroy()
    }
}
