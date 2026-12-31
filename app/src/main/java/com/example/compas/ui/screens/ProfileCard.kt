package com.example.compas.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.compas.domain.model.ActiveSession
import com.example.compas.domain.model.PreparationEvent
import com.example.compas.domain.model.PreparationProfile
import com.example.compas.ui.theme.CompasTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SwipeableProfileCard(
    profile: PreparationProfile,
    isLinkedToActiveSession: Boolean,
    onStartSession: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (isLinkedToActiveSession) {
        // When active, block swipeable behavior to prevent editing or deleting
        ProfileCard(
            profile = profile,
            isLinkedToActiveSession = true,
            onStartSession = onStartSession,
            onEdit = onEdit,
            modifier = modifier
        )
    } else {
        var hasTriggeredAction by remember { mutableStateOf(false) }

        val dismissState = rememberSwipeToDismissBoxState(
            confirmValueChange = { dismissValue ->
                when (dismissValue) {
                    SwipeToDismissBoxValue.StartToEnd -> {
                        if (!hasTriggeredAction) {
                            hasTriggeredAction = true
                            onEdit()
                        }
                        false
                    }
                    SwipeToDismissBoxValue.EndToStart -> {
                        if (!hasTriggeredAction) {
                            hasTriggeredAction = true
                            onDelete()
                        }
                        true
                    }
                    SwipeToDismissBoxValue.Settled -> {
                        hasTriggeredAction = false
                        false
                    }
                }
            }
        )

        val haptic = LocalHapticFeedback.current
        LaunchedEffect(dismissState.targetValue) {
            if (dismissState.targetValue != SwipeToDismissBoxValue.Settled) {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            }
        }

        SwipeToDismissBox(
            state = dismissState,
            backgroundContent = {
                val direction = dismissState.dismissDirection
                val color by animateColorAsState(
                    when (direction) {
                        SwipeToDismissBoxValue.StartToEnd -> MaterialTheme.colorScheme.primaryContainer
                        SwipeToDismissBoxValue.EndToStart -> MaterialTheme.colorScheme.errorContainer
                        else -> Color.Transparent
                    },
                    label = "dismiss_color"
                )
                val alignment = when (direction) {
                    SwipeToDismissBoxValue.StartToEnd -> Alignment.CenterStart
                    SwipeToDismissBoxValue.EndToStart -> Alignment.CenterEnd
                    else -> Alignment.Center
                }
                val icon = when (direction) {
                    SwipeToDismissBoxValue.StartToEnd -> Icons.Rounded.Edit
                    SwipeToDismissBoxValue.EndToStart -> Icons.Rounded.Delete
                    else -> null
                }
                val tint = when (direction) {
                    SwipeToDismissBoxValue.StartToEnd -> MaterialTheme.colorScheme.onPrimaryContainer
                    SwipeToDismissBoxValue.EndToStart -> MaterialTheme.colorScheme.onErrorContainer
                    else -> Color.Transparent
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(color, shape = RoundedCornerShape(28.dp, 8.dp, 28.dp, 8.dp))
                        .padding(horizontal = 24.dp),
                    contentAlignment = alignment
                ) {
                    icon?.let {
                        Icon(
                            imageVector = it,
                            contentDescription = null,
                            tint = tint,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            },
            content = {
                ProfileCard(
                    profile = profile,
                    isLinkedToActiveSession = false,
                    onStartSession = onStartSession,
                    onEdit = onEdit
                )
            },
            modifier = modifier
        )
    }
}

@Composable
fun ProfileCard(
    profile: PreparationProfile,
    isLinkedToActiveSession: Boolean,
    onStartSession: () -> Unit,
    onEdit: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (isLinkedToActiveSession) {
        Card(
            onClick = onStartSession,
            shape = RoundedCornerShape(28.dp, 8.dp, 28.dp, 8.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
            ),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary),
            modifier = modifier.fillMaxWidth()
        ) {
            ProfileCardContent(profile = profile, isLinkedToActiveSession = true, onStartSession = onStartSession)
        }
    } else {
        Card(
            shape = RoundedCornerShape(28.dp, 8.dp, 28.dp, 8.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
            ),
            border = null,
            modifier = modifier.fillMaxWidth()
        ) {
            ProfileCardContent(profile = profile, isLinkedToActiveSession = false, onStartSession = onStartSession)
        }
    }
}

@Composable
private fun ProfileCardContent(
    profile: PreparationProfile,
    isLinkedToActiveSession: Boolean,
    onStartSession: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(20.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (isLinkedToActiveSession) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(MaterialTheme.colorScheme.secondary, CircleShape)
                    )
                }
                Text(
                    text = profile.name,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Text(
                text = "${profile.estimatedDurationMinutes} min • ${profile.events.size} eventos",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Right side action button (Play vs ArrowForward)
        Surface(
            onClick = onStartSession,
            shape = CircleShape,
            color = if (isLinkedToActiveSession) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primaryContainer,
            contentColor = if (isLinkedToActiveSession) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.size(48.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = if (isLinkedToActiveSession) Icons.AutoMirrored.Filled.ArrowForward else Icons.Default.PlayArrow,
                    contentDescription = if (isLinkedToActiveSession) "Ver sesión activa" else "Iniciar sesión",
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

@Composable
fun ActiveSessionFeaturedCard(
    activeSession: ActiveSession,
    onReturnToSession: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        ),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.surface, CircleShape)
                        .padding(16.dp, 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .background(MaterialTheme.colorScheme.secondary, CircleShape)
                    )
                    Text(
                        text = "EN CURSO",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }

                Icon(
                    imageVector = Icons.Rounded.Timer,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(26.dp)
                )
            }

            //OTRO MOCK
            Text(
                text = "06:42",
                style = MaterialTheme.typography.displayLarge,
                color = MaterialTheme.colorScheme.surface
            )

            //Traer futuros eventos de la base de datos, por ahora es un MOCK
            if (activeSession.events.isNotEmpty()) {
                Text(
                    text = "Próximo: ${activeSession.events.first().title} en 01:15",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }

            Button(
                onClick = onReturnToSession,
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.onSurface
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(text = "Volver", style = MaterialTheme.typography.labelLarge)
                    Spacer(Modifier.weight(1f))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Preview(name = "Active Session Featured Card", showBackground = true)
@Composable
fun ActiveSessionFeaturedCardPreview() {
    CompasTheme {
        ActiveSessionFeaturedCard(
            activeSession = ActiveSession(
                id = "session_1",
                profileId = "profile_1",
                name = "Fideos con salsa",
                estimatedDurationMinutes = 15,
                startTimeEpochMillis = System.currentTimeMillis(),
                events = listOf(
                    PreparationEvent(
                        title = "Hervir agua",
                        scheduledOffsetMinutes = 5
                    )
                )
            ),
            onReturnToSession = {}
        )
    }
}

@Preview(name = "Profile Card (Normal)", showBackground = true)
@Composable
fun ProfileCardPreview() {
    CompasTheme {
        Box(modifier = Modifier.padding(16.dp)) {
            ProfileCard(
                profile = PreparationProfile(
                    name = "Panqueques caseros",
                    estimatedDurationMinutes = 20,
                    events = listOf(
                        PreparationEvent(title = "Batir huevos", scheduledOffsetMinutes = 2),
                        PreparationEvent(title = "Cocinar en sartén", scheduledOffsetMinutes = 15)
                    )
                ),
                isLinkedToActiveSession = false,
                onStartSession = {},
                onEdit = {}
            )
        }
    }
}

@Preview(name = "Profile Card (Linked to Active Session)", showBackground = true)
@Composable
fun ProfileCardActivePreview() {
    CompasTheme {
        Box(modifier = Modifier.padding(16.dp)) {
            ProfileCard(
                profile = PreparationProfile(
                    name = "Panqueques caseros",
                    estimatedDurationMinutes = 20,
                    events = listOf(
                        PreparationEvent(title = "Batir huevos", scheduledOffsetMinutes = 2),
                        PreparationEvent(title = "Cocinar en sartén", scheduledOffsetMinutes = 15)
                    )
                ),
                isLinkedToActiveSession = true,
                onStartSession = {},
                onEdit = {}
            )
        }
    }
}
