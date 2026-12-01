package com.example.cs481finalproject.controller

import com.example.cs481finalproject.model.CurrencyModel
import com.example.cs481finalproject.view.CurrencyView

class CurrencyController(
    private val view: CurrencyView,
    private val model: CurrencyModel = CurrencyModel()
) {

    val currencies get() = model.currencies

    fun performConversion(amountText: String?, fromPosition: Int, toPosition: Int) {
        val trimmedAmount = amountText?.trim()

        if (trimmedAmount.isNullOrEmpty()) {
            view.showError("Please enter a valid amount")
            return
        }

        val amount = trimmedAmount.toDoubleOrNull()
        if (amount == null || amount < 0) {
            view.showError("Please enter a valid amount")
            return
        }

        view.clearError()

        if (fromPosition !in model.currencies.indices || toPosition !in model.currencies.indices) {
            return
        }

        val fromCurrency = model.currencies[fromPosition]
        val toCurrency = model.currencies[toPosition]

        val result = model.convert(amount, fromCurrency, toCurrency)
        view.showResult(result)
    }

    fun swapCurrencies(fromPosition: Int, toPosition: Int, amountText: String?) {
        view.updateSpinnerSelections(toPosition, fromPosition)
        performConversion(amountText, toPosition, fromPosition)
    }
}
