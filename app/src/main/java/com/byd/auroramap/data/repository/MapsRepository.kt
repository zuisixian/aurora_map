package com.byd.auroramap.data.repository

import android.util.Log
import com.byd.auroramap.data.model.PlaceInfo
import com.byd.auroramap.data.model.RouteInfo
import com.byd.auroramap.data.model.RouteStep
import com.byd.auroramap.data.model.TravelMode
import com.google.android.gms.maps.model.LatLng
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedReader
import java.io.IOException
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

/**
 * 地图数据仓库
 * 使用 Google Maps HTTP APIs 进行数据请求
 */
class MapsRepository(private val apiKey: String) {
    
    suspend fun searchPlaces(query: String, location: LatLng): Result<List<PlaceInfo>> = withContext(Dispatchers.IO) {
        try {
            val encodedQuery = URLEncoder.encode(query, "UTF-8")
            val urlString = "https://maps.googleapis.com/maps/api/place/textsearch/json?" +
                    "query=$encodedQuery&" +
                    "location=${location.latitude},${location.longitude}&" +
                    "radius=5000&" +
                    "key=$apiKey"
            
            Log.d("MapsRepository", "Search URL: $urlString")
            
            val response = makeHttpRequest(urlString)
            Log.d("MapsRepository", "Search Response: ${response.take(200)}...")
            
            val places = parsePlacesResponse(response)
            Result.success(places)
        } catch (e: Exception) {
            Log.e("MapsRepository", "Error searching places", e)
            Result.failure(e)
        }
    }
    
    suspend fun getNearbyPlaces(location: LatLng, type: String, radius: Int = 5000): Result<List<PlaceInfo>> = withContext(Dispatchers.IO) {
        try {
            val urlString = "https://maps.googleapis.com/maps/api/place/nearbysearch/json?" +
                    "location=${location.latitude},${location.longitude}&" +
                    "radius=$radius&" +
                    "type=$type&" +
                    "key=$apiKey"
            
            val response = makeHttpRequest(urlString)
            val places = parsePlacesResponse(response)
            Result.success(places)
        } catch (e: Exception) {
            Log.e("MapsRepository", "Error getting nearby places", e)
            Result.failure(e)
        }
    }
    
    suspend fun getDirections(
        origin: LatLng,
        destination: LatLng,
        travelMode: TravelMode = TravelMode.DRIVING
    ): Result<RouteInfo> = withContext(Dispatchers.IO) {
        try {
            val mode = when (travelMode) {
                TravelMode.DRIVING -> "DRIVE"
                TravelMode.WALKING -> "WALK"
                TravelMode.BICYCLING -> "BICYCLE"
                TravelMode.TRANSIT -> "TRANSIT"
            }
            
            // 使用新的 Routes API v2
            val url = URL("https://routes.googleapis.com/directions/v2:computeRoutes")
            val connection = url.openConnection() as HttpURLConnection
            
            connection.requestMethod = "POST"
            connection.setRequestProperty("Content-Type", "application/json")
            connection.setRequestProperty("X-Goog-Api-Key", apiKey)
            connection.setRequestProperty("X-Goog-FieldMask", 
                "routes.duration,routes.distanceMeters,routes.legs,routes.polyline.encodedPolyline")
            connection.connectTimeout = 15000
            connection.readTimeout = 15000
            connection.doOutput = true
            
            // 构建请求体
            val requestBody = JSONObject().apply {
                put("origin", JSONObject().apply {
                    put("location", JSONObject().apply {
                        put("latLng", JSONObject().apply {
                            put("latitude", origin.latitude)
                            put("longitude", origin.longitude)
                        })
                    })
                })
                put("destination", JSONObject().apply {
                    put("location", JSONObject().apply {
                        put("latLng", JSONObject().apply {
                            put("latitude", destination.latitude)
                            put("longitude", destination.longitude)
                        })
                    })
                })
                put("travelMode", mode)
                put("routingPreference", "TRAFFIC_AWARE")
                put("computeAlternativeRoutes", false)
                put("languageCode", "zh-CN")
            }
            
            Log.d("MapsRepository", "Routes API Request: $requestBody")
            
            // 发送请求
            connection.outputStream.use { os ->
                os.write(requestBody.toString().toByteArray(Charsets.UTF_8))
            }
            
            // 读取响应
            val responseCode = connection.responseCode
            val response = if (responseCode == HttpURLConnection.HTTP_OK) {
                connection.inputStream.bufferedReader().use { it.readText() }
            } else {
                val errorStream = connection.errorStream?.bufferedReader()?.use { it.readText() }
                Log.e("MapsRepository", "Routes API Error: $responseCode - $errorStream")
                throw IOException("HTTP error code: $responseCode, message: $errorStream")
            }
            
            Log.d("MapsRepository", "Routes API Response: $response")
            
            val route = parseRoutesApiResponse(response)
            Result.success(route)
        } catch (e: Exception) {
            Log.e("MapsRepository", "Error getting directions", e)
            Result.failure(e)
        }
    }
    
