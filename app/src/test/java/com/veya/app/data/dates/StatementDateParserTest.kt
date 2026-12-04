package com.veya.app.data.dates

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId
import java.util.TimeZone

class StatementDateParserTest {

    @Test
    fun dayFirstByDefaultForAmbiguous() {
        val result = StatementDateParser.parse("03/04/2026")
        assertEquals(LocalDate.of(2026, 4, 3), result.date)
        assertEquals(DateOrder.DayFirst, result.order)
        assertEquals(false, result.needsCorrection)
    }

    @Test
    fun monthFirstOnlyWithEvidence() {
        val evidence = StatementDateParser.inferOrder(
            listOf("01/15/2026", "02/20/2026", "03/04/2026"),
        )
        assertEquals(DateOrder.MonthFirst, evidence)

        val result = StatementDateParser.parse("03/04/2026", evidenceOrder = evidence)
        assertEquals(LocalDate.of(2026, 3, 4), result.date)
        assertEquals(DateOrder.MonthFirst, result.order)
    }

    @Test
    fun mixedEvidenceNeedsCorrection() {
        val order = StatementDateParser.inferOrder(
            listOf("15/01/2026", "01/20/2026"),
        )
        assertEquals(DateOrder.Ambiguous, order)

        val result = StatementDateParser.parse("03/04/2026", evidenceOrder = DateOrder.Ambiguous)
        assertNull(result.date)
        assertTrue(result.needsCorrection)
    }

    @Test
    fun unambiguousDayAbove12() {
        val result = StatementDateParser.parse("25/03/2026")
        assertEquals(LocalDate.of(2026, 3, 25), result.date)
        assertEquals(DateOrder.DayFirst, result.order)
    }

    @Test
    fun dateNeverShiftsWithPhoneTimeZone() {
        val previous = TimeZone.getDefault()
        try {
            TimeZone.setDefault(TimeZone.getTimeZone("America/Los_Angeles"))
            val west = StatementDateParser.parse("01/11/2026").date
            TimeZone.setDefault(TimeZone.getTimeZone("Asia/Kolkata"))
            val india = StatementDateParser.parse("01/11/2026").date
            TimeZone.setDefault(TimeZone.getTimeZone("Pacific/Auckland"))
            val east = StatementDateParser.parse("01/11/2026").date

            assertEquals(LocalDate.of(2026, 11, 1), west)
            assertEquals(west, india)
            assertEquals(west, east)
            assertEquals(ZoneId.of("Asia/Kolkata"), StatementDateParser.indiaZone)
        } finally {
            TimeZone.setDefault(previous)
        }
    }
}
