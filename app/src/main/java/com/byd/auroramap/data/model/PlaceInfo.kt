package com.byd.auroramap.data.model

import com.google.android.gms.maps.model.LatLng

data class PlaceInfo(
    val id: String,
    val name: String,
    val address: String,
    val location: LatLng,
    val rating: Float? = null,
    val types: List<String> = emptyList(),
    val phoneNumber: String? = null,
    val website: String? = null,
    val openNow: Boolean? = null
)

data class RouteInfo(
    val distance: String,
    val duration: String,
    val polylinePoints: List<LatLng>,
    val steps: List<RouteStep>
)

data class RouteStep(
    val instruction: String,
    val distance: String,
    val duration: String,
    val startLocation: LatLng,
    val endLocation: LatLng
)

enum class MapType {
    NORMAL,
    SATELLITE,
    TERRAIN,
    HYBRID
}

enum class TravelMode {
    DRIVING,
    WALKING,
    BICYCLING,
    TRANSIT
}
