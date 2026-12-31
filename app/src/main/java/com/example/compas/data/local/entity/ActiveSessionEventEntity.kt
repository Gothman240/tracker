package com.example.compas.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "active_session_events",
    foreignKeys = [
        ForeignKey(
            entity = ActiveSessionEntity::class,
            parentColumns = ["id"],
            childColumns = ["sessionId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("sessionId")]
)
data class ActiveSessionEventEntity(
    @PrimaryKey val id: String,
    val sessionId: String,
    val title: String,
    val actionType: String,
    val scheduledOffsetMinutes: Int,
    val priority: String,
    val reminderMinutesBefore: Int,
    val enableFollowUps: Boolean,
    val isCompleted: Boolean = false,
    val postponeCount: Int = 0
)
