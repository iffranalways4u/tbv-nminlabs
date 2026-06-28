package com.tbv.totalrecovery.ui.fragment.dialog

import android.content.Context
import android.content.res.Resources
import android.os.Bundle
import android.view.View
import android.widget.Button
import androidx.fragment.app.DialogFragment
import com.tbv.totalrecovery.R

class OutOfMeetingRangeDialog : InformationDialog() {
    companion object {
        fun newInstance(resources: Resources): DialogFragment {
            val fragment = OutOfMeetingRangeDialog()
            fragment.arguments = getArguments(
                resources.getString(R.string.meeting_details_you_cant_check_in_title),
                resources.getString(R.string.meeting_details_too_far_away_hint),
                resources.getString(R.string.global_done)
            )
            return fragment
        }
    }

    private lateinit var callback: OutOfMeetingRangeDialogListener

    private val dialogSecondaryButton: Button
        get() = requireView().findViewById(R.id.dialogSecondaryButton)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        dialogSecondaryButton.text = context?.getString(R.string.meeting_details_too_far_away_at_meeting_button)
        dialogSecondaryButton.visibility = View.VISIBLE
        dialogSecondaryButton.setOnClickListener {
            dismiss()
            callback.onOverrideMeetingLocation()
        }
    }

    override fun onAttach(context: Context) {
        super.onAttach(context)
        callback = context as OutOfMeetingRangeDialogListener
    }

    interface OutOfMeetingRangeDialogListener {
        fun onOverrideMeetingLocation()
    }
}
