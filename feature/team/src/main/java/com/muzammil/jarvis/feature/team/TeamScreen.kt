
package com.muzammil.jarvis.feature.team

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.muzammil.jarvis.core.designsystem.components.JarvisPanel

@Composable
fun TeamScreen() {
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Team", style = MaterialTheme.typography.headlineMedium)
        JarvisPanel {
            Text("Architecture-ready", style = MaterialTheme.typography.titleMedium)
            Text(
                "Team collaboration interfaces and reserved Room tables are scaffolded for a future " +
                    "secure sync release. This module is intentionally excluded from production " +
                    "navigation for v1.0.0 until authenticated multi-device sync exists. " +
                    "No fake online presence or fabricated shared activity is shown.",
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}