    suspend fun getPlaceDetails(placeId: String): Result<PlaceInfo> = withContext(Dispatchers.IO) {
        try {
            val urlString = "https://maps.googleapis.com/maps/api/place/details/json?" +
                    "place_id=$placeId&" +
                    "fields=name,formatted_address,geometry,rating,types,formatted_phone_number,website,opening_hours&" +
                    "key=$apiKey"
            
            val response = makeHttpRequest(urlString)
            val place = parsePlaceDetailsResponse(response)
            Result.success(place)
        } catch (e: Exception) {
            Log.e("MapsRepository", "Error getting place details", e)
            Result.failure(e)
        }
    }
    
    suspend fun reverseGeocode(location: LatLng): Result<String> = withContext(Dispatchers.IO) {
        try {
            val urlString = "https://maps.googleapis.com/maps/api/geocode/json?" +
                    "latlng=${location.latitude},${location.longitude}&" +
                    "language=zh-CN&" +
                    "key=$apiKey"
            
            Log.d("MapsRepository", "Geocode URL: $urlString")
            
            val response = makeHttpRequest(urlString)
            Log.d("MapsRepository", "Geocode Response: ${response.take(200)}...")
            
            val json = JSONObject(response)
            val status = json.optString("status", "UNKNOWN")
            
            if (status == "OK") {
                val results = json.optJSONArray("results")
                if (results != null && results.length() > 0) {
                    val firstResult = results.getJSONObject(0)
                    val address = firstResult.optString("formatted_address", "")
                    Result.success(address)
                } else {
                    Result.success("未知位置")
                }
            } else {
                Result.success("未知位置")
            }
        } catch (e: Exception) {
            Log.e("MapsRepository", "Error reverse geocoding", e)
            Result.success("未知位置")
        }
    }
    
    private fun makeHttpRequest(urlString: String): String {
        val url = URL(urlString)
        val connection = url.openConnection() as HttpURLConnection
        connection.requestMethod = "GET"
        connection.connectTimeout = 10000
        connection.readTimeout = 10000
        
        val responseCode = connection.responseCode
        if (responseCode == HttpURLConnection.HTTP_OK) {
            val reader = BufferedReader(InputStreamReader(connection.inputStream))
            val response = StringBuilder()
            var line: String?
            while (reader.readLine().also { line = it } != null) {
                response.append(line)
            }
            reader.close()
            return response.toString()
        } else {
            throw Exception("HTTP error code: $responseCode")
        }
    }
    
