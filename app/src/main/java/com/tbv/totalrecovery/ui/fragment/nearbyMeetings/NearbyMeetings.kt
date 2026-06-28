package com.tbv.totalrecovery.ui.fragment.nearbyMeetings

import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.clustering.Cluster
import com.tbv.totalrecovery.domain.maps.ClusterMarker
import com.tbv.totalrecovery.domain.model.Filter
import com.tbv.totalrecovery.domain.model.Meeting
import com.tbv.totalrecovery.ui.activity.search.Search
import com.tbv.totalrecovery.ui.fragment.base.LoadingView

interface NearbyMeetings {
    interface View : LoadingView, Search.View {
        fun startFiltersScreen(filter: Filter)

        fun showRefreshView()
        fun hideRefreshView()

        fun showMapView()
        fun showListView()
        fun showListMenuButton()
        fun showMapMenuButton()

        fun loadMap()
        fun initMapUi()
        fun showUserLocation()
        fun setClusters(meetings: List<Meeting>)
        fun getCurrentMapZoomLevel(): Float?
        fun getMaxMapZoomLevel(): Float?
        fun centerCamera(locations: List<LatLng>)
        fun centerCamera(latLng: LatLng)
        fun showMeetingMapOverlay(meetings: List<Meeting>)
        fun hideMeetingMapOverlay()
    }

    interface Presenter : Search.Presenter {
        fun init()

        fun refreshMeetings()
        fun onFilterClicked()
        fun onFilterSelected(filter: Filter)

        fun onMapMenuClicked()
        fun onListMenuClicked()

        fun onMapLoaded()
        fun onMarkerClicked(marker: ClusterMarker)
        fun onOverlayCloseClicked()
        fun onClusterClicked(cluster: Cluster<ClusterMarker>)

        fun onDestroy()
    }
}
