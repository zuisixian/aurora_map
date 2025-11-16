# Aurora Map 开发文档

## 项目架构

### 技术栈
- **语言**: Kotlin
- **UI框架**: Jetpack Compose
- **架构模式**: MVVM (Model-View-ViewModel)
- **异步处理**: Kotlin Coroutines
- **地图服务**: Google Maps SDK
- **依赖注入**: 手动注入（可扩展为 Hilt/Koin）

### 项目结构

```
app/src/main/java/com/byd/auroramap/
├── MainActivity.kt                          # 应用入口
├── data/                                    # 数据层
│   ├── model/                              # 数据模型
│   │   ├── PlaceInfo.kt                   # 地点信息
│   │   └── SearchHistory.kt               # 搜索历史
│   ├── repository/                         # 数据仓库
│   │   └── MapsRepository.kt              # 地图数据仓库
│   └── local/                              # 本地存储
│       └── PreferencesManager.kt          # SharedPreferences管理
├── viewmodel/                              # 视图模型层
│   └── MapViewModel.kt                    # 地图视图模型
├── ui/                                     # UI层
│   ├── screens/                           # 屏幕
│   │   ├── MapScreen.kt                  # 主地图屏幕
│   │   └── SplashScreen.kt               # 启动屏幕
│   ├── components/                        # UI组件
│   │   ├── MapView.kt                    # 地图视图
│   │   ├── SearchBar.kt                  # 搜索栏
│   │   ├── MapControls.kt                # 地图控制
│   │   ├── SearchResultsList.kt          # 搜索结果
│   │   ├── PlaceDetailsCard.kt           # 地点详情
│   │   ├── DirectionsPanel.kt            # 路线面板
│   │   ├── QuickSearchButtons.kt         # 快捷搜索
│   │   ├── FavoritesPanel.kt             # 收藏面板
│   │   ├── SearchHistoryPanel.kt         # 历史面板
│   │   ├── SettingsPanel.kt              # 设置面板
│   │   ├── BottomNavigationBar.kt        # 底部导航
│   │   └── LoadingOverlay.kt             # 加载遮罩
│   └── theme/                             # 主题
│       ├── Theme.kt                       # 主题配置
│       └── Type.kt                        # 字体配置
└── utils/                                  # 工具类
    ├── MapUtils.kt                        # 地图工具
    └── LocationHelper.kt                  # 位置助手
```

---

## 核心模块详解

### 1. 数据层 (Data Layer)

#### MapsRepository
负责所有地图相关的数据操作：

```kotlin
class MapsRepository(private val apiKey: String) {
    // 搜索地点
    suspend fun searchPlaces(query: String, location: LatLng): Result<List<PlaceInfo>>
    
    // 获取附近地点
    suspend fun getNearbyPlaces(location: LatLng, type: String): Result<List<PlaceInfo>>
    
    // 获取路线
    suspend fun getDirections(origin: LatLng, destination: LatLng, mode: TravelMode): Result<RouteInfo>
    
    // 获取地点详情
    suspend fun getPlaceDetails(placeId: String): Result<PlaceInfo>
}
```

**使用的 Google APIs:**
- Places API Text Search
- Places API Nearby Search
- Directions API
- Places API Details

#### PreferencesManager
管理本地数据持久化：

```kotlin
class PreferencesManager(context: Context) {
    // 地图设置
    fun saveMapType(mapType: MapType)
    fun getMapType(): MapType
    
    // 搜索历史
    fun addSearchHistory(query: String, location: LatLng?)
    fun getSearchHistory(): List<SearchHistory>
    fun clearSearchHistory()
    
    // 收藏管理
    fun addFavorite(place: FavoritePlace)
    fun removeFavorite(placeId: String)
    fun getFavorites(): List<FavoritePlace>
    fun isFavorite(placeId: String): Boolean
}
```

### 2. 视图模型层 (ViewModel Layer)

#### MapViewModel
管理UI状态和业务逻辑：

```kotlin
class MapViewModel : ViewModel() {
    var uiState by mutableStateOf(MapUiState())
        private set
    
    // 搜索相关
    fun onSearchQueryChange(query: String)
    fun searchPlaces(location: LatLng)
    fun getNearbyPlaces(location: LatLng, type: String)
    
    // 地点相关
    fun selectPlace(place: PlaceInfo)
    fun clearSelectedPlace()
    
    // 路线相关
    fun getDirections(origin: LatLng, destination: LatLng, mode: TravelMode)
    fun clearRoute()
    fun setTravelMode(mode: TravelMode)
    
    // 地图设置
    fun setMapType(mapType: MapType)
    fun toggleTrafficLayer()
}
```

