package com.buenhijogames.zzzz.presentacion.pantalla.componentes

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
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

        ModoVisual.Caramelo -> RenderizarFichaCaramelo(
            ficha = ficha,
            etiqueta = etiqueta,
            esOscuro = esOscuro,
            tamanoFuente = tamanoFuente,
            modifier = modifier
        )

        ModoVisual.Burbuja -> RenderizarFichaBurbuja(
            ficha = ficha,
            etiqueta = etiqueta,
            esOscuro = esOscuro,
            tamanoFuente = tamanoFuente,
            modifier = modifier
        )

        ModoVisual.Retro -> RenderizarFichaRetro(
            ficha = ficha,
            etiqueta = etiqueta,
            esOscuro = esOscuro,
            tamanoFuente = tamanoFuente,
            modifier = modifier
        )

        ModoVisual.BlancoPuro -> RenderizarFichaBlancoPuro(
            ficha = ficha,
            etiqueta = etiqueta,
            esOscuro = esOscuro,
            tamanoFuente = tamanoFuente,
            modifier = modifier
        )

        ModoVisual.Galaxia -> RenderizarFichaGalaxia(
            ficha = ficha,
            etiqueta = etiqueta,
            esOscuro = esOscuro,
            tamanoFuente = tamanoFuente,
            modifier = modifier
        )

        ModoVisual.Papel -> RenderizarFichaPapel(
            ficha = ficha,
            etiqueta = etiqueta,
            esOscuro = esOscuro,
            tamanoFuente = tamanoFuente,
            modifier = modifier
        )

        ModoVisual.Terminal -> RenderizarFichaTerminal(
            ficha = ficha,
            etiqueta = etiqueta,
            esOscuro = esOscuro,
            tamanoFuente = tamanoFuente,
            modifier = modifier
        )

        ModoVisual.Atardecer -> RenderizarFichaAtardecer(
            ficha = ficha,
            etiqueta = etiqueta,
            tamanoFuente = tamanoFuente,
            modifier = modifier
        )

        ModoVisual.Oceano -> RenderizarFichaOceano(
            ficha = ficha,
            etiqueta = etiqueta,
            tamanoFuente = tamanoFuente,
            modifier = modifier
        )

        ModoVisual.Bosque -> RenderizarFichaBosque(
            ficha = ficha,
            etiqueta = etiqueta,
            esOscuro = esOscuro,
            tamanoFuente = tamanoFuente,
            modifier = modifier
        )

        ModoVisual.Dorado -> RenderizarFichaDorado(
            ficha = ficha,
            etiqueta = etiqueta,
            esOscuro = esOscuro,
            tamanoFuente = tamanoFuente,
            modifier = modifier
        )

        ModoVisual.Fantasia -> RenderizarFichaFantasia(
            ficha = ficha,
            etiqueta = etiqueta,
            tamanoFuente = tamanoFuente,
            modifier = modifier
        )

        ModoVisual.Dibujos -> RenderizarFichaDibujos(
            ficha = ficha,
            etiqueta = etiqueta,
            tamanoFuente = tamanoFuente,
            modifier = modifier
        )

        ModoVisual.CienciaFiccion -> RenderizarFichaCienciaFiccion(
            ficha = ficha,
            etiqueta = etiqueta,
            esOscuro = esOscuro,
            tamanoFuente = tamanoFuente,
            modifier = modifier
        )

        ModoVisual.Vitral -> RenderizarFichaVitral(
            ficha = ficha,
            etiqueta = etiqueta,
            tamanoFuente = tamanoFuente,
            modifier = modifier
        )

        ModoVisual.Steampunk -> RenderizarFichaSteampunk(
            ficha = ficha,
            etiqueta = etiqueta,
            tamanoFuente = tamanoFuente,
            modifier = modifier
        )

        ModoVisual.Acuarela -> RenderizarFichaAcuarela(
            ficha = ficha,
            etiqueta = etiqueta,
            esOscuro = esOscuro,
            tamanoFuente = tamanoFuente,
            modifier = modifier
        )

        ModoVisual.AltoContraste -> RenderizarFichaAltoContraste(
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
        if (esOscuro) Color.Transparent else Color(0xFFFFFFFF)
    } else {
        if (esOscuro) Color(0xFF0A0A0A) else Color(0xFFF6F9FF)
    }

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .padding(4.dp),
        contentAlignment = Alignment.Center
    ) {
        if (ficha != null) {
            val colorNeon = obtenerColorNeon(ficha.valor, esOscuro)
            // Canvas para borde de neón con efecto glow
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(8.dp))
            ) {
                val grosorBorde = size.minDimension * 0.04f // 4% del tamaño
                val radio = 8.dp.toPx()

                if (!esOscuro) {
                    drawRoundRect(
                        color = Color(0xFFFFFFFF),
                        cornerRadius = CornerRadius(radio, radio)
                    )
                }

                // Efecto glow (múltiples capas con opacidad decreciente)
                for (i in 3 downTo 1) {
                    val grosorGlow = grosorBorde * (1 + i * 0.5f)
                    val alphaGlow = (if (esOscuro) 0.15f else 0.10f) / i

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
                color = colorNeon,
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
private fun obtenerColorNeon(valor: Int, esOscuro: Boolean = true): Color {
    if (!esOscuro) {
        return when (valor) {
            1 -> Color(0xFF00838F)  // Cyan profundo
            2 -> Color(0xFF008F39)  // Verde eléctrico oscuro
            3 -> Color(0xFFC68A00)  // Ámbar intenso
            4 -> Color(0xFFC2185B)  // Magenta
            5 -> Color(0xFFD81B60)  // Rosa neón oscuro
            6 -> Color(0xFF0055CC)  // Azul eléctrico
            7 -> Color(0xFF43A047)  // Lima intenso
            8 -> Color(0xFFE65100)  // Naranja vivo
            9 -> Color(0xFF6A1B9A)  // Púrpura
            10 -> Color(0xFFD50000) // Rojo intenso
            else -> {
                val hue = ((valor - 1) * 30f) % 360f
                Color.hsl(hue, 0.90f, 0.36f)
            }
        }
    }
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
            if (esOscuro) Color(0xFF000000) else Color(0xFFEAF0FA)
        }

        ModoVisual.Gradiente -> {
            // Para Gradiente, retornar un color sólido por ahora
            // El gradiente real se aplicará en TableroComposable
            if (esOscuro) Color(0xFF1A1A2E) else Color(0xFFF5F5F5)
        }

        ModoVisual.Cristal -> {
            PaletaCristal.obtenerColorFondoPantalla(esOscuro)
        }

        ModoVisual.Caramelo -> {
            if (esOscuro) Color(0xFF4A1A3B) else Color(0xFFFFF7FA)
        }

        ModoVisual.Burbuja -> {
            Color.Transparent // El fondo se delega al gradiente visual de TableroComposable o PantallaJuego
        }

        ModoVisual.Retro -> {
            PaletaRetro.obtenerColorFondoTablero(esOscuro)
        }

        ModoVisual.BlancoPuro -> {
            PaletaBlancoPuro.obtenerFondoTablero(esOscuro)
        }

        ModoVisual.Galaxia -> {
            PaletaGalaxia.obtenerFondoTablero(esOscuro)
        }

        ModoVisual.Papel -> {
            PaletaPapel.obtenerColorFondoTablero(esOscuro)
        }

        ModoVisual.Terminal -> {
            PaletaTerminal.obtenerColorFondoTablero(esOscuro)
        }

        ModoVisual.Atardecer -> {
            PaletaAtardecer.obtenerColorFondoTablero(esOscuro)
        }

        ModoVisual.Oceano -> {
            PaletaOceano.obtenerColorFondoTablero(esOscuro)
        }

        ModoVisual.Bosque -> {
            PaletaBosque.obtenerColorFondoTablero(esOscuro)
        }

        ModoVisual.Dorado -> {
            PaletaDorado.obtenerFondoTablero(esOscuro)
        }

        ModoVisual.Fantasia -> {
            PaletaFantasia.obtenerColorFondoTablero(esOscuro)
        }

        ModoVisual.Dibujos -> {
            PaletaDibujos.obtenerColorFondoTablero(esOscuro)
        }

        ModoVisual.CienciaFiccion -> {
            PaletaCienciaFiccion.obtenerFondoTablero(esOscuro)
        }

        ModoVisual.Vitral -> {
            PaletaVitral.obtenerColorFondoTablero(esOscuro)
        }

        ModoVisual.Steampunk -> {
            PaletaSteampunk.obtenerColorFondoTablero(esOscuro)
        }

        ModoVisual.Acuarela -> {
            PaletaAcuarela.obtenerColorFondoTablero(esOscuro)
        }

        ModoVisual.AltoContraste -> {
            PaletaAltoContraste.obtenerColorFondoTablero(esOscuro)
        }
    }
}

