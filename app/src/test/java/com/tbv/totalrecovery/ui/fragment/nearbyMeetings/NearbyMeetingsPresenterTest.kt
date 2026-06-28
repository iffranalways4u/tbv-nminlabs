package com.tbv.totalrecovery.ui.fragment.nearbyMeetings

import android.app.Application
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.clustering.Cluster
import com.tbv.totalrecovery.R
import com.tbv.totalrecovery.RxTrampolineSchedulerRule
import com.tbv.totalrecovery.domain.dto.HeaderItem
import com.tbv.totalrecovery.domain.maps.ClusterMarker
import com.tbv.totalrecovery.domain.model.Address
import com.tbv.totalrecovery.domain.model.DayOfWeek
import com.tbv.totalrecovery.domain.model.DistanceFilter
import com.tbv.totalrecovery.domain.model.Filter
import com.tbv.totalrecovery.domain.model.Location
import com.tbv.totalrecovery.domain.model.Meeting
import com.tbv.totalrecovery.domain.model.Program
import com.tbv.totalrecovery.domain.model.Suggestion
import com.tbv.totalrecovery.domain.model.SuggestionType
import com.tbv.totalrecovery.domain.model.TimeOfDay
import com.tbv.totalrecovery.domain.util.DateUtils
import com.tbv.totalrecovery.infrastructure.manager.interfaces.LocationManager
import com.tbv.totalrecovery.infrastructure.manager.interfaces.PermissionsManager
import com.tbv.totalrecovery.infrastructure.repository.MeetingsRepository
import com.tbv.totalrecovery.infrastructure.repository.SearchRepository
import io.reactivex.Single
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.ArgumentMatchers.anyList
import org.mockito.Mock
import org.mockito.Mockito.mock
import org.mockito.Mockito.verify
import org.mockito.junit.MockitoJUnitRunner
import org.mockito.kotlin.any
import org.mockito.kotlin.given
import org.mockito.kotlin.never
import org.threeten.bp.Duration
import org.threeten.bp.LocalDateTime

@RunWith(MockitoJUnitRunner::class)
class NearbyMeetingsPresenterTest {

    @get:Rule
    val testSchedulerRule = RxTrampolineSchedulerRule()

    @Mock
    lateinit var view: NearbyMeetings.View
    @Mock
    lateinit var dateUtils: DateUtils
    @Mock
    lateinit var locationManager: LocationManager
    @Mock
    lateinit var searchRepository: SearchRepository
    @Mock
    lateinit var meetingsRepository: MeetingsRepository
    @Mock
    lateinit var permissionsManager: PermissionsManager
    @Mock
    lateinit var application: Application
    lateinit var presenter: NearbyMeetingsPresenter

    private val date = LocalDateTime.of(2018, 7, 25, 23, 15)
    private val address = Address("street", "city", "state", "postalCode")
    private val meeting = Meeting(
        "id",
        "name",
        address,
        date,
        "America/New_York",
        Duration.ofHours(1),
        Location(1.0, 2.0, 3.0),
        Program.NA,
        false,
        null,
        null,
        false
    )
    private val meetings = listOf(meeting)

    @Before
    fun setUp() {
        given(application.getString(R.string.nearby_meetings_current_location)).willReturn("Current Location")

        presenter = NearbyMeetingsPresenter(
            view, dateUtils, locationManager, searchRepository, meetingsRepository,
            permissionsManager, application
        )
    }

    @Test
    fun itShouldInitView() {
        given(meetingsRepository.getNearbyMeetings(Filter.default)).willReturn(Single.just(meetings))
        given(permissionsManager.hasLocationPermission(application)).willReturn(true)

        presenter.init()

        verify(view).loadMap()
        verify(view).changeQuery("Current Location")
        verify(view).hideMeetingMapOverlay()
        verify(view).setClusters(meetings)
        verify(view).centerCamera(meetings.map { it.location.latLng })
        verify(view).showUserLocation()
        verify(view).showMeetingsList(meetings, true, false)
    }

    @Test
    fun itShouldRefreshMeetings() {
        given(meetingsRepository.getNearbyMeetings(Filter.default)).willReturn(Single.just(meetings))

        presenter.refreshMeetings()

        verify(searchRepository, never()).saveRecentSearch(any())
        verify(view).hideMeetingMapOverlay()
        verify(view).setClusters(meetings)
        verify(view).centerCamera(meetings.map { it.location.latLng })
        verify(view).showMeetingsList(meetings, true, false)
    }

