package com.muzammil.jarvis.feature.devicecontrol

import android.bluetooth.BluetoothAdapter
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DeviceControlService @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val cameraManager: CameraManager =
        context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
    private val audioManager: AudioManager =
        context.getSystemService(Context.AUDIO_SERVICE) as AudioManager

    @Volatile
    private var torchOn: Boolean = false

    fun setFlashlight(enabled: Boolean): Result<Boolean> {
        return try {
            val cameraId = findTorchCameraId()
                ?: return Result.failure(IllegalStateException("No flashlight available on this device."))
            cameraManager.setTorchMode(cameraId, enabled)
            torchOn = enabled
            Result.success(enabled)
        } catch (t: Throwable) {
            Result.failure(t)
        }
    }

    fun isFlashlightOn(): Boolean = torchOn

    fun setVolumePercent(percent: Int): Result<Int> {
        return try {
            val max = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
            val clamped = percent.coerceIn(0, 100)
            val index = ((clamped / 100.0) * max).toInt().coerceIn(0, max)
            audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, index, AudioManager.FLAG_SHOW_UI)
            Result.success(clamped)
        } catch (t: Throwable) {
            Result.failure(t)
        }
    }

    fun adjustVolume(steps: Int): Result<Int> {
        return try {
            val direction = if (steps >= 0) AudioManager.ADJUST_RAISE else AudioManager.ADJUST_LOWER
            repeat(kotlin.math.abs(steps).coerceAtLeast(1)) {
                audioManager.adjustStreamVolume(
                    AudioManager.STREAM_MUSIC,
                    direction,
                    AudioManager.FLAG_SHOW_UI,
                )
            }
            val max = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
            val current = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
            Result.success(((current.toDouble() / max) * 100).toInt())
        } catch (t: Throwable) {
            Result.failure(t)
        }
    }

    fun currentVolumePercent(): Int {
        val max = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
        val current = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
        return ((current.toDouble() / max) * 100).toInt()
    }

    fun openUrl(url: String): Result<Unit> {
        return try {
            var target = url.trim()
            if (!target.startsWith("http://") && !target.startsWith("https://")) {
                target = "https://$target"
            }
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(target)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            Result.success(Unit)
        } catch (t: Throwable) {
            Result.failure(t)
        }
    }

    fun openApp(appNameOrPackage: String): Result<String> {
        val query = appNameOrPackage.trim()
        if (query.isBlank()) {
            return Result.failure(IllegalArgumentException("App name is required."))
        }
        return try {
            val pm = context.packageManager
            // Direct package launch
            pm.getLaunchIntentForPackage(query)?.let { intent ->
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(intent)
                return Result.success(query)
            }

            val mainIntent = Intent(Intent.ACTION_MAIN, null).apply {
                addCategory(Intent.CATEGORY_LAUNCHER)
            }
            val apps = pm.queryIntentActivities(mainIntent, PackageManager.MATCH_ALL)
            val match = apps.firstOrNull { resolve ->
                val label = resolve.loadLabel(pm).toString()
                label.equals(query, ignoreCase = true) ||
                    label.contains(query, ignoreCase = true) ||
                    resolve.activityInfo.packageName.equals(query, ignoreCase = true)
            } ?: return Result.failure(IllegalStateException("App not found: $query"))

            val launch = Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_LAUNCHER)
                setClassName(
                    match.activityInfo.packageName,
                    match.activityInfo.name,
                )
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(launch)
            Result.success(match.loadLabel(pm).toString())
        } catch (t: Throwable) {
            Result.failure(t)
        }
    }

    fun openSettings(): Result<Unit> = startAction(Settings.ACTION_SETTINGS)

    fun openWifiSettings(): Result<Unit> = startAction(Settings.ACTION_WIFI_SETTINGS)

    fun openBluetoothSettings(): Result<Unit> = startAction(Settings.ACTION_BLUETOOTH_SETTINGS)

    fun openCamera(): Result<Unit> {
        return try {
            val intent = Intent("android.media.action.IMAGE_CAPTURE").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            if (intent.resolveActivity(context.packageManager) == null) {
                return Result.failure(IllegalStateException("No camera app available."))
            }
            context.startActivity(intent)
            Result.success(Unit)
        } catch (t: Throwable) {
            Result.failure(t)
        }
    }

    fun bluetoothEnabled(): Boolean? {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                // Reading adapter state may require BLUETOOTH_CONNECT; best-effort.
                BluetoothAdapter.getDefaultAdapter()?.isEnabled
            } else {
                @Suppress("DEPRECATION")
                BluetoothAdapter.getDefaultAdapter()?.isEnabled
            }
        } catch (_: SecurityException) {
            null
        }
    }

    private fun startAction(action: String): Result<Unit> {
        return try {
            val intent = Intent(action).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
            context.startActivity(intent)
            Result.success(Unit)
        } catch (t: Throwable) {
            Result.failure(t)
        }
    }

    private fun findTorchCameraId(): String? {
        return cameraManager.cameraIdList.firstOrNull { id ->
            val chars = cameraManager.getCameraCharacteristics(id)
            chars.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
        }
    }
}
