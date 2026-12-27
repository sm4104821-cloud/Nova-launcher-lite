package com.nova.launcher

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Test

class OptionsTxtMergerTest {
    @Test
    fun preservesUnknownOptionsAndUpdatesSupportedValues() {
        val result = OptionsTxtMerger.merge(
            listOf("lang:en_us", "sound:0.8", "renderDistance:4", "custom:value:with:colons"),
            JSONObject().put("renderDistance", 12).put("fpsLimit", 90)
                .put("graphics", "fancy").put("vsync", true)
        ).toSet()

        assertEquals(setOf(
            "lang:en_us", "sound:0.8", "custom:value:with:colons",
            "renderDistance:12", "maxFps:90", "graphics:fancy", "enableVsync:true"
        ), result)
    }

    @Test
    fun clampsNumericValuesAndRejectsUnknownGraphicsMode() {
        val result = OptionsTxtMerger.merge(
            emptyList(),
            JSONObject().put("renderDistance", 99).put("fpsLimit", 1)
                .put("graphics", "ultra").put("vsync", false)
        ).toSet()

        assertEquals(setOf(
            "renderDistance:16", "maxFps:30", "graphics:fast", "enableVsync:false"
        ), result)
    }
}
