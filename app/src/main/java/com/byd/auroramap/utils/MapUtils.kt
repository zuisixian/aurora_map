package com.byd.auroramap.utils

import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import kotlin.math.*

object MapUtils {
    
    /**
     * 计算两点之间的距离（米）
     */
    fun calculateDistance(from: LatLng, to: LatLng): Double {
        val earthRadius = 6371000.0 // 地球半径（米）
        
        val lat1 = Math.toRadians(from.latitude)
        val lat2 = Math.toRadians(to.latitude)
        val deltaLat = Math.toRadians(to.latitude - from.latitude)
        val deltaLng = Math.toRadians(to.longitude - from.longitude)
        
        val a = sin(deltaLat / 2).pow(2) +
                cos(lat1) * cos(lat2) *
                sin(deltaLng / 2).pow(2)
        
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        
        return earthRadius * c
    }
    
    /**
     * 计算两点之间的方位角（度）
     */
    fun calculateBearing(from: LatLng, to: LatLng): Double {
        val lat1 = Math.toRadians(from.latitude)
        val lat2 = Math.toRadians(to.latitude)
        val deltaLng = Math.toRadians(to.longitude - from.longitude)
        
        val y = sin(deltaLng) * cos(lat2)
        val x = cos(lat1) * sin(lat2) - sin(lat1) * cos(lat2) * cos(deltaLng)
        
        val bearing = Math.toDegrees(atan2(y, x))
        return (bearing + 360) % 360
    }
    
    /**
     * 计算包含所有点的边界
     */
    fun calculateBounds(points: List<LatLng>): LatLngBounds? {
        if (points.isEmpty()) return null
        
        val builder = LatLngBounds.Builder()
        points.forEach { builder.include(it) }
        return builder.build()
    }
    
    /**
     * 计算中心点
     */
    fun calculateCenter(points: List<LatLng>): LatLng? {
        if (points.isEmpty()) return null
        
        var x = 0.0
        var y = 0.0
        var z = 0.0
        
        points.forEach { point ->
            val lat = Math.toRadians(point.latitude)
            val lng = Math.toRadians(point.longitude)
            
            x += cos(lat) * cos(lng)
            y += cos(lat) * sin(lng)
            z += sin(lat)
        }
        
        val total = points.size
        x /= total
        y /= total
        z /= total
        
        val centralLng = atan2(y, x)
        val centralSquareRoot = sqrt(x * x + y * y)
        val centralLat = atan2(z, centralSquareRoot)
        
        return LatLng(Math.toDegrees(centralLat), Math.toDegrees(centralLng))
    }
    
    /**
     * 格式化距离显示
     */
    fun formatDistance(meters: Double): String {
        return when {
            meters < 1000 -> "${meters.toInt()} 米"
            meters < 10000 -> String.format("%.1f 公里", meters / 1000)
            else -> String.format("%.0f 公里", meters / 1000)
        }
    }
    
    /**
     * 格式化时间显示
     */
    fun formatDuration(seconds: Int): String {
        val hours = seconds / 3600
        val minutes = (seconds % 3600) / 60
        
        return when {
            hours > 0 -> "${hours}小时${minutes}分钟"
            minutes > 0 -> "${minutes}分钟"
            else -> "少于1分钟"
        }
    }
    
    /**
     * 获取地点类型的中文名称
     */
    fun getPlaceTypeName(type: String): String {
        return when (type) {
            "restaurant" -> "餐厅"
            "cafe" -> "咖啡馆"
            "bar" -> "酒吧"
            "gas_station" -> "加油站"
            "parking" -> "停车场"
            "hospital" -> "医院"
            "pharmacy" -> "药店"
            "bank" -> "银行"
            "atm" -> "ATM"
            "supermarket" -> "超市"
            "convenience_store" -> "便利店"
            "shopping_mall" -> "购物中心"
            "lodging" -> "酒店"
            "airport" -> "机场"
            "train_station" -> "火车站"
            "subway_station" -> "地铁站"
            "bus_station" -> "公交站"
            "school" -> "学校"
            "university" -> "大学"
            "library" -> "图书馆"
            "museum" -> "博物馆"
            "park" -> "公园"
            "gym" -> "健身房"
            "movie_theater" -> "电影院"
            "church" -> "教堂"
            "mosque" -> "清真寺"
            "temple" -> "寺庙"
            else -> type.replace("_", " ").capitalize()
        }
    }
    
    /**
     * 获取方向描述
     */
    fun getDirectionDescription(bearing: Double): String {
        return when {
            bearing < 22.5 || bearing >= 337.5 -> "北"
            bearing < 67.5 -> "东北"
            bearing < 112.5 -> "东"
            bearing < 157.5 -> "东南"
            bearing < 202.5 -> "南"
            bearing < 247.5 -> "西南"
            bearing < 292.5 -> "西"
            bearing < 337.5 -> "西北"
            else -> "北"
        }
    }
}
