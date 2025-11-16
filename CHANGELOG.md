# Aurora Map - 更新日志

所有重要的项目变更都会记录在此文件中。

---

## [1.0.3] - 2024-11-16

### 🎨 UI 重构

#### 路线详情UI完全重新设计
- **三层布局**: 顶部栏 + 地图区域 + 底部面板
- **顶部栏** (RouteTopBar):
  - 显示起点和终点地址
  - 切换起点和终点按钮
  - 更多选项按钮（UI 已实现）
  - 关闭按钮
- **地图区域**:
  - 显示完整路线（蓝色线条）
  - 时间标签（白色气泡）
  - 不被面板遮挡
- **底部面板** (RouteBottomSheet):
  - 可向上滑动展开
  - 出行方式快速切换（4种）
  - 路线概要（时间/距离/到达时间）
  - 开始和保存按钮
  - 路线选项芯片（立即出发/避开收费站/避开高速）
  - 详细步骤列表（可展开）
  - 步骤图标（直行/左转/右转/掉头）

#### 新增组件
- `RouteTopBar.kt` - 路线顶部栏组件
- `RouteBottomSheet.kt` - 路线底部可滑动面板

#### 设计特点
- 完全参考 Google Maps 的布局
- 深色主题，视觉一致
- 渐进式信息展示
- 不遮挡地图主要区域
- 快速操作，一键切换

### 📝 代码变更

#### MapScreen.kt
```kotlin
// 旧版 - 全屏面板
DirectionsPanel(...)

// 新版 - 三层布局
Column {
    RouteTopBar(...)      // 顶部
    Spacer(weight = 1f)   // 地图区域
    RouteBottomSheet(...) // 底部
}
```

### 📚 文档更新
- 新增 `ROUTE_UI_REDESIGN.md` - 路线UI重新设计文档
- 更新 `CHANGELOG.md` - 记录UI重构

---

## [1.0.2] - 2024-11-16

### ✨ 新增功能

#### 图钉功能（完全参考 Google Maps）
- **长按放置图钉**: 长按地图任意位置放置红色图钉
- **底部详情面板**: 深色主题的详情面板，包含完整功能
- **自动获取地址**: 使用 Geocoding API 反向地理编码
- **路线规划**: 从当前位置到图钉的路线
- **开始导航**: 一键启动导航功能
- **保存位置**: 保存图钉到收藏夹
- **添加标签**: 8种预设标签（家/工作/收藏/餐厅/购物/停车/酒店/自定义）
- **添加备注**: 为图钉添加文字备注
- **分享位置**: 分享图钉位置（UI 已实现）
- **测量距离**: 测量到图钉的距离（UI 已实现）

#### 新增组件
- `PinDetailsSheet.kt` - 图钉详情底部弹窗
- `Pin.kt` - 图钉数据模型
- `PinLabel.kt` - 图钉标签模型

#### 新增 API
- `reverseGeocode()` - 反向地理编码获取地址

### 📝 代码变更

#### MapViewModel.kt
```kotlin
// 新增图钉管理方法
fun dropPin(location: LatLng, address: String = "")
fun updatePinAddress(address: String)
fun updatePinLabel(label: String)
fun savePin()
fun clearPin()
fun getPinDirections()
```

#### MapView.kt
```kotlin
// 新增长按事件
onMapLongClick: (LatLng) -> Unit
```

#### MapsRepository.kt
```kotlin
// 新增反向地理编码
suspend fun reverseGeocode(location: LatLng): Result<String>
```

### 📚 文档更新
- 新增 `PIN_FEATURE_GUIDE.md` - 图钉功能详细指南
- 更新 `README.md` - 添加图钉功能说明
- 更新 `CHANGELOG.md` - 记录新功能

---

## [1.0.1] - 2024-11-16

### 🔄 重大更新

#### 迁移到 Routes API v2
- **弃用**: 旧的 Directions API
- **新增**: Routes API v2 支持
- **原因**: Google 已弃用旧版 API，推荐使用新版

### ✅ 新增功能

#### Routes API v2 实现
- 使用 POST 请求替代 GET 请求
- 新的请求体格式（JSON）
- 新的响应格式解析
- 支持 TRAFFIC_AWARE 路由偏好
- 支持多语言（zh-CN）

#### 增强的错误处理
- 详细的 API 状态检查
- 针对不同错误的具体提示
- 完整的日志记录
- 用户友好的错误消息

#### 新增文档
- `ROUTES_API_MIGRATION.md` - Routes API 迁移指南
- `DEBUG_GUIDE.md` - 详细的调试指南
- `QUICK_REFERENCE.md` - 快速参考卡片
- `CHANGELOG.md` - 更新日志（本文件）

### 🐛 修复问题

#### 路线规划错误
- **问题**: "No routes found" 错误
- **原因**: 使用了已弃用的 Directions API
- **解决**: 迁移到 Routes API v2

#### 编译错误
- **问题**: `Unresolved reference 'IOException'`
- **原因**: 缺少导入语句
- **解决**: 添加 `import java.io.IOException`

#### API 权限错误
- **问题**: "REQUEST_DENIED" / "PERMISSION_DENIED"
- **原因**: Routes API 未启用
- **解决**: 在 Google Cloud Console 中启用 Routes API

### 📝 代码变更

#### MapsRepository.kt
```kotlin
// 旧版 (已移除)
suspend fun getDirections(...) {
    val urlString = "https://maps.googleapis.com/maps/api/directions/json?..."
    val response = makeHttpRequest(urlString)
    return parseDirectionsResponse(response)
}

// 新版 (当前)
suspend fun getDirections(...) {
    val url = URL("https://routes.googleapis.com/directions/v2:computeRoutes")
    val connection = url.openConnection() as HttpURLConnection
    connection.requestMethod = "POST"
    connection.setRequestProperty("X-Goog-Api-Key", apiKey)
    // ... POST 请求实现
    return parseRoutesApiResponse(response)
}
```

