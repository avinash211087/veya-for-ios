package com.veya.app.data.money

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test
import java.math.BigDecimal

class MoneyFormatTest {

    @Test
    fun formatsIndianGrouping() {
        assertEquals("1,23,456.78", MoneyFormat.formatInr(BigDecimal("123456.78")))
        assertEquals("999.00", MoneyFormat.formatInr(BigDecimal("999")))
        assertEquals("1,000.00", MoneyFormat.formatInr(BigDecimal("1000")))
        assertEquals("₹349.00", MoneyFormat.formatInrWithSymbol(BigDecimal("349")))
    }

    @Test
    fun parsesDrCrAndBrackets() {
        val dr = MoneyFormat.parse("1,23,456.78 Dr")!!
        assertEquals(BigDecimal("123456.78"), dr.amount)
        assertEquals(true, dr.isDebitHint)

        val cr = MoneyFormat.parse("₹45,000.00 Cr")!!
        assertEquals(BigDecimal("45000.00"), cr.amount)
        assertEquals(false, cr.isDebitHint)

        val brackets = MoneyFormat.parse("(1,234.50)")!!
        assertEquals(BigDecimal("1234.50"), brackets.amount)
        assertEquals(true, brackets.isDebitHint)
    }

    @Test
    fun parseRejectsUnreadable() {
        assertNull(MoneyFormat.parse(""))
        assertNull(MoneyFormat.parse("not-a-number"))
        assertNull(MoneyFormat.parse("UPI/SWIGGY/YESB"))
    }

    @Test
    fun amountIsBigDecimalNeverDoubleOrFloat() {
        val parsed = MoneyFormat.parse("250")!!
        assertEquals(BigDecimal::class.java, parsed.amount.javaClass)
        val banned = setOf(
            Double::class.javaPrimitiveType,
            Float::class.javaPrimitiveType,
            Double::class.javaObjectType,
            Float::class.javaObjectType,
        )
        MoneyFormat::class.java.declaredMethods.forEach { method ->
            assertFalse(
                "MoneyFormat must not return Double/Float: ${method.name}",
                method.returnType in banned,
            )
            method.parameterTypes.forEach { param ->
                assertFalse(
                    "MoneyFormat must not take Double/Float: ${method.name}",
                    param in banned,
                )
            }
        }
    }
}
