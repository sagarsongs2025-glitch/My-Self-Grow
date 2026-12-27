package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.EaseInOutSine
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.DailyEntry
import com.example.data.FearReality
import com.example.ui.components.BotanicalCard
import com.example.ui.components.CardHeaderRow
import com.example.ui.components.LabeledTextField
import com.example.ui.components.PrimaryForestButton
import com.example.ui.components.SliderRowField
import com.example.ui.strings.AppStrings
import com.example.ui.theme.BurnishedGold
import com.example.ui.theme.ForestDark
import com.example.ui.theme.ForestSoft
import com.example.ui.viewmodel.MainUiState
import com.example.ui.viewmodel.TrackSubTab
import kotlinx.coroutines.delay

@Composable
fun TrackScreen(
    state: MainUiState,
    strings: AppStrings,
    onSelectSubTab: (TrackSubTab) -> Unit,
    onUpdateEntry: (Boolean, (DailyEntry) -> DailyEntry) -> Unit,
    onSaveToast: () -> Unit,
    onGratitudeSearchChange: (String) -> Unit,
    onJumpToDate: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val score = state.activeScore
    val entry = state.activeEntry

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Scrollable Category Pills
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            TrackPill(
                label = strings.tabLoa,
                icon = Icons.Rounded.AutoAwesome,
                selected = state.activeTrackTab == TrackSubTab.LOA,
                onClick = { onSelectSubTab(TrackSubTab.LOA) },
                testTag = "pill_loa",
            )
            TrackPill(
                label = strings.tabFear,
                icon = Icons.Rounded.Shield,
                selected = state.activeTrackTab == TrackSubTab.FEAR,
                onClick = { onSelectSubTab(TrackSubTab.FEAR) },
                testTag = "pill_fear",
            )
            TrackPill(
                label = strings.tabMind,
                icon = Icons.Rounded.SelfImprovement,
                selected = state.activeTrackTab == TrackSubTab.MIND,
                onClick = { onSelectSubTab(TrackSubTab.MIND) },
                testTag = "pill_mind",
            )
            TrackPill(
                label = strings.tabLearn,
                icon = Icons.Rounded.MenuBook,
                selected = state.activeTrackTab == TrackSubTab.LEARN,
                onClick = { onSelectSubTab(TrackSubTab.LEARN) },
                testTag = "pill_learn",
            )
            TrackPill(
                label = strings.tabGrat,
                icon = Icons.Rounded.VolunteerActivism,
                selected = state.activeTrackTab == TrackSubTab.GRAT,
                onClick = { onSelectSubTab(TrackSubTab.GRAT) },
                testTag = "pill_grat",
            )
        }

        val fieldResetKey = "${state.activeDate}_${state.dataResetCounter}"
        AnimatedContent(targetState = state.activeTrackTab, label = "trackPane") { tab ->
            when (tab) {
                TrackSubTab.LOA -> LoaPane(
                    entry = entry,
                    pts = score.loa,
                    strings = strings,
                    resetKey = fieldResetKey,
                    onUpdate = onUpdateEntry,
                    onSaveToast = {
                        onUpdateEntry(true) { it.copy(loaTouched = true) }
                    },
                )
                TrackSubTab.FEAR -> FearPane(
                    entry = entry,
                    pts = score.fear,
                    strings = strings,
                    resetKey = fieldResetKey,
                    onUpdate = onUpdateEntry,
                    onSaveToast = {
                        onUpdateEntry(true) { it.copy(fearTouched = true) }
                    },
                )
                TrackSubTab.MIND -> MindfulnessPane(
                    entry = entry,
                    pts = score.mind,
                    strings = strings,
                    onUpdate = onUpdateEntry,
                    onSaveToast = {
                        onUpdateEntry(true) { it.copy(mindTouched = true) }
                    },
                )
                TrackSubTab.LEARN -> LearningPane(
                    entry = entry,
                    pts = score.learn,
                    strings = strings,
                    resetKey = fieldResetKey,
                    onUpdate = onUpdateEntry,
                    onSaveToast = onSaveToast,
                )
                TrackSubTab.GRAT -> GratitudePane(
                    state = state,
                    entry = entry,
                    pts = score.grat,
                    strings = strings,
                    resetKey = fieldResetKey,
                    onUpdate = onUpdateEntry,
                    onSaveToast = onSaveToast,
                    onSearchChange = onGratitudeSearchChange,
                    onJumpToDate = onJumpToDate,
                )
            }
        }
    }
}

