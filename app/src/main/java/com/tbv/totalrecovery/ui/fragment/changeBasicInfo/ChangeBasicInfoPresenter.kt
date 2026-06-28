package com.tbv.totalrecovery.ui.fragment.changeBasicInfo

import com.tbv.totalrecovery.infrastructure.networking.request.UserService
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.addTo
import timber.log.Timber
import javax.inject.Inject

class ChangeBasicInfoPresenter @Inject constructor(
    private val view: ChangeBasicInfo.View,
    private val userService: UserService
) : ChangeBasicInfo.Presenter {

    private val disposables = CompositeDisposable()

    override fun init() {
        userService.getUser()
            .observeOn(AndroidSchedulers.mainThread())
            .doOnSubscribe { view.showProgressBar() }
            .doFinally { view.hideProgressBar() }
            .subscribe({ user ->
                view.showUserInformation(user)
            }, { exception ->
                Timber.w(exception)
            })
            .addTo(disposables)
    }

    override fun onSaveClicked(
        firstName: String,
        lastName: String,
        phone: String,
        street: String,
        city: String,
        state: String,
        zip: String
    ) {
        if (!fieldsAreFilled(firstName, lastName, phone, street, city, state, zip)) {
            Timber.d("There are empty fields: $firstName, $lastName, $phone, $street, $city, $state, $zip")
            return
        }

        userService.updateBasicInfo(firstName, lastName, phone, street, city, state, zip)
            .observeOn(AndroidSchedulers.mainThread())
            .doOnSubscribe { view.showProgressBar() }
            .doFinally { view.hideProgressBar() }
            .subscribe({
                view.finishScreen()
            }, { exception ->
                Timber.w(exception)
            })
            .addTo(disposables)
    }

    private fun fieldsAreFilled(
        firstName: String,
        lastName: String,
        phone: String,
        street: String,
        city: String,
        state: String,
        zip: String
    ): Boolean {
        return isFilled(firstName) { view.showFirstNameRequired() } and
            isFilled(lastName) { view.showLastNameRequired() } and
            isFilled(phone) { view.showPhoneRequired() } and
            isFilled(street) { view.showStreetRequired() } and
            isFilled(city) { view.showCityRequired() } and
            isFilled(state) { view.showStateRequired() } and
            isFilled(zip) { view.showZipRequired() }
    }

    private fun isFilled(value: String, error: () -> Unit): Boolean {
        if (value.isBlank()) {
            error()
            return false
        }

        return true
    }

    override fun onFirstNameTextChanged() {
        view.hideFirstNameErrors()
    }

    override fun onLastNameTextChanged() {
        view.hideLastNameErrors()
    }

    override fun onPhoneTextChanged() {
        view.hidePhoneErrors()
    }

    override fun onStreetTextChanged() {
        view.hideStreetErrors()
    }

    override fun onCityTextChanged() {
        view.hideCityErrors()
    }

    override fun onStateTextChanged() {
        view.hideStateErrors()
    }

    override fun onZipTextChanged() {
        view.hideZipErrors()
    }

    override fun onDestroy() {
        disposables.clear()
    }
}
