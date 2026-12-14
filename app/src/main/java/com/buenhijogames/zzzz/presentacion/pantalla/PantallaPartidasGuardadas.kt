package com.buenhijogames.zzzz.presentacion.pantalla

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.buenhijogames.zzzz.R
import com.buenhijogames.zzzz.dominio.caso_uso.ConversorLetras
import com.buenhijogames.zzzz.dominio.modelo.NivelDificultad
import com.buenhijogames.zzzz.dominio.repositorio.PartidaGuardada
import com.buenhijogames.zzzz.presentacion.pantalla.componentes.DialogoConfirmacion
import com.buenhijogames.zzzz.presentacion.viewmodel.PartidasGuardadasViewModel
import com.buenhijogames.zzzz.ui.theme.obtenerColorFicha
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Pantalla de partidas guardadas con diseño premium.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaPartidasGuardadas(
    onVolver: () -> Unit,
    onContinuarPartida: (Long) -> Unit,
    viewModel: PartidasGuardadasViewModel = hiltViewModel(),
    temaViewModel: com.buenhijogames.zzzz.presentacion.viewmodel.TemaViewModel = hiltViewModel()
) {
    val partidas by viewModel.partidas.collectAsState()
    val esOscuro by temaViewModel.esTemaOscuro.collectAsState()
    val modoVisual by temaViewModel.modoVisual.collectAsState()
    val tokens = com.buenhijogames.zzzz.presentacion.pantalla.componentes.obtenerEstiloVisualApp(modoVisual, esOscuro)
    val conversorLetras = remember { ConversorLetras() }
    
    // Guardar solo el ID con rememberSaveable para sobrevivir rotaciones y cambios de plegado
    var partidaAEliminarId by rememberSaveable { mutableStateOf<Long?>(null) }
    val partidaAEliminar = remember(partidas, partidaAEliminarId) {
        partidas.find { it.id == partidaAEliminarId }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.saved_games_title),
                        fontWeight = FontWeight.Bold,
                        fontFamily = tokens.fontFamily
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.back_desc),
                            tint = tokens.colorTextoPrincipal
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = tokens.colorTarjeta,
                    titleContentColor = tokens.colorTextoPrincipal
                )
            )
        }
    ) { paddingValues ->
        com.buenhijogames.zzzz.presentacion.pantalla.componentes.FondoTematicoPantalla(
            modoVisual = modoVisual,
            esOscuro = esOscuro,
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (partidas.isEmpty()) {
                // Estado vacío
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "🎮",
                            fontSize = 64.sp
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = stringResource(R.string.no_saved_games),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = stringResource(R.string.save_game_hint),
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                        )
                    }
                }
            } else {
                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val usarGrid = maxWidth >= 600.dp
                    if (usarGrid) {
                        LazyVerticalGrid(
                            columns = GridCells.Adaptive(minSize = 300.dp),
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            gridItems(partidas, key = { it.id }) { partida ->
                                TarjetaPartida(
                                    partida = partida,
                                    conversorLetras = conversorLetras,
                                    modoVisual = modoVisual,
                                    esOscuro = esOscuro,
                                    onClick = { onContinuarPartida(partida.id) },
                                    onEliminar = { partidaAEliminarId = partida.id },
                                    modifier = Modifier.animateContentSize()
                                )
                            }
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(partidas, key = { it.id }) { partida ->
                                val dismissState = rememberSwipeToDismissBoxState(
                                    confirmValueChange = { value ->
                                        if (value == SwipeToDismissBoxValue.EndToStart) {
                                            partidaAEliminarId = partida.id
                                        }
                                        false // Mantener tarjeta hasta confirmar en el diálogo
                                    }
                                )
                                SwipeToDismissBox(
                                    state = dismissState,
                                    enableDismissFromStartToEnd = false,
                                    backgroundContent = {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .clip(RoundedCornerShape(16.dp))
                                                .background(MaterialTheme.colorScheme.errorContainer)
                                                .padding(horizontal = 20.dp),
                                            contentAlignment = Alignment.CenterEnd
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Delete,
                                                contentDescription = stringResource(R.string.delete_game_desc),
                                                tint = MaterialTheme.colorScheme.onErrorContainer
                                            )
                                        }
                                    }
                                ) {
                                    TarjetaPartida(
                                        partida = partida,
                                        conversorLetras = conversorLetras,
                                        modoVisual = modoVisual,
                                        esOscuro = esOscuro,
                                        onClick = { onContinuarPartida(partida.id) },
                                        onEliminar = { partidaAEliminarId = partida.id },
                                        modifier = Modifier.animateContentSize()
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Diálogo de confirmación para eliminar
    partidaAEliminar?.let { partida ->
        DialogoConfirmacion(
            titulo = stringResource(R.string.delete_game_title),
            mensaje = stringResource(R.string.delete_game_confirmation),
            textoConfirmar = stringResource(R.string.delete),
            textoCancelar = stringResource(R.string.cancel),
            onConfirmar = {
                viewModel.eliminarPartida(partida.id)
                partidaAEliminarId = null
            },
            onCancelar = { partidaAEliminarId = null }
        )
    }
}

/**
 * Obtiene el nombre del nivel traducido.
 */
@Composable
private fun obtenerNombreNivel(nivelId: Int): String {
    val resId = when (nivelId) {
        1 -> R.string.level_normal
        2 -> R.string.level_hard
        3 -> R.string.level_expert
        4 -> R.string.level_master
        5 -> R.string.level_impossible
        else -> R.string.level_normal
    }
    return stringResource(resId)
}

/**
 * Tarjeta premium para mostrar una partida guardada.
 * Clickable para continuar la partida.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TarjetaPartida(
    partida: PartidaGuardada,
    conversorLetras: ConversorLetras,
    modoVisual: com.buenhijogames.zzzz.dominio.modelo.ModoVisual,
    esOscuro: Boolean,
    onClick: () -> Unit,
    onEliminar: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = com.buenhijogames.zzzz.presentacion.pantalla.componentes.obtenerEstiloVisualApp(modoVisual, esOscuro)
    val formato = SimpleDateFormat("dd MMM yyyy - HH:mm", Locale.getDefault())
    val fechaFormateada = formato.format(Date(partida.fechaModificacion))
    val letraMaxima = conversorLetras.obtenerEtiqueta(partida.fichaMaxima)
    val nombreNivel = obtenerNombreNivel(partida.nivelId)
    val tamano = partida.tablero.size.coerceIn(3, 6)
    val puntuacionFormateada = java.text.NumberFormat.getNumberInstance().format(partida.puntuacion)
    val textoTiempo = "%d:%02d".format(
        (partida.tiempoRestanteSegundos.coerceAtLeast(0)) / 60,
        (partida.tiempoRestanteSegundos.coerceAtLeast(0)) % 60
    )
    val textoExperiencia = stringResource(
        if (partida.esModoModerno) R.string.experience_mode_modern else R.string.experience_mode_traditional
    )
    val textoRitmo = when {
        partida.modoContrarreloj -> "${stringResource(R.string.pace_timed_label)} $textoTiempo"
        partida.esRetoDiario -> stringResource(R.string.daily_challenge_button)
        else -> stringResource(R.string.pace_normal_label)
    }

    com.buenhijogames.zzzz.presentacion.pantalla.componentes.TarjetaTematicaZzzZ(
        modoVisual = modoVisual,
        esOscuro = esOscuro,
        onClick = onClick,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Indicador de letra máxima renderizado con el modo visual activo
            com.buenhijogames.zzzz.presentacion.pantalla.componentes.RenderizadorFicha(
                ficha = com.buenhijogames.zzzz.dominio.modelo.Ficha(id = partida.id, valor = partida.fichaMaxima),
                etiqueta = letraMaxima,
                modoVisual = modoVisual,
                esOscuro = esOscuro,
                tamanoFuente = if (letraMaxima.length > 2) 14.sp else 20.sp,
                modifier = Modifier.size(60.dp)
            )

            Spacer(modifier = Modifier.width(14.dp))

            // Información completa de la partida
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = partida.nombre,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    fontFamily = tokens.fontFamily,
                    color = tokens.colorTextoPrincipal
                )
                Spacer(modifier = Modifier.height(3.dp))
                Row {
                    Text(
                        text = stringResource(R.string.points_label),
                        style = MaterialTheme.typography.bodySmall,
                        fontFamily = tokens.fontFamily,
                        color = tokens.colorTextoSecundario
                    )
                    Text(
                        text = puntuacionFormateada,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        fontFamily = tokens.fontFamily,
                        color = tokens.colorAcento
                    )
                }
                Text(
                    text = fechaFormateada,
                    style = MaterialTheme.typography.bodySmall,
                    fontFamily = tokens.fontFamily,
                    color = tokens.colorTextoSecundario.copy(alpha = 0.78f)
                )
                Spacer(modifier = Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    // Chip 1: Nivel y Tamaño (ej. "Nivel 1 • 4×4")
                    Text(
                        text = "${stringResource(R.string.level_label)} $nombreNivel • ${tamano}×${tamano}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = tokens.fontFamily,
                        color = tokens.colorTextoPrincipal,
                        modifier = Modifier
                            .background(
                                tokens.colorAcento.copy(alpha = 0.18f),
                                RoundedCornerShape(6.dp)
                            )
                            .padding(horizontal = 7.dp, vertical = 3.dp)
                    )

                    // Chip 2: Ritmo / Modalidad (solo relevante en Modo Moderno)
                    if (partida.esModoModerno) {
                        val fondoRitmo = when {
                            partida.modoContrarreloj -> androidx.compose.ui.graphics.Color(0xFFFFB300).copy(alpha = if (esOscuro) 0.28f else 0.22f)
                            partida.esRetoDiario -> tokens.colorAcento.copy(alpha = 0.28f)
                            else -> tokens.colorBorde.copy(alpha = 0.22f)
                        }
                        val colorTextoRitmo = when {
                            partida.modoContrarreloj -> if (esOscuro) androidx.compose.ui.graphics.Color(0xFFFFE082) else androidx.compose.ui.graphics.Color(0xFF7A4B00)
                            else -> tokens.colorTextoPrincipal
                        }
                        Text(
                            text = textoRitmo,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            fontFamily = tokens.fontFamily,
                            color = colorTextoRitmo,
                            modifier = Modifier
                                .background(fondoRitmo, RoundedCornerShape(6.dp))
                                .padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }

                    // Chip 3: Experiencia (Moderno / Tradicional)
                    Text(
                        text = textoExperiencia,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Medium,
                        fontFamily = tokens.fontFamily,
                        color = tokens.colorTextoSecundario,
                        modifier = Modifier
                            .background(
                                tokens.colorBorde.copy(alpha = 0.16f),
                                RoundedCornerShape(6.dp)
                            )
                            .padding(horizontal = 7.dp, vertical = 3.dp)
                    )
                }
            }

            IconButton(
                onClick = onEliminar,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.errorContainer)
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = stringResource(R.string.delete_game_desc),
                    tint = MaterialTheme.colorScheme.onErrorContainer
                )
            }
        }
    }
}

