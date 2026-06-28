package com.tbv.totalrecovery.ui.fragment.dialog

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.res.Resources
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import androidx.fragment.app.DialogFragment
import com.tbv.totalrecovery.R
import com.tbv.totalrecovery.application.TBVApplication
import com.tbv.totalrecovery.infrastructure.manager.interfaces.FileManager
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.addTo
import timber.log.Timber
import javax.inject.Inject

class PhotoAuthenticationDialog : TbvDialogFragment() {

    companion object {
        private const val PHOTO_CAPTURE_REQUEST_CODE = 10

        fun newInstance(resources: Resources): DialogFragment {
            val fragment = PhotoAuthenticationDialog()
            fragment.arguments = getArguments(
                resources.getString(R.string.photo_authentication_title),
                resources.getString(R.string.photo_authentication_description),
                resources.getString(R.string.photo_authentication_button)
            )
            return fragment
        }
    }

    @Inject lateinit var fileManager: FileManager

    private lateinit var callback: PhotoAuthenticationDialogListener
    private lateinit var outputUri: Uri
    private val disposables = CompositeDisposable()

    override fun onAttach(context: Context) {
        super.onAttach(context)
        callback = context as PhotoAuthenticationDialogListener
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        injectDependencies()
        return super.onCreateView(inflater, container, savedInstanceState)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        view.findViewById<Button>(R.id.dialogButton).setOnClickListener {
            fileManager.createShareableFile(requireContext())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe({ uri ->
                    outputUri = uri
                    val takePictureIntent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
                        .putExtra(MediaStore.EXTRA_OUTPUT, uri)
                    if (takePictureIntent.resolveActivity(requireActivity().packageManager) != null) {
                        startActivityForResult(takePictureIntent, PHOTO_CAPTURE_REQUEST_CODE)
                    }
                }, { exception ->
                    Timber.e(exception)
                })
                .addTo(disposables)
        }
    }

    override fun closeCallback() {
        callback.onPhotoAuthenticationDialogClosed()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == PHOTO_CAPTURE_REQUEST_CODE &&
            resultCode == Activity.RESULT_OK &&
            ::outputUri.isInitialized
        ) {
            callback.onPhotoAuthenticationDialogFinished(outputUri)
            dismiss()
        }
    }

    override fun onDestroy() {
        disposables.clear()
        super.onDestroy()
    }

    interface PhotoAuthenticationDialogListener {
        fun onPhotoAuthenticationDialogFinished(imageUri: Uri)
        fun onPhotoAuthenticationDialogClosed()
    }

    private fun injectDependencies() {
        (activity?.application as TBVApplication).appComponent
            .inject(this)
    }
}
