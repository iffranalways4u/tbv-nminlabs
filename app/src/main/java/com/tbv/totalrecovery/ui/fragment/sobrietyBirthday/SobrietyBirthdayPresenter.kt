package com.tbv.totalrecovery.ui.fragment.sobrietyBirthday

import com.tbv.totalrecovery.domain.util.DateUtils
import com.tbv.totalrecovery.infrastructure.networking.graphql.request.type.SobrietyDateType
import com.tbv.totalrecovery.infrastructure.networking.request.UserService
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.addTo
import org.threeten.bp.LocalDate
import javax.inject.Inject

class SobrietyBirthdayPresenter @Inject constructor(
    private val view: SobrietyBirthday.View,
    private val dateUtils: DateUtils,
    private val userService: UserService
) : SobrietyBirthday.Presenter {

    private val disposables = CompositeDisposable()

    // AddMode: user is doing onboarding
    // EditMode: user is editing profile
    private var editMode = false
    private var selectedDate: LocalDate? = null
    private var selectedDateType: SobrietyDateType = SobrietyDateType.SOBER

    override fun init(editMode: Boolean) {
        this.editMode = editMode
        view.disableNextButton()

        if (editMode) {
            view.hideSkipButton()
            userService.getUser()
                .observeOn(AndroidSchedulers.mainThread())
                .doOnSubscribe { view.showProgressBar() }
                .doFinally { view.hideProgressBar() }
                .subscribe({ user ->
                    val sobrietyDate = user.sobrietyDate
                    if (sobrietyDate != null) {
                        onDateSelected(
                            sobrietyDate.year,
                            sobrietyDate.monthValue - 1 /* 0 based */,
                            sobrietyDate.dayOfMonth
                        )
                    }

                    val dateType = user.sobrietyDateType
                    if (dateType != null) {
                        view.showSobrietyDateType(dateType)
                    }
                }, { _ -> view.finishScreen() })
                .addTo(disposables)
        }
    }

    override fun onDateEditTextClicked() {
        val date = selectedDate ?: dateUtils.getCurrentDate()
        view.showDatePicker(
            date.year,
            date.month.value - 1 /* 0 based */,
            date.dayOfMonth,
            dateUtils.getCurrentMillis()
        )
    }

    /**
     * Consider that month is 0 based.
     */
    override fun onDateSelected(year: Int, month: Int, dayOfMonth: Int) {
        selectedDate = dateUtils.createDate(year, month + 1 /* 1 based */, dayOfMonth)
        view.showSelectedDate(dateUtils.getDateString(selectedDate!!))
        view.enableNextButton()
    }

    override fun onSobrietyDateTypeChanged(dateType: SobrietyDateType) {
        selectedDateType = dateType
    }

    override fun onNextClicked() {
        userService.updateSobrietyBirthday(selectedDate!!, selectedDateType)
            .observeOn(AndroidSchedulers.mainThread())
            .doOnSubscribe { view.showProgressBar() }
            .doFinally { view.hideProgressBar() }
            .subscribe({
                if (editMode) {
                    view.finishScreen()
                } else {
                    view.startSupportTeamScreen()
                }
            }, { _ -> /*TODO Should we show an error? */ })
            .addTo(disposables)
    }

    override fun onSkipClicked() {
        view.startSupportTeamScreen()
    }

    override fun onDestroy() {
        disposables.clear()
    }
}
