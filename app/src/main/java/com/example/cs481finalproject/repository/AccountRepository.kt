package com.example.cs481finalproject.repository

import android.content.Context
import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Locale
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

enum class RegisterResult { SUCCESS, USERNAME_TAKEN}
enum class LoginResult { SUCCESS, INVALID_CREDENTIALS}
/**
 * Stores accounts locally on the device (SharedPreferences) and tracks who is logged in.
 * Passwords are never stored in plain text: each one is salted and hashed with PBKDF2.
 */
class AccountRepository {
    companion object {
        private const val PREFS_NAME = "account_prefs"
        private const val KEY_ACCOUNT_PREFIX = "account_"
        private const val KEY_LOGGED_IN_USER = "logged_in_user"
        private const val SEPARATOR = "|"
        private const val SALT_BYTES = 16
        private const val ITERATIONS = 20000
        private const val KEY_LENGTH_BITS = 256
    }

    private fun prefs(context: Context)= context.applicationContext.getSharedPreferences(PREFS_NAME,
        Context.MODE_PRIVATE)
    // Usernames are case-insensitive ("Sam" and "sam" are the same account)
    private fun accountKey(username: String) = KEY_ACCOUNT_PREFIX + username.lowercase(Locale.US)

    private fun hash(password: String, salt: ByteArray): ByteArray {
        val spec = PBEKeySpec(password.toCharArray(), salt, ITERATIONS, KEY_LENGTH_BITS)
        return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1").generateSecret(spec).encoded
    }

    /**
     * Creates a new account and logs it in. Hashing is slow on purpose, so it runs off the main thread.
     */
    suspend fun register(context: Context, username: String, password: String): RegisterResult =
        withContext(Dispatchers.Default) {
            val prefs = prefs(context)
            val key = accountKey(username)
            if (prefs.contains(key)) {
                return@withContext RegisterResult.USERNAME_TAKEN
            }

            val salt = ByteArray(SALT_BYTES).also { SecureRandom().nextBytes(it) }
            val hashed = hash(password, salt)
            val stored = listOf(
                username,
                Base64.encodeToString(salt, Base64.NO_WRAP),
                Base64.encodeToString(hashed, Base64.NO_WRAP)
            ).joinToString(SEPARATOR)

            prefs.edit()
                .putString(key, stored)
                .putString(KEY_LOGGED_IN_USER, username)
                .apply()
            RegisterResult.SUCCESS
        }
    /**
     * Checks the username/password and, if correct, marks the user as logged in.
     */
    suspend fun login(context: Context, username: String, password: String): LoginResult =
        withContext(Dispatchers.Default) {
            val prefs = prefs(context)
            val stored = prefs.getString(accountKey(username), null)
                ?: return@withContext LoginResult.INVALID_CREDENTIALS

            val parts = stored.split(SEPARATOR)
            if (parts.size != 3) return@withContext LoginResult.INVALID_CREDENTIALS

            val displayName = parts[0]
            val salt = Base64.decode(parts[1], Base64.NO_WRAP)
            val expected = Base64.decode(parts[2], Base64.NO_WRAP)
            val actual = hash(password, salt)

            if (MessageDigest.isEqual(expected, actual)) {
                prefs.edit().putString(KEY_LOGGED_IN_USER, displayName).apply()
                LoginResult.SUCCESS
            } else {
                LoginResult.INVALID_CREDENTIALS
            }
        }

    fun isLoggedIn(context: Context): Boolean = getLoggedInUser(context) != null

    fun getLoggedInUser(context: Context): String? =
        prefs(context).getString(KEY_LOGGED_IN_USER, null)

    fun logout(context: Context) {
        prefs(context).edit().remove(KEY_LOGGED_IN_USER).apply()
    }
}