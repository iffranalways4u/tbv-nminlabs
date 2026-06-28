package com.tbv.totalrecovery.domain.model

import androidx.annotation.StringRes
import com.tbv.totalrecovery.R

enum class SuggestionType(@StringRes val localizedText: Int) {
    CURRENT_LOCATION(R.string.suggestion_type_current_location),
    RECENT_SEARCH(R.string.suggestion_type_recent_searches),
    CITY(R.string.suggestion_type_city),
    STATE(R.string.suggestion_type_state),
    POSTAL_CODE(R.string.suggestion_type_postal_code),
    MEETING(R.string.suggestion_type_meeting);

    companion object {
        fun fromString(name: String): SuggestionType {
            return SuggestionType.values().find { it.name == name } ?: MEETING
        }
    }
}
