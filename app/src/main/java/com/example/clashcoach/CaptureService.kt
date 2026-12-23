package com.example.clashcoach

import android.app.*
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.PixelFormat
import android.media.ImageReader
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.view.WindowManager
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions

class CaptureService : Service() {
    private var projection: MediaProjection? = null
    private var reader: ImageReader? = null
    private var display: android.hardware.display.VirtualDisplay? = null
    private val handler = Handler(Looper.getMainLooper())
    private val recognizer by lazy { TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS) }
    private var busy = false
    private var lastAnalysisAt = 0L

    override fun onBind(intent: Intent?) = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        createChannel()
        val notification = Notification.Builder(this, "capture")
            .setContentTitle("Clash Coach actif")
            .setContentText("Analyse locale de l'écran en cours. Touchez pour revenir au coach.")
            .setSmallIcon(android.R.drawable.ic_menu_view)
            .build()
        if (Build.VERSION.SDK_INT >= 29) startForeground(41, notification, android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION)
        else startForeground(41, notification)
        val code = intent?.getIntExtra("resultCode", Activity.RESULT_CANCELED) ?: Activity.RESULT_CANCELED
        val data = if (Build.VERSION.SDK_INT >= 33) intent?.getParcelableExtra("data", Intent::class.java) else @Suppress("DEPRECATION") intent?.getParcelableExtra("data")
        if (data == null || code != Activity.RESULT_OK) { stopSelf(); return START_NOT_STICKY }
        try {
            val mgr = getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
            projection = mgr.getMediaProjection(code, data)
            projection?.registerCallback(object : MediaProjection.Callback() {
                override fun onStop() { stopCapture() }
            }, handler)
            val dm = resources.displayMetrics
            reader = ImageReader.newInstance(dm.widthPixels, dm.heightPixels, PixelFormat.RGBA_8888, 2)
            display = projection?.createVirtualDisplay("ClashCoach", dm.widthPixels, dm.heightPixels, dm.densityDpi, 0, reader!!.surface, null, handler)
            reader?.setOnImageAvailableListener({ src ->
                val now = System.currentTimeMillis()
                if (busy || now - lastAnalysisAt < 1200L) { src.acquireLatestImage()?.close(); return@setOnImageAvailableListener }
                val image = src.acquireLatestImage() ?: return@setOnImageAvailableListener
                busy = true
                lastAnalysisAt = now
                val plane = image.planes[0]
                val buffer = plane.buffer
                val pixelStride = plane.pixelStride
                val rowStride = plane.rowStride
                val rowPadding = rowStride - pixelStride * dm.widthPixels
                val padded = Bitmap.createBitmap(dm.widthPixels + rowPadding / pixelStride, dm.heightPixels, Bitmap.Config.ARGB_8888)
                padded.copyPixelsFromBuffer(buffer)
                val bmp = Bitmap.createBitmap(padded, 0, 0, dm.widthPixels, dm.heightPixels)
                padded.recycle()
                image.close()
                recognizer.process(InputImage.fromBitmap(bmp, 0))
                    .addOnSuccessListener { result ->
                        getSharedPreferences("coach", MODE_PRIVATE).edit().putString("ocr", result.text.take(1200)).apply()
                        CoachOverlayService.refresh(this)
                    }
                    .addOnCompleteListener { bmp.recycle(); busy = false }
            }, handler)
        } catch (_: Exception) { stopSelf() }
        return START_STICKY
    }

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= 26) {
            val channel = NotificationChannel("capture", "Capture Clash Coach", NotificationManager.IMPORTANCE_LOW)
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }
    private fun stopCapture() {
        display?.release(); reader?.close(); projection?.stop()
        display = null; reader = null; projection = null
        stopForeground(STOP_FOREGROUND_REMOVE); stopSelf()
    }
    override fun onDestroy() { display?.release(); reader?.close(); projection?.stop(); recognizer.close(); super.onDestroy() }
}
