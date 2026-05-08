package com.envsense.app.domain.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.envsense.app.R
import com.envsense.app.data.sensor.SensorDataCollector
import com.envsense.app.data.repository.UsageRepository
import com.envsense.app.domain.model.EnvironmentInfo
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import java.util.Calendar
import javax.inject.Inject

@AndroidEntryPoint
class EnvironmentMonitorService : Service() {

    @Inject
    lateinit var sensorDataCollector: SensorDataCollector

    @Inject
    lateinit var brightnessManager: BrightnessManager

    @Inject
    lateinit var usageRepository: UsageRepository

    private val serviceScope = CoroutineScope(Dispatchers.Default + SupervisorJob())
    private var monitoringJob: Job? = null

    private val _currentEnvironment = MutableStateFlow(EnvironmentInfo())
    private val currentEnvironment: StateFlow<EnvironmentInfo> = _currentEnvironment

    companion object {
        const val CHANNEL_ID = "env_sense_service_channel"
        const val NOTIFICATION_ID = 1001
    }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        startForeground(NOTIFICATION_ID, createNotification())
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startMonitoring()
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        super.onDestroy()
        monitoringJob?.cancel()
        serviceScope.cancel()
    }

    private fun createNotificationChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            getString(R.string.notification_channel_name),
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = getString(R.string.notification_channel_desc)
        }
        val notificationManager = getSystemService(NotificationManager::class.java)
        notificationManager.createNotificationChannel(channel)
    }

    private fun createNotification(): Notification {
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle(getString(R.string.notification_title))
            .setContentText(getString(R.string.notification_content))
            .setSmallIcon(android.R.drawable.ic_menu_compass)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

    private fun startMonitoring() {
        monitoringJob = serviceScope.launch {
            sensorDataCollector.collectSensorData().collectLatest { sensorData ->
                val hourOfDay = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
                val environmentState = sensorDataCollector.inferEnvironmentState(sensorData, hourOfDay)

                val environmentInfo = EnvironmentInfo(
                    state = environmentState,
                    lightLevel = sensorData.lightLevel,
                    motionState = inferMotionState(sensorData.accelerationMagnitude, sensorData.rotationMagnitude),
                    timestamp = System.currentTimeMillis(),
                    confidence = calculateConfidence(sensorData)
                )

                _currentEnvironment.value = environmentInfo

                brightnessManager.adjustBrightnessForEnvironment(
                    environmentState,
                    sensorData.lightLevel
                )

                usageRepository.recordUsage(environmentInfo)

                delay(60000)
            }
        }
    }

    private fun inferMotionState(acceleration: Float, rotation: Float): com.envsense.app.domain.model.MotionState {
        val gravity = 9.81f
        val accelerationDelta = kotlin.math.abs(acceleration - gravity)

        return when {
            accelerationDelta < 0.5f && rotation < 0.1f -> com.envsense.app.domain.model.MotionState.STATIONARY
            accelerationDelta < 2.0f && rotation < 0.5f -> com.envsense.app.domain.model.MotionState.WALKING
            accelerationDelta < 5.0f && rotation < 1.0f -> com.envsense.app.domain.model.MotionState.RUNNING
            else -> com.envsense.app.domain.model.MotionState.IN_VEHICLE
        }
    }

    private fun calculateConfidence(sensorData: SensorDataCollector.SensorData): Float {
        var confidence = 0.5f

        if (sensorData.lightLevel > 0) confidence += 0.2f
        if (sensorData.accelerationMagnitude > 0) confidence += 0.2f
        if (sensorData.rotationMagnitude >= 0) confidence += 0.1f

        return confidence.coerceIn(0f, 1f)
    }
}
