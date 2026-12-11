package com.buenhijogames.zzzz.presentacion.pantalla

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.buenhijogames.zzzz.R
import com.buenhijogames.zzzz.dominio.caso_uso.ConversorLetras
import com.buenhijogames.zzzz.dominio.caso_uso.Direccion
import com.buenhijogames.zzzz.presentacion.pantalla.componentes.CalculadorContraste
import com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaCristal
import com.buenhijogames.zzzz.presentacion.pantalla.componentes.TableroComposable
import com.buenhijogames.zzzz.presentacion.pantalla.componentes.TarjetasPuntuacionAdaptativas
import com.buenhijogames.zzzz.presentacion.viewmodel.EstadoJuego
import com.buenhijogames.zzzz.presentacion.viewmodel.JuegoViewModel
import kotlin.math.abs

/**
 * Pantalla principal del juego con diseño adaptativo.
 */
@Composable
fun PantallaJuego(
    onIrAPartidasGuardadas: () -> Unit = {},
    onVolverAlMenu: () -> Unit = {},
    viewModel: JuegoViewModel = hiltViewModel(),
    temaViewModel: com.buenhijogames.zzzz.presentacion.viewmodel.TemaViewModel = hiltViewModel()
) {
    val estado by viewModel.estado.collectAsState()
    val esOscuro by temaViewModel.esTemaOscuro.collectAsState()
    val modoVisual by temaViewModel.modoVisual.collectAsState()
    val sonidoHabilitado by temaViewModel.sonidoHabilitado.collectAsState()
    val volumenSonido by temaViewModel.volumenSonido.collectAsState()
    val musicaHabilitada by temaViewModel.musicaHabilitada.collectAsState()
    val volumenMusica by temaViewModel.volumenMusica.collectAsState()
    val melodiaId by temaViewModel.melodiaId.collectAsState()
    val esModoModerno by temaViewModel.esModoModerno.collectAsState()
    val tutorialVisto by temaViewModel.tutorialVisto.collectAsState()
    val conversorLetras = remember { ConversorLetras() }
    val haptic = LocalHapticFeedback.current
    val focusRequester = remember { FocusRequester() }
    val context = androidx.compose.ui.platform.LocalContext.current

    var mostrarDialogoNuevoJuego by rememberSaveable { mutableStateOf(false) }
    var mostrarSelectorModoVisual by rememberSaveable { mutableStateOf(false) }
    var mostrarPanelAudio by rememberSaveable { mutableStateOf(false) }
    var mostrarDeltaPuntos by remember { mutableStateOf(false) }

    // Feedback háptico y animación "+puntos" al fusionar fichas (solo en Modo Moderno)
    LaunchedEffect(estado.contadorMovimientos, esModoModerno) {
        if (esModoModerno && estado.contadorMovimientos > 0 && estado.ultimaPuntuacionGanada > 0) {
            haptic.performHapticFeedback(
                if (estado.esNuevoRecord || estado.ultimaPuntuacionGanada >= 10L) {
                    HapticFeedbackType.LongPress
                } else {
                    HapticFeedbackType.TextHandleMove
                }
            )
            mostrarDeltaPuntos = true
            kotlinx.coroutines.delay(750L)
            mostrarDeltaPuntos = false
        }
    }

    // Ocultar tutorial en el primer movimiento o tras 10 segundos
    LaunchedEffect(estado.contadorMovimientos, tutorialVisto, esModoModerno) {
        if (esModoModerno && !tutorialVisto) {
            if (estado.contadorMovimientos > 0L) {
                temaViewModel.marcarTutorialVisto()
            } else {
                kotlinx.coroutines.delay(10000L)
                temaViewModel.marcarTutorialVisto()
            }
        }
    }

    LaunchedEffect(Unit) {
        runCatching { focusRequester.requestFocus() }
    }

    val fichaMaximaEtiqueta = remember(estado.tablero) {
        val maxValor = estado.tablero.flatten().filterNotNull().maxOfOrNull { it.valor } ?: 1
        conversorLetras.obtenerEtiqueta(maxValor)
    }

    val nivelStringIdActual = when (estado.nivelActual) {
        com.buenhijogames.zzzz.dominio.modelo.NivelDificultad.NORMAL -> R.string.level_normal
        com.buenhijogames.zzzz.dominio.modelo.NivelDificultad.DIFICIL -> R.string.level_hard
        com.buenhijogames.zzzz.dominio.modelo.NivelDificultad.EXPERTO -> R.string.level_expert
        com.buenhijogames.zzzz.dominio.modelo.NivelDificultad.MAESTRO -> R.string.level_master
        com.buenhijogames.zzzz.dominio.modelo.NivelDificultad.IMPOSIBLE -> R.string.level_impossible
    }
    val etiquetaNivelCompartir =
        "${stringResource(R.string.level_label)} ${stringResource(nivelStringIdActual)} • ${estado.tamanoTablero}×${estado.tamanoTablero}"
    val etiquetaPuntosCompartir = stringResource(R.string.score_label)
    val etiquetaMejorFichaCompartir = stringResource(R.string.best_tile_label)
    val puntuacionFormateada = java.text.NumberFormat.getNumberInstance().format(estado.puntuacion)
    val mensajeCompartirFin = stringResource(
        R.string.share_score_text,
        puntuacionFormateada,
        fichaMaximaEtiqueta,
        com.buenhijogames.zzzz.presentacion.util.AccionesExternas.URL_VALORAR_APP
    )
    val mensajeCompartirJugando = stringResource(
        R.string.share_playing_text,
        puntuacionFormateada,
        fichaMaximaEtiqueta,
        com.buenhijogames.zzzz.presentacion.util.AccionesExternas.URL_VALORAR_APP
    )

    fun compartirTableroActual(esFinDeJuego: Boolean) {
        com.buenhijogames.zzzz.presentacion.util.CompartirTablero.compartir(
            context = context,
            tablero = estado.tablero,
            puntuacion = estado.puntuacion,
            etiquetaNivel = etiquetaNivelCompartir,
            etiquetaPuntos = etiquetaPuntosCompartir,
            etiquetaMejorFicha = etiquetaMejorFichaCompartir,
            fichaMaximaEtiqueta = fichaMaximaEtiqueta,
            textoMensaje = if (esFinDeJuego) mensajeCompartirFin else mensajeCompartirJugando,
            modoVisual = modoVisual,
            esOscuro = esOscuro,
            conversorLetras = conversorLetras
        )
    }

    val colorTagline = when (modoVisual) {
        com.buenhijogames.zzzz.dominio.modelo.ModoVisual.BlancoPuro ->
            com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaBlancoPuro.ColorNivel.copy(alpha = 0.7f)
        com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Neon -> Color.White.copy(alpha = 0.55f)
        com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Galaxia ->
            com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaGalaxia.ColorNivel.copy(alpha = 0.7f)
        com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Terminal ->
            com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaTerminal.obtenerColorSecundario(esOscuro).copy(alpha = 0.7f)
        com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Papel ->
            com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaPapel.obtenerColorNivel(esOscuro).copy(alpha = 0.7f)
        else -> MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
    }

    // Variables para detección de gestos a nivel de pantalla
    var acumuladoX by remember { mutableFloatStateOf(0f) }
    var acumuladoY by remember { mutableFloatStateOf(0f) }
    val umbralGesto = 50f

    // Fondo según modo visual
    Box(
        modifier = Modifier
            .fillMaxSize()
            .then(
                if (modoVisual == com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Gradiente) {
                    Modifier.background(
                        com.buenhijogames.zzzz.presentacion.pantalla.componentes.obtenerGradienteFondoPantalla(
                            esOscuro
                        )
                    )
                } else if (modoVisual == com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Caramelo) {
                    Modifier.background(
                        com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaCaramelo.obtenerGradianteFondoPantalla(
                            esOscuro
                        )
                    )
                } else if (modoVisual == com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Burbuja) {
                    Modifier.background(
                        com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaBurbuja.obtenerGradianteFondoPantalla(
                            esOscuro
                        )
                    )
                } else if (modoVisual == com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Galaxia) {
                    Modifier.background(
                        com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaGalaxia.obtenerGradienteFondoPantalla(
                            esOscuro
                        )
                    )
                } else if (modoVisual == com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Atardecer) {
                    Modifier.background(
                        com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaAtardecer.obtenerGradienteFondoPantalla(
                            esOscuro
                        )
                    )
                } else if (modoVisual == com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Oceano) {
                    Modifier.background(
                        com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaOceano.obtenerGradienteFondoPantalla(
                            esOscuro
                        )
                    )
                } else if (modoVisual == com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Fantasia) {
                    Modifier.background(
                        com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaFantasia.obtenerGradienteFondoPantalla(
                            esOscuro
                        )
                    )
                } else if (modoVisual == com.buenhijogames.zzzz.dominio.modelo.ModoVisual.CienciaFiccion) {
                    Modifier.background(
                        com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaCienciaFiccion.obtenerGradienteFondoPantalla(
                            esOscuro
                        )
                    )
                } else if (modoVisual == com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Vitral) {
                    Modifier.background(
                        com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaVitral.obtenerGradienteFondoPantalla(
                            esOscuro
                        )
                    )
                } else if (modoVisual == com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Steampunk) {
                    Modifier.background(
                        com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaSteampunk.obtenerGradienteFondoPantalla(
                            esOscuro
                        )
                    )
                } else {
                    val colorFondo = when (modoVisual) {
                        com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Clasico -> MaterialTheme.colorScheme.background
                        com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Neon -> {
                            if (esOscuro) androidx.compose.ui.graphics.Color(0xFF000000)
                            else androidx.compose.ui.graphics.Color(0xFFF4F6FB)
                        }
                        com.buenhijogames.zzzz.dominio.modelo.ModoVisual.BlancoPuro -> {
                            com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaBlancoPuro.obtenerFondoPantalla(esOscuro)
                        }
                        com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Cristal -> {
                            com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaCristal.obtenerColorFondoPantalla(
                                esOscuro
                            )
                        }
                        com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Retro -> {
                            com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaRetro.obtenerColorPantalla(
                                esOscuro
                            )
                        }
                        com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Papel -> {
                            com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaPapel.obtenerColorFondoPantalla(
                                esOscuro
                            )
                        }
                        com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Terminal -> {
                            com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaTerminal.obtenerColorFondoPantalla(
                                esOscuro
                            )
                        }
                        com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Bosque -> {
                            com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaBosque.obtenerColorFondoPantalla(
                                esOscuro
                            )
                        }
                        com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Dorado -> {
                            com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaDorado.obtenerFondoPantalla(esOscuro)
                        }
                        com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Dibujos -> {
                            com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaDibujos.obtenerColorFondoPantalla(
                                esOscuro
                            )
                        }
                        com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Acuarela -> {
                            com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaAcuarela.obtenerColorFondoPantalla(
                                esOscuro
                            )
                        }
                        com.buenhijogames.zzzz.dominio.modelo.ModoVisual.AltoContraste -> {
                            com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaAltoContraste.obtenerColorFondoPantalla(
                                esOscuro
                            )
                        }
                        else -> MaterialTheme.colorScheme.background
                    }
                    Modifier.background(colorFondo)
                }
            )
    ) {
        if (estado.cargando) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            // Box con detección de gestos y teclado para toda la pantalla
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .focusRequester(focusRequester)
                    .focusable()
                    .onPreviewKeyEvent { keyEvent ->
                        if (keyEvent.type == KeyEventType.KeyDown && !estado.finDelJuego) {
                            when (keyEvent.key) {
                                Key.DirectionUp, Key.W -> {
                                    viewModel.mover(Direccion.ARRIBA)
                                    true
                                }
                                Key.DirectionDown, Key.S -> {
                                    viewModel.mover(Direccion.ABAJO)
                                    true
                                }
                                Key.DirectionLeft, Key.A -> {
                                    viewModel.mover(Direccion.IZQUIERDA)
                                    true
                                }
                                Key.DirectionRight, Key.D -> {
                                    viewModel.mover(Direccion.DERECHA)
                                    true
                                }
                                else -> false
                            }
                        } else {
                            false
                        }
                    }
                    .pointerInput(estado.finDelJuego) {
                        if (!estado.finDelJuego) {
                            detectDragGestures(
                                onDragStart = {
                                    acumuladoX = 0f
                                    acumuladoY = 0f
                                },
                                onDrag = { change, dragAmount ->
                                    change.consume()
                                    acumuladoX += dragAmount.x
                                    acumuladoY += dragAmount.y
                                },
                                onDragEnd = {
                                    val absX = abs(acumuladoX)
                                    val absY = abs(acumuladoY)

                                    if (absX > umbralGesto || absY > umbralGesto) {
                                        val direccion = if (absX > absY) {
                                            if (acumuladoX > 0) Direccion.DERECHA else Direccion.IZQUIERDA
                                        } else {
                                            if (acumuladoY > 0) Direccion.ABAJO else Direccion.ARRIBA
                                        }
                                        viewModel.mover(direccion)
                                    }
                                }
                            )
                        }
                    }
            ) {
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxSize()
                        .safeDrawingPadding()
                        .padding(16.dp)
                ) {
                    // Diseño horizontal para landscape, tablets anchas y plegables desplegados
                    val isLandscape = maxWidth > maxHeight
                    val anchoDisponible = maxWidth
                    val altoDisponible = maxHeight

                    if (isLandscape) {
                        // Diseño Horizontal (Landscape / Tablet / Plegable abierto)
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .widthIn(max = 1100.dp)
                                .align(Alignment.Center),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Panel Izquierdo (Info + Controles)
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .widthIn(max = 420.dp)
                                    .fillMaxHeight()
                                    .verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                EncabezadoJuego(
                                    estado = estado,
                                    esOscuro = esOscuro,
                                    modoVisual = modoVisual,
                                    sonidoHabilitado = sonidoHabilitado,
                                    esModoModerno = esModoModerno,
                                    mostrarDeltaPuntos = esModoModerno && mostrarDeltaPuntos,
                                    onCambiarSonido = { mostrarPanelAudio = true },
                                    onCambiarTema = { temaViewModel.cambiarTema() },
                                    onCambiarModoVisual = {
                                        if (esModoModerno) {
                                            mostrarSelectorModoVisual = true
                                        } else {
                                            temaViewModel.alternarModoVisual()
                                        }
                                    }
                                )
                                Spacer(modifier = Modifier.height(20.dp))
                                PieJuego(
                                    estado = estado,
                                    viewModel = viewModel,
                                    esModoModerno = esModoModerno,
                                    onMostrarDialogoNuevo = { mostrarDialogoNuevoJuego = true },
                                    onCompartir = { compartirTableroActual(esFinDeJuego = estado.finDelJuego) },
                                    onIrAPartidasGuardadas = onIrAPartidasGuardadas,
                                    onVolverAlMenu = onVolverAlMenu,
                                    modoVisual = modoVisual
                                )
                            }

                            Spacer(modifier = Modifier.width(24.dp))

                            // Panel Derecho (Tablero + Tagline)
                            BoxWithConstraints(
                                modifier = Modifier
                                    .weight(1.35f)
                                    .fillMaxHeight(),
                                contentAlignment = Alignment.Center
                            ) {
                                val tamanoTablero = min(maxWidth, (maxHeight - 36.dp).coerceAtLeast(160.dp))
                                    .coerceAtMost(600.dp)

                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Box(modifier = Modifier.size(tamanoTablero)) {
                                        TableroComposable(
                                            tablero = estado.tablero,
                                            conversorLetras = conversorLetras,
                                            modoVisual = modoVisual,
                                            direccion = estado.ultimaDireccion,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                        if (esModoModerno && estado.finDelJuego) {
                                            com.buenhijogames.zzzz.presentacion.pantalla.componentes.OverlayFinJuego(
                                                puntuacion = estado.puntuacion,
                                                fichaMaximaEtiqueta = fichaMaximaEtiqueta,
                                                esNuevoRecord = estado.esNuevoRecord,
                                                puedeDeshacer = estado.puedeDeshacer,
                                                onReintentar = { viewModel.iniciarNuevoJuego(estado.nivelActual) },
                                                onDeshacer = { viewModel.deshacer() },
                                                onCompartir = { compartirTableroActual(esFinDeJuego = true) }
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = stringResource(R.string.game_tagline),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Light,
                                        color = colorTagline,
                                        textAlign = TextAlign.Center,
                                        letterSpacing = 2.sp
                                    )
                                }
                            }
                        }
                    } else {
                        // Diseño Vertical (Portrait / Plegable cuadrado / Tablet vertical)
                        val tamanoMaximoTablero = min(
                            anchoDisponible,
                            (altoDisponible * 0.58f).coerceAtLeast(220.dp)
                        ).coerceAtMost(560.dp)

                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .widthIn(max = 560.dp)
                                .align(Alignment.Center),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            EncabezadoJuego(
                                estado = estado,
                                esOscuro = esOscuro,
                                modoVisual = modoVisual,
                                sonidoHabilitado = sonidoHabilitado,
                                esModoModerno = esModoModerno,
                                mostrarDeltaPuntos = esModoModerno && mostrarDeltaPuntos,
                                onCambiarSonido = { mostrarPanelAudio = true },
                                onCambiarTema = { temaViewModel.cambiarTema() },
                                onCambiarModoVisual = {
                                    if (esModoModerno) {
                                        mostrarSelectorModoVisual = true
                                    } else {
                                        temaViewModel.alternarModoVisual()
                                    }
                                }
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            PieJuego(
                                estado = estado,
                                viewModel = viewModel,
                                esModoModerno = esModoModerno,
                                onMostrarDialogoNuevo = { mostrarDialogoNuevoJuego = true },
                                onCompartir = { compartirTableroActual(esFinDeJuego = estado.finDelJuego) },
                                onIrAPartidasGuardadas = onIrAPartidasGuardadas,
                                onVolverAlMenu = onVolverAlMenu,
                                modoVisual = modoVisual
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            // Tablero adaptado a altura y anchura disponibles
                            Box(
                                modifier = Modifier.weight(1f, fill = true),
                                contentAlignment = Alignment.Center
                            ) {
                                Box(modifier = Modifier.size(tamanoMaximoTablero)) {
                                    TableroComposable(
                                        tablero = estado.tablero,
                                        conversorLetras = conversorLetras,
                                        modoVisual = modoVisual,
                                        direccion = estado.ultimaDireccion,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    if (esModoModerno && estado.finDelJuego) {
                                        com.buenhijogames.zzzz.presentacion.pantalla.componentes.OverlayFinJuego(
                                            puntuacion = estado.puntuacion,
                                            fichaMaximaEtiqueta = fichaMaximaEtiqueta,
                                            esNuevoRecord = estado.esNuevoRecord,
                                            puedeDeshacer = estado.puedeDeshacer,
                                            onReintentar = { viewModel.iniciarNuevoJuego(estado.nivelActual) },
                                            onDeshacer = { viewModel.deshacer() },
                                            onCompartir = { compartirTableroActual(esFinDeJuego = true) },
                                            modifier = Modifier.matchParentSize()
                                        )
                                    }
                                }
                            }

                            // Tagline en la parte inferior
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = stringResource(R.string.game_tagline),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Light,
                                color = colorTagline,
                                textAlign = TextAlign.Center,
                                letterSpacing = 2.sp
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                        }
                    }
                }
            }
        }

        // Overlay no bloqueante de celebración de hitos (solo en Modo Moderno)
        if (esModoModerno) {
            com.buenhijogames.zzzz.presentacion.pantalla.componentes.CelebracionHitoOverlay(
                hito = estado.hitoCelebracion,
                onTerminar = { viewModel.limpiarCelebracion() }
            )

            // Tutorial interactivo inicial (10 s o hasta el primer gesto)
            AnimatedVisibility(
                visible = !tutorialVisto && !estado.cargando && !estado.finDelJuego && estado.contadorMovimientos == 0L,
                enter = fadeIn() + slideInVertically { it / 2 },
                exit = fadeOut() + slideOutVertically { it / 2 },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .safeDrawingPadding()
                    .padding(horizontal = 24.dp, vertical = 28.dp)
            ) {
                com.buenhijogames.zzzz.presentacion.pantalla.componentes.TarjetaTematicaZzzZ(
                    modoVisual = modoVisual,
                    esOscuro = esOscuro,
                    modifier = Modifier.clickable { temaViewModel.marcarTutorialVisto() }
                ) {
                    val tokensTut = com.buenhijogames.zzzz.presentacion.pantalla.componentes.obtenerEstiloVisualApp(modoVisual, esOscuro)
                    Text(
                        text = stringResource(R.string.tutorial_swipe_hint),
                        color = tokensTut.colorTextoPrincipal,
                        fontFamily = tokensTut.fontFamily,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp)
                    )
                }
            }
        }
    }

    // Selector visual de modos con vista previa (solo en Modo Moderno)
    if (esModoModerno && mostrarSelectorModoVisual) {
        com.buenhijogames.zzzz.presentacion.pantalla.componentes.SelectorModoVisualSheet(
            modoActual = modoVisual,
            onSeleccionarModo = { nuevoModo -> temaViewModel.cambiarModoVisual(nuevoModo) },
            onDismiss = { mostrarSelectorModoVisual = false }
        )
    }

    // Panel de control de audio (SFX + Música relajante + volúmenes)
    if (esModoModerno && mostrarPanelAudio) {
        com.buenhijogames.zzzz.presentacion.pantalla.componentes.PanelAudioSheet(
            sonidoHabilitado = sonidoHabilitado,
            volumenSonido = volumenSonido,
            musicaHabilitada = musicaHabilitada,
            volumenMusica = volumenMusica,
            melodiaActual = com.buenhijogames.zzzz.presentacion.util.MelodiaRelajante.fromId(melodiaId),
            onCambiarSonidoHabilitado = { temaViewModel.establecerSonidoHabilitado(it) },
            onCambiarVolumenSonido = { temaViewModel.establecerVolumenSonido(it) },
            onCambiarMusicaHabilitada = { temaViewModel.establecerMusicaHabilitada(it) },
            onCambiarVolumenMusica = { temaViewModel.establecerVolumenMusica(it) },
            onSeleccionarMelodia = { temaViewModel.establecerMelodiaId(it.id) },
            onDismiss = { mostrarPanelAudio = false }
        )
    }

    // Diálogo de selección de nivel para nuevo juego
    if (mostrarDialogoNuevoJuego) {
        com.buenhijogames.zzzz.presentacion.pantalla.componentes.DialogoSeleccionNivel(
            titulo = stringResource(R.string.new_game_title),
            mensajeAdvertencia = stringResource(R.string.new_game_confirmation),
            textoCancelar = stringResource(R.string.cancel),
            tamanoInicial = if (esModoModerno) estado.tamanoTablero else com.buenhijogames.zzzz.dominio.caso_uso.ReglasJuego.TAMANO_TABLERO,
            mostrarSelectorTamano = esModoModerno,
            onNivelSeleccionado = { nivel, tamano ->
                viewModel.iniciarNuevoJuego(
                    nivel,
                    if (esModoModerno) tamano else com.buenhijogames.zzzz.dominio.caso_uso.ReglasJuego.TAMANO_TABLERO
                )
                mostrarDialogoNuevoJuego = false
            },
            onCancelar = { mostrarDialogoNuevoJuego = false }
        )
    }
}

