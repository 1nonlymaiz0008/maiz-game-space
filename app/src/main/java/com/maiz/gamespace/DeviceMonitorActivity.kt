package com.maiz.gamespace

import android.app.Activity
import android.app.ActivityManager
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.BatteryManager
import android.os.Bundle
import android.os.StatFs
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import java.util.Locale

class DeviceMonitorActivity : Activity() {
    private val bg = Color.rgb(5, 8, 20)
    private val card = Color.rgb(16, 25, 46)
    private val cyan = Color.rgb(40, 220, 255)
    private val white = Color.rgb(244, 247, 255)
    private val muted = Color.rgb(145, 163, 190)
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
    private fun label(s: String, size: Float, color: Int, bold: Boolean = false) = TextView(this).apply {
        text = s; textSize = size; setTextColor(color)
        if (bold) typeface = Typeface.DEFAULT_BOLD
        setPadding(0, dp(3), 0, dp(3))
    }
    private fun card(title: String, value: String, detail: String): LinearLayout =
        LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(15), dp(12), dp(15), dp(12))
            background = GradientDrawable().apply {
                setColor(this@DeviceMonitorActivity.card)
                cornerRadius = dp(17).toFloat()
                setStroke(dp(1), Color.rgb(42, 60, 94))
            }
            addView(label(title.uppercase(Locale.getDefault()), 10f, cyan, true))
            addView(label(value, 22f, white, true))
            addView(label(detail, 11f, muted))
        }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg
        render()
    }
    private fun render() {
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setBackgroundColor(bg) }
        val header = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(18), dp(18), dp(18), dp(10)) }
        header.addView(label("MAIZ  •  DEVICE MONITOR", 20f, cyan, true))
        header.addView(label("Live system information • Android-managed values", 11f, muted))
        root.addView(header)
        val content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(15), dp(5), dp(15), dp(18)) }
        val scroll = ScrollView(this).apply { addView(content) }
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))

        val am = getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val memory = ActivityManager.MemoryInfo()
        am.getMemoryInfo(memory)
        val totalRam = memory.totalMem / (1024L * 1024L)
        val freeRam = memory.availMem / (1024L * 1024L)
        val usedRam = (totalRam - freeRam).coerceAtLeast(0)
        val ramPercent = if (totalRam > 0) usedRam * 100 / totalRam else 0
        val battery = (getSystemService(BATTERY_SERVICE) as BatteryManager)
            .getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
        val refresh = if (android.os.Build.VERSION.SDK_INT >= 30) display?.mode?.refreshRate ?: 0f
            else @Suppress("DEPRECATION") windowManager.defaultDisplay.refreshRate
        val stat = StatFs(filesDir.absolutePath)
        val totalStorage = stat.totalBytes / (1024L * 1024L * 1024L)
        val freeStorage = stat.availableBytes / (1024L * 1024L * 1024L)
        val cores = Runtime.getRuntime().availableProcessors()

        listOf(
            card("Memory usage", "$ramPercent% used", "$usedRam MB used  •  $freeRam MB available  •  $totalRam MB total"),
            card("CPU", "$cores logical cores", "Frequency and governor are controlled by Android and device firmware."),
            card("Battery", if (battery in 0..100) "$battery%" else "Unavailable", "Battery level reported by Android. Charging and temperature depend on device support."),
            card("Display", if (refresh > 0f) String.format(Locale.US, "%.0f Hz", refresh) else "Unavailable", "Current display refresh mode; supported modes depend on your phone."),
            card("Storage", "$freeStorage GB free", "$totalStorage GB total device storage (rounded).")
        ).forEach { content.addView(it, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(9) }) }

        content.addView(label("NOTE", 11f, cyan, true))
        content.addView(label("This screen reads public Android system information only. It does not overclock the CPU, force FPS, kill other apps, or change system performance settings.", 11f, muted))
        val actions = LinearLayout(this).apply { gravity = Gravity.CENTER; setPadding(dp(15), dp(8), dp(15), dp(12)) }
        actions.addView(Button(this).apply {
            text = "REFRESH"; isAllCaps = false
            setOnClickListener { render() }
        }, LinearLayout.LayoutParams(0, dp(48), 1f))
        actions.addView(Button(this).apply {
            text = "BACK"; isAllCaps = false
            setOnClickListener { finish() }
        }, LinearLayout.LayoutParams(0, dp(48), 1f).apply { leftMargin = dp(8) })
        root.addView(actions)
        setContentView(root)
    }
}
