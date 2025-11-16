package com.byd.auroramap.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.android.gms.maps.model.LatLng
import kotlinx.coroutines.launch

data class RecentLocation(
    val name: String,
    val address: String,
    val location: LatLng
)

data class SavedPlace(
    val icon: ImageVector,
    val label: String,
    val address: String?,
    val location: LatLng?
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LocationPickerSheet(
    title: String = "选择出发地",
    onDismiss: () -> Unit,
    onCurrentLocationClick: () -> Unit,
    onPickOnMapClick: () -> Unit,
    onLocationSelected: (String, LatLng) -> Unit,
    recentLocations: List<RecentLocation> = emptyList(),
    currentLocation: LatLng? = null,
    apiKey: String = "",
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var searchResults by remember { mutableStateOf<List<Pair<String, RecentLocation>>>(emptyList()) }
    var isSearching by remember { mutableStateOf(false) }
    var isFetchingDetails by remember { mutableStateOf(false) }
    
    val repository = remember { com.byd.auroramap.data.repository.MapsRepository(apiKey) }
    val scope = rememberCoroutineScope()
    
    // 实时搜索自动补全
    LaunchedEffect(searchQuery) {
        if (searchQuery.isNotEmpty() && searchQuery.length >= 2) {
            isSearching = true
            kotlinx.coroutines.delay(300) // 防抖
            
            scope.launch {
                repository.autocompleteNew(searchQuery, currentLocation).fold(
                    onSuccess = { places ->
                        searchResults = places.map { place ->
                            // 保存 placeId 和基本信息
                            Pair(
                                place.id, // placeId
                                RecentLocation(
                                    name = place.name,
                                    address = place.address,
                                    location = place.location
                                )
                            )
                        }
                        isSearching = false
                    },
                    onFailure = { error ->
                        android.util.Log.e("LocationPicker", "Autocomplete error", error)
                        // 降级到本地搜索
                        searchResults = recentLocations.filter { 
                            it.name.contains(searchQuery, ignoreCase = true) ||
                            it.address.contains(searchQuery, ignoreCase = true)
                        }.map { Pair("", it) } // 本地结果没有 placeId
                        isSearching = false
                    }
                )
            }
        } else {
            searchResults = emptyList()
            isSearching = false
        }
    }
    
    // 处理地点选择，获取完整详情
    fun handleLocationSelected(placeId: String, location: RecentLocation) {
        if (placeId.isNotEmpty() && location.location.latitude == 0.0 && location.location.longitude == 0.0) {
            // 需要获取完整的地点详情
            isFetchingDetails = true
            scope.launch {
                repository.getPlaceDetailsNew(placeId).fold(
                    onSuccess = { placeDetails ->
                        isFetchingDetails = false
                        onLocationSelected(placeDetails.name, placeDetails.location)
                    },
                    onFailure = { error ->
                        android.util.Log.e("LocationPicker", "Get place details error", error)
                        isFetchingDetails = false
                        // 降级：使用文本搜索
                        scope.launch {
                            repository.searchTextNew(location.name, currentLocation).fold(
                                onSuccess = { places ->
                                    if (places.isNotEmpty()) {
                                        onLocationSelected(places[0].name, places[0].location)
                                    }
                                },
                                onFailure = {
                                    android.util.Log.e("LocationPicker", "Search text fallback failed", it)
                                }
                            )
                        }
                    }
                )
            }
        } else {
            // 已有坐标，直接使用
            onLocationSelected(location.name, location.location)
        }
    }
    
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        modifier = modifier,
        containerColor = Color(0xFF1E1E1E),
        contentColor = Color.White,
        shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.9f)
        ) {
            // 顶部搜索栏
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "返回",
                        tint = Color.White
                    )
                }
                
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp),
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFF2C2C2C)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        androidx.compose.foundation.text.BasicTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            textStyle = androidx.compose.ui.text.TextStyle(
                                color = Color.White,
                                fontSize = 14.sp
                            ),
                            cursorBrush = androidx.compose.ui.graphics.SolidColor(Color(0xFF4285F4)),
                            decorationBox = { innerTextField ->
                                if (searchQuery.isEmpty()) {
                                    Text(
                                        text = title,
                                        color = Color.Gray,
                                        fontSize = 14.sp,
                                        maxLines = 1,
                                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                    )
                                }
                                innerTextField()
                            }
                        )
                        
                        if (searchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = { searchQuery = "" },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Clear,
                                    contentDescription = "清除",
                                    tint = Color.Gray,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
                
                IconButton(
                    onClick = { /* TODO: 语音搜索 */ },
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Mic,
                        contentDescription = "语音搜索",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
            
            HorizontalDivider(color = Color(0xFF3C3C3C), thickness = 1.dp)
            
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(vertical = 8.dp)
            ) {
                // 如果正在搜索或获取详情，显示加载指示器
                if (isSearching || isFetchingDetails) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                color = Color(0xFF4285F4),
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }
                }
                
                // 如果有搜索查询，显示搜索结果
                if (searchQuery.isNotEmpty() && !isSearching && !isFetchingDetails) {
                    if (searchResults.isNotEmpty()) {
                        items(searchResults) { (placeId, location) ->
                            LocationItem(
                                icon = Icons.Default.Search,
                                iconColor = Color.Gray,
                                title = location.name,
                                subtitle = location.address,
                                onClick = {
                                    handleLocationSelected(placeId, location)
                                }
                            )
                        }
                    } else {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(32.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "未找到结果",
                                    color = Color.Gray,
                                    fontSize = 14.sp
                                )
                            }
                        }
                    }
                } else if (searchQuery.isEmpty() && !isFetchingDetails) {
                    // 没有搜索时显示默认选项
                    // 您的位置
                    item {
                        LocationItem(
                            icon = Icons.Default.MyLocation,
                            iconColor = Color(0xFF4285F4),
                            title = "您的位置",
                            subtitle = null,
                            onClick = onCurrentLocationClick
                        )
                    }
                    
                    // 在地图上选择
                    item {
                        LocationItem(
                            icon = Icons.Default.Place,
                            iconColor = Color.Gray,
                            title = "在地图上选择",
                            subtitle = null,
                            onClick = onPickOnMapClick
                        )
                    }
                    
                    item {
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                    
                    // 快捷地点（家、工作地址等）
                    item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SavedPlaceChip(
                            icon = Icons.Default.Home,
                            label = "住址",
                            subtitle = "设置位置",
                            onClick = { /* TODO */ },
                            modifier = Modifier.weight(1f)
                        )
                        SavedPlaceChip(
                            icon = Icons.Default.Work,
                            label = "工作地址",
                            subtitle = "设置位置",
                            onClick = { /* TODO */ },
                            modifier = Modifier.weight(1f)
                        )
                        SavedPlaceChip(
                            icon = Icons.Default.MoreHoriz,
                            label = "更多",
                            subtitle = null,
                            onClick = { /* TODO */ },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                    
                    item {
                        Spacer(modifier = Modifier.height(8.dp))
                        HorizontalDivider(color = Color(0xFF3C3C3C), thickness = 1.dp)
                    }
                    
                    // 最近
                    if (recentLocations.isNotEmpty()) {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "最近",
                                fontSize = 14.sp,
                                color = Color.Gray,
                                fontWeight = FontWeight.Medium
                            )
                            IconButton(
                                onClick = { /* TODO: 显示帮助 */ },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Info,
                                    contentDescription = "帮助",
                                    tint = Color.Gray,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                    
                    items(recentLocations) { location ->
                        LocationItem(
                            icon = Icons.Default.History,
                            iconColor = Color.Gray,
                            title = location.name,
                            subtitle = location.address,
                            onClick = {
                                onLocationSelected(location.name, location.location)
                                onDismiss()
                            }
                        )
                    }
                    
                        item {
                            TextButton(
                                onClick = { /* TODO: 清除最近记录 */ },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = "更多近期搜索记录",
                                    color = Color(0xFF4285F4),
                                    fontSize = 14.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LocationItem(
    icon: ImageVector,
    iconColor: Color,
    title: String,
    subtitle: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        color = Color.Transparent,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF2C2C2C)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconColor,
                    modifier = Modifier.size(20.dp)
                )
            }
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 15.sp,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                subtitle?.let {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = it,
                        fontSize = 13.sp,
                        color = Color.Gray,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun SavedPlaceChip(
    icon: ImageVector,
    label: String,
    subtitle: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier.height(80.dp),
        shape = RoundedCornerShape(12.dp),
        color = Color(0xFF2C2C2C)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = Color.White,
                modifier = Modifier.size(20.dp)
            )
            
            Column {
                Text(
                    text = label,
                    fontSize = 12.sp,
                    color = Color.White,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                subtitle?.let {
                    Text(
                        text = it,
                        fontSize = 10.sp,
                        color = Color.Gray,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
