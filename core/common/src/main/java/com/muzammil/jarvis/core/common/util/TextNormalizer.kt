package com.muzammil.jarvis.core.common.util

object TextNormalizer {
    private val punctuation = Regex("[^\\p{L}\\p{N}\\s]")
    private val whitespace = Regex("\\s+")

    fun normalize(input: String): String {
        return input
            .lowercase()
            .replace(punctuation, " ")
            .replace(whitespace, " ")
            .trim()
    }

    fun tokens(input: String): List<String> = normalize(input).split(" ").filter { it.isNotBlank() }
}
