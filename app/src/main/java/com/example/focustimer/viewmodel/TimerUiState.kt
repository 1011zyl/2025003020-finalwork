package com.example.focustimer.viewmodel

import com.example.focustimer.data.network.dto.FallbackQuote

/**
 * 计时器状态枚举
 */
enum class TimerStatus {
    IDLE,       // 未开始
    RUNNING,    // 运行中
    PAUSED,     // 暂停
    FINISHED    // 完成
}

/**
 * 计时模式
 */
enum class TimerMode(val displayName: String) {
    FOCUS("专注"),
    BREAK("休息")
}

/**
 * 计时器UI状态
 */
data class TimerUiState(
    val mode: TimerMode = TimerMode.FOCUS,
    val status: TimerStatus = TimerStatus.IDLE,
    val totalSeconds: Int = 25 * 60,        // 总时长(秒)
    val remainingSeconds: Int = 25 * 60,    // 剩余时长(秒)
    val taskName: String = "",              // 当前任务名
    val category: String = "学习",          // 当前分类
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

/**
 * 名言网络请求状态
 */
sealed interface QuoteUiState {
    data object Idle : QuoteUiState
    data object Loading : QuoteUiState
    data class Success(val quote: FallbackQuote) : QuoteUiState
    data class Error(val message: String) : QuoteUiState
}

/**
 * 通用UI状态 - 用于列表页
 */
sealed interface ListUiState<out T> {
    data object Loading : ListUiState<Nothing>
    data class Success<T>(val data: List<T>) : ListUiState<T>
    data object Empty : ListUiState<Nothing>
    data class Error(val message: String) : ListUiState<Nothing>
}
