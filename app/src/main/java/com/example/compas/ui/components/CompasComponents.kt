package com.example.compas.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Wavy / Scalloped Linear Progress Indicator for Active Cooking Timers & Step Completion (Neon Acid Lime).
 */
@Composable
fun WavyLinearProgressIndicator(
    progress: Float, // 0.0 to 1.0
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.secondary,
    trackColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    height: Dp = 12.dp
) {
    val infiniteTransition = rememberInfiniteTransition(label = "wavy_progress")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 62.8f, // 20 * PI
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "phase"
    )

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
    ) {
        val width = size.width
        val canvasHeight = size.height
        val centerY = canvasHeight / 2f
        val wavelength = 30f
        val amplitude = 4f

        // Track path
        val trackPath = Path().apply {
            moveTo(0f, centerY)
            var x = 0f
            while (x <= width) {
                val y = centerY + kotlin.math.sin((x + phase) / wavelength * 2f * kotlin.math.PI.toFloat()) * amplitude
                lineTo(x, y)
                x += 2f
            }
        }
        drawPath(trackPath, color = trackColor, style = Stroke(width = 4.dp.toPx()))

        // Progress path
        val progressWidth = width * progress.coerceIn(0f, 1f)
        val progressPath = Path().apply {
            moveTo(0f, centerY)
            var x = 0f
            while (x <= progressWidth) {
                val y = centerY + kotlin.math.sin((x + phase) / wavelength * 2f * kotlin.math.PI.toFloat()) * amplitude
                lineTo(x, y)
                x += 2f
            }
        }
        drawPath(progressPath, color = color, style = Stroke(width = 6.dp.toPx()))
    }
}

/**
 * Mixed-Shape Button Group: pairs a circular icon action with a squircle primary action button.
 */
@Composable
fun MixedShapeButtonGroup(
    onIconClick: () -> Unit,
    onPrimaryClick: () -> Unit,
    primaryText: String,
    modifier: Modifier = Modifier,
    iconContent: @Composable () -> Unit
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Circular Icon Button
        Surface(
            onClick = onIconClick,
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            contentColor = MaterialTheme.colorScheme.primary,
            modifier = Modifier.height(56.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                iconContent()
            }
        }

        // Squircle Primary Button (16.dp radius)
        Button(
            onClick = onPrimaryClick,
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            ),
            modifier = Modifier.height(56.dp)
        ) {
            Text(
                text = primaryText,
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}