    @Test
    fun itShouldFormatTime() {
        given(dateUtils.getTimeString(date)).willReturn("11:15pm")
        assertEquals("11:15pm", presenter.formatTime(date))
    }

    @Test
    fun itShouldFormatDate() {
        given(dateUtils.getDateTimeRecurringString(date, "America/New_York")).willReturn("Every Wednesday at 11:15pm")
        assertEquals("Every Wednesday at 11:15pm", presenter.formatDateTime(date, "America/New_York"))
    }

    @Test
    fun itShouldFormatDistance() {
        given(locationManager.formatDistance(1.444)).willReturn("1.122 mi")
        assertEquals("1.122 mi", presenter.formatDistance(1.444))
    }

    @Test
    fun itShouldStartFiltersScreen() {
        presenter.onFilterClicked()
        verify(view).startFiltersScreen(Filter.default)
    }

    @Test
    fun itShouldChangeFilter() {
        given(
            meetingsRepository.getNearbyMeetings(
                Filter(listOf(), DayOfWeek.FRI, TimeOfDay.MORNING, DistanceFilter.FIVE, false)
            )
        )
            .willReturn(Single.just(meetings))

        presenter.onFilterSelected(Filter(listOf(), DayOfWeek.FRI, TimeOfDay.MORNING, DistanceFilter.FIVE, false))

        verify(view).hideMeetingMapOverlay()
        verify(view).setClusters(meetings)
        verify(view).centerCamera(meetings.map { it.location.latLng })
        verify(view).showMeetingsList(meetings, false, true)
    }

    @Test
    fun itShouldStartMeetingDetail() {
        presenter.onMeetingClicked(meeting)

        verify(view).startMeetingDetail(meeting)
    }

    @Test
    fun itShouldSuggestTermsOnSearchViewFocus() {
        given(searchRepository.suggestTerms("term")).willReturn(
            Single.just(
                listOf(
                    Suggestion("term1", SuggestionType.MEETING)
                )
            )
        )

        presenter.onSearchViewFocusChanged(true, "term")

        verify(view).showSuggestions(
            listOf(
                Suggestion("Current Location", SuggestionType.CURRENT_LOCATION),
                HeaderItem(SuggestionType.MEETING.localizedText),
                Suggestion("term1", SuggestionType.MEETING)
            )
        )
    }

    @Test
    fun itShouldNotSuggestTermsOnSearchViewFocusLost() {
        presenter.onSearchViewFocusChanged(false, "term")

        verify(view, never()).showSuggestions(anyList())
    }

    @Test
    fun itShouldSuggestTermsOnQueryTextChange() {
        given(searchRepository.suggestTerms("term")).willReturn(
            Single.just(
                listOf(
                    Suggestion("term1", SuggestionType.MEETING),
                    Suggestion("term2", SuggestionType.CITY),
                    Suggestion("term3", SuggestionType.MEETING)
                )
            )
        )

        presenter.onQueryTextChanged("term")

        verify(view).showSuggestions(
            listOf(
                Suggestion("Current Location", SuggestionType.CURRENT_LOCATION),
                HeaderItem(SuggestionType.MEETING.localizedText),
                Suggestion("term1", SuggestionType.MEETING),
                Suggestion("term3", SuggestionType.MEETING),
                HeaderItem(SuggestionType.CITY.localizedText),
                Suggestion("term2", SuggestionType.CITY)
            )
        )
    }

    @Test
    fun itShouldHideKeyboardWhenSuggestionsAreScrolled() {
        presenter.onSuggestionsScrolled()

        verify(view).hideKeyboard()
    }

    @Test
    fun itShouldGetNearbyMeetingsWhenSuggestionIsSelected() {
        given(meetingsRepository.getNearbyMeetings(Filter.default, 10.0, 20.0)).willReturn(Single.just(meetings))

        val suggestion = Suggestion("term", SuggestionType.MEETING, 10.0, 20.0)
        presenter.onSuggestionSelected(suggestion)

        verify(view).hideKeyboard()
        verify(view).dismissSuggestions()
        verify(view).changeQuery("term")
        verify(searchRepository).saveRecentSearch(suggestion)
        verify(view).hideMeetingMapOverlay()
        verify(view).setClusters(meetings)
        verify(view).centerCamera(meetings.map { it.location.latLng })
        verify(view).showMeetingsList(meetings, false, false)
    }

