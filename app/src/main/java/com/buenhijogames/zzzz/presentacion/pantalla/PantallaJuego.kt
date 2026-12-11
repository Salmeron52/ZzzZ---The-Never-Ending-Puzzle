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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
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
import com.buenhijogames.zzzz.presentacion.pantalla.componentes.obtenerGradienteTarjeta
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
    val conversorLetras = remember { ConversorLetras() }
    val haptic = LocalHapticFeedback.current
    val focusRequester = remember { FocusRequester() }

    var mostrarDialogoNuevoJuego by remember { mutableStateOf(false) }
    var mostrarSelectorModoVisual by remember { mutableStateOf(false) }
    var mostrarDeltaPuntos by remember { mutableStateOf(false) }

    // Feedback háptico y animación "+puntos" al fusionar fichas
    LaunchedEffect(estado.contadorMovimientos) {
        if (estado.contadorMovimientos > 0 && estado.ultimaPuntuacionGanada > 0) {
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

    LaunchedEffect(Unit) {
        runCatching { focusRequester.requestFocus() }
    }

    val fichaMaximaEtiqueta = remember(estado.tablero) {
        val maxValor = estado.tablero.flatten().filterNotNull().maxOfOrNull { it.valor } ?: 1
        conversorLetras.obtenerEtiqueta(maxValor)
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
                } else {
                    val colorFondo = when (modoVisual) {
                        com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Clasico -> MaterialTheme.colorScheme.background
                        com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Neon -> {
                            if (esOscuro) androidx.compose.ui.graphics.Color(0xFF000000)
                            else androidx.compose.ui.graphics.Color(0xFF0D0D0D)
                        }
                        com.buenhijogames.zzzz.dominio.modelo.ModoVisual.BlancoPuro -> {
                            com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaBlancoPuro.FondoPantalla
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
                    val isLandscape = maxWidth > maxHeight

                    if (isLandscape) {
                        // Diseño Horizontal (Landscape)
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Panel Izquierdo (Info + Controles)
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .verticalScroll(rememberScrollState()), // Scroll por si acaso en landscape pequeños
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                EncabezadoJuego(
                                    estado = estado,
                                    esOscuro = esOscuro,
                                    modoVisual = modoVisual,
                                    mostrarDeltaPuntos = mostrarDeltaPuntos,
                                    onCambiarTema = { temaViewModel.cambiarTema() },
                                    onCambiarModoVisual = { mostrarSelectorModoVisual = true }
                                )
                                Spacer(modifier = Modifier.height(24.dp))
                                PieJuego(
                                    estado = estado,
                                    viewModel = viewModel,
                                    onMostrarDialogoNuevo = { mostrarDialogoNuevoJuego = true },
                                    onIrAPartidasGuardadas = onIrAPartidasGuardadas,
                                    onVolverAlMenu = onVolverAlMenu,
                                    modoVisual = modoVisual
                                )
                            }

                            Spacer(modifier = Modifier.width(24.dp))

                            // Panel Derecho (Tablero + Tagline)
                            BoxWithConstraints(
                                modifier = Modifier
                                    .weight(1.4f)
                                    .fillMaxHeight(),
                                contentAlignment = Alignment.Center
                            ) {
                                val tamanoTablero = min(maxWidth, maxHeight * 0.9f)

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
                                        if (estado.finDelJuego) {
                                            com.buenhijogames.zzzz.presentacion.pantalla.componentes.OverlayFinJuego(
                                                puntuacion = estado.puntuacion,
                                                fichaMaximaEtiqueta = fichaMaximaEtiqueta,
                                                esNuevoRecord = estado.esNuevoRecord,
                                                puedeDeshacer = estado.puedeDeshacer,
                                                onReintentar = { viewModel.iniciarNuevoJuego(estado.nivelActual) },
                                                onDeshacer = { viewModel.deshacer() }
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
                        // Diseño Vertical (Portrait)
                        Column(
                            modifier = Modifier
                                .fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            EncabezadoJuego(
                                estado = estado,
                                esOscuro = esOscuro,
                                modoVisual = modoVisual,
                                mostrarDeltaPuntos = mostrarDeltaPuntos,
                                onCambiarTema = { temaViewModel.cambiarTema() },
                                onCambiarModoVisual = { mostrarSelectorModoVisual = true }
                            )

                            Spacer(modifier = Modifier.height(24.dp))

                            PieJuego(
                                estado = estado,
                                viewModel = viewModel,
                                onMostrarDialogoNuevo = { mostrarDialogoNuevoJuego = true },
                                onIrAPartidasGuardadas = onIrAPartidasGuardadas,
                                onVolverAlMenu = onVolverAlMenu,
                                modoVisual = modoVisual
                            )

                            Spacer(modifier = Modifier.height(24.dp))

                            // Tablero
                            Box(
                                modifier = Modifier.weight(1f, fill = false),
                                contentAlignment = Alignment.Center
                            ) {
                                Box(modifier = Modifier.fillMaxWidth()) {
                                    TableroComposable(
                                        tablero = estado.tablero,
                                        conversorLetras = conversorLetras,
                                        modoVisual = modoVisual,
                                        direccion = estado.ultimaDireccion,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    if (estado.finDelJuego) {
                                        com.buenhijogames.zzzz.presentacion.pantalla.componentes.OverlayFinJuego(
                                            puntuacion = estado.puntuacion,
                                            fichaMaximaEtiqueta = fichaMaximaEtiqueta,
                                            esNuevoRecord = estado.esNuevoRecord,
                                            puedeDeshacer = estado.puedeDeshacer,
                                            onReintentar = { viewModel.iniciarNuevoJuego(estado.nivelActual) },
                                            onDeshacer = { viewModel.deshacer() },
                                            modifier = Modifier.matchParentSize()
                                        )
                                    }
                                }
                            }

                            // Tagline en la parte inferior
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = stringResource(R.string.game_tagline),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Light,
                                color = colorTagline,
                                textAlign = TextAlign.Center,
                                letterSpacing = 2.sp
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                    }
                }
            }
        }
    }

    // Selector visual de modos con vista previa
    if (mostrarSelectorModoVisual) {
        com.buenhijogames.zzzz.presentacion.pantalla.componentes.SelectorModoVisualSheet(
            modoActual = modoVisual,
            onSeleccionarModo = { nuevoModo -> temaViewModel.cambiarModoVisual(nuevoModo) },
            onDismiss = { mostrarSelectorModoVisual = false }
        )
    }

    // Diálogo de selección de nivel para nuevo juego
    if (mostrarDialogoNuevoJuego) {
        com.buenhijogames.zzzz.presentacion.pantalla.componentes.DialogoSeleccionNivel(
            titulo = stringResource(R.string.new_game_title),
            mensajeAdvertencia = stringResource(R.string.new_game_confirmation),
            textoCancelar = stringResource(R.string.cancel),
            onNivelSeleccionado = { nivel ->
                viewModel.iniciarNuevoJuego(nivel)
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
    mostrarDeltaPuntos: Boolean,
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

        com.buenhijogames.zzzz.dominio.modelo.ModoVisual.BlancoPuro -> com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaBlancoPuro.ColorTitulo
        com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Galaxia -> com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaGalaxia.ColorTitulo
        com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Papel -> com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaPapel.obtenerColorTitulo(
            esOscuro
        )
        com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Terminal -> com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaTerminal.obtenerColorPrimario(
            esOscuro
        )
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

        com.buenhijogames.zzzz.dominio.modelo.ModoVisual.BlancoPuro -> com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaBlancoPuro.ColorNivel
        com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Galaxia -> com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaGalaxia.ColorNivel
        com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Papel -> com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaPapel.obtenerColorNivel(
            esOscuro
        )
        com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Terminal -> com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaTerminal.obtenerColorSecundario(
            esOscuro
        )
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

        com.buenhijogames.zzzz.dominio.modelo.ModoVisual.BlancoPuro -> com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaBlancoPuro.ColorTitulo
        com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Galaxia -> com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaGalaxia.ColorTitulo
        com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Papel -> com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaPapel.obtenerColorTitulo(
            esOscuro
        )
        com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Terminal -> com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaTerminal.obtenerColorPrimario(
            esOscuro
        )
    }

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        // Título y Botones
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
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

        Text(
            text = "${stringResource(R.string.level_label)} ${stringResource(nivelStringId)}".uppercase(),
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
    onMostrarDialogoNuevo: () -> Unit,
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
                    modifier = Modifier.size(28.dp)
                )
            }

            // Botón nuevo juego (icono)
            IconButtonConCirculoNeon(
                onClick = onMostrarDialogoNuevo,
                modoVisual = modoVisual,
                tipoBoton = "nuevo",
                colors = IconButtonDefaults.filledIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = stringResource(R.string.new_game_desc),
                    modifier = Modifier.size(28.dp)
                )
            }

            // Botón partidas guardadas
            IconButtonConCirculoNeon(
                onClick = {
                    viewModel.guardarPartidaComoGuardada()
                    onIrAPartidasGuardadas()
                },
                modoVisual = modoVisual,
                tipoBoton = "guardadas",
                colors = IconButtonDefaults.filledIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                    contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                )
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.List,
                    contentDescription = stringResource(R.string.saved_games_desc),
                    modifier = Modifier.size(28.dp)
                )
            }

            // Botón ir al menú
            IconButtonConCirculoNeon(
                onClick = {
                    viewModel.guardarPartidaComoGuardada()
                    onVolverAlMenu()
                },
                modoVisual = modoVisual,
                tipoBoton = "menu",
                colors = IconButtonDefaults.filledIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            ) {
                Icon(
                    imageVector = Icons.Default.Home,
                    contentDescription = stringResource(R.string.menu_desc),
                    modifier = Modifier.size(28.dp)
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
    colors: androidx.compose.material3.IconButtonColors,
    tipoBoton: String = "default", // "deshacer", "nuevo", "guardadas", "menu"
    icon: @Composable () -> Unit
) {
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
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .background(
                        color = com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaBlancoPuro.FondoPantalla,
                        shape = androidx.compose.foundation.shape.CircleShape
                    )
                    .clickable(enabled = enabled, onClick = onClick),
                contentAlignment = Alignment.Center
            ) {
                androidx.compose.foundation.Canvas(modifier = Modifier.size(56.dp)) {
                    drawCircle(
                        color = com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaBlancoPuro.ColorBordeUI.copy(
                            alpha = if (enabled) 0.9f else 0.25f
                        ),
                        radius = size.minDimension / 2.2f,
                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.dp.toPx())
                    )
                }
                androidx.compose.runtime.CompositionLocalProvider(
                    androidx.compose.material3.LocalContentColor provides com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaBlancoPuro.ColorBordeUI.copy(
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
                        containerColor = com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaGalaxia.ColorBoton,
                        contentColor = com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaGalaxia.ColorTitulo,
                        disabledContainerColor = com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaGalaxia.ColorBoton.copy(alpha = 0.4f),
                        disabledContentColor = com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaGalaxia.ColorTitulo.copy(alpha = 0.35f)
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

/**
 * Tarjetas de puntuación adaptativas que se ajustan a números muy grandes.
 * - Las tarjetas ocupan el espacio disponible equitativamente
 * - Los números se formatean con separadores de miles
 * - El tamaño de fuente se reduce para números muy largos
 */
@Composable
private fun TarjetasPuntuacionAdaptativas(
    puntuacion: Long,
    record: Long,
    tituloPuntuacion: String,
    tituloRecord: String,
    modoVisual: com.buenhijogames.zzzz.dominio.modelo.ModoVisual,
    esOscuro: Boolean
) {
    // Determinar el número más largo para calcular el tamaño de fuente
    val maxDigitos = maxOf(puntuacion.toString().length, record.toString().length)

    // Tamaño de fuente adaptativo según dígitos
    val fontSize = when {
        maxDigitos <= 5 -> 20.sp   // Hasta 99,999
        maxDigitos <= 7 -> 18.sp   // Hasta 9,999,999
        maxDigitos <= 9 -> 15.sp   // Hasta 999,999,999
        maxDigitos <= 11 -> 13.sp  // Hasta 99,999,999,999
        else -> 11.sp              // Más de 100 billones
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        TarjetaPuntuacionAdaptativa(
            titulo = tituloPuntuacion,
            valor = puntuacion,
            fontSize = fontSize,
            modoVisual = modoVisual,
            esOscuro = esOscuro,
            modifier = Modifier.weight(1f)
        )
        TarjetaPuntuacionAdaptativa(
            titulo = tituloRecord,
            valor = record,
            fontSize = fontSize,
            modoVisual = modoVisual,
            esOscuro = esOscuro,
            modifier = Modifier.weight(1f)
        )
    }
}

/**
 * Tarjeta individual con formato de número y tamaño adaptativo.
 */
@Composable
private fun TarjetaPuntuacionAdaptativa(
    titulo: String,
    valor: Long,
    fontSize: androidx.compose.ui.unit.TextUnit,
    modoVisual: com.buenhijogames.zzzz.dominio.modelo.ModoVisual,
    esOscuro: Boolean,
    modifier: Modifier = Modifier
) {
    // Formatear número con separadores de miles
    val numeroFormateado = java.text.NumberFormat.getNumberInstance().format(valor)

    // Colores según modo visual
    val (colorFondo, colorTexto) = when (modoVisual) {
        com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Clasico -> {
            MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
        }

        com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Neon -> {
            androidx.compose.ui.graphics.Color(0xFF0A0A0A) to androidx.compose.ui.graphics.Color(
                0xFF00FFFF
            ) // Fondo oscuro, texto cyan neón
        }

        com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Gradiente -> {
            // Usar colores del gradiente para calcular contraste
            val gradiente =
                com.buenhijogames.zzzz.presentacion.pantalla.componentes.obtenerGradienteTarjeta(
                    esOscuro
                )
            // Para el color de texto, usar un color que contraste bien
            val colorTextoGradiente = if (esOscuro) {
                androidx.compose.ui.graphics.Color(0xFFE0E0E0) // Gris claro
            } else {
                androidx.compose.ui.graphics.Color(0xFF2C2C3E) // Gris oscuro
            }
            MaterialTheme.colorScheme.primaryContainer to colorTextoGradiente
        }

        com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Cristal -> {
            val colorTarjeta = PaletaCristal.obtenerColorTarjeta(esOscuro)
            val colorTextoCalculado =
                CalculadorContraste.obtenerColorTextoParaGradiente(listOf(colorTarjeta))
            colorTarjeta to colorTextoCalculado
        }

        com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Caramelo -> {
            if (esOscuro) {
                androidx.compose.ui.graphics.Color(0xFF4A1A3B) to androidx.compose.ui.graphics.Color.White
            } else {
                androidx.compose.ui.graphics.Color(0xFFFFB3BA) to androidx.compose.ui.graphics.Color(
                    0xFF2D1B2E
                )
            }
        }

        com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Burbuja -> {
            val colorTarjeta =
                com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaBurbuja.obtenerColorTarjeta(
                    esOscuro
                )
            val colorTextoCalculado =
                if (esOscuro) androidx.compose.ui.graphics.Color.White else androidx.compose.ui.graphics.Color(
                    0xFF1E3B4D
                )
            colorTarjeta.copy(alpha = 0.6f) to colorTextoCalculado
        }
        
        com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Retro -> {
            com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaRetro.obtenerColorTarjeta(
                esOscuro
            ) to com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaRetro.obtenerColorTextoPrincipal(
                esOscuro
            )
        }

        com.buenhijogames.zzzz.dominio.modelo.ModoVisual.BlancoPuro -> {
            com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaBlancoPuro.FondoPantalla to
                com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaBlancoPuro.ColorTitulo
        }

        com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Galaxia -> {
            com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaGalaxia.ColorTarjeta to
                com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaGalaxia.ColorTextoTarjeta
        }

        com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Papel -> {
            com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaPapel.obtenerColorTarjeta(esOscuro) to
                com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaPapel.obtenerColorTitulo(esOscuro)
        }

        com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Terminal -> {
            com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaTerminal.obtenerColorFondoTablero(esOscuro) to
                com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaTerminal.obtenerColorPrimario(esOscuro)
        }
    }

    // Usar Box con fondo gradiente para modo Gradiente
    if (modoVisual == com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Gradiente) {
        Box(
            modifier = modifier
                .background(
                    brush = obtenerGradienteTarjeta(esOscuro),
                    shape = RoundedCornerShape(12.dp)
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = titulo,
                    fontSize = 12.sp,
                    color = colorTexto,
                    textAlign = TextAlign.Center,
                    maxLines = 1
                )
                Text(
                    text = numeroFormateado,
                    fontSize = fontSize,
                    fontWeight = FontWeight.Bold,
                    color = colorTexto,
                    maxLines = 1,
                    textAlign = TextAlign.Center
                )
            }
        }
    } else if (modoVisual == com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Cristal) {
        // Modo Cristal: usar Box con efecto glassmorphism
        Box(
            modifier = modifier
        ) {
            androidx.compose.foundation.Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
            ) {
                val colorTarjeta =
                    com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaCristal.obtenerColorTarjeta(
                        esOscuro
                    )
                val colorBorde =
                    com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaCristal.obtenerColorBordeTarjeta(
                        esOscuro
                    )
                val radio = 12.dp.toPx()

                // Fondo semi-transparente
                drawRoundRect(
                    color = colorTarjeta,
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(radio, radio)
                )

                // Borde brillante
                drawRoundRect(
                    color = colorBorde,
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(radio, radio),
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.dp.toPx())
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = titulo,
                    fontSize = 12.sp,
                    color = colorTexto,
                    textAlign = TextAlign.Center,
                    maxLines = 1
                )
                Text(
                    text = numeroFormateado,
                    fontSize = fontSize,
                    fontWeight = FontWeight.Bold,
                    color = colorTexto,
                    maxLines = 1,
                    textAlign = TextAlign.Center
                )
            }
        }
    } else {
        val shape = when (modoVisual) {
            com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Retro,
            com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Terminal -> RoundedCornerShape(0.dp)
            com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Papel -> RoundedCornerShape(6.dp)
            else -> CardDefaults.shape
        }

        val bordeTarjeta = when (modoVisual) {
            com.buenhijogames.zzzz.dominio.modelo.ModoVisual.BlancoPuro -> androidx.compose.foundation.BorderStroke(
                1.5.dp,
                com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaBlancoPuro.ColorBordeUI
            )
            com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Terminal -> androidx.compose.foundation.BorderStroke(
                1.5.dp,
                com.buenhijogames.zzzz.presentacion.pantalla.componentes.PaletaTerminal.obtenerColorPrimario(esOscuro)
            )
            else -> null
        }

        Card(
            colors = CardDefaults.cardColors(
                containerColor = colorFondo
            ),
            shape = shape,
            border = bordeTarjeta,
            modifier = modifier
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                val fontFamily = when (modoVisual) {
                    com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Retro,
                    com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Terminal ->
                        androidx.compose.ui.text.font.FontFamily.Monospace
                    com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Papel ->
                        androidx.compose.ui.text.font.FontFamily.Serif
                    else -> null
                }
                    
                Text(
                    text = titulo,
                    fontSize = 12.sp,
                    color = colorTexto,
                    textAlign = TextAlign.Center,
                    fontFamily = fontFamily,
                    maxLines = 1
                )
                Text(
                    text = numeroFormateado,
                    fontSize = fontSize,
                    fontWeight = FontWeight.Bold,
                    color = colorTexto,
                    maxLines = 1,
                    fontFamily = fontFamily,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