@Composable
private fun EncabezadoJuego(
    estado: EstadoJuego,
    esOscuro: Boolean,
    modoVisual: com.buenhijogames.zzzz.dominio.modelo.ModoVisual,
    sonidoHabilitado: Boolean,
    esModoModerno: Boolean,
    mostrarDeltaPuntos: Boolean,
    onCambiarSonido: () -> Unit,
    onCambiarTema: () -> Unit,
    onCambiarModoVisual: () -> Unit
) {
    // Colores según modo visual
    val colorTitulo = when (modoVisual) {
        com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Clasico -> MaterialTheme.colorScheme.primary
        com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Neon -> androidx.compose.ui.graphics.Color(
            0xFF00FFFF
        ) // Cyan neón
        com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Gradiente -> MaterialTheme.colorScheme.primary // Temporal, se implementará en tarea 10
        com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Cristal -> com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaCristal.obtenerColorTitulo()
        com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Caramelo -> androidx.compose.ui.graphics.Color(
            0xFFFF6B84
        )

        com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Burbuja -> com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaBurbuja.obtenerColorTitulo(
            esOscuro
        )
        
        com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Retro -> com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaRetro.obtenerColorTextoPrincipal(
            esOscuro
        )

        com.buenhijogames.zzzz.dominio.modelo.ModoVisual.BlancoPuro -> com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaBlancoPuro.obtenerColorTitulo(esOscuro)
        com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Galaxia -> com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaGalaxia.obtenerColorTitulo(esOscuro)
        com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Papel -> com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaPapel.obtenerColorTitulo(
            esOscuro
        )
        com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Terminal -> com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaTerminal.obtenerColorPrimario(
            esOscuro
        )
        com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Atardecer -> com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaAtardecer.obtenerColorTitulo(esOscuro)
        com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Oceano -> com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaOceano.obtenerColorTitulo(esOscuro)
        com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Bosque -> com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaBosque.obtenerColorTitulo(esOscuro)
        com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Dorado -> com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaDorado.obtenerColorTitulo(esOscuro)
        com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Fantasia -> com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaFantasia.obtenerColorTitulo(esOscuro)
        com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Dibujos -> com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaDibujos.obtenerColorTitulo(esOscuro)
        com.buenhijogames.zzzz.dominio.modelo.ModoVisual.CienciaFiccion -> com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaCienciaFiccion.obtenerColorTitulo(esOscuro)
        com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Vitral -> com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaVitral.obtenerColorTitulo(esOscuro)
        com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Steampunk -> com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaSteampunk.obtenerColorTitulo(esOscuro)
        com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Acuarela -> com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaAcuarela.obtenerColorTitulo(esOscuro)
        com.buenhijogames.zzzz.dominio.modelo.ModoVisual.AltoContraste -> com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaAltoContraste.obtenerColorTitulo(esOscuro)
    }

    val colorNivel = when (modoVisual) {
        com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Clasico -> MaterialTheme.colorScheme.secondary
        com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Neon -> androidx.compose.ui.graphics.Color(
            0xFFFF00FF
        ) // Magenta neón
        com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Gradiente -> MaterialTheme.colorScheme.secondary
        com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Cristal -> com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaCristal.obtenerColorNivel()
        com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Caramelo -> androidx.compose.ui.graphics.Color(
            0xFF6BB5FF
        )

        com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Burbuja -> com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaBurbuja.obtenerColorNivel(
            esOscuro
        )
        
        com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Retro -> com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaRetro.obtenerColorTextoPrincipal(
            esOscuro
        )

        com.buenhijogames.zzzz.dominio.modelo.ModoVisual.BlancoPuro -> com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaBlancoPuro.obtenerColorNivel(esOscuro)
        com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Galaxia -> com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaGalaxia.obtenerColorNivel(esOscuro)
        com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Papel -> com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaPapel.obtenerColorNivel(
            esOscuro
        )
        com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Terminal -> com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaTerminal.obtenerColorSecundario(
            esOscuro
        )
        com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Atardecer -> com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaAtardecer.obtenerColorNivel(esOscuro)
        com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Oceano -> com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaOceano.obtenerColorNivel(esOscuro)
        com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Bosque -> com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaBosque.obtenerColorNivel(esOscuro)
        com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Dorado -> com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaDorado.obtenerColorNivel(esOscuro)
        com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Fantasia -> com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaFantasia.obtenerColorNivel(esOscuro)
        com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Dibujos -> com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaDibujos.obtenerColorNivel(esOscuro)
        com.buenhijogames.zzzz.dominio.modelo.ModoVisual.CienciaFiccion -> com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaCienciaFiccion.obtenerColorNivel(esOscuro)
        com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Vitral -> com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaVitral.obtenerColorNivel(esOscuro)
        com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Steampunk -> com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaSteampunk.obtenerColorNivel(esOscuro)
        com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Acuarela -> com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaAcuarela.obtenerColorNivel(esOscuro)
        com.buenhijogames.zzzz.dominio.modelo.ModoVisual.AltoContraste -> com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaAltoContraste.obtenerColorNivel(esOscuro)
    }

    val colorIcono = when (modoVisual) {
        com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Clasico -> MaterialTheme.colorScheme.primary
        com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Neon -> androidx.compose.ui.graphics.Color(
            0xFF00FF00
        ) // Verde neón
        com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Gradiente -> MaterialTheme.colorScheme.primary
        com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Cristal -> com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaCristal.obtenerColorTitulo()
        com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Caramelo -> androidx.compose.ui.graphics.Color(
            0xFFFF6B84
        )

        com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Burbuja -> com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaBurbuja.obtenerColorTitulo(
            esOscuro
        )
        
        com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Retro -> com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaRetro.obtenerColorTextoPrincipal(
            esOscuro
        )

        com.buenhijogames.zzzz.dominio.modelo.ModoVisual.BlancoPuro -> com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaBlancoPuro.obtenerColorTitulo(esOscuro)
        com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Galaxia -> com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaGalaxia.obtenerColorTitulo(esOscuro)
        com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Papel -> com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaPapel.obtenerColorTitulo(
            esOscuro
        )
        com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Terminal -> com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaTerminal.obtenerColorPrimario(
            esOscuro
        )
        com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Atardecer -> com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaAtardecer.obtenerColorTitulo(esOscuro)
        com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Oceano -> com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaOceano.obtenerColorTitulo(esOscuro)
        com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Bosque -> com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaBosque.obtenerColorTitulo(esOscuro)
        com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Dorado -> com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaDorado.OroMedio
        com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Fantasia -> com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaFantasia.obtenerColorTitulo(esOscuro)
        com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Dibujos -> com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaDibujos.obtenerColorTitulo(esOscuro)
        com.buenhijogames.zzzz.dominio.modelo.ModoVisual.CienciaFiccion -> com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaCienciaFiccion.ColorTitulo
        com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Vitral -> com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaVitral.obtenerColorTitulo(esOscuro)
        com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Steampunk -> com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaSteampunk.obtenerColorTitulo(esOscuro)
        com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Acuarela -> com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaAcuarela.obtenerColorTitulo(esOscuro)
        com.buenhijogames.zzzz.dominio.modelo.ModoVisual.AltoContraste -> com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaAltoContraste.obtenerColorTitulo(esOscuro)
    }

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        // Título y Botones
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            // Botón Sonido a la izquierda (solo en Modo Moderno)
            if (esModoModerno) {
                androidx.compose.material3.IconButton(
                    onClick = onCambiarSonido,
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .size(48.dp)
                ) {
                    Icon(
                        imageVector = if (sonidoHabilitado) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                        contentDescription = stringResource(
                            if (sonidoHabilitado) R.string.sound_on_desc else R.string.sound_off_desc
                        ),
                        tint = colorIcono,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }

            // Título "ZzzZ" Centrado
            if (modoVisual == com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Gradiente) {
                Text(
                    text = stringResource(R.string.app_name),
                    fontSize = 48.sp,
                    fontWeight = FontWeight.Bold,
                    style = androidx.compose.ui.text.TextStyle(
                        brush = com.buenhijogames.zzzz.presentacion.pantalla.componentes.obtenerGradienteTitulo()
                    ),
                    modifier = Modifier.align(Alignment.Center)
                )
            } else if (modoVisual == com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Caramelo) {
                Text(
                    text = stringResource(R.string.app_name),
                    fontSize = 48.sp,
                    fontWeight = FontWeight.Bold,
                    style = androidx.compose.ui.text.TextStyle(
                        brush = com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaCaramelo.obtenerGradienteTitulo()
                    ),
                    modifier = Modifier.align(Alignment.Center)
                )
            } else {
                Text(
                    text = stringResource(R.string.app_name),
                    fontSize = 48.sp,
                    fontWeight = FontWeight.Bold,
                    color = colorTitulo,
                    modifier = Modifier.align(Alignment.Center)
                )
            }

            // Botones a la derecha (Tema y Modo Visual)
            Row(
                modifier = Modifier.align(Alignment.CenterEnd),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                // Botón Modo Visual
                com.buenhijogames.zzzz.presentacion.pantalla.componentes.BotonModoVisual(
                    modoActual = modoVisual,
                    onCambiarModo = onCambiarModoVisual,
                    modifier = Modifier.size(48.dp)
                )

                // Botón Tema
                androidx.compose.material3.IconButton(
                    onClick = onCambiarTema,
                    modifier = Modifier.size(48.dp)
                ) {
                    val colorIconoTema =
                        if (modoVisual == com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Gradiente) {
                            // En modo gradiente, usar un color del gradiente del título
                            androidx.compose.ui.graphics.Color(0xFFFF6B6B) // Rojo coral del gradiente
                        } else if (modoVisual == com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Caramelo) {
                            androidx.compose.ui.graphics.Color(0xFFFF6B84)
                        } else if (modoVisual == com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Burbuja) {
                            com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaBurbuja.obtenerColorTitulo(
                                esOscuro
                            )
                        } else {
                            colorIcono
                        }

                    if (esOscuro) {
                        com.buenhijogames.zzzz.presentacion.pantalla.componentes.SolIcono(
                            color = colorIconoTema,
                            size = 32.dp
                        )
                    } else {
                        com.buenhijogames.zzzz.presentacion.pantalla.componentes.LunaIcono(
                            color = colorIconoTema,
                            size = 32.dp
                        )
                    }
                }
            }
        }

        // Nivel Actual
        val nivelStringId = when (estado.nivelActual) {
            com.buenhijogames.zzzz.dominio.modelo.NivelDificultad.NORMAL -> R.string.level_normal
            com.buenhijogames.zzzz.dominio.modelo.NivelDificultad.DIFICIL -> R.string.level_hard
            com.buenhijogames.zzzz.dominio.modelo.NivelDificultad.EXPERTO -> R.string.level_expert
            com.buenhijogames.zzzz.dominio.modelo.NivelDificultad.MAESTRO -> R.string.level_master
            com.buenhijogames.zzzz.dominio.modelo.NivelDificultad.IMPOSIBLE -> R.string.level_impossible
        }

        val etiquetaNivel = when {
            esModoModerno && estado.esRetoDiario ->
                "${stringResource(R.string.daily_challenge_badge)} • ${estado.tamanoTablero}×${estado.tamanoTablero}".uppercase()
            esModoModerno ->
                "${stringResource(R.string.level_label)} ${stringResource(nivelStringId)} • ${estado.tamanoTablero}×${estado.tamanoTablero}".uppercase()
            else ->
                "${stringResource(R.string.level_label)} ${stringResource(nivelStringId)}".uppercase()
        }

        Text(
            text = etiquetaNivel,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
            style = if (modoVisual == com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Gradiente) {
                androidx.compose.ui.text.TextStyle(
                    brush = com.buenhijogames.zzzz.presentacion.pantalla.componentes.obtenerGradienteNivel()
                )
            } else if (modoVisual == com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Caramelo) {
                androidx.compose.ui.text.TextStyle(
                    brush = com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaCaramelo.obtenerGradienteNivel()
                )
            } else {
                androidx.compose.ui.text.TextStyle(color = colorNivel)
            },
            letterSpacing = 2.sp
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Puntuación y Récord con tarjetas adaptativas + delta flotante
        Box(modifier = Modifier.fillMaxWidth()) {
            TarjetasPuntuacionAdaptativas(
                puntuacion = estado.puntuacion,
                record = estado.record,
                tituloPuntuacion = stringResource(R.string.score_label),
                tituloRecord = stringResource(R.string.high_score_label),
                modoVisual = modoVisual,
                esOscuro = esOscuro
            )

            androidx.compose.animation.AnimatedVisibility(
                visible = mostrarDeltaPuntos && estado.ultimaPuntuacionGanada > 0,
                enter = fadeIn() + slideInVertically { it / 2 },
                exit = fadeOut() + slideOutVertically { -it / 2 },
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 12.dp, top = 2.dp)
            ) {
                Text(
                    text = "+${estado.ultimaPuntuacionGanada}",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = colorTitulo
                )
            }
        }
    }
}

