package com.syx.imperialadvisor

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(40, 40, 40, 40)
            setBackgroundColor(0xFF171717.toInt())
        }

        val title = TextView(this).apply {
            text = "帝国 AI 助手"
            textSize = 28f
            setTextColor(0xFFFFD700.toInt())
            gravity = Gravity.CENTER
        }

        val subtitle = TextView(this).apply {
            text = "\n为了帝皇！\n\nSongs of Syx Imperial Advisor V2"
            textSize = 16f
            setTextColor(0xFFFFFFFF.toInt())
            gravity = Gravity.CENTER
        }

        val startButton = Button(this).apply {
            text = "启动帝国悬浮球"

            setOnClickListener {
                if (!Settings.canDrawOverlays(this@MainActivity)) {

                    val intent = Intent(
                        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:$packageName")
                    )

                    startActivity(intent)

                } else {

                    val serviceIntent = Intent(
                        this@MainActivity,
                        FloatingService::class.java
                    )

                    startService(serviceIntent)

                    Toast.makeText(
                        this@MainActivity,
                        "帝国悬浮球已启动！",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }

        layout.addView(title)
        layout.addView(subtitle)
        layout.addView(startButton)

        setContentView(layout)
    }
}
