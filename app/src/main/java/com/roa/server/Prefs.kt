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
    private fun ipv4s(): List<String> {
        val out = mutableListOf<String>()
        try {
            val ifs = NetworkInterface.getNetworkInterfaces()
            while (ifs.hasMoreElements()) {
                val ni = ifs.nextElement()
                if (!ni.isUp) continue
                val addrs = ni.inetAddresses
                while (addrs.hasMoreElements()) {
                    val a = addrs.nextElement()
                    val h = a.hostAddress ?: continue
                    if (!a.isLoopbackAddress && h.contains('.') && !h.contains(':'))
                        out.add(h)
                }
            }
        } catch (_: Exception) {}
        return out
    }
    // Tailscale asigna IPs del rango 100.64.0.0/10 (100.64.x - 100.127.x).
    private fun isTailscale(ip: String): Boolean {
        val p = ip.split(".")
        if (p.size != 4) return false
        val a = p[0].toIntOrNull() ?: return false
        val b = p[1].toIntOrNull() ?: return false
        return a == 100 && b in 64..127
    }
    fun tailscaleIp(): String? = ipv4s().firstOrNull { isTailscale(it) }
    fun localIp(): String {
        val ips = ipv4s()
        // La direccion local es la del Wi-Fi, no la de Tailscale.
        return ips.firstOrNull { !isTailscale(it) } ?: ips.firstOrNull() ?: "127.0.0.1"
    }
}
