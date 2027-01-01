package com.example.compas.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.compas.R
import com.example.compas.domain.model.PreparationEvent
import com.example.compas.domain.repository.CustomAction
import com.example.compas.ui.components.CompasActionChip
import com.example.compas.ui.components.CompasConfirmationDialog
import com.example.compas.ui.components.CompasMinuteScrollField
import com.example.compas.ui.components.CompasOutlinedTextField
import com.example.compas.ui.theme.CompasTheme

@Composable
fun EventEditorScreen(
    viewModel: EventEditorViewModel,
    maxDurationMinutes: Int,
    isEditing: Boolean = false,
    existingId: String? = null,
    onEventSaved: (PreparationEvent) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val customActions by viewModel.customActions.collectAsState()
    val selectedAction by viewModel.selectedAction.collectAsState()
    val isCustomMode by viewModel.isCustomMode.collectAsState()
    val customTitle by viewModel.customTitle.collectAsState()
    val saveAsRecurring by viewModel.saveAsRecurring.collectAsState()
    val offsetMinutes by viewModel.offsetMinutes.collectAsState()
    val actionToDelete by viewModel.actionToDelete.collectAsState()
    val titleError by viewModel.titleError.collectAsState()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Header with back button
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Volver",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
                Text(
                    text = "Crear Evento",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            // Section: Quick Action Chips Row (Scrollable horizontally)
            Text(
                text = "Acción del recordatorio",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                // Preset 1: Revolver
                item(key = "preset_revolver") {
                    CompasActionChip(
                        title = "Revolver",
                        iconPainter = painterResource(id = R.drawable.ic_revolver),
                        isSelected = !isCustomMode && selectedAction == "Revolver",
                        onClick = { viewModel.selectAction("Revolver") }
                    )
                }

                // Preset 2: Dar vuelta
                item(key = "preset_dar_vuelta") {
                    CompasActionChip(
                        title = "Dar vuelta",
                        iconPainter = painterResource(id = R.drawable.ic_dar_vuelta),
                        isSelected = !isCustomMode && selectedAction == "Dar vuelta",
                        onClick = { viewModel.selectAction("Dar vuelta") }
                    )
                }

                // Preset 3: Revisar
                item(key = "preset_revisar") {
                    CompasActionChip(
                        title = "Revisar",
                        iconPainter = painterResource(id = R.drawable.ic_revisar),
                        isSelected = !isCustomMode && selectedAction == "Revisar",
                        onClick = { viewModel.selectAction("Revisar") }
                    )
                }

                // User custom actions from Room (deletable via long press)
                items(customActions, key = { it.id }) { action ->
                    CompasActionChip(
                        title = action.title,
                        iconPainter = painterResource(id = R.drawable.ic_custom),
                        isSelected = !isCustomMode && selectedAction == action.title,
                        onClick = { viewModel.selectAction(action.title) },
                        onLongClick = { viewModel.requestDeleteCustomAction(action) }
                    )
                }

                // Preset 4: Otro (Always at the end)
                item(key = "preset_otro") {
                    CompasActionChip(
                        title = "Otro",
                        iconPainter = painterResource(id = R.drawable.ic_custom),
                        isSelected = isCustomMode,
                        onClick = { viewModel.setCustomMode(true) }
                    )
                }
            }

            // Custom Action Card (estado_2.png) when "Otro" is selected
            if (isCustomMode) {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            text = "Personalizar acción",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        CompasOutlinedTextField(
                            value = customTitle,
                            onValueChange = { viewModel.updateCustomTitle(it) },
                            label = "Nombre de la acción (ej. Hornear, Licuar)",
                            isError = titleError,
                            errorMessage = "El nombre no puede estar vacío"
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Guardar como acción recurrente",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Estará disponible en futuros eventos",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = saveAsRecurring,
                                onCheckedChange = { viewModel.setSaveAsRecurring(it) },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                                    checkedTrackColor = MaterialTheme.colorScheme.primary
                                )
                            )
                        }
                    }
                }
            }

            // Event Minute Scroll Field
            CompasMinuteScrollField(
                label = "Minuto del recordatorio",
                value = offsetMinutes.coerceAtMost(maxDurationMinutes),
                onValueChanged = { viewModel.updateOffsetMinutes(it) },
                maxMinutes = maxDurationMinutes
            )

            Spacer(modifier = Modifier.weight(1f))

            // Save Button
            Button(
                onClick = {
                    viewModel.createEvent(maxDurationMinutes, existingId = existingId) { event ->
                        onEventSaved(event)
                    }
                },
                shape = RoundedCornerShape(28.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                Text(
                    text = if (isEditing) "Actualizar" else "Guardar evento",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }

        // Delete Confirmation Dialog for custom actions
        if (actionToDelete != null) {
            CompasConfirmationDialog(
                title = "¿Eliminar acción personalizada?",
                message = "¿Deseas eliminar '${actionToDelete?.title}' de tus acciones guardadas?",
                onConfirm = { viewModel.confirmDeleteCustomAction() },
                onDismiss = { viewModel.dismissDeleteDialog() }
            )
        }
    }
}

@Preview(name = "Event Editor - Light", showBackground = true)
@Composable
fun EventEditorScreenPreview() {
    CompasTheme(darkTheme = false) {
        // Preview placeholder or mock viewModel setup
    }
}
