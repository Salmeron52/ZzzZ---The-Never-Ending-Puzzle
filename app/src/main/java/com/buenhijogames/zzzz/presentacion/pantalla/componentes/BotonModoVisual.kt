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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.buenhijogames.zzzz.R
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
    val descModo = "${stringResource(R.string.visual_mode_desc)}: ${stringResource(modoActual.nombreRes)}"
    IconButton(
        onClick = onCambiarModo,
        modifier = modifier
            .size(48.dp)
            .semantics { contentDescription = descModo }
    ) {
        val colorIcono = when (modoActual) {
            ModoVisual.BlancoPuro -> PaletaBlancoPuro.ColorTitulo
            ModoVisual.Galaxia -> PaletaGalaxia.ColorTitulo
            ModoVisual.Terminal -> PaletaTerminal.obtenerColorPrimario(
                com.buenhijogames.zzzz.ui.theme.LocalEsModoOscuro.current
            )
            ModoVisual.Dorado -> PaletaDorado.OroMedio
            ModoVisual.CienciaFiccion -> PaletaCienciaFiccion.ColorTitulo
            else -> MaterialTheme.colorScheme.primary
        }
        IconoModoVisual(
            modo = modoActual,
            color = colorIcono,
            size = 32.dp
        )
    }
}

/**
 * Muestra el icono representativo de un [ModoVisual] concreto.
 */
@Composable
fun IconoModoVisual(
    modo: ModoVisual,
    color: Color,
    size: Dp,
    modifier: Modifier = Modifier
) {
    when (modo) {
        ModoVisual.Clasico -> IconoClasico(color = color, size = size, modifier = modifier)
        ModoVisual.Neon -> IconoNeon(color = color, size = size, modifier = modifier)
        ModoVisual.BlancoPuro -> IconoBlancoPuro(color = color, size = size, modifier = modifier)
        ModoVisual.Gradiente -> IconoGradiente(color = color, size = size, modifier = modifier)
        ModoVisual.Cristal -> IconoCristal(color = color, size = size, modifier = modifier)
        ModoVisual.Caramelo -> IconoCaramelo(color = color, size = size, modifier = modifier)
        ModoVisual.Burbuja -> IconoBurbuja(color = color, size = size, modifier = modifier)
        ModoVisual.Retro -> IconoRetro(color = color, size = size, modifier = modifier)
        ModoVisual.Galaxia -> IconoGalaxia(color = color, size = size, modifier = modifier)
        ModoVisual.Papel -> IconoPapel(color = color, size = size, modifier = modifier)
        ModoVisual.Terminal -> IconoTerminal(color = color, size = size, modifier = modifier)
        ModoVisual.Atardecer -> IconoAtardecer(color = color, size = size, modifier = modifier)
        ModoVisual.Oceano -> IconoOceano(color = color, size = size, modifier = modifier)
        ModoVisual.Bosque -> IconoBosque(color = color, size = size, modifier = modifier)
        ModoVisual.Dorado -> IconoDorado(color = color, size = size, modifier = modifier)
        ModoVisual.Fantasia -> IconoFantasia(color = color, size = size, modifier = modifier)
        ModoVisual.Dibujos -> IconoDibujos(color = color, size = size, modifier = modifier)
        ModoVisual.CienciaFiccion -> IconoCienciaFiccion(color = color, size = size, modifier = modifier)
        ModoVisual.Vitral -> IconoVitral(color = color, size = size, modifier = modifier)
        ModoVisual.Steampunk -> IconoSteampunk(color = color, size = size, modifier = modifier)
        ModoVisual.Acuarela -> IconoAcuarela(color = color, size = size, modifier = modifier)
        ModoVisual.AltoContraste -> IconoAltoContraste(color = color, size = size, modifier = modifier)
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

/**
 * Icono para modo Blanco Puro (marco cuadrado minimalista blanco con borde doble).
 */
@Composable
fun IconoBlancoPuro(
    color: Color,
    size: Dp,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(size)) {
        val pad = this.size.minDimension * 0.16f
        val innerPad = this.size.minDimension * 0.32f
        val corner = androidx.compose.ui.geometry.CornerRadius(6f, 6f)
        drawRoundRect(
            color = Color.White,
            topLeft = Offset(pad, pad),
            size = Size(this.size.width - pad * 2, this.size.height - pad * 2),
            cornerRadius = corner
        )
        drawRoundRect(
            color = color,
            topLeft = Offset(pad, pad),
            size = Size(this.size.width - pad * 2, this.size.height - pad * 2),
            cornerRadius = corner,
            style = Stroke(width = 3.5f)
        )
        drawRoundRect(
            color = color.copy(alpha = 0.45f),
            topLeft = Offset(innerPad, innerPad),
            size = Size(this.size.width - innerPad * 2, this.size.height - innerPad * 2),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(3f, 3f),
            style = Stroke(width = 2f)
        )
    }
}

/**
 * Icono para modo Galaxia (planeta con anillo y estrella).
 */
@Composable
fun IconoGalaxia(
    color: Color,
    size: Dp,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(size)) {
        val cx = this.size.width / 2f
        val cy = this.size.height / 2f
        val r = this.size.minDimension * 0.24f
        drawCircle(color = color, radius = r, center = Offset(cx, cy), style = Stroke(width = 3f))
        drawOval(
            color = color,
            topLeft = Offset(cx - r * 1.7f, cy - r * 0.55f),
            size = Size(r * 3.4f, r * 1.1f),
            style = Stroke(width = 2.5f)
        )
        drawCircle(
            color = color,
            radius = r * 0.25f,
            center = Offset(cx + r * 1.3f, cy - r * 1.1f)
        )
    }
}

