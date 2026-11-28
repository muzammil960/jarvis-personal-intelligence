package com.muzammil.jarvis

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import com.muzammil.jarvis.core.common.Constants
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class JarvisApplication : Application(), Configuration.Provider {

    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    override fun onCreate() {
        super.onCreate()
        createNotificationChannels()
    }

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = getSystemService(NotificationManager::class.java) ?: return
        val channels = listOf(
            NotificationChannel(
                Constants.NOTIFICATION_CHANNEL_ASSISTANT,
                "Assistant",
                NotificationManager.IMPORTANCE_DEFAULT,
            ),
            NotificationChannel(
                Constants.NOTIFICATION_CHANNEL_REMINDERS,
                "Reminders",
                NotificationManager.IMPORTANCE_HIGH,
            ),
            NotificationChannel(
                Constants.NOTIFICATION_CHANNEL_AUTOMATION,
                "Automation",
                NotificationManager.IMPORTANCE_LOW,
            ),
            NotificationChannel(
                Constants.NOTIFICATION_CHANNEL_PC,
                "PC Link",
                NotificationManager.IMPORTANCE_DEFAULT,
            ),
        )
        manager.createNotificationChannels(channels)
    }
}
