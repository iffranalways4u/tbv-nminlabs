package com.tbv.totalrecovery.infrastructure.networking.interceptor

import com.tbv.totalrecovery.infrastructure.manager.interfaces.AuthenticationManager
import okhttp3.Interceptor
import okhttp3.Response
import timber.log.Timber
import javax.inject.Inject

class AuthTokenInterceptor @Inject constructor(private val authenticationManager: AuthenticationManager) : Interceptor {

    companion object {
        private const val AUTHORIZATION = "Authorization"
    }

    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()

        val authToken = authenticationManager.getToken().onErrorReturnItem("").blockingGet()
        val request = if (!authToken.isNullOrEmpty()) {
            originalRequest.newBuilder()
                .addHeader(AUTHORIZATION, authToken)
                .build()
        } else {
            Timber.w("Empty authentication token")
            originalRequest
        }

        return chain.proceed(request)
    }
}
