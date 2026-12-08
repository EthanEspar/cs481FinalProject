package com.example.cs481finalproject

import android.graphics.Bitmap
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import com.example.cs481finalproject.controller.ReceiptsController
import com.example.cs481finalproject.databinding.FragmentReceiptsTabBinding
import com.example.cs481finalproject.view.ReceiptsView
import java.io.File

/**
 * Fragment representing the Receipt Photos tab in MVC architecture.
 * Implements ReceiptsView and delegates photo storage operations to ReceiptsController.
 */
class ReceiptsTab : Fragment(), ReceiptsView {

    private var _binding: FragmentReceiptsTabBinding? = null
    private val binding get() = _binding!!

    private lateinit var controller: ReceiptsController
    private lateinit var adapter: ReceiptPhotosAdapter

    private val takePictureLauncher = registerForActivityResult(
        ActivityResultContracts.TakePicturePreview()
    ) { bitmap: Bitmap? ->
        val context = context ?: return@registerForActivityResult
        if (bitmap != null) {
            controller.savePhoto(context, bitmap)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentReceiptsTabBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        controller = ReceiptsController(this)

        adapter = ReceiptPhotosAdapter(onDeleteClick = { file ->
            val context = context ?: return@ReceiptPhotosAdapter
            controller.deletePhoto(context, file)
        })

        binding.rvReceipts.layoutManager = GridLayoutManager(requireContext(), 2)
        binding.rvReceipts.adapter = adapter

        binding.btnTakeReceiptPhoto.setOnClickListener {
            takePictureLauncher.launch(null)
        }

        val context = context ?: return
        controller.loadPhotos(context)
    }

    override fun onResume() {
        super.onResume()
        val context = context ?: return
        controller.loadPhotos(context)
    }

    // --- ReceiptsView Implementation ---

    override fun showPhotos(files: List<File>) {
        if (_binding == null) return
        adapter.updateFiles(files)

        if (files.isEmpty()) {
            binding.emptyStateLayout.visibility = View.VISIBLE
            binding.rvReceipts.visibility = View.GONE
        } else {
            binding.emptyStateLayout.visibility = View.GONE
            binding.rvReceipts.visibility = View.VISIBLE
        }
    }

    override fun showMessage(message: String) {
        val context = context ?: return
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
