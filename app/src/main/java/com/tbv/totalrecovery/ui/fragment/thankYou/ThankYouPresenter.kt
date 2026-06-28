package com.tbv.totalrecovery.ui.fragment.thankYou

import android.content.Context
import android.widget.ImageView
import com.tbv.totalrecovery.infrastructure.manager.interfaces.ImageManager
import timber.log.Timber
import javax.inject.Inject

class ThankYouPresenter @Inject constructor(
    private val view: ThankYou.View,
    private val imageManager: ImageManager
) : ThankYou.Presenter {

    override fun loadProfilePhoto(context: Context, photoUrl: String?, imageView: ImageView) {
        if (photoUrl != null) {
            imageManager.loadImage(context, photoUrl, imageView)
        } else {
            Timber.e(Throwable("Trying to load an empty profile picture"))
        }
    }

    override fun onFinishClicked() {
        view.startMainScreen()
        view.finishScreen()
    }
}
