package com.buenhijogames.zzzz.presentacion.pantalla.componentes

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.buenhijogames.zzzz.R
import com.buenhijogames.zzzz.dominio.modelo.NivelDificultad

/**
 * Diálogo para seleccionar el nivel de dificultad al empezar una nueva partida.
 */
@Composable
fun DialogoSeleccionNivel(
    titulo: String,
    mensajeAdvertencia: String,
    textoCancelar: String,
    onNivelSeleccionado: (NivelDificultad) -> Unit,
    onCancelar: () -> Unit
) {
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
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = mensajeAdvertencia,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(16.dp))
                
                NivelDificultad.entries.forEach { nivel ->
                    TarjetaNivelDificultad(
                        nivel = nivel,
                        onClick = { onNivelSeleccionado(nivel) }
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
        Text(
            text = stringResource(descripcionId),
            color = contentColor.copy(alpha = 0.8f),
            fontSize = 12.sp,
            textAlign = TextAlign.Start
        )
    }
}
