package com.example.cs481finalproject.controller

import android.content.Context
import android.graphics.Bitmap
import com.example.cs481finalproject.view.ReceiptsView
import java.io.File
import java.io.FileOutputStream

/**
 * Controller handling business logic for storing, reading, and deleting receipt photos in MVC architecture.
 */
class ReceiptsController(
    private val view: ReceiptsView
) {

    private fun getReceiptsDir(context: Context): File {
        val dir = File(context.filesDir, "receipts")
        if (!dir.exists()) {
            dir.mkdirs()
        }
        return dir
    }

    /**
     * Loads all saved receipt photo files from internal device storage.
     */
    fun loadPhotos(context: Context) {
        val receiptsDir = getReceiptsDir(context)
        val files = receiptsDir.listFiles { _, name -> name.endsWith(".jpg") }
            ?.sortedByDescending { it.lastModified() }
            .orEmpty()

        view.showPhotos(files)
    }

    /**
     * Saves a captured receipt bitmap image locally into internal app storage.
     */
    fun savePhoto(context: Context, bitmap: Bitmap) {
        val receiptsDir = getReceiptsDir(context)
        val photoFile = File(receiptsDir, "receipt_${System.currentTimeMillis()}.jpg")

        try {
            FileOutputStream(photoFile).use { out ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 90, out)
            }
            view.showMessage("Receipt photo saved")
            loadPhotos(context)
        } catch (e: Exception) {
            view.showMessage("Failed to save photo")
        }
    }

    /**
     * Deletes a receipt photo file from local device storage.
     */
    fun deletePhoto(context: Context, file: File) {
        if (file.exists()) {
            file.delete()
            view.showMessage("Receipt deleted")
            loadPhotos(context)
        }
    }
}
