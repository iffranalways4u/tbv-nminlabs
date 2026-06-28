package com.tbv.totalrecovery.ui.fragment.editProfile

interface EditProfile {
    interface View {
        fun startEditEmailScreen()
        fun startEditPasswordScreen()
        fun startEditBasicInfoScreen()
        fun startEditProfilePhotoScreen()
        fun startEditSobrietyDateScreen()
    }

    interface Presenter {
        fun onEmailClicked()
        fun onPasswordClicked()
        fun onBasicInfoClicked()
        fun onProfilePhotoClicked()
        fun onSobrietyDateClicked()
    }
}
