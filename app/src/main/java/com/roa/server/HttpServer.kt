package com.roa.server

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.StatFs
import android.os.SystemClock
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.Base64
import org.json.JSONArray
import org.json.JSONObject
import java.io.*
import java.net.InetSocketAddress
import java.net.ServerSocket
import java.net.Socket
import java.net.URLDecoder
import java.security.SecureRandom
import java.util.concurrent.ArrayBlockingQueue
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.RejectedExecutionException
import java.util.concurrent.ThreadPoolExecutor
import java.util.concurrent.TimeUnit

/** Servidor HTTP propio en sockets crudos. Sin dependencias externas. */
class HttpServer(private val ctx: Context, private val port: Int) {
    @Volatile private var alive = false
    @Volatile private var socket: ServerSocket? = null
    private var acceptThread: Thread? = null
    // Pool acotado: Safari abre conexiones especulativas vacias; con un pool
    // sin limite esas conexiones colgadas acumulaban hilos y el panel se
    // quedaba cargando. Aqui cada conexion tiene timeout corto y el exceso
    // se rechaza sin tumbar el servidor.
    private val pool = ThreadPoolExecutor(
        4, 16, 30, TimeUnit.SECONDS, ArrayBlockingQueue(64))
    private val sessions = ConcurrentHashMap.newKeySet<String>()
    private val startedAt = SystemClock.elapsedRealtime()

    fun isRunning(): Boolean = alive && socket?.isClosed == false

    fun start() {
        if (isRunning()) return
        // Bind sincrono con reuseAddress: si el puerto esta ocupado el error
        // se sabe aqui y no queda un servidor "corriendo" fantasma.
        val ss = ServerSocket()
        ss.reuseAddress = true
        ss.bind(InetSocketAddress(port), 128)
        socket = ss
        alive = true
        acceptThread = Thread {
            while (alive) {
                val client = try { ss.accept() } catch (_: Exception) { break }
                try {
                    pool.execute { handle(client) }
                } catch (_: RejectedExecutionException) {
                    try { client.close() } catch (_: Exception) {}
                }
            }
        }.apply { isDaemon = true; name = "roa-server-accept"; start() }
    }

    fun stop() {
        alive = false
        try { socket?.close() } catch (_: Exception) {}
        socket = null
        pool.shutdownNow()
    }

