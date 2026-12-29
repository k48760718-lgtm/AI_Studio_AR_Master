package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

object CreationType {
    const val IMAGE = "image"
    const val MUSIC = "music"
    const val VIDEO = "video"
}

@Entity(tableName = "creations")
data class CreationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: String, // "image", "music", "video"
    val title: String,
    val prompt: String,
    val styleOrGenre: String = "",
    val filePath: String,
    val mimeType: String,
    val createdAt: Long = System.currentTimeMillis(),
)
