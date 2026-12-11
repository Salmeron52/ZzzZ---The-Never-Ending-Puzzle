package com.buenhijogames.zzzz.presentacion.pantalla.componentes

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Piano
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.buenhijogames.zzzz.R
import com.buenhijogames.zzzz.presentacion.util.CancionDominioPublico
import com.buenhijogames.zzzz.presentacion.util.CategoriaMelodia
import com.buenhijogames.zzzz.presentacion.util.MelodiaRelajante
import com.buenhijogames.zzzz.presentacion.util.MelodiasMovimiento
import kotlinx.coroutines.launch
import java.text.Collator
import java.text.Normalizer
import java.util.Locale
import kotlin.math.roundToInt

/**
 * Panel de control de audio organizado en 2 pestañas estratégicas:
 * 1) Volumen y Música (SFX, volúmenes, música relajante y acceso rápido a la melodía activa)
 * 2) Melodías al mover (36 obras filtrables por categoría: Todas, Clásica, Asia, Mundo)
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PanelAudioSheet(
    sonidoHabilitado: Boolean,
    volumenSonido: Float,
    musicaHabilitada: Boolean,
    volumenMusica: Float,
    melodiaActual: MelodiaRelajante,
    melodiaMovimientoId: String = MelodiasMovimiento.ID_DEFECTO,
    melodiasDescubiertas: Set<String> = emptySet(),
    onCambiarSonidoHabilitado: (Boolean) -> Unit,
    onCambiarVolumenSonido: (Float) -> Unit,
    onCambiarMusicaHabilitada: (Boolean) -> Unit,
    onCambiarVolumenMusica: (Float) -> Unit,
    onSeleccionarMelodia: (MelodiaRelajante) -> Unit,
    onSeleccionarMelodiaMovimiento: (String) -> Unit = {},
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val context = LocalContext.current
    var pestanaActiva by rememberSaveable { mutableIntStateOf(0) }
    var filtroCategoria by rememberSaveable { mutableIntStateOf(0) } // 0=Todas, 1=Clásica, 2=Asia, 3=Mundo, 4=Descubiertas
    var modoOrden by rememberSaveable { mutableIntStateOf(0) } // 0=Por autor, 1=A-Z, 2=Catálogo
    var textoBusqueda by rememberSaveable { mutableStateOf("") }
    var autorExpandido by rememberSaveable { mutableStateOf<String?>(null) }
    val listaState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    val nombreMelodiaActiva = when (melodiaMovimientoId) {
        MelodiasMovimiento.ID_NINGUNA -> stringResource(R.string.move_melody_off)
        MelodiasMovimiento.ID_SECUENCIA -> stringResource(R.string.move_melody_sequence)
        MelodiasMovimiento.ID_ALEATORIA -> stringResource(R.string.move_melody_random)
        else -> MelodiasMovimiento.buscarPorId(melodiaMovimientoId)?.let {
            "${it.obtenerTituloLocalizado(context)} · ${it.obtenerOrigenLocalizado(context)}"
        } ?: stringResource(R.string.move_melody_off)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
        ) {
            Text(
                text = stringResource(R.string.audio_settings_title),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(10.dp))

            TabRow(
                selectedTabIndex = pestanaActiva,
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                Tab(
                    selected = pestanaActiva == 0,
                    onClick = { pestanaActiva = 0 },
                    text = {
                        Text(
                            text = stringResource(R.string.audio_tab_controls),
                            fontWeight = if (pestanaActiva == 0) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1
                        )
                    }
                )
                Tab(
                    selected = pestanaActiva == 1,
                    onClick = { pestanaActiva = 1 },
                    text = {
                        Text(
                            text = "${stringResource(R.string.audio_tab_melodies)} (${MelodiasMovimiento.canciones.size})",
                            fontWeight = if (pestanaActiva == 1) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1
                        )
                    }
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (pestanaActiva == 0) {
                // PESTAÑA 1: Controles de volumen, música relajante y acceso rápido a melodía al mover
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                ) {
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

                    Spacer(modifier = Modifier.height(6.dp))

                    // Acceso directo a la pestaña de Melodías al mover
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { pestanaActiva = 1 },
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Piano,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = stringResource(R.string.move_melody_label),
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = nombreMelodiaActiva,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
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

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = stringResource(R.string.melody_selector_label),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.SemiBold
                    )

                    Spacer(modifier = Modifier.height(8.dp))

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
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                // PESTAÑA 2: Explorador rápido de las 36 melodías con filtros por categoría
                Text(
                    text = stringResource(R.string.move_melody_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Controles principales: Aleatorio (por defecto), Secuencia y Desactivado
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = melodiaMovimientoId == MelodiasMovimiento.ID_ALEATORIA,
                        onClick = {
                            onSeleccionarMelodiaMovimiento(MelodiasMovimiento.ID_ALEATORIA)
                            if (!sonidoHabilitado) onCambiarSonidoHabilitado(true)
                        },
                        label = {
                            Text(
                                text = stringResource(R.string.move_melody_random),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = melodiaMovimientoId == MelodiasMovimiento.ID_SECUENCIA,
                        onClick = {
                            onSeleccionarMelodiaMovimiento(MelodiasMovimiento.ID_SECUENCIA)
                            if (!sonidoHabilitado) onCambiarSonidoHabilitado(true)
                        },
                        label = {
                            Text(
                                text = stringResource(R.string.move_melody_sequence),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = melodiaMovimientoId == MelodiasMovimiento.ID_NINGUNA,
                        onClick = { onSeleccionarMelodiaMovimiento(MelodiasMovimiento.ID_NINGUNA) },
                        label = {
                            Text(
                                text = stringResource(R.string.move_melody_off),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Buscador instantáneo multiidioma (sin distinguir tildes ni mayúsculas)
                OutlinedTextField(
                    value = textoBusqueda,
                    onValueChange = { textoBusqueda = it },
                    placeholder = {
                        Text(
                            text = stringResource(R.string.search_melody_hint),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    trailingIcon = if (textoBusqueda.isNotEmpty()) {
                        {
                            IconButton(onClick = { textoBusqueda = "" }) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    } else null,
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(6.dp))

                // Filtros por categoría (Todas / Clásica / Asia / Mundo / Descubiertas)
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val categorias = listOf(
                        0 to R.string.melody_cat_all,
                        1 to R.string.melody_cat_classical,
                        2 to R.string.melody_cat_asia,
                        3 to R.string.melody_cat_world,
                        4 to R.string.melody_cat_discovered
                    )
                    items(categorias) { (idx, strRes) ->
                        val etiqueta = if (idx == 4) {
                            "${stringResource(strRes)} (${melodiasDescubiertas.size})"
                        } else {
                            stringResource(strRes)
                        }
                        FilterChip(
                            selected = filtroCategoria == idx,
                            onClick = {
                                filtroCategoria = idx
                                autorExpandido = null
                            },
                            label = { Text(text = etiqueta, maxLines = 1) }
                        )
                    }
                }

                // Selector de vista / ordenación (Por autor | A–Z | Catálogo)
                val qNormalizada = remember(textoBusqueda) { normalizarBusqueda(textoBusqueda) }
                if (qNormalizada.isEmpty()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val modos = listOf(
                            0 to R.string.melody_sort_author,
                            1 to R.string.melody_sort_az,
                            2 to R.string.melody_sort_catalog
                        )
                        modos.forEach { (idx, strRes) ->
                            FilterChip(
                                selected = modoOrden == idx,
                                onClick = {
                                    modoOrden = idx
                                    scope.launch { listaState.scrollToItem(0) }
                                },
                                label = {
                                    Text(
                                        text = stringResource(strRes),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                val collator = remember {
                    Collator.getInstance(Locale.getDefault()).apply { strength = Collator.PRIMARY }
                }

                val baseFiltrada = remember(filtroCategoria, melodiasDescubiertas, MelodiasMovimiento.canciones.size) {
                    when (filtroCategoria) {
                        1 -> MelodiasMovimiento.canciones.filter { it.categoria == CategoriaMelodia.CLASICA }
                        2 -> MelodiasMovimiento.canciones.filter { it.categoria == CategoriaMelodia.ASIA }
                        3 -> MelodiasMovimiento.canciones.filter { it.categoria == CategoriaMelodia.MUNDO }
                        4 -> MelodiasMovimiento.canciones.filter { it.id in melodiasDescubiertas }
                        else -> MelodiasMovimiento.canciones
                    }
                }

                val listaFiltrada = remember(baseFiltrada, qNormalizada, modoOrden) {
                    val coincidencias = if (qNormalizada.isEmpty()) {
                        baseFiltrada
                    } else {
                        baseFiltrada.filter { c ->
                            normalizarBusqueda(c.obtenerTituloLocalizado(context)).contains(qNormalizada) ||
                                normalizarBusqueda(c.obtenerOrigenLocalizado(context)).contains(qNormalizada) ||
                                normalizarBusqueda(c.titulo).contains(qNormalizada) ||
                                normalizarBusqueda(c.origen).contains(qNormalizada)
                        }
                    }
                    when {
                        qNormalizada.isNotEmpty() || modoOrden == 1 ->
                            coincidencias.sortedWith { a, b ->
                                collator.compare(a.obtenerTituloLocalizado(context), b.obtenerTituloLocalizado(context))
                            }
                        else -> coincidencias
                    }
                }

                // Contador discreto de resultados
                if (qNormalizada.isNotEmpty()) {
                    Text(
                        text = stringResource(
                            R.string.search_melody_results_count,
                            listaFiltrada.size,
                            MelodiasMovimiento.canciones.size
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                }

                // Barra de salto rápido A–Z cuando el usuario elige orden alfabético (sin búsqueda activa)
                val gruposPorAutor = remember(listaFiltrada, modoOrden, qNormalizada) {
                    if (modoOrden == 0 && qNormalizada.isEmpty()) {
                        listaFiltrada
                            .groupBy { it.obtenerOrigenLocalizado(context) }
                            .entries
                            .sortedWith(
                                compareByDescending<Map.Entry<String, List<CancionDominioPublico>>> { it.value.size }
                                    .thenComparator { a, b -> collator.compare(a.key, b.key) }
                            )
                    } else emptyList()
                }

                val indicesIniciales = remember(listaFiltrada, modoOrden, qNormalizada) {
                    if (modoOrden == 1 && qNormalizada.isEmpty()) {
                        val mapa = linkedMapOf<String, Int>()
                        listaFiltrada.forEachIndexed { index, cancion ->
                            val inicial = extraerInicial(cancion.obtenerTituloLocalizado(context))
                            if (inicial !in mapa) mapa[inicial] = index
                        }
                        mapa.entries.toList()
                    } else emptyList()
                }

                if (indicesIniciales.size > 4) {
                    LazyRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        items(indicesIniciales, key = { it.key }) { (letra, idx) ->
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f),
                                modifier = Modifier.clickable {
                                    scope.launch { listaState.animateScrollToItem(idx) }
                                }
                            ) {
                                Text(
                                    text = letra,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }

                LazyColumn(
                    state = listaState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 220.dp, max = 340.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    contentPadding = PaddingValues(vertical = 4.dp)
                ) {
                    if (modoOrden == 0 && qNormalizada.isEmpty()) {
                        // Vista agrupada por compositor / origen (acordeón limpio: ~80 grupos en lugar de 400+ filas)
                        gruposPorAutor.forEach { (autor, obras) ->
                            val expandido = autorExpandido == autor || obras.any { it.id == melodiaMovimientoId }
                            item(key = "autor_$autor") {
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            autorExpandido = if (autorExpandido == autor) null else autor
                                        },
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (expandido) {
                                        MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
                                    } else {
                                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                                    }
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 14.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "$autor (${obras.size})",
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Icon(
                                            imageVector = if (expandido) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                            if (expandido) {
                                items(obras, key = { it.id }) { cancion ->
                                    FilaMelodiaSeleccionable(
                                        cancion = cancion,
                                        seleccionada = melodiaMovimientoId == cancion.id,
                                        descubierta = cancion.id in melodiasDescubiertas,
                                        onSeleccionar = {
                                            onSeleccionarMelodiaMovimiento(cancion.id)
                                            if (!sonidoHabilitado) onCambiarSonidoHabilitado(true)
                                        },
                                        modifier = Modifier.padding(start = 12.dp)
                                    )
                                }
                            }
                        }
                    } else {
                        items(listaFiltrada, key = { it.id }) { cancion ->
                            FilaMelodiaSeleccionable(
                                cancion = cancion,
                                seleccionada = melodiaMovimientoId == cancion.id,
                                descubierta = cancion.id in melodiasDescubiertas,
                                onSeleccionar = {
                                    onSeleccionarMelodiaMovimiento(cancion.id)
                                    if (!sonidoHabilitado) onCambiarSonidoHabilitado(true)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FilaMelodiaSeleccionable(
    cancion: CancionDominioPublico,
    seleccionada: Boolean,
    descubierta: Boolean,
    onSeleccionar: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onSeleccionar),
        shape = RoundedCornerShape(12.dp),
        color = if (seleccionada) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
        } else {
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
        },
        border = if (seleccionada) {
            BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
        } else {
            null
        }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (descubierta) "♪ ${cancion.obtenerTituloLocalizado(context)}" else cancion.obtenerTituloLocalizado(context),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = if (seleccionada) FontWeight.Bold else FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = cancion.obtenerOrigenLocalizado(context),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (seleccionada) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

private val REGEX_DIACRITICOS = Regex("\\p{Mn}+")

private fun normalizarBusqueda(texto: String): String {
    val limpio = texto.trim().lowercase(Locale.getDefault())
    if (limpio.isEmpty()) return ""
    return REGEX_DIACRITICOS.replace(Normalizer.normalize(limpio, Normalizer.Form.NFD), "")
}

private fun extraerInicial(titulo: String): String {
    val normalizado = normalizarBusqueda(titulo).dropWhile { !it.isLetterOrDigit() }
    val c = normalizado.firstOrNull() ?: return "#"
    return c.uppercaseChar().toString()
}
