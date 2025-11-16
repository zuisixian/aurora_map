# Aurora Map - 编译说明

## ⚠️ 编译前准备

### 1. 环境要求

#### Java环境
项目需要 **JDK 11** 或更高版本。

**检查Java版本：**
```bash
java -version
```

**如果没有安装Java，请安装：**

**macOS (使用 Homebrew):**
```bash
brew install openjdk@11
```

**或下载安装：**
- 访问 https://adoptium.net/
- 下载 JDK 11 或更高版本
- 安装后配置环境变量

**配置JAVA_HOME (macOS/Linux):**
```bash
# 添加到 ~/.zshrc 或 ~/.bash_profile
export JAVA_HOME=$(/usr/libexec/java_home -v 11)
export PATH=$JAVA_HOME/bin:$PATH
```

**重新加载配置：**
```bash
source ~/.zshrc  # 或 source ~/.bash_profile
```

#### Android SDK
- Android Studio 会自动安装
- 或手动下载 Android SDK

### 2. 使用 Android Studio 编译（推荐）

这是最简单和推荐的方式：

1. **打开项目**
   - 启动 Android Studio
   - File → Open
   - 选择项目目录

2. **同步依赖**
   - Android Studio 会自动提示同步
   - 点击 "Sync Now"
   - 等待依赖下载完成

3. **编译项目**
   - Build → Make Project (Ctrl+F9 / Cmd+F9)
   - 或 Build → Rebuild Project

4. **运行应用**
   - 连接设备或启动模拟器
   - 点击 Run 按钮 (Shift+F10)

### 3. 命令行编译

**前提：已安装并配置好 JDK 11+**

#### 清理项目
```bash
./gradlew clean
```

#### 编译 Debug 版本
```bash
./gradlew assembleDebug
```

#### 编译 Release 版本
```bash
./gradlew assembleRelease
```

#### 安装到设备
```bash
./gradlew installDebug
```

#### 查看所有任务
```bash
./gradlew tasks
```

---

## 🔧 常见编译问题

### 问题 1: "Unable to locate a Java Runtime"

**原因：** 系统找不到 Java 环境

**解决方案：**
1. 安装 JDK 11 或更高版本
2. 配置 JAVA_HOME 环境变量
3. 重启终端或 IDE

**验证：**
```bash
java -version
echo $JAVA_HOME
```

### 问题 2: "SDK location not found"

**原因：** Android SDK 路径未配置

**解决方案：**
创建 `local.properties` 文件：
```properties
sdk.dir=/Users/YOUR_USERNAME/Library/Android/sdk
```

或在 Android Studio 中：
- File → Project Structure → SDK Location
- 设置 Android SDK location

### 问题 3: "Gradle sync failed"

**原因：** 网络问题或依赖下载失败

**解决方案：**
1. 检查网络连接
2. 使用国内镜像（可选）
3. 重试同步：
```bash
./gradlew --refresh-dependencies
```

### 问题 4: "Compilation failed"

**原因：** 代码语法错误或依赖问题

**解决方案：**
1. 查看错误日志
2. 确保所有依赖已下载
3. 清理并重新构建：
```bash
./gradlew clean build
```

### 问题 5: "API key not found"

**原因：** Google Maps API Key 未配置

**解决方案：**
API Key 已在 `app/build.gradle` 中配置：
```gradle
manifestPlaceholders = [MAPS_API_KEY: "prettyboykey"]
```

如需更换，修改此处即可。

---

## 📱 运行应用

### 使用真机

1. **启用开发者选项**
   - 设置 → 关于手机
   - 连续点击"版本号" 7次

2. **开启 USB 调试**
   - 设置 → 开发者选项
   - 开启 "USB 调试"

3. **连接设备**
   - 使用 USB 线连接手机
   - 授权 USB 调试

4. **运行应用**
   ```bash
   ./gradlew installDebug
   ```

### 使用模拟器

1. **创建模拟器**
   - Android Studio → AVD Manager
   - Create Virtual Device
   - 选择设备和系统镜像（推荐 API 29+）

2. **启动模拟器**
   - 在 AVD Manager 中点击启动

3. **运行应用**
   ```bash
   ./gradlew installDebug
   ```

---

## 🎯 验证编译成功

### 检查 APK 文件

编译成功后，APK 文件位于：
```
app/build/outputs/apk/debug/app-debug.apk
```

### 查看编译日志

```bash
./gradlew assembleDebug --info
```

### 运行测试

```bash
./gradlew test
```

---

## 📊 编译输出

### Debug 版本
- 位置: `app/build/outputs/apk/debug/`
- 文件: `app-debug.apk`
- 大小: 约 15-20 MB

### Release 版本
- 位置: `app/build/outputs/apk/release/`
- 文件: `app-release-unsigned.apk`
- 需要签名才能安装

---

## 🔐 签名配置（Release）

### 1. 生成密钥库

```bash
keytool -genkey -v -keystore aurora-map.keystore \
  -alias aurora-map -keyalg RSA -keysize 2048 -validity 10000
```

### 2. 配置签名

在 `app/build.gradle` 中添加：
```gradle
android {
    signingConfigs {
        release {
            storeFile file("aurora-map.keystore")
            storePassword "your-password"
            keyAlias "aurora-map"
            keyPassword "your-password"
        }
    }
    
    buildTypes {
        release {
            signingConfig signingConfigs.release
            minifyEnabled true
            proguardFiles getDefaultProguardFile('proguard-android-optimize.txt'), 'proguard-rules.pro'
        }
    }
}
```

### 3. 编译签名版本

```bash
./gradlew assembleRelease
```

---

## 🚀 快速开始（推荐流程）

### 方式 A: Android Studio（最简单）

1. 安装 Android Studio
2. 打开项目
3. 等待 Gradle 同步
4. 点击 Run 按钮

✅ **完成！**

### 方式 B: 命令行

1. 安装 JDK 11+
2. 配置环境变量
3. 运行命令：
```bash
./gradlew assembleDebug
./gradlew installDebug
```

✅ **完成！**

---

## 📞 获取帮助

### 编译问题排查步骤

1. ✅ 检查 Java 版本
2. ✅ 检查 Android SDK
3. ✅ 检查网络连接
4. ✅ 清理并重新构建
5. ✅ 查看错误日志

### 常用命令

```bash
# 查看 Java 版本
java -version

# 查看 Gradle 版本
./gradlew --version

# 清理项目
./gradlew clean

# 查看依赖
./gradlew dependencies

# 查看任务
./gradlew tasks

# 详细日志
./gradlew assembleDebug --info --stacktrace
```

---

## ✨ 编译成功标志

看到以下输出表示编译成功：

```
BUILD SUCCESSFUL in XXs
XX actionable tasks: XX executed
```

APK 文件生成在：
```
app/build/outputs/apk/debug/app-debug.apk
```

---

## 📝 注意事项

1. **首次编译**可能需要较长时间（下载依赖）
2. **网络连接**必须稳定（下载 Google Maps SDK）
3. **磁盘空间**至少需要 2GB
4. **内存**建议 8GB 以上

---

## 🎊 下一步

编译成功后：
1. 安装到设备
2. 授予位置权限
3. 开始使用应用

查看 [QUICK_START.md](QUICK_START.md) 了解如何使用。

---

**最后更新**: 2024-11-16
