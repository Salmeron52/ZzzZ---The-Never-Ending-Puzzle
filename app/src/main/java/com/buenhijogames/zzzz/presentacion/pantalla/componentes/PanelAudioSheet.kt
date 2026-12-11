package com.buenhijogames.zzzz.presentacion.pantalla.componentes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Piano
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.buenhijogames.zzzz.R
import com.buenhijogames.zzzz.presentacion.util.MelodiaRelajante
import com.buenhijogames.zzzz.presentacion.util.MelodiasMovimiento
import kotlin.math.roundToInt

/**
 * Panel de control de audio con interruptores y sliders independientes para SFX y Música relajante.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PanelAudioSheet(
    sonidoHabilitado: Boolean,
    volumenSonido: Float,
    musicaHabilitada: Boolean,
    volumenMusica: Float,
    melodiaActual: MelodiaRelajante,
    melodiaMovimientoId: String = MelodiasMovimiento.ID_NINGUNA,
    onCambiarSonidoHabilitado: (Boolean) -> Unit,
    onCambiarVolumenSonido: (Float) -> Unit,
    onCambiarMusicaHabilitada: (Boolean) -> Unit,
    onCambiarVolumenMusica: (Float) -> Unit,
    onSeleccionarMelodia: (MelodiaRelajante) -> Unit,
    onSeleccionarMelodiaMovimiento: (String) -> Unit = {},
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
        ) {
            Text(
                text = stringResource(R.string.audio_settings_title),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(16.dp))

            // 1. Efectos de sonido (SFX)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = stringResource(R.string.sfx_label),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Switch(
                    checked = sonidoHabilitado,
                    onCheckedChange = onCambiarSonidoHabilitado
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Slider(
                    value = volumenSonido,
                    onValueChange = onCambiarVolumenSonido,
                    enabled = sonidoHabilitado,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "${(volumenSonido * 100).roundToInt()}%",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(12.dp))

            // 2. Música relajante de fondo
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.MusicNote,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = stringResource(R.string.music_label),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Switch(
                    checked = musicaHabilitada,
                    onCheckedChange = onCambiarMusicaHabilitada
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Slider(
                    value = volumenMusica,
                    onValueChange = onCambiarVolumenMusica,
                    enabled = musicaHabilitada,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "${(volumenMusica * 100).roundToInt()}%",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = stringResource(R.string.melody_selector_label),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(8.dp))

            // 4 melodías en 2 filas de 2 chips
            val melodias = MelodiaRelajante.entries
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                melodias.chunked(2).forEach { fila ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        fila.forEach { melodia ->
                            FilterChip(
                                selected = melodia == melodiaActual,
                                onClick = {
                                    onSeleccionarMelodia(melodia)
                                    if (!musicaHabilitada) {
                                        onCambiarMusicaHabilitada(true)
                                    }
                                },
                                label = {
                                    Text(
                                        text = stringResource(melodia.nombreRes),
                                        maxLines = 1
                                    )
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(12.dp))

            // 3. Melodía opcional en cada movimiento (27 melodías dominio público + Aleatorio)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Piano,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = stringResource(R.string.move_melody_label),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.move_melody_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(10.dp))

            // Opciones principales: Desactivado (por defecto) y Aleatorio
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = melodiaMovimientoId == MelodiasMovimiento.ID_NINGUNA,
                    onClick = { onSeleccionarMelodiaMovimiento(MelodiasMovimiento.ID_NINGUNA) },
                    label = { Text(text = stringResource(R.string.move_melody_off), maxLines = 1) },
                    modifier = Modifier.weight(1f)
                )
                FilterChip(
                    selected = melodiaMovimientoId == MelodiasMovimiento.ID_ALEATORIA,
                    onClick = {
                        onSeleccionarMelodiaMovimiento(MelodiasMovimiento.ID_ALEATORIA)
                        if (!sonidoHabilitado) onCambiarSonidoHabilitado(true)
                    },
                    label = { Text(text = stringResource(R.string.move_melody_random), maxLines = 1) },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Carrusel horizontal de las 27 canciones de dominio público
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(MelodiasMovimiento.canciones, key = { it.id }) { cancion ->
                    FilterChip(
                        selected = melodiaMovimientoId == cancion.id,
                        onClick = {
                            onSeleccionarMelodiaMovimiento(cancion.id)
                            if (!sonidoHabilitado) onCambiarSonidoHabilitado(true)
                        },
                        label = {
                            Text(
                                text = "${cancion.titulo} · ${cancion.origen}",
                                maxLines = 1
                            )
                        }
                    )
                }
            }
        }
    }
}