/**
 * Renderizado caramelo - fichas vibrantes con esquinas redondeadas y brillo estilo glaseado.
 */
@Composable
private fun RenderizarFichaCaramelo(
    ficha: Ficha?,
    etiqueta: String,
    esOscuro: Boolean,
    tamanoFuente: TextUnit,
    modifier: Modifier
) {
    val colorFondoAnimado by animateColorAsState(
        targetValue = if (ficha != null) {
            PaletaCaramelo.obtenerColorCarameloParaValor(ficha.valor, esOscuro)
        } else {
            PaletaCaramelo.obtenerColorCeldaVacia(esOscuro)
        },
        animationSpec = tween(durationMillis = 200),
        label = "colorFondoCaramelo"
    )

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .padding(4.dp),
        contentAlignment = Alignment.Center
    ) {
        if (ficha != null) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(12.dp))
            ) {
                val radio = 12.dp.toPx()

                // Fondo principal
                drawRoundRect(
                    color = colorFondoAnimado,
                    cornerRadius = CornerRadius(radio, radio)
                )

                // Brillo superior curvo ("glaseado")
                val path = androidx.compose.ui.graphics.Path().apply {
                    moveTo(0f, radio)
                    quadraticTo(0f, 0f, radio, 0f)
                    lineTo(size.width - radio, 0f)
                    quadraticTo(size.width, 0f, size.width, radio)
                    quadraticTo(size.width / 2, size.height * 0.4f, 0f, radio)
                    close()
                }

                drawPath(
                    path = path,
                    color = Color.White.copy(alpha = 0.35f)
                )
            }

            // Texto con contraste automático
            val colorTexto = CalculadorContraste.obtenerColorTextoParaGradiente(
                listOf(PaletaCaramelo.obtenerColorCarameloParaValor(ficha.valor, esOscuro))
            )
            Text(
                text = etiqueta,
                color = colorTexto,
                fontSize = tamanoFuente,
                fontWeight = FontWeight.Bold
            )
        } else {
            // Celda vacía dulce
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(12.dp))
                    .background(colorFondoAnimado)
            )
        }
    }
}


/**
 * Renderiza la ficha para el modo visual Burbuja.
 * Dibuja un círculo estilo pompa de jabón, translúcido con brillo.
 */
