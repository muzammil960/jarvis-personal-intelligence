package com.muzammil.jarvis.feature.devicecontrol.handlers

import com.muzammil.jarvis.core.common.model.CommandHandler
import com.muzammil.jarvis.core.common.model.CommandResult
import com.muzammil.jarvis.core.common.model.ParsedCommand
import com.muzammil.jarvis.feature.devicecontrol.DeviceControlService
import javax.inject.Inject

class VolumeSetHandler @Inject constructor(
    private val deviceControl: DeviceControlService,
) : CommandHandler {
    override val intentId: String = "volume_set"
    override val aliases: Set<String> = setOf(
        "set volume",
        "volume set",
        "volume to",
        "set volume to",
        "volume karo",
        "awaz set karo",
    )

    override suspend fun execute(command: ParsedCommand): CommandResult {
        val level = command.parameters["level"]?.toIntOrNull()
            ?: return CommandResult.Failure("Please specify a volume level between 0 and 100.")
        return deviceControl.setVolumePercent(level).fold(
            onSuccess = {
                CommandResult.Success(
                    message = "Volume set to $it percent.",
                    data = mapOf("level" to it.toString()),
                )
            },
            onFailure = { CommandResult.Failure(it.message ?: "Could not set volume.") },
        )
    }
}

class VolumeUpHandler @Inject constructor(
    private val deviceControl: DeviceControlService,
) : CommandHandler {
    override val intentId: String = "volume_up"
    override val aliases: Set<String> = setOf(
        "volume up",
        "increase volume",
        "turn up volume",
        "louder",
        "awaz badhao",
        "volume badhao",
    )

    override suspend fun execute(command: ParsedCommand): CommandResult {
        val steps = command.parameters["steps"]?.toIntOrNull() ?: 1
        return deviceControl.adjustVolume(steps).fold(
            onSuccess = {
                CommandResult.Success(
                    message = "Volume raised to $it percent.",
                    data = mapOf("level" to it.toString()),
                )
            },
            onFailure = { CommandResult.Failure(it.message ?: "Could not raise volume.") },
        )
    }
}

class VolumeDownHandler @Inject constructor(
    private val deviceControl: DeviceControlService,
) : CommandHandler {
    override val intentId: String = "volume_down"
    override val aliases: Set<String> = setOf(
        "volume down",
        "decrease volume",
        "turn down volume",
        "quieter",
        "awaz kam karo",
        "volume kam karo",
    )

    override suspend fun execute(command: ParsedCommand): CommandResult {
        val steps = command.parameters["steps"]?.toIntOrNull() ?: 1
        return deviceControl.adjustVolume(-steps).fold(
            onSuccess = {
                CommandResult.Success(
                    message = "Volume lowered to $it percent.",
                    data = mapOf("level" to it.toString()),
                )
            },
            onFailure = { CommandResult.Failure(it.message ?: "Could not lower volume.") },
        )
    }
}
