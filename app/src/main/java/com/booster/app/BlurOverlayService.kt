package com.booster.app

import android.app.Service
import android.content.Intent
import android.graphics.PixelFormat
import android.graphics.drawable.ColorDrawable
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.Toast

class BlurOverlayService : Service() {
    private var windowManager: WindowManager? = null
    private var overlay: View? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> stopBlur()
            ACTION_START -> startBlur()
        }
        return START_NOT_STICKY
    }

    private fun startBlur() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
            Toast.makeText(this, "Системное размытие окон требует Android 12 или новее", Toast.LENGTH_LONG).show()
            stopSelf()
            return
        }
        if (!android.provider.Settings.canDrawOverlays(this)) {
            Toast.makeText(this, "Разреши показ поверх других приложений", Toast.LENGTH_LONG).show()
            stopSelf()
            return
        }
        val wm = getSystemService(WINDOW_SERVICE) as WindowManager
        if (!wm.isCrossWindowBlurEnabled) {
            Toast.makeText(this, "HyperOS отключила системное размытие окон на этом устройстве", Toast.LENGTH_LONG).show()
            stopSelf()
            return
        }
        if (overlay != null) return

        val view = View(this).apply { background = ColorDrawable(0x00000000) }
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                WindowManager.LayoutParams.FLAG_BLUR_BEHIND,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            setBlurBehindRadius(72)
            dimAmount = 0f
        }
        try {
            wm.addView(view, params)
            windowManager = wm
            overlay = view
        } catch (e: Exception) {
            Toast.makeText(this, "Не удалось включить размытие: ${e.message}", Toast.LENGTH_LONG).show()
            stopSelf()
        }
    }

    private fun stopBlur() {
        try { overlay?.let { windowManager?.removeView(it) } } catch (_: Exception) { }
        overlay = null
        windowManager = null
        stopSelf()
    }

    override fun onDestroy() {
        try { overlay?.let { windowManager?.removeView(it) } } catch (_: Exception) { }
        overlay = null
        super.onDestroy()
    }

    companion object {
        const val ACTION_START = "com.booster.app.BLUR_START"
        const val ACTION_STOP = "com.booster.app.BLUR_STOP"
    }
}
