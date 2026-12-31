package com.roa.server

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.StatFs
import android.os.SystemClock
import android.util.Base64
import org.json.JSONArray
import org.json.JSONObject
import java.io.*
import java.net.ServerSocket
import java.net.Socket
import java.net.URLDecoder
import java.security.SecureRandom
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors

/** Servidor HTTP propio en sockets crudos. Sin dependencias externas. */
class HttpServer(private val ctx: Context, private val port: Int) {
    @Volatile private var alive = false
    private var socket: ServerSocket? = null
    private val pool = Executors.newCachedThreadPool()
    private val sessions = ConcurrentHashMap.newKeySet<String>()
    private val startedAt = SystemClock.elapsedRealtime()

    fun start() {
        alive = true
        pool.execute {
            try {
                socket = ServerSocket(port)
                while (alive) {
                    val client = try { socket?.accept() } catch (_: Exception) { break }
                    if (client != null) pool.execute { handle(client) }
                }
            } catch (_: Exception) {}
        }
    }

    fun stop() {
        alive = false
        try { socket?.close() } catch (_: Exception) {}
        pool.shutdownNow()
    }

    private fun handle(client: Socket) {
        try {
            client.soTimeout = 15000
            val input = BufferedInputStream(client.getInputStream())
            val head = readHead(input) ?: return
            val lines = head.split("\r\n")
            val parts = lines[0].split(" ")
            if (parts.size < 2) return
            val method = parts[0]
            val rawPath = parts[1].substringBefore('?')
            val path = URLDecoder.decode(rawPath, "UTF-8")
            val headers = HashMap<String, String>()
            for (l in lines.drop(1)) {
                val i = l.indexOf(':')
                if (i > 0) headers[l.substring(0, i).trim().lowercase()] =
                    l.substring(i + 1).trim()
            }
            val len = headers["content-length"]?.toIntOrNull() ?: 0
            val body = if (len > 0) readN(input, minOf(len, 60_000_000)) else ByteArray(0)
            val out = BufferedOutputStream(client.getOutputStream())
            route(method, path, headers, body, out)
            out.flush()
        } catch (_: Exception) {
        } finally { try { client.close() } catch (_: Exception) {} }
    }

    private fun readHead(input: InputStream): String? {
        val buf = ByteArrayOutputStream()
        var matched = 0
        while (buf.size() < 65536) {
            val b = input.read(); if (b == -1) return null
            buf.write(b)
            matched = when {
                b == '\r'.code && (matched == 0 || matched == 2) -> matched + 1
                b == '\n'.code && (matched == 1 || matched == 3) -> matched + 1
                else -> 0
            }
            if (matched == 4) return buf.toString("UTF-8")
        }
        return null
    }

    private fun readN(input: InputStream, n: Int): ByteArray {
        val buf = ByteArray(n); var got = 0
        while (got < n) {
            val r = input.read(buf, got, n - got)
            if (r == -1) break; got += r
        }
        return if (got == n) buf else buf.copyOf(got)
    }

    private fun authed(headers: Map<String, String>): Boolean {
        val cookie = headers["cookie"] ?: return false
        val token = cookie.split(';').map { it.trim() }
            .firstOrNull { it.startsWith("roa=") }?.substring(4) ?: return false
        return sessions.contains(token)
    }

    private fun route(method: String, path: String, headers: Map<String, String>,
                      body: ByteArray, out: OutputStream) {
        when {
            path == "/login" && method == "POST" -> {
                val form = String(body, Charsets.UTF_8)
                val pass = form.split('&').firstOrNull { it.startsWith("password=") }
                    ?.substring(9)?.let { URLDecoder.decode(it.replace('+', ' '), "UTF-8") } ?: ""
                if (Prefs.checkPassword(ctx, pass)) {
                    val token = ByteArray(24).also { SecureRandom().nextBytes(it) }
                        .joinToString("") { "%02x".format(it) }
                    sessions.add(token)
                    redirect(out, "/", "Set-Cookie: roa=$token; Path=/; HttpOnly; SameSite=Strict")
                } else sendHtml(out, 401, Dashboard.login("Clave incorrecta"))
            }
            path == "/logout" -> {
                headers["cookie"]?.split(';')?.map { it.trim() }
                    ?.firstOrNull { it.startsWith("roa=") }
                    ?.substring(4)?.let { sessions.remove(it) }
                redirect(out, "/", "Set-Cookie: roa=; Path=/; Max-Age=0")
            }
            path.startsWith("/site") -> serveSite(path, out)
            !authed(headers) -> sendHtml(out, 200, Dashboard.login(null))
            path == "/" -> sendHtml(out, 200, Dashboard.panel())
            path == "/api/status" -> sendJson(out, statusJson())
            path == "/api/files" -> sendJson(out, filesJson())
            path == "/api/upload" && method == "POST" -> upload(body, out)
            path == "/api/delete" && method == "POST" -> delete(body, out)
            path == "/api/download" -> download(headers, out)
            else -> sendText(out, 404, "No encontrado")
        }
    }

