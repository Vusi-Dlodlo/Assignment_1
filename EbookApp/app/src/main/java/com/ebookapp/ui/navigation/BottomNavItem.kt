package com.ebookapp.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.vector.ImageVector

sealed class BottomNavItem(
    val route: String,
    val title: String,
    val icon: ImageVector
) {
    object Home : BottomNavItem(
        route = Screen.Home.route,
        title = "Home",
        icon = Icons.Default.Home
    )
    
    object Library : BottomNavItem(
        route = Screen.Library.route,
        title = "Library",
        icon = Icons.Default.LibraryBooks
    )
    
    object Community : BottomNavItem(
        route = Screen.Community.route,
        title = "Community",
        icon = Icons.Default.People
    )
    
    object Profile : BottomNavItem(
        route = Screen.Profile.route,
        title = "Profile",
        icon = Icons.Default.Person
    )
}

val bottomNavItems = listOf(
    BottomNavItem.Home,
    BottomNavItem.Library,
    BottomNavItem.Community,
    BottomNavItem.Profile
)
