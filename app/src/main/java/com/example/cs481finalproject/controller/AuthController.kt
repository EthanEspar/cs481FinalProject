package com.example.cs481finalproject.controller

import android.content.Context
import com.example.cs481finalproject.repository.AccountRepository
import com.example.cs481finalproject.repository.LoginResult
import com.example.cs481finalproject.repository.RegisterResult
import com.example.cs481finalproject.view.AuthView
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

class AuthController (
    private val view: AuthView,
    private val repository: AccountRepository = AccountRepository()
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    companion object {
        private const val MIN_USERNAME_LENGTH = 3
        private const val MAX_USERNAME_LENGTH = 20
        private const val MIN_PASSWORD_LENGTH = 6
        private val USERNAME_PATTERN = Regex("^[A-Za-z0-9_]+$")
    }

    fun isLoggedIn(context: Context) = repository.isLoggedIn(context)

    fun login(context: Context, usernameText: String?, passwordText: String?){
        view.clearErrors()
        val username = usernameText?.trim().orEmpty()
        val password = passwordText.orEmpty()

        var valid = true
        if (username.isEmpty()){
            view.showUsernameError("Please enter your username")
            valid = false
        }
        if (password.isEmpty()){
            view.showPasswordError("Please enter your password")
            valid = false
        }
        if(!valid) return

        view.setLoading(true)
        scope.launch {
            val result = repository.login(context, username, password)
            view.setLoading(false)
            when(result) {
                LoginResult.SUCCESS -> view.onAuthSuccess(username)
                LoginResult.INVALID_CREDENTIALS -> view.showPasswordError("Incorrect username or password")
                LoginResult.ERROR -> view.showPasswordError("Error connecting to server. Please try again.")
            }
        }
    }

    fun register(
        context: Context,
        usernameText: String?,
        passwordText: String?,
        confirmText: String?
    ){
        view.clearErrors()
        val username = usernameText?.trim().orEmpty()
        val password = passwordText.orEmpty()
        val confirm = confirmText.orEmpty()

        var valid = true
        if (username.length < MIN_USERNAME_LENGTH || username.length > MAX_USERNAME_LENGTH) {
            view.showUsernameError("Username must be $MIN_USERNAME_LENGTH-$MAX_USERNAME_LENGTH characters")
            valid = false
        } else if (!USERNAME_PATTERN.matches(username)) {
            view.showUsernameError("Use only letters, numbers, and underscores")
            valid = false
        }
        if (password.length < MIN_PASSWORD_LENGTH) {
            view.showPasswordError("Password must be at least $MIN_PASSWORD_LENGTH characters")
            valid = false
        }
        if (confirm != password) {
            view.showConfirmPasswordError("Passwords do not match")
            valid = false
        }
        if (!valid) return

        view.setLoading(true)
        scope.launch {
            val result = repository.register(context, username, password)
            view.setLoading(false)
            when (result) {
                RegisterResult.SUCCESS -> view.onAuthSuccess(username)
                RegisterResult.USERNAME_TAKEN ->
                    view.showUsernameError("That username is already taken")
                RegisterResult.ERROR ->
                    view.showUsernameError("Error connecting to server. Please try again.")
            }
        }
    }

    /** Call from the Activity's onDestroy so pending work is cancelled. */
    fun cancel() = scope.cancel()

}