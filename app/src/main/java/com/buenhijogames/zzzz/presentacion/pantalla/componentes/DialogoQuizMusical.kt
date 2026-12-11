package com.buenhijogames.zzzz.presentacion.pantalla.componentes

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.buenhijogames.zzzz.R
import com.buenhijogames.zzzz.presentacion.util.CancionDominioPublico
import com.buenhijogames.zzzz.presentacion.util.MelodiasMovimiento

/**
 * Mini-quiz musical 100% opcional ("¿Qué melodía está sonando?") sin puntos, solo por placer cultural.
 */
@Composable
fun DialogoQuizMusical(
    cancionActual: CancionDominioPublico,
    melodiasAdivinadas: Int,
    totalCatalogo: Int = MelodiasMovimiento.canciones.size,
    onAcierto: () -> Unit,
    onSiguienteMelodia: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val opciones = remember(cancionActual.id) {
        MelodiasMovimiento.obtenerOpcionesQuiz(cancionActual)
    }
    var elegidaId by remember(cancionActual.id) { mutableStateOf<String?>(null) }
    val yaRespondio = elegidaId != null
    val acerto = elegidaId == cancionActual.id

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Default.MusicNote,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(30.dp)
            )
        },
        title = {
            Text(
                text = stringResource(R.string.quiz_music_title),
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.quiz_music_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(2.dp))

                opciones.forEach { opcion ->
                    val esCorrecta = opcion.id == cancionActual.id
                    val esElegida = opcion.id == elegidaId

                    val colorFondo = when {
                        !yaRespondio -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                        esCorrecta -> Color(0xFF2E7D32).copy(alpha = 0.22f)
                        esElegida -> Color(0xFFC62828).copy(alpha = 0.20f)
                        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.20f)
                    }
                    val colorBorde = when {
                        !yaRespondio -> MaterialTheme.colorScheme.outlineVariant
                        esCorrecta -> Color(0xFF43A047)
                        esElegida -> Color(0xFFE53935)
                        else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                    }

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = !yaRespondio) {
                                elegidaId = opcion.id
                                if (opcion.id == cancionActual.id) {
                                    onAcierto()
                                }
                            },
                        shape = RoundedCornerShape(12.dp),
                        color = colorFondo,
                        border = BorderStroke(1.2.dp, colorBorde)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = opcion.obtenerTituloLocalizado(context),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = opcion.obtenerOrigenLocalizado(context),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1
                                )
                            }
                            if (yaRespondio && esCorrecta) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = Color(0xFF43A047),
                                    modifier = Modifier.size(20.dp)
                                )
                            } else if (yaRespondio && esElegida) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = null,
                                    tint = Color(0xFFE53935),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }

                if (yaRespondio) {
                    Spacer(modifier = Modifier.height(4.dp))
                    val tituloLocal = cancionActual.obtenerTituloLocalizado(context)
                    val origenLocal = cancionActual.obtenerOrigenLocalizado(context)
                    Text(
                        text = if (acerto) {
                            stringResource(R.string.quiz_music_correct, tituloLocal, origenLocal)
                        } else {
                            stringResource(R.string.quiz_music_wrong, tituloLocal, origenLocal)
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (acerto) Color(0xFF43A047) else MaterialTheme.colorScheme.primary
                    )
                }

                if (totalCatalogo > 0) {
                    Text(
                        text = stringResource(R.string.quiz_music_collection_progress, melodiasAdivinadas, totalCatalogo),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        confirmButton = {
            if (yaRespondio) {
                TextButton(
                    onClick = {
                        onSiguienteMelodia()
                        onDismiss()
                    }
                ) {
                    Text(
                        text = stringResource(R.string.quiz_music_next_melody),
                        fontWeight = FontWeight.Bold
                    )
                }
            } else {
                TextButton(onClick = onDismiss) {
                    Text(stringResource(R.string.close))
                }
            }
        },
        dismissButton = if (yaRespondio) {
            {
                TextButton(onClick = onDismiss) {
                    Text(stringResource(R.string.quiz_music_keep_playing))
                }
            }
        } else {
            null
        }
    )
}
