package com.example.focustimer.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.focustimer.FocusTimerApp
import com.example.focustimer.data.dao.CategoryStat
import com.example.focustimer.data.entity.CategoryEntity
import com.example.focustimer.data.entity.FocusSessionEntity
import com.example.focustimer.data.repository.FocusRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * 历史记录ViewModel
 */
@OptIn(ExperimentalCoroutinesApi::class)
class HistoryViewModel(
    private val repository: FocusRepository
) : ViewModel() {

    private val _searchKeyword = MutableStateFlow("")
    val searchKeyword: StateFlow<String> = _searchKeyword.asStateFlow()

    private val _selectedCategory = MutableStateFlow<String?>(null)
    val selectedCategory: StateFlow<String?> = _selectedCategory.asStateFlow()

    // 根据搜索词和分类动态切换数据源
    @OptIn(ExperimentalCoroutinesApi::class)
    private val sourceFlow = combine(_searchKeyword, _selectedCategory) { keyword, category ->
        keyword to category
    }.flatMapLatest { (keyword, category) ->
        when {
            keyword.isNotBlank() -> repository.searchSessions(keyword)
            category != null -> repository.getSessionsByCategory(category)
            else -> repository.allSessions
        }
    }

    val sessions: StateFlow<ListUiState<FocusSessionEntity>> = sourceFlow
        .map { list ->
            if (list.isEmpty()) ListUiState.Empty
            else ListUiState.Success(list)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = ListUiState.Loading
        )

    val categories: StateFlow<List<CategoryEntity>> = repository.allCategories.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val totalSessionCount: StateFlow<Int> = repository.totalSessionCount.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 0
    )

    val totalFocusSeconds: StateFlow<Long> = repository.totalFocusSeconds.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 0L
    )

    val categoryStatistics: StateFlow<List<CategoryStat>> = repository.categoryStatistics.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun setSearchKeyword(keyword: String) {
        _searchKeyword.value = keyword
    }

    fun setSelectedCategory(category: String?) {
        _selectedCategory.value = category
        if (category == null) {
            _searchKeyword.value = ""
        }
    }

    fun deleteSession(session: FocusSessionEntity) {
        viewModelScope.launch {
            repository.deleteSession(session)
        }
    }

    fun clearAllSessions() {
        viewModelScope.launch {
            repository.clearAllSessions()
        }
    }

    fun updateSessionNote(session: FocusSessionEntity, note: String) {
        viewModelScope.launch {
            repository.updateSession(session.copy(note = note))
        }
    }

    fun addCategory(name: String) {
        if (name.isBlank()) return
        viewModelScope.launch {
            repository.addCategory(
                CategoryEntity(name = name.trim())
            )
        }
    }

    fun deleteCategory(category: CategoryEntity) {
        viewModelScope.launch {
            repository.deleteCategory(category)
        }
    }
}

class HistoryViewModelFactory(private val app: FocusTimerApp) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(HistoryViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return HistoryViewModel(app.repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
