package com.example.cs481finalproject.controller

import android.content.Context
import com.example.cs481finalproject.model.ConversionHistoryEntity
import com.example.cs481finalproject.repository.AccountRepository
import com.example.cs481finalproject.repository.ConversionHistoryRepository
import com.example.cs481finalproject.view.HistoryView
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Controller handling business logic for conversion history operations in MVC architecture.
 */
class HistoryController(
    private val view: HistoryView,
    private val accountRepository: AccountRepository = AccountRepository(),
    private val historyRepository: ConversionHistoryRepository = ConversionHistoryRepository()
) {

    /**
     * Loads recent conversion history for the currently logged-in user.
     */
    fun loadHistory(context: Context) {
        val userID = accountRepository.getLoggedInAccountId(context) ?: return
        view.setLoading(true)

        CoroutineScope(Dispatchers.Main).launch {
            val items = historyRepository.getConversionHistory(context, userID)
            view.setLoading(false)
            view.showHistory(items)
        }
    }

    /**
     * Deletes a conversion record from AWS DynamoDB.
     */
    fun deleteHistoryItem(context: Context, item: ConversionHistoryEntity, onDeleted: () -> Unit) {
        CoroutineScope(Dispatchers.Main).launch {
            withContext(Dispatchers.IO) {
                historyRepository.deleteConversion(context, item)
            }
            onDeleted()
        }
    }
}