    private fun parsePlacesResponse(jsonString: String): List<PlaceInfo> {
        val places = mutableListOf<PlaceInfo>()
        val json = JSONObject(jsonString)
        
        // 检查 API 状态
        val status = json.optString("status", "UNKNOWN")
        Log.d("MapsRepository", "Places API Status: $status")
        
        when (status) {
            "OK", "ZERO_RESULTS" -> {
                // 继续处理
            }
            "OVER_QUERY_LIMIT" -> {
                throw Exception("API 配额已用完，请稍后再试")
            }
            "REQUEST_DENIED" -> {
                val errorMessage = json.optString("error_message", "API Key 无效或未启用 Places API")
                throw Exception("请求被拒绝: $errorMessage")
            }
            "INVALID_REQUEST" -> {
                throw Exception("请求参数无效")
            }
            else -> {
                Log.w("MapsRepository", "Unexpected status: $status")
            }
        }
        
        val results = json.optJSONArray("results") ?: return places
        
        for (i in 0 until results.length()) {
            val place = results.getJSONObject(i)
            val geometry = place.getJSONObject("geometry")
            val location = geometry.getJSONObject("location")
            
            places.add(
                PlaceInfo(
                    id = place.getString("place_id"),
                    name = place.optString("name", "Unknown"),
                    address = place.optString("formatted_address", place.optString("vicinity", "")),
                    location = LatLng(location.getDouble("lat"), location.getDouble("lng")),
                    rating = place.optDouble("rating", 0.0).toFloat().takeIf { it > 0 },
                    types = place.optJSONArray("types")?.let { types ->
                        List(types.length()) { types.getString(it) }
                    } ?: emptyList(),
                    openNow = place.optJSONObject("opening_hours")?.optBoolean("open_now")
                )
            )
        }
        
        return places
    }
    
    private fun parsePlaceDetailsResponse(jsonString: String): PlaceInfo {
        val json = JSONObject(jsonString)
        val result = json.getJSONObject("result")
        val geometry = result.getJSONObject("geometry")
        val location = geometry.getJSONObject("location")
        
        return PlaceInfo(
            id = result.optString("place_id", ""),
            name = result.optString("name", "Unknown"),
            address = result.optString("formatted_address", ""),
            location = LatLng(location.getDouble("lat"), location.getDouble("lng")),
            rating = result.optDouble("rating", 0.0).toFloat().takeIf { it > 0 },
            types = result.optJSONArray("types")?.let { types ->
                List(types.length()) { types.getString(it) }
            } ?: emptyList(),
            phoneNumber = result.optString("formatted_phone_number", null),
            website = result.optString("website", null),
            openNow = result.optJSONObject("opening_hours")?.optBoolean("open_now")
        )
    }
    
    private fun parseRoutesApiResponse(jsonString: String): RouteInfo {
        val json = JSONObject(jsonString)
        
        // 检查是否有错误
        if (json.has("error")) {
            val error = json.getJSONObject("error")
            val code = error.optInt("code", 0)
            val message = error.optString("message", "未知错误")
            val status = error.optString("status", "UNKNOWN")
            
            Log.e("MapsRepository", "Routes API Error: $code - $status - $message")
            
            when (status) {
                "PERMISSION_DENIED" -> {
                    throw Exception("API Key 无效或未启用 Routes API")
                }
                "INVALID_ARGUMENT" -> {
                    throw Exception("请求参数无效: $message")
                }
                "RESOURCE_EXHAUSTED" -> {
                    throw Exception("API 配额已用完，请稍后再试")
                }
                else -> {
                    throw Exception("请求失败: $message")
                }
            }
        }
        
        val routes = json.optJSONArray("routes")
        
        if (routes == null || routes.length() == 0) {
            throw Exception("未找到路线，请检查起点和终点")
        }
        
        val route = routes.getJSONObject(0)
        
        // 解析距离（米）
        val distanceMeters = route.optInt("distanceMeters", 0)
        val distance = if (distanceMeters >= 1000) {
            String.format("%.1f 公里", distanceMeters / 1000.0)
        } else {
            "$distanceMeters 米"
        }
        
        // 解析时间（秒）
        val durationStr = route.optString("duration", "0s")
        val durationSeconds = durationStr.removeSuffix("s").toIntOrNull() ?: 0
        val duration = formatDuration(durationSeconds)
        
        // 解析步骤
        val steps = mutableListOf<RouteStep>()
        val legs = route.optJSONArray("legs")
        
        if (legs != null && legs.length() > 0) {
            val leg = legs.getJSONObject(0)
            val stepsArray = leg.optJSONArray("steps")
            
            if (stepsArray != null) {
                for (i in 0 until stepsArray.length()) {
                    val step = stepsArray.getJSONObject(i)
                    
                    // 获取导航指令
                    val navInstruction = step.optJSONObject("navigationInstruction")
                    val instruction = navInstruction?.optString("instructions", "继续前进") ?: "继续前进"
                    
                    // 获取距离
                    val stepDistanceMeters = step.optInt("distanceMeters", 0)
                    val stepDistance = if (stepDistanceMeters >= 1000) {
                        String.format("%.1f 公里", stepDistanceMeters / 1000.0)
                    } else {
                        "$stepDistanceMeters 米"
                    }
                    
                    // 获取时间
                    val stepDurationStr = step.optString("duration", "0s")
                    val stepDurationSeconds = stepDurationStr.removeSuffix("s").toIntOrNull() ?: 0
                    val stepDuration = formatDuration(stepDurationSeconds)
                    
                    // 获取起点和终点坐标
                    val startLocation = step.optJSONObject("startLocation")?.optJSONObject("latLng")
                    val endLocation = step.optJSONObject("endLocation")?.optJSONObject("latLng")
                    
                    val startLatLng = if (startLocation != null) {
                        LatLng(
                            startLocation.optDouble("latitude", 0.0),
                            startLocation.optDouble("longitude", 0.0)
                        )
                    } else {
                        LatLng(0.0, 0.0)
                    }
                    
                    val endLatLng = if (endLocation != null) {
                        LatLng(
                            endLocation.optDouble("latitude", 0.0),
                            endLocation.optDouble("longitude", 0.0)
                        )
                    } else {
                        LatLng(0.0, 0.0)
                    }
                    
                    steps.add(
                        RouteStep(
                            instruction = instruction,
                            distance = stepDistance,
                            duration = stepDuration,
                            startLocation = startLatLng,
                            endLocation = endLatLng
                        )
                    )
                }
            }
        }
        
        // 解析 polyline
        val polyline = route.optJSONObject("polyline")
        val encodedPolyline = polyline?.optString("encodedPolyline", "") ?: ""
        val polylinePoints = if (encodedPolyline.isNotEmpty()) {
            decodePolyline(encodedPolyline)
        } else {
            emptyList()
        }
        
        return RouteInfo(
            distance = distance,
            duration = duration,
            polylinePoints = polylinePoints,
            steps = steps
        )
    }
    
