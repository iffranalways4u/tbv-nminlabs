package com.tbv.totalrecovery.ui.fragment.dialog

import android.content.res.Resources
import android.os.Bundle
import android.view.View
import androidx.fragment.app.DialogFragment
import com.tbv.totalrecovery.R

open class InformationDialog : TbvDialogFragment() {

    companion object {
        fun newInstance(resources: Resources, title: String, description: String): DialogFragment {
            val fragment = InformationDialog()
            fragment.arguments = getArguments(
                title,
                description,
                resources.getString(R.string.global_done)
            )
            return fragment
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        dialogButton.setOnClickListener {
            dismiss()
        }
    }

    override fun closeCallback() {
    }
}
