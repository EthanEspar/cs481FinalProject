package com.example.cs481finalproject.model

data class Currency(
    val code: String,
    val name: String,
    val symbol: String,
    val rateToUsd: Double
) {
    override fun toString(): String = "$code - $name"
}
