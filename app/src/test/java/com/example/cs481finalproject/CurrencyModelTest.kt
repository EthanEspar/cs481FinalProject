package com.example.cs481finalproject

import com.example.cs481finalproject.model.CurrencyModel
import org.junit.Assert.assertEquals
import org.junit.Test

class CurrencyModelTest {

    @Test
    fun testUpdateRatesOnlyUpdatesTrackedCurrencies() {
        val model = CurrencyModel()

        // Rates map with tracked and untracked currency codes (matching ExchangeRate-API output)
        val apiRates = mapOf(
            "USD" to 1.0,
            "EUR" to 0.9193,
            "GBP" to 0.7674,
            "AED" to 3.6725, // Untracked
            "AFN" to 66.8603 // Untracked
        )

        model.updateRates(apiRates)

        // Verify EUR rate was updated to 0.9193
        val eur = model.currencies.find { it.code == "EUR" }
        assertEquals(0.9193, eur?.rateToUsd ?: 0.0, 0.0001)

        // Verify GBP rate was updated to 0.7674
        val gbp = model.currencies.find { it.code == "GBP" }
        assertEquals(0.7674, gbp?.rateToUsd ?: 0.0, 0.0001)

        // Verify no extra currencies were added
        assertEquals(12, model.currencies.size)
    }
}
