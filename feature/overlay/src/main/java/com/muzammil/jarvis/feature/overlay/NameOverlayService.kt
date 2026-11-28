
package com.muzammil.jarvis.feature.overlay

import android.app.Notification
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
class NameOverlayService : Service() {

    @Inject lateinit var preferencesRepository: PreferencesRepository

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var collectJob: Job? = null
    private var windowManager: WindowManager? = null
    private var overlayView: TextView? = null
    private var layoutParams: WindowManager.LayoutParams? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopSelf()
            return START_NOT_STICKY
        }
        startAsForeground()
        showOverlay()
        return START_STICKY
    }

    private fun startAsForeground() {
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
            1,
            Intent(this, NameOverlayService::class.java).setAction(ACTION_STOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val notification: Notification = NotificationCompat.Builder(this, Constants.NOTIFICATION_CHANNEL_ASSISTANT)
            .setContentTitle("MUZAMMIL overlay")
            .setContentText("Floating name active")
            .setSmallIcon(android.R.drawable.ic_menu_info_details)
            .setOngoing(true)
            .addAction(0, "Stop", stop)
            .build()
        startForeground(NOTIFICATION_ID, notification)
    }

    private fun showOverlay() {
        if (overlayView != null) return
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
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT,
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 48
            y = 200
        }
        layoutParams = params
        val view = TextView(this).apply {
            text = Constants.DEFAULT_OWNER_NAME
            textSize = 18f
            setTextColor(0xFF00E5FF.toInt())
            setPadding(28, 16, 28, 16)
            setBackgroundColor(0xCC0A1628.toInt())
            contentDescription = "Floating MUZAMMIL brand"
        }
        view.setOnTouchListener(OverlayDragTouchListener(params, windowManager!!))
        overlayView = view
        windowManager?.addView(view, params)

        collectJob = scope.launch {
            preferencesRepository.preferences.collect { prefs ->
                view.alpha = prefs.overlayOpacity.coerceIn(0.3f, 1f)
                view.textSize = 16f * prefs.overlaySize.coerceIn(0.6f, 2f)
                view.text = prefs.ownerName.ifBlank { Constants.DEFAULT_OWNER_NAME }
                if (prefs.batterySaving) {
                    view.alpha = (prefs.overlayOpacity * 0.6f).coerceIn(0.2f, 1f)
                }
            }
        }
    }

    override fun onDestroy() {
        collectJob?.cancel()
        overlayView?.let { windowManager?.removeView(it) }
        overlayView = null
        super.onDestroy()
    }

    companion object {
        const val ACTION_STOP = "com.muzammil.jarvis.overlay.STOP_NAME"
        private const val NOTIFICATION_ID = 4301

        fun start(context: Context) {
            val i = Intent(context, NameOverlayService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) context.startForegroundService(i)
            else context.startService(i)
        }

        fun stop(context: Context) {
            context.startService(Intent(context, NameOverlayService::class.java).setAction(ACTION_STOP))
        }
    }
}
