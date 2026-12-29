package com.rakin.rakinmobile.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.rakinDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "rakinmobile_settings"
)

class SettingsRepository(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val PALETTE = stringPreferencesKey("theme_palette")
        val DYNAMIC_COLOR = booleanPreferencesKey("use_dynamic_color")
        val WALLPAPER_ID = stringPreferencesKey("wallpaper_id")
        val CUSTOM_WALLPAPER_URI = stringPreferencesKey("custom_wallpaper_uri")
        val WALLPAPER_DIM = floatPreferencesKey("wallpaper_dim")
        val USE_24H = booleanPreferencesKey("use_24h_clock")
        val SHOW_SECONDS = booleanPreferencesKey("show_clock_seconds")
        val SHOW_PINNED_DOCK = booleanPreferencesKey("show_pinned_dock")
        val GRID_COLUMNS = intPreferencesKey("grid_columns")
        val ICON_SHAPE = stringPreferencesKey("icon_shape")
        val ENABLE_ANIMATIONS = booleanPreferencesKey("enable_animations")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val LANGUAGE = stringPreferencesKey("app_language")
        val PINNED_PACKAGES = stringSetPreferencesKey("pinned_packages")
        val PROFILE_NAME = stringPreferencesKey("profile_name")
        val PROFILE_ROLE = stringPreferencesKey("profile_role")
        val PROFILE_BIO = stringPreferencesKey("profile_bio")
        val NOTIFICATION_LOG = stringPreferencesKey("notification_log_v1")
    }

    val settingsFlow: Flow<UserSettings> = context.rakinDataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs ->
            UserSettings(
                themeMode = prefs[Keys.THEME_MODE]?.let { safeEnumValueOf<ThemeMode>(it) } ?: ThemeMode.SYSTEM,
                palette = prefs[Keys.PALETTE]?.let { safeEnumValueOf<ThemePalette>(it) } ?: ThemePalette.EMERALD,
                useDynamicColor = prefs[Keys.DYNAMIC_COLOR] ?: false,
                wallpaperId = prefs[Keys.WALLPAPER_ID] ?: "obsidian_pine",
                customWallpaperUri = prefs[Keys.CUSTOM_WALLPAPER_URI],
                wallpaperDim = (prefs[Keys.WALLPAPER_DIM] ?: 0.25f).coerceIn(0f, 0.85f),
                use24HourClock = prefs[Keys.USE_24H] ?: false,
                showClockSeconds = prefs[Keys.SHOW_SECONDS] ?: false,
                showPinnedDock = prefs[Keys.SHOW_PINNED_DOCK] ?: true,
                gridColumns = (prefs[Keys.GRID_COLUMNS] ?: 4).coerceIn(4, 5),
                iconShape = prefs[Keys.ICON_SHAPE]?.let { safeEnumValueOf<IconShapeStyle>(it) } ?: IconShapeStyle.ROUNDED,
                enableAnimations = prefs[Keys.ENABLE_ANIMATIONS] ?: true,
                notificationsEnabled = prefs[Keys.NOTIFICATIONS_ENABLED] ?: true,
                language = prefs[Keys.LANGUAGE]?.let { safeEnumValueOf<AppLanguage>(it) } ?: AppLanguage.ENGLISH,
                pinnedPackages = prefs[Keys.PINNED_PACKAGES] ?: emptySet(),
                profileName = prefs[Keys.PROFILE_NAME] ?: "RAKIN",
                profileRole = prefs[Keys.PROFILE_ROLE] ?: "Owner & Creator",
                profileBio = prefs[Keys.PROFILE_BIO] ?: "Customizing RAKINMOBILE on Android."
            )
        }

    val notificationsFlow: Flow<List<NotificationRecord>> = context.rakinDataStore.data
        .catch { exception ->
            if (exception is IOException) emit(emptyPreferences()) else throw exception
        }
        .map { prefs ->
            val raw = prefs[Keys.NOTIFICATION_LOG]
            if (raw.isNullOrBlank()) {
                defaultWelcomeNotifications()
            } else {
                decodeNotifications(raw)
            }
        }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.rakinDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setPalette(palette: ThemePalette) {
        context.rakinDataStore.edit { it[Keys.PALETTE] = palette.name }
    }

    suspend fun setDynamicColor(enabled: Boolean) {
        context.rakinDataStore.edit { it[Keys.DYNAMIC_COLOR] = enabled }
    }

    suspend fun setWallpaperPreset(id: String) {
        context.rakinDataStore.edit {
            it[Keys.WALLPAPER_ID] = id
            it.remove(Keys.CUSTOM_WALLPAPER_URI)
        }
    }

    suspend fun setCustomWallpaperUri(uri: String?) {
        context.rakinDataStore.edit {
            if (uri.isNullOrBlank()) {
                it.remove(Keys.CUSTOM_WALLPAPER_URI)
            } else {
                it[Keys.CUSTOM_WALLPAPER_URI] = uri
            }
        }
    }

    suspend fun setWallpaperDim(dim: Float) {
        context.rakinDataStore.edit { it[Keys.WALLPAPER_DIM] = dim.coerceIn(0f, 0.85f) }
    }

    suspend fun setUse24HourClock(use24h: Boolean) {
        context.rakinDataStore.edit { it[Keys.USE_24H] = use24h }
    }

    suspend fun setShowClockSeconds(show: Boolean) {
        context.rakinDataStore.edit { it[Keys.SHOW_SECONDS] = show }
    }

    suspend fun setShowPinnedDock(show: Boolean) {
        context.rakinDataStore.edit { it[Keys.SHOW_PINNED_DOCK] = show }
    }

    suspend fun setGridColumns(columns: Int) {
        context.rakinDataStore.edit { it[Keys.GRID_COLUMNS] = columns.coerceIn(4, 5) }
    }

    suspend fun setIconShape(shape: IconShapeStyle) {
        context.rakinDataStore.edit { it[Keys.ICON_SHAPE] = shape.name }
    }

    suspend fun setEnableAnimations(enabled: Boolean) {
        context.rakinDataStore.edit { it[Keys.ENABLE_ANIMATIONS] = enabled }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.rakinDataStore.edit { it[Keys.NOTIFICATIONS_ENABLED] = enabled }
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.rakinDataStore.edit { it[Keys.LANGUAGE] = language.name }
    }

    suspend fun togglePinnedPackage(packageName: String) {
        context.rakinDataStore.edit { prefs ->
            val current = prefs[Keys.PINNED_PACKAGES]?.toMutableSet() ?: mutableSetOf()
            if (current.contains(packageName)) {
                current.remove(packageName)
            } else if (current.size < 8) {
                current.add(packageName)
            }
            prefs[Keys.PINNED_PACKAGES] = current
        }
    }

    suspend fun saveProfile(name: String, role: String, bio: String) {
        context.rakinDataStore.edit { prefs ->
            prefs[Keys.PROFILE_NAME] = name.trim().ifBlank { "RAKIN" }
            prefs[Keys.PROFILE_ROLE] = role.trim()
            prefs[Keys.PROFILE_BIO] = bio.trim()
        }
    }

    suspend fun saveNotifications(items: List<NotificationRecord>) {
        context.rakinDataStore.edit { prefs ->
            prefs[Keys.NOTIFICATION_LOG] = encodeNotifications(items)
        }
    }

    suspend fun resetAllDefaults() {
        context.rakinDataStore.edit { prefs ->
            prefs.clear()
        }
    }

    private inline fun <reified T : Enum<T>> safeEnumValueOf(value: String): T? {
        return try {
            enumValueOf<T>(value)
        } catch (_: IllegalArgumentException) {
            null
        }
    }

    private fun defaultWelcomeNotifications(): List<NotificationRecord> {
        val now = System.currentTimeMillis()
        return listOf(
            NotificationRecord(
                id = "welcome_1",
                title = "Welcome to RAKINMOBILE",
                message = "Made by RAKIN. Long press any app on Home to pin it to your shortcuts dock.",
                timestampMillis = now - 120_000L,
                isRead = false,
                category = "Welcome"
            ),
            NotificationRecord(
                id = "oppo_tip_2",
                title = "Display optimization active",
                message = "Edge-to-edge cutout insets and smooth Compose animations are configured for your screen.",
                timestampMillis = now - 3_600_000L,
                isRead = true,
                category = "Device"
            )
        )
    }

    private fun encodeNotifications(items: List<NotificationRecord>): String {
        if (items.isEmpty()) return "EMPTY"
        return items.take(40).joinToString(separator = "\u001E") { rec ->
            listOf(
                rec.id.sanitize(),
                rec.title.sanitize(),
                rec.message.sanitize(),
                rec.timestampMillis.toString(),
                rec.isRead.toString(),
                rec.category.sanitize()
            ).joinToString(separator = "\u001F")
        }
    }

    private fun decodeNotifications(raw: String): List<NotificationRecord> {
        if (raw == "EMPTY") return emptyList()
        return raw.split("\u001E").mapNotNull { entry ->
            val parts = entry.split("\u001F")
            if (parts.size < 6) return@mapNotNull null
            NotificationRecord(
                id = parts[0],
                title = parts[1],
                message = parts[2],
                timestampMillis = parts[3].toLongOrNull() ?: System.currentTimeMillis(),
                isRead = parts[4].toBooleanStrictOrNull() ?: false,
                category = parts[5]
            )
        }
    }

    private fun String.sanitize(): String =
        replace("\u001E", " ").replace("\u001F", " ")
}