@Composable
fun RenderizarFichaBurbuja(
    ficha: Ficha?,
    etiqueta: String,
    esOscuro: Boolean,
    tamanoFuente: androidx.compose.ui.unit.TextUnit,
    modifier: Modifier
) {
    if (ficha == null) return

    val colorBurbuja = PaletaBurbuja.obtenerColorBurbujaParaValor(ficha.valor, esOscuro)
    val colorFondoBase = colorBurbuja.copy(alpha = PaletaBurbuja.obtenerAlphaFondoBurbuja(esOscuro))

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .aspectRatio(1f)
            .padding(4.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val centro = Offset(size.width / 2, size.height / 2)
            val radio = size.minDimension / 2f - 4f // Restar un poco para el borde

            // 1. Fondo de la burbuja con gradiente radial central/desplazado
            val gradienteEsfera = androidx.compose.ui.graphics.Brush.radialGradient(
                colors = listOf(
                    Color.White.copy(alpha = if(esOscuro) 0.1f else 0.4f), // Centro más brillante/hueco
                    colorFondoBase
                ),
                center = Offset(centro.x - radio * 0.3f, centro.y - radio * 0.3f), // Centro del gradiente movido a la luz
                radius = radio * 1.5f
            )
            drawCircle(
                brush = gradienteEsfera,
                radius = radio,
                center = centro
            )

            // 2. Borde exterior de la burbuja que da la forma principal
            drawCircle(
                color = colorBurbuja,
                radius = radio,
                center = centro,
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = Math.max(2f, radio * 0.05f))
            )

            // 3. Brillo de "jabón" / Reflejo especular curvo grande arriba a la izquierda
            drawArc(
                color = Color.White.copy(alpha = PaletaBurbuja.obtenerAlphaReflejoBurbuja(esOscuro)),
                startAngle = 180f,
                sweepAngle = 90f,
                useCenter = false,
                topLeft = Offset(centro.x - radio * 0.85f, centro.y - radio * 0.85f),
                size = androidx.compose.ui.geometry.Size(radio * 1.7f, radio * 1.7f),
                style = androidx.compose.ui.graphics.drawscope.Stroke(
                    width = radio * 0.15f,
                    cap = androidx.compose.ui.graphics.StrokeCap.Round
                )
            )

            // 4. Reflejo pequeñito (punto o pequeño arco) en la esquina opuesta (abajo derecha)
            drawArc(
                color = Color.White.copy(alpha = PaletaBurbuja.obtenerAlphaReflejoBurbuja(esOscuro) * 0.6f),
                startAngle = 15f,
                sweepAngle = 40f,
                useCenter = false,
                topLeft = Offset(centro.x - radio * 0.85f, centro.y - radio * 0.85f),
                size = androidx.compose.ui.geometry.Size(radio * 1.7f, radio * 1.7f),
                style = androidx.compose.ui.graphics.drawscope.Stroke(
                    width = radio * 0.08f,
                    cap = androidx.compose.ui.graphics.StrokeCap.Round
                )
            )
        }

        // 5. El texto dentro de la burbuja
        val colorTextoBase = if (esOscuro) Color.White else colorBurbuja
        // En modo luz, oscurecer el color de la burbuja para el texto
        val finalTextColor = if (!esOscuro) {
            Color(
                red = colorTextoBase.red * 0.5f,
                green = colorTextoBase.green * 0.5f,
                blue = colorTextoBase.blue * 0.5f,
                alpha = 1f
            )
        } else {
            colorTextoBase
        }

        Text(
            text = etiqueta,
            color = finalTextColor,
            fontSize = tamanoFuente,
            fontWeight = FontWeight.Bold
        )
    }
}

/**
 * Renderiza la ficha para el modo visual Retro 8-bit.
 * Dibuja un cuadrado perfecto con un bisel grueso simulando botones de arcade.
 */
@Composable
fun RenderizarFichaRetro(
    ficha: Ficha?,
    etiqueta: String,
    esOscuro: Boolean,
    tamanoFuente: TextUnit,
    modifier: Modifier
) {
    if (ficha == null) return

    val colorBase = PaletaRetro.obtenerColorBase(ficha.valor)
    val colorLuminoso = PaletaRetro.obtenerColorLuminoso(colorBase)
    val colorSombra = PaletaRetro.obtenerColorSombra(colorBase)

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .aspectRatio(1f)
            .padding(1.dp) // padding mínimo para que el grid se vea muy cuadriculado
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val s = size.minDimension
            val grosorBisel = s * 0.15f // Grosor del bisel (15% del tamaño de la ficha)

            // 1. Fondo principal cuadrado (el color base)
            drawRect(
                color = colorBase,
                size = size
            )

            // 2. Bisel Superior (Luminoso)
            val pathSup = androidx.compose.ui.graphics.Path().apply {
                moveTo(0f, 0f)
                lineTo(s, 0f)
                lineTo(s - grosorBisel, grosorBisel)
                lineTo(grosorBisel, grosorBisel)
                close()
            }
            drawPath(path = pathSup, color = colorLuminoso)

            // 3. Bisel Izquierdo (Luminoso)
            val pathIzq = androidx.compose.ui.graphics.Path().apply {
                moveTo(0f, 0f)
                lineTo(grosorBisel, grosorBisel)
                lineTo(grosorBisel, s - grosorBisel)
                lineTo(0f, s)
                close()
            }
            drawPath(path = pathIzq, color = colorLuminoso)

            // 4. Bisel Inferior (Sombra)
            val pathInf = androidx.compose.ui.graphics.Path().apply {
                moveTo(0f, s)
                lineTo(grosorBisel, s - grosorBisel)
                lineTo(s - grosorBisel, s - grosorBisel)
                lineTo(s, s)
                close()
            }
            drawPath(path = pathInf, color = colorSombra)

            // 5. Bisel Derecho (Sombra)
            val pathDer = androidx.compose.ui.graphics.Path().apply {
                moveTo(s, 0f)
                lineTo(s - grosorBisel, grosorBisel)
                lineTo(s - grosorBisel, s - grosorBisel)
                lineTo(s, s)
                close()
            }
            drawPath(path = pathDer, color = colorSombra)
            
            // 6. Brillo "píxel" en la esquina superior izquierda del centro
            drawRect(
                color = Color.White.copy(alpha = 0.5f),
                topLeft = Offset(grosorBisel * 1.5f, grosorBisel * 1.5f),
                size = androidx.compose.ui.geometry.Size(grosorBisel, grosorBisel)
            )
        }

        // Texto
        // Para mejorar la estética 8-bit, forzamos un font-family monospace (si es posible) y color contrastado
        Text(
            text = etiqueta,
            color = Color.Black, // Siempre negro o blanco según el contraste, para el 8-bit un texto negro queda muy arcade, o blanco absoluto
            fontSize = tamanoFuente,
            fontWeight = FontWeight.Black, // Muy grueso
            fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
        )
    }
}

