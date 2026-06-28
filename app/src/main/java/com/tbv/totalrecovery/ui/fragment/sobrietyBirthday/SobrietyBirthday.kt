package com.tbv.totalrecovery.ui.fragment.sobrietyBirthday

import com.tbv.totalrecovery.infrastructure.networking.graphql.request.type.SobrietyDateType

interface SobrietyBirthday {
    interface View {
        fun enableNextButton()
        fun disableNextButton()
        fun hideSkipButton()

        fun showDatePicker(year: Int, month: Int, dayOfMonth: Int, maxDate: Long)
        fun showSelectedDate(date: String)
        fun showSobrietyDateType(dateType: SobrietyDateType)

        fun startSupportTeamScreen()

        fun showProgressBar()
        fun hideProgressBar()
        fun finishScreen()
    }

    interface Presenter {
        fun init(editMode: Boolean)

        fun onDateEditTextClicked()
        fun onDateSelected(year: Int, month: Int, dayOfMonth: Int)
        fun onSobrietyDateTypeChanged(dateType: SobrietyDateType)
        fun onNextClicked()
        fun onSkipClicked()

        fun onDestroy()
    }
}
