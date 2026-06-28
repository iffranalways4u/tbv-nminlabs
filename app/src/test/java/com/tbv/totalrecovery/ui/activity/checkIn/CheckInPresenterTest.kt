package com.tbv.totalrecovery.ui.activity.checkIn

import android.content.Context
import android.net.Uri
import android.widget.ImageView
import androidx.fragment.app.FragmentActivity
import com.tbv.totalrecovery.RxTrampolineSchedulerRule
import com.tbv.totalrecovery.domain.exception.biometrics.BiometricCancelledException
import com.tbv.totalrecovery.domain.exception.biometrics.BiometricsNotAvailableException
import com.tbv.totalrecovery.domain.model.Attendance
import com.tbv.totalrecovery.domain.model.BiometricVerificationType
import com.tbv.totalrecovery.domain.model.CheckInMode
import com.tbv.totalrecovery.infrastructure.manager.interfaces.BiometricsManager
import com.tbv.totalrecovery.infrastructure.manager.interfaces.ImageManager
import com.tbv.totalrecovery.infrastructure.manager.interfaces.NotificationManager
import com.tbv.totalrecovery.infrastructure.manager.interfaces.StorageManager
import com.tbv.totalrecovery.infrastructure.repository.MeetingsRepository
import io.reactivex.Completable
import io.reactivex.Single
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.BDDMockito.given
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.Mockito.mock
import org.mockito.Mockito.verify
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class CheckInPresenterTest {

    @get:Rule val testSchedulerRule = RxTrampolineSchedulerRule()

    @Mock lateinit var view: CheckIn.View
    @Mock lateinit var meetingsRepository: MeetingsRepository
    @Mock lateinit var biometricsManager: BiometricsManager
    @Mock lateinit var storageManager: StorageManager
    @Mock lateinit var notificationManager: NotificationManager
    @Mock lateinit var imageManager: ImageManager
    @InjectMocks lateinit var presenter: CheckInPresenter

    private val context = mock(FragmentActivity::class.java)
    private val attendance = mock(Attendance::class.java)

    @Test
    fun itShouldCheckInWithBiometrics() {
        given(biometricsManager.authenticate(context)).willReturn(Completable.complete())
        given(
            meetingsRepository.checkIn(
                "id", BiometricVerificationType.FINGERPRINT, false,
                null, CheckInMode.IN_PERSON
            )
        )
            .willReturn(Single.just(attendance))

        presenter.init(context, "id", 0.0, 0.0, CheckInMode.IN_PERSON)

        verify(view).startAnimation()
        verify(notificationManager).cancelCheckInNotification()
        verify(meetingsRepository).checkIn(
            "id", BiometricVerificationType.FINGERPRINT,
            false, null, CheckInMode.IN_PERSON
        )
        verify(view).startCheckedInScreen(attendance)
        verify(view).finishScreen()
    }

    @Test
    fun itShouldShowPhotoAuthenticationDialog() {
        given(biometricsManager.authenticate(context)).willReturn(Completable.error(BiometricsNotAvailableException()))
        given(
            meetingsRepository.checkIn(
                "id", BiometricVerificationType.FINGERPRINT,
                false, null, CheckInMode.IN_PERSON
            )
        )
            .willReturn(Single.just(attendance))

        presenter.init(context, "id", 0.0, 0.0, CheckInMode.IN_PERSON)
        verify(view).showPhotoAuthenticationDialog()
    }

    @Test
    fun itShouldCheckInWithPhoto() {
        given(biometricsManager.authenticate(context)).willReturn(Completable.error(BiometricsNotAvailableException()))
        given(
            meetingsRepository.checkIn(
                "id", BiometricVerificationType.FINGERPRINT,
                false, null, CheckInMode.IN_PERSON
            )
        )
            .willReturn(Single.just(attendance))
        given(
            meetingsRepository.checkIn(
                "id", "path", false,
                null, CheckInMode.IN_PERSON
            )
        ).willReturn(Single.just(attendance))
        val uri = mock(Uri::class.java)
        given(storageManager.saveCheckInImage("id", uri)).willReturn(Single.just("path"))

        presenter.init(context, "id", 0.0, 0.0, CheckInMode.IN_PERSON)
        presenter.onPhotoVerificationDialogFinished(uri)

        verify(storageManager).saveCheckInImage("id", uri)
        verify(meetingsRepository).checkIn("id", "path", false, null, CheckInMode.IN_PERSON)
        verify(view).startCheckedInScreen(attendance)
        verify(view).finishScreen()
    }

    @Test
    fun itShouldFinishIfPhotoVerificationDialogIsClosed() {
        presenter.onPhotoVerificationDialogClosed()

        verify(view).finishScreen()
    }

    @Test
    fun itShouldFinishScreenOnBiometricCancelled() {
        given(biometricsManager.authenticate(context)).willReturn(Completable.error(BiometricCancelledException()))
        given(
            meetingsRepository.checkIn(
                "id", BiometricVerificationType.FINGERPRINT,
                false, null, CheckInMode.IN_PERSON
            )
        )
            .willReturn(Single.just(attendance))

        presenter.init(context, "id", 0.0, 0.0, CheckInMode.IN_PERSON)

        verify(meetingsRepository).checkIn(
            "id", BiometricVerificationType.FINGERPRINT,
            false, null, CheckInMode.IN_PERSON
        )
        verify(view).showBiometricAuthenticationCancelledError()
        verify(view).finishScreen()
    }

    @Test
    fun itShouldFinishScreenOnCheckInError() {
        given(biometricsManager.authenticate(context)).willReturn(Completable.complete())
        given(
            meetingsRepository.checkIn(
                "id", BiometricVerificationType.FINGERPRINT,
                false, null, CheckInMode.IN_PERSON
            )
        )
            .willReturn(Single.error(Exception()))

        presenter.init(context, "id", 0.0, 0.0, CheckInMode.IN_PERSON)
        verify(view).showCheckInError()
        verify(view).finishScreen()
    }

    @Test
    fun itShouldCheckInIfLocationIsNotAvailable() {
        given(biometricsManager.authenticate(context)).willReturn(Completable.complete())
        given(
            meetingsRepository.checkIn(
                "id", BiometricVerificationType.FINGERPRINT,
                false, null, CheckInMode.IN_PERSON
            )
        )
            .willReturn(Single.just(attendance))

        presenter.init(context, "id", 0.0, 0.0, CheckInMode.IN_PERSON)

        verify(meetingsRepository).checkIn(
            "id", BiometricVerificationType.FINGERPRINT,
            false, null, CheckInMode.IN_PERSON
        )
        verify(view).startCheckedInScreen(attendance)
        verify(view).finishScreen()
    }

    @Test
    fun itShouldLoadGif() {
        val context = mock(Context::class.java)
        val imageView = mock(ImageView::class.java)
        presenter.loadGif(context, 0, imageView)
        verify(imageManager).loadGif(context, 0, imageView)
    }
}
