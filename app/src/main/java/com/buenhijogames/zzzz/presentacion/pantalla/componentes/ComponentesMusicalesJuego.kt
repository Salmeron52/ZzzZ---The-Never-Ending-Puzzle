package com.buenhijogames.zzzz.presentacion.pantalla.componentes

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.buenhijogames.zzzz.R
import com.buenhijogames.zzzz.dominio.modelo.ModoVisual
import com.buenhijogames.zzzz.presentacion.util.CancionDominioPublico
import kotlinx.coroutines.delay
import java.util.Locale
import kotlin.math.ln
import kotlin.math.roundToInt

/**
 * Píldora musical viva encima del tablero:
 * - Ecualizador reactivo que responde a cada nota tocada.
 * - Barra fina de progreso de la melodía actual.
 * - Invitación clara y clicable para adivinar la obra (y pulso dorado al completarla).
 * - Contador persistente de melodías descubiertas (X / total).
 */
@Composable
fun PildoraMusicalViva(
    cancionActual: CancionDominioPublico,
    indiceNota: Int,
    totalNotas: Int,
    pulsoNota: Long,
    yaAdivinadaActual: Boolean,
    melodiaRecienCompletada: Boolean,
    totalDescubiertas: Int,
    totalCatalogo: Int,
    modoVisual: ModoVisual,
    esOscuro: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val tokens = obtenerEstiloVisualApp(modoVisual, esOscuro)
    val colorDorado = Color(0xFFFFB300)

    // Pulso breve de escala en el ecualizador cada vez que suena una nota
    var pulsoActivo by remember { mutableStateOf(false) }
    LaunchedEffect(pulsoNota) {
        if (pulsoNota > 0L) {
            pulsoActivo = true
            delay(260L)
            pulsoActivo = false
        }
    }

    // Pulso dorado suave cuando el jugador completó una melodía sin haberla adivinado todavía
    val infiniteTransition = rememberInfiniteTransition(label = "pulso_melodia_completa")
    val brilloDorado by infiniteTransition.animateFloat(
        initialValue = 0.55f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 850, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "brillo_dorado"
    )

    val colorBordeObjetivo = when {
        melodiaRecienCompletada -> colorDorado.copy(alpha = brilloDorado)
        yaAdivinadaActual -> Color(0xFF43A047).copy(alpha = 0.75f)
        pulsoActivo -> tokens.colorAcento
        else -> tokens.colorBorde.copy(alpha = 0.75f)
    }
    val colorBorde by animateColorAsState(
        targetValue = colorBordeObjetivo,
        animationSpec = tween(220),
        label = "borde_pildora"
    )

    val colorFondo = when {
        melodiaRecienCompletada -> colorDorado.copy(alpha = if (esOscuro) 0.16f else 0.12f)
        yaAdivinadaActual -> Color(0xFF2E7D32).copy(alpha = if (esOscuro) 0.18f else 0.10f)
        else -> tokens.colorTarjeta.copy(alpha = if (esOscuro) 0.72f else 0.85f)
    }

    val progresoObjetivo = if (totalNotas > 0) {
        (indiceNota.toFloat() / totalNotas.toFloat()).coerceIn(0f, 1f)
    } else 0f
    val progresoAnimado by animateFloatAsState(
        targetValue = progresoObjetivo,
        animationSpec = tween(260),
        label = "progreso_melodia"
    )

    val textoPrincipal = when {
        melodiaRecienCompletada -> stringResource(R.string.music_pill_completed_prompt)
        yaAdivinadaActual -> stringResource(
            R.string.music_pill_guessed_title,
            cancionActual.obtenerTituloLocalizado(context)
        )
        else -> stringResource(R.string.music_pill_guess_prompt)
    }

    val colorAcentoBarra = when {
        melodiaRecienCompletada -> colorDorado
        yaAdivinadaActual -> Color(0xFF43A047)
        else -> tokens.colorAcento
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = colorFondo,
        border = BorderStroke(
            width = if (melodiaRecienCompletada || pulsoActivo) 1.5.dp else 1.dp,
            color = colorBorde
        )
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Mini ecualizador reactivo o check si ya se adivinó
                if (yaAdivinadaActual) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = Color(0xFF43A047),
                        modifier = Modifier.size(18.dp)
                    )
                } else {
                    MiniEcualizadorReactivo(
                        pulsoActivo = pulsoActivo,
                        semilla = pulsoNota,
                        color = colorAcentoBarra
                    )
                }

                // Texto clicable principal (hasta 2 líneas para evitar truncamientos junto a controles 3D)
                Text(
                    text = textoPrincipal,
                    color = tokens.colorTextoPrincipal,
                    fontFamily = tokens.fontFamily,
                    fontSize = 11.5.sp,
                    lineHeight = 14.sp,
                    fontWeight = if (melodiaRecienCompletada) FontWeight.Bold else FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                // Contador persistente X / 400
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = colorAcentoBarra.copy(alpha = if (esOscuro) 0.22f else 0.14f)
                ) {
                    Text(
                        text = "♪ $totalDescubiertas/$totalCatalogo",
                        color = if (esOscuro) tokens.colorTextoPrincipal else colorAcentoBarra,
                        fontFamily = tokens.fontFamily,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                }
            }

            // Barra fina de progreso de la melodía actual
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.5.dp)
                    .background(tokens.colorTextoSecundario.copy(alpha = 0.14f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progresoAnimado)
                        .fillMaxHeight()
                        .background(colorAcentoBarra)
                )
            }
        }
    }
}

