package com.envsense.app.data.sensor

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import com.envsense.app.domain.model.EnvironmentInfo
import com.envsense.app.domain.model.EnvironmentState
import com.envsense.app.domain.model.MotionState
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.sqrt

@Singleton
class SensorDataCollector @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val sensorManager: SensorManager =
        context.getSystemService(Context.SENSOR_SERVICE) as SensorManager

    private val lightSensor: Sensor? =
        sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT)

    private val accelerometer: Sensor? =
        sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

    private val gyroscope: Sensor? =
        sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE)

    data class SensorData(
        val lightLevel: Float = 0f,
        val accelerationMagnitude: Float = 0f,
        val rotationMagnitude: Float = 0f
    )

    fun collectSensorData(): Flow<SensorData> = callbackFlow {
        var currentLightLevel = 0f
        var currentAccelerationMagnitude = 0f
        var currentRotationMagnitude = 0f

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                when (event.sensor.type) {
                    Sensor.TYPE_LIGHT -> {
                        currentLightLevel = event.values[0]
                    }
                    Sensor.TYPE_ACCELEROMETER -> {
                        val x = event.values[0]
                        val y = event.values[1]
                        val z = event.values[2]
                        currentAccelerationMagnitude = sqrt(x * x + y * y + z * z)
                    }
                    Sensor.TYPE_GYROSCOPE -> {
                        val x = event.values[0]
                        val y = event.values[1]
                        val z = event.values[2]
                        currentRotationMagnitude = sqrt(x * x + y * y + z * z)
                    }
                }

                trySend(
                    SensorData(
                        lightLevel = currentLightLevel,
                        accelerationMagnitude = currentAccelerationMagnitude,
                        rotationMagnitude = currentRotationMagnitude
                    )
                )
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }

        lightSensor?.let {
            sensorManager.registerListener(
                listener,
                it,
                SensorManager.SENSOR_DELAY_NORMAL
            )
        }

        accelerometer?.let {
            sensorManager.registerListener(
                listener,
                it,
                SensorManager.SENSOR_DELAY_NORMAL
            )
        }

        gyroscope?.let {
            sensorManager.registerListener(
                listener,
                it,
                SensorManager.SENSOR_DELAY_NORMAL
            )
        }

        awaitClose {
            sensorManager.unregisterListener(listener)
        }
    }

    fun inferEnvironmentState(sensorData: SensorData, hourOfDay: Int): EnvironmentState {
        val lightLevel = sensorData.lightLevel
        val motionLevel = sensorData.accelerationMagnitude
        val rotationLevel = sensorData.rotationMagnitude

        val motionState = inferMotionState(motionLevel, rotationLevel)

        val isNightTime = hourOfDay < 6 || hourOfDay >= 22
        val isDayTime = hourOfDay in 7..20

        return when {
            motionState == MotionState.IN_VEHICLE -> EnvironmentState.IN_VEHICLE
            motionState == MotionState.STATIONARY && isNightTime -> EnvironmentState.RESTING
            lightLevel > 1000 && isDayTime && motionState in listOf(MotionState.WALKING, MotionState.STATIONARY) -> EnvironmentState.OUTDOOR_DAY
            lightLevel > 1000 && isNightTime -> EnvironmentState.OUTDOOR_NIGHT
            lightLevel in 50..1000 && isDayTime -> EnvironmentState.INDOOR_BRIGHT
            lightLevel < 50 -> EnvironmentState.INDOOR_DIM
            isNightTime -> EnvironmentState.INDOOR_DIM
            else -> EnvironmentState.INDOOR_BRIGHT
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

    fun hasLightSensor(): Boolean = lightSensor != null
    fun hasAccelerometer(): Boolean = accelerometer != null
}
