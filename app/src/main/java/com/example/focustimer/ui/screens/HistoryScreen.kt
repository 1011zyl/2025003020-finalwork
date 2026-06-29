package com.example.focustimer.ui.screens

import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.History
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.focustimer.FocusTimerApp
import com.example.focustimer.data.dao.CategoryStat
import com.example.focustimer.data.entity.CategoryEntity
import com.example.focustimer.data.entity.FocusSessionEntity
import com.example.focustimer.ui.components.EmptyState
import com.example.focustimer.ui.components.LoadingState
import com.example.focustimer.ui.components.SectionHeader
import com.example.focustimer.util.TimeFormatter
import com.example.focustimer.viewmodel.HistoryViewModel
import com.example.focustimer.viewmodel.HistoryViewModelFactory
import com.example.focustimer.viewmodel.ListUiState
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    onSessionClick: (Long) -> Unit
) {
    val context = LocalContext.current
    val app = context.applicationContext as FocusTimerApp
    val viewModel: HistoryViewModel = viewModel(factory = HistoryViewModelFactory(app))

    val sessions by viewModel.sessions.collectAsStateWithLifecycle()
    val categories by viewModel.categories.collectAsStateWithLifecycle()
    val totalCount by viewModel.totalSessionCount.collectAsStateWithLifecycle()
    val totalSeconds by viewModel.totalFocusSeconds.collectAsStateWithLifecycle()
    val categoryStats by viewModel.categoryStatistics.collectAsStateWithLifecycle()
    val keyword by viewModel.searchKeyword.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()

    var showAddCategoryDialog by remember { mutableStateOf(false) }
    var showClearDialog by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("专注记录", fontWeight = FontWeight.SemiBold) }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showAddCategoryDialog = true },
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text("添加分类") }
            )
        }
    ) { padding ->
        Box(modifier = Modifier
            .fillMaxSize()
            .padding(padding)) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                contentPadding = PaddingValues(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // 统计卡片
                item {
                    StatisticsCard(
                        totalCount = totalCount,
                        totalSeconds = totalSeconds,
                        categoryStats = categoryStats
                    )
                }

                // 搜索框
                item {
                    OutlinedTextField(
                        value = keyword,
                        onValueChange = viewModel::setSearchKeyword,
                        label = { Text("搜索任务") },
                        placeholder = { Text("输入任务关键词") },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                        trailingIcon = {
                            if (keyword.isNotEmpty()) {
                                IconButton(onClick = { viewModel.setSearchKeyword("") }) {
                                    Icon(Icons.Filled.Clear, contentDescription = "清空")
                                }
                            }
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // 分类筛选
                item {
                    CategoryFilterRow(
                        categories = categories,
                        selectedCategory = selectedCategory,
                        onCategoryClick = viewModel::setSelectedCategory,
                        onDeleteCategory = { category ->
                            viewModel.deleteCategory(category)
                            scope.launch {
                                snackbarHostState.showSnackbar("已删除分类 ${category.name}")
                            }
                        }
                    )
                }

                item { HorizontalDivider() }

                // 列表
                when (val s = sessions) {
                    is ListUiState.Loading -> {
                        item { LoadingState(modifier = Modifier.height(200.dp)) }
                    }
                    is ListUiState.Empty -> {
                        item {
                            EmptyState(
                                title = if (keyword.isNotEmpty()) "未找到相关记录" else "还没有专注记录",
                                description = if (keyword.isNotEmpty()) "试试其他关键词" else "完成一次专注后,记录会显示在这里",
                                icon = Icons.Outlined.History,
                                modifier = Modifier.height(300.dp)
                            )
                        }
                    }
                    is ListUiState.Success -> {
                        items(s.data, key = { it.id }) { session ->
                            SessionCard(
                                session = session,
                                onClick = { onSessionClick(session.id) },
                                onDelete = {
                                    viewModel.deleteSession(session)
                                    scope.launch {
                                        snackbarHostState.showSnackbar("已删除记录")
                                    }
                                }
                            )
                        }
                        if (s.data.isNotEmpty()) {
                            item {
                                TextButton(
                                    onClick = { showClearDialog = true },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 8.dp)
                                ) {
                                    Icon(Icons.Filled.Delete, contentDescription = null)
                                    Spacer(Modifier.width(8.dp))
                                    Text("清空所有记录")
                                }
                            }
                        }
                    }
                    is ListUiState.Error -> {
                        item {
                            EmptyState(
                                title = "加载失败",
                                description = s.message,
                                icon = Icons.Outlined.History,
                                modifier = Modifier.height(200.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAddCategoryDialog) {
        AddCategoryDialog(
            onConfirm = { name ->
                viewModel.addCategory(name)
                showAddCategoryDialog = false
            },
            onDismiss = { showAddCategoryDialog = false }
        )
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = { Text("确认清空") },
            text = { Text("此操作将删除所有专注记录,且不可恢复。是否继续?") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.clearAllSessions()
                    showClearDialog = false
                    scope.launch {
                        snackbarHostState.showSnackbar("已清空所有记录")
                    }
                }) { Text("确认") }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) { Text("取消") }
            }
        )
    }
}

@Composable
private fun StatisticsCard(
    totalCount: Int,
    totalSeconds: Long,
    categoryStats: List<CategoryStat>
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = "统计概览",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                StatItem(label = "总次数", value = "$totalCount")
                StatItem(label = "总时长", value = TimeFormatter.secondsToFriendly(totalSeconds))
                StatItem(
                    label = "分类数",
                    value = "${categoryStats.size}"
                )
            }
            if (categoryStats.isNotEmpty()) {
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "分类排行",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Spacer(Modifier.height(4.dp))
                categoryStats.take(3).forEach { stat ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = stat.category,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = "${stat.count}次 · ${TimeFormatter.secondsToFriendly(stat.totalSeconds)}",
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StatItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun CategoryFilterRow(
    categories: List<CategoryEntity>,
    selectedCategory: String?,
    onCategoryClick: (String?) -> Unit,
    onDeleteCategory: (CategoryEntity) -> Unit
) {
    Column {
        SectionHeader(title = "分类筛选")
        Spacer(Modifier.height(8.dp))
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                FilterChip(
                    selected = selectedCategory == null,
                    onClick = { onCategoryClick(null) },
                    label = { Text("全部") }
                )
            }
            items(categories) { category ->
                FilterChip(
                    selected = selectedCategory == category.name,
                    onClick = { onCategoryClick(category.name) },
                    label = { Text(category.name) },
                    trailingIcon = {
                        IconButton(
                            onClick = { onDeleteCategory(category) },
                            modifier = Modifier.size(16.dp)
                        ) {
                            Icon(
                                Icons.Filled.Clear,
                                contentDescription = "删除",
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun SessionCard(
    session: FocusSessionEntity,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = session.taskName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "${session.category} · ${TimeFormatter.formatTimestamp(session.completedAt)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (session.note.isNotEmpty()) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = session.note,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(Modifier.width(8.dp))
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = TimeFormatter.secondsToFriendly(session.durationSeconds.toLong()),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
                IconButton(onClick = onDelete) {
                    Icon(
                        Icons.Filled.Delete,
                        contentDescription = "删除",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

@Composable
private fun AddCategoryDialog(
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var text by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("添加新分类") },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                label = { Text("分类名称") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(text) },
                enabled = text.isNotBlank()
            ) { Text("添加") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("取消") }
        }
    )
}
