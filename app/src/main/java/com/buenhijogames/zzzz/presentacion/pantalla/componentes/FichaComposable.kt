package com.buenhijogames.zzzz.presentacion.pantalla.componentes

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.unit.sp
import com.buenhijogames.zzzz.dominio.caso_uso.ConversorLetras
import com.buenhijogames.zzzz.dominio.modelo.Ficha
import com.buenhijogames.zzzz.dominio.modelo.ModoVisual
import com.buenhijogames.zzzz.ui.theme.LocalEsModoOscuro

/**
 * Composable que representa una celda del tablero (vacía o con ficha).
 * Incluye animaciones de aparición para fichas nuevas y efecto pop para fusiones.
 * Ahora soporta diferentes modos visuales.
 */
@Composable
fun FichaComposable(
    ficha: Ficha?,
    conversorLetras: ConversorLetras,
    modoVisual: ModoVisual,
    tamanoTablero: Int = 4,
    modifier: Modifier = Modifier
) {
    val esOscuro = LocalEsModoOscuro.current

    val escala = remember(ficha?.id) {
        Animatable(
            when {
                ficha == null -> 0.95f
                ficha.esNueva -> 0f
                else -> 1f
            }
        )
    }

    LaunchedEffect(ficha?.id, ficha?.fusionada, ficha?.esNueva) {
        when {
            ficha != null && ficha.esNueva -> {
                escala.snapTo(0f)
                escala.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 150, easing = FastOutSlowInEasing)
                )
            }
            ficha != null && ficha.fusionada -> {
                escala.animateTo(
                    targetValue = 1.2f,
                    animationSpec = tween(durationMillis = 90, easing = FastOutSlowInEasing)
                )
                escala.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 110, easing = FastOutSlowInEasing)
                )
            }
            else -> {
                escala.snapTo(if (ficha != null) 1f else 0.95f)
            }
        }
    }

    val etiqueta = if (ficha != null) conversorLetras.obtenerEtiqueta(ficha.valor) else ""

    // Ajustar tamaño de fuente según longitud del texto y tamaño del tablero (3x3..6x6)
    val factorTablero = when (tamanoTablero) {
        3 -> 1.15f
        4 -> 1.0f
        5 -> 0.80f
        else -> 0.66f
    }
    val baseSp = when {
        etiqueta.length <= 1 -> 32f
        etiqueta.length == 2 -> 26f
        etiqueta.length == 3 -> 20f
        else -> 16f
    }
    val tamanoFuente = (baseSp * factorTablero).sp

    RenderizadorFicha(
        ficha = ficha,
        etiqueta = etiqueta,
        modoVisual = modoVisual,
        esOscuro = esOscuro,
        tamanoFuente = tamanoFuente,
        modifier = modifier.scale(escala.value)
    )
}
