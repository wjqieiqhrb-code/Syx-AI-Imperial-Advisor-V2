package com.syx.imperialadvisor

import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.os.IBinder
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.TextView

class FloatingService : Service() {

    private lateinit var windowManager: WindowManager
    private lateinit var bubble: TextView
    private var panel: View? = null

    private lateinit var params: WindowManager.LayoutParams

    override fun onCreate() {
        super.onCreate()

        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager

        bubble = TextView(this).apply {
            text = "⚙"
            textSize = 28f
            gravity = Gravity.CENTER
            setTextColor(Color.YELLOW)
            setBackgroundColor(Color.DKGRAY)
        }

        params = WindowManager.LayoutParams(
            65,
            65,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 20
            y = 300
        }

        bubble.setOnTouchListener(object : View.OnTouchListener {

            private var startX = 0
            private var startY = 0
            private var downX = 0f
            private var downY = 0f
            private var moved = false

            override fun onTouch(v: View, event: MotionEvent): Boolean {
                when (event.action) {

                    MotionEvent.ACTION_DOWN -> {
                        startX = params.x
                        startY = params.y
                        downX = event.rawX
                        downY = event.rawY
                        moved = false
                        return true
                    }

                    MotionEvent.ACTION_MOVE -> {
                        val dx = (event.rawX - downX).toInt()
                        val dy = (event.rawY - downY).toInt()

                        if (kotlin.math.abs(dx) > 8 ||
                            kotlin.math.abs(dy) > 8) {
                            moved = true
                        }

                        params.x = startX + dx
                        params.y = startY + dy

                        windowManager.updateViewLayout(bubble, params)
                        return true
                    }

                    MotionEvent.ACTION_UP -> {
                        if (!moved) {
                            togglePanel()
                        }
                        return true
                    }
                }
                return true
            }
        })

        windowManager.addView(bubble, params)
    }

    private fun togglePanel() {

        if (panel != null) {
            windowManager.removeView(panel)
            panel = null
            return
        }

        val layout = FrameLayout(this).apply {
            setBackgroundColor(Color.rgb(35, 30, 20))
        }

        val text = TextView(this).apply {
            text = "帝国 AI 助手\n\n为了帝皇！\n\n帝国顾问系统已启动。"
            textSize = 19f
            gravity = Gravity.CENTER
            setTextColor(Color.YELLOW)
        }

        layout.addView(text)

        val panelParams = WindowManager.LayoutParams(
            650,
            420,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.CENTER
        }

        panel = layout
        windowManager.addView(panel, panelParams)
    }

    override fun onDestroy() {
        super.onDestroy()

        if (::windowManager.isInitialized) {
            if (::bubble.isInitialized && bubble.isAttachedToWindow) {
                windowManager.removeView(bubble)
            }

            panel?.let {
                windowManager.removeView(it)
            }
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
