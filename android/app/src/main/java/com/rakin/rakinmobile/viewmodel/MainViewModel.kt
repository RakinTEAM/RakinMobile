package com.rakin.rakinmobile.viewmodel

import android.app.Application
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.rakin.rakinmobile.data.AppLanguage
import com.rakin.rakinmobile.data.AppLauncherHelper
import com.rakin.rakinmobile.data.DeviceFileMetrics
import com.rakin.rakinmobile.data.DeviceInfoHelper
import com.rakin.rakinmobile.data.IconShapeStyle
import com.rakin.rakinmobile.data.InstalledAppInfo
import com.rakin.rakinmobile.data.NotificationHelper
import com.rakin.rakinmobile.data.NotificationRecord
import com.rakin.rakinmobile.data.SettingsRepository
import com.rakin.rakinmobile.data.ThemeMode
import com.rakin.rakinmobile.data.ThemePalette
import com.rakin.rakinmobile.data.UserSettings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val appContext = application.applicationContext
    private val repository = SettingsRepository(appContext)

    private val _isInitializing = MutableStateFlow(true)
    val isInitializing: StateFlow<Boolean> = _isInitializing.asStateFlow()

    val settings: StateFlow<UserSettings> = repository.settingsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = UserSettings()
    )

    val notifications: StateFlow<List<NotificationRecord>> = repository.notificationsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    private val _installedApps = MutableStateFlow<List<InstalledAppInfo>>(emptyList())
    val installedApps: StateFlow<List<InstalledAppInfo>> = _installedApps.asStateFlow()

    private val _isLoadingApps = MutableStateFlow(true)
    val isLoadingApps: StateFlow<Boolean> = _isLoadingApps.asStateFlow()

    private val _deviceMetrics = MutableStateFlow(DeviceFileMetrics())
    val deviceMetrics: StateFlow<DeviceFileMetrics> = _deviceMetrics.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    init {
        viewModelScope.launch {
            val initial = repository.settingsFlow.first()
            applyLocale(initial.language, save = false)
            _isInitializing.value = false
        }
        refreshInstalledApps()
        refreshDeviceMetrics()
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    fun showMessage(msg: String) {
        _snackbarMessage.value = msg
    }

    fun refreshInstalledApps() {
        viewModelScope.launch {
            _isLoadingApps.value = true
            _installedApps.value = AppLauncherHelper.loadLaunchableApps(appContext)
            _isLoadingApps.value = false
        }
    }

    fun refreshDeviceMetrics() {
        viewModelScope.launch {
            _deviceMetrics.value = DeviceInfoHelper.readMetrics(appContext)
        }
    }

    fun launchApp(app: InstalledAppInfo) {
        val opened = AppLauncherHelper.launchApp(appContext, app.packageName)
        if (!opened) {
            _snackbarMessage.value = "Could not open ${app.label} on this device."
        }
    }

    fun togglePinnedPackage(packageName: String, appLabel: String) {
        viewModelScope.launch {
            val currentlyPinned = settings.value.pinnedPackages.contains(packageName)
            repository.togglePinnedPackage(packageName)
            _snackbarMessage.value = if (currentlyPinned) {
                "Removed $appLabel from Home shortcuts."
            } else if (settings.value.pinnedPackages.size >= 8) {
                "Maximum 8 pinned shortcuts reached."
            } else {
                "Pinned $appLabel to Home shortcuts."
            }
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { repository.setThemeMode(mode) }
    }

    fun setPalette(palette: ThemePalette) {
        viewModelScope.launch { repository.setPalette(palette) }
    }

    fun setDynamicColor(enabled: Boolean) {
        viewModelScope.launch { repository.setDynamicColor(enabled) }
    }

    fun setWallpaperPreset(id: String) {
        viewModelScope.launch {
            repository.setWallpaperPreset(id)
            _snackbarMessage.value = "Wallpaper updated."
        }
    }

    fun setCustomWallpaper(uri: Uri?) {
        viewModelScope.launch {
            repository.setCustomWallpaperUri(uri?.toString())
            if (uri != null) {
                _snackbarMessage.value = "Custom gallery wallpaper applied."
            }
        }
    }

    fun setWallpaperDim(dim: Float) {
        viewModelScope.launch { repository.setWallpaperDim(dim) }
    }

    fun setUse24HourClock(use24h: Boolean) {
        viewModelScope.launch { repository.setUse24HourClock(use24h) }
    }

    fun setShowClockSeconds(show: Boolean) {
        viewModelScope.launch { repository.setShowClockSeconds(show) }
    }

    fun setShowPinnedDock(show: Boolean) {
        viewModelScope.launch { repository.setShowPinnedDock(show) }
    }

    fun setGridColumns(columns: Int) {
        viewModelScope.launch { repository.setGridColumns(columns) }
    }

    fun setIconShape(shape: IconShapeStyle) {
        viewModelScope.launch { repository.setIconShape(shape) }
    }

    fun setEnableAnimations(enabled: Boolean) {
        viewModelScope.launch { repository.setEnableAnimations(enabled) }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setNotificationsEnabled(enabled) }
    }

    fun setLanguage(language: AppLanguage) {
        applyLocale(language, save = true)
    }

    private fun applyLocale(language: AppLanguage, save: Boolean) {
        if (save) {
            viewModelScope.launch { repository.setLanguage(language) }
        }
        val localeList = LocaleListCompat.forLanguageTags(language.code)
        AppCompatDelegate.setApplicationLocales(localeList)
    }

    fun saveProfile(name: String, role: String, bio: String) {
        viewModelScope.launch {
            repository.saveProfile(name, role, bio)
            _snackbarMessage.value = "Profile saved locally."
        }
    }

    fun sendTestNotification() {
        val title = "RAKINMOBILE"
        val body = "Local notifications are working smoothly on your Android device."
        val record = NotificationRecord(
            id = UUID.randomUUID().toString(),
            title = title,
            message = body,
            timestampMillis = System.currentTimeMillis(),
            isRead = false,
            category = "Test"
        )
        viewModelScope.launch {
            repository.saveNotifications(listOf(record) + notifications.value)
        }
        val posted = NotificationHelper.sendLocalNotification(appContext, title, body)
        _snackbarMessage.value = if (posted) {
            "Test notification sent."
        } else {
            "Added to history. Enable notification permission to see system alerts."
        }
    }

    fun markNotificationRead(id: String) {
        viewModelScope.launch {
            val updated = notifications.value.map {
                if (it.id == id) it.copy(isRead = true) else it
            }
            repository.saveNotifications(updated)
        }
    }

    fun markAllNotificationsRead() {
        viewModelScope.launch {
            val updated = notifications.value.map { it.copy(isRead = true) }
            repository.saveNotifications(updated)
            _snackbarMessage.value = "All notifications marked read."
        }
    }

    fun clearNotifications() {
        viewModelScope.launch {
            repository.saveNotifications(emptyList())
            _snackbarMessage.value = "Notification history cleared."
        }
    }

    fun clearCache() {
        viewModelScope.launch {
            val freed = DeviceInfoHelper.clearAppCache(appContext)
            refreshDeviceMetrics()
            _snackbarMessage.value = "Cleared ${DeviceInfoHelper.formatBytes(freed)} of cache."
        }
    }

    fun resetDefaults() {
        viewModelScope.launch {
            repository.resetAllDefaults()
            applyLocale(AppLanguage.ENGLISH, save = false)
            _snackbarMessage.value = "All RAKINMOBILE settings reset to defaults."
        }
    }

    fun openAndroidAppInfo() {
        runCatching {
            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", appContext.packageName, null)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            appContext.startActivity(intent)
        }.onFailure {
            _snackbarMessage.value = "Could not open Android system settings."
        }
    }
}
