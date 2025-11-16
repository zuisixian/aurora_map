# Aurora Map - 调试指南

## 🔍 "No routes found" 错误排查

### 常见原因和解决方案

#### 1. API Key 问题

**检查 API Key 是否有效：**
```bash
# 查看 Logcat
adb logcat | grep "MapsRepository"

# 查找错误信息
# 如果看到 "REQUEST_DENIED"，说明 API Key 有问题
```

**解决方案：**
1. 确认 API Key 已启用 Directions API
2. 访问 Google Cloud Console
3. APIs & Services → Library
4. 搜索 "Directions API"
5. 点击 "Enable"

**验证 API Key：**
```bash
# 在浏览器中测试
https://maps.googleapis.com/maps/api/directions/json?origin=39.9042,116.4074&destination=39.9142,116.4174&key=YOUR_API_KEY
```

---

#### 2. 坐标问题

**检查起点和终点坐标：**
```kotlin
// 在 MapViewModel.kt 中添加日志
fun getDirections(origin: LatLng, destination: LatLng, mode: TravelMode) {
    Log.d("MapViewModel", "Origin: ${origin.latitude}, ${origin.longitude}")
    Log.d("MapViewModel", "Destination: ${destination.latitude}, ${destination.longitude}")
    Log.d("MapViewModel", "Travel Mode: $mode")
    
    // ... 调用 repository
}
```

**常见问题：**
- ❌ 坐标为 (0.0, 0.0) - 位置未初始化
- ❌ 起点和终点相同 - 无需规划路线
- ❌ 坐标超出范围 - 纬度 [-90, 90]，经度 [-180, 180]

**解决方案：**
```kotlin
// 验证坐标
fun isValidLatLng(latLng: LatLng): Boolean {
    return latLng.latitude in -90.0..90.0 && 
           latLng.longitude in -180.0..180.0
}

// 检查距离
fun isTooClose(origin: LatLng, destination: LatLng): Boolean {
    val distance = MapUtils.calculateDistance(origin, destination)
    return distance < 10 // 小于 10 米
}
```

---

#### 3. 出行方式问题

**某些地区可能不支持特定出行方式：**

| 出行方式 | 可能的问题 |
|---------|-----------|
| 驾车 (driving) | 通常都支持 |
| 步行 (walking) | 距离太远可能失败 |
| 骑行 (bicycling) | 某些国家/地区不支持 |
| 公交 (transit) | 需要公交数据，某些地区无数据 |

**解决方案：**
```kotlin
// 添加回退机制
suspend fun getDirectionsWithFallback(
    origin: LatLng,
    destination: LatLng,
    preferredMode: TravelMode
): Result<RouteInfo> {
    // 先尝试首选方式
    var result = getDirections(origin, destination, preferredMode)
    
    // 如果失败，尝试驾车模式
    if (result.isFailure && preferredMode != TravelMode.DRIVING) {
        Log.w("MapsRepository", "Fallback to driving mode")
        result = getDirections(origin, destination, TravelMode.DRIVING)
    }
    
    return result
}
```

---

#### 4. 网络问题

**检查网络连接：**
```bash
# 检查设备网络
adb shell ping -c 3 maps.googleapis.com

# 查看网络日志
adb logcat | grep -i "network\|http"
```

**解决方案：**
```kotlin
// 添加网络检查
fun isNetworkAvailable(context: Context): Boolean {
    val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) 
        as ConnectivityManager
    val network = connectivityManager.activeNetwork ?: return false
    val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return false
    return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
}
```

---

#### 5. API 响应问题

**查看完整的 API 响应：**
```kotlin
// 在 MapsRepository.kt 中已添加日志
Log.d("MapsRepository", "Directions Response: $response")
```

**常见错误状态（Routes API v2）：**

| 状态 | 含义 | 解决方案 |
|------|------|----------|
| PERMISSION_DENIED | API Key 无效 | 检查 API Key 和 Routes API 是否启用 |
| INVALID_ARGUMENT | 参数错误 | 检查请求体格式 |
| RESOURCE_EXHAUSTED | 配额用完 | 等待或升级配额 |
| NOT_FOUND | 位置无效 | 检查坐标 |
| UNAVAILABLE | 服务不可用 | 稍后重试 |

**注意**: Google 已弃用旧的 Directions API，现在使用 Routes API v2。

---

## 🛠️ 调试步骤

