package com.maiz.gamespace
import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.*
class MainActivity : Activity() {
 private val prefs by lazy { getSharedPreferences("presets", MODE_PRIVATE) }
 override fun onCreate(savedInstanceState: Bundle?) {
  super.onCreate(savedInstanceState)
  val root=LinearLayout(this).apply { orientation=1; setPadding(24,28,24,24); setBackgroundColor(0xFF090D18.toInt()) }
  fun heading(s:String,n:Float=18f)=TextView(this).apply { text=s; textSize=n; setTextColor(0xFFEAF7FF.toInt()); setPadding(0,10,0,8) }
  root.addView(heading("MAIZ GAME SPACE",26f)); root.addView(heading("Gaming companion • Local presets",14f))
  listOf("Left X","Left Y","Right X","Right Y","Full Screen X","Full Screen Y").forEach { key ->
   root.addView(heading("$key sensitivity",14f))
   root.addView(SeekBar(this).apply { max=200; progress=prefs.getInt(key,50); setOnSeekBarChangeListener(object:SeekBar.OnSeekBarChangeListener {
    override fun onProgressChanged(s:SeekBar?,v:Int,u:Boolean) { if(u) prefs.edit().putInt(key,v).apply() }
    override fun onStartTrackingTouch(s:SeekBar?) {}; override fun onStopTrackingTouch(s:SeekBar?) {}
   }) })
  }
  root.addView(Button(this).apply { text="Enable Floating Panel"; setOnClickListener {
   if(!Settings.canDrawOverlays(this@MainActivity)) startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,Uri.parse("package:$packageName")))
   else startService(Intent(this@MainActivity,OverlayService::class.java))
  }})
  root.addView(heading("Presets are stored locally. Android games control their own sensitivity and FPS limits. 120 FPS cannot be force-enabled on unsupported devices or games.",13f))
  setContentView(ScrollView(this).apply { addView(root) })
 }
}
