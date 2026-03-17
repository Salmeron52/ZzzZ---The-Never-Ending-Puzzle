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
                    color = androidx.compose.material3.MaterialTheme.colorScheme.primary,
                    size = 32.dp
                )
            }
            ModoVisual.Neon -> {
                // Icono para indicar que se puede cambiar a Gradiente
                IconoGradiente(
                    color = androidx.compose.material3.MaterialTheme.colorScheme.primary,
                    size = 32.dp
                )
            }
            ModoVisual.Gradiente -> {
                // Icono para indicar que se puede cambiar a Cristal
                IconoCristal(
                    color = androidx.compose.material3.MaterialTheme.colorScheme.primary,
                    size = 32.dp
                )
            }
            ModoVisual.Cristal -> {
                // Icono para indicar que se puede cambiar a Clásico
                IconoClasico(
                    color = androidx.compose.material3.MaterialTheme.colorScheme.primary,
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
    modifier: Modifier = Modifier,
    conCirculoNeon: Boolean = false
) {
    Canvas(
        modifier = modifier.size(size)
    ) {
        val centerX = this.size.width / 2
        val centerY = this.size.height / 2
        val radius = this.size.minDimension / 3
        
        // Círculo de neón si está habilitado
        if (conCirculoNeon) {
            val radioCirculo = this.size.minDimension / 2.2f
            val grosorBorde = 3f
            
            // Efecto glow (2 capas)
            for (i in 2 downTo 1) {
                val grosorGlow = grosorBorde * (1 + i * 0.5f)
                val alphaGlow = 0.2f / i
                
                drawCircle(
                    color = color.copy(alpha = alphaGlow),
                    radius = radioCirculo,
                    center = androidx.compose.ui.geometry.Offset(centerX, centerY),
                    style = Stroke(width = grosorGlow)
                )
            }
            
            // Círculo principal
            drawCircle(
                color = color,
                radius = radioCirculo,
                center = androidx.compose.ui.geometry.Offset(centerX, centerY),
                style = Stroke(width = grosorBorde)
            )
        }
        
        // Círculo central
        drawCircle(
            color = color,
            radius = radius / 2,
            center = androidx.compose.ui.geometry.Offset(centerX, centerY)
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
    modifier: Modifier = Modifier,
    conCirculoNeon: Boolean = false
) {
    Canvas(
        modifier = modifier.size(size)
    ) {
        val padding = this.size.minDimension * 0.2f
        val cornerRadius = 8f
        
        // Círculo de neón si está habilitado
        if (conCirculoNeon) {
            val centerX = this.size.width / 2
            val centerY = this.size.height / 2
            val radioCirculo = this.size.minDimension / 2.2f
            val grosorBorde = 3f
            
            // Efecto glow (2 capas)
            for (i in 2 downTo 1) {
                val grosorGlow = grosorBorde * (1 + i * 0.5f)
                val alphaGlow = 0.2f / i
                
                drawCircle(
                    color = color.copy(alpha = alphaGlow),
                    radius = radioCirculo,
                    center = androidx.compose.ui.geometry.Offset(centerX, centerY),
                    style = Stroke(width = grosorGlow)
                )
            }
            
            // Círculo principal
            drawCircle(
                color = color,
                radius = radioCirculo,
                center = androidx.compose.ui.geometry.Offset(centerX, centerY),
                style = Stroke(width = grosorBorde)
            )
        }
        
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

/**
 * Icono personalizado para modo Gradiente (cuadrado con gradiente diagonal).
 */
@Composable
fun IconoGradiente(
    color: Color,
    size: Dp,
    modifier: Modifier = Modifier,
    conCirculoNeon: Boolean = false
) {
    Canvas(
        modifier = modifier.size(size)
    ) {
        val centerX = this.size.width / 2
        val centerY = this.size.height / 2
        val padding = this.size.minDimension * 0.2f
        val cornerRadius = 8f
        
        // Círculo de neón si está habilitado
        if (conCirculoNeon) {
            val radioCirculo = this.size.minDimension / 2.2f
            val grosorBorde = 3f
            
            // Efecto glow (2 capas)
            for (i in 2 downTo 1) {
                val grosorGlow = grosorBorde * (1 + i * 0.5f)
                val alphaGlow = 0.2f / i
                
                drawCircle(
                    color = color.copy(alpha = alphaGlow),
                    radius = radioCirculo,
                    center = androidx.compose.ui.geometry.Offset(centerX, centerY),
                    style = Stroke(width = grosorGlow)
                )
            }
            
            // Círculo principal
            drawCircle(
                color = color,
                radius = radioCirculo,
                center = androidx.compose.ui.geometry.Offset(centerX, centerY),
                style = Stroke(width = grosorBorde)
            )
        }
        
        // Cuadrado con gradiente diagonal (3 colores)
        val gradiente = androidx.compose.ui.graphics.Brush.linearGradient(
            colors = listOf(
                Color(0xFFFF6B6B),  // Rojo coral
                Color(0xFFFFD93D),  // Amarillo dorado
                Color(0xFF6BCF7F)   // Verde menta
            ),
            start = Offset(padding, padding),
            end = Offset(this.size.width - padding, this.size.height - padding)
        )
        
        drawRoundRect(
            brush = gradiente,
            topLeft = Offset(padding, padding),
            size = androidx.compose.ui.geometry.Size(
                this.size.width - padding * 2,
                this.size.height - padding * 2
            ),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(cornerRadius, cornerRadius)
        )
    }
}

/**
 * Icono personalizado para modo Cristal (cuadrado con efecto glassmorphism).
 */
@androidx.annotation.Keep
@Composable
fun IconoCristal(
    color: Color,
    size: Dp,
    modifier: Modifier = Modifier,
    conCirculoNeon: Boolean = false
) {
    Canvas(
        modifier = modifier.size(size)
    ) {
        val centerX = this.size.width / 2
        val centerY = this.size.height / 2
        val padding = this.size.minDimension * 0.2f
        val cornerRadius = 8f
        
        // Círculo de neón si está habilitado
        if (conCirculoNeon) {
            val radioCirculo = this.size.minDimension / 2.2f
            val grosorBorde = 3f
            
            // Efecto glow (2 capas)
            for (i in 2 downTo 1) {
                val grosorGlow = grosorBorde * (1 + i * 0.5f)
                val alphaGlow = 0.2f / i
                
                drawCircle(
                    color = color.copy(alpha = alphaGlow),
                    radius = radioCirculo,
                    center = androidx.compose.ui.geometry.Offset(centerX, centerY),
                    style = Stroke(width = grosorGlow)
                )
            }
            
            // Círculo principal
            drawCircle(
                color = color,
                radius = radioCirculo,
                center = androidx.compose.ui.geometry.Offset(centerX, centerY),
                style = Stroke(width = grosorBorde)
            )
        }
        
        // Cuadrado con relleno semi-transparente (efecto glassmorphism)
        drawRoundRect(
            color = color.copy(alpha = 0.2f),
            topLeft = Offset(padding, padding),
            size = androidx.compose.ui.geometry.Size(
                this.size.width - padding * 2,
                this.size.height - padding * 2
            ),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(cornerRadius, cornerRadius)
        )
        
        // Borde brillante
        drawRoundRect(
            color = color.copy(alpha = 0.8f),
            topLeft = Offset(padding, padding),
            size = androidx.compose.ui.geometry.Size(
                this.size.width - padding * 2,
                this.size.height - padding * 2
            ),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(cornerRadius, cornerRadius),
            style = Stroke(width = 3f)
        )
    }
}
