package com.tbv.totalrecovery.ui.fragment.dialog

import android.app.Activity.RESULT_OK
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.DialogFragment
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.tbv.totalrecovery.R
import com.tbv.totalrecovery.domain.dto.PhotoSource
import com.tbv.totalrecovery.ui.adapter.PhotoSourceAdapter

class PhotoSourceDialog : BottomSheetDialogFragment() {

    companion object {
        const val EXTRA_SOURCE_SELECTED = "EXTRA_SOURCE_SELECTED"
        private const val EXTRA_SOURCES = "EXTRA_SOURCES"

        fun newInstance(sources: ArrayList<PhotoSource>): DialogFragment {
            val fragment = PhotoSourceDialog()
            val bundle = Bundle()
            bundle.putSerializable(EXTRA_SOURCES, sources)
            fragment.arguments = bundle
            return fragment
        }
    }

    private val photoSourcesRecyclerView: RecyclerView
        get() = requireView().findViewById(R.id.photoSourcesRecyclerView)

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_photo_source, container)
    }

    @Suppress("UNCHECKED_CAST")
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val sources = arguments?.getSerializable(EXTRA_SOURCES) as ArrayList<PhotoSource>
        photoSourcesRecyclerView.adapter = PhotoSourceAdapter(sources) {
            val intent = Intent()
            intent.putExtra(EXTRA_SOURCE_SELECTED, it)
            targetFragment?.onActivityResult(targetRequestCode, RESULT_OK, intent)
            dismiss()
        }
    }
}
