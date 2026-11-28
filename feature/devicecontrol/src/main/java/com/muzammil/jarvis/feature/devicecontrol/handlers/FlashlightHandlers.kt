package com.muzammil.jarvis.feature.devicecontrol.handlers

import com.muzammil.jarvis.core.common.model.CommandHandler
import com.muzammil.jarvis.core.common.model.CommandResult
import com.muzammil.jarvis.core.common.model.ParsedCommand
import com.muzammil.jarvis.feature.devicecontrol.DeviceControlService
import javax.inject.Inject

class FlashlightOnHandler @Inject constructor(
    private val deviceControl: DeviceControlService,
) : CommandHandler {
    override val intentId: String = "flashlight_on"
    override val aliases: Set<String> = FLASHLIGHT_ON_ALIASES

    override suspend fun execute(command: ParsedCommand): CommandResult {
        return deviceControl.setFlashlight(true).fold(
            onSuccess = {
                CommandResult.Success(
                    message = "Flashlight turned on.",
                    data = mapOf("enabled" to "true"),
                )
            },
            onFailure = {
                CommandResult.Failure(it.message ?: "Could not turn on flashlight.")
            },
        )
    }

    companion object {
        val FLASHLIGHT_ON_ALIASES: Set<String> = setOf(
            "flashlight on",
            "torch on",
            "turn on flashlight",
            "turn on the flashlight",
            "turn on torch",
            "flashlight on karo",
            "torch on karo",
            "light on karo",
            "flashlight chalao",
            "torch chalao",
            "switch on flashlight",
            "enable flashlight",
        )
    }
}

class FlashlightOffHandler @Inject constructor(
    private val deviceControl: DeviceControlService,
) : CommandHandler {
    override val intentId: String = "flashlight_off"
    override val aliases: Set<String> = FLASHLIGHT_OFF_ALIASES

    override suspend fun execute(command: ParsedCommand): CommandResult {
        return deviceControl.setFlashlight(false).fold(
            onSuccess = {
                CommandResult.Success(
                    message = "Flashlight turned off.",
                    data = mapOf("enabled" to "false"),
                )
            },
            onFailure = {
                CommandResult.Failure(it.message ?: "Could not turn off flashlight.")
            },
        )
    }

    companion object {
        val FLASHLIGHT_OFF_ALIASES: Set<String> = setOf(
            "flashlight off",
            "torch off",
            "turn off flashlight",
            "turn off the flashlight",
            "turn off torch",
            "flashlight off karo",
            "torch off karo",
            "light off karo",
            "flashlight band karo",
            "torch band karo",
            "switch off flashlight",
            "disable flashlight",
        )
    }
}
