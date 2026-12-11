package com.buenhijogames.zzzz.presentacion.pantalla.componentes

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.buenhijogames.zzzz.dominio.modelo.ModoVisual

/**
 * Tokens visuales unificados para que TODAS las pantallas, botones y tarjetas de ZzzZ
 * se transformen de forma armoniosa según el [ModoVisual] y el tema claro/oscuro.
 */
data class EstiloVisualTokens(
    val fondoBrush: Brush,
    val colorTarjeta: Color,
    val colorBoton: Color,
    val colorBotonDestacado: Color,
    val colorTextoBotonDestacado: Color,
    val colorBorde: Color,
    val grosorBorde: Dp,
    val colorAcento: Color,
    val colorTextoPrincipal: Color,
    val colorTextoSecundario: Color,
    val radioEsquina: Dp,
    val fontFamily: FontFamily?
)

@Composable
fun obtenerEstiloVisualApp(modoVisual: ModoVisual, esOscuro: Boolean): EstiloVisualTokens {
    val cs = MaterialTheme.colorScheme
    return when (modoVisual) {
        ModoVisual.Burbuja -> {
            val acento = PaletaBurbuja.obtenerColorTitulo(esOscuro)
            val tarjeta = PaletaBurbuja.obtenerColorTarjeta(esOscuro).copy(alpha = if (esOscuro) 0.42f else 0.55f)
            EstiloVisualTokens(
                fondoBrush = PaletaBurbuja.obtenerGradianteFondoPantalla(esOscuro),
                colorTarjeta = tarjeta,
                colorBoton = tarjeta,
                colorBotonDestacado = if (esOscuro) Color(0xFF00ACC1) else Color(0xFF00838F),
                colorTextoBotonDestacado = Color.White,
                colorBorde = if (esOscuro) Color.White.copy(alpha = 0.55f) else acento.copy(alpha = 0.65f),
                grosorBorde = 1.6.dp,
                colorAcento = acento,
                colorTextoPrincipal = if (esOscuro) Color.White else Color(0xFF103142),
                colorTextoSecundario = if (esOscuro) Color(0xFFB2EBF2) else Color(0xFF28556B),
                radioEsquina = 26.dp,
                fontFamily = null
            )
        }

        ModoVisual.BlancoPuro -> {
            val fondo = PaletaBlancoPuro.obtenerFondoPantalla(esOscuro)
            val tinta = PaletaBlancoPuro.obtenerColorTitulo(esOscuro)
            val borde = PaletaBlancoPuro.obtenerColorBordeUI(esOscuro)
            EstiloVisualTokens(
                fondoBrush = Brush.verticalGradient(listOf(fondo, fondo)),
                colorTarjeta = fondo,
                colorBoton = fondo,
                colorBotonDestacado = tinta,
                colorTextoBotonDestacado = fondo,
                colorBorde = borde,
                grosorBorde = 1.6.dp,
                colorAcento = tinta,
                colorTextoPrincipal = tinta,
                colorTextoSecundario = PaletaBlancoPuro.obtenerColorNivel(esOscuro),
                radioEsquina = 12.dp,
                fontFamily = null
            )
        }

        ModoVisual.Neon -> {
            val fondo = if (esOscuro) Color(0xFF000000) else Color(0xFFF4F6FB)
            val acento = if (esOscuro) Color(0xFF00FFFF) else Color(0xFF0077B6)
            val tarjeta = if (esOscuro) Color(0xFF080810) else Color(0xFFFFFFFF)
            EstiloVisualTokens(
                fondoBrush = Brush.verticalGradient(listOf(fondo, fondo)),
                colorTarjeta = tarjeta,
                colorBoton = tarjeta,
                colorBotonDestacado = acento,
                colorTextoBotonDestacado = if (esOscuro) Color.Black else Color.White,
                colorBorde = acento,
                grosorBorde = 1.8.dp,
                colorAcento = acento,
                colorTextoPrincipal = if (esOscuro) Color(0xFFE0FFFF) else Color(0xFF0A1929),
                colorTextoSecundario = if (esOscuro) Color(0xFFFF66FF) else Color(0xFF6A1B9A),
                radioEsquina = 14.dp,
                fontFamily = null
            )
        }

        ModoVisual.Gradiente -> {
            EstiloVisualTokens(
                fondoBrush = obtenerGradienteFondoPantalla(esOscuro),
                colorTarjeta = if (esOscuro) Color(0xFF25243A).copy(alpha = 0.85f) else Color.White.copy(alpha = 0.82f),
                colorBoton = if (esOscuro) Color(0xFF2E2C4A).copy(alpha = 0.9f) else Color.White.copy(alpha = 0.88f),
                colorBotonDestacado = Color(0xFFFF6B6B),
                colorTextoBotonDestacado = Color.White,
                colorBorde = if (esOscuro) Color.White.copy(alpha = 0.25f) else Color(0xFF667EEA).copy(alpha = 0.35f),
                grosorBorde = 1.2.dp,
                colorAcento = Color(0xFFFF6B6B),
                colorTextoPrincipal = if (esOscuro) Color.White else Color(0xFF232238),
                colorTextoSecundario = if (esOscuro) Color(0xFFCDCBE6) else Color(0xFF555370),
                radioEsquina = 16.dp,
                fontFamily = null
            )
        }

        ModoVisual.Cristal -> {
            val fondo = PaletaCristal.obtenerColorFondoPantalla(esOscuro)
            val tarjeta = PaletaCristal.obtenerColorTarjeta(esOscuro)
            EstiloVisualTokens(
                fondoBrush = Brush.verticalGradient(listOf(fondo, fondo)),
                colorTarjeta = tarjeta,
                colorBoton = tarjeta,
                colorBotonDestacado = PaletaCristal.obtenerColorTitulo(),
                colorTextoBotonDestacado = Color.White,
                colorBorde = PaletaCristal.obtenerColorBordeTarjeta(esOscuro),
                grosorBorde = 1.2.dp,
                colorAcento = PaletaCristal.obtenerColorTitulo(),
                colorTextoPrincipal = if (esOscuro) Color.White else Color(0xFF1F2433),
                colorTextoSecundario = if (esOscuro) Color(0xFFCBD5E1) else Color(0xFF475569),
                radioEsquina = 18.dp,
                fontFamily = null
            )
        }

        ModoVisual.Caramelo -> {
            EstiloVisualTokens(
                fondoBrush = PaletaCaramelo.obtenerGradianteFondoPantalla(esOscuro),
                colorTarjeta = if (esOscuro) Color(0xFF4A1A3B).copy(alpha = 0.85f) else Color.White.copy(alpha = 0.85f),
                colorBoton = if (esOscuro) Color(0xFF5C224A) else Color(0xFFFFE4EC),
                colorBotonDestacado = Color(0xFFFF5C8A),
                colorTextoBotonDestacado = Color.White,
                colorBorde = Color(0xFFFF8FAB).copy(alpha = 0.7f),
                grosorBorde = 1.5.dp,
                colorAcento = Color(0xFFFF5C8A),
                colorTextoPrincipal = if (esOscuro) Color.White else Color(0xFF3A1228),
                colorTextoSecundario = if (esOscuro) Color(0xFFFFC2D4) else Color(0xFF7A3555),
                radioEsquina = 20.dp,
                fontFamily = null
            )
        }

        ModoVisual.Retro -> {
            val fondo = PaletaRetro.obtenerColorPantalla(esOscuro)
            val texto = PaletaRetro.obtenerColorTextoPrincipal(esOscuro)
            EstiloVisualTokens(
                fondoBrush = Brush.verticalGradient(listOf(fondo, fondo)),
                colorTarjeta = PaletaRetro.obtenerColorTarjeta(esOscuro),
                colorBoton = PaletaRetro.obtenerColorTarjeta(esOscuro),
                colorBotonDestacado = texto,
                colorTextoBotonDestacado = fondo,
                colorBorde = texto,
                grosorBorde = 2.dp,
                colorAcento = texto,
                colorTextoPrincipal = texto,
                colorTextoSecundario = texto.copy(alpha = 0.78f),
                radioEsquina = 0.dp,
                fontFamily = FontFamily.Monospace
            )
        }

        ModoVisual.Galaxia -> {
            val acento = PaletaGalaxia.obtenerColorTitulo(esOscuro)
            val tarjeta = PaletaGalaxia.obtenerColorTarjeta(esOscuro)
            EstiloVisualTokens(
                fondoBrush = PaletaGalaxia.obtenerGradienteFondoPantalla(esOscuro),
                colorTarjeta = tarjeta.copy(alpha = 0.88f),
                colorBoton = PaletaGalaxia.obtenerColorBoton(esOscuro),
                colorBotonDestacado = if (esOscuro) Color(0xFF7B2CBF) else Color(0xFF5E35B1),
                colorTextoBotonDestacado = Color.White,
                colorBorde = acento.copy(alpha = 0.5f),
                grosorBorde = 1.4.dp,
                colorAcento = acento,
                colorTextoPrincipal = PaletaGalaxia.obtenerColorTextoTarjeta(esOscuro),
                colorTextoSecundario = PaletaGalaxia.obtenerColorNivel(esOscuro),
                radioEsquina = 16.dp,
                fontFamily = null
            )
        }

        ModoVisual.Papel -> {
            val fondo = PaletaPapel.obtenerColorFondoPantalla(esOscuro)
            val tarjeta = PaletaPapel.obtenerColorTarjeta(esOscuro)
            val titulo = PaletaPapel.obtenerColorTitulo(esOscuro)
            EstiloVisualTokens(
                fondoBrush = Brush.verticalGradient(listOf(fondo, fondo)),
                colorTarjeta = tarjeta,
                colorBoton = tarjeta,
                colorBotonDestacado = if (esOscuro) Color(0xFFA67B5B) else Color(0xFF6B4C35),
                colorTextoBotonDestacado = Color(0xFFFFFBF2),
                colorBorde = PaletaPapel.obtenerColorPliegue(esOscuro).copy(alpha = 0.55f),
                grosorBorde = 1.2.dp,
                colorAcento = titulo,
                colorTextoPrincipal = titulo,
                colorTextoSecundario = PaletaPapel.obtenerColorNivel(esOscuro),
                radioEsquina = 8.dp,
                fontFamily = FontFamily.Serif
            )
        }

        ModoVisual.Terminal -> {
            val fondo = PaletaTerminal.obtenerColorFondoPantalla(esOscuro)
            val primario = PaletaTerminal.obtenerColorPrimario(esOscuro)
            EstiloVisualTokens(
                fondoBrush = Brush.verticalGradient(listOf(fondo, fondo)),
                colorTarjeta = PaletaTerminal.obtenerColorFondoTablero(esOscuro),
                colorBoton = PaletaTerminal.obtenerColorFondoTablero(esOscuro),
                colorBotonDestacado = primario,
                colorTextoBotonDestacado = fondo,
                colorBorde = primario,
                grosorBorde = 1.8.dp,
                colorAcento = primario,
                colorTextoPrincipal = primario,
                colorTextoSecundario = PaletaTerminal.obtenerColorSecundario(esOscuro),
                radioEsquina = 0.dp,
                fontFamily = FontFamily.Monospace
            )
        }

        ModoVisual.Atardecer -> {
            val titulo = PaletaAtardecer.obtenerColorTitulo(esOscuro)
            val tarjeta = PaletaAtardecer.obtenerColorTarjeta(esOscuro)
            EstiloVisualTokens(
                fondoBrush = PaletaAtardecer.obtenerGradienteFondoPantalla(esOscuro),
                colorTarjeta = tarjeta.copy(alpha = 0.88f),
                colorBoton = tarjeta,
                colorBotonDestacado = Color(0xFFFF5252),
                colorTextoBotonDestacado = Color.White,
                colorBorde = titulo.copy(alpha = 0.45f),
                grosorBorde = 1.3.dp,
                colorAcento = titulo,
                colorTextoPrincipal = titulo,
                colorTextoSecundario = PaletaAtardecer.obtenerColorNivel(esOscuro),
                radioEsquina = 16.dp,
                fontFamily = null
            )
        }

        ModoVisual.Oceano -> {
            val titulo = PaletaOceano.obtenerColorTitulo(esOscuro)
            val tarjeta = PaletaOceano.obtenerColorTarjeta(esOscuro)
            EstiloVisualTokens(
                fondoBrush = PaletaOceano.obtenerGradienteFondoPantalla(esOscuro),
                colorTarjeta = tarjeta.copy(alpha = 0.88f),
                colorBoton = tarjeta,
                colorBotonDestacado = Color(0xFF0097A7),
                colorTextoBotonDestacado = Color.White,
                colorBorde = titulo.copy(alpha = 0.45f),
                grosorBorde = 1.4.dp,
                colorAcento = titulo,
                colorTextoPrincipal = titulo,
                colorTextoSecundario = PaletaOceano.obtenerColorNivel(esOscuro),
                radioEsquina = 18.dp,
                fontFamily = null
            )
        }

        ModoVisual.Bosque -> {
            val fondo = PaletaBosque.obtenerColorFondoPantalla(esOscuro)
            val titulo = PaletaBosque.obtenerColorTitulo(esOscuro)
            val tarjeta = PaletaBosque.obtenerColorTarjeta(esOscuro)
            EstiloVisualTokens(
                fondoBrush = Brush.verticalGradient(listOf(fondo, fondo)),
                colorTarjeta = tarjeta,
                colorBoton = tarjeta,
                colorBotonDestacado = if (esOscuro) Color(0xFF2E7D32) else Color(0xFF1B4332),
                colorTextoBotonDestacado = Color.White,
                colorBorde = PaletaBosque.obtenerColorNivel(esOscuro).copy(alpha = 0.5f),
                grosorBorde = 1.3.dp,
                colorAcento = titulo,
                colorTextoPrincipal = titulo,
                colorTextoSecundario = PaletaBosque.obtenerColorNivel(esOscuro),
                radioEsquina = 12.dp,
                fontFamily = null
            )
        }

        ModoVisual.Dorado -> {
            val fondo = PaletaDorado.obtenerFondoPantalla(esOscuro)
            val titulo = PaletaDorado.obtenerColorTitulo(esOscuro)
            val tarjeta = PaletaDorado.obtenerColorTarjeta(esOscuro)
            EstiloVisualTokens(
                fondoBrush = Brush.verticalGradient(listOf(fondo, fondo)),
                colorTarjeta = tarjeta,
                colorBoton = tarjeta,
                colorBotonDestacado = PaletaDorado.OroMedio,
                colorTextoBotonDestacado = Color(0xFF1A1404),
                colorBorde = PaletaDorado.OroMedio,
                grosorBorde = 1.6.dp,
                colorAcento = titulo,
                colorTextoPrincipal = titulo,
                colorTextoSecundario = PaletaDorado.obtenerColorNivel(esOscuro),
                radioEsquina = 8.dp,
                fontFamily = FontFamily.Serif
            )
        }

        ModoVisual.Fantasia -> {
            val titulo = PaletaFantasia.obtenerColorTitulo(esOscuro)
            val tarjeta = PaletaFantasia.obtenerColorTarjeta(esOscuro)
            EstiloVisualTokens(
                fondoBrush = PaletaFantasia.obtenerGradienteFondoPantalla(esOscuro),
                colorTarjeta = tarjeta.copy(alpha = 0.9f),
                colorBoton = tarjeta,
                colorBotonDestacado = Color(0xFF7B2CBF),
                colorTextoBotonDestacado = Color(0xFFFFF8E1),
                colorBorde = PaletaFantasia.ColorMarcoOro,
                grosorBorde = 1.6.dp,
                colorAcento = titulo,
                colorTextoPrincipal = titulo,
                colorTextoSecundario = PaletaFantasia.obtenerColorNivel(esOscuro),
                radioEsquina = 14.dp,
                fontFamily = FontFamily.Serif
            )
        }

        ModoVisual.Dibujos -> {
            val fondo = PaletaDibujos.obtenerColorFondoPantalla(esOscuro)
            val tarjeta = PaletaDibujos.obtenerColorTarjeta(esOscuro)
            EstiloVisualTokens(
                fondoBrush = Brush.verticalGradient(listOf(fondo, fondo)),
                colorTarjeta = tarjeta,
                colorBoton = tarjeta,
                colorBotonDestacado = Color(0xFFFFD54F),
                colorTextoBotonDestacado = PaletaDibujos.ColorContornoComic,
                colorBorde = PaletaDibujos.ColorContornoComic,
                grosorBorde = 2.4.dp,
                colorAcento = PaletaDibujos.obtenerColorTitulo(esOscuro),
                colorTextoPrincipal = if (esOscuro) Color.White else PaletaDibujos.ColorContornoComic,
                colorTextoSecundario = PaletaDibujos.obtenerColorNivel(esOscuro),
                radioEsquina = 16.dp,
                fontFamily = null
            )
        }

        ModoVisual.CienciaFiccion -> {
            val acento = PaletaCienciaFiccion.obtenerColorTitulo(esOscuro)
            val tarjeta = PaletaCienciaFiccion.obtenerColorTarjeta(esOscuro)
            EstiloVisualTokens(
                fondoBrush = PaletaCienciaFiccion.obtenerGradienteFondoPantalla(esOscuro),
                colorTarjeta = tarjeta.copy(alpha = 0.92f),
                colorBoton = tarjeta,
                colorBotonDestacado = acento,
                colorTextoBotonDestacado = if (esOscuro) Color(0xFF04101E) else Color.White,
                colorBorde = acento,
                grosorBorde = 1.6.dp,
                colorAcento = acento,
                colorTextoPrincipal = PaletaCienciaFiccion.obtenerColorTextoTarjeta(esOscuro),
                colorTextoSecundario = PaletaCienciaFiccion.obtenerColorNivel(esOscuro),
                radioEsquina = 6.dp,
                fontFamily = FontFamily.Monospace
            )
        }

        ModoVisual.Vitral -> {
            val acento = PaletaVitral.obtenerColorTitulo(esOscuro)
            val tarjeta = PaletaVitral.obtenerColorTarjeta(esOscuro)
            EstiloVisualTokens(
                fondoBrush = PaletaVitral.obtenerGradienteFondoPantalla(esOscuro),
                colorTarjeta = tarjeta.copy(alpha = 0.92f),
                colorBoton = tarjeta,
                colorBotonDestacado = Color(0xFF1E88E5),
                colorTextoBotonDestacado = Color.White,
                colorBorde = if (esOscuro) Color(0xFFFFD54F).copy(alpha = 0.7f) else PaletaVitral.ColorPlomo,
                grosorBorde = 2.dp,
                colorAcento = acento,
                colorTextoPrincipal = acento,
                colorTextoSecundario = PaletaVitral.obtenerColorNivel(esOscuro),
                radioEsquina = 10.dp,
                fontFamily = FontFamily.Serif
            )
        }

        ModoVisual.Steampunk -> {
            val acento = PaletaSteampunk.obtenerColorTitulo(esOscuro)
            val tarjeta = PaletaSteampunk.obtenerColorTarjeta(esOscuro)
            EstiloVisualTokens(
                fondoBrush = PaletaSteampunk.obtenerGradienteFondoPantalla(esOscuro),
                colorTarjeta = tarjeta,
                colorBoton = tarjeta,
                colorBotonDestacado = PaletaSteampunk.ColorLatonBorde,
                colorTextoBotonDestacado = Color(0xFF1D1308),
                colorBorde = PaletaSteampunk.ColorLatonBorde,
                grosorBorde = 2.dp,
                colorAcento = acento,
                colorTextoPrincipal = acento,
                colorTextoSecundario = PaletaSteampunk.obtenerColorNivel(esOscuro),
                radioEsquina = 8.dp,
                fontFamily = FontFamily.Serif
            )
        }

        ModoVisual.Acuarela -> {
            val fondo = PaletaAcuarela.obtenerColorFondoPantalla(esOscuro)
            val acento = PaletaAcuarela.obtenerColorTitulo(esOscuro)
            val tarjeta = PaletaAcuarela.obtenerColorTarjeta(esOscuro)
            EstiloVisualTokens(
                fondoBrush = Brush.verticalGradient(listOf(fondo, fondo)),
                colorTarjeta = tarjeta.copy(alpha = 0.9f),
                colorBoton = tarjeta,
                colorBotonDestacado = if (esOscuro) Color(0xFF74C69D) else Color(0xFF4A5D7A),
                colorTextoBotonDestacado = if (esOscuro) Color(0xFF111820) else Color.White,
                colorBorde = acento.copy(alpha = 0.45f),
                grosorBorde = 1.4.dp,
                colorAcento = acento,
                colorTextoPrincipal = acento,
                colorTextoSecundario = PaletaAcuarela.obtenerColorNivel(esOscuro),
                radioEsquina = 20.dp,
                fontFamily = FontFamily.Serif
            )
        }

        ModoVisual.AltoContraste -> {
            val fondo = PaletaAltoContraste.obtenerColorFondoPantalla(esOscuro)
            val borde = PaletaAltoContraste.obtenerColorBorde(esOscuro)
            val tarjeta = PaletaAltoContraste.obtenerColorTarjeta(esOscuro)
            EstiloVisualTokens(
                fondoBrush = Brush.verticalGradient(listOf(fondo, fondo)),
                colorTarjeta = tarjeta,
                colorBoton = tarjeta,
                colorBotonDestacado = Color(0xFF0072B2),
                colorTextoBotonDestacado = Color.White,
                colorBorde = borde,
                grosorBorde = 2.5.dp,
                colorAcento = PaletaAltoContraste.obtenerColorNivel(esOscuro),
                colorTextoPrincipal = PaletaAltoContraste.obtenerColorTitulo(esOscuro),
                colorTextoSecundario = PaletaAltoContraste.obtenerColorNivel(esOscuro),
                radioEsquina = 8.dp,
                fontFamily = null
            )
        }

        ModoVisual.Clasico -> {
            EstiloVisualTokens(
                fondoBrush = Brush.verticalGradient(
                    listOf(
                        cs.primaryContainer.copy(alpha = 0.28f),
                        cs.background,
                        cs.secondaryContainer.copy(alpha = 0.18f)
                    )
                ),
                colorTarjeta = cs.surfaceVariant.copy(alpha = 0.55f),
                colorBoton = cs.surfaceVariant,
                colorBotonDestacado = cs.primary,
                colorTextoBotonDestacado = cs.onPrimary,
                colorBorde = cs.outlineVariant.copy(alpha = 0.6f),
                grosorBorde = 1.dp,
                colorAcento = cs.primary,
                colorTextoPrincipal = cs.onSurface,
                colorTextoSecundario = cs.onSurfaceVariant,
                radioEsquina = 14.dp,
                fontFamily = null
            )
        }
    }
}

