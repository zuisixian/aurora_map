# Aurora Map - 故障排除指南

## 📋 目录
1. [编译问题](#编译问题)
2. [运行时问题](#运行时问题)
3. [功能问题](#功能问题)
4. [性能问题](#性能问题)
5. [API问题](#api问题)

---

## 🔧 编译问题

### 问题 1: "Unable to locate a Java Runtime"

**错误信息：**
```
The operation couldn't be completed. Unable to locate a Java Runtime.
```

**原因：** 系统未安装 Java 或未配置环境变量

**解决方案：**

#### macOS
```bash
# 安装 JDK 11
brew install openjdk@11

# 配置环境变量
echo 'export JAVA_HOME=$(/usr/libexec/java_home -v 11)' >> ~/.zshrc
echo 'export PATH=$JAVA_HOME/bin:$PATH' >> ~/.zshrc
source ~/.zshrc

# 验证安装
java -version
```

#### Windows
1. 下载 JDK 11: https://adoptium.net/
2. 安装到默认路径
3. 配置环境变量：
   - JAVA_HOME = C:\Program Files\Java\jdk-11
   - Path 添加 %JAVA_HOME%\bin
4. 重启命令行验证：`java -version`

#### Linux
```bash
# Ubuntu/Debian
sudo apt update
sudo apt install openjdk-11-jdk

# CentOS/RHEL
sudo yum install java-11-openjdk-devel

# 验证
java -version
```

---

### 问题 2: "Could not resolve all files for configuration"

**错误信息：**
```
Could not resolve all files for configuration ':app:debugRuntimeClasspath'
```

**原因：** 依赖下载失败或版本不存在

**解决方案：**

1. **检查网络连接**
```bash
ping google.com
```

2. **清理并重新下载依赖**
```bash
./gradlew clean
./gradlew --refresh-dependencies
./gradlew assembleDebug
```

3. **检查依赖版本**
确保 `gradle/libs.versions.toml` 中的版本号正确：
```toml
playServicesMaps = "18.2.0"
playServicesLocation = "21.1.0"
mapsCompose = "4.3.3"
```

4. **使用国内镜像（可选）**
在 `build.gradle` 中添加：
```gradle
allprojects {
    repositories {
        maven { url 'https://maven.aliyun.com/repository/google' }
        maven { url 'https://maven.aliyun.com/repository/public' }
        google()
        mavenCentral()
    }
}
```

---

### 问题 3: "SDK location not found"

**错误信息：**
```
SDK location not found. Define location with sdk.dir in the local.properties file
```

**原因：** Android SDK 路径未配置

**解决方案：**

创建 `local.properties` 文件：

#### macOS/Linux
```properties
sdk.dir=/Users/YOUR_USERNAME/Library/Android/sdk
```

#### Windows
```properties
sdk.dir=C\:\\Users\\YOUR_USERNAME\\AppData\\Local\\Android\\Sdk
```

或在 Android Studio 中：
1. File → Project Structure
2. SDK Location
3. 设置 Android SDK location

---

### 问题 4: "Gradle sync failed"

**错误信息：**
```
Gradle sync failed: ...
```

**解决方案：**

1. **清理 Gradle 缓存**
```bash
# macOS/Linux
rm -rf ~/.gradle/caches/

# Windows
rmdir /s %USERPROFILE%\.gradle\caches
```

2. **重新同步**
```bash
./gradlew clean
./gradlew build --refresh-dependencies
```

3. **检查 Gradle 版本**
确保使用兼容的 Gradle 版本（8.0+）

4. **在 Android Studio 中**
- File → Invalidate Caches / Restart
- 选择 "Invalidate and Restart"

---

### 问题 5: "Compilation failed; see the compiler error output for details"

**错误信息：**
```
Compilation failed; see the compiler error output for details
```

**解决方案：**

1. **查看详细错误**
```bash
./gradlew assembleDebug --stacktrace --info
```

2. **检查 Kotlin 版本**
确保 Kotlin 版本兼容：
```toml
kotlin = "2.0.21"
```

3. **清理并重新构建**
```bash
./gradlew clean build
```

4. **检查代码语法**
使用 IDE 的代码检查功能

---

## 🚀 运行时问题

### 问题 6: 应用闪退

**症状：** 应用启动后立即崩溃

**可能原因和解决方案：**

#### 原因 1: 权限未授予
```kotlin
// 检查 AndroidManifest.xml
<uses-permission android:name="android.permission.INTERNET" />
<uses-permission android:name="android.permission.ACCESS_FINE_LOCATION" />
<uses-permission android:name="android.permission.ACCESS_COARSE_LOCATION" />
```

#### 原因 2: API Key 未配置
检查 `app/build.gradle`:
```gradle
manifestPlaceholders = [MAPS_API_KEY: "YOUR_API_KEY"]
```

#### 原因 3: Google Play Services 未安装
- 在模拟器上：确保使用带 Google APIs 的系统镜像
- 在真机上：更新 Google Play Services

#### 查看崩溃日志
```bash
adb logcat | grep -i "exception\|error"
```

---

### 问题 7: 地图不显示

**症状：** 应用运行但地图区域空白

**解决方案：**

1. **检查 API Key**
- 确保 API Key 有效
- 在 Google Cloud Console 中启用 Maps SDK for Android

2. **检查网络连接**
```bash
adb shell ping google.com
```

3. **检查权限**
确保授予了位置权限

4. **查看日志**
```bash
adb logcat | grep -i "maps\|google"
```

5. **验证 API Key 配置**
```bash
adb shell dumpsys package com.byd.auroramap | grep -i "meta-data"
```

---

### 问题 8: 无法定位

**症状：** 地图显示但无法获取当前位置

**解决方案：**

1. **检查权限**
- 设置 → 应用 → Aurora Map → 权限
- 确保位置权限已授予

2. **检查 GPS**
- 确保设备 GPS 已开启
- 在室外或窗边测试

3. **检查代码**
```kotlin
// MainActivity.kt
private fun checkLocationPermission() {
    hasLocationPermission = ContextCompat.checkSelfPermission(
        this,
        Manifest.permission.ACCESS_FINE_LOCATION
    ) == PackageManager.PERMISSION_GRANTED
}
```

4. **模拟器设置**
- Extended Controls → Location
- 设置模拟位置

---

## 🔍 功能问题

### 问题 9: 搜索无结果

**症状：** 搜索后没有返回结果

**解决方案：**

1. **检查网络**
```bash
adb shell ping maps.googleapis.com
```

2. **检查 API 配额**
- 访问 Google Cloud Console
- 查看 API 使用情况
- 确保未超出配额

3. **检查搜索关键词**
- 使用更具体的关键词
- 尝试不同的搜索词

4. **查看错误日志**
```bash
adb logcat | grep -i "MapsRepository"
```

5. **验证 API 响应**
在 `MapsRepository.kt` 中添加日志：
```kotlin
Log.d("MapsRepository", "Response: $response")
```

---

### 问题 10: 路线规划失败

**症状：** 点击"路线"按钮后无响应或报错

**解决方案：**

1. **检查起终点**
- 确保起点和终点有效
- 距离不要太远

2. **检查出行方式**
- 某些地区可能不支持特定出行方式
- 尝试切换到"驾车"模式

3. **检查 Directions API**
- 在 Google Cloud Console 中启用
- 检查 API 配额

4. **查看错误信息**
```kotlin
// MapViewModel.kt
uiState.errorMessage?.let { error ->
    Log.e("MapViewModel", "Error: $error")
}
```

---

### 问题 11: 收藏功能异常

**症状：** 收藏后重启应用数据丢失

**解决方案：**

1. **检查存储权限**
应用应该有存储权限（自动授予）

2. **检查 SharedPreferences**
```kotlin
// PreferencesManager.kt
private val prefs: SharedPreferences = 
    context.getSharedPreferences("aurora_map_prefs", Context.MODE_PRIVATE)
```

3. **清除应用数据重试**
- 设置 → 应用 → Aurora Map
- 存储 → 清除数据

4. **查看日志**
```bash
adb logcat | grep -i "PreferencesManager"
```

---

## ⚡ 性能问题

### 问题 12: 应用卡顿

**症状：** 地图操作不流畅，界面卡顿

**解决方案：**

1. **减少标记数量**
```kotlin
// 限制显示的标记
val displayedMarkers = searchResults.take(50)
```

2. **优化图片加载**
- 使用适当的图片尺寸
- 启用图片缓存

3. **检查内存使用**
```bash
adb shell dumpsys meminfo com.byd.auroramap
```

4. **启用硬件加速**
```xml
<!-- AndroidManifest.xml -->
<application
    android:hardwareAccelerated="true">
```

---

### 问题 13: 内存占用过高

**症状：** 应用内存占用持续增长

**解决方案：**

1. **检查内存泄漏**
使用 Android Studio Profiler

2. **及时释放资源**
```kotlin
override fun onCleared() {
    super.onCleared()
    // 清理资源
}
```

3. **优化图片缓存**
```kotlin
// 使用 LruCache
private val cache = LruCache<String, Bitmap>(cacheSize)
```

---

### 问题 14: 网络请求慢

**症状：** 搜索和路线规划响应缓慢

**解决方案：**

1. **检查网络速度**
```bash
adb shell ping -c 5 maps.googleapis.com
```

2. **启用缓存**
```kotlin
// 缓存搜索结果
private val searchCache = LruCache<String, List<PlaceInfo>>(20)
```

3. **优化请求**
- 减少不必要的 API 调用
- 使用批量请求

4. **设置超时**
```kotlin
connection.connectTimeout = 10000
connection.readTimeout = 10000
```

---

## 🔑 API 问题

### 问题 15: API Key 无效

**错误信息：**
```
API key not valid. Please pass a valid API key.
```

**解决方案：**

1. **验证 API Key**
- 访问 Google Cloud Console
- APIs & Services → Credentials
- 检查 API Key 是否有效

2. **检查 API 限制**
- 确保 API Key 没有 IP 或应用限制
- 或正确配置了限制

3. **重新生成 API Key**
- 创建新的 API Key
- 更新 `app/build.gradle`

4. **检查 API 启用状态**
确保以下 API 已启用：
- Maps SDK for Android
- Places API
- Directions API
- Geocoding API

---

### 问题 16: API 配额超限

**错误信息：**
```
You have exceeded your daily request quota for this API.
```

**解决方案：**

1. **检查配额使用**
- Google Cloud Console
- APIs & Services → Dashboard
- 查看 API 使用情况

2. **增加配额**
- 升级到付费计划
- 或等待配额重置（每日）

3. **优化 API 调用**
- 启用缓存
- 减少不必要的请求
- 批量处理请求

4. **使用备用 API Key**
- 创建多个项目
- 轮换使用不同的 API Key

---

## 🛠️ 调试工具

### Logcat 过滤

```bash
# 查看应用日志
adb logcat | grep "com.byd.auroramap"

# 查看错误
adb logcat *:E

# 查看特定标签
adb logcat -s MapsRepository

# 保存日志到文件
adb logcat > logcat.txt
```

### ADB 命令

```bash
# 安装应用
adb install app/build/outputs/apk/debug/app-debug.apk

# 卸载应用
adb uninstall com.byd.auroramap

# 清除应用数据
adb shell pm clear com.byd.auroramap

# 查看应用信息
adb shell dumpsys package com.byd.auroramap

# 模拟位置
adb shell am start -a android.intent.action.VIEW -d "geo:39.9042,116.4074"
```

### Android Studio 工具

1. **Logcat** - 查看日志
2. **Profiler** - 性能分析
3. **Layout Inspector** - UI 检查
4. **Network Profiler** - 网络请求分析
5. **Database Inspector** - 数据库检查

---

## 📞 获取帮助

### 自助排查流程

1. ✅ 查看错误信息
2. ✅ 搜索本文档
3. ✅ 查看日志
4. ✅ 检查配置
5. ✅ 尝试解决方案
6. ✅ 清理重新构建

### 报告问题

如果问题仍未解决，请提供：

1. **错误信息**
   - 完整的错误日志
   - 截图

2. **环境信息**
   - Android 版本
   - 设备型号
   - 应用版本

3. **重现步骤**
   - 详细的操作步骤
   - 预期结果
   - 实际结果

4. **已尝试的解决方案**
   - 列出已尝试的方法
   - 结果如何

---

## 📚 相关文档

- [快速开始](QUICK_START.md)
- [使用指南](USAGE_GUIDE.md)
- [开发文档](DEVELOPMENT.md)
- [编译说明](BUILD_INSTRUCTIONS.md)

---

## 🔄 常见解决方案总结

### 万能解决方案

遇到问题时，按顺序尝试：

```bash
# 1. 清理项目
./gradlew clean

# 2. 刷新依赖
./gradlew --refresh-dependencies

# 3. 重新构建
./gradlew build

# 4. 清理 Gradle 缓存
rm -rf ~/.gradle/caches/

# 5. 在 Android Studio 中
# File → Invalidate Caches / Restart
```

### 快速检查清单

- [ ] Java 已安装并配置
- [ ] Android SDK 已配置
- [ ] 网络连接正常
- [ ] API Key 有效
- [ ] 权限已授予
- [ ] Google Play Services 已安装
- [ ] 依赖版本正确
- [ ] 代码无语法错误

---

**最后更新**: 2024-11-16

**提示**: 大多数问题都可以通过清理项目和重新构建解决！