@Composable
private fun MiniEcualizadorReactivo(
    pulsoActivo: Boolean,
    semilla: Long,
    color: Color
) {
    val patron = (semilla % 3L).toInt()
    val h1 by animateFloatAsState(
        targetValue = if (pulsoActivo) (if (patron == 0) 1f else 0.55f) else 0.35f,
        animationSpec = tween(160),
        label = "eq1"
    )
    val h2 by animateFloatAsState(
        targetValue = if (pulsoActivo) (if (patron == 1) 1f else 0.78f) else 0.55f,
        animationSpec = tween(160),
        label = "eq2"
    )
    val h3 by animateFloatAsState(
        targetValue = if (pulsoActivo) (if (patron == 2) 1f else 0.62f) else 0.30f,
        animationSpec = tween(160),
        label = "eq3"
    )

    Row(
        modifier = Modifier
            .height(16.dp)
            .width(15.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        listOf(h1, h2, h3).forEach { fraccion ->
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .fillMaxHeight(fraccion)
                    .clip(RoundedCornerShape(2.dp))
                    .background(color)
            )
        }
    }
}

private data class ParticulaNotaMusical(
    val id: Long,
    val simbolo: String,
    val nombreNota: String,
    val colorNota: Color,
    val carrilX: Float, // 0.14..0.82
    val derivaX: Float, // -18..18 px
    val inclinacionGrados: Float,
    val elevacionExtraPx: Float, // Más agudas suben un poco más
    val esFusion: Boolean
)

private val NOMBRES_SOLFEO = arrayOf(
    "Do", "Do♯", "Re", "Re♯", "Mi", "Fa", "Fa♯", "Sol", "Sol♯", "La", "La♯", "Si"
)
private val NOMBRES_ANGLOSAJON = arrayOf(
    "C", "C♯", "D", "D♯", "E", "F", "F♯", "G", "G♯", "A", "A♯", "B"
)

// Paleta expresiva de 12 notas (cálidas en graves/tónica, brillantes en agudas)
private val COLORES_NOTAS_OSCURO = arrayOf(
    Color(0xFFFF6B8B), // Do
    Color(0xFFFF8A65), // Do#
    Color(0xFFFFB74D), // Re
    Color(0xFFFFD54F), // Re#
    Color(0xFFDCE775), // Mi
    Color(0xFF81C784), // Fa
    Color(0xFF4DB6AC), // Fa#
    Color(0xFF4DD0E1), // Sol
    Color(0xFF4FC3F7), // Sol#
    Color(0xFF7986CB), // La
    Color(0xFFBA68C8), // La#
    Color(0xFFF06292)  // Si
)

private val COLORES_NOTAS_CLARO = arrayOf(
    Color(0xFFD81B60), // Do
    Color(0xFFE64A19), // Do#
    Color(0xFFEF6C00), // Re
    Color(0xFFF9A825), // Re#
    Color(0xFF827717), // Mi
    Color(0xFF2E7D32), // Fa
    Color(0xFF00796B), // Fa#
    Color(0xFF00838F), // Sol
    Color(0xFF0277BD), // Sol#
    Color(0xFF3949AB), // La
    Color(0xFF8E24AA), // La#
    Color(0xFFC2185B)  // Si
)

