package com.buenhijogames.zzzz.presentacion.pantalla.componentes

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.buenhijogames.zzzz.dominio.caso_uso.ConversorLetras
import com.buenhijogames.zzzz.dominio.modelo.Ficha
import com.buenhijogames.zzzz.dominio.modelo.ModoVisual
import com.buenhijogames.zzzz.ui.theme.LocalEsModoOscuro
import kotlinx.coroutines.launch

/**
 * Composable que representa una celda del tablero (vacía o con ficha).
 * Incluye animaciones de aparición para fichas nuevas, efecto pop y volteo 3D para fusiones,
 * y relieve proporcional al valor de la letra cuando la Vista 3D está activa.
 */
@Composable
fun FichaComposable(
    ficha: Ficha?,
    conversorLetras: ConversorLetras,
    modoVisual: ModoVisual,
    tamanoTablero: Int = 4,
    vista3DActiva: Boolean = false,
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

    val rotacionFlipY = remember(ficha?.id) {
        Animatable(
            if (vista3DActiva && ficha != null && ficha.fusionada) -84f else 0f
        )
    }

    LaunchedEffect(ficha?.id, ficha?.fusionada, ficha?.esNueva, vista3DActiva) {
        when {
            ficha != null && ficha.esNueva -> {
                rotacionFlipY.snapTo(0f)
                escala.snapTo(0f)
                escala.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 150, easing = FastOutSlowInEasing)
                )
            }
            ficha != null && ficha.fusionada -> {
                if (vista3DActiva) {
                    launch {
                        rotacionFlipY.snapTo(-84f)
                        rotacionFlipY.animateTo(
                            targetValue = 0f,
                            animationSpec = spring(
                                dampingRatio = 0.58f,
                                stiffness = Spring.StiffnessMedium
                            )
                        )
                    }
                } else {
                    rotacionFlipY.snapTo(0f)
                }
                escala.animateTo(
                    targetValue = if (vista3DActiva) 1.18f else 1.2f,
                    animationSpec = tween(durationMillis = 90, easing = FastOutSlowInEasing)
                )
                escala.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 120, easing = FastOutSlowInEasing)
                )
            }
            else -> {
                rotacionFlipY.snapTo(0f)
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

    // Relieve 3D proporcional al nivel de la letra (A = bajita, Z/AA+ = pedestal más alto)
    val factorRelieveTablero = when (tamanoTablero) {
        3 -> 1.15f
        4 -> 1.0f
        5 -> 0.82f
        else -> 0.68f
    }
    val elevacionObjetivo = if (vista3DActiva && ficha != null) {
        val baseRelieve = 2.0f + ((ficha.valor - 1).coerceIn(0, 28) * 0.24f)
        (baseRelieve * factorRelieveTablero).dp
    } else {
        0.dp
    }
    val elevacionDp by animateDpAsState(
        targetValue = elevacionObjetivo,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "elevacion3DFicha"
    )

    val radioBorde = when (modoVisual) {
        ModoVisual.Retro, ModoVisual.Terminal -> 0.dp
        ModoVisual.Papel -> 6.dp
        ModoVisual.BlancoPuro -> 10.dp
        else -> 12.dp
    }

    val modifierAnimado = modifier
        .scale(escala.value)
        .graphicsLayer {
            rotationY = rotacionFlipY.value
            cameraDistance = 12f * density
        }

    if (vista3DActiva && ficha != null && elevacionDp > 0.2.dp) {
        val colorPedestalSuperior = if (esOscuro) {
            Color.Black.copy(alpha = 0.34f)
        } else {
            Color(0xFF1A1E2E).copy(alpha = 0.22f)
        }
        val colorPedestalInferior = if (esOscuro) {
            Color.Black.copy(alpha = 0.68f)
        } else {
            Color(0xFF0E1320).copy(alpha = 0.42f)
        }
        Box(modifier = modifierAnimado) {
            // Base / pedestal 3D bajo la ficha para generar volumen real
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 5.dp, vertical = 4.dp)
                    .offset(y = 1.5.dp)
                    .clip(RoundedCornerShape(radioBorde))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(colorPedestalSuperior, colorPedestalInferior)
                        )
                    )
            )
            // Cara superior elevada según el valor de la ficha
            RenderizadorFicha(
                ficha = ficha,
                etiqueta = etiqueta,
                modoVisual = modoVisual,
                esOscuro = esOscuro,
                tamanoFuente = tamanoFuente,
                modifier = Modifier
                    .fillMaxSize()
                    .offset(y = -elevacionDp)
            )
        }
    } else {
        RenderizadorFicha(
            ficha = ficha,
            etiqueta = etiqueta,
            modoVisual = modoVisual,
            esOscuro = esOscuro,
            tamanoFuente = tamanoFuente,
            modifier = modifierAnimado
        )
    }
}