    private fun statusJson(): String {
        val batt = ctx.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = batt?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = batt?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val status = batt?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val stat = StatFs(ctx.filesDir.path)
        val am = ctx.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val mem = ActivityManager.MemoryInfo().also { am.getMemoryInfo(it) }
        return JSONObject()
            .put("bateria", if (level >= 0) level * 100 / scale else -1)
            .put("cargando", status == BatteryManager.BATTERY_STATUS_CHARGING ||
                    status == BatteryManager.BATTERY_STATUS_FULL)
            .put("almacenLibre", stat.availableBytes)
            .put("almacenTotal", stat.totalBytes)
            .put("ramLibre", mem.availMem).put("ramTotal", mem.totalMem)
            .put("uptimeSeg", (SystemClock.elapsedRealtime() - startedAt) / 1000)
            .put("ip", Prefs.localIp()).put("puerto", port)
            .toString()
    }

    private fun filesDir() = File(ctx.filesDir, "archivos").apply { mkdirs() }
    private fun safeName(name: String) = File(name).name.replace(Regex("[^A-Za-z0-9._-]"), "_")

    private fun filesJson(): String {
        val arr = JSONArray()
        filesDir().listFiles()?.sortedByDescending { it.lastModified() }?.forEach {
            if (it.isFile) arr.put(JSONObject().put("nombre", it.name)
                .put("tamano", it.length()).put("fecha", it.lastModified()))
        }
        return JSONObject().put("archivos", arr).toString()
    }

    private fun upload(body: ByteArray, out: OutputStream) {
        try {
            val j = JSONObject(String(body, Charsets.UTF_8))
            val name = safeName(j.getString("nombre"))
            val data = Base64.decode(j.getString("datos"), Base64.DEFAULT)
            File(filesDir(), name).writeBytes(data)
            sendJson(out, JSONObject().put("ok", true).toString())
        } catch (e: Exception) {
            sendJson(out, JSONObject().put("ok", false).put("error", e.message ?: "").toString())
        }
    }

    private fun delete(body: ByteArray, out: OutputStream) {
        try {
            val name = safeName(JSONObject(String(body, Charsets.UTF_8)).getString("nombre"))
            val ok = File(filesDir(), name).delete()
            sendJson(out, JSONObject().put("ok", ok).toString())
        } catch (e: Exception) {
            sendJson(out, JSONObject().put("ok", false).toString())
        }
    }

    private fun download(headers: Map<String, String>, out: OutputStream) {
        // El nombre viene en el header X-Roa-File para no pelear con la query.
        val name = safeName(headers["x-roa-file"] ?: "")
        val f = File(filesDir(), name)
        if (!f.isFile) { sendText(out, 404, "No encontrado"); return }
        sendBytes(out, 200, mime(name), f.readBytes(),
            "Content-Disposition: attachment; filename=\"$name\"")
    }

    private fun serveSite(path: String, out: OutputStream) {
        val www = File(ctx.filesDir, "www").apply { mkdirs() }
        var rel = path.removePrefix("/site").trimStart('/')
        if (rel.isEmpty()) rel = "index.html"
        val f = File(www, rel)
        // Anti traversal: el archivo tiene que quedar dentro de www.
        if (!f.canonicalPath.startsWith(www.canonicalPath) || !f.isFile) {
            sendText(out, 404, "No encontrado"); return
        }
        sendBytes(out, 200, mime(f.name), f.readBytes(), null)
    }

    private fun mime(name: String) = when (name.substringAfterLast('.', "").lowercase()) {
        "html" -> "text/html; charset=utf-8"; "css" -> "text/css"
        "js" -> "application/javascript"; "json" -> "application/json"
        "png" -> "image/png"; "jpg", "jpeg" -> "image/jpeg"
        "gif" -> "image/gif"; "svg" -> "image/svg+xml"; "webp" -> "image/webp"
        "mp4" -> "video/mp4"; "mp3" -> "audio/mpeg"; "pdf" -> "application/pdf"
        "txt" -> "text/plain; charset=utf-8"; else -> "application/octet-stream"
    }

    private fun sendHtml(out: OutputStream, code: Int, html: String) =
        sendBytes(out, code, "text/html; charset=utf-8", html.toByteArray(Charsets.UTF_8), null)
    private fun sendJson(out: OutputStream, json: String) =
        sendBytes(out, 200, "application/json", json.toByteArray(Charsets.UTF_8), null)
    private fun sendText(out: OutputStream, code: Int, t: String) =
        sendBytes(out, code, "text/plain; charset=utf-8", t.toByteArray(Charsets.UTF_8), null)

    private fun redirect(out: OutputStream, to: String, extra: String) {
        out.write(("HTTP/1.1 302 Found\r\nLocation: $to\r\n$extra\r\n" +
            "Content-Length: 0\r\nConnection: close\r\n\r\n").toByteArray())
    }

    private fun sendBytes(out: OutputStream, code: Int, type: String,
                          data: ByteArray, extra: String?) {
        val reason = when (code) { 200 -> "OK"; 401 -> "Unauthorized"; else -> "Not Found" }
        val head = StringBuilder("HTTP/1.1 $code $reason\r\n")
            .append("Content-Type: $type\r\nContent-Length: ${data.size}\r\n")
            .append("Cache-Control: no-store\r\nConnection: close\r\n")
        if (extra != null) head.append(extra).append("\r\n")
        head.append("\r\n")
        out.write(head.toString().toByteArray())
        out.write(data)
    }
}
