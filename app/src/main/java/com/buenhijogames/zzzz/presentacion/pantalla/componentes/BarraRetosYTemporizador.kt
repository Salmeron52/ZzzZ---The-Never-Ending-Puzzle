package com.buenhijogames.zzzz.presentacion.pantalla.componentes

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.buenhijogames.zzzz.R
import com.buenhijogames.zzzz.dominio.caso_uso.ConversorLetras
import com.buenhijogames.zzzz.dominio.caso_uso.MiniReto
import com.buenhijogames.zzzz.dominio.caso_uso.TipoMiniReto
import com.buenhijogames.zzzz.dominio.modelo.ModoVisual
import kotlinx.coroutines.delay

/**
 * Barra compacta y temática que muestra durante la partida (solo en Modo Moderno):
 * - Reloj del Modo Contrarreloj (con pulso de urgencia < 10 s y badge "+Xs")
 * - Multiplicador de racha de combos (x2, x3, x4...)
 * - Mini-reto relámpago activo con barra de progreso y destello al completarlo / capturar Nota Dorada.
 */
@Composable
fun BarraRetosYTemporizador(
    modoContrarreloj: Boolean,
    tiempoRestanteSegundos: Int,
    ultimoBonusSegundos: Int,
    pulsoBonusTiempo: Long,
    rachaCombo: Int,
    miniReto: MiniReto?,
    pulsoRetoCompletado: Long,
    pulsoCapturaDorada: Long,
    conversorLetras: ConversorLetras,
    modoVisual: ModoVisual,
    esOscuro: Boolean,
    modifier: Modifier = Modifier
) {
    val tokens = obtenerEstiloVisualApp(modoVisual, esOscuro)
    val forma = RoundedCornerShape(tokens.radioEsquina.coerceAtMost(14.dp))

    var mostrarBonusTiempo by remember { mutableStateOf(false) }
    var mostrarDestelloPremio by remember { mutableStateOf<String?>(null) }

    val textoNotaDorada = stringResource(R.string.golden_note_captured)
    val textoRetoOk = stringResource(R.string.mini_challenge_done)

    LaunchedEffect(pulsoBonusTiempo) {
        if (pulsoBonusTiempo > 0L && ultimoBonusSegundos > 0) {
            mostrarBonusTiempo = true
            delay(1300L)
            mostrarBonusTiempo = false
        }
    }

    LaunchedEffect(pulsoCapturaDorada) {
        if (pulsoCapturaDorada > 0L) {
            mostrarDestelloPremio = textoNotaDorada
            delay(1600L)
            if (mostrarDestelloPremio == textoNotaDorada) {
                mostrarDestelloPremio = null
            }
        }
    }

    LaunchedEffect(pulsoRetoCompletado) {
        if (pulsoRetoCompletado > 0L) {
            mostrarDestelloPremio = textoRetoOk
            delay(1600L)
            if (mostrarDestelloPremio == textoRetoOk) {
                mostrarDestelloPremio = null
            }
        }
    }

    val colorOro = Color(0xFFFFB300)
    val colorUrgencia = Color(0xFFE53935)
    val esUrgente = modoContrarreloj && tiempoRestanteSegundos in 1..10

    val transicionPulso = rememberInfiniteTransition(label = "pulsoRelojUrgente")
    val escalaReloj by transicionPulso.animateFloat(
        initialValue = 1f,
        targetValue = if (esUrgente) 1.08f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(420, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "escalaReloj"
    )

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 1. Reloj del Modo Contrarreloj
        if (modoContrarreloj) {
            val minutos = tiempoRestanteSegundos / 60
            val segs = tiempoRestanteSegundos % 60
            val textoTiempo = "%d:%02d".format(minutos, segs)
            val colorBordeReloj by animateColorAsState(
                targetValue = if (esUrgente) colorUrgencia else tokens.colorAcento,
                label = "colorBordeReloj"
            )

            Row(
                modifier = Modifier
                    .scale(escalaReloj)
                    .clip(forma)
                    .background(
                        if (esUrgente) colorUrgencia.copy(alpha = 0.22f)
                        else tokens.colorTarjeta.copy(alpha = if (esOscuro) 0.78f else 0.9f)
                    )
                    .border(1.2.dp, colorBordeReloj.copy(alpha = 0.85f), forma)
                    .padding(horizontal = 8.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Timer,
                    contentDescription = null,
                    tint = if (esUrgente) colorUrgencia else tokens.colorAcento,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = textoTiempo,
                    color = if (esUrgente) colorUrgencia else tokens.colorTextoPrincipal,
                    fontFamily = tokens.fontFamily,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                AnimatedVisibility(
                    visible = mostrarBonusTiempo && ultimoBonusSegundos > 0,
                    enter = fadeIn() + scaleIn(initialScale = 0.7f),
                    exit = fadeOut() + scaleOut(targetScale = 0.7f)
                ) {
                    Text(
                        text = "+${ultimoBonusSegundos}s",
                        color = Color(0xFF2E7D32).let { if (esOscuro) Color(0xFF69F0AE) else it },
                        fontFamily = tokens.fontFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }

        // 2. Racha de Combos (visible desde x2)
        AnimatedVisibility(
            visible = rachaCombo >= 2,
            enter = fadeIn() + scaleIn(initialScale = 0.75f),
            exit = fadeOut() + scaleOut(targetScale = 0.75f)
        ) {
            Row(
                modifier = Modifier
                    .clip(forma)
                    .background(colorOro.copy(alpha = if (esOscuro) 0.24f else 0.18f))
                    .border(1.dp, colorOro.copy(alpha = 0.85f), forma)
                    .padding(horizontal = 7.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Bolt,
                    contentDescription = null,
                    tint = colorOro,
                    modifier = Modifier.size(13.dp)
                )
                Text(
                    text = "×$rachaCombo",
                    color = if (esOscuro) Color(0xFFFFE082) else Color(0xFF8D5B00),
                    fontFamily = tokens.fontFamily,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }

        // 3. Píldora del Mini-Reto relámpago (o destello de premio recién logrado)
        if (miniReto != null || mostrarDestelloPremio != null) {
            val esPremio = mostrarDestelloPremio != null
            val textoReto = mostrarDestelloPremio ?: when (miniReto!!.tipo) {
                TipoMiniReto.DOBLE_FUSION -> stringResource(R.string.mini_challenge_double_merge)
                TipoMiniReto.COMBO_TRES -> stringResource(R.string.mini_challenge_combo, miniReto.objetivo)
                TipoMiniReto.CAPTURAR_NOTA_DORADA -> stringResource(R.string.mini_challenge_golden_note)
                TipoMiniReto.ALCANZAR_LETRA -> stringResource(
                    R.string.mini_challenge_reach_tile,
                    conversorLetras.obtenerEtiqueta(miniReto.objetivo)
                )
                TipoMiniReto.FUSIONES_ACUMULADAS -> stringResource(
                    R.string.mini_challenge_merges,
                    miniReto.progreso,
                    miniReto.objetivo
                )
            }
            val fraccionProgreso = if (esPremio) {
                1f
            } else if (miniReto != null && miniReto.objetivo > 0) {
                (miniReto.progreso.toFloat() / miniReto.objetivo.toFloat()).coerceIn(0f, 1f)
            } else {
                0f
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(forma)
                    .background(
                        if (esPremio) colorOro.copy(alpha = if (esOscuro) 0.25f else 0.18f)
                        else tokens.colorTarjeta.copy(alpha = if (esOscuro) 0.68f else 0.86f)
                    )
                    .border(
                        1.dp,
                        if (esPremio) colorOro.copy(alpha = 0.9f) else tokens.colorBorde.copy(alpha = 0.4f),
                        forma
                    )
                    .padding(horizontal = 9.dp, vertical = 4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.EmojiEvents,
                        contentDescription = null,
                        tint = if (esPremio) colorOro else tokens.colorAcento,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = textoReto,
                        color = if (esPremio) {
                            if (esOscuro) Color(0xFFFFE082) else Color(0xFF794B00)
                        } else {
                            tokens.colorTextoPrincipal
                        },
                        fontFamily = tokens.fontFamily,
                        fontSize = 11.sp,
                        lineHeight = 13.5.sp,
                        fontWeight = if (esPremio) FontWeight.ExtraBold else FontWeight.SemiBold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    if (!esPremio && miniReto != null) {
                        val recompensa = if (modoContrarreloj) {
                            "+${miniReto.bonusSegundos}s"
                        } else {
                            "+${miniReto.bonusPuntos}"
                        }
                        Text(
                            text = recompensa,
                            color = tokens.colorAcento,
                            fontFamily = tokens.fontFamily,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 3.dp)
                ) {
                    LinearProgressIndicator(
                        progress = { fraccionProgreso },
                        color = if (esPremio) colorOro else tokens.colorAcento,
                        trackColor = tokens.colorBorde.copy(alpha = 0.25f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(2.5.dp)
                            .clip(RoundedCornerShape(2.dp))
                    )
                }
            }
        }
    }
}
