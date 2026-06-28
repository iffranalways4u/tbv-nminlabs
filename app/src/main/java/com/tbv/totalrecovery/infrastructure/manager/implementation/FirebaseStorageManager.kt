package com.tbv.totalrecovery.infrastructure.manager.implementation

import android.net.Uri
import com.google.firebase.storage.FirebaseStorage
import com.google.firebase.storage.StorageMetadata
import com.tbv.totalrecovery.domain.exception.authentication.TokenNotFoundException
import com.tbv.totalrecovery.infrastructure.manager.interfaces.AuthenticationManager
import com.tbv.totalrecovery.infrastructure.manager.interfaces.StorageManager
import io.reactivex.Single
import io.reactivex.schedulers.Schedulers
import timber.log.Timber

class FirebaseStorageManager(
    private val storage: FirebaseStorage,
    private val authenticationManager: AuthenticationManager
) : StorageManager {

    companion object {
        private const val PROFILE_PHOTO_FILE = "profilePhoto.jpg"
        private const val CHECK_IN_PHOTO_FILE = "checkInPhoto.jpg"
        private const val CHECK_OUT_PHOTO_FILE = "checkOutPhoto.jpg"
        private const val IMAGE_CONTENT_TYPE = "image/jpg"
    }

    override fun saveProfileImage(imageUri: Uri): Single<String> {
        return saveImage(imageUri, PROFILE_PHOTO_FILE)
    }

    override fun saveCheckInImage(meetingId: String, imageUri: Uri): Single<String> {
        return saveImage(imageUri, "$meetingId/$CHECK_IN_PHOTO_FILE")
    }

    override fun saveCheckOutImage(meetingId: String, imageUri: Uri): Single<String> {
        return saveImage(imageUri, "$meetingId/$CHECK_OUT_PHOTO_FILE")
    }

    private fun saveImage(uri: Uri, path: String): Single<String> {
        val uId = authenticationManager.getUserUid() ?: return Single.error(TokenNotFoundException())
        val imageRef = storage.reference.child("$uId/$path")

        val metadata = StorageMetadata.Builder()
            .setContentType(IMAGE_CONTENT_TYPE)
            .build()

        return Single.create<String> { emitter ->
            val uploadTask = imageRef.putFile(uri, metadata)
            uploadTask.continueWithTask { task ->
                if (task.isSuccessful) {
                    // Continue with the task to get the download URL
                    imageRef.downloadUrl
                } else {
                    throw task.exception!!
                }
            }.addOnSuccessListener { result ->
                emitter.onSuccess(result.toString())
            }.addOnFailureListener { exception ->
                Timber.w(exception)
                emitter.onError(exception)
            }
        }.subscribeOn(Schedulers.io())
    }
}
