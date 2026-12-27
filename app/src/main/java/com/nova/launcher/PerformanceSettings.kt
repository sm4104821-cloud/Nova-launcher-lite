package com.nova.launcher

import android.content.Context
import org.json.JSONObject

/** Persisted graphics preferences. The game renderer must consume these values before they affect gameplay. */
class PerformanceSettings(context: Context) {
    private val prefs = context.getSharedPreferences("nova_performance", Context.MODE_PRIVATE)

    fun read(): JSONObject = JSONObject().apply {
        put("resolutionScale", prefs.getInt("resolutionScale", 100))
        put("renderDistance", prefs.getInt("renderDistance", 8))
        put("fpsLimit", prefs.getInt("fpsLimit", 60))
        put("graphics", prefs.getString("graphics", "fast"))
        put("renderer", prefs.getString("renderer", "auto"))
        put("vsync", prefs.getBoolean("vsync", false))
    }

    fun save(input: JSONObject): JSONObject {
        val scale = input.optInt("resolutionScale", 100).coerceIn(50, 100)
        val distance = input.optInt("renderDistance", 8).coerceIn(2, 16)
        val fps = input.optInt("fpsLimit", 60).coerceIn(30, 120)
        val graphics = input.optString("graphics", "fast").takeIf { it in setOf("fast", "fancy", " fabulous") }?.trim()
            ?.takeIf { it in setOf("fast", "fancy", "fabulous") } ?: "fast"
        val renderer = input.optString("renderer", "auto").takeIf { it in setOf("auto", "opengles", "vulkan") } ?: "auto"
        val vsync = input.optBoolean("vsync", false)
        prefs.edit()
            .putInt("resolutionScale", scale)
            .putInt("renderDistance", distance)
            .putInt("fpsLimit", fps)
            .putString("graphics", graphics)
            .putString("renderer", renderer)
            .putBoolean("vsync", vsync)
            .apply()
        return read()
    }
}