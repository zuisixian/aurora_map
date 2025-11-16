package com.byd.auroramap.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Represents the items in the bottom navigation bar.
 *
 * @property icon The icon for the navigation item.
 * @property label The label for the navigation item.
 */
enum class NavigationItem(
    val icon: ImageVector,
    val label: String
) {
    /**
     * The Explore screen.
     */
    EXPLORE(Icons.Filled.Explore, "探索"),
    /**
     * The Favorites screen.
     */
    FAVORITES(Icons.Filled.Favorite, "收藏"),
    /**
     * The History screen.
     */
    HISTORY(Icons.Filled.History, "历史"),
    /**
     * The Settings screen.
     */
    SETTINGS(Icons.Filled.Settings, "设置")
}

/**
 * A composable that displays a bottom navigation bar.
 *
 * @param selectedItem The currently selected [NavigationItem].
 * @param onItemSelected A callback that is invoked when a [NavigationItem] is selected.
 * @param modifier The modifier to be applied to the navigation bar.
 */
@Composable
fun BottomNavigationBar(
    selectedItem: NavigationItem,
    onItemSelected: (NavigationItem) -> Unit,
    modifier: Modifier = Modifier
) {
    NavigationBar(
        modifier = modifier.height(56.dp),
        containerColor = Color(0xFF1E1E1E),
        contentColor = Color.White,
        tonalElevation = 8.dp
    ) {
        NavigationItem.entries.forEach { item ->
            NavigationBarItem(
                icon = {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.label,
                        modifier = Modifier.size(20.dp)
                    )
                },
                label = { 
                    Text(
                        text = item.label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp
                        )
                    )
                },
                selected = selectedItem == item,
                onClick = { onItemSelected(item) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Color(0xFF4285F4),
                    selectedTextColor = Color(0xFF4285F4),
                    indicatorColor = Color(0xFF4285F4).copy(alpha = 0.15f),
                    unselectedIconColor = Color(0xFF9AA0A6),
                    unselectedTextColor = Color(0xFF9AA0A6)
                )
            )
        }
    }
}
