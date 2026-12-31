package com.example.compas.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.toPath
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.graphics.shapes.Morph
import com.example.compas.domain.model.ActiveSession
import com.example.compas.domain.model.PreparationEvent
import com.example.compas.domain.model.PreparationProfile
import com.example.compas.ui.theme.CompasTheme
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onNavigateToCreate: () -> Unit,
    onNavigateToEdit: (PreparationProfile) -> Unit,
    onNavigateToActiveSession: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()

    when (val state = uiState) {
        is HomeUiState.Loading -> {
            Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
        }
        is HomeUiState.Empty -> {
            EmptyStateHome(
                onCreateFirstProfile = onNavigateToCreate,
                modifier = modifier
            )
        }
        is HomeUiState.Content -> {
            ContentStateHome(
                profiles = state.profiles,
                activeSessionId = null,
                onStartSession = { profileId ->
                    viewModel.startSession(profileId)
                },
                onEditProfile = onNavigateToEdit,
                onDeleteProfile = { id -> viewModel.deleteProfile(id) },
                onNavigateToCreate = onNavigateToCreate,
                modifier = modifier
            )
        }
        is HomeUiState.ActiveSessionState -> {
            ActiveSessionHome(
                activeSession = state.activeSession,
                profiles = state.profiles,
                onReturnToSession = onNavigateToActiveSession,
                onStartSession = { profileId ->
                    viewModel.startSession(profileId)
                },
                onEditProfile = onNavigateToEdit,
                onDeleteProfile = { id -> viewModel.deleteProfile(id) },
                onNavigateToCreate = onNavigateToCreate,
                modifier = modifier
            )
        }
    }
}

/**
 * State 1: Empty State
 */
