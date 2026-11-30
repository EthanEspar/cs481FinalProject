package com.example.cs481finalproject

import android.os.Bundle
import android.widget.ArrayAdapter
import androidx.appcompat.app.AppCompatActivity
import com.example.cs481finalproject.controller.CurrencyController
import com.example.cs481finalproject.databinding.ActivityMainBinding
import com.example.cs481finalproject.model.ConversionResult
import com.example.cs481finalproject.view.CurrencyView

class MainActivity : AppCompatActivity(), CurrencyView {

    private lateinit var binding: ActivityMainBinding
    private lateinit var controller: CurrencyController

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        controller = CurrencyController(this)

        setupSpinners()
        setupListeners()

        // Prefill default amount and trigger initial conversion
        binding.etAmount.setText("100")
        controller.performConversion(
            binding.etAmount.text.toString(),
            binding.spinnerFrom.selectedItemPosition,
            binding.spinnerTo.selectedItemPosition
        )
    }

    private fun setupSpinners() {
        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            controller.currencies
        )

        binding.spinnerFrom.adapter = adapter
        binding.spinnerTo.adapter = adapter

        // Set default selections: USD (0) -> EUR (1)
        binding.spinnerFrom.setSelection(0)
        binding.spinnerTo.setSelection(1)
    }

    private fun setupListeners() {
        binding.btnConvert.setOnClickListener {
            controller.performConversion(
                binding.etAmount.text?.toString(),
                binding.spinnerFrom.selectedItemPosition,
                binding.spinnerTo.selectedItemPosition
            )
        }

        binding.btnSwap.setOnClickListener {
            controller.swapCurrencies(
                binding.spinnerFrom.selectedItemPosition,
                binding.spinnerTo.selectedItemPosition,
                binding.etAmount.text?.toString()
            )
        }
    }

    // --- CurrencyView Implementation ---

    override fun showResult(result: ConversionResult) {
        binding.tvResultLabel.text = "${result.formattedInput} ="
        binding.tvResultValue.text = result.formattedResult
        binding.tvRateDetail.text = result.rateDetail
    }

    override fun showError(errorMessage: String) {
        binding.amountInputLayout.error = errorMessage
    }

    override fun clearError() {
        binding.amountInputLayout.error = null
    }

    override fun updateSpinnerSelections(fromPosition: Int, toPosition: Int) {
        binding.spinnerFrom.setSelection(fromPosition)
        binding.spinnerTo.setSelection(toPosition)
    }
}
