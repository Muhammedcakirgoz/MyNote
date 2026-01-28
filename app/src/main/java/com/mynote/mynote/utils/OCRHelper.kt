package com.mynote.mynote.utils

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.provider.MediaStore

object OCRHelper {
    
    suspend fun extractTextFromImage(context: Context, imageUri: Uri): String {
        return try {
            // OCR placeholder - ML Kit integration can be added later
            // For now, just indicate that image was added
            "[Fotoğraftan metin çıkarma özelliği yakında eklenecek]"
        } catch (e: Exception) {
            e.printStackTrace()
            ""
        }
    }
    
    suspend fun extractTextFromBitmap(bitmap: Bitmap): String {
        return try {
            // OCR placeholder
            "[Fotoğraftan metin çıkarma özelliği yakında eklenecek]"
        } catch (e: Exception) {
            e.printStackTrace()
            ""
        }
    }
}