    private fun handle(client: Socket) {
        try {
            client.tcpNoDelay = true
            client.keepAlive = false
            // Timeout corto pa' la cabecera: una conexion vacia/especulativa
            // de Safari no puede quedarse con un hilo 15 segundos.
            client.soTimeout = 8000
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
            val out = BufferedOutputStream(client.getOutputStream())
            // 60 MB de archivo en base64 son ~80 MB de cuerpo JSON.
            if (len > 85_000_000) {
                sendText(out, 413, "Archivo demasiado grande (maximo 60 MB)")
                out.flush(); return
            }
            if (headers["expect"]?.contains("100-continue", true) == true) {
                out.write("HTTP/1.1 100 Continue\r\n\r\n".toByteArray())
                out.flush()
            }
            // Subir un archivo grande si puede tardar: timeout largo solo
            // pa' el cuerpo, no pa' conexiones vacias.
            if (len > 0) client.soTimeout = 120000
            val body = if (len > 0) readN(input, len) else ByteArray(0)
            if (len > 0 && body.size < len) return
            try {
                route(method, path, headers, body, out)
            } catch (_: Exception) {
                try { sendText(out, 500, "Error del servidor") } catch (_: Exception) {}
            }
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
            path == "/health" -> sendText(out, 200, "ok")
            path == "/manifest.json" -> sendBytes(out, 200,
                "application/manifest+json", Dashboard.manifest().toByteArray(Charsets.UTF_8), null)
            path == "/icon.svg" -> sendBytes(out, 200, "image/svg+xml",
                Dashboard.iconSvg().toByteArray(Charsets.UTF_8), null)
            path == "/apple-touch-icon.png" || path == "/icon-192.png" ||
                path == "/icon-512.png" ->
                sendBytes(out, 200, "image/png", iconPng(), null)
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
    private val categorias = listOf("Imagenes", "Videos", "Audios", "Documentos", "Otros")
    private fun categoria(name: String): String =
        when (name.substringAfterLast('.', "").lowercase()) {
            "jpg", "jpeg", "png", "gif", "webp", "svg", "bmp", "heic", "heif", "avif" -> "Imagenes"
            "mp4", "mov", "mkv", "avi", "webm", "m4v", "3gp" -> "Videos"
            "mp3", "wav", "m4a", "aac", "ogg", "flac", "opus" -> "Audios"
            "pdf", "doc", "docx", "xls", "xlsx", "ppt", "pptx", "txt", "md", "csv",
            "rtf", "odt", "ods", "odp", "epub" -> "Documentos"
            else -> "Otros"
        }
    private fun asegurarCarpetas() { categorias.forEach { File(filesDir(), it).mkdirs() } }
    // Ruta relativa segura: solo "nombre" (raiz vieja) o "Categoria/nombre".
    private fun archivoSeguro(rel: String): File? {
        val partes = rel.replace('\\', '/').split('/').filter { it.isNotEmpty() }
        val base = filesDir()
        val f = when {
            partes.size == 1 -> File(base, safeName(partes[0]))
            partes.size == 2 && partes[0] in categorias ->
                File(File(base, partes[0]), safeName(partes[1]))
            else -> return null
        }
        return if (f.canonicalPath.startsWith(base.canonicalPath)) f else null
    }

    private fun filesJson(): String {
        asegurarCarpetas()
        val base = filesDir()
        val todos = mutableListOf<Pair<File, String>>()
        base.listFiles()?.forEach { if (it.isFile) todos.add(it to "Otros") }
        categorias.forEach { cat ->
            File(base, cat).listFiles()?.forEach { if (it.isFile) todos.add(it to cat) }
        }
        val arr = JSONArray()
        todos.sortedByDescending { it.first.lastModified() }.forEach { (f, cat) ->
            val rel = if (f.parentFile == base) f.name else "$cat/${f.name}"
            arr.put(JSONObject().put("nombre", f.name).put("categoria", cat)
                .put("ruta", rel).put("tamano", f.length()).put("fecha", f.lastModified()))
        }
        return JSONObject().put("archivos", arr).toString()
    }

    private fun upload(body: ByteArray, out: OutputStream) {
        try {
            val j = JSONObject(String(body, Charsets.UTF_8))
            val name = safeName(j.getString("nombre"))
            val data = Base64.decode(j.getString("datos"), Base64.DEFAULT)
            asegurarCarpetas()
            val cat = categoria(name)
            File(File(filesDir(), cat), name).writeBytes(data)
            sendJson(out, JSONObject().put("ok", true).put("categoria", cat)
                .put("ruta", "$cat/$name").toString())
        } catch (e: Exception) {
            sendJson(out, JSONObject().put("ok", false).put("error", e.message ?: "").toString())
        }
    }

    private fun delete(body: ByteArray, out: OutputStream) {
        try {
            val j = JSONObject(String(body, Charsets.UTF_8))
            val rel = j.optString("ruta", j.optString("nombre", ""))
            val f = archivoSeguro(rel)
            val ok = f != null && f.isFile && f.delete()
            sendJson(out, JSONObject().put("ok", ok).toString())
        } catch (e: Exception) {
            sendJson(out, JSONObject().put("ok", false).toString())
        }
    }

    private fun download(headers: Map<String, String>, out: OutputStream) {
        // El nombre viene en el header X-Roa-File para no pelear con la query.
        val rel = headers["x-roa-file"] ?: ""
        val f = archivoSeguro(rel)
        if (f == null || !f.isFile) { sendText(out, 404, "No encontrado"); return }
        sendFile(out, mime(f.name), f,
            "Content-Disposition: attachment; filename=\"${f.name}\"")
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
        sendFile(out, mime(f.name), f, null)
    }

    private fun mime(name: String) = when (name.substringAfterLast('.', "").lowercase()) {
        "html" -> "text/html; charset=utf-8"; "css" -> "text/css"
        "js" -> "application/javascript"; "json" -> "application/json"
        "png" -> "image/png"; "jpg", "jpeg" -> "image/jpeg"
        "gif" -> "image/gif"; "svg" -> "image/svg+xml"; "webp" -> "image/webp"
        "mp4" -> "video/mp4"; "mp3" -> "audio/mpeg"; "pdf" -> "application/pdf"
        "txt" -> "text/plain; charset=utf-8"; else -> "application/octet-stream"
    }

    @Volatile private var iconCache: ByteArray? = null
    // Icono negro/dorado pa' la pantalla de inicio del iPhone, dibujado
    // en el telefono (sin archivos binarios en el repo).
    private fun iconPng(): ByteArray {
        iconCache?.let { return it }
        val size = 512
        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        c.drawColor(Color.parseColor("#0E0E10"))
        val gold = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#D4AF37"); style = Paint.Style.STROKE
            strokeWidth = 18f
        }
        c.drawCircle(size / 2f, size / 2f, size / 2f - 36f, gold)
        val text = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#D4AF37"); textSize = 300f
            textAlign = Paint.Align.CENTER; isFakeBoldText = true
        }
        val y = size / 2f - (text.descent() + text.ascent()) / 2f
        c.drawText("R", size / 2f, y, text)
        val bytes = ByteArrayOutputStream().also {
            bmp.compress(Bitmap.CompressFormat.PNG, 100, it)
        }.toByteArray()
        bmp.recycle()
        iconCache = bytes
        return bytes
    }

    // Descarga en streaming: un video grande no se carga entero en RAM.
    private fun sendFile(out: OutputStream, type: String, f: File, extra: String?) {
        val head = StringBuilder("HTTP/1.1 200 OK\r\n")
            .append("Content-Type: $type\r\nContent-Length: ${f.length()}\r\n")
            .append("Cache-Control: no-store\r\nConnection: close\r\n")
        if (extra != null) head.append(extra).append("\r\n")
        head.append("\r\n")
        out.write(head.toString().toByteArray())
        f.inputStream().use { it.copyTo(out, 65536) }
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
        val reason = when (code) {
            200 -> "OK"; 401 -> "Unauthorized"; 413 -> "Payload Too Large"
            500 -> "Internal Server Error"; else -> "Not Found"
        }
        val head = StringBuilder("HTTP/1.1 $code $reason\r\n")
            .append("Content-Type: $type\r\nContent-Length: ${data.size}\r\n")
            .append("Cache-Control: no-store\r\nConnection: close\r\n")
        if (extra != null) head.append(extra).append("\r\n")
        head.append("\r\n")
        out.write(head.toString().toByteArray())
        out.write(data)
    }
}
