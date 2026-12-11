package com.buenhijogames.zzzz.presentacion.pantalla.componentes

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.buenhijogames.zzzz.R
import com.buenhijogames.zzzz.dominio.caso_uso.HitoCelebracion
import kotlin.math.sin
import kotlin.random.Random

private data class ParticulaConfeti(
    val xInicial: Float,
    val velocidadY: Float,
    val amplitudX: Float,
    val fase: Float,
    val tamano: Float,
    val rotacionInicial: Float,
    val velocidadRotacion: Float,
    val color: Color
)

private val ColoresConfeti = listOf(
    Color(0xFFFFD700),
    Color(0xFFFF4081),
    Color(0xFF00E5FF),
    Color(0xFF69F0AE),
    Color(0xFFFFAB40),
    Color(0xFFE040FB)
)

/**
 * Overlay no bloqueante que celebra hitos importantes (Z, AA, AB...) con confeti y banner animado.
 */
@Composable
fun CelebracionHitoOverlay(
    hito: HitoCelebracion?,
    onTerminar: () -> Unit,
    modifier: Modifier = Modifier
) {
    val progreso = remember(hito?.idEvento) { Animatable(0f) }
    val particulas = remember(hito?.idEvento) {
        List(45) {
            ParticulaConfeti(
                xInicial = Random.nextFloat(),
                velocidadY = 0.65f + Random.nextFloat() * 0.7f,
                amplitudX = 0.03f + Random.nextFloat() * 0.06f,
                fase = Random.nextFloat() * 6.28f,
                tamano = 7f + Random.nextFloat() * 9f,
                rotacionInicial = Random.nextFloat() * 360f,
                velocidadRotacion = 180f + Random.nextFloat() * 360f,
                color = ColoresConfeti[it % ColoresConfeti.size]
            )
        }
    }

    LaunchedEffect(hito?.idEvento) {
        if (hito != null) {
            progreso.snapTo(0f)
            progreso.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 2300, easing = LinearEasing)
            )
            onTerminar()
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        if (hito != null) {
            // Lluvia de confeti no bloqueante
            Canvas(modifier = Modifier.fillMaxSize()) {
                val t = progreso.value
                val alphaGlobal = if (t > 0.75f) ((1f - t) / 0.25f).coerceIn(0f, 1f) else 1f

                particulas.forEach { p ->
                    val x = (p.xInicial + sin(t * 8f + p.fase) * p.amplitudX) * size.width
                    val y = (-0.05f + t * p.velocidadY * 1.15f) * size.height
                    if (y in -20f..(size.height + 20f)) {
                        rotate(
                            degrees = p.rotacionInicial + t * p.velocidadRotacion,
                            pivot = Offset(x, y)
                        ) {
                            drawRect(
                                color = p.color.copy(alpha = alphaGlobal),
                                topLeft = Offset(x - p.tamano / 2f, y - p.tamano / 2f),
                                size = Size(p.tamano, p.tamano * 0.6f)
                            )
                        }
                    }
                }
            }
        }

        // Banner superior animado
        AnimatedVisibility(
            visible = hito != null,
            enter = fadeIn() + slideInVertically { -it } + scaleIn(initialScale = 0.85f),
            exit = fadeOut() + slideOutVertically { -it },
            modifier = Modifier
                .align(Alignment.TopCenter)
                .safeDrawingPadding()
                .padding(top = 12.dp, start = 20.dp, end = 20.dp)
        ) {
            if (hito != null) {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 10.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.EmojiEvents,
                            contentDescription = null,
                            tint = Color(0xFFFFB300),
                            modifier = Modifier.size(30.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = if (hito.esPrimeraVezHistorica) {
                                    stringResource(R.string.milestone_first_time_title, hito.etiqueta)
                                } else {
                                    stringResource(R.string.milestone_reached_title, hito.etiqueta)
                                },
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 16.sp,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = stringResource(R.string.milestone_subtitle),
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                            )
                        }
                    }
                }
            }
        }
    }
}
