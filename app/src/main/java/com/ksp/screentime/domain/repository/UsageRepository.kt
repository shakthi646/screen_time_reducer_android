package com.ksp.screentime.domain.repository

import com.ksp.screentime.domain.model.AppUsage
import com.ksp.screentime.domain.model.DailyTotals
import com.ksp.screentime.domain.model.HourBucket
import com.ksp.screentime.domain.model.WeeklyPoint
import kotlinx.coroutines.flow.Flow

interface UsageRepository {
    /** Pulls fresh data from UsageStatsManager and persists into Room. */
    suspend fun syncToday()

    /** Today's aggregated dashboard view. */
    fun observeToday(): Flow<DailyTotals>

    fun observeWeekly(): Flow<List<WeeklyPoint>>

    fun observeHourly(): Flow<List<HourBucket>>

    fun observeTopApps(limit: Int = 5): Flow<List<AppUsage>>

    suspend fun usageForApp(packageName: String): Long
}
