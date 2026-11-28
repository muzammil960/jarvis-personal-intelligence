package com.muzammil.jarvis.ui.shell

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.TaskAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.muzammil.jarvis.R
import com.muzammil.jarvis.core.designsystem.components.MuzammilBrand
import com.muzammil.jarvis.core.designsystem.theme.JarvisColors
import com.muzammil.jarvis.ui.navigation.JarvisDestinations

data class JarvisBottomDestination(
    val route: String,
    val labelRes: Int,
    val icon: ImageVector,
)

val jarvisBottomDestinations = listOf(
    JarvisBottomDestination(JarvisDestinations.DASHBOARD, R.string.nav_dashboard, Icons.Outlined.Dashboard),
    JarvisBottomDestination(JarvisDestinations.ASSISTANT, R.string.nav_assistant, Icons.Outlined.Mic),
    JarvisBottomDestination(JarvisDestinations.MEMORY, R.string.nav_memory, Icons.Outlined.Memory),
    JarvisBottomDestination(JarvisDestinations.TASKS, R.string.nav_tasks, Icons.Outlined.TaskAlt),
    JarvisBottomDestination(JarvisDestinations.SETTINGS, R.string.nav_settings, Icons.Outlined.Settings),
)

@Composable
fun JarvisScaffold(
    currentRoute: String?,
    ownerName: String,
    nameAnimationEnabled: Boolean,
    nameAnimationSpeed: Float,
    onNavigate: (String) -> Unit,
    showBottomBar: Boolean,
    content: @Composable (PaddingValues) -> Unit,
) {
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.background)
                    .padding(top = 8.dp, bottom = 2.dp),
            ) {
                MuzammilBrand(
                    name = ownerName,
                    compact = true,
                    animationSpeed = nameAnimationSpeed,
                    enabled = nameAnimationEnabled,
                )
            }
        },
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = JarvisColors.MidnightNavy,
                    contentColor = JarvisColors.ElectricCyan,
                ) {
                    jarvisBottomDestinations.forEach { dest ->
                        val selected = currentRoute == dest.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = { onNavigate(dest.route) },
                            icon = {
                                Icon(
                                    imageVector = dest.icon,
                                    contentDescription = stringResource(dest.labelRes),
                                )
                            },
                            label = { Text(stringResource(dest.labelRes)) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = JarvisColors.ElectricCyan,
                                selectedTextColor = JarvisColors.ElectricCyan,
                                indicatorColor = JarvisColors.SurfaceNavy,
                                unselectedIconColor = JarvisColors.TextMuted,
                                unselectedTextColor = JarvisColors.TextMuted,
                            ),
                        )
                    }
                }
            }
        },
        content = content,
    )
}
