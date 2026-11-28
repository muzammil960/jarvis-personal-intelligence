package com.muzammil.jarvis.feature.devicecontrol.handlers

import com.muzammil.jarvis.core.common.model.CommandHandler
import com.muzammil.jarvis.core.common.model.CommandResult
import com.muzammil.jarvis.core.common.model.ParsedCommand
import com.muzammil.jarvis.feature.devicecontrol.DeviceStatsRepository
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import javax.inject.Inject

class BatteryStatusHandler @Inject constructor(
    private val stats: DeviceStatsRepository,
) : CommandHandler {
    override val intentId: String = "battery_status"
    override val aliases: Set<String> = setOf(
        "battery status",
        "battery level",
        "battery",
        "check battery",
        "battery kitni hai",
        "battery batao",
    )

    override suspend fun execute(command: ParsedCommand): CommandResult {
        val b = stats.battery()
        val charging = when {
            b.isCharging -> "charging"
            b.plugged -> "plugged in"
            else -> "on battery"
        }
        return CommandResult.Success(
            message = "Battery is at ${b.percent} percent and $charging.",
            data = mapOf(
                "percent" to b.percent.toString(),
                "charging" to b.isCharging.toString(),
                "plugged" to b.plugged.toString(),
            ),
        )
    }
}

class NetworkStatusHandler @Inject constructor(
    private val stats: DeviceStatsRepository,
) : CommandHandler {
    override val intentId: String = "network_status"
    override val aliases: Set<String> = setOf(
        "network status",
        "internet status",
        "wifi status",
        "connection status",
        "network check",
        "internet chal raha hai",
    )

    override suspend fun execute(command: ParsedCommand): CommandResult {
        val n = stats.network()
        val message = if (!n.connected) {
            "No active network connection."
        } else {
            val validated = if (n.validated) "with internet access" else "without validated internet"
            "Connected via ${n.transport} $validated."
        }
        return CommandResult.Success(
            message = message,
            data = mapOf(
                "connected" to n.connected.toString(),
                "transport" to n.transport,
                "validated" to n.validated.toString(),
            ),
        )
    }
}

class StorageStatusHandler @Inject constructor(
    private val stats: DeviceStatsRepository,
) : CommandHandler {
    override val intentId: String = "storage_status"
    override val aliases: Set<String> = setOf(
        "storage status",
        "storage space",
        "disk space",
        "free space",
        "storage check",
        "storage batao",
    )

    override suspend fun execute(command: ParsedCommand): CommandResult {
        val s = stats.storage()
        val free = stats.formatBytes(s.availBytes)
        val total = stats.formatBytes(s.totalBytes)
        return CommandResult.Success(
            message = "Storage is ${s.usedPercent} percent used. $free free of $total.",
            data = mapOf(
                "availBytes" to s.availBytes.toString(),
                "totalBytes" to s.totalBytes.toString(),
                "usedPercent" to s.usedPercent.toString(),
            ),
        )
    }
}

class TimeStatusHandler @Inject constructor() : CommandHandler {
    override val intentId: String = "time_status"
    override val aliases: Set<String> = setOf(
        "what time is it",
        "current time",
        "time",
        "tell me the time",
        "time batao",
        "kitna baja hai",
        "date",
        "what is the date",
        "today date",
    )

    override suspend fun execute(command: ParsedCommand): CommandResult {
        val now = Date()
        val timeFmt = SimpleDateFormat("h:mm a", Locale.getDefault()).apply {
            timeZone = TimeZone.getDefault()
        }
        val dateFmt = SimpleDateFormat("EEEE, MMMM d, yyyy", Locale.getDefault())
        val time = timeFmt.format(now)
        val date = dateFmt.format(now)
        return CommandResult.Success(
            message = "It is $time on $date.",
            data = mapOf(
                "time" to time,
                "date" to date,
                "epochMillis" to now.time.toString(),
            ),
        )
    }
}
