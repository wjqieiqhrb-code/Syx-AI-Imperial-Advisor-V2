package com.syx.imperialadvisor

import android.widget.Button
import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.IBinder
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.TextView

class FloatingService : Service() {

    private lateinit var wm: WindowManager
    private lateinit var bubble: TextView
    private var panel: View? = null
    private lateinit var params: WindowManager.LayoutParams

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    override fun onCreate() {
        super.onCreate()

        wm = getSystemService(WINDOW_SERVICE) as WindowManager

        bubble = TextView(this).apply {
            text = "⚙"
            textSize = 29f
            gravity = Gravity.CENTER
            setTextColor(Color.rgb(255, 220, 100))

            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(Color.rgb(55, 40, 15))
                setStroke(dp(3), Color.rgb(218, 165, 32))
            }
        }

        params = WindowManager.LayoutParams(
            dp(64),
            dp(64),
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = dp(20)
            y = dp(300)
        }

        bubble.setOnTouchListener(object : View.OnTouchListener {

            var startX = 0
            var startY = 0
            var downX = 0f
            var downY = 0f
            var moved = false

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

                        if (kotlin.math.abs(dx) > dp(8) ||
                            kotlin.math.abs(dy) > dp(8)) {
                            moved = true
                        }

                        params.x = startX + dx
                        params.y = startY + dy

                        wm.updateViewLayout(bubble, params)
                        return true
                    }

                    MotionEvent.ACTION_UP -> {
                        if (!moved) togglePanel()
                        return true
                    }
                }

                return true
            }
        })

        wm.addView(bubble, params)
    }

    private fun togglePanel() {

        if (panel != null) {
            wm.removeView(panel)
            panel = null
            return
        }

        val layout = FrameLayout(this).apply {
            background = GradientDrawable().apply {
                setColor(Color.rgb(28, 24, 18))
                setStroke(dp(3), Color.rgb(218, 165, 32))
                cornerRadius = dp(18).toFloat()
            }
        }

        val text = TextView(this).apply {
            text = """
                IMPERIAL ADVISOR
                
                为了帝皇！
                
                帝国顾问系统已启动
                
                当前版本：V2.0
                
                等待接入 AI 核心...
                
                ⚔️ GLORY TO THE IMPERIUM ⚔️
            """.trimIndent()

            textSize = 17f
            gravity = Gravity.CENTER
            setTextColor(Color.rgb(255, 215, 100))
        }

        layout.addView(text)
val closeButton = Button(this).apply {
   this.text = "关闭面板"

    setOnClickListener {
        panel?.let {
            if (it.isAttachedToWindow) {
                wm.removeView(it)
            }
        }
        panel = null
    }
}

layout.addView(
    closeButton,
    FrameLayout.LayoutParams(
        dp(120),
        dp(50),
        Gravity.TOP or Gravity.END
    )
)
        val panelParams = WindowManager.LayoutParams(
            dp(320),
            dp(380),
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.CENTER
        }

        panel = layout
        wm.addView(panel, panelParams)
    }

    override fun onDestroy() {
        panel?.let {
            if (it.isAttachedToWindow) wm.removeView(it)
        }

        if (::bubble.isInitialized && bubble.isAttachedToWindow) {
            wm.removeView(bubble)
        }

        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
