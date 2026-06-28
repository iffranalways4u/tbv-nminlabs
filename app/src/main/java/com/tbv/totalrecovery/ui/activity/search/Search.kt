package com.tbv.totalrecovery.ui.activity.search

import com.tbv.totalrecovery.domain.model.Meeting
import com.tbv.totalrecovery.domain.model.Suggestion
import com.tbv.totalrecovery.ui.fragment.base.LoadingView
import org.threeten.bp.LocalDateTime

interface Search {
    interface View : LoadingView {
        fun showSuggestions(suggestions: List<Any>)
        fun dismissSuggestions()
        fun hideKeyboard()
        fun changeQuery(term: String)

        fun showMeetingsList(meetings: List<Meeting>, showNearest: Boolean, filtersActive: Boolean)
        fun showSearchError()

        fun startMeetingDetail(meeting: Meeting)
    }

    interface Presenter {
        fun onSearchViewFocusChanged(hasFocus: Boolean, term: String)
        fun onQueryTextChanged(term: String)
        fun onSuggestionsScrolled()
        fun onSuggestionSelected(suggestion: Suggestion)
        fun onSearchViewClosed()

        fun formatTime(date: LocalDateTime): String
        fun formatDateTime(date: LocalDateTime, timeZoneId: String): String
        fun formatDistance(distance: Double): String
        fun onMeetingClicked(meeting: Meeting)
    }
}
