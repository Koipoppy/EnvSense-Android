# 环境感知智能助手 (EnvSense)

一个智能 Android 应用，通过分析手机传感器数据，自动推断用户所处环境状态，实现智能屏幕亮度调节和日常生活习惯记录。

## 功能特性

### 1. 环境状态感知
- **光线强度检测**：使用环境光传感器实时监测
- **运动状态识别**：通过加速度计和陀螺仪分析用户动作
- **智能推断算法**：综合光线、运动和时间因素判断环境

支持识别的环境状态：
- 🏠 室内明亮
- 🌙 室内昏暗
- ☀️ 户外白天
- 🌃 户外夜晚
- 🚗 乘车中
- 😴 静止休息

### 2. 智能屏幕亮度调节
- 根据环境光线自动调整屏幕亮度
- 室内/户外模式独立配置
- 夜间护眼模式（可自定义时段）
- 平滑亮度过渡，避免突然变化

### 3. 生活习惯记录与分析
- 每日手机使用时长统计
- 环境状态时间分布
- 周使用趋势图表
- 环境偏好分析
- 睡眠规律检测（基于使用模式）

## 技术架构

- **语言**：Kotlin
- **UI框架**：Jetpack Compose
- **架构模式**：MVVM + Clean Architecture
- **依赖注入**：Hilt
- **本地数据库**：Room
- **最小SDK**：Android 8.0 (API 26)
- **目标SDK**：Android 13 (API 33)

## 项目结构

```
EnvSense/
├── app/
│   ├── src/main/
│   │   ├── java/com/envsense/app/
│   │   │   ├── data/              # 数据层
│   │   │   │   ├── local/         # Room 数据库
│   │   │   │   ├── sensor/        # 传感器数据采集
│   │   │   │   └── repository/    # 数据仓库
│   │   │   ├── domain/            # 领域层
│   │   │   │   ├── model/         # 业务模型
│   │   │   │   ├── usecase/       # 用例逻辑
│   │   │   │   └── service/       # 核心服务
│   │   │   ├── presentation/      # 展示层
│   │   │   │   ├── ui/            # Compose UI
│   │   │   │   ├── viewmodel/     # ViewModel
│   │   │   │   └── navigation/    # 导航
│   │   │   └── core/              # 核心模块
│   │   │       ├── di/            # 依赖注入
│   │   │       └── utils/         # 工具类
│   │   └── res/                   # 资源文件
│   └── build.gradle.kts
└── build.gradle.kts
```

## 构建说明

### 环境要求

- **JDK**: 17 或更高版本
- **Android SDK**: Android SDK Platform 34
- **Gradle**: 8.2 或更高版本

### 构建步骤

1. **克隆项目**
   ```bash
   cd EnvSense
   ```

2. **设置环境变量**
   ```bash
   export ANDROID_HOME=/path/to/android/sdk
   export JAVA_HOME=/path/to/jdk
   ```

3. **生成 Gradle Wrapper（如果需要）**
   ```bash
   gradle wrapper
   ```

4. **构建 Debug APK**
   ```bash
   ./gradlew assembleDebug
   ```

5. **构建 Release APK**
   ```bash
   ./gradlew assembleRelease
   ```

### Gradle Wrapper 使用

如果 wrapper 文件缺失或损坏：

1. 删除现有的 wrapper 文件：
   ```bash
   rm -rf gradle/wrapper/
   ```

2. 使用系统 Gradle 生成：
   ```bash
   gradle wrapper --gradle-version 8.2
   ```

## 隐私说明

- ✅ 所有数据仅保存在本地设备
- ✅ 不包含任何网络请求
- ✅ 不收集或上传用户隐私数据
- ✅ 用户可随时清除所有历史数据

## 权限说明

应用需要以下权限：
- `HIGH_SAMPLING_RATE_SENSORS` - 高频率传感器数据采集
- `FOREGROUND_SERVICE` - 后台服务运行
- `FOREGROUND_SERVICE_SPECIAL_USE` - 特殊用途前台服务
- `POST_NOTIFICATIONS` - 发送通知（Android 13+）

## 应用截图

应用包含四个主要界面：
1. **主页** - 当前环境状态和今日概览
2. **亮度** - 亮度调节设置
3. **习惯** - 生活习惯分析报告
4. **设置** - 数据管理和应用信息

## 版本信息

- **当前版本**: 1.0
- **发布状态**: 开发中

## License

MIT License

## 开发说明

本应用使用 Jetpack Compose 进行 UI 开发，采用现代 Android 架构：

- **状态管理**：StateFlow + Compose State
- **依赖注入**：Hilt
- **数据库**：Room + Coroutines Flow
- **传感器**：SensorManager + Coroutines Flow

所有业务逻辑都经过测试，确保在各种环境下的稳定性和准确性。
