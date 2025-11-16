package com.byd.auroramap.data.local

import android.content.Context
import android.content.SharedPreferences
import com.byd.auroramap.data.model.FavoritePlace
import com.byd.auroramap.data.model.MapType
import com.byd.auroramap.data.model.SearchHistory
import com.google.android.gms.maps.model.LatLng
import org.json.JSONArray
import org.json.JSONObject

class PreferencesManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("aurora_map_prefs", Context.MODE_PRIVATE)
    
    companion object {
        private const val KEY_MAP_TYPE = "map_type"
        private const val KEY_TRAFFIC_ENABLED = "traffic_enabled"
        private const val KEY_SEARCH_HISTORY = "search_history"
        private const val KEY_FAVORITES = "favorites"
        private const val KEY_LAST_LOCATION = "last_location"
        private const val MAX_HISTORY_SIZE = 20
    }
    
    // 地图类型
    fun saveMapType(mapType: MapType) {
        prefs.edit().putString(KEY_MAP_TYPE, mapType.name).apply()
    }
    
    fun getMapType(): MapType {
        val name = prefs.getString(KEY_MAP_TYPE, MapType.NORMAL.name) ?: MapType.NORMAL.name
        return try {
            MapType.valueOf(name)
        } catch (e: Exception) {
            MapType.NORMAL
        }
    }
    
    // 交通状况
    fun saveTrafficEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_TRAFFIC_ENABLED, enabled).apply()
    }
    
    fun isTrafficEnabled(): Boolean {
        return prefs.getBoolean(KEY_TRAFFIC_ENABLED, false)
    }
    
    // 搜索历史
    fun addSearchHistory(query: String, location: LatLng? = null) {
        val history = getSearchHistory().toMutableList()
        history.removeAll { it.query == query }
        history.add(0, SearchHistory(query, System.currentTimeMillis(), location))
        
        if (history.size > MAX_HISTORY_SIZE) {
            history.subList(MAX_HISTORY_SIZE, history.size).clear()
        }
        
        saveSearchHistory(history)
    }
    
    fun getSearchHistory(): List<SearchHistory> {
        val json = prefs.getString(KEY_SEARCH_HISTORY, null) ?: return emptyList()
        return try {
            val array = JSONArray(json)
            List(array.length()) { i ->
                val obj = array.getJSONObject(i)
                SearchHistory(
                    query = obj.getString("query"),
                    timestamp = obj.getLong("timestamp"),
                    location = if (obj.has("lat") && obj.has("lng")) {
                        LatLng(obj.getDouble("lat"), obj.getDouble("lng"))
                    } else null
                )
            }
        } catch (e: Exception) {
            emptyList()
        }
    }
    
    private fun saveSearchHistory(history: List<SearchHistory>) {
        val array = JSONArray()
        history.forEach { item ->
            val obj = JSONObject().apply {
                put("query", item.query)
                put("timestamp", item.timestamp)
                item.location?.let {
                    put("lat", it.latitude)
                    put("lng", it.longitude)
                }
            }
            array.put(obj)
        }
        prefs.edit().putString(KEY_SEARCH_HISTORY, array.toString()).apply()
    }
    
    fun clearSearchHistory() {
        prefs.edit().remove(KEY_SEARCH_HISTORY).apply()
    }
    
    // 收藏地点
    fun addFavorite(place: FavoritePlace) {
        val favorites = getFavorites().toMutableList()
        favorites.removeAll { it.id == place.id }
        favorites.add(0, place)
        saveFavorites(favorites)
    }
    
    fun removeFavorite(placeId: String) {
        val favorites = getFavorites().toMutableList()
        favorites.removeAll { it.id == placeId }
        saveFavorites(favorites)
    }
    
    fun isFavorite(placeId: String): Boolean {
        return getFavorites().any { it.id == placeId }
    }
    
    fun getFavorites(): List<FavoritePlace> {
        val json = prefs.getString(KEY_FAVORITES, null) ?: return emptyList()
        return try {
            val array = JSONArray(json)
            List(array.length()) { i ->
                val obj = array.getJSONObject(i)
                FavoritePlace(
                    id = obj.getString("id"),
                    name = obj.getString("name"),
                    address = obj.getString("address"),
                    location = LatLng(obj.getDouble("lat"), obj.getDouble("lng")),
                    category = obj.optString("category", "其他"),
                    addedTime = obj.optLong("addedTime", System.currentTimeMillis())
                )
            }
        } catch (e: Exception) {
            emptyList()
        }
    }
    
    private fun saveFavorites(favorites: List<FavoritePlace>) {
        val array = JSONArray()
        favorites.forEach { place ->
            val obj = JSONObject().apply {
                put("id", place.id)
                put("name", place.name)
                put("address", place.address)
                put("lat", place.location.latitude)
                put("lng", place.location.longitude)
                put("category", place.category)
                put("addedTime", place.addedTime)
            }
            array.put(obj)
        }
        prefs.edit().putString(KEY_FAVORITES, array.toString()).apply()
    }
    
    // 最后位置
    fun saveLastLocation(location: LatLng) {
        prefs.edit()
            .putString(KEY_LAST_LOCATION, "${location.latitude},${location.longitude}")
            .apply()
    }
    
    fun getLastLocation(): LatLng? {
        val str = prefs.getString(KEY_LAST_LOCATION, null) ?: return null
        return try {
            val parts = str.split(",")
            LatLng(parts[0].toDouble(), parts[1].toDouble())
        } catch (e: Exception) {
            null
        }
    }
}
