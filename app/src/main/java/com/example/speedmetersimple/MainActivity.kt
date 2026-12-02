package com.example.speedmetersimple

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.TrafficStats
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import java.util.Locale

class MainActivity : Activity() {
    private lateinit var downText: TextView
    private lateinit var upText: TextView
    private lateinit var totalText: TextView
    private lateinit var statusText: TextView
    private lateinit var connectionText: TextView
    private lateinit var connectionDetail: TextView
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
            totalText.text = "Total trafik perangkat: ${formatBytes((rx.coerceAtLeast(0) + tx.coerceAtLeast(0)))}"
            lastRx = rx
            lastTx = tx
            refreshConnection()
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
        connectionText = findViewById(R.id.connectionValue)
        connectionDetail = findViewById(R.id.connectionDetail)

        findViewById<Button>(R.id.startButton).setOnClickListener { startMeter() }
        findViewById<Button>(R.id.stopButton).setOnClickListener { stopMeter() }
        findViewById<Button>(R.id.mobileSettingsButton).setOnClickListener { openMobileNetworkSettings() }
        findViewById<Button>(R.id.wifiSettingsButton).setOnClickListener { openSettings(Settings.ACTION_WIFI_SETTINGS) }
        findViewById<Button>(R.id.networkSettingsButton).setOnClickListener { openSettings(Settings.ACTION_WIRELESS_SETTINGS) }
        findViewById<Button>(R.id.restoreButton).setOnClickListener {
            Toast.makeText(this, "Pilih mode Otomatis / 5G-4G-3G otomatis di pengaturan SIM.", Toast.LENGTH_LONG).show()
            openMobileNetworkSettings()
        }

        refreshConnection()
        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 100)
        }
    }

    private fun refreshConnection() {
        val cm = getSystemService(CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = cm.activeNetwork
        val caps = network?.let { cm.getNetworkCapabilities(it) }
        when {
            caps == null -> {
                connectionText.text = "Tidak terhubung"
                connectionDetail.text = "Periksa data seluler atau Wi-Fi perangkat."
            }
            caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> {
                connectionText.text = "Wi-Fi terhubung"
                connectionDetail.text = "Perangkat sedang menggunakan jaringan Wi-Fi."
            }
            caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> {
                connectionText.text = "Data seluler terhubung"
                connectionDetail.text = "Jenis jaringan 2G/3G/4G/5G ditentukan oleh SIM, operator, dan perangkat."
            }
            caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> {
                connectionText.text = "Ethernet terhubung"
                connectionDetail.text = "Perangkat menggunakan koneksi kabel."
            }
            else -> {
                connectionText.text = "Jaringan aktif"
                connectionDetail.text = "Android melaporkan koneksi jaringan aktif."
            }
        }
    }

    private fun openMobileNetworkSettings() {
        try {
            startActivity(Intent(Settings.ACTION_NETWORK_OPERATOR_SETTINGS))
        } catch (_: Exception) {
            openSettings(Settings.ACTION_WIRELESS_SETTINGS)
        }
    }

    private fun openSettings(action: String) {
        try {
            startActivity(Intent(action))
        } catch (_: Exception) {
            Toast.makeText(this, "Menu pengaturan tidak tersedia pada perangkat ini.", Toast.LENGTH_LONG).show()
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

    override fun onResume() {
        super.onResume()
        refreshConnection()
    }

    override fun onDestroy() {
        running = false
        handler.removeCallbacks(updater)
        super.onDestroy()
    }
}