### 步骤 1: 启用详细日志

```bash
# 清除旧日志
adb logcat -c

# 查看应用日志
adb logcat | grep "com.byd.auroramap\|MapsRepository\|MapViewModel"

# 保存日志到文件
adb logcat > debug.log
```

### 步骤 2: 测试 Routes API v2

使用 curl 测试新的 Routes API：

```bash
curl -X POST \
  'https://routes.googleapis.com/directions/v2:computeRoutes' \
  -H 'Content-Type: application/json' \
  -H 'X-Goog-Api-Key: prettyboykey' \
  -H 'X-Goog-FieldMask: routes.duration,routes.distanceMeters,routes.polyline.encodedPolyline' \
  -d '{
    "origin": {
      "location": {
        "latLng": {
          "latitude": 39.9042,
          "longitude": 116.4074
        }
      }
    },
    "destination": {
      "location": {
        "latLng": {
          "latitude": 39.9142,
          "longitude": 116.4174
        }
      }
    },
    "travelMode": "DRIVE"
  }'
```

**预期响应：**
```json
{
  "routes": [
    {
      "distanceMeters": 1234,
      "duration": "180s",
      "polyline": {
        "encodedPolyline": "..."
      }
    }
  ]
}
```

### 步骤 3: 检查权限

```xml
<!-- AndroidManifest.xml -->
<uses-permission android:name="android.permission.INTERNET" />
<uses-permission android:name="android.permission.ACCESS_FINE_LOCATION" />
<uses-permission android:name="android.permission.ACCESS_COARSE_LOCATION" />
```

```bash
# 检查权限
adb shell dumpsys package com.byd.auroramap | grep permission
```

### 步骤 4: 验证 API Key 配置

```bash
# 检查 API Key 是否正确配置
adb shell dumpsys package com.byd.auroramap | grep -i "meta-data"

# 应该看到：
# meta-data: com.google.android.geo.API_KEY=AIzaSy...
```

### 步骤 5: 测试不同场景

```kotlin
// 测试用例
class DirectionsTest {
    @Test
    fun testShortDistance() {
        // 短距离（1公里内）
        val origin = LatLng(39.9042, 116.4074)
        val destination = LatLng(39.9142, 116.4174)
        // 应该成功
    }
    
    @Test
    fun testLongDistance() {
        // 长距离（100公里以上）
        val origin = LatLng(39.9042, 116.4074) // 北京
        val destination = LatLng(31.2304, 121.4737) // 上海
        // 应该成功
    }
    
    @Test
    fun testInvalidCoordinates() {
        // 无效坐标
        val origin = LatLng(0.0, 0.0)
        val destination = LatLng(0.0, 0.0)
        // 应该失败
    }
}
```

---

## 🔧 常见错误和解决方案

### 错误 1: "PERMISSION_DENIED"

**原因：**
- API Key 无效
- Routes API 未启用
- API Key 有限制（IP、应用等）

**解决方案：**
1. 检查 API Key 是否正确
2. 在 Google Cloud Console 中启用 **Routes API**（不是旧的 Directions API）
3. 访问: https://console.cloud.google.com/apis/library/routes.googleapis.com
4. 点击 "Enable"
5. 检查 API Key 的限制设置
6. 确保应用的包名和 SHA-1 指纹匹配

### 错误 2: "ZERO_RESULTS"

**原因：**
- 起点和终点之间无法到达
- 距离太远
- 出行方式不支持

**解决方案：**
1. 检查起点和终点是否在同一个国家/地区
2. 尝试切换出行方式
3. 检查是否有地理障碍（海洋、边境等）

### 错误 3: "NOT_FOUND"

**原因：**
- 坐标无效
- 位置不存在

**解决方案：**
1. 验证坐标格式
2. 确保坐标在有效范围内
3. 使用地理编码 API 验证地址

### 错误 4: "OVER_QUERY_LIMIT"

**原因：**
- API 配额已用完
- 请求频率过高

**解决方案：**
1. 检查 Google Cloud Console 的配额使用情况
2. 升级到付费计划
3. 实现请求缓存
4. 添加请求限流

---

## 📊 监控和日志

### 添加详细日志

