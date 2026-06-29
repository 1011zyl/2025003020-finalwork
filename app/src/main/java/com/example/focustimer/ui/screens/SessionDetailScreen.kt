package com.example.focustimer.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.focustimer.FocusTimerApp
import com.example.focustimer.data.entity.FocusSessionEntity
import com.example.focustimer.data.repository.FocusRepository
import com.example.focustimer.ui.components.StatusBadge
import com.example.focustimer.util.TimeFormatter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SessionDetailScreen(
    sessionId: Long,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val app = context.applicationContext as FocusTimerApp
    val viewModel: SessionDetailViewModel = viewModel(
        factory = SessionDetailViewModelFactory(app, sessionId),
        key = "session_$sessionId"
    )

    val session by viewModel.session.collectAsStateWithLifecycle()
    var editMode by remember { mutableStateOf(false) }
    var noteText by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    LaunchedEffect(session) {
        session?.let { noteText = it.note }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("记录详情", fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
                    }
                }
            )
        },
        floatingActionButton = {
            session?.let { s ->
                FloatingActionButton(
                    onClick = {
                        if (editMode) {
                            viewModel.updateNote(noteText)
                            editMode = false
                        } else {
                            editMode = true
                        }
                    }
                ) {
                    Icon(
                        if (editMode) Icons.Filled.Save else Icons.Filled.Edit,
                        contentDescription = if (editMode) "保存" else "编辑"
                    )
                }
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when (val s = session) {
                null -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                        contentPadding = PaddingValues(vertical = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.primaryContainer
                                )
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(20.dp)
                                ) {
                                    Text(
                                        text = s.taskName,
                                        style = MaterialTheme.typography.headlineSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                    Spacer(Modifier.height(8.dp))
                                    StatusBadge(text = s.category)
                                }
                            }
                        }

                        item {
                            DetailRow(
                                label = "专注时长",
                                value = TimeFormatter.secondsToFriendly(s.durationSeconds.toLong())
                            )
                        }
                        item {
                            DetailRow(
                                label = "完成时间",
                                value = TimeFormatter.formatTimestamp(s.completedAt)
                            )
                        }
                        item {
                            DetailRow(
                                label = "完成日期",
                                value = TimeFormatter.formatDate(s.completedAt)
                            )
                        }
                        item {
                            DetailRow(
                                label = "具体时刻",
                                value = TimeFormatter.formatTime(s.completedAt)
                            )
                        }

                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                                )
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp)
                                ) {
                                    Text(
                                        text = "备注",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Spacer(Modifier.height(8.dp))
                                    if (editMode) {
                                        OutlinedTextField(
                                            value = noteText,
                                            onValueChange = { noteText = it },
                                            label = { Text("添加备注") },
                                            modifier = Modifier.fillMaxWidth(),
                                            minLines = 3,
                                            maxLines = 6
                                        )
                                    } else {
                                        Text(
                                            text = if (s.note.isBlank()) "点击右下角编辑按钮添加备注" else s.note,
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = if (s.note.isBlank())
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        androidx.compose.foundation.layout.Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

// 详情页ViewModel
class SessionDetailViewModel(
    private val repository: FocusRepository,
    private val sessionId: Long
) : ViewModel() {

    private val _session = MutableStateFlow<FocusSessionEntity?>(null)
    val session: StateFlow<FocusSessionEntity?> = _session.asStateFlow()

    init {
        loadSession()
    }

    private fun loadSession() {
        viewModelScope.launch {
            _session.value = repository.getSessionById(sessionId)
        }
    }

    fun updateNote(note: String) {
        viewModelScope.launch {
            _session.value?.let { current ->
                val updated = current.copy(note = note)
                repository.updateSession(updated)
                _session.value = updated
            }
        }
    }
}

class SessionDetailViewModelFactory(
    private val app: FocusTimerApp,
    private val sessionId: Long
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SessionDetailViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return SessionDetailViewModel(app.repository, sessionId) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
