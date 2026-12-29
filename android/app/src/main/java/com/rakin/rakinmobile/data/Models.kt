package com.rakin.rakinmobile.data

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap

enum class ThemeMode(val label: String) {
    SYSTEM("System"),
    LIGHT("Light"),
    DARK("Dark")
}

enum class ThemePalette(
    val displayName: String,
    val primaryHex: Long,
    val secondaryHex: Long,
    val description: String
) {
    EMERALD("Emerald", 0xFF0A6847, 0xFF2D8A68, "Calm deep forest green"),
    COBALT("Cobalt", 0xFF1D4ED8, 0xFF3B82F6, "Crisp modern royal blue"),
    AMBER("Amber", 0xFFB45309, 0xFFD97706, "Warm burnished copper"),
    GRAPHITE("Graphite", 0xFF334155, 0xFF64748B, "Minimal monochrome slate"),
    ROSE("Crimson", 0xFFBE123C, 0xFFE11D48, "Refined deep berry red")
}

enum class IconShapeStyle(val label: String, val cornerDp: Int) {
    ROUNDED("Rounded", 16),
    SQUIRCLE("Squircle", 22),
    CIRCLE("Circle", 50)
}

enum class AppLanguage(val code: String, val displayName: String) {
    ENGLISH("en", "English"),
    BANGLA("bn", "বাংলা"),
    HINDI("hi", "हिन्दी")
}

@Immutable
data class WallpaperPreset(
    val id: String,
    val title: String,
    val subtitle: String,
    val gradientColors: List<Color>,
    val accentGlow: Color,
    val isDark: Boolean
)

object WallpaperCatalog {
    val presets: List<WallpaperPreset> = listOf(
        WallpaperPreset(
            id = "obsidian_pine",
            title = "Obsidian Pine",
            subtitle = "Deep emerald night gradient",
            gradientColors = listOf(Color(0xFF061611), Color(0xFF0E2F24), Color(0xFF0A1D1A)),
            accentGlow = Color(0xFF34D399),
            isDark = true
        ),
        WallpaperPreset(
            id = "midnight_cobalt",
            title = "Midnight Cobalt",
            subtitle = "Layered indigo and slate",
            gradientColors = listOf(Color(0xFF091124), Color(0xFF142A54), Color(0xFF0B172F)),
            accentGlow = Color(0xFF60A5FA),
            isDark = true
        ),
        WallpaperPreset(
            id = "warm_basalt",
            title = "Warm Basalt",
            subtitle = "Charcoal stone with amber warmth",
            gradientColors = listOf(Color(0xFF151210), Color(0xFF2D2118), Color(0xFF191514)),
            accentGlow = Color(0xFFF59E0B),
            isDark = true
        ),
        WallpaperPreset(
            id = "mist_horizon",
            title = "Mist Horizon",
            subtitle = "Airy pale sage daylight",
            gradientColors = listOf(Color(0xFFEEF4F1), Color(0xFFDCE9E3), Color(0xFFEBF0EE)),
            accentGlow = Color(0xFF0A6847),
            isDark = false
        ),
        WallpaperPreset(
            id = "arctic_paper",
            title = "Arctic Paper",
            subtitle = "Clean cool silver-blue surface",
            gradientColors = listOf(Color(0xFFF2F5FA), Color(0xFFE1E8F3), Color(0xFFEEF2F7)),
            accentGlow = Color(0xFF2563EB),
            isDark = false
        ),
        WallpaperPreset(
            id = "quiet_dune",
            title = "Quiet Dune",
            subtitle = "Soft mineral stone beige",
            gradientColors = listOf(Color(0xFFF5F1EB), Color(0xFFE8DED1), Color(0xFFF0EAE1)),
            accentGlow = Color(0xFFB45309),
            isDark = false
        )
    )

    fun findById(id: String): WallpaperPreset {
        return presets.firstOrNull { it.id == id } ?: presets.first()
    }
}

@Immutable
data class UserSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val palette: ThemePalette = ThemePalette.EMERALD,
    val useDynamicColor: Boolean = false,
    val wallpaperId: String = "obsidian_pine",
    val customWallpaperUri: String? = null,
    val wallpaperDim: Float = 0.25f,
    val use24HourClock: Boolean = false,
    val showClockSeconds: Boolean = false,
    val showPinnedDock: Boolean = true,
    val gridColumns: Int = 4,
    val iconShape: IconShapeStyle = IconShapeStyle.ROUNDED,
    val enableAnimations: Boolean = true,
    val notificationsEnabled: Boolean = true,
    val language: AppLanguage = AppLanguage.ENGLISH,
    val pinnedPackages: Set<String> = emptySet(),
    val profileName: String = "RAKIN",
    val profileRole: String = "Owner & Creator",
    val profileBio: String = "Customizing RAKINMOBILE on Android."
)

@Immutable
data class NotificationRecord(
    val id: String,
    val title: String,
    val message: String,
    val timestampMillis: Long,
    val isRead: Boolean = false,
    val category: String = "System"
)

@Immutable
data class InstalledAppInfo(
    val label: String,
    val packageName: String,
    val icon: ImageBitmap?
)

@Immutable
data class DeviceFileMetrics(
    val totalStorageBytes: Long = 0L,
    val freeStorageBytes: Long = 0L,
    val usedStorageBytes: Long = 0L,
    val totalRamBytes: Long = 0L,
    val availableRamBytes: Long = 0L,
    val apkSizeBytes: Long = 0L,
    val cacheSizeBytes: Long = 0L,
    val manufacturer: String = "",
    val model: String = "",
    val device: String = "",
    val androidVersion: String = "",
    val sdkInt: Int = 0,
    val buildDisplay: String = "",
    val isOppoFamily: Boolean = false
)