@Composable
private fun PieJuego(
    estado: EstadoJuego,
    viewModel: JuegoViewModel,
    esModoModerno: Boolean,
    onMostrarDialogoNuevo: () -> Unit,
    onCompartir: () -> Unit,
    onIrAPartidasGuardadas: () -> Unit,
    onVolverAlMenu: () -> Unit,
    modoVisual: com.buenhijogames.zzzz.dominio.modelo.ModoVisual
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        // Botones de acción
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Botón deshacer
            IconButtonConCirculoNeon(
                onClick = { viewModel.deshacer() },
                enabled = estado.puedeDeshacer,
                modoVisual = modoVisual,
                esModoModerno = esModoModerno,
                tipoBoton = "deshacer",
                colors = IconButtonDefaults.filledIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                    disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f)
                )
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Undo,
                    contentDescription = stringResource(R.string.undo_desc),
                    modifier = Modifier.size(26.dp)
                )
            }

            // Botón comodín salvavidas (solo en Modo Moderno, 1 uso por partida)
            if (esModoModerno) {
                val hayFichasSuficientes = estado.tablero.flatten().count { it != null } > 2
                IconButtonConCirculoNeon(
                    onClick = { viewModel.usarComodinSalvavidas() },
                    enabled = estado.comodinDisponible && !estado.finDelJuego && hayFichasSuficientes,
                    modoVisual = modoVisual,
                    esModoModerno = esModoModerno,
                    tipoBoton = "nuevo",
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                        contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                        disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                        disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoFixHigh,
                        contentDescription = stringResource(R.string.lifeline_desc),
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            // Botón nuevo juego (icono)
            IconButtonConCirculoNeon(
                onClick = onMostrarDialogoNuevo,
                modoVisual = modoVisual,
                esModoModerno = esModoModerno,
                tipoBoton = "nuevo",
                colors = IconButtonDefaults.filledIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = stringResource(R.string.new_game_desc),
                    modifier = Modifier.size(26.dp)
                )
            }

            // Botón partidas guardadas
            IconButtonConCirculoNeon(
                onClick = {
                    viewModel.guardarPartidaComoGuardada()
                    onIrAPartidasGuardadas()
                },
                modoVisual = modoVisual,
                esModoModerno = esModoModerno,
                tipoBoton = "guardadas",
                colors = IconButtonDefaults.filledIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                    contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                )
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.List,
                    contentDescription = stringResource(R.string.saved_games_desc),
                    modifier = Modifier.size(26.dp)
                )
            }

            // Botón compartir tablero en cualquier momento
            IconButtonConCirculoNeon(
                onClick = onCompartir,
                modoVisual = modoVisual,
                esModoModerno = esModoModerno,
                tipoBoton = "guardadas",
                colors = IconButtonDefaults.filledIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                )
            ) {
                Icon(
                    imageVector = Icons.Default.Share,
                    contentDescription = stringResource(R.string.share_button),
                    modifier = Modifier.size(24.dp)
                )
            }

            // Botón ir al menú
            IconButtonConCirculoNeon(
                onClick = {
                    viewModel.guardarPartidaComoGuardada()
                    onVolverAlMenu()
                },
                modoVisual = modoVisual,
                esModoModerno = esModoModerno,
                tipoBoton = "menu",
                colors = IconButtonDefaults.filledIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            ) {
                Icon(
                    imageVector = Icons.Default.Home,
                    contentDescription = stringResource(R.string.menu_desc),
                    modifier = Modifier.size(26.dp)
                )
            }
        }

        // Mensaje clásico de fin de juego en Modo Tradicional
        if (!esModoModerno && estado.finDelJuego) {
            Spacer(modifier = Modifier.height(16.dp))
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer
                )
            ) {
                Text(
                    text = stringResource(R.string.game_over_title),
                    modifier = Modifier.padding(16.dp),
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

    }
}

