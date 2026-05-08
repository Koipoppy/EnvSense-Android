package com.envsense.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.envsense.app.domain.model.DailyStatistics
import com.envsense.app.domain.model.UsageRecord

@Database(
    entities = [UsageRecord::class, DailyStatistics::class],
    version = 1,
    exportSchema = false
)
abstract class EnvSenseDatabase : RoomDatabase() {
    abstract fun usageRecordDao(): UsageRecordDao
    abstract fun dailyStatisticsDao(): DailyStatisticsDao
}
