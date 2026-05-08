package com.envsense.app.presentation.navigation

sealed class Screen(val route: String, val title: String) {
    object Home : Screen("home", "主页")
    object Brightness : Screen("brightness", "亮度")
    object Habits : Screen("habits", "习惯")
    object Settings : Screen("settings", "设置")
}
