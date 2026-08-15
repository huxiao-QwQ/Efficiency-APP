package com.example.efficiency.ui.screens.diary

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.SentimentNeutral
import androidx.compose.material.icons.filled.SentimentSatisfied
import androidx.compose.material.icons.filled.SentimentDissatisfied
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.efficiency.R
import com.example.efficiency.data.model.DiaryDayUi
import com.example.efficiency.data.model.DiaryReflectionUi
import com.example.efficiency.data.model.DiaryUiState
import com.example.efficiency.util.DateUtils

/**
 * 日记页：自动行为记录 + 每日回顾。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DiaryScreen(
    modifier: Modifier = Modifier,
    viewModel: DiaryViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.tab_diary)) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = viewModel::openTodayReflection) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = stringResource(R.string.diary_write_reflection),
                )
            }
        },
    ) { innerPadding ->
        if (uiState.days.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(32.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.MenuBook,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(64.dp),
                )
                Text(
                    text = stringResource(R.string.diary_empty_title),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(top = 16.dp),
                )
                Text(
                    text = stringResource(R.string.diary_empty_hint),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 8.dp,
                    bottom = 88.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                items(uiState.days, key = { it.dayStart }) { day ->
                    DiaryDaySection(
                        day = day,
                        onEditReflection = { viewModel.editReflection(it) },
                        onWriteReflection = viewModel::openTodayReflection,
                    )
                }
            }
        }

        if (uiState.showReflectionEditor) {
            ReflectionEditorDialog(
                reflection = uiState.editingReflection,
                onDismiss = viewModel::dismissReflectionEditor,
                onSave = { content, mood, date ->
                    viewModel.saveReflection(content, mood, date)
                },
                onDelete = { reflection ->
                    viewModel.deleteReflection(reflection)
                    viewModel.dismissReflectionEditor()
                },
            )
        }
    }
}

/** 一天的分组：回顾卡片 + 自动事件列表 */
@Composable
private fun DiaryDaySection(
    day: DiaryDayUi,
    onEditReflection: (DiaryReflectionUi) -> Unit,
    onWriteReflection: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = day.dayLabel,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(modifier = Modifier.height(8.dp))

        // 今日回顾卡片（今天有数据或允许写入时展示）
        val reflection = day.reflection
        if (day.dayStart == DateUtils.startOfToday() || reflection != null) {
            ReflectionCard(
                reflection = reflection,
                onClick = {
                    if (reflection != null) {
                        onEditReflection(reflection)
                    } else {
                        onWriteReflection()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
            )
        }

        // 自动事件列表
        if (day.events.isEmpty()) {
            Text(
                text = stringResource(R.string.diary_no_events),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                ),
            ) {
                Column(modifier = Modifier.padding(vertical = 4.dp)) {
                    day.events.forEach { event ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = event.timeLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = event.content,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(start = 12.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

/** 每日回顾卡片 */
@Composable
private fun ReflectionCard(
    reflection: DiaryReflectionUi?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        onClick = onClick,
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = if (reflection == null) {
                    Icons.Filled.Edit
                } else {
                    moodIcon(reflection.mood)
                },
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
            )
            Column(modifier = Modifier.padding(start = 12.dp)) {
                Text(
                    text = stringResource(R.string.diary_reflection_title),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
                Text(
                    text = reflection?.content
                        ?: stringResource(R.string.diary_reflection_empty),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
        }
    }
}

/** 心情图标 */
@Composable
private fun moodIcon(mood: Int): ImageVector = when (mood) {
    1 -> Icons.Filled.SentimentSatisfied
    2 -> Icons.Filled.SentimentDissatisfied
    else -> Icons.Filled.SentimentNeutral
}

/** 回顾编辑对话框 */
@Composable
private fun ReflectionEditorDialog(
    reflection: DiaryReflectionUi?,
    onDismiss: () -> Unit,
    onSave: (String, Int, Long?) -> Unit,
    onDelete: (DiaryReflectionUi) -> Unit,
) {
    val dateKey = reflection?.date
    var content by remember(dateKey) { mutableStateOf(reflection?.content ?: "") }
    var mood by remember(dateKey) { mutableStateOf(reflection?.mood ?: 0) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                stringResource(
                    if (reflection == null) R.string.diary_write_reflection
                    else R.string.diary_edit_reflection
                )
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                OutlinedTextField(
                    value = content,
                    onValueChange = { content = it },
                    label = { Text(stringResource(R.string.diary_reflection_hint)) },
                    minLines = 4,
                    modifier = Modifier.fillMaxWidth(),
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(0, 1, 2).forEach { m ->
                        FilterChip(
                            selected = mood == m,
                            onClick = { mood = m },
                            label = {
                                Text(
                                    when (m) {
                                        1 -> stringResource(R.string.mood_good)
                                        2 -> stringResource(R.string.mood_bad)
                                        else -> stringResource(R.string.mood_normal)
                                    }
                                )
                            },
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onSave(content, mood, reflection?.date) },
            ) {
                Text(stringResource(R.string.diary_save))
            }
        },
        dismissButton = {
            Row {
                if (reflection != null) {
                    TextButton(onClick = { onDelete(reflection) }) {
                        Text(stringResource(R.string.diary_delete))
                    }
                }
                TextButton(onClick = onDismiss) {
                    Text(stringResource(R.string.diary_cancel))
                }
            }
        },
    )
}
