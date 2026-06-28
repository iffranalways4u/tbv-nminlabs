package com.tbv.totalrecovery.ui.fragment.profilePhoto

import android.content.Context
import android.net.Uri
import android.widget.ImageView
import com.tbv.totalrecovery.domain.dto.PhotoSource
import com.tbv.totalrecovery.infrastructure.manager.interfaces.FileManager
import com.tbv.totalrecovery.infrastructure.manager.interfaces.ImageManager
import com.tbv.totalrecovery.infrastructure.manager.interfaces.StorageManager
import com.tbv.totalrecovery.infrastructure.networking.request.UserService
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.addTo
import io.reactivex.schedulers.Schedulers
import timber.log.Timber
import javax.inject.Inject

class ProfilePhotoPresenter @Inject constructor(
    private val view: ProfilePhoto.View,
    private val storageManager: StorageManager,
    private val userService: UserService,
    private val imageManager: ImageManager,
    private val fileManager: FileManager
) : ProfilePhoto.Presenter {

    private val disposables = CompositeDisposable()

    // AddMode: user is doing onboarding
    // EditMode: user is editing profile
    // TODO User inheritance and create 2 different classes
    private var editMode = false

    override fun init(editMode: Boolean) {
        this.editMode = editMode

        if (editMode) {
            view.showEditProfilePhotoText()
            userService.getUser()
                .observeOn(AndroidSchedulers.mainThread())
                .doOnSubscribe { view.showProgressBar() }
                .doFinally { view.hideProgressBar() }
                .subscribe({ user ->
                    user.photoUrl?.let { view.showProfilePhoto(it) }
                }, { _ -> view.finishScreen() })
                .addTo(disposables)
        } else {
            view.showAddProfilePhotoText()
        }
    }

    override fun onAddProfilePhotoClicked(context: Context) {
        onPhotoSourceSelected(context, PhotoSource.PHOTO_CAPTURE)
    }

    override fun onPhotoSourceSelected(context: Context, source: PhotoSource) {
        when (source) {
            PhotoSource.PHOTO_CAPTURE -> {
                fileManager.createShareableFile(context)
                    .observeOn(AndroidSchedulers.mainThread())
                    .subscribe({
                        view.startPhotoCapture(it)
                    }, { exception ->
                        Timber.e(exception)
                    })
                    .addTo(disposables)
            }
            PhotoSource.GALLERY_PICKER -> view.startGalleryPicker()
        }
    }

    override fun onProfilePhotoCaptured(uri: Uri) {
        saveImage(uri)
    }

    override fun onGalleryPhotoPicked(uri: Uri) {
        saveImage(uri)
    }

    private fun saveImage(uri: Uri) {
        storageManager.saveProfileImage(uri)
            .observeOn(Schedulers.io())
            .flatMap { path -> userService.updatePhotoUrl(path) }
            .observeOn(AndroidSchedulers.mainThread())
            .doOnSubscribe { view.showProgressBar() }
            .doFinally { view.hideProgressBar() }
            .subscribe({ photoUrl ->
                if (editMode) {
                    view.finishScreen()
                } else {
                    view.startThankYouScreen(photoUrl)
                }
            }, { exception ->
                Timber.e(exception)
            })
            .addTo(disposables)
    }

    override fun loadImage(context: Context, photoUrl: String, profileImageView: ImageView) {
        imageManager.loadImage(context, photoUrl, profileImageView)
    }

    override fun onDestroy() {
        disposables.clear()
    }
}
