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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.focustimer.FocusTimerApp
import com.example.focustimer.ui.components.SectionHeader
import com.example.focustimer.viewmodel.SettingsViewModel
import com.example.focustimer.viewmodel.SettingsViewModelFactory

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen() {
    val context = LocalContext.current
    val app = context.applicationContext as FocusTimerApp
    val viewModel: SettingsViewModel = viewModel(factory = SettingsViewModelFactory(app))

    val focusMinutes by viewModel.defaultFocusMinutes.collectAsStateWithLifecycle()
    val breakMinutes by viewModel.defaultBreakMinutes.collectAsStateWithLifecycle()
    val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
    val autoStartBreak by viewModel.autoStartBreak.collectAsStateWithLifecycle()
    val completedCount by viewModel.completedFocusCount.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("设置", fontWeight = FontWeight.SemiBold) }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                contentPadding = PaddingValues(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Text(
                        text = "个性化你的专注",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                item {
                    StatisticsCard(completedCount = completedCount)
                }

                item {
                    DurationSettingsCard(
                        focusMinutes = focusMinutes,
                        breakMinutes = breakMinutes,
                        onFocusChange = viewModel::setFocusMinutes,
                        onBreakChange = viewModel::setBreakMinutes
                    )
                }

                item {
                    ThemeSettingsCard(
                        themeMode = themeMode,
                        onThemeChange = viewModel::setThemeMode
                    )
                }

                item {
                    BehaviorSettingsCard(
                        autoStartBreak = autoStartBreak,
                        onAutoStartBreakChange = viewModel::setAutoStartBreak
                    )
                }

                item {
                    AboutCard()
                }
            }
        }
    }
}

@Composable
private fun StatisticsCard(completedCount: Int) {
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
            Text(
                text = "我的成就",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onTertiaryContainer
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "已完成 $completedCount 次专注",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.tertiary
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = when {
                    completedCount >= 100 -> "专注大师!你已经超越了大多数人"
                    completedCount >= 50 -> "持续的力量,正在塑造更好的你"
                    completedCount >= 20 -> "好习惯正在养成,加油!"
                    completedCount >= 1 -> "好的开始是成功的一半"
                    else -> "开始你的第一次专注吧"
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onTertiaryContainer
            )
        }
    }
}

@Composable
private fun DurationSettingsCard(
    focusMinutes: Int,
    breakMinutes: Int,
    onFocusChange: (Int) -> Unit,
    onBreakChange: (Int) -> Unit
) {
    var focusValue by remember(focusMinutes) { mutableFloatStateOf(focusMinutes.toFloat()) }
    var breakValue by remember(breakMinutes) { mutableFloatStateOf(breakMinutes.toFloat()) }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            SectionHeader(title = "时长设置")
            Spacer(Modifier.height(8.dp))

            Text(
                text = "默认专注时长: ${focusValue.toInt()} 分钟",
                style = MaterialTheme.typography.bodyLarge
            )
            Slider(
                value = focusValue,
                onValueChange = { focusValue = it },
                valueRange = 5f..120f,
                steps = 22,
                onValueChangeFinished = { onFocusChange(focusValue.toInt()) }
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = "默认休息时长: ${breakValue.toInt()} 分钟",
                style = MaterialTheme.typography.bodyLarge
            )
            Slider(
                value = breakValue,
                onValueChange = { breakValue = it },
                valueRange = 1f..30f,
                steps = 28,
                onValueChangeFinished = { onBreakChange(breakValue.toInt()) }
            )
        }
    }
}

@Composable
private fun ThemeSettingsCard(
    themeMode: String,
    onThemeChange: (String) -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            SectionHeader(title = "主题")
            Spacer(Modifier.height(8.dp))
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = themeMode == "system",
                    onClick = { onThemeChange("system") },
                    shape = SegmentedButtonDefaults.itemShape(0, 3)
                ) { Text("跟随系统") }
                SegmentedButton(
                    selected = themeMode == "light",
                    onClick = { onThemeChange("light") },
                    shape = SegmentedButtonDefaults.itemShape(1, 3)
                ) { Text("浅色") }
                SegmentedButton(
                    selected = themeMode == "dark",
                    onClick = { onThemeChange("dark") },
                    shape = SegmentedButtonDefaults.itemShape(2, 3)
                ) { Text("深色") }
            }
        }
    }
}

@Composable
private fun BehaviorSettingsCard(
    autoStartBreak: Boolean,
    onAutoStartBreakChange: (Boolean) -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            SectionHeader(title = "行为偏好")
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "自动开始休息",
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Text(
                        text = "专注结束后自动切换到休息模式",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = autoStartBreak,
                    onCheckedChange = onAutoStartBreakChange
                )
            }
        }
    }
}

@Composable
private fun AboutCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Outlined.Info,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.width(12.dp))
            Column {
                Text(
                    text = "FocusTimer 1.0",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "移动端软件开发 期末大作业",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "Compose + Room + Retrofit + DataStore",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
