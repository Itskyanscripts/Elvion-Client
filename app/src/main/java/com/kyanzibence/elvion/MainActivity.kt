package com.kyanzibence.elvion

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.os.Build
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private var selected = "Quick Panel"
    private lateinit var status: TextView
    private val purple = Color.rgb(164, 92, 255)
    private val bg = Color.rgb(13, 12, 22)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg
        render()
    }

    private fun render() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 34, 24, 24)
            gravity = Gravity.CENTER_HORIZONTAL
            background = GradientDrawable(GradientDrawable.Orientation.TL_BR, intArrayOf(Color.rgb(22,17,38), bg, Color.rgb(9,9,16)))
        }
        root.addView(label("ELVION", 31f, Color.WHITE, true))
        root.addView(label("CLIENT  •  BY KYANZIMC", 11f, purple, true))
        root.addView(space(28))
        root.addView(label("Choose your module", 21f, Color.WHITE, true))
        root.addView(label("Select one, then press LAUNCH.", 13f, 0xFFB7B0C8.toInt(), false))
        root.addView(space(18))
        listOf("Quick Panel", "Session Notes", "Tap Counter").forEach { name ->
            root.addView(Button(this).apply {
                text = if (selected == name) "✓   $name" else name
                textSize = 14f; setTextColor(Color.WHITE); isAllCaps = false
                background = rounded(if (selected == name) 0xFF51258B.toInt() else 0xFF262235.toInt(), 18)
                setOnClickListener { selected = name; render() }
            }, LinearLayout.LayoutParams(-1,54).apply { bottomMargin = 9 })
        }
        root.addView(space(12))
        root.addView(Button(this).apply {
            text = "LAUNCH  ↗"; textSize = 15f; typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE); background = rounded(purple,18)
            setOnClickListener { launchOverlay() }
        }, LinearLayout.LayoutParams(-1,58))
        root.addView(space(16))
        status = label("",12f,0xFFB7B0C8.toInt(),false)
        root.addView(status); refreshStatus()
        root.addView(View(this),LinearLayout.LayoutParams(1,0,1f))
        root.addView(label("Android Display over other apps permission is required.",11f,0xFF8F899F.toInt(),false))
        setContentView(root)
    }

    private fun launchOverlay() {
        if (!Settings.canDrawOverlays(this)) {
            Toast.makeText(this,"Allow Display over other apps, return here, then tap LAUNCH.",Toast.LENGTH_LONG).show()
            startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,Uri.parse("package:$packageName")))
            return
        }
        val serviceIntent = Intent(this,OverlayService::class.java).putExtra("module",selected)
        if (Build.VERSION.SDK_INT >= 26) startForegroundService(serviceIntent) else startService(serviceIntent)
        Toast.makeText(this,"$selected launched",Toast.LENGTH_SHORT).show()
        finish()
    }
    override fun onResume() { super.onResume(); if (::status.isInitialized) refreshStatus() }
    private fun refreshStatus() {
        status.text = if (Settings.canDrawOverlays(this)) "● Overlay permission enabled" else "○ Overlay permission not enabled yet"
        status.setTextColor(if (Settings.canDrawOverlays(this)) 0xFF9BE7B1.toInt() else 0xFFFFC477.toInt())
    }
    private fun label(s:String,size:Float,color:Int,bold:Boolean)=TextView(this).apply {
        text=s;textSize=size;setTextColor(color);gravity=Gravity.CENTER;setPadding(4,5,4,5);if(bold)setTypeface(null,Typeface.BOLD)
    }
    private fun space(h:Int)=View(this).apply { layoutParams=LinearLayout.LayoutParams(1,h) }
    private fun rounded(color:Int,radius:Int)=GradientDrawable().apply { setColor(color);cornerRadius=radius.toFloat() }
}
