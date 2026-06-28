package com.tbv.totalrecovery.infrastructure.manager.interfaces

import com.tbv.totalrecovery.domain.model.Filter
import com.tbv.totalrecovery.domain.model.Suggestion

interface LocalRecentSearchesManager {
    fun saveRecentSearch(suggestion: Suggestion)
    fun getRecentSearches(): List<Suggestion>
    fun getSavedFilters(): Filter?
    fun saveFilters(filters: Filter)
}
