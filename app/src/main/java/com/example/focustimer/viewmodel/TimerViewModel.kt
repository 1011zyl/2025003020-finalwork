package com.example.focustimer.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.focustimer.FocusTimerApp
import com.example.focustimer.data.entity.FocusSessionEntity
import com.example.focustimer.data.repository.FocusRepository
import com.example.focustimer.datastore.UserPreferencesRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * 计时器ViewModel - 管理计时状态和业务逻辑
 */
class TimerViewModel(
    application: Application,
    private val repository: FocusRepository,
    private val preferences: UserPreferencesRepository
) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(TimerUiState())
    val uiState: StateFlow<TimerUiState> = _uiState.asStateFlow()

    private val _quoteState = MutableStateFlow<QuoteUiState>(QuoteUiState.Idle)
    val quoteState: StateFlow<QuoteUiState> = _quoteState.asStateFlow()

    private val _events = MutableStateFlow<TimerEvent?>(null)
    val events: StateFlow<TimerEvent?> = _events.asStateFlow()

    private var timerJob: Job? = null

    init {
        loadPreferences()
        fetchQuote()
    }

    private fun loadPreferences() {
        viewModelScope.launch {
            val focusMinutes = preferences.defaultFocusMinutes.first()
            val breakMinutes = preferences.defaultBreakMinutes.first()
            val recentTask = preferences.recentTaskName.first()
            val recentCategory = preferences.recentCategory.first()
            _uiState.update {
                it.copy(
                    totalSeconds = focusMinutes * 60,
                    remainingSeconds = focusMinutes * 60,
                    taskName = recentTask,
                    category = recentCategory
                )
            }
        }
    }

    // ==================== 计时器控制 ====================

    fun setTaskName(name: String) {
        _uiState.update { it.copy(taskName = name, errorMessage = null) }
    }

    fun setCategory(category: String) {
        _uiState.update { it.copy(category = category) }
    }

    fun setCustomMinutes(minutes: Int) {
        if (minutes <= 0) {
            _uiState.update { it.copy(errorMessage = "时长必须大于0") }
            return
        }
        if (minutes > 180) {
            _uiState.update { it.copy(errorMessage = "时长不能超过180分钟") }
            return
        }
        val seconds = minutes * 60
        if (_uiState.value.status == TimerStatus.IDLE) {
            _uiState.update {
                it.copy(
                    totalSeconds = seconds,
                    remainingSeconds = seconds,
                    errorMessage = null
                )
            }
        }
    }

    fun startTimer() {
        val state = _uiState.value
        if (state.status == TimerStatus.RUNNING) return
        if (state.taskName.isBlank()) {
            _uiState.update { it.copy(errorMessage = "请先输入任务名") }
            return
        }
        _uiState.update { it.copy(status = TimerStatus.RUNNING, errorMessage = null) }
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (_uiState.value.remainingSeconds > 0 && _uiState.value.status == TimerStatus.RUNNING) {
                delay(1000)
                _uiState.update { it.copy(remainingSeconds = it.remainingSeconds - 1) }
            }
            if (_uiState.value.remainingSeconds <= 0) {
                onTimerComplete()
            }
        }
    }

    fun pauseTimer() {
        timerJob?.cancel()
        _uiState.update { it.copy(status = TimerStatus.PAUSED) }
    }

    fun resumeTimer() {
        if (_uiState.value.status != TimerStatus.PAUSED) return
        startTimer()
    }

    fun resetTimer() {
        timerJob?.cancel()
        val state = _uiState.value
        _uiState.update {
            it.copy(
                status = TimerStatus.IDLE,
                remainingSeconds = it.totalSeconds
            )
        }
    }

    fun switchMode(mode: TimerMode) {
        timerJob?.cancel()
        viewModelScope.launch {
            val minutes = if (mode == TimerMode.FOCUS) {
                preferences.defaultFocusMinutes.first()
            } else {
                preferences.defaultBreakMinutes.first()
            }
            _uiState.update {
                it.copy(
                    mode = mode,
                    status = TimerStatus.IDLE,
                    totalSeconds = minutes * 60,
                    remainingSeconds = minutes * 60
                )
            }
        }
    }

    private fun onTimerComplete() {
        val state = _uiState.value
        _uiState.update { it.copy(status = TimerStatus.FINISHED) }
        if (state.mode == TimerMode.FOCUS) {
            // 保存专注记录
            viewModelScope.launch {
                val session = FocusSessionEntity(
                    taskName = state.taskName.ifBlank { "未命名任务" },
                    durationSeconds = state.totalSeconds,
                    category = state.category,
                    completedAt = System.currentTimeMillis()
                )
                repository.addSession(session)
                preferences.incrementCompletedCount()
                preferences.setRecentTaskName(state.taskName)
                preferences.setRecentCategory(state.category)
                _events.value = TimerEvent.SessionCompleted(session)
            }
        } else {
            _events.value = TimerEvent.BreakFinished
        }
    }

    fun consumeEvent() {
        _events.value = null
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    // ==================== 名言网络请求 ====================

    fun fetchQuote() {
        _quoteState.value = QuoteUiState.Loading
        viewModelScope.launch {
            val result = repository.fetchRandomQuote()
            _quoteState.value = result.fold(
                onSuccess = { QuoteUiState.Success(it) },
                onFailure = { QuoteUiState.Error(it.message ?: "获取失败") }
            )
        }
    }

    fun fetchMotivationalQuote() {
        _quoteState.value = QuoteUiState.Loading
        viewModelScope.launch {
            val result = repository.fetchQuoteByTag("wisdom")
            _quoteState.value = result.fold(
                onSuccess = { QuoteUiState.Success(it) },
                onFailure = { QuoteUiState.Error(it.message ?: "获取失败") }
            )
        }
    }

    // ==================== 偏好设置更新 ====================

    fun updateDefaultFocusMinutes(minutes: Int) {
        viewModelScope.launch {
            preferences.setDefaultFocusMinutes(minutes)
        }
    }

    fun updateDefaultBreakMinutes(minutes: Int) {
        viewModelScope.launch {
            preferences.setDefaultBreakMinutes(minutes)
        }
    }

    fun updateThemeMode(mode: String) {
        viewModelScope.launch {
            preferences.setThemeMode(mode)
        }
    }

    fun updateAutoStartBreak(enabled: Boolean) {
        viewModelScope.launch {
            preferences.setAutoStartBreak(enabled)
        }
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }
}

/**
 * 计时器事件
 */
sealed class TimerEvent {
    data class SessionCompleted(val session: FocusSessionEntity) : TimerEvent()
    data object BreakFinished : TimerEvent()
}

/**
 * ViewModel工厂 - 注入依赖
 */
class TimerViewModelFactory(private val app: FocusTimerApp) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(TimerViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return TimerViewModel(
                application = app,
                repository = app.repository,
                preferences = app.preferencesRepository
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
