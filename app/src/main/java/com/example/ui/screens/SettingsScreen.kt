package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.ReminderSlot
import com.example.ui.components.BotanicalCard
import com.example.ui.components.CardHeaderRow
import com.example.ui.strings.AppStrings
import com.example.ui.theme.BurnishedGold
import com.example.ui.theme.ForestDark
import com.example.ui.theme.ThemeMode
import com.example.ui.viewmodel.MainUiState
import com.example.ui.viewmodel.todayDateString

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    state: MainUiState,
    strings: AppStrings,
    onUpdateReminder: (ReminderSlot, String, Boolean) -> Unit,
    onNotificationDenied: () -> Unit,
    onSetPin: (String) -> Boolean,
    onClearPin: () -> Unit,
    onLockNow: () -> Unit,
    onSetLanguage: (String) -> Unit,
    onSetThemeMode: (ThemeMode) -> Unit,
    onBuildJson: () -> String,
    onBuildCsv: () -> String,
    onNotifyExported: () -> Unit,
    onRestoreJson: (String) -> Unit,
    onWipeAllData: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val settings = state.settings
    var pinDraft by remember { mutableStateOf("") }
    var showWipeConfirm by remember { mutableStateOf(false) }
    var activeTimePickerSlot by remember { mutableStateOf<ReminderSlot?>(null) }
    var pendingReminderToggle by remember { mutableStateOf<Pair<ReminderSlot, String>?>(null) }

    val notifPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        val pending = pendingReminderToggle
        pendingReminderToggle = null
        if (granted && pending != null) {
            onUpdateReminder(pending.first, pending.second, true)
        } else if (!granted) {
            onNotificationDenied()
        }
    }

    val exportJsonLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(onBuildJson().toByteArray(Charsets.UTF_8))
                }
            }.onSuccess { onNotifyExported() }
        }
    }

    val exportCsvLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(onBuildCsv().toByteArray(Charsets.UTF_8))
                }
            }.onSuccess { onNotifyExported() }
        }
    }

    val importJsonLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            val content = runCatching {
                context.contentResolver.openInputStream(uri)?.use { input ->
                    input.bufferedReader(Charsets.UTF_8).readText()
                }
            }.getOrNull()
            if (content != null) {
                onRestoreJson(content)
            }
        }
    }

    fun requestEnableReminder(slot: ReminderSlot, time: String) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context, Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (granted) {
                onUpdateReminder(slot, time, true)
            } else {
                pendingReminderToggle = slot to time
                notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        } else {
            onUpdateReminder(slot, time, true)
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Reminders Card
        BotanicalCard {
            CardHeaderRow(title = strings.remindersTitle)
            ReminderRow(
                label = strings.morning,
                time = settings.morningTime,
                enabled = settings.morningEnabled,
                onClickTime = { activeTimePickerSlot = ReminderSlot.MORNING },
                onToggle = { enable ->
                    if (enable) requestEnableReminder(ReminderSlot.MORNING, settings.morningTime)
                    else onUpdateReminder(ReminderSlot.MORNING, settings.morningTime, false)
                },
            )
            ReminderRow(
                label = strings.afternoon,
                time = settings.afternoonTime,
                enabled = settings.afternoonEnabled,
                onClickTime = { activeTimePickerSlot = ReminderSlot.AFTERNOON },
                onToggle = { enable ->
                    if (enable) requestEnableReminder(ReminderSlot.AFTERNOON, settings.afternoonTime)
                    else onUpdateReminder(ReminderSlot.AFTERNOON, settings.afternoonTime, false)
                },
            )
            ReminderRow(
                label = strings.night,
                time = settings.nightTime,
                enabled = settings.nightEnabled,
                onClickTime = { activeTimePickerSlot = ReminderSlot.NIGHT },
                onToggle = { enable ->
                    if (enable) requestEnableReminder(ReminderSlot.NIGHT, settings.nightTime)
                    else onUpdateReminder(ReminderSlot.NIGHT, settings.nightTime, false)
                },
            )
        }

        // PIN Lock Card
        BotanicalCard {
            CardHeaderRow(
                title = strings.pinLockTitle,
                badge = if (settings.hasPin) strings.pinActiveStatus else strings.pinOffStatus,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = pinDraft,
                    onValueChange = { if (it.length <= 4 && it.all(Char::isDigit)) pinDraft = it },
                    placeholder = { Text(strings.pinPlaceholder) },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).testTag("new_pin_input"),
                )
                Button(
                    onClick = {
                        if (onSetPin(pinDraft)) pinDraft = ""
                    },
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                    modifier = Modifier.testTag("set_pin_button"),
                ) {
                    Text(strings.setPin)
                }
            }
            if (settings.hasPin) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedButton(
                        onClick = onLockNow,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f).testTag("lock_now_button"),
                    ) {
                        Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.lockNow)
                    }
                    OutlinedButton(
                        onClick = onClearPin,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f).testTag("clear_pin_button"),
                    ) {
                        Text(strings.clearPin)
                    }
                }
            }
        }

        // Language & Theme Card
        BotanicalCard {
            CardHeaderRow(title = strings.appearanceTitle)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 8.dp),
            ) {
                Icon(Icons.Rounded.Palette, contentDescription = null, tint = BurnishedGold, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(strings.languageLabel, style = MaterialTheme.typography.titleSmall)
            }
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilterChip(
                    selected = settings.isHindi,
                    onClick = { onSetLanguage("hi") },
                    label = { Text("हिंदी") },
                    modifier = Modifier.weight(1f),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                )
                FilterChip(
                    selected = !settings.isHindi,
                    onClick = { onSetLanguage("en") },
                    label = { Text("English") },
                    modifier = Modifier.weight(1f),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf(
                    ThemeMode.SYSTEM to strings.themeSystem,
                    ThemeMode.LIGHT to strings.themeLight,
                    ThemeMode.DARK to strings.themeDark,
                ).forEach { (mode, label) ->
                    FilterChip(
                        selected = settings.themeMode == mode,
                        onClick = { onSetThemeMode(mode) },
                        label = { Text(label) },
                        modifier = Modifier.weight(1f),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        ),
                    )
                }
            }
        }

        // Backup & Export Card
        BotanicalCard {
            CardHeaderRow(title = strings.backupTitle)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = { exportJsonLauncher.launch("my-life-growth-${todayDateString()}.json") },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).testTag("export_json_button"),
                ) {
                    Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(strings.exportJson)
                }
                Button(
                    onClick = { exportCsvLauncher.launch("my-life-growth-${todayDateString()}.csv") },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BurnishedGold,
                        contentColor = ForestDark,
                    ),
                    modifier = Modifier.weight(1f).testTag("export_csv_button"),
                ) {
                    Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(strings.exportCsv)
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedButton(
                onClick = { importJsonLauncher.launch(arrayOf("application/json", "*/*")) },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().testTag("restore_json_button"),
            ) {
                Icon(Icons.Rounded.UploadFile, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(strings.restoreJson)
            }
            Spacer(modifier = Modifier.height(10.dp))
            Button(
                onClick = { showWipeConfirm = true },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError,
                ),
                modifier = Modifier.fillMaxWidth().testTag("wipe_all_button"),
            ) {
                Icon(Icons.Rounded.DeleteForever, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(strings.deleteAllData)
            }
        }
    }

    // Time picker modal
    val pickerSlot = activeTimePickerSlot
    if (pickerSlot != null) {
        val currentTime = when (pickerSlot) {
            ReminderSlot.MORNING -> settings.morningTime
            ReminderSlot.AFTERNOON -> settings.afternoonTime
            ReminderSlot.NIGHT -> settings.nightTime
        }
        val currentEnabled = when (pickerSlot) {
            ReminderSlot.MORNING -> settings.morningEnabled
            ReminderSlot.AFTERNOON -> settings.afternoonEnabled
            ReminderSlot.NIGHT -> settings.nightEnabled
        }
        val parts = currentTime.split(":")
        val tpState = rememberTimePickerState(
            initialHour = parts.getOrNull(0)?.toIntOrNull()?.coerceIn(0, 23) ?: 8,
            initialMinute = parts.getOrNull(1)?.toIntOrNull()?.coerceIn(0, 59) ?: 0,
            is24Hour = false,
        )
        AlertDialog(
            onDismissRequest = { activeTimePickerSlot = null },
            confirmButton = {
                TextButton(onClick = {
                    val hhmm = "%02d:%02d".format(tpState.hour, tpState.minute)
                    onUpdateReminder(pickerSlot, hhmm, currentEnabled)
                    activeTimePickerSlot = null
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { activeTimePickerSlot = null }) { Text(strings.cancel) }
            },
            text = { TimePicker(state = tpState) },
        )
    }

    if (showWipeConfirm) {
        AlertDialog(
            onDismissRequest = { showWipeConfirm = false },
            title = { Text(strings.deleteAllTitle) },
            text = { Text(strings.deleteAllConfirm) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showWipeConfirm = false
                        onWipeAllData()
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                ) { Text(strings.deleteAllData) }
            },
            dismissButton = {
                TextButton(onClick = { showWipeConfirm = false }) { Text(strings.cancel) }
            },
        )
    }
}

@Composable
private fun ReminderRow(
    label: String,
    time: String,
    enabled: Boolean,
    onClickTime: () -> Unit,
    onToggle: (Boolean) -> Unit,
) {
    Surface(
        onClick = onClickTime,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.Alarm,
                    contentDescription = null,
                    tint = if (enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = formatTime12h(time),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
            Switch(
                checked = enabled,
                onCheckedChange = onToggle,
                colors = SwitchDefaults.colors(
                    checkedTrackColor = MaterialTheme.colorScheme.primary,
                    checkedThumbColor = BurnishedGold,
                ),
            )
        }
    }
}

private fun formatTime12h(hhmm: String): String {
    val parts = hhmm.split(":")
    val h = parts.getOrNull(0)?.toIntOrNull() ?: return hhmm
    val m = parts.getOrNull(1)?.toIntOrNull() ?: 0
    val ampm = if (h >= 12) "PM" else "AM"
    val h12 = when {
        h == 0 -> 12
        h > 12 -> h - 12
        else -> h
    }
    return "%d:%02d %s".format(h12, m, ampm)
}
