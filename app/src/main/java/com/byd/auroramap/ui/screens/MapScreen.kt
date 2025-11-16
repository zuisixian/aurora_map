package com.byd.auroramap.ui.screens

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.byd.auroramap.data.local.PreferencesManager
import com.byd.auroramap.ui.components.*
import com.byd.auroramap.viewmodel.MapViewModel
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.rememberCameraPositionState

@SuppressLint("MissingPermission")
@Composable
fun MapScreen(
    hasLocationPermission: Boolean,
    viewModel: MapViewModel = viewModel()
) {
    val context = LocalContext.current
    val uiState = viewModel.uiState
    val prefsManager = remember { PreferencesManager(context) }
    
    // 当前导航项
    var selectedNavItem by remember { mutableStateOf(NavigationItem.EXPLORE) }
    
    // 默认位置（北京）
    var currentLocation by remember { 
        mutableStateOf(prefsManager.getLastLocation() ?: LatLng(39.9042, 116.4074)) 
    }
    
    // 获取当前位置
    LaunchedEffect(hasLocationPermission) {
        if (hasLocationPermission) {
            val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)
            fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                location?.let {
                    currentLocation = LatLng(it.latitude, it.longitude)
                    prefsManager.saveLastLocation(currentLocation)
                }
            }
        }
    }
    
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(currentLocation, 15f)
    }
    
    // 地点选择器状态
    var showOriginPicker by remember { mutableStateOf(false) }
    var showDestinationPicker by remember { mutableStateOf(false) }
    var showOriginMapPicker by remember { mutableStateOf(false) }
    var showDestinationMapPicker by remember { mutableStateOf(false) }
    
    // 路线起点和终点状态
    var routeOrigin by remember { mutableStateOf<Pair<String, LatLng>?>(null) }
    var routeDestination by remember { mutableStateOf<Pair<String, LatLng>?>(null) }
    
    // 初始化路线终点（如果有选中的地点或图钉）
    LaunchedEffect(uiState.selectedPlace, uiState.droppedPin) {
        if (routeDestination == null) {
            uiState.selectedPlace?.let { place ->
                routeDestination = Pair(place.name, place.location)
            } ?: uiState.droppedPin?.let { pin ->
                routeDestination = Pair(pin.address.ifEmpty { "目的地" }, pin.location)
            }
        }
    }
    
    Scaffold(
        bottomBar = {
            BottomNavigationBar(
                selectedItem = selectedNavItem,
                onItemSelected = { selectedNavItem = it }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
        // 地图
        MapView(
            cameraPositionState = cameraPositionState,
            currentLocation = if (hasLocationPermission) currentLocation else null,
            selectedPlace = uiState.selectedPlace,
            searchResults = uiState.searchResults,
            currentRoute = uiState.currentRoute,
            mapType = uiState.mapType,
            showTraffic = uiState.showTraffic,
            droppedPin = uiState.droppedPin,
            onMapClick = {
                viewModel.clearSelectedPlace()
                viewModel.hideSearchResults()
            },
            onMapLongClick = { latLng ->
                // 长按地图放置图钉
                viewModel.dropPin(latLng)
                // 获取地址（反向地理编码）
                // TODO: 实现反向地理编码
            },
            onMarkerClick = { place ->
                viewModel.selectPlace(place)
            }
        )
        
        // 搜索栏
        SearchBar(
            query = uiState.searchQuery,
            onQueryChange = { query ->
                viewModel.onSearchQueryChange(query)
                // 触发自动补全（防抖在 ViewModel 中处理）
                if (query.length >= 2) {
                    viewModel.autocompleteSearch(cameraPositionState.position.target)
                } else if (query.isEmpty()) {
                    viewModel.hideSearchResults()
                }
            },
            onSearch = {
                if (uiState.searchQuery.isNotBlank()) {
                    prefsManager.addSearchHistory(uiState.searchQuery, cameraPositionState.position.target)
                    viewModel.searchPlaces(cameraPositionState.position.target)
                }
            },
            modifier = Modifier.padding(top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding())
        )
        
        // 地图控制按钮
        MapControls(
            mapType = uiState.mapType,
            showTraffic = uiState.showTraffic,
            onMapTypeChange = viewModel::setMapType,
            onTrafficToggle = viewModel::toggleTrafficLayer,
            onMyLocationClick = {
                if (hasLocationPermission) {
                    cameraPositionState.position = CameraPosition.fromLatLngZoom(currentLocation, 15f)
                }
            }
        )
        
        // 搜索结果列表
        if (uiState.showSearchResults && uiState.searchResults.isNotEmpty()) {
            SearchResultsList(
                results = uiState.searchResults,
                onPlaceClick = { place ->
                    viewModel.selectPlace(place)
                    // 不在这里移动地图，等待 selectedPlace 更新后再移动
                },
                onDismiss = viewModel::hideSearchResults
            )
        }
        
        // 监听 selectedPlace 变化，移动地图到该位置
        LaunchedEffect(uiState.selectedPlace) {
            uiState.selectedPlace?.let { place ->
                // 确保坐标有效
                if (place.location.latitude != 0.0 || place.location.longitude != 0.0) {
                    cameraPositionState.position = CameraPosition.fromLatLngZoom(place.location, 16f)
                }
            }
        }
        
        // 地点详情底部弹窗
        if (uiState.selectedPlace != null && !uiState.showDirections) {
            val place = uiState.selectedPlace
            val isFavorite = prefsManager.isFavorite(place.id)
            PlaceDetailsSheet(
                place = place,
                onDismiss = viewModel::clearSelectedPlace,
                onDirectionsClick = {
                    // 设置终点并进入路线选择模式
                    routeDestination = Pair(place.name, place.location)
                    routeOrigin = null // 清空起点，让用户选择
                    viewModel.clearSelectedPlace() // 关闭 POI 详情页面
                    viewModel.showDirections() // 显示路线规划界面
                    showOriginPicker = true // 自动打开起点选择器
                },
                isFavorite = isFavorite,
                onFavoriteToggle = {
                    if (isFavorite) {
                        prefsManager.removeFavorite(place.id)
                    } else {
                        prefsManager.addFavorite(
                            com.byd.auroramap.data.model.FavoritePlace(
                                id = place.id,
                                name = place.name,
                                address = place.address,
                                location = place.location,
                                category = place.types.firstOrNull() ?: "其他"
                            )
                        )
                    }
                }
            )
        }
        
        // 路线顶部栏
        if (uiState.showDirections) {
            Column(modifier = Modifier.fillMaxSize()) {
                RouteTopBar(
                    origin = routeOrigin?.first ?: "选择出发地 >",
                    destination = routeDestination?.first ?: "目的地",
                    onSwapLocations = {
                        // 交换起点和终点
                        val temp = routeOrigin
                        routeOrigin = routeDestination
                        routeDestination = temp
                        
                        // 重新规划路线
                        val origin = routeOrigin?.second ?: currentLocation
                        val dest = routeDestination?.second
                        if (dest != null) {
                            viewModel.getDirections(origin, dest, uiState.travelMode)
                        }
                    },
                    onMoreOptions = {
                        // TODO: 显示更多选项
                    },
                    onClose = {
                        viewModel.clearRoute()
                        routeOrigin = null
                        routeDestination = null
                    },
                    onOriginClick = { showOriginPicker = true },
                    onDestinationClick = { showDestinationPicker = true }
                )
                
                Spacer(modifier = Modifier.weight(1f))
                
                // 路线底部面板（仅在有路线时显示）
                if (uiState.currentRoute != null) {
                    RouteBottomSheet(
                        route = uiState.currentRoute,
                        travelMode = uiState.travelMode,
                        onTravelModeChange = viewModel::setTravelMode,
                    onStartNavigation = {
                        // TODO: 开始导航
                    },
                    onSaveRoute = {
                        // TODO: 保存路线
                    },
                    onShare = {
                        // TODO: 分享路线
                    }
                    )
                }
            }
        }
        
        // 快捷搜索按钮（路线显示、搜索结果显示或选中POI时隐藏）
        if (!uiState.showDirections && !uiState.showSearchResults && uiState.selectedPlace == null) {
            QuickSearchButtons(
                onCategoryClick = { category ->
                    viewModel.getNearbyPlaces(cameraPositionState.position.target, category)
                }
            )
        }
        
        // 加载指示器
        if (uiState.isLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = androidx.compose.ui.Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }
        
        // 错误提示
        uiState.errorMessage?.let { error ->
            Snackbar(
                modifier = Modifier
                    .padding(16.dp)
                    .align(androidx.compose.ui.Alignment.BottomCenter),
                action = {
                    TextButton(onClick = viewModel::dismissError) {
                        Text("关闭")
                    }
                }
            ) {
                Text(error)
            }
        }
        
        // 收藏面板
        if (selectedNavItem == NavigationItem.FAVORITES) {
            FavoritesPanel(
                favorites = prefsManager.getFavorites(),
                onFavoriteClick = { favorite ->
                    cameraPositionState.position = CameraPosition.fromLatLngZoom(favorite.location, 16f)
                    selectedNavItem = NavigationItem.EXPLORE
                },
                onRemoveFavorite = { placeId ->
                    prefsManager.removeFavorite(placeId)
                },
                onClose = { selectedNavItem = NavigationItem.EXPLORE }
            )
        }
        
        // 搜索历史面板
        if (selectedNavItem == NavigationItem.HISTORY) {
            SearchHistoryPanel(
                history = prefsManager.getSearchHistory(),
                onHistoryClick = { query ->
                    viewModel.onSearchQueryChange(query)
                    viewModel.searchPlaces(cameraPositionState.position.target)
                    selectedNavItem = NavigationItem.EXPLORE
                },
                onClearHistory = {
                    prefsManager.clearSearchHistory()
                },
                onClose = { selectedNavItem = NavigationItem.EXPLORE }
            )
        }
        
        // 设置面板
        if (selectedNavItem == NavigationItem.SETTINGS) {
            SettingsPanel(
                onClose = { selectedNavItem = NavigationItem.EXPLORE }
            )
        }
        
        // 图钉详情底部弹窗
        if (uiState.showPinDetails && uiState.droppedPin != null) {
            PinDetailsSheet(
                pin = uiState.droppedPin,
                onDismiss = viewModel::clearPin,
                onDirections = {
                    // 设置终点并进入路线选择模式
                    routeDestination = Pair(
                        uiState.droppedPin.address.ifEmpty { "放置的图钉" },
                        uiState.droppedPin.location
                    )
                    routeOrigin = null // 清空起点，让用户选择
                    viewModel.clearPin() // 关闭图钉详情
                    viewModel.showDirections() // 显示路线规划界面
                    showOriginPicker = true // 自动打开起点选择器
                },
                onStartNavigation = {
                    // 使用当前位置作为起点直接导航
                    if (hasLocationPermission) {
                        routeOrigin = Pair("您的位置", currentLocation)
                        routeDestination = Pair(
                            uiState.droppedPin.address.ifEmpty { "放置的图钉" },
                            uiState.droppedPin.location
                        )
                        viewModel.getDirections(currentLocation, uiState.droppedPin.location, uiState.travelMode)
                        viewModel.clearPin()
                    }
                },
                onSave = {
                    viewModel.savePin()
                    prefsManager.addFavorite(
                        com.byd.auroramap.data.model.FavoritePlace(
                            id = uiState.droppedPin.id,
                            name = uiState.droppedPin.label.ifEmpty { "放置的图钉" },
                            address = uiState.droppedPin.address,
                            location = uiState.droppedPin.location,
                            category = "图钉"
                        )
                    )
                },
                onAddLabel = { label ->
                    viewModel.updatePinLabel(label.name)
                },
                onShare = {
                    // TODO: 分享功能
                }
            )
        }
        
        // 起点选择器
        if (showOriginPicker) {
            LocationPickerSheet(
                title = "选择出发地",
                onDismiss = { showOriginPicker = false },
                onCurrentLocationClick = {
                    if (hasLocationPermission) {
                        routeOrigin = Pair("您的位置", currentLocation)
                        // 重新规划路线
                        routeDestination?.second?.let { dest ->
                            viewModel.getDirections(currentLocation, dest, uiState.travelMode)
                        }
                    }
                    showOriginPicker = false
                },
                onPickOnMapClick = {
                    showOriginPicker = false
                    showOriginMapPicker = true
                },
                onLocationSelected = { name, location ->
                    routeOrigin = Pair(name, location)
                    // 重新规划路线
                    routeDestination?.second?.let { dest ->
                        viewModel.getDirections(location, dest, uiState.travelMode)
                    }
                    showOriginPicker = false
                },
                recentLocations = prefsManager.getSearchHistory().mapNotNull { history ->
                    history.location?.let { location ->
                        RecentLocation(
                            name = history.query,
                            address = history.query,
                            location = location
                        )
                    }
                }.take(10),
                currentLocation = currentLocation,
                apiKey = "prettyboykey"
            )
        }
        
        // 终点选择器
        if (showDestinationPicker) {
            LocationPickerSheet(
                title = "选择目的地",
                onDismiss = { showDestinationPicker = false },
                onCurrentLocationClick = {
                    if (hasLocationPermission) {
                        routeDestination = Pair("您的位置", currentLocation)
                        // 重新规划路线
                        val origin = routeOrigin?.second ?: currentLocation
                        viewModel.getDirections(origin, currentLocation, uiState.travelMode)
                    }
                    showDestinationPicker = false
                },
                onPickOnMapClick = {
                    showDestinationPicker = false
                    showDestinationMapPicker = true
                },
                onLocationSelected = { name, location ->
                    routeDestination = Pair(name, location)
                    // 重新规划路线
                    val origin = routeOrigin?.second ?: currentLocation
                    viewModel.getDirections(origin, location, uiState.travelMode)
                    showDestinationPicker = false
                },
                recentLocations = prefsManager.getSearchHistory().mapNotNull { history ->
                    history.location?.let { location ->
                        RecentLocation(
                            name = history.query,
                            address = history.query,
                            location = location
                        )
                    }
                }.take(10),
                currentLocation = currentLocation,
                apiKey = "prettyboykey"
            )
        }
        
        // 起点地图选择器
        if (showOriginMapPicker) {
            MapLocationPicker(
                title = "选择出发地",
                initialLocation = routeOrigin?.second ?: currentLocation,
                onConfirm = { location, address ->
                    routeOrigin = Pair(address, location)
                    // 重新规划路线
                    routeDestination?.second?.let { dest ->
                        viewModel.getDirections(location, dest, uiState.travelMode)
                    }
                    showOriginMapPicker = false
                },
                onCancel = {
                    showOriginMapPicker = false
                    showOriginPicker = true // 返回到列表选择器
                }
            )
        }
        
        // 终点地图选择器
        if (showDestinationMapPicker) {
            MapLocationPicker(
                title = "选择目的地",
                initialLocation = routeDestination?.second ?: uiState.selectedPlace?.location ?: currentLocation,
                onConfirm = { location, address ->
                    routeDestination = Pair(address, location)
                    // 重新规划路线
                    val origin = routeOrigin?.second ?: currentLocation
                    viewModel.getDirections(origin, location, uiState.travelMode)
                    showDestinationMapPicker = false
                },
                onCancel = {
                    showDestinationMapPicker = false
                    showDestinationPicker = true // 返回到列表选择器
                }
            )
        }
    }
    }
}
