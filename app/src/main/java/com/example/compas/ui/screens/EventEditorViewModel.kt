package com.example.compas.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.compas.domain.model.ActionType
import com.example.compas.domain.model.PreparationEvent
import com.example.compas.domain.model.Priority
import com.example.compas.domain.repository.CustomAction
import com.example.compas.domain.repository.CustomActionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class EventEditorViewModel(
    private val customActionRepository: CustomActionRepository
) : ViewModel() {

    val customActions: StateFlow<List<CustomAction>> = customActionRepository.getCustomActions()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = emptyList()
        )

    private val _selectedAction = MutableStateFlow("Revolver")
    val selectedAction: StateFlow<String> = _selectedAction.asStateFlow()

    private val _isCustomMode = MutableStateFlow(false)
    val isCustomMode: StateFlow<Boolean> = _isCustomMode.asStateFlow()

    private val _customTitle = MutableStateFlow("")
    val customTitle: StateFlow<String> = _customTitle.asStateFlow()

    private val _saveAsRecurring = MutableStateFlow(false)
    val saveAsRecurring: StateFlow<Boolean> = _saveAsRecurring.asStateFlow()

    private val _offsetMinutes = MutableStateFlow(2)
    val offsetMinutes: StateFlow<Int> = _offsetMinutes.asStateFlow()

    private val _actionToDelete = MutableStateFlow<CustomAction?>(null)
    val actionToDelete: StateFlow<CustomAction?> = _actionToDelete.asStateFlow()

    private val _titleError = MutableStateFlow(false)
    val titleError: StateFlow<Boolean> = _titleError.asStateFlow()

    fun selectAction(title: String) {
        _selectedAction.value = title
        _isCustomMode.value = false
        _titleError.value = false
    }

    fun setCustomMode(isCustom: Boolean) {
        _isCustomMode.value = isCustom
        if (isCustom) {
            _selectedAction.value = "Otro"
        }
        _titleError.value = false
    }

    fun updateCustomTitle(title: String) {
        _customTitle.value = title
        if (_titleError.value && title.isNotBlank()) {
            _titleError.value = false
        }
    }

    fun setSaveAsRecurring(save: Boolean) {
        _saveAsRecurring.value = save
    }

    fun updateOffsetMinutes(minutes: Int) {
        _offsetMinutes.value = minutes
    }

    fun initForEvent(event: PreparationEvent) {
        val presetActions = listOf("Revolver", "Dar vuelta", "Revisar")
        if (event.title in presetActions) {
            _selectedAction.value = event.title
            _isCustomMode.value = false
        } else {
            _selectedAction.value = "Otro"
            _isCustomMode.value = true
            _customTitle.value = event.title
        }
        _offsetMinutes.value = event.scheduledOffsetMinutes
    }

    fun requestDeleteCustomAction(action: CustomAction) {
        _actionToDelete.value = action
    }

    fun confirmDeleteCustomAction() {
        val action = _actionToDelete.value ?: return
        viewModelScope.launch {
            customActionRepository.deleteCustomAction(action.id)
            _actionToDelete.value = null
            if (_selectedAction.value == action.title) {
                _selectedAction.value = "Revolver"
            }
        }
    }

    fun dismissDeleteDialog() {
        _actionToDelete.value = null
    }

    fun createEvent(
        maxDuration: Int,
        existingId: String? = null,
        onEventCreated: (PreparationEvent) -> Unit
    ) {
        val title = if (_isCustomMode.value) _customTitle.value.trim() else _selectedAction.value

        if (title.isBlank()) {
            _titleError.value = true
            return
        }

        viewModelScope.launch {
            if (_isCustomMode.value && _saveAsRecurring.value) {
                customActionRepository.saveCustomAction(title)
            }

            val event = PreparationEvent(
                id = existingId ?: java.util.UUID.randomUUID().toString(),
                title = title,
                actionType = when (title.lowercase()) {
                    "revolver" -> ActionType.STIR
                    "dar vuelta" -> ActionType.TURN
                    "revisar" -> ActionType.CUSTOM
                    else -> ActionType.CUSTOM
                },
                scheduledOffsetMinutes = _offsetMinutes.value.coerceAtMost(maxDuration),
                priority = Priority.MEDIUM
            )
            onEventCreated(event)
        }
    }
}
