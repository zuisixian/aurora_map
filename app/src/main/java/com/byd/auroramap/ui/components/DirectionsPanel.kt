package com.byd.auroramap.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.byd.auroramap.data.model.RouteInfo
import com.byd.auroramap.data.model.RouteStep
import com.byd.auroramap.data.model.TravelMode

@Composable
fun DirectionsPanel(
    route: RouteInfo,
    travelMode: TravelMode,
    onTravelModeChange: (TravelMode) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .fillMaxHeight(0.6f)
            .padding(16.dp),
        shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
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
                Column {
                    Text(
                        text = "路线详情",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${route.distance} · ${route.duration}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.Gray
                    )
                }
                IconButton(onClick = onClose) {
                    Icon(Icons.Filled.Close, contentDescription = "关闭")
                }
            }
            
            // 出行方式选择
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TravelModeButton(
                    icon = Icons.Filled.DirectionsCar,
                    label = "驾车",
                    isSelected = travelMode == TravelMode.DRIVING,
                    onClick = { onTravelModeChange(TravelMode.DRIVING) },
                    modifier = Modifier.weight(1f)
                )
                TravelModeButton(
                    icon = Icons.Filled.DirectionsWalk,
                    label = "步行",
                    isSelected = travelMode == TravelMode.WALKING,
                    onClick = { onTravelModeChange(TravelMode.WALKING) },
                    modifier = Modifier.weight(1f)
                )
                TravelModeButton(
                    icon = Icons.Filled.DirectionsBike,
                    label = "骑行",
                    isSelected = travelMode == TravelMode.BICYCLING,
                    onClick = { onTravelModeChange(TravelMode.BICYCLING) },
                    modifier = Modifier.weight(1f)
                )
                TravelModeButton(
                    icon = Icons.Filled.DirectionsTransit,
                    label = "公交",
                    isSelected = travelMode == TravelMode.TRANSIT,
                    onClick = { onTravelModeChange(TravelMode.TRANSIT) },
                    modifier = Modifier.weight(1f)
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            Divider()
            
            // 路线步骤列表
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                itemsIndexed(route.steps) { index, step ->
                    RouteStepItem(
                        step = step,
                        stepNumber = index + 1
                    )
                }
            }
        }
    }
}

@Composable
fun TravelModeButton(
    icon: ImageVector,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier,
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.1f) else Color.Transparent,
            contentColor = if (isSelected) MaterialTheme.colorScheme.primary else Color.Gray
        ),
        border = ButtonDefaults.outlinedButtonBorder.copy(
            width = if (isSelected) 2.dp else 1.dp
        )
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall
            )
        }
    }
}


