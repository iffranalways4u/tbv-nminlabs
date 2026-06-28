package com.tbv.totalrecovery.ui.fragment.profilePhoto

import android.app.Activity.RESULT_OK
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.tbv.totalrecovery.R
import com.tbv.totalrecovery.application.TBVApplication
import com.tbv.totalrecovery.domain.dto.PhotoSource
import com.tbv.totalrecovery.ui.fragment.dialog.PhotoSourceDialog
import com.tbv.totalrecovery.ui.fragment.thankYou.ThankYouFragment
import javax.inject.Inject

class ProfilePhotoFragment : Fragment(), ProfilePhoto.View {

    companion object {
        private const val PHOTO_CAPTURE_REQUEST_CODE = 2
        private const val GALLERY_PICKER_REQUEST_CODE = 3
        private const val SOURCES_DIALOG_REQUEST_CODE = 4

        private const val EXTRA_EDIT_MODE = "EXTRA_EDIT_MODE"

        fun newInstance(editMode: Boolean = false): ProfilePhotoFragment {
            val fragment = ProfilePhotoFragment()
            val bundle = Bundle()
            bundle.putBoolean(EXTRA_EDIT_MODE, editMode)
            fragment.arguments = bundle
            return fragment
        }
    }

    @Inject lateinit var presenter: ProfilePhotoPresenter
    private lateinit var outputUri: Uri

    private val profilePhotoTitle: TextView
        get() = requireView().findViewById(R.id.profilePhotoTitle)
    private val profilePhotoAddButton: Button
        get() = requireView().findViewById(R.id.profilePhotoAddButton)
    private val profilePhotoImage: ImageView
        get() = requireView().findViewById(R.id.profilePhotoImage)

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val rootView = inflater.inflate(R.layout.fragment_profile_photo, container, false)
        injectDependencies()
        return rootView
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        presenter.init(arguments?.getBoolean(EXTRA_EDIT_MODE) ?: false)
        profilePhotoAddButton.setOnClickListener { presenter.onAddProfilePhotoClicked(context!!) }
    }

    override fun showPhotoSourceSelectionDialog(sources: List<PhotoSource>) {
        val dialog = PhotoSourceDialog.newInstance(ArrayList(sources))
        dialog.setTargetFragment(this, SOURCES_DIALOG_REQUEST_CODE)
        dialog.show(fragmentManager!!, PhotoSourceDialog::class.java.simpleName)
    }

    override fun startPhotoCapture(outputUri: Uri) {
        this.outputUri = outputUri
        val takePictureIntent = Intent(MediaStore.ACTION_IMAGE_CAPTURE).putExtra(MediaStore.EXTRA_OUTPUT, outputUri)
        if (takePictureIntent.resolveActivity(requireActivity().packageManager) != null) {
            startActivityForResult(takePictureIntent, PHOTO_CAPTURE_REQUEST_CODE)
        }
    }

    override fun startGalleryPicker() {
        val pickPhoto = Intent(Intent.ACTION_PICK, android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        if (pickPhoto.resolveActivity(requireActivity().packageManager) != null) {
            startActivityForResult(pickPhoto, GALLERY_PICKER_REQUEST_CODE)
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        when (requestCode) {
            SOURCES_DIALOG_REQUEST_CODE ->
                if (resultCode == RESULT_OK) {
                    val source = data?.getSerializableExtra(PhotoSourceDialog.EXTRA_SOURCE_SELECTED)
                        as PhotoSource
                    presenter.onPhotoSourceSelected(requireContext(), source)
                }

            PHOTO_CAPTURE_REQUEST_CODE -> {
                if (resultCode == RESULT_OK) {
                    presenter.onProfilePhotoCaptured(outputUri)
                }
            }

            GALLERY_PICKER_REQUEST_CODE -> {
                if (resultCode == RESULT_OK) {
                    data?.data?.let { presenter.onGalleryPhotoPicked(it) }
                }
            }
        }
    }

    override fun startThankYouScreen(photoUrl: String) {
        fragmentManager
            ?.beginTransaction()
            ?.replace(R.id.frameContent, ThankYouFragment.newInstance(photoUrl))
            ?.addToBackStack(null)
            ?.commit()
    }

    override fun showAddProfilePhotoText() {
        profilePhotoTitle.setText(R.string.profile_photo_add_title)
        profilePhotoAddButton.setText(R.string.profile_photo_add_button)
    }

    override fun showEditProfilePhotoText() {
        profilePhotoTitle.setText(R.string.profile_photo_edit_title)
        profilePhotoAddButton.setText(R.string.profile_photo_edit_button)
    }

    override fun showProfilePhoto(photoUrl: String) {
        presenter.loadImage(requireContext(), photoUrl, profilePhotoImage)
    }

    override fun finishScreen() {
        fragmentManager?.popBackStack()
    }

    override fun showProgressBar() {
        requireActivity().findViewById<FrameLayout>(R.id.progressOverlay).visibility = View.VISIBLE
    }

    override fun hideProgressBar() {
        requireActivity().findViewById<FrameLayout>(R.id.progressOverlay).visibility = View.GONE
    }

    override fun onDestroy() {
        presenter.onDestroy()
        super.onDestroy()
    }

    private fun injectDependencies() {
        (activity?.application as TBVApplication).appComponent
            .plus(ProfilePhotoModule(this))
            .inject(this)
    }
}