/**
 * Renderiza la ficha para el modo Blanco Puro (espejo en blanco absoluto del modo OLED/Neón).
 * Interior blanco puro (#FFFFFF) y solo se dibuja el borde nítido y la letra.
 */
@Composable
private fun RenderizarFichaBlancoPuro(
    ficha: Ficha?,
    etiqueta: String,
    esOscuro: Boolean,
    tamanoFuente: TextUnit,
    modifier: Modifier
) {
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .padding(4.dp),
        contentAlignment = Alignment.Center
    ) {
        if (ficha != null) {
            val colorBorde = PaletaBlancoPuro.obtenerColorBorde(ficha.valor, esOscuro)
            val colorFondoFicha = PaletaBlancoPuro.obtenerFondoPantalla(esOscuro)
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(10.dp))
            ) {
                val grosorBorde = (size.minDimension * 0.045f).coerceAtLeast(2.5.dp.toPx())
                val radio = 10.dp.toPx()

                drawRoundRect(
                    color = colorFondoFicha,
                    cornerRadius = CornerRadius(radio, radio)
                )

                drawRoundRect(
                    color = colorBorde,
                    cornerRadius = CornerRadius(radio, radio),
                    style = Stroke(width = grosorBorde)
                )
            }

            Text(
                text = etiqueta,
                color = colorBorde,
                fontSize = tamanoFuente,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

/**
 * Renderiza la ficha para el modo Galaxia (gradiente cósmico, borde estelar y destello).
 */
@Composable
private fun RenderizarFichaGalaxia(
    ficha: Ficha?,
    etiqueta: String,
    esOscuro: Boolean,
    tamanoFuente: TextUnit,
    modifier: Modifier
) {
    if (ficha == null) return

    val colores = PaletaGalaxia.obtenerColoresGradienteFicha(ficha.valor)
    val colorBorde = if (esOscuro) {
        PaletaGalaxia.obtenerColorBordeEstelar(ficha.valor)
    } else {
        Color.White.copy(alpha = 0.85f)
    }

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .padding(4.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(12.dp))
        ) {
            val radio = 12.dp.toPx()
            drawRoundRect(
                brush = androidx.compose.ui.graphics.Brush.linearGradient(
                    colors = colores,
                    start = Offset(0f, 0f),
                    end = Offset(size.width, size.height)
                ),
                cornerRadius = CornerRadius(radio, radio)
            )

            // Pequeñas estrellas decorativas
            drawCircle(
                color = Color.White.copy(alpha = 0.55f),
                radius = size.minDimension * 0.025f,
                center = Offset(size.width * 0.2f, size.height * 0.22f)
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.35f),
                radius = size.minDimension * 0.016f,
                center = Offset(size.width * 0.82f, size.height * 0.28f)
            )

            // Borde luminoso suave
            drawRoundRect(
                color = colorBorde,
                cornerRadius = CornerRadius(radio, radio),
                style = Stroke(width = 1.8.dp.toPx())
            )
        }

        Text(
            text = etiqueta,
            color = Color.White,
            fontSize = tamanoFuente,
            fontWeight = FontWeight.Bold
        )
    }
}

/**
 * Renderiza la ficha para el modo Papel / Origami (paleta cálida con esquina doblada).
 */
@Composable
private fun RenderizarFichaPapel(
    ficha: Ficha?,
    etiqueta: String,
    esOscuro: Boolean,
    tamanoFuente: TextUnit,
    modifier: Modifier
) {
    if (ficha == null) return

    val colorFicha by animateColorAsState(
        targetValue = PaletaPapel.obtenerColorFicha(ficha.valor, esOscuro),
        animationSpec = tween(durationMillis = 180),
        label = "colorFichaPapel"
    )
    val colorTexto = PaletaPapel.obtenerColorTextoFicha(esOscuro)
    val colorPliegue = PaletaPapel.obtenerColorPliegue(esOscuro)

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .padding(4.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(6.dp))
        ) {
            val radio = 6.dp.toPx()
            val pliegue = size.minDimension * 0.18f

            // Hoja principal
            drawRoundRect(
                color = colorFicha,
                cornerRadius = CornerRadius(radio, radio)
            )

            // Esquina doblada origami (arriba derecha)
            val pathPliegue = androidx.compose.ui.graphics.Path().apply {
                moveTo(size.width - pliegue, 0f)
                lineTo(size.width, pliegue)
                lineTo(size.width - pliegue, pliegue)
                close()
            }
            drawPath(path = pathPliegue, color = colorPliegue)

            // Borde fino de papel
            drawRoundRect(
                color = colorPliegue,
                cornerRadius = CornerRadius(radio, radio),
                style = Stroke(width = 1.dp.toPx())
            )
        }

        Text(
            text = etiqueta,
            color = colorTexto,
            fontSize = tamanoFuente,
            fontWeight = FontWeight.SemiBold,
            fontFamily = androidx.compose.ui.text.font.FontFamily.Serif
        )
    }
}

