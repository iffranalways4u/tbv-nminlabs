package com.tbv.totalrecovery.ui.activity.inviteSupportTeam

import android.app.Activity
import com.tbv.totalrecovery.domain.model.SupportContact

interface InviteSupportTeam {

    interface View {
        fun startPickContactsScreen()
        fun showSupportContacts(supportContacts: List<SupportContact>)
        fun showSupportContact(supportContact: SupportContact)
        fun removeSupportContact(supportContactId: String)
        fun showContactsView()
        fun showEmptyView()
        fun getContactsCount(): Int
        fun showDoneMenu()
        fun finishScreen()
        fun showProgressBar()
        fun hideProgressBar()
        fun showTeamRequiredDialog()
    }

    interface Presenter {
        fun init()
        fun onInviteContactsClicked(activity: Activity)
        fun onContactPicked(firstName: String, lastName: String?, phone: String)
        fun onContactRemoveClicked(supportContactId: String)
        fun onRequestPermissionsResult(requestCode: Int, grantResults: IntArray)
        fun onDoneClicked()
        fun onDestroy()
    }
}
