package com.kyanzibence.elvion

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.graphics.Color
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

    override fun onCreate() {
        super.onCreate()
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        startForeground(41, notification())
    }
    override fun onStartCommand(intent:Intent?,flags:Int,startId:Int):Int {
        showPanel(intent?.getStringExtra("module") ?: "Quick Panel")
        return START_NOT_STICKY
    }
    private fun notification():Notification {
        val id="elvion_overlay"
        if(Build.VERSION.SDK_INT>=26) getSystemService(NotificationManager::class.java).createNotificationChannel(
            NotificationChannel(id,"Elvion floating panel",NotificationManager.IMPORTANCE_LOW))
        val builder = if(Build.VERSION.SDK_INT>=26) Notification.Builder(this,id) else Notification.Builder(this)
        return builder.setContentTitle("Elvion Client").setContentText("Floating panel is active")
            .setSmallIcon(android.R.drawable.ic_menu_view).setOngoing(true).build()
