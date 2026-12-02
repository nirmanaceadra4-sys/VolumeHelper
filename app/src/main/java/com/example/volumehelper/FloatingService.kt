package com.example.volumehelper // oyage kalin file eke thibuna package line eka methanata damma

import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.media.AudioManager
import android.os.IBinder
import android.view.Gravity
import android.view.MotionEvent
import android.view.ViewConfiguration
import android.view.WindowManager
import android.widget.ImageView
import kotlin.math.abs

class FloatingService : Service() {

    private lateinit var windowManager: WindowManager
    private lateinit var audioManager: AudioManager
    private var button: ImageView? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        audioManager = getSystemService(Context.AUDIO_SERVICE) as AudioManager
        createButton()
    }

    private fun createButton() {
        val density = resources.displayMetrics.density
        val size = (36 * density).toInt()
        val touchSlop = ViewConfiguration.get(this).scaledTouchSlop

        val view = ImageView(this).apply {
            setImageResource(android.R.drawable.ic_lock_silent_mode_off) // oyage icon ekak thiyenawanam methanata damma
            alpha = 0.35f // hidden wage pennanna (0.2 - 0.5 athara wenas karanna puluwan)
        }

        val params = WindowManager.LayoutParams(
            size,
            size,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = resources.displayMetrics.widthPixels - size // right edge ekata
            y = (150 * density).toInt()
        }

        var startX = 0
        var startY = 0
        var touchX = 0f
        var touchY = 0f
        var downTime = 0L
        var moved = false

        view.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    startX = params.x
                    startY = params.y
                    touchX = event.rawX
                    touchY = event.rawY
                    downTime = System.currentTimeMillis()
                    moved = false
                    view.alpha = 0.8f
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    val dx = (event.rawX - touchX).toInt()
                    val dy = (event.rawY - touchY).toInt()
                    if (abs(dx) > touchSlop || abs(dy) > touchSlop) moved = true
                    if (moved) {
                        params.x = startX + dx
                        params.y = startY + dy
                        windowManager.updateViewLayout(view, params)
                    }
                    true
                }
                MotionEvent.ACTION_UP -> {
                    view.alpha = 0.35f
                    if (!moved) {
                        if (System.currentTimeMillis() - downTime > 800) {
                            stopSelf() // long press = floating button eka ain wenawa
                        } else {
                            showVolumePanel() // tap = phone eke volume panel eka
                        }
                    }
                    true
                }
                MotionEvent.ACTION_CANCEL -> {
                    view.alpha = 0.35f
                    true
                }
                else -> false
            }
        }

        windowManager.addView(view, params)
        button = view
    }

    private fun showVolumePanel() {
        audioManager.adjustSuggestedStreamVolume(
            AudioManager.ADJUST_SAME, // volume wenas karanne na, panel eka witharai pennanne
            AudioManager.USE_DEFAULT_STREAM_TYPE,
            AudioManager.FLAG_SHOW_UI
        )
    }

    override fun onDestroy() {
        button?.let { windowManager.removeView(it) }
        button = null
        super.onDestroy()
    }
}
