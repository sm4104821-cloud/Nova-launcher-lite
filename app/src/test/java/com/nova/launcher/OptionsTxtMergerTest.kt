package com.nova.launcher

import org.junit.Assert.assertEquals
import org.junit.Test

class OptionsTxtMergerTest {
    @Test
    fun preservesUnknownOptionsAndUpdatesSupportedValues() {
        val result = OptionsTxtMerger.merge(
            listOf("lang:en_us", "sound:0.8", "renderDistance:4", "custom:value:with:colons"),
            renderDistance = 12,
            fpsLimit = 90,
            graphics = "fancy",
            vsync = true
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
            renderDistance = 99,
            fpsLimit = 1,
            graphics = "ultra",
            vsync = false
        ).toSet()

        assertEquals(setOf(
            "renderDistance:16", "maxFps:30", "graphics:fast", "enableVsync:false"
        ), result)
    }
}
