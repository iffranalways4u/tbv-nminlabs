package com.tbv.totalrecovery.ui.fragment.editProfile

import javax.inject.Inject

class EditProfilePresenter @Inject constructor(
    private val view: EditProfile.View
) : EditProfile.Presenter {

    override fun onEmailClicked() {
        view.startEditEmailScreen()
    }

    override fun onPasswordClicked() {
        view.startEditPasswordScreen()
    }

    override fun onBasicInfoClicked() {
        view.startEditBasicInfoScreen()
    }

    override fun onProfilePhotoClicked() {
        view.startEditProfilePhotoScreen()
    }

    override fun onSobrietyDateClicked() {
        view.startEditSobrietyDateScreen()
    }
}
