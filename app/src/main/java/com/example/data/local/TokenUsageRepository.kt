package com.example.data.local

import kotlinx.coroutines.flow.Flow

class TokenUsageRepository(private val dao: TokenUsageDao) {

    suspend fun recordUsage(
        model: String,
        promptTokens: Int,
        completionTokens: Int,
        totalTokens: Int,
        isEstimated: Boolean,
        timestampMs: Long = System.currentTimeMillis(),
    ) {
        val safePrompt = promptTokens.coerceAtLeast(0)
        val safeCompletion = completionTokens.coerceAtLeast(0)
        val safeTotal = totalTokens.coerceAtLeast(0)
        dao.insertUsage(
            TokenUsageEntity(
                timestamp = timestampMs,
                model = model,
                promptTokens = safePrompt,
                completionTokens = safeCompletion,
                totalTokens = safeTotal,
                isEstimated = isEstimated,
            ),
        )
    }

    fun observeTotalTokensInRange(startMs: Long, endMs: Long): Flow<Long> =
        dao.observeTotalTokensInRange(startMs, endMs)

    suspend fun getTotalTokensInRange(startMs: Long, endMs: Long): Long =
        dao.getTotalTokensInRange(startMs, endMs)

    fun observeUsageInRange(startMs: Long, endMs: Long): Flow<List<TokenUsageEntity>> =
        dao.observeUsageInRange(startMs, endMs)

    fun observeAllUsage(): Flow<List<TokenUsageEntity>> = dao.observeAllUsage()
}