@Composable
private fun TrackPill(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = {
            Text(text = label, style = MaterialTheme.typography.labelLarge)
        },
        leadingIcon = {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
            )
        },
        shape = CircleShape,
        colors = FilterChipDefaults.filterChipColors(
            containerColor = MaterialTheme.colorScheme.surface,
            labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
            iconColor = MaterialTheme.colorScheme.onSurfaceVariant,
            selectedContainerColor = MaterialTheme.colorScheme.primary,
            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
            selectedLeadingIconColor = BurnishedGold,
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            borderColor = MaterialTheme.colorScheme.outline,
            selectedBorderColor = MaterialTheme.colorScheme.primary,
        ),
        modifier = Modifier.testTag(testTag),
    )
}

@Composable
private fun LoaPane(
    entry: DailyEntry,
    pts: Int,
    strings: AppStrings,
    resetKey: String,
    onUpdate: (Boolean, (DailyEntry) -> DailyEntry) -> Unit,
    onSaveToast: () -> Unit,
) {
    BotanicalCard {
        CardHeaderRow(title = strings.loaTitle, badge = "$pts/20")
        strings.loaQuestions.forEachIndexed { idx, label ->
            val currentVal = entry.loaQ.getOrElse(idx) { 5 }
            SliderRowField(
                label = label,
                value = currentVal,
                onValueChange = { v ->
                    onUpdate(false) { cur ->
                        val nextQ = cur.loaQ.toMutableList()
                        while (nextQ.size < 6) nextQ.add(5)
                        nextQ[idx] = v
                        cur.copy(loaQ = nextQ, loaTouched = true)
                    }
                },
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        LabeledTextField(
            label = strings.loaJournalPrompt,
            value = entry.loaJournal,
            onValueChange = { v ->
                onUpdate(false) { cur -> cur.copy(loaJournal = v, loaTouched = cur.loaTouched || v.isNotBlank()) }
            },
            placeholder = strings.writePlaceholder,
            minLines = 3,
            resetKey = resetKey,
            testTag = "loa_journal_input",
        )
        PrimaryForestButton(
            text = strings.saveLoa,
            onClick = onSaveToast,
            modifier = Modifier.fillMaxWidth(),
            testTag = "save_loa_button",
        )
    }
}

@Composable
private fun FearPane(
    entry: DailyEntry,
    pts: Int,
    strings: AppStrings,
    resetKey: String,
    onUpdate: (Boolean, (DailyEntry) -> DailyEntry) -> Unit,
    onSaveToast: () -> Unit,
) {
    BotanicalCard {
        CardHeaderRow(title = strings.fearTitle, badge = "$pts/15")
        LabeledTextField(
            label = strings.fearWhat,
            value = entry.fearWhat,
            onValueChange = { v -> onUpdate(false) { it.copy(fearWhat = v, fearTouched = true) } },
            placeholder = strings.writePlaceholder,
            minLines = 2,
            resetKey = resetKey,
        )
        Text(
            text = strings.fearReality,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(bottom = 6.dp),
        )
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            listOf(
                FearReality.IMAGINATION to strings.fearImagination,
                FearReality.REALITY to strings.fearReal,
                FearReality.BOTH to strings.fearBoth,
            ).forEach { (option, label) ->
                val selected = entry.fearReality == option.value
                FilterChip(
                    selected = selected,
                    onClick = {
                        val next = if (selected) "" else option.value
                        onUpdate(false) { it.copy(fearReality = next, fearTouched = true) }
                    },
                    label = { Text(label, style = MaterialTheme.typography.labelMedium) },
                    modifier = Modifier.weight(1f),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    ),
                )
            }
        }
        LabeledTextField(
            label = strings.fearAvoid,
            value = entry.fearAvoid,
            onValueChange = { v -> onUpdate(false) { it.copy(fearAvoid = v, fearTouched = true) } },
            resetKey = resetKey,
        )
        LabeledTextField(
            label = strings.fearUncomf,
            value = entry.fearUncomf,
            onValueChange = { v -> onUpdate(false) { it.copy(fearUncomf = v, fearTouched = true) } },
            resetKey = resetKey,
        )
        LabeledTextField(
            label = strings.fearWorry,
            value = entry.fearWorry,
            onValueChange = { v -> onUpdate(false) { it.copy(fearWorry = v, fearTouched = true) } },
            minLines = 2,
            resetKey = resetKey,
        )
        SliderRowField(
            label = strings.fearRating,
            value = entry.fearRating,
            onValueChange = { v -> onUpdate(false) { it.copy(fearRating = v, fearTouched = true) } },
        )
        LabeledTextField(
            label = strings.fearFaced,
            value = entry.fearFaced,
            onValueChange = { v -> onUpdate(false) { it.copy(fearFaced = v, fearTouched = true) } },
            minLines = 2,
            resetKey = resetKey,
        )
        PrimaryForestButton(
            text = strings.saveFear,
            onClick = onSaveToast,
            modifier = Modifier.fillMaxWidth(),
            testTag = "save_fear_button",
        )
    }
}

