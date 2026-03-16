package com.ebookapp.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.ebookapp.ui.screens.auth.AuthScreen
import com.ebookapp.ui.screens.challenges.ChallengesScreen
import com.ebookapp.ui.screens.community.CommunityScreen
import com.ebookapp.ui.screens.home.HomeScreen
import com.ebookapp.ui.screens.library.LibraryScreen
import com.ebookapp.ui.screens.profile.ProfileScreen
import com.ebookapp.ui.screens.reader.ReaderScreen
import com.ebookapp.ui.screens.settings.SettingsScreen

@Composable
fun NavGraph(
    navController: NavHostController,
    startDestination: String
) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Screen.Auth.route) {
            AuthScreen(
                onNavigateToHome = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Auth.route) { inclusive = true }
                    }
                }
            )
        }
        
        composable(Screen.Home.route) {
            HomeScreen(
                onNavigateToReader = { bookId ->
                    navController.navigate(Screen.Reader.createRoute(bookId))
                },
                onNavigateToSettings = {
                    navController.navigate(Screen.Settings.route)
                }
            )
        }
        
        composable(Screen.Library.route) {
            LibraryScreen(
                onNavigateToReader = { bookId ->
                    navController.navigate(Screen.Reader.createRoute(bookId))
                }
            )
        }
        
        composable(Screen.Community.route) {
            CommunityScreen()
        }
        
        composable(Screen.Profile.route) {
            ProfileScreen(
                onNavigateToChallenges = {
                    navController.navigate(Screen.Challenges.route)
                },
                onNavigateToSettings = {
                    navController.navigate(Screen.Settings.route)
                }
            )
        }
        
        composable(Screen.Settings.route) {
            SettingsScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
                onSignOut = {
                    navController.navigate(Screen.Auth.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }
        
        composable(Screen.Challenges.route) {
            ChallengesScreen(
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
        
        composable(
            route = Screen.Reader.route,
            arguments = listOf(
                navArgument("bookId") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val bookId = backStackEntry.arguments?.getString("bookId") ?: return@composable
            ReaderScreen(
                bookId = bookId,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}