/**
 * Renderiza la ficha para el modo Terminal CRT (bordes fósforo + líneas de escaneo).
 */
@Composable
private fun RenderizarFichaTerminal(
    ficha: Ficha?,
    etiqueta: String,
    esOscuro: Boolean,
    tamanoFuente: TextUnit,
    modifier: Modifier
) {
    if (ficha == null) return

    val colorFosforo = PaletaTerminal.obtenerColorFicha(ficha.valor, esOscuro)
    val fondoCelda = PaletaTerminal.obtenerColorFondoTablero(esOscuro)

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .padding(3.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Fondo oscuro CRT
            drawRect(color = fondoCelda)

            // Líneas sutiles de escaneo CRT
            val paso = 6.dp.toPx()
            var y = paso
            while (y < size.height) {
                drawLine(
                    color = colorFosforo.copy(alpha = 0.08f),
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1.dp.toPx()
                )
                y += paso
            }

            // Borde matriz
            drawRect(
                color = colorFosforo,
                style = Stroke(width = 2.dp.toPx())
            )

            // Pequeños corchetes en esquinas
            val esquina = size.minDimension * 0.14f
            drawLine(colorFosforo, Offset(0f, 0f), Offset(esquina, 0f), strokeWidth = 4.dp.toPx())
            drawLine(colorFosforo, Offset(0f, 0f), Offset(0f, esquina), strokeWidth = 4.dp.toPx())
        }

        Text(
            text = etiqueta,
            color = colorFosforo,
            fontSize = tamanoFuente,
            fontWeight = FontWeight.Bold,
            fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
        )
    }
}

/**
 * Renderiza la ficha para el modo Atardecer (gradiente cálido con horizonte luminoso).
 */
@Composable
private fun RenderizarFichaAtardecer(
    ficha: Ficha?,
    etiqueta: String,
    tamanoFuente: TextUnit,
    modifier: Modifier
) {
    if (ficha == null) return
    val colores = PaletaAtardecer.obtenerColoresFicha(ficha.valor)

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .padding(4.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(12.dp))
        ) {
            val radio = 12.dp.toPx()
            drawRoundRect(
                brush = androidx.compose.ui.graphics.Brush.verticalGradient(colors = colores),
                cornerRadius = CornerRadius(radio, radio)
            )
            // Línea sutil de horizonte solar
            drawLine(
                color = Color.White.copy(alpha = 0.25f),
                start = Offset(size.width * 0.12f, size.height * 0.72f),
                end = Offset(size.width * 0.88f, size.height * 0.72f),
                strokeWidth = 1.5.dp.toPx()
            )
        }

        Text(
            text = etiqueta,
            color = Color.White,
            fontSize = tamanoFuente,
            fontWeight = FontWeight.Bold
        )
    }
}

/**
 * Renderiza la ficha para el modo Océano (color marino con onda curva inferior).
 */
@Composable
private fun RenderizarFichaOceano(
    ficha: Ficha?,
    etiqueta: String,
    tamanoFuente: TextUnit,
    modifier: Modifier
) {
    if (ficha == null) return
    val colorBase = PaletaOceano.obtenerColorFicha(ficha.valor)

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .padding(4.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(14.dp))
        ) {
            val radio = 14.dp.toPx()
            drawRoundRect(
                color = colorBase,
                cornerRadius = CornerRadius(radio, radio)
            )
            // Onda marina suave en la mitad inferior
            val wavePath = androidx.compose.ui.graphics.Path().apply {
                moveTo(0f, size.height * 0.68f)
                quadraticTo(size.width * 0.25f, size.height * 0.56f, size.width * 0.5f, size.height * 0.68f)
                quadraticTo(size.width * 0.75f, size.height * 0.80f, size.width, size.height * 0.66f)
                lineTo(size.width, size.height)
                lineTo(0f, size.height)
                close()
            }
            drawPath(path = wavePath, color = Color.White.copy(alpha = 0.16f))
        }

        Text(
            text = etiqueta,
            color = Color.White,
            fontSize = tamanoFuente,
            fontWeight = FontWeight.Bold
        )
    }
}

/**
 * Renderiza la ficha para el modo Bosque (tonos botánicos con marco interior suave).
 */
@Composable
private fun RenderizarFichaBosque(
    ficha: Ficha?,
    etiqueta: String,
    esOscuro: Boolean,
    tamanoFuente: TextUnit,
    modifier: Modifier
) {
    if (ficha == null) return
    val colorFondo by animateColorAsState(
        targetValue = PaletaBosque.obtenerColorFicha(ficha.valor, esOscuro),
        animationSpec = tween(durationMillis = 180),
        label = "colorBosque"
    )
    val colorTexto = CalculadorContraste.obtenerColorTextoParaGradiente(listOf(colorFondo))

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .padding(4.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(10.dp))
        ) {
            val radio = 10.dp.toPx()
            drawRoundRect(
                color = colorFondo,
                cornerRadius = CornerRadius(radio, radio)
            )
            val inset = 3.dp.toPx()
            drawRoundRect(
                color = Color.White.copy(alpha = 0.22f),
                topLeft = Offset(inset, inset),
                size = androidx.compose.ui.geometry.Size(size.width - inset * 2, size.height - inset * 2),
                cornerRadius = CornerRadius(radio * 0.75f, radio * 0.75f),
                style = Stroke(width = 1.dp.toPx())
            )
        }

        Text(
            text = etiqueta,
            color = colorTexto,
            fontSize = tamanoFuente,
            fontWeight = FontWeight.Bold
        )
    }
}

/**
 * Renderiza la ficha para el modo Dorado Art Déco (marco metálico dorado sobre ónix).
 */
