package com.example.cs481finalproject.repository

import android.content.Context
import android.util.Base64
import android.util.Log
import com.amazonaws.auth.BasicAWSCredentials
import com.amazonaws.auth.CognitoCachingCredentialsProvider
import com.amazonaws.mobileconnectors.dynamodbv2.dynamodbmapper.DynamoDBMapper
import com.amazonaws.mobileconnectors.dynamodbv2.dynamodbmapper.DynamoDBMapperConfig
import com.amazonaws.mobileconnectors.dynamodbv2.dynamodbmapper.DynamoDBScanExpression
import com.amazonaws.regions.Region
import com.amazonaws.services.dynamodbv2.AmazonDynamoDBClient
import com.amazonaws.services.dynamodbv2.model.AttributeValue
import com.example.cs481finalproject.config.AwsConfig
import com.example.cs481finalproject.model.UserAccountEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Locale
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

enum class RegisterResult { SUCCESS, USERNAME_TAKEN, ERROR }
enum class LoginResult { SUCCESS, INVALID_CREDENTIALS, ERROR }

/**
 * Manages user accounts using AWS DynamoDB as the backend database.
 * Active session state is maintained in local SharedPreferences.
 * Passwords are salted and hashed with PBKDF2 before storage.
 */
class AccountRepository {

    companion object {
        private const val TAG = "AccountRepository"
        private const val PREFS_NAME = "account_prefs"
        private const val KEY_LOGGED_IN_USER = "logged_in_user"
        private const val KEY_LOGGED_IN_ACCOUNT_ID = "logged_in_account_id"
        private const val KEY_ACCOUNT_PREFIX = "account_"
        private const val SEPARATOR = "|"
        private const val SALT_BYTES = 16
        private const val ITERATIONS = 20000
        private const val KEY_LENGTH_BITS = 256

        private var dynamoDBMapper: DynamoDBMapper? = null
    }

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    /**
     * Initializes and returns the DynamoDBMapper client instance.
     */
    private fun getMapper(context: Context): DynamoDBMapper? {
        if (dynamoDBMapper != null) return dynamoDBMapper

        try {
            val ddbClient: AmazonDynamoDBClient = when {
                AwsConfig.COGNITO_IDENTITY_POOL_ID.isNotBlank() -> {
                    val credentialsProvider = CognitoCachingCredentialsProvider(
                        context.applicationContext,
                        AwsConfig.COGNITO_IDENTITY_POOL_ID,
                        AwsConfig.AWS_REGION
                    )
                    AmazonDynamoDBClient(credentialsProvider)
                }
                AwsConfig.AWS_ACCESS_KEY_ID.isNotBlank() &&
                        AwsConfig.AWS_ACCESS_KEY_ID != "YOUR_AWS_ACCESS_KEY_ID" -> {
                    val credentials = BasicAWSCredentials(
                        AwsConfig.AWS_ACCESS_KEY_ID,
                        AwsConfig.AWS_SECRET_ACCESS_KEY
                    )
                    AmazonDynamoDBClient(credentials)
                }
                else -> {
                    Log.w(TAG, "AWS Credentials not configured. Please set credentials in AwsConfig.kt.")
                    return null
                }
            }

            ddbClient.setRegion(Region.getRegion(AwsConfig.AWS_REGION))

            val mapperConfig = DynamoDBMapperConfig.Builder()
                .withTableNameOverride(
                    DynamoDBMapperConfig.TableNameOverride.withTableNameReplacement(AwsConfig.DYNAMODB_TABLE_NAME)
                )
                .build()

            dynamoDBMapper = DynamoDBMapper(ddbClient, mapperConfig)
            return dynamoDBMapper
        } catch (e: Exception) {
            Log.e(TAG, "Error initializing DynamoDB client", e)
            return null
        }
    }

    private fun hash(password: String, salt: ByteArray): ByteArray {
        val spec = PBEKeySpec(password.toCharArray(), salt, ITERATIONS, KEY_LENGTH_BITS)
        return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1").generateSecret(spec).encoded
    }

    /**
     * Finds a user entity in DynamoDB matching the specified username.
     */
    private fun findUserByUsername(mapper: DynamoDBMapper, username: String): UserAccountEntity? {
        val normalizedUsername = username.lowercase(Locale.US)
        val scanExpression = DynamoDBScanExpression()
            .withFilterExpression("username = :u")
            .withExpressionAttributeValues(mapOf(":u" to AttributeValue().withS(normalizedUsername)))

        val matches = mapper.scan(UserAccountEntity::class.java, scanExpression)
        return matches.firstOrNull()
    }

