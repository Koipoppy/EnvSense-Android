package com.envsense.app.data.repository

import com.envsense.app.data.local.DailyStatisticsDao
import com.envsense.app.data.local.UsageRecordDao
import com.envsense.app.domain.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UsageRepository @Inject constructor(
    private val usageRecordDao: UsageRecordDao,
    private val dailyStatisticsDao: DailyStatisticsDao
) {
    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    suspend fun recordUsage(environmentInfo: EnvironmentInfo) {
        val record = UsageRecord(
            timestamp = System.currentTimeMillis(),
            environmentState = environmentInfo.state,
            lightLevel = environmentInfo.lightLevel,
            motionState = environmentInfo.motionState
        )
        usageRecordDao.insert(record)

        updateDailyStatistics(environmentInfo)
    }

    private suspend fun updateDailyStatistics(environmentInfo: EnvironmentInfo) {
        val today = dateFormat.format(Date())
        val existingStats = dailyStatisticsDao.getByDate(today)

        val updatedStats = existingStats?.copy(
            totalScreenTime = existingStats.totalScreenTime + 60000,
            lastUpdated = System.currentTimeMillis()
        ) ?: DailyStatistics(
            date = today,
            totalScreenTime = 60000,
            lastUpdated = System.currentTimeMillis()
        )

        val statsWithEnvironment = when (environmentInfo.state) {
            EnvironmentState.INDOOR_BRIGHT -> updatedStats.copy(
                indoorBrightTime = updatedStats.indoorBrightTime + 60000
            )
            EnvironmentState.INDOOR_DIM -> updatedStats.copy(
                indoorDimTime = updatedStats.indoorDimTime + 60000
            )
            EnvironmentState.OUTDOOR_DAY -> updatedStats.copy(
                outdoorDayTime = updatedStats.outdoorDayTime + 60000
            )
            EnvironmentState.OUTDOOR_NIGHT -> updatedStats.copy(
                outdoorNightTime = updatedStats.outdoorNightTime + 60000
            )
            EnvironmentState.IN_VEHICLE -> updatedStats.copy(
                vehicleTime = updatedStats.vehicleTime + 60000
            )
            EnvironmentState.RESTING -> updatedStats.copy(
                restingTime = updatedStats.restingTime + 60000
            )
            else -> updatedStats
        }

        dailyStatisticsDao.insert(statsWithEnvironment)
    }

    fun getRecentRecords(limit: Int = 100): Flow<List<UsageRecord>> {
        return usageRecordDao.getRecentRecords(limit)
    }

    fun getTodayStatistics(): Flow<DailyStatistics?> {
        val today = dateFormat.format(Date())
        return dailyStatisticsDao.observeByDate(today)
    }

    fun getWeeklyStatistics(): Flow<List<DailyStatistics>> {
        return dailyStatisticsDao.getRecentStatistics(7)
    }

    suspend fun clearAllData() {
        usageRecordDao.deleteAll()
        dailyStatisticsDao.deleteAll()
    }

    suspend fun cleanupOldRecords(daysToKeep: Int = 30) {
        val cutoffTime = System.currentTimeMillis() - (daysToKeep * 24 * 60 * 60 * 1000L)
        usageRecordDao.deleteOldRecords(cutoffTime)
    }

    fun getHabitSummary(): Flow<HabitSummary> {
        return dailyStatisticsDao.getRecentStatistics(7).map { weeklyStats ->
            if (weeklyStats.isEmpty()) {
                HabitSummary()
            } else {
                val avgScreenTime = weeklyStats.map { it.totalScreenTime }.average().toLong()
                val mostCommonEnv = weeklyStats
                    .flatMap { listOf(it.indoorBrightTime to EnvironmentState.INDOOR_BRIGHT,
                        it.indoorDimTime to EnvironmentState.INDOOR_DIM,
                        it.outdoorDayTime to EnvironmentState.OUTDOOR_DAY,
                        it.outdoorNightTime to EnvironmentState.OUTDOOR_NIGHT,
                        it.vehicleTime to EnvironmentState.IN_VEHICLE,
                        it.restingTime to EnvironmentState.RESTING) }
                    .maxByOrNull { it.first }?.second ?: EnvironmentState.UNKNOWN

                val sleepRecords = weeklyStats.filter { it.sleepStartTime != null && it.sleepEndTime != null }
                val avgSleepStart = if (sleepRecords.isNotEmpty()) {
                    sleepRecords.mapNotNull { it.sleepStartTime }.average().toLong().let {
                        formatTimeOfDay(it)
                    }
                } else null
                val avgSleepEnd = if (sleepRecords.isNotEmpty()) {
                    sleepRecords.mapNotNull { it.sleepEndTime }.average().toLong().let {
                        formatTimeOfDay(it)
                    }
                } else null

                HabitSummary(
                    averageScreenTime = avgScreenTime,
                    mostCommonEnvironment = mostCommonEnv,
                    typicalSleepStart = avgSleepStart,
                    typicalSleepEnd = avgSleepEnd,
                    activeDaysPerWeek = weeklyStats.count { it.totalScreenTime > 0 }
                )
            }
        }
    }

    private fun formatTimeOfDay(millis: Long): String {
        val calendar = Calendar.getInstance().apply {
            timeInMillis = millis
        }
        val hour = calendar.get(Calendar.HOUR_OF_DAY)
        val minute = calendar.get(Calendar.MINUTE)
        return String.format(Locale.getDefault(), "%02d:%02d", hour, minute)
    }
}
