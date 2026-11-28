package com.muzammil.jarvis.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.muzammil.jarvis.core.common.Constants
import com.muzammil.jarvis.core.preferences.PreferencesRepository
import com.muzammil.jarvis.core.preferences.UserPreferences
import com.muzammil.jarvis.ui.navigation.JarvisDestinations
import com.muzammil.jarvis.ui.navigation.JarvisNavHost
import com.muzammil.jarvis.ui.shell.JarvisScaffold
import kotlinx.coroutines.flow.first

@Composable
fun JarvisApp(
    preferencesRepository: PreferencesRepository,
) {
    val prefs by preferencesRepository.preferences.collectAsStateWithLifecycle(
        initialValue = UserPreferences(),
    )
    val navController = rememberNavController()
    var startDestination by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        val first = preferencesRepository.preferences.first()
        startDestination = when {
            !first.onboardingCompleted -> JarvisDestinations.ONBOARDING
            first.startupAnimationEnabled -> JarvisDestinations.SPLASH
            else -> JarvisDestinations.DASHBOARD
        }
    }

    val destination = startDestination ?: return

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = currentRoute in JarvisDestinations.bottomNavRoutes

    JarvisScaffold(
        currentRoute = currentRoute,
        ownerName = prefs.ownerName.ifBlank { Constants.DEFAULT_OWNER_NAME },
        nameAnimationEnabled = prefs.nameAnimationEnabled && !prefs.batterySaving,
        nameAnimationSpeed = prefs.nameAnimationSpeed,
        showBottomBar = showBottomBar,
        onNavigate = { route ->
            if (route != currentRoute) {
                navController.navigate(route) {
                    popUpTo(JarvisDestinations.DASHBOARD) {
                        saveState = true
                    }
                    launchSingleTop = true
                    restoreState = true
                }
            }
        },
    ) { padding ->
        JarvisNavHost(
            navController = navController,
            startDestination = destination,
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        )
    }
}
