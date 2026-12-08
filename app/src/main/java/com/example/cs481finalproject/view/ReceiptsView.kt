package com.example.cs481finalproject.view

import java.io.File

/**
 * View interface for displaying receipt photos in MVC architecture.
 */
interface ReceiptsView {
    /**
     * Called when receipt photo files are loaded from local device storage.
     */
    fun showPhotos(files: List<File>)

    /**
     * Shows a user notification message (e.g. Toast).
     */
    fun showMessage(message: String)
}