/**
 * Fondo de pantalla completo tematizado con detalles decorativos sutiles según el [ModoVisual].
 */
@Composable
fun FondoTematicoPantalla(
    modoVisual: ModoVisual,
    esOscuro: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val tokens = obtenerEstiloVisualApp(modoVisual, esOscuro)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(tokens.fondoBrush)
    ) {
        // Decoración ambiental sutil (sin interferir con la lectura)
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            when (modoVisual) {
                ModoVisual.Burbuja -> {
                    val c = if (esOscuro) Color.White else PaletaBurbuja.obtenerColorTitulo(false)
                    val burbujas = listOf(
                        Triple(w * 0.14f, h * 0.18f, w * 0.12f),
                        Triple(w * 0.86f, h * 0.24f, w * 0.09f),
                        Triple(w * 0.80f, h * 0.78f, w * 0.14f),
                        Triple(w * 0.18f, h * 0.84f, w * 0.07f)
                    )
                    burbujas.forEach { (cx, cy, r) ->
                        drawCircle(color = c.copy(alpha = 0.07f), radius = r, center = Offset(cx, cy))
                        drawCircle(
                            color = c.copy(alpha = 0.22f),
                            radius = r,
                            center = Offset(cx, cy),
                            style = Stroke(width = 2.dp.toPx())
                        )
                        drawArc(
                            color = Color.White.copy(alpha = if (esOscuro) 0.25f else 0.55f),
                            startAngle = 200f,
                            sweepAngle = 70f,
                            useCenter = false,
                            topLeft = Offset(cx - r * 0.75f, cy - r * 0.75f),
                            size = Size(r * 1.5f, r * 1.5f),
                            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }
                }

                ModoVisual.Galaxia, ModoVisual.Fantasia -> {
                    val starColor = if (modoVisual == ModoVisual.Fantasia) PaletaFantasia.ColorMarcoOro else Color.White
                    val puntos = listOf(
                        0.12f to 0.14f, 0.84f to 0.12f, 0.26f to 0.34f,
                        0.76f to 0.42f, 0.15f to 0.72f, 0.88f to 0.76f, 0.52f to 0.90f
                    )
                    puntos.forEachIndexed { idx, (px, py) ->
                        drawCircle(
                            color = starColor.copy(alpha = if (esOscuro) 0.35f else 0.22f),
                            radius = (2.5f + (idx % 3) * 1.5f).dp.toPx(),
                            center = Offset(w * px, h * py)
                        )
                    }
                }

                ModoVisual.CienciaFiccion -> {
                    val grid = PaletaCienciaFiccion.obtenerColorTitulo(esOscuro).copy(alpha = 0.08f)
                    val step = 64.dp.toPx()
                    var x = step
                    while (x < w) {
                        drawLine(grid, Offset(x, 0f), Offset(x, h), strokeWidth = 1.dp.toPx())
                        x += step
                    }
                }

                else -> Unit
            }
        }

        content()
    }
}

