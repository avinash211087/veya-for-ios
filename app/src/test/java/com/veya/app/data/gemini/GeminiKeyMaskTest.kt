package com.veya.app.data.gemini

import org.junit.Assert.assertEquals
import org.junit.Test

class GeminiKeyMaskTest {

    @Test
    fun blankIsEmpty() {
        assertEquals("", GeminiKeyStore.maskApiKey(null))
        assertEquals("", GeminiKeyStore.maskApiKey(""))
        assertEquals("", GeminiKeyStore.maskApiKey("   "))
    }

    @Test
    fun shortKeysFullyMasked() {
        assertEquals("••••••••", GeminiKeyStore.maskApiKey("abcd"))
        assertEquals("••••••••", GeminiKeyStore.maskApiKey("12345678"))
    }

    @Test
    fun longKeysShowPrefixAndSuffix() {
        assertEquals("AIza••••WXYZ", GeminiKeyStore.maskApiKey("AIzaSyTestKeyValueWXYZ"))
    }
}
