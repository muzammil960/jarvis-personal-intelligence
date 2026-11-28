package com.muzammil.jarvis.feature.assistant

import com.muzammil.jarvis.core.common.model.CommandHandler
import com.muzammil.jarvis.core.common.model.ParsedCommand
import com.muzammil.jarvis.core.common.util.TextNormalizer
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Normalizes free-form text (including Roman Urdu aliases) and maps it to a [ParsedCommand].
 */
@Singleton
class CommandParser @Inject constructor() {

    fun parse(rawText: String, handlers: Collection<CommandHandler>): ParsedCommand? {
        val normalized = TextNormalizer.normalize(rawText)
        if (normalized.isBlank()) return null

        val stripped = stripWakePhrase(normalized)
        if (stripped.isBlank()) return null

        // Longest-alias-first so "turn on flashlight" wins over "flashlight".
        val aliasIndex = buildAliasIndex(handlers)
        val matched = aliasIndex.firstOrNull { (alias, _) ->
            stripped == alias || stripped.startsWith("$alias ") || stripped.endsWith(" $alias") ||
                " $alias " in " $stripped "
        } ?: return null

        val (alias, handler) = matched
        val remainder = stripped
            .replaceFirst(alias, "")
            .trim()
        val parameters = extractParameters(handler.intentId, stripped, remainder)

        return ParsedCommand(
            intentId = handler.intentId,
            parameters = parameters,
            confidence = if (stripped == alias) 1f else 0.9f,
            requiresConfirmation = handler.requiresConfirmation,
            originalText = rawText,
        )
    }

    /**
     * Direct alias lookup used by unit tests and simple matching without a handler set.
     */
    fun matchIntent(rawText: String, aliasesByIntent: Map<String, Set<String>>): ParsedCommand? {
        val normalized = TextNormalizer.normalize(rawText)
        if (normalized.isBlank()) return null
        val stripped = stripWakePhrase(normalized)

        val flat = aliasesByIntent
            .flatMap { (intentId, aliases) -> aliases.map { TextNormalizer.normalize(it) to intentId } }
            .sortedByDescending { it.first.length }

        val match = flat.firstOrNull { (alias, _) ->
            stripped == alias || stripped.startsWith("$alias ") || stripped.endsWith(" $alias") ||
                " $alias " in " $stripped "
        } ?: return null

        val remainder = stripped.replaceFirst(match.first, "").trim()
        return ParsedCommand(
            intentId = match.second,
            parameters = extractParameters(match.second, stripped, remainder),
            confidence = if (stripped == match.first) 1f else 0.9f,
            originalText = rawText,
        )
    }

    private fun buildAliasIndex(handlers: Collection<CommandHandler>): List<Pair<String, CommandHandler>> {
        return handlers
            .flatMap { handler ->
                (handler.aliases + handler.intentId)
                    .map { TextNormalizer.normalize(it) to handler }
                    .filter { it.first.isNotBlank() }
            }
            .sortedByDescending { it.first.length }
    }

    private fun stripWakePhrase(normalized: String): String {
        val wake = listOf("hey jarvis", "ok jarvis", "jarvis")
        var text = normalized
        for (phrase in wake) {
            if (text.startsWith(phrase)) {
                text = text.removePrefix(phrase).trim()
                break
            }
        }
        return text
    }

    private fun extractParameters(
        intentId: String,
        fullText: String,
        remainder: String,
    ): Map<String, String> {
        val params = mutableMapOf<String, String>()
        when (intentId) {
            "volume_set" -> {
                val level = NUMBER_REGEX.find(fullText)?.value
                    ?: PERCENT_REGEX.find(fullText)?.groupValues?.getOrNull(1)
                if (level != null) params["level"] = level.filter { it.isDigit() }
            }
            "volume_up", "volume_down" -> {
                val steps = NUMBER_REGEX.find(remainder)?.value
                if (steps != null) params["steps"] = steps
            }
            "open_url" -> {
                val url = URL_REGEX.find(fullText)?.value
                    ?: remainder.takeIf { it.isNotBlank() }
                if (url != null) params["url"] = url
            }
            "open_app" -> {
                val app = remainder
                    .removePrefix("app")
                    .removePrefix("application")
                    .trim()
                    .ifBlank { null }
                if (app != null) params["app"] = app
            }
            else -> {
                if (remainder.isNotBlank()) params["query"] = remainder
            }
        }
        return params
    }

    companion object {
        private val NUMBER_REGEX = Regex("""\b(\d{1,3})\b""")
        private val PERCENT_REGEX = Regex("""(\d{1,3})\s*%""")
        private val URL_REGEX = Regex("""https?://\S+|www\.\S+""", RegexOption.IGNORE_CASE)
    }
}
