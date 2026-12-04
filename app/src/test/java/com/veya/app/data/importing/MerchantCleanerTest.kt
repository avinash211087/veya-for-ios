package com.veya.app.data.importing

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MerchantCleanerTest {

    @Test
    fun extractsSwiggyFromUpiPath() {
        val result = MerchantCleaner.clean("UPI/DR/412345678901/SWIGGY/YESB/swiggy@ybl")
        assertEquals("Swiggy", result.merchant)
        assertEquals("412345678901", result.reference)
        assertEquals("upi", result.referenceNamespace)
    }

    @Test
    fun atmBecomesWithdrawal() {
        val result = MerchantCleaner.clean("ATM WDL HDFC 123456")
        assertEquals("ATM Withdrawal", result.merchant)
    }

    @Test
    fun dropsNeftPrefix() {
        val result = MerchantCleaner.clean("NEFT/AMAZON PAY INDIA")
        assertEquals("Amazon Pay India", result.merchant)
        assertNull(result.reference)
    }
}