@Composable
private fun RenderizarFichaDorado(
    ficha: Ficha?,
    etiqueta: String,
    esOscuro: Boolean,
    tamanoFuente: TextUnit,
    modifier: Modifier
) {
    if (ficha == null) return
    val colorAcento = PaletaDorado.obtenerColorAcento(ficha.valor, esOscuro)
    val coloresFondo = if (esOscuro) {
        listOf(Color(0xFF1E1B16), Color(0xFF12100C))
    } else {
        listOf(Color(0xFFFFFDF8), Color(0xFFF6EFE0))
    }

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .padding(4.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(6.dp))
        ) {
            val radio = 6.dp.toPx()
            drawRoundRect(
                brush = androidx.compose.ui.graphics.Brush.linearGradient(colors = coloresFondo),
                cornerRadius = CornerRadius(radio, radio)
            )
            drawRoundRect(
                brush = androidx.compose.ui.graphics.Brush.linearGradient(
                    colors = listOf(PaletaDorado.OroClaro, colorAcento, PaletaDorado.OroOscuro)
                ),
                cornerRadius = CornerRadius(radio, radio),
                style = Stroke(width = 2.2.dp.toPx())
            )
            val inset = 4.dp.toPx()
            drawRoundRect(
                color = colorAcento.copy(alpha = 0.45f),
                topLeft = Offset(inset, inset),
                size = androidx.compose.ui.geometry.Size(size.width - inset * 2, size.height - inset * 2),
                cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx()),
                style = Stroke(width = 0.9.dp.toPx())
            )
        }

        Text(
            text = etiqueta,
            color = colorAcento,
            fontSize = tamanoFuente,
            fontWeight = FontWeight.Bold,
            fontFamily = androidx.compose.ui.text.font.FontFamily.Serif
        )
    }
}

/**
 * Renderiza la ficha para el modo Fantasía (gema arcana con marco dorado élfico y chispas mágicas).
 */
@Composable
private fun RenderizarFichaFantasia(
    ficha: Ficha?,
    etiqueta: String,
    tamanoFuente: TextUnit,
    modifier: Modifier
) {
    if (ficha == null) return
    val colores = PaletaFantasia.obtenerColoresGema(ficha.valor)

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .padding(4.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(12.dp))
        ) {
            val radio = 12.dp.toPx()
            // Fondo de gema con gradiente diagonal
            drawRoundRect(
                brush = androidx.compose.ui.graphics.Brush.linearGradient(
                    colors = colores,
                    start = Offset(0f, 0f),
                    end = Offset(size.width, size.height)
                ),
                cornerRadius = CornerRadius(radio, radio)
            )
            // Destello mágico radial superior
            drawCircle(
                brush = androidx.compose.ui.graphics.Brush.radialGradient(
                    colors = listOf(Color.White.copy(alpha = 0.28f), Color.Transparent),
                    center = Offset(size.width * 0.3f, size.height * 0.25f),
                    radius = size.minDimension * 0.6f
                ),
                radius = size.minDimension * 0.6f,
                center = Offset(size.width * 0.3f, size.height * 0.25f)
            )
            // Marco dorado exterior
            drawRoundRect(
                color = PaletaFantasia.ColorMarcoOro.copy(alpha = 0.85f),
                cornerRadius = CornerRadius(radio, radio),
                style = Stroke(width = 2.dp.toPx())
            )
            // Marco interior fino con pequeñas chispas en esquinas
            val inset = 4.5.dp.toPx()
            drawRoundRect(
                color = PaletaFantasia.ColorMarcoOro.copy(alpha = 0.4f),
                topLeft = Offset(inset, inset),
                size = androidx.compose.ui.geometry.Size(size.width - inset * 2, size.height - inset * 2),
                cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx()),
                style = Stroke(width = 1.dp.toPx())
            )
            val rSpark = 2.2.dp.toPx()
            drawCircle(PaletaFantasia.ColorMarcoOro, rSpark, Offset(inset * 1.5f, inset * 1.5f))
            drawCircle(PaletaFantasia.ColorMarcoOro, rSpark, Offset(size.width - inset * 1.5f, size.height - inset * 1.5f))
        }

        Text(
            text = etiqueta,
            color = Color(0xFFFFF8E1),
            fontSize = tamanoFuente,
            fontWeight = FontWeight.Bold,
            fontFamily = androidx.compose.ui.text.font.FontFamily.Serif
        )
    }
}

/**
 * Renderiza la ficha para el modo Dibujos Animados (cel-shading cómic: contorno negro grueso, sombra dura y brillo pop).
 */
@Composable
private fun RenderizarFichaDibujos(
    ficha: Ficha?,
    etiqueta: String,
    tamanoFuente: TextUnit,
    modifier: Modifier
) {
    if (ficha == null) return
    val colorFondo by animateColorAsState(
        targetValue = PaletaDibujos.obtenerColorFicha(ficha.valor),
        animationSpec = tween(durationMillis = 160),
        label = "colorDibujos"
    )

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .padding(3.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val offsetSombra = 3.dp.toPx()
            val radio = 14.dp.toPx()
            val w = size.width - offsetSombra
            val h = size.height - offsetSombra

            // 1. Sombra dura estilo cómic abajo-derecha
            drawRoundRect(
                color = PaletaDibujos.ColorContornoComic,
                topLeft = Offset(offsetSombra, offsetSombra),
                size = androidx.compose.ui.geometry.Size(w, h),
                cornerRadius = CornerRadius(radio, radio)
            )
            // 2. Cuerpo vibrante de la ficha
            drawRoundRect(
                color = colorFondo,
                topLeft = Offset.Zero,
                size = androidx.compose.ui.geometry.Size(w, h),
                cornerRadius = CornerRadius(radio, radio)
            )
            // 3. Destello blanco tipo cartoon arriba-izquierda
            drawRoundRect(
                color = Color.White.copy(alpha = 0.45f),
                topLeft = Offset(w * 0.14f, h * 0.11f),
                size = androidx.compose.ui.geometry.Size(w * 0.34f, h * 0.11f),
                cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
            )
            // 4. Contorno negro grueso estilo tinta
            drawRoundRect(
                color = PaletaDibujos.ColorContornoComic,
                topLeft = Offset.Zero,
                size = androidx.compose.ui.geometry.Size(w, h),
                cornerRadius = CornerRadius(radio, radio),
                style = Stroke(width = 2.6.dp.toPx())
            )
        }

        Text(
            text = etiqueta,
            color = PaletaDibujos.ColorContornoComic,
            fontSize = tamanoFuente,
            fontWeight = FontWeight.Black
        )
    }
}

