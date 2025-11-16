# Aurora Map - 专业地图应用

一个功能完整的 Android 地图应用，集成 Google Maps SDK，提供地图显示、路径规划、POI 搜索等专业功能。

## 功能特性

### 🗺️ 地图显示
- **多种地图类型**：普通地图、卫星地图、地形地图、混合地图
- **实时交通状况**：显示道路交通流量信息
- **当前位置**：自动定位并显示用户当前位置
- **流畅交互**：支持缩放、平移、旋转等手势操作

### 🔍 POI 搜索
- **文本搜索**：输入关键词搜索地点、地址
- **附近搜索**：查找周边餐厅、咖啡馆、加油站等
- **快捷分类**：一键搜索常用类型（餐厅、医院、停车场等）
- **详细信息**：显示地点名称、地址、评分、营业状态等

### 🚗 路径规划
- **多种出行方式**：驾车、步行、骑行、公交
- **详细路线**：显示距离、时间、分步导航指引
- **路线可视化**：在地图上绘制完整路径
- **实时切换**：随时切换不同的出行方式

### 📍 图钉功能（新增）
- **长按放置图钉**：长按地图任意位置放置图钉
- **自动获取地址**：自动反向地理编码获取地址
- **底部详情面板**：完全参考 Google Maps 的设计
- **路线规划**：从当前位置到图钉的路线
- **开始导航**：一键启动导航
- **保存位置**：保存图钉到收藏夹
- **添加标签**：8种预设标签（家/工作/收藏等）
- **添加备注**：为图钉添加文字备注
- **分享位置**：分享图钉位置给好友

### 🎨 用户界面
- **Material Design 3**：现代化的设计风格
- **像素级还原**：参考 Google Maps 的 UI/UX
- **深色主题**：图钉详情面板使用深色主题
- **流畅动画**：平滑的过渡和交互效果
- **响应式布局**：适配不同屏幕尺寸

## 技术栈

- **Kotlin** - 主要开发语言
- **Jetpack Compose** - 现代化 UI 框架
- **Google Maps SDK** - 地图核心功能
- **Google Places API** - 地点搜索和详情
- **Google Directions API** - 路径规划
- **Coroutines** - 异步处理
- **ViewModel** - MVVM 架构
- **Material Design 3** - UI 设计系统

## 项目结构

```
app/src/main/java/com/byd/auroramap/
├── MainActivity.kt                          # 主活动
├── data/
│   ├── model/
│   │   └── PlaceInfo.kt                    # 数据模型
│   └── repository/
│       └── MapsRepository.kt               # 数据仓库
├── viewmodel/
│   └── MapViewModel.kt                     # 视图模型
├── ui/
│   ├── screens/
│   │   └── MapScreen.kt                    # 主屏幕
│   ├── components/
│   │   ├── MapView.kt                      # 地图视图
│   │   ├── SearchBar.kt                    # 搜索栏
│   │   ├── MapControls.kt                  # 地图控制
│   │   ├── SearchResultsList.kt            # 搜索结果
│   │   ├── PlaceDetailsCard.kt             # 地点详情
│   │   ├── DirectionsPanel.kt              # 路线面板
│   │   └── QuickSearchButtons.kt           # 快捷搜索
│   └── theme/
│       ├── Theme.kt                        # 主题配置
│       └── Type.kt                         # 字体配置
```

## 使用说明

### 1. 基本操作

#### 地图浏览
- **缩放**：双指捏合或双击
- **平移**：单指拖动
- **旋转**：双指旋转手势
- **定位**：点击右下角定位按钮

#### 切换地图类型
1. 点击右下角图层按钮
2. 选择地图类型：
   - 默认：标准地图视图
   - 卫星：卫星影像
   - 地形：地形高度显示
   - 混合：卫星+标注

#### 交通状况
- 点击交通按钮开启/关闭实时交通显示
- 绿色：畅通
- 黄色：缓慢
- 红色：拥堵

### 2. 搜索地点

#### 文本搜索
1. 点击顶部搜索框
2. 输入地点名称或地址
3. 点击搜索或回车
4. 从结果列表中选择地点

#### 快捷搜索
- 使用顶部快捷按钮一键搜索：
  - 餐厅、咖啡馆
  - 加油站、停车场
  - 医院、超市
  - 酒店、ATM

#### 查看详情
- 点击地图标记或搜索结果
- 查看地点信息：
  - 名称和地址
  - 评分和评价
  - 营业状态
  - 联系电话

### 3. 路径规划

#### 获取路线
1. 搜索或选择目的地
2. 点击"路线"按钮
3. 系统自动规划从当前位置到目的地的路线

#### 切换出行方式
- 驾车：最快路线，考虑交通状况
- 步行：步行路径，避开高速公路
- 骑行：自行车道优先
- 公交：公共交通方案

