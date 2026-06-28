package com.tbv.totalrecovery.domain.model

data class Suggestion(
    val term: String,
    var type: SuggestionType,
    var lat: Double? = null,
    var lng: Double? = null
)
