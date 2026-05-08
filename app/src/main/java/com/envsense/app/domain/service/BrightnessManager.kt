package com.envsense.app.domain.service

import android.content.Context
import android.provider.Settings
import android.view.WindowManager
import com.envsense.app.domain.model.BrightnessMode
import com.envsense.app.domain.model.BrightnessSettings
import com.envsense.app.domain.model.EnvironmentState
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BrightnessManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val _brightnessSettings = MutableStateFlow(BrightnessSettings())
    val brightnessSettings: StateFlow<BrightnessSettings> = _brightnessSettings.asStateFlow()

    private val _currentBrightness = MutableStateFlow(0.5f)
    val currentBrightness: StateFlow<Float> = _currentBrightness.asStateFlow()

    private val _brightnessMode = MutableStateFlow(BrightnessMode.INDOOR)
    val brightnessMode: StateFlow<BrightnessMode> = _brightnessMode.asStateFlow()

    fun updateSettings(settings: BrightnessSettings) {
        _brightnessSettings.value = settings
    }

    fun setAutoBrightnessEnabled(enabled: Boolean) {
        _brightnessSettings.value = _brightnessSettings.value.copy(
            autoBrightnessEnabled = enabled
        )
    }

    fun adjustBrightnessForEnvironment(environmentState: EnvironmentState, lightLevel: Float) {
        if (!_brightnessSettings.value.autoBrightnessEnabled) return

        val currentHour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
        val isNightModeTime = currentHour >= _brightnessSettings.value.nightModeStartHour ||
                currentHour < _brightnessSettings.value.nightModeEndHour

        when {
            environmentState == EnvironmentState.OUTDOOR_DAY || environmentState == EnvironmentState.OUTDOOR_NIGHT -> {
                _brightnessMode.value = BrightnessMode.OUTDOOR
                val targetBrightness = calculateBrightness(
                    lightLevel,
                    _brightnessSettings.value.outdoorBrightnessMin,
                    _brightnessSettings.value.outdoorBrightnessMax
                )
                setScreenBrightness(targetBrightness)
            }
            isNightModeTime && _brightnessSettings.value.nightModeEnabled -> {
                _brightnessMode.value = BrightnessMode.NIGHT
                val targetBrightness = _brightnessSettings.value.indoorBrightnessMin * 0.7f
                setScreenBrightness(targetBrightness)
            }
            else -> {
                _brightnessMode.value = BrightnessMode.INDOOR
                val targetBrightness = calculateBrightness(
                    lightLevel,
                    _brightnessSettings.value.indoorBrightnessMin,
                    _brightnessSettings.value.indoorBrightnessMax
                )
                setScreenBrightness(targetBrightness)
            }
        }
    }

    private fun calculateBrightness(
        lightLevel: Float,
        minBrightness: Float,
        maxBrightness: Float
    ): Float {
        val normalizedLight = (lightLevel.coerceIn(0f, 10000f) / 10000f)
        return minBrightness + (maxBrightness - minBrightness) * normalizedLight
    }

    fun setScreenBrightness(brightness: Float) {
        val clampedBrightness = brightness.coerceIn(0.01f, 1.0f)
        _currentBrightness.value = clampedBrightness
    }

    fun getSystemBrightness(): Float {
        return try {
            val brightness = Settings.System.getInt(
                context.contentResolver,
                Settings.System.SCREEN_BRIGHTNESS
            )
            brightness / 255f
        } catch (e: Settings.SettingNotFoundException) {
            0.5f
        }
    }

    fun isAutoBrightnessEnabled(): Boolean {
        return try {
            Settings.System.getInt(
                context.contentResolver,
                Settings.System.SCREEN_BRIGHTNESS_MODE
            ) == Settings.System.SCREEN_BRIGHTNESS_MODE_AUTOMATIC
        } catch (e: Settings.SettingNotFoundException) {
            false
        }
    }
}
