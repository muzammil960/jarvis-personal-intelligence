
package com.muzammil.jarvis.feature.overlay

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.WindowManager
import android.widget.TextView
import androidx.core.app.NotificationCompat
import com.muzammil.jarvis.core.common.Constants
import com.muzammil.jarvis.core.preferences.PreferencesRepository
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

@AndroidEntryPoint
class AssistantOverlayService : Service() {

    @Inject lateinit var preferencesRepository: PreferencesRepository

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var job: Job? = null
    private var windowManager: WindowManager? = null
    private var bubble: TextView? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopSelf()
            return START_NOT_STICKY
        }
        val nm = getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(
            NotificationChannel(
                Constants.NOTIFICATION_CHANNEL_ASSISTANT,
                "Jarvis Assistant",
                NotificationManager.IMPORTANCE_LOW,
            ),
        )
        val stop = PendingIntent.getService(
            this,
            2,
            Intent(this, AssistantOverlayService::class.java).setAction(ACTION_STOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        startForeground(
            NOTIFICATION_ID,
            NotificationCompat.Builder(this, Constants.NOTIFICATION_CHANNEL_ASSISTANT)
                .setContentTitle("Assistant bubble")
                .setContentText("Floating assistant active")
                .setSmallIcon(android.R.drawable.ic_btn_speak_now)
                .setOngoing(true)
                .addAction(0, "Stop", stop)
                .build(),
        )
        showBubble()
        return START_STICKY
    }

    private fun showBubble() {
        if (bubble != null) return
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        }
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            type,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT,
        ).apply {
            gravity = Gravity.BOTTOM or Gravity.END
            x = 32
            y = 180
        }
        val view = TextView(this).apply {
            text = "J"
            textSize = 22f
            setTextColor(0xFF001018.toInt())
            setPadding(36, 28, 36, 28)
            setBackgroundColor(0xFF00E5FF.toInt())
            contentDescription = "Jarvis assistant bubble"
        }
        view.setOnTouchListener(
            OverlayDragTouchListener(params, windowManager!!) {
                sendBroadcast(Intent(ACTION_BUBBLE_TAP).setPackage(packageName))
            },
        )
        bubble = view
        windowManager?.addView(view, params)
        job = scope.launch {
            preferencesRepository.preferences.collect { prefs ->
                view.alpha = prefs.overlayOpacity.coerceIn(0.3f, 1f)
                val scale = prefs.overlaySize.coerceIn(0.6f, 2f)
                view.textSize = 20f * scale
                if (prefs.batterySaving) view.alpha = (prefs.overlayOpacity * 0.55f).coerceIn(0.2f, 1f)
            }
        }
    }

    override fun onDestroy() {
        job?.cancel()
        bubble?.let { windowManager?.removeView(it) }
        bubble = null
        super.onDestroy()
    }

    companion object {
        const val ACTION_STOP = "com.muzammil.jarvis.overlay.STOP_ASSISTANT"
        const val ACTION_BUBBLE_TAP = "com.muzammil.jarvis.overlay.BUBBLE_TAP"
        private const val NOTIFICATION_ID = 4302

        fun start(context: Context) {
            val i = Intent(context, AssistantOverlayService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) context.startForegroundService(i)
            else context.startService(i)
        }

        fun stop(context: Context) {
            context.startService(Intent(context, AssistantOverlayService::class.java).setAction(ACTION_STOP))
        }
    }
}
