package com.example.cs481finalproject.repository

import android.content.Context
import android.util.Log
import com.amazonaws.auth.BasicAWSCredentials
import com.amazonaws.auth.CognitoCachingCredentialsProvider
import com.amazonaws.mobileconnectors.dynamodbv2.dynamodbmapper.DynamoDBMapper
import com.amazonaws.mobileconnectors.dynamodbv2.dynamodbmapper.DynamoDBMapperConfig
import com.amazonaws.mobileconnectors.dynamodbv2.dynamodbmapper.DynamoDBQueryExpression
import com.amazonaws.regions.Region
import com.amazonaws.services.dynamodbv2.AmazonDynamoDBClient
import com.example.cs481finalproject.config.AwsConfig
import com.example.cs481finalproject.model.ConversionHistoryEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

class ConversionHistoryRepository {

    companion object {
        private const val TAG = "ConversionHistoryRepo"
        private var dynamoDBMapper: DynamoDBMapper? = null
    }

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
                    Log.w(TAG, "AWS Credentials not configured.")
                    return null
                }
            }

            ddbClient.setRegion(Region.getRegion(AwsConfig.AWS_REGION))

            val mapperConfig = DynamoDBMapperConfig.Builder()
                .withTableNameOverride(
                    DynamoDBMapperConfig.TableNameOverride.withTableNameReplacement(AwsConfig.CONVERSION_HISTORY_TABLE_NAME)
                )
                .build()

            dynamoDBMapper = DynamoDBMapper(ddbClient, mapperConfig)
            return dynamoDBMapper
        } catch (e: Exception) {
            Log.e(TAG, "Error initializing DynamoDB client for conversion history", e)
            return null
        }
    }

    private fun getCurrentTimeString(): String {
        val formatter = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US)
        formatter.timeZone = TimeZone.getTimeZone("UTC")
        return formatter.format(Date())
    }

    /**
     * Saves a user conversion record into AWS DynamoDB table.
     */
    suspend fun saveConversion(
        context: Context,
        userID: Long,
        originalAmount: Double,
        fromCurrency: String,
        convertedAmount: Double,
        toCurrency: String,
        exchangeRate: Double
    ): Boolean = withContext(Dispatchers.IO) {
        val mapper = getMapper(context) ?: return@withContext false
        try {
            val record = ConversionHistoryEntity().apply {
                this.userId = userID.toString()
                this.convertedAt = getCurrentTimeString()
                this.originalAmount = originalAmount
                this.fromCurrency = fromCurrency
                this.convertedAmount = convertedAmount
                this.toCurrency = toCurrency
                this.exchangeRate = exchangeRate
            }

            mapper.save(record)
            Log.d(TAG, "Successfully recorded conversion in DynamoDB: userId=$userID, $originalAmount $fromCurrency -> $convertedAmount $toCurrency")
            true
        } catch (e: Exception) {
            Log.e(TAG, "Error saving conversion record to DynamoDB", e)
            false
        }
    }

    /**
     * Fetches recent conversion records for the given user from AWS DynamoDB.
     */
    suspend fun getConversionHistory(
        context: Context,
        userID: Long
    ): List<ConversionHistoryEntity> = withContext(Dispatchers.IO) {
        val mapper = getMapper(context) ?: return@withContext emptyList()
        try {
            val queryExpression = DynamoDBQueryExpression<ConversionHistoryEntity>()
                .withHashKeyValues(ConversionHistoryEntity().apply { userId = userID.toString() })
                .withScanIndexForward(false) // Newest conversions first

            val historyList = mapper.query(ConversionHistoryEntity::class.java, queryExpression)
            Log.d(TAG, "Fetched ${historyList.size} conversion records for userId=$userID")
            historyList.toList()
        } catch (e: Exception) {
            Log.e(TAG, "Error fetching conversion history from DynamoDB", e)
            emptyList()
        }
    }

    /**
     * Deletes a conversion record from AWS DynamoDB table.
     */
    suspend fun deleteConversion(
        context: Context,
        item: ConversionHistoryEntity
    ): Boolean = withContext(Dispatchers.IO) {
        val mapper = getMapper(context) ?: return@withContext false
        try {
            mapper.delete(item)
            Log.d(TAG, "Successfully deleted conversion record: userId=${item.userId}, convertedAt=${item.convertedAt}")
            true
        } catch (e: Exception) {
            Log.e(TAG, "Error deleting conversion record from DynamoDB", e)
            false
        }
    }
}
