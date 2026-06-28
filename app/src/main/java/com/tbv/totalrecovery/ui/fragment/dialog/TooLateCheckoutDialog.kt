package com.tbv.totalrecovery.ui.fragment.dialog

import android.content.Context
import android.content.res.Resources
import androidx.fragment.app.DialogFragment
import com.tbv.totalrecovery.R
import org.threeten.bp.LocalDateTime

class TooLateCheckoutDialog : UnverifiedCheckoutDialog() {

    companion object {
        fun newInstance(
            resources: Resources,
            meetingName: String,
            meetingDate: LocalDateTime,
            timeZoneId: String
        ): DialogFragment {
            val fragment = TooLateCheckoutDialog()
            fragment.arguments = getArguments(
                resources.getString(R.string.check_out_error_too_late_checkout_title),
                resources.getString(R.string.check_out_error_too_late_checkout_description),
                resources.getString(R.string.global_add_note),
                meetingName,
                meetingDate,
                timeZoneId
            )
            return fragment
        }
    }

    private lateinit var callback: TooLateCheckoutDialogListener

    override fun onAttach(context: Context) {
        super.onAttach(context)
        callback = context as TooLateCheckoutDialogListener
    }

    override fun finishCallback(notes: String?) {
        callback.onTooLateCheckoutDialogFinished(notes)
    }

    override fun closeCallback() {
        finishCallback(null)
    }

    interface TooLateCheckoutDialogListener {
        fun onTooLateCheckoutDialogFinished(notes: String?)
    }
}
