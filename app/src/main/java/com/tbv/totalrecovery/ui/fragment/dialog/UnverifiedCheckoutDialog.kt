package com.tbv.totalrecovery.ui.fragment.dialog

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.View
import com.tbv.totalrecovery.ui.activity.addNotes.AddNotesActivity

abstract class UnverifiedCheckoutDialog : TbvDialogFragment() {

    companion object {
        private const val NOTES_REQUEST_CODE = 1
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        dialogButton.setOnClickListener {
            startActivityForResult(AddNotesActivity.newInstance(requireContext()), NOTES_REQUEST_CODE)
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == NOTES_REQUEST_CODE && resultCode == Activity.RESULT_OK) {
            val notes = data?.getStringExtra(AddNotesActivity.EXTRA_NOTES)
            finishCallback(notes)
            dismiss()
        }
    }

    abstract fun finishCallback(notes: String?)
}
