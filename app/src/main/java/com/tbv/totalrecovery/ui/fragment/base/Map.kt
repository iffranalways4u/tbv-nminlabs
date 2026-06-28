package com.tbv.totalrecovery.ui.fragment.base

import com.google.android.gms.maps.model.LatLng

interface Map {
    interface View {
        fun loadMap()
        fun initMapUi()
        fun changeCameraPosition(latLng: LatLng, zoom: Float)
        fun addMarker(latLng: LatLng)
        fun showUserLocation()
    }

    interface Presenter {
        fun onMapLoaded()
    }
}
