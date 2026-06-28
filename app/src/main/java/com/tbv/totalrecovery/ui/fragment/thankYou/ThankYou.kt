package com.tbv.totalrecovery.ui.fragment.thankYou

import android.content.Context
import android.widget.ImageView

interface ThankYou {
    interface View {
        fun startMainScreen()
        fun showProgressBar()
        fun hideProgressBar()
        fun finishScreen()
    }

    interface Presenter {
        fun loadProfilePhoto(context: Context, photoUrl: String?, imageView: ImageView)
        fun onFinishClicked()
    }
}
