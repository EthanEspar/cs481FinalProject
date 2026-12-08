package com.example.cs481finalproject.model

import java.util.Locale

/**
 * Model class holding supported currencies and executing conversion math calculations in MVC architecture.
 */
class CurrencyModel {

    /**
     * List of tracked currencies supported by the application.
     */
    var currencies: List<Currency> = listOf(
        Currency("USD", "US Dollar", "$", 1.0),
        Currency("EUR", "Euro", "€", 0.92),
        Currency("GBP", "British Pound", "£", 0.79),
        Currency("JPY", "Japanese Yen", "¥", 155.20),
        Currency("CAD", "Canadian Dollar", "CA$", 1.36),
        Currency("AUD", "Australian Dollar", "A$", 1.51),
        Currency("CHF", "Swiss Franc", "CHF", 0.91),
        Currency("CNY", "Chinese Yuan", "¥", 7.23),
        Currency("INR", "Indian Rupee", "₹", 83.30),
        Currency("MXN", "Mexican Peso", "MX$", 16.70),
        Currency("BRL", "Brazilian Real", "R$", 5.15),
        Currency("KRW", "South Korean Won", "₩", 1365.0)
    )
        private set

    /**
     * Updates rates for tracked currencies present in the project.
     */
    fun updateRates(newRates: Map<String, Double>) {
        currencies = currencies.map { currency ->
            val updatedRate = newRates[currency.code]
            if (updatedRate != null && updatedRate > 0) {
                currency.copy(rateToUsd = updatedRate)
            } else {
                currency
            }
        }
    }

    /**
     * Performs calculation to convert an amount between two currencies.
     */
    fun convert(amount: Double, fromCurrency: Currency, toCurrency: Currency): ConversionResult {
        val exchangeRate = toCurrency.rateToUsd / fromCurrency.rateToUsd
        val convertedAmount = amount * exchangeRate

        val isZeroDecimalCurrency = toCurrency.code in listOf("JPY", "KRW")
        val formattedResult = if (isZeroDecimalCurrency) {
            String.format(Locale.US, "%s %,.0f %s", toCurrency.symbol, convertedAmount, toCurrency.code)
        } else {
            String.format(Locale.US, "%s %,.2f %s", toCurrency.symbol, convertedAmount, toCurrency.code)
        }

        val formattedInput = if (fromCurrency.code in listOf("JPY", "KRW")) {
            String.format(Locale.US, "%s %,.0f %s", fromCurrency.symbol, amount, fromCurrency.code)
        } else {
            String.format(Locale.US, "%s %,.2f %s", fromCurrency.symbol, amount, fromCurrency.code)
        }

        val rateDetail = String.format(
            Locale.US,
            "1 %s = %.4f %s",
            fromCurrency.code,
            exchangeRate,
            toCurrency.code
        )

        return ConversionResult(formattedInput, formattedResult, rateDetail)
    }
}
