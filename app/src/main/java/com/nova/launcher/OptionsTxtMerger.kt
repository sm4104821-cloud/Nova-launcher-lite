package com.nova.launcher

/** Pure options.txt transformation so the mapping can be unit-tested without Android storage. */
internal object OptionsTxtMerger {
    fun merge(
        lines: List<String>,
        renderDistance: Int,
        fpsLimit: Int,
        graphics: String,
        vsync: Boolean
    ): List<String> {
        val values = linkedMapOf<String, String>()
        lines.forEach { line ->
            val split = line.indexOf(':')
            if (split > 0) values[line.substring(0, split)] = line.substring(split + 1)
        }

        values["renderDistance"] = renderDistance.coerceIn(2, 16).toString()
        values["maxFps"] = fpsLimit.coerceIn(30, 120).toString()
        values["graphics"] = graphics.takeIf { it in setOf("fast", "fancy", "fabulous") } ?: "fast"
        values["enableVsync"] = vsync.toString()
        return values.map { (key, value) -> "$key:$value" }
    }
}
