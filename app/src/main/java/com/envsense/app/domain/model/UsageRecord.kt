package com.envsense.app.domain.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "usage_records")
data class UsageRecord(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val environmentState: EnvironmentState = EnvironmentState.UNKNOWN,
    val lightLevel: Float = 0f,
    val screenOnTime: Long = 0,
    val motionState: MotionState = MotionState.UNKNOWN
)

@Entity(tableName = "daily_statistics")
data class DailyStatistics(
    @PrimaryKey
    val date: String,
    val totalScreenTime: Long = 0,
    val indoorBrightTime: Long = 0,
    val indoorDimTime: Long = 0,
    val outdoorDayTime: Long = 0,
    val outdoorNightTime: Long = 0,
    val vehicleTime: Long = 0,
    val restingTime: Long = 0,
    val sleepStartTime: Long? = null,
    val sleepEndTime: Long? = null,
    val lastUpdated: Long = System.currentTimeMillis()
)

data class HabitSummary(
    val averageScreenTime: Long = 0,
    val mostCommonEnvironment: EnvironmentState = EnvironmentState.UNKNOWN,
    val typicalSleepStart: String? = null,
    val typicalSleepEnd: String? = null,
    val activeDaysPerWeek: Int = 0
)
