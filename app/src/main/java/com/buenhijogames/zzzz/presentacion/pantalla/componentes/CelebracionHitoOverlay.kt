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
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.filled.AutoAwesome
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
import com.buenhijogames.zzzz.dominio.caso_uso.TipoCelebracion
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
    val color: Color,
    val esCircular: Boolean
)

private val ColoresConfetiMenor = listOf(
    Color(0xFFFFD54F),
    Color(0xFF4DD0E1),
    Color(0xFF81C784),
    Color(0xFFFF8A65)
)

private val ColoresConfetiGrande = listOf(
    Color(0xFFFFD700),
    Color(0xFFFF4081),
    Color(0xFF00E5FF),
    Color(0xFF69F0AE),
    Color(0xFFFFAB40),
    Color(0xFFE040FB),
    Color(0xFFFFFFFF)
)

/**
 * Overlay no bloqueante con dos niveles de celebración:
 * - MENOR: chispas discretas y banner compacto (primera 'Z' en una posición: Z, AZ, ZA, AAZ...).
 * - GRANDE: lluvia de confeti y banner destacado cuya intensidad crece al saltar de 1→2→3→4 letras.
 */
@Composable
fun CelebracionHitoOverlay(
    hito: HitoCelebracion?,
    onTerminar: () -> Unit,
    modifier: Modifier = Modifier
) {
    val progreso = remember(hito?.idEvento) { Animatable(0f) }

    val numParticulas = remember(hito?.idEvento) {
        when (hito?.tipo) {
            TipoCelebracion.MENOR -> 16
            TipoCelebracion.GRANDE -> when (hito.nivelIntensidad) {
                1 -> 50   // AA (1→2 letras)
                2 -> 85   // AAA (2→3 letras)
                3 -> 120  // AAAA (3→4 letras)
                else -> 150 // 5+ letras o ZzzZ
            }
            null -> 0
        }
    }

    val duracionMs = remember(hito?.idEvento) {
        when (hito?.tipo) {
            TipoCelebracion.MENOR -> 1500
            TipoCelebracion.GRANDE -> (2200 + (hito.nivelIntensidad - 1).coerceAtLeast(0) * 550).coerceAtMost(4000)
            null -> 0
        }
    }

    val particulas = remember(hito?.idEvento) {
        val esGrande = hito?.tipo == TipoCelebracion.GRANDE
        val escalaTamano = if (esGrande) 1f + (hito.nivelIntensidad - 1).coerceAtLeast(0) * 0.18f else 0.72f
        val paleta = if (esGrande) ColoresConfetiGrande else ColoresConfetiMenor

        List(numParticulas) {
            ParticulaConfeti(
                xInicial = Random.nextFloat(),
                velocidadY = if (esGrande) 0.55f + Random.nextFloat() * 0.85f else 0.45f + Random.nextFloat() * 0.45f,
                amplitudX = 0.025f + Random.nextFloat() * 0.06f,
                fase = Random.nextFloat() * 6.28f,
                tamano = (7f + Random.nextFloat() * 8f) * escalaTamano,
                rotacionInicial = Random.nextFloat() * 360f,
                velocidadRotacion = 160f + Random.nextFloat() * 360f,
                color = paleta[it % paleta.size],
                esCircular = !esGrande || (it % 4 == 0)
            )
        }
    }

    LaunchedEffect(hito?.idEvento) {
        if (hito != null && duracionMs > 0) {
            progreso.snapTo(0f)
            progreso.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = duracionMs, easing = LinearEasing)
            )
            onTerminar()
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        if (hito != null) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val t = progreso.value
                val alphaGlobal = if (t > 0.72f) ((1f - t) / 0.28f).coerceIn(0f, 1f) else 1f
                val esGrande = hito.tipo == TipoCelebracion.GRANDE

                particulas.forEach { p ->
                    val x = (p.xInicial + sin(t * 8f + p.fase) * p.amplitudX) * size.width
                    val y = (-0.05f + t * p.velocidadY * (if (esGrande) 1.2f else 0.75f)) * size.height
                    if (y in -24f..(size.height + 24f)) {
                        if (p.esCircular) {
                            drawCircle(
                                color = p.color.copy(alpha = alphaGlobal * (if (esGrande) 0.95f else 0.75f)),
                                radius = p.tamano * 0.45f,
                                center = Offset(x, y)
                            )
                        } else {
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
        }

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
                val esGrande = hito.tipo == TipoCelebracion.GRANDE
                Card(
                    shape = RoundedCornerShape(if (esGrande) 20.dp else 14.dp),
                    border = if (esGrande) {
                        BorderStroke(
                            width = (1.5f + (hito.nivelIntensidad - 1).coerceAtLeast(0) * 0.5f).dp,
                            color = Color(0xFFFFD700)
                        )
                    } else {
                        null
                    },
                    colors = CardDefaults.cardColors(
                        containerColor = if (esGrande) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.secondaryContainer
                        }
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = if (esGrande) 12.dp else 4.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(
                            horizontal = if (esGrande) 20.dp else 14.dp,
                            vertical = if (esGrande) 14.dp else 9.dp
                        ),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (esGrande) Icons.Default.EmojiEvents else Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = if (esGrande) Color(0xFFFFB300) else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(if (esGrande) 32.dp else 22.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = if (hito.esPrimeraVezHistorica) {
                                    stringResource(R.string.milestone_first_time_title, hito.etiqueta)
                                } else {
                                    stringResource(R.string.milestone_reached_title, hito.etiqueta)
                                },
                                fontWeight = if (esGrande) FontWeight.ExtraBold else FontWeight.Bold,
                                fontSize = if (esGrande) 17.sp else 14.sp,
                                color = if (esGrande) {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onSecondaryContainer
                                }
                            )
                            if (esGrande) {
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
}
