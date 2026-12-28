package com.maiz.gamespace

import android.app.*
import android.content.*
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
 private lateinit var root:LinearLayout
 private lateinit var body:LinearLayout
 private lateinit var nav:LinearLayout
 private var tab="HOME"
 private val bg=Color.rgb(5,8,20); private val card=Color.rgb(16,25,46)
 private val purple=Color.rgb(150,65,255); private val cyan=Color.rgb(40,220,255)
 private val white=Color.rgb(244,247,255); private val muted=Color.rgb(145,163,190)
 private val axes=listOf("Left X","Left Y","Right X","Right Y","Full Screen X","Full Screen Y")
 private fun dp(v:Int)=(v*resources.displayMetrics.density).toInt()
 private fun shape(c:Int,stroke:Int=Color.TRANSPARENT)=GradientDrawable().apply{setColor(c);cornerRadius=dp(17).toFloat();if(stroke!=Color.TRANSPARENT)setStroke(dp(1),stroke)}
 private fun txt(s:String,n:Float=13f,c:Int=white,b:Boolean=false)=TextView(this).apply{text=s;textSize=n;setTextColor(c);if(b)typeface=Typeface.DEFAULT_BOLD;setPadding(0,dp(2),0,dp(2))}
 private fun btn(s:String,primary:Boolean=false,click:()->Unit)=TextView(this).apply{text=s;gravity=Gravity.CENTER;textSize=12f;typeface=Typeface.DEFAULT_BOLD;setTextColor(white);setPadding(dp(14),dp(12),dp(14),dp(12));background=shape(if(primary)Color.rgb(75,35,170) else Color.rgb(24,40,68),if(primary)purple else Color.rgb(49,69,105));setOnClickListener{click()}}
 override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);window.statusBarColor=bg;window.navigationBarColor=bg;build();show("HOME")}
 private fun build(){
  root=LinearLayout(this).apply{orientation=1;setBackgroundColor(bg)}
  val head=LinearLayout(this).apply{orientation=1;setPadding(dp(19),dp(16),dp(19),dp(9))}
  head.addView(txt("♛  MAIZ GAME SPACE",22f,cyan,true));head.addView(txt("GAMING PERFORMANCE COMPANION",9f,muted,true));root.addView(head)
  body=LinearLayout(this).apply{orientation=1;setPadding(dp(15),dp(6),dp(15),dp(20))}
  root.addView(ScrollView(this).apply{addView(body)},LinearLayout.LayoutParams(-1,0,1f))
  nav=LinearLayout(this).apply{background=shape(Color.rgb(10,16,31));gravity=Gravity.CENTER}
  listOf("HOME","GAMES","SENSI","TOOLS","SETTINGS").forEach{t->nav.addView(txt(t,10f,muted,true).apply{gravity=Gravity.CENTER;setPadding(dp(5),dp(15),dp(5),dp(15));setOnClickListener{show(t)}},LinearLayout.LayoutParams(0,-2,1f))}
  root.addView(nav,LinearLayout.LayoutParams(-1,-2).apply{leftMargin=dp(9);rightMargin=dp(9);bottomMargin=dp(8)});setContentView(root)
 }
 private fun show(t:String){tab=t;body.removeAllViews();when(t){"HOME"->home();"GAMES"->games();"SENSI"->sensitivity();"TOOLS"->tools();else->settings()};for(i in 0 until nav.childCount) (nav.getChildAt(i) as TextView).setTextColor(if(listOf("HOME","GAMES","SENSI","TOOLS","SETTINGS")[i]==t)cyan else muted)}
 private fun heading(s:String,sub:String?=null){body.addView(txt(s,19f,white,true).apply{setPadding(0,dp(13),0,dp(3))});if(sub!=null)body.addView(txt(sub,11f,muted))}
 private fun panel(title:String,desc:String,action:String?=null,primary:Boolean=false,go:(()->Unit)?=null){
  val box=LinearLayout(this).apply{orientation=1;setPadding(dp(13),dp(11),dp(13),dp(11));background=shape(card,Color.rgb(42,60,94))}
  box.addView(txt(title,14f,cyan,true));box.addView(txt(desc,11f,muted))
  if(action!=null&&go!=null)box.addView(btn(action,primary,go),LinearLayout.LayoutParams(-1,-2).apply{topMargin=dp(9)})
  body.addView(box,LinearLayout.LayoutParams(-1,-2).apply{bottomMargin=dp(8)})
 }
 private fun home(){
  val h=Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
  heading(if(h<12)"GOOD MORNING, PLAYER" else if(h<18)"GOOD AFTERNOON, PLAYER" else "GOOD EVENING, PLAYER",SimpleDateFormat("EEE, dd MMM yyyy",Locale.getDefault()).format(Date()))
  val hero=LinearLayout(this).apply{orientation=1;gravity=Gravity.CENTER;setPadding(dp(16),dp(23),dp(16),dp(20));background=GradientDrawable(GradientDrawable.Orientation.TL_BR,intArrayOf(Color.rgb(71,24,140),Color.rgb(12,57,103),bg)).apply{cornerRadius=dp(22).toFloat();setStroke(dp(1),purple)}}
  hero.addView(txt("♛",34f,Color.YELLOW,true));hero.addView(txt("MAIZ",30f,white,true));hero.addView(txt("GAME SPACE",16f,cyan,true));hero.addView(txt("YOUR MATCH. YOUR CONTROL.",10f,white,true));hero.addView(btn("▶  OPEN GAME LIBRARY",true){show("GAMES")},LinearLayout.LayoutParams(-1,-2).apply{topMargin=dp(15)})
  body.addView(hero,LinearLayout.LayoutParams(-1,-2).apply{bottomMargin=dp(10)})
  val mi=ActivityManager.MemoryInfo();(getSystemService(ACTIVITY_SERVICE) as ActivityManager).getMemoryInfo(mi)
  val battery=(getSystemService(BATTERY_SERVICE) as BatteryManager).getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
  val hz=if(Build.VERSION.SDK_INT>=23)windowManager.defaultDisplay.refreshRate.toInt() else 0
  panel("DEVICE SNAPSHOT","RAM available: ${mi.availMem/1024/1024} MB  •  Battery: ${if(battery>=0)"$battery%" else "N/A"}  •  Display: ${if(hz>0)"$hz Hz" else "N/A"}")
  heading("QUICK ACCESS","Your gaming tools in one place")
  panel("🎮  GAME LIBRARY","Add installed games, pin favorites and launch them.","OPEN LIBRARY",true){show("GAMES")}
  panel("🎯  SENSITIVITY STUDIO","Six axis sliders and saved local presets.","TUNE SENSITIVITY"){show("SENSI")}
  panel("⚡  FLOATING GAME PANEL","Movable overlay with quick controls and sensitivity references.","ENABLE PANEL",true){enableOverlay()}
  panel("🏹  DRAG HEADSHOT TRAINER","Standalone aim and drag practice mini-game.","START PRACTICE"){startActivity(Intent(this,AimTrainerActivity::class.java))}
  panel("FAIR PLAY NOTICE","MAIZ cannot inject into Free Fire, auto-headshot, remove game recoil or force unsupported FPS.")
 }
 private fun games(){
  heading("MY GAME LIBRARY","Choose launchable apps installed on your phone")
  val intent=Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
  val apps=packageManager.queryIntentActivities(intent,0).distinctBy{it.activityInfo.packageName}.sortedBy{it.loadLabel(packageManager).toString().lowercase()}
  val pinned=prefs.getStringSet("pinned_games",emptySet())?.toMutableSet()?:mutableSetOf()
  body.addView(btn("+  ADD GAME",true){
   val a=apps.toTypedArray();val names=a.map{it.loadLabel(packageManager).toString()}.toTypedArray();val checks=BooleanArray(a.size){pinned.contains(a[it].activityInfo.packageName)}
   AlertDialog.Builder(this).setTitle("Select games").setMultiChoiceItems(names,checks){_,i,on->val p=a[i].activityInfo.packageName;if(on)pinned.add(p)else pinned.remove(p)}
    .setPositiveButton("SAVE"){_,_->prefs.edit().putStringSet("pinned_games",pinned.toSet()).apply();show("GAMES")}.setNegativeButton("CANCEL",null).show()
  },LinearLayout.LayoutParams(-1,-2).apply{bottomMargin=dp(9)})
  val search=EditText(this).apply{hint="Search installed apps";setTextColor(white);setHintTextColor(muted);setSingleLine();background=shape(Color.rgb(20,30,52));setPadding(dp(12),dp(10),dp(12),dp(10))}
  body.addView(search);val list=LinearLayout(this).apply{orientation=1};body.addView(list)
  fun render(q:String){list.removeAllViews();val found=apps.filter{it.loadLabel(packageManager).toString().contains(q,true)}.sortedByDescending{pinned.contains(it.activityInfo.packageName)}
   if(found.isEmpty())list.addView(txt("No matching apps.",12f,muted))
   found.forEach{info->val pkg=info.activityInfo.packageName;val row=LinearLayout(this).apply{gravity=Gravity.CENTER_VERTICAL;setPadding(dp(8),dp(8),dp(6),dp(8));background=shape(card)}
    row.addView(ImageView(this).apply{setImageDrawable(info.loadIcon(packageManager))},LinearLayout.LayoutParams(dp(36),dp(36)))
    row.addView(txt(info.loadLabel(packageManager).toString(),12f,white,true),LinearLayout.LayoutParams(0,-2,1f).apply{leftMargin=dp(8)})
    row.addView(btn(if(pinned.contains(pkg))"★" else "＋"){if(pinned.contains(pkg))pinned.remove(pkg)else pinned.add(pkg);prefs.edit().putStringSet("pinned_games",pinned.toSet()).apply();render(search.text.toString())})
    row.addView(btn("PLAY",true){packageManager.getLaunchIntentForPackage(pkg)?.let{startActivity(it)}?:toast("Cannot launch app")})
    list.addView(row,LinearLayout.LayoutParams(-1,-2).apply{bottomMargin=dp(6)})
   }
  }
  search.addTextChangedListener(object:android.text.TextWatcher{override fun beforeTextChanged(s:CharSequence?,a:Int,c:Int,d:Int){};override fun onTextChanged(s:CharSequence?,a:Int,b:Int,c:Int){render(s?.toString()?: "")};override fun afterTextChanged(s:android.text.Editable?){}})
  render("");panel("LIBRARY INFO","ADD GAME lets you select apps. PLAY launches the chosen app. Android may hide some launcher entries.")
 }
 private fun sensitivity(){
  heading("SENSITIVITY STUDIO","Adjust and save your own practice references")
  panel("ACTIVE PROFILE",prefs.getString("profile","Balanced")?:"Balanced")
  axes.forEach{k->val row=LinearLayout(this).apply{orientation=1;setPadding(dp(12),dp(8),dp(12),dp(8));background=shape(card)}
   val value=txt("$k   ${prefs.getInt(k,150)}",12f,white,true);row.addView(value)
   row.addView(SeekBar(this).apply{max=300;progress=prefs.getInt(k,150).coerceIn(0,300);progressTintList=android.content.res.ColorStateList.valueOf(purple);thumbTintList=android.content.res.ColorStateList.valueOf(cyan)
    setOnSeekBarChangeListener(object:SeekBar.OnSeekBarChangeListener{override fun onProgressChanged(s:SeekBar?,v:Int,from:Boolean){value.text="$k   $v";if(from)prefs.edit().putInt(k,v).apply()};override fun onStartTrackingTouch(s:SeekBar?){};override fun onStopTrackingTouch(s:SeekBar?){}})
   });body.addView(row,LinearLayout.LayoutParams(-1,-2).apply{bottomMargin=dp(6)})
  }
  heading("QUICK PRESETS")
  listOf("Balanced","Rush","Sniper","Drag Headshot","Low Recoil","Custom").forEach{p->body.addView(btn("✦  APPLY $p",p=="Drag Headshot"){applyPreset(p);show("SENSI")},LinearLayout.LayoutParams(-1,-2).apply{bottomMargin=dp(6)})}
  body.addView(btn("SAVE PROFILE NAME"){val input=EditText(this);AlertDialog.Builder(this).setTitle("Profile name").setView(input).setPositiveButton("SAVE"){_,_->val n=input.text.toString().trim().take(24);if(n.isNotEmpty()){prefs.edit().putString("profile",n).apply();toast("Profile saved")}}.setNegativeButton("CANCEL",null).show()})
  panel("IMPORTANT","These values are stored in MAIZ only. They do not change Free Fire sensitivity or recoil automatically.")
 }
 private fun applyPreset(p:String){val base=when(p){"Rush"->210;"Sniper"->125;"Drag Headshot"->245;"Low Recoil"->175;"Balanced"->150;else->prefs.getInt("Left X",150)};axes.forEachIndexed{i,k->prefs.edit().putInt(k,(base+i*5).coerceIn(0,300)).apply()};prefs.edit().putString("profile",p).apply()}
 private fun tools(){
  heading("GAME TOOLS","Training and device shortcuts")
  panel("🏹  AIM & DRAG TRAINER","Timed target practice with score and hit-rate feedback.","START TRAINING",true){startActivity(Intent(this,AimTrainerActivity::class.java))}
  panel("🎯  FLOATING CROSSHAIR GUIDE","Open the floating panel for a visual practice reference.","ENABLE FLOATING PANEL"){enableOverlay()}
  panel("⏱  SESSION TIMER","Start a 20-minute practice reminder.","START 20 MIN"){prefs.edit().putLong("session_end",System.currentTimeMillis()+1200000L).apply();toast("20 minute session started")}
  panel("📶  NETWORK SETTINGS","Open Android Wi-Fi settings to inspect your connection.","OPEN WIFI SETTINGS"){startActivity(Intent(Settings.ACTION_WIFI_SETTINGS))}
  panel("🔋  BATTERY CARE","Open system battery saver settings.","BATTERY SETTINGS"){try{startActivity(Intent(Settings.ACTION_BATTERY_SAVER_SETTINGS))}catch(e:Exception){toast("Unavailable")}}
  panel("📊  DEVICE MONITOR","Inspect RAM, CPU cores, battery, display refresh and storage.","OPEN MONITOR",true){startActivity(Intent(this,DeviceMonitorActivity::class.java))}
  panel("FAIR PLAY TOOLS","No auto-aim, recoil scripts, game memory edits, macros or anti-cheat bypass.")
 }
 private fun settings(){
  heading("SETTINGS","Configure your MAIZ companion")
  panel("FLOATING PANEL","Allow MAIZ to show movable controls above other apps.","OVERLAY PERMISSION",true){enableOverlay()}
  panel("ABOUT","MAIZ Game Space • local-first Android gaming companion")
  panel("PRIVACY","Pinned apps and sensitivity profiles are stored locally. No account or cloud sync is included.")
  panel("RESET LOCAL DATA","Clear profiles, pinned games and saved settings.","RESET DATA"){AlertDialog.Builder(this).setTitle("Reset app data?").setMessage("This clears all local MAIZ preferences.").setNegativeButton("CANCEL",null).setPositiveButton("RESET"){_,_->prefs.edit().clear().apply();show("SETTINGS")}.show()}
 }
 private fun enableOverlay(){if(!Settings.canDrawOverlays(this)){startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,Uri.parse("package:$packageName")));toast("Allow Display over other apps, then return to MAIZ")}else try{if(Build.VERSION.SDK_INT>=26)startForegroundService(Intent(this,OverlayService::class.java))else startService(Intent(this,OverlayService::class.java));toast("Floating panel started")}catch(e:Exception){toast("Panel could not start")}}
 private fun toast(s:String)=Toast.makeText(this,s,Toast.LENGTH_SHORT).show()
}
