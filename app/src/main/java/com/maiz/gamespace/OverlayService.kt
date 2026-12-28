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

class OverlayService:Service(){
 private var wm:WindowManager?=null;private var root:View?=null;private var expanded=true
 private lateinit var params:WindowManager.LayoutParams
 private val prefs by lazy{getSharedPreferences("maiz_settings",MODE_PRIVATE)}
 private fun dp(v:Int)=(v*resources.displayMetrics.density).toInt()
 private fun label(s:String)=TextView(this).apply{text=s;textSize=12f;setTextColor(Color.WHITE);setPadding(0,dp(4),0,dp(4))}
 override fun onCreate(){super.onCreate();wm=getSystemService(WINDOW_SERVICE) as WindowManager
  if(Build.VERSION.SDK_INT>=26){val ch=NotificationChannel("maiz_overlay","MAIZ Floating Panel",NotificationManager.IMPORTANCE_LOW);(getSystemService(NOTIFICATION_SERVICE) as NotificationManager).createNotificationChannel(ch);startForeground(4102,Notification.Builder(this,"maiz_overlay").setContentTitle("MAIZ Game Space").setContentText("Floating shortcuts active").setSmallIcon(android.R.drawable.ic_menu_view).build())};showPanel()
 }
 private fun showPanel(){
  val box=LinearLayout(this).apply{orientation=1;setPadding(dp(12),dp(9),dp(12),dp(10));background=GradientDrawable().apply{setColor(0xF00B1224.toInt());cornerRadius=dp(18).toFloat();setStroke(dp(1),0xFF9B4DFF.toInt())}}
  val body=LinearLayout(this).apply{orientation=1}\n  val head=LinearLayout(this).apply{gravity=Gravity.CENTER_VERTICAL}
  head.addView(label("♛  MAIZ GAME SPACE").apply{setTextColor(0xFF45E5FF.toInt());typeface=Typeface.DEFAULT_BOLD},LinearLayout.LayoutParams(0,-2,1f))
  val fold=label("−");head.addView(fold);fold.setOnClickListener{expanded=!expanded;body.visibility=if(expanded)View.VISIBLE else View.GONE}
  val close=label("×");head.addView(close);close.setPadding(dp(10),dp(4),0,dp(4));close.setOnClickListener{stopSelf()}
  box.addView(head)
  val body=LinearLayout(this).apply{orientation=1}
  body.addView(label("PROFILE  •  ${prefs.getString("profile","Balanced")}"))
  listOf("Left X","Left Y","Right X","Right Y").forEach{k->
   val row=LinearLayout(this).apply{orientation=1};val v=label("$k  •  ${prefs.getInt(k,150)}");row.addView(v)
   row.addView(SeekBar(this).apply{max=300;progress=prefs.getInt(k,150).coerceIn(0,300);progressTintList=android.content.res.ColorStateList.valueOf(0xFF9B4DFF.toInt());thumbTintList=android.content.res.ColorStateList.valueOf(0xFF45E5FF.toInt());setOnSeekBarChangeListener(object:SeekBar.OnSeekBarChangeListener{override fun onProgressChanged(s:SeekBar?,n:Int,from:Boolean){if(from){prefs.edit().putInt(k,n).apply();v.text="$k  •  $n"}};override fun onStartTrackingTouch(s:SeekBar?){};override fun onStopTrackingTouch(s:SeekBar?){}})});body.addView(row)
  }
  val actions=LinearLayout(this).apply{orientation=0}
  actions.addView(Button(this).apply{text="OPEN APP";isAllCaps=false;setOnClickListener{packageManager.getLaunchIntentForPackage(packageName)?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)?.let{startActivity(it)}}},LinearLayout.LayoutParams(0,-2,1f))
  actions.addView(Button(this).apply{text="TRAIN";isAllCaps=false;setOnClickListener{startActivity(Intent(this@OverlayService,AimTrainerActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))}},LinearLayout.LayoutParams(0,-2,1f))
  body.addView(actions);box.addView(body)
  val type=if(Build.VERSION.SDK_INT>=26)WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY else WindowManager.LayoutParams.TYPE_PHONE
  params=WindowManager.LayoutParams(-2,-2,type,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,PixelFormat.TRANSLUCENT).apply{gravity=Gravity.TOP or Gravity.END;x=dp(12);y=dp(150)}
  head.setOnTouchListener(object:View.OnTouchListener{var sx=0f;var sy=0f;var ox=0;var oy=0;override fun onTouch(v:View,e:MotionEvent):Boolean{when(e.action){MotionEvent.ACTION_DOWN->{sx=e.rawX;sy=e.rawY;ox=params.x;oy=params.y;return false};MotionEvent.ACTION_MOVE->{params.x=ox-(e.rawX-sx).toInt();params.y=oy+(e.rawY-sy).toInt();try{wm?.updateViewLayout(box,params)}catch(_:Exception){};return true}};return false}})
  root=box;try{wm?.addView(box,params)}catch(e:Exception){stopSelf()}
 }
 override fun onDestroy(){root?.let{try{wm?.removeView(it)}catch(_:Exception){}};root=null;super.onDestroy()}
 override fun onBind(intent:Intent?):IBinder?=null
}