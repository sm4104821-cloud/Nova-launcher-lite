package com.nova.launcher

import android.app.Activity
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private val bg = 0xFF0B0A14.toInt()
    private val panel = 0xFF171426.toInt()
    private val muted = 0xFFAAA4BD.toInt()
    private val purple = 0xFF9B72FF.toInt()
    private val cyan = 0xFF63E6E2.toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.decorView.systemUiVisibility = (
            View.SYSTEM_UI_FLAG_FULLSCREEN or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
        )

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setBackgroundColor(bg)
            setPadding(dp(18), dp(14), dp(18), dp(14))
        }

        val sidebar = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.TOP
            setPadding(dp(14), dp(16), dp(14), dp(14))
            background = rounded(panel, 20)
        }
        sidebar.addView(label("NOVA", 27f, purple, true))
        sidebar.addView(label("LAUNCHER LITE", 10f, muted, true))
        gap(sidebar, 28)
        listOf("HOME", "VERSIONS", "MODS", "SETTINGS").forEachIndexed { i, item ->
            val t = label(item, 12f, if (i == 0) cyan else muted, true)
            t.setPadding(dp(4), dp(10), dp(4), dp(10))
            sidebar.addView(t)
        }
        sidebar.addView(View(this), LinearLayout.LayoutParams(1, 0, 1f))
        sidebar.addView(label("INDEPENDENT BUILD", 9f, muted, true))
        root.addView(sidebar, LinearLayout.LayoutParams(dp(145), -1))

        val main = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(22), dp(5), dp(4), dp(2))
        }
        val top = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val heading = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        heading.addView(label("WELCOME BACK", 11f, muted, true))
        heading.addView(label("Ready for your next world?", 23f, 0xFFFFFFFF.toInt(), true))
        top.addView(heading, LinearLayout.LayoutParams(0, -2, 1f))
        top.addView(label("PROFILE  •  LOCAL", 11f, cyan, true))
        main.addView(top)
        gap(main, 18)

        val hero = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(22), dp(16), dp(22), dp(16))
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(0xFF282044.toInt(), 0xFF17172B.toInt(), 0xFF10232B.toInt())
            ).apply { cornerRadius = dp(22).toFloat() }
        }
        hero.addView(label("NOVA  /  JAVA EDITION", 11f, cyan, true))
        hero.addView(label("Your game.\nYour way.", 29f, 0xFFFFFFFF.toInt(), true))
        hero.addView(label("A lightweight home for Minecraft Java on Android.", 12f, muted, false))
        main.addView(hero, LinearLayout.LayoutParams(-1, 0, 1.15f))
        gap(main, 12)

        val lower = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val version = card("GAME VERSION", "1.21.x", "Version selection UI preview")
        lower.addView(version, LinearLayout.LayoutParams(0, -1, 1f))
        val account = card("PLAYER PROFILE", "Offline profile", "Local account setup is next")
        val lp = LinearLayout.LayoutParams(0, -1, 1f).apply { leftMargin = dp(12) }
        lower.addView(account, lp)
        main.addView(lower, LinearLayout.LayoutParams(-1, 0, 0.85f))
        gap(main, 12)

        val play = Button(this).apply {
            text = "PLAY  —  ENGINE NOT CONNECTED"
            isAllCaps = false
            textSize = 13f
            setTextColor(0xFFFFFFFF.toInt())
            background = rounded(0xFF6742C5.toInt(), 14)
            setOnClickListener {
                Toast.makeText(this@MainActivity, "Java runtime and game files are not connected yet.", Toast.LENGTH_LONG).show()
            }
        }
        main.addView(play, LinearLayout.LayoutParams(-1, dp(48)))
        root.addView(main, LinearLayout.LayoutParams(0, -1, 1f))
        setContentView(root)
    }

    private fun card(title: String, value: String, note: String): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(14), dp(12), dp(10))
            background = rounded(panel, 16)
            addView(label(title, 10f, muted, true))
            addView(label(value, 19f, 0xFFFFFFFF.toInt(), true))
            addView(label(note, 10f, muted, false))
        }
    }

    private fun label(value: String, size: Float, color: Int, bold: Boolean): TextView =
        TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            if (bold) setTypeface(typeface, Typeface.BOLD)
        }

    private fun rounded(color: Int, radius: Int) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = dp(radius).toFloat()
    }

    private fun gap(parent: LinearLayout, height: Int) {
        parent.addView(View(this), LinearLayout.LayoutParams(1, dp(height)))
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
