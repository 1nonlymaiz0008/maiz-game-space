package com.maiz.gamespace
import android.app.Activity
import android.app.AlertDialog
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.os.Bundle
import android.os.CountDownTimer
import android.view.MotionEvent
import android.view.View
import android.widget.*
import android.view.Gravity

class AimTrainerActivity:Activity(){
 private var score=0;private var shots=0;private var seconds=30;private var running=false
 private lateinit var scoreView:TextView;private lateinit var timeView:TextView;private lateinit var arena:Arena
 override fun onCreate(b:Bundle?){super.onCreate(b);window.statusBarColor=Color.rgb(5,8,20);window.navigationBarColor=Color.rgb(5,8,20)
  val root=LinearLayout(this).apply{orientation=1;setPadding(14,16,14,12);setBackgroundColor(Color.rgb(5,8,20))}
  root.addView(TextView(this).apply{text="MAIZ  /  AIM TRAINER";textSize=21f;setTextColor(Color.CYAN)})
  val stats=LinearLayout(this).apply{gravity=Gravity.CENTER}
  scoreView=metric("SCORE 0");timeView=metric("TIME 30");stats.addView(scoreView,LinearLayout.LayoutParams(0,-2,1f));stats.addView(timeView,LinearLayout.LayoutParams(0,-2,1f));root.addView(stats)
  arena=Arena();root.addView(arena,LinearLayout.LayoutParams(-1,0,1f))
  root.addView(Button(this).apply{text="START 30 SECOND PRACTICE";isAllCaps=false;setOnClickListener{startRound()}})
  root.addView(TextView(this).apply{text="Tap targets to build your score. This is a standalone practice game and does not alter Free Fire aim or recoil.";textSize=11f;setTextColor(Color.LTGRAY)})
  setContentView(root)
 }
 private fun metric(s:String)=TextView(this).apply{text=s;textSize=16f;setTextColor(Color.WHITE);gravity=Gravity.CENTER;setPadding(8,8,8,8)}
 private fun startRound(){score=0;shots=0;seconds=30;running=true;update()
  object:CountDownTimer(30000,1000){override fun onTick(ms:Long){seconds=(ms/1000).toInt();update()};override fun onFinish(){seconds=0;running=false;update();AlertDialog.Builder(this@AimTrainerActivity).setTitle("Practice complete").setMessage("Score: $score\nShots: $shots\nAccuracy: ${if(shots==0)0 else score*100/shots}%").setPositiveButton("PLAY AGAIN"){_,_->startRound()}.setNegativeButton("CLOSE",null).show()}}.start()
 }
 private fun update(){scoreView.text="SCORE $score";timeView.text="TIME $seconds"}
 inner class Arena:View(this){
  private val p=Paint(3);private var x=.5f;private var y=.5f;private val r=43f
  override fun onDraw(c:Canvas){c.drawColor(Color.rgb(10,17,35));p.color=Color.rgb(34,53,83);p.style=Paint.Style.STROKE;for(i in 1..5)c.drawCircle(width/2f,height/2f,width.coerceAtMost(height)*i/12f,p)
   p.style=Paint.Style.FILL;p.color=Color.rgb(154,65,255);c.drawCircle(x*width,y*height,r,p);p.color=Color.WHITE;p.style=Paint.Style.STROKE;p.strokeWidth=4f;c.drawCircle(x*width,y*height,r*.65f,p);p.style=Paint.Style.FILL;p.color=Color.CYAN;c.drawCircle(x*width,y*height,r*.2f,p)
   p.color=Color.WHITE;p.textSize=22f;c.drawText(if(running)"TAP TARGET" else "PRESS START",20f,height-30f,p)
  }
  override fun onTouchEvent(e:MotionEvent):Boolean{if(e.action==MotionEvent.ACTION_DOWN&&running){shots++;val dx=e.x-x*width;val dy=e.y-y*height;if(dx*dx+dy*dy<=r*r){score++;x=.12f+Math.random().toFloat()*.76f;y=.12f+Math.random().toFloat()*.72f};update();invalidate()};return true}
 }
}