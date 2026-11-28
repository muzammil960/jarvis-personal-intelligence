
package com.muzammil.jarvis.feature.pclink

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.muzammil.jarvis.core.designsystem.components.JarvisPanel
import com.muzammil.jarvis.core.designsystem.components.JarvisPrimaryButton
import com.muzammil.jarvis.core.designsystem.components.JarvisSecondaryButton

@Composable
fun PcLinkScreen(
    viewModel: PcLinkViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var launchPath by remember { mutableStateOf("notepad.exe") }
    var url by remember { mutableStateOf("https://www.google.com") }
    var folder by remember { mutableStateOf("C:\\Users\\Public") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("PC Link", style = MaterialTheme.typography.headlineMedium)
        Text(state.message, style = MaterialTheme.typography.bodyMedium)
        Text("Connection: ${state.connectionState}", style = MaterialTheme.typography.titleSmall)

        JarvisPanel {
            Text("Pairing", style = MaterialTheme.typography.titleMedium)
            OutlinedTextField(
                value = state.host,
                onValueChange = viewModel::setHost,
                label = { Text("Host / IP") },
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(6.dp))
            OutlinedTextField(
                value = state.port.toString(),
                onValueChange = viewModel::setPort,
                label = { Text("Port") },
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(6.dp))
            OutlinedTextField(
                value = state.tokenInput,
                onValueChange = viewModel::setTokenInput,
                label = { Text("Pairing token") },
                modifier = Modifier.fillMaxWidth(),
            )
            if (state.tokenMasked.isNotBlank()) {
                Text("Stored: ${state.tokenMasked}", style = MaterialTheme.typography.bodySmall)
            }
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                JarvisPrimaryButton("Save token", onClick = viewModel::saveToken, modifier = Modifier.weight(1f))
                JarvisSecondaryButton("Clear", onClick = viewModel::clearToken, modifier = Modifier.weight(1f))
            }
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                JarvisPrimaryButton("Connect", onClick = viewModel::connect, modifier = Modifier.weight(1f))
                JarvisSecondaryButton("Disconnect", onClick = viewModel::disconnect, modifier = Modifier.weight(1f))
            }
        }

        JarvisPanel {
            Text("Allowlisted commands", style = MaterialTheme.typography.titleMedium)
            JarvisPrimaryButton("Status / metrics", onClick = viewModel::sendStatus)
            Spacer(Modifier.height(6.dp))
            OutlinedTextField(launchPath, { launchPath = it }, label = { Text("Launch path") }, modifier = Modifier.fillMaxWidth())
            JarvisSecondaryButton("Launch", onClick = { viewModel.sendLaunch(launchPath) })
            Spacer(Modifier.height(6.dp))
            OutlinedTextField(url, { url = it }, label = { Text("URL") }, modifier = Modifier.fillMaxWidth())
            JarvisSecondaryButton("Open URL", onClick = { viewModel.sendOpenUrl(url) })
            Spacer(Modifier.height(6.dp))
            OutlinedTextField(folder, { folder = it }, label = { Text("Folder") }, modifier = Modifier.fillMaxWidth())
            JarvisSecondaryButton("Open folder", onClick = { viewModel.sendOpenFolder(folder) })
            Spacer(Modifier.height(6.dp))
            JarvisSecondaryButton("Lock PC", onClick = viewModel::sendLock)
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                JarvisSecondaryButton(
                    "Shutdown (no confirm)",
                    onClick = { viewModel.sendShutdown(false) },
                    modifier = Modifier.weight(1f),
                )
                JarvisPrimaryButton(
                    "Shutdown + confirm",
                    onClick = { viewModel.sendShutdown(true) },
                    modifier = Modifier.weight(1f),
                )
            }
        }

        if (state.lastMessage.isNotBlank()) {
            JarvisPanel {
                Text("Last message", style = MaterialTheme.typography.titleMedium)
                Text(state.lastMessage, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
