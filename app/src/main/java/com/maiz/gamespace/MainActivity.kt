package com.maiz.gamespace

import android.app.*
import android.content.*
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.*
import android.provider.Settings
import android.view.*
import android.widget.*
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : Activity() {
    private val prefs by lazy { getSharedPreferences("maiz_settings", MODE_PRIVATE) }
    private lateinit var root: LinearLayout
    private lateinit var content: LinearLayout
    private var activeTab = "HOME"
    private val bg = Color.rgb(7, 11, 22)
    private val panel = Color.rgb(17, 25, 43)
    private val cyan = Color.rgb(0, 220, 255)
    private val white = Color.rgb(237, 245, 255)
    private val muted = Color.rgb(145, 164, 190)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg
        buildShell()
        showTab("HOME")
    }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
    private fun cardBg(): GradientDrawable = GradientDrawable().apply {
        setColor(panel); cornerRadius = dp(18).toFloat()
        setStroke(dp(1), Color.rgb(35, 57, 82))
    }
    private fun text(s: String, size: Float = 14f, color: Int = white, bold: Boolean = false): TextView =
        TextView(this).apply { text=s; textSize=size; setTextColor(color); if(bold) typeface=Typeface.DEFAULT_BOLD; setPadding(0, dp(3), 0, dp(3)) }
    private fun button(label: String, action: () -> Unit): Button = Button(this).apply {
        text=label; isAllCaps=false; setTextColor(white); background=GradientDrawable().apply {
            setColor(Color.rgb(25, 49, 76)); cornerRadius=dp(13).toFloat(); setStroke(dp(1), cyan)
        }; setOnClickListener { action() }
    }
    private fun buildShell() {
        root = LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setBackgroundColor(bg) }
        val header = LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setPadding(dp(20), dp(18), dp(20), dp(10)) }
        header.addView(text("MAIZ  /  GAME SPACE", 22f, cyan, true))
        header.addView(text("LEVEL UP YOUR GAME", 10f, muted, true))
        root.addView(header)
        content = LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setPadding(dp(16), dp(8), dp(16), dp(20)) }
        root.addView(ScrollView(this).apply { addView(content) }, LinearLayout.LayoutParams(-1,0,1f))
        val nav = LinearLayout(this).apply { setPadding(dp(5),dp(6),dp(5),dp(6)); setBackgroundColor(Color.rgb(12,18,31)) }
        listOf("HOME","GAMES","SENSI","TOOLS","SETTINGS").forEach { tab ->
            nav.addView(TextView(this).apply {
                text=tab; textSize=10f; gravity=Gravity.CENTER; setTextColor(if(tab==activeTab) cyan else muted)
                setPadding(dp(5),dp(14),dp(5),dp(14)); setOnClickListener { showTab(tab) }
            }, LinearLayout.LayoutParams(0, -2, 1f))
        }
        root.addView(nav)
        setContentView(root)
    }
    private fun section(title: String, subtitle: String? = null) {
        content.addView(text(title,18f,white,true).apply { setPadding(0,dp(16),0,dp(3)) })
        if(subtitle!=null) content.addView(text(subtitle,12f,muted))
    }
    private fun card(title: String, detail: String, actionLabel: String? = null, action: (() -> Unit)? = null) {
        val box=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setPadding(dp(15),dp(12),dp(15),dp(12)); background=cardBg() }
        box.addView(text(title,15f,cyan,true)); box.addView(text(detail,12f,muted))
        if(actionLabel!=null && action!=null) box.addView(button(actionLabel,action), LinearLayout.LayoutParams(-1,-2).apply { topMargin=dp(8) })
        content.addView(box, LinearLayout.LayoutParams(-1,-2).apply { bottomMargin=dp(10) })
    }
    private fun showTab(tab: String) {
        activeTab=tab; content.removeAllViews()
        when(tab) {
            "HOME" -> home()
            "GAMES" -> games()
            "SENSI" -> sensitivity()
            "TOOLS" -> tools()
            else -> settings()
        }
        buildNavSelection()
    }
    private fun buildNavSelection() {
        val nav = root.getChildAt(2) as? LinearLayout ?: return
        for(i in 0 until nav.childCount) (nav.getChildAt(i) as TextView).setTextColor(if((nav.getChildAt(i) as TextView).text.toString()==activeTab) cyan else muted)
    }
    private fun home() {
        val hour=Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        val greet=if(hour<12) "GOOD MORNING" else if(hour<18) "GOOD AFTERNOON" else "GOOD EVENING"
        section(greet, SimpleDateFormat("EEE, dd MMM yyyy",Locale.getDefault()).format(Date()))
        card("MAIZ GAME SPACE", "Your gaming command center • Version 2.0 concept")
        val mem=ActivityManager.MemoryInfo(); (getSystemService(ACTIVITY_SERVICE) as ActivityManager).getMemoryInfo(mem)
        val used=(mem.totalMem-mem.availMem)/1024/1024
        val battery=if(Build.VERSION.SDK_INT>=21) (getSystemService(BATTERY_SERVICE) as BatteryManager).getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY) else -1
        val hz=if(Build.VERSION.SDK_INT>=23) windowManager.defaultDisplay.refreshRate.toInt() else 0
        card("DEVICE SNAPSHOT", "RAM in use: ${used} MB  •  Battery: ${if(battery>=0) "$battery%" else "N/A"}  •  Display: ${if(hz>0) "$hz Hz" else "N/A"}")
        section("QUICK LAUNCH")
        card("GAME LIBRARY", "Find and launch games installed on this device.", "OPEN GAMES") { showTab("GAMES") }
        card("SENSITIVITY STUDIO", "Six-axis local presets, profiles and quick reset.", "TUNE SENSITIVITY") { showTab("SENSI") }
        card("FLOATING GAME PANEL", "Movable overlay with quick shortcuts while gaming.", "ENABLE FLOATING PANEL") { enableOverlay() }
        section("GAMING TOOLS")
        card("GAME MODE", "Keep your selected play profile and preferences in one place.", "OPEN TOOLS") { showTab("TOOLS") }
        card("IMPORTANT", "MAIZ can organize presets and show device information. It cannot secretly change another game's sensitivity, bypass anti-cheat, force unsupported FPS, or cool hardware.")
    }
    private fun games() {
        section("MY GAME LIBRARY","Installed launchable apps on this device")
        val query=EditText(this).apply { hint="Search installed games"; setHintTextColor(muted); setTextColor(white); setSingleLine(); setPadding(dp(12),dp(12),dp(12),dp(12)); background=cardBg() }
        content.addView(query, LinearLayout.LayoutParams(-1,-2).apply { bottomMargin=dp(10) })
        val list=LinearLayout(this).apply { orientation=1 }
        content.addView(list)
        fun load(filter:String) {
            list.removeAllViews()
            val intent=Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
            val apps=packageManager.queryIntentActivities(intent,0).filter { it.loadLabel(packageManager).toString().contains(filter,true) }.sortedBy { it.loadLabel(packageManager).toString().lowercase() }
            if(apps.isEmpty()) list.addView(text("No matching launchable apps found.",13f,muted))
            apps.forEach { info ->
                val name=info.loadLabel(packageManager).toString()
                val row=LinearLayout(this).apply { orientation=LinearLayout.HORIZONTAL; gravity=Gravity.CENTER_VERTICAL; setPadding(dp(12),dp(9),dp(8),dp(9)); background=cardBg() }
                row.addView(ImageView(this).apply { setImageDrawable(info.loadIcon(packageManager)) }, LinearLayout.LayoutParams(dp(38),dp(38)))
                row.addView(text(name,14f,white,true), LinearLayout.LayoutParams(0,-2,1f).apply { leftMargin=dp(10) })
                row.addView(button("PLAY") { packageManager.getLaunchIntentForPackage(info.activityInfo.packageName)?.let { startActivity(it) } })
                list.addView(row,LinearLayout.LayoutParams(-1,-2).apply { bottomMargin=dp(8) })
            }
        }
        load("")
        query.addTextChangedListener(object: android.text.TextWatcher {
            override fun beforeTextChanged(s:CharSequence?,start:Int,count:Int,after:Int){}
            override fun onTextChanged(s:CharSequence?,start:Int,before:Int,count:Int){load(s?.toString()?: "")}
            override fun afterTextChanged(s:android.text.Editable?){}
        })
        card("TIP","Use PLAY to launch an installed app. Android may hide some apps from third-party launchers.")
    }
    private fun sensitivity() {
        section("SENSITIVITY STUDIO","Save personal values as local presets")
        val axes=listOf("Left X","Left Y","Right X","Right Y","Full Screen X","Full Screen Y")
        axes.forEach { key ->
            val row=LinearLayout(this).apply { orientation=1; setPadding(dp(13),dp(9),dp(13),dp(9)); background=cardBg() }
            val label=text("$key  •  ${prefs.getInt(key,50)}",14f,white,true); row.addView(label)
            row.addView(SeekBar(this).apply {
                max=300; progress=prefs.getInt(key,50).coerceIn(0,300)
                setOnSeekBarChangeListener(object:SeekBar.OnSeekBarChangeListener {
                    override fun onProgressChanged(seek:SeekBar?,v:Int,from:Boolean){label.text="$key  •  $v"; if(from) prefs.edit().putInt(key,v).apply()}
                    override fun onStartTrackingTouch(seek:SeekBar?){}
                    override fun onStopTrackingTouch(seek:SeekBar?){}
                })
            })
            content.addView(row,LinearLayout.LayoutParams(-1,-2).apply { bottomMargin=dp(8) })
        }
        section("PRESETS")
        val profiles=listOf("Balanced","Rush","Sniper","Drag Headshot","Low Recoil","Custom")
        profiles.forEach { p -> content.addView(button("APPLY $p") { applyPreset(p); showTab("SENSI") },LinearLayout.LayoutParams(-1,-2).apply { bottomMargin=dp(6) }) }
        content.addView(button("RESET ALL VALUES") { axes.forEach { prefs.edit().putInt(it,50).apply() }; showTab("SENSI") })
        card("REALITY CHECK","These values are saved inside MAIZ only. Android apps cannot directly write sensitivity into Free Fire or another game's private settings without supported game APIs.")
    }
    private fun applyPreset(name:String) {
        val base=when(name){"Rush"->210;"Sniper"->125;"Drag Headshot"->245;"Low Recoil"->175;"Balanced"->150;else->50}
        listOf("Left X","Left Y","Right X","Right Y","Full Screen X","Full Screen Y").forEachIndexed { i,k -> prefs.edit().putInt(k,(base+i*7).coerceAtMost(300)).apply() }
        prefs.edit().putString("profile",name).apply()
    }
    private fun tools() {
        section("GAME TOOLS","Local utilities and device-aware shortcuts")
        val toggles=listOf("Gaming Focus","Touch HUD","Crosshair Guide","Quick Screenshot Reminder","Network Check Reminder","Battery Saver Reminder","Low Brightness Reminder","Night Gaming Filter Reminder","Do Not Disturb Shortcut","Auto-Rotate Lock Reminder","One-Hand Mode Reminder","Sound Profile Reminder","Screen Recording Shortcut","Voice Chat Checklist","Ping Log","Session Timer","Break Reminder","Temperature Log","FPS Notes","Refresh Rate Notes","Aim Practice Timer","Training Checklist","HUD Layout Notes","Sensitivity Backup","Profile Backup","Game Launch Counter","Daily Streak Tracker","Win/Loss Notes","Custom Reticle Notes","Audio Balance Notes","Mic Check","Storage Check","RAM Snapshot","Battery Snapshot","Display Snapshot","Wi-Fi Status","Mobile Data Status","Airplane Mode Reminder","Bluetooth Audio Reminder","Headset Check","Notification Checklist","Screenshot Gallery Shortcut","Video Gallery Shortcut","Game Update Reminder","Storage Cleanup Guide","Background App Guide","Performance Tips","Thermal Safety Tips","Network Tips","Privacy Checklist","Anti-Cheat Safety Guide")
        toggles.forEach { name ->
            val row=LinearLayout(this).apply { orientation=LinearLayout.HORIZONTAL; gravity=Gravity.CENTER_VERTICAL; setPadding(dp(12),dp(8),dp(8),dp(8)); background=cardBg() }
            row.addView(text(name,13f,white),LinearLayout.LayoutParams(0,-2,1f))
            val sw=Switch(this).apply { isChecked=prefs.getBoolean("tool_$name",false); setOnCheckedChangeListener { _,v -> prefs.edit().putBoolean("tool_$name",v).apply() } }
            row.addView(sw); content.addView(row,LinearLayout.LayoutParams(-1,-2).apply { bottomMargin=dp(6) })
        }
        card("SESSION TIMER","Start a 30-minute play session timer.", "START 30 MIN") {
            val end=System.currentTimeMillis()+30*60*1000L
            prefs.edit().putLong("session_end",end).apply()
            Toast.makeText(this,"30-minute session started",Toast.LENGTH_SHORT).show()
        }
        card("DEVICE INFO","Open Android's built-in app and battery settings.", "APP SETTINGS") { startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$packageName"))) }
        card("NOTE","This build provides local trackers, checklists and shortcuts. System-level blocking, real-time FPS injection, thermal control and game memory modification are not available through ordinary Android permissions.")
    }
    private fun settings() {
        section("SETTINGS","Customize your MAIZ experience")
        card("ACTIVE PROFILE",prefs.getString("profile","Balanced") ?: "Balanced")
        card("FLOATING PANEL","Allow MAIZ to appear over other apps.", "CONFIGURE OVERLAY") { enableOverlay() }
        card("RESET PREFERENCES","Clear saved sliders, toggles and local profile.", "RESET APP DATA") {
            prefs.edit().clear().apply(); Toast.makeText(this,"Local preferences reset",Toast.LENGTH_SHORT).show(); showTab("SETTINGS")
        }
        card("ABOUT MAIZ","MAIZ Game Space • Android companion • Original independent design")
        card("PRIVACY","Your sensitivity values and tool toggles are stored locally using Android SharedPreferences. No account or cloud sync is included in this build.")
    }
    private fun enableOverlay() {
        if(!Settings.canDrawOverlays(this)) {
            startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,Uri.parse("package:$packageName")))
            Toast.makeText(this,"Allow Display over other apps, then tap Enable again.",Toast.LENGTH_LONG).show()
        } else {
            if(Build.VERSION.SDK_INT>=26) startForegroundService(Intent(this,OverlayService::class.java))
            else startService(Intent(this,OverlayService::class.java))
            Toast.makeText(this,"Floating panel started",Toast.LENGTH_SHORT).show()
        }
    }
}
