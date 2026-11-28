package com.muzammil.jarvis.core.network

import java.util.UUID
import java.util.concurrent.atomic.AtomicReference
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener

enum class PcLinkConnectionState {
    Disconnected,
    Connecting,
    Connected,
    Authenticated,
    Failed,
}

data class PcLinkMessage(
    val raw: String,
    val type: String? = null,
    val requestId: String? = null,
    val success: Boolean? = null,
    val payload: JsonObject? = null,
)

/**
 * OkHttp WebSocket client for the PC companion link.
 * Only allowlisted command types may be sent; inbound JSON is validated before emission.
 */
@Singleton
class PcLinkClient @Inject constructor(
    private val okHttpClient: OkHttpClient,
) {
    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    private val webSocketRef = AtomicReference<WebSocket?>(null)
    private var authToken: String? = null

    private val _connectionState = MutableStateFlow(PcLinkConnectionState.Disconnected)
    val connectionState: StateFlow<PcLinkConnectionState> = _connectionState.asStateFlow()

    private val _messages = MutableSharedFlow<PcLinkMessage>(
        replay = 0,
        extraBufferCapacity = 64,
        onBufferOverflow = BufferOverflow.DROP_OLDEST,
    )
    val messages: SharedFlow<PcLinkMessage> = _messages.asSharedFlow()

    fun observeConnectionState(): Flow<PcLinkConnectionState> = connectionState
    fun observeMessages(): Flow<PcLinkMessage> = messages

    @Synchronized
    fun connect(host: String, port: Int, token: String) {
        require(host.isNotBlank()) { "host must not be blank" }
        require(port in 1..65535) { "port out of range" }
        require(token.isNotBlank()) { "token must not be blank" }

        disconnect()
        authToken = token
        _connectionState.value = PcLinkConnectionState.Connecting

        val sanitizedHost = host.trim().trimEnd('/')
        val url = "ws://$sanitizedHost:$port/jarvis"
        val request = Request.Builder()
            .url(url)
            .header("Authorization", "Bearer $token")
            .build()

        val socket = okHttpClient.newWebSocket(request, object : WebSocketListener() {
            override fun onOpen(webSocket: WebSocket, response: Response) {
                _connectionState.value = PcLinkConnectionState.Connected
                sendAuth(token)
            }

            override fun onMessage(webSocket: WebSocket, text: String) {
                val parsed = parseAndValidate(text) ?: return
                if (parsed.type == "auth_ok" || parsed.type == "authenticated") {
                    _connectionState.value = PcLinkConnectionState.Authenticated
                }
                _messages.tryEmit(parsed)
            }

            override fun onClosing(webSocket: WebSocket, code: Int, reason: String) {
                webSocket.close(code, reason)
            }

            override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                clearSocket(webSocket)
                _connectionState.value = PcLinkConnectionState.Disconnected
            }

            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                clearSocket(webSocket)
                _connectionState.value = PcLinkConnectionState.Failed
                _messages.tryEmit(
                    PcLinkMessage(
                        raw = """{"type":"error","message":"${t.message?.replace("\"", "'") ?: "connection failed"}"}""",
                        type = "error",
                        success = false,
                    ),
                )
            }
        })
        webSocketRef.set(socket)
    }

    @Synchronized
    fun disconnect() {
        webSocketRef.getAndSet(null)?.close(1000, "client disconnect")
        authToken = null
        if (_connectionState.value != PcLinkConnectionState.Failed) {
            _connectionState.value = PcLinkConnectionState.Disconnected
        }
    }

    /**
     * Sends an allowlisted command. Returns false if not connected or command type is not allowed.
     */
    fun sendCommand(
        type: String,
        payload: Map<String, String> = emptyMap(),
        requestId: String = UUID.randomUUID().toString(),
    ): Boolean {
        if (type !in ALLOWED_COMMANDS) return false
        val socket = webSocketRef.get() ?: return false
        val state = _connectionState.value
        if (state != PcLinkConnectionState.Connected &&
            state != PcLinkConnectionState.Authenticated
        ) {
            return false
        }

        val body = buildJsonObject {
            put("type", type)
            put("requestId", requestId)
            put(
                "payload",
                buildJsonObject {
                    payload.forEach { (k, v) -> put(k, v) }
                },
            )
        }.toString()
        return socket.send(body)
    }

    private fun sendAuth(token: String) {
        val socket = webSocketRef.get() ?: return
        val body = buildJsonObject {
            put("type", "auth")
            put("token", token)
            put("requestId", UUID.randomUUID().toString())
        }.toString()
        socket.send(body)
    }

    private fun parseAndValidate(text: String): PcLinkMessage? {
        if (text.isBlank() || text.length > MAX_MESSAGE_BYTES) return null
        return try {
            val element = json.parseToJsonElement(text)
            if (element !is JsonObject) return null
            val type = element["type"]?.jsonPrimitive?.contentOrNull
            if (type.isNullOrBlank()) return null
            if (type !in ALLOWED_RESPONSE_TYPES && type !in ALLOWED_COMMANDS) return null

            val requestId = element["requestId"]?.jsonPrimitive?.contentOrNull
            val successBool = (element["success"] as? JsonPrimitive)?.let { prim ->
                when {
                    prim.content.equals("true", ignoreCase = true) -> true
                    prim.content.equals("false", ignoreCase = true) -> false
                    else -> null
                }
            }

            val payload = element["payload"] as? JsonObject
            PcLinkMessage(
                raw = text,
                type = type,
                requestId = requestId,
                success = successBool,
                payload = payload,
            )
        } catch (_: Exception) {
            null
        }
    }

    private fun clearSocket(webSocket: WebSocket) {
        webSocketRef.compareAndSet(webSocket, null)
    }

    companion object {
        private const val MAX_MESSAGE_BYTES = 256_000

        val ALLOWED_COMMANDS: Set<String> = setOf(
            "auth",
            "ping",
            "status",
            "notify",
            "clipboard_get",
            "clipboard_set",
            "run_script",
            "open_path",
            "open_url",
            "open_folder",
            "launch",
            "lock",
            "shutdown",
            "shutdown_request",
            "media_play",
            "media_pause",
            "volume_set",
            "screenshot",
            "file_list",
            "file_get",
        )

        val ALLOWED_RESPONSE_TYPES: Set<String> = setOf(
            "auth_ok",
            "authenticated",
            "auth_fail",
            "pong",
            "status",
            "result",
            "error",
            "event",
            "ack",
        )
    }
}
