package com.veya.app.data.export

import com.veya.app.data.sample.SampleData
import com.veya.app.data.seed.DefaultCategories
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.YearMonth

class CsvExporterTest {

    @Test
    fun exportsHeaderAndSampleRows() {
        val csv = CsvExporter.export(
            transactions = SampleData.transactions(anchorMonth = YearMonth.of(2026, 11)),
            accounts = listOf(SampleData.account()),
            categories = DefaultCategories.all,
        )
        assertTrue(csv.startsWith("date,direction,amount,merchant,category,account,note,reference"))
        assertTrue(csv.contains("Swiggy"))
        assertTrue(csv.contains("349.00"))
        assertTrue(csv.contains("HDFC Savings"))
    }
}