    private fun formatDuration(seconds: Int): String {
        val hours = seconds / 3600
        val minutes = (seconds % 3600) / 60
        
        return when {
            hours > 0 -> "${hours}小时${minutes}分钟"
            minutes > 0 -> "${minutes}分钟"
            else -> "不到1分钟"
        }
    }
    
    private fun decodePolyline(encoded: String): List<LatLng> {
        val poly = mutableListOf<LatLng>()
        var index = 0
        val len = encoded.length
        var lat = 0
        var lng = 0

        while (index < len) {
            var b: Int
            var shift = 0
            var result = 0
            do {
                b = encoded[index++].code - 63
                result = result or (b and 0x1f shl shift)
                shift += 5
            } while (b >= 0x20)
            val dlat = if (result and 1 != 0) (result shr 1).inv() else result shr 1
            lat += dlat

            shift = 0
            result = 0
            do {
                b = encoded[index++].code - 63
                result = result or (b and 0x1f shl shift)
                shift += 5
            } while (b >= 0x20)
            val dlng = if (result and 1 != 0) (result shr 1).inv() else result shr 1
            lng += dlng

            val latLng = LatLng(lat.toDouble() / 1E5, lng.toDouble() / 1E5)
            poly.add(latLng)
        }

        return poly
    }
    
