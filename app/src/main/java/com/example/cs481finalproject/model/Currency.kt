package com.example.cs481finalproject.model

/**
 * Model class representing a currency with code, name, symbol, and exchange rate relative to USD.
 */
data class Currency(
    val code: String,
    val name: String,
    val symbol: String,
    val rateToUsd: Double
) {
    override fun toString(): String = "$code - $name"
}
