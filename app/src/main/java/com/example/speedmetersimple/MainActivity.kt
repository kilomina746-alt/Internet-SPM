package com.example.speedmetersimple

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.net.TrafficStats
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import android.os.Handler
import android.os.Looper
import java.util.Locale

class MainActivity : Activity() {
    private lateinit var downText: TextView
    private lateinit var upText: TextView
    private lateinit var totalText: TextView
    private lateinit var statusText: TextView
    private val handler = Handler(Looper.getMainLooper())
    private var lastRx = TrafficStats.getTotalRxBytes()
    private var lastTx = TrafficStats.getTotalTxBytes()
    private var running = false

    private val updater = object : Runnable {
        override fun run() {
            val rx = TrafficStats.getTotalRxBytes()
            val tx = TrafficStats.getTotalTxBytes()
            val down = if (rx >= 0 && lastRx >= 0) (rx - lastRx).coerceAtLeast(0) else 0
            val up = if (tx >= 0 && lastTx >= 0) (tx - lastTx).coerceAtLeast(0) else 0
            downText.text = formatRate(down)
            upText.text = formatRate(up)
            totalText.text = "Total perangkat: ${formatBytes((rx.coerceAtLeast(0) + tx.coerceAtLeast(0)))}"
            lastRx = rx
            lastTx = tx
            if (running) handler.postDelayed(this, 1000)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        downText = findViewById(R.id.downloadValue)
        upText = findViewById(R.id.uploadValue)
        totalText = findViewById(R.id.totalValue)
        statusText = findViewById(R.id.statusValue)
        findViewById<Button>(R.id.startButton).setOnClickListener { startMeter() }
        findViewById<Button>(R.id.stopButton).setOnClickListener { stopMeter() }
        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 100)
        }
    }

    private fun startMeter() {
        if (running) return
        running = true
        lastRx = TrafficStats.getTotalRxBytes()
        lastTx = TrafficStats.getTotalTxBytes()
        statusText.text = "Pemantauan aktif"
        val intent = Intent(this, SpeedService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) startForegroundService(intent) else startService(intent)
        handler.post(updater)
    }

    private fun stopMeter() {
        running = false
        handler.removeCallbacks(updater)
        stopService(Intent(this, SpeedService::class.java))
        statusText.text = "Pemantauan berhenti"
        downText.text = "0 B/s"
        upText.text = "0 B/s"
    }

    private fun formatRate(bytes: Long): String = "${formatBytes(bytes)}/s"
    private fun formatBytes(bytes: Long): String {
        if (bytes < 1024) return "$bytes B"
        val units = arrayOf("KB", "MB", "GB", "TB")
        var value = bytes.toDouble()
        var index = -1
        do { value /= 1024.0; index++ } while (value >= 1024 && index < units.lastIndex)
        return String.format(Locale.getDefault(), "%.1f %s", value, units[index])
    }

    override fun onDestroy() {
        running = false
        handler.removeCallbacks(updater)
        super.onDestroy()
    }
}