**状态管理:**
```kotlin
data class MapUiState(
    val searchQuery: String = "",
    val searchResults: List<PlaceInfo> = emptyList(),
    val selectedPlace: PlaceInfo? = null,
    val currentRoute: RouteInfo? = null,
    val mapType: MapType = MapType.NORMAL,
    val travelMode: TravelMode = TravelMode.DRIVING,
    val showTraffic: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)
```

### 3. UI层 (UI Layer)

#### Compose组件设计原则
1. **单一职责**: 每个组件只负责一个功能
2. **可复用性**: 组件设计考虑复用场景
3. **状态提升**: 状态由父组件管理
4. **无副作用**: 组件本身不产生副作用

#### 主要组件

**MapView** - 地图核心视图
```kotlin
@Composable
fun MapView(
    cameraPositionState: CameraPositionState,
    currentLocation: LatLng?,
    selectedPlace: PlaceInfo?,
    searchResults: List<PlaceInfo>,
    currentRoute: RouteInfo?,
    mapType: MapType,
    showTraffic: Boolean,
    onMapClick: () -> Unit,
    onMarkerClick: (PlaceInfo) -> Unit
)
```

**SearchBar** - 搜索输入框
```kotlin
@Composable
fun SearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit
)
```

**DirectionsPanel** - 路线详情面板
```kotlin
@Composable
fun DirectionsPanel(
    route: RouteInfo,
    travelMode: TravelMode,
    onTravelModeChange: (TravelMode) -> Unit,
    onClose: () -> Unit
)
```

---

## API集成

### Google Maps APIs配置

#### 1. API Key设置
在 `app/build.gradle` 中：
```gradle
defaultConfig {
    manifestPlaceholders = [MAPS_API_KEY: "YOUR_API_KEY"]
}
```

在 `AndroidManifest.xml` 中：
```xml
<meta-data
    android:name="com.google.android.geo.API_KEY"
    android:value="${MAPS_API_KEY}" />
```

#### 2. 启用的API服务
在 Google Cloud Console 中启用：
- Maps SDK for Android
- Places API
- Directions API
- Geocoding API

#### 3. API调用示例

**搜索地点:**
```kotlin
val urlString = "https://maps.googleapis.com/maps/api/place/textsearch/json?" +
    "query=$encodedQuery&" +
    "location=${location.latitude},${location.longitude}&" +
    "radius=5000&" +
    "key=$apiKey"
```

**获取路线:**
```kotlin
val urlString = "https://maps.googleapis.com/maps/api/directions/json?" +
    "origin=${origin.latitude},${origin.longitude}&" +
    "destination=${destination.latitude},${destination.longitude}&" +
    "mode=$mode&" +
    "key=$apiKey"
```

---

## 数据流

### 搜索流程
```
用户输入 → SearchBar
    ↓
MapViewModel.onSearchQueryChange()
    ↓
MapViewModel.searchPlaces()
    ↓
MapsRepository.searchPlaces()
    ↓
Google Places API
    ↓
解析响应 → List<PlaceInfo>
    ↓
更新 uiState.searchResults
    ↓
UI重新渲染
```

### 路线规划流程
```
选择目的地 → PlaceDetailsCard
    ↓
点击"路线"按钮
    ↓
MapViewModel.getDirections()
    ↓
MapsRepository.getDirections()
    ↓
Google Directions API
    ↓
解析响应 → RouteInfo
    ↓
更新 uiState.currentRoute
    ↓
显示 DirectionsPanel
    ↓
在地图上绘制路线
```

---

## 性能优化

### 1. 网络请求优化
```kotlin
// 使用协程进行异步请求
viewModelScope.launch {
    repository.searchPlaces(query, location).fold(
        onSuccess = { places -> /* 更新UI */ },
        onFailure = { error -> /* 处理错误 */ }
    )
}
```

### 2. 地图渲染优化
```kotlin
// 限制标记数量
val displayedMarkers = searchResults.take(50)

// 使用聚合标记（未来实现）
// ClusterManager for large datasets
```

### 3. 内存管理
```kotlin
// 及时清理不用的数据
override fun onCleared() {
    super.onCleared()
    // 清理资源
}
```

