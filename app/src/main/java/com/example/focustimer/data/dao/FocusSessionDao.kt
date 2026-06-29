package com.example.focustimer.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.focustimer.data.entity.FocusSessionEntity
import kotlinx.coroutines.flow.Flow

/**
 * 专注记录DAO - 提供所有与专注记录相关的数据库操作
 */
@Dao
interface FocusSessionDao {

    @Query("SELECT * FROM focus_sessions ORDER BY completed_at DESC")
    fun getAllSessions(): Flow<List<FocusSessionEntity>>

    @Query("SELECT * FROM focus_sessions WHERE id = :id")
    suspend fun getSessionById(id: Long): FocusSessionEntity?

    @Query("SELECT * FROM focus_sessions WHERE task_name LIKE '%' || :keyword || '%' ORDER BY completed_at DESC")
    fun searchSessions(keyword: String): Flow<List<FocusSessionEntity>>

    @Query("SELECT * FROM focus_sessions WHERE category = :category ORDER BY completed_at DESC")
    fun getSessionsByCategory(category: String): Flow<List<FocusSessionEntity>>

    @Query("SELECT COUNT(*) FROM focus_sessions")
    fun getTotalSessionCount(): Flow<Int>

    @Query("SELECT COALESCE(SUM(duration_seconds), 0) FROM focus_sessions")
    fun getTotalFocusSeconds(): Flow<Long>

    @Query("SELECT COUNT(*) FROM focus_sessions WHERE completed_at >= :startTime")
    fun getSessionCountSince(startTime: Long): Flow<Int>

    @Query("SELECT COUNT(*) FROM focus_sessions WHERE completed_at >= :startTime AND completed_at < :endTime")
    suspend fun getSessionCountBetween(startTime: Long, endTime: Long): Int

    @Query("SELECT category, COUNT(*) as count, COALESCE(SUM(duration_seconds), 0) as totalSeconds FROM focus_sessions GROUP BY category ORDER BY count DESC")
    fun getCategoryStatistics(): Flow<List<CategoryStat>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: FocusSessionEntity): Long

    @Update
    suspend fun updateSession(session: FocusSessionEntity)

    @Delete
    suspend fun deleteSession(session: FocusSessionEntity)

    @Query("DELETE FROM focus_sessions WHERE id = :id")
    suspend fun deleteSessionById(id: Long)

    @Query("DELETE FROM focus_sessions")
    suspend fun clearAllSessions()
}

/**
 * 分类统计数据类 - 用于分组查询
 */
data class CategoryStat(
    val category: String,
    val count: Int,
    val totalSeconds: Long
)
