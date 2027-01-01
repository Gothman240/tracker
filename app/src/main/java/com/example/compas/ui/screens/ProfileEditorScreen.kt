package com.example.compas.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.compas.domain.model.PreparationEvent
import com.example.compas.domain.model.PreparationProfile
import com.example.compas.ui.components.CompasConfirmationDialog
import com.example.compas.ui.components.CompasMinuteScrollField
import com.example.compas.ui.components.CompasOutlinedTextField
import com.example.compas.ui.components.CompasSwipeableCard
import com.example.compas.ui.theme.CompasTheme

@Composable
fun ProfileEditorScreen(
    profileToEdit: PreparationProfile?,
    onSave: (PreparationProfile) -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
    onNameChanged: (String) -> Unit = {},
    onDurationChanged: (Int) -> Unit = {},
    onAddEvent: (Int) -> Unit = {},
    onEditEvent: (PreparationEvent, Int, Int) -> Unit = { _, _, _ -> },
    onDeleteEvent: (PreparationEvent) -> Unit = {},
) {
    var name by remember { mutableStateOf(profileToEdit?.name ?: "") }
    var durationMinutes by remember { mutableIntStateOf(profileToEdit?.estimatedDurationMinutes ?: 10) }
    var events by remember { mutableStateOf(profileToEdit?.events ?: emptyList()) }

    LaunchedEffect(profileToEdit?.name) {
        profileToEdit?.name?.let { if (it != name) name = it }
    }
    LaunchedEffect(profileToEdit?.estimatedDurationMinutes) {
        profileToEdit?.estimatedDurationMinutes?.let { if (it != durationMinutes) durationMinutes = it }
    }
    LaunchedEffect(profileToEdit?.events) {
        profileToEdit?.events?.let { events = it }
    }

    var eventPendingDelete by remember { mutableStateOf<PreparationEvent?>(null) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
    ) { innerPadding ->
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            // Header with back button
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onCancel) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Volver",
                        tint = MaterialTheme.colorScheme.onSurface,
                    )
                }
                Text(
                    text = if (profileToEdit == null || profileToEdit.name.isBlank()) "Nueva preparación" else "Editar preparación",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }

            // Profile Name Field using CompasOutlinedTextField
            CompasOutlinedTextField(
                value = name,
                onValueChange = {
                    name = it
                    onNameChanged(it)
                },
                label = "Nombre",
            )

            // Duration Field using CompasMinuteScrollField
            CompasMinuteScrollField(
                label = "Duración estimada",
                value = durationMinutes,
                onValueChanged = {
                    durationMinutes = it
                    onDurationChanged(it)
                },
                maxMinutes = 60,
            )

            if (events.isEmpty()) {
                Text(
                    text = "Eventos y recordatorios",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )

                // Clickable Events Container Card matching the design screenshot
                Card(
                    onClick = { onAddEvent(durationMinutes) },
                    shape = RoundedCornerShape(28.dp),
                    colors =
                        CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainer,
                        ),
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceContainerHighest,
                            contentColor = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.height(48.dp),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = null,
                                )
                            }
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Agregar primer evento",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Creá un recordatorio para esta preparación",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Eventos y recordatorios",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    OutlinedButton(
                        modifier = Modifier.heightIn(min = ButtonDefaults.ExtraSmallContainerHeight),
                        onClick = { onAddEvent(durationMinutes) },
                        shape = RoundedCornerShape(20.dp),
                        colors =
                            ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainer,
                                contentColor = MaterialTheme.colorScheme.onSurface,
                            ),
                        contentPadding = ButtonDefaults.ExtraSmallContentPadding,
                    ) {
                        Text(
                            text = "+ Evento",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }

                // List of events using CompasSwipeableCard
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .weight(1f),
                ) {
                    itemsIndexed(events, key = { _, it -> it.title + it.scheduledOffsetMinutes }) { index, event ->
                        CompasSwipeableCard(
                            onEdit = { onEditEvent(event, index, durationMinutes) },
                            onDelete = { eventPendingDelete = event },
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Card(
                                onClick = { onEditEvent(event, index, durationMinutes) },
                                shape = RoundedCornerShape(16.dp),
                                colors =
                                    CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.surfaceContainer,
                                    ),
                                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier =
                                        Modifier
                                            .fillMaxWidth()
                                            .padding(16.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(
                                        verticalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        Text(
                                            text = event.title.replaceFirstChar { it.uppercase() },
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                        Text(
                                            text = "Minuto ${event.scheduledOffsetMinutes} • ${event.priority.name.lowercase()}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (events.isEmpty()) {
                Spacer(modifier = Modifier.weight(1f))
            }

            // Bottom Action Button (e.g. Crear perfil)
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        val profile =
                            PreparationProfile(
                                id =
                                    profileToEdit?.id ?: java.util.UUID
                                        .randomUUID()
                                        .toString(),
                                name = name,
                                estimatedDurationMinutes = durationMinutes,
                                events = events,
                            )
                        onSave(profile)
                    }
                },
                shape = RoundedCornerShape(28.dp),
                colors =
                    ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    ),
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(56.dp),
            ) {
                Text(
                    text = if (profileToEdit == null || profileToEdit.name.isBlank()) "Crear perfil" else "Guardar cambios",
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }

    if (eventPendingDelete != null) {
        CompasConfirmationDialog(
            title = "Eliminar evento",
            message = "¿Estás seguro de que deseas eliminar '${eventPendingDelete?.title}'?",
            confirmButtonText = "Eliminar",
            dismissButtonText = "Cancelar",
            onConfirm = {
                val ev = eventPendingDelete
                if (ev != null) {
                    onDeleteEvent(ev)
                    events = events.filter { it != ev }
                }
                eventPendingDelete = null
            },
            onDismiss = {
                eventPendingDelete = null
            },
        )
    }
}

@Preview(name = "Profile Editor - New", showBackground = true)
@Composable
fun ProfileEditorNewPreview() {
    CompasTheme(darkTheme = true) {
        ProfileEditorScreen(
            profileToEdit = null,
            onSave = {},
            onCancel = {},
        )
    }
}

@Preview(name = "Profile Editor - Edit with Events", showBackground = true)
@Composable
fun ProfileEditorEditPreview() {
    CompasTheme(darkTheme = true) {
        ProfileEditorScreen(
            profileToEdit =
                PreparationProfile(
                    id = "1",
                    name = "Fideos con salsa",
                    estimatedDurationMinutes = 15,
                    events =
                        listOf(
                            PreparationEvent(title = "Hervir agua", scheduledOffsetMinutes = 5),
                            PreparationEvent(title = "Agregar fideos", scheduledOffsetMinutes = 10),
                        ),
                ),
            onSave = {},
            onCancel = {},
        )
    }
}
