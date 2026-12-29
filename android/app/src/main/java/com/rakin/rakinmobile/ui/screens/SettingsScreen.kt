package com.rakin.rakinmobile.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rakin.rakinmobile.BuildConfig
import com.rakin.rakinmobile.R
import com.rakin.rakinmobile.data.AppLanguage
import com.rakin.rakinmobile.data.ThemeMode
import com.rakin.rakinmobile.ui.navigation.AppDestination
import com.rakin.rakinmobile.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: MainViewModel,
    onNavigate: (String) -> Unit
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    var showResetDialog by remember { mutableStateOf(false) }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("Reset all settings?") },
            text = { Text("This clears saved theme, wallpaper, shortcuts, language, and profile preferences on this phone.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showResetDialog = false
                        viewModel.resetDefaults()
                    }
                ) {
                    Text("Reset")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(18.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Appearance & Dark Mode
        item {
            SettingsSectionCard(title = stringResource(R.string.settings_appearance)) {
                Text(
                    text = "Dark Mode",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    ThemeMode.entries.forEachIndexed { index, mode ->
                        SegmentedButton(
                            shape = SegmentedButtonDefaults.itemShape(index, ThemeMode.entries.size),
                            selected = settings.themeMode == mode,
                            onClick = { viewModel.setThemeMode(mode) }
                        ) {
                            Text(mode.label, maxLines = 1)
                        }
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                SettingsLinkRow(
                    title = "Theme Colors",
                    subtitle = settings.palette.displayName,
                    onClick = { onNavigate(AppDestination.Themes.route) }
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                SettingsLinkRow(
                    title = "Wallpaper Settings",
                    subtitle = if (settings.customWallpaperUri != null) "Custom photo" else "Built-in wallpaper",
                    onClick = { onNavigate(AppDestination.Wallpapers.route) }
                )
            }
        }

        // Display settings
        item {
            SettingsSectionCard(title = stringResource(R.string.settings_display)) {
                SettingsToggleRow(
                    title = "24-hour clock",
                    subtitle = "Use 14:30 format instead of 2:30 PM",
                    checked = settings.use24HourClock,
                    onCheckedChange = { viewModel.setUse24HourClock(it) }
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                SettingsToggleRow(
                    title = "Show seconds on clock",
                    subtitle = "Update the Home clock every second",
                    checked = settings.showClockSeconds,
                    onCheckedChange = { viewModel.setShowClockSeconds(it) }
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                SettingsToggleRow(
                    title = "Show pinned shortcuts dock",
                    subtitle = "Display favorite pinned apps above the launcher",
                    checked = settings.showPinnedDock,
                    onCheckedChange = { viewModel.setShowPinnedDock(it) }
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                SettingsToggleRow(
                    title = "Smooth screen transitions",
                    subtitle = "Optimized for 90Hz and 120Hz OPPO displays",
                    checked = settings.enableAnimations,
                    onCheckedChange = { viewModel.setEnableAnimations(it) }
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("App grid columns", style = MaterialTheme.typography.titleMedium)
                    SingleChoiceSegmentedButtonRow {
                        listOf(4, 5).forEachIndexed { index, cols ->
                            SegmentedButton(
                                shape = SegmentedButtonDefaults.itemShape(index, 2),
                                selected = settings.gridColumns == cols,
                                onClick = { viewModel.setGridColumns(cols) }
                            ) {
                                Text("$cols")
                            }
                        }
                    }
                }
            }
        }

        // Language
        item {
            SettingsSectionCard(title = stringResource(R.string.settings_language)) {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    AppLanguage.entries.forEachIndexed { index, lang ->
                        SegmentedButton(
                            shape = SegmentedButtonDefaults.itemShape(index, AppLanguage.entries.size),
                            selected = settings.language == lang,
                            onClick = { viewModel.setLanguage(lang) }
                        ) {
                            Text(lang.displayName, maxLines = 1)
                        }
                    }
                }
            }
        }

        // Notifications
        item {
            SettingsSectionCard(title = stringResource(R.string.settings_notifications)) {
                SettingsToggleRow(
                    title = "Enable local notifications",
                    subtitle = "Allow RAKINMOBILE alerts and test notifications",
                    checked = settings.notificationsEnabled,
                    onCheckedChange = { viewModel.setNotificationsEnabled(it) }
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                SettingsLinkRow(
                    title = "Open notification center",
                    subtitle = "Permissions, test alerts, and history",
                    onClick = { onNavigate(AppDestination.Notifications.route) }
                )
            }
        }

        // App & Version info
        item {
            SettingsSectionCard(title = stringResource(R.string.settings_app_info)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Package", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("com.rakin.rakinmobile", style = MaterialTheme.typography.bodyMedium, fontFamily = FontFamily.Monospace)
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Version", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        "${BuildConfig.VERSION_NAME} (Code ${BuildConfig.VERSION_CODE} · ${BuildConfig.BUILD_TYPE})",
                        style = MaterialTheme.typography.bodyMedium,
                        fontFamily = FontFamily.Monospace
                    )
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                SettingsLinkRow(
                    title = stringResource(R.string.settings_open_system),
                    subtitle = "Manage permissions, battery & storage in Android",
                    onClick = { viewModel.openAndroidAppInfo() }
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                SettingsLinkRow(
                    title = stringResource(R.string.settings_clear_cache),
                    subtitle = "Remove temporary files safely",
                    onClick = { viewModel.clearCache() }
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                SettingsLinkRow(
                    title = stringResource(R.string.settings_reset),
                    subtitle = "Restore default RAKINMOBILE settings",
                    onClick = { showResetDialog = true }
                )
            }
        }
    }
}

@Composable
private fun SettingsSectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                content()
            }
        }
    }
}

@Composable
private fun SettingsToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.titleMedium)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun SettingsLinkRow(
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.titleMedium)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Icon(
            imageVector = Icons.Rounded.ChevronRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
