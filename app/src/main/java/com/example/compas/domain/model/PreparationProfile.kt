package com.example.compas.domain.model

import java.util.UUID

enum class Priority {
    LOW, MEDIUM, HIGH
}

enum class ActionType {
    STIR, TURN, HEAT_CHANGE, ADD_INGREDIENT, CUSTOM
}

data class ReminderConfig(
    val reminderMinutesBefore: Int = 0,
    val enableFollowUps: Boolean = true
)

data class PreparationEvent(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val actionType: ActionType = ActionType.CUSTOM,
    val scheduledOffsetMinutes: Int,
    val priority: Priority = Priority.MEDIUM,
    val reminderConfig: ReminderConfig = ReminderConfig(),
    val isCompleted: Boolean = false
)

data class PreparationProfile(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val estimatedDurationMinutes: Int,
    val events: List<PreparationEvent> = emptyList()
) {
    /**
     * Creates an independent snapshot of this profile for an active session.
     * Future profile edits will never modify this active session snapshot.
     */
    fun createSessionSnapshot(): PreparationProfile {
        return copy(
            events = events.map { it.copy() }
        )
    }
}
