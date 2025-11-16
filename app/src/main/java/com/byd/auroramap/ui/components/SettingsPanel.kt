package com.byd.auroramap.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp

@Composable
fun SettingsPanel(
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showAboutDialog by remember { mutableStateOf(false) }
    
    Card(
        modifier = modifier
            .fillMaxWidth()
            .fillMaxHeight(0.7f)
            .padding(16.dp),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // 标题栏
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Settings,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "设置",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                IconButton(onClick = onClose) {
                    Icon(Icons.Filled.Close, contentDescription = "关闭")
                }
            }
            
            Divider()
            
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(vertical = 8.dp)
            ) {
                item {
                    SettingsSection(title = "地图设置")
                }
                
                item {
                    SettingsItem(
                        icon = Icons.Filled.Map,
                        title = "默认地图类型",
                        subtitle = "普通地图",
                        onClick = { /* TODO */ }
                    )
                }
                
                item {
                    var trafficEnabled by remember { mutableStateOf(false) }
                    SettingsSwitchItem(
                        icon = Icons.Filled.Traffic,
                        title = "自动显示交通",
                        subtitle = "启动时自动显示交通状况",
                        checked = trafficEnabled,
                        onCheckedChange = { trafficEnabled = it }
                    )
                }
                
                item {
                    SettingsSection(title = "导航设置")
                }
                
                item {
                    var voiceEnabled by remember { mutableStateOf(true) }
                    SettingsSwitchItem(
                        icon = Icons.Filled.VolumeUp,
                        title = "语音导航",
                        subtitle = "导航时播放语音提示",
                        checked = voiceEnabled,
                        onCheckedChange = { voiceEnabled = it }
                    )
                }
                
                item {
                    SettingsItem(
                        icon = Icons.Filled.DirectionsCar,
                        title = "默认出行方式",
                        subtitle = "驾车",
                        onClick = { /* TODO */ }
                    )
                }
                
                item {
                    SettingsSection(title = "隐私设置")
                }
                
                item {
                    var locationEnabled by remember { mutableStateOf(true) }
                    SettingsSwitchItem(
                        icon = Icons.Filled.LocationOn,
                        title = "位置服务",
                        subtitle = "允许应用访问位置信息",
                        checked = locationEnabled,
                        onCheckedChange = { locationEnabled = it }
                    )
                }
                
                item {
                    SettingsItem(
                        icon = Icons.Filled.Delete,
                        title = "清除缓存",
                        subtitle = "清除地图缓存数据",
                        onClick = { /* TODO */ }
                    )
                }
                
                item {
                    SettingsSection(title = "关于")
                }
                
                item {
                    SettingsItem(
                        icon = Icons.Filled.Info,
                        title = "关于应用",
                        subtitle = "版本 1.0.0",
                        onClick = { showAboutDialog = true }
                    )
                }
                
                item {
                    SettingsItem(
                        icon = Icons.Filled.Help,
                        title = "帮助与反馈",
                        subtitle = "获取帮助或提交反馈",
                        onClick = { /* TODO */ }
                    )
                }
            }
        }
    }
    
    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Filled.Map,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(48.dp)
                )
            },
            title = { Text("Aurora Map") },
            text = {
                Column {
                    Text("版本：1.0.0")
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("一个功能完整的专业地图应用")
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("基于 Google Maps SDK 开发")
                }
            },
            confirmButton = {
                TextButton(onClick = { showAboutDialog = false }) {
                    Text("确定")
                }
            }
        )
    }
}

@Composable
fun SettingsSection(
    title: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        modifier = modifier.padding(horizontal = 16.dp, vertical = 12.dp)
    )
}

@Composable
fun SettingsItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        color = Color.Transparent
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.Gray,
                modifier = Modifier.size(24.dp)
            )
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
            }
            
            Icon(
                imageVector = Icons.Filled.ChevronRight,
                contentDescription = null,
                tint = Color.Gray,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
fun SettingsSwitchItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = Color.Transparent
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.Gray,
                modifier = Modifier.size(24.dp)
            )
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
            }
            
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange
            )
        }
    }
}
