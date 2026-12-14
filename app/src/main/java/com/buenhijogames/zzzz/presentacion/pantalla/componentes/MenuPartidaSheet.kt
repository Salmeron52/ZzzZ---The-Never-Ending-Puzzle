package com.buenhijogames.zzzz.presentacion.pantalla.componentes

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.buenhijogames.zzzz.R
import com.buenhijogames.zzzz.dominio.modelo.ModoVisual

/**
 * Hoja de opciones de partida que agrupa de forma clara y etiquetada las acciones
 * secundarias y de personalización para mantener la pantalla de juego limpia e intuitiva.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MenuPartidaSheet(
    modoVisual: ModoVisual,
    esOscuro: Boolean,
    sonidoHabilitado: Boolean,
    vista3DActiva: Boolean,
    onNuevaPartida: () -> Unit,
    onPartidasGuardadas: () -> Unit,
    onCompartir: () -> Unit,
    onAbrirCubo3D: () -> Unit,
    onAlternarVista3D: () -> Unit,
    onAbrirTemas: () -> Unit,
    onCambiarClaroOscuro: () -> Unit,
    onAbrirAudio: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val tokens = obtenerEstiloVisualApp(modoVisual, esOscuro)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = stringResource(R.string.game_menu_sheet_title),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                fontFamily = tokens.fontFamily,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(2.dp))

            // Bloque 1: Acciones de partida (cuadrícula 2x2 súper clara)
            Text(
                text = stringResource(R.string.game_menu_section_game),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                TarjetaAccionMenu(
                    icono = Icons.Default.Add,
                    titulo = stringResource(R.string.new_game_title),
                    destacado = true,
                    onClick = {
                        onDismiss()
                        onNuevaPartida()
                    },
                    modifier = Modifier.weight(1f)
                )
                TarjetaAccionMenu(
                    icono = Icons.AutoMirrored.Filled.List,
                    titulo = stringResource(R.string.saved_games_title),
                    destacado = false,
                    onClick = {
                        onDismiss()
                        onPartidasGuardadas()
                    },
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                TarjetaAccionMenu(
                    icono = Icons.Default.Share,
                    titulo = stringResource(R.string.share_button),
                    destacado = false,
                    onClick = {
                        onDismiss()
                        onCompartir()
                    },
                    modifier = Modifier.weight(1f)
                )
                TarjetaAccionMenu(
                    icono = Icons.Default.ViewInAr,
                    titulo = stringResource(R.string.cube_3d_open_desc),
                    destacado = false,
                    onClick = {
                        onDismiss()
                        onAbrirCubo3D()
                    },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(4.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            Spacer(modifier = Modifier.height(2.dp))

            // Bloque 2: Personalización y audio
            Text(
                text = stringResource(R.string.game_menu_section_customize),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            FilaOpcionMenu(
                icono = Icons.Default.Palette,
                titulo = stringResource(R.string.visual_mode_selector_title),
                subtitulo = modoVisual.id.replaceFirstChar { it.uppercase() },
                onClick = {
                    onDismiss()
                    onAbrirTemas()
                }
            )

            FilaOpcionMenu(
                icono = if (sonidoHabilitado) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                titulo = stringResource(R.string.audio_settings_title),
                subtitulo = stringResource(if (sonidoHabilitado) R.string.sound_on_desc else R.string.sound_off_desc),
                onClick = {
                    onDismiss()
                    onAbrirAudio()
                }
            )

            FilaOpcionMenu(
                icono = if (esOscuro) Icons.Default.LightMode else Icons.Default.DarkMode,
                titulo = stringResource(R.string.game_menu_appearance),
                subtitulo = stringResource(if (esOscuro) R.string.theme_dark_label else R.string.theme_light_label),
                onClick = onCambiarClaroOscuro
            )

            // Interruptor Vista 3D
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                    .clickable(onClick = onAlternarVista3D)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.ViewInAr,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.view_3d_toggle_title),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = stringResource(R.string.view_3d_toggle_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = vista3DActiva,
                    onCheckedChange = { onAlternarVista3D() }
                )
            }
        }
    }
}

@Composable
private fun TarjetaAccionMenu(
    icono: ImageVector,
    titulo: String,
    destacado: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val fondo = if (destacado) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
    }
    val contenido = if (destacado) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onSurface
    }
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(fondo)
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
                shape = RoundedCornerShape(14.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icono,
            contentDescription = null,
            tint = contenido,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = titulo,
            color = contenido,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 2
        )
    }
}

@Composable
private fun FilaOpcionMenu(
    icono: ImageVector,
    titulo: String,
    subtitulo: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icono,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = titulo,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitulo,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
