package com.muzammil.jarvis.core.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "activity_logs")
data class ActivityLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestampMillis: Long = System.currentTimeMillis(),
    val source: String,
    val input: String,
    val intentId: String? = null,
    val resultMessage: String,
    val success: Boolean,
)
