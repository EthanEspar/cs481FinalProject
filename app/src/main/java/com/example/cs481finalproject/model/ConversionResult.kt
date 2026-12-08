package com.example.cs481finalproject.model

/**
 * Model class holding formatted currency conversion results for presentation.
 */
data class ConversionResult(
    val formattedInput: String,
    val formattedResult: String,
    val rateDetail: String
)
