package com.byd.auroramap.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.byd.auroramap.data.model.RouteInfo
import com.byd.auroramap.data.model.TravelMode

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RouteBottomSheet(
    route: RouteInfo,
    travelMode: TravelMode,
    onTravelModeChange: (TravelMode) -> Unit,
    onStartNavigation: () -> Unit,
    onSaveRoute: () -> Unit,
    onShare: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showDetails by remember { mutableStateOf(false) }
    
    // 使用 ModalBottomSheet 实现滑动展开
    if (showDetails) {
        ModalBottomSheet(
            onDismissRequest = { showDetails = false },
            containerColor = Color(0xFF1E1E1E),
            contentColor = Color.White,
            shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
            ) {
                // 路线选项
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    RouteOptionChip("立即出发", true)
                    RouteOptionChip("避开收费站", false)
                    RouteOptionChip("避开高速公路", false)
                }
                
                HorizontalDivider(color = Color(0xFF3C3C3C), thickness = 1.dp)
                
                Text(
                    text = "步骤",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.padding(16.dp)
                )
                
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 500.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    itemsIndexed(route.steps) { index, step ->
                        RouteStepItem(
                            step = step,
                            stepNumber = index + 1
                        )
                        if (index < route.steps.size - 1) {
                            Spacer(modifier = Modifier.height(12.dp))
                        }
                    }
                }
            }
        }
    }
    
    // 紧凑的底部面板
    Surface(
        onClick = { showDetails = true },
        modifier = modifier.fillMaxWidth(),
        color = Color(0xFF1E1E1E),
        shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
        shadowElevation = 16.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            // 拖动指示器
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .width(36.dp)
                        .height(3.dp)
                        .clip(RoundedCornerShape(1.5.dp))
                        .background(Color(0xFF5F6368))
                )
            }
            
            // 出行方式选择 - 横向紧凑布局
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                CompactTravelModeTab(
                    icon = Icons.Default.DirectionsCar,
                    duration = route.duration,
                    isSelected = travelMode == TravelMode.DRIVING,
                    onClick = { onTravelModeChange(TravelMode.DRIVING) },
                    modifier = Modifier.weight(1f)
                )
                CompactTravelModeTab(
                    icon = Icons.Default.DirectionsTransit,
                    duration = "—",
                    isSelected = travelMode == TravelMode.TRANSIT,
                    onClick = { onTravelModeChange(TravelMode.TRANSIT) },
                    modifier = Modifier.weight(1f)
                )
                CompactTravelModeTab(
                    icon = Icons.Default.DirectionsWalk,
                    duration = "—",
                    isSelected = travelMode == TravelMode.WALKING,
                    onClick = { onTravelModeChange(TravelMode.WALKING) },
                    modifier = Modifier.weight(1f)
                )
                CompactTravelModeTab(
                    icon = Icons.Default.Flight,
                    duration = "—",
                    isSelected = false,
                    onClick = { },
                    modifier = Modifier.weight(1f)
                )
            }
            
            Spacer(modifier = Modifier.height(6.dp))
            
            // 路线信息和操作按钮 - 一行显示
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 左侧：路线信息
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = route.duration,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = route.distance,
                            fontSize = 12.sp,
                            color = Color.Gray,
                            modifier = Modifier.padding(bottom = 1.dp)
                        )
                    }
                    Text(
                        text = getCurrentTimeWithDuration(route.duration),
                        fontSize = 11.sp,
                        color = Color.Gray
                    )
                }
                
                // 右侧：操作按钮
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Button(
                        onClick = onStartNavigation,
                        modifier = Modifier.height(36.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF34A853)
                        ),
                        shape = RoundedCornerShape(18.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Navigation,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("开始", fontSize = 13.sp)
                    }
                    
                    IconButton(
                        onClick = onSaveRoute,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.BookmarkBorder,
                            contentDescription = "保存",
                            tint = Color(0xFF4285F4),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    
                    IconButton(
                        onClick = onShare,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "分享",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

// 紧凑的出行方式标签 - 横向布局
@Composable
fun CompactTravelModeTab(
    icon: ImageVector,
    duration: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier.height(32.dp),
        shape = RoundedCornerShape(6.dp),
        color = if (isSelected) Color(0xFF4285F4).copy(alpha = 0.2f) else Color(0xFF2C2C2C),
        border = if (isSelected) androidx.compose.foundation.BorderStroke(1.5.dp, Color(0xFF4285F4)) else null
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isSelected) Color(0xFF4285F4) else Color.White,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = duration,
                fontSize = 10.sp,
                color = if (isSelected) Color(0xFF4285F4) else Color.White,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
            )
        }
    }
}

@Composable
fun RouteOptionChip(
    text: String,
    isSelected: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = if (isSelected) Color(0xFF4285F4) else Color(0xFF2C2C2C)
    ) {
        Text(
            text = text,
            fontSize = 12.sp,
            color = Color.White,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        )
    }
}

@Composable
fun RouteStepItem(
    step: com.byd.auroramap.data.model.RouteStep,
    stepNumber: Int,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 步骤图标
        Icon(
            imageVector = getStepIcon(step.instruction),
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(24.dp)
        )
        
        // 步骤详情
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = step.instruction,
                fontSize = 14.sp,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = step.distance,
                fontSize = 12.sp,
                color = Color.Gray
            )
        }
    }
}

fun getStepIcon(instruction: String): ImageVector {
    return when {
        instruction.contains("直行") || instruction.contains("前进") -> Icons.Default.ArrowUpward
        instruction.contains("右转") -> Icons.Default.TurnRight
        instruction.contains("左转") -> Icons.Default.TurnLeft
        instruction.contains("掉头") -> Icons.Default.UTurnLeft
        else -> Icons.Default.ArrowUpward
    }
}

fun getCurrentTimeWithDuration(duration: String): String {
    // 简单实现，实际应该解析 duration 并计算到达时间
    val currentHour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
    val currentMinute = java.util.Calendar.getInstance().get(java.util.Calendar.MINUTE)
    
    // 提取分钟数
    val minutes = duration.replace("分钟", "").replace("小时", "").trim().toIntOrNull() ?: 0
    val totalMinutes = currentHour * 60 + currentMinute + minutes
    val arrivalHour = (totalMinutes / 60) % 24
    val arrivalMinute = totalMinutes % 60
    
    return String.format("下午 %d:%02d", arrivalHour, arrivalMinute)
}
