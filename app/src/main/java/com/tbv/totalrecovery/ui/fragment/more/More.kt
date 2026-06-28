package com.tbv.totalrecovery.ui.fragment.more

import android.content.Context
import android.widget.ImageView
import com.tbv.totalrecovery.domain.model.User
import com.tbv.totalrecovery.ui.fragment.base.LoadingView

interface More {
    interface View : LoadingView {
        fun showUserData(user: User)
        fun startEditProfileScreen()
        fun startInviteSupportTeamScreen()
        fun shareUrl(url: String)
        fun showBrowserUrl(url: String)
        fun startLandingScreen()
        fun showLogoutErrorToast()
    }

    interface Presenter {
        fun refresh()

        fun onEditProfileClicked()
        fun loadImage(context: Context, photoUrl: String?, imageView: ImageView)
        fun onAddSupportClicked()
        fun onInviteFriends()
        fun onTermsOfServiceClicked()
        fun onPrivacyPolicyClicked()
        fun onContactUsClicked()
        fun onLogOutClicked()

        fun onDestroy()
    }
}
