package com.example.compas.ui.components

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.compas.ui.theme.CompasTheme

@Composable
fun CompasConfirmationDialog(
    title: String,
    message: String,
    confirmButtonText: String = "Eliminar",
    dismissButtonText: String = "Cancelar",
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(text = title, style = MaterialTheme.typography.titleLarge)
        },
        text = {
            Text(text = message, style = MaterialTheme.typography.bodyMedium)
        },
        confirmButton = {
            TextButton(
                onClick = onConfirm,
                colors =
                    ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error,
                    ),
            ) {
                Text(text = confirmButtonText)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = dismissButtonText)
            }
        },
        shape = RoundedCornerShape(28.dp),
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = modifier,
    )
}

@Preview(name = "Confirmation Dialog - Light", showBackground = true)
@Composable
fun CompasConfirmationDialogPreview() {
    CompasTheme(darkTheme = false) {
        CompasConfirmationDialog(
            title = "¿Eliminar acción?",
            message = "¿Estás seguro de que deseas eliminar esta acción personalizada?",
            onConfirm = {},
            onDismiss = {},
        )
    }
}

@Preview(name = "Confirmation Dialog - Dark", showBackground = true, backgroundColor = 0xFF180F23)
@Composable
fun CompasConfirmationDialogDarkPreview() {
    CompasTheme(darkTheme = true) {
        CompasConfirmationDialog(
            title = "¿Eliminar acción?",
            message = "¿Estás seguro de que deseas eliminar esta acción personalizada?",
            onConfirm = {},
            onDismiss = {},
        )
    }
}
