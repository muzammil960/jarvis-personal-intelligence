package com.muzammil.jarvis.core.common.model

data class CommandRequest(
    val rawText: String,
    val source: CommandSource = CommandSource.Text,
    val localeHint: String? = null,
)

enum class CommandSource {
    Text,
    Voice,
    Automation,
    Overlay,
    PcLink,
    LocalAi,
}

data class ParsedCommand(
    val intentId: String,
    val parameters: Map<String, String> = emptyMap(),
    val confidence: Float = 1f,
    val requiresConfirmation: Boolean = false,
    val originalText: String = "",
)

sealed class CommandResult {
    data class Success(
        val message: String,
        val spokenMessage: String = message,
        val data: Map<String, String> = emptyMap(),
    ) : CommandResult()

    data class NeedsConfirmation(
        val message: String,
        val pending: ParsedCommand,
    ) : CommandResult()

    data class Failure(
        val message: String,
        val recoverable: Boolean = true,
        val actionLabel: String? = null,
    ) : CommandResult()

    data class Unknown(
        val message: String = "I did not recognize that command.",
    ) : CommandResult()
}

interface CommandHandler {
    val intentId: String
    val aliases: Set<String>
    val requiresConfirmation: Boolean get() = false
    suspend fun execute(command: ParsedCommand): CommandResult
}

interface CommandEngine {
    suspend fun process(request: CommandRequest): CommandResult
    suspend fun confirm(pending: ParsedCommand): CommandResult
    fun registeredIntentIds(): Set<String>
}

data class ActivityLogEntry(
    val id: Long = 0,
    val timestampMillis: Long,
    val source: CommandSource,
    val input: String,
    val intentId: String?,
    val resultMessage: String,
    val success: Boolean,
)
