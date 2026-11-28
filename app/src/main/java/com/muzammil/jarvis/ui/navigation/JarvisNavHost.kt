package com.muzammil.jarvis.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.muzammil.jarvis.feature.assistant.AssistantRoute
import com.muzammil.jarvis.feature.automation.AutomationScreen
import com.muzammil.jarvis.feature.business.BusinessScreen
import com.muzammil.jarvis.feature.dashboard.DashboardRoute
import com.muzammil.jarvis.feature.files.FilesScreen
import com.muzammil.jarvis.feature.localai.LocalAiScreen
import com.muzammil.jarvis.feature.memory.MemoryRoute
import com.muzammil.jarvis.feature.onboarding.OnboardingRoute
import com.muzammil.jarvis.feature.overlay.OverlayScreen
import com.muzammil.jarvis.feature.productivity.ProductivityScreen
import com.muzammil.jarvis.feature.settings.SettingsRoute
import com.muzammil.jarvis.feature.systemmonitor.SystemMonitorScreen
import com.muzammil.jarvis.feature.tasks.TasksRoute
import com.muzammil.jarvis.feature.voice.VoiceScreen
import com.muzammil.jarvis.ui.splash.SplashScreen

@Composable
fun JarvisNavHost(
    navController: NavHostController,
    startDestination: String,
    modifier: Modifier = Modifier,
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier,
    ) {
        composable(JarvisDestinations.SPLASH) {
            SplashScreen(
                onFinished = {
                    navController.navigate(JarvisDestinations.DASHBOARD) {
                        popUpTo(JarvisDestinations.SPLASH) { inclusive = true }
                        launchSingleTop = true
                    }
                },
            )
        }
        composable(JarvisDestinations.ONBOARDING) {
            OnboardingRoute(
                onFinished = {
                    navController.navigate(JarvisDestinations.DASHBOARD) {
                        popUpTo(JarvisDestinations.ONBOARDING) { inclusive = true }
                        launchSingleTop = true
                    }
                },
            )
        }
        composable(JarvisDestinations.DASHBOARD) {
            DashboardRoute(
                onOpenAssistant = { navController.navigate(JarvisDestinations.ASSISTANT) },
                onOpenSettings = { navController.navigate(JarvisDestinations.SETTINGS) },
            )
        }
        composable(JarvisDestinations.ASSISTANT) { AssistantRoute() }
        composable(JarvisDestinations.MEMORY) { MemoryRoute() }
        composable(JarvisDestinations.TASKS) { TasksRoute() }
        composable(JarvisDestinations.SETTINGS) {
            SettingsRoute(
                onOpenModule = { route -> navController.navigate(route) },
            )
        }
        composable(JarvisDestinations.VOICE) { VoiceScreen() }
        composable(JarvisDestinations.AUTOMATION) { AutomationScreen() }
        composable(JarvisDestinations.FILES) { FilesScreen() }
        composable(JarvisDestinations.PRODUCTIVITY) { ProductivityScreen() }
        composable(JarvisDestinations.BUSINESS) { BusinessScreen() }
        composable(JarvisDestinations.OVERLAY) { OverlayScreen() }
        composable(JarvisDestinations.LOCAL_AI) { LocalAiScreen() }
        composable(JarvisDestinations.SYSTEM_MONITOR) { SystemMonitorScreen() }
    }
}
