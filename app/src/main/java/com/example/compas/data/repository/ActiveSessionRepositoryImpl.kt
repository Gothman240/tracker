package com.example.compas.data.repository

import com.example.compas.data.local.dao.ActiveSessionDao
import com.example.compas.data.local.entity.ActiveSessionEntity
import com.example.compas.data.local.entity.ActiveSessionEventEntity
import com.example.compas.data.local.entity.ActiveSessionWithEvents
import com.example.compas.domain.model.ActiveSession
import com.example.compas.domain.model.ActionType
import com.example.compas.domain.model.PreparationEvent
import com.example.compas.domain.model.Priority
import com.example.compas.domain.model.ReminderConfig
import com.example.compas.domain.repository.ActiveSessionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ActiveSessionRepositoryImpl(
    private val activeSessionDao: ActiveSessionDao
) : ActiveSessionRepository {

    override fun getActiveSession(): Flow<ActiveSession?> {
        return activeSessionDao.getActiveSession().map { it?.toDomain() }
    }

    override suspend fun getActiveSessionSync(): ActiveSession? {
        return activeSessionDao.getActiveSessionSync()?.toDomain()
    }

    override suspend fun startActiveSession(session: ActiveSession) {
        val entityPair = session.toEntityPair()
        activeSessionDao.startActiveSession(entityPair.first, entityPair.second)
    }

    override suspend fun updatePauseState(sessionId: String, isPaused: Boolean, elapsedPausedMillis: Long) {
        activeSessionDao.updatePauseState(sessionId, isPaused, elapsedPausedMillis)
    }

    override suspend fun updateEventCompletion(eventId: String, isCompleted: Boolean) {
        activeSessionDao.updateEventCompletion(eventId, isCompleted)
    }

    override suspend fun updateEventOffset(eventId: String, newOffsetMinutes: Int) {
        activeSessionDao.updateEventOffset(eventId, newOffsetMinutes)
    }

    override suspend fun updateSessionStatus(sessionId: String, status: String) {
        activeSessionDao.updateSessionStatus(sessionId, status)
    }

    override suspend fun clearActiveSessions() {
        activeSessionDao.clearActiveSessions()
    }

    private fun ActiveSessionWithEvents.toDomain(): ActiveSession {
        return ActiveSession(
            id = session.id,
            profileId = session.profileId,
            name = session.name,
            estimatedDurationMinutes = session.estimatedDurationMinutes,
            startTimeEpochMillis = session.startTimeEpochMillis,
            elapsedPausedMillis = session.elapsedPausedMillis,
            isPaused = session.isPaused,
            status = session.status,
            events = events.map { eventEntity ->
                PreparationEvent(
                    id = eventEntity.id,
                    title = eventEntity.title,
                    actionType = runCatching { ActionType.valueOf(eventEntity.actionType) }.getOrDefault(ActionType.CUSTOM),
                    scheduledOffsetMinutes = eventEntity.scheduledOffsetMinutes,
                    priority = runCatching { Priority.valueOf(eventEntity.priority) }.getOrDefault(Priority.MEDIUM),
                    reminderConfig = ReminderConfig(
                        reminderMinutesBefore = eventEntity.reminderMinutesBefore,
                        enableFollowUps = eventEntity.enableFollowUps
                    ),
                    isCompleted = eventEntity.isCompleted
                )
            }
        )
    }

    private fun ActiveSession.toEntityPair(): Pair<ActiveSessionEntity, List<ActiveSessionEventEntity>> {
        val sessionEntity = ActiveSessionEntity(
            id = id,
            profileId = profileId,
            name = name,
            estimatedDurationMinutes = estimatedDurationMinutes,
            startTimeEpochMillis = startTimeEpochMillis,
            elapsedPausedMillis = elapsedPausedMillis,
            isPaused = isPaused,
            status = status
        )
        val eventEntities = events.map { event ->
            ActiveSessionEventEntity(
                id = event.id,
                sessionId = id,
                title = event.title,
                actionType = event.actionType.name,
                scheduledOffsetMinutes = event.scheduledOffsetMinutes,
                priority = event.priority.name,
                reminderMinutesBefore = event.reminderConfig.reminderMinutesBefore,
                enableFollowUps = event.reminderConfig.enableFollowUps,
                isCompleted = event.isCompleted
            )
        }
        return Pair(sessionEntity, eventEntities)
    }
}
