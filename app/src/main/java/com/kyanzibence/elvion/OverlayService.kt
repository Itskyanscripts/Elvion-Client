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
import android.widget.SeekBar
import android.widget.TextView

class OverlayService : Service() {
    private lateinit var wm: WindowManager
    private var panel: View? = null
    private var count = 0
    private val prefs by lazy { getSharedPreferences("elvion_settings", MODE_PRIVATE) }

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
            .setContentText("Floating companion panel is active")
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
            text = "—"; textSize = 20f; setTextColor(0xFFDCC8FF.toInt()); setPadding(12, 2, 12, 2)
        }
        minimize.setOnClickListener {
            body.visibility = if (body.visibility == View.VISIBLE) View.GONE else View.VISIBLE
            minimize.text = if (body.visibility == View.VISIBLE) "—" else "+"
        }
        val close = TextView(this).apply {
            text = "✕"; textSize = 16f; setTextColor(0xFFFFA6B8.toInt()); setPadding(12, 4, 2, 4)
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
            setPadding(0, 0, 0, 8)
        })

        body.addView(sectionTitle("PvP-style settings • display controls"))
        body.addView(featureControl(
            name = "Aim Assist",
            key = "aim_enabled",
            sliderKey = "aim_smoothness",
            min = 1,
            max = 25,
            defaultValue = 12,
            sliderLabel = "Smoothness"
        ))
        body.addView(space(8))
        body.addView(featureControl(
            name = "Click Assist",
            key = "click_enabled",
            sliderKey = "click_rate",
            min = 1,
            max = 4,
            defaultValue = 2,
            sliderLabel = "Clicks/s"
        ))
        body.addView(space(8))
        val info = TextView(this).apply {
            text = if (module == "Tap Counter") "Tap counter: 0" else
                "Companion overlay controls. These settings are saved on this device; they do not control Minecraft gameplay."
            textSize = 11f
            setTextColor(0xFFBDB5CB.toInt())
            setPadding(0, 8, 0, 2)
        }
        if (module == "Tap Counter") {
            info.setOnClickListener {
                count++
                info.text = "Tap counter: $count"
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
            y = 110
        }

        header.setOnTouchListener(object : View.OnTouchListener {
            private var startX = 0
            private var startY = 0
            private var touchX = 0f
            private var touchY = 0f
            override fun onTouch(v: View, event: MotionEvent): Boolean {
                when (event.action) {
                    MotionEvent.ACTION_DOWN -> {
                        startX = params.x; startY = params.y
                        touchX = event.rawX; touchY = event.rawY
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

    private fun featureControl(
        name: String, key: String, sliderKey: String, min: Int, max: Int,
        defaultValue: Int, sliderLabel: String
    ): View {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(10, 9, 10, 8)
            background = GradientDrawable().apply {
                setColor(0xFF242033.toInt())
                cornerRadius = 14f
                setStroke(1, 0xFF51436B.toInt())
            }
        }
        val row = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL }
        val title = TextView(this).apply {
            text = name; textSize = 13f; setTextColor(Color.WHITE); setTypeface(null, Typeface.BOLD)
        }
        row.addView(title, LinearLayout.LayoutParams(0, -2, 1f))
        val enabled = prefs.getBoolean(key, false)
        val toggle = TextView(this).apply {
            text = if (enabled) "ON" else "OFF"
            textSize = 11f; setTypeface(null, Typeface.BOLD)
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            setPadding(13, 7, 13, 7)
            background = pill(if (enabled) 0xFF6334A0.toInt() else 0xFF454052.toInt())
        }
        toggle.setOnClickListener {
            val next = !prefs.getBoolean(key, false)
            prefs.edit().putBoolean(key, next).apply()
            toggle.text = if (next) "ON" else "OFF"
            toggle.background = pill(if (next) 0xFF6334A0.toInt() else 0xFF454052.toInt())
        }
        row.addView(toggle)
        card.addView(row)

        val current = prefs.getInt(sliderKey, defaultValue).coerceIn(min, max)
        val valueText = TextView(this).apply {
            text = "$sliderLabel: $current"
            textSize = 11f; setTextColor(0xFFD6CDE4.toInt()); setPadding(0, 7, 0, 0)
        }
        card.addView(valueText)
        val seek = SeekBar(this).apply {
            this.max = max - min
            progress = current - min
            contentDescription = "$name $sliderLabel"
            progressTintList = android.content.res.ColorStateList.valueOf(0xFFB17AFF.toInt())
            thumbTintList = android.content.res.ColorStateList.valueOf(0xFFE0C8FF.toInt())
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                    val value = min + progress
                    valueText.text = "$sliderLabel: $value"
                    if (fromUser) prefs.edit().putInt(sliderKey, value).apply()
                }
                override fun onStartTrackingTouch(seekBar: SeekBar?) {}
                override fun onStopTrackingTouch(seekBar: SeekBar?) {}
            })
        }
        card.addView(seek, LinearLayout.LayoutParams(-1, 34))
        return card
    }

    private fun sectionTitle(text: String) = TextView(this).apply {
        this.text = text; textSize = 10f; setTextColor(0xFFAAA0BB.toInt()); setPadding(1, 0, 0, 8)
    }
    private fun space(h: Int) = View(this).apply { layoutParams = LinearLayout.LayoutParams(1, h) }
    private fun pill(color: Int) = GradientDrawable().apply { setColor(color); cornerRadius = 40f }
    private fun rounded(color: Int, radius: Int) = GradientDrawable().apply { setColor(color); cornerRadius = radius.toFloat() }

    override fun onDestroy() {
        panel?.let { view -> if (view.isAttachedToWindow) wm.removeView(view) }
        panel = null
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
