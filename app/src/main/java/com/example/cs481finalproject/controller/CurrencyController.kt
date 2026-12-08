package com.example.cs481finalproject.controller

import android.content.Context
import com.example.cs481finalproject.config.ExchangeRateConfig
import com.example.cs481finalproject.model.CurrencyModel
import com.example.cs481finalproject.repository.AccountRepository
import com.example.cs481finalproject.repository.ConversionHistoryRepository
import com.example.cs481finalproject.repository.ExchangeRateRepository
import com.example.cs481finalproject.view.CurrencyView
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class CurrencyController(
    private val view: CurrencyView,
    private val model: CurrencyModel = CurrencyModel(),
    private val repository: ExchangeRateRepository = ExchangeRateRepository(),
    private val accountRepository: AccountRepository = AccountRepository(),
    private val conversionHistoryRepository: ConversionHistoryRepository = ConversionHistoryRepository()
) {

    val currencies get() = model.currencies

    /**
     * Checks if a request was made today. If not, fetches the latest rates from ExchangeRate-API
     * and updates the model. If a request was already made today, uses cached rates.
     */
    fun loadRates(
        context: Context,
        apiKey: String = ExchangeRateConfig.API_KEY,
        onComplete: (() -> Unit)? = null
    ) {
        val trackedCodes = model.currencies.map { it.code }

        // Check for cached rates immediately first if available
        val cachedRates = repository.getCachedRates(context, trackedCodes)
        if (cachedRates.isNotEmpty()) {
            model.updateRates(cachedRates)
        }

        // Fetch from network if not already fetched today
        CoroutineScope(Dispatchers.Main).launch {
            val updatedRates = repository.fetchRatesIfNeeded(context, apiKey, trackedCodes)
            if (updatedRates != null && updatedRates.isNotEmpty()) {
                model.updateRates(updatedRates)
            }
            onComplete?.invoke()
        }
    }

    /**
     * Performs currency conversion and displays the result on screen.
     * Does NOT save to database automatically.
     */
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

    /**
     * Saves the current conversion record to AWS DynamoDB when the user taps "Save Conversion".
     */
    fun saveCurrentConversion(
        context: Context,
        amountText: String?,
        fromPosition: Int,
        toPosition: Int,
        onSaveFinished: ((Boolean) -> Unit)? = null
    ) {
        val trimmedAmount = amountText?.trim()

        if (trimmedAmount.isNullOrEmpty()) {
            view.showError("Please enter a valid amount")
            onSaveFinished?.invoke(false)
            return
        }

        val amount = trimmedAmount.toDoubleOrNull()
        if (amount == null || amount < 0) {
            view.showError("Please enter a valid amount")
            onSaveFinished?.invoke(false)
            return
        }

        view.clearError()

        if (fromPosition !in model.currencies.indices || toPosition !in model.currencies.indices) {
            onSaveFinished?.invoke(false)
            return
        }

        val fromCurrency = model.currencies[fromPosition]
        val toCurrency = model.currencies[toPosition]
        val exchangeRate = toCurrency.rateToUsd / fromCurrency.rateToUsd
        val convertedAmount = amount * exchangeRate

        val userID = accountRepository.getLoggedInAccountId(context)
        if (userID == null) {
            onSaveFinished?.invoke(false)
            return
        }

        CoroutineScope(Dispatchers.Main).launch {
            val success = withContext(Dispatchers.IO) {
                conversionHistoryRepository.saveConversion(
                    context = context,
                    userID = userID,
                    originalAmount = amount,
                    fromCurrency = fromCurrency.symbol,
                    convertedAmount = convertedAmount,
                    toCurrency = toCurrency.symbol,
                    exchangeRate = exchangeRate
                )
            }
            onSaveFinished?.invoke(success)
        }
    }

    fun swapCurrencies(fromPosition: Int, toPosition: Int, amountText: String?) {
        view.updateSpinnerSelections(toPosition, fromPosition)
        performConversion(amountText, toPosition, fromPosition)
    }
}
