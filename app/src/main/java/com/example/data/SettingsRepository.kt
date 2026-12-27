package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.security.MessageDigest

private val Context.settingsDataStore by preferencesDataStore(name = "mbs_settings")

data class UserSettings(
    val lang: String = "hi", // "hi" or "en"
    val pinHash: String = "",
    val pinSalt: String = "",
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val morningTime: String = "07:00",
    val morningEnabled: Boolean = false,
    val afternoonTime: String = "14:00",
    val afternoonEnabled: Boolean = false,
    val nightTime: String = "21:30",
    val nightEnabled: Boolean = false,
) {
    val isHindi: Boolean get() = lang == "hi"
    val hasPin: Boolean get() = pinHash.isNotEmpty()
}

class SettingsRepository(private val context: Context) {
    private object Keys {
        val LANG = stringPreferencesKey("lang")
        val PIN_HASH = stringPreferencesKey("pin_hash")
        val PIN_SALT = stringPreferencesKey("pin_salt")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val MORNING_TIME = stringPreferencesKey("morning_time")
        val MORNING_ENABLED = booleanPreferencesKey("morning_enabled")
        val AFTERNOON_TIME = stringPreferencesKey("afternoon_time")
        val AFTERNOON_ENABLED = booleanPreferencesKey("afternoon_enabled")
        val NIGHT_TIME = stringPreferencesKey("night_time")
        val NIGHT_ENABLED = booleanPreferencesKey("night_enabled")
    }

    val settings: Flow<UserSettings> = context.settingsDataStore.data.map { prefs ->
        val themeRaw = prefs[Keys.THEME_MODE] ?: ThemeMode.SYSTEM.name
        val theme = ThemeMode.entries.firstOrNull { it.name == themeRaw } ?: ThemeMode.SYSTEM
        UserSettings(
            lang = prefs[Keys.LANG] ?: "hi",
            pinHash = prefs[Keys.PIN_HASH] ?: "",
            pinSalt = prefs[Keys.PIN_SALT] ?: "",
            themeMode = theme,
            morningTime = prefs[Keys.MORNING_TIME] ?: "07:00",
            morningEnabled = prefs[Keys.MORNING_ENABLED] ?: false,
            afternoonTime = prefs[Keys.AFTERNOON_TIME] ?: "14:00",
            afternoonEnabled = prefs[Keys.AFTERNOON_ENABLED] ?: false,
            nightTime = prefs[Keys.NIGHT_TIME] ?: "21:30",
            nightEnabled = prefs[Keys.NIGHT_ENABLED] ?: false,
        )
    }

    suspend fun setLanguage(lang: String) {
        context.settingsDataStore.edit { it[Keys.LANG] = if (lang == "en") "en" else "hi" }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.settingsDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setPin(pin: String) {
        val salt = java.util.UUID.randomUUID().toString()
        val hash = hashPin(pin, salt)
        context.settingsDataStore.edit {
            it[Keys.PIN_SALT] = salt
            it[Keys.PIN_HASH] = hash
        }
    }

    suspend fun clearPin() {
        context.settingsDataStore.edit {
            it[Keys.PIN_SALT] = ""
            it[Keys.PIN_HASH] = ""
        }
    }

    fun verifyPin(inputPin: String, settings: UserSettings): Boolean {
        if (!settings.hasPin) return true
        return hashPin(inputPin, settings.pinSalt) == settings.pinHash
    }

    suspend fun updateReminder(slot: ReminderSlot, time: String, enabled: Boolean) {
        context.settingsDataStore.edit {
            when (slot) {
                ReminderSlot.MORNING -> {
                    it[Keys.MORNING_TIME] = time
                    it[Keys.MORNING_ENABLED] = enabled
                }
                ReminderSlot.AFTERNOON -> {
                    it[Keys.AFTERNOON_TIME] = time
                    it[Keys.AFTERNOON_ENABLED] = enabled
                }
                ReminderSlot.NIGHT -> {
                    it[Keys.NIGHT_TIME] = time
                    it[Keys.NIGHT_ENABLED] = enabled
                }
            }
        }
    }

    private fun hashPin(pin: String, salt: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest("$salt:$pin".toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }
}

enum class ReminderSlot(val requestCode: Int) {
    MORNING(1001),
    AFTERNOON(1002),
    NIGHT(1003),
}
