package com.envsense.app.presentation.viewmodel

import android.app.Application
import android.content.Intent
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.envsense.app.data.repository.UsageRepository
import com.envsense.app.data.sensor.SensorDataCollector
import com.envsense.app.domain.model.*
import com.envsense.app.domain.service.BrightnessManager
import com.envsense.app.domain.service.EnvironmentMonitorService
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    application: Application,
    private val brightnessManager: BrightnessManager,
    private val usageRepository: UsageRepository,
    private val sensorDataCollector: SensorDataCollector
) : AndroidViewModel(application) {

    private val _isMonitoring = MutableStateFlow(false)
    val isMonitoring: StateFlow<Boolean> = _isMonitoring.asStateFlow()

    private val _currentEnvironment = MutableStateFlow(EnvironmentInfo())
    val currentEnvironment: StateFlow<EnvironmentInfo> = _currentEnvironment.asStateFlow()

    val brightnessSettings: StateFlow<BrightnessSettings> = brightnessManager.brightnessSettings
    val currentBrightness: StateFlow<Float> = brightnessManager.currentBrightness
    val brightnessMode: StateFlow<BrightnessMode> = brightnessManager.brightnessMode

    val todayStatistics: StateFlow<DailyStatistics?> = usageRepository.getTodayStatistics()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val weeklyStatistics: StateFlow<List<DailyStatistics>> = usageRepository.getWeeklyStatistics()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recentRecords: StateFlow<List<UsageRecord>> = usageRepository.getRecentRecords(50)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val habitSummary: StateFlow<HabitSummary> = usageRepository.getHabitSummary()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), HabitSummary())

    init {
        startSensorCollection()
    }

    private fun startSensorCollection() {
        viewModelScope.launch {
            sensorDataCollector.collectSensorData().collect { sensorData ->
                val hourOfDay = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
                val envState = sensorDataCollector.inferEnvironmentState(sensorData, hourOfDay)
                val motionState = inferMotionState(sensorData.accelerationMagnitude, sensorData.rotationMagnitude)

                _currentEnvironment.value = EnvironmentInfo(
                    state = envState,
                    lightLevel = sensorData.lightLevel,
                    motionState = motionState,
                    timestamp = System.currentTimeMillis(),
                    confidence = calculateConfidence(sensorData)
                )

                brightnessManager.adjustBrightnessForEnvironment(envState, sensorData.lightLevel)

                if (_isMonitoring.value) {
                    usageRepository.recordUsage(_currentEnvironment.value)
                }
            }
        }
    }

    fun startMonitoring() {
        val intent = Intent(getApplication(), EnvironmentMonitorService::class.java)
        getApplication<Application>().startForegroundService(intent)
        _isMonitoring.value = true
    }

    fun stopMonitoring() {
        val intent = Intent(getApplication(), EnvironmentMonitorService::class.java)
        getApplication<Application>().stopService(intent)
        _isMonitoring.value = false
    }

    fun setAutoBrightnessEnabled(enabled: Boolean) {
        brightnessManager.setAutoBrightnessEnabled(enabled)
    }

    fun updateBrightnessSettings(settings: BrightnessSettings) {
        brightnessManager.updateSettings(settings)
    }

    fun setManualBrightness(brightness: Float) {
        brightnessManager.setScreenBrightness(brightness)
    }

    fun clearAllData() {
        viewModelScope.launch {
            usageRepository.clearAllData()
        }
    }

    private fun inferMotionState(acceleration: Float, rotation: Float): MotionState {
        val gravity = 9.81f
        val accelerationDelta = kotlin.math.abs(acceleration - gravity)

        return when {
            accelerationDelta < 0.5f && rotation < 0.1f -> MotionState.STATIONARY
            accelerationDelta < 2.0f && rotation < 0.5f -> MotionState.WALKING
            accelerationDelta < 5.0f && rotation < 1.0f -> MotionState.RUNNING
            else -> MotionState.IN_VEHICLE
        }
    }

    private fun calculateConfidence(sensorData: SensorDataCollector.SensorData): Float {
        var confidence = 0.5f
        if (sensorData.lightLevel > 0) confidence += 0.2f
        if (sensorData.accelerationMagnitude > 0) confidence += 0.2f
        if (sensorData.rotationMagnitude >= 0) confidence += 0.1f
        return confidence.coerceIn(0f, 1f)
    }

    val hasLightSensor: Boolean
        get() = sensorDataCollector.hasLightSensor()

    val hasAccelerometer: Boolean
        get() = sensorDataCollector.hasAccelerometer()
}
