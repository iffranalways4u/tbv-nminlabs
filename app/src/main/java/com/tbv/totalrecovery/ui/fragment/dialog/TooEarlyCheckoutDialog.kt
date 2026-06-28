package com.tbv.totalrecovery.ui.fragment.dialog

import android.content.Context
import android.content.res.Resources
import androidx.fragment.app.DialogFragment
import com.tbv.totalrecovery.R
import org.threeten.bp.LocalDateTime

class TooEarlyCheckoutDialog : UnverifiedCheckoutDialog() {

    companion object {
        fun newInstance(
            resources: Resources,
            meetingName: String,
            meetingDate: LocalDateTime,
            timeZoneId: String
        ): DialogFragment {
            val fragment = TooEarlyCheckoutDialog()
            fragment.arguments = getArguments(
                resources.getString(R.string.check_out_error_too_early_checkout_title),
                resources.getString(R.string.check_out_error_too_early_checkout_description),
                resources.getString(R.string.check_out_error_too_early_button),
                meetingName,
                meetingDate,
                timeZoneId
            )
            return fragment
        }
    }

    private lateinit var callback: TooEarlyCheckoutDialogListener

    override fun onAttach(context: Context) {
        super.onAttach(context)
        callback = context as TooEarlyCheckoutDialogListener
    }

    override fun finishCallback(notes: String?) {
        callback.onTooEarlyCheckoutDialogFinished(notes)
    }

    override fun closeCallback() {
    }

    interface TooEarlyCheckoutDialogListener {
        fun onTooEarlyCheckoutDialogFinished(notes: String?)
    }
}
