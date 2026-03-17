package com.buenhijogames.zzzz.presentacion.pantalla.componentes

import androidx.annotation.Keep
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import com.buenhijogames.zzzz.dominio.modelo.Ficha
import com.buenhijogames.zzzz.dominio.modelo.ModoVisual
import com.buenhijogames.zzzz.ui.theme.CeldaVacia
import com.buenhijogames.zzzz.ui.theme.CeldaVaciaOscura
import com.buenhijogames.zzzz.ui.theme.obtenerColorFicha
import com.buenhijogames.zzzz.ui.theme.obtenerColorTextoFicha

/**
 * Renderiza una ficha según el modo visual activo.
 * Delega a la implementación específica de cada modo.
 */
@Composable
fun RenderizadorFicha(
    ficha: Ficha?,
    etiqueta: String,
    modoVisual: ModoVisual,
    esOscuro: Boolean,
    tamanoFuente: TextUnit,
    modifier: Modifier = Modifier
) {
    when (modoVisual) {
        ModoVisual.Clasico -> RenderizarFichaClasica(
            ficha = ficha,
            etiqueta = etiqueta,
            esOscuro = esOscuro,
            tamanoFuente = tamanoFuente,
            modifier = modifier
        )
        ModoVisual.Neon -> RenderizarFichaNeon(
            ficha = ficha,
            etiqueta = etiqueta,
            esOscuro = esOscuro,
            tamanoFuente = tamanoFuente,
            modifier = modifier
        )
        ModoVisual.Gradiente -> RenderizarFichaGradiente(
            ficha = ficha,
            etiqueta = etiqueta,
            esOscuro = esOscuro,
            tamanoFuente = tamanoFuente,
            modifier = modifier
        )
        ModoVisual.Cristal -> RenderizarFichaCristal(
            ficha = ficha,
            etiqueta = etiqueta,
            esOscuro = esOscuro,
            tamanoFuente = tamanoFuente,
            modifier = modifier
        )
    }
}

/**
 * Renderizado clásico (actual) - fichas sólidas con colores.
 * Preserva exactamente el comportamiento visual original.
 */
@Composable
private fun RenderizarFichaClasica(
    ficha: Ficha?,
    etiqueta: String,
    esOscuro: Boolean,
    tamanoFuente: TextUnit,
    modifier: Modifier
) {
    // Animación de color suave (igual que el original)
    val colorFondo by animateColorAsState(
        targetValue = if (ficha != null) {
            obtenerColorFicha(ficha.valor, esOscuro)
        } else {
            if (esOscuro) CeldaVaciaOscura else CeldaVacia
        },
        animationSpec = tween(durationMillis = 200),
        label = "colorFondo"
    )
    
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .padding(4.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(colorFondo),
        contentAlignment = Alignment.Center
    ) {
        if (ficha != null) {
            val colorTexto = obtenerColorTextoFicha(ficha.valor, esOscuro)
            Text(
                text = etiqueta,
                color = colorTexto,
                fontSize = tamanoFuente,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

/**
 * Renderizado neon - fichas transparentes con bordes brillantes.
 * Optimizado para pantallas OLED.
 */
@Composable
private fun RenderizarFichaNeon(
    ficha: Ficha?,
    etiqueta: String,
    esOscuro: Boolean,
    tamanoFuente: TextUnit,
    modifier: Modifier
) {
    val colorFondo = if (ficha != null) {
        Color.Transparent
    } else {
        if (esOscuro) Color(0xFF0A0A0A) else Color(0xFF1A1A1A)
    }
    
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .padding(4.dp),
        contentAlignment = Alignment.Center
    ) {
        if (ficha != null) {
            // Canvas para borde de neón con efecto glow
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(8.dp))
            ) {
                val colorNeon = obtenerColorNeon(ficha.valor)
                val grosorBorde = size.minDimension * 0.04f // 4% del tamaño
                val radio = 8.dp.toPx()
                
                // Efecto glow (múltiples capas con opacidad decreciente)
                for (i in 3 downTo 1) {
                    val grosorGlow = grosorBorde * (1 + i * 0.5f)
                    val alphaGlow = 0.15f / i
                    
                    drawRoundRect(
                        color = colorNeon.copy(alpha = alphaGlow),
                        cornerRadius = CornerRadius(radio, radio),
                        style = Stroke(width = grosorGlow)
                    )
                }
                
                // Borde principal brillante
                drawRoundRect(
                    color = colorNeon,
                    cornerRadius = CornerRadius(radio, radio),
                    style = Stroke(width = grosorBorde)
                )
            }
            
            // Texto con color de neón
            Text(
                text = etiqueta,
                color = obtenerColorNeon(ficha.valor),
                fontSize = tamanoFuente,
                fontWeight = FontWeight.Bold
            )
        } else {
            // Celda vacía con fondo oscuro
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(8.dp))
                    .background(colorFondo)
            )
        }
    }
}

