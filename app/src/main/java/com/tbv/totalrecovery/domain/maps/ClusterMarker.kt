package com.tbv.totalrecovery.domain.maps

import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.clustering.ClusterItem
import com.tbv.totalrecovery.domain.model.Meeting

data class ClusterMarker(val meeting: Meeting) : ClusterItem {

    val latLng: LatLng = meeting.location.latLng
    val markerColor = meeting.program.colorRes

    override fun getSnippet() = null
    override fun getTitle() = null
    override fun getPosition() = latLng
}
