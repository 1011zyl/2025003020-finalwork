package com.example.focustimer

import android.app.Application
import com.example.focustimer.data.database.AppDatabase
import com.example.focustimer.data.repository.FocusRepository
import com.example.focustimer.datastore.UserPreferencesRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob

/**
 * 应用入口 - 充当简易依赖注入容器
 * 避免使用Hilt,保持轻量
 */
class FocusTimerApp : Application() {

    // 全局协程作用域 - 用于数据库初始化等长生命周期任务
    val applicationScope: CoroutineScope = CoroutineScope(SupervisorJob())

    // 数据库单例
    val database: AppDatabase by lazy {
        AppDatabase.getDatabase(this, applicationScope)
    }

    // 仓库单例
    val repository: FocusRepository by lazy {
        FocusRepository(
            sessionDao = database.focusSessionDao(),
            categoryDao = database.categoryDao()
        )
    }

    // 偏好设置仓库单例
    val preferencesRepository: UserPreferencesRepository by lazy {
        UserPreferencesRepository(this)
    }
}
