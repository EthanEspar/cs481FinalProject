package com.example.cs481finalproject.repository

import android.content.Context
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

class ExchangeRateRepository {

    companion object {
        private const val TAG = "ExchangeRateRepo"
        private const val PREFS_NAME = "exchange_rate_prefs"
        private const val KEY_LAST_FETCH_DATE = "last_fetch_date"
        private const val KEY_RATE_PREFIX = "rate_"
        private const val BASE_URL = "https://v6.exchangerate-api.com/v6/"
    }

    private fun getTodayUtcDateString(): String {
        val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        formatter.timeZone = TimeZone.getTimeZone("UTC")
        return formatter.format(Date())
    }

    /**
     * Checks whether a successful API request has already been made today.
     */
    fun isRequestMadeToday(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val lastFetchDate = prefs.getString(KEY_LAST_FETCH_DATE, null)
        return lastFetchDate == getTodayUtcDateString()
    }

    /**
     * Reads cached exchange rates from SharedPreferences for the given currency codes.
     */
    fun getCachedRates(context: Context, currencyCodes: List<String>): Map<String, Double> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val rates = mutableMapOf<String, Double>()
        for (code in currencyCodes) {
            val key = KEY_RATE_PREFIX + code
            if (prefs.contains(key)) {
                val rate = prefs.getFloat(key, -1f).toDouble()
                if (rate > 0) {
                    rates[code] = rate
                }
            }
        }
        return rates
    }

    /**
     * Saves updated exchange rates and today's date to SharedPreferences.
     */
    fun saveRates(context: Context, rates: Map<String, Double>) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val editor = prefs.edit()
        for ((code, rate) in rates) {
            editor.putFloat(KEY_RATE_PREFIX + code, rate.toFloat())
        }
        editor.putString(KEY_LAST_FETCH_DATE, getTodayUtcDateString())
        editor.apply()
    }

    /**
     * Fetches exchange rates from ExchangeRate-API if a request hasn't been made today.
     * Returns a map of currency code to rate, or cached/null if fetch was skipped/failed.
     */
    suspend fun fetchRatesIfNeeded(
        context: Context,
        apiKey: String,
        targetCurrencyCodes: List<String>
    ): Map<String, Double>? = withContext(Dispatchers.IO) {
        if (isRequestMadeToday(context)) {
            Log.d(TAG, "API request already made today (${getTodayUtcDateString()}). Skipping network request.")
            return@withContext getCachedRates(context, targetCurrencyCodes)
        }

        if (apiKey.isBlank() || apiKey == "YOUR_API_KEY") {
            Log.w(TAG, "API key is not configured. Please set a valid API key in ExchangeRateConfig.API_KEY.")
            return@withContext getCachedRates(context, targetCurrencyCodes).ifEmpty { null }
        }

        try {
            val requestUrl = "$BASE_URL$apiKey/latest/USD"
            Log.d(TAG, "Sending API request to ExchangeRate-API...")
            val url = URL(requestUrl)
            val connection = url.openConnection() as HttpURLConnection
            connection.requestMethod = "GET"
            connection.connectTimeout = 10000
            connection.readTimeout = 10000

            val responseCode = connection.responseCode
            if (responseCode == HttpURLConnection.HTTP_OK) {
                val reader = BufferedReader(InputStreamReader(connection.inputStream))
                val responseStr = reader.use { it.readText() }
                connection.disconnect()

                val jsonObject = JSONObject(responseStr)
                val result = jsonObject.optString("result")
                if (result == "success") {
                    val conversionRatesObj = jsonObject.getJSONObject("conversion_rates")
                    val updatedRates = mutableMapOf<String, Double>()

                    // Filter and extract only the currency codes we use in the project
                    for (code in targetCurrencyCodes) {
                        if (conversionRatesObj.has(code)) {
                            updatedRates[code] = conversionRatesObj.getDouble(code)
                        }
                    }

                    // Save rates and update last fetch date
                    saveRates(context, updatedRates)
                    Log.d(TAG, "Successfully fetched and saved exchange rates for ${updatedRates.size} currencies.")
                    return@withContext updatedRates
                } else {
                    Log.e(TAG, "API returned non-success result: $result")
                }
            } else {
                Log.e(TAG, "HTTP request failed with code: $responseCode")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error fetching exchange rates", e)
        }

        // Return cached rates if network request failed
        return@withContext getCachedRates(context, targetCurrencyCodes).ifEmpty { null }
    }
}