/**
 * Renderiza la ficha para el modo Ciencia Ficción (panel HUD octogonal biselado con energía holográfica).
 */
@Composable
private fun RenderizarFichaCienciaFiccion(
    ficha: Ficha?,
    etiqueta: String,
    esOscuro: Boolean,
    tamanoFuente: TextUnit,
    modifier: Modifier
) {
    if (ficha == null) return
    val colorEnergia = PaletaCienciaFiccion.obtenerColorEnergia(ficha.valor, esOscuro)
    val fondoPanel = if (esOscuro) Color(0xFF061629) else Color(0xFFF7FBFF)

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .padding(3.5.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cut = size.minDimension * 0.18f

            val hudPath = androidx.compose.ui.graphics.Path().apply {
                moveTo(cut, 0f)
                lineTo(w - cut, 0f)
                lineTo(w, cut)
                lineTo(w, h - cut)
                lineTo(w - cut, h)
                lineTo(cut, h)
                lineTo(0f, h - cut)
                lineTo(0f, cut)
                close()
            }

            drawPath(path = hudPath, color = fondoPanel)
            drawPath(path = hudPath, color = colorEnergia.copy(alpha = if (esOscuro) 0.18f else 0.10f))

            drawPath(
                path = hudPath,
                color = colorEnergia.copy(alpha = if (esOscuro) 0.3f else 0.18f),
                style = Stroke(width = 4.5.dp.toPx())
            )
            drawPath(
                path = hudPath,
                color = colorEnergia,
                style = Stroke(width = 2.dp.toPx())
            )
            drawLine(
                color = colorEnergia.copy(alpha = 0.75f),
                start = Offset(w * 0.32f, 4.dp.toPx()),
                end = Offset(w * 0.68f, 4.dp.toPx()),
                strokeWidth = 2.dp.toPx()
            )
            drawLine(
                color = colorEnergia.copy(alpha = 0.75f),
                start = Offset(w * 0.32f, h - 4.dp.toPx()),
                end = Offset(w * 0.68f, h - 4.dp.toPx()),
                strokeWidth = 2.dp.toPx()
            )
        }

        Text(
            text = etiqueta,
            color = colorEnergia,
            fontSize = tamanoFuente,
            fontWeight = FontWeight.Bold,
            fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
        )
    }
}

/**
 * Renderiza la ficha para el modo Vitral (vidriera gótica con líneas de plomo oscuras y luz interior).
 */
@Composable
private fun RenderizarFichaVitral(
    ficha: Ficha?,
    etiqueta: String,
    tamanoFuente: TextUnit,
    modifier: Modifier
) {
    if (ficha == null) return
    val colores = PaletaVitral.obtenerColoresVidrio(ficha.valor)

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .padding(3.5.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(8.dp))
        ) {
            val w = size.width
            val h = size.height
            val radio = 8.dp.toPx()

            drawRoundRect(
                brush = androidx.compose.ui.graphics.Brush.radialGradient(
                    colors = listOf(colores[0].copy(alpha = 0.95f), colores[1]),
                    center = Offset(w * 0.35f, h * 0.3f),
                    radius = size.maxDimension * 0.85f
                ),
                cornerRadius = CornerRadius(radio, radio)
            )
            // Líneas diagonales sutiles de emplomado vitral
            drawLine(
                color = PaletaVitral.ColorPlomo.copy(alpha = 0.45f),
                start = Offset(0f, h * 0.25f),
                end = Offset(w * 0.25f, 0f),
                strokeWidth = 2.dp.toPx()
            )
            drawLine(
                color = PaletaVitral.ColorPlomo.copy(alpha = 0.45f),
                start = Offset(w * 0.75f, h),
                end = Offset(w, h * 0.75f),
                strokeWidth = 2.dp.toPx()
            )
            // Contorno grueso de plomo
            drawRoundRect(
                color = PaletaVitral.ColorPlomo,
                cornerRadius = CornerRadius(radio, radio),
                style = Stroke(width = 3.dp.toPx())
            )
        }

        Text(
            text = etiqueta,
            color = Color(0xFFFFFBF0),
            fontSize = tamanoFuente,
            fontWeight = FontWeight.Bold,
            fontFamily = androidx.compose.ui.text.font.FontFamily.Serif
        )
    }
}

/**
 * Renderiza la ficha para el modo Steampunk (placa metálica de latón/cobre con remaches en las esquinas).
 */
