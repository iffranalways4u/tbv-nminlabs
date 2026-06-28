package com.tbv.totalrecovery.domain.model

import org.threeten.bp.LocalDateTime

data class Geofence(
    val id: String,
    val name: String,
    val startDate: LocalDateTime,
    val lat: Double,
    val lng: Double,
    val radius: Double,
    val duration: Long? = null
)
