package com.example.cs481finalproject

import android.content.Intent
import android.os.Bundle
import android.view.inputmethod.EditorInfo
import androidx.appcompat.app.AppCompatActivity
import com.example.cs481finalproject.controller.AuthController
import com.example.cs481finalproject.databinding.ActivityLoginBinding
import com.example.cs481finalproject.view.AuthView

/**
 * Login activity presenting username and password input in MVC architecture.
 * Implements AuthView and delegates authentication work to AuthController.
 */
class LoginActivity : AppCompatActivity(), AuthView {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var controller: AuthController

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        controller = AuthController(this)

        // Redirect to main activity if already logged in
        if (controller.isLoggedIn(this)) {
            goToMain()
            return
        }

        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnLogin.setOnClickListener { attemptLogin() }

        binding.etPassword.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                attemptLogin()
                true
            } else false
        }

        binding.tvGoToRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }

    private fun attemptLogin() {
        controller.login(
            this,
            binding.etUsername.text?.toString(),
            binding.etPassword.text?.toString()
        )
    }

    private fun goToMain() {
        val intent = Intent(this, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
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
        // No confirm password field on login screen
    }

    override fun clearErrors() {
        binding.usernameInputLayout.error = null
        binding.passwordInputLayout.error = null
    }

    override fun setLoading(isLoading: Boolean) {
        binding.progressIndicator.visibility =
            if (isLoading) android.view.View.VISIBLE else android.view.View.GONE
        binding.btnLogin.isEnabled = !isLoading
    }

    override fun onAuthSuccess(username: String) = goToMain()
}
