package com.example.compas.domain.model

data class ActiveSession(
    val id: String,
    val profileId: String,
    val name: String,
    val estimatedDurationMinutes: Int,
    val startTimeEpochMillis: Long,
    val elapsedPausedMillis: Long = 0L,
    val isPaused: Boolean = false,
    val status: String = "ACTIVE",
    val events: List<PreparationEvent> = emptyList()
)
