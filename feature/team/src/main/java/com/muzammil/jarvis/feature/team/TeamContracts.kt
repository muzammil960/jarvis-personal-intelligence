
package com.muzammil.jarvis.feature.team

/**
 * Architecture-ready contracts for future secure team sync.
 * Not enabled in v1.0.0 navigation / production flows.
 */
interface TeamSyncGateway {
    suspend fun isConfigured(): Boolean
    suspend fun connect()
    suspend fun disconnect()
}

interface TeamMessageBus {
    suspend fun publish(channel: String, payload: String)
    suspend fun subscribe(channel: String): Boolean
}

data class TeamMember(
    val id: String,
    val displayName: String,
    val role: String = "member",
)

data class TeamChannel(
    val id: String,
    val title: String,
)
