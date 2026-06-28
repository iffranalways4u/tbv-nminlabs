package com.tbv.totalrecovery.infrastructure.networking.graphql

import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.api.cache.http.HttpCache
import com.tbv.totalrecovery.BuildConfig
import com.tbv.totalrecovery.infrastructure.networking.graphql.request.type.CustomType
import okhttp3.OkHttpClient

object GraphQLFactory {
    fun createApolloClient(
        okHttpClient: OkHttpClient,
        typeAdapter: ISO8601Adapter,
        httpCache: HttpCache
    ): ApolloClient = ApolloClient.builder()
        .serverUrl(BuildConfig.GRAPHQL_BASE)
        .httpCache(httpCache)
        .okHttpClient(okHttpClient)
        .addCustomTypeAdapter(CustomType.ISODATETIME, typeAdapter)
        .build()
}
