package com.tbv.totalrecovery.infrastructure.manager.interfaces

import android.content.Context
import android.widget.ImageView
import androidx.annotation.RawRes

interface ImageManager {
    fun loadImage(context: Context, url: String, imageView: ImageView)
    fun loadGif(context: Context, @RawRes gif: Int, imageView: ImageView)
}
