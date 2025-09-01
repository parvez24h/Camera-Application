package com.example.cameraapplication.utils

import android.content.ContentResolver
import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import com.example.cameraapplication.models.PhotoType
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.*

class ImageSaver(private val context: Context) {
    
    companion object {
        private const val FILENAME_FORMAT = "yyyy-MM-dd-HHmmss-SSS"
        private const val PHOTO_EXTENSION = ".jpg"
        private const val APP_FOLDER_NAME = "CameraApplication"
    }
    
    fun saveImageToGallery(bitmap: Bitmap, photoType: String): Uri? {
        val filename = generateFilename(photoType)
        
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            saveImageQ(bitmap, filename)
        } else {
            saveImageLegacy(bitmap, filename)
        }
    }
    
    private fun generateFilename(photoType: String): String {
        val timestamp = SimpleDateFormat(FILENAME_FORMAT, Locale.US)
            .format(System.currentTimeMillis())
        return "${photoType}_$timestamp$PHOTO_EXTENSION"
    }
    
    private fun saveImageQ(bitmap: Bitmap, filename: String): Uri? {
        val resolver = context.contentResolver
        val contentValues = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, filename)
            put(MediaStore.MediaColumns.MIME_TYPE, "image/jpeg")
            put(MediaStore.MediaColumns.RELATIVE_PATH, "Pictures/$APP_FOLDER_NAME")
        }
        
        val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)
        
        uri?.let {
            resolver.openOutputStream(it)?.use { outputStream ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 95, outputStream)
            }
        }
        
        return uri
    }
    
    private fun saveImageLegacy(bitmap: Bitmap, filename: String): Uri? {
        val imagesDir = File(
            Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES),
            APP_FOLDER_NAME
        )
        
        if (!imagesDir.exists()) {
            imagesDir.mkdirs()
        }
        
        val imageFile = File(imagesDir, filename)
        
        return try {
            FileOutputStream(imageFile).use { outputStream ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 95, outputStream)
            }
            
            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DATA, imageFile.absolutePath)
                put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
            }
            
            context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
        } catch (e: IOException) {
            e.printStackTrace()
            null
        }
    }
    
    fun deleteImage(uri: Uri): Boolean {
        return try {
            context.contentResolver.delete(uri, null, null) > 0
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
    
    fun getImageFile(uri: Uri): File? {
        return try {
            val projection = arrayOf(MediaStore.Images.Media.DATA)
            context.contentResolver.query(uri, projection, null, null, null)?.use { cursor ->
                val columnIndex = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATA)
                cursor.moveToFirst()
                File(cursor.getString(columnIndex))
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
    
    fun createImageFile(photoType: PhotoType): File {
        val timestamp = SimpleDateFormat(FILENAME_FORMAT, Locale.US)
            .format(System.currentTimeMillis())
        val filename = "${photoType.name}_$timestamp$PHOTO_EXTENSION"
        
        val storageDir = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            File(context.getExternalFilesDir(Environment.DIRECTORY_PICTURES), APP_FOLDER_NAME)
        } else {
            File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES), APP_FOLDER_NAME)
        }
        
        if (!storageDir.exists()) {
            storageDir.mkdirs()
        }
        
        return File(storageDir, filename)
    }
}