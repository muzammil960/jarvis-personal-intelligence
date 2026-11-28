package com.muzammil.jarvis.feature.devicecontrol

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.BatteryManager
import android.os.Environment
import android.os.StatFs
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.roundToInt

data class BatteryStats(
    val percent: Int,
    val isCharging: Boolean,
    val plugged: Boolean,
)

data class MemoryStats(
    val availRamMb: Long,
    val totalRamMb: Long,
    val usedPercent: Int,
)

data class StorageStats(
    val availBytes: Long,
    val totalBytes: Long,
    val usedPercent: Int,
)

data class NetworkStats(
    val connected: Boolean,
    val transport: String,
    val validated: Boolean,
)

data class DeviceStats(
    val battery: BatteryStats,
    val memory: MemoryStats,
    val storage: StorageStats,
    val network: NetworkStats,
)

@Singleton
class DeviceStatsRepository @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    fun battery(): BatteryStats {
        val intent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val percent = if (level >= 0 && scale > 0) {
            ((level.toFloat() / scale.toFloat()) * 100f).roundToInt().coerceIn(0, 100)
        } else {
            val bm = context.getSystemService(Context.BATTERY_SERVICE) as BatteryManager
            bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY).coerceIn(0, 100)
        }
        val status = intent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL
        val pluggedExtra = intent?.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0) ?: 0
        return BatteryStats(
            percent = percent,
            isCharging = isCharging,
            plugged = pluggedExtra != 0,
        )
    }

    fun memory(): MemoryStats {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val info = ActivityManager.MemoryInfo()
        am.getMemoryInfo(info)
        val totalMb = info.totalMem / (1024L * 1024L)
        val availMb = info.availMem / (1024L * 1024L)
        val usedPercent = if (totalMb > 0) {
            (((totalMb - availMb).toDouble() / totalMb.toDouble()) * 100.0).roundToInt()
        } else {
            0
        }
        return MemoryStats(
            availRamMb = availMb,
            totalRamMb = totalMb,
            usedPercent = usedPercent.coerceIn(0, 100),
        )
    }

    fun storage(): StorageStats {
        val path = Environment.getDataDirectory()
        val stat = StatFs(path.path)
        val total = stat.blockCountLong * stat.blockSizeLong
        val avail = stat.availableBlocksLong * stat.blockSizeLong
        val usedPercent = if (total > 0) {
            (((total - avail).toDouble() / total.toDouble()) * 100.0).roundToInt()
        } else {
            0
        }
        return StorageStats(
            availBytes = avail,
            totalBytes = total,
            usedPercent = usedPercent.coerceIn(0, 100),
        )
    }

    fun network(): NetworkStats {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = cm.activeNetwork
        val caps = network?.let { cm.getNetworkCapabilities(it) }
        if (caps == null) {
            return NetworkStats(connected = false, transport = "none", validated = false)
        }
        val transport = when {
            caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "wifi"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "cellular"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "ethernet"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_BLUETOOTH) -> "bluetooth"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN) -> "vpn"
            else -> "other"
        }
        val validated = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
        val connected = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        return NetworkStats(connected = connected, transport = transport, validated = validated)
    }

    fun snapshot(): DeviceStats = DeviceStats(
        battery = battery(),
        memory = memory(),
        storage = storage(),
        network = network(),
    )

    fun formatBytes(bytes: Long): String {
        if (bytes < 1024) return "$bytes B"
        val kb = bytes / 1024.0
        if (kb < 1024) return String.format("%.1f KB", kb)
        val mb = kb / 1024.0
        if (mb < 1024) return String.format("%.1f MB", mb)
        val gb = mb / 1024.0
        return String.format("%.2f GB", gb)
    }
}
