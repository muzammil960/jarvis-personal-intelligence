
package com.muzammil.jarvis.feature.pclink

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.muzammil.jarvis.core.common.Constants
import com.muzammil.jarvis.core.network.PcLinkClient
import com.muzammil.jarvis.core.network.PcLinkConnectionState
import com.muzammil.jarvis.core.network.PcLinkMessage
import com.muzammil.jarvis.core.preferences.PreferencesRepository
import com.muzammil.jarvis.core.security.SecureCredentialStore
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class PcLinkUiState(
    val host: String = "",
    val port: Int = Constants.PC_DEFAULT_PORT,
    val tokenMasked: String = "",
    val tokenInput: String = "",
    val connectionState: PcLinkConnectionState = PcLinkConnectionState.Disconnected,
    val lastMessage: String = "",
    val message: String = "Pair with the Windows companion using a shared token stored in Keystore.",
)

/**
 * UI for PC companion link. Uses core [SecureCredentialStore] and [PcLinkClient].
 */
@HiltViewModel
class PcLinkViewModel @Inject constructor(
    private val pcLinkClient: PcLinkClient,
    private val credentialStore: SecureCredentialStore,
    private val preferencesRepository: PreferencesRepository,
) : ViewModel() {

    private val tokenInput = MutableStateFlow("")
    private val hostInput = MutableStateFlow("")
    private val portInput = MutableStateFlow(Constants.PC_DEFAULT_PORT)
    private val lastMessage = MutableStateFlow("")
    private val message = MutableStateFlow(
        "Pair with the Windows companion using a shared token stored in Keystore.",
    )

    private data class Draft(val host: String, val port: Int, val token: String)

    private val draft = combine(hostInput, portInput, tokenInput) { host, port, token ->
        Draft(host, port, token)
    }

    val uiState: StateFlow<PcLinkUiState> = combine(
        preferencesRepository.preferences,
        pcLinkClient.connectionState,
        draft,
        lastMessage,
        message,
    ) { prefs, conn, d, last, msg ->
        val stored = credentialStore.getPcPairingToken()
        PcLinkUiState(
            host = d.host.ifBlank { prefs.pcHost },
            port = d.port.takeIf { it > 0 } ?: prefs.pcPort,
            tokenMasked = stored?.let { mask(it) }.orEmpty(),
            tokenInput = d.token,
            connectionState = conn,
            lastMessage = last,
            message = msg,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), PcLinkUiState())

    init {
        viewModelScope.launch {
            preferencesRepository.preferences.collect { prefs ->
                if (hostInput.value.isBlank()) hostInput.value = prefs.pcHost
                portInput.value = prefs.pcPort
            }
        }
        viewModelScope.launch {
            pcLinkClient.messages.collect { msg: PcLinkMessage ->
                lastMessage.value = msg.raw.take(400)
            }
        }
    }

    fun setHost(value: String) {
        hostInput.value = value
    }

    fun setPort(value: String) {
        portInput.value = value.toIntOrNull()?.coerceIn(1, 65535) ?: Constants.PC_DEFAULT_PORT
    }

    fun setTokenInput(value: String) {
        tokenInput.value = value
    }

    fun saveToken() {
        val token = tokenInput.value.trim()
        if (token.isBlank()) {
            message.value = "Token required"
            return
        }
        credentialStore.storePcPairingToken(token)
        tokenInput.value = ""
        viewModelScope.launch {
            preferencesRepository.update {
                it.copy(
                    pcHost = hostInput.value.trim(),
                    pcPort = portInput.value,
                    pcPaired = true,
                )
            }
            message.value = "Token stored in SecureCredentialStore (Android Keystore)."
        }
    }

    fun clearToken() {
        credentialStore.deletePcPairingToken()
        viewModelScope.launch {
            preferencesRepository.update { it.copy(pcPaired = false) }
            message.value = "Pairing token cleared."
        }
    }

    fun connect() {
        val host = hostInput.value.trim()
        val token = credentialStore.getPcPairingToken()
        if (host.isBlank() || token.isNullOrBlank()) {
            message.value = "Host and saved token required"
            return
        }
        viewModelScope.launch {
            preferencesRepository.update {
                it.copy(pcHost = host, pcPort = portInput.value, pcPaired = true)
            }
        }
        pcLinkClient.connect(host, portInput.value, token)
        message.value = "Connecting to ws://$host:${portInput.value}/jarvis …"
    }

    fun disconnect() {
        pcLinkClient.disconnect()
        message.value = "Disconnected"
    }

    fun sendStatus() {
        val ok = pcLinkClient.sendCommand("status")
        message.value = if (ok) "Sent status" else "Not connected / command blocked"
    }

    fun sendLaunch(app: String) {
        val ok = pcLinkClient.sendCommand("launch", mapOf("path" to app))
        message.value = if (ok) "Sent launch" else "Not connected / command blocked"
    }

    fun sendOpenUrl(url: String) {
        val ok = pcLinkClient.sendCommand("open_url", mapOf("url" to url))
        message.value = if (ok) "Sent open_url" else "Not connected / command blocked"
    }

    fun sendOpenFolder(path: String) {
        val ok = pcLinkClient.sendCommand("open_folder", mapOf("path" to path))
        message.value = if (ok) "Sent open_folder" else "Not connected / command blocked"
    }

    fun sendLock() {
        val ok = pcLinkClient.sendCommand("lock")
        message.value = if (ok) "Sent lock" else "Not connected / command blocked"
    }

    fun sendShutdown(confirm: Boolean) {
        val ok = pcLinkClient.sendCommand(
            "shutdown",
            mapOf("confirm" to confirm.toString()),
        )
        message.value = if (ok) {
            if (confirm) "Sent shutdown (confirmed)" else "Sent shutdown without confirm — companion should refuse"
        } else {
            "Not connected / command blocked"
        }
    }

    private fun mask(token: String): String {
        if (token.length <= 4) return "****"
        return token.take(2) + "•".repeat((token.length - 4).coerceAtMost(12)) + token.takeLast(2)
    }
}
