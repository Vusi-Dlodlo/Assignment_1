package com.ebookapp.ui.navigation

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object Library : Screen("library")
    object Community : Screen("community")
    object Profile : Screen("profile")
    object Settings : Screen("settings")
    object Reader : Screen("reader/{bookId}") {
        fun createRoute(bookId: String) = "reader/$bookId"
    }
    object BookDetail : Screen("book_detail/{bookId}") {
        fun createRoute(bookId: String) = "book_detail/$bookId"
    }
    object Challenges : Screen("challenges")
    object Auth : Screen("auth")
}
