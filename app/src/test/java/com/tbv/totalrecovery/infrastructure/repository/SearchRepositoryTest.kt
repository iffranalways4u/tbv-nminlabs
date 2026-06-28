package com.tbv.totalrecovery.infrastructure.repository

import com.tbv.totalrecovery.RxTrampolineSchedulerRule
import com.tbv.totalrecovery.TestFactory.lastLocation
import com.tbv.totalrecovery.TestFactory.meeting
import com.tbv.totalrecovery.domain.model.Suggestion
import com.tbv.totalrecovery.domain.model.SuggestionType
import com.tbv.totalrecovery.infrastructure.manager.interfaces.LocalRecentSearchesManager
import com.tbv.totalrecovery.infrastructure.manager.interfaces.LocationManager
import com.tbv.totalrecovery.infrastructure.networking.request.SearchService
import io.reactivex.Single
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.BDDMockito.given
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner
import org.mockito.kotlin.verify

@RunWith(MockitoJUnitRunner::class)
class SearchRepositoryTest {

    @get:Rule val testSchedulerRule = RxTrampolineSchedulerRule()

    @Mock lateinit var searchService: SearchService
    @Mock lateinit var locationManager: LocationManager
    @Mock lateinit var recentSearchesManager: LocalRecentSearchesManager
    @InjectMocks lateinit var repository: SearchRepositoryImpl

    @Before
    fun setUp() {
        given(locationManager.getLastLocationOrEmpty()).willReturn(Single.just(lastLocation))

        meeting.location.distance = null
    }

    @Test
    fun itShouldSuggestTerms() {
        given(searchService.suggestTerms("term", lastLocation.latitude, lastLocation.longitude)).willReturn(
            Single.just(
                listOf(
                    Suggestion("term1", SuggestionType.MEETING),
                    Suggestion("term2", SuggestionType.CITY)
                )
            )
        )
        given(recentSearchesManager.getRecentSearches()).willReturn(
            listOf(Suggestion("recent", SuggestionType.RECENT_SEARCH))
        )

        repository.suggestTerms("term")
            .test()
            .assertResult(
                listOf(
                    Suggestion("term1", SuggestionType.MEETING),
                    Suggestion("term2", SuggestionType.CITY),
                    Suggestion("recent", SuggestionType.RECENT_SEARCH)
                )
            )
    }

    @Test
    fun itShouldSaveRecentSearch() {
        repository.saveRecentSearch(Suggestion("term1", SuggestionType.MEETING))
        verify(recentSearchesManager).saveRecentSearch(Suggestion("term1", SuggestionType.MEETING))
    }
}
