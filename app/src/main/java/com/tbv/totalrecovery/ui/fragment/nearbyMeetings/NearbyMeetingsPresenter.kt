package com.tbv.totalrecovery.ui.fragment.nearbyMeetings

import android.app.Application
import com.google.maps.android.clustering.Cluster
import com.tbv.totalrecovery.R
import com.tbv.totalrecovery.domain.dto.HeaderItem
import com.tbv.totalrecovery.domain.maps.ClusterMarker
import com.tbv.totalrecovery.domain.model.Filter
import com.tbv.totalrecovery.domain.model.Meeting
import com.tbv.totalrecovery.domain.model.Suggestion
import com.tbv.totalrecovery.domain.model.SuggestionType
import com.tbv.totalrecovery.domain.util.DateUtils
import com.tbv.totalrecovery.infrastructure.manager.interfaces.LocationManager
import com.tbv.totalrecovery.infrastructure.manager.interfaces.PermissionsManager
import com.tbv.totalrecovery.infrastructure.repository.MeetingsRepository
import com.tbv.totalrecovery.infrastructure.repository.SearchRepository
import io.reactivex.Single
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.SerialDisposable
import org.threeten.bp.LocalDateTime
import timber.log.Timber
import javax.inject.Inject

class NearbyMeetingsPresenter @Inject constructor(
    private val view: NearbyMeetings.View,
    private val dateUtils: DateUtils,
    private val locationManager: LocationManager,
    private val searchRepository: SearchRepository,
    private val meetingsRepository: MeetingsRepository,
    private val permissionsManager: PermissionsManager,
    private val application: Application
) : NearbyMeetings.Presenter {

    private val searchDisposable = SerialDisposable()
    private val suggestionsDisposable = SerialDisposable()

    private var filter = Filter.default
    private val currentLocationSuggestion = Suggestion(
        application.getString(R.string.nearby_meetings_current_location),
        SuggestionType.CURRENT_LOCATION
    )
    private var suggestion: Suggestion = currentLocationSuggestion

    override fun init() {
        val savedFilter = searchRepository.getSavedFilters()
        if (savedFilter != null) {
            filter = savedFilter
        }
        view.loadMap()
        view.changeQuery(suggestion.term) // Initial query
        refreshMeetings()
    }

    override fun refreshMeetings() {
        searchMeetings(suggestion, filter)
    }

    private fun searchMeetings(suggestion: Suggestion, filter: Filter) {
        getLocationFromSuggestion(suggestion)
            .doOnSuccess {
                suggestion.lat = it.first
                suggestion.lng = it.second
            }
            .flatMap {
                meetingsRepository.getNearbyMeetings(filter, suggestion.lat, suggestion.lng)
            }
            .doOnSuccess {
                if (suggestion.type != SuggestionType.CURRENT_LOCATION)
                    searchRepository.saveRecentSearch(suggestion)
            }
            .observeOn(AndroidSchedulers.mainThread())
            .doOnSubscribe { view.showRefreshView() }
            .doAfterTerminate { view.hideRefreshView() }
            .subscribe({ meetings ->
                // Map View
                view.hideMeetingMapOverlay()
                view.setClusters(meetings)
                view.centerCamera(meetings.map { it.location.latLng })
                if (permissionsManager.hasLocationPermission(application)) view.showUserLocation()

                // List View
                view.showMeetingsList(
                    meetings,
                    suggestion == currentLocationSuggestion && filter == Filter.default,
                    filter != Filter.default
                )
            }, { exception ->
                Timber.w(exception)
                view.showSearchError()
            })
            .apply { searchDisposable.set(this) }
    }

    private fun getLocationFromSuggestion(suggestion: Suggestion): Single<Pair<Double?, Double?>> {
        return when (suggestion.type) {
            SuggestionType.POSTAL_CODE, SuggestionType.STATE, SuggestionType.CITY ->
                // Suggestion location comes from a meeting. We need to found the center of the city/state/zipCode
                locationManager.getLocationFromName(suggestion.term).map {
                    Pair<Double?, Double?>(it.latitude, it.longitude)
                }
                    .doOnError { Timber.w(it) }
                    // Return meeting location, at least it is near
                    .onErrorReturn { Pair(suggestion.lat, suggestion.lng) }

            SuggestionType.MEETING, SuggestionType.CURRENT_LOCATION, SuggestionType.RECENT_SEARCH ->
                // Do nothing, meeting location is accurate
                Single.just(Pair(suggestion.lat, suggestion.lng))
        }
    }

    override fun onMeetingClicked(meeting: Meeting) {
        view.startMeetingDetail(meeting)
    }

    override fun formatTime(date: LocalDateTime): String = dateUtils.getTimeString(date)
    override fun formatDateTime(date: LocalDateTime, timeZoneId: String): String =
        dateUtils.getDateTimeRecurringString(date, timeZoneId)

    override fun formatDistance(distance: Double): String = locationManager.formatDistance(distance)

    override fun onFilterClicked() {
        view.startFiltersScreen(filter)
    }

    override fun onFilterSelected(filter: Filter) {
        Timber.d("Filter changed: $filter")
        this.filter = filter
        searchRepository.saveFilters(filter)

        searchMeetings(suggestion, filter)
    }

    override fun onSearchViewFocusChanged(hasFocus: Boolean, term: String) {
        if (hasFocus) suggestTerms(term)
    }

    override fun onQueryTextChanged(term: String) {
        suggestTerms(term)
    }

    private fun suggestTerms(term: String) {
        searchRepository.suggestTerms(term)
            .observeOn(AndroidSchedulers.mainThread())
            .subscribe({
                // Add current location
                val mutableSuggestions = it.toMutableList()
                mutableSuggestions.add(0, currentLocationSuggestion)

                // Group suggestions by type
                val suggestionsForType = LinkedHashMap<Int, MutableList<Suggestion>>()
                for (suggestion in mutableSuggestions) {
                    if (suggestion.type.localizedText !in suggestionsForType) {
                        suggestionsForType[suggestion.type.localizedText] = mutableListOf()
                    }

                    suggestionsForType[suggestion.type.localizedText]?.add(suggestion)
                }

                // Create list with headers
                val suggestionItems = ArrayList<Any>()
                for ((type, suggestions) in suggestionsForType) {
                    if (type != SuggestionType.CURRENT_LOCATION.localizedText) suggestionItems.add(HeaderItem(type))
                    suggestionItems.addAll(suggestions)
                }

                view.showSuggestions(suggestionItems)
            }, { exception -> Timber.w(exception) })
            .apply { suggestionsDisposable.set(this) }
    }

    override fun onSuggestionsScrolled() {
        view.hideKeyboard()
    }

    override fun onSuggestionSelected(suggestion: Suggestion) {
        dismissSuggestions()
        view.changeQuery(suggestion.term)
        onSearchSubmitted(suggestion)
    }

    override fun onSearchViewClosed() {
        dismissSuggestions()
    }

    private fun dismissSuggestions() {
        view.hideKeyboard()
        view.dismissSuggestions()
        suggestionsDisposable.set(null)
    }

    private fun onSearchSubmitted(suggestion: Suggestion) {
        this.suggestion = suggestion
        searchMeetings(suggestion, filter)
    }

    override fun onMapMenuClicked() {
        view.showMapView()
        view.showListMenuButton()
    }

    override fun onListMenuClicked() {
        view.showListView()
        view.showMapMenuButton()
    }

    override fun onMapLoaded() {
        view.initMapUi()
    }

    override fun onMarkerClicked(marker: ClusterMarker) {
        view.centerCamera(marker.latLng)
        view.showMeetingMapOverlay(listOf(marker.meeting))
    }

    override fun onOverlayCloseClicked() {
        view.hideMeetingMapOverlay()
    }

    override fun onClusterClicked(cluster: Cluster<ClusterMarker>) {
        view.centerCamera(cluster.items.map { it.latLng })
        if (view.getCurrentMapZoomLevel() == view.getMaxMapZoomLevel()) {
            // Multiple meetings at the same location
            view.showMeetingMapOverlay(cluster.items.map { it.meeting })
        }
    }

    override fun onDestroy() {
        searchDisposable.dispose()
        suggestionsDisposable.dispose()
    }
}
