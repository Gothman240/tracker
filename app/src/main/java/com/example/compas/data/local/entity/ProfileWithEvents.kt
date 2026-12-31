package com.example.compas.data.local.entity

import androidx.room.Embedded
import androidx.room.Relation

data class ProfileWithEvents(
    @Embedded val profile: ProfileEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "profileId"
    )
    val events: List<EventEntity>
)
