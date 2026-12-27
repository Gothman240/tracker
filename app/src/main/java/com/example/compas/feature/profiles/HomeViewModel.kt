package com.example.compas.feature.profiles

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.compas.domain.model.PreparationProfile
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
    data class Content(val profiles: List<PreparationProfile>) : HomeUiState
    data class ActiveSession(
        val activeSession: PreparationProfile,
        val profiles: List<PreparationProfile>
    ) : HomeUiState
}

class HomeViewModel(
    private val repository: PreparationProfileRepository
) : ViewModel() {

    private val _activeSession = MutableStateFlow<PreparationProfile?>(null)
    private val _editingProfile = MutableStateFlow<PreparationProfile?>(null)
    val editingProfile: StateFlow<PreparationProfile?> = _editingProfile

    val uiState: StateFlow<HomeUiState> = combine(
        repository.getProfiles(),
        _activeSession
    ) { profiles, activeSession ->
        when {
            profiles.isEmpty() -> HomeUiState.Empty
            activeSession != null -> HomeUiState.ActiveSession(activeSession, profiles)
            else -> HomeUiState.Content(profiles)
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = HomeUiState.Loading
    )

    fun selectProfileForEdit(profile: PreparationProfile?) {
        _editingProfile.value = profile
    }

    fun saveProfile(profile: PreparationProfile) {
        viewModelScope.launch {
            repository.saveProfile(profile)
            _editingProfile.value = null
        }
    }

    fun deleteProfile(id: String) {
        viewModelScope.launch {
            repository.deleteProfile(id)
        }
    }

    fun startSession(profileId: String) {
        viewModelScope.launch {
            val profile = repository.getProfileById(profileId)
            if (profile != null) {
                // Creates an independent snapshot for the active session
                _activeSession.value = profile.createSessionSnapshot()
            }
        }
    }

    fun endSession() {
        _activeSession.value = null
    }
}
