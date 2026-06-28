package com.tbv.totalrecovery.infrastructure.repository

import com.tbv.totalrecovery.domain.model.Filter
import com.tbv.totalrecovery.domain.model.Suggestion
import com.tbv.totalrecovery.domain.util.Constants
import com.tbv.totalrecovery.infrastructure.manager.interfaces.LocalRecentSearchesManager
import com.tbv.totalrecovery.infrastructure.manager.interfaces.LocationManager
import com.tbv.totalrecovery.infrastructure.networking.request.SearchService
import io.reactivex.Single

class SearchRepositoryImpl(
    private val searchService: SearchService,
    private val locationManager: LocationManager,
    private val recentSearchesManager: LocalRecentSearchesManager
) : SearchRepository {

    override fun suggestTerms(term: String): Single<List<Suggestion>> {
        return locationManager.getLastLocationOrEmpty()
            .flatMap {
                val location = if (it == Constants.EMPTY_LOCATION) null else it
                searchService.suggestTerms(term, location?.latitude, location?.longitude)
            }
            .map {
                val list = it.toMutableList()
                list.addAll(recentSearchesManager.getRecentSearches())
                list
            }
    }

    override fun saveRecentSearch(suggestion: Suggestion) {
        recentSearchesManager.saveRecentSearch(suggestion)
    }

    override fun getSavedFilters(): Filter? {
        return recentSearchesManager.getSavedFilters()
    }

    override fun saveFilters(filters: Filter) {
        recentSearchesManager.saveFilters(filters)
    }
}
