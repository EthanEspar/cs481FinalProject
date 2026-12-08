package com.example.cs481finalproject

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.cs481finalproject.controller.HistoryController
import com.example.cs481finalproject.databinding.FragmentHistoryTabBinding
import com.example.cs481finalproject.model.ConversionHistoryEntity
import com.example.cs481finalproject.view.HistoryView

/**
 * Fragment representing the Conversion History tab in MVC architecture.
 * Implements HistoryView and delegates database operations to HistoryController.
 */
class HistoryTab : Fragment(), HistoryView {

    private var _binding: FragmentHistoryTabBinding? = null
    private val binding get() = _binding!!

    private lateinit var controller: HistoryController
    private lateinit var adapter: ConversionHistoryAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHistoryTabBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        controller = HistoryController(this)

        adapter = ConversionHistoryAdapter(onDeleteClick = { item ->
            val context = context ?: return@ConversionHistoryAdapter
            adapter.removeItem(item)
            if (adapter.itemCount == 0) {
                binding.emptyStateLayout.visibility = View.VISIBLE
                binding.rvHistory.visibility = View.GONE
            }
            controller.deleteHistoryItem(context, item) {
                // Done
            }
        })

        binding.rvHistory.layoutManager = LinearLayoutManager(requireContext())
        binding.rvHistory.adapter = adapter

        binding.swipeRefreshLayout.setOnRefreshListener {
            val context = context ?: return@setOnRefreshListener
            controller.loadHistory(context)
        }

        val context = context ?: return
        controller.loadHistory(context)
    }

    override fun onResume() {
        super.onResume()
        val context = context ?: return
        controller.loadHistory(context)
    }

    // --- HistoryView Implementation ---

    override fun showHistory(items: List<ConversionHistoryEntity>) {
        if (_binding == null) return
        binding.swipeRefreshLayout.isRefreshing = false
        adapter.updateItems(items)

        if (items.isEmpty()) {
            binding.emptyStateLayout.visibility = View.VISIBLE
            binding.rvHistory.visibility = View.GONE
        } else {
            binding.emptyStateLayout.visibility = View.GONE
            binding.rvHistory.visibility = View.VISIBLE
        }
    }

    override fun setLoading(isLoading: Boolean) {
        if (_binding == null) return
        binding.progressIndicator.visibility = if (isLoading) View.VISIBLE else View.GONE
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
