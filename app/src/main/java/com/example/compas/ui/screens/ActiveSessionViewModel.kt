package com.example.compas.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.compas.domain.model.ActiveSession
import com.example.compas.domain.repository.ActiveSessionRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ActiveSessionViewModel(
    private val repository: ActiveSessionRepository
) : ViewModel() {

    val activeSession: StateFlow<ActiveSession?> = repository.getActiveSession()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = null
        )

    fun togglePause() {
        val session = activeSession.value ?: return
        viewModelScope.launch {
            val newPausedState = !session.isPaused
            repository.updatePauseState(session.id, newPausedState, session.elapsedPausedMillis)
        }
    }

    fun completeEvent(eventId: String, isCompleted: Boolean) {
        viewModelScope.launch {
            repository.updateEventCompletion(eventId, isCompleted)
        }
    }

    fun extendEventOffset(eventId: String, additionalMinutes: Int = 2) {
        val session = activeSession.value ?: return
        viewModelScope.launch {
            val event = session.events.find { it.id == eventId } ?: return@launch
            val newOffset = event.scheduledOffsetMinutes + additionalMinutes
            repository.updateEventOffset(eventId, newOffset)
        }
    }

    fun endSession() {
        viewModelScope.launch {
            repository.clearActiveSessions()
        }
    }
}