/**
 * Icono para modo Papel / Origami (hoja con esquina doblada).
 */
@Composable
fun IconoPapel(
    color: Color,
    size: Dp,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(size)) {
        val pad = this.size.minDimension * 0.18f
        val w = this.size.width - pad * 2
        val h = this.size.height - pad * 2
        val fold = w * 0.32f
        val path = androidx.compose.ui.graphics.Path().apply {
            moveTo(pad, pad)
            lineTo(pad + w - fold, pad)
            lineTo(pad + w, pad + fold)
            lineTo(pad + w, pad + h)
            lineTo(pad, pad + h)
            close()
        }
        drawPath(path = path, color = color, style = Stroke(width = 3f))
        drawLine(
            color = color,
            start = Offset(pad + w - fold, pad),
            end = Offset(pad + w - fold, pad + fold),
            strokeWidth = 2.5f
        )
        drawLine(
            color = color,
            start = Offset(pad + w - fold, pad + fold),
            end = Offset(pad + w, pad + fold),
            strokeWidth = 2.5f
        )
    }
}

/**
 * Icono para modo Terminal (símbolo >_ dentro de un marco).
 */
@Composable
fun IconoTerminal(
    color: Color,
    size: Dp,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(size)) {
        val pad = this.size.minDimension * 0.14f
        drawRect(
            color = color,
            topLeft = Offset(pad, pad),
            size = Size(this.size.width - pad * 2, this.size.height - pad * 2),
            style = Stroke(width = 3f)
        )
        val cx = this.size.width * 0.32f
        val cy = this.size.height * 0.5f
        val step = this.size.minDimension * 0.13f
        drawLine(color, Offset(cx, cy - step), Offset(cx + step, cy), strokeWidth = 3f)
        drawLine(color, Offset(cx + step, cy), Offset(cx, cy + step), strokeWidth = 3f)
        drawLine(
            color,
            Offset(cx + step * 1.6f, cy + step),
            Offset(cx + step * 3.0f, cy + step),
            strokeWidth = 3f
        )
    }
}

@Composable
fun IconoAtardecer(color: Color, size: Dp, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        drawArc(
            color = color,
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(w * 0.22f, h * 0.28f),
            size = Size(w * 0.56f, h * 0.56f),
            style = Stroke(width = 3f)
        )
        drawLine(color, Offset(w * 0.14f, h * 0.62f), Offset(w * 0.86f, h * 0.62f), strokeWidth = 3f)
        drawLine(color, Offset(w * 0.26f, h * 0.76f), Offset(w * 0.74f, h * 0.76f), strokeWidth = 2.5f)
    }
}

@Composable
fun IconoOceano(color: Color, size: Dp, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        for (row in listOf(0.4f, 0.64f)) {
            val path = androidx.compose.ui.graphics.Path().apply {
                moveTo(w * 0.14f, h * row)
                quadraticTo(w * 0.32f, h * (row - 0.14f), w * 0.5f, h * row)
                quadraticTo(w * 0.68f, h * (row + 0.14f), w * 0.86f, h * row)
            }
            drawPath(path, color = color, style = Stroke(width = 3f))
        }
    }
}

@Composable
fun IconoBosque(color: Color, size: Dp, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val tree = androidx.compose.ui.graphics.Path().apply {
            moveTo(w * 0.5f, h * 0.16f)
            lineTo(w * 0.8f, h * 0.7f)
            lineTo(w * 0.2f, h * 0.7f)
            close()
        }
        drawPath(tree, color = color, style = Stroke(width = 3f))
        drawLine(color, Offset(w * 0.5f, h * 0.7f), Offset(w * 0.5f, h * 0.86f), strokeWidth = 3.5f)
    }
}

@Composable
fun IconoDorado(color: Color, size: Dp, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val diamond = androidx.compose.ui.graphics.Path().apply {
            moveTo(w * 0.5f, h * 0.14f)
            lineTo(w * 0.86f, h * 0.5f)
            lineTo(w * 0.5f, h * 0.86f)
            lineTo(w * 0.14f, h * 0.5f)
            close()
        }
        drawPath(diamond, color = color, style = Stroke(width = 3.2f))
    }
}

