package com.example.compas.core.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.compas.ui.screens.ActiveSessionScreen
import com.example.compas.ui.screens.ActiveSessionViewModel
import com.example.compas.ui.screens.EventEditorScreen
import com.example.compas.ui.screens.EventEditorViewModel
import com.example.compas.ui.screens.HomeScreen
import com.example.compas.ui.screens.HomeViewModel
import com.example.compas.ui.screens.ProfileEditorScreen
import org.koin.androidx.compose.koinViewModel

@Composable
fun NavigationWrapper(
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = koinViewModel()
) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = HomeRoute,
        modifier = modifier
    ) {
        composable<HomeRoute> {
            HomeScreen(
                viewModel = viewModel,
                onNavigateToCreate = {
                    viewModel.selectProfileForEdit(null)
                    navController.navigate(EditorRoute(profileId = null))
                },
                onNavigateToEdit = { profile ->
                    viewModel.selectProfileForEdit(profile)
                    navController.navigate(EditorRoute(profileId = profile.id))
                },
                onNavigateToActiveSession = {
                    navController.navigate(ActiveSessionRoute)
                }
            )
        }

        composable<EditorRoute> { backStackEntry ->
            val route = backStackEntry.toRoute<EditorRoute>()
            val profileToEdit by viewModel.editingProfile.collectAsState()
            ProfileEditorScreen(
                profileToEdit = profileToEdit,
                onNameChanged = { name ->
                    viewModel.updateEditingProfileName(name)
                },
                onDurationChanged = { duration ->
                    viewModel.updateEditingProfileDuration(duration)
                },
                onSave = { profile ->
                    viewModel.saveProfile(profile)
                    navController.popBackStack()
                },
                onCancel = {
                    navController.popBackStack()
                },
                onAddEvent = { duration ->
                    navController.navigate(EventEditorRoute(profileId = route.profileId ?: "new", maxDurationMinutes = duration, eventIndex = -1))
                },
                onEditEvent = { _, index, duration ->
                    navController.navigate(EventEditorRoute(profileId = route.profileId ?: "new", maxDurationMinutes = duration, eventIndex = index))
                },
                onDeleteEvent = { event ->
                    viewModel.removeEventFromEditingProfile(event)
                }
            )
        }

        composable<EventEditorRoute> { backStackEntry ->
            val route = backStackEntry.toRoute<EventEditorRoute>()
            val eventViewModel: EventEditorViewModel = koinViewModel()
            val isEditing = route.eventIndex >= 0
            val existingEvent = if (isEditing) viewModel.editingProfile.value?.events?.getOrNull(route.eventIndex) else null

            androidx.compose.runtime.LaunchedEffect(route.eventIndex) {
                if (existingEvent != null) {
                    eventViewModel.initForEvent(existingEvent)
                }
            }

            EventEditorScreen(
                viewModel = eventViewModel,
                maxDurationMinutes = route.maxDurationMinutes,
                isEditing = isEditing,
                existingId = existingEvent?.id,
                onEventSaved = { event ->
                    viewModel.addOrUpdateEditingProfileEvent(event, if (isEditing) route.eventIndex else null)
                    navController.popBackStack()
                },
                onBack = {
                    navController.popBackStack()
                }
            )
        }

        composable<ActiveSessionRoute> {
            val sessionViewModel: ActiveSessionViewModel = koinViewModel()
            ActiveSessionScreen(
                viewModel = sessionViewModel,
                onBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}
