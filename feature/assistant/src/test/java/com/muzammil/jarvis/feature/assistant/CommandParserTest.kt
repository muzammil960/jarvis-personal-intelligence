package com.muzammil.jarvis.feature.assistant

import com.google.common.truth.Truth.assertThat
import com.muzammil.jarvis.feature.devicecontrol.handlers.FlashlightOffHandler
import com.muzammil.jarvis.feature.devicecontrol.handlers.FlashlightOnHandler
import org.junit.Test

class CommandParserTest {

    private val parser = CommandParser()

    private val flashlightAliases = mapOf(
        "flashlight_on" to FlashlightOnHandler.FLASHLIGHT_ON_ALIASES,
        "flashlight_off" to FlashlightOffHandler.FLASHLIGHT_OFF_ALIASES,
    )

    @Test
    fun flashlightOn_englishAliases() {
        val samples = listOf(
            "flashlight on",
            "torch on",
            "turn on flashlight",
            "Turn On The Flashlight!",
            "switch on flashlight",
        )
        for (sample in samples) {
            val parsed = parser.matchIntent(sample, flashlightAliases)
            assertThat(parsed).isNotNull()
            assertThat(parsed!!.intentId).isEqualTo("flashlight_on")
        }
    }

    @Test
    fun flashlightOn_romanUrduAliases() {
        val samples = listOf(
            "flashlight on karo",
            "torch on karo",
            "light on karo",
            "flashlight chalao",
            "torch chalao",
        )
        for (sample in samples) {
            val parsed = parser.matchIntent(sample, flashlightAliases)
            assertThat(parsed).isNotNull()
            assertThat(parsed!!.intentId).isEqualTo("flashlight_on")
        }
    }

    @Test
    fun flashlightOff_aliases() {
        val samples = listOf(
            "flashlight off",
            "torch off",
            "turn off flashlight",
            "flashlight band karo",
            "torch off karo",
        )
        for (sample in samples) {
            val parsed = parser.matchIntent(sample, flashlightAliases)
            assertThat(parsed).isNotNull()
            assertThat(parsed!!.intentId).isEqualTo("flashlight_off")
        }
    }

    @Test
    fun wakePhrase_isStripped() {
        val parsed = parser.matchIntent("hey jarvis flashlight on", flashlightAliases)
        assertThat(parsed).isNotNull()
        assertThat(parsed!!.intentId).isEqualTo("flashlight_on")
    }

    @Test
    fun unknownCommand_returnsNull() {
        val parsed = parser.matchIntent("make me a sandwich", flashlightAliases)
        assertThat(parsed).isNull()
    }

    @Test
    fun blankCommand_returnsNull() {
        assertThat(parser.matchIntent("   ", flashlightAliases)).isNull()
        assertThat(parser.matchIntent("hey jarvis", flashlightAliases)).isNull()
    }
}
