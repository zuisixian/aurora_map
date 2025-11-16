package com.byd.auroramap.ui.components

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.byd.auroramap.data.model.PlaceInfo
import com.byd.auroramap.data.model.RouteInfo
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*

@Composable
fun MapView(
    cameraPositionState: CameraPositionState,
    currentLocation: LatLng?,
    selectedPlace: PlaceInfo?,
    searchResults: List<PlaceInfo>,
    currentRoute: RouteInfo?,
    mapType: com.byd.auroramap.data.model.MapType,
    showTraffic: Boolean,
    droppedPin: com.byd.auroramap.data.model.Pin?,
    onMapClick: () -> Unit,
    onMapLongClick: (LatLng) -> Unit,
    onMarkerClick: (PlaceInfo) -> Unit
) {
    val googleMapType = when (mapType) {
        com.byd.auroramap.data.model.MapType.NORMAL -> MapType.NORMAL
        com.byd.auroramap.data.model.MapType.SATELLITE -> MapType.SATELLITE
        com.byd.auroramap.data.model.MapType.TERRAIN -> MapType.TERRAIN
        com.byd.auroramap.data.model.MapType.HYBRID -> MapType.HYBRID
    }
    
    val uiSettings = remember {
        MapUiSettings(
            zoomControlsEnabled = false,
            myLocationButtonEnabled = false,
            compassEnabled = true,
            mapToolbarEnabled = false
        )
    }
    
    val properties = remember(googleMapType, showTraffic, currentLocation) {
        MapProperties(
            mapType = googleMapType,
            isTrafficEnabled = showTraffic,
            isMyLocationEnabled = currentLocation != null
        )
    }
    
    GoogleMap(
        modifier = Modifier.fillMaxSize(),
        cameraPositionState = cameraPositionState,
        properties = properties,
        uiSettings = uiSettings,
        onMapClick = { onMapClick() },
        onMapLongClick = { latLng -> onMapLongClick(latLng) }
    ) {
        // 当前位置标记
        currentLocation?.let {
            Marker(
                state = MarkerState(position = it),
                title = "我的位置",
                icon = BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_AZURE)
            )
        }
        
        // 搜索结果标记
        searchResults.forEach { place ->
            Marker(
                state = MarkerState(position = place.location),
                title = place.name,
                snippet = place.address,
                icon = if (place == selectedPlace) {
                    BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_RED)
                } else {
                    BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_ORANGE)
                },
                onClick = {
                    onMarkerClick(place)
                    true
                }
            )
        }
        
        // 选中的地点标记
        selectedPlace?.let { place ->
            if (place !in searchResults) {
                Marker(
                    state = MarkerState(position = place.location),
                    title = place.name,
                    snippet = place.address,
                    icon = BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_RED)
                )
            }
        }
        
        // 放置的图钉
        droppedPin?.let { pin ->
            Marker(
                state = MarkerState(position = pin.location),
                title = "放置的图钉",
                snippet = pin.address,
                icon = BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_RED)
            )
        }
        
        // 路线绘制
        currentRoute?.let { route ->
            Polyline(
                points = route.polylinePoints,
                color = Color(0xFF4285F4),
                width = 12f,
                geodesic = true
            )
            
            // 起点标记
            route.polylinePoints.firstOrNull()?.let { start ->
                Marker(
                    state = MarkerState(position = start),
                    title = "起点",
                    icon = BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_GREEN)
                )
            }
            
            // 终点标记
            route.polylinePoints.lastOrNull()?.let { end ->
                Marker(
                    state = MarkerState(position = end),
                    title = "终点",
                    icon = BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_RED)
                )
            }
        }
    }
}