    @Test
    fun itShouldGetLocationAndNearbyMeetingsWhenSuggestionIsACity() {
        given(locationManager.getLocationFromName("New York")).willReturn(Single.just(LatLng(3.0, 4.0)))
        given(meetingsRepository.getNearbyMeetings(Filter.default, 3.0, 4.0)).willReturn(Single.just(meetings))

        val suggestion = Suggestion("New York", SuggestionType.CITY, 10.0, 20.0)
        presenter.onSuggestionSelected(suggestion)

        verify(view).hideKeyboard()
        verify(view).dismissSuggestions()
        verify(view).changeQuery("New York")
        verify(searchRepository).saveRecentSearch(suggestion)
        verify(view).showMeetingsList(meetings, false, false)
    }

    @Test
    fun itShouldUseMeetingLocationIfCityIsNotFound() {
        given(locationManager.getLocationFromName("New York")).willReturn(Single.error(Exception()))
        given(meetingsRepository.getNearbyMeetings(Filter.default, 10.0, 20.0)).willReturn(Single.just(meetings))

        val suggestion = Suggestion("New York", SuggestionType.CITY, 10.0, 20.0)
        presenter.onSuggestionSelected(suggestion)

        verify(view).hideKeyboard()
        verify(view).dismissSuggestions()
        verify(view).changeQuery("New York")
        verify(searchRepository).saveRecentSearch(suggestion)
        verify(view).showMeetingsList(meetings, false, false)
    }

    @Test
    fun itShouldDismissSuggestionsOnCancelClicked() {
        presenter.onSearchViewClosed()

        verify(view).hideKeyboard()
        verify(view).dismissSuggestions()
    }

    @Test
    fun itShouldSwitchToMapView() {
        presenter.onMapMenuClicked()

        verify(view).showMapView()
        verify(view).showListMenuButton()
    }

    @Test
    fun itShouldSwitchToListView() {
        presenter.onListMenuClicked()

        verify(view).showListView()
        verify(view).showMapMenuButton()
    }

    @Test
    fun itShouldInitMap() {
        presenter.onMapLoaded()

        verify(view).initMapUi()
    }

    @Test
    fun itShouldShowMeetingMapOverlay() {
        presenter.onMarkerClicked(ClusterMarker(meeting))

        verify(view).centerCamera(meeting.location.latLng)
        verify(view).showMeetingMapOverlay(listOf(meeting))
    }

    @Test
    fun itShouldHideMeetingMapOverlay() {
        presenter.onOverlayCloseClicked()

        verify(view).hideMeetingMapOverlay()
    }

    @Test
    fun itShouldShowMeetingOverlayIfMeetingsAreAtTheSameLocation() {
        given(view.getCurrentMapZoomLevel()).willReturn(1f)
        given(view.getMaxMapZoomLevel()).willReturn(1f)

        val cluster = mock(Cluster::class.java) as Cluster<ClusterMarker>
        given(cluster.items).willReturn(listOf(ClusterMarker(meeting)))
        presenter.onClusterClicked(cluster)

        verify(view).centerCamera(listOf(meeting.location.latLng))
        verify(view).showMeetingMapOverlay(listOf(meeting))
    }

    @Test
    fun itShouldNotShowMeetingOverlayIfNotAtMaxZoom() {
        given(view.getCurrentMapZoomLevel()).willReturn(1f)
        given(view.getMaxMapZoomLevel()).willReturn(2f)

        val cluster = mock(Cluster::class.java) as Cluster<ClusterMarker>
        given(cluster.items).willReturn(listOf(ClusterMarker(meeting)))
        presenter.onClusterClicked(cluster)

        verify(view).centerCamera(listOf(meeting.location.latLng))
        verify(view, never()).showMeetingMapOverlay(listOf(meeting))
    }

    @Test
    fun itShouldNotShowUserLocationIfPermissionIsNotGranted() {
        given(meetingsRepository.getNearbyMeetings(Filter.default)).willReturn(Single.just(meetings))
        given(permissionsManager.hasLocationPermission(application)).willReturn(false)

        presenter.init()

        verify(view, never()).showUserLocation()
    }
}
