package com.example.cs481finalproject.view

/**
 * View interface for authentication screens (LoginActivity and RegisterActivity) in MVC architecture.
 */
interface AuthView {
    fun showUsernameError(message: String)
    fun showPasswordError(message: String)
    fun showConfirmPasswordError(message: String)
    fun clearErrors()
    fun setLoading(isLoading: Boolean)
    fun onAuthSuccess(username: String)
}
