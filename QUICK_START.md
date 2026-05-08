# EnvSense - 快速开始指南

## 📱 环境感知智能助手

一个智能 Android 应用，通过分析手机传感器数据，自动推断用户所处环境状态，实现智能屏幕亮度调节和日常生活习惯记录。

---

## 🚀 快速开始

### 第一步：获取项目代码

项目已保存在 `/workspace/EnvSense/` 目录

### 第二步：配置开发环境

#### 必需工具

1. **Java Development Kit (JDK) 17+**
   - 下载地址：https://adoptium.net/
   - 安装后设置 JAVA_HOME 环境变量

2. **Android SDK**
   - 下载 Android Studio：https://developer.android.com/studio
   - 或单独下载 Command Line Tools：https://developer.android.com/studio#command-line-tools-only

3. **Gradle 8.2+**（可选，如果使用 wrapper）

#### 环境变量配置

```bash
# 在 ~/.bashrc 或 ~/.zshrc 中添加：

export JAVA_HOME=/path/to/jdk17
export ANDROID_HOME=/path/to/android/sdk
export PATH=$PATH:$ANDROID_HOME/platform-tools:$ANDROID_HOME/cmdline-tools/latest/bin
```

### 第三步：下载 Android SDK 组件

使用 sdkmanager 下载必要的组件：

```bash
# 设置 cmdline-tools 的路径
export PATH=$PATH:$ANDROID_HOME/cmdline-tools/latest/bin

# 接受许可证
yes | sdkmanager --licenses

# 安装必要的 SDK 组件
sdkmanager "platforms;android-34"
sdkmanager "build-tools;34.0.0"
```

### 第四步：构建项目

```bash
cd /workspace/EnvSense

# 给构建脚本添加执行权限
chmod +x build.sh

# 运行构建脚本
./build.sh

# 或者直接使用 Gradle：
gradle assembleDebug
```

### 第五步：运行应用

构建成功后，APK 文件位于：
```
app/build/outputs/apk/debug/app-debug.apk
```

将 APK 文件传输到 Android 手机并安装即可。

---

## 📖 功能使用说明

### 主页界面

- **当前环境状态卡片**：显示应用推断出的当前环境（室内/户外/乘车等）
- **光线强度**：实时显示环境光强度（lux）
- **置信度**：环境判断的准确度
- **监测控制开关**：开启/关闭习惯记录功能
- **今日概览**：显示今日使用时长和环境分布
- **传感器状态**：显示手机支持的传感器

### 亮度调节界面

- **当前亮度**：显示当前屏幕亮度百分比
- **亮度模式**：室内/户外/夜间模式自动切换
- **自动亮度开关**：启用/禁用自动调节
- **模式设置**：
  - 室内模式：最低和最高亮度设置
  - 户外模式：适合强光环境
  - 夜间模式：护眼模式，可设置时段

### 习惯分析界面

- **习惯摘要**：平均每日使用时长、活跃天数、睡眠规律
- **周趋势图**：本周每天的使用时长
- **环境偏好**：分析你最常处的环境

### 设置界面

- **清除数据**：删除所有使用记录
- **隐私说明**：确认数据仅本地存储
- **关于应用**：版本信息和使用说明

---

## 🔧 自定义配置

### 修改环境推断阈值

编辑 `SensorDataCollector.kt` 中的阈值：

```kotlin
// 光线强度阈值（lux）
const val INDOOR_BRIGHT_THRESHOLD = 50
const val INDOOR_DIM_THRESHOLD = 50
const val OUTDOOR_THRESHOLD = 1000

// 运动检测阈值
const val STATIONARY_THRESHOLD = 0.5f
const val WALKING_THRESHOLD = 2.0f
```

### 修改亮度调节曲线

编辑 `BrightnessSettings.kt` 中的默认值：

```kotlin
data class BrightnessSettings(
    val indoorBrightnessMin: Float = 0.3f,  // 室内最低亮度
    val indoorBrightnessMax: Float = 0.7f,  // 室内最高亮度
    val outdoorBrightnessMin: Float = 0.6f,
    val outdoorBrightnessMax: Float = 1.0f,
    // ...
)
```

---

## 🐛 常见问题

### Q1: 构建失败，提示 "SDK not found"

确保设置了 ANDROID_HOME 环境变量，并下载了必要的 SDK 组件。

### Q2: 应用启动后立即崩溃

检查手机是否支持所需传感器（光线传感器和加速度计）。可以在主页查看传感器状态。

### Q3: 环境状态不准确

这是正常现象。应用的环境推断基于多个因素综合判断，在某些场景下可能不够准确。可以查看置信度了解判断的可靠程度。

### Q4: 亮度调节不生效

- 确保开启了"自动亮度调节"开关
- 检查是否授予了修改系统设置的权限
- 某些手机厂商可能限制了第三方应用的亮度调节权限

---

## 📱 测试建议

### 功能测试场景

1. **室内场景**
   - 在明亮的办公室/客厅
   - 在昏暗的卧室/电影院
   - 观察环境状态变化和亮度调节

2. **户外场景**
   - 从室内走到室外
   - 在阳光下使用手机
   - 测试光线传感器的响应速度

3. **运动场景**
   - 步行时使用手机
   - 乘车时使用手机
   - 静止休息时使用手机

### 数据记录测试

1. 开启"习惯记录"开关
2. 正常使用手机一天
3. 查看"今日概览"中的数据
4. 第二天查看"习惯分析"中的周统计

---

## 🛠️ 开发调试

### 查看实时日志

```bash
# 连接手机后
adb logcat | grep EnvSense

# 或过滤特定标签
adb logcat -s EnvironmentMonitorService
```

### 查看数据库内容

```bash
# 导出数据库
adb shell run-as com.envsense.app cat databases/envsense_database > ./envsense_database.db

# 使用 sqlite3 查看
sqlite3 envsense_database.db
```

### 修改数据库（用于测试）

```bash
# 进入 sqlite3
adb shell
run-as com.envsense.app
sqlite3 databases/envsense_database.db

# 查询数据
sqlite> SELECT * FROM usage_records LIMIT 10;

# 删除所有数据
sqlite> DELETE FROM usage_records;
sqlite> DELETE FROM daily_statistics;
```

---

## 📊 性能优化

如果需要优化应用性能：

1. **降低传感器采样频率**：
   ```kotlin
   SensorManager.SENSOR_DELAY_UI  // 60ms
   SensorManager.SENSOR_DELAY_NORMAL  // 200ms
   ```

2. **减少数据库写入频率**：
   修改 `UsageRepository.kt` 中的记录间隔

3. **优化 UI 渲染**：
   使用 `remember` 和 `derivedStateOf` 避免不必要的重组

---

## 🎯 下一步

- 阅读完整的 `README.md` 了解技术细节
- 查看 `SPEC.md` 了解项目规范
- 探索代码库，尝试自定义功能
- 提交 Issue 或 Pull Request 改进应用

---

## 📞 技术支持

如遇到问题：
1. 查看本文档的"常见问题"部分
2. 检查 GitHub Issues
3. 查看应用日志获取详细错误信息

---

**祝你使用愉快！🎉**
