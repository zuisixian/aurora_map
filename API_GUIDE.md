# Aurora Map - API 使用指南

## 📋 目录
1. [Google Maps APIs 概述](#google-maps-apis-概述)
2. [API Key 配置](#api-key-配置)
3. [Maps SDK for Android](#maps-sdk-for-android)
4. [Places API](#places-api)
5. [Directions API](#directions-api)
6. [最佳实践](#最佳实践)

---

## 🗺️ Google Maps APIs 概述

Aurora Map 使用以下 Google Maps Platform APIs：

### 1. Maps SDK for Android
- **用途**: 显示交互式地图
- **功能**: 地图渲染、标记、路线绘制
- **费用**: 免费（有配额限制）

### 2. Places API
- **用途**: 地点搜索和详情
- **功能**: 文本搜索、附近搜索、地点详情
- **费用**: 按请求计费

### 3. Directions API
- **用途**: 路径规划
- **功能**: 多种出行方式、分步导航
- **费用**: 按请求计费

### 4. Geocoding API
- **用途**: 地址解析（可选）
- **功能**: 地址转坐标、坐标转地址
- **费用**: 按请求计费

---

## 🔑 API Key 配置

### 获取 API Key

1. **访问 Google Cloud Console**
   - https://console.cloud.google.com/

2. **创建项目**
   - 点击项目下拉菜单
   - 选择"新建项目"
   - 输入项目名称

3. **启用 APIs**
   - APIs & Services → Library
   - 搜索并启用：
     - Maps SDK for Android
     - Places API
     - Directions API
     - Geocoding API

4. **创建 API Key**
   - APIs & Services → Credentials
   - Create Credentials → API Key
   - 复制生成的 API Key

### 配置 API Key

#### 方式 1: 在 build.gradle 中配置（当前使用）

```gradle
// app/build.gradle
android {
    defaultConfig {
        manifestPlaceholders = [
            MAPS_API_KEY: "YOUR_API_KEY_HERE"
        ]
    }
}
```

#### 方式 2: 使用 secrets.properties

1. 创建 `secrets.properties` 文件：
```properties
MAPS_API_KEY=YOUR_API_KEY_HERE
```

2. 在 `build.gradle` 中读取：
```gradle
plugins {
    id 'com.google.android.libraries.mapsplatform.secrets-gradle-plugin'
}
```

3. 在 `AndroidManifest.xml` 中使用：
```xml
<meta-data
    android:name="com.google.android.geo.API_KEY"
    android:value="${MAPS_API_KEY}" />
```

### API Key 限制（推荐）

为了安全，建议设置 API Key 限制：

1. **应用限制**
   - 选择 "Android apps"
   - 添加包名: `com.byd.auroramap`
   - 添加 SHA-1 指纹

2. **API 限制**
   - 选择 "Restrict key"
   - 只选择需要的 APIs

3. **获取 SHA-1 指纹**
```bash
# Debug 版本
keytool -list -v -keystore ~/.android/debug.keystore -alias androiddebugkey -storepass android -keypass android

# Release 版本
keytool -list -v -keystore your-release-key.keystore -alias your-key-alias
```

---

## 🗺️ Maps SDK for Android

### 基本使用

```kotlin
// 在 Compose 中使用
GoogleMap(
    modifier = Modifier.fillMaxSize(),
    cameraPositionState = cameraPositionState,
    properties = MapProperties(
        mapType = MapType.NORMAL,
        isMyLocationEnabled = true
    ),
    uiSettings = MapUiSettings(
        zoomControlsEnabled = false,
        myLocationButtonEnabled = true
    )
)
```

### 地图类型

```kotlin
enum class MapType {
    NORMAL,      // 标准地图
    SATELLITE,   // 卫星地图
    TERRAIN,     // 地形地图
    HYBRID       // 混合地图
}
```

### 添加标记

```kotlin
Marker(
    state = MarkerState(position = LatLng(39.9042, 116.4074)),
    title = "北京",
    snippet = "中国首都",
    icon = BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_RED)
)
```

### 绘制路线

```kotlin
Polyline(
    points = routePoints,
    color = Color.Blue,
    width = 12f,
    geodesic = true
)
```

### 相机控制

```kotlin
val cameraPositionState = rememberCameraPositionState {
    position = CameraPosition.fromLatLngZoom(
        LatLng(39.9042, 116.4074),
        15f
    )
}

// 移动相机
LaunchedEffect(targetLocation) {
    cameraPositionState.animate(
        CameraUpdateFactory.newLatLngZoom(targetLocation, 16f),
        durationMs = 1000
    )
}
```

---

## 📍 Places API

### Text Search（文本搜索）

**API 端点:**
```
https://maps.googleapis.com/maps/api/place/textsearch/json
```

**参数:**
- `query`: 搜索关键词
- `location`: 中心位置（可选）
- `radius`: 搜索半径（米）
- `key`: API Key

**示例请求:**
```kotlin
suspend fun searchPlaces(query: String, location: LatLng): Result<List<PlaceInfo>> {
    val encodedQuery = URLEncoder.encode(query, "UTF-8")
    val urlString = "https://maps.googleapis.com/maps/api/place/textsearch/json?" +
        "query=$encodedQuery&" +
        "location=${location.latitude},${location.longitude}&" +
        "radius=5000&" +
        "key=$apiKey"
    
    val response = makeHttpRequest(urlString)
    return parsePlacesResponse(response)
}
```

**响应示例:**
```json
{
  "results": [
    {
      "place_id": "ChIJ...",
      "name": "天安门",
      "formatted_address": "北京市东城区",
      "geometry": {
        "location": {
          "lat": 39.9042,
          "lng": 116.4074
        }
      },
      "rating": 4.5,
      "types": ["tourist_attraction"]
    }
  ],
  "status": "OK"
}
```

### Nearby Search（附近搜索）

**API 端点:**
```
https://maps.googleapis.com/maps/api/place/nearbysearch/json
```

**参数:**
- `location`: 中心位置
- `radius`: 搜索半径
- `type`: 地点类型
- `key`: API Key

**支持的类型:**
- `restaurant` - 餐厅
- `cafe` - 咖啡馆
- `gas_station` - 加油站
- `parking` - 停车场
- `hospital` - 医院
- `bank` - 银行
- `atm` - ATM
- `supermarket` - 超市
- 更多类型见: https://developers.google.com/maps/documentation/places/web-service/supported_types

**示例请求:**
```kotlin
suspend fun getNearbyPlaces(
    location: LatLng,
    type: String,
    radius: Int = 5000
): Result<List<PlaceInfo>> {
    val urlString = "https://maps.googleapis.com/maps/api/place/nearbysearch/json?" +
        "location=${location.latitude},${location.longitude}&" +
        "radius=$radius&" +
        "type=$type&" +
        "key=$apiKey"
    
    val response = makeHttpRequest(urlString)
    return parsePlacesResponse(response)
}
```

### Place Details（地点详情）

**API 端点:**
```
https://maps.googleapis.com/maps/api/place/details/json
```

**参数:**
- `place_id`: 地点 ID
- `fields`: 需要的字段
- `key`: API Key

**可用字段:**
- `name` - 名称
- `formatted_address` - 地址
- `geometry` - 位置
- `rating` - 评分
- `formatted_phone_number` - 电话
- `website` - 网站
- `opening_hours` - 营业时间
- `photos` - 照片

**示例请求:**
```kotlin
suspend fun getPlaceDetails(placeId: String): Result<PlaceInfo> {
    val urlString = "https://maps.googleapis.com/maps/api/place/details/json?" +
        "place_id=$placeId&" +
        "fields=name,formatted_address,geometry,rating,types," +
        "formatted_phone_number,website,opening_hours&" +
        "key=$apiKey"
    
    val response = makeHttpRequest(urlString)
    return parsePlaceDetailsResponse(response)
}
```

---

## 🚗 Routes API v2 (新版)

### 获取路线

**API 端点:**
```
https://routes.googleapis.com/directions/v2:computeRoutes
```

**注意**: Google 已弃用旧的 Directions API，现在使用新的 Routes API v2。

**请求方式:** POST

**请求头:**
- `Content-Type`: application/json
- `X-Goog-Api-Key`: YOUR_API_KEY
- `X-Goog-FieldMask`: routes.duration,routes.distanceMeters,routes.legs,routes.polyline.encodedPolyline

**出行方式:**
- `DRIVE` - 驾车（默认）
- `WALK` - 步行
- `BICYCLE` - 骑行
- `TRANSIT` - 公交

**示例请求:**
```kotlin
suspend fun getDirections(
    origin: LatLng,
    destination: LatLng,
    travelMode: TravelMode = TravelMode.DRIVING
): Result<RouteInfo> {
    val mode = when (travelMode) {
        TravelMode.DRIVING -> "DRIVE"
        TravelMode.WALKING -> "WALK"
        TravelMode.BICYCLING -> "BICYCLE"
        TravelMode.TRANSIT -> "TRANSIT"
    }
    
    val url = URL("https://routes.googleapis.com/directions/v2:computeRoutes")
    val connection = url.openConnection() as HttpURLConnection
    
    connection.requestMethod = "POST"
    connection.setRequestProperty("Content-Type", "application/json")
    connection.setRequestProperty("X-Goog-Api-Key", apiKey)
    connection.setRequestProperty("X-Goog-FieldMask", 
        "routes.duration,routes.distanceMeters,routes.legs,routes.polyline.encodedPolyline")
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
    }
    
    // 发送请求
    connection.outputStream.use { os ->
        os.write(requestBody.toString().toByteArray(Charsets.UTF_8))
    }
    
    // 读取响应
    val response = connection.inputStream.bufferedReader().use { it.readText() }
    return parseRoutesApiResponse(response)
}
```

**响应示例:**
```json
{
  "routes": [
    {
      "distanceMeters": 10500,
      "duration": "900s",
      "polyline": {
        "encodedPolyline": "encoded_polyline_string"
      },
      "legs": [
        {
          "distanceMeters": 10500,
          "duration": "900s",
          "steps": [
            {
              "distanceMeters": 500,
              "duration": "120s",
              "navigationInstruction": {
                "instructions": "向北行驶"
              },
              "startLocation": {
                "latLng": {
                  "latitude": 39.9,
                  "longitude": 116.4
                }
              },
              "endLocation": {
                "latLng": {
                  "latitude": 39.91,
                  "longitude": 116.4
                }
              }
            }
          ]
        }
      ]
    }
  ]
}
```

### 解码 Polyline

```kotlin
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

        poly.add(LatLng(lat.toDouble() / 1E5, lng.toDouble() / 1E5))
    }

    return poly
}
```

---

## 💡 最佳实践

### 1. API 调用优化

#### 缓存结果
```kotlin
private val searchCache = LruCache<String, List<PlaceInfo>>(20)

suspend fun searchPlaces(query: String, location: LatLng): Result<List<PlaceInfo>> {
    val cacheKey = "$query-${location.latitude}-${location.longitude}"
    
    // 检查缓存
    searchCache.get(cacheKey)?.let {
        return Result.success(it)
    }
    
    // 调用 API
    return repository.searchPlaces(query, location).also { result ->
        result.getOrNull()?.let { places ->
            searchCache.put(cacheKey, places)
        }
    }
}
```

#### 批量请求
```kotlin
// 避免频繁调用
// ❌ 不好
for (place in places) {
    getPlaceDetails(place.id)
}

// ✅ 好
val placeIds = places.map { it.id }
getPlaceDetailsBatch(placeIds)
```

#### 防抖动
```kotlin
private var searchJob: Job? = null

fun onSearchQueryChange(query: String) {
    searchJob?.cancel()
    searchJob = viewModelScope.launch {
        delay(500) // 延迟 500ms
        searchPlaces(query)
    }
}
```

### 2. 错误处理

```kotlin
suspend fun searchPlaces(query: String, location: LatLng): Result<List<PlaceInfo>> {
    return try {
        val response = makeHttpRequest(urlString)
        val places = parsePlacesResponse(response)
        Result.success(places)
    } catch (e: IOException) {
        Log.e(TAG, "Network error", e)
        Result.failure(Exception("网络连接失败"))
    } catch (e: JSONException) {
        Log.e(TAG, "Parse error", e)
        Result.failure(Exception("数据解析失败"))
    } catch (e: Exception) {
        Log.e(TAG, "Unknown error", e)
        Result.failure(Exception("未知错误"))
    }
}
```

### 3. 超时控制

```kotlin
private fun makeHttpRequest(urlString: String): String {
    val url = URL(urlString)
    val connection = url.openConnection() as HttpURLConnection
    
    connection.requestMethod = "GET"
    connection.connectTimeout = 10000  // 10秒
    connection.readTimeout = 10000     // 10秒
    
    try {
        val responseCode = connection.responseCode
        if (responseCode == HttpURLConnection.HTTP_OK) {
            return connection.inputStream.bufferedReader().use { it.readText() }
        } else {
            throw IOException("HTTP error code: $responseCode")
        }
    } finally {
        connection.disconnect()
    }
}
```

### 4. 配额管理

#### 监控使用量
- 定期检查 Google Cloud Console
- 设置预算警报
- 监控 API 调用日志

#### 优化策略
```kotlin
// 1. 限制搜索半径
val radius = min(requestedRadius, 5000) // 最大 5km

// 2. 限制结果数量
val results = allResults.take(20) // 最多 20 个

// 3. 使用本地数据
if (hasLocalData) {
    return localData
} else {
    return fetchFromAPI()
}
```

### 5. 安全性

#### 不要硬编码 API Key
```kotlin
// ❌ 不好
val apiKey = "AIzaSy..."

// ✅ 好
val apiKey = BuildConfig.MAPS_API_KEY
```

#### 使用 ProGuard 混淆
```proguard
# proguard-rules.pro
-keep class com.byd.auroramap.data.model.** { *; }
-keepclassmembers class * {
    @com.google.gson.annotations.SerializedName <fields>;
}
```

#### 限制 API Key
- 设置应用限制
- 设置 API 限制
- 定期轮换 API Key

---

## 📊 费用估算

### 免费配额（每月）

- **Maps SDK**: 无限制（免费）
- **Places API**: 
  - Text Search: $17/1000 请求
  - Nearby Search: $17/1000 请求
  - Place Details: $17/1000 请求
- **Directions API**: $5/1000 请求

### 每月 $200 免费额度

Google 提供每月 $200 的免费额度，相当于：
- 约 11,700 次 Places API 调用
- 约 40,000 次 Directions API 调用

### 成本优化建议

1. **启用缓存** - 减少重复请求
2. **限制搜索范围** - 减少结果数量
3. **使用本地数据** - 优先使用已有数据
4. **批量处理** - 合并多个请求
5. **监控使用** - 及时发现异常

---

## 🔗 相关资源

### 官方文档
- [Maps SDK for Android](https://developers.google.com/maps/documentation/android-sdk)
- [Places API](https://developers.google.com/maps/documentation/places/web-service)
- [Directions API](https://developers.google.com/maps/documentation/directions)
- [Pricing](https://mapsplatform.google.com/pricing/)

### 工具
- [Google Cloud Console](https://console.cloud.google.com/)
- [API Dashboard](https://console.cloud.google.com/apis/dashboard)
- [Polyline Encoder](https://developers.google.com/maps/documentation/utilities/polylineutility)

---

**最后更新**: 2024-11-16
