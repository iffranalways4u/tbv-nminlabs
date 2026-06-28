package com.tbv.totalrecovery.domain.maps

import android.content.Context
import android.graphics.Color
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.model.BitmapDescriptor
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.MarkerOptions
import com.google.maps.android.clustering.ClusterManager
import com.google.maps.android.clustering.view.DefaultClusterRenderer

class LocationClusterRenderer(
    val context: Context?,
    map: GoogleMap?,
    clusterManager: ClusterManager<ClusterMarker>
) : DefaultClusterRenderer<ClusterMarker>(context, map, clusterManager) {

    init {
        // Cluster meetings at the same location so markers do not overlap
        minClusterSize = 1
    }

    override fun onBeforeClusterItemRendered(item: ClusterMarker, markerOptions: MarkerOptions) {
        super.onBeforeClusterItemRendered(item, markerOptions)
        val context = this.context
        if (context != null) {
            val colorStr = context.getString(item.markerColor)
            markerOptions.icon(CustomBitmapDescriptorFactory.fromColorString(colorStr))
        }
    }
}

object CustomBitmapDescriptorFactory : Any() {
    private fun getHsvFromColor(colorString: String): FloatArray {
        val hsv = FloatArray(3)
        val _color = Color.parseColor(colorString)
        Color.colorToHSV(_color, hsv)
        return hsv
    }

    fun fromColorString(colorString: String): BitmapDescriptor {
        return BitmapDescriptorFactory.defaultMarker(getHsvFromColor(colorString)[0])
    }
}
