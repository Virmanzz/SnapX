package com.snapspace.app

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.WindowManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class OverlayService : Service() {

    private lateinit var wm: WindowManager
    private var bubble: TextView? = null
    private var panel: LinearLayout? = null

    override fun onBind(i: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        if (Build.VERSION.SDK_INT >= 26) {
            val ch = NotificationChannel("gamespace", "Game Space", NotificationManager.IMPORTANCE_LOW)
            getSystemService(NotificationManager::class.java).createNotificationChannel(ch)
            startForeground(
                1,
                Notification.Builder(this, "gamespace")
                    .setContentTitle("Game Space Aktif")
                    .setSmallIcon(android.R.drawable.ic_dialog_info)
                    .build()
            )
        }
        showBubble()
    }

    private fun params(w: Int, h: Int, x: Int, y: Int): WindowManager.LayoutParams {
        val type = if (Build.VERSION.SDK_INT >= 26)
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        else
            WindowManager.LayoutParams.TYPE_PHONE
        return WindowManager.LayoutParams(
            w, h, type,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            this.x = x
            this.y = y
        }
    }

    private fun showBubble() {
        bubble = TextView(this).apply {
            text = "G"
            textSize = 20f
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.parseColor("#00A3FF"))
            setPadding(28, 18, 28, 18)
            setOnClickListener { togglePanel() }
        }
        wm.addView(bubble, params(WindowManager.LayoutParams.WRAP_CONTENT, WindowManager.LayoutParams.WRAP_CONTENT, 0, 400))
    }

    private fun togglePanel() {
        if (panel != null) {
            wm.removeView(panel)
            panel = null
            return
        }
        panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#0B1220"))
            setPadding(24, 24, 24, 24)
            addView(TextView(context).apply {
                text = "Game Space • AX-MODE"
                setTextColor(Color.WHITE)
                textSize = 18f
            })
            addView(TextView(context).apply {
                text = "FPS 60 • CPU 0.9 GHz • RAM 65%"
                setTextColor(Color.CYAN)
            })
            listOf(
                "Boost Cepat",
                "Crosshair",
                "Kunci Rotasi",
                "Jangan Ganggu",
                "Kunci Kecerahan",
                "Akselerasi Sentuhan",
                "Tangkapan Layar"
            ).forEach { name ->
                addView(Button(context).apply {
                    text = name
                    setOnClickListener {
                        Toast.makeText(context, "$name aktif", Toast.LENGTH_SHORT).show()
                    }
                })
            }
            addView(Button(context).apply {
                text = "Tutup Panel"
                setOnClickListener { togglePanel() }
            })
        }
        wm.addView(panel, params(700, WindowManager.LayoutParams.WRAP_CONTENT, 50, 300))
    }

    override fun onDestroy() {
        bubble?.let { wm.removeView(it) }
        panel?.let { wm.removeView(it) }
        super.onDestroy()
    }
}
