package com.nova.launcher

import org.json.JSONObject

/** Pure options.txt transformation so the mapping can be unit-tested without Android storage. */
internal object OptionsTxtMerger {
    fun merge(lines: List<String>, settings: JSONObject): List<String> {
        val values = linkedMapOf<String, String>()
        lines.forEach { line ->
            val split = line.indexOf(':')
            if (split > 0) values[line.substring(0, split)] = line.substring(split + 1)
        }

        values["renderDistance"] = settings.optInt("renderDistance", 8).coerceIn(2, 16).toString()
        values["maxFps"] = settings.optInt("fpsLimit", 60).coerceIn(30, 120).toString()
        values["graphics"] = settings.optString("graphics", "fast")
            .takeIf { it in setOf("fast", "fancy", "fabulous") } ?: "fast"
        values["enableVsync"] = settings.optBoolean("vsync", false).toString()
        return values.map { (key, value) -> "$key:$value" }
    }
}