#### 出行方式映射
```kotlin
// 旧版
"driving" -> "walking" -> "bicycling" -> "transit"

// 新版
"DRIVE" -> "WALK" -> "BICYCLE" -> "TRANSIT"
```

#### 响应解析
```kotlin
// 旧版
val distance = leg.getJSONObject("distance").getString("text")
val duration = leg.getJSONObject("duration").getString("text")

// 新版
val distanceMeters = route.optInt("distanceMeters", 0)
val durationStr = route.optString("duration", "0s")
val durationSeconds = durationStr.removeSuffix("s").toIntOrNull() ?: 0
```

### 📚 文档更新

#### 更新的文档
- `README.md` - 添加新文档链接
- `API_GUIDE.md` - 更新为 Routes API v2
- `TROUBLESHOOTING.md` - 添加新错误处理
- `BUILD_INSTRUCTIONS.md` - 更新 API 要求

#### 新增的文档
- `ROUTES_API_MIGRATION.md` - 完整的迁移指南
- `DEBUG_GUIDE.md` - 调试步骤和日志分析
- `QUICK_REFERENCE.md` - 快速参考卡片
- `CHANGELOG.md` - 更新日志

### 🔧 配置变更

#### API 要求
- ✅ Maps SDK for Android (无变化)
- ✅ Places API (无变化)
- ⚠️ ~~Directions API~~ (已弃用)
- ✅ **Routes API** (新增，必需)
- ✅ Geocoding API (无变化)

#### 依赖版本
- 无变化，所有依赖保持不变

### 📊 性能改进

#### 网络请求
- 增加超时时间：10秒 → 15秒
- 更好的错误处理
- 详细的日志记录

#### 用户体验
- 更准确的错误提示
- 更快的路线规划响应
- 支持实时交通信息

### ⚠️ 破坏性变更

#### API 端点变更
- 旧端点不再使用
- 需要启用新的 Routes API
- 请求格式完全不同

#### 迁移步骤
1. 启用 Routes API
2. 更新代码（已完成）
3. 测试所有出行方式
4. 更新文档（已完成）

### 🎯 下一步计划

#### 即将推出
- [ ] 语音导航
- [ ] 实时导航
- [ ] 离线地图
- [ ] 街景视图
- [ ] AR 导航

#### 优化计划
- [ ] 路线缓存优化
- [ ] 搜索结果缓存
- [ ] 性能监控
- [ ] 错误上报

---

## [1.0.0] - 2024-11-16

### 🎉 初始版本

#### 核心功能
- ✅ 地图显示（4种类型）
- ✅ 实时交通显示
- ✅ 当前位置定位
- ✅ POI 搜索（文本/附近/分类）
- ✅ 地点详情展示
- ✅ 路径规划（4种出行方式）
- ✅ 收藏管理
- ✅ 搜索历史
- ✅ 个性化设置

#### UI 组件
- ✅ MapView - 地图视图
- ✅ SearchBar - 搜索栏
- ✅ MapControls - 地图控制
- ✅ SearchResultsList - 搜索结果
- ✅ PlaceDetailsCard - 地点详情
- ✅ DirectionsPanel - 路线面板
- ✅ QuickSearchButtons - 快捷搜索
- ✅ FavoritesPanel - 收藏面板
- ✅ SearchHistoryPanel - 历史面板
- ✅ SettingsPanel - 设置面板
- ✅ BottomNavigationBar - 底部导航
- ✅ LoadingOverlay - 加载遮罩

#### 技术实现
- ✅ MVVM 架构
- ✅ Jetpack Compose
- ✅ Material Design 3
- ✅ Kotlin Coroutines
- ✅ Google Maps SDK
- ✅ Places API (HTTP)
- ✅ Directions API (HTTP) - 后续迁移到 Routes API v2

#### 文档
- ✅ README.md - 项目介绍
- ✅ QUICK_START.md - 快速开始
- ✅ USAGE_GUIDE.md - 使用指南
- ✅ DEVELOPMENT.md - 开发文档
- ✅ API_GUIDE.md - API 指南
- ✅ TROUBLESHOOTING.md - 故障排除
- ✅ BUILD_INSTRUCTIONS.md - 编译说明
- ✅ PROJECT_SUMMARY.md - 项目总结
- ✅ CHECKLIST.md - 功能清单
- ✅ DELIVERY.md - 交付文档

---

## 版本说明

### 版本号格式
- 主版本号.次版本号.修订号
- 例如：1.0.1

### 版本类型
- **主版本号**: 重大功能更新或架构变更
- **次版本号**: 新功能添加
- **修订号**: Bug 修复和小改进

### 标签说明
- 🎉 初始版本
- 🔄 重大更新
- ✅ 新增功能
- 🐛 修复问题
- 📝 代码变更
- 📚 文档更新
- 🔧 配置变更
- 📊 性能改进
- ⚠️ 破坏性变更
- 🎯 下一步计划

---

## 如何更新

### 获取最新版本
```bash
git pull origin main
```

### 同步依赖
```bash
./gradlew clean
./gradlew build
```

### 检查 API 配置
1. 确保 Routes API 已启用
2. 检查 API Key 配置
3. 测试路线规划功能

---

## 反馈和建议

如有问题或建议，请：
1. 查看 [TROUBLESHOOTING.md](TROUBLESHOOTING.md)
2. 查看 [DEBUG_GUIDE.md](DEBUG_GUIDE.md)
3. 提交 Issue 或联系开发团队

---

**保持更新，享受最新功能！** 🚀
