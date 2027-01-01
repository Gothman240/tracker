package com.example.compas.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "events",
    foreignKeys = [
        ForeignKey(
            entity = ProfileEntity::class,
            parentColumns = ["id"],
            childColumns = ["profileId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("profileId")]
)
data class EventEntity(
    @PrimaryKey val id: String,
    val profileId: String,
    val title: String,
    val actionType: String,
    val scheduledOffsetMinutes: Int,
    val priority: String,
    val reminderMinutesBefore: Int,
    val enableFollowUps: Boolean,
    val isCompleted: Boolean
)
