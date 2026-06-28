package com.tbv.totalrecovery.infrastructure.manager.implementation

import android.content.Context
import android.widget.ImageView
import androidx.annotation.RawRes
import com.bumptech.glide.signature.ObjectKey
import com.google.firebase.storage.FirebaseStorage
import com.tbv.totalrecovery.R
import com.tbv.totalrecovery.infrastructure.manager.interfaces.ImageManager
import com.tbv.totalrecovery.ui.util.glide.GlideApp

class FirebaseGlideImageManager(private val firebaseStorage: FirebaseStorage) : ImageManager {

    override fun loadImage(context: Context, url: String, imageView: ImageView) {
        val reference = firebaseStorage.getReferenceFromUrl(url)
        GlideApp.with(context)
            .load(reference)
            .circleCrop()
            .placeholder(R.drawable.ic_profile)
            .signature(ObjectKey(url)) // If the url changes do not use cache
            .into(imageView)
    }

    override fun loadGif(context: Context, @RawRes gif: Int, imageView: ImageView) {
        GlideApp.with(context)
            .asGif()
            .load(gif)
            .into(imageView)
    }
}
