package com.mynote.mynote.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "notes")
data class Note(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String,
    val content: String,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val color: String = "#FFFFFF",
    val isFavorite: Boolean = false,
    val tags: String = "", // Comma-separated tags
    val linkedNoteIds: String = "", // Comma-separated note IDs
    val hasImage: Boolean = false,
    val imagePath: String = "",
    val ocrText: String = "", // OCR extracted text
    val isEncrypted: Boolean = false
)
