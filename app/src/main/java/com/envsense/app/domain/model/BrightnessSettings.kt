package com.envsense.app.domain.model

data class BrightnessSettings(
    val autoBrightnessEnabled: Boolean = true,
    val indoorBrightnessMin: Float = 0.3f,
    val indoorBrightnessMax: Float = 0.7f,
    val outdoorBrightnessMin: Float = 0.6f,
    val outdoorBrightnessMax: Float = 1.0f,
    val nightModeEnabled: Boolean = true,
    val nightModeStartHour: Int = 22,
    val nightModeEndHour: Int = 7,
    val brightnessTransitionDuration: Long = 500L
)

data class CurrentBrightness(
    val level: Float = 0.5f,
    val isAutoMode: Boolean = true,
    val mode: BrightnessMode = BrightnessMode.INDOOR
)

enum class BrightnessMode {
    INDOOR,
    OUTDOOR,
    NIGHT
}
