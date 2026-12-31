package com.roa.server

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.StatFs
import android.os.SystemClock
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.media.MediaMetadataRetriever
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
        }.apply { isDaemon = true; name = "pokehome-accept"; start() }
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
            val query = HashMap<String, String>()
            parts[1].substringAfter('?', "").split('&').forEach { kv ->
                if (kv.isNotEmpty()) {
                    val i = kv.indexOf('=')
                    if (i > 0) query[URLDecoder.decode(kv.substring(0, i), "UTF-8")] =
                        URLDecoder.decode(kv.substring(i + 1), "UTF-8")
                }
            }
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
                route(method, path, query, headers, body, out)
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

    private fun route(method: String, path: String, query: Map<String, String>,
                      headers: Map<String, String>, body: ByteArray, out: OutputStream) {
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
            path == "/logo.jpg" -> sendBytes(out, 200, "image/jpeg", logoBytes(), null)
            path == "/apple-touch-icon.png" || path == "/icon-192.png" ||
                path == "/icon-512.png" ->
                sendBytes(out, 200, "image/png", iconPng(), null)
            path.startsWith("/site") -> serveSite(path, headers, method == "HEAD", out)
            !authed(headers) -> sendHtml(out, 200, Dashboard.login(null))
            path == "/" -> sendHtml(out, 200, Dashboard.panel())
            path == "/api/status" -> sendJson(out, statusJson())
            path == "/api/files" -> sendJson(out, filesJson())
            path == "/api/upload" && method == "POST" -> upload(body, out)
            path == "/api/delete" && method == "POST" -> delete(body, out)
            path == "/api/download" -> download(headers, method == "HEAD", out)
            path == "/api/preview" -> preview(query, headers, method == "HEAD", out)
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

    private fun download(headers: Map<String, String>, headOnly: Boolean, out: OutputStream) {
        // El nombre viene en el header X-Roa-File para no pelear con la query.
        val rel = headers["x-roa-file"] ?: ""
        val f = archivoSeguro(rel)
        if (f == null || !f.isFile) { sendText(out, 404, "No encontrado"); return }
        sendFile(out, mime(f.name), f,
            "Content-Disposition: attachment; filename=\"${f.name}\"", headers, headOnly)
    }

    // Vista previa inline (galeria tipo Drive). Solo tras login: esta ruta
    // queda despues del chequeo authed() en route(). thumb=1 devuelve una
    // miniatura JPEG liviana pa' la lista; sin thumb va el archivo entero
    // inline, con Range pa' que video/audio se puedan adelantar.
    private fun preview(query: Map<String, String>, headers: Map<String, String>,
                        headOnly: Boolean, out: OutputStream) {
        val rel = query["f"] ?: ""
        val f = archivoSeguro(rel)
        if (f == null || !f.isFile) { sendText(out, 404, "No encontrado"); return }
        if (query["thumb"] == "1") {
            val t = thumbnail(rel, f)
            if (t != null) {
                sendBytes(out, 200, "image/jpeg", t,
                    "Content-Disposition: inline; filename=\"thumb.jpg\"\r\n" +
                    "Cache-Control: private, max-age=3600")
                return
            }
        }
        sendFile(out, mime(f.name), f,
            "Content-Disposition: inline; filename=\"${f.name}\"", headers, headOnly)
    }

    private val thumbCache = ConcurrentHashMap<String, ByteArray>()
    private fun thumbnail(rel: String, f: File): ByteArray? {
        val key = "$rel|${f.length()}|${f.lastModified()}"
        thumbCache[key]?.let { return it }
        val ext = f.name.substringAfterLast('.', "").lowercase()
        val bmp: Bitmap? = try {
            when (categoria(f.name)) {
                "Imagenes" -> decodeScaled(f, 480)?.let { rotateExif(f, it) }
                "Videos" -> videoFrame(f)
                else -> null
            }
        } catch (_: Exception) { null }
        if (bmp == null) return null
        val bytes = ByteArrayOutputStream().also {
            bmp.compress(Bitmap.CompressFormat.JPEG, 80, it)
        }.toByteArray()
        if (thumbCache.size > 80) thumbCache.clear()
        thumbCache[key] = bytes
        return bytes
    }

    private fun decodeScaled(f: File, maxSide: Int): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(f.path, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
        var sample = 1
        while (maxOf(bounds.outWidth, bounds.outHeight) / (sample * 2) >= maxSide) sample *= 2
        val opts = BitmapFactory.Options().apply { inSampleSize = sample }
        val bmp = BitmapFactory.decodeFile(f.path, opts) ?: return null
        val side = maxOf(bmp.width, bmp.height)
        if (side <= maxSide) return bmp
        val scale = maxSide.toFloat() / side
        return Bitmap.createScaledBitmap(bmp,
            maxOf(1, (bmp.width * scale).toInt()),
            maxOf(1, (bmp.height * scale).toInt()), true)
    }

    private fun rotateExif(f: File, bmp: Bitmap): Bitmap {
        val deg = try {
            when (ExifInterface(f.path).getAttributeInt(
                ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
                ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                else -> 0f
            }
        } catch (_: Exception) { 0f }
        if (deg == 0f) return bmp
        val m = Matrix().apply { postRotate(deg) }
        return Bitmap.createBitmap(bmp, 0, 0, bmp.width, bmp.height, m, true)
    }

    private fun videoFrame(f: File): Bitmap? {
        val r = MediaMetadataRetriever()
        return try {
            r.setDataSource(f.path)
            val frame = r.getFrameAtTime(1_000_000,
                MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                ?: r.getFrameAtTime(0, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
            if (frame == null) null else {
                val side = maxOf(frame.width, frame.height)
                if (side <= 480) frame else {
                    val scale = 480f / side
                    Bitmap.createScaledBitmap(frame,
                        maxOf(1, (frame.width * scale).toInt()),
                        maxOf(1, (frame.height * scale).toInt()), true)
                }
            }
        } catch (_: Exception) { null } finally { try { r.release() } catch (_: Exception) {} }
    }

    private fun serveSite(path: String, headers: Map<String, String>,
                          headOnly: Boolean, out: OutputStream) {
        val www = File(ctx.filesDir, "www").apply { mkdirs() }
        var rel = path.removePrefix("/site").trimStart('/')
        if (rel.isEmpty()) rel = "index.html"
        val f = File(www, rel)
        // Anti traversal: el archivo tiene que quedar dentro de www.
        if (!f.canonicalPath.startsWith(www.canonicalPath) || !f.isFile) {
            sendText(out, 404, "No encontrado"); return
        }
        sendFile(out, mime(f.name), f, null, headers, headOnly)
    }

    private fun mime(name: String) = when (name.substringAfterLast('.', "").lowercase()) {
        "html" -> "text/html; charset=utf-8"; "css" -> "text/css"
        "js" -> "application/javascript"; "json" -> "application/json"
        "png" -> "image/png"; "jpg", "jpeg" -> "image/jpeg"
        "gif" -> "image/gif"; "svg" -> "image/svg+xml"; "webp" -> "image/webp"
        "bmp" -> "image/bmp"; "heic" -> "image/heic"; "heif" -> "image/heif"
        "avif" -> "image/avif"
        "mp4", "m4v" -> "video/mp4"; "mov" -> "video/quicktime"
        "webm" -> "video/webm"; "mkv" -> "video/x-matroska"
        "avi" -> "video/x-msvideo"; "3gp" -> "video/3gpp"
        "mp3" -> "audio/mpeg"; "wav" -> "audio/wav"; "m4a" -> "audio/mp4"
        "aac" -> "audio/aac"; "ogg", "opus" -> "audio/ogg"; "flac" -> "audio/flac"
        "pdf" -> "application/pdf"
        "txt", "md", "csv", "log" -> "text/plain; charset=utf-8"
        else -> "application/octet-stream"
    }

    @Volatile private var logoCache: ByteArray? = null
    @Volatile private var iconCache: ByteArray? = null
    // Logo POKEHOME aprobado, guardado como texto base64 en assets.
    private fun logoBytes(): ByteArray {
        logoCache?.let { return it }
        val b64 = ctx.assets.open("pokehome-logo.b64").bufferedReader().readText()
        val bytes = Base64.decode(b64, Base64.DEFAULT)
        logoCache = bytes
        return bytes
    }
    // Icono pa' la pantalla de inicio del iPhone: el logo POKEHOME en PNG.
    private fun iconPng(): ByteArray {
        iconCache?.let { return it }
        val src = logoBytes()
        val bmp = android.graphics.BitmapFactory.decodeByteArray(src, 0, src.size)
        val bytes = if (bmp != null) {
            val scaled = Bitmap.createScaledBitmap(bmp, 512, 512, true)
            ByteArrayOutputStream().also {
                scaled.compress(Bitmap.CompressFormat.PNG, 100, it)
            }.toByteArray()
        } else src
        iconCache = bytes
        return bytes
    }

    // Streaming con Range: video/audio se adelantan sin bajar el archivo
    // entero, y un video grande no se carga en RAM.
    private fun sendFile(out: OutputStream, type: String, f: File, extra: String?,
                         headers: Map<String, String> = emptyMap(),
                         headOnly: Boolean = false) {
        val total = f.length()
        val etag = "\"${f.lastModified()}-$total\""
        if (headers["if-none-match"] == etag) {
            out.write(("HTTP/1.1 304 Not Modified\r\nETag: $etag\r\n" +
                "Cache-Control: private, max-age=3600\r\n" +
                "Content-Length: 0\r\nConnection: close\r\n\r\n").toByteArray())
            return
        }
        var start = 0L; var end = total - 1; var partial = false
        val range = headers["range"]?.trim()
        if (range != null && range.startsWith("bytes=") && total > 0) {
            val spec = range.substring(6).substringBefore(',').trim()
            val dash = spec.indexOf('-')
            if (dash >= 0) {
                val a = spec.substring(0, dash).trim()
                val b = spec.substring(dash + 1).trim()
                when {
                    a.isEmpty() && b.isNotEmpty() -> {
                        val n = b.toLongOrNull() ?: -1
                        if (n > 0) { start = maxOf(0, total - n); partial = true }
                    }
                    a.isNotEmpty() -> {
                        val s0 = a.toLongOrNull() ?: -1
                        val e0 = if (b.isEmpty()) total - 1 else (b.toLongOrNull() ?: -1)
                        if (s0 in 0 until total && e0 >= s0) {
                            start = s0; end = minOf(e0, total - 1); partial = true
                        } else {
                            out.write(("HTTP/1.1 416 Range Not Satisfiable\r\n" +
                                "Content-Range: bytes */$total\r\nContent-Length: 0\r\n" +
                                "Connection: close\r\n\r\n").toByteArray())
                            return
                        }
                    }
                }
            }
        }
        val len = if (total == 0L) 0 else end - start + 1
        val head = StringBuilder(
            if (partial) "HTTP/1.1 206 Partial Content\r\n" else "HTTP/1.1 200 OK\r\n")
            .append("Content-Type: $type\r\nContent-Length: $len\r\n")
            .append("Accept-Ranges: bytes\r\nETag: $etag\r\n")
            .append("Cache-Control: private, max-age=3600\r\nConnection: close\r\n")
        if (partial) head.append("Content-Range: bytes $start-$end/$total\r\n")
        if (extra != null) head.append(extra).append("\r\n")
        head.append("\r\n")
        out.write(head.toString().toByteArray())
        if (headOnly || len == 0L) return
        f.inputStream().use { input ->
            var skipped = 0L
            while (skipped < start) {
                val n = input.skip(start - skipped)
                if (n <= 0) { if (input.read() == -1) break; skipped++ } else skipped += n
            }
            val buf = ByteArray(65536); var left = len
            while (left > 0) {
                val r = input.read(buf, 0, minOf(buf.size.toLong(), left).toInt())
                if (r == -1) break
                out.write(buf, 0, r); left -= r
            }
        }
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
            200 -> "OK"; 206 -> "Partial Content"; 304 -> "Not Modified"
            401 -> "Unauthorized"; 413 -> "Payload Too Large"
            416 -> "Range Not Satisfiable"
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