/**
 * Botón de icono con círculo de neón opcional y gradientes.
 * Envuelve un FilledIconButton estándar y añade efectos según el modo visual:
 * - Modo Neon: círculo de neón con botón transparente
 * - Modo Gradiente: fondo con gradiente específico por tipo de botón
 */
@Composable
private fun IconButtonConCirculoNeon(
    onClick: () -> Unit,
    enabled: Boolean = true,
    modoVisual: com.buenhijogames.zzzz.dominio.modelo.ModoVisual,
    esModoModerno: Boolean = false,
    colors: androidx.compose.material3.IconButtonColors,
    tipoBoton: String = "default", // "deshacer", "nuevo", "guardadas", "menu"
    icon: @Composable () -> Unit
) {
    if (esModoModerno) {
        val esOscuro = com.buenhijogames.zzzz.ui.theme.LocalEsModoOscuro.current
        val tokens = com.buenhijogames.zzzz.presentacion.pantalla.componentes.obtenerEstiloVisualApp(modoVisual, esOscuro)
        val interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
        val presionado by interactionSource.collectIsPressedAsState()
        val escala by androidx.compose.animation.core.animateFloatAsState(
            targetValue = if (presionado && enabled) 0.90f else 1f,
            animationSpec = androidx.compose.animation.core.spring(
                stiffness = androidx.compose.animation.core.Spring.StiffnessMedium
            ),
            label = "escalaIcono"
        )
        val alphaIcono = if (enabled) 1f else 0.28f
        val alphaBorde = if (enabled) 0.78f else 0.22f
        val colorIcono = tokens.colorAcento.copy(alpha = alphaIcono)
        val colorBorde = tokens.colorBorde.copy(alpha = alphaBorde)

        Box(
            modifier = Modifier
                .size(50.dp)
                .graphicsLayer {
                    scaleX = escala
                    scaleY = escala
                }
                .clickable(
                    enabled = enabled,
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = onClick
                ),
            contentAlignment = Alignment.Center
        ) {
            androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val centro = androidx.compose.ui.geometry.Offset(w / 2f, h / 2f)
                val radio = size.minDimension / 2.25f

                when (modoVisual) {
                    com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Retro,
                    com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Terminal -> {
                        val pad = 4.dp.toPx()
                        drawRect(
                            color = colorBorde,
                            topLeft = androidx.compose.ui.geometry.Offset(pad, pad),
                            size = androidx.compose.ui.geometry.Size(w - pad * 2, h - pad * 2),
                            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.8.dp.toPx())
                        )
                    }

                    com.buenhijogames.zzzz.dominio.modelo.ModoVisual.CienciaFiccion -> {
                        val pad = 3.dp.toPx()
                        val cut = 9.dp.toPx()
                        val oct = androidx.compose.ui.graphics.Path().apply {
                            moveTo(pad + cut, pad)
                            lineTo(w - pad - cut, pad)
                            lineTo(w - pad, pad + cut)
                            lineTo(w - pad, h - pad - cut)
                            lineTo(w - pad - cut, h - pad)
                            lineTo(pad + cut, h - pad)
                            lineTo(pad, h - pad - cut)
                            lineTo(pad, pad + cut)
                            close()
                        }
                        drawPath(
                            path = oct,
                            color = colorBorde,
                            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.6.dp.toPx())
                        )
                    }

                    com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Neon -> {
                        drawCircle(
                            color = colorBorde.copy(alpha = alphaBorde * 0.3f),
                            radius = radio,
                            center = centro,
                            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 4.5.dp.toPx())
                        )
                        drawCircle(
                            color = colorBorde,
                            radius = radio,
                            center = centro,
                            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.6.dp.toPx())
                        )
                    }

                    com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Burbuja -> {
                        drawCircle(
                            color = colorBorde,
                            radius = radio,
                            center = centro,
                            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.6.dp.toPx())
                        )
                        drawArc(
                            color = Color.White.copy(alpha = if (enabled) 0.55f else 0.15f),
                            startAngle = 205f,
                            sweepAngle = 55f,
                            useCenter = false,
                            topLeft = androidx.compose.ui.geometry.Offset(centro.x - radio * 0.72f, centro.y - radio * 0.72f),
                            size = androidx.compose.ui.geometry.Size(radio * 1.44f, radio * 1.44f),
                            style = androidx.compose.ui.graphics.drawscope.Stroke(
                                width = 2.dp.toPx(),
                                cap = androidx.compose.ui.graphics.StrokeCap.Round
                            )
                        )
                    }

                    com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Dibujos -> {
                        drawCircle(
                            color = colorBorde,
                            radius = radio,
                            center = centro,
                            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.2.dp.toPx())
                        )
                    }

                    else -> {
                        drawCircle(
                            color = colorBorde,
                            radius = radio,
                            center = centro,
                            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.5.dp.toPx())
                        )
                    }
                }
            }

            androidx.compose.runtime.CompositionLocalProvider(
                androidx.compose.material3.LocalContentColor provides colorIcono
            ) {
                icon()
            }
        }
        return
    }

    Box(
        modifier = Modifier.size(56.dp),
        contentAlignment = Alignment.Center
    ) {
        // Círculo de neón si está en modo neon
        if (modoVisual is com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Neon) {
            androidx.compose.foundation.Canvas(modifier = Modifier.size(56.dp)) {
                val center = androidx.compose.ui.geometry.Offset(size.width / 2, size.height / 2)
                val radioCirculo = size.minDimension / 2.2f
                val grosorBorde = 3f
                val colorNeon = androidx.compose.ui.graphics.Color(0xFF00FFFF) // Cyan

                // Efecto glow (2 capas)
                for (i in 2 downTo 1) {
                    val grosorGlow = grosorBorde * (1 + i * 0.5f)
                    val alphaGlow = 0.2f / i

                    drawCircle(
                        color = colorNeon.copy(alpha = alphaGlow),
                        radius = radioCirculo,
                        center = center,
                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = grosorGlow)
                    )
                }

                // Círculo principal
                drawCircle(
                    color = colorNeon,
                    radius = radioCirculo,
                    center = center,
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = grosorBorde)
                )
            }
        }

        // Botón de icono con colores según modo visual
        if (modoVisual is com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Gradiente) {
            // Modo Gradiente: usar Box con gradiente de fondo
            val gradiente = when (tipoBoton) {
                "deshacer" -> com.buenhijogames.zzzz.presentacion.pantalla.componentes.obtenerGradienteBotonDeshacer()
                "nuevo" -> com.buenhijogames.zzzz.presentacion.pantalla.componentes.obtenerGradienteBotonNuevoJuego()
                "guardadas" -> com.buenhijogames.zzzz.presentacion.pantalla.componentes.obtenerGradienteBotonPartidasGuardadas()
                "menu" -> com.buenhijogames.zzzz.presentacion.pantalla.componentes.obtenerGradienteBotonMenu()
                else -> com.buenhijogames.zzzz.presentacion.pantalla.componentes.obtenerGradienteBotonNuevoJuego()
            }

            val gradienteConOpacidad = if (!enabled) {
                // Aplicar opacidad al gradiente cuando está deshabilitado
                androidx.compose.ui.graphics.Brush.linearGradient(
                    colors = listOf(
                        androidx.compose.ui.graphics.Color(0xFF667EEA).copy(alpha = 0.38f),
                        androidx.compose.ui.graphics.Color(0xFF64B5F6).copy(alpha = 0.38f)
                    )
                )
            } else {
                gradiente
            }

            Box(
                modifier = Modifier
                    .size(56.dp)
                    .background(
                        gradienteConOpacidad,
                        shape = androidx.compose.foundation.shape.CircleShape
                    )
                    .clickable(
                        enabled = enabled,
                        onClick = onClick
                    ),
                contentAlignment = Alignment.Center
            ) {
                // Color del icono con contraste
                val colorIcono = Color.White
                Box(modifier = Modifier.graphicsLayer {
                    alpha = if (enabled) 1f else 0.5f
                }) {
                    androidx.compose.runtime.CompositionLocalProvider(
                        androidx.compose.material3.LocalContentColor provides colorIcono
                    ) {
                        icon()
                    }
                }
            }
        } else if (modoVisual is com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Cristal) {
            // Modo Cristal: usar Box con efecto glassmorphism
            val colorBoton = when (tipoBoton) {
                "deshacer" -> com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaCristal.obtenerColorBotonDeshacer()
                "nuevo" -> com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaCristal.obtenerColorBotonNuevoJuego()
                "guardadas" -> com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaCristal.obtenerColorBotonPartidasGuardadas()
                "menu" -> com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaCristal.obtenerColorBotonMenu()
                else -> com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaCristal.obtenerColorBotonNuevoJuego()
            }

            androidx.compose.foundation.Canvas(
                modifier = Modifier
                    .size(56.dp)
                    .clickable(
                        enabled = enabled,
                        onClick = onClick
                    )
            ) {
                val center = androidx.compose.ui.geometry.Offset(size.width / 2, size.height / 2)
                val radio = size.minDimension / 2

                // Fondo semi-transparente
                val alphaFondo = if (enabled) 0.25f else 0.15f
                drawCircle(
                    color = colorBoton.copy(alpha = alphaFondo),
                    radius = radio,
                    center = center
                )

                // Borde brillante
                val alphaBorde = if (enabled) 0.6f else 0.3f
                drawCircle(
                    color = colorBoton.copy(alpha = alphaBorde),
                    radius = radio,
                    center = center,
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.dp.toPx())
                )
            }

            // Icono con color calculado para contraste
            Box(
                modifier = Modifier.size(56.dp),
                contentAlignment = Alignment.Center
            ) {
                val colorIcono =
                    CalculadorContraste.obtenerColorTextoParaGradiente(listOf(colorBoton))
                Box(modifier = Modifier.graphicsLayer {
                    // Aplicar opacidad si está deshabilitado
                    alpha = if (enabled) 1f else 0.38f
                }) {
                    androidx.compose.runtime.CompositionLocalProvider(
                        androidx.compose.material3.LocalContentColor provides colorIcono
                    ) {
                        icon()
                    }
                }
            }
        } else if (modoVisual is com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Caramelo) {
            val esOscuro = com.buenhijogames.zzzz.ui.theme.LocalEsModoOscuro.current
            val colorBoton = when (tipoBoton) {
                "deshacer" -> com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaCaramelo.obtenerColorBotonDeshacer(
                    esOscuro
                )

                "nuevo" -> com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaCaramelo.obtenerColorBotonNuevoJuego(
                    esOscuro
                )

                "guardadas" -> com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaCaramelo.obtenerColorBotonPartidasGuardadas(
                    esOscuro
                )

                "menu" -> com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaCaramelo.obtenerColorBotonMenu(
                    esOscuro
                )

                else -> com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaCaramelo.obtenerColorBotonNuevoJuego(
                    esOscuro
                )
            }

            Box(
                modifier = Modifier
                    .size(56.dp)
                    .background(
                        color = if (enabled) colorBoton else colorBoton.copy(alpha = 0.38f),
                        shape = androidx.compose.foundation.shape.CircleShape
                    )
                    .clickable(
                        enabled = enabled,
                        onClick = onClick
                    ),
                contentAlignment = Alignment.Center
            ) {
                val colorIcono = Color.White
                Box(modifier = Modifier.graphicsLayer {
                    alpha = if (enabled) 1f else 0.5f
                }) {
                    androidx.compose.runtime.CompositionLocalProvider(
                        androidx.compose.material3.LocalContentColor provides colorIcono
                    ) {
                        icon()
                    }
                }
            }
        } else if (modoVisual is com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Burbuja) {
            val esOscuro = com.buenhijogames.zzzz.ui.theme.LocalEsModoOscuro.current
            val colorBoton = when (tipoBoton) {
                "deshacer" -> com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaBurbuja.obtenerColorBotonDeshacer(
                    esOscuro
                )

                "nuevo" -> com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaBurbuja.obtenerColorBotonNuevoJuego(
                    esOscuro
                )

                "guardadas" -> com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaBurbuja.obtenerColorBotonPartidasGuardadas(
                    esOscuro
                )

                "menu" -> com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaBurbuja.obtenerColorBotonMenu(
                    esOscuro
                )

                else -> com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaBurbuja.obtenerColorBotonNuevoJuego(
                    esOscuro
                )
            }

            Box(
                modifier = Modifier
                    .size(56.dp)
                    .background(
                        color = if (enabled) colorBoton.copy(alpha = 0.5f) else colorBoton.copy(
                            alpha = 0.2f
                        ),
                        shape = androidx.compose.foundation.shape.CircleShape
                    )
                    .clickable(
                        enabled = enabled,
                        onClick = onClick
                    ),
                contentAlignment = Alignment.Center
            ) {
                val colorIcono =
                    if (esOscuro) Color.White else Color(0xFF1E3B4D) // Texto oscuro en fondo claro
                Box(modifier = Modifier.graphicsLayer {
                    alpha = if (enabled) 1f else 0.5f
                }) {
                    androidx.compose.runtime.CompositionLocalProvider(androidx.compose.material3.LocalContentColor provides colorIcono) {
                        icon()
                    }
                }
            }
        } else if (modoVisual is com.buenhijogames.zzzz.dominio.modelo.ModoVisual.BlancoPuro) {
            val esOscuro = com.buenhijogames.zzzz.ui.theme.LocalEsModoOscuro.current
            val fondoBtn = com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaBlancoPuro.obtenerFondoPantalla(esOscuro)
            val bordeBtn = com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaBlancoPuro.obtenerColorBordeUI(esOscuro)
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .background(
                        color = fondoBtn,
                        shape = androidx.compose.foundation.shape.CircleShape
                    )
                    .clickable(enabled = enabled, onClick = onClick),
                contentAlignment = Alignment.Center
            ) {
                androidx.compose.foundation.Canvas(modifier = Modifier.size(56.dp)) {
                    drawCircle(
                        color = bordeBtn.copy(
                            alpha = if (enabled) 0.9f else 0.25f
                        ),
                        radius = size.minDimension / 2.2f,
                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.dp.toPx())
                    )
                }
                androidx.compose.runtime.CompositionLocalProvider(
                    androidx.compose.material3.LocalContentColor provides bordeBtn.copy(
                        alpha = if (enabled) 1f else 0.3f
                    )
                ) {
                    icon()
                }
            }
        } else if (modoVisual is com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Terminal) {
            val esOscuro = com.buenhijogames.zzzz.ui.theme.LocalEsModoOscuro.current
            val colorFosforo = com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaTerminal.obtenerColorPrimario(esOscuro)
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clickable(enabled = enabled, onClick = onClick),
                contentAlignment = Alignment.Center
            ) {
                androidx.compose.foundation.Canvas(modifier = Modifier.size(52.dp)) {
                    drawRect(
                        color = colorFosforo.copy(alpha = if (enabled) 1f else 0.3f),
                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.dp.toPx())
                    )
                }
                androidx.compose.runtime.CompositionLocalProvider(
                    androidx.compose.material3.LocalContentColor provides colorFosforo.copy(
                        alpha = if (enabled) 1f else 0.35f
                    )
                ) {
                    icon()
                }
            }
        } else {
            // Modos Clásico, Neon, Galaxia, Papel, Retro
            val esOscuro = com.buenhijogames.zzzz.ui.theme.LocalEsModoOscuro.current
            val coloresFinales = when (modoVisual) {
                is com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Neon -> {
                    IconButtonDefaults.filledIconButtonColors(
                        containerColor = androidx.compose.ui.graphics.Color.Transparent,
                        contentColor = androidx.compose.ui.graphics.Color(0xFF00FFFF),
                        disabledContainerColor = androidx.compose.ui.graphics.Color.Transparent,
                        disabledContentColor = androidx.compose.ui.graphics.Color(0xFF00FFFF)
                            .copy(alpha = 0.38f)
                    )
                }
                is com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Galaxia -> {
                    IconButtonDefaults.filledIconButtonColors(
                        containerColor = com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaGalaxia.obtenerColorBoton(esOscuro),
                        contentColor = com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaGalaxia.obtenerColorTitulo(esOscuro),
                        disabledContainerColor = com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaGalaxia.obtenerColorBoton(esOscuro).copy(alpha = 0.4f),
                        disabledContentColor = com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaGalaxia.obtenerColorTitulo(esOscuro).copy(alpha = 0.35f)
                    )
                }
                is com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Papel -> {
                    IconButtonDefaults.filledIconButtonColors(
                        containerColor = com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaPapel.obtenerColorTarjeta(esOscuro),
                        contentColor = com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaPapel.obtenerColorTitulo(esOscuro),
                        disabledContainerColor = com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaPapel.obtenerColorTarjeta(esOscuro).copy(alpha = 0.5f),
                        disabledContentColor = com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaPapel.obtenerColorTitulo(esOscuro).copy(alpha = 0.35f)
                    )
                }
                is com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Atardecer -> {
                    IconButtonDefaults.filledIconButtonColors(
                        containerColor = com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaAtardecer.obtenerColorTarjeta(esOscuro),
                        contentColor = com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaAtardecer.obtenerColorTitulo(esOscuro),
                        disabledContainerColor = com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaAtardecer.obtenerColorTarjeta(esOscuro).copy(alpha = 0.5f),
                        disabledContentColor = com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaAtardecer.obtenerColorTitulo(esOscuro).copy(alpha = 0.35f)
                    )
                }
                is com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Oceano -> {
                    IconButtonDefaults.filledIconButtonColors(
                        containerColor = com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaOceano.obtenerColorTarjeta(esOscuro),
                        contentColor = com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaOceano.obtenerColorTitulo(esOscuro),
                        disabledContainerColor = com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaOceano.obtenerColorTarjeta(esOscuro).copy(alpha = 0.5f),
                        disabledContentColor = com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaOceano.obtenerColorTitulo(esOscuro).copy(alpha = 0.35f)
                    )
                }
                is com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Bosque -> {
                    IconButtonDefaults.filledIconButtonColors(
                        containerColor = com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaBosque.obtenerColorTarjeta(esOscuro),
                        contentColor = com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaBosque.obtenerColorTitulo(esOscuro),
                        disabledContainerColor = com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaBosque.obtenerColorTarjeta(esOscuro).copy(alpha = 0.5f),
                        disabledContentColor = com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaBosque.obtenerColorTitulo(esOscuro).copy(alpha = 0.35f)
                    )
                }
                is com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Dorado -> {
                    IconButtonDefaults.filledIconButtonColors(
                        containerColor = com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaDorado.obtenerColorTarjeta(esOscuro),
                        contentColor = com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaDorado.obtenerColorTitulo(esOscuro),
                        disabledContainerColor = com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaDorado.obtenerColorTarjeta(esOscuro).copy(alpha = 0.5f),
                        disabledContentColor = com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaDorado.obtenerColorTitulo(esOscuro).copy(alpha = 0.35f)
                    )
                }
                is com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Fantasia -> {
                    IconButtonDefaults.filledIconButtonColors(
                        containerColor = com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaFantasia.obtenerColorTarjeta(esOscuro),
                        contentColor = com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaFantasia.obtenerColorTitulo(esOscuro),
                        disabledContainerColor = com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaFantasia.obtenerColorTarjeta(esOscuro).copy(alpha = 0.5f),
                        disabledContentColor = com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaFantasia.obtenerColorTitulo(esOscuro).copy(alpha = 0.35f)
                    )
                }
                is com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Dibujos -> {
                    IconButtonDefaults.filledIconButtonColors(
                        containerColor = com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaDibujos.obtenerColorTarjeta(esOscuro),
                        contentColor = com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaDibujos.obtenerColorTitulo(esOscuro),
                        disabledContainerColor = com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaDibujos.obtenerColorTarjeta(esOscuro).copy(alpha = 0.5f),
                        disabledContentColor = com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaDibujos.obtenerColorTitulo(esOscuro).copy(alpha = 0.35f)
                    )
                }
                is com.buenhijogames.zzzz.dominio.modelo.ModoVisual.CienciaFiccion -> {
                    IconButtonDefaults.filledIconButtonColors(
                        containerColor = com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaCienciaFiccion.obtenerColorTarjeta(esOscuro),
                        contentColor = com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaCienciaFiccion.obtenerColorTitulo(esOscuro),
                        disabledContainerColor = com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaCienciaFiccion.obtenerColorTarjeta(esOscuro).copy(alpha = 0.5f),
                        disabledContentColor = com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaCienciaFiccion.obtenerColorTitulo(esOscuro).copy(alpha = 0.35f)
                    )
                }
                is com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Vitral -> {
                    IconButtonDefaults.filledIconButtonColors(
                        containerColor = com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaVitral.obtenerColorTarjeta(esOscuro),
                        contentColor = com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaVitral.obtenerColorTitulo(esOscuro),
                        disabledContainerColor = com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaVitral.obtenerColorTarjeta(esOscuro).copy(alpha = 0.5f),
                        disabledContentColor = com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaVitral.obtenerColorTitulo(esOscuro).copy(alpha = 0.35f)
                    )
                }
                is com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Steampunk -> {
                    IconButtonDefaults.filledIconButtonColors(
                        containerColor = com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaSteampunk.obtenerColorTarjeta(esOscuro),
                        contentColor = com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaSteampunk.obtenerColorTitulo(esOscuro),
                        disabledContainerColor = com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaSteampunk.obtenerColorTarjeta(esOscuro).copy(alpha = 0.5f),
                        disabledContentColor = com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaSteampunk.obtenerColorTitulo(esOscuro).copy(alpha = 0.35f)
                    )
                }
                is com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Acuarela -> {
                    IconButtonDefaults.filledIconButtonColors(
                        containerColor = com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaAcuarela.obtenerColorTarjeta(esOscuro),
                        contentColor = com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaAcuarela.obtenerColorTitulo(esOscuro),
                        disabledContainerColor = com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaAcuarela.obtenerColorTarjeta(esOscuro).copy(alpha = 0.5f),
                        disabledContentColor = com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaAcuarela.obtenerColorTitulo(esOscuro).copy(alpha = 0.35f)
                    )
                }
                is com.buenhijogames.zzzz.dominio.modelo.ModoVisual.AltoContraste -> {
                    IconButtonDefaults.filledIconButtonColors(
                        containerColor = com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaAltoContraste.obtenerColorTarjeta(esOscuro),
                        contentColor = com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaAltoContraste.obtenerColorTitulo(esOscuro),
                        disabledContainerColor = com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaAltoContraste.obtenerColorTarjeta(esOscuro).copy(alpha = 0.5f),
                        disabledContentColor = com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaAltoContraste.obtenerColorTitulo(esOscuro).copy(alpha = 0.35f)
                    )
                }
                else -> colors
            }

            FilledIconButton(
                onClick = onClick,
                enabled = enabled,
                modifier = Modifier.size(56.dp),
                colors = coloresFinales
            ) {
                icon()
            }
        }
    }
}

