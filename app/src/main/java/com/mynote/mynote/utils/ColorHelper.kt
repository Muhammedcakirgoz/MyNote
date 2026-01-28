package com.mynote.mynote.utils

import android.graphics.Color

object ColorHelper {
    
    val NOTE_COLORS = listOf(
        "#FFFFFF" to "Beyaz",
        "#BBDEFB" to "Açık Mavi",
        "#C5E1A5" to "Açık Yeşil",
        "#FFF9C4" to "Sarı",
        "#FFCCBC" to "Turuncu",
        "#F8BBD0" to "Pembe",
        "#E1BEE7" to "Mor",
        "#CFD8DC" to "Gri"
    )
    
    fun getColorInt(colorString: String): Int {
        return try {
            Color.parseColor(colorString)
        } catch (e: Exception) {
            Color.WHITE
        }
    }
    
    fun getColorName(colorString: String): String {
        return NOTE_COLORS.find { it.first == colorString }?.second ?: "Özel"
    }
}