@Composable
private fun MindfulnessPane(
    entry: DailyEntry,
    pts: Int,
    strings: AppStrings,
    onUpdate: (Boolean, (DailyEntry) -> DailyEntry) -> Unit,
    onSaveToast: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        BotanicalCard {
            CardHeaderRow(title = strings.mindTitle, badge = "$pts/20")
            strings.mindQuestions.forEachIndexed { idx, label ->
                val v = entry.mindQ.getOrElse(idx) { 5 }
                SliderRowField(
                    label = label,
                    value = v,
                    onValueChange = { newVal ->
                        onUpdate(false) { cur ->
                            val nextQ = cur.mindQ.toMutableList()
                            while (nextQ.size < 5) nextQ.add(5)
                            nextQ[idx] = newVal
                            cur.copy(mindQ = nextQ, mindTouched = true)
                        }
                    },
                )
            }
            SliderRowField(
                label = strings.mindRating,
                value = entry.mindRating,
                onValueChange = { v -> onUpdate(false) { it.copy(mindRating = v, mindTouched = true) } },
            )
            Spacer(modifier = Modifier.height(6.dp))
            PrimaryForestButton(
                text = strings.saveMind,
                onClick = onSaveToast,
                modifier = Modifier.fillMaxWidth(),
                testTag = "save_mind_button",
            )
        }

        // Interactive 4-4-4-4 Box Breathing Card
        BoxBreathingCard(strings = strings)
    }
}

@Composable
private fun BoxBreathingCard(strings: AppStrings) {
    var running by remember { mutableStateOf(false) }
    var phaseIndex by remember { mutableIntStateOf(0) } // 0 Inhale, 1 Hold, 2 Exhale, 3 Hold
    var secondsLeft by remember { mutableIntStateOf(4) }

    LaunchedEffect(running) {
        if (!running) {
            phaseIndex = 0
            secondsLeft = 4
            return@LaunchedEffect
        }
        while (running) {
            for (s in 4 downTo 1) {
                secondsLeft = s
                delay(1000L)
            }
            phaseIndex = (phaseIndex + 1) % 4
        }
    }

    val targetScale = when {
        !running -> 1f
        phaseIndex == 0 || phaseIndex == 1 -> 1.24f
        else -> 0.86f
    }
    val circleScale by animateFloatAsState(
        targetValue = targetScale,
        animationSpec = tween(durationMillis = 1200, easing = EaseInOutSine),
        label = "breathCircleScale",
    )
    val phaseText = when {
        !running -> strings.breathReady
        phaseIndex == 0 -> strings.breathInhale
        phaseIndex == 1 -> strings.breathHold
        phaseIndex == 2 -> strings.breathExhale
        else -> strings.breathHold
    }

    BotanicalCard {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(MaterialTheme.colorScheme.primaryContainer)
                .padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = strings.breathTitle,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
            Spacer(modifier = Modifier.height(22.dp))
            Box(
                modifier = Modifier.size(152.dp),
                contentAlignment = Alignment.Center,
            ) {
                // Soft outer halo ring
                Box(
                    modifier = Modifier
                        .size(116.dp)
                        .scale(circleScale * 1.12f)
                        .clip(CircleShape)
                        .background(BurnishedGold.copy(alpha = 0.22f)),
                )
                Box(
                    modifier = Modifier
                        .size(106.dp)
                        .scale(circleScale)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(listOf(ForestSoft, ForestDark))
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = phaseText,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                            textAlign = TextAlign.Center,
                        )
                        if (running) {
                            Text(
                                text = "${secondsLeft}s",
                                style = MaterialTheme.typography.labelMedium,
                                color = BurnishedGold,
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = if (running) "$phaseText • ${secondsLeft}s" else strings.breathPressStart,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = { running = true },
                    enabled = !running,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.testTag("breath_start_button"),
                ) {
                    Text(strings.start)
                }
                OutlinedButton(
                    onClick = { running = false },
                    enabled = running,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.testTag("breath_stop_button"),
                ) {
                    Text(strings.stop)
                }
            }
        }
    }
}

