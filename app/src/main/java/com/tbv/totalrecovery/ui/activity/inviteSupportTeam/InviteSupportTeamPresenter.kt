package com.tbv.totalrecovery.ui.activity.inviteSupportTeam

import android.app.Activity
import com.tbv.totalrecovery.infrastructure.manager.interfaces.PermissionsManager
import com.tbv.totalrecovery.infrastructure.networking.request.SupportContactService
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.addTo
import timber.log.Timber
import javax.inject.Inject

class InviteSupportTeamPresenter @Inject constructor(
    private val view: InviteSupportTeam.View,
    private val permissionsManager: PermissionsManager,
    private val supportContactService: SupportContactService
) : InviteSupportTeam.Presenter {

    companion object {
        const val READ_CONTACTS_REQUEST_CODE = 1
    }

    private val disposables = CompositeDisposable()

    override fun init() {
        supportContactService.getSupportContacts()
            .observeOn(AndroidSchedulers.mainThread())
            .doOnSubscribe { view.showProgressBar() }
            .doFinally { view.hideProgressBar() }
            .subscribe({ supportContacts ->
                if (supportContacts.isNotEmpty()) {
                    view.showContactsView()
                    view.showSupportContacts(supportContacts)
                } else {
                    view.showEmptyView()
                }
            }, { _ -> /*TODO Should we show an error? */ })
            .addTo(disposables)
    }

    override fun onInviteContactsClicked(activity: Activity) {
        if (permissionsManager.hasReadContactsPermission(activity)) {
            view.startPickContactsScreen()
        } else {
            permissionsManager.requestReadContactsPermission(activity, READ_CONTACTS_REQUEST_CODE)
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, grantResults: IntArray) {
        if (requestCode == READ_CONTACTS_REQUEST_CODE) {
            if (permissionsManager.isPermissionGranted(grantResults)) {
                view.startPickContactsScreen()
            }
        }
    }

    override fun onContactPicked(firstName: String, lastName: String?, phone: String) {
        if (firstName.isEmpty() || phone.isEmpty()) {
            // TODO Show error
            Timber.e(Throwable("Empty phone selected"))
            return
        }

        supportContactService.createSupportContact(firstName, lastName, phone)
            .observeOn(AndroidSchedulers.mainThread())
            .doOnSubscribe { view.showProgressBar() }
            .doFinally { view.hideProgressBar() }
            .subscribe({ supportContact ->
                view.showContactsView()
                view.showSupportContact(supportContact)
                view.showDoneMenu()
            }, { e ->
                Timber.e(e)
            })
            .addTo(disposables)
    }

    override fun onContactRemoveClicked(supportContactId: String) {
        supportContactService.deleteSupportContact(supportContactId)
            .observeOn(AndroidSchedulers.mainThread())
            .doOnSubscribe { view.showProgressBar() }
            .doFinally { view.hideProgressBar() }
            .subscribe({
                view.removeSupportContact(supportContactId)
                view.showDoneMenu()
                if (view.getContactsCount() == 0) {
                    view.showEmptyView()
                }
            }, { _ -> /*TODO Should we show an error? */ })
            .addTo(disposables)
    }

    override fun onDoneClicked() {
        view.finishScreen()
    }

    override fun onDestroy() {
        disposables.clear()
    }
}
