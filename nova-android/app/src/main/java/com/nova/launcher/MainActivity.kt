package com.nova.launcher

import android.app.Activity
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.decorView.systemUiVisibility = (
            View.SYSTEM_UI_FLAG_FULLSCREEN or
            View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or
            View.SYSTEM_UI_FLAG_LAYOUT_STABLE
        )

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(36, 28, 36, 24)
            setBackgroundColor(0xFF10101B.toInt())
        }
        root.addView(TextView(this).apply {
            text = "NOVA"
            textSize = 34f
            setTextColor(0xFFB99AFF.toInt())
        })
        root.addView(TextView(this).apply {
            text = "LAUNCHER LITE  •  INDEPENDENT PROTOTYPE"
            textSize = 13f
            setTextColor(0xFFB8B8C8.toInt())
        })
        root.addView(TextView(this).apply {
            text = "\nMinecraft Java support is not connected yet.\nThis first milestone is the standalone NOVA Android app shell."
            textSize = 17f
            setTextColor(0xFFFFFFFF.toInt())
        })
        root.addView(Button(this).apply {
            text = "ACCOUNT SETUP — COMING NEXT"
            isAllCaps = false
            isEnabled = false
        })
        root.addView(TextView(this).apply {
            text = "\nNext milestones: local profile, game files, Java runtime, then launch integration."
            textSize = 14f
            setTextColor(0xFFB8B8C8.toInt())
        })
        setContentView(root)
    }
}
