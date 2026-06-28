package com.tbv.totalrecovery.infrastructure.repository

import com.tbv.totalrecovery.domain.model.Filter
import com.tbv.totalrecovery.domain.model.Suggestion
import io.reactivex.Single

interface SearchRepository {
    fun suggestTerms(term: String): Single<List<Suggestion>>
    fun saveRecentSearch(suggestion: Suggestion)
    fun getSavedFilters(): Filter?
    fun saveFilters(filters: Filter)
}