### 4. 缓存策略
```kotlin
// 缓存搜索结果
private val searchCache = LruCache<String, List<PlaceInfo>>(20)

// 缓存地点详情
private val detailsCache = LruCache<String, PlaceInfo>(50)
```

---

## 测试策略

### 单元测试
```kotlin
@Test
fun `searchPlaces returns valid results`() = runTest {
    val repository = MapsRepository(testApiKey)
    val result = repository.searchPlaces("restaurant", testLocation)
    
    assertTrue(result.isSuccess)
    assertTrue(result.getOrNull()?.isNotEmpty() == true)
}
```

### UI测试
```kotlin
@Test
fun searchBar_displaysQuery() {
    composeTestRule.setContent {
        SearchBar(
            query = "Test Query",
            onQueryChange = {},
            onSearch = {}
        )
    }
    
    composeTestRule
        .onNodeWithText("Test Query")
        .assertIsDisplayed()
}
```

---

## 扩展开发

### 添加新的地点类型
1. 在 `MapUtils.kt` 中添加类型映射
2. 在 `QuickSearchButtons.kt` 中添加按钮
3. 更新图标资源

### 添加新的出行方式
1. 在 `PlaceInfo.kt` 中添加枚举值
2. 在 `DirectionsPanel.kt` 中添加按钮
3. 更新 API 调用参数

### 集成新的API
1. 在 `MapsRepository.kt` 中添加方法
2. 在 `MapViewModel.kt` 中添加调用
3. 在 UI 中添加展示组件

---

## 调试技巧

### 1. 日志记录
```kotlin
private const val TAG = "MapsRepository"

Log.d(TAG, "Searching places: $query")
Log.e(TAG, "Error searching places", exception)
```

### 2. 网络请求调试
```kotlin
// 打印请求URL
Log.d(TAG, "Request URL: $urlString")

// 打印响应
Log.d(TAG, "Response: $response")
```

### 3. Compose调试
```kotlin
// 使用 Modifier.testTag
Modifier.testTag("search_bar")

// 在 Layout Inspector 中查看
```

---

## 常见问题解决

### Q: 地图不显示
**A:** 检查：
1. API Key 是否正确
2. Maps SDK 是否启用
3. 网络权限是否授予

### Q: 搜索无结果
**A:** 检查：
1. Places API 是否启用
2. API 配额是否充足
3. 搜索参数是否正确

### Q: 路线规划失败
**A:** 检查：
1. Directions API 是否启用
2. 起终点坐标是否有效
3. 出行方式是否支持

---

## 代码规范

### Kotlin风格
- 使用 4 空格缩进
- 类名使用 PascalCase
- 函数名使用 camelCase
- 常量使用 UPPER_SNAKE_CASE

### Compose规范
- Composable 函数名使用 PascalCase
- 参数按照：必需参数 → 可选参数 → Modifier
- 使用 remember 管理状态
- 避免在 Composable 中执行耗时操作

### 注释规范
```kotlin
/**
 * 搜索指定位置附近的地点
 * 
 * @param query 搜索关键词
 * @param location 搜索中心位置
 * @return 地点列表的Result包装
 */
suspend fun searchPlaces(query: String, location: LatLng): Result<List<PlaceInfo>>
```

---

## 版本控制

### Git工作流
1. main - 稳定版本
2. develop - 开发版本
3. feature/* - 功能分支
4. bugfix/* - 修复分支

### 提交规范
```
feat: 添加语音导航功能
fix: 修复搜索结果不显示的问题
docs: 更新开发文档
style: 格式化代码
refactor: 重构地图渲染逻辑
test: 添加单元测试
chore: 更新依赖版本
```

---

## 发布流程

### 1. 版本号管理
```gradle
versionCode 1
versionName "1.0.0"
```

### 2. 签名配置
```gradle
signingConfigs {
    release {
        storeFile file("keystore.jks")
        storePassword "password"
        keyAlias "key"
        keyPassword "password"
    }
}
```

### 3. 混淆配置
```proguard
-keep class com.byd.auroramap.data.model.** { *; }
-keep class com.google.android.gms.** { *; }
```

### 4. 构建Release
```bash
./gradlew assembleRelease
```

---

## 资源链接

- [Google Maps Platform](https://developers.google.com/maps)
- [Jetpack Compose](https://developer.android.com/jetpack/compose)
- [Kotlin Coroutines](https://kotlinlang.org/docs/coroutines-overview.html)
- [Material Design 3](https://m3.material.io/)

---

**最后更新**: 2024-11-16
