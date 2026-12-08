package com.example.cs481finalproject.model

import com.amazonaws.mobileconnectors.dynamodbv2.dynamodbmapper.DynamoDBAttribute
import com.amazonaws.mobileconnectors.dynamodbv2.dynamodbmapper.DynamoDBHashKey
import com.amazonaws.mobileconnectors.dynamodbv2.dynamodbmapper.DynamoDBRangeKey
import com.amazonaws.mobileconnectors.dynamodbv2.dynamodbmapper.DynamoDBTable

/**
 * Entity data model mapping conversion records to the AWS DynamoDB 'ConversionHistory' table.
 */
@DynamoDBTable(tableName = "ConversionHistory")
class ConversionHistoryEntity {

    /**
     * Partition key (userId, string representation of logged-in user account ID).
     */
    @get:DynamoDBHashKey(attributeName = "userId")
    var userId: String? = null

    /**
     * Sort range key (convertedAt, ISO-8601 formatted UTC time string).
     */
    @get:DynamoDBRangeKey(attributeName = "convertedAt")
    var convertedAt: String? = null

    /**
     * Original input amount.
     */
    @get:DynamoDBAttribute(attributeName = "originalAmount")
    var originalAmount: Double? = null

    /**
     * Original currency symbol/sign (e.g. "$").
     */
    @get:DynamoDBAttribute(attributeName = "fromCurrency")
    var fromCurrency: String? = null

    /**
     * Converted result amount.
     */
    @get:DynamoDBAttribute(attributeName = "convertedAmount")
    var convertedAmount: Double? = null

    /**
     * Target currency symbol/sign (e.g. "€").
     */
    @get:DynamoDBAttribute(attributeName = "toCurrency")
    var toCurrency: String? = null

    /**
     * Exchange rate applied during conversion.
     */
    @get:DynamoDBAttribute(attributeName = "exchangeRate")
    var exchangeRate: Double? = null
}
