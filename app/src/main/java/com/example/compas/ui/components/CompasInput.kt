package com.example.compas.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.compas.ui.theme.CompasTheme

/**
 * Reusable OutlinedTextField with string validation and quick clear (X) button.
 */
@Composable
fun CompasOutlinedTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    isError: Boolean = false,
    errorMessage: String? = null,
) {
    Column(modifier = modifier) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text(label) },
            isError = isError,
            singleLine = true,
            trailingIcon = {
                if (value.isNotEmpty()) {
                    IconButton(onClick = { onValueChange("") }) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Borrar texto",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors =
                OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                ),
        )
        if (isError && errorMessage != null) {
            Text(
                text = errorMessage,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(start = 16.dp, top = 4.dp),
            )
        }
    }
}

@Preview(name = "Compas Outlined Text Field - Light", showBackground = true)
@Composable
fun CompasOutlinedTextFieldPreview() {
    CompasTheme(darkTheme = false) {
        CompasOutlinedTextField(
            value = "Salsa de tomate",
            onValueChange = {},
            label = "Nombre de preparación",
            modifier = Modifier.padding(16.dp),
        )
    }
}

@Preview(name = "Compas Outlined Text Field Error - Dark", showBackground = true, backgroundColor = 0xFF180F23)
@Composable
fun CompasOutlinedTextFieldErrorDarkPreview() {
    CompasTheme(darkTheme = true) {
        CompasOutlinedTextField(
            value = "",
            onValueChange = {},
            label = "Nombre de preparación",
            isError = true,
            errorMessage = "El nombre es obligatorio",
            modifier = Modifier.padding(16.dp),
        )
    }
}