private fun obtenerInfoNotaReal(
    frecuenciaHz: Double,
    duracionMs: Int,
    usarSolfeo: Boolean,
    esOscuro: Boolean,
    colorFallback: Color
): Triple<String, String, Color> {
    val simbolo = when {
        duracionMs in 1..165 -> "♬"
        duracionMs in 166..215 -> "♪"
        duracionMs in 216..275 -> "♩"
        duracionMs >= 276 -> "♫"
        else -> "♪"
    }
    if (frecuenciaHz <= 20.0) {
        return Triple(simbolo, "", colorFallback)
    }
    val midi = (69.0 + 12.0 * (ln(frecuenciaHz / 440.0) / ln(2.0))).roundToInt()
    val claseTono = ((midi % 12) + 12) % 12
    val nombre = if (usarSolfeo) NOMBRES_SOLFEO[claseTono] else NOMBRES_ANGLOSAJON[claseTono]
    val color = if (esOscuro) COLORES_NOTAS_OSCURO[claseTono] else COLORES_NOTAS_CLARO[claseTono]
    return Triple(simbolo, nombre, color)
}

/**
 * Notas musicales REALES flotantes (ej. "♫ Mi", "♩ Re♯", "♬ La") protegidas contra juego rápido:
 * - Muestra la figura musical real (según duración) y el nombre real de la nota (según Hz).
 * - Más grandes, coloridas y expresivas al fusionar fichas.
 * - Tope máximo de 4 notas simultáneas + enfriamiento de 240 ms + 4 carriles distribuidos.
 * - Brotan desde el borde superior del tablero hacia la píldora musical sin tapar fichas.
 */
@Composable
fun NotasMusicalesFlotantes(
    pulsoNota: Long,
    esFusion: Boolean,
    frecuenciaHz: Double,
    duracionMs: Int,
    modoVisual: ModoVisual,
    esOscuro: Boolean,
    modifier: Modifier = Modifier
) {
    val tokens = obtenerEstiloVisualApp(modoVisual, esOscuro)
    val particulas = remember { mutableStateListOf<ParticulaNotaMusical>() }
    var ultimoEmitidoMs by remember { mutableLongStateOf(0L) }
    var siguienteCarril by remember { mutableLongStateOf(0L) }

    val idioma = remember { Locale.getDefault().language.lowercase(Locale.ROOT) }
    val usarSolfeo = remember(idioma) {
        idioma in setOf("es", "fr", "it", "pt", "ru")
    }
    val carriles = remember { floatArrayOf(0.12f, 0.34f, 0.56f, 0.76f) }
    val inclinaciones = remember { floatArrayOf(-10f, 7f, -6f, 11f) }

    LaunchedEffect(pulsoNota) {
        if (pulsoNota <= 0L) return@LaunchedEffect
        val ahora = System.currentTimeMillis()
        // Protección 1: throttle de 240 ms para juego muy rápido
        if (ahora - ultimoEmitidoMs < 240L) return@LaunchedEffect
        ultimoEmitidoMs = ahora

        // Protección 2: máximo 4 notas simultáneas
        if (particulas.size >= 4) {
            particulas.removeAt(0)
        }

        // Protección 3: carriles horizontales alternados para evitar solapamiento
        val idxCarril = (siguienteCarril % carriles.size).toInt()
        siguienteCarril++

        val (simbolo, nombre, colorNotaReal) = obtenerInfoNotaReal(
            frecuenciaHz = frecuenciaHz,
            duracionMs = duracionMs,
            usarSolfeo = usarSolfeo,
            esOscuro = esOscuro,
            colorFallback = tokens.colorAcento
        )
        // En Blanco Puro / OLED respetamos el acento temático para mantener estética minimalista
        val colorFinal = if (modoVisual == ModoVisual.BlancoPuro) tokens.colorAcento else colorNotaReal

        // Notas más agudas suben un poco más arriba que las graves
        val factorAgudeza = ((frecuenciaHz - 220.0) / 700.0).coerceIn(0.0, 1.0).toFloat()
        val elevacionExtra = factorAgudeza * 18f
        val deriva = if (idxCarril % 2 == 0) -16f else 16f

        particulas.add(
            ParticulaNotaMusical(
                id = pulsoNota,
                simbolo = simbolo,
                nombreNota = nombre,
                colorNota = colorFinal,
                carrilX = carriles[idxCarril],
                derivaX = deriva,
                inclinacionGrados = inclinaciones[idxCarril],
                elevacionExtraPx = elevacionExtra,
                esFusion = esFusion
            )
        )
    }

    BoxWithConstraints(modifier = modifier.fillMaxWidth().height(68.dp)) {
        val anchoPx = constraints.maxWidth.toFloat()
        particulas.forEach { particula ->
            key(particula.id) {
                NotaFlotanteAnimada(
                    particula = particula,
                    anchoPx = anchoPx,
                    esOscuro = esOscuro,
                    onTerminar = { particulas.removeAll { it.id == particula.id } }
                )
            }
        }
    }
}