    /**
     * Places API (New) - 文本搜索
     * 使用新的 Places API 进行文本搜索
     */
    suspend fun searchTextNew(query: String, location: LatLng? = null): Result<List<PlaceInfo>> = withContext(Dispatchers.IO) {
        try {
            val url = URL("https://places.googleapis.com/v1/places:searchText")
            val connection = url.openConnection() as HttpURLConnection
            
            connection.requestMethod = "POST"
            connection.setRequestProperty("Content-Type", "application/json")
            connection.setRequestProperty("X-Goog-Api-Key", apiKey)
            connection.setRequestProperty("X-Goog-FieldMask", 
                "places.id,places.displayName,places.formattedAddress,places.location,places.rating,places.types")
            connection.doOutput = true
            
            // 构建请求体
            val requestBody = JSONObject().apply {
                put("textQuery", query)
                put("maxResultCount", 20) // 增加返回结果数量
                put("languageCode", "zh-CN") // 设置语言为中文
                if (location != null) {
                    put("locationBias", JSONObject().apply {
                        put("circle", JSONObject().apply {
                            put("center", JSONObject().apply {
                                put("latitude", location.latitude)
                                put("longitude", location.longitude)
                            })
                            put("radius", 50000.0) // 增加搜索半径到 50km
                        })
                    })
                }
            }
            
            Log.d("MapsRepository", "SearchText Request: $requestBody")
            
            connection.outputStream.use { os ->
                os.write(requestBody.toString().toByteArray())
            }
            
            val responseCode = connection.responseCode
            Log.d("MapsRepository", "SearchText Response Code: $responseCode")
            
            val response = if (responseCode == HttpURLConnection.HTTP_OK) {
                connection.inputStream.bufferedReader().use { it.readText() }
            } else {
                connection.errorStream?.bufferedReader()?.use { it.readText() } ?: ""
            }
            
            Log.d("MapsRepository", "SearchText Response: ${response.take(500)}...")
            
            if (responseCode != HttpURLConnection.HTTP_OK) {
                throw Exception("API Error: $responseCode - $response")
            }
            
            val places = parseSearchTextResponse(response)
            Result.success(places)
        } catch (e: Exception) {
            Log.e("MapsRepository", "Error in searchTextNew", e)
            Result.failure(e)
        }
    }
    
    /**
     * Places API (New) - 自动补全
     * 使用新的 Places API 进行地点自动补全
     */
    suspend fun autocompleteNew(input: String, location: LatLng? = null): Result<List<PlaceInfo>> = withContext(Dispatchers.IO) {
        try {
            val url = URL("https://places.googleapis.com/v1/places:autocomplete")
            val connection = url.openConnection() as HttpURLConnection
            
            connection.requestMethod = "POST"
            connection.setRequestProperty("Content-Type", "application/json")
            connection.setRequestProperty("X-Goog-Api-Key", apiKey)
            connection.doOutput = true
            
            // 构建请求体
            val requestBody = JSONObject().apply {
                put("input", input)
                put("languageCode", "zh-CN") // 设置语言为中文
                // 不限制类型，让 API 返回所有相关结果
                // 如果需要限制，最多只能指定 5 个类型
                if (location != null) {
                    put("locationBias", JSONObject().apply {
                        put("circle", JSONObject().apply {
                            put("center", JSONObject().apply {
                                put("latitude", location.latitude)
                                put("longitude", location.longitude)
                            })
                            put("radius", 50000.0) // 增加搜索半径到 50km
                        })
                    })
                }
            }
            
            Log.d("MapsRepository", "Autocomplete Request: $requestBody")
            
            connection.outputStream.use { os ->
                os.write(requestBody.toString().toByteArray())
            }
            
            val responseCode = connection.responseCode
            Log.d("MapsRepository", "Autocomplete Response Code: $responseCode")
            
            val response = if (responseCode == HttpURLConnection.HTTP_OK) {
                connection.inputStream.bufferedReader().use { it.readText() }
            } else {
                connection.errorStream?.bufferedReader()?.use { it.readText() } ?: ""
            }
            
            Log.d("MapsRepository", "Autocomplete Response: ${response.take(500)}...")
            
            if (responseCode != HttpURLConnection.HTTP_OK) {
                throw Exception("API Error: $responseCode - $response")
            }
            
            val places = parseAutocompleteResponse(response)
            Result.success(places)
        } catch (e: Exception) {
            Log.e("MapsRepository", "Error in autocompleteNew", e)
            Result.failure(e)
        }
    }
    
