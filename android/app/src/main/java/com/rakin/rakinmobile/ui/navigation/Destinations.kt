package com.rakin.rakinmobile.ui.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.ui.graphics.vector.ImageVector
import com.rakin.rakinmobile.R

sealed class AppDestination(
    val route: String,
    @StringRes val labelRes: Int,
    val icon: ImageVector
) {
    data object Home : AppDestination("home", R.string.nav_home, Icons.Rounded.Home)
    data object Themes : AppDestination("themes", R.string.nav_themes, Icons.Rounded.Palette)
    data object Wallpapers : AppDestination("wallpapers", R.string.nav_wallpapers, Icons.Rounded.Wallpaper)
    data object Notifications : AppDestination("notifications", R.string.nav_notifications, Icons.Rounded.Notifications)
    data object Profile : AppDestination("profile", R.string.nav_profile, Icons.Rounded.Person)
    data object Files : AppDestination("files", R.string.nav_files, Icons.Rounded.FolderOpen)
    data object Settings : AppDestination("settings", R.string.nav_settings, Icons.Rounded.Settings)
    data object About : AppDestination("about", R.string.nav_about, Icons.Rounded.Info)

    companion object {
        val all: List<AppDestination> = listOf(
            Home, Themes, Wallpapers, Notifications, Profile, Files, Settings, About
        )

        val bottomBarItems: List<AppDestination> = listOf(
            Home, Themes, Notifications, Settings
        )
    }
}
