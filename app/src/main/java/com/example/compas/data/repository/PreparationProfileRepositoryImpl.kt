package com.example.compas.data.repository

import com.example.compas.data.local.dao.ProfileDao
import com.example.compas.data.local.entity.EventEntity
import com.example.compas.data.local.entity.ProfileEntity
import com.example.compas.data.local.entity.ProfileWithEvents
import com.example.compas.domain.model.ActionType
import com.example.compas.domain.model.PreparationEvent
import com.example.compas.domain.model.PreparationProfile
import com.example.compas.domain.model.Priority
import com.example.compas.domain.model.ReminderConfig
import com.example.compas.domain.repository.PreparationProfileRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class PreparationProfileRepositoryImpl(
    private val profileDao: ProfileDao
) : PreparationProfileRepository {

    override fun getProfiles(): Flow<List<PreparationProfile>> {
        return profileDao.getProfilesWithEvents().map { list ->
            list.map { it.toDomain() }
        }
    }

    override suspend fun getProfileById(id: String): PreparationProfile? {
        return profileDao.getProfileWithEventsById(id)?.toDomain()
    }

    override suspend fun saveProfile(profile: PreparationProfile) {
        val (profileEntity, eventEntities) = profile.toEntityPair()
        profileDao.upsertProfileWithEvents(profileEntity, eventEntities)
    }

    override suspend fun deleteProfile(id: String) {
        profileDao.deleteProfile(id)
    }

    private fun ProfileWithEvents.toDomain(): PreparationProfile {
        return PreparationProfile(
            id = profile.id,
            name = profile.name,
            estimatedDurationMinutes = profile.estimatedDurationMinutes,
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

    private fun PreparationProfile.toEntityPair(): Pair<ProfileEntity, List<EventEntity>> {
        val profileEntity = ProfileEntity(
            id = id,
            name = name,
            estimatedDurationMinutes = estimatedDurationMinutes
        )
        val eventEntities = events.map { event ->
            EventEntity(
                id = event.id,
                profileId = id,
                title = event.title,
                actionType = event.actionType.name,
                scheduledOffsetMinutes = event.scheduledOffsetMinutes,
                priority = event.priority.name,
                reminderMinutesBefore = event.reminderConfig.reminderMinutesBefore,
                enableFollowUps = event.reminderConfig.enableFollowUps,
                isCompleted = event.isCompleted
            )
        }
        return Pair(profileEntity, eventEntities)
    }
}
