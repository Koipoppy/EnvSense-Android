package com.envsense.app.core.di

import android.content.Context
import androidx.room.Room
import com.envsense.app.data.local.DailyStatisticsDao
import com.envsense.app.data.local.EnvSenseDatabase
import com.envsense.app.data.local.UsageRecordDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context
    ): EnvSenseDatabase {
        return Room.databaseBuilder(
            context,
            EnvSenseDatabase::class.java,
            "envsense_database"
        ).build()
    }

    @Provides
    @Singleton
    fun provideUsageRecordDao(database: EnvSenseDatabase): UsageRecordDao {
        return database.usageRecordDao()
    }

    @Provides
    @Singleton
    fun provideDailyStatisticsDao(database: EnvSenseDatabase): DailyStatisticsDao {
        return database.dailyStatisticsDao()
    }
}