@Composable
fun EmptyStateHome(
    onCreateFirstProfile: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Compás",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                IconButton(onClick = {}) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = "Ajustes",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Central Expressive Geometric Illustration (with slow rotation and M3 shape morphing)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.padding(horizontal = 16.dp)
            ) {
                ExpressiveGeometricTimerIllustration()

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Tu cocina, a tu ritmo",
                    style = MaterialTheme.typography.headlineLargeEmphasized,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Text(
                    text = "Crea perfiles reutilizables para tus preparaciones habituales con tiempos estimados y recordatorios exactos.",
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Primary Action Button
            Button(
                onClick = onCreateFirstProfile,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                Text(
                    text = "Crear primera preparación",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

/**
 * State 2: Mis Preparaciones (Sin sesión activa)
 */
@Composable
fun ContentStateHome(
    profiles: List<PreparationProfile>,
    activeSessionId: String?,
    onStartSession: (String) -> Unit,
    onEditProfile: (PreparationProfile) -> Unit,
    onDeleteProfile: (String) -> Unit,
    onNavigateToCreate: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        floatingActionButton = {
            FloatingActionButton(
                onClick = onNavigateToCreate,
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.semantics { contentDescription = "Nueva preparación" }
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Nueva preparación")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp),
            contentPadding = PaddingValues(top = 20.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Mis preparaciones",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    IconButton(onClick = {}) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Ajustes",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            items(profiles, key = { it.id }) { profile ->
                SwipeableProfileCard(
                    profile = profile,
                    isLinkedToActiveSession = profile.id == activeSessionId,
                    onStartSession = { onStartSession(profile.id) },
                    onEdit = { onEditProfile(profile) },
                    onDelete = { onDeleteProfile(profile.id) }
                )
            }
        }
    }
}

/**
 * State 3: Mis Preparaciones (Con sesión activa)
 */
@Composable
fun ActiveSessionHome(
    activeSession: ActiveSession,
    profiles: List<PreparationProfile>,
    onReturnToSession: () -> Unit,
    onStartSession: (String) -> Unit,
    onEditProfile: (PreparationProfile) -> Unit,
    onDeleteProfile: (String) -> Unit,
    onNavigateToCreate: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        floatingActionButton = {
            FloatingActionButton(
                onClick = onNavigateToCreate,
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.semantics { contentDescription = "Nueva preparación" }
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Nueva preparación")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp),
            contentPadding = PaddingValues(top = 20.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Mis preparaciones",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    IconButton(onClick = {}) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Ajustes",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Top Featured Active Session Card
            item {
                ActiveSessionFeaturedCard(
                    activeSession = activeSession,
                    onReturnToSession = onReturnToSession
                )
            }

            // Section Header
            item {
                Text(
                    text = "Guardadas",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            items(profiles, key = { it.id }) { profile ->
                SwipeableProfileCard(
                    profile = profile,
                    isLinkedToActiveSession = profile.id == activeSession.profileId,
                    onStartSession = {
                        if (profile.id == activeSession.profileId) {
                            onReturnToSession()
                        } else {
                            onStartSession(profile.id)
                        }
                    },
                    onEdit = { onEditProfile(profile) },
                    onDelete = { onDeleteProfile(profile.id) }
                )
            }
        }
    }
}

/**
 * Expressive Geometric Timer Illustration Component
 * Only the central acid lime hero shape rotates slowly and morphs every 4 seconds through:
 * Sunny -> Gem -> Pill -> Cookie4Sided -> Sunny.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ExpressiveGeometricTimerIllustration(modifier: Modifier = Modifier) {
    val backgroundColor = MaterialTheme.colorScheme.background
    val primaryContainerColor = MaterialTheme.colorScheme.primaryContainer
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val onSecondaryColor = MaterialTheme.colorScheme.onSecondary

    val morphs = remember {
        val shapes = listOf(
            MaterialShapes.Sunny,
            MaterialShapes.Gem,
            MaterialShapes.Pill,
            MaterialShapes.Cookie4Sided
        )
        List(shapes.size) { index ->
            Morph(
                start = shapes[index],
                end = shapes[(index + 1) % shapes.size]
            )
        }
    }

    var currentMorphIndex by remember { mutableIntStateOf(0) }
    val morphProgress = remember { Animatable(0f) }

    // Switch to the next shape on a ~4s cadence using M3 Expressive slow spatial spring (~650ms).
    LaunchedEffect(morphs) {
        while (true) {
            delay(3350.milliseconds)
            morphProgress.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = 0.72f,
                    stiffness = 110f
                )
            )
            currentMorphIndex = (currentMorphIndex + 1) % morphs.size
            morphProgress.snapTo(0f)
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "m3_expressive_rotation")
    val rotationDeg by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 24000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "lime_shape_rotation"
    )

    val morphPath = remember { Path() }
    val scaleMatrix = remember { Matrix() }

    Box(
        modifier = modifier.size(220.dp),
        contentAlignment = Alignment.Center
    ) {
        // Static decorative circles behind the lime hero shape
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val cy = size.height / 2f

            // Top-right filled lavender circle
            drawCircle(
                color = primaryContainerColor,
                radius = 44.dp.toPx(),
                center = Offset(cx + 42.dp.toPx(), cy - 38.dp.toPx())
            )

            // Bottom-left outlined dark circle
            val outlinedCenter = Offset(cx - 56.dp.toPx(), cy + 44.dp.toPx())
            val outlinedRadius = 32.dp.toPx()
            drawCircle(
                color = backgroundColor,
                radius = outlinedRadius,
                center = outlinedCenter
            )
            drawCircle(
                color = primaryContainerColor,
                radius = outlinedRadius,
                center = outlinedCenter,
                style = Stroke(width = 2.dp.toPx())
            )
        }

        // Only the lime shape rotates and morphs between M3 Expressive shapes
        Canvas(
            modifier = Modifier
                .size(156.dp)
                .graphicsLayer {
                    rotationZ = rotationDeg
                }
        ) {
            val morph = morphs[currentMorphIndex]
            morphPath.rewind()
            morph.toPath(progress = morphProgress.value, path = morphPath)

            scaleMatrix.reset()
            scaleMatrix.scale(x = size.width, y = size.height)
            morphPath.transform(scaleMatrix)

            drawPath(
                path = morphPath,
                color = secondaryColor
            )
        }

        // Upright timer icon centered inside the morphing lime shape
        Icon(
            imageVector = Icons.Rounded.Timer,
            contentDescription = null,
            tint = onSecondaryColor,
            modifier = Modifier.size(36.dp)
        )
    }
}

@Preview(name = "Home State 1: Empty", showBackground = true, backgroundColor = 0xFF180F23)
@Composable
fun EmptyStateHomePreview() {
    CompasTheme {
        EmptyStateHome(onCreateFirstProfile = {})
    }
}

@Preview(name = "Home State 2: Content", showBackground = true, backgroundColor = 0xFF180F23)
@Composable
fun ContentStateHomePreview() {
    CompasTheme {
        ContentStateHome(
            profiles = listOf(
                PreparationProfile(id = "1", name = "Fideos", estimatedDurationMinutes = 10, events = listOf(PreparationEvent(title = "Revolver", scheduledOffsetMinutes = 2))),
                PreparationProfile(id = "2", name = "Arroz", estimatedDurationMinutes = 15, events = listOf(PreparationEvent(title = "Bajar fuego", scheduledOffsetMinutes = 5)))
            ),
            activeSessionId = null,
            onStartSession = {},
            onEditProfile = {},
            onDeleteProfile = {},
            onNavigateToCreate = {}
        )
    }
}
