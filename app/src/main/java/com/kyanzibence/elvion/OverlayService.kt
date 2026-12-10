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
        return if(Build.VERSION.SDK_INT>=26) Notification.Builder(this,id).setContentTitle("Elvion Client")
            .setContentText("Floating panel is active").setSmallIcon(android.R.drawable.ic_menu_view).setOngoing(true).build()
        else @Suppress("DEPRECATION") Notification.Builder(this).setContentTitle("Elvion Client")
            .setContentText("Floating panel is active").setSmallIcon(android.R.drawable.ic_menu_view).setOngoing(true).build()
    }
    private fun showPanel(module:String) {
        panel?.let { try { wm.removeView(it) } catch (_:Exception) {} }
        val card=LinearLayout(this).apply {
            orientation=LinearLayout.VERTICAL;setPadding(15,12,15,13)
            background=GradientDrawable().apply { setColor(0xEE171322.toInt());cornerRadius=22f;setStroke(2,0xFF713BC0.toInt()) }
        }
        val header=LinearLayout(this).apply { gravity=Gravity.CENTER_VERTICAL }
        header.addView(TextView(this).apply {
            text="✦  ELVION";textSize=15f;setTextColor(Color.WHITE);typeface=Typeface.create("sans-serif-black",Typeface.BOLD);letterSpacing=.08f
        },LinearLayout.LayoutParams(0,-2,1f))
        header.addView(action("×") { stopSelf() },LinearLayout.LayoutParams(38,38))
        card.addView(header)
        val info=TextView(this).apply {
            text="$module  •  KyanziMC\n\n"+when(module) {
                "Session Notes" -> "Companion notes panel.\nThis overlay does not access game data."
                "Tap Counter" -> "Tap the button to count your taps."
                else -> "Floating companion panel.\nDrag this panel by its header."
            }
            textSize=12f;setTextColor(0xFFE7E0F2.toInt());setPadding(2,8,2,10)
        }
        card.addView(info)
        if(module=="Tap Counter") {
            var count=0
            card.addView(action("TAPS: 0") { count++;it.text="TAPS: $count" })
        }
        card.addView(action("MINIMIZE  −") { info.visibility=if(info.visibility==View.GONE) View.VISIBLE else View.GONE })
        card.addView(TextView(this).apply { text="Overlay only • no game injection";textSize=9f;setTextColor(0xFF9188A4.toInt());gravity=Gravity.CENTER;setPadding(0,9,0,0) })
        val type=if(Build.VERSION.SDK_INT>=26) WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY else WindowManager.LayoutParams.TYPE_PHONE
        val p=WindowManager.LayoutParams(WindowManager.LayoutParams.WRAP_CONTENT,WindowManager.LayoutParams.WRAP_CONTENT,type,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,android.graphics.PixelFormat.TRANSLUCENT)
            .apply { gravity=Gravity.TOP or Gravity.START;x=24;y=140 }
        header.setOnTouchListener(object:View.OnTouchListener {
            var sx=0f;var sy=0f;var ox=0;var oy=0
            override fun onTouch(v:View,e:MotionEvent):Boolean {
                when(e.action) {
                    MotionEvent.ACTION_DOWN -> { sx=e.rawX;sy=e.rawY;ox=p.x;oy=p.y;return true }
                    MotionEvent.ACTION_MOVE -> { p.x=ox+(e.rawX-sx).toInt();p.y=oy+(e.rawY-sy).toInt();wm.updateViewLayout(card,p);return true }
                };return true
            }
        })
        panel=card;wm.addView(card,p)
    }
    private fun action(text:String,click:(TextView)->Unit)=TextView(this).apply {
        this.text=text;textSize=12f;typeface=Typeface.DEFAULT_BOLD;setTextColor(Color.WHITE);gravity=Gravity.CENTER
        setPadding(10,10,10,10);background=GradientDrawable().apply { setColor(0xFF51258B.toInt());cornerRadius=13f }
        setOnClickListener { click(this) }
    }
    override fun onDestroy() { panel?.let { try { wm.removeView(it) } catch (_:Exception) {} };panel=null;super.onDestroy() }
    override fun onBind(intent:Intent?):IBinder?=null
}
