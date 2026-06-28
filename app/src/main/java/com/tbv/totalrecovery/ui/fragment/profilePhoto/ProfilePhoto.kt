package com.tbv.totalrecovery.ui.fragment.profilePhoto

import android.content.Context
import android.net.Uri
import android.widget.ImageView
import com.tbv.totalrecovery.domain.dto.PhotoSource

interface ProfilePhoto {
    interface View {
        fun showPhotoSourceSelectionDialog(sources: List<PhotoSource>)
        fun startPhotoCapture(outputUri: Uri)
        fun startGalleryPicker()

        fun showProfilePhoto(photoUrl: String)
        fun showEditProfilePhotoText()
        fun showAddProfilePhotoText()

        fun showProgressBar()
        fun hideProgressBar()

        fun startThankYouScreen(photoUrl: String)
        fun finishScreen()
    }

    interface Presenter {
        fun init(editMode: Boolean)
        fun onAddProfilePhotoClicked(context: Context)
        fun onPhotoSourceSelected(context: Context, source: PhotoSource)
        fun onProfilePhotoCaptured(uri: Uri)
        fun onGalleryPhotoPicked(uri: Uri)
        fun loadImage(context: Context, photoUrl: String, profileImageView: ImageView)
        fun onDestroy()
    }
}
