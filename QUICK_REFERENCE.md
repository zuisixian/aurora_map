# Aurora Map - 快速参考

## 🚀 快速开始

```bash
# 1. 打开项目
使用 Android Studio 打开项目

# 2. 同步依赖
点击 "Sync Now"

# 3. 运行应用
点击 Run 按钮或 Shift+F10
```

---

## 🔑 API 配置

### 当前 API Key
```
prettyboykey
```

### 需要启用的 API
- ✅ Maps SDK for Android
- ✅ Places API
- ✅ **Routes API** (新版，重要！)
- ✅ Geocoding API

### 启用 Routes API
```
https://console.cloud.google.com/apis/library/routes.googleapis.com
```

---

## 📱 核心功能

| 功能 | 实现文件 | 说明 |
|------|---------|------|
| 地图显示 | MapView.kt | 4种地图类型 |
| POI搜索 | MapsRepository.kt | Places API |
| 路径规划 | MapsRepository.kt | Routes API v2 |
| 收藏管理 | PreferencesManager.kt | 本地存储 |
| 搜索历史 | PreferencesManager.kt | 本地存储 |

---

## 🗺️ Routes API v2 (重要更新)

### 旧版 vs 新版

| 项目 | 旧版 (已弃用) | 新版 (当前使用) |
|------|--------------|----------------|
| API | Directions API | Routes API v2 |
| 端点 | GET /directions/json | POST /directions/v2:computeRoutes |
| 出行方式 | driving, walking | DRIVE, WALK |
| 响应格式 | status: "OK" | routes: [...] |

### 新版请求示例

```kotlin
POST https://routes.googleapis.com/directions/v2:computeRoutes

Headers:
- Content-Type: application/json
- X-Goog-Api-Key: YOUR_API_KEY
- X-Goog-FieldMask: routes.duration,routes.distanceMeters,routes.legs,routes.polyline.encodedPolyline

Body:
{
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
}
```

---

## 🐛 常见问题

### 1. "No routes found"
**原因**: 使用了旧的 Directions API  
**解决**: 已更新为 Routes API v2

### 2. "PERMISSION_DENIED"
**原因**: Routes API 未启用  
**解决**: 访问 https://console.cloud.google.com/apis/library/routes.googleapis.com 启用

### 3. 编译错误
**原因**: 缺少导入  
**解决**: 已添加 `import java.io.IOException`

### 4. 地图不显示
**原因**: API Key 未配置或 Maps SDK 未启用  
**解决**: 检查 app/build.gradle 中的 manifestPlaceholders

---

## 📂 项目结构

```
app/src/main/java/com/byd/auroramap/
├── MainActivity.kt                    # 入口
├── data/
│   ├── model/                        # 数据模型
│   ├── repository/                   # 数据仓库 (Routes API v2)
│   └── local/                        # 本地存储
├── viewmodel/                        # 视图模型
├── ui/
│   ├── screens/                      # 屏幕
│   ├── components/                   # UI组件 (12个)
│   └── theme/                        # 主题
└── utils/                            # 工具类
```

---

## 📚 文档导航

### 必读文档
1. [README.md](README.md) - 项目介绍
2. [QUICK_START.md](QUICK_START.md) - 快速开始
3. [ROUTES_API_MIGRATION.md](ROUTES_API_MIGRATION.md) - Routes API 迁移

### 使用文档
- [USAGE_GUIDE.md](USAGE_GUIDE.md) - 使用指南
- [TROUBLESHOOTING.md](TROUBLESHOOTING.md) - 故障排除
- [DEBUG_GUIDE.md](DEBUG_GUIDE.md) - 调试指南

### 开发文档
- [DEVELOPMENT.md](DEVELOPMENT.md) - 开发文档
- [API_GUIDE.md](API_GUIDE.md) - API 指南

---

## 🔧 常用命令

