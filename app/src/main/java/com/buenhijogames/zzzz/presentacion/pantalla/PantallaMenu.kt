package com.buenhijogames.zzzz.presentacion.pantalla

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Store
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.buenhijogames.zzzz.BuildConfig
import com.buenhijogames.zzzz.R
import com.buenhijogames.zzzz.dominio.modelo.NivelDificultad
import com.buenhijogames.zzzz.presentacion.util.AccionesExternas
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Pantalla de menú principal con diseño premium.
 */
@Composable
fun PantallaMenu(
    onSeleccionarNivel: (NivelDificultad, Int, Boolean) -> Unit,
    onContinuarPartidaActual: () -> Unit = {},
    onIniciarRetoDiario: () -> Unit = {},
    onIrAPartidasGuardadas: () -> Unit,
    onIrAProgreso: () -> Unit = {},
    onIrAyuda: () -> Unit,
    juegoViewModel: com.buenhijogames.zzzz.presentacion.viewmodel.JuegoViewModel = androidx.hilt.navigation.compose.hiltViewModel(),
    temaViewModel: com.buenhijogames.zzzz.presentacion.viewmodel.TemaViewModel = androidx.hilt.navigation.compose.hiltViewModel()
) {
    val esOscuro by temaViewModel.esTemaOscuro.collectAsState()
    val modoVisual by temaViewModel.modoVisual.collectAsState()
    val sonidoHabilitado by temaViewModel.sonidoHabilitado.collectAsState()
    val volumenSonido by temaViewModel.volumenSonido.collectAsState()
    val musicaHabilitada by temaViewModel.musicaHabilitada.collectAsState()
    val volumenMusica by temaViewModel.volumenMusica.collectAsState()
    val melodiaId by temaViewModel.melodiaId.collectAsState()
    val melodiaMovimientoId by temaViewModel.melodiaMovimientoId.collectAsState()
    val esModoModerno by temaViewModel.esModoModerno.collectAsState()
    val recordsPorNivel by temaViewModel.recordsPorNivel.collectAsState()
    val estadoJuego by juegoViewModel.estado.collectAsState()
    val tokens = com.buenhijogames.zzzz.presentacion.pantalla.componentes.obtenerEstiloVisualApp(modoVisual, esOscuro)
    var mostrarSelectorModoVisual by rememberSaveable { mutableStateOf(false) }
    var mostrarPanelAudio by rememberSaveable { mutableStateOf(false) }
    var tamanoSeleccionado by rememberSaveable { mutableIntStateOf(estadoJuego.tamanoTablero) }
    val tamanoEfectivo = if (esModoModerno) tamanoSeleccionado else com.buenhijogames.zzzz.dominio.caso_uso.ReglasJuego.TAMANO_TABLERO
    var contrarrelojSeleccionado by rememberSaveable { mutableStateOf(estadoJuego.modoContrarreloj) }
    val contrarrelojEfectivo = if (esModoModerno) contrarrelojSeleccionado else false
    val tienePartidaActiva = !estadoJuego.cargando && !estadoJuego.finDelJuego && estadoJuego.puntuacion > 0L
    val conversorLetras = remember { com.buenhijogames.zzzz.dominio.caso_uso.ConversorLetras() }
    val letraMaximaActual = remember(estadoJuego.tablero) {
        val maxVal = estadoJuego.tablero.flatten().filterNotNull().maxOfOrNull { it.valor } ?: 1
        conversorLetras.obtenerEtiqueta(maxVal)
    }
    var mostrarCreditos by rememberSaveable { mutableStateOf(false) }
    val uriHandler = androidx.compose.ui.platform.LocalUriHandler.current
    val licenseUrl = stringResource(R.string.license_url)
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val mensajeEmailCopiado = stringResource(R.string.contact_email_copied, AccionesExternas.EMAIL_DESARROLLADOR)
    val asuntoCorreo = stringResource(R.string.contact_email_subject, BuildConfig.VERSION_NAME)

    if (mostrarCreditos) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { mostrarCreditos = false },
            title = { Text(text = stringResource(R.string.credits_title)) },
            text = { Text(text = stringResource(R.string.credits_content)) },
            confirmButton = {
                androidx.compose.material3.TextButton(
                    onClick = { mostrarCreditos = false }
                ) {
                    Text(stringResource(R.string.close))
                }
            },
            dismissButton = {
                androidx.compose.material3.TextButton(
                    onClick = { uriHandler.openUri(licenseUrl) }
                ) {
                    Text(stringResource(R.string.view_license))
                }
            }
        )
    }
    if (mostrarSelectorModoVisual) {
        com.buenhijogames.zzzz.presentacion.pantalla.componentes.SelectorModoVisualSheet(
            modoActual = modoVisual,
            onSeleccionarModo = { nuevoModo -> temaViewModel.cambiarModoVisual(nuevoModo) },
            onDismiss = { mostrarSelectorModoVisual = false }
        )
    }

    if (esModoModerno && mostrarPanelAudio) {
        com.buenhijogames.zzzz.presentacion.pantalla.componentes.PanelAudioSheet(
            sonidoHabilitado = sonidoHabilitado,
            volumenSonido = volumenSonido,
            musicaHabilitada = musicaHabilitada,
            volumenMusica = volumenMusica,
            melodiaActual = com.buenhijogames.zzzz.presentacion.util.MelodiaRelajante.fromId(melodiaId),
            melodiaMovimientoId = melodiaMovimientoId,
            onCambiarSonidoHabilitado = { temaViewModel.establecerSonidoHabilitado(it) },
            onCambiarVolumenSonido = { temaViewModel.establecerVolumenSonido(it) },
            onCambiarMusicaHabilitada = { temaViewModel.establecerMusicaHabilitada(it) },
            onCambiarVolumenMusica = { temaViewModel.establecerVolumenMusica(it) },
            onSeleccionarMelodia = { temaViewModel.establecerMelodiaId(it.id) },
            onSeleccionarMelodiaMovimiento = { temaViewModel.establecerMelodiaMovimientoId(it) },
            onDismiss = { mostrarPanelAudio = false }
        )
    }

    var animacionIniciada by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        delay(100)
        animacionIniciada = true
    }

    val escala by animateFloatAsState(
        targetValue = if (animacionIniciada) 1f else 0.5f,
        animationSpec = tween(durationMillis = 500),
        label = "escala"
    )

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        com.buenhijogames.zzzz.presentacion.pantalla.componentes.FondoTematicoPantalla(
            modoVisual = modoVisual,
            esOscuro = esOscuro,
            modifier = Modifier.fillMaxSize()
        ) {


            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .safeDrawingPadding()
                    .padding(top = 56.dp, start = 24.dp, end = 24.dp, bottom = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                val esPantallaAncha = maxWidth >= 680.dp

                val colorNivel4Fondo = if (esOscuro) Color(0xFF5D3A1A) else Color(0xFFFFE0B2)
                val colorNivel4Texto = if (esOscuro) Color(0xFFFFD59E) else Color(0xFF4E2600)
                val colorNivel5Fondo = if (esOscuro) Color(0xFF6E1E24) else Color(0xFFFFCDD2)
                val colorNivel5Texto = if (esOscuro) Color(0xFFFFDAD9) else Color(0xFF5F0A10)

                val seccionPrincipal: @Composable () -> Unit = {
                    // Logo animado estilizado según el modo visual activo
                    Text(
                        text = stringResource(R.string.app_name),
                        fontSize = if (esPantallaAncha) 64.sp else 72.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = tokens.fontFamily,
                        color = tokens.colorAcento,
                        modifier = Modifier.scale(escala)
                    )

                    // Selector directo: Modo Tradicional vs Modo Moderno (tematizado)
                    Spacer(modifier = Modifier.height(14.dp))
                    com.buenhijogames.zzzz.presentacion.pantalla.componentes.TarjetaTematicaZzzZ(
                        modoVisual = modoVisual,
                        esOscuro = esOscuro,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            com.buenhijogames.zzzz.presentacion.pantalla.componentes.BotonTematicoZzzZ(
                                modoVisual = modoVisual,
                                esOscuro = esOscuro,
                                onClick = { temaViewModel.establecerModoModerno(false) },
                                destacado = !esModoModerno,
                                colorTextoOverride = if (!esModoModerno) tokens.colorTextoPrincipal else tokens.colorTextoSecundario,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(42.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.experience_mode_traditional),
                                    fontWeight = if (!esModoModerno) FontWeight.Bold else FontWeight.Medium,
                                    fontFamily = tokens.fontFamily,
                                    maxLines = 1
                                )
                            }
                            com.buenhijogames.zzzz.presentacion.pantalla.componentes.BotonTematicoZzzZ(
                                modoVisual = modoVisual,
                                esOscuro = esOscuro,
                                onClick = { temaViewModel.establecerModoModerno(true) },
                                destacado = esModoModerno,
                                colorTextoOverride = if (esModoModerno) tokens.colorTextoPrincipal else tokens.colorTextoSecundario,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(42.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.experience_mode_modern),
                                    fontWeight = if (esModoModerno) FontWeight.Bold else FontWeight.Medium,
                                    fontFamily = tokens.fontFamily,
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Botón Continuar partida actual (solo en Modo Moderno)
                    if (esModoModerno && tienePartidaActiva) {
                        com.buenhijogames.zzzz.presentacion.pantalla.componentes.BotonTematicoZzzZ(
                            modoVisual = modoVisual,
                            esOscuro = esOscuro,
                            destacado = true,
                            onClick = onContinuarPartidaActual,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(64.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.PlayArrow,
                                    contentDescription = null,
                                    modifier = Modifier.size(26.dp)
                                )
                                Column(
                                    modifier = Modifier.padding(start = 8.dp),
                                    horizontalAlignment = Alignment.Start
                                ) {
                                    Text(
                                        text = stringResource(R.string.continue_game),
                                        fontSize = 17.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = tokens.fontFamily
                                    )
                                    Text(
                                        text = "${stringResource(R.string.level_label)} ${estadoJuego.nivelActual.id} • ${java.text.NumberFormat.getNumberInstance().format(estadoJuego.puntuacion)} • $letraMaximaActual",
                                        fontSize = 12.sp,
                                        fontFamily = tokens.fontFamily
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    // Botón partidas guardadas (tematizado)
                    com.buenhijogames.zzzz.presentacion.pantalla.componentes.BotonTematicoZzzZ(
                        modoVisual = modoVisual,
                        esOscuro = esOscuro,
                        onClick = onIrAPartidasGuardadas,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.List,
                                contentDescription = null,
                                modifier = Modifier.size(24.dp)
                            )
                            Text(
                                text = "  ${stringResource(R.string.saved_games_title)}",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = tokens.fontFamily
                            )
                        }
                    }

                    // Botones Reto Diario + Colección y Estadísticas (solo en Modo Moderno)
                    if (esModoModerno) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            com.buenhijogames.zzzz.presentacion.pantalla.componentes.BotonTematicoZzzZ(
                                modoVisual = modoVisual,
                                esOscuro = esOscuro,
                                destacado = true,
                                onClick = onIniciarRetoDiario,
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 52.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center,
                                    modifier = Modifier.padding(horizontal = 4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CalendarToday,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = stringResource(R.string.daily_challenge_button),
                                        fontSize = 12.sp,
                                        lineHeight = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = tokens.fontFamily,
                                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                        maxLines = 2,
                                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                    )
                                }
                            }
                            com.buenhijogames.zzzz.presentacion.pantalla.componentes.BotonTematicoZzzZ(
                                modoVisual = modoVisual,
                                esOscuro = esOscuro,
                                onClick = onIrAProgreso,
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 52.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center,
                                    modifier = Modifier.padding(horizontal = 4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.EmojiEvents,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = stringResource(R.string.progress_screen_title),
                                        fontSize = 12.sp,
                                        lineHeight = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = tokens.fontFamily,
                                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                        maxLines = 2,
                                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }

                val seccionNiveles: @Composable () -> Unit = {
                    if (esModoModerno) {
                        Text(
                            text = stringResource(R.string.board_size_label),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            com.buenhijogames.zzzz.dominio.caso_uso.ReglasJuego.TAMANOS_DISPONIBLES.forEach { tamano ->
                                val seleccionado = tamano == tamanoSeleccionado
                                androidx.compose.material3.FilterChip(
                                    selected = seleccionado,
                                    onClick = { tamanoSeleccionado = tamano },
                                    label = {
                                        Text(
                                            text = "${tamano}×${tamano}",
                                            fontWeight = if (seleccionado) FontWeight.Bold else FontWeight.Medium,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = stringResource(R.string.game_pace_label),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            androidx.compose.material3.FilterChip(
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
                                        fontWeight = if (!contrarrelojSeleccionado) FontWeight.Bold else FontWeight.Medium,
                                        maxLines = 1
                                    )
                                },
                                modifier = Modifier.weight(1f)
                            )
                            androidx.compose.material3.FilterChip(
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
                                        fontWeight = if (contrarrelojSeleccionado) FontWeight.Bold else FontWeight.Medium,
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
                                fontSize = 11.sp,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                    }

                    BotonNivel(
                        nivel = NivelDificultad.NORMAL,
                        titulo = "${stringResource(R.string.level_label)} ${stringResource(R.string.level_normal)}",
                        descripcion = stringResource(R.string.level_normal_desc),
                        recordNivel = if (esModoModerno) (recordsPorNivel[NivelDificultad.NORMAL.id] ?: 0L) else 0L,
                        modoVisual = modoVisual,
                        esOscuro = esOscuro,
                        colorFondo = null,
                        colorTexto = null,
                        onClick = { onSeleccionarNivel(NivelDificultad.NORMAL, tamanoEfectivo, contrarrelojEfectivo) }
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    BotonNivel(
                        nivel = NivelDificultad.DIFICIL,
                        titulo = "${stringResource(R.string.level_label)} ${stringResource(R.string.level_hard)}",
                        descripcion = stringResource(R.string.level_hard_desc),
                        recordNivel = if (esModoModerno) (recordsPorNivel[NivelDificultad.DIFICIL.id] ?: 0L) else 0L,
                        modoVisual = modoVisual,
                        esOscuro = esOscuro,
                        colorFondo = null,
                        colorTexto = null,
                        onClick = { onSeleccionarNivel(NivelDificultad.DIFICIL, tamanoEfectivo, contrarrelojEfectivo) }
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    BotonNivel(
                        nivel = NivelDificultad.EXPERTO,
                        titulo = "${stringResource(R.string.level_label)} ${stringResource(R.string.level_expert)}",
                        descripcion = stringResource(R.string.level_expert_desc),
                        recordNivel = if (esModoModerno) (recordsPorNivel[NivelDificultad.EXPERTO.id] ?: 0L) else 0L,
                        modoVisual = modoVisual,
                        esOscuro = esOscuro,
                        colorFondo = null,
                        colorTexto = null,
                        onClick = { onSeleccionarNivel(NivelDificultad.EXPERTO, tamanoEfectivo, contrarrelojEfectivo) }
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    BotonNivel(
                        nivel = NivelDificultad.MAESTRO,
                        titulo = "${stringResource(R.string.level_label)} ${stringResource(R.string.level_master)}",
                        descripcion = stringResource(R.string.level_master_desc),
                        recordNivel = if (esModoModerno) (recordsPorNivel[NivelDificultad.MAESTRO.id] ?: 0L) else 0L,
                        modoVisual = modoVisual,
                        esOscuro = esOscuro,
                        colorFondo = null,
                        colorTexto = null,
                        onClick = { onSeleccionarNivel(NivelDificultad.MAESTRO, tamanoEfectivo, contrarrelojEfectivo) }
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    BotonNivel(
                        nivel = NivelDificultad.IMPOSIBLE,
                        titulo = "${stringResource(R.string.level_label)} ${stringResource(R.string.level_impossible)}",
                        descripcion = stringResource(R.string.level_impossible_desc),
                        recordNivel = if (esModoModerno) (recordsPorNivel[NivelDificultad.IMPOSIBLE.id] ?: 0L) else 0L,
                        modoVisual = modoVisual,
                        esOscuro = esOscuro,
                        colorFondo = null,
                        colorTexto = null,
                        onClick = { onSeleccionarNivel(NivelDificultad.IMPOSIBLE, tamanoEfectivo, contrarrelojEfectivo) }
                    )
                }

                val seccionPie: @Composable () -> Unit = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        androidx.compose.material3.TextButton(
                            onClick = { AccionesExternas.abrirValoracionApp(context) }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(text = " ${stringResource(R.string.rate_app_button)}", maxLines = 1)
                        }

                        androidx.compose.material3.TextButton(
                            onClick = {
                                AccionesExternas.contactarDesarrollador(
                                    context = context,
                                    asunto = asuntoCorreo,
                                    onEmailCopiado = {
                                        scope.launch {
                                            snackbarHostState.showSnackbar(mensajeEmailCopiado)
                                        }
                                    }
                                )
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Email,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(text = " ${stringResource(R.string.contact_developer_short)}", maxLines = 1)
                        }
                    }

                    androidx.compose.material3.TextButton(
                        onClick = { AccionesExternas.abrirUrl(context, AccionesExternas.URL_DESARROLLADOR) }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Store,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(text = " ${stringResource(R.string.developer_site)}")
                    }

                    androidx.compose.material3.TextButton(
                        onClick = { mostrarCreditos = true }
                    ) {
                        Text(stringResource(R.string.credits_button))
                    }

                    Text(
                        text = stringResource(R.string.menu_hint),
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                        textAlign = TextAlign.Center
                    )
                }

                if (esPantallaAncha) {
                    // Diseño adaptativo de 2 paneles para tablets, plegables abiertos y landscape
                    Row(
                        modifier = Modifier
                            .widthIn(max = 980.dp)
                            .fillMaxSize(),
                        horizontalArrangement = Arrangement.spacedBy(28.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .verticalScroll(rememberScrollState()),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            seccionPrincipal()
                            Spacer(modifier = Modifier.height(12.dp))
                            seccionPie()
                        }

                        Column(
                            modifier = Modifier
                                .weight(1.1f)
                                .verticalScroll(rememberScrollState()),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            seccionNiveles()
                        }
                    }
                } else {
                    // Diseño vertical compacto centrado con ancho máximo controlado
                    Column(
                        modifier = Modifier
                            .widthIn(max = 520.dp)
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState()),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        seccionPrincipal()
                        Spacer(modifier = Modifier.height(16.dp))
                        seccionNiveles()
                        Spacer(modifier = Modifier.height(16.dp))
                        seccionPie()
                    }
                }
            }
            // Iconos Superiores (Ayuda y Tema)
            Row(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .zIndex(10f) // Asegurar que esté por encima de todo
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Botones Tema y Sonido (Izquierda)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    androidx.compose.material3.IconButton(
                        onClick = { temaViewModel.cambiarTema() }
                    ) {
                        if (esOscuro) {
                            com.buenhijogames.zzzz.presentacion.pantalla.componentes.SolIcono(
                                color = MaterialTheme.colorScheme.primary,
                                size = 32.dp
                            )
                        } else {
                            com.buenhijogames.zzzz.presentacion.pantalla.componentes.LunaIcono(
                                color = MaterialTheme.colorScheme.primary,
                                size = 32.dp
                            )
                        }
                    }

                    if (esModoModerno) {
                        androidx.compose.material3.IconButton(
                            onClick = { mostrarPanelAudio = true }
                        ) {
                            Icon(
                                imageVector = if (sonidoHabilitado || musicaHabilitada) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                                contentDescription = stringResource(R.string.audio_settings_title),
                                modifier = Modifier.size(28.dp),
                                tint = tokens.colorAcento
                            )
                        }
                    }
                }

                // Botones Modo Visual y Ayuda (Derecha)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    com.buenhijogames.zzzz.presentacion.pantalla.componentes.BotonModoVisual(
                        modoActual = modoVisual,
                        onCambiarModo = {
                            if (esModoModerno) {
                                mostrarSelectorModoVisual = true
                            } else {
                                temaViewModel.alternarModoVisual()
                            }
                        }
                    )
                    androidx.compose.material3.IconButton(
                        onClick = onIrAyuda
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = stringResource(R.string.info_title),
                            modifier = Modifier.size(30.dp),
                            tint = tokens.colorAcento
                        )
                    }
                }
            }

            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .safeDrawingPadding()
            )
        }
    }
}


/**
 * Botón de selección de nivel con diseño premium.
 */
@Composable
private fun BotonNivel(
    nivel: NivelDificultad,
    titulo: String,
    descripcion: String,
    recordNivel: Long,
    modoVisual: com.buenhijogames.zzzz.dominio.modelo.ModoVisual,
    esOscuro: Boolean,
    colorFondo: Color?,
    colorTexto: Color?,
    onClick: () -> Unit
) {
    val tokens = com.buenhijogames.zzzz.presentacion.pantalla.componentes.obtenerEstiloVisualApp(modoVisual, esOscuro)
    com.buenhijogames.zzzz.presentacion.pantalla.componentes.BotonTematicoZzzZ(
        modoVisual = modoVisual,
        esOscuro = esOscuro,
        onClick = onClick,
        colorFondoOverride = colorFondo,
        colorTextoOverride = colorTexto,
        modifier = Modifier
            .fillMaxWidth()
            .height(74.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = titulo,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = tokens.fontFamily
            )
            val subtitulo = if (recordNivel > 0L) {
                "$descripcion • ${stringResource(R.string.high_score_label)}: ${java.text.NumberFormat.getNumberInstance().format(recordNivel)}"
            } else {
                descripcion
            }
            Text(
                text = subtitulo,
                fontSize = 12.sp,
                fontFamily = tokens.fontFamily
            )
        }
    }
}