@Composable
private fun LearningPane(
    entry: DailyEntry,
    pts: Int,
    strings: AppStrings,
    resetKey: String,
    onUpdate: (Boolean, (DailyEntry) -> DailyEntry) -> Unit,
    onSaveToast: () -> Unit,
) {
    var learnDraft by remember { mutableStateOf("") }
    var achDraft by remember { mutableStateOf("") }

    BotanicalCard {
        CardHeaderRow(title = strings.learnTitle, badge = "$pts/20")

        // New Learnings chip list
        MultiAddSection(
            label = strings.newLearnings,
            draft = learnDraft,
            onDraftChange = { learnDraft = it },
            placeholder = strings.addPlaceholder,
            items = entry.learnings,
            onAdd = {
                val trimmed = learnDraft.trim()
                if (trimmed.isNotEmpty()) {
                    onUpdate(false) { cur -> cur.copy(learnings = cur.learnings + trimmed) }
                    learnDraft = ""
                }
            },
            onRemove = { idx ->
                onUpdate(false) { cur ->
                    cur.copy(learnings = cur.learnings.filterIndexed { i, _ -> i != idx })
                }
            },
            testTagPrefix = "learning",
        )

        // Achievements chip list
        MultiAddSection(
            label = strings.achievements,
            draft = achDraft,
            onDraftChange = { achDraft = it },
            placeholder = strings.addPlaceholder,
            items = entry.achievements,
            onAdd = {
                val trimmed = achDraft.trim()
                if (trimmed.isNotEmpty()) {
                    onUpdate(false) { cur -> cur.copy(achievements = cur.achievements + trimmed) }
                    achDraft = ""
                }
            },
            onRemove = { idx ->
                onUpdate(false) { cur ->
                    cur.copy(achievements = cur.achievements.filterIndexed { i, _ -> i != idx })
                }
            },
            testTagPrefix = "achievement",
        )

        LabeledTextField(
            label = strings.skillPracticed,
            value = entry.learnSkill,
            onValueChange = { v -> onUpdate(false) { it.copy(learnSkill = v) } },
            resetKey = resetKey,
        )
        LabeledTextField(
            label = strings.taskCompleted,
            value = entry.learnTask,
            onValueChange = { v -> onUpdate(false) { it.copy(learnTask = v) } },
            resetKey = resetKey,
        )
        LabeledTextField(
            label = strings.biggestAchievement,
            value = entry.learnBig,
            onValueChange = { v -> onUpdate(false) { it.copy(learnBig = v) } },
            resetKey = resetKey,
        )
        LabeledTextField(
            label = strings.mistakeLesson,
            value = entry.learnMistakeLesson,
            onValueChange = { v -> onUpdate(false) { it.copy(learnMistakeLesson = v) } },
            resetKey = resetKey,
        )
        LabeledTextField(
            label = strings.goalAction,
            value = entry.learnGoal,
            onValueChange = { v -> onUpdate(false) { it.copy(learnGoal = v) } },
            resetKey = resetKey,
        )
        PrimaryForestButton(
            text = strings.saveLearn,
            onClick = onSaveToast,
            modifier = Modifier.fillMaxWidth(),
            testTag = "save_learn_button",
        )
    }
}

