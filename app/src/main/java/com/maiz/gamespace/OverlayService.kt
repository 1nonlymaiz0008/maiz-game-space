package com.maiz.gamespace

import android.app.*
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.IBinder
import android.view.*
import android.widget.*

class OverlayService : Service() {
    private var wm: WindowManager? = null
    private var root: View? = null
    private var expanded = true
    private lateinit var params: WindowManager.LayoutParams

    override fun onCreate() {
        super.onCreate()
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        if (Build.VERSION.SDK_INT >= 26) {
            val channel = NotificationChannel("maiz_overlay", "MAIZ Floating Panel", NotificationManager.IMPORTANCE_LOW)
            (getSystemService(NOTIFICATION_SERVICE) as NotificationManager).createNotificationChannel(channel)
            val notification = Notification.Builder(this, "maiz_overlay")
                .setContentTitle("MAIZ Game Space")
                .setContentText("Floating game tools are active")
                .setSmallIcon(android.R.drawable.ic_menu_view).build()
            startForeground(4102, notification)
        }
        showPanel()
    }

    private fun showPanel() {
        val bg = GradientDrawable().apply { setColor(0xF011192B.toInt()); cornerRadius = 24f; setStroke(2, 0xFF00DCFF.toInt()) }
        val box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; background = bg; setPadding(14, 10, 14, 12) }
        val body = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val prefs = getSharedPreferences("maiz_settings", MODE_PRIVATE)
        listOf("Sensitivity presets: ${prefs.getString("profile", "Balanced")}", "Floating panel active", "Open the MAIZ app for your tools").forEach { label ->
            body.addView(TextView(this).apply { text = label; setTextColor(Color.WHITE); textSize = 11f; setPadding(0, 8, 0, 8) })
        }
        body.addView(Button(this).apply {
            text = "OPEN MAIZ APP"
            setOnClickListener {
                val i = packageManager.getLaunchIntentForPackage(packageName)
                i?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                if (i != null) startActivity(i)
            }
        })
        val header = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        header.addView(TextView(this).apply {
            text = "MAIZ  •  GAME SPACE"; setTextColor(Color.CYAN); textSize = 13f; typeface = Typeface.DEFAULT_BOLD
        }, LinearLayout.LayoutParams(0, -2, 1f))
        header.addView(TextView(this).apply {
            text = "—"; setTextColor(Color.WHITE); textSize = 20f; setPadding(12, 0, 12, 0)
            setOnClickListener { expanded = !expanded; body.visibility = if (expanded) View.VISIBLE else View.GONE }
        })
        header.addView(TextView(this).apply {
            text = "×"; setTextColor(Color.WHITE); textSize = 20f; setPadding(8, 0, 4, 0); setOnClickListener { stopSelf() }
        })
        box.addView(header)
        box.addView(body)
        val type = if (Build.VERSION.SDK_INT >= 26) WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY else WindowManager.LayoutParams.TYPE_PHONE
        params = WindowManager.LayoutParams(-2, -2, type, WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE, PixelFormat.TRANSLUCENT).apply {
            gravity = Gravity.TOP or Gravity.END; x = 18; y = 180
        }
        header.setOnTouchListener(object : View.OnTouchListener {
            var sx = 0f; var sy = 0f; var ox = 0; var oy = 0
            override fun onTouch(v: View, e: MotionEvent): Boolean {
                when (e.action) {
                    MotionEvent.ACTION_DOWN -> { sx = e.rawX; sy = e.rawY; ox = params.x; oy = params.y; return true }
                    MotionEvent.ACTION_MOVE -> { params.x = ox - (e.rawX - sx).toInt(); params.y = oy + (e.rawY - sy).toInt(); wm?.updateViewLayout(box, params); return true }
                }
                return false
            }
        })
        root = box
        wm?.addView(box, params)
    }

    override fun onDestroy() {
        root?.let { try { wm?.removeView(it) } catch (_: Exception) {} }
        root = null
        super.onDestroy()
    }
    override fun onBind(intent: Intent?): IBinder? = null
}
