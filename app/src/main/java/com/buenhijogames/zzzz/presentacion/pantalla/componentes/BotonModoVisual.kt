package com.buenhijogames.zzzz.presentacion.pantalla.componentes

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.buenhijogames.zzzz.dominio.modelo.ModoVisual
import kotlin.math.cos
import kotlin.math.sin

/**
 * Botón para alternar entre modos visuales.
 * Muestra el icono del modo al que se puede cambiar.
 */
@Composable
fun BotonModoVisual(
    modoActual: ModoVisual,
    onCambiarModo: () -> Unit,
    modifier: Modifier = Modifier
) {
    IconButton(
        onClick = onCambiarModo,
        modifier = modifier.size(48.dp)
    ) {
        when (modoActual) {
            ModoVisual.Clasico -> {
                // Icono para indicar que se puede cambiar a Neon
                IconoNeon(
                    color = MaterialTheme.colorScheme.primary,
                    size = 32.dp
                )
            }
            ModoVisual.Neon -> {
                // Icono para indicar que se puede cambiar a Clásico
                IconoClasico(
                    color = MaterialTheme.colorScheme.primary,
                    size = 32.dp
                )
            }
        }
    }
}

/**
 * Icono personalizado para modo Neon (estrella con rayos).
 */
@Composable
fun IconoNeon(
    color: Color,
    size: Dp,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier.size(size)
    ) {
        val centerX = this.size.width / 2
        val centerY = this.size.height / 2
        val radius = this.size.minDimension / 3
        
        // Círculo central
        drawCircle(
            color = color,
            radius = radius / 2,
            center = Offset(centerX, centerY)
        )
        
        // Rayos (8 líneas desde el centro)
        for (i in 0 until 8) {
            val angle = (i * 45f) * (Math.PI / 180f).toFloat()
            val startX = centerX + cos(angle) * radius * 0.6f
            val startY = centerY + sin(angle) * radius * 0.6f
            val endX = centerX + cos(angle) * radius * 1.5f
            val endY = centerY + sin(angle) * radius * 1.5f
            
            drawLine(
                color = color,
                start = Offset(startX, startY),
                end = Offset(endX, endY),
                strokeWidth = 3f
            )
        }
    }
}

/**
 * Icono personalizado para modo Clásico (cuadrado simple).
 */
@Composable
fun IconoClasico(
    color: Color,
    size: Dp,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier.size(size)
    ) {
        val padding = this.size.minDimension * 0.2f
        val cornerRadius = 8f
        
        drawRoundRect(
            color = color,
            topLeft = Offset(padding, padding),
            size = androidx.compose.ui.geometry.Size(
                this.size.width - padding * 2,
                this.size.height - padding * 2
            ),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(cornerRadius, cornerRadius),
            style = Stroke(width = 4f)
        )
    }
}
