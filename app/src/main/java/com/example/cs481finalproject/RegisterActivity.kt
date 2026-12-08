package com.example.cs481finalproject

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import androidx.appcompat.app.AppCompatActivity
import com.example.cs481finalproject.controller.AuthController
import com.example.cs481finalproject.databinding.ActivityRegisterBinding
import com.example.cs481finalproject.view.AuthView

/**
 * Register activity presenting user account creation form in MVC architecture.
 * Implements AuthView and delegates account registration to AuthController.
 */
class RegisterActivity : AppCompatActivity(), AuthView {

    private lateinit var binding: ActivityRegisterBinding
    private lateinit var controller: AuthController

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        controller = AuthController(this)

        binding.btnRegister.setOnClickListener { attemptRegister() }

        binding.etConfirmPassword.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                attemptRegister()
                true
            } else false
        }

        binding.tvGoToLogin.setOnClickListener { finish() }
    }

    private fun attemptRegister() {
        controller.register(
            this,
            binding.etUsername.text?.toString(),
            binding.etPassword.text?.toString(),
            binding.etConfirmPassword.text?.toString()
        )
    }

    override fun onDestroy() {
        super.onDestroy()
        controller.cancel()
    }

    // --- AuthView Implementation ---

    override fun showUsernameError(message: String) {
        binding.usernameInputLayout.error = message
    }

    override fun showPasswordError(message: String) {
        binding.passwordInputLayout.error = message
    }

    override fun showConfirmPasswordError(message: String) {
        binding.confirmPasswordInputLayout.error = message
    }

    override fun clearErrors() {
        binding.usernameInputLayout.error = null
        binding.passwordInputLayout.error = null
        binding.confirmPasswordInputLayout.error = null
    }

    override fun setLoading(isLoading: Boolean) {
        binding.progressIndicator.visibility = if (isLoading) View.VISIBLE else View.GONE
        binding.btnRegister.isEnabled = !isLoading
    }

    override fun onAuthSuccess(username: String) {
        val intent = Intent(this, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}
