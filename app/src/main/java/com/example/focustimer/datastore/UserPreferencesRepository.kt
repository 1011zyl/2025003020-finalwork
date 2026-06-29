package com.example.focustimer.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * 用户偏好设置仓库 - 使用DataStore Preferences
 * 保存:默认专注时长、最近任务名、深色模式偏好、最近分类等
 */
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_preferences")

class UserPreferencesRepository(private val context: Context) {

    private val dataStore = context.dataStore

    // 默认专注时长(分钟)
    val defaultFocusMinutes: Flow<Int> = dataStore.data.map { preferences ->
        preferences[KEY_DEFAULT_MINUTES] ?: 25
    }

    // 默认休息时长(分钟)
    val defaultBreakMinutes: Flow<Int> = dataStore.data.map { preferences ->
        preferences[KEY_BREAK_MINUTES] ?: 5
    }

    // 最近使用的任务名
    val recentTaskName: Flow<String> = dataStore.data.map { preferences ->
        preferences[KEY_RECENT_TASK] ?: ""
    }

    // 最近使用的分类
    val recentCategory: Flow<String> = dataStore.data.map { preferences ->
        preferences[KEY_RECENT_CATEGORY] ?: "学习"
    }

    // 主题模式: system, light, dark
    val themeMode: Flow<String> = dataStore.data.map { preferences ->
        preferences[KEY_THEME_MODE] ?: "system"
    }

    // 是否开启自动开始休息
    val autoStartBreak: Flow<Boolean> = dataStore.data.map { preferences ->
        preferences[KEY_AUTO_START_BREAK] ?: true
    }

    // 累计完成专注次数(用于激励)
    val completedFocusCount: Flow<Int> = dataStore.data.map { preferences ->
        preferences[KEY_COMPLETED_COUNT] ?: 0
    }

    suspend fun setDefaultFocusMinutes(minutes: Int) {
        dataStore.edit { it[KEY_DEFAULT_MINUTES] = minutes }
    }

    suspend fun setDefaultBreakMinutes(minutes: Int) {
        dataStore.edit { it[KEY_BREAK_MINUTES] = minutes }
    }

    suspend fun setRecentTaskName(name: String) {
        dataStore.edit { it[KEY_RECENT_TASK] = name }
    }

    suspend fun setRecentCategory(category: String) {
        dataStore.edit { it[KEY_RECENT_CATEGORY] = category }
    }

    suspend fun setThemeMode(mode: String) {
        dataStore.edit { it[KEY_THEME_MODE] = mode }
    }

    suspend fun setAutoStartBreak(enabled: Boolean) {
        dataStore.edit { it[KEY_AUTO_START_BREAK] = enabled }
    }

    suspend fun incrementCompletedCount() {
        dataStore.edit { preferences ->
            val current = preferences[KEY_COMPLETED_COUNT] ?: 0
            preferences[KEY_COMPLETED_COUNT] = current + 1
        }
    }

    companion object {
        private val KEY_DEFAULT_MINUTES = intPreferencesKey("default_focus_minutes")
        private val KEY_BREAK_MINUTES = intPreferencesKey("default_break_minutes")
        private val KEY_RECENT_TASK = stringPreferencesKey("recent_task_name")
        private val KEY_RECENT_CATEGORY = stringPreferencesKey("recent_category")
        private val KEY_THEME_MODE = stringPreferencesKey("theme_mode")
        private val KEY_AUTO_START_BREAK = androidx.datastore.preferences.core.booleanPreferencesKey("auto_start_break")
        private val KEY_COMPLETED_COUNT = intPreferencesKey("completed_focus_count")
    }
}