@Composable
private fun RenderizarFichaSteampunk(
    ficha: Ficha?,
    etiqueta: String,
    tamanoFuente: TextUnit,
    modifier: Modifier
) {
    if (ficha == null) return
    val colores = PaletaSteampunk.obtenerColoresMetal(ficha.valor)

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .padding(3.5.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(6.dp))
        ) {
            val w = size.width
            val h = size.height
            val radio = 6.dp.toPx()

            drawRoundRect(
                brush = androidx.compose.ui.graphics.Brush.linearGradient(
                    colors = colores,
                    start = Offset(0f, 0f),
                    end = Offset(w, h)
                ),
                cornerRadius = CornerRadius(radio, radio)
            )
            // Borde de latón
            drawRoundRect(
                color = PaletaSteampunk.ColorLatonBorde,
                cornerRadius = CornerRadius(radio, radio),
                style = Stroke(width = 2.2.dp.toPx())
            )
            // 4 remaches metálicos en las esquinas
            val m = 6.5.dp.toPx()
            val r = 2.2.dp.toPx()
            listOf(Offset(m, m), Offset(w - m, m), Offset(m, h - m), Offset(w - m, h - m)).forEach { c ->
                drawCircle(color = PaletaSteampunk.ColorRemache, radius = r, center = c)
                drawCircle(color = Color.White.copy(alpha = 0.45f), radius = r * 0.45f, center = Offset(c.x - 0.6f, c.y - 0.6f))
            }
        }

        Text(
            text = etiqueta,
            color = Color(0xFFFFF3DC),
            fontSize = tamanoFuente,
            fontWeight = FontWeight.Bold,
            fontFamily = androidx.compose.ui.text.font.FontFamily.Serif
        )
    }
}

/**
 * Renderiza la ficha para el modo Acuarela (capas orgánicas suaves translúcidas).
 */
@Composable
private fun RenderizarFichaAcuarela(
    ficha: Ficha?,
    etiqueta: String,
    esOscuro: Boolean,
    tamanoFuente: TextUnit,
    modifier: Modifier
) {
    if (ficha == null) return
    val (c1, c2) = PaletaAcuarela.obtenerColoresAcuarela(ficha.valor, esOscuro)
    val colorTexto = if (esOscuro) Color(0xFFFFFBF5) else Color(0xFF2B3445)

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .padding(3.5.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(16.dp))
        ) {
            val w = size.width
            val h = size.height
            drawRoundRect(color = c1, cornerRadius = CornerRadius(16.dp.toPx(), 16.dp.toPx()))
            // Manchas suaves superpuestas de pigmento acuarela
            drawCircle(color = c2, radius = size.minDimension * 0.46f, center = Offset(w * 0.28f, h * 0.3f))
            drawCircle(color = c2.copy(alpha = 0.3f), radius = size.minDimension * 0.4f, center = Offset(w * 0.78f, h * 0.76f))
            drawRoundRect(
                color = c2.copy(alpha = 0.55f),
                cornerRadius = CornerRadius(16.dp.toPx(), 16.dp.toPx()),
                style = Stroke(width = 1.2.dp.toPx())
            )
        }

        Text(
            text = etiqueta,
            color = colorTexto,
            fontSize = tamanoFuente,
            fontWeight = FontWeight.SemiBold,
            fontFamily = androidx.compose.ui.text.font.FontFamily.Serif
        )
    }
}

/**
 * Renderiza la ficha para el modo Alto Contraste (accesible daltonismo + símbolo geométrico en esquina).
 */
@Composable
private fun RenderizarFichaAltoContraste(
    ficha: Ficha?,
    etiqueta: String,
    esOscuro: Boolean,
    tamanoFuente: TextUnit,
    modifier: Modifier
) {
    if (ficha == null) return
    val colorFondo = PaletaAltoContraste.obtenerColorFicha(ficha.valor)
    val colorTexto = PaletaAltoContraste.obtenerColorTextoFicha(ficha.valor)
    val colorBorde = PaletaAltoContraste.obtenerColorBorde(esOscuro)

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .padding(3.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(6.dp))
        ) {
            val w = size.width
            val h = size.height
            val radio = 6.dp.toPx()

            drawRoundRect(color = colorFondo, cornerRadius = CornerRadius(radio, radio))
            drawRoundRect(
                color = colorBorde,
                cornerRadius = CornerRadius(radio, radio),
                style = Stroke(width = 2.6.dp.toPx())
            )

            // Indicador geométrico único por grupo de color (arriba-derecha) para daltonismo
            val s = size.minDimension * 0.13f
            val cx = w - s * 1.15f
            val cy = s * 1.15f
            when ((ficha.valor - 1) % 4) {
                0 -> drawCircle(color = colorTexto.copy(alpha = 0.85f), radius = s * 0.45f, center = Offset(cx, cy))
                1 -> drawRect(
                    color = colorTexto.copy(alpha = 0.85f),
                    topLeft = Offset(cx - s * 0.4f, cy - s * 0.4f),
                    size = androidx.compose.ui.geometry.Size(s * 0.8f, s * 0.8f)
                )
                2 -> {
                    val tri = androidx.compose.ui.graphics.Path().apply {
                        moveTo(cx, cy - s * 0.45f)
                        lineTo(cx + s * 0.45f, cy + s * 0.4f)
                        lineTo(cx - s * 0.45f, cy + s * 0.4f)
                        close()
                    }
                    drawPath(tri, color = colorTexto.copy(alpha = 0.85f))
                }
                else -> {
                    drawLine(colorTexto.copy(alpha = 0.85f), Offset(cx - s * 0.4f, cy - s * 0.4f), Offset(cx + s * 0.4f, cy + s * 0.4f), strokeWidth = 2.dp.toPx())
                    drawLine(colorTexto.copy(alpha = 0.85f), Offset(cx + s * 0.4f, cy - s * 0.4f), Offset(cx - s * 0.4f, cy + s * 0.4f), strokeWidth = 2.dp.toPx())
                }
            }
        }

        Text(
            text = etiqueta,
            color = colorTexto,
            fontSize = tamanoFuente,
            fontWeight = FontWeight.Black
        )
    }
}