    /**
     * Registers a new account in AWS DynamoDB and logs the user in upon success.
     */
    suspend fun register(context: Context, username: String, password: String): RegisterResult =
        withContext(Dispatchers.IO) {
            val mapper = getMapper(context)
                ?: return@withContext registerLocal(context, username, password)

            val normalizedUsername = username.lowercase(Locale.US)

            try {
                // Check if user already exists in DynamoDB
                val existingUser = findUserByUsername(mapper, username)
                if (existingUser != null) {
                    return@withContext RegisterResult.USERNAME_TAKEN
                }

                // Generate salt and hash
                val salt = ByteArray(SALT_BYTES).also { SecureRandom().nextBytes(it) }
                val hashed = hash(password, salt)
                val saltBase64 = Base64.encodeToString(salt, Base64.NO_WRAP)
                val hashBase64 = Base64.encodeToString(hashed, Base64.NO_WRAP)

                // Save to AWS DynamoDB
                val newUser = UserAccountEntity().apply {
                    this.accountID = System.currentTimeMillis()
                    this.username = normalizedUsername
                    this.displayName = username
                    this.password = hashBase64
                    this.passwordHash = hashBase64
                    this.salt = saltBase64
                    this.createdAt = System.currentTimeMillis()
                }

                mapper.save(newUser)

                // Update local session
                val accountId = newUser.accountID ?: System.currentTimeMillis()
                prefs(context).edit()
                    .putString(KEY_LOGGED_IN_USER, username)
                    .putLong(KEY_LOGGED_IN_ACCOUNT_ID, accountId)
                    .apply()
                Log.d(TAG, "Successfully registered user '$username' in AWS DynamoDB (accountID=$accountId).")
                RegisterResult.SUCCESS
            } catch (e: Exception) {
                Log.e(TAG, "Error registering user in DynamoDB, falling back to local storage", e)
                registerLocal(context, username, password)
            }
        }

    /**
     * Verifies username and password against AWS DynamoDB.
     */
    suspend fun login(context: Context, username: String, password: String): LoginResult =
        withContext(Dispatchers.IO) {
            val mapper = getMapper(context)
                ?: return@withContext loginLocal(context, username, password)

            try {
                // Query AWS DynamoDB for user matching username
                val userEntity = findUserByUsername(mapper, username)
                    ?: return@withContext LoginResult.INVALID_CREDENTIALS

                val saltStr = userEntity.salt
                val storedHashStr = userEntity.passwordHash ?: userEntity.password

                if (saltStr.isNullOrEmpty() || storedHashStr.isNullOrEmpty()) {
                    return@withContext LoginResult.INVALID_CREDENTIALS
                }

                val salt = Base64.decode(saltStr, Base64.NO_WRAP)
                val expectedHash = Base64.decode(storedHashStr, Base64.NO_WRAP)
                val actualHash = hash(password, salt)

                if (MessageDigest.isEqual(expectedHash, actualHash)) {
                    val displayName = userEntity.displayName ?: username
                    val accountId = userEntity.accountID ?: System.currentTimeMillis()
                    prefs(context).edit()
                        .putString(KEY_LOGGED_IN_USER, displayName)
                        .putLong(KEY_LOGGED_IN_ACCOUNT_ID, accountId)
                        .apply()
                    Log.d(TAG, "Successfully logged in user '$displayName' (accountID=$accountId) via AWS DynamoDB.")
                    LoginResult.SUCCESS
                } else {
                    LoginResult.INVALID_CREDENTIALS
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error logging in via DynamoDB, trying local authentication", e)
                loginLocal(context, username, password)
            }
        }

    // --- Local Fallback Storage ---

    private fun accountKey(username: String) = KEY_ACCOUNT_PREFIX + username.lowercase(Locale.US)

    private fun registerLocal(context: Context, username: String, password: String): RegisterResult {
        val prefs = prefs(context)
        val key = accountKey(username)
        if (prefs.contains(key)) {
            return RegisterResult.USERNAME_TAKEN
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
        return RegisterResult.SUCCESS
    }

    private fun loginLocal(context: Context, username: String, password: String): LoginResult {
        val prefs = prefs(context)
        val stored = prefs.getString(accountKey(username), null)
            ?: return LoginResult.INVALID_CREDENTIALS

        val parts = stored.split(SEPARATOR)
        if (parts.size != 3) return LoginResult.INVALID_CREDENTIALS

        val displayName = parts[0]
        val salt = Base64.decode(parts[1], Base64.NO_WRAP)
        val expected = Base64.decode(parts[2], Base64.NO_WRAP)
        val actual = hash(password, salt)

        if (MessageDigest.isEqual(expected, actual)) {
            prefs.edit().putString(KEY_LOGGED_IN_USER, displayName).apply()
            return LoginResult.SUCCESS
        } else {
            return LoginResult.INVALID_CREDENTIALS
        }
    }

    fun isLoggedIn(context: Context): Boolean = getLoggedInUser(context) != null

    fun getLoggedInUser(context: Context): String? =
        prefs(context).getString(KEY_LOGGED_IN_USER, null)

    fun getLoggedInAccountId(context: Context): Long? {
        val id = prefs(context).getLong(KEY_LOGGED_IN_ACCOUNT_ID, -1L)
        return if (id != -1L) id else null
    }

    fun logout(context: Context) {
        prefs(context).edit()
            .remove(KEY_LOGGED_IN_USER)
            .remove(KEY_LOGGED_IN_ACCOUNT_ID)
            .apply()
    }
}
