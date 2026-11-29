package com.example.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.termux.TermuxController
import com.example.termux.TermuxLogger
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow

object TermuxServiceState {
    private val _isRunning = MutableStateFlow(false)
    val isRunning: StateFlow<Boolean> = _isRunning.asStateFlow()

    private val _stopEvents = MutableSharedFlow<Unit>(extraBufferCapacity = 4)
    val stopEvents: SharedFlow<Unit> = _stopEvents.asSharedFlow()

    fun markStarted() {
        _isRunning.value = true
    }

    fun markStopped() {
        _isRunning.value = false
        _stopEvents.tryEmit(Unit)
    }
}

class TermuxAiService : Service() {

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        ensureNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP_AI) {
            TermuxLogger.info("Service", "Tombol Matikan ditekan; mengirim perintah berhenti (3).")
            stopTermuxAndService()
            return START_NOT_STICKY
        }

        try {
            ServiceCompat.startForeground(
                this,
                NOTIFICATION_ID,
                buildNotification(),
                foregroundServiceTypeCompat(),
            )
            TermuxServiceState.markStarted()
            TermuxLogger.success("Service", "Foreground service aktif (notifikasi 'AI Saya aktif').")
        } catch (t: Throwable) {
            TermuxLogger.error("Service", "Gagal memulai foreground service: ${t.localizedMessage ?: "Error"}")
        }
        return START_NOT_STICKY
    }

    override fun onTaskRemoved(rootIntent: Intent?) {
        TermuxLogger.info("Service", "Aplikasi digeser dari recent (onTaskRemoved); mengirim perintah berhenti (3).")
        stopTermuxAndService()
        super.onTaskRemoved(rootIntent)
    }

    override fun onDestroy() {
        TermuxServiceState.markStopped()
        TermuxLogger.info("Service", "TermuxAiService dihentikan.")
        super.onDestroy()
    }

    private fun stopTermuxAndService() {
        TermuxController.sendStopCommand(applicationContext)
        TermuxServiceState.markStopped()
        try {
            ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
        } catch (_: Throwable) {
            // Ignore
        }
        stopSelf()
    }

    private fun foregroundServiceTypeCompat(): Int {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
        } else {
            0
        }
    }

    private fun ensureNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = getSystemService(NotificationManager::class.java) ?: return
            val existing = manager.getNotificationChannel(CHANNEL_ID)
            if (existing == null) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    getString(R.string.notification_channel_name),
                    NotificationManager.IMPORTANCE_LOW,
                ).apply {
                    description = getString(R.string.notification_channel_desc)
                    setShowBadge(false)
                }
                manager.createNotificationChannel(channel)
            }
        }
    }

    private fun buildNotification(): Notification {
        val openIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val openPendingIntent = PendingIntent.getActivity(
            this,
            0,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val stopIntent = Intent(this, TermuxAiService::class.java).apply {
            action = ACTION_STOP_AI
        }
        val stopPendingIntent = PendingIntent.getService(
            this,
            1,
            stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(getString(R.string.notification_title_active))
            .setContentText(getString(R.string.notification_text_active))
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setContentIntent(openPendingIntent)
            .addAction(
                0,
                getString(R.string.notification_action_stop),
                stopPendingIntent,
            )
            .build()
    }

    companion object {
        const val CHANNEL_ID = "ai_saya_termux_channel"
        const val NOTIFICATION_ID = 20128
        const val ACTION_START_AI = "com.example.action.START_AI"
        const val ACTION_STOP_AI = "com.example.action.STOP_AI"

        fun start(context: Context) {
            val intent = Intent(context, TermuxAiService::class.java).apply {
                action = ACTION_START_AI
            }
            try {
                ContextCompat.startForegroundService(context, intent)
            } catch (_: Throwable) {
                // Ignore safely if blocked by system background restrictions
            }
        }
    }
}
