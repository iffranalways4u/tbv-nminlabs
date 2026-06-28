package com.tbv.totalrecovery.domain.dto

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.tbv.totalrecovery.R

enum class PhotoSource(@StringRes val text: Int, @DrawableRes val image: Int) {
    PHOTO_CAPTURE(R.string.profile_photo_capture, R.drawable.ic_camera),
    GALLERY_PICKER(R.string.profile_photo_gallery_picker, R.drawable.ic_gallery)
}
