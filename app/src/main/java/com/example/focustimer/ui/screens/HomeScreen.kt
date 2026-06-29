@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.focustimer.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.focustimer.FocusTimerApp
import com.example.focustimer.ui.components.SectionHeader
import com.example.focustimer.ui.components.StatusBadge
import com.example.focustimer.util.TimeFormatter
import com.example.focustimer.viewmodel.QuoteUiState
import com.example.focustimer.viewmodel.TimerEvent
import com.example.focustimer.viewmodel.TimerMode
import com.example.focustimer.viewmodel.TimerStatus
import com.example.focustimer.viewmodel.TimerUiState
import com.example.focustimer.viewmodel.TimerViewModel
import com.example.focustimer.viewmodel.TimerViewModelFactory

@Composable
fun HomeScreen() {
    val context = LocalContext.current
    val app = context.applicationContext as FocusTimerApp
    val viewModel: TimerViewModel = viewModel(factory = TimerViewModelFactory(app))

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val quoteState by viewModel.quoteState.collectAsStateWithLifecycle()
    val event by viewModel.events.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(event) {
        when (val e = event) {
            is TimerEvent.SessionCompleted -> {
                snackbarHostState.showSnackbar("已完成一次专注!共 ${e.session.durationSeconds / 60} 分钟")
                viewModel.consumeEvent()
                viewModel.switchMode(TimerMode.FOCUS)
            }
            is TimerEvent.BreakFinished -> {
                snackbarHostState.showSnackbar("休息结束,准备开始下一段专注吧!")
                viewModel.consumeEvent()
                viewModel.switchMode(TimerMode.FOCUS)
            }
            null -> Unit
        }
    }

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearError()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text(
                    text = "专注时光",
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "把握当下,用心每一秒",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            item {
                TimerCard(
                    uiState = uiState,
                    onModeChange = viewModel::switchMode,
                    onStart = viewModel::startTimer,
                    onPause = viewModel::pauseTimer,
                    onResume = viewModel::resumeTimer,
                    onReset = viewModel::resetTimer,
                    onTaskNameChange = viewModel::setTaskName
                )
            }

            item {
                DurationSelector(
                    currentSeconds = uiState.totalSeconds,
                    isIdle = uiState.status == TimerStatus.IDLE || uiState.status == TimerStatus.FINISHED,
                    onSelect = viewModel::setCustomMinutes
                )
            }

            item {
                QuoteCard(
                    state = quoteState,
                    onRefresh = viewModel::fetchQuote
                )
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

@Composable
private fun TimerCard(
    uiState: TimerUiState,
    onModeChange: (TimerMode) -> Unit,
    onStart: () -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onReset: () -> Unit,
    onTaskNameChange: (String) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            SingleChoiceSegmentedButtonRow(
                modifier = Modifier.fillMaxWidth()
            ) {
                SegmentedButton(
                    selected = uiState.mode == TimerMode.FOCUS,
                    onClick = { onModeChange(TimerMode.FOCUS) },
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2)
                ) {
                    Text("专注")
                }
                SegmentedButton(
                    selected = uiState.mode == TimerMode.BREAK,
                    onClick = { onModeChange(TimerMode.BREAK) },
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2)
                ) {
                    Text("休息")
                }
            }

            Spacer(Modifier.height(24.dp))

            Box(
                modifier = Modifier.size(240.dp),
                contentAlignment = Alignment.Center
            ) {
                val progress = if (uiState.totalSeconds > 0) {
                    (uiState.totalSeconds - uiState.remainingSeconds).toFloat() / uiState.totalSeconds
                } else 0f
                CircularProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxSize(),
                    strokeWidth = 10.dp,
                    trackColor = MaterialTheme.colorScheme.surface,
                    color = MaterialTheme.colorScheme.primary
                )
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = TimeFormatter.formatSecondsToMmSs(uiState.remainingSeconds),
                        fontSize = 56.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Spacer(Modifier.height(4.dp))
                    StatusBadge(
                        text = when (uiState.status) {
                            TimerStatus.IDLE -> "准备开始"
                            TimerStatus.RUNNING -> "进行中"
                            TimerStatus.PAUSED -> "已暂停"
                            TimerStatus.FINISHED -> "已完成"
                        }
                    )
                }
            }

            Spacer(Modifier.height(24.dp))

            if (uiState.mode == TimerMode.FOCUS) {
                OutlinedTextField(
                    value = uiState.taskName,
                    onValueChange = onTaskNameChange,
                    label = { Text("任务名称") },
                    placeholder = { Text("今天要专注做什么?") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    enabled = uiState.status == TimerStatus.IDLE || uiState.status == TimerStatus.FINISHED,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done)
                )

                Spacer(Modifier.height(12.dp))
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (uiState.status == TimerStatus.IDLE || uiState.status == TimerStatus.FINISHED) {
                    Button(
                        onClick = onStart,
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("开始专注", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                    }
                } else {
                    if (uiState.status == TimerStatus.RUNNING) {
                        Button(
                            onClick = onPause,
                            modifier = Modifier
                                .weight(1f)
                                .height(56.dp)
                        ) {
                            Icon(Icons.Filled.Pause, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("暂停", fontSize = 16.sp)
                        }
                    } else if (uiState.status == TimerStatus.PAUSED) {
                        Button(
                            onClick = onResume,
                            modifier = Modifier
                                .weight(1f)
                                .height(56.dp)
                        ) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("继续", fontSize = 16.sp)
                        }
                    }
                    FloatingActionButton(
                        onClick = onReset,
                        containerColor = MaterialTheme.colorScheme.error
                    ) {
                        Icon(
                            Icons.Filled.Stop,
                            contentDescription = "重置",
                            tint = MaterialTheme.colorScheme.onError
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DurationSelector(
    currentSeconds: Int,
    isIdle: Boolean,
    onSelect: (Int) -> Unit
) {
    val options = listOf(15, 25, 45, 60, 90)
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
            SectionHeader(title = "时长选择(分钟)")
            Spacer(Modifier.height(8.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(options) { minutes ->
                    val selected = currentSeconds == minutes * 60
                    FilterChip(
                        selected = selected,
                        onClick = { if (isIdle) onSelect(minutes) },
                        label = { Text("$minutes") },
                        enabled = isIdle
                    )
                }
            }
        }
    }
}

@Composable
private fun QuoteCard(
    state: QuoteUiState,
    onRefresh: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.tertiaryContainer
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Outlined.Lightbulb,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "今日名言",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                }
                IconButton(onClick = onRefresh) {
                    Icon(
                        Icons.Outlined.Refresh,
                        contentDescription = "刷新",
                        tint = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            when (state) {
                is QuoteUiState.Idle -> {
                    Text(
                        text = "点击刷新获取一句励志名言",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                }
                is QuoteUiState.Loading -> {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp
                        )
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = "正在获取...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                    }
                }
                is QuoteUiState.Success -> {
                    Text(
                        text = "\u201C${state.quote.content}\u201D",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "— ${state.quote.author}",
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.End,
                        modifier = Modifier.fillMaxWidth(),
                        color = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                }
                is QuoteUiState.Error -> {
                    Text(
                        text = state.message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}
