package com.envsense.app.domain.model

enum class EnvironmentState {
    INDOOR_BRIGHT,
    INDOOR_DIM,
    OUTDOOR_DAY,
    OUTDOOR_NIGHT,
    IN_VEHICLE,
    RESTING,
    UNKNOWN
}

data class EnvironmentInfo(
    val state: EnvironmentState = EnvironmentState.UNKNOWN,
    val lightLevel: Float = 0f,
    val motionState: MotionState = MotionState.UNKNOWN,
    val timestamp: Long = System.currentTimeMillis(),
    val confidence: Float = 0f
)

enum class MotionState {
    STATIONARY,
    WALKING,
    RUNNING,
    IN_VEHICLE,
    UNKNOWN
}
