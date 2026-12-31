package com.example.compas.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "custom_actions")
data class CustomActionEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val title: String,
    val iconType: String = "CUSTOM",
    val createdAtEpochMillis: Long = System.currentTimeMillis()
)
