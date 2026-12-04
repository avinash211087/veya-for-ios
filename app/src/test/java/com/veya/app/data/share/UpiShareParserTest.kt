package com.veya.app.data.share

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import java.math.BigDecimal
import java.time.LocalDate

class UpiShareParserTest {

    @Test
    fun parsesGpayStyleReceipt() {
        val text = """
            Paid ₹349.00
            To Swiggy
            2 Nov 2026
            UPI Ref 123456789012
        """.trimIndent()
        val parsed = UpiShareParser.parse(text)
        assertEquals(BigDecimal("349.00"), parsed.amount)
        assertEquals("Swiggy", parsed.payee)
        assertEquals(LocalDate.of(2026, 11, 2), parsed.date)
        assertEquals("123456789012", parsed.upiReference)
    }

    @Test
    fun parsesPhonePeStyle() {
        val text = "Sent Rs 1,299 to Amazon on 10/11/2026 UTR: 998877665544"
        val parsed = UpiShareParser.parse(text)
        assertEquals(BigDecimal("1299.00"), parsed.amount)
        assertNotNull(parsed.payee)
        assertEquals("998877665544", parsed.upiReference)
    }
}
