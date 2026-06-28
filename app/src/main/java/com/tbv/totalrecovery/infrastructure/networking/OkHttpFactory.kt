package com.tbv.totalrecovery.infrastructure.networking

import com.chuckerteam.chucker.api.ChuckerInterceptor
import com.tbv.totalrecovery.infrastructure.networking.interceptor.AuthTokenInterceptor
import com.tbv.totalrecovery.infrastructure.networking.interceptor.TimezoneInterceptor
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit

object OkHttpFactory {
    fun createOkHttpClient(
        authTokenInterceptor: AuthTokenInterceptor,
        timezoneInterceptor: TimezoneInterceptor,
        chuckInterceptor: ChuckerInterceptor
    ): OkHttpClient = OkHttpClient.Builder()
        .addNetworkInterceptor(chuckInterceptor)
        .addNetworkInterceptor(authTokenInterceptor)
        .addNetworkInterceptor(timezoneInterceptor)
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()
}
