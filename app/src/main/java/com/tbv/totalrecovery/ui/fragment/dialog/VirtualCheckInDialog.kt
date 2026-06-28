package com.tbv.totalrecovery.ui.fragment.dialog

import android.content.Context
import android.content.res.Resources
import android.os.Bundle
import android.view.View
import android.widget.Button
import androidx.fragment.app.DialogFragment
import com.tbv.totalrecovery.R

class VirtualCheckInDialog : InformationDialog() {
    companion object {
        fun newInstance(resources: Resources, password: String?): DialogFragment {
            val fragment = VirtualCheckInDialog()

            var message = resources.getString(R.string.check_in_virtual_dialog_message)
            password?.let {
                message += "\n\n"
                message += resources.getString(R.string.check_in_virtual_dialog_password_note, it)
            }

            fragment.arguments = getArguments(
                resources.getString(R.string.check_in_virtual_dialog_title),
                message,
                resources.getString(R.string.check_in_virtual_dialog_button_check_in)
            )
            return fragment
        }
    }

    private lateinit var callback: VirtualCheckInDialogListener

    private val dialogSecondaryButton: Button
        get() = requireView().findViewById(R.id.dialogSecondaryButton)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        dialogSecondaryButton.text = context?.getString(R.string.global_cancel)
        dialogSecondaryButton.visibility = View.VISIBLE
        dialogSecondaryButton.setOnClickListener {
            dismiss()
        }

        dialogButton.setOnClickListener {
            dismiss()
            callback.onVirtualCheckIn()
        }
    }

    override fun onAttach(context: Context) {
        super.onAttach(context)
        callback = context as VirtualCheckInDialogListener
    }

    interface VirtualCheckInDialogListener {
        fun onVirtualCheckIn()
    }
}
