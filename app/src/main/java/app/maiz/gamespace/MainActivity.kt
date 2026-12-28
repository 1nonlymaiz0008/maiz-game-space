package app.maiz.gamespace

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.widget.*

class MainActivity : Activity() {
    private val bg = Color.rgb(8, 12, 25)
    private val panel = Color.rgb(19, 27, 48)
    private val cyan = Color.rgb(0, 229, 255)
    private val prefs by lazy { getSharedPreferences("maiz_settings", MODE_PRIVATE) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg
        buildDashboard()
    }

    private fun buildDashboard() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
            setPadding(dp(18), dp(24), dp(18), dp(16))
        }
        val scroll = ScrollView(this)
        val content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        scroll.addView(content)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))

        content.addView(label("MAIZ GAME SPACE", 25, cyan, true))
        content.addView(label("YOUR GAME. YOUR CONTROL.", 12, Color.LTGRAY, true))
        content.addView(space(18))
        content.addView(card("GAME DASHBOARD", "Quick tools and device information"))
        val info = TextView(this).apply {
            text = "Display refresh rate: ${windowManager.defaultDisplay.refreshRate.toInt()} Hz\nAndroid: ${android.os.Build.VERSION.RELEASE} • Device: ${android.os.Build.MODEL}"
            setTextColor(Color.WHITE); textSize = 13f; setPadding(dp(14), dp(12), dp(14), dp(12))
        }
        content.addView(info)
        content.addView(card("FLOATING GAME PANEL", "Open a movable overlay above supported apps"))
        content.addView(actionButton("ENABLE FLOATING PANEL") { enableOverlay() })
        content.addView(actionButton("STOP FLOATING PANEL") { stopService(Intent(this, OverlayService::class.java)) })
        content.addView(card("SENSITIVITY PRESETS", "These values are saved in MAIZ Game Space. They do not directly change another game's private settings."))
        addSlider(content, "LEFT X", "left_x")
        addSlider(content, "LEFT Y", "left_y")
        addSlider(content, "RIGHT X", "right_x")
        addSlider(content, "RIGHT Y", "right_y")
        addSlider(content, "FULL SCREEN X/Y", "full_xy")
        content.addView(card("DISPLAY MODES", "Actual FPS depends on your screen, Android version and the game."))
        val modes = Spinner(this).apply {
            adapter = ArrayAdapter(this@MainActivity, android.R.layout.simple_spinner_dropdown_item, listOf("Auto (recommended)", "60 FPS target", "90 FPS target", "120 FPS target"))
            setSelection(prefs.getInt("fps_mode", 0))
            setOnItemSelectedListener(object : android.widget.AdapterView.OnItemSelectedListener {
                override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {}
                override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: View?, position: Int, id: Long) {
                    prefs.edit().putInt("fps_mode", position).apply()
                }
            })
        }
        content.addView(modes)
        content.addView(actionButton("CHECK OVERLAY PERMISSION") { requestOverlayPermission() })
        content.addView(card("SHIZUKU STATUS", "Shizuku is not bundled or silently enabled. Install and start Shizuku separately, then grant access only to trusted apps. Integration status: not connected."))
        content.addView(card("TOOLS", "Game library • Lite mode • Game Lab • FPS/temperature monitor • Network ping"))
        content.addView(label("Device metrics and game FPS may be unavailable on some Android devices. No root access is requested.", 12, Color.LTGRAY, false))
        content.addView(space(24))
        setContentView(root)
    }

    private fun addSlider(parent: LinearLayout, title: String, key: String) {
        parent.addView(label(title, 13, Color.WHITE, true))
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        val seek = SeekBar(this).apply {
            max = 100
            progress = prefs.getInt(key, 50)
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(sb: SeekBar?, value: Int, fromUser: Boolean) {
                    if (fromUser) prefs.edit().putInt(key, value).apply()
                }
                override fun onStartTrackingTouch(sb: SeekBar?) {}
                override fun onStopTrackingTouch(sb: SeekBar?) {}
            })
        }
        val value = TextView(this).apply { setTextColor(cyan); text = "${prefs.getInt(key, 50)}" }
        seek.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(sb: SeekBar?, v: Int, fromUser: Boolean) {
                value.text = v.toString()
                if (fromUser) prefs.edit().putInt(key, v).apply()
            }
            override fun onStartTrackingTouch(sb: SeekBar?) {}
            override fun onStopTrackingTouch(sb: SeekBar?) {}
        })
        row.addView(seek, LinearLayout.LayoutParams(0, dp(44), 1f))
        row.addView(value)
        parent.addView(row)
    }

    private fun enableOverlay() {
        if (!Settings.canDrawOverlays(this)) { requestOverlayPermission(); return }
        startForegroundService(Intent(this, OverlayService::class.java))
        Toast.makeText(this, "Floating panel enabled", Toast.LENGTH_SHORT).show()
    }

    private fun requestOverlayPermission() {
        if (!Settings.canDrawOverlays(this)) {
            startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
        } else Toast.makeText(this, "Overlay permission already granted", Toast.LENGTH_SHORT).show()
    }

    private fun card(title: String, description: String): View {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; setPadding(dp(14), dp(14), dp(14), dp(14))
            setBackgroundColor(panel)
        }
        box.addView(label(title, 15, cyan, true))
        box.addView(label(description, 12, Color.LTGRAY, false))
        val lp = LinearLayout.LayoutParams(-1, -2); lp.setMargins(0, dp(10), 0, dp(5))
        box.layoutParams = lp
        return box
    }

    private fun actionButton(text: String, action: () -> Unit) = Button(this).apply {
        this.text = text; setTextColor(Color.BLACK); setBackgroundColor(cyan); textSize = 12f
        setOnClickListener { action() }
    }
    private fun label(text: String, size: Int, color: Int, bold: Boolean) = TextView(this).apply {
        this.text = text; textSize = size.toFloat(); setTextColor(color)
        if (bold) setTypeface(null, android.graphics.Typeface.BOLD)
        setPadding(0, dp(4), 0, dp(4))
    }
    private fun space(h: Int) = View(this).apply { layoutParams = LinearLayout.LayoutParams(1, dp(h)) }
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
}
