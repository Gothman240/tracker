package com.example.compas.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.compas.domain.model.ActiveSession
import com.example.compas.domain.model.PreparationEvent
import com.example.compas.domain.model.PreparationProfile
import com.example.compas.domain.repository.ActiveSessionRepository
import com.example.compas.domain.repository.PreparationProfileRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface HomeUiState {
    data object Loading : HomeUiState

    data object Empty : HomeUiState

    data class Content(
        val profiles: List<PreparationProfile>,
    ) : HomeUiState

    data class ActiveSessionState(
        val activeSession: ActiveSession,
        val profiles: List<PreparationProfile>,
    ) : HomeUiState
}

class HomeViewModel(
    private val profileRepository: PreparationProfileRepository,
    private val activeSessionRepository: ActiveSessionRepository,
) : ViewModel() {
    private val _editingProfile = MutableStateFlow<PreparationProfile?>(null)
    val editingProfile: StateFlow<PreparationProfile?> = _editingProfile

    val uiState: StateFlow<HomeUiState> =
        combine(
            profileRepository.getProfiles(),
            activeSessionRepository.getActiveSession(),
        ) { profiles, activeSession ->
            when {
                profiles.isEmpty() -> HomeUiState.Empty
                activeSession != null && activeSession.status == "ACTIVE" -> HomeUiState.ActiveSessionState(activeSession, profiles)
                else -> HomeUiState.Content(profiles)
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = HomeUiState.Loading,
        )

    fun selectProfileForEdit(profile: PreparationProfile?) {
        _editingProfile.value = profile ?: PreparationProfile(
            name = "",
            estimatedDurationMinutes = 10,
            events = emptyList(),
        )
    }

    fun updateEditingProfileName(name: String) {
        val current =
            _editingProfile.value ?: PreparationProfile(
                name = name,
                estimatedDurationMinutes = 10,
                events = emptyList(),
            )
        _editingProfile.value = current.copy(name = name)
    }

    fun updateEditingProfileDuration(durationMinutes: Int) {
        val current =
            _editingProfile.value ?: PreparationProfile(
                name = "",
                estimatedDurationMinutes = durationMinutes,
                events = emptyList(),
            )
        _editingProfile.value = current.copy(estimatedDurationMinutes = durationMinutes)
    }

    fun saveProfile(profile: PreparationProfile) {
        viewModelScope.launch {
            profileRepository.saveProfile(profile)
            _editingProfile.value = null
        }
    }

    fun addEventToEditingProfile(event: PreparationEvent) {
        val current =
            _editingProfile.value ?: PreparationProfile(
                name = "",
                estimatedDurationMinutes = 10,
                events = emptyList(),
            )
        val updatedEvents = current.events.toMutableList().apply { add(event) }
        _editingProfile.value = current.copy(events = updatedEvents)
    }

    fun addOrUpdateEditingProfileEvent(
        event: PreparationEvent,
        editIndex: Int? = null,
    ) {
        val current =
            _editingProfile.value ?: PreparationProfile(
                name = "",
                estimatedDurationMinutes = 10,
                events = emptyList(),
            )
        val updatedEvents = current.events.toMutableList()
        if (editIndex != null && editIndex in updatedEvents.indices) {
            updatedEvents[editIndex] = event
        } else {
            updatedEvents.add(event)
        }
        _editingProfile.value = current.copy(events = updatedEvents)
    }

    fun removeEventFromEditingProfile(event: PreparationEvent) {
        val current = _editingProfile.value ?: return
        val updatedEvents = current.events.filter { it != event }
        _editingProfile.value = current.copy(events = updatedEvents)
    }

    fun deleteProfile(id: String) {
        viewModelScope.launch {
            profileRepository.deleteProfile(id)
        }
    }

    fun startSession(profileId: String) {
        viewModelScope.launch {
            val profile = profileRepository.getProfileById(profileId)
            if (profile != null) {
                val snapshot = profile.createSessionSnapshot()
                val activeSession =
                    ActiveSession(
                        id =
                            java.util.UUID
                                .randomUUID()
                                .toString(),
                        profileId = profile.id,
                        name = snapshot.name,
                        estimatedDurationMinutes = snapshot.estimatedDurationMinutes,
                        startTimeEpochMillis = System.currentTimeMillis(),
                        events = snapshot.events,
                    )
                activeSessionRepository.startActiveSession(activeSession)
            }
        }
    }

    fun endSession() {
        viewModelScope.launch {
            activeSessionRepository.clearActiveSessions()
        }
    }
}
