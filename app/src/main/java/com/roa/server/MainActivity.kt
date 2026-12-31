package com.roa.server

import android.app.Activity
import android.app.AlertDialog
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.drawable.Drawable
import android.view.View
import android.util.Base64
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.text.InputType
import android.view.Gravity
import android.widget.*
import java.io.File
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.net.HttpURLConnection
import java.net.URL

class MainActivity : Activity() {
    private lateinit var status: TextView
    private lateinit var toggle: Button
    private var updateChecking = false
    private var updateDownloading = false
    private var latestVersion = -1
    private var latestApkUrl: String? = null
    private var autoPromptShown = false
    private var updateStatusView: TextView? = null
    private var updateButton: Button? = null
    private val en get() = Prefs.lang(this) == "en"
    private fun t(es: String, enS: String) = if (en) enS else es

    private data class Theme(val bg: Int, val accent: Int, val text: Int,
                             val sub: Int, val onAccent: Int)
    private fun theme(): Theme = when (Prefs.theme(this)) {
        1 -> Theme(Color.parseColor("#050B1A"), Color.parseColor("#00C2FF"),
                   Color.WHITE, Color.parseColor("#9FB8D8"), Color.BLACK)
        2 -> Theme(Color.parseColor("#F5F1E8"), Color.parseColor("#B8860B"),
                   Color.parseColor("#1A1A1A"), Color.parseColor("#555555"), Color.WHITE)
        else -> Theme(Color.parseColor("#0E0E10"), Color.parseColor("#D4AF37"),
                      Color.WHITE, Color.LTGRAY, Color.BLACK)
    }

    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        val th = theme()
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(th.bg)
            setPadding(64, 64, 64, 64)
            gravity = Gravity.CENTER_HORIZONTAL
        }
        val top = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL; gravity = Gravity.END
        }
        top.addView(Button(this).apply {
            text = "⚙"; textSize = 24f
            setTextColor(th.accent); setBackgroundColor(Color.TRANSPARENT)
            contentDescription = t("Ajustes", "Settings")
            setOnClickListener { showSettings() }
        })
        root.addView(top, LinearLayout.LayoutParams(-1, -2))
        // Logo POKEHOME de fondo/encabezado, decodificado del asset base64.
        try {
            val b64 = assets.open("pokehome-logo.b64").bufferedReader().readText()
            val bytes = Base64.decode(b64, Base64.DEFAULT)
            val bmp = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
            if (bmp != null) {
                val size = (220 * resources.displayMetrics.density).toInt()
                root.addView(ImageView(this).apply {
                    setImageBitmap(bmp)
                    scaleType = ImageView.ScaleType.FIT_CENTER
                    contentDescription = "POKEHOME"
                }, LinearLayout.LayoutParams(size, size).apply {
                    gravity = Gravity.CENTER_HORIZONTAL
                })
            }
        } catch (_: Exception) {}
        root.addView(TextView(this).apply {
            text = t("Tu servidor personal", "Your personal server"); textSize = 16f
            setTextColor(th.sub); gravity = Gravity.CENTER
            setPadding(0, 8, 0, 48)
        })
        status = TextView(this).apply {
            textSize = 17f; setTextColor(th.text); gravity = Gravity.CENTER
            setPadding(0, 0, 0, 32)
        }
        root.addView(status)
        val pass = EditText(this).apply {
            hint = t("Clave del panel", "Panel password")
            setHintTextColor(Color.GRAY); setTextColor(th.text)
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
        }
        root.addView(pass, LinearLayout.LayoutParams(-1, -2))
        root.addView(Button(this).apply {
            text = t("GUARDAR CLAVE", "SAVE PASSWORD")
            setTextColor(th.onAccent); setBackgroundColor(th.accent)
            setOnClickListener {
                val p = pass.text.toString()
                if (p.length < 4) toast(t("Clave muy corta, minimo 4", "Password too short, min 4"))
                else { Prefs.setPassword(this@MainActivity, p); pass.text.clear()
                    toast(t("Clave guardada", "Password saved")); refresh() }
            }
        }, LinearLayout.LayoutParams(-1, -2).apply { topMargin = 16 })
        toggle = Button(this).apply {
            textSize = 18f; setTextColor(th.onAccent); setBackgroundColor(th.accent)
            setOnClickListener {
                if (ServerService.active) {
                    startService(Intent(this@MainActivity, ServerService::class.java)
                        .setAction(ServerService.ACTION_STOP))
                } else {
                    if (!Prefs.hasPassword(this@MainActivity)) {
                        toast(t("Primero pon tu clave", "Set your password first"))
                        return@setOnClickListener
                    }
                    val i = Intent(this@MainActivity, ServerService::class.java)
                    if (Build.VERSION.SDK_INT >= 26) startForegroundService(i) else startService(i)
                }
                toggle.postDelayed({ refresh() }, 600)
            }
        }
        root.addView(toggle, LinearLayout.LayoutParams(-1, -2).apply { topMargin = 40 })
        root.addView(TextView(this).apply {
            text = t("Abre la direccion en el navegador de tu Mac o iPhone, en el mismo Wi-Fi.",
                     "Open the address in your Mac or iPhone browser, on the same Wi-Fi.")
            textSize = 14f; setTextColor(th.sub); gravity = Gravity.CENTER
            setPadding(0, 32, 0, 0)
        })
        setContentView(ScrollView(this).apply { addView(root) })
        refresh()
        // Chequeo automatico al abrir: silencioso si no hay nada nuevo.
        checkUpdate(manual = false)
    }

    override fun onResume() { super.onResume(); if (::status.isInitialized) refresh() }

    private fun refresh() {
        val run = ServerService.active
        status.setTextColor(if (run) Color.parseColor("#2ECC71") else Color.parseColor("#E74C3C"))
        status.text = if (run) {
            val ts = Prefs.tailscaleIp()
            val remote = if (ts != null)
                "\n${t("Remoto", "Remote")}: http://$ts:${Prefs.PORT}" else ""
            "● ${t("CORRIENDO", "RUNNING")}\nhttp://${Prefs.localIp()}:${Prefs.PORT}$remote"
        } else "○ ${t("APAGADO", "OFF")}"
        toggle.text = if (run) t("APAGAR SERVIDOR", "STOP SERVER")
                      else t("PRENDER SERVIDOR", "START SERVER")
    }
    private fun toast(m: String) = Toast.makeText(this, m, Toast.LENGTH_LONG).show()

    private fun copyAddr(addr: String) {
        val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cm.setPrimaryClip(ClipData.newPlainText("POKEHOME", addr))
        toast(t("Direccion copiada: ", "Address copied: ") + addr)
    }

    private fun showSettings() {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; setPadding(48, 32, 48, 16)
            background = SphereBackground()
        }
        fun section(title: String): LinearLayout {
            val inner = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL; visibility = View.GONE
                setPadding(24, 8, 24, 24)
            }
            val head = Button(this).apply {
                text = "▸  $title"; setTextColor(Color.parseColor("#D4AF37")); gravity = Gravity.START or Gravity.CENTER_VERTICAL
                setOnClickListener {
                    val open = inner.visibility != View.VISIBLE
                    inner.visibility = if (open) View.VISIBLE else View.GONE
                    text = (if (open) "▾  " else "▸  ") + title
                }
            }
            box.addView(head, LinearLayout.LayoutParams(-1, -2).apply { topMargin = 16 })
            box.addView(inner, LinearLayout.LayoutParams(-1, -2))
            return inner
        }
        fun label(s: String) = TextView(this).apply {
            text = s; textSize = 16f; setTextColor(Color.WHITE); setPadding(0, 24, 0, 8)
        }
        fun choice(s: String, sel: Boolean, fn: () -> Unit) = Button(this).apply {
            setTextColor(Color.WHITE); text = (if (sel) "● " else "○ ") + s
            setOnClickListener { fn() }
        }
        val secTheme = section(t("Temas", "Themes"))
        val names = listOf(t("Negro / Dorado", "Black / Gold"),
                           t("Azul neon", "Neon blue"),
                           t("Claro", "Light"))
        names.forEachIndexed { i, n ->
            secTheme.addView(choice(n, Prefs.theme(this) == i) {
                Prefs.setTheme(this, i); recreate()
            }, LinearLayout.LayoutParams(-1, -2))
        }
        val secLang = section(t("Idioma", "Language"))
        secLang.addView(choice("Español", !en) { Prefs.setLang(this, "es"); recreate() },
            LinearLayout.LayoutParams(-1, -2))
        secLang.addView(choice("English", en) { Prefs.setLang(this, "en"); recreate() },
            LinearLayout.LayoutParams(-1, -2))
        val secUpdate = section(t("Actualizacion", "Update"))
        updateStatusView = TextView(this).apply {
            text = t("Buscando actualizacion...", "Checking for update...")
            textSize = 14f; setTextColor(Color.WHITE); setPadding(0, 0, 0, 8)
        }
        secUpdate.addView(updateStatusView)
        updateButton = Button(this).apply {
            setTextColor(Color.WHITE); text = t("BUSCAR ACTUALIZACION", "CHECK FOR UPDATE")
            setOnClickListener { onUpdateButton() }
        }
        secUpdate.addView(updateButton, LinearLayout.LayoutParams(-1, -2))
        val secDir = section(t("Direcciones y acceso remoto",
                            "Addresses and remote access"))
        secDir.addView(TextView(this).apply {
            text = t("1) Deja este telefono prendido, conectado a internet y con " +
                     "POKEHOME corriendo. 2) En la misma Wi-Fi usa la direccion " +
                     "local de la pantalla principal. 3) Fuera de casa, prende " +
                     "Tailscale en este telefono y en tu iPhone o Mac, con la misma " +
                     "cuenta, y abre la direccion remota de abajo. 4) Entra con la " +
                     "clave que tu creaste. Esa direccion remota no cambia. En Safari " +
                     "puedes tocar Compartir > Agregar a pantalla de inicio pa' crear " +
                     "el icono POKEHOME. No compartas tu clave ni tu direccion.",
                     "1) Keep this phone on, online and POKEHOME running. " +
                     "2) On the same Wi-Fi, use the local address on the main screen. " +
                     "3) Away from home, turn Tailscale on on this phone and your " +
                     "iPhone or Mac, with the same account, and open the remote " +
                     "address below. 4) Sign in with the password you created. " +
                     "That remote address does not change. In Safari, tap Share > " +
                     "Add to Home Screen to create the POKEHOME icon. Do not share " +
                     "your password or address.")
            textSize = 14f; setTextColor(Color.WHITE); setPadding(0, 0, 0, 8)
        })
        val remoteAddr = TextView(this).apply {
            textSize = 15f; setTextColor(Color.WHITE); setPadding(0, 8, 0, 8)
        }
        fun showRemote() {
            val ts = Prefs.tailscaleIp()
            remoteAddr.text = if (ts != null)
                t("Tu direccion remota: ", "Your remote address: ") +
                    "http://$ts:${Prefs.PORT}"
            else t("Direccion remota aun no detectada. Prende Tailscale en este " +
                   "telefono y vuelve a tocar el boton.",
                   "Remote address not detected yet. Turn Tailscale on on this " +
                   "phone and tap the button again.")
        }
        showRemote()
        secDir.addView(remoteAddr)
        secDir.addView(Button(this).apply {
            setTextColor(Color.WHITE); text = t("VER MI DIRECCION REMOTA", "SHOW MY REMOTE ADDRESS")
            setOnClickListener { showRemote(); refresh() }
        }, LinearLayout.LayoutParams(-1, -2))
        secDir.addView(Button(this).apply {
            setTextColor(Color.WHITE); text = t("COPIAR DIRECCION REMOTA (FIJA)", "COPY REMOTE ADDRESS (FIXED)")
            setOnClickListener {
                val ts = Prefs.tailscaleIp()
                if (ts != null) copyAddr("http://$ts:${Prefs.PORT}")
                else toast(t("Prende Tailscale en este telefono primero",
                             "Turn Tailscale on on this phone first"))
            }
        }, LinearLayout.LayoutParams(-1, -2).apply { topMargin = 12 })
        secDir.addView(Button(this).apply {
            setTextColor(Color.WHITE); text = t("COPIAR DIRECCION LOCAL (WI-FI)", "COPY LOCAL ADDRESS (WI-FI)")
            setOnClickListener { copyAddr("http://${Prefs.localIp()}:${Prefs.PORT}") }
        }, LinearLayout.LayoutParams(-1, -2).apply { topMargin = 12 })
        secDir.addView(Button(this).apply {
            setTextColor(Color.WHITE); text = t("ABRIR / INSTALAR TAILSCALE", "OPEN / INSTALL TAILSCALE")
            setOnClickListener { openTailscale() }
        }, LinearLayout.LayoutParams(-1, -2).apply { topMargin = 12 })
        box.addView(TextView(this).apply {
            text = t("Version actual: 2.2", "Current version: 2.2")
            textSize = 13f; setTextColor(Color.LTGRAY); setPadding(0, 16, 0, 0)
        })
        AlertDialog.Builder(this)
            .setTitle("⚙ " + t("Ajustes", "Settings"))
            .setView(ScrollView(this).apply { addView(box) })
            .setPositiveButton(t("Cerrar", "Close"), null)
            .show()
        // Chequeo automatico tambien al abrir Ajustes.
        checkUpdate(manual = false)
    }

    private fun openTailscale() {
        val launch = packageManager.getLaunchIntentForPackage("com.tailscale.ipn")
        if (launch != null) { startActivity(launch); return }
        try {
            startActivity(Intent(Intent.ACTION_VIEW,
                Uri.parse("market://details?id=com.tailscale.ipn")))
        } catch (e: Exception) {
            try {
                startActivity(Intent(Intent.ACTION_VIEW,
                    Uri.parse("https://play.google.com/store/apps/details?id=com.tailscale.ipn")))
            } catch (e2: Exception) {
                toast(t("No se pudo abrir la tienda", "Could not open the store"))
            }
        }
    }

    private fun currentVersion(): Int =
        packageManager.getPackageInfo(packageName, 0).versionCode

    private fun setUpdateStatus(msg: String) {
        runOnUiThread {
            updateStatusView?.text = msg
            updateButton?.isEnabled = !updateChecking && !updateDownloading
            updateButton?.text = when {
                updateChecking -> t("BUSCANDO...", "CHECKING...")
                updateDownloading -> t("DESCARGANDO...", "DOWNLOADING...")
                latestVersion > currentVersion() ->
                    t("INSTALAR ACTUALIZACION v$latestVersion",
                      "INSTALL UPDATE v$latestVersion")
                else -> t("BUSCAR ACTUALIZACION", "CHECK FOR UPDATE")
            }
        }
    }

    private fun onUpdateButton() {
        if (latestVersion > currentVersion() && latestApkUrl != null) downloadUpdate()
        else checkUpdate(manual = true)
    }

    /** Chequeo con reintentos: API de GitHub y, si falla, redirect de releases. */
    private fun checkUpdate(manual: Boolean) {
        if (updateChecking || updateDownloading) return
        updateChecking = true
        setUpdateStatus(t("Buscando actualizacion...", "Checking for update..."))
        if (manual) toast(t("Buscando actualizacion...", "Checking for update..."))
        Thread {
            var lastError: Exception? = null
            var found: Pair<Int, String>? = null
            for (attempt in 1..3) {
                try { found = fetchLatestFromApi(); break }
                catch (e: Exception) {
                    lastError = e
                    try { found = fetchLatestFromRedirect(); break }
                    catch (e2: Exception) { lastError = e2 }
                }
                if (attempt < 3) try { Thread.sleep(1200L * attempt) } catch (_: Exception) {}
            }
            updateChecking = false
            if (found == null) {
                val msg = errorMessage(lastError)
                setUpdateStatus(msg)
                if (manual) runOnUiThread { toast(msg) }
                return@Thread
            }
            latestVersion = found.first
            latestApkUrl = found.second
            val current = currentVersion()
            if (latestVersion <= current) {
                setUpdateStatus(t("Ya tienes la ultima version (v$current).",
                                  "You're up to date (v$current)."))
                if (manual) runOnUiThread {
                    toast(t("Ya tienes la ultima version", "You're up to date")) }
            } else {
                setUpdateStatus(t("Actualizacion disponible: v$latestVersion. " +
                                  "Toca INSTALAR ACTUALIZACION.",
                                  "Update available: v$latestVersion. " +
                                  "Tap INSTALL UPDATE."))
                if (manual) downloadUpdate()
                else if (!autoPromptShown) {
                    autoPromptShown = true
                    runOnUiThread { promptInstall() }
                }
            }
        }.start()
    }

    private fun promptInstall() {
        if (isFinishing) return
        AlertDialog.Builder(this)
            .setTitle(t("Actualizacion disponible", "Update available"))
            .setMessage(t("Hay una version nueva de POKEHOME (v$latestVersion). " +
                          "Se descarga e instala desde aqui mismo, sin salir " +
                          "de la app y sin perder tu clave ni tus archivos.",
                          "A new POKEHOME version is available (v$latestVersion). " +
                          "It downloads and installs right here, without leaving " +
                          "the app and keeping your password and files."))
            .setPositiveButton(t("INSTALAR AHORA", "INSTALL NOW")) { _, _ -> downloadUpdate() }
            .setNegativeButton(t("Despues", "Later"), null)
            .show()
    }

    private fun openConn(url: String, follow: Boolean = true): HttpURLConnection {
        val conn = URL(url).openConnection() as HttpURLConnection
        conn.instanceFollowRedirects = follow
        conn.connectTimeout = 10000
        conn.readTimeout = 20000
        conn.setRequestProperty("User-Agent", "POKEHOME/${currentVersion()} Android")
        conn.setRequestProperty("Accept", "application/vnd.github+json")
        return conn
    }

    private fun fetchLatestFromApi(): Pair<Int, String> {
        val conn = openConn(
            "https://api.github.com/repos/Roafx/Roa-Server/releases/latest")
        val code = conn.responseCode
        if (code != 200) throw IOException("HTTP $code")
        val body = conn.inputStream.bufferedReader().readText()
        val tag = Regex("\"tag_name\"\\s*:\\s*\"v(\\d+)\"")
            .find(body)?.groupValues?.get(1)?.toIntOrNull()
            ?: throw IOException("sin version")
        val url = Regex("\"browser_download_url\"\\s*:\\s*\"([^\"]*roa-server\\.apk)\"")
            .find(body)?.groupValues?.get(1)
            ?: "https://github.com/Roafx/Roa-Server/releases/download/v$tag/roa-server.apk"
        return tag to url
    }

    /** Fallback sin API: el redirect de releases/latest trae la version. */
    private fun fetchLatestFromRedirect(): Pair<Int, String> {
        val conn = openConn(
            "https://github.com/Roafx/Roa-Server/releases/latest", follow = false)
        val code = conn.responseCode
        val loc = conn.getHeaderField("Location") ?: ""
        conn.disconnect()
        val tag = Regex("/tag/v(\\d+)").find(loc)?.groupValues?.get(1)?.toIntOrNull()
            ?: throw IOException("HTTP $code sin redirect")
        return tag to
            "https://github.com/Roafx/Roa-Server/releases/download/v$tag/roa-server.apk"
    }

    private fun errorMessage(e: Exception?): String = when {
        e is UnknownHostException -> t(
            "Sin internet en este telefono. Revisa el Wi-Fi o los datos y toca BUSCAR ACTUALIZACION otra vez.",
            "No internet on this phone. Check Wi-Fi or mobile data and tap CHECK FOR UPDATE again.")
        e is SocketTimeoutException -> t(
            "La conexion tardo demasiado. Acercate al Wi-Fi y toca BUSCAR ACTUALIZACION otra vez.",
            "The connection timed out. Move closer to Wi-Fi and tap CHECK FOR UPDATE again.")
        e?.message?.contains("403") == true || e?.message?.contains("429") == true -> t(
            "GitHub limito las consultas por un momento. Espera un minuto y toca BUSCAR ACTUALIZACION otra vez.",
            "GitHub rate-limited checks for a moment. Wait a minute and tap CHECK FOR UPDATE again.")
        else -> t(
            "No se pudo comprobar la actualizacion (${e?.message ?: "error"}). Toca BUSCAR ACTUALIZACION para reintentar.",
            "Could not check for updates (${e?.message ?: "error"}). Tap CHECK FOR UPDATE to retry.")
    }

    /** Descarga con progreso y reintentos, luego abre el instalador. */
    private fun downloadUpdate() {
        val url = latestApkUrl ?: run { checkUpdate(manual = true); return }
        if (updateDownloading) return
        updateDownloading = true
        var dialog: AlertDialog? = null
        var bar: ProgressBar? = null
        var label: TextView? = null
        runOnUiThread {
            bar = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal)
                .apply { max = 100; isIndeterminate = true }
            label = TextView(this).apply {
                text = t("Descargando actualizacion v$latestVersion...",
                         "Downloading update v$latestVersion...")
                setPadding(0, 24, 0, 0)
            }
            val box = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL; setPadding(64, 32, 64, 16)
                addView(bar); addView(label)
            }
            dialog = AlertDialog.Builder(this)
                .setTitle("POKEHOME")
                .setView(box)
                .setCancelable(false)
                .show()
        }
        setUpdateStatus(t("Descargando actualizacion v$latestVersion...",
                          "Downloading update v$latestVersion..."))
        Thread {
            var lastError: Exception? = null
            var ok = false
            for (attempt in 1..3) {
                try {
                    val out = File(cacheDir, "roa-server.apk")
                    val dl = openConn(url)
                    dl.readTimeout = 60000
                    val code = dl.responseCode
                    if (code != 200) throw IOException("HTTP $code")
                    val total = dl.contentLengthLong
                    var done = 0L
                    dl.inputStream.use { input ->
                        out.outputStream().use { output ->
                            val buf = ByteArray(64 * 1024)
                            while (true) {
                                val n = input.read(buf)
                                if (n < 0) break
                                output.write(buf, 0, n); done += n
                                if (total > 0) {
                                    val pct = (done * 100 / total).toInt()
                                    runOnUiThread {
                                        bar?.isIndeterminate = false
                                        bar?.progress = pct
                                        label?.text = t(
                                            "Descargando actualizacion v$latestVersion... $pct%",
                                            "Downloading update v$latestVersion... $pct%")
                                    }
                                }
                            }
                        }
                    }
                    if (out.length() < 100000) throw IOException("descarga incompleta")
                    val magic = out.inputStream().use { it.read() to it.read() }
                    if (magic.first != 'P'.code || magic.second != 'K'.code)
                        throw IOException("archivo invalido")
                    ok = true; break
                } catch (e: Exception) {
                    lastError = e
                    if (attempt < 3) try { Thread.sleep(1500L * attempt) } catch (_: Exception) {}
                }
            }
            updateDownloading = false
            runOnUiThread { dialog?.dismiss() }
            if (ok) {
                setUpdateStatus(t("Descarga lista. Abriendo el instalador...",
                                  "Download ready. Opening the installer..."))
                runOnUiThread { installApk() }
            } else {
                val msg = errorMessage(lastError)
                setUpdateStatus(msg)
                runOnUiThread { toast(msg) }
            }
        }.start()
    }

    private fun installApk() {
        try {
            if (Build.VERSION.SDK_INT >= 26 &&
                !packageManager.canRequestPackageInstalls()) {
                toast(t("Permite instalar apps de POKEHOME y busca otra vez",
                        "Allow installs from POKEHOME and check again"))
                startActivity(Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                    Uri.parse("package:$packageName")))
                return
            }
            val uri = Uri.parse("content://com.roa.server.fileprovider/roa-server.apk")
            startActivity(Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or
                         Intent.FLAG_ACTIVITY_NEW_TASK)
            })
        } catch (e: Exception) {
            toast(t("No se pudo abrir el instalador", "Could not open installer"))
        }
    }

    /** Esferas de energia originales (no Pokebolas): circulo, banda diagonal y nucleo. */
    private class SphereBackground : Drawable() {
        private val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#0E0E10") }
        private val ring = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE; strokeWidth = 3f; color = Color.argb(70, 212, 175, 55) }
        private val band = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE; strokeWidth = 5f; color = Color.argb(55, 255, 122, 0) }
        private val core = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(80, 255, 170, 0) }
        override fun draw(c: Canvas) {
            c.drawRect(bounds, fill)
            val spots = listOf(
                Triple(0.12f, 0.08f, 70f), Triple(0.88f, 0.16f, 95f),
                Triple(0.78f, 0.48f, 60f), Triple(0.15f, 0.62f, 85f),
                Triple(0.55f, 0.82f, 75f), Triple(0.92f, 0.9f, 55f),
                Triple(0.35f, 0.32f, 42f), Triple(0.05f, 0.92f, 48f))
            for ((fx, fy, r) in spots) {
                val x = bounds.width() * fx; val y = bounds.height() * fy
                c.drawCircle(x, y, r, ring)
                c.drawLine(x - r * 0.75f, y + r * 0.65f, x + r * 0.75f, y - r * 0.65f, band)
                c.drawCircle(x, y, r * 0.18f, core)
            }
        }
        override fun setAlpha(a: Int) {}
        override fun setColorFilter(cf: android.graphics.ColorFilter?) {}
        @Deprecated("Deprecated in Java") override fun getOpacity() = android.graphics.PixelFormat.OPAQUE
    }
}
