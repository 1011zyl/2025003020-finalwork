package com.example.focustimer.data.repository

import com.example.focustimer.data.dao.CategoryDao
import com.example.focustimer.data.dao.CategoryStat
import com.example.focustimer.data.dao.FocusSessionDao
import com.example.focustimer.data.entity.CategoryEntity
import com.example.focustimer.data.entity.FocusSessionEntity
import com.example.focustimer.data.network.NetworkDataSource
import com.example.focustimer.data.network.dto.FallbackQuote
import com.example.focustimer.data.network.dto.QuoteDto
import kotlinx.coroutines.flow.Flow

/**
 * 专注仓库 - 隔离本地数据库和网络数据访问
 * ViewModel通过此仓库访问所有数据,不直接调用DAO或API
 */
class FocusRepository(
    private val sessionDao: FocusSessionDao,
    private val categoryDao: CategoryDao
) {
    // ==================== 专注记录相关 ====================

    val allSessions: Flow<List<FocusSessionEntity>> = sessionDao.getAllSessions()

    fun searchSessions(keyword: String): Flow<List<FocusSessionEntity>> =
        sessionDao.searchSessions(keyword)

    fun getSessionsByCategory(category: String): Flow<List<FocusSessionEntity>> =
        sessionDao.getSessionsByCategory(category)

    val totalSessionCount: Flow<Int> = sessionDao.getTotalSessionCount()

    val totalFocusSeconds: Flow<Long> = sessionDao.getTotalFocusSeconds()

    fun getSessionCountSince(startTime: Long): Flow<Int> =
        sessionDao.getSessionCountSince(startTime)

    suspend fun getSessionCountBetween(startTime: Long, endTime: Long): Int =
        sessionDao.getSessionCountBetween(startTime, endTime)

    val categoryStatistics: Flow<List<CategoryStat>> = sessionDao.getCategoryStatistics()

    suspend fun getSessionById(id: Long): FocusSessionEntity? = sessionDao.getSessionById(id)

    suspend fun addSession(session: FocusSessionEntity): Long = sessionDao.insertSession(session)

    suspend fun updateSession(session: FocusSessionEntity) = sessionDao.updateSession(session)

    suspend fun deleteSession(session: FocusSessionEntity) = sessionDao.deleteSession(session)

    suspend fun deleteSessionById(id: Long) = sessionDao.deleteSessionById(id)

    suspend fun clearAllSessions() = sessionDao.clearAllSessions()

    // ==================== 分类相关 ====================

    val allCategories: Flow<List<CategoryEntity>> = categoryDao.getAllCategories()

    suspend fun addCategory(category: CategoryEntity): Long = categoryDao.insertCategory(category)

    suspend fun updateCategory(category: CategoryEntity) = categoryDao.updateCategory(category)

    suspend fun deleteCategory(category: CategoryEntity) = categoryDao.deleteCategory(category)

    // ==================== 网络相关 ====================

    /**
     * 从网络获取随机名言 - 失败时返回fallback
     * 使用Result包装,调用方可以通过Result.isSuccess/failure判断
     */
    suspend fun fetchRandomQuote(): Result<FallbackQuote> {
        return runCatching {
            val dto: QuoteDto = NetworkDataSource.quoteApiService.getRandomQuote()
            NetworkDataSource.toFallbackQuote(dto)
        }.recoverCatching {
            // 网络失败时随机返回一个本地fallback
            NetworkDataSource.fallbackQuotes.random()
        }
    }

    /**
     * 根据标签获取名言
     */
    suspend fun fetchQuoteByTag(tag: String): Result<FallbackQuote> {
        return runCatching {
            val dto: QuoteDto = NetworkDataSource.quoteApiService.getQuoteByTag(tag)
            NetworkDataSource.toFallbackQuote(dto)
        }.recoverCatching {
            NetworkDataSource.fallbackQuotes.random()
        }
    }
}
