package com.roa.server

import android.content.Context
import java.security.MessageDigest
import java.net.NetworkInterface

object Prefs {
    const val PORT = 8800
    private fun sp(c: Context) = c.getSharedPreferences("roa_server", Context.MODE_PRIVATE)
    fun setPassword(c: Context, pass: String) =
        sp(c).edit().putString("pass_hash", hash(pass)).apply()
    fun hasPassword(c: Context) = sp(c).getString("pass_hash", null) != null
    fun checkPassword(c: Context, pass: String): Boolean {
        val h = sp(c).getString("pass_hash", null) ?: return false
        return MessageDigest.isEqual(h.toByteArray(), hash(pass).toByteArray())
    }
    fun setTheme(c: Context, v: Int) = sp(c).edit().putInt("theme", v).apply()
    fun theme(c: Context) = sp(c).getInt("theme", 0)
    fun setLang(c: Context, v: String) = sp(c).edit().putString("lang", v).apply()
    fun lang(c: Context) = sp(c).getString("lang", "es") ?: "es"
    fun setRunning(c: Context, v: Boolean) = sp(c).edit().putBoolean("running", v).apply()
    fun isRunning(c: Context) = sp(c).getBoolean("running", false)
    private fun hash(s: String): String =
        MessageDigest.getInstance("SHA-256").digest(s.toByteArray())
            .joinToString("") { "%02x".format(it) }
    fun localIp(): String {
        try {
            val ifs = NetworkInterface.getNetworkInterfaces()
            while (ifs.hasMoreElements()) {
                val addrs = ifs.nextElement().inetAddresses
                while (addrs.hasMoreElements()) {
                    val a = addrs.nextElement()
                    if (!a.isLoopbackAddress && a.hostAddress?.contains('.') == true)
                        return a.hostAddress ?: "127.0.0.1"
                }
            }
        } catch (_: Exception) {}
        return "127.0.0.1"
    }
}