/**
 * Obtiene el color de neón para una ficha según su valor.
 * Colores brillantes optimizados para OLED.
 */
private fun obtenerColorNeon(valor: Int): Color {
    return when (valor) {
        1 -> Color(0xFF00FFFF)  // Cyan brillante
        2 -> Color(0xFF00FF00)  // Verde neón
        3 -> Color(0xFFFFFF00)  // Amarillo brillante
        4 -> Color(0xFFFF00FF)  // Magenta
        5 -> Color(0xFFFF0080)  // Rosa neón
        6 -> Color(0xFF0080FF)  // Azul brillante
        7 -> Color(0xFF80FF00)  // Lima
        8 -> Color(0xFFFF8000)  // Naranja neón
        9 -> Color(0xFF8000FF)  // Púrpura
        10 -> Color(0xFFFF0040) // Rojo neón
        else -> {
            // Para valores mayores, ciclar con variaciones
            val hue = ((valor - 1) * 30f) % 360f
            Color.hsl(hue, 1.0f, 0.6f)
        }
    }
}

/**
 * Renderizado con gradientes - fichas con fondos de gradiente y texto contrastado.
 */
@Keep
@Composable
private fun RenderizarFichaGradiente(
    ficha: Ficha?,
    etiqueta: String,
    esOscuro: Boolean,
    tamanoFuente: TextUnit,
    modifier: Modifier
) {
    // Animación de color suave para transiciones
    val colorFondoAnimado by animateColorAsState(
        targetValue = if (ficha != null) Color.Transparent else {
            if (esOscuro) Color(0xFF0A0A0A) else Color(0xFFF5F5F5)
        },
        animationSpec = tween(durationMillis = 200),
        label = "colorFondoGradiente"
    )
    
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .padding(4.dp),
        contentAlignment = Alignment.Center
    ) {
        if (ficha != null) {
            // Canvas para dibujar el gradiente y el borde
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(8.dp))
            ) {
                val gradiente = PaletaGradientes.obtenerGradienteParaValor(ficha.valor)
                val radio = 8.dp.toPx()
                
                // Dibujar fondo con gradiente
                drawRoundRect(
                    brush = gradiente,
                    cornerRadius = CornerRadius(radio, radio)
                )
                
                // Dibujar borde sutil con brillo
                val colorBorde = if (esOscuro) {
                    Color.White.copy(alpha = 0.3f)
                } else {
                    Color.Black.copy(alpha = 0.3f)
                }
                
                drawRoundRect(
                    color = colorBorde,
                    cornerRadius = CornerRadius(radio, radio),
                    style = Stroke(width = 2.dp.toPx())
                )
            }
            
            // Texto con color calculado para contraste óptimo
            val colorTexto = CalculadorContraste.obtenerColorTextoParaValor(ficha.valor)
            Text(
                text = etiqueta,
                color = colorTexto,
                fontSize = tamanoFuente,
                fontWeight = FontWeight.Bold
            )
        } else {
            // Celda vacía con fondo sólido
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(8.dp))
                    .background(colorFondoAnimado)
            )
        }
    }
}