```bash
# 编译
./gradlew assembleDebug

# 安装
./gradlew installDebug

# 清理
./gradlew clean

# 查看日志
adb logcat | grep "MapsRepository"

# 测试 Routes API
curl -X POST \
  'https://routes.googleapis.com/directions/v2:computeRoutes' \
  -H 'Content-Type: application/json' \
  -H 'X-Goog-Api-Key: YOUR_API_KEY' \
  -H 'X-Goog-FieldMask: routes.duration,routes.distanceMeters' \
  -d '{"origin":{"location":{"latLng":{"latitude":39.9042,"longitude":116.4074}}},"destination":{"location":{"latLng":{"latitude":39.9142,"longitude":116.4174}}},"travelMode":"DRIVE"}'
```

---

## ✅ 检查清单

### 编译前
- [ ] Java 11+ 已安装
- [ ] Android SDK 已配置
- [ ] 网络连接正常

### 运行前
- [ ] Routes API 已启用
- [ ] API Key 已配置
- [ ] 位置权限已授予

### 测试路线规划
- [ ] 起点坐标有效
- [ ] 终点坐标有效
- [ ] 出行方式支持
- [ ] 网络连接正常

---

## 📊 技术栈

| 技术 | 版本 | 用途 |
|------|------|------|
| Kotlin | 2.0.21 | 开发语言 |
| Jetpack Compose | 2024.09.00 | UI框架 |
| Google Maps SDK | 18.2.0 | 地图显示 |
| Routes API v2 | - | 路径规划 |
| Places API | - | 地点搜索 |
| Coroutines | 1.7.3 | 异步处理 |

---

## 🎯 关键代码位置

### Routes API 实现
```
app/src/main/java/com/byd/auroramap/data/repository/MapsRepository.kt
- getDirections() 方法 (第 59 行)
- parseRoutesApiResponse() 方法 (第 174 行)
```

### 地图显示
```
app/src/main/java/com/byd/auroramap/ui/components/MapView.kt
- GoogleMap 组件
```

### 搜索功能
```
app/src/main/java/com/byd/auroramap/data/repository/MapsRepository.kt
- searchPlaces() 方法
- getNearbyPlaces() 方法
```

---

## 💡 快速提示

### 修改 API Key
```gradle
// app/build.gradle
manifestPlaceholders = [MAPS_API_KEY: "YOUR_NEW_API_KEY"]
```

### 查看 API 响应
```kotlin
// MapsRepository.kt 中已添加日志
Log.d("MapsRepository", "Routes API Response: $response")
```

### 测试不同出行方式
```kotlin
// 在应用中切换出行方式
// 或在代码中修改默认值
TravelMode.DRIVING  // 驾车
TravelMode.WALKING  // 步行
TravelMode.BICYCLING // 骑行
TravelMode.TRANSIT  // 公交
```

---

## 🔗 重要链接

### Google Cloud Console
- [API Dashboard](https://console.cloud.google.com/apis/dashboard)
- [Routes API](https://console.cloud.google.com/apis/library/routes.googleapis.com)
- [Maps SDK](https://console.cloud.google.com/apis/library/maps-android-backend.googleapis.com)
- [Places API](https://console.cloud.google.com/apis/library/places-backend.googleapis.com)

### 官方文档
- [Routes API 文档](https://developers.google.com/maps/documentation/routes)
- [Maps SDK 文档](https://developers.google.com/maps/documentation/android-sdk)
- [Places API 文档](https://developers.google.com/maps/documentation/places/web-service)

---

## 📞 获取帮助

### 问题排查顺序
1. 查看 [TROUBLESHOOTING.md](TROUBLESHOOTING.md)
2. 查看 [DEBUG_GUIDE.md](DEBUG_GUIDE.md)
3. 检查 Logcat 日志
4. 测试 API 直接调用
5. 查看 Google Cloud Console

### 常用日志过滤
```bash
# 查看所有应用日志
adb logcat | grep "com.byd.auroramap"

# 查看 Repository 日志
adb logcat | grep "MapsRepository"

# 查看错误日志
adb logcat *:E
```

---

## ✨ 最新更新

### 2024-11-16
- ✅ 迁移到 Routes API v2
- ✅ 修复 "No routes found" 错误
- ✅ 添加详细的错误处理
- ✅ 添加完整的日志记录
- ✅ 更新所有文档

---

**快速参考卡片** - 随时查阅！
