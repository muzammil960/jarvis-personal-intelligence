package com.muzammil.jarvis.feature.devicecontrol.handlers

import com.muzammil.jarvis.core.common.model.CommandHandler
import com.muzammil.jarvis.core.common.model.CommandResult
import com.muzammil.jarvis.core.common.model.ParsedCommand
import com.muzammil.jarvis.feature.devicecontrol.DeviceControlService
import javax.inject.Inject

class OpenUrlHandler @Inject constructor(
    private val deviceControl: DeviceControlService,
) : CommandHandler {
    override val intentId: String = "open_url"
    override val aliases: Set<String> = setOf(
        "open url",
        "open link",
        "browse",
        "open website",
        "website kholo",
        "link kholo",
    )

    override suspend fun execute(command: ParsedCommand): CommandResult {
        val url = command.parameters["url"]
            ?: command.parameters["query"]
            ?: return CommandResult.Failure("Please provide a URL to open.")
        return deviceControl.openUrl(url).fold(
            onSuccess = {
                CommandResult.Success(
                    message = "Opening $url.",
                    data = mapOf("url" to url),
                )
            },
            onFailure = { CommandResult.Failure(it.message ?: "Could not open URL.") },
        )
    }
}

class OpenAppHandler @Inject constructor(
    private val deviceControl: DeviceControlService,
) : CommandHandler {
    override val intentId: String = "open_app"
    override val aliases: Set<String> = setOf(
        "open app",
        "launch app",
        "start app",
        "open application",
        "app kholo",
        "application kholo",
    )

    override suspend fun execute(command: ParsedCommand): CommandResult {
        val app = command.parameters["app"]
            ?: command.parameters["query"]
            ?: return CommandResult.Failure("Please specify which app to open.")
        return deviceControl.openApp(app).fold(
            onSuccess = {
                CommandResult.Success(
                    message = "Opening $it.",
                    data = mapOf("app" to it),
                )
            },
            onFailure = { CommandResult.Failure(it.message ?: "Could not open app.") },
        )
    }
}

class OpenSettingsHandler @Inject constructor(
    private val deviceControl: DeviceControlService,
) : CommandHandler {
    override val intentId: String = "open_settings"
    override val aliases: Set<String> = setOf(
        "open settings",
        "settings",
        "phone settings",
        "system settings",
        "settings kholo",
    )

    override suspend fun execute(command: ParsedCommand): CommandResult {
        return deviceControl.openSettings().fold(
            onSuccess = { CommandResult.Success("Opening settings.") },
            onFailure = { CommandResult.Failure(it.message ?: "Could not open settings.") },
        )
    }
}

class OpenWifiHandler @Inject constructor(
    private val deviceControl: DeviceControlService,
) : CommandHandler {
    override val intentId: String = "open_wifi"
    override val aliases: Set<String> = setOf(
        "open wifi",
        "wifi settings",
        "open wi fi",
        "wi fi settings",
        "wifi kholo",
        "wifi on karo",
    )

    override suspend fun execute(command: ParsedCommand): CommandResult {
        return deviceControl.openWifiSettings().fold(
            onSuccess = { CommandResult.Success("Opening Wi‑Fi settings.") },
            onFailure = { CommandResult.Failure(it.message ?: "Could not open Wi‑Fi settings.") },
        )
    }
}

class OpenBluetoothHandler @Inject constructor(
    private val deviceControl: DeviceControlService,
) : CommandHandler {
    override val intentId: String = "open_bluetooth"
    override val aliases: Set<String> = setOf(
        "open bluetooth",
        "bluetooth settings",
        "bluetooth kholo",
        "bluetooth on karo",
    )

    override suspend fun execute(command: ParsedCommand): CommandResult {
        return deviceControl.openBluetoothSettings().fold(
            onSuccess = { CommandResult.Success("Opening Bluetooth settings.") },
            onFailure = { CommandResult.Failure(it.message ?: "Could not open Bluetooth settings.") },
        )
    }
}

class OpenCameraHandler @Inject constructor(
    private val deviceControl: DeviceControlService,
) : CommandHandler {
    override val intentId: String = "open_camera"
    override val aliases: Set<String> = setOf(
        "open camera",
        "camera",
        "take photo",
        "camera kholo",
        "photo lo",
    )

    override suspend fun execute(command: ParsedCommand): CommandResult {
        return deviceControl.openCamera().fold(
            onSuccess = { CommandResult.Success("Opening camera.") },
            onFailure = { CommandResult.Failure(it.message ?: "Could not open camera.") },
        )
    }
}