@Composable
fun IconoFantasia(color: Color, size: Dp, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        // Estrella mágica de 4 puntas
        val star = androidx.compose.ui.graphics.Path().apply {
            moveTo(w * 0.5f, h * 0.1f)
            quadraticTo(w * 0.5f, h * 0.5f, w * 0.9f, h * 0.5f)
            quadraticTo(w * 0.5f, h * 0.5f, w * 0.5f, h * 0.9f)
            quadraticTo(w * 0.5f, h * 0.5f, w * 0.1f, h * 0.5f)
            quadraticTo(w * 0.5f, h * 0.5f, w * 0.5f, h * 0.1f)
            close()
        }
        drawPath(star, color = color, style = Stroke(width = 3f))
    }
}

@Composable
fun IconoDibujos(color: Color, size: Dp, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        // Bocadillo de cómic
        drawRoundRect(
            color = color,
            topLeft = Offset(w * 0.14f, h * 0.18f),
            size = Size(w * 0.72f, h * 0.5f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(10f, 10f),
            style = Stroke(width = 3.2f)
        )
        drawLine(color, Offset(w * 0.34f, h * 0.68f), Offset(w * 0.24f, h * 0.86f), strokeWidth = 3f)
        drawLine(color, Offset(w * 0.24f, h * 0.86f), Offset(w * 0.50f, h * 0.68f), strokeWidth = 3f)
    }
}

@Composable
fun IconoCienciaFiccion(color: Color, size: Dp, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val pad = w * 0.14f
        val cut = w * 0.16f
        val oct = androidx.compose.ui.graphics.Path().apply {
            moveTo(pad + cut, pad)
            lineTo(w - pad - cut, pad)
            lineTo(w - pad, pad + cut)
            lineTo(w - pad, h - pad - cut)
            lineTo(w - pad - cut, h - pad)
            lineTo(pad + cut, h - pad)
            lineTo(pad, h - pad - cut)
            lineTo(pad, pad + cut)
            close()
        }
        drawPath(oct, color = color, style = Stroke(width = 3f))
        drawCircle(color = color, radius = w * 0.11f, center = Offset(w * 0.5f, h * 0.5f))
    }
}

@Composable
fun IconoVitral(color: Color, size: Dp, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val pad = w * 0.16f
        drawRect(color = color, topLeft = Offset(pad, pad), size = Size(w - pad * 2, h - pad * 2), style = Stroke(width = 3f))
        drawLine(color, Offset(w * 0.5f, pad), Offset(w * 0.5f, h - pad), strokeWidth = 2.5f)
        drawLine(color, Offset(pad, h * 0.5f), Offset(w - pad, h * 0.5f), strokeWidth = 2.5f)
    }
}

@Composable
fun IconoSteampunk(color: Color, size: Dp, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(size)) {
        val cx = this.size.width / 2f
        val cy = this.size.height / 2f
        val r = this.size.minDimension * 0.28f
        drawCircle(color = color, radius = r, center = Offset(cx, cy), style = Stroke(width = 3.2f))
        drawCircle(color = color, radius = r * 0.42f, center = Offset(cx, cy), style = Stroke(width = 2.5f))
        for (i in 0 until 6) {
            val a = (i * 60f) * (Math.PI / 180f).toFloat()
            drawLine(
                color = color,
                start = Offset(cx + cos(a) * r, cy + sin(a) * r),
                end = Offset(cx + cos(a) * r * 1.45f, cy + sin(a) * r * 1.45f),
                strokeWidth = 3.5f
            )
        }
    }
}

@Composable
fun IconoAcuarela(color: Color, size: Dp, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        drawCircle(color = color.copy(alpha = 0.45f), radius = w * 0.22f, center = Offset(w * 0.38f, h * 0.42f))
        drawCircle(color = color.copy(alpha = 0.7f), radius = w * 0.20f, center = Offset(w * 0.62f, h * 0.56f))
        drawCircle(color = color, radius = w * 0.14f, center = Offset(w * 0.46f, h * 0.66f), style = Stroke(width = 2.5f))
    }
}

@Composable
fun IconoAltoContraste(color: Color, size: Dp, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(size)) {
        val cx = this.size.width / 2f
        val cy = this.size.height / 2f
        val r = this.size.minDimension * 0.34f
        drawCircle(color = color, radius = r, center = Offset(cx, cy), style = Stroke(width = 3.2f))
        drawArc(
            color = color,
            startAngle = -90f,
            sweepAngle = 180f,
            useCenter = true,
            topLeft = Offset(cx - r, cy - r),
            size = Size(r * 2f, r * 2f)
        )
    }
}
