package com.muzammil.jarvis.feature.assistant

import com.muzammil.jarvis.core.common.model.CommandEngine
import com.muzammil.jarvis.core.common.model.CommandRequest
import com.muzammil.jarvis.core.common.model.CommandResult
import com.muzammil.jarvis.core.common.model.ParsedCommand
import com.muzammil.jarvis.core.common.model.AssistantState
import com.muzammil.jarvis.core.common.model.CommandHandler
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DefaultCommandEngine @Inject constructor(
    private val parser: CommandParser,
    private val stateManager: AssistantStateManager,
    private val handlers: Set<@JvmSuppressWildcards CommandHandler>,
) : CommandEngine {

    private val handlerByIntent: Map<String, CommandHandler> by lazy {
        handlers.associateBy { it.intentId }
    }

    override suspend fun process(request: CommandRequest): CommandResult {
        stateManager.setState(AssistantState.Processing)
        val parsed = parser.parse(request.rawText, handlers)
            ?: run {
                stateManager.setState(AssistantState.Standby)
                return CommandResult.Unknown()
            }

        val handler = handlerByIntent[parsed.intentId]
            ?: run {
                stateManager.setState(AssistantState.Standby)
                return CommandResult.Unknown("No handler registered for ${parsed.intentId}.")
            }

        if (handler.requiresConfirmation || parsed.requiresConfirmation) {
            stateManager.setState(AssistantState.Standby)
            return CommandResult.NeedsConfirmation(
                message = "Confirm: ${parsed.intentId.replace('_', ' ')}?",
                pending = parsed.copy(requiresConfirmation = true),
            )
        }

        return execute(handler, parsed)
    }

    override suspend fun confirm(pending: ParsedCommand): CommandResult {
        val handler = handlerByIntent[pending.intentId]
            ?: return CommandResult.Failure("No handler for ${pending.intentId}.", recoverable = false)
        return execute(handler, pending.copy(requiresConfirmation = false))
    }

    override fun registeredIntentIds(): Set<String> = handlerByIntent.keys

    private suspend fun execute(handler: CommandHandler, command: ParsedCommand): CommandResult {
        stateManager.setState(AssistantState.Executing)
        return try {
            val result = handler.execute(command)
            when (result) {
                is CommandResult.Success -> stateManager.setState(AssistantState.TaskCompleted)
                is CommandResult.Failure -> stateManager.setState(AssistantState.Error)
                is CommandResult.Unknown -> stateManager.setState(AssistantState.Standby)
                is CommandResult.NeedsConfirmation -> stateManager.setState(AssistantState.Standby)
            }
            result
        } catch (t: Throwable) {
            stateManager.setState(AssistantState.Error)
            CommandResult.Failure(
                message = t.message ?: "Command failed.",
                recoverable = true,
            )
        }
    }
}
