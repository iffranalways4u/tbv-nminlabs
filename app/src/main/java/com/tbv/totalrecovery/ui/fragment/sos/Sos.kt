package com.tbv.totalrecovery.ui.fragment.sos

import com.tbv.totalrecovery.domain.model.SupportContact

interface Sos {
    interface View {
        fun disableSendSosButton()
        fun enableSosButton()

        fun showSupportContacts(supportContacts: List<SupportContact>)
        fun startInviteSupportTeam()

        fun call911()

        fun finishScreen()
        fun sendSMS(firstName: String, phone: String)
        fun sendSMS(phones: List<String>)
    }

    interface Presenter {
        fun init()
        fun onContactClicked(contact: SupportContact)
        fun onMessageAllContactsClicked(contacts: List<SupportContact>)
        fun onCall911Clicked()

        fun onDestroy()
    }
}
