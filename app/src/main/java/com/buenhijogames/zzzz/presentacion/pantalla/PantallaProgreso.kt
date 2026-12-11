package com.buenhijogames.zzzz.presentacion.pantalla

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.buenhijogames.zzzz.R
import com.buenhijogames.zzzz.dominio.caso_uso.ConversorLetras
import com.buenhijogames.zzzz.dominio.caso_uso.DetectorHitos
import com.buenhijogames.zzzz.dominio.modelo.Ficha
import com.buenhijogames.zzzz.presentacion.pantalla.componentes.BotonTematicoZzzZ
import com.buenhijogames.zzzz.presentacion.pantalla.componentes.FondoTematicoPantalla
import com.buenhijogames.zzzz.presentacion.pantalla.componentes.RenderizadorFicha
import com.buenhijogames.zzzz.presentacion.pantalla.componentes.TarjetaTematicaZzzZ
import com.buenhijogames.zzzz.presentacion.pantalla.componentes.obtenerEstiloVisualApp
import com.buenhijogames.zzzz.presentacion.viewmodel.TemaViewModel
import java.text.NumberFormat

/**
 * Pantalla de Álbum de Letras y Estadísticas personales, totalmente adaptada al modo visual activo.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaProgreso(
    onVolver: () -> Unit,
    temaViewModel: TemaViewModel = hiltViewModel()
) {
    val esOscuro by temaViewModel.esTemaOscuro.collectAsState()
    val modoVisual by temaViewModel.modoVisual.collectAsState()
    val estadisticas by temaViewModel.estadisticas.collectAsState()
    val recordsPorNivel by temaViewModel.recordsPorNivel.collectAsState()
    val melodiasDescubiertas by temaViewModel.melodiasDescubiertas.collectAsState()
    val context = androidx.compose.ui.platform.LocalContext.current
    val tokens = obtenerEstiloVisualApp(modoVisual, esOscuro)
    val conversor = remember { ConversorLetras() }

    var pestanaActual by rememberSaveable { mutableIntStateOf(0) } // 0 = Colección, 1 = Estadísticas

    // Lista de colección: A..Z (1..26) + hitos épicos (AA, AZ, ZA, AAA, AAZ, AZA, ZAA, AAAA, ZzzZ)
    val valoresColeccion = remember {
        (1..26).toList() + listOf(27, 52, 677, 703, 728, 1353, 17603, 18279, DetectorHitos.VALOR_ZZZZ)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.progress_screen_title),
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
        FondoTematicoPantalla(
            modoVisual = modoVisual,
            esOscuro = esOscuro,
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 820.dp)
                    .align(Alignment.TopCenter)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Selector de pestaña tematizado
                TarjetaTematicaZzzZ(
                    modoVisual = modoVisual,
                    esOscuro = esOscuro,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        BotonTematicoZzzZ(
                            modoVisual = modoVisual,
                            esOscuro = esOscuro,
                            destacado = pestanaActual == 0,
                            colorFondoOverride = if (pestanaActual == 0) tokens.colorBotonDestacado else Color.Transparent,
                            colorTextoOverride = if (pestanaActual == 0) tokens.colorTextoBotonDestacado else tokens.colorTextoSecundario,
                            onClick = { pestanaActual = 0 },
                            modifier = Modifier
                                .weight(1f)
                                .height(42.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.collection_tab),
                                fontWeight = if (pestanaActual == 0) FontWeight.Bold else FontWeight.Medium,
                                fontFamily = tokens.fontFamily,
                                maxLines = 1
                            )
                        }
                        BotonTematicoZzzZ(
                            modoVisual = modoVisual,
                            esOscuro = esOscuro,
                            destacado = pestanaActual == 1,
                            colorFondoOverride = if (pestanaActual == 1) tokens.colorBotonDestacado else Color.Transparent,
                            colorTextoOverride = if (pestanaActual == 1) tokens.colorTextoBotonDestacado else tokens.colorTextoSecundario,
                            onClick = { pestanaActual = 1 },
                            modifier = Modifier
                                .weight(1f)
                                .height(42.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.stats_tab),
                                fontWeight = if (pestanaActual == 1) FontWeight.Bold else FontWeight.Medium,
                                fontFamily = tokens.fontFamily,
                                maxLines = 1
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                if (pestanaActual == 0) {
                    val desbloqueadas = valoresColeccion.count { it <= estadisticas.fichaMaximaHistorica }
                    Text(
                        text = "$desbloqueadas / ${valoresColeccion.size}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        fontFamily = tokens.fontFamily,
                        color = tokens.colorAcento
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 76.dp),
                        contentPadding = PaddingValues(bottom = 24.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(valoresColeccion, key = { it }) { valor ->
                            val descubierta = valor <= estadisticas.fichaMaximaHistorica
                            val etiqueta = conversor.obtenerEtiqueta(valor)
                            if (descubierta) {
                                RenderizadorFicha(
                                    ficha = Ficha(id = valor.toLong(), valor = valor),
                                    etiqueta = etiqueta,
                                    modoVisual = modoVisual,
                                    esOscuro = esOscuro,
                                    tamanoFuente = when {
                                        etiqueta.length <= 1 -> 24.sp
                                        etiqueta.length == 2 -> 18.sp
                                        else -> 14.sp
                                    },
                                    modifier = Modifier.size(76.dp)
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(76.dp)
                                        .padding(4.dp)
                                        .clip(RoundedCornerShape(tokens.radioEsquina))
                                        .background(tokens.colorTarjeta.copy(alpha = 0.45f))
                                        .alpha(0.55f),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Icon(
                                            imageVector = Icons.Default.Lock,
                                            contentDescription = null,
                                            tint = tokens.colorTextoSecundario,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = etiqueta,
                                            fontSize = 11.sp,
                                            fontFamily = tokens.fontFamily,
                                            color = tokens.colorTextoSecundario
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
                    val fmt = NumberFormat.getNumberInstance()
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Resumen principal
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            TarjetaDatoEstadistica(
                                titulo = stringResource(R.string.stats_games_played),
                                valor = fmt.format(estadisticas.partidasJugadas),
                                modoVisual = modoVisual,
                                esOscuro = esOscuro,
                                modifier = Modifier.weight(1f)
                            )
                            TarjetaDatoEstadistica(
                                titulo = stringResource(R.string.stats_total_merges),
                                valor = fmt.format(estadisticas.totalFusiones),
                                modoVisual = modoVisual,
                                esOscuro = esOscuro,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            TarjetaDatoEstadistica(
                                titulo = stringResource(R.string.stats_streak_days),
                                valor = "${estadisticas.rachaDias}",
                                modoVisual = modoVisual,
                                esOscuro = esOscuro,
                                modifier = Modifier.weight(1f)
                            )
                            TarjetaDatoEstadistica(
                                titulo = stringResource(R.string.best_tile_label),
                                valor = conversor.obtenerEtiqueta(estadisticas.fichaMaximaHistorica),
                                modoVisual = modoVisual,
                                esOscuro = esOscuro,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        // Colección de melodías descubiertas (X / 400)
                        val totalMelodias = com.buenhijogames.zzzz.presentacion.util.MelodiasMovimiento.canciones.size
                        val descubiertasCount = melodiasDescubiertas.size
                        val progresoMelodias = if (totalMelodias > 0) {
                            (descubiertasCount.toFloat() / totalMelodias.toFloat()).coerceIn(0f, 1f)
                        } else 0f
                        TarjetaTematicaZzzZ(
                            modoVisual = modoVisual,
                            esOscuro = esOscuro,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = stringResource(R.string.stats_melodies_discovered),
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = tokens.fontFamily,
                                        color = tokens.colorAcento
                                    )
                                    Text(
                                        text = "♪ $descubiertasCount / $totalMelodias",
                                        fontWeight = FontWeight.ExtraBold,
                                        fontFamily = tokens.fontFamily,
                                        color = tokens.colorTextoPrincipal
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(tokens.colorTextoSecundario.copy(alpha = 0.18f))
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(progresoMelodias)
                                            .height(6.dp)
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(tokens.colorAcento)
                                    )
                                }
                                if (descubiertasCount > 0) {
                                    val muestras = melodiasDescubiertas
                                        .mapNotNull { com.buenhijogames.zzzz.presentacion.util.MelodiasMovimiento.buscarPorId(it) }
                                        .take(6)
                                        .joinToString(" · ") { it.obtenerTituloLocalizado(context) }
                                    if (muestras.isNotBlank()) {
                                        Text(
                                            text = muestras,
                                            fontSize = 12.sp,
                                            fontFamily = tokens.fontFamily,
                                            color = tokens.colorTextoSecundario
                                        )
                                    }
                                } else {
                                    Text(
                                        text = stringResource(R.string.stats_melodies_empty_hint),
                                        fontSize = 12.sp,
                                        fontFamily = tokens.fontFamily,
                                        color = tokens.colorTextoSecundario
                                    )
                                }
                            }
                        }

                        // Mejor ficha por tamaño de tablero
                        TarjetaTematicaZzzZ(
                            modoVisual = modoVisual,
                            esOscuro = esOscuro,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.board_size_label),
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = tokens.fontFamily,
                                    color = tokens.colorAcento
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceEvenly
                                ) {
                                    (3..6).forEach { tamano ->
                                        val mejor = estadisticas.mejorFichaPorTamano[tamano] ?: 0
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(
                                                text = "${tamano}×${tamano}",
                                                fontSize = 12.sp,
                                                fontFamily = tokens.fontFamily,
                                                color = tokens.colorTextoSecundario
                                            )
                                            Text(
                                                text = if (mejor > 0) conversor.obtenerEtiqueta(mejor) else "—",
                                                fontSize = 20.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontFamily = tokens.fontFamily,
                                                color = tokens.colorTextoPrincipal
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Récords por nivel
                        TarjetaTematicaZzzZ(
                            modoVisual = modoVisual,
                            esOscuro = esOscuro,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.high_score_label),
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = tokens.fontFamily,
                                    color = tokens.colorAcento
                                )
                                (1..5).forEach { nivelId ->
                                    val rec = recordsPorNivel[nivelId] ?: 0L
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "${stringResource(R.string.level_label)} $nivelId",
                                            fontFamily = tokens.fontFamily,
                                            color = tokens.colorTextoSecundario
                                        )
                                        Text(
                                            text = fmt.format(rec),
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = tokens.fontFamily,
                                            color = tokens.colorTextoPrincipal
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun TarjetaDatoEstadistica(
    titulo: String,
    valor: String,
    modoVisual: com.buenhijogames.zzzz.dominio.modelo.ModoVisual,
    esOscuro: Boolean,
    modifier: Modifier = Modifier
) {
    val tokens = obtenerEstiloVisualApp(modoVisual, esOscuro)
    TarjetaTematicaZzzZ(
        modoVisual = modoVisual,
        esOscuro = esOscuro,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = valor,
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold,
                fontFamily = tokens.fontFamily,
                color = tokens.colorAcento,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = titulo,
                fontSize = 12.sp,
                fontFamily = tokens.fontFamily,
                color = tokens.colorTextoSecundario,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
        }
    }
}
