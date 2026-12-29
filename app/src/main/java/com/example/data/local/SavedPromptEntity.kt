package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "saved_prompts")
data class SavedPromptEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val toolType: String, // "music", "image", "video", "scene", "script", "story", "continue", "dialogue"
    val title: String,
    val content: String,
    val targetStudio: String, // "music", "image", "video", "none"
    val createdAt: Long = System.currentTimeMillis(),
)
