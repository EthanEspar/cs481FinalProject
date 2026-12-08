package com.example.cs481finalproject

import android.graphics.BitmapFactory
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.cs481finalproject.databinding.ItemReceiptPhotoBinding
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ReceiptPhotosAdapter(
    private var files: List<File> = emptyList(),
    private val onDeleteClick: (File) -> Unit = {}
) : RecyclerView.Adapter<ReceiptPhotosAdapter.ViewHolder>() {

    class ViewHolder(val binding: ItemReceiptPhotoBinding) :
        RecyclerView.ViewHolder(binding.root)

    fun updateFiles(newFiles: List<File>) {
        files = newFiles
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemReceiptPhotoBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val file = files[position]

        // Load thumbnail bitmap
        val bitmap = BitmapFactory.decodeFile(file.absolutePath)
        if (bitmap != null) {
            holder.binding.ivReceiptPhoto.setImageBitmap(bitmap)
        } else {
            holder.binding.ivReceiptPhoto.setImageResource(android.R.drawable.ic_menu_camera)
        }

        // Format modification timestamp
        val date = Date(file.lastModified())
        val dateFormat = SimpleDateFormat("MMM d, hh:mm a", Locale.getDefault())
        holder.binding.tvPhotoDate.text = dateFormat.format(date)

        holder.binding.btnDeletePhoto.setOnClickListener {
            onDeleteClick(file)
        }
    }

    override fun getItemCount(): Int = files.size
}
