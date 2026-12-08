package com.example.cs481finalproject.view

import com.example.cs481finalproject.model.ConversionHistoryEntity

/**
 * View interface for displaying conversion history records in MVC architecture.
 */
interface HistoryView {
    /**
     * Called when conversion history records are successfully loaded from DynamoDB.
     */
    fun showHistory(items: List<ConversionHistoryEntity>)

    /**
     * Controls the progress indicator visibility during loading.
     */
    fun setLoading(isLoading: Boolean)
}
