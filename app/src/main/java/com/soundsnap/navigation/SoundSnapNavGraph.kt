package com.soundsnap.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.soundsnap.feature.favorites.FavoritesScreen
import com.soundsnap.feature.history.HistoryScreen
import com.soundsnap.feature.history.SessionDetailScreen
import com.soundsnap.feature.onboarding.ModelDownloadScreen
import com.soundsnap.feature.onboarding.OnboardingScreen
import com.soundsnap.feature.recording.HomeScreen
import com.soundsnap.feature.search.SearchScreen
import com.soundsnap.feature.settings.PrivacyScreen
import com.soundsnap.feature.settings.SettingsScreen
import com.soundsnap.ui.splash.SplashScreen

object Routes {
    const val SPLASH = "splash"
    const val ONBOARDING = "onboarding"
    /** Sprint 5 item 5.2 — first-launch TFLite model download. */
    const val MODEL_DOWNLOAD = "model_download"
    const val HOME = "home"
    const val FAVORITES = "favorites"
    const val SETTINGS = "settings"
    const val SEARCH = "search"
    const val HISTORY = "history"
    const val SESSION_DETAIL = "history/{sessionId}"
    fun sessionDetail(id: Long): String = "history/$id"
    const val PRIVACY_POLICY = "privacy_policy"
}

@Composable
fun SoundSnapNavGraph(navController: NavHostController = rememberNavController()) {
    NavHost(navController = navController, startDestination = Routes.SPLASH) {
        composable(Routes.SPLASH) {
            SplashScreen(
                onTimeout = {
                    navController.navigate(Routes.ONBOARDING) {
                        popUpTo(Routes.SPLASH) { inclusive = true }
                    }
                },
            )
        }
        composable(Routes.ONBOARDING) {
            OnboardingScreen(
                onDone = {
                    navController.navigate(Routes.MODEL_DOWNLOAD) {
                        popUpTo(Routes.ONBOARDING) { inclusive = true }
                    }
                },
            )
        }
        composable(Routes.MODEL_DOWNLOAD) {
            // Sprint 5 item 5.2 — kickoff decision: GitHub Release primary
            // + HuggingFace mirror. URLs are hard-coded here (not a domain
            // config) because they're infra-level and only change when
            // `models-vN` is bumped.
            ModelDownloadScreen(
                manifestUrl = "https://github.com/Jorisme/soundsnap/releases/download/models-v1/manifest.txt",
                mirrorUrls = listOf(
                    "https://huggingface.co/Jorisme/soundsnap-distiluse-tflite-int8/resolve/main/manifest.txt",
                ),
                onReady = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.MODEL_DOWNLOAD) { inclusive = true }
                    }
                },
                onSkipOffline = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.MODEL_DOWNLOAD) { inclusive = true }
                    }
                },
            )
        }
        composable(Routes.HOME) {
            HomeScreen(
                onNavigateToSearch = { navController.navigate(Routes.SEARCH) },
                onNavigateToFavorites = { navController.navigate(Routes.FAVORITES) },
                onNavigateToSettings = { navController.navigate(Routes.SETTINGS) },
                onNavigateToHistory = { navController.navigate(Routes.HISTORY) },
            )
        }
        composable(Routes.FAVORITES) { FavoritesScreen() }
        composable(Routes.SETTINGS) {
            SettingsScreen(
                onNavigateToPrivacyPolicy = { navController.navigate(Routes.PRIVACY_POLICY) },
                onResetComplete = {
                    // FR-014 Sprint 5 item 5.6 — after a hard reset, drop the
                    // user back at onboarding so a clean-slate flow is forced.
                    navController.navigate(Routes.ONBOARDING) {
                        popUpTo(Routes.HOME) { inclusive = true }
                    }
                },
            )
        }
        composable(Routes.PRIVACY_POLICY) {
            PrivacyScreen(onBack = { navController.popBackStack() })
        }
        composable(Routes.SEARCH) { SearchScreen() }
        composable(Routes.HISTORY) {
            HistoryScreen(
                onSessionClick = { id -> navController.navigate(Routes.sessionDetail(id)) },
            )
        }
        composable(
            route = Routes.SESSION_DETAIL,
            arguments = listOf(navArgument("sessionId") { type = NavType.StringType }),
        ) {
            SessionDetailScreen(onBack = { navController.popBackStack() })
        }
    }
}
