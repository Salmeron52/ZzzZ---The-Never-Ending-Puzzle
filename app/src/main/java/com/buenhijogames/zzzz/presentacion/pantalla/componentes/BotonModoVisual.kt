package com.buenhijogames.zzzz.presentacion.pantalla.componentes

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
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
                // Icono para indicar que se puede cambiar a Caramelo
                IconoCaramelo(
                    color = androidx.compose.material3.MaterialTheme.colorScheme.primary,
                    size = 32.dp
                )
            }
            ModoVisual.Caramelo -> {
                // Icono para indicar que se puede cambiar a Burbuja
                IconoBurbuja(
                    color = androidx.compose.material3.MaterialTheme.colorScheme.primary,
                    size = 32.dp
                )
            }
            ModoVisual.Burbuja -> {
                // Icono para indicar que se puede cambiar a Retro
                IconoRetro(
                    color = androidx.compose.material3.MaterialTheme.colorScheme.primary,
                    size = 32.dp
                )
            }
            ModoVisual.Retro -> {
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

/**
 * Icono personalizado para modo Caramelo (forma de caramelo envuelto).
 */
@androidx.annotation.Keep
@Composable
fun IconoCaramelo(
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
        
        // Dibujamos un caramelo envuelto: óvalo central con dos triángulos (lazos) a los lados.
        val anchoOvalo = this.size.width * 0.4f
        val altoOvalo = this.size.height * 0.35f
        
        // Lazo izquierdo
        val pathLazoIzq = androidx.compose.ui.graphics.Path().apply {
            moveTo(centerX - anchoOvalo / 2, centerY)
            lineTo(centerX - anchoOvalo, centerY - altoOvalo / 1.5f)
            lineTo(centerX - anchoOvalo, centerY + altoOvalo / 1.5f)
            close()
        }
        
        // Lazo derecho
        val pathLazoDer = androidx.compose.ui.graphics.Path().apply {
            moveTo(centerX + anchoOvalo / 2, centerY)
            lineTo(centerX + anchoOvalo, centerY - altoOvalo / 1.5f)
            lineTo(centerX + anchoOvalo, centerY + altoOvalo / 1.5f)
            close()
        }
        
        drawPath(path = pathLazoIzq, color = color, style = Stroke(width = 3f))
        drawPath(path = pathLazoDer, color = color, style = Stroke(width = 3f))
        
        drawOval(
            color = color,
            topLeft = Offset(centerX - anchoOvalo / 2, centerY - altoOvalo / 2),
            size = androidx.compose.ui.geometry.Size(anchoOvalo, altoOvalo),
            style = Stroke(width = 4f)
        )
    }
}

/**
 * Icono personalizado para modo Burbuja.
 * Dibuja círculos tipo "pompa de jabón".
 */
@androidx.annotation.Keep
@Composable
fun IconoBurbuja(
    color: Color,
    size: Dp,
    modifier: Modifier = Modifier,
    conCirculoNeon: Boolean = false
) {
    Canvas(modifier = modifier.size(size)) {
        val centerX = this.size.width / 2
        val centerY = this.size.height / 2
        val radioPrincipal = this.size.minDimension / 2.5f
        
        // 1. Burbuja principal en el centro
        drawCircle(
            color = color,
            radius = radioPrincipal,
            center = androidx.compose.ui.geometry.Offset(centerX, centerY),
            style = Stroke(width = 3f)
        )
        // Reflejo de la burbuja principal
        drawArc(
            color = color.copy(alpha = 0.7f),
            startAngle = 200f,
            sweepAngle = 70f,
            useCenter = false,
            topLeft = Offset(centerX - radioPrincipal * 0.8f, centerY - radioPrincipal * 0.8f),
            size = androidx.compose.ui.geometry.Size(radioPrincipal * 1.6f, radioPrincipal * 1.6f),
            style = Stroke(width = 2f)
        )

        // 2. Burbuja pequeñita satélite (arriba a la derecha)
        drawCircle(
            color = color,
            radius = radioPrincipal * 0.35f,
            center = Offset(centerX + radioPrincipal * 0.9f, centerY - radioPrincipal * 0.6f),
            style = Stroke(width = 2f)
        )
        
        // Círculo de neón (fallback para otros usos) si se requiere
        if (conCirculoNeon) {
            drawCircle(
                color = color.copy(alpha = 0.2f),
                radius = this.size.minDimension / 2.1f,
                center = androidx.compose.ui.geometry.Offset(centerX, centerY),
                style = Stroke(width = 4f)
            )
        }
    }
}

/**
 * Icono personalizado para el modo Retro (cuadrícula de píxeles/alien).
 */
@Composable
fun IconoRetro(
    color: Color,
    size: Dp,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier.size(size)
    ) {
        val pw = this.size.width / 4 // Pixel width
        val ph = this.size.height / 4 // Pixel height
        
        // Dibujar un pequeño "alien" o bloque pixelado estilo Space Invaders de 4x4
        val pixelArt = listOf(
            listOf(0, 1, 1, 0),
            listOf(1, 1, 1, 1),
            listOf(1, 0, 0, 1),
            listOf(1, 0, 0, 1)
        )
        
        for (y in pixelArt.indices) {
            for (x in pixelArt[y].indices) {
                if (pixelArt[y][x] == 1) {
                    drawRect(
                        color = color,
                        topLeft = Offset(x * pw, y * ph),
                        size = Size(pw - 2f, ph - 2f)
                    )
                }
            }
        }
    }
}