@Composable
private fun MultiAddSection(
    label: String,
    draft: String,
    onDraftChange: (String) -> Unit,
    placeholder: String,
    items: List<String>,
    onAdd: () -> Unit,
    onRemove: (Int) -> Unit,
    testTagPrefix: String,
) {
    Column(modifier = Modifier.fillMaxWidth().padding(bottom = 14.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(bottom = 6.dp),
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedTextField(
                value = draft,
                onValueChange = onDraftChange,
                placeholder = { Text(placeholder, style = MaterialTheme.typography.bodySmall) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                ),
                modifier = Modifier.weight(1f).testTag("${testTagPrefix}_input"),
            )
            Surface(
                onClick = onAdd,
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(50.dp).testTag("${testTagPrefix}_add_button"),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Add",
                        tint = MaterialTheme.colorScheme.onPrimary,
                    )
                }
            }
        }
        if (items.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                items.forEachIndexed { idx, text ->
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(start = 12.dp, end = 4.dp, top = 2.dp, bottom = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = text,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f),
                            )
                            IconButton(onClick = { onRemove(idx) }) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Remove",
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GratitudePane(
    state: MainUiState,
    entry: DailyEntry,
    pts: Int,
    strings: AppStrings,
    resetKey: String,
    onUpdate: (Boolean, (DailyEntry) -> DailyEntry) -> Unit,
    onSaveToast: () -> Unit,
    onSearchChange: (String) -> Unit,
    onJumpToDate: (String) -> Unit,
) {
    val matches = remember(state.entries, state.gratitudeSearch) {
        val q = state.gratitudeSearch.trim().lowercase()
        state.entries.values
            .sortedByDescending { it.date }
            .filter { e ->
                val joined = listOf(e.grat1, e.grat2, e.grat3, e.gratPerson, e.gratMoment, e.gratWhy)
                    .joinToString(" ").trim()
                joined.isNotEmpty() && (q.isEmpty() || joined.lowercase().contains(q))
            }
            .take(15)
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        BotanicalCard {
            CardHeaderRow(title = strings.gratTitle, badge = "$pts/15")
            LabeledTextField(strings.grat1, entry.grat1, { v -> onUpdate(false) { it.copy(grat1 = v) } }, resetKey = resetKey)
            LabeledTextField(strings.grat2, entry.grat2, { v -> onUpdate(false) { it.copy(grat2 = v) } }, resetKey = resetKey)
            LabeledTextField(strings.grat3, entry.grat3, { v -> onUpdate(false) { it.copy(grat3 = v) } }, resetKey = resetKey)
            LabeledTextField(strings.gratPerson, entry.gratPerson, { v -> onUpdate(false) { it.copy(gratPerson = v) } }, resetKey = resetKey)
            LabeledTextField(strings.gratGranted, entry.gratGranted, { v -> onUpdate(false) { it.copy(gratGranted = v) } }, resetKey = resetKey)
            LabeledTextField(strings.gratMoment, entry.gratMoment, { v -> onUpdate(false) { it.copy(gratMoment = v) } }, resetKey = resetKey)
            LabeledTextField(
                label = strings.gratWhy,
                value = entry.gratWhy,
                onValueChange = { v -> onUpdate(false) { it.copy(gratWhy = v) } },
                minLines = 3,
                resetKey = resetKey,
            )
            PrimaryForestButton(
                text = strings.saveGrat,
                onClick = onSaveToast,
                modifier = Modifier.fillMaxWidth(),
                testTag = "save_grat_button",
            )
        }

        // Searchable Gratitude History
        BotanicalCard {
            CardHeaderRow(title = strings.searchGrat)
            OutlinedTextField(
                value = state.gratitudeSearch,
                onValueChange = onSearchChange,
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                placeholder = { Text(strings.searchGrat, style = MaterialTheme.typography.bodyMedium) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().testTag("gratitude_search_input"),
            )
            Spacer(modifier = Modifier.height(10.dp))
            if (matches.isEmpty()) {
                Text(
                    text = strings.emptyGratHistory,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 8.dp),
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    matches.forEach { item ->
                        val summary = listOf(item.grat1, item.grat2, item.grat3)
                            .filter { it.isNotBlank() }
                            .joinToString(" • ")
                            .ifBlank { item.gratWhy.ifBlank { item.gratMoment } }
                        Surface(
                            onClick = { onJumpToDate(item.date) },
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLowest,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(modifier = Modifier.fillMaxWidth()) {
                                Box(
                                    modifier = Modifier
                                        .width(4.dp)
                                        .height(54.dp)
                                        .background(BurnishedGold)
                                )
                                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                                    Text(
                                        text = item.date,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Text(
                                        text = summary,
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
}
