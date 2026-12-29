package com.rakin.rakinmobile.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rakin.rakinmobile.R
import com.rakin.rakinmobile.data.IconShapeStyle
import com.rakin.rakinmobile.data.InstalledAppInfo
import com.rakin.rakinmobile.data.WallpaperCatalog
import com.rakin.rakinmobile.ui.components.WallpaperBackground
import com.rakin.rakinmobile.ui.navigation.AppDestination
import com.rakin.rakinmobile.viewmodel.MainViewModel
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HomeScreen(
    viewModel: MainViewModel,
    contentPadding: PaddingValues,
    onOpenMenu: () -> Unit,
    onNavigate: (String) -> Unit
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val installedApps by viewModel.installedApps.collectAsStateWithLifecycle()
    val isLoadingApps by viewModel.isLoadingApps.collectAsStateWithLifecycle()
    val haptics = LocalHapticFeedback.current

    var searchQuery by rememberSaveable { mutableStateOf("") }
    var currentTimeMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(settings.showClockSeconds) {
        while (true) {
            currentTimeMillis = System.currentTimeMillis()
            delay(if (settings.showClockSeconds) 1_000L else 15_000L)
        }
    }

    val wallpaper = remember(settings.wallpaperId) {
        WallpaperCatalog.findById(settings.wallpaperId)
    }
    val onWallpaperText = if (wallpaper.isDark || !settings.customWallpaperUri.isNullOrBlank()) {
        Color.White
    } else {
        Color(0xFF101820)
    }
    val onWallpaperMuted = onWallpaperText.copy(alpha = 0.72f)
    val glassSurface = if (wallpaper.isDark || !settings.customWallpaperUri.isNullOrBlank()) {
        Color.Black.copy(alpha = 0.34f)
    } else {
        Color.White.copy(alpha = 0.72f)
    }

    val timePattern = remember(settings.use24HourClock, settings.showClockSeconds) {
        when {
            settings.use24HourClock && settings.showClockSeconds -> "HH:mm:ss"
            settings.use24HourClock -> "HH:mm"
            settings.showClockSeconds -> "h:mm:ss"
            else -> "h:mm"
        }
    }
    val timeText = remember(currentTimeMillis, timePattern) {
        SimpleDateFormat(timePattern, Locale.getDefault()).format(Date(currentTimeMillis))
    }
    val amPmText = remember(currentTimeMillis, settings.use24HourClock) {
        if (settings.use24HourClock) "" else SimpleDateFormat("a", Locale.getDefault()).format(Date(currentTimeMillis))
    }
    val dateText = remember(currentTimeMillis) {
        SimpleDateFormat("EEEE, d MMMM yyyy", Locale.getDefault()).format(Date(currentTimeMillis))
    }

    val iconShape: Shape = remember(settings.iconShape) {
        when (settings.iconShape) {
            IconShapeStyle.ROUNDED -> RoundedCornerShape(16.dp)
            IconShapeStyle.SQUIRCLE -> RoundedCornerShape(22.dp)
            IconShapeStyle.CIRCLE -> CircleShape
        }
    }

    val queryTrimmed = searchQuery.trim().lowercase(Locale.getDefault())
    val filteredApps = remember(installedApps, queryTrimmed) {
        if (queryTrimmed.isEmpty()) installedApps
        else installedApps.filter {
            it.label.lowercase(Locale.getDefault()).contains(queryTrimmed) ||
                it.packageName.lowercase(Locale.getDefault()).contains(queryTrimmed)
        }
    }

    val pinnedApps = remember(installedApps, settings.pinnedPackages) {
        installedApps.filter { settings.pinnedPackages.contains(it.packageName) }
    }

    val quickSections = remember {
        listOf(
            AppDestination.Themes,
            AppDestination.Wallpapers,
            AppDestination.Files,
            AppDestination.Profile,
            AppDestination.Notifications,
            AppDestination.Settings,
            AppDestination.About
        )
    }

    val chunkedApps = remember(filteredApps, settings.gridColumns) {
        filteredApps.chunked(settings.gridColumns.coerceIn(4, 5))
    }

    Box(modifier = Modifier.fillMaxSize()) {
        WallpaperBackground(
            preset = wallpaper,
            customUriString = settings.customWallpaperUri,
            dimAmount = settings.wallpaperDim
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = contentPadding.calculateTopPadding()),
            contentPadding = PaddingValues(
                start = 18.dp,
                end = 18.dp,
                top = 8.dp,
                bottom = contentPadding.calculateBottomPadding() + 24.dp
            ),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Top bar inside Home dashboard
            item(key = "home_header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onOpenMenu,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(glassSurface)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Menu,
                                contentDescription = stringResource(R.string.menu_open),
                                tint = onWallpaperText
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = stringResource(R.string.app_name),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = onWallpaperText
                            )
                            Text(
                                text = settings.profileName,
                                style = MaterialTheme.typography.labelMedium,
                                color = onWallpaperMuted
                            )
                        }
                    }

                    IconButton(
                        onClick = { viewModel.refreshInstalledApps() },
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(glassSurface)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Refresh apps",
                            tint = onWallpaperText
                        )
                    }
                }
            }

            // Live Clock & Date hero widget
            item(key = "clock_widget") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                ) {
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = timeText,
                            style = MaterialTheme.typography.displayLarge,
                            color = onWallpaperText
                        )
                        if (amPmText.isNotEmpty()) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = amPmText,
                                style = MaterialTheme.typography.titleLarge,
                                color = onWallpaperMuted,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                        }
                    }
                    Text(
                        text = dateText,
                        style = MaterialTheme.typography.bodyLarge,
                        color = onWallpaperMuted
                    )
                }
            }

            // Search bar
            item(key = "search_bar") {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp),
                    placeholder = {
                        Text(
                            text = stringResource(R.string.search_hint),
                            color = onWallpaperMuted
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = onWallpaperMuted
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Clear search",
                                    tint = onWallpaperMuted
                                )
                            }
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = glassSurface,
                        unfocusedContainerColor = glassSurface,
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = onWallpaperText.copy(alpha = 0.14f),
                        focusedTextColor = onWallpaperText,
                        unfocusedTextColor = onWallpaperText,
                        cursorColor = MaterialTheme.colorScheme.primary
                    )
                )
            }

            // Quick RAKINMOBILE workspace section shortcuts
            item(key = "workspace_sections") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = stringResource(R.string.section_workspace),
                        style = MaterialTheme.typography.labelLarge,
                        color = onWallpaperMuted
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(quickSections, key = { it.route }) { dest ->
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = glassSurface,
                                modifier = Modifier
                                    .height(48.dp)
                                    .clickable { onNavigate(dest.route) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = dest.icon,
                                        contentDescription = null,
                                        tint = onWallpaperText,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = stringResource(dest.labelRes),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = onWallpaperText,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Pinned app shortcuts dock
            if (settings.showPinnedDock && pinnedApps.isNotEmpty() && queryTrimmed.isEmpty()) {
                item(key = "pinned_dock") {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = glassSurface,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PushPin,
                                    contentDescription = null,
                                    tint = onWallpaperMuted,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = stringResource(R.string.section_pinned),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = onWallpaperMuted
                                )
                            }
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                                items(pinnedApps, key = { "pinned_${it.packageName}" }) { app ->
                                    AppShortcutTile(
                                        app = app,
                                        iconShape = iconShape,
                                        labelColor = onWallpaperText,
                                        isPinned = true,
                                        onClick = { viewModel.launchApp(app) },
                                        onLongClick = {
                                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                            viewModel.togglePinnedPackage(app.packageName, app.label)
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // All Installed Apps header
            item(key = "all_apps_header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${stringResource(R.string.section_apps)} (${filteredApps.size})",
                        style = MaterialTheme.typography.labelLarge,
                        color = onWallpaperMuted
                    )
                    if (installedApps.isNotEmpty() && settings.pinnedPackages.isEmpty()) {
                        Text(
                            text = "Long press to pin",
                            style = MaterialTheme.typography.labelSmall,
                            color = onWallpaperMuted
                        )
                    }
                }
            }

            if (isLoadingApps) {
                item(key = "loading_apps") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = onWallpaperText)
                    }
                }
            } else if (filteredApps.isEmpty()) {
                item(key = "empty_apps") {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = glassSurface,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Apps,
                                contentDescription = null,
                                tint = onWallpaperMuted,
                                modifier = Modifier.size(32.dp)
                            )
                            Text(
                                text = stringResource(R.string.empty_search),
                                style = MaterialTheme.typography.bodyLarge,
                                color = onWallpaperText,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                items(
                    items = chunkedApps,
                    key = { row -> row.joinToString("_") { it.packageName } }
                ) { rowApps ->
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = glassSurface,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            rowApps.forEach { app ->
                                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                                    AppShortcutTile(
                                        app = app,
                                        iconShape = iconShape,
                                        labelColor = onWallpaperText,
                                        isPinned = settings.pinnedPackages.contains(app.packageName),
                                        onClick = { viewModel.launchApp(app) },
                                        onLongClick = {
                                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                            viewModel.togglePinnedPackage(app.packageName, app.label)
                                        }
                                    )
                                }
                            }
                            repeat((settings.gridColumns - rowApps.size).coerceAtLeast(0)) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun AppShortcutTile(
    app: InstalledAppInfo,
    iconShape: Shape,
    labelColor: Color,
    isPinned: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .width(72.dp)
            .clip(RoundedCornerShape(14.dp))
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            )
            .padding(vertical = 4.dp, horizontal = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(iconShape)
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            if (app.icon != null) {
                Image(
                    bitmap = app.icon,
                    contentDescription = app.label,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Text(
                    text = app.label.take(1).uppercase(Locale.getDefault()),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Text(
            text = if (isPinned) "• ${app.label}" else app.label,
            style = MaterialTheme.typography.labelSmall,
            color = labelColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}
