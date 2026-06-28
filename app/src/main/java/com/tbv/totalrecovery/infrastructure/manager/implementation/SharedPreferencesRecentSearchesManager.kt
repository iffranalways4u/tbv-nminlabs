package com.tbv.totalrecovery.infrastructure.manager.implementation

import android.app.Application
import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.tbv.totalrecovery.domain.model.Filter
import com.tbv.totalrecovery.domain.model.Suggestion
import com.tbv.totalrecovery.domain.model.SuggestionType
import com.tbv.totalrecovery.domain.util.Configuration.SHARED_PREFERENCES_NAME
import com.tbv.totalrecovery.domain.util.fromJson
import com.tbv.totalrecovery.infrastructure.manager.interfaces.LocalRecentSearchesManager

class SharedPreferencesRecentSearchesManager(application: Application) : LocalRecentSearchesManager {

    companion object {
        private const val KEY_RECENT_SEARCHES = "KEY_RECENT_SEARCHES"
        private const val MAX_RECENT_TERMS = 5
        private const val KEY_FILTERS = "KEY_FILTERS"
    }

    private var sharedPreferences: SharedPreferences =
        application.getSharedPreferences(SHARED_PREFERENCES_NAME, Context.MODE_PRIVATE)

    override fun saveRecentSearch(suggestion: Suggestion) {
        suggestion.type = SuggestionType.RECENT_SEARCH

        val recentSearches = getRecentSearches().toMutableList()
        recentSearches.remove(recentSearches.find { it.term == suggestion.term }) // Remove repeated items
        if (recentSearches.size >= MAX_RECENT_TERMS) recentSearches.removeAt(MAX_RECENT_TERMS - 1) // Remove last if max
        recentSearches.add(0, suggestion)

        val json = Gson().toJson(recentSearches)
        sharedPreferences.edit().putString(KEY_RECENT_SEARCHES, json).apply()
    }

    override fun getRecentSearches(): List<Suggestion> {
        val json = sharedPreferences.getString(KEY_RECENT_SEARCHES, null) ?: return emptyList()
        return Gson().fromJson<List<Suggestion>>(json)
    }

    override fun getSavedFilters(): Filter? {
        val json = sharedPreferences.getString(KEY_FILTERS, null) ?: return null
        return Gson().fromJson<Filter>(json)
    }

    override fun saveFilters(filters: Filter) {
        val json = Gson().toJson(filters)
        sharedPreferences.edit().putString(KEY_FILTERS, json).apply()
    }
}
