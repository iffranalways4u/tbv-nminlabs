package com.tbv.totalrecovery.infrastructure.networking

import android.content.Context
import com.apollographql.apollo.api.cache.http.HttpCache
import com.apollographql.apollo.cache.http.ApolloHttpCache
import com.apollographql.apollo.cache.http.DiskLruHttpCacheStore

object HttpCacheFactory {
    fun createHttpCache(context: Context): HttpCache {
        val cacheSize = 1024L * 1024L // Bytes
        val cacheStore = DiskLruHttpCacheStore(context.applicationContext.cacheDir, cacheSize)
        return ApolloHttpCache(cacheStore)
    }
}
