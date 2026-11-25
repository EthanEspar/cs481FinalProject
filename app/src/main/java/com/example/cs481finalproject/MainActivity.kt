package com.example.cs481finalproject

import android.os.Bundle
import android.widget.ArrayAdapter
import androidx.appcompat.app.AppCompatActivity
import com.example.cs481finalproject.databinding.ActivityMainBinding
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    data class Currency(val code: String, val name: String, val symbol: String, val rateToUsd: Double) {
        override fun toString(): String = "$code - $name"
    }

    private val currencies = listOf(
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

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupSpinners()
        setupListeners()

        // Prefill default conversion
        binding.etAmount.setText("100")
        convertCurrency()
    }

    private fun setupSpinners() {
        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            currencies
        )

        binding.spinnerFrom.adapter = adapter
        binding.spinnerTo.adapter = adapter

        // Set default selections: USD (0) -> EUR (1)
        binding.spinnerFrom.setSelection(0)
        binding.spinnerTo.setSelection(1)
    }

    private fun setupListeners() {
        binding.btnConvert.setOnClickListener {
            convertCurrency()
        }

        binding.btnSwap.setOnClickListener {
            val fromPos = binding.spinnerFrom.selectedItemPosition
            val toPos = binding.spinnerTo.selectedItemPosition

            binding.spinnerFrom.setSelection(toPos)
            binding.spinnerTo.setSelection(fromPos)

            convertCurrency()
        }
    }

    private fun convertCurrency() {
        val amountText = binding.etAmount.text?.toString()?.trim()

        if (amountText.isNullOrEmpty()) {
            binding.amountInputLayout.error = getString(R.string.error_invalid_amount)
            return
        }

        val amount = amountText.toDoubleOrNull()
        if (amount == null || amount < 0) {
            binding.amountInputLayout.error = getString(R.string.error_invalid_amount)
            return
        }

        binding.amountInputLayout.error = null

        val fromCurrency = currencies[binding.spinnerFrom.selectedItemPosition]
        val toCurrency = currencies[binding.spinnerTo.selectedItemPosition]

        // Calculate rate: (USD -> To) / (USD -> From)
        val exchangeRate = toCurrency.rateToUsd / fromCurrency.rateToUsd
        val convertedAmount = amount * exchangeRate

        // Format result text based on currency precision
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

        binding.tvResultLabel.text = "$formattedInput ="
        binding.tvResultValue.text = formattedResult
        binding.tvRateDetail.text = rateDetail
    }
}
