package com.tbv.totalrecovery.infrastructure.networking.request

import com.tbv.totalrecovery.domain.model.Suggestion
import io.reactivex.Single

interface SearchService {
    fun suggestTerms(term: String, lat: Double?, lng: Double?): Single<List<Suggestion>>
}
