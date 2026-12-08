package com.example.cs481finalproject.model

import com.amazonaws.mobileconnectors.dynamodbv2.dynamodbmapper.DynamoDBAttribute
import com.amazonaws.mobileconnectors.dynamodbv2.dynamodbmapper.DynamoDBHashKey
import com.amazonaws.mobileconnectors.dynamodbv2.dynamodbmapper.DynamoDBTable

/**
 * Entity data model mapping user accounts to the AWS DynamoDB 'loginInfo' table.
 */
@DynamoDBTable(tableName = "loginInfo")
class UserAccountEntity {

    /**
     * Primary partition key attribute (accountID).
     */
    @get:DynamoDBHashKey(attributeName = "accountID")
    var accountID: Long? = null

    /**
     * Normalized username string.
     */
    @get:DynamoDBAttribute(attributeName = "username")
    var username: String? = null

    /**
     * Account password hash string.
     */
    @get:DynamoDBAttribute(attributeName = "password")
    var password: String? = null

    /**
     * Original display name of the user.
     */
    @get:DynamoDBAttribute(attributeName = "displayName")
    var displayName: String? = null

    /**
     * Base64 encoded cryptographic salt string.
     */
    @get:DynamoDBAttribute(attributeName = "salt")
    var salt: String? = null

    /**
     * Base64 encoded PBKDF2 password hash string.
     */
    @get:DynamoDBAttribute(attributeName = "passwordHash")
    var passwordHash: String? = null

    /**
     * Account creation timestamp.
     */
    @get:DynamoDBAttribute(attributeName = "createdAt")
    var createdAt: Long = System.currentTimeMillis()
}
