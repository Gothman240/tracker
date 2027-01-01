package com.example.compas.ui.screens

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.MoreTime
import androidx.compose.material.icons.filled.OutlinedFlag
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.compas.domain.model.ActionType
import com.example.compas.domain.model.ActiveSession
import com.example.compas.domain.model.PreparationEvent
import com.example.compas.ui.components.CompasActiveEventItem
import com.example.compas.ui.components.CompasCurrentEventCard
import com.example.compas.ui.components.CompasWavyCircularProgress
import com.example.compas.ui.theme.CompasTheme

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ActiveSessionScreen(
    viewModel: ActiveSessionViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val session by viewModel.activeSession.collectAsState()

    ActiveSessionContent(
        session = session,
        onBack = onBack,
        onTogglePause = { viewModel.togglePause() },
        onCompleteEvent = { eventId, isCompleted -> viewModel.completeEvent(eventId, isCompleted) },
        onExtendEvent = { eventId -> viewModel.extendEventOffset(eventId, 2) },
        onEndSession = {
            viewModel.endSession()
            onBack()
        },
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ActiveSessionContent(
    session: ActiveSession?,
    onBack: () -> Unit,
    onTogglePause: () -> Unit,
    onCompleteEvent: (String, Boolean) -> Unit,
    onExtendEvent: (String) -> Unit,
    onEndSession: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (session != null) {
                Surface(
                    color = MaterialTheme.colorScheme.background,
                    tonalElevation = 8.dp,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        // 1. Pausar / Reanudar Button
                        Button(
                            onClick = onTogglePause,
                            shape = RoundedCornerShape(16.dp),
                            colors =
                                ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                    contentColor = MaterialTheme.colorScheme.onSurface,
                                ),
                            modifier =
                                Modifier
                                    .weight(1f)
                        ) {
                            Icon(
                                imageVector = if (session.isPaused) Icons.Default.PlayArrow else Icons.Default.Pause,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (session.isPaused) "Reanudar" else "Pausar",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                            )
                        }

                        // 2. Finalizar Button
                        Button(
                            onClick = onEndSession,
                            shape = RoundedCornerShape(16.dp),
                            colors =
                                ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.secondary,
                                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                ),
                            modifier =
                                Modifier
                                    .weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.OutlinedFlag,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Finalizar",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }
        },
    ) { innerPadding ->
        if (session == null) {
            Box(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Text(
                        text = "No hay ninguna sesión activa",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Button(onClick = onBack) {
                        Text(text = "Volver al inicio")
                    }
                }
            }
        } else {
            Column(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                // Header with back button and active profile name
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver",
                            tint = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    Text(
                        text = session.name.replaceFirstChar { it.uppercase() },
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(modifier = Modifier.width(48.dp))
                }

                // Wavy Circular Progress Indicator Section
                Box(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    val completedCount = session.events.count { it.isCompleted }
                    val totalEvents = session.events.size.coerceAtLeast(1)
                    val calculatedProgress = (completedCount.toFloat() / totalEvents.toFloat()).coerceIn(0.1f, 1f)

                    val pausedColor = MaterialTheme.colorScheme.error
                    val activeColor = MaterialTheme.colorScheme.primary

                    CompasWavyCircularProgress(
                        progress = if (session.isPaused) 0.5f else calculatedProgress,
                        isAnimated = !session.isPaused,
                        modifier = Modifier.size(240.dp),
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = if (session.isPaused) "PAUSADO" else "EN CURSO",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (session.isPaused) pausedColor else activeColor,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = "${session.estimatedDurationMinutes}:00",
                                style = MaterialTheme.typography.displayMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "${session.estimatedDurationMinutes} min totales",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }

                // Current Active Event Card ("Evento actual" / "Revolver")
                val currentEvent = session.events.firstOrNull { !it.isCompleted }
                if (currentEvent != null) {
                    CompasCurrentEventCard(
                        event = currentEvent,
                        onAddTwoMinutes = { onExtendEvent(currentEvent.id) },
                        onRealized = { onCompleteEvent(currentEvent.id, true) },
                    )
                }

                // "Próximos pasos" Section Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Próximos pasos",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    val pendingCount = session.events.count { !it.isCompleted }
                    Text(
                        text = "$pendingCount pendientes",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }

                // Events List rendered with CompasActiveEventItem in timeline format
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(0.dp),
                    contentPadding = PaddingValues(bottom = 16.dp),
                ) {
                    itemsIndexed(session.events, key = { _, it -> it.id }) { index, event ->
                        CompasActiveEventItem(
                            event = event,
                            isLast = index == session.events.size - 1,
                            onToggleCompletion = { isCompleted ->
                                onCompleteEvent(event.id, isCompleted)
                            },
                            modifier = Modifier.padding(vertical = 4.dp),
                        )
                    }
                }
            }
        }
    }
}

@Preview(name = "Active Session Screen - Light", showBackground = true)
@Composable
fun ActiveSessionScreenPreview() {
    CompasTheme(darkTheme = false) {
        ActiveSessionContent(
            session =
                ActiveSession(
                    id = "s1",
                    profileId = "p1",
                    name = "Fideos con salsa",
                    estimatedDurationMinutes = 15,
                    startTimeEpochMillis = System.currentTimeMillis(),
                    events =
                        listOf(
                            PreparationEvent(
                                id = "e1",
                                title = "Sal y agua",
                                actionType = ActionType.CUSTOM,
                                scheduledOffsetMinutes = 5,
                                isCompleted = true,
                            ),
                            PreparationEvent(
                                id = "e2",
                                title = "Revolver fideos",
                                actionType = ActionType.STIR,
                                scheduledOffsetMinutes = 10,
                                isCompleted = false,
                            ),
                            PreparationEvent(
                                id = "e3",
                                title = "Servir y disfrutar",
                                actionType = ActionType.CUSTOM,
                                scheduledOffsetMinutes = 15,
                                isCompleted = false,
                            ),
                        ),
                ),
            onBack = {},
            onTogglePause = {},
            onCompleteEvent = { _, _ -> },
            onExtendEvent = {},
            onEndSession = {},
        )
    }
}
