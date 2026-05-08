package com.envsense.app.data.local

import androidx.room.*
import com.envsense.app.domain.model.DailyStatistics
import com.envsense.app.domain.model.UsageRecord
import kotlinx.coroutines.flow.Flow

@Dao
interface UsageRecordDao {
    @Insert
    suspend fun insert(record: UsageRecord)

    @Query("SELECT * FROM usage_records WHERE timestamp >= :startTime ORDER BY timestamp DESC")
    fun getRecordsSince(startTime: Long): Flow<List<UsageRecord>>

    @Query("SELECT * FROM usage_records ORDER BY timestamp DESC LIMIT :limit")
    fun getRecentRecords(limit: Int): Flow<List<UsageRecord>>

    @Query("DELETE FROM usage_records WHERE timestamp < :beforeTime")
    suspend fun deleteOldRecords(beforeTime: Long)

    @Query("DELETE FROM usage_records")
    suspend fun deleteAll()
}

@Dao
interface DailyStatisticsDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(statistics: DailyStatistics)

    @Query("SELECT * FROM daily_statistics WHERE date = :date")
    suspend fun getByDate(date: String): DailyStatistics?

    @Query("SELECT * FROM daily_statistics WHERE date = :date")
    fun observeByDate(date: String): Flow<DailyStatistics?>

    @Query("SELECT * FROM daily_statistics ORDER BY date DESC LIMIT :limit")
    fun getRecentStatistics(limit: Int): Flow<List<DailyStatistics>>

    @Query("DELETE FROM daily_statistics")
    suspend fun deleteAll()
}