/**
 * Botón temático interactivo con animación elástica y estilo propio de cada [ModoVisual].
 */
@Composable
fun BotonTematicoZzzZ(
    modoVisual: ModoVisual,
    esOscuro: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    colorFondoOverride: Color? = null,
    colorTextoOverride: Color? = null,
    destacado: Boolean = false,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
    content: @Composable BoxScope.() -> Unit
) {
    val tokens = obtenerEstiloVisualApp(modoVisual, esOscuro)
    val interactionSource = remember { MutableInteractionSource() }
    val presionado by interactionSource.collectIsPressedAsState()
    val escala by animateFloatAsState(
        targetValue = if (presionado) 0.97f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "escalaBoton"
    )

    val fondo = colorFondoOverride ?: if (destacado) tokens.colorBotonDestacado else tokens.colorBoton
    val texto = colorTextoOverride ?: if (destacado) tokens.colorTextoBotonDestacado else tokens.colorTextoPrincipal
    val shape = RoundedCornerShape(tokens.radioEsquina)

    Box(
        modifier = modifier
            .scale(escala)
            .clip(shape)
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        // Fondo personalizado en Canvas para los modos más expresivos
        when (modoVisual) {
            ModoVisual.Dibujos -> {
                Canvas(modifier = Modifier.matchParentSize()) {
                    val off = 3.dp.toPx()
                    val r = tokens.radioEsquina.toPx()
                    val bw = size.width - off
                    val bh = size.height - off
                    drawRoundRect(
                        color = PaletaDibujos.ColorContornoComic,
                        topLeft = Offset(off, off),
                        size = Size(bw, bh),
                        cornerRadius = CornerRadius(r, r)
                    )
                    drawRoundRect(
                        color = fondo,
                        topLeft = Offset.Zero,
                        size = Size(bw, bh),
                        cornerRadius = CornerRadius(r, r)
                    )
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.35f),
                        topLeft = Offset(bw * 0.06f, bh * 0.14f),
                        size = Size(bw * 0.25f, bh * 0.16f),
                        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                    )
                    drawRoundRect(
                        color = PaletaDibujos.ColorContornoComic,
                        topLeft = Offset.Zero,
                        size = Size(bw, bh),
                        cornerRadius = CornerRadius(r, r),
                        style = Stroke(width = 2.4.dp.toPx())
                    )
                }
            }

            ModoVisual.Burbuja -> {
                Canvas(modifier = Modifier.matchParentSize()) {
                    val r = tokens.radioEsquina.toPx()
                    drawRoundRect(color = fondo, cornerRadius = CornerRadius(r, r))
                    // Brillo curvo tipo pompa de jabón
                    drawRoundRect(
                        color = Color.White.copy(alpha = if (esOscuro) 0.18f else 0.42f),
                        topLeft = Offset(size.width * 0.06f, 4.dp.toPx()),
                        size = Size(size.width * 0.35f, size.height * 0.22f),
                        cornerRadius = CornerRadius(r, r)
                    )
                    drawRoundRect(
                        color = tokens.colorBorde,
                        cornerRadius = CornerRadius(r, r),
                        style = Stroke(width = tokens.grosorBorde.toPx())
                    )
                }
            }

            ModoVisual.CienciaFiccion -> {
                Canvas(modifier = Modifier.matchParentSize()) {
                    val cut = 12.dp.toPx()
                    val path = Path().apply {
                        moveTo(cut, 0f)
                        lineTo(size.width - cut, 0f)
                        lineTo(size.width, cut)
                        lineTo(size.width, size.height - cut)
                        lineTo(size.width - cut, size.height)
                        lineTo(cut, size.height)
                        lineTo(0f, size.height - cut)
                        lineTo(0f, cut)
                        close()
                    }
                    drawPath(path, color = fondo)
                    drawPath(path, color = tokens.colorBorde, style = Stroke(width = tokens.grosorBorde.toPx()))
                }
            }

            else -> {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(fondo, shape)
                        .border(BorderStroke(tokens.grosorBorde, tokens.colorBorde), shape)
                )
            }
        }

        Box(
            modifier = Modifier.padding(contentPadding),
            contentAlignment = Alignment.Center
        ) {
            CompositionLocalProvider(LocalContentColor provides texto) {
                content()
            }
        }
    }
}

/**
 * Tarjeta tematizada adaptable a todos los modos visuales.
 */
@Composable
fun TarjetaTematicaZzzZ(
    modoVisual: ModoVisual,
    esOscuro: Boolean,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val tokens = obtenerEstiloVisualApp(modoVisual, esOscuro)
    val shape = RoundedCornerShape(tokens.radioEsquina)

    Box(
        modifier = modifier
            .clip(shape)
            .background(tokens.colorTarjeta, shape)
            .border(BorderStroke(tokens.grosorBorde, tokens.colorBorde), shape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
    ) {
        CompositionLocalProvider(LocalContentColor provides tokens.colorTextoPrincipal) {
            content()
        }
    }
}
