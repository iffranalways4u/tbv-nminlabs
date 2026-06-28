package com.tbv.totalrecovery.ui.fragment.more

import android.content.Context
import android.widget.ImageView
import com.tbv.totalrecovery.application.AppConstants
import com.tbv.totalrecovery.domain.util.Configuration
import com.tbv.totalrecovery.infrastructure.manager.interfaces.AuthenticationManager
import com.tbv.totalrecovery.infrastructure.manager.interfaces.GeofencesManager
import com.tbv.totalrecovery.infrastructure.manager.interfaces.ImageManager
import com.tbv.totalrecovery.infrastructure.manager.interfaces.NotificationManager
import com.tbv.totalrecovery.infrastructure.networking.request.UserService
import com.tbv.totalrecovery.infrastructure.repository.MeetingsRepository
import io.reactivex.Completable
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.addTo
import timber.log.Timber
import javax.inject.Inject

class MorePresenter @Inject constructor(
    private val view: More.View,
    private val imageManager: ImageManager,
    private val userService: UserService,
    private val authenticationManager: AuthenticationManager,
    private val meetingsRepository: MeetingsRepository,
    private val geofencesManager: GeofencesManager,
    private val notificationManager: NotificationManager
) : More.Presenter {

    private val disposables = CompositeDisposable()

    override fun refresh() {
        userService.getUser()
            .observeOn(AndroidSchedulers.mainThread())
            .doOnSubscribe { view.showProgressBar() }
            .doFinally { view.hideProgressBar() }
            .subscribe({ user ->
                view.showUserData(user)
            }, { _ -> /*TODO Should we show an error? */ })
            .addTo(disposables)
    }

    override fun onEditProfileClicked() {
        view.startEditProfileScreen()
    }

    override fun onAddSupportClicked() {
        view.startInviteSupportTeamScreen()
    }

    override fun onInviteFriends() {
        view.shareUrl(Configuration.APP_URL)
    }

    override fun onTermsOfServiceClicked() {
        view.showBrowserUrl(AppConstants.TERMS_OF_SERVICE_URL)
    }

    override fun onPrivacyPolicyClicked() {
        view.showBrowserUrl(AppConstants.PRIVACY_POLICY_URL)
    }

    override fun onContactUsClicked() {
        view.showBrowserUrl(AppConstants.CONTACT_URL)
    }

    override fun onLogOutClicked() {
        authenticationManager.logOut()
            .andThen(
                meetingsRepository.getCheckedIn()?.let { meetingsRepository.checkOut(it.id) }
                    ?: Completable.complete()
            )
            .andThen(geofencesManager.removeGeofences())
            .doOnComplete { notificationManager.cancelAll() }
            .subscribe({
                view.startLandingScreen()
            }, { exception ->
                Timber.e(exception)
                view.showLogoutErrorToast()
            })
            .addTo(disposables)
    }

    override fun loadImage(context: Context, photoUrl: String?, imageView: ImageView) {
        if (photoUrl != null) {
            imageManager.loadImage(context, photoUrl, imageView)
        } else {
            Timber.e(Throwable("Trying to load an empty profile picture"))
        }
    }

    override fun onDestroy() {
        disposables.clear()
    }
}
