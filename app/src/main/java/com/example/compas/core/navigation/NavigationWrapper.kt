package com.example.compas.core.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.compas.feature.profiles.HomeScreen
import com.example.compas.feature.profiles.HomeViewModel
import com.example.compas.feature.profiles.ProfileEditorScreen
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
                onSave = { profile ->
                    viewModel.saveProfile(profile)
                    navController.popBackStack()
                },
                onCancel = {
                    navController.popBackStack()
                }
            )
        }

        composable<ActiveSessionRoute> {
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
                    // Already in active session
                }
            )
        }
    }
}
