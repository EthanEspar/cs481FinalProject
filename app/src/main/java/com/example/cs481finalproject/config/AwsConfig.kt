package com.example.cs481finalproject.config

import com.amazonaws.regions.Regions

object AwsConfig {
    /**
     * AWS Region where your DynamoDB table is hosted (e.g. Regions.US_EAST_1).
     */
    val AWS_REGION: Regions = Regions.US_EAST_2

    /**
     * DynamoDB Table name for storing user accounts.
     */
    const val DYNAMODB_TABLE_NAME = "loginInfo"

    /**
     * DynamoDB Table name for storing user conversion history.
     */
    const val CONVERSION_HISTORY_TABLE_NAME = "ConversionHistory"

    /**
     * AWS Access Key ID (replace with your AWS IAM Access Key ID).
     */
    const val AWS_ACCESS_KEY_ID = "enter your key"

    /**
     * AWS Secret Access Key (replace with your AWS IAM Secret Access Key).
     */
    const val AWS_SECRET_ACCESS_KEY = "enter your key"

    /**
     * AWS Cognito Identity Pool ID (Optional alternative to static keys, e.g. "us-east-1:xxxx-xxxx-xxxx").
     */
    const val COGNITO_IDENTITY_POOL_ID = ""
}
