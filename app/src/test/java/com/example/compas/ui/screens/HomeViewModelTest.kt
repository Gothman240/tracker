package com.example.compas.ui.screens

import com.example.compas.domain.model.ActiveSession
import com.example.compas.domain.model.PreparationEvent
import com.example.compas.domain.model.PreparationProfile
import com.example.compas.domain.repository.ActiveSessionRepository
import com.example.compas.domain.repository.PreparationProfileRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class FakePreparationProfileRepository : PreparationProfileRepository {
    private val profilesFlow = MutableStateFlow<List<PreparationProfile>>(emptyList())

    override fun getProfiles(): Flow<List<PreparationProfile>> = profilesFlow.asStateFlow()

    override suspend fun getProfileById(id: String): PreparationProfile? {
        return profilesFlow.value.find { it.id == id }
    }

    override suspend fun saveProfile(profile: PreparationProfile) {
        val current = profilesFlow.value
        val index = current.indexOfFirst { it.id == profile.id }
        if (index >= 0) {
            profilesFlow.value = current.toMutableList().apply { set(index, profile) }
        } else {
            profilesFlow.value = current + profile
        }
    }

    override suspend fun deleteProfile(id: String) {
        profilesFlow.value = profilesFlow.value.filterNot { it.id == id }
    }
}

class FakeActiveSessionRepository : ActiveSessionRepository {
    private val sessionFlow = MutableStateFlow<ActiveSession?>(null)

    override fun getActiveSession(): Flow<ActiveSession?> = sessionFlow.asStateFlow()

    override suspend fun getActiveSessionSync(): ActiveSession? = sessionFlow.value

    override suspend fun startActiveSession(session: ActiveSession) {
        sessionFlow.value = session
    }

    override suspend fun updatePauseState(sessionId: String, isPaused: Boolean, elapsedPausedMillis: Long) {
        sessionFlow.value = sessionFlow.value?.copy(isPaused = isPaused, elapsedPausedMillis = elapsedPausedMillis)
    }

    override suspend fun updateEventCompletion(eventId: String, isCompleted: Boolean) {
        sessionFlow.value?.let { session ->
            val updatedEvents = session.events.map { if (it.id == eventId) it.copy(isCompleted = isCompleted) else it }
            sessionFlow.value = session.copy(events = updatedEvents)
        }
    }

    override suspend fun updateEventOffset(eventId: String, newOffsetMinutes: Int) {
        sessionFlow.value?.let { session ->
            val updatedEvents = session.events.map { if (it.id == eventId) it.copy(scheduledOffsetMinutes = newOffsetMinutes) else it }
            sessionFlow.value = session.copy(events = updatedEvents)
        }
    }

    override suspend fun updateSessionStatus(sessionId: String, status: String) {
        sessionFlow.value = sessionFlow.value?.copy(status = status)
    }

    override suspend fun clearActiveSessions() {
        sessionFlow.value = null
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private lateinit var profileRepository: FakePreparationProfileRepository
    private lateinit var activeSessionRepository: FakeActiveSessionRepository
    private lateinit var viewModel: HomeViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        profileRepository = FakePreparationProfileRepository()
        activeSessionRepository = FakeActiveSessionRepository()
        viewModel = HomeViewModel(profileRepository, activeSessionRepository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun testEmptyStateWhenNoProfilesExist() {
        assertTrue(viewModel.uiState.value is HomeUiState.Empty)
    }

    @Test
    fun testContentStateWhenProfileIsSaved() {
        val profile = PreparationProfile(
            id = "p1",
            name = "Fideos",
            estimatedDurationMinutes = 10,
            events = listOf(PreparationEvent(title = "Revolver", scheduledOffsetMinutes = 2))
        )

        viewModel.saveProfile(profile)

        val state = viewModel.uiState.value
        assertTrue(state is HomeUiState.Content)
        assertEquals(1, (state as HomeUiState.Content).profiles.size)
        assertEquals("Fideos", state.profiles.first().name)
    }

    @Test
    fun testActiveSessionStateAndSnapshotImmutability() {
        val profile = PreparationProfile(
            id = "p2",
            name = "Sopa",
            estimatedDurationMinutes = 15
        )
        viewModel.saveProfile(profile)

        // Start session
        viewModel.startSession("p2")

        var state = viewModel.uiState.value
        assertTrue(state is HomeUiState.ActiveSessionState)
        val activeState = state as HomeUiState.ActiveSessionState
        assertEquals("Sopa", activeState.activeSession.name)

        // Edit profile after starting session
        val editedProfile = profile.copy(name = "Sopa de Verduras")
        viewModel.saveProfile(editedProfile)

        // Verify active session snapshot retains original name "Sopa"
        state = viewModel.uiState.value
        assertTrue(state is HomeUiState.ActiveSessionState)
        assertEquals("Sopa", (state as HomeUiState.ActiveSessionState).activeSession.name)
    }
}
