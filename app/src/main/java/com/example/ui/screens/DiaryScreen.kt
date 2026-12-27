package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.NightlightRound
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.DailyEntry
import com.example.data.calculateScore
import com.example.ui.components.BadgePill
import com.example.ui.components.BotanicalCard
import com.example.ui.components.CardHeaderRow
import com.example.ui.components.LabeledTextField
import com.example.ui.components.PrimaryForestButton
import com.example.ui.strings.AppStrings
import com.example.ui.theme.BurnishedGold
import com.example.ui.theme.ForestDark
import com.example.ui.theme.GoldBright
import com.example.ui.viewmodel.MainUiState
import com.example.ui.viewmodel.formatMonthLabel
import java.util.Calendar

@Composable
fun DiaryScreen(
    state: MainUiState,
    strings: AppStrings,
    onUpdateEntry: (Boolean, (DailyEntry) -> DailyEntry) -> Unit,
    onSaveToast: () -> Unit,
    onDeleteDay: () -> Unit,
    onSelectDate: (String) -> Unit,
    onStepCalendarMonth: (Int) -> Unit,
    onSearchChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val entry = state.activeEntry
    val diaryScore = state.activeScore.diary
    var showDeleteConfirm by remember { mutableStateOf(false) }

    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_diary_banner)
    } else null

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Night Diary Card with tranquil moon banner
        BotanicalCard(contentPadding = PaddingValues(0.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(104.dp)
                    .clip(RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp)),
            ) {
                AsyncImage(
                    model = R.drawable.img_diary_banner,
                    contentDescription = null,
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize(),
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, ForestDark.copy(alpha = 0.72f))
                            )
                        )
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.NightlightRound,
                            contentDescription = null,
                            tint = GoldBright,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = strings.diaryTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                            )
                            Text(
                                text = if (entry.diaryUpdatedAt.isNotBlank()) {
                                    "${strings.savedAtPrefix}${entry.diaryUpdatedAt}"
                                } else strings.autoSavedLocal,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFE8E1D3).copy(alpha = 0.88f),
                            )
                        }
                    }
                    BadgePill(text = "$diaryScore/10")
                }
            }

            val fieldResetKey = "${state.activeDate}_${state.dataResetCounter}"
            Column(modifier = Modifier.padding(16.dp)) {
                LabeledTextField(
                    label = strings.diaryHow,
                    value = entry.diaryHow,
                    onValueChange = { v -> onUpdateEntry(false) { it.copy(diaryHow = v) } },
                    resetKey = fieldResetKey,
                )
                LabeledTextField(
                    label = strings.diaryBest,
                    value = entry.diaryBest,
                    onValueChange = { v -> onUpdateEntry(false) { it.copy(diaryBest = v) } },
                    minLines = 2,
                    resetKey = fieldResetKey,
                )
                LabeledTextField(
                    label = strings.diarySelf,
                    value = entry.diarySelf,
                    onValueChange = { v -> onUpdateEntry(false) { it.copy(diarySelf = v) } },
                    minLines = 2,
                    resetKey = fieldResetKey,
                )
                LabeledTextField(
                    label = strings.diaryIntent,
                    value = entry.diaryIntent,
                    onValueChange = { v -> onUpdateEntry(false) { it.copy(diaryIntent = v) } },
                    resetKey = fieldResetKey,
                )
                LabeledTextField(
                    label = strings.diaryFree,
                    value = entry.diaryFree,
                    onValueChange = { v -> onUpdateEntry(false) { it.copy(diaryFree = v) } },
                    placeholder = strings.writePlaceholder,
                    minLines = 4,
                    resetKey = fieldResetKey,
                    testTag = "diary_free_input",
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    PrimaryForestButton(
                        text = strings.saveDiary,
                        onClick = onSaveToast,
                        modifier = Modifier.weight(1f),
                        testTag = "save_diary_button",
                    )
                    OutlinedButton(
                        onClick = { showDeleteConfirm = true },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.6f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 13.dp),
                        modifier = Modifier.testTag("delete_day_button"),
                    ) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(strings.delete, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        // Interactive Monthly Calendar Card
        BotanicalCard {
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = strings.calendarTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { onStepCalendarMonth(-1) }) {
                        Icon(
                            Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                            contentDescription = "Previous month",
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    }
                    Text(
                        text = formatMonthLabel(state.calendarMonth, strings.isHindi),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    IconButton(onClick = { onStepCalendarMonth(1) }) {
                        Icon(
                            Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = "Next month",
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }

            // Weekday header
            Row(modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp)) {
                strings.daysOfWeek.forEach { dow ->
                    Text(
                        text = dow,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            val parts = state.calendarMonth.split("-")
            val year = parts.getOrNull(0)?.toIntOrNull() ?: 2026
            val month = (parts.getOrNull(1)?.toIntOrNull() ?: 1).coerceIn(1, 12)
            val cal = remember(year, month) {
                Calendar.getInstance().apply {
                    set(Calendar.YEAR, year)
                    set(Calendar.MONTH, month - 1)
                    set(Calendar.DAY_OF_MONTH, 1)
                }
            }
            val firstDayOffset = cal.get(Calendar.DAY_OF_WEEK) - 1 // Sunday = 0
            val daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
            val totalCells = firstDayOffset + daysInMonth
            val rows = (totalCells + 6) / 7

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                for (r in 0 until rows) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        for (c in 0 until 7) {
                            val cellIndex = r * 7 + c
                            val dayNum = cellIndex - firstDayOffset + 1
                            if (dayNum < 1 || dayNum > daysInMonth) {
                                Spacer(modifier = Modifier.weight(1f).aspectRatio(1f))
                            } else {
                                val ds = "%04d-%02d-%02d".format(year, month, dayNum)
                                val sc = state.entries[ds]?.calculateScore()?.total ?: 0
                                val isSelected = ds == state.activeDate
                                val hasEntry = sc > 0
                                Surface(
                                    onClick = { onSelectDate(ds) },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (hasEntry) {
                                        MaterialTheme.colorScheme.primaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.surfaceContainerLowest
                                    },
                                    border = BorderStroke(
                                        width = if (isSelected) 2.dp else 1.dp,
                                        color = when {
                                            isSelected -> BurnishedGold
                                            hasEntry -> MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
                                            else -> MaterialTheme.colorScheme.outlineVariant
                                        },
                                    ),
                                    modifier = Modifier.weight(1f).aspectRatio(1f),
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center,
                                    ) {
                                        Text(
                                            text = dayNum.toString(),
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontWeight = if (hasEntry || isSelected) FontWeight.Bold else FontWeight.Normal
                                            ),
                                            color = if (hasEntry) {
                                                MaterialTheme.colorScheme.onPrimaryContainer
                                            } else {
                                                MaterialTheme.colorScheme.onSurface
                                            },
                                        )
                                        if (hasEntry) {
                                            Text(
                                                text = sc.toString(),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.primary,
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

        // Search Diary Card
        BotanicalCard {
            CardHeaderRow(title = strings.searchDiary)
            OutlinedTextField(
                value = state.diarySearch,
                onValueChange = onSearchChange,
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                placeholder = { Text(strings.searchDiary, style = MaterialTheme.typography.bodyMedium) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().testTag("diary_search_input"),
            )
            Spacer(modifier = Modifier.height(10.dp))
            val items = remember(state.entries, state.diarySearch) {
                val q = state.diarySearch.trim().lowercase()
                state.entries.values
                    .sortedByDescending { it.date }
                    .filter { e ->
                        val text = listOf(e.diaryHow, e.diaryBest, e.diarySelf, e.diaryIntent, e.diaryFree)
                            .joinToString(" ").trim()
                        text.isNotEmpty() && (q.isEmpty() || text.lowercase().contains(q))
                    }
                    .take(20)
            }
            if (items.isEmpty()) {
                Text(
                    text = strings.emptyDiaryHistory,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 8.dp),
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items.forEach { e ->
                        val snippet = e.diaryHow.ifBlank { e.diaryFree.take(80).ifBlank { e.diaryBest.take(80) } }
                        Surface(
                            onClick = { onSelectDate(e.date) },
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLowest,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(modifier = Modifier.fillMaxWidth()) {
                                Box(
                                    modifier = Modifier
                                        .width(4.dp)
                                        .height(58.dp)
                                        .background(BurnishedGold)
                                )
                                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                                    Text(
                                        text = e.date,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Text(
                                        text = snippet,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 2,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text(strings.deleteDayTitle) },
            text = { Text(strings.deleteDayConfirm) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirm = false
                        onDeleteDay()
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                ) { Text(strings.delete) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text(strings.cancel) }
            },
        )
    }
}
