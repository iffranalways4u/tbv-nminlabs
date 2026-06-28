package com.tbv.totalrecovery.infrastructure.networking.interceptor

import com.tbv.totalrecovery.domain.util.DateUtils
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject

class TimezoneInterceptor @Inject constructor(private val dateUtils: DateUtils) : Interceptor {

    companion object {
        private const val TIMEZONE_ID_HEADER = "X-TBV-User-Timezone-Id"
        private const val TIMEZONE_OFFSET_HEADER = "X-TBV-User-Timezone-Offset"
    }

    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()

        val request = originalRequest.newBuilder()
            .addHeader(TIMEZONE_ID_HEADER, dateUtils.getCurrentTimeZoneId())
            .addHeader(TIMEZONE_OFFSET_HEADER, dateUtils.getCurrentTimeZoneOffset().toString())
            .build()

        return chain.proceed(request)
    }
}
