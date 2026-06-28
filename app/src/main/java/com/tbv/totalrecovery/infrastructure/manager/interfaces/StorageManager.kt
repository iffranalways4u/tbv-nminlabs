package com.tbv.totalrecovery.infrastructure.manager.interfaces

import android.net.Uri
import io.reactivex.Single

interface StorageManager {
    fun saveProfileImage(imageUri: Uri): Single<String>
    fun saveCheckInImage(meetingId: String, imageUri: Uri): Single<String>
    fun saveCheckOutImage(meetingId: String, imageUri: Uri): Single<String>
}
