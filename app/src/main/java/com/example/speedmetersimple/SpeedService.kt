package com.example.speedmetersimple

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.os.Build
import android.os.IBinder
import android.net.TrafficStats
import java.util.Locale

class SpeedService : Service() {
    private val channelId = "speed_meter_channel"
    private var lastRx = 0L
    private var lastTx = 0L
    private var worker: Thread? = null
    @Volatile private var active = false

    override fun onCreate() {
        super.onCreate()
        createChannel()
        lastRx = TrafficStats.getTotalRxBytes()
        lastTx = TrafficStats.getTotalTxBytes()
        startForeground(1, makeNotification("Memantau kecepatan jaringan"))
        active = true
        worker = Thread {
            while (active) {
                try {
                    Thread.sleep(1000)
                    val rx = TrafficStats.getTotalRxBytes()
                    val tx = TrafficStats.getTotalTxBytes()
                    val down = if (rx >= 0 && lastRx >= 0) (rx - lastRx).coerceAtLeast(0) else 0
                    val up = if (tx >= 0 && lastTx >= 0) (tx - lastTx).coerceAtLeast(0) else 0
                    lastRx = rx; lastTx = tx
                    val text = "↓ ${formatRate(down)}   ↑ ${formatRate(up)}"
                    getSystemService(NotificationManager::class.java).notify(1, makeNotification(text))
                } catch (_: InterruptedException) { break }
            }
        }.also { it.start() }
    }

    private fun formatRate(bytes: Long): String {
        if (bytes < 1024) return "$bytes B/s"
        val kb = bytes / 1024.0
        return if (kb < 1024) String.format(Locale.US, "%.1f KB/s", kb)
        else String.format(Locale.US, "%.1f MB/s", kb / 1024)
    }

    private fun makeNotification(message: String): Notification {
        val builder = if (Build.VERSION.SDK_INT >= 26)
            Notification.Builder(this, channelId) else Notification.Builder(this)
        return builder.setContentTitle("Speed Meter")
            .setContentText(message)
            .setSmallIcon(android.R.drawable.stat_sys_download_done)
            .setOngoing(true)
            .build()
    }

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= 26) {
            val channel = NotificationChannel(channelId, "Pemantauan Internet", NotificationManager.IMPORTANCE_LOW)
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int = START_STICKY
    override fun onDestroy() {
        active = false
        worker?.interrupt()
        super.onDestroy()
    }
    override fun onBind(intent: Intent?): IBinder? = null
}
