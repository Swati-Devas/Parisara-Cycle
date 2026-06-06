package com.mindmatrix.parisara_cycle.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.vector.ImageVector

/** All destinations in the app. */
sealed class Screen(val route: String) {
    // Top-level
    object Splash          : Screen("splash")
    object Home            : Screen("home")

    // Bottom-nav tabs
    object LiveAssist      : Screen("live_assist")
    object PlayScenes      : Screen("play_scenes/{playName}") {
        fun withPlay(name: String) = "play_scenes/$name"
    }
    object Gallery         : Screen("gallery")
    object PuppetDetail    : Screen("puppet_detail/{puppetId}") {
        fun withId(id: Int) = "puppet_detail/$id"
    }
    object ArtistConnect   : Screen("artist_connect")
    object WorkshopBooking : Screen("workshop_booking")
    object PuppetShop      : Screen("puppet_shop")
    object Cart            : Screen("cart")
    object OrderPlaced     : Screen("order_placed")
    object HistoryFeed     : Screen("history_feed")
}

/** Items that appear in the bottom navigation bar. */
data class BottomNavItem(
    val screen  : Screen,
    val labelEn : String,
    val icon    : ImageVector
)

val bottomNavItems = listOf(
    BottomNavItem(Screen.LiveAssist,    "Live Assist",  Icons.Filled.PlayArrow),
    BottomNavItem(Screen.Gallery,       "Gallery",      Icons.Filled.CollectionsBookmark),
    BottomNavItem(Screen.ArtistConnect, "Artist",       Icons.Filled.Handshake),
    BottomNavItem(Screen.HistoryFeed,   "History",      Icons.Filled.VideoLibrary)
)
