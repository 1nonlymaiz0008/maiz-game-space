package app.maiz.gamespace

import android.app.*
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.view.*
import android.widget.*

class OverlayService : Service() {
    private var windowManager: WindowManager? = null
    private var overlay: View? = null

    override fun onCreate() {
        super.onCreate()
        val channelId = "maiz_overlay"
        if (Build.VERSION.SDK_INT >= 26) {
            val channel = NotificationChannel(channelId, "MAIZ Floating Panel", NotificationManager.IMPORTANCE_LOW)
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
        val notification = if (Build.VERSION.SDK_INT >= 26)
            Notification.Builder(this, channelId).setContentTitle("MAIZ Game Space").setContentText("Floating tools are active").setSmallIcon(android.R.drawable.ic_media_play).build()
        else Notification.Builder(this).setContentTitle("MAIZ Game Space").setContentText("Floating tools are active").setSmallIcon(android.R.drawable.ic_media_play).build()
        startForeground(7, notification)
        showOverlay()
    }

    private fun showOverlay() {
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(18, 12, 18, 12)
            setBackgroundColor(Color.rgb(15, 24, 45))
        }
        val header = TextView(this).apply {
            text = "MAIZ GAME SPACE  ⋮"; textSize = 14f; setTextColor(Color.CYAN)
            setPadding(8, 8, 8, 8)
        }
        root.addView(header)
        val body = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val collapse = Button(this).apply { text = "Hide / Show tools"; setOnClickListener { body.visibility = if (body.visibility == View.VISIBLE) View.GONE else View.VISIBLE } }
        root.addView(collapse)
        body.addView(TextView(this).apply { text = "Quick sensitivity presets"; setTextColor(Color.WHITE) })
        listOf("Left X", "Left Y", "Right X", "Right Y").forEach { name ->
            val line = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
            line.addView(TextView(this).apply { text = name; setTextColor(Color.WHITE) })
            line.addView(SeekBar(this).apply { max = 100; progress = 50 })
            body.addView(line)
        }
        root.addView(body)
        root.addView(Button(this).apply { text = "Close panel"; setOnClickListener { stopSelf() } })
        val type = if (Build.VERSION.SDK_INT >= 26) WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY else WindowManager.LayoutParams.TYPE_PHONE
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT, WindowManager.LayoutParams.WRAP_CONTENT,
            type, WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply { gravity = Gravity.TOP or Gravity.END; x = 24; y = 160 }
        header.setOnTouchListener(object : View.OnTouchListener {
            var startX = 0; var startY = 0; var touchX = 0f; var touchY = 0f
            override fun onTouch(v: View, event: MotionEvent): Boolean {
                when (event.action) {
                    MotionEvent.ACTION_DOWN -> { startX = params.x; startY = params.y; touchX = event.rawX; touchY = event.rawY; return true }
                    MotionEvent.ACTION_MOVE -> { params.x = startX - (event.rawX - touchX).toInt(); params.y = startY + (event.rawY - touchY).toInt(); windowManager?.updateViewLayout(root, params); return true }
                }
                return false
            }
        })
        overlay = root
        windowManager?.addView(root, params)
    }

    override fun onDestroy() {
        overlay?.let { try { windowManager?.removeView(it) } catch (_: Exception) {} }
        overlay = null
        super.onDestroy()
    }
    override fun onBind(intent: Intent?): IBinder? = null
}
