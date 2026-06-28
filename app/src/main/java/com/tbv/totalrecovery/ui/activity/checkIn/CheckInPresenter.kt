package com.tbv.totalrecovery.ui.activity.checkIn

import android.content.Context
import android.net.Uri
import android.widget.ImageView
import androidx.annotation.RawRes
import androidx.fragment.app.FragmentActivity
import com.tbv.totalrecovery.domain.exception.biometrics.BiometricCancelledException
import com.tbv.totalrecovery.domain.exception.biometrics.BiometricsNotAvailableException
import com.tbv.totalrecovery.domain.model.BiometricVerificationType
import com.tbv.totalrecovery.domain.model.CheckInMode
import com.tbv.totalrecovery.domain.model.Location
import com.tbv.totalrecovery.infrastructure.manager.interfaces.BiometricsManager
import com.tbv.totalrecovery.infrastructure.manager.interfaces.ImageManager
import com.tbv.totalrecovery.infrastructure.manager.interfaces.NotificationManager
import com.tbv.totalrecovery.infrastructure.manager.interfaces.StorageManager
import com.tbv.totalrecovery.infrastructure.repository.MeetingsRepository
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.addTo
import timber.log.Timber
import javax.inject.Inject

class CheckInPresenter @Inject constructor(
    private val view: CheckIn.View,
    private val meetingsRepository: MeetingsRepository,
    private val biometricsManager: BiometricsManager,
    private val storageManager: StorageManager,
    private val notificationManager: NotificationManager,
    private val imageManager: ImageManager
) : CheckIn.Presenter {

    private val disposables = CompositeDisposable()

    private lateinit var meetingId: String
    private var overrideLocation: Location? = null
    private lateinit var checkInMode: CheckInMode

    override fun init(
        activity: FragmentActivity,
        meetingId: String,
        overrideLocationLat: Double,
        overrideLocationLng: Double,
        checkInMode: CheckInMode
    ) {
        this.meetingId = meetingId
        this.checkInMode = checkInMode
        view.startAnimation()
        notificationManager.cancelCheckInNotification()

        if (overrideLocationLat != 0.0 && overrideLocationLng != 0.0) {
            val location = Location(overrideLocationLat, overrideLocationLng, 100.0)
            this.overrideLocation = location
            checkInWithBiometrics(activity, meetingId, location)
        } else {
            checkInWithBiometrics(activity, meetingId, null)
        }
    }

    private fun checkInWithBiometrics(
        activity: FragmentActivity,
        meetingId: String,
        overriddenLocation: Location?
    ) {
        // Fingerprint is the only Biometric authentication method supported in the API
        biometricsManager.authenticate(activity)
            .andThen(
                meetingsRepository.checkIn(
                    meetingId,
                    BiometricVerificationType.FINGERPRINT,
                    overriddenLocation != null,
                    overriddenLocation,
                    this.checkInMode
                )
            )
            .observeOn(AndroidSchedulers.mainThread())
            .subscribe({ attendance ->
                view.startCheckedInScreen(attendance)
                view.finishScreen()
            }, { exception ->
                when (exception) {
                    is BiometricsNotAvailableException -> {
                        Timber.w("Biometrics not available, starting photo authentication")
                        view.showPhotoAuthenticationDialog()
                    }
                    is BiometricCancelledException -> {
                        Timber.e(exception)
                        view.showBiometricAuthenticationCancelledError()
                        view.finishScreen()
                    }
                    else -> {
                        // It should be a error in meetingsRepository call
                        view.showCheckInError()
                        view.finishScreen()
                    }
                }
            })
            .addTo(disposables)
    }

    override fun onPhotoVerificationDialogClosed() {
        view.finishScreen()
    }

    override fun onPhotoVerificationDialogFinished(imageUri: Uri) {
        checkInWithPhoto(imageUri, this.overrideLocation)
    }

    private fun checkInWithPhoto(imageUri: Uri, overrideLocation: Location?) {
        storageManager.saveCheckInImage(meetingId, imageUri)
            .flatMap {
                meetingsRepository.checkIn(
                    meetingId, it, overrideLocation != null, overrideLocation,
                    this.checkInMode
                )
            }
            .observeOn(AndroidSchedulers.mainThread())
            .subscribe({ attendance ->
                attendance.overriddenLocation = overrideLocation
                attendance.checkInMode = this.checkInMode
                view.startCheckedInScreen(attendance)
                view.finishScreen()
            }, { e ->
                Timber.e(e)
                view.showCheckInError()
                view.finishScreen()
            })
            .addTo(disposables)
    }

    override fun loadGif(context: Context, @RawRes gif: Int, imageView: ImageView) {
        imageManager.loadGif(context, gif, imageView)
    }

    override fun onDestroy() {
        disposables.clear()
    }
}
