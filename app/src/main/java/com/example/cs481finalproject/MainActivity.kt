package com.example.cs481finalproject

import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import androidx.appcompat.app.AppCompatActivity
import com.example.cs481finalproject.controller.CurrencyController
import com.example.cs481finalproject.databinding.ActivityMainBinding
import com.example.cs481finalproject.model.ConversionResult
import com.example.cs481finalproject.view.CurrencyView
import com.example.cs481finalproject.repository.AccountRepository

class MainActivity : AppCompatActivity(), CurrencyView {

    private lateinit var binding: ActivityMainBinding
    private lateinit var controller: CurrencyController
    private val accountRepository = AccountRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Only logged-in users may see the converter
        if (!accountRepository.isLoggedIn(this)) {
            goToLogin()
            return
        }

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.tvWelcome.text = getString(R.string.welcome_user, accountRepository.getLoggedInUser(this))
        binding.btnLogout.setOnClickListener {
            accountRepository.logout(this)
            goToLogin()
        }

        controller = CurrencyController(this)

        setupSpinners()
        setupListeners()

        // Load exchange rates (only makes API request if not already fetched today)
        controller.loadRates(this) {
            // Re-perform conversion with updated exchange rates
            controller.performConversion(
                binding.etAmount.text?.toString(),
                binding.spinnerFrom.selectedItemPosition,
                binding.spinnerTo.selectedItemPosition
            )
        }

        // Fresh screen vs. recreated after a configuration change (e.g., rotation)
        if (savedInstanceState == null) {
            binding.etAmount.setText("100") // Start with default amount of 100
            controller.performConversion(
                binding.etAmount.text?.toString(),
                binding.spinnerFrom.selectedItemPosition,
                binding.spinnerTo.selectedItemPosition
            ) // Shows default USD to EUR result
        } else {
            restoreState(savedInstanceState)
        }
    }

    // Called when saving screen's current state (e.g., orientation change)
    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        // Activity may have redirected to login before the layout was created
        if (!::binding.isInitialized) return

        outState.putString(KEY_AMOUNT, binding.etAmount.text?.toString())
        outState.putInt(KEY_FROM_POSITION, binding.spinnerFrom.selectedItemPosition)
        outState.putInt(KEY_TO_POSITION, binding.spinnerTo.selectedItemPosition)
        outState.putString(KEY_RESULT_LABEL, binding.tvResultLabel.text.toString())
        outState.putString(KEY_RESULT_VALUE, binding.tvResultValue.text.toString())
        outState.putString(KEY_RATE_DETAIL, binding.tvRateDetail.text.toString())
    }

    // Restores everything saved in onSaveInstanceState so the screen looks the same after rotating
    private fun restoreState(state: Bundle) {
        binding.etAmount.setText(state.getString(KEY_AMOUNT, ""))
        binding.spinnerFrom.setSelection(state.getInt(KEY_FROM_POSITION, 0))
        binding.spinnerTo.setSelection(state.getInt(KEY_TO_POSITION, 1))
        binding.tvResultLabel.text = state.getString(KEY_RESULT_LABEL)
        binding.tvResultValue.text = state.getString(KEY_RESULT_VALUE)
        binding.tvRateDetail.text = state.getString(KEY_RATE_DETAIL)
    }

    companion object {
        // Bundle keys for saving/restoring state across configuration changes
        private const val KEY_AMOUNT = "amount"
        private const val KEY_FROM_POSITION = "fromPosition"
        private const val KEY_TO_POSITION = "toPosition"
        private const val KEY_RESULT_LABEL = "resultLabel"
        private const val KEY_RESULT_VALUE = "resultValue"
        private const val KEY_RATE_DETAIL = "rateDetail"
    }

    private fun goToLogin() {
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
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
        binding.tvResultLabel.text = getString(R.string.result_label_format, result.formattedInput)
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
