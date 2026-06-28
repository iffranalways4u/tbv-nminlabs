package com.tbv.totalrecovery.infrastructure.manager.implementation

import android.annotation.SuppressLint
import android.os.Handler
import android.os.Looper
import androidx.biometric.BiometricPrompt
import androidx.biometric.BiometricPrompt.ERROR_HW_NOT_PRESENT
import androidx.biometric.BiometricPrompt.ERROR_HW_UNAVAILABLE
import androidx.biometric.BiometricPrompt.ERROR_NO_BIOMETRICS
import androidx.fragment.app.FragmentActivity
import com.tbv.totalrecovery.R
import com.tbv.totalrecovery.domain.exception.biometrics.BiometricCancelledException
import com.tbv.totalrecovery.domain.exception.biometrics.BiometricsNotAvailableException
import com.tbv.totalrecovery.infrastructure.manager.interfaces.BiometricsManager
import io.reactivex.Completable
import timber.log.Timber
import java.util.concurrent.Executor

class BiometricsManagerImpl : BiometricsManager {

    private val executor = MainThreadExecutor()

    override fun authenticate(activity: FragmentActivity): Completable {
        return Completable.create { emitter ->
            val prompt = BiometricPrompt(
                activity,
                executor,
                object : BiometricPrompt.AuthenticationCallback() {
                    @SuppressLint("SwitchIntDef")
                    override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                        super.onAuthenticationError(errorCode, errString)
                        Timber.e("Auth Error. Code: $errorCode, $errString")
                        val exception = when (errorCode) {
                            ERROR_HW_NOT_PRESENT,
                            ERROR_HW_UNAVAILABLE,
                            ERROR_NO_BIOMETRICS ->
                                BiometricsNotAvailableException("Code: $errorCode, Message: $errString")
                            else -> BiometricCancelledException("Code: $errorCode, Message: $errString")
                        }

                        emitter.onError(exception)
                    }

                    override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                        super.onAuthenticationSucceeded(result)
                        Timber.d("Auth succeeded")
                        emitter.onComplete()
                    }
                }
            )

            val promptInfo = BiometricPrompt.PromptInfo.Builder()
                .setTitle(activity.getString(R.string.biometric_authentication_title))
                .setDescription(activity.getString(R.string.biometric_authentication_description))
                .setNegativeButtonText(activity.getString(R.string.global_cancel))
                .build()

            prompt.authenticate(promptInfo)
        }
    }

    inner class MainThreadExecutor : Executor {
        private val handler = Handler(Looper.getMainLooper())

        override fun execute(runnable: Runnable) {
            handler.post(runnable)
        }
    }
}
