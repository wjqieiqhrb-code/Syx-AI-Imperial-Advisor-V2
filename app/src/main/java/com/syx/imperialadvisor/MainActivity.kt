package com.syx.imperialadvisor

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.view.Gravity
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Toast

class MainActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setBackgroundColor(0xFF171717.toInt())
        }

        val cover = ImageView(this).apply {
            setImageResource(R.drawable.imperial_cover)
            scaleType = ImageView.ScaleType.FIT_CENTER
        }

        val enterButton = Button(this).apply {
            text = "进入顾问系统"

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
                        "帝国顾问系统已启动！",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }

        layout.addView(
            cover,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )

        layout.addView(enterButton)

        setContentView(layout)
    }
}
