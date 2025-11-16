package com.byd.auroramap.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.byd.auroramap.data.model.MapType

@Composable
fun MapControls(
    mapType: MapType,
    showTraffic: Boolean,
    onMapTypeChange: (MapType) -> Unit,
    onTrafficToggle: () -> Unit,
    onMyLocationClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showMapTypeMenu by remember { mutableStateOf(false) }
    
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.Bottom
    ) {
        // 图层选择按钮
        FloatingActionButton(
            onClick = { showMapTypeMenu = true },
            containerColor = Color.White,
            contentColor = Color.Black,
            modifier = Modifier.size(56.dp)
        ) {
            Icon(Icons.Filled.Layers, contentDescription = "图层")
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // 交通状况按钮
        FloatingActionButton(
            onClick = onTrafficToggle,
            containerColor = if (showTraffic) MaterialTheme.colorScheme.primary else Color.White,
            contentColor = if (showTraffic) Color.White else Color.Black,
            modifier = Modifier.size(56.dp)
        ) {
            Icon(Icons.Filled.Traffic, contentDescription = "交通")
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // 我的位置按钮
        FloatingActionButton(
            onClick = onMyLocationClick,
            containerColor = Color.White,
            contentColor = Color.Black,
            modifier = Modifier.size(56.dp)
        ) {
            Icon(Icons.Filled.MyLocation, contentDescription = "我的位置")
        }
        
        // 地图类型菜单
        DropdownMenu(
            expanded = showMapTypeMenu,
            onDismissRequest = { showMapTypeMenu = false }
        ) {
            DropdownMenuItem(
                text = { Text("默认") },
                onClick = {
                    onMapTypeChange(MapType.NORMAL)
                    showMapTypeMenu = false
                },
                leadingIcon = {
                    if (mapType == MapType.NORMAL) {
                        Icon(Icons.Filled.Check, contentDescription = null)
                    }
                }
            )
            DropdownMenuItem(
                text = { Text("卫星") },
                onClick = {
                    onMapTypeChange(MapType.SATELLITE)
                    showMapTypeMenu = false
                },
                leadingIcon = {
                    if (mapType == MapType.SATELLITE) {
                        Icon(Icons.Filled.Check, contentDescription = null)
                    }
                }
            )
            DropdownMenuItem(
                text = { Text("地形") },
                onClick = {
                    onMapTypeChange(MapType.TERRAIN)
                    showMapTypeMenu = false
                },
                leadingIcon = {
                    if (mapType == MapType.TERRAIN) {
                        Icon(Icons.Filled.Check, contentDescription = null)
                    }
                }
            )
            DropdownMenuItem(
                text = { Text("混合") },
                onClick = {
                    onMapTypeChange(MapType.HYBRID)
                    showMapTypeMenu = false
                },
                leadingIcon = {
                    if (mapType == MapType.HYBRID) {
                        Icon(Icons.Filled.Check, contentDescription = null)
                    }
                }
            )
        }
    }
}
