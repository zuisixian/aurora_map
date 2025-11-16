package com.byd.auroramap.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.byd.auroramap.data.model.MapType
import com.byd.auroramap.data.model.PlaceInfo
import com.byd.auroramap.data.model.RouteInfo
import com.byd.auroramap.data.model.TravelMode
import com.byd.auroramap.data.repository.MapsRepository
import com.google.android.gms.maps.model.LatLng
import kotlinx.coroutines.launch

class MapViewModel : ViewModel() {
    private val repository = MapsRepository("prettyboykey")
    
    var uiState by mutableStateOf(MapUiState())
        private set
    
    fun onSearchQueryChange(query: String) {
        uiState = uiState.copy(searchQuery = query)
    }
    
    fun searchPlaces(location: LatLng) {
        if (uiState.searchQuery.isBlank()) return
        
        uiState = uiState.copy(isLoading = true, errorMessage = null)
        
        viewModelScope.launch {
            // 优先使用新的 searchTextNew API
            repository.searchTextNew(uiState.searchQuery, location).fold(
                onSuccess = { places ->
                    uiState = uiState.copy(
                        searchResults = places,
                        isLoading = false,
                        showSearchResults = true
                    )
                },
                onFailure = { error ->
                    // 降级到旧 API
                    repository.searchPlaces(uiState.searchQuery, location).fold(
                        onSuccess = { places ->
                            uiState = uiState.copy(
                                searchResults = places,
                                isLoading = false,
                                showSearchResults = true
                            )
                        },
                        onFailure = { fallbackError ->
                            uiState = uiState.copy(
                                isLoading = false,
                                errorMessage = fallbackError.message ?: "搜索失败"
                            )
                        }
                    )
                }
            )
        }
    }
    
    private var autocompleteJob: kotlinx.coroutines.Job? = null
    
    fun autocompleteSearch(location: LatLng) {
        if (uiState.searchQuery.isBlank() || uiState.searchQuery.length < 2) {
            uiState = uiState.copy(searchResults = emptyList(), showSearchResults = false)
            return
        }
        
        // 取消之前的请求
        autocompleteJob?.cancel()
        
        // 防抖：延迟 300ms 后执行
        autocompleteJob = viewModelScope.launch {
            kotlinx.coroutines.delay(300)
            repository.autocompleteNew(uiState.searchQuery, location).fold(
                onSuccess = { places ->
                    uiState = uiState.copy(
                        searchResults = places,
                        showSearchResults = true
                    )
                },
                onFailure = { error ->
                    // 自动补全失败时不显示错误，静默失败
                    android.util.Log.e("MapViewModel", "Autocomplete failed", error)
                }
            )
        }
    }
    
    fun getNearbyPlaces(location: LatLng, type: String) {
        uiState = uiState.copy(isLoading = true, errorMessage = null)
        
        viewModelScope.launch {
            repository.getNearbyPlaces(location, type).fold(
                onSuccess = { places ->
                    uiState = uiState.copy(
                        nearbyPlaces = places,
                        isLoading = false
                    )
                },
                onFailure = { error ->
                    uiState = uiState.copy(
                        isLoading = false,
                        errorMessage = error.message ?: "获取附近地点失败"
                    )
                }
            )
        }
    }
    
    fun getDirections(origin: LatLng, destination: LatLng, travelMode: TravelMode = TravelMode.DRIVING) {
        uiState = uiState.copy(isLoading = true, errorMessage = null)
        
        viewModelScope.launch {
            repository.getDirections(origin, destination, travelMode).fold(
                onSuccess = { route ->
                    uiState = uiState.copy(
                        currentRoute = route,
                        isLoading = false,
                        showDirections = true,
                        routeOrigin = origin,
                        routeDestination = destination
                    )
                },
                onFailure = { error ->
                    uiState = uiState.copy(
                        isLoading = false,
                        errorMessage = error.message ?: "路径规划失败"
                    )
                }
            )
        }
    }
    
