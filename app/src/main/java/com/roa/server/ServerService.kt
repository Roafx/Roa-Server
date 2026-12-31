package com.roa.server

import android.app.*
import android.content.Context
import android.content.Intent
import android.os.*
import java.io.File
import android.graphics.BitmapFactory
import android.util.Base64

class ServerService : Service() {
    companion object {
        const val ACTION_STOP = "com.roa.server.STOP"
        // Estado real en este proceso: si Android mato la app, esto vuelve
        // a false aunque el ajuste guardado diga otra cosa.
        @Volatile var active = false
    }
    private var server: HttpServer? = null
    private var wake: PowerManager.WakeLock? = null

    override fun onBind(i: Intent?) = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopServer(); stopForeground(true); stopSelf(); return START_NOT_STICKY
        }
        ensureWww()
        // Foreground primero: si el bind falla, Android no mata el proceso
        // por tardar en pasar a primer plano.
        startForeground(1, notification())
        try {
            if (server?.isRunning() != true) {
                try { server?.stop() } catch (_: Exception) {}
                server = HttpServer(this, Prefs.PORT).also { it.start() }
                if (wake?.isHeld != true) {
                    val pm = getSystemService(Context.POWER_SERVICE) as PowerManager
                    wake = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "roa:server")
                        .apply { setReferenceCounted(false); acquire() }
                }
            }
        } catch (_: Exception) {
            stopServer(); stopForeground(true); stopSelf()
            return START_NOT_STICKY
        }
        active = true
        Prefs.setRunning(this, true)
        return START_STICKY
    }

    override fun onDestroy() { stopServer(); super.onDestroy() }

    private fun stopServer() {
        active = false
        server?.stop(); server = null
        try { wake?.release() } catch (_: Exception) {}
        wake = null
        Prefs.setRunning(this, false)
    }

    private fun ensureWww() {
        val www = File(filesDir, "www"); www.mkdirs()
        listOf("Imagenes","Videos","Audios","Documentos","Otros").forEach {
            File(File(filesDir, "archivos"), it).mkdirs() }
        val index = File(www, "index.html")
        if (!index.exists()) index.writeText(
            "<!DOCTYPE html><html lang=\"es\"><head><meta charset=\"utf-8\">" +
            "<meta name=\"viewport\" content=\"width=device-width,initial-scale=1\">" +
            "<title>POKEHOME</title><style>body{background:#0e0e10;color:#fff;" +
            "font-family:sans-serif;text-align:center;padding:60px 20px}" +
            "h1{color:#d4af37}img{width:min(320px,80vw);border-radius:50%}</style></head><body>" +
            "<img src=\"/logo.jpg\" alt=\"POKEHOME\"><h1>POKEHOME</h1>" +
            "<p>Tu pagina esta corriendo desde tu Android. Edita este archivo " +
            "en la carpeta www desde el panel, modulo Archivos.</p></body></html>")
    }

    private fun notification(): Notification {
        val ch = "roa_server"
        if (Build.VERSION.SDK_INT >= 26) {
            val nm = getSystemService(NotificationManager::class.java)
            nm.createNotificationChannel(
                NotificationChannel(ch, "POKEHOME", NotificationManager.IMPORTANCE_LOW))
        }
        val open = PendingIntent.getActivity(this, 0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        val stop = PendingIntent.getService(this, 1,
            Intent(this, ServerService::class.java).setAction(ACTION_STOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        val b = if (Build.VERSION.SDK_INT >= 26) Notification.Builder(this, ch)
                else Notification.Builder(this)
        try {
            val b64 = assets.open("pokehome-logo.b64").bufferedReader().readText()
            val bytes = Base64.decode(b64, Base64.DEFAULT)
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.let { b.setLargeIcon(it) }
        } catch (_: Exception) {}
        return b.setContentTitle("POKEHOME corriendo")
            .setContentText("http://${Prefs.localIp()}:${Prefs.PORT}")
            .setSmallIcon(android.R.drawable.stat_sys_upload_done)
            .setContentIntent(open)
            .addAction(android.R.drawable.ic_menu_close_clear_cancel, "Apagar", stop)
            .setOngoing(true).build()
    }
}
