package com.example.compas.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "active_sessions")
data class ActiveSessionEntity(
    @PrimaryKey val id: String,
    val profileId: String,
    val name: String,
    val estimatedDurationMinutes: Int,
    val startTimeEpochMillis: Long,
    val elapsedPausedMillis: Long = 0L,
    val isPaused: Boolean = false,
    val status: String = "ACTIVE" // ACTIVE, COMPLETED, CANCELLED
)
