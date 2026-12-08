package com.example.cs481finalproject.view

import com.example.cs481finalproject.model.ConversionResult

/**
 * View interface for the Currency Converter tab in MVC architecture.
 */
interface CurrencyView {
    fun showResult(result: ConversionResult)
    fun showError(errorMessage: String)
    fun clearError()
    fun updateSpinnerSelections(fromPosition: Int, toPosition: Int)
}
