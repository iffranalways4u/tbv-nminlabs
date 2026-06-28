package com.tbv.totalrecovery.ui.fragment.sos

import com.tbv.totalrecovery.domain.model.SupportContact
import com.tbv.totalrecovery.infrastructure.networking.request.SupportContactService
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.addTo
import timber.log.Timber
import javax.inject.Inject

class SosPresenter @Inject constructor(
    private val view: Sos.View,
    private val supportContactService: SupportContactService
) : Sos.Presenter {

    private val disposables = CompositeDisposable()

    override fun init() {
        // Refresh contacts when View is resumed after new contacts are added
        supportContactService.getSupportContacts()
            .observeOn(AndroidSchedulers.mainThread())
            .doOnSubscribe { view.disableSendSosButton() }
            .subscribe({ supportContacts ->
                view.enableSosButton()
                if (supportContacts.isNotEmpty()) {
                    view.showSupportContacts(supportContacts)
                } else {
                    view.startInviteSupportTeam()
                }
            }, { exception -> Timber.w(exception) })
            .addTo(disposables)
    }

    override fun onContactClicked(contact: SupportContact) {
        view.sendSMS(contact.firstName, contact.phone)
    }

    override fun onMessageAllContactsClicked(contacts: List<SupportContact>) {
        view.sendSMS(contacts.map { it.phone })
    }

    override fun onCall911Clicked() {
        view.call911()
        view.finishScreen()
    }

    override fun onDestroy() {
        disposables.clear()
    }
}
