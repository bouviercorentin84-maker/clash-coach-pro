package com.example.clashcoach

import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.WindowManager
import android.widget.TextView

class CoachOverlayService : Service() {
    private var window: TextView? = null
    private lateinit var wm: WindowManager
    override fun onBind(intent: Intent?): IBinder? = null
    override fun onCreate() {
        super.onCreate()
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        val type = if (Build.VERSION.SDK_INT >= 26) WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY else WindowManager.LayoutParams.TYPE_PHONE
        window = TextView(this).apply {
            text = "CLASH COACH\nCapture active · OCR en cours"
            setTextColor(0xFFFFFFFF.toInt())
            textSize = 12f
            setPadding(18, 14, 18, 14)
            setBackgroundColor(0xEE172B3B.toInt())
        }
        val params = WindowManager.LayoutParams(320, WindowManager.LayoutParams.WRAP_CONTENT, type,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
            PixelFormat.TRANSLUCENT).apply { gravity = Gravity.TOP or Gravity.END; x = 12; y = 160 }
        try { wm.addView(window, params) } catch (_: Exception) {}
        active = this
        refresh(this)
    }
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int { refresh(this); return START_STICKY }
    override fun onDestroy() { active = null; try { if (window != null) wm.removeView(window) } catch (_: Exception) {}; window = null; super.onDestroy() }
    companion object {
        @Volatile private var active: CoachOverlayService? = null
        fun refresh(context: Context) {
            val text = context.getSharedPreferences("coach", Context.MODE_PRIVATE).getString("ocr", "").orEmpty()
            val displayText = if (text.isBlank()) "CLASH COACH\\nCapture active · texte en attente" else "CLASH COACH · OCR\\n" + text.take(350)
            active?.window?.post { active?.window?.text = displayText }
        }
    }
}
