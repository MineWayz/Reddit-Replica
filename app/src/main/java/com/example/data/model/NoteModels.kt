package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "notes")
data class NoteEntity(
    @PrimaryKey val id: String,
    val title: String,
    val content: String,
    val tagsJson: String = "[]", // Stores List<String> as JSON
    val linkedThreadId: String? = null,
    val linkedTestId: String? = null,
    val audioTranscript: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

data class Flashcard(
    val front: String,
    val back: String
)
