package com.maiz.gamespace

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.TextView

class OverlayService : Service() {
    private var windowManager: WindowManager? = null
    private var panel: View? = null
    private lateinit var windowParams: WindowManager.LayoutParams
    private var expanded = true
    private val prefs by lazy { getSharedPreferences("maiz_settings", MODE_PRIVATE) }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()

    private fun text(value: String) = TextView(this).apply {
        this.text = value
        textSize = 12f
        setTextColor(Color.WHITE)
        setPadding(0, dp(5), 0, dp(5))
    }

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel("maiz_overlay", "MAIZ Floating Panel", NotificationManager.IMPORTANCE_LOW)
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
            startForeground(4102, Notification.Builder(this, "maiz_overlay")
                .setContentTitle("MAIZ Game Space")
                .setContentText("Floating shortcuts are active")
                .setSmallIcon(android.R.drawable.ic_menu_view)
                .build())
        }
        showPanel()
    }

    private fun showPanel() {
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(12), dp(9), dp(12), dp(10))
            background = GradientDrawable().apply {
                setColor(0xF00B1224.toInt())
                cornerRadius = dp(18).toFloat()
                setStroke(dp(1), 0xFF9B4DFF.toInt())
            }
        }
        val header = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL }
        header.addView(text("♛  MAIZ GAME SPACE").apply {
            setTextColor(0xFF45E5FF.toInt())
            typeface = Typeface.DEFAULT_BOLD
        }, LinearLayout.LayoutParams(0, -2, 1f))

        val content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val fold = text("−")
        header.addView(fold)
        fold.setOnClickListener {
            expanded = !expanded
            content.visibility = if (expanded) View.VISIBLE else View.GONE
            fold.text = if (expanded) "−" else "+"
        }
        val close = text("×").apply { setPadding(dp(10), dp(5), 0, dp(5)) }
        header.addView(close)
        close.setOnClickListener { stopSelf() }
        container.addView(header)

        content.addView(text("PROFILE  •  ${prefs.getString("profile", "Balanced")}"))
        listOf("Left X", "Left Y", "Right X", "Right Y").forEach { key ->
            val row = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
            val valueLabel = text("$key  •  ${prefs.getInt(key, 150)}")
            row.addView(valueLabel)
            row.addView(SeekBar(this).apply {
                max = 300
                progress = prefs.getInt(key, 150).coerceIn(0, 300)
                setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                    override fun onProgressChanged(bar: SeekBar?, value: Int, fromUser: Boolean) {
                        if (fromUser) {
                            prefs.edit().putInt(key, value).apply()
                            valueLabel.text = "$key  •  $value"
                        }
                    }
                    override fun onStartTrackingTouch(bar: SeekBar?) {}
                    override fun onStopTrackingTouch(bar: SeekBar?) {}
                })
            })
            content.addView(row)
        }

        val actions = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        actions.addView(Button(this).apply {
            text = "OPEN APP"
            isAllCaps = false
            setOnClickListener {
                packageManager.getLaunchIntentForPackage(packageName)?.let { intent ->
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    startActivity(intent)
                }
            }
        }, LinearLayout.LayoutParams(0, -2, 1f))
        actions.addView(Button(this).apply {
            text = "AIM TRAINER"
            isAllCaps = false
            setOnClickListener {
                startActivity(Intent(this@OverlayService, AimTrainerActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            }
        }, LinearLayout.LayoutParams(0, -2, 1f))
        content.addView(actions)
        container.addView(content)

        val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY else WindowManager.LayoutParams.TYPE_PHONE
        windowParams = WindowManager.LayoutParams(
            -2, -2, type, WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE, PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.END
            x = dp(12)
            y = dp(150)
        }

        header.setOnTouchListener(object : View.OnTouchListener {
            private var startX = 0f
            private var startY = 0f
            private var originX = 0
            private var originY = 0
            override fun onTouch(view: View, event: MotionEvent): Boolean {
                when (event.action) {
                    MotionEvent.ACTION_DOWN -> {
                        startX = event.rawX
                        startY = event.rawY
                        originX = windowParams.x
                        originY = windowParams.y
                        return true
                    }
                    MotionEvent.ACTION_MOVE -> {
                        windowParams.x = originX - (event.rawX - startX).toInt()
                        windowParams.y = originY + (event.rawY - startY).toInt()
                        try { windowManager?.updateViewLayout(container, windowParams) } catch (_: Exception) {}
                        return true
                    }
                }
                return false
            }
        })
        panel = container
        try { windowManager?.addView(container, windowParams) } catch (_: Exception) { stopSelf() }
    }

    override fun onDestroy() {
        panel?.let { try { windowManager?.removeView(it) } catch (_: Exception) {} }
        panel = null
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