    fun selectPlace(place: PlaceInfo) {
        // 检查坐标是否有效
        if (place.location.latitude == 0.0 && place.location.longitude == 0.0 && place.id.isNotEmpty()) {
            // 需要获取完整的地点详情
            uiState = uiState.copy(isLoading = true)
            viewModelScope.launch {
                repository.getPlaceDetailsNew(place.id).fold(
                    onSuccess = { placeDetails ->
                        uiState = uiState.copy(
                            selectedPlace = placeDetails,
                            showSearchResults = false,
                            isLoading = false
                        )
                    },
                    onFailure = { error ->
                        android.util.Log.e("MapViewModel", "Get place details error", error)
                        // 降级：使用文本搜索
                        viewModelScope.launch {
                            repository.searchTextNew(place.name, null).fold(
                                onSuccess = { places ->
                                    if (places.isNotEmpty()) {
                                        uiState = uiState.copy(
                                            selectedPlace = places[0],
                                            showSearchResults = false,
                                            isLoading = false
                                        )
                                    } else {
                                        uiState = uiState.copy(
                                            isLoading = false,
                                            errorMessage = "无法获取地点详情"
                                        )
                                    }
                                },
                                onFailure = {
                                    uiState = uiState.copy(
                                        isLoading = false,
                                        errorMessage = "无法获取地点详情"
                                    )
                                }
                            )
                        }
                    }
                )
            }
        } else {
            // 坐标有效，直接使用
            uiState = uiState.copy(
                selectedPlace = place,
                showSearchResults = false
            )
        }
    }
    
    fun clearSelectedPlace() {
        uiState = uiState.copy(selectedPlace = null)
    }
    
    fun clearRoute() {
        uiState = uiState.copy(
            currentRoute = null,
            showDirections = false,
            routeOrigin = null,
            routeDestination = null
        )
    }
    
    fun showDirections() {
        uiState = uiState.copy(showDirections = true)
    }
    
    fun setMapType(mapType: MapType) {
        uiState = uiState.copy(mapType = mapType)
    }
    
    fun setTravelMode(travelMode: TravelMode) {
        uiState = uiState.copy(travelMode = travelMode)
        
        // 如果已有路线，重新规划
        val origin = uiState.routeOrigin
        val destination = uiState.routeDestination
        if (origin != null && destination != null) {
            getDirections(origin, destination, travelMode)
        }
    }
    
    fun toggleTrafficLayer() {
        uiState = uiState.copy(showTraffic = !uiState.showTraffic)
    }
    
    fun dismissError() {
        uiState = uiState.copy(errorMessage = null)
    }
    
    fun hideSearchResults() {
        uiState = uiState.copy(showSearchResults = false)
    }
    
    fun dropPin(location: LatLng, address: String = "") {
        val pin = com.byd.auroramap.data.model.Pin(
            location = location,
            address = address
        )
        uiState = uiState.copy(
            droppedPin = pin,
            showPinDetails = true
        )
        
        // 获取地址
        if (address.isEmpty()) {
            viewModelScope.launch {
                repository.reverseGeocode(location).fold(
                    onSuccess = { fetchedAddress ->
                        updatePinAddress(fetchedAddress)
                    },
                    onFailure = {
                        // 地址获取失败，保持默认
                    }
                )
            }
        }
    }
    
    fun updatePinAddress(address: String) {
        uiState.droppedPin?.let { pin ->
            uiState = uiState.copy(
                droppedPin = pin.copy(address = address)
            )
        }
    }
    
    fun updatePinLabel(label: String) {
        uiState.droppedPin?.let { pin ->
            uiState = uiState.copy(
                droppedPin = pin.copy(label = label)
            )
        }
    }
    
    fun savePin() {
        uiState.droppedPin?.let { pin ->
            uiState = uiState.copy(
                droppedPin = pin.copy(isSaved = true)
            )
            // TODO: 保存到本地存储
        }
    }
    
    fun clearPin() {
        uiState = uiState.copy(
            droppedPin = null,
            showPinDetails = false
        )
    }
    
    fun getPinDirections() {
        val pin = uiState.droppedPin ?: return
        val origin = uiState.routeOrigin ?: return
        
        getDirections(origin, pin.location, uiState.travelMode)
    }
}

data class MapUiState(
    val searchQuery: String = "",
    val searchResults: List<PlaceInfo> = emptyList(),
    val nearbyPlaces: List<PlaceInfo> = emptyList(),
    val selectedPlace: PlaceInfo? = null,
    val currentRoute: RouteInfo? = null,
    val routeOrigin: LatLng? = null,
    val routeDestination: LatLng? = null,
    val mapType: MapType = MapType.NORMAL,
    val travelMode: TravelMode = TravelMode.DRIVING,
    val showTraffic: Boolean = false,
    val showSearchResults: Boolean = false,
    val showDirections: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val droppedPin: com.byd.auroramap.data.model.Pin? = null,
    val showPinDetails: Boolean = false
)
