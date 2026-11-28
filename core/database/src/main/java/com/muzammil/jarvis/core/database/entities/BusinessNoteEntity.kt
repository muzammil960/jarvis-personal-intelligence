package com.muzammil.jarvis.core.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "business_notes")
data class BusinessNoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val content: String,
    val kind: String = "note",
    val createdAt: Long = System.currentTimeMillis(),
)
