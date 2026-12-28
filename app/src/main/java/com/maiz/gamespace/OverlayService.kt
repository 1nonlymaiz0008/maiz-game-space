package com.maiz.gamespace
import android.app.Service
import android.content.Intent
import android.graphics.PixelFormat
import android.os.IBinder
import android.view.*
import android.widget.TextView
class OverlayService:Service() {
 private var wm:WindowManager?=null; private var view:View?=null
 override fun onCreate() { super.onCreate(); wm=getSystemService(WINDOW_SERVICE) as WindowManager
  val v=TextView(this).apply { text="MAIZ GAME SPACE  •  Tap to close"; setTextColor(-1); setBackgroundColor(0xDD18243A.toInt()); setPadding(22,18,22,18) }
  val type=if(android.os.Build.VERSION.SDK_INT>=26) WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY else WindowManager.LayoutParams.TYPE_PHONE
  val p=WindowManager.LayoutParams(-2,-2,type,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,PixelFormat.TRANSLUCENT).apply { gravity=Gravity.TOP or Gravity.END; x=20; y=160 }
  v.setOnTouchListener(object:View.OnTouchListener { var x=0f; var y=0f; var ox=0; var oy=0
   override fun onTouch(vv:View,e:MotionEvent):Boolean { when(e.action) {
    MotionEvent.ACTION_DOWN->{x=e.rawX;y=e.rawY;ox=p.x;oy=p.y;return true}
    MotionEvent.ACTION_MOVE->{p.x=ox-(e.rawX-x).toInt();p.y=oy+(e.rawY-y).toInt();wm?.updateViewLayout(v,p);return true}
    MotionEvent.ACTION_UP->{if(kotlin.math.abs(e.rawX-x)<8&&kotlin.math.abs(e.rawY-y)<8) stopSelf();return true}
   };return false }
  })
  view=v; wm?.addView(v,p)
 }
 override fun onDestroy(){ view?.let{wm?.removeView(it)};view=null;super.onDestroy() }
 override fun onBind(i:Intent?):IBinder?=null
}
