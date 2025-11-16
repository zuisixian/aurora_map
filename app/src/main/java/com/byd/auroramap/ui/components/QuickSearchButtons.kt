package com.byd.auroramap.ui.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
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

@Composable
fun QuickSearchButtons(
    onCategoryClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 16.dp, top = 100.dp)
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        QuickSearchButton(
            icon = Icons.Filled.Restaurant,
            label = "餐厅",
            onClick = { onCategoryClick("restaurant") }
        )
        QuickSearchButton(
            icon = Icons.Filled.LocalCafe,
            label = "咖啡",
            onClick = { onCategoryClick("cafe") }
        )
        QuickSearchButton(
            icon = Icons.Filled.LocalGasStation,
            label = "加油站",
            onClick = { onCategoryClick("gas_station") }
        )
        QuickSearchButton(
            icon = Icons.Filled.LocalParking,
            label = "停车场",
            onClick = { onCategoryClick("parking") }
        )
        QuickSearchButton(
            icon = Icons.Filled.LocalHospital,
            label = "医院",
            onClick = { onCategoryClick("hospital") }
        )
        QuickSearchButton(
            icon = Icons.Filled.ShoppingCart,
            label = "超市",
            onClick = { onCategoryClick("supermarket") }
        )
        QuickSearchButton(
            icon = Icons.Filled.Hotel,
            label = "酒店",
            onClick = { onCategoryClick("lodging") }
        )
        QuickSearchButton(
            icon = Icons.Filled.LocalAtm,
            label = "ATM",
            onClick = { onCategoryClick("atm") }
        )
    }
}

@Composable
fun QuickSearchButton(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}
