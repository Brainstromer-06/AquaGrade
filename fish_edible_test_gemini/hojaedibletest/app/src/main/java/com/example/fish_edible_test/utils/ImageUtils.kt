package com.example.fish_edible_test.utils

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.MediaStore
import android.util.Log
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.*

object ImageUtils {
    
    // Save the image to internal storage and return the file path
    fun saveImageToInternalStorage(context: Context, imageUri: String): String? {
        return try {
            val inputStream = context.contentResolver.openInputStream(Uri.parse(imageUri))
            val bitmap = BitmapFactory.decodeStream(inputStream)
            inputStream?.close()
            
            // Create a directory for our app's images
            val directory = File(context.filesDir, "fish_images")
            if (!directory.exists()) {
                directory.mkdirs()
            }
            
            // Create a unique filename
            val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
            val fileName = "IMG_${timeStamp}.jpg"
            val file = File(directory, fileName)
            
            // Save the bitmap to the file
            val outputStream = FileOutputStream(file)
            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, outputStream)
            outputStream.flush()
            outputStream.close()
            
            // Return the file path
            file.absolutePath
        } catch (e: Exception) {
            Log.e("ImageUtils", "Error saving image", e)
            null
        }
    }
    
    // Get a bitmap from a file path
    fun getBitmapFromPath(filePath: String): Bitmap? {
        return try {
            BitmapFactory.decodeFile(filePath)
        } catch (e: Exception) {
            Log.e("ImageUtils", "Error loading image from path", e)
            null
        }
    }
}
