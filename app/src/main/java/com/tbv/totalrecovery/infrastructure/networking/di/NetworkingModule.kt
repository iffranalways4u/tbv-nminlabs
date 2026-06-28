package com.tbv.totalrecovery.infrastructure.networking.di

import android.app.Application
import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.api.cache.http.HttpCache
import com.chuckerteam.chucker.api.ChuckerInterceptor
import com.tbv.totalrecovery.application.AppModule
import com.tbv.totalrecovery.infrastructure.networking.HttpCacheFactory
import com.tbv.totalrecovery.infrastructure.networking.OkHttpFactory
import com.tbv.totalrecovery.infrastructure.networking.graphql.GraphQLFactory
import com.tbv.totalrecovery.infrastructure.networking.graphql.ISO8601Adapter
import com.tbv.totalrecovery.infrastructure.networking.graphql.request.ApolloMeetingsService
import com.tbv.totalrecovery.infrastructure.networking.graphql.request.ApolloSearchService
import com.tbv.totalrecovery.infrastructure.networking.graphql.request.ApolloSupportContactService
import com.tbv.totalrecovery.infrastructure.networking.graphql.request.ApolloUserService
import com.tbv.totalrecovery.infrastructure.networking.interceptor.AuthTokenInterceptor
import com.tbv.totalrecovery.infrastructure.networking.interceptor.TimezoneInterceptor
import com.tbv.totalrecovery.infrastructure.networking.request.MeetingsService
import com.tbv.totalrecovery.infrastructure.networking.request.SearchService
import com.tbv.totalrecovery.infrastructure.networking.request.SupportContactService
import com.tbv.totalrecovery.infrastructure.networking.request.UserService
import dagger.Module
import dagger.Provides
import okhttp3.OkHttpClient
import javax.inject.Singleton

@Module(includes = [AppModule::class])
class NetworkingModule {

    @Provides
    @Singleton
    fun provideISO8601Adapter(): ISO8601Adapter = ISO8601Adapter()

    @Provides
    @Singleton
    fun provideApolloClient(
        typeAdapter: ISO8601Adapter,
        okHttpClient: OkHttpClient,
        httpCache: HttpCache
    ): ApolloClient = GraphQLFactory.createApolloClient(okHttpClient, typeAdapter, httpCache)

    @Provides
    @Singleton
    fun provideChuckInterceptor(application: Application): ChuckerInterceptor = ChuckerInterceptor(application)

    @Provides
    @Singleton
    fun provideHttpClient(
        authTokenInterceptor: AuthTokenInterceptor,
        timezoneInterceptor: TimezoneInterceptor,
        chuckInterceptor: ChuckerInterceptor
    ): OkHttpClient = OkHttpFactory.createOkHttpClient(
        authTokenInterceptor,
        timezoneInterceptor,
        chuckInterceptor
    )

    @Provides
    @Singleton
    fun provideHttpCache(application: Application): HttpCache = HttpCacheFactory.createHttpCache(application)

    @Provides
    @Singleton
    fun provideUserService(apolloClient: ApolloClient): UserService = ApolloUserService(apolloClient)

    @Provides
    @Singleton
    fun provideSupportContactService(apolloClient: ApolloClient): SupportContactService =
        ApolloSupportContactService(apolloClient)

    @Provides
    @Singleton
    fun provideMeetingsService(apolloClient: ApolloClient): MeetingsService =
        ApolloMeetingsService(apolloClient)

    @Provides
    @Singleton
    fun provideSearchService(apolloClient: ApolloClient): SearchService =
        ApolloSearchService(apolloClient)
}
