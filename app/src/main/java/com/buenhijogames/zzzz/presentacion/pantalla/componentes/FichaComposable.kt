package com.buenhijogames.zzzz.presentacion.pantalla.componentes

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.unit.sp
import com.buenhijogames.zzzz.dominio.caso_uso.ConversorLetras
import com.buenhijogames.zzzz.dominio.modelo.Ficha
import com.buenhijogames.zzzz.dominio.modelo.ModoVisual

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
    modifier: Modifier = Modifier
) {
    val esOscuro = isSystemInDarkTheme()
    
    // Estado de escala animada
    var targetScale by remember { mutableFloatStateOf(if (ficha == null) 0.95f else 1f) }
    
    // Animación de aparición para fichas nuevas (más lenta)
    LaunchedEffect(ficha?.id) {
        if (ficha != null && ficha.esNueva) {
            targetScale = 0f // Empieza invisible
            targetScale = 1f
        } else if (ficha != null && ficha.fusionada) {
            // Efecto pop para fusiones (más pronunciado)
            targetScale = 1.25f
            kotlinx.coroutines.delay(180)  // Más tiempo en estado expandido
            targetScale = 1f
        } else {
            targetScale = if (ficha != null) 1f else 0.95f
        }
    }
    
    val escala by animateFloatAsState(
        targetValue = targetScale,
        animationSpec = tween(durationMillis = 300),
        label = "escala"
    )

    val etiqueta = if (ficha != null) conversorLetras.obtenerEtiqueta(ficha.valor) else ""
    
    // Ajustar tamaño de fuente según longitud del texto
    val tamanoFuente = when {
        etiqueta.length <= 1 -> 32.sp
        etiqueta.length == 2 -> 26.sp
        etiqueta.length == 3 -> 20.sp
        else -> 16.sp
    }

    RenderizadorFicha(
        ficha = ficha,
        etiqueta = etiqueta,
        modoVisual = modoVisual,
        esOscuro = esOscuro,
        tamanoFuente = tamanoFuente,
        modifier = modifier.scale(escala)
    )
}
