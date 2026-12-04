package com.veya.app.data.gemini

import org.junit.Assert.assertEquals
import org.junit.Test

class GeminiModelResolverTest {

    @Test
    fun emptyFallsBackToDefault() {
        assertEquals(GeminiModelResolver.DEFAULT_MODEL, GeminiModelResolver.pickBest(emptyList()))
    }

    @Test
    fun prefersFlashOverPro() {
        val pick = GeminiModelResolver.pickBest(
            listOf("models/gemini-1.5-pro", "models/gemini-2.0-flash", "models/gemini-pro"),
        )
        assertEquals("gemini-2.0-flash", pick)
    }

    @Test
    fun prefersNewerFlashWhenPresent() {
        val pick = GeminiModelResolver.pickBest(
            listOf("gemini-1.5-flash", "gemini-2.5-flash", "gemini-2.0-flash"),
        )
        assertEquals("gemini-2.5-flash", pick)
    }

    @Test
    fun normalizesModelsPrefix() {
        assertEquals("gemini-2.0-flash", GeminiModelResolver.normalizeName("models/gemini-2.0-flash"))
    }

    @Test
    fun fallsBackToAnyFlashThenFirst() {
        assertEquals(
            "custom-flash-x",
            GeminiModelResolver.pickBest(listOf("other-model", "custom-flash-x")),
        )
        assertEquals(
            "only-one",
            GeminiModelResolver.pickBest(listOf("only-one")),
        )
    }
}
