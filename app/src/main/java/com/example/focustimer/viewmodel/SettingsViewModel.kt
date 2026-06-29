package com.example.focustimer.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.focustimer.FocusTimerApp
import com.example.focustimer.datastore.UserPreferencesRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val preferences: UserPreferencesRepository
) : ViewModel() {

    val defaultFocusMinutes: StateFlow<Int> = preferences.defaultFocusMinutes.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 25
    )

    val defaultBreakMinutes: StateFlow<Int> = preferences.defaultBreakMinutes.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 5
    )

    val themeMode: StateFlow<String> = preferences.themeMode.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = "system"
    )

    val autoStartBreak: StateFlow<Boolean> = preferences.autoStartBreak.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = true
    )

    val completedFocusCount: StateFlow<Int> = preferences.completedFocusCount.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 0
    )

    fun setFocusMinutes(minutes: Int) {
        if (minutes in 1..180) {
            viewModelScope.launch { preferences.setDefaultFocusMinutes(minutes) }
        }
    }

    fun setBreakMinutes(minutes: Int) {
        if (minutes in 1..60) {
            viewModelScope.launch { preferences.setDefaultBreakMinutes(minutes) }
        }
    }

    fun setThemeMode(mode: String) {
        viewModelScope.launch { preferences.setThemeMode(mode) }
    }

    fun setAutoStartBreak(enabled: Boolean) {
        viewModelScope.launch { preferences.setAutoStartBreak(enabled) }
    }
}

class SettingsViewModelFactory(private val app: FocusTimerApp) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SettingsViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return SettingsViewModel(app.preferencesRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
