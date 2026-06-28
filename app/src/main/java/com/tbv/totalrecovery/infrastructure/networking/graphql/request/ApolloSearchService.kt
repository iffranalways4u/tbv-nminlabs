package com.tbv.totalrecovery.infrastructure.networking.graphql.request

import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.exception.ApolloException
import com.apollographql.apollo.rx2.Rx2Apollo
import com.tbv.totalrecovery.domain.model.Suggestion
import com.tbv.totalrecovery.domain.model.SuggestionType
import com.tbv.totalrecovery.infrastructure.networking.graphql.request.type.LocationInput
import com.tbv.totalrecovery.infrastructure.networking.graphql.request.type.SuggestTermsInput
import com.tbv.totalrecovery.infrastructure.networking.request.SearchService
import io.reactivex.Single
import io.reactivex.schedulers.Schedulers
import timber.log.Timber

class ApolloSearchService(private val apolloClient: ApolloClient) : SearchService {

    override fun suggestTerms(term: String, lat: Double?, lng: Double?): Single<List<Suggestion>> {
        val location = if (lat != null && lng != null) LocationInput.builder()
            .lat(lat)
            .lng(lng)
            .build() else null

        val query = SuggestTermsQuery(
            SuggestTermsInput.builder()
                .term(term)
                .location(location)
                .build()
        )

        return Rx2Apollo.from(apolloClient.query(query))
            .singleOrError()
            .flatMap { response ->
                if (response.errors()?.isNotEmpty() == true) {
                    val message = response.errors()?.first()?.customAttributes()!!["code"].toString()
                    Timber.w(message)
                    return@flatMap Single.error<List<Suggestion>>(ApolloException(message))
                }

                val suggestTerms = response.data()?.suggestTerms?.map {
                    Suggestion(
                        it.term,
                        SuggestionType.fromString(it.type.name),
                        it.location.lat,
                        it.location.lng
                    )
                }

                Single.just(suggestTerms ?: listOf())
            }
            .subscribeOn(Schedulers.io())
    }
}
