package com.example.cs481finalproject

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.cs481finalproject.databinding.ItemConversionHistoryBinding
import com.example.cs481finalproject.model.ConversionHistoryEntity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

class ConversionHistoryAdapter(
    private var items: List<ConversionHistoryEntity> = emptyList(),
    private val onDeleteClick: (ConversionHistoryEntity) -> Unit = {}
) : RecyclerView.Adapter<ConversionHistoryAdapter.ViewHolder>() {

    class ViewHolder(val binding: ItemConversionHistoryBinding) :
        RecyclerView.ViewHolder(binding.root)

    fun updateItems(newItems: List<ConversionHistoryEntity>) {
        items = newItems
        notifyDataSetChanged()
    }

    fun removeItem(item: ConversionHistoryEntity) {
        val index = items.indexOf(item)
        if (index != -1) {
            val mutableList = items.toMutableList()
            mutableList.removeAt(index)
            items = mutableList
            notifyItemRemoved(index)
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemConversionHistoryBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        val fromSymbol = item.fromCurrency.orEmpty()
        val toSymbol = item.toCurrency.orEmpty()
        val origAmount = item.originalAmount ?: 0.0
        val convAmount = item.convertedAmount ?: 0.0
        val rate = item.exchangeRate ?: 0.0

        val conversionStr = String.format(Locale.US, "%s %,.2f  →  %s %,.2f", fromSymbol, origAmount, toSymbol, convAmount)
        holder.binding.tvConversionText.text = conversionStr

        val rateStr = String.format(Locale.US, "Exchange Rate: %.4f", rate)
        holder.binding.tvRateDetail.text = rateStr

        holder.binding.tvConvertedAt.text = formatTime(item.convertedAt)

        holder.binding.btnDelete.setOnClickListener {
            onDeleteClick(item)
        }
    }

    override fun getItemCount(): Int = items.size

    private fun formatTime(timeStr: String?): String {
        if (timeStr.isNullOrBlank()) return ""
        return try {
            val isoFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US).apply {
                timeZone = TimeZone.getTimeZone("UTC")
            }
            val date = isoFormat.parse(timeStr) ?: return timeStr
            val outputFormat = SimpleDateFormat("MMM d, yyyy 'at' hh:mm a", Locale.getDefault())
            outputFormat.format(date)
        } catch (e: Exception) {
            val timestamp = timeStr.toLongOrNull()
            if (timestamp != null) {
                val outputFormat = SimpleDateFormat("MMM d, yyyy 'at' hh:mm a", Locale.getDefault())
                outputFormat.format(Date(timestamp))
            } else {
                timeStr
            }
        }
    }
}