/**
 * Renderizado cristal - fichas semi-transparentes con bordes brillantes (glassmorphism).
 * Estilo inspirado en iOS con colores pastel y efecto de vidrio.
 */
@Keep
@Composable
private fun RenderizarFichaCristal(
    ficha: Ficha?,
    etiqueta: String,
    esOscuro: Boolean,
    tamanoFuente: TextUnit,
    modifier: Modifier
) {
    // Animación de color suave para transiciones
    val colorFondoAnimado by animateColorAsState(
        targetValue = if (ficha != null) Color.Transparent else {
            PaletaCristal.obtenerColorCeldaVacia(esOscuro)
        },
        animationSpec = tween(durationMillis = 200),
        label = "colorFondoCristal"
    )
    
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .padding(4.dp),
        contentAlignment = Alignment.Center
    ) {
        if (ficha != null) {
            // Canvas para dibujar el efecto glassmorphism
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(8.dp))
            ) {
                val colorBase = PaletaCristal.obtenerColorCristalParaValor(ficha.valor)
                val alphaFondo = PaletaCristal.obtenerAlphaFondo(ficha.valor)
                val alphaBorde = PaletaCristal.obtenerAlphaBorde(ficha.valor)
                val colorBorde = PaletaCristal.obtenerColorBordeCristal(esOscuro)
                val radio = 8.dp.toPx()
                
                // Dibujar fondo semi-transparente
                drawRoundRect(
                    color = colorBase.copy(alpha = alphaFondo),
                    cornerRadius = CornerRadius(radio, radio)
                )
                
                // Dibujar borde brillante
                drawRoundRect(
                    color = colorBorde.copy(alpha = alphaBorde),
                    cornerRadius = CornerRadius(radio, radio),
                    style = Stroke(width = 2.dp.toPx())
                )
            }
            
            // Texto con color calculado para contraste óptimo
            val colorTexto = CalculadorContraste.obtenerColorTextoParaGradiente(
                listOf(PaletaCristal.obtenerColorCristalParaValor(ficha.valor))
            )
            Text(
                text = etiqueta,
                color = colorTexto,
                fontSize = tamanoFuente,
                fontWeight = FontWeight.Bold
            )
        } else {
            // Celda vacía con fondo muy sutil
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(8.dp))
            ) {
                val colorFondo = PaletaCristal.obtenerColorCeldaVacia(esOscuro)
                val colorBorde = PaletaCristal.obtenerColorBordeCeldaVacia(esOscuro)
                val radio = 8.dp.toPx()
                
                // Dibujar fondo de celda vacía
                drawRoundRect(
                    color = colorFondo,
                    cornerRadius = CornerRadius(radio, radio)
                )
                
                // Dibujar borde sutil
                drawRoundRect(
                    color = colorBorde,
                    cornerRadius = CornerRadius(radio, radio),
                    style = Stroke(width = 1.dp.toPx())
                )
            }
        }
    }
}

/**
 * Obtiene el color de fondo del tablero según el modo visual.
 */
fun obtenerColorFondoTablero(modoVisual: ModoVisual, esOscuro: Boolean): Color {
    return when (modoVisual) {
        ModoVisual.Clasico -> {
            if (esOscuro) Color(0xFF4A4458) else Color(0xFFBBADA0)
        }
        ModoVisual.Neon -> {
            if (esOscuro) Color(0xFF000000) else Color(0xFF0D0D0D)
        }
        ModoVisual.Gradiente -> {
            // Para Gradiente, retornar un color sólido por ahora
            // El gradiente real se aplicará en TableroComposable
            if (esOscuro) Color(0xFF1A1A2E) else Color(0xFFF5F5F5)
        }
        ModoVisual.Cristal -> {
            PaletaCristal.obtenerColorFondoPantalla(esOscuro)
        }
    }
}
