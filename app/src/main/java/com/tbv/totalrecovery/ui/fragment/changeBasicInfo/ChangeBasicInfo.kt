package com.tbv.totalrecovery.ui.fragment.changeBasicInfo

import com.tbv.totalrecovery.domain.model.User
import com.tbv.totalrecovery.ui.fragment.base.LoadingView

interface ChangeBasicInfo {
    interface View : LoadingView {
        fun showUserInformation(user: User)

        fun showFirstNameRequired()
        fun showLastNameRequired()
        fun showPhoneRequired()
        fun showStreetRequired()
        fun showCityRequired()
        fun showStateRequired()
        fun showZipRequired()

        fun hideFirstNameErrors()
        fun hideLastNameErrors()
        fun hidePhoneErrors()
        fun hideStreetErrors()
        fun hideCityErrors()
        fun hideStateErrors()
        fun hideZipErrors()

        fun finishScreen()
    }

    interface Presenter {
        fun init()
        fun onSaveClicked(
            firstName: String,
            lastName: String,
            phone: String,
            street: String,
            city: String,
            state: String,
            zip: String
        )

        fun onFirstNameTextChanged()
        fun onLastNameTextChanged()
        fun onPhoneTextChanged()
        fun onStreetTextChanged()
        fun onCityTextChanged()
        fun onStateTextChanged()
        fun onZipTextChanged()
        fun onDestroy()
    }
}
