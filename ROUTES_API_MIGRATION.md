# Routes API v2 迁移指南

## 📢 重要通知

Google 已弃用旧的 Directions API，现在使用新的 **Routes API v2**。

Aurora Map 已完成迁移，使用最新的 Routes API v2。

---

## 🔄 主要变化

### 1. API 端点变化

#### 旧版 (Directions API)
```
GET https://maps.googleapis.com/maps/api/directions/json
```

#### 新版 (Routes API v2)
```
POST https://routes.googleapis.com/directions/v2:computeRoutes
```

---

### 2. 请求方式变化

#### 旧版 - GET 请求
```kotlin
val urlString = "https://maps.googleapis.com/maps/api/directions/json?" +
    "origin=${origin.latitude},${origin.longitude}&" +
    "destination=${destination.latitude},${destination.longitude}&" +
    "mode=driving&" +
    "key=$apiKey"

val response = makeHttpRequest(urlString)
```

#### 新版 - POST 请求
```kotlin
val url = URL("https://routes.googleapis.com/directions/v2:computeRoutes")
val connection = url.openConnection() as HttpURLConnection

connection.requestMethod = "POST"
connection.setRequestProperty("Content-Type", "application/json")
connection.setRequestProperty("X-Goog-Api-Key", apiKey)
connection.setRequestProperty("X-Goog-FieldMask", 
    "routes.duration,routes.distanceMeters,routes.legs,routes.polyline.encodedPolyline")
connection.doOutput = true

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
    put("travelMode", "DRIVE")
}

connection.outputStream.use { os ->
    os.write(requestBody.toString().toByteArray(Charsets.UTF_8))
}
```

---

### 3. 出行方式变化

| 旧版 | 新版 |
|------|------|
| `driving` | `DRIVE` |
| `walking` | `WALK` |
| `bicycling` | `BICYCLE` |
| `transit` | `TRANSIT` |

---

### 4. 响应格式变化

#### 旧版响应
```json
{
  "routes": [{
    "legs": [{
      "distance": {
        "text": "10.5 km",
        "value": 10500
      },
      "duration": {
        "text": "15 mins",
        "value": 900
      }
    }]
  }],
  "status": "OK"
}
```

#### 新版响应
```json
{
  "routes": [{
    "distanceMeters": 10500,
    "duration": "900s",
    "polyline": {
      "encodedPolyline": "..."
    }
  }]
}
```

---

### 5. 错误处理变化

#### 旧版 - 状态码
```kotlin
val status = json.optString("status")
when (status) {
    "OK" -> // 成功
    "NOT_FOUND" -> // 位置无效
    "ZERO_RESULTS" -> // 无路线
    "REQUEST_DENIED" -> // API Key 无效
}
```

#### 新版 - 错误对象
```kotlin
if (json.has("error")) {
    val error = json.getJSONObject("error")
    val status = error.optString("status")
    when (status) {
        "PERMISSION_DENIED" -> // API Key 无效
        "INVALID_ARGUMENT" -> // 参数错误
        "RESOURCE_EXHAUSTED" -> // 配额用完
    }
}
```

---

## ✅ Aurora Map 的实现

### 完整的 Routes API v2 实现

```kotlin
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
            throw IOException("HTTP error code: $responseCode, message: $errorStream")
        }
        
        val route = parseRoutesApiResponse(response)
        Result.success(route)
    } catch (e: Exception) {
        Log.e("MapsRepository", "Error getting directions", e)
        Result.failure(e)
    }
}
```

---

## 🔑 API 配置

### 启用 Routes API

1. 访问 Google Cloud Console
2. 进入 APIs & Services → Library
3. 搜索 "Routes API"
4. 点击 "Enable"

**重要**: 不是 "Directions API"，而是 "**Routes API**"

### API 链接
- Routes API: https://console.cloud.google.com/apis/library/routes.googleapis.com
- ~~Directions API (已弃用)~~: https://console.cloud.google.com/apis/library/directions-backend.googleapis.com

---

## 💰 费用变化

### Routes API v2 定价

| 功能 | 价格 |
|------|------|
| Basic Routes | $5.00 / 1000 请求 |
| Advanced Routes | $10.00 / 1000 请求 |

### 每月免费额度

Google 提供每月 $200 的免费额度，相当于：
- Basic Routes: 40,000 次请求
- Advanced Routes: 20,000 次请求

---

## 🎯 迁移检查清单

- [x] 更新 API 端点
- [x] 更改请求方式（GET → POST）
- [x] 更新请求头
- [x] 更新请求体格式
- [x] 更新出行方式名称
- [x] 更新响应解析
- [x] 更新错误处理
- [x] 启用 Routes API
- [x] 测试所有出行方式
- [x] 更新文档

---

## 🧪 测试

### 使用 curl 测试

```bash
curl -X POST \
  'https://routes.googleapis.com/directions/v2:computeRoutes' \
  -H 'Content-Type: application/json' \
  -H 'X-Goog-Api-Key: YOUR_API_KEY' \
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
    "travelMode": "DRIVE",
    "routingPreference": "TRAFFIC_AWARE",
    "languageCode": "zh-CN"
  }'
```

### 预期响应

```json
{
  "routes": [
    {
      "distanceMeters": 1234,
      "duration": "180s",
      "polyline": {
        "encodedPolyline": "..."
      },
      "legs": [
        {
          "distanceMeters": 1234,
          "duration": "180s",
          "steps": [...]
        }
      ]
    }
  ]
}
```

---

## 📚 参考资源

### 官方文档
- [Routes API 文档](https://developers.google.com/maps/documentation/routes)
- [迁移指南](https://developers.google.com/maps/documentation/routes/migrate)
- [API 参考](https://developers.google.com/maps/documentation/routes/reference/rest)

### Aurora Map 文档
- [API 指南](API_GUIDE.md)
- [调试指南](DEBUG_GUIDE.md)
- [故障排除](TROUBLESHOOTING.md)

---

## ❓ 常见问题

### Q: 为什么要迁移？
**A:** Google 已弃用旧的 Directions API，推荐使用新的 Routes API v2，它提供更好的性能和更多功能。

### Q: 旧的 API 还能用吗？
**A:** 可以，但 Google 建议尽快迁移到新版本。旧版本可能在未来停止支持。

### Q: 费用有变化吗？
**A:** 是的，Routes API v2 的定价略有不同，但每月 $200 的免费额度仍然适用。

### Q: 需要新的 API Key 吗？
**A:** 不需要，可以使用相同的 API Key，但需要启用 Routes API。

### Q: 如何启用 Routes API？
**A:** 
1. 访问 Google Cloud Console
2. APIs & Services → Library
3. 搜索 "Routes API"
4. 点击 "Enable"

---

## ✅ 迁移完成

Aurora Map 已完成迁移到 Routes API v2，所有功能正常工作！

如有问题，请参考 [DEBUG_GUIDE.md](DEBUG_GUIDE.md) 或 [TROUBLESHOOTING.md](TROUBLESHOOTING.md)。

---

**最后更新**: 2024-11-16
