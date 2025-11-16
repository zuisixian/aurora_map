package com.byd.auroramap.data.model

import com.google.android.gms.maps.model.LatLng

data class Pin(
    val id: String = java.util.UUID.randomUUID().toString(),
    val location: LatLng,
    val address: String = "",
    val label: String = "",
    val note: String = "",
    val createdTime: Long = System.currentTimeMillis(),
    val isSaved: Boolean = false
)

data class PinLabel(
    val id: String,
    val name: String,
    val icon: String
) {
    companion object {
        val DEFAULT_LABELS = listOf(
            PinLabel("home", "家", "🏠"),
            PinLabel("work", "工作", "💼"),
            PinLabel("favorite", "收藏", "⭐"),
            PinLabel("restaurant", "餐厅", "🍽️"),
            PinLabel("shopping", "购物", "🛍️"),
            PinLabel("parking", "停车", "🅿️"),
            PinLabel("hotel", "酒店", "🏨"),
            PinLabel("custom", "自定义", "📍")
        )
    }
}