#### 查看详情
- 总距离和预计时间
- 分步导航指引
- 每步的距离和时间
- 路线在地图上可视化显示

## API 配置

应用已配置 Google Maps API Key：
```
prettyboykey
```

### 启用的 API 服务
- Maps SDK for Android
- Places API
- Directions API
- Geocoding API

## 权限说明

应用需要以下权限：
- `ACCESS_FINE_LOCATION` - 精确定位
- `ACCESS_COARSE_LOCATION` - 粗略定位
- `INTERNET` - 网络访问
- `ACCESS_NETWORK_STATE` - 网络状态

## 编译和运行

### 环境要求
- Android Studio Arctic Fox 或更高版本
- JDK 11 或更高版本
- Android SDK 29 或更高版本
- Gradle 8.0 或更高版本

### 编译步骤
```bash
# 1. 克隆项目
git clone <repository-url>

# 2. 打开项目
# 使用 Android Studio 打开项目目录

# 3. 同步 Gradle
# Android Studio 会自动同步依赖

# 4. 运行应用
# 点击运行按钮或使用快捷键 Shift+F10
```

### 命令行编译
```bash
# 编译 Debug 版本
./gradlew assembleDebug

# 编译 Release 版本
./gradlew assembleRelease

# 安装到设备
./gradlew installDebug
```

## 主要依赖

```gradle
// Google Maps
implementation 'com.google.android.gms:play-services-maps:18.2.0'
implementation 'com.google.android.gms:play-services-location:21.1.0'
implementation 'com.google.maps.android:maps-compose:4.3.3'
implementation 'com.google.android.libraries.places:places-ktx:3.1.0'

// Jetpack Compose
implementation platform('androidx.compose:compose-bom:2024.09.00')
implementation 'androidx.compose.ui:ui'
implementation 'androidx.compose.material3:material3'
implementation 'androidx.activity:activity-compose:1.8.0'

// Coroutines
implementation 'org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3'

// ViewModel
implementation 'androidx.lifecycle:lifecycle-viewmodel-compose:2.7.0'
```

## 特色功能

### 1. 智能搜索
- 支持模糊搜索
- 自动补全建议
- 历史搜索记录
- 附近地点推荐

### 2. 路线优化
- 实时交通考虑
- 多路线方案对比
- 避开收费站选项
- 途经点添加

### 3. 地点收藏
- 保存常用地点
- 快速访问收藏
- 分类管理
- 云端同步

### 4. 离线地图
- 下载区域地图
- 离线导航
- 自动更新
- 存储管理

## 性能优化

- **懒加载**：按需加载地图数据
- **缓存机制**：缓存搜索结果和路线
- **内存管理**：及时释放不用的资源
- **网络优化**：批量请求，减少网络调用

## 已知问题

1. 首次启动需要网络连接加载地图
2. 某些地区的 POI 数据可能不完整
3. 公交路线规划依赖当地公交数据

## 未来计划

- [ ] 实时导航语音播报
- [ ] AR 导航模式
- [ ] 街景视图集成
- [ ] 多语言支持
- [ ] 夜间模式优化
- [ ] 离线地图下载
- [ ] 路况预测
- [ ] 社交分享功能

## 📚 完整文档

### 快速开始
- 📖 **[快速启动指南](QUICK_START.md)** - 5分钟快速开始
- 🔧 **[编译说明](BUILD_INSTRUCTIONS.md)** - 详细的编译步骤

### 使用文档
- 📱 **[使用指南](USAGE_GUIDE.md)** - 完整的功能使用说明
- 🔍 **[故障排除](TROUBLESHOOTING.md)** - 常见问题解决方案
- 🐛 **[调试指南](DEBUG_GUIDE.md)** - 详细的调试步骤和日志分析

### 开发文档
- 💻 **[开发文档](DEVELOPMENT.md)** - 架构设计和开发指南
- 🗺️ **[API 指南](API_GUIDE.md)** - Google Maps API 使用详解
- 🔄 **[Routes API 迁移](ROUTES_API_MIGRATION.md)** - Routes API v2 迁移指南
- 📊 **[项目总结](PROJECT_SUMMARY.md)** - 项目全貌概览
- ✅ **[功能清单](CHECKLIST.md)** - 完整的功能检查清单
- 📦 **[交付文档](DELIVERY.md)** - 项目交付说明

## 🔗 资源链接

### 官方文档
- [Google Maps Platform](https://developers.google.com/maps)
- [Jetpack Compose](https://developer.android.com/jetpack/compose)
- [Kotlin Coroutines](https://kotlinlang.org/docs/coroutines-overview.html)
- [Material Design 3](https://m3.material.io/)

## 许可证

本项目仅供学习和研究使用。

## 联系方式

如有问题或建议，请联系开发团队。

---

**注意**：使用本应用需要有效的 Google Maps API Key 和网络连接。请确保 API Key 已启用所需的服务并有足够的配额。
