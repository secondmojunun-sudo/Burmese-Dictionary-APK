package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "words")
data class WordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val english: String,
    val bangla: String,
    val burmese: String,
    val pronunciation: String,
    val description: String,
    val category: String = "General",
    val isFavorite: Boolean = false
)
