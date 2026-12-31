package com.example.compas.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollField
import androidx.compose.material3.ScrollFieldColors
import androidx.compose.material3.ScrollFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberScrollFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontSynthesis
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.compas.R
import com.example.compas.ui.theme.CompasTheme

/**
 * Reusable Scroll Field using Material 3 Expressive ScrollField for selecting minutes,
 * with toggle between ScrollField mode and Keyboard manual input mode.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun CompasMinuteScrollField(
    label: String,
    value: Int,
    onValueChanged: (Int) -> Unit,
    maxMinutes: Int,
    modifier: Modifier = Modifier
) {
    var isManualInput by remember { mutableStateOf(false) }
    var textInput by remember { mutableStateOf(value.toString()) }

    val minVal = 1
    val maxVal = maxMinutes
    val itemCount = (maxVal - minVal) + 1
    val initialIndex = (value - minVal).coerceIn(0, (itemCount - 1).coerceAtLeast(0))

    val scrollFieldState = rememberScrollFieldState(
        itemCount = itemCount,
        index = initialIndex
    )

    LaunchedEffect(value) {
        if (!isManualInput) {
            textInput = value.toString()
        }
    }

    val colors = ScrollFieldDefaults.colors()

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header row with label and toggle button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                IconButton(
                    onClick = { isManualInput = !isManualInput }
                ) {
                    Icon(
                        painter = painterResource(id = if (isManualInput) R.drawable.ic_swipe_vertical else R.drawable.ic_keyboard),
                        contentDescription = if (isManualInput) "Cambiar a modo scroll" else "Cambiar a modo teclado",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }

            // Input body: Manual keyboard input vs Material 3 Expressive ScrollField
            if (isManualInput) {
                OutlinedTextField(
                    value = textInput,
                    onValueChange = { input ->
                        textInput = input
                        val parsed = input.toIntOrNull()
                        if (parsed != null) {
                            val constrained = parsed.coerceIn(1, maxMinutes)
                            onValueChanged(constrained)
                        }
                    },
                    singleLine = true,
                    label = { Text("Ingrese minutos (Máx: $maxMinutes)") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    val primaryColor = MaterialTheme.colorScheme.primary
                    val gradientBrush = remember(primaryColor) {
                        Brush.horizontalGradient(
                            colors = listOf(Color.White, primaryColor)
                        )
                    }

                    ScrollField(
                        state = scrollFieldState,
                        modifier = Modifier.size(ScrollFieldDefaults.ScrollFieldHeight),
                        contentDescription = "$label entre 1 y $maxMinutes",
                        fieldAccessibilityDescription = { index -> (minVal + index).toString() },
                        colors = ScrollFieldDefaults.colors(containerColor = MaterialTheme.colorScheme.inverseOnSurface),
                        field = { index, selected, enabled ->
                            val valueToShow = minVal + index
                            if (selected && !isManualInput) {
                                LaunchedEffect(valueToShow) {
                                    if (valueToShow != value) {
                                        onValueChanged(valueToShow)
                                    }
                                }
                            }
                            Box(modifier = Modifier.fillMaxHeight(), contentAlignment = Alignment.Center) {
                                Text(
                                    text = valueToShow.toString(),
                                    style = (if (selected) {
                                        MaterialTheme.typography.displayLargeEmphasized
                                    } else {
                                        MaterialTheme.typography.displaySmall
                                    }).let { baseStyle ->
                                        if (selected) {
                                            baseStyle.copy(brush = gradientBrush)
                                        } else {
                                            baseStyle
                                        }
                                    },
                                    color = if (selected) Color.Unspecified else when {
                                        enabled -> colors.contentColor
                                        else -> colors.disabledContentColor
                                    }
                                )
                            }
                        }
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "min",
                        style = MaterialTheme.typography.displaySmallEmphasized,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Preview(name = "Compas Minute Scroll Field (Dark)", showBackground = true)
@Composable
fun CompasMinuteScrollFieldPreview() {
    CompasTheme(darkTheme = true) {
        var minutes by remember { mutableStateOf(15) }
        Box(modifier = Modifier.padding(16.dp)) {
            CompasMinuteScrollField(
                label = "Duración total estimada",
                value = minutes,
                onValueChanged = { minutes = it },
                maxMinutes = 120
            )
        }
    }
}

@Preview(name = "Compas Minute Scroll Field (Light)", showBackground = true)
@Composable
fun CompasMinuteScrollFieldLightPreview() {
    CompasTheme(darkTheme = false) {
        var minutes by remember { mutableStateOf(30) }
        Box(modifier = Modifier.padding(16.dp)) {
            CompasMinuteScrollField(
                label = "Duración total estimada",
                value = minutes,
                onValueChanged = { minutes = it },
                maxMinutes = 120
            )
        }
    }
}

