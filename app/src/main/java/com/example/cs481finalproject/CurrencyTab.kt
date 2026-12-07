package com.example.cs481finalproject

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import com.example.cs481finalproject.controller.CurrencyController
import com.example.cs481finalproject.databinding.ActivityMainBinding
import com.example.cs481finalproject.databinding.FragmentCurrencyTabBinding
import com.example.cs481finalproject.model.ConversionResult
import com.example.cs481finalproject.view.CurrencyView

class CurrencyTab : Fragment(), CurrencyView {
    private lateinit var binding: FragmentCurrencyTabBinding
    private lateinit var controller: CurrencyController

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = FragmentCurrencyTabBinding.inflate(layoutInflater)
//        setContentView(binding.root)

        controller = CurrencyController(this)

        setupSpinners()
        setupListeners()

        // Load exchange rates (only makes API request if not already fetched today)
        controller.loadRates(binding.root.context) {
            // Re-perform conversion with updated exchange rates
            controller.performConversion(
                binding.etAmount.text?.toString(),
                binding.spinnerFrom.selectedItemPosition,
                binding.spinnerTo.selectedItemPosition
            )
        }

        // Saves the instance state for phone rotations
        // Null check if there's no saved conversions (fresh screen)
        if (savedInstanceState == null) {
            binding.etAmount.setText("100") // Start with default amount of 100
            controller.performConversion(
                binding.etAmount.text?.toString(),
                binding.spinnerFrom.selectedItemPosition,
                binding.spinnerTo.selectedItemPosition
            ) // Shows default USD to EUR result
        } else {
            // Restores saved values from previous screen rotation
            binding.tvResultLabel.text = savedInstanceState.getString("resultLabel")
            binding.tvResultValue.text = savedInstanceState.getString("resultValue")
            binding.tvRateDetail.text = savedInstanceState.getString("rateDetail")
        }

//        return binding.root
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
//        return inflater.inflate(R.layout.fragment_currency_tab, container, false)
        return binding.root
    }

    // Called when saving screen's current state (e.g., orientation change)
    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString("resultLabel", binding.tvResultLabel.text.toString())
        outState.putString("resultValue", binding.tvResultValue.text.toString())
        outState.putString("rateDetail", binding.tvRateDetail.text.toString())
    }

    private fun setupSpinners() {
        val adapter = ArrayAdapter(
            binding.root.context,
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