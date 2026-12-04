package com.veya.app.ui.money

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.math.BigDecimal

class InrFormatTest {

    @Test
    fun formatsIndianGrouping() {
        assertEquals("1,23,456.78", formatInr(BigDecimal("123456.78")))
        assertEquals("999.00", formatInr(BigDecimal("999")))
        assertEquals("1,000.00", formatInr(BigDecimal("1000")))
        assertEquals("12,34,567.89", formatInr(BigDecimal("1234567.89")))
    }

    @Test
    fun formatsWithSymbol() {
        assertEquals("₹349.00", formatInrWithSymbol(BigDecimal("349")))
    }

    @Test
    fun parsesCommonInputs() {
        assertEquals(BigDecimal("123456.78"), parseInr("₹1,23,456.78"))
        assertEquals(BigDecimal("250.00"), parseInr("250"))
        assertNull(parseInr(""))
        assertNull(parseInr("not-a-number"))
    }
}