@Composable
private fun NotaFlotanteAnimada(
    particula: ParticulaNotaMusical,
    anchoPx: Float,
    esOscuro: Boolean,
    onTerminar: () -> Unit
) {
    val progreso = remember { Animatable(0f) }

    LaunchedEffect(particula.id) {
        progreso.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = if (particula.esFusion) 760 else 640, easing = LinearEasing)
        )
        onTerminar()
    }

    val p = progreso.value
    val alphaMax = if (particula.esFusion) 0.96f else 0.84f
    val alpha = when {
        p < 0.16f -> (p / 0.16f) * alphaMax
        else -> ((1f - p) / 0.84f).coerceIn(0f, 1f) * alphaMax
    }
    val escala = if (particula.esFusion) 0.95f + p * 0.28f else 0.90f + p * 0.20f
    val xPx = (anchoPx * particula.carrilX + particula.derivaX * p).roundToInt()
    val yPx = ((1f - p) * 38f - 8f - particula.elevacionExtraPx * p).roundToInt()
    val sombra = Shadow(
        color = if (esOscuro) Color.Black.copy(alpha = 0.78f) else Color.White.copy(alpha = 0.88f),
        offset = Offset(0f, 2f),
        blurRadius = if (particula.esFusion) 10f else 7f
    )

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        modifier = Modifier
            .offset { IntOffset(x = xPx, y = yPx) }
            .rotate(particula.inclinacionGrados * (0.4f + 0.6f * p))
            .scale(escala)
            .alpha(alpha)
    ) {
        Text(
            text = particula.simbolo,
            style = TextStyle(
                color = particula.colorNota,
                fontSize = if (particula.esFusion) 32.sp else 25.sp,
                fontWeight = FontWeight.ExtraBold,
                shadow = sombra
            )
        )
        if (particula.nombreNota.isNotEmpty()) {
            Text(
                text = particula.nombreNota,
                style = TextStyle(
                    color = particula.colorNota,
                    fontSize = if (particula.esFusion) 17.sp else 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                    shadow = sombra
                )
            )
        }
    }
}

/**
 * Tarjeta de descubrimiento musical (se muestra una sola vez tras los primeros 8 movimientos)
 * para revelar al jugador que sus movimientos están tocando obras clásicas reales.
 */
@Composable
fun DialogoDescubrimientoMusical(
    totalCatalogo: Int,
    modoVisual: ModoVisual,
    esOscuro: Boolean,
    onAdivinarAhora: () -> Unit,
    onEntendido: () -> Unit
) {
    val tokens = obtenerEstiloVisualApp(modoVisual, esOscuro)

    AlertDialog(
        onDismissRequest = onEntendido,
        icon = {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(tokens.colorAcento.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.MusicNote,
                    contentDescription = null,
                    tint = tokens.colorAcento,
                    modifier = Modifier.size(28.dp)
                )
            }
        },
        title = {
            Text(
                text = stringResource(R.string.music_discovery_title),
                fontWeight = FontWeight.Bold,
                fontFamily = tokens.fontFamily
            )
        },
        text = {
            Text(
                text = stringResource(R.string.music_discovery_message, totalCatalogo),
                style = MaterialTheme.typography.bodyMedium,
                fontFamily = tokens.fontFamily
            )
        },
        confirmButton = {
            Button(
                onClick = onAdivinarAhora,
                colors = ButtonDefaults.buttonColors(
                    containerColor = tokens.colorBotonDestacado,
                    contentColor = tokens.colorTextoBotonDestacado
                )
            ) {
                Text(
                    text = stringResource(R.string.music_discovery_action_guess),
                    fontWeight = FontWeight.Bold
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onEntendido) {
                Text(text = stringResource(R.string.music_discovery_action_got_it))
            }
        }
    )
}
