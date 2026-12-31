package com.roa.server

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.widget.*

class MainActivity : Activity() {
    private lateinit var status: TextView
    private lateinit var toggle: Button

    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        val gold = Color.parseColor("#D4AF37")
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#0E0E10"))
            setPadding(64, 96, 64, 64)
            gravity = Gravity.CENTER_HORIZONTAL
        }
        root.addView(TextView(this).apply {
            text = "ROA SERVER"; textSize = 34f; setTextColor(gold)
            gravity = Gravity.CENTER
        })
        root.addView(TextView(this).apply {
            text = "Tu servidor personal"; textSize = 16f
            setTextColor(Color.LTGRAY); gravity = Gravity.CENTER
            setPadding(0, 8, 0, 48)
        })
        status = TextView(this).apply {
            textSize = 17f; setTextColor(Color.WHITE); gravity = Gravity.CENTER
            setPadding(0, 0, 0, 32)
        }
        root.addView(status)
        val pass = EditText(this).apply {
            hint = "Clave del panel"
            setHintTextColor(Color.GRAY); setTextColor(Color.WHITE)
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
        }
        root.addView(pass, LinearLayout.LayoutParams(-1, -2))
        root.addView(Button(this).apply {
            text = "GUARDAR CLAVE"; setTextColor(Color.BLACK); setBackgroundColor(gold)
            setOnClickListener {
                val p = pass.text.toString()
                if (p.length < 4) toast("Clave muy corta, minimo 4")
                else { Prefs.setPassword(this@MainActivity, p); pass.text.clear()
                    toast("Clave guardada"); refresh() }
            }
        }, LinearLayout.LayoutParams(-1, -2).apply { topMargin = 16 })
        toggle = Button(this).apply {
            textSize = 18f; setTextColor(Color.BLACK); setBackgroundColor(gold)
            setOnClickListener {
                if (Prefs.isRunning(this@MainActivity)) {
                    startService(Intent(this@MainActivity, ServerService::class.java)
                        .setAction(ServerService.ACTION_STOP))
                } else {
                    if (!Prefs.hasPassword(this@MainActivity)) {
                        toast("Primero pon tu clave"); return@setOnClickListener
                    }
                    val i = Intent(this@MainActivity, ServerService::class.java)
                    if (Build.VERSION.SDK_INT >= 26) startForegroundService(i) else startService(i)
                }
                toggle.postDelayed({ refresh() }, 600)
            }
        }
        root.addView(toggle, LinearLayout.LayoutParams(-1, -2).apply { topMargin = 40 })
        root.addView(TextView(this).apply {
            text = "Abre la direccion en el navegador de tu Mac o iPhone, en el mismo Wi-Fi."
            textSize = 14f; setTextColor(Color.GRAY); gravity = Gravity.CENTER
            setPadding(0, 32, 0, 0)
        })
        setContentView(root)
        refresh()
    }

    override fun onResume() { super.onResume(); refresh() }

    private fun refresh() {
        val run = Prefs.isRunning(this)
        status.text = if (run) "● CORRIENDO\nhttp://${Prefs.localIp()}:${Prefs.PORT}"
                      else "○ APAGADO"
        toggle.text = if (run) "APAGAR SERVIDOR" else "PRENDER SERVIDOR"
    }
    private fun toast(m: String) = Toast.makeText(this, m, Toast.LENGTH_SHORT).show()
}
