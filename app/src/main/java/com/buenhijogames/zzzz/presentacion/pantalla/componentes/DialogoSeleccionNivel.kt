package com.buenhijogames.zzzz.presentacion.pantalla.componentes

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.size
import com.buenhijogames.zzzz.R
import com.buenhijogames.zzzz.dominio.caso_uso.ReglasJuego
import com.buenhijogames.zzzz.dominio.modelo.NivelDificultad

/**
 * Diálogo para seleccionar el tamaño del tablero, el ritmo (Normal o Contrarreloj)
 * y el nivel de dificultad al empezar una nueva partida.
 */
@Composable
fun DialogoSeleccionNivel(
    titulo: String,
    mensajeAdvertencia: String,
    textoCancelar: String,
    tamanoInicial: Int = ReglasJuego.TAMANO_TABLERO,
    modoContrarrelojInicial: Boolean = false,
    mostrarSelectorTamano: Boolean = true,
    recordsPorNivel: Map<Int, Long> = emptyMap(),
    onNivelSeleccionado: (NivelDificultad, Int, Boolean) -> Unit,
    onCancelar: () -> Unit
) {
    var tamanoSeleccionado by rememberSaveable(tamanoInicial) {
        mutableIntStateOf(tamanoInicial.coerceIn(3, 6))
    }
    var contrarrelojSeleccionado by rememberSaveable(modoContrarrelojInicial) {
        mutableStateOf(modoContrarrelojInicial)
    }

    AlertDialog(
        onDismissRequest = onCancelar,
        title = {
            Text(
                text = titulo,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = mensajeAdvertencia,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 14.sp
                )
                if (mostrarSelectorTamano) {
                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = stringResource(R.string.board_size_label),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ReglasJuego.TAMANOS_DISPONIBLES.forEach { tamano ->
                            FilterChip(
                                selected = tamano == tamanoSeleccionado,
                                onClick = { tamanoSeleccionado = tamano },
                                label = {
                                    Text(
                                        text = "${tamano}×${tamano}",
                                        fontSize = 12.sp,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = stringResource(R.string.game_pace_label),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = !contrarrelojSeleccionado,
                            onClick = { contrarrelojSeleccionado = false },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.SelfImprovement,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            label = {
                                Text(
                                    text = stringResource(R.string.pace_normal_label),
                                    fontSize = 12.sp,
                                    maxLines = 1
                                )
                            },
                            modifier = Modifier.weight(1f)
                        )
                        FilterChip(
                            selected = contrarrelojSeleccionado,
                            onClick = { contrarrelojSeleccionado = true },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Timer,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            label = {
                                Text(
                                    text = stringResource(R.string.pace_timed_label),
                                    fontSize = 12.sp,
                                    maxLines = 1
                                )
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (contrarrelojSeleccionado) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = stringResource(R.string.pace_timed_desc),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 11.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                
                NivelDificultad.entries.forEach { nivel ->
                    TarjetaNivelDificultad(
                        nivel = nivel,
                        recordNivel = if (mostrarSelectorTamano) (recordsPorNivel[nivel.id] ?: 0L) else 0L,
                        onClick = {
                            onNivelSeleccionado(
                                nivel,
                                tamanoSeleccionado,
                                if (mostrarSelectorTamano) contrarrelojSeleccionado else false
                            )
                        }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onCancelar) {
                Text(
                    text = textoCancelar,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp)
    )
}

@Composable
private fun TarjetaNivelDificultad(
    nivel: NivelDificultad,
    recordNivel: Long = 0L,
    onClick: () -> Unit
) {
    val tituloId = when (nivel) {
        NivelDificultad.NORMAL -> R.string.level_normal
        NivelDificultad.DIFICIL -> R.string.level_hard
        NivelDificultad.EXPERTO -> R.string.level_expert
        NivelDificultad.MAESTRO -> R.string.level_master
        NivelDificultad.IMPOSIBLE -> R.string.level_impossible
    }
    
    val descripcionId = when (nivel) {
        NivelDificultad.NORMAL -> R.string.level_normal_desc
        NivelDificultad.DIFICIL -> R.string.level_hard_desc
        NivelDificultad.EXPERTO -> R.string.level_expert_desc
        NivelDificultad.MAESTRO -> R.string.level_master_desc
        NivelDificultad.IMPOSIBLE -> R.string.level_impossible_desc
    }
    
    val backgroundColor = when (nivel) {
        NivelDificultad.NORMAL -> MaterialTheme.colorScheme.primaryContainer
        NivelDificultad.DIFICIL -> MaterialTheme.colorScheme.secondaryContainer
        NivelDificultad.EXPERTO -> MaterialTheme.colorScheme.tertiaryContainer
        NivelDificultad.MAESTRO -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f)
        NivelDificultad.IMPOSIBLE -> MaterialTheme.colorScheme.errorContainer
    }
    
    val contentColor = when (nivel) {
        NivelDificultad.NORMAL -> MaterialTheme.colorScheme.onPrimaryContainer
        NivelDificultad.DIFICIL -> MaterialTheme.colorScheme.onSecondaryContainer
        NivelDificultad.EXPERTO -> MaterialTheme.colorScheme.onTertiaryContainer
        NivelDificultad.MAESTRO -> MaterialTheme.colorScheme.onErrorContainer
        NivelDificultad.IMPOSIBLE -> MaterialTheme.colorScheme.onErrorContainer
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(backgroundColor)
            .clickable { onClick() }
            .padding(vertical = 12.dp, horizontal = 16.dp)
    ) {
        Text(
            text = "${stringResource(R.string.level_label)} ${stringResource(tituloId)}".uppercase(),
            color = contentColor,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp
        )
        Spacer(modifier = Modifier.height(4.dp))
        val descBase = stringResource(descripcionId)
        val descFinal = if (recordNivel > 0L) {
            val recFmt = java.text.NumberFormat.getNumberInstance().format(recordNivel)
            "$descBase • ${stringResource(R.string.high_score_label)}: $recFmt"
        } else {
            descBase
        }
        Text(
            text = descFinal,
            color = contentColor.copy(alpha = 0.85f),
            fontSize = 12.sp,
            textAlign = TextAlign.Start
        )
    }
}