```kotlin
// MapsRepository.kt
suspend fun getDirections(
    origin: LatLng,
    destination: LatLng,
    travelMode: TravelMode
): Result<RouteInfo> = withContext(Dispatchers.IO) {
    try {
        Log.d(TAG, "=== Directions Request ===")
        Log.d(TAG, "Origin: ${origin.latitude}, ${origin.longitude}")
        Log.d(TAG, "Destination: ${destination.latitude}, ${destination.longitude}")
        Log.d(TAG, "Mode: $travelMode")
        
        val urlString = buildDirectionsUrl(origin, destination, travelMode)
        Log.d(TAG, "URL: $urlString")
        
        val response = makeHttpRequest(urlString)
        Log.d(TAG, "Response length: ${response.length}")
        Log.d(TAG, "Response preview: ${response.take(500)}")
        
        val route = parseDirectionsResponse(response)
        Log.d(TAG, "Route parsed successfully")
        Log.d(TAG, "Distance: ${route.distance}, Duration: ${route.duration}")
        
        Result.success(route)
    } catch (e: Exception) {
        Log.e(TAG, "=== Directions Error ===")
        Log.e(TAG, "Error type: ${e.javaClass.simpleName}")
        Log.e(TAG, "Error message: ${e.message}")
        Log.e(TAG, "Stack trace:", e)
        Result.failure(e)
    }
}
```

### 使用 Android Studio Profiler

1. **Network Profiler**
   - 查看 HTTP 请求
   - 检查响应时间
   - 查看响应内容

2. **Logcat**
   - 过滤标签：`MapsRepository`
   - 查看错误级别：`Error`
   - 搜索关键词：`directions`, `routes`

---

## 🎯 快速诊断清单

运行路线规划前，检查以下项目：

- [ ] 网络连接正常
- [ ] API Key 已配置
- [ ] Directions API 已启用
- [ ] 位置权限已授予
- [ ] 起点坐标有效（不是 0,0）
- [ ] 终点坐标有效（不是 0,0）
- [ ] 起点和终点不相同
- [ ] 距离合理（不太近也不太远）
- [ ] 出行方式支持该地区
- [ ] API 配额未用完

---

## 💡 最佳实践

### 1. 添加重试机制

```kotlin
suspend fun getDirectionsWithRetry(
    origin: LatLng,
    destination: LatLng,
    travelMode: TravelMode,
    maxRetries: Int = 3
): Result<RouteInfo> {
    repeat(maxRetries) { attempt ->
        val result = getDirections(origin, destination, travelMode)
        if (result.isSuccess) {
            return result
        }
        
        if (attempt < maxRetries - 1) {
            delay(1000 * (attempt + 1)) // 指数退避
        }
    }
    
    return Result.failure(Exception("路线规划失败，已重试 $maxRetries 次"))
}
```

### 2. 添加缓存

```kotlin
private val routeCache = LruCache<String, RouteInfo>(10)

suspend fun getDirectionsCached(
    origin: LatLng,
    destination: LatLng,
    travelMode: TravelMode
): Result<RouteInfo> {
    val cacheKey = "${origin.latitude},${origin.longitude}-" +
                   "${destination.latitude},${destination.longitude}-$travelMode"
    
    routeCache.get(cacheKey)?.let {
        return Result.success(it)
    }
    
    return getDirections(origin, destination, travelMode).also { result ->
        result.getOrNull()?.let { route ->
            routeCache.put(cacheKey, route)
        }
    }
}
```

### 3. 用户友好的错误提示

```kotlin
fun getErrorMessage(exception: Exception): String {
    return when {
        exception.message?.contains("REQUEST_DENIED") == true -> 
            "API 配置错误，请联系开发者"
        exception.message?.contains("ZERO_RESULTS") == true -> 
            "未找到路线，请尝试其他出行方式"
        exception.message?.contains("NOT_FOUND") == true -> 
            "位置无效，请重新选择"
        exception.message?.contains("OVER_QUERY_LIMIT") == true -> 
            "请求过于频繁，请稍后再试"
        exception.message?.contains("Network") == true -> 
            "网络连接失败，请检查网络"
        else -> 
            "路线规划失败: ${exception.message}"
    }
}
```

---

## 📞 获取帮助

如果问题仍未解决：

1. 查看完整的 Logcat 日志
2. 在浏览器中测试 API URL
3. 检查 Google Cloud Console 的 API 使用情况
4. 参考 [TROUBLESHOOTING.md](TROUBLESHOOTING.md)
5. 查看 [API_GUIDE.md](API_GUIDE.md)

---

**最后更新**: 2024-11-16