    private fun parseSearchTextResponse(jsonString: String): List<PlaceInfo> {
        val places = mutableListOf<PlaceInfo>()
        val json = JSONObject(jsonString)
        
        if (!json.has("places")) {
            return places
        }
        
        val placesArray = json.getJSONArray("places")
        
        for (i in 0 until placesArray.length()) {
            val place = placesArray.getJSONObject(i)
            
            val location = place.optJSONObject("location")
            if (location == null) continue
            
            val displayName = place.optJSONObject("displayName")
            val name = displayName?.optString("text") ?: "Unknown"
            
            places.add(
                PlaceInfo(
                    id = place.optString("id", ""),
                    name = name,
                    address = place.optString("formattedAddress", ""),
                    location = LatLng(
                        location.getDouble("latitude"),
                        location.getDouble("longitude")
                    ),
                    rating = place.optDouble("rating", 0.0).toFloat().takeIf { it > 0 },
                    types = place.optJSONArray("types")?.let { types ->
                        List(types.length()) { types.getString(it) }
                    } ?: emptyList()
                )
            )
        }
        
        return places
    }
    
    private fun parseAutocompleteResponse(jsonString: String): List<PlaceInfo> {
        val places = mutableListOf<PlaceInfo>()
        val json = JSONObject(jsonString)
        
        if (!json.has("suggestions")) {
            return places
        }
        
        val suggestions = json.getJSONArray("suggestions")
        
        for (i in 0 until suggestions.length()) {
            val suggestion = suggestions.getJSONObject(i)
            
            if (!suggestion.has("placePrediction")) continue
            
            val placePrediction = suggestion.getJSONObject("placePrediction")
            val text = placePrediction.optJSONObject("text")
            val name = text?.optString("text") ?: continue
            
            val structuredFormat = placePrediction.optJSONObject("structuredFormat")
            val mainText = structuredFormat?.optJSONObject("mainText")?.optString("text") ?: name
            val secondaryText = structuredFormat?.optJSONObject("secondaryText")?.optString("text") ?: ""
            
            // 注意：autocomplete 不返回坐标，需要后续调用 Place Details 获取
            // 这里我们暂时使用占位坐标
            places.add(
                PlaceInfo(
                    id = placePrediction.optString("placeId", ""),
                    name = mainText,
                    address = secondaryText,
                    location = LatLng(0.0, 0.0), // 需要后续获取详细信息
                    rating = null,
                    types = placePrediction.optJSONArray("types")?.let { types ->
                        List(types.length()) { types.getString(it) }
                    } ?: emptyList()
                )
            )
        }
        
        return places
    }
    
    /**
     * 获取地点详情（用于获取 autocomplete 结果的完整信息）
     */
    suspend fun getPlaceDetailsNew(placeId: String): Result<PlaceInfo> = withContext(Dispatchers.IO) {
        try {
            val url = URL("https://places.googleapis.com/v1/places/$placeId")
            val connection = url.openConnection() as HttpURLConnection
            
            connection.requestMethod = "GET"
            connection.setRequestProperty("X-Goog-Api-Key", apiKey)
            connection.setRequestProperty("X-Goog-FieldMask", 
                "id,displayName,formattedAddress,location,rating,types")
            
            val responseCode = connection.responseCode
            val response = if (responseCode == HttpURLConnection.HTTP_OK) {
                connection.inputStream.bufferedReader().use { it.readText() }
            } else {
                connection.errorStream?.bufferedReader()?.use { it.readText() } ?: ""
            }
            
            if (responseCode != HttpURLConnection.HTTP_OK) {
                throw Exception("API Error: $responseCode - $response")
            }
            
            val place = parsePlaceDetailsNew(response)
            Result.success(place)
        } catch (e: Exception) {
            Log.e("MapsRepository", "Error in getPlaceDetailsNew", e)
            Result.failure(e)
        }
    }
    
    private fun parsePlaceDetailsNew(jsonString: String): PlaceInfo {
        val json = JSONObject(jsonString)
        
        val location = json.getJSONObject("location")
        val displayName = json.optJSONObject("displayName")
        val name = displayName?.optString("text") ?: "Unknown"
        
        return PlaceInfo(
            id = json.optString("id", ""),
            name = name,
            address = json.optString("formattedAddress", ""),
            location = LatLng(
                location.getDouble("latitude"),
                location.getDouble("longitude")
            ),
            rating = json.optDouble("rating", 0.0).toFloat().takeIf { it > 0 },
            types = json.optJSONArray("types")?.let { types ->
                List(types.length()) { types.getString(it) }
            } ?: emptyList()
        )
    }
}
