package com.example.compas.data.local.entity

import androidx.room.Embedded
import androidx.room.Relation

data class ActiveSessionWithEvents(
    @Embedded val session: ActiveSessionEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "sessionId"
    )
    val events: List<ActiveSessionEventEntity>
)
