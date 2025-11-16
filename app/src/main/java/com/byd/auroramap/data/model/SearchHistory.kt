package com.byd.auroramap.data.model

import com.google.android.gms.maps.model.LatLng

data class SearchHistory(
    val query: String,
    val timestamp: Long,
    val location: LatLng? = null
)

data class FavoritePlace(
    val id: String,
    val name: String,
    val address: String,
    val location: LatLng,
    val category: String = "其他",
    val addedTime: Long = System.currentTimeMillis()
)

data class RecentPlace(
    val placeInfo: PlaceInfo,
    val visitTime: Long = System.currentTimeMillis()
)
