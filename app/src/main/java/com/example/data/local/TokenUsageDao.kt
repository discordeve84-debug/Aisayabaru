package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface TokenUsageDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUsage(entry: TokenUsageEntity): Long

    @Query("SELECT COALESCE(SUM(totalTokens), 0) FROM token_usage WHERE timestamp >= :startMs AND timestamp < :endMs")
    fun observeTotalTokensInRange(startMs: Long, endMs: Long): Flow<Long>

    @Query("SELECT COALESCE(SUM(totalTokens), 0) FROM token_usage WHERE timestamp >= :startMs AND timestamp < :endMs")
    suspend fun getTotalTokensInRange(startMs: Long, endMs: Long): Long

    @Query("SELECT * FROM token_usage WHERE timestamp >= :startMs AND timestamp < :endMs ORDER BY timestamp ASC")
    fun observeUsageInRange(startMs: Long, endMs: Long): Flow<List<TokenUsageEntity>>

    @Query("SELECT * FROM token_usage ORDER BY timestamp ASC")
    fun observeAllUsage(): Flow<List<TokenUsageEntity>>
}
