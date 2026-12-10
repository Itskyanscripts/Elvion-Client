package com.kyanzibence.elvion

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
import android.widget.LinearLayout
import android.widget.TextView

class OverlayService : Service() {
    private lateinit var wm: WindowManager
    private var panel: View? = null
    private var count = 0

    override fun onCreate() {
        super.onCreate()
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        startForeground(41, notification())
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        showPanel(intent?.getStringExtra("module") ?: "Quick Panel")
        return START_NOT_STICKY
    }

    private fun notification(): Notification {
        val channelId = "elvion_overlay"
        if (Build.VERSION.SDK_INT >= 26) {
            getSystemService(NotificationManager::class.java).createNotificationChannel(
                NotificationChannel(channelId, "Elvion floating panel", NotificationManager.IMPORTANCE_LOW)
            )
        }
        val builder = if (Build.VERSION.SDK_INT >= 26) Notification.Builder(this, channelId) else Notification.Builder(this)
        return builder.setContentTitle("Elvion Client")
            .setContentText("Floating panel is active")
            .setSmallIcon(android.R.drawable.ic_menu_view)
            .setOngoing(true)
            .build()
    }

    private fun showPanel(module: String) {
        if (panel != null) return
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(16, 12, 16, 14)
            background = GradientDrawable().apply {
                setColor(0xEE171321.toInt())
                cornerRadius = 22f
                setStroke(2, 0xFF9B5CFF.toInt())
            }
        }
        val body = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(2, 10, 2, 0)
        }
        val header = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL }
        val title = TextView(this).apply {
            text = "ELVION  •  KYANZIMC"
            textSize = 13f
            setTextColor(Color.WHITE)
            setTypeface(null, Typeface.BOLD)
        }
        header.addView(title, LinearLayout.LayoutParams(0, -2, 1f))
        val minimize = TextView(this).apply {
            text = "—"
            textSize = 20f
            setTextColor(0xFFDCC8FF.toInt())
            setPadding(12, 2, 12, 2)
        }
        minimize.setOnClickListener {
            body.visibility = if (body.visibility == View.VISIBLE) View.GONE else View.VISIBLE
            minimize.text = if (body.visibility == View.VISIBLE) "—" else "+"
        }
        val close = TextView(this).apply {
            text = "✕"
            textSize = 16f
            setTextColor(0xFFFFA6B8.toInt())
            setPadding(12, 4, 2, 4)
            setOnClickListener { stopSelf() }
        }
        header.addView(minimize)
        header.addView(close)
        root.addView(header)

        body.addView(TextView(this).apply {
            text = module
            textSize = 16f
            setTextColor(0xFFC9A6FF.toInt())
            setTypeface(null, Typeface.BOLD)
        })
        val info = TextView(this).apply {
            text = if (module == "Tap Counter") "Tap here • Count: 0" else
                if (module == "Session Notes") "Session Notes companion panel is active." else
                    "Elvion companion overlay is running."
            textSize = 13f
            setTextColor(0xFFE4DFED.toInt())
            setPadding(0, 8, 0, 4)
        }
        if (module == "Tap Counter") {
            info.setOnClickListener {
                count++
                info.text = "Tap here • Count: $count"
            }
        }
        body.addView(info)
        root.addView(body)

        val windowType = if (Build.VERSION.SDK_INT >= 26)
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        else WindowManager.LayoutParams.TYPE_PHONE
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            windowType,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 28
            y = 160
        }

        header.setOnTouchListener(object : View.OnTouchListener {
            private var startX = 0
            private var startY = 0
            private var touchX = 0f
            private var touchY = 0f
            override fun onTouch(v: View, event: MotionEvent): Boolean {
                when (event.action) {
                    MotionEvent.ACTION_DOWN -> {
                        startX = params.x
                        startY = params.y
                        touchX = event.rawX
                        touchY = event.rawY
                        return true
                    }
                    MotionEvent.ACTION_MOVE -> {
                        params.x = startX + (event.rawX - touchX).toInt()
                        params.y = startY + (event.rawY - touchY).toInt()
                        wm.updateViewLayout(root, params)
                        return true
                    }
                }
                return false
            }
        })
        panel = root
        wm.addView(root, params)
    }

    override fun onDestroy() {
        panel?.let { view ->
            if (view.isAttachedToWindow) wm.removeView(view)
        }
        panel = null
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}