package com.tbv.totalrecovery.ui.fragment.sos

import android.content.Intent
import android.content.res.Resources
import android.net.Uri
import android.os.Bundle
import android.text.TextUtils
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.DialogFragment
import androidx.recyclerview.widget.RecyclerView
import com.tbv.totalrecovery.R
import com.tbv.totalrecovery.application.TBVApplication
import com.tbv.totalrecovery.domain.model.SupportContact
import com.tbv.totalrecovery.ui.activity.inviteSupportTeam.InviteSupportTeamActivity
import com.tbv.totalrecovery.ui.adapter.SimpleTextAdapter
import com.tbv.totalrecovery.ui.fragment.dialog.TbvDialogFragment
import javax.inject.Inject

class SosDialog : TbvDialogFragment(), Sos.View {

    companion object {
        fun newInstance(resources: Resources): DialogFragment {
            val fragment = SosDialog()
            fragment.arguments = getArguments(
                resources.getString(R.string.sos_title),
                resources.getString(R.string.sos_description),
                resources.getString(R.string.sos_call_911)
            )
            return fragment
        }
    }

    @Inject lateinit var presenter: SosPresenter

    private val dialogRecyclerView: RecyclerView
        get() = requireView().findViewById(R.id.dialogRecyclerView)

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        injectDependencies()
        return super.onCreateView(inflater, container, savedInstanceState)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        presenter.init()

        dialogRecyclerView.visibility = View.VISIBLE
        dialogButton.setOnClickListener { presenter.onCall911Clicked() }
        dialogButton.setBackgroundResource(R.drawable.rounded_button_red_background)
    }

    override fun showSupportContacts(supportContacts: List<SupportContact>) {
        dialogRecyclerView.adapter = SimpleTextAdapter(
            supportContacts,
            object : SimpleTextAdapter.ContactListener {
                override fun onContactClicked(contact: SupportContact) {
                    presenter.onContactClicked(contact)
                }
                override fun onMessageAllContactsClicked(contacts: List<SupportContact>) {
                    presenter.onMessageAllContactsClicked(contacts)
                }
            }
        )
    }

    override fun startInviteSupportTeam() {
        startActivity(InviteSupportTeamActivity.newInstance(requireContext()))
    }

    override fun sendSMS(firstName: String, phone: String) {
        sendSMS(firstName, listOf(phone))
    }

    override fun sendSMS(phones: List<String>) {
        sendSMS(getString(R.string.sos_message_friends), phones)
    }

    private fun sendSMS(displayName: String, phones: List<String>) {
        val intent = Intent(Intent.ACTION_VIEW).apply {
            val phonesString = TextUtils.join(",", phones)
            data = Uri.parse("smsto:$phonesString")
            putExtra("sms_body", getString(R.string.sos_message, displayName))
        }
        if (intent.resolveActivity(requireContext().packageManager) != null) {
            startActivity(intent)
        }
    }

    override fun call911() {
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:911"))
        if (intent.resolveActivity(requireContext().packageManager) != null) {
            startActivity(intent)
        }
    }

    override fun finishScreen() {
        dismiss()
    }

    override fun disableSendSosButton() {
        dialogButton.isEnabled = false
    }

    override fun enableSosButton() {
        dialogButton.isEnabled = true
    }

    override fun closeCallback() {
    }

    override fun onDestroy() {
        presenter.onDestroy()
        super.onDestroy()
    }

    private fun injectDependencies() {
        (activity?.application as TBVApplication).appComponent
            .plus(SosModule(this))
            .inject(this)
    }
}
