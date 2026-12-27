package com.example.compas.feature.profiles

import com.example.compas.domain.model.PreparationEvent
import com.example.compas.domain.model.PreparationProfile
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

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private lateinit var repository: FakePreparationProfileRepository
    private lateinit var viewModel: HomeViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        repository = FakePreparationProfileRepository()
        viewModel = HomeViewModel(repository)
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
        assertTrue(state is HomeUiState.ActiveSession)
        val activeState = state as HomeUiState.ActiveSession
        assertEquals("Sopa", activeState.activeSession.name)

        // Edit profile after starting session
        val editedProfile = profile.copy(name = "Sopa de Verduras")
        viewModel.saveProfile(editedProfile)

        // Verify active session snapshot retains original name "Sopa"
        state = viewModel.uiState.value
        assertTrue(state is HomeUiState.ActiveSession)
        assertEquals("Sopa", (state as HomeUiState.ActiveSession).activeSession.name)
    }
}
