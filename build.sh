#!/bin/bash

# EnvSense 构建脚本

echo "========================================="
echo "环境感知智能助手 - 构建脚本"
echo "========================================="

# 检查 Java 版本
echo "检查 Java 版本..."
java_version=$(java -version 2>&1 | head -n 1 | cut -d'"' -f2)
echo "当前 Java 版本: $java_version"

# 检查 Gradle
echo "检查 Gradle..."
if command -v gradle &> /dev/null; then
    gradle_version=$(gradle --version | head -n 1 | cut -d' ' -f3)
    echo "Gradle 版本: $gradle_version"
else
    echo "警告: 未找到 Gradle，请确保已安装"
fi

# 检查 Android SDK
echo "检查 Android SDK..."
if [ -z "$ANDROID_HOME" ]; then
    echo "警告: ANDROID_HOME 未设置"
    echo "请设置 ANDROID_HOME 环境变量，例如："
    echo "export ANDROID_HOME=/path/to/android/sdk"
else
    echo "Android SDK: $ANDROID_HOME"

    if [ -d "$ANDROID_HOME/platforms" ]; then
        echo "可用的 Android 平台:"
        ls "$ANDROID_HOME/platforms" | sed 's/^/  - /'
    fi

    if [ -d "$ANDROID_HOME/build-tools" ]; then
        echo "可用的 Build Tools:"
        ls "$ANDROID_HOME/build-tools" | sed 's/^/  - /'
    fi
fi

echo ""
echo "========================================="
echo "开始构建..."
echo "========================================="

# 清理并构建
if [ -f "./gradlew" ]; then
    chmod +x ./gradlew
    ./gradlew clean assembleDebug
else
    echo "错误: gradlew 文件不存在"
    echo "请运行: gradle wrapper"
    exit 1
fi

if [ $? -eq 0 ]; then
    echo ""
    echo "========================================="
    echo "构建成功！"
    echo "APK 文件位置: app/build/outputs/apk/debug/"
    echo "========================================="
else
    echo ""
    echo "========================================="
    echo "构建失败，请检查错误信息"
    echo "========================================="
    exit 1
fi
