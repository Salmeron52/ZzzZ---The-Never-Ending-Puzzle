package com.buenhijogames.zzzz.presentacion.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.buenhijogames.zzzz.dominio.caso_uso.DetectorHitos
import com.buenhijogames.zzzz.dominio.caso_uso.Direccion
import com.buenhijogames.zzzz.dominio.caso_uso.GestorRetosPartida
import com.buenhijogames.zzzz.dominio.caso_uso.ReglasJuego
import com.buenhijogames.zzzz.dominio.modelo.NivelDificultad
import com.buenhijogames.zzzz.dominio.repositorio.RepositorioJuego
import com.buenhijogames.zzzz.dominio.repositorio.TemaRepositorio
import com.buenhijogames.zzzz.presentacion.util.GestorSonidos
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel principal del juego que gestiona el estado y las acciones del usuario.
 */
@HiltViewModel
class JuegoViewModel @Inject constructor(
    private val reglasJuego: ReglasJuego,
    private val detectorHitos: DetectorHitos,
    private val gestorRetosPartida: GestorRetosPartida,
    private val repositorio: RepositorioJuego,
    private val temaRepositorio: TemaRepositorio,
    private val gestorSonidos: GestorSonidos
) : ViewModel() {

    private val _estado = MutableStateFlow(EstadoJuego())
    val estado: StateFlow<EstadoJuego> = _estado.asStateFlow()

    private var fichaMaximaHistoricaCache: Int = 1
    private var sonidoHabilitadoCache: Boolean = true
    private var volumenSonidoCache: Float = 0.8f
    private var modoVisualCache: com.buenhijogames.zzzz.dominio.modelo.ModoVisual =
        com.buenhijogames.zzzz.dominio.modelo.ModoVisual.Burbuja
    private var esModoModernoCache: Boolean = true
    private var melodiaMovimientoIdCache: String =
        com.buenhijogames.zzzz.presentacion.util.MelodiasMovimiento.ID_DEFECTO
    private var cancionActivaActual: com.buenhijogames.zzzz.presentacion.util.CancionDominioPublico? =
        com.buenhijogames.zzzz.presentacion.util.MelodiasMovimiento.canciones.firstOrNull()
    private var indiceCancionSecuencia: Int = 0
    private var indiceNotaMelodia: Int = 0
    private var primeraMelodiaCompletadaCache: Boolean = false
    private var melodiasDescubiertasCache: Set<String> = emptySet()
    private val historialRecienteMelodias = ArrayDeque<String>()
    private var turnosHastaProximaDorada: Int = 5
    private var temporizadorPausado: Boolean = false

    init {
        // Reloj del Modo Contrarreloj: arranca tras el primer movimiento y se pausa en diálogos/background
        viewModelScope.launch {
            while (true) {
                delay(1000L)
                val actual = _estado.value
                if (esModoModernoCache &&
                    actual.modoContrarreloj &&
                    !temporizadorPausado &&
                    !actual.cargando &&
                    !actual.finDelJuego &&
                    actual.contadorMovimientos > 0L
                ) {
                    val restante = (actual.tiempoRestanteSegundos - 1).coerceAtLeast(0)
                    if (restante == 0) {
                        _estado.update {
                            it.copy(
                                tiempoRestanteSegundos = 0,
                                finDelJuego = true,
                                finPorTiempo = true
                            )
                        }
                        if (sonidoHabilitadoCache && volumenSonidoCache > 0.01f) {
                            gestorSonidos.reproducirFinJuego(volumenSonidoCache)
                        }
                        guardarPartidaActual()
                    } else {
                        _estado.update { it.copy(tiempoRestanteSegundos = restante) }
                        if (restante % 5 == 0) {
                            guardarPartidaActual()
                        }
                    }
                }
            }
        }
        viewModelScope.launch {
            temaRepositorio.fichaMaximaHistorica.collect { maxVal ->
                fichaMaximaHistoricaCache = maxOf(fichaMaximaHistoricaCache, maxVal)
            }
        }
        viewModelScope.launch {
            temaRepositorio.sonidoHabilitado.collect { habilitado ->
                sonidoHabilitadoCache = habilitado
            }
        }
        viewModelScope.launch {
            temaRepositorio.volumenSonido.collect { vol ->
                volumenSonidoCache = vol
            }
        }
        viewModelScope.launch {
            temaRepositorio.modoVisual.collect { modo ->
                modoVisualCache = modo
            }
        }
        viewModelScope.launch {
            var primerValorRecibido = false
            temaRepositorio.esModoModerno.collect { esModerno ->
                if (!primerValorRecibido) {
                    primerValorRecibido = true
                    esModoModernoCache = esModerno
                    cargarPartidaInterno(esModerno)
                } else if (esModerno != esModoModernoCache) {
                    // Guardar el estado actual en el slot del modo saliente antes de cambiar
                    val modoAnterior = esModoModernoCache
                    if (!_estado.value.cargando && _estado.value.tablero.isNotEmpty()) {
                        guardarPartidaActualInterno(modoAnterior)
                    }
                    esModoModernoCache = esModerno
                    if (!esModerno) {
                        _estado.update { it.copy(hitoCelebracion = null) }
                    }
                    // Cargar (o inicializar) la partida independiente del modo entrante
                    cargarPartidaInterno(esModerno)
                }
            }
        }
        viewModelScope.launch {
            temaRepositorio.melodiasDescubiertas.collect { descubiertas ->
                melodiasDescubiertasCache = descubiertas
            }
        }
        viewModelScope.launch {
            val indiceGuardado = runCatching { temaRepositorio.indiceSecuenciaMelodia.first() }.getOrDefault(0)
            primeraMelodiaCompletadaCache = runCatching { temaRepositorio.primeraMelodiaCompletada.first() }.getOrDefault(false)
            val modoInicial = runCatching { temaRepositorio.melodiaMovimientoId.first() }.getOrDefault(
                com.buenhijogames.zzzz.presentacion.util.MelodiasMovimiento.ID_DEFECTO
            )
            melodiaMovimientoIdCache = modoInicial
            val canciones = com.buenhijogames.zzzz.presentacion.util.MelodiasMovimiento.canciones
            if (canciones.isNotEmpty()) {
                indiceCancionSecuencia = indiceGuardado % canciones.size
                cancionActivaActual = when (modoInicial) {
                    com.buenhijogames.zzzz.presentacion.util.MelodiasMovimiento.ID_NINGUNA -> null
                    com.buenhijogames.zzzz.presentacion.util.MelodiasMovimiento.ID_SECUENCIA ->
                        canciones[indiceCancionSecuencia]
                    com.buenhijogames.zzzz.presentacion.util.MelodiasMovimiento.ID_ALEATORIA -> {
                        if (!primeraMelodiaCompletadaCache) {
                            canciones.firstOrNull { it.id == "para_elisa" } ?: canciones.first()
                        } else {
                            elegirSiguienteAleatoria(excluirId = null)
                        }
                    }
                    else -> com.buenhijogames.zzzz.presentacion.util.MelodiasMovimiento.buscarPorId(modoInicial)
                }
                cancionActivaActual?.id?.let { registrarEnHistorialReciente(it) }
                _estado.update {
                    it.copy(
                        cancionActualId = cancionActivaActual?.id,
                        indiceNotaMelodiaActual = 0,
                        totalNotasMelodiaActual = cancionActivaActual?.notas?.size ?: 0,
                        cancionActualAdivinada = false,
                        cancionRecienCompletadaId = null
                    )
                }
            }
            temaRepositorio.melodiaMovimientoId.collect { id ->
                if (id != melodiaMovimientoIdCache) {
                    melodiaMovimientoIdCache = id
                    indiceNotaMelodia = 0
                    cancionActivaActual = when (id) {
                        com.buenhijogames.zzzz.presentacion.util.MelodiasMovimiento.ID_NINGUNA -> null
                        com.buenhijogames.zzzz.presentacion.util.MelodiasMovimiento.ID_SECUENCIA ->
                            if (canciones.isNotEmpty()) canciones[indiceCancionSecuencia % canciones.size] else null
                        com.buenhijogames.zzzz.presentacion.util.MelodiasMovimiento.ID_ALEATORIA ->
                            elegirSiguienteAleatoria(excluirId = cancionActivaActual?.id)
                        else -> com.buenhijogames.zzzz.presentacion.util.MelodiasMovimiento.buscarPorId(id)
                    }
                    cancionActivaActual?.id?.let { registrarEnHistorialReciente(it) }
                    _estado.update {
                        it.copy(
                            cancionActualId = cancionActivaActual?.id,
                            indiceNotaMelodiaActual = 0,
                            totalNotasMelodiaActual = cancionActivaActual?.notas?.size ?: 0,
                            cancionActualAdivinada = false,
                            cancionRecienCompletadaId = null
                        )
                    }
                }
            }
        }
    }

    /**
     * Carga la partida actual del slot correspondiente al modo (Moderno o Tradicional),
     * o inicia una partida limpia para ese modo si aún no existe.
     */
    private suspend fun cargarPartidaInterno(esModerno: Boolean) {
        runCatching {
            val datosPartida = repositorio.cargarPartida(esModoModerno = esModerno)
            if (datosPartida != null && datosPartida.tablero.isNotEmpty()) {
                val tablero = datosPartida.tablero
                val puntuacion = datosPartida.puntuacion
                val record = datosPartida.record
                val nivelId = datosPartida.nivelId

                val maxId = tablero.flatten().filterNotNull().maxOfOrNull { it.id } ?: 0L
                reglasJuego.establecerContadorId(maxId)

                // Recuperar el nivel y su récord específico
                val nivel = NivelDificultad.entries.find { it.id == nivelId } ?: NivelDificultad.NORMAL
                val records = temaRepositorio.recordsPorNivel.first()
                val recordNivel = maxOf(record, records[nivel.id] ?: 0L)
                if (recordNivel > (records[nivel.id] ?: 0L)) {
                    temaRepositorio.actualizarRecordNivel(nivel.id, recordNivel)
                }

                val maxActualCargado = tablero.flatten().filterNotNull().maxOfOrNull { it.valor } ?: 2
                turnosHastaProximaDorada = 5
                val contrarrelojEfectivo = esModerno && datosPartida.modoContrarreloj
                val tiempoCargado = datosPartida.tiempoRestanteSegundos.coerceIn(0, GestorRetosPartida.TIEMPO_MAXIMO_CONTRARRELOJ)
                val finPorTiempoCargado = contrarrelojEfectivo && tiempoCargado <= 0
                _estado.update {
                    it.copy(
                        tablero = tablero,
                        puntuacion = puntuacion,
                        record = recordNivel,
                        finDelJuego = reglasJuego.esFinDeJuego(tablero) || finPorTiempoCargado,
                        finPorTiempo = finPorTiempoCargado,
                        cargando = false,
                        puedeDeshacer = false,
                        estadoAnterior = null,
                        historialDeshacer = emptyList(),
                        nivelActual = nivel,
                        tamanoTablero = if (esModerno) tablero.size.coerceIn(3, 6) else ReglasJuego.TAMANO_TABLERO,
                        partidaId = datosPartida.partidaId,
                        ultimaPuntuacionGanada = 0L,
                        contadorMovimientos = 0L,
                        esNuevoRecord = false,
                        hitoCelebracion = null,
                        esRetoDiario = esModerno && datosPartida.esRetoDiario,
                        modoContrarreloj = contrarrelojEfectivo,
                        tiempoRestanteSegundos = if (contrarrelojEfectivo) tiempoCargado else GestorRetosPartida.TIEMPO_INICIAL_CONTRARRELOJ,
                        rachaCombo = 0,
                        casillaDorada = null,
                        notasDoradasParaComodin = 0,
                        miniRetoActual = if (esModerno) (it.miniRetoActual ?: gestorRetosPartida.crearMiniRetoInicial(maxActualCargado)) else null
                    )
                }
            } else {
                iniciarNuevoJuegoInterno(
                    nivel = NivelDificultad.NORMAL,
                    tamanoTablero = ReglasJuego.TAMANO_TABLERO,
                    modoContrarreloj = false
                )
            }
        }.onFailure {
            iniciarNuevoJuegoInterno(
                nivel = NivelDificultad.NORMAL,
                tamanoTablero = ReglasJuego.TAMANO_TABLERO,
                modoContrarreloj = false
            )
        }
    }

    /**
     * Inicia un nuevo juego (uso interno).
     */
    private suspend fun iniciarNuevoJuegoInterno(
        nivel: NivelDificultad = NivelDificultad.NORMAL,
        tamanoTablero: Int = 4,
        modoContrarreloj: Boolean = false
    ) {
        val tamanoSeguro = tamanoTablero.coerceIn(3, 6)
        val tableroNuevo = reglasJuego.inicializarJuego(tamanoSeguro)
        val recordNivel = runCatching {
            temaRepositorio.recordsPorNivel.first()[nivel.id] ?: 0L
        }.getOrDefault(0L)
        runCatching { temaRepositorio.registrarInicioPartida() }
        avanzarSecuenciaSiCorrespondeAlReiniciar()
        turnosHastaProximaDorada = 5
        val contrarrelojEfectivo = esModoModernoCache && modoContrarreloj
        _estado.update {
            it.copy(
                tablero = tableroNuevo,
                puntuacion = 0L,
                record = recordNivel,
                finDelJuego = false,
                finPorTiempo = false,
                cargando = false,
                puedeDeshacer = false,
                estadoAnterior = null,
                historialDeshacer = emptyList(),
                partidaId = null,
                nivelActual = nivel,
                tamanoTablero = tamanoSeguro,
                ultimaPuntuacionGanada = 0L,
                contadorMovimientos = 0L,
                esNuevoRecord = false,
                esRetoDiario = false,
                comodinDisponible = true,
                modoContrarreloj = contrarrelojEfectivo,
                tiempoRestanteSegundos = GestorRetosPartida.TIEMPO_INICIAL_CONTRARRELOJ,
                ultimoBonusSegundos = 0,
                rachaCombo = 0,
                casillaDorada = null,
                notasDoradasParaComodin = 0,
                miniRetoActual = gestorRetosPartida.crearMiniRetoInicial(2)
            )
        }
        guardarPartidaActual()
    }

    /**
     * Inicia el Reto Diario con semilla determinista basada en la fecha actual (4x4, nivel Normal).
     */
    fun iniciarRetoDiario() {
        viewModelScope.launch {
            guardarPartidaComoGuardadaInterno()
            val hoy = java.time.LocalDate.now()
            val seed = hoy.year * 10000L + hoy.monthValue * 100L + hoy.dayOfMonth
            val tableroReto = reglasJuego.inicializarRetoDiario(seed, ReglasJuego.TAMANO_TABLERO)
            val recordNivel = runCatching {
                temaRepositorio.recordsPorNivel.first()[NivelDificultad.NORMAL.id] ?: 0L
            }.getOrDefault(0L)
            runCatching { temaRepositorio.registrarInicioPartida() }
            _estado.update {
                it.copy(
                    tablero = tableroReto,
                    puntuacion = 0L,
                    record = recordNivel,
                    finDelJuego = false,
                    cargando = false,
                    puedeDeshacer = false,
                    estadoAnterior = null,
                    historialDeshacer = emptyList(),
                    partidaId = null,
                    nivelActual = NivelDificultad.NORMAL,
                    tamanoTablero = ReglasJuego.TAMANO_TABLERO,
                    ultimaPuntuacionGanada = 0L,
                    esNuevoRecord = false,
                    esRetoDiario = true,
                    comodinDisponible = true
                )
            }
            guardarPartidaActual()
        }
    }

    /**
     * Usa el comodín salvavidas (1 vez por partida en Modo Moderno) para eliminar la ficha de menor valor.
     */
    fun usarComodinSalvavidas() {
        val estadoActual = _estado.value
        if (!esModoModernoCache || !estadoActual.comodinDisponible || estadoActual.finDelJuego || estadoActual.cargando) return
        val nuevoTablero = reglasJuego.eliminarFichaMenor(estadoActual.tablero) ?: return

        val snapshotAnterior = SnapshotEstado(
            tablero = estadoActual.tablero,
            puntuacion = estadoActual.puntuacion
        )
        val nuevoHistorial = (estadoActual.historialDeshacer + snapshotAnterior).takeLast(5)

        _estado.update {
            it.copy(
                tablero = nuevoTablero,
                finDelJuego = reglasJuego.esFinDeJuego(nuevoTablero),
                puedeDeshacer = nuevoHistorial.isNotEmpty(),
                estadoAnterior = snapshotAnterior,
                historialDeshacer = nuevoHistorial,
                comodinDisponible = false
            )
        }
        if (sonidoHabilitadoCache && volumenSonidoCache > 0.01f) {
            gestorSonidos.reproducirDeshacer(volumenSonidoCache)
        }
        guardarPartidaActual()
    }

    /**
     * Inicia un nuevo juego con el nivel, tamaño de tablero y modo (Normal / Contrarreloj) especificados.
     */
    fun iniciarNuevoJuego(
        nivel: NivelDificultad = NivelDificultad.NORMAL,
        tamanoTablero: Int = _estado.value.tamanoTablero,
        modoContrarreloj: Boolean = _estado.value.modoContrarreloj
    ) {
        viewModelScope.launch {
            guardarPartidaComoGuardadaInterno()
            iniciarNuevoJuegoInterno(nivel, tamanoTablero, modoContrarreloj)
        }
    }

    fun establecerPausaTemporizador(pausado: Boolean) {
        val cambioAPausa = pausado && !temporizadorPausado
        temporizadorPausado = pausado
        if (cambioAPausa && _estado.value.modoContrarreloj && !_estado.value.cargando) {
            guardarPartidaActual()
        }
    }

    /**
     * Procesa un movimiento del usuario.
     */
    fun mover(direccion: Direccion) {
        val estadoActual = _estado.value
        if (estadoActual.finDelJuego || estadoActual.cargando) return

        val resultado = reglasJuego.mover(estadoActual.tablero, direccion)
        
        if (resultado.huboMovimiento) {
            // Guardar estado anterior para poder deshacer (hasta 5 pasos en Modo Moderno, 1 en Tradicional)
            val snapshotAnterior = SnapshotEstado(
                tablero = estadoActual.tablero,
                puntuacion = estadoActual.puntuacion
            )
            val maxHistorial = if (esModoModernoCache) 5 else 1
            val nuevoHistorial = (estadoActual.historialDeshacer + snapshotAnterior).takeLast(maxHistorial)

            val maxAntes = estadoActual.tablero.flatten().filterNotNull().maxOfOrNull { it.valor } ?: 1
            val cantidadFusiones = resultado.tablero.flatten().count { it?.fusionada == true }
            val tableroConNuevaFicha = reglasJuego.agregarFichaAleatoria(resultado.tablero, estadoActual.nivelActual.id)
            val maxDespues = tableroConNuevaFicha.flatten().filterNotNull().maxOfOrNull { it.valor } ?: 1
            val hito = if (esModoModernoCache) {
                detectorHitos.evaluarHito(
                    valorMaximoNuevo = maxDespues,
                    maxAnteriorPartida = maxAntes,
                    maxHistoricoGlobal = fichaMaximaHistoricaCache
                )
            } else {
                null
            }
            if (maxDespues > fichaMaximaHistoricaCache) {
                fichaMaximaHistoricaCache = maxDespues
            }
            viewModelScope.launch {
                temaRepositorio.registrarFusiones(cantidadFusiones, estadoActual.tamanoTablero, maxDespues)
            }

            val resultadoRetos = if (esModoModernoCache) {
                gestorRetosPartida.evaluarTurno(
                    tableroPostMovimiento = resultado.tablero,
                    puntosBaseGanados = resultado.puntuacionGanada,
                    cantidadFusiones = cantidadFusiones,
                    fichaMaximaActual = maxDespues,
                    huboHito = hito != null,
                    rachaComboAnterior = estadoActual.rachaCombo,
                    casillaDoradaActual = estadoActual.casillaDorada,
                    turnosHastaProximaDorada = turnosHastaProximaDorada,
                    notasDoradasParaComodinActual = estadoActual.notasDoradasParaComodin,
                    miniRetoActual = estadoActual.miniRetoActual,
                    esContrarreloj = estadoActual.modoContrarreloj
                ).also {
                    turnosHastaProximaDorada = it.turnosHastaProximaDorada
                }
            } else {
                null
            }

            val puntosGanadosFinales = resultadoRetos?.puntosTotalesTurno ?: resultado.puntuacionGanada
            val nuevaPuntuacion = estadoActual.puntuacion + puntosGanadosFinales
            val superoRecord = nuevaPuntuacion > estadoActual.record
            val nuevoRecord = maxOf(estadoActual.record, nuevaPuntuacion)
            val finDelJuego = reglasJuego.esFinDeJuego(tableroConNuevaFicha)
            val segundosGanados = resultadoRetos?.segundosGanados ?: 0
            val nuevoTiempo = if (estadoActual.modoContrarreloj && segundosGanados > 0) {
                (estadoActual.tiempoRestanteSegundos + segundosGanados)
                    .coerceAtMost(GestorRetosPartida.TIEMPO_MAXIMO_CONTRARRELOJ)
            } else {
                estadoActual.tiempoRestanteSegundos
            }

            _estado.update {
                it.copy(
                    tablero = tableroConNuevaFicha,
                    puntuacion = nuevaPuntuacion,
                    record = nuevoRecord,
                    finDelJuego = finDelJuego,
                    finPorTiempo = false,
                    puedeDeshacer = nuevoHistorial.isNotEmpty(),
                    estadoAnterior = snapshotAnterior,
                    historialDeshacer = nuevoHistorial,
                    ultimaDireccion = direccion,
                    ultimaPuntuacionGanada = puntosGanadosFinales,
                    contadorMovimientos = it.contadorMovimientos + 1L,
                    esNuevoRecord = it.esNuevoRecord || superoRecord,
                    hitoCelebracion = hito ?: it.hitoCelebracion,
                    comodinDisponible = it.comodinDisponible || (resultadoRetos?.recargoComodin == true),
                    tiempoRestanteSegundos = nuevoTiempo,
                    ultimoBonusSegundos = if (segundosGanados > 0) segundosGanados else it.ultimoBonusSegundos,
                    pulsoBonusTiempo = if (segundosGanados > 0) it.pulsoBonusTiempo + 1L else it.pulsoBonusTiempo,
                    rachaCombo = resultadoRetos?.rachaCombo ?: 0,
                    casillaDorada = resultadoRetos?.casillaDoradaSiguiente,
                    notasDoradasParaComodin = resultadoRetos?.notasDoradasParaComodin ?: it.notasDoradasParaComodin,
                    pulsoCapturaDorada = if (resultadoRetos?.capturoNotaDorada == true) it.pulsoCapturaDorada + 1L else it.pulsoCapturaDorada,
                    miniRetoActual = resultadoRetos?.miniRetoSiguiente ?: it.miniRetoActual,
                    pulsoRetoCompletado = if (resultadoRetos?.completoMiniReto == true) it.pulsoRetoCompletado + 1L else it.pulsoRetoCompletado
                )
            }
            if (superoRecord) {
                viewModelScope.launch {
                    temaRepositorio.actualizarRecordNivel(estadoActual.nivelActual.id, nuevoRecord)
                }
            }
            if (esModoModernoCache && sonidoHabilitadoCache && volumenSonidoCache > 0.01f) {
                when {
                    finDelJuego -> gestorSonidos.reproducirFinJuego(volumenSonidoCache)
                    hito != null -> {
                        if (hito.tipo == com.buenhijogames.zzzz.dominio.caso_uso.TipoCelebracion.GRANDE) {
                            gestorSonidos.reproducirCelebracion(hito.nivelIntensidad, volumenSonidoCache)
                        } else {
                            gestorSonidos.reproducirCelebracionMenor(volumenSonidoCache)
                        }
                    }
                    resultado.puntuacionGanada > 0L -> {
                        if (!reproducirSiguienteNotaSiActiva(esFusion = true)) {
                            val maxFusionado = resultado.tablero
                                .flatten()
                                .filterNotNull()
                                .filter { it.fusionada }
                                .maxOfOrNull { it.valor } ?: maxDespues
                            gestorSonidos.reproducirFusion(maxFusionado, modoVisualCache, volumenSonidoCache)
                        }
                    }
                    else -> {
                        if (!reproducirSiguienteNotaSiActiva(esFusion = false)) {
                            gestorSonidos.reproducirDeslizamiento(volumenSonidoCache)
                        }
                    }
                }
            }
            guardarPartidaActual()
        }
    }

    fun limpiarCelebracion() {
        _estado.update { it.copy(hitoCelebracion = null) }
    }

    fun registrarAciertoQuizMusical(cancionId: String? = null) {
        val idEfectivo = cancionId ?: _estado.value.cancionRecienCompletadaId ?: _estado.value.cancionActualId
        val esDeLaActual = idEfectivo != null && idEfectivo == _estado.value.cancionActualId
        _estado.update {
            val bonusTiempo = if (it.modoContrarreloj && !it.finDelJuego) {
                GestorRetosPartida.BONUS_SEGUNDOS_HITO_O_MELODIA
            } else {
                0
            }
            it.copy(
                melodiasAdivinadas = it.melodiasAdivinadas + 1,
                cancionActualAdivinada = if (esDeLaActual) true else it.cancionActualAdivinada,
                cancionRecienCompletadaId = null,
                tiempoRestanteSegundos = if (bonusTiempo > 0) {
                    (it.tiempoRestanteSegundos + bonusTiempo).coerceAtMost(GestorRetosPartida.TIEMPO_MAXIMO_CONTRARRELOJ)
                } else {
                    it.tiempoRestanteSegundos
                },
                ultimoBonusSegundos = if (bonusTiempo > 0) bonusTiempo else it.ultimoBonusSegundos,
                pulsoBonusTiempo = if (bonusTiempo > 0) it.pulsoBonusTiempo + 1L else it.pulsoBonusTiempo
            )
        }
        if (idEfectivo != null) {
            viewModelScope.launch {
                runCatching { temaRepositorio.registrarMelodiaDescubierta(idEfectivo) }
            }
        }
        if (esModoModernoCache && sonidoHabilitadoCache && volumenSonidoCache > 0.01f) {
            gestorSonidos.reproducirCelebracionMenor(volumenSonidoCache)
        }
    }

    fun limpiarAvisoMelodiaCompletada() {
        _estado.update { it.copy(cancionRecienCompletadaId = null) }
    }

    private fun registrarEnHistorialReciente(cancionId: String) {
        if (historialRecienteMelodias.lastOrNull() != cancionId) {
            historialRecienteMelodias.addLast(cancionId)
            while (historialRecienteMelodias.size > 60) {
                historialRecienteMelodias.removeFirst()
            }
        }
    }

    private fun marcarPrimeraMelodiaSiPendiente() {
        if (!primeraMelodiaCompletadaCache) {
            primeraMelodiaCompletadaCache = true
            viewModelScope.launch {
                runCatching { temaRepositorio.marcarPrimeraMelodiaCompletada() }
            }
        }
    }

    /**
     * Aleatorio inteligente: evita repetir las últimas 25 melodías tocadas y da prioridad
     * (75 %) a obras aún no descubiertas por el jugador.
     */
    private fun elegirSiguienteAleatoria(excluirId: String?): com.buenhijogames.zzzz.presentacion.util.CancionDominioPublico? {
        val canciones = com.buenhijogames.zzzz.presentacion.util.MelodiasMovimiento.canciones
        if (canciones.isEmpty()) return null
        if (canciones.size == 1) return canciones.first()

        val recientes = historialRecienteMelodias.toSet()
        val candidatasBase = canciones.filter { it.id != excluirId && it.id !in recientes }
            .ifEmpty { canciones.filter { it.id != excluirId } }
            .ifEmpty { canciones }

        val noDescubiertas = candidatasBase.filter { it.id !in melodiasDescubiertasCache }
        val pool = if (noDescubiertas.isNotEmpty() && kotlin.random.Random.nextFloat() < 0.85f) {
            noDescubiertas
        } else {
            candidatasBase
        }
        return pool.random().also { registrarEnHistorialReciente(it.id) }
    }

    /**
     * Salta manualmente a la siguiente melodía (aleatoria inteligente en modo Aleatorio, o siguiente
     * en modo Secuencia) cuando el usuario elige "Siguiente melodía" tras responder el mini-quiz musical.
     */
    fun pasarASiguienteMelodia() {
        val canciones = com.buenhijogames.zzzz.presentacion.util.MelodiasMovimiento.canciones
        if (canciones.isEmpty()) return
        marcarPrimeraMelodiaSiPendiente()
        val actualId = cancionActivaActual?.id ?: _estado.value.cancionActualId
        val nuevaCancion = if (melodiaMovimientoIdCache == com.buenhijogames.zzzz.presentacion.util.MelodiasMovimiento.ID_ALEATORIA && canciones.size > 1) {
            elegirSiguienteAleatoria(excluirId = actualId) ?: canciones.first()
        } else {
            val idxActual = canciones.indexOfFirst { it.id == actualId }.takeIf { it >= 0 } ?: indiceCancionSecuencia
            indiceCancionSecuencia = (idxActual + 1) % canciones.size
            val nuevoIdx = indiceCancionSecuencia
            viewModelScope.launch {
                temaRepositorio.establecerIndiceSecuenciaMelodia(nuevoIdx)
            }
            canciones[indiceCancionSecuencia].also { registrarEnHistorialReciente(it.id) }
        }
        indiceNotaMelodia = 0
        cancionActivaActual = nuevaCancion
        _estado.update {
            it.copy(
                cancionActualId = nuevaCancion.id,
                indiceNotaMelodiaActual = 0,
                totalNotasMelodiaActual = nuevaCancion.notas.size,
                cancionActualAdivinada = false,
                cancionRecienCompletadaId = null
            )
        }
    }

    /**
     * Al empezar una partida nueva en modo Aleatorio o Secuencia, si ya sonaron al menos 8 notas de la
     * melodía actual (o si ya se completó la primera experiencia con Para Elisa), avanza a una nueva obra.
     */
    private fun avanzarSecuenciaSiCorrespondeAlReiniciar() {
        val id = melodiaMovimientoIdCache
        if (id != com.buenhijogames.zzzz.presentacion.util.MelodiasMovimiento.ID_SECUENCIA &&
            id != com.buenhijogames.zzzz.presentacion.util.MelodiasMovimiento.ID_ALEATORIA
        ) return
        val canciones = com.buenhijogames.zzzz.presentacion.util.MelodiasMovimiento.canciones
        if (canciones.isEmpty()) return

        if (id == com.buenhijogames.zzzz.presentacion.util.MelodiasMovimiento.ID_ALEATORIA) {
            if (!primeraMelodiaCompletadaCache && indiceNotaMelodia < 8) return
            marcarPrimeraMelodiaSiPendiente()
            indiceNotaMelodia = 0
            cancionActivaActual = elegirSiguienteAleatoria(excluirId = cancionActivaActual?.id)
            _estado.update {
                it.copy(
                    cancionActualId = cancionActivaActual?.id,
                    indiceNotaMelodiaActual = 0,
                    totalNotasMelodiaActual = cancionActivaActual?.notas?.size ?: 0,
                    cancionActualAdivinada = false,
                    cancionRecienCompletadaId = null
                )
            }
            return
        }

        // Si el usuario había elegido una canción fija anteriormente, al empezar una nueva partida
        // con >= 8 notas ya escuchadas vuelve a variar en modo aleatorio para no quedarse atascado.
        if (id != com.buenhijogames.zzzz.presentacion.util.MelodiasMovimiento.ID_SECUENCIA && indiceNotaMelodia >= 8) {
            viewModelScope.launch {
                temaRepositorio.establecerMelodiaMovimientoId(
                    com.buenhijogames.zzzz.presentacion.util.MelodiasMovimiento.ID_ALEATORIA
                )
            }
            return
        }

        if (indiceNotaMelodia < 8) return
        indiceCancionSecuencia = (indiceCancionSecuencia + 1) % canciones.size
        indiceNotaMelodia = 0
        cancionActivaActual = canciones[indiceCancionSecuencia]
        val nuevoIdx = indiceCancionSecuencia
        _estado.update {
            it.copy(
                cancionActualId = cancionActivaActual?.id,
                indiceNotaMelodiaActual = 0,
                totalNotasMelodiaActual = cancionActivaActual?.notas?.size ?: 0,
                cancionActualAdivinada = false,
                cancionRecienCompletadaId = null
            )
        }
        viewModelScope.launch {
            temaRepositorio.establecerIndiceSecuenciaMelodia(nuevoIdx)
        }
    }

    /**
     * Si el usuario activó el modo de melodía al mover, reproduce la siguiente nota
     * con el instrumento del modo visual actual y retorna true. En modo Aleatorio (por defecto)
     * arranca en Para Elisa la primera vez y luego elige obras al azar sin repetición reciente.
     */
    private fun reproducirSiguienteNotaSiActiva(esFusion: Boolean): Boolean {
        val id = melodiaMovimientoIdCache
        if (id == com.buenhijogames.zzzz.presentacion.util.MelodiasMovimiento.ID_NINGUNA) return false

        val canciones = com.buenhijogames.zzzz.presentacion.util.MelodiasMovimiento.canciones
        if (canciones.isEmpty()) return false

        var cancion = cancionActivaActual ?: when (id) {
            com.buenhijogames.zzzz.presentacion.util.MelodiasMovimiento.ID_SECUENCIA -> canciones[indiceCancionSecuencia % canciones.size]
            com.buenhijogames.zzzz.presentacion.util.MelodiasMovimiento.ID_ALEATORIA -> {
                if (!primeraMelodiaCompletadaCache) {
                    canciones.firstOrNull { it.id == "para_elisa" } ?: canciones.first()
                } else {
                    elegirSiguienteAleatoria(excluirId = null)
                }
            }
            else -> com.buenhijogames.zzzz.presentacion.util.MelodiasMovimiento.buscarPorId(id)
        } ?: return false

        var cambioCancion = false
        if (indiceNotaMelodia >= cancion.notas.size) {
            indiceNotaMelodia = 0
            cambioCancion = true
            marcarPrimeraMelodiaSiPendiente()
            when (id) {
                com.buenhijogames.zzzz.presentacion.util.MelodiasMovimiento.ID_SECUENCIA -> {
                    indiceCancionSecuencia = (indiceCancionSecuencia + 1) % canciones.size
                    cancion = canciones[indiceCancionSecuencia]
                    val nuevoIdx = indiceCancionSecuencia
                    viewModelScope.launch {
                        temaRepositorio.establecerIndiceSecuenciaMelodia(nuevoIdx)
                    }
                }
                else -> {
                    // Tanto en Aleatorio como si terminó una obra concreta, avanzamos a una nueva
                    // melodía del catálogo para que nunca se repita la misma canción en bucle.
                    cancion = elegirSiguienteAleatoria(excluirId = cancion.id) ?: cancion
                }
            }
        }

        val nota = cancion.notas[indiceNotaMelodia]
        indiceNotaMelodia++
        if (indiceNotaMelodia >= 8) {
            marcarPrimeraMelodiaSiPendiente()
        }
        val acabaDeCompletar = indiceNotaMelodia >= cancion.notas.size

        cancionActivaActual = cancion
        _estado.update { actual ->
            val yaAdivinada = if (cambioCancion || actual.cancionActualId != cancion.id) false else actual.cancionActualAdivinada
            actual.copy(
                cancionActualId = cancion.id,
                indiceNotaMelodiaActual = indiceNotaMelodia,
                totalNotasMelodiaActual = cancion.notas.size,
                pulsoNotaMusical = actual.pulsoNotaMusical + 1L,
                ultimaNotaFueFusion = esFusion,
                ultimaNotaFrecuenciaHz = nota.frecuenciaHz,
                ultimaNotaDuracionMs = nota.duracionMs,
                cancionActualAdivinada = yaAdivinada,
                cancionRecienCompletadaId = when {
                    acabaDeCompletar && !yaAdivinada -> cancion.id
                    cambioCancion -> null
                    else -> actual.cancionRecienCompletadaId
                }
            )
        }

        gestorSonidos.reproducirNotaMelodia(
            nota = nota,
            esFusion = esFusion,
            modoVisual = modoVisualCache,
            volumenEscala = volumenSonidoCache
        )
        return true
    }

    /**
     * Deshace el último movimiento (hasta 5 pasos en Modo Moderno, 1 en Tradicional).
     */
    fun deshacer() {
        val estadoActual = _estado.value
        val historial = estadoActual.historialDeshacer
        val anterior = historial.lastOrNull() ?: estadoActual.estadoAnterior ?: return
        if (!estadoActual.puedeDeshacer) return

        val historialRestante = if (historial.isNotEmpty()) historial.dropLast(1) else emptyList()

        // Restaurar el contador de IDs al estado anterior
        val maxId = anterior.tablero.flatten().filterNotNull().maxOfOrNull { it.id } ?: 0L
        reglasJuego.establecerContadorId(maxId)

        _estado.update {
            it.copy(
                tablero = anterior.tablero,
                puntuacion = anterior.puntuacion,
                finDelJuego = false,
                puedeDeshacer = historialRestante.isNotEmpty(),
                estadoAnterior = historialRestante.lastOrNull(),
                historialDeshacer = historialRestante
            )
        }
        if (esModoModernoCache && sonidoHabilitadoCache && volumenSonidoCache > 0.01f) {
            gestorSonidos.reproducirDeshacer(volumenSonidoCache)
        }
        guardarPartidaActual()
    }

    /**
     * Guarda la partida actual como una partida guardada.
     */
    fun guardarPartidaComoGuardada() {
        viewModelScope.launch {
            guardarPartidaComoGuardadaInterno()
        }
    }

    private suspend fun guardarPartidaComoGuardadaInterno() {
        runCatching {
            val estadoActual = _estado.value
            // Solo guardamos si hay puntos o si el tablero no está vacío (para no guardar partidas en blanco)
            val tieneProgreso = estadoActual.puntuacion > 0 || estadoActual.tablero.flatten().any { it != null }
            if (tieneProgreso) {
                val nuevoId = repositorio.guardarPartidaComoGuardada(
                    tablero = estadoActual.tablero,
                    puntuacion = estadoActual.puntuacion,
                    record = estadoActual.record,
                    nivelId = estadoActual.nivelActual.id,
                    partidaId = estadoActual.partidaId,
                    modoContrarreloj = if (esModoModernoCache) estadoActual.modoContrarreloj else false,
                    tiempoRestanteSegundos = if (esModoModernoCache) estadoActual.tiempoRestanteSegundos else GestorRetosPartida.TIEMPO_INICIAL_CONTRARRELOJ,
                    esRetoDiario = if (esModoModernoCache) estadoActual.esRetoDiario else false,
                    esModoModerno = esModoModernoCache
                )
                _estado.update { it.copy(partidaId = nuevoId) }
            }
        }
    }

    /**
     * Carga una partida guardada por ID (solo si pertenece al modo activo).
     */
    fun cargarPartidaGuardada(id: Long) {
        viewModelScope.launch {
            runCatching {
                val partida = repositorio.cargarPartidaGuardada(id) ?: return@launch
                // Separación estricta: no permitir cargar una partida de un modo distinto al activo
                if (partida.esModoModerno != esModoModernoCache) return@launch

                // Actualizar fecha para que aparezca primero antes de cargar
                repositorio.actualizarFechaUltimoAcceso(id)

                val maxId = partida.tablero.flatten().filterNotNull().maxOfOrNull { it.id } ?: 0L
                reglasJuego.establecerContadorId(maxId)

                // Convertir nivelId a NivelDificultad
                val nivel = NivelDificultad.entries.find { it.id == partida.nivelId }
                    ?: NivelDificultad.NORMAL
                val recordGuardado = maxOf(
                    partida.record,
                    runCatching { temaRepositorio.recordsPorNivel.first()[nivel.id] ?: 0L }.getOrDefault(0L)
                )

                val esModerno = esModoModernoCache
                val maxActualCargado = partida.tablero.flatten().filterNotNull().maxOfOrNull { it.valor } ?: 2
                val contrarrelojEfectivo = esModerno && partida.modoContrarreloj
                val tiempoCargado = partida.tiempoRestanteSegundos.coerceIn(0, GestorRetosPartida.TIEMPO_MAXIMO_CONTRARRELOJ)
                val finPorTiempoCargado = contrarrelojEfectivo && tiempoCargado <= 0
                turnosHastaProximaDorada = 5

                _estado.update {
                    it.copy(
                        tablero = partida.tablero,
                        puntuacion = partida.puntuacion,
                        record = recordGuardado,
                        finDelJuego = reglasJuego.esFinDeJuego(partida.tablero) || finPorTiempoCargado,
                        finPorTiempo = finPorTiempoCargado,
                        cargando = false,
                        puedeDeshacer = false,
                        estadoAnterior = null,
                        historialDeshacer = emptyList(),
                        partidaId = id,
                        nivelActual = nivel,
                        tamanoTablero = if (esModerno) partida.tablero.size.coerceIn(3, 6) else ReglasJuego.TAMANO_TABLERO,
                        ultimaPuntuacionGanada = 0L,
                        contadorMovimientos = 0L,
                        esNuevoRecord = false,
                        hitoCelebracion = null,
                        esRetoDiario = esModerno && partida.esRetoDiario,
                        modoContrarreloj = contrarrelojEfectivo,
                        tiempoRestanteSegundos = if (contrarrelojEfectivo) tiempoCargado else GestorRetosPartida.TIEMPO_INICIAL_CONTRARRELOJ,
                        rachaCombo = 0,
                        casillaDorada = null,
                        notasDoradasParaComodin = 0,
                        miniRetoActual = if (esModerno) gestorRetosPartida.crearMiniRetoInicial(maxActualCargado) else null
                    )
                }
                guardarPartidaActual()
            }
        }
    }

    /**
     * Guarda la partida actual en el slot del modo activo.
     */
    private fun guardarPartidaActual() {
        val modo = esModoModernoCache
        viewModelScope.launch {
            guardarPartidaActualInterno(modo)
        }
    }

    private suspend fun guardarPartidaActualInterno(esModerno: Boolean) {
        runCatching {
            val estadoActual = _estado.value
            if (estadoActual.tablero.isEmpty()) return
            repositorio.guardarPartida(
                tablero = estadoActual.tablero,
                puntuacion = estadoActual.puntuacion,
                record = estadoActual.record,
                nivelId = estadoActual.nivelActual.id,
                partidaId = estadoActual.partidaId,
                modoContrarreloj = if (esModerno) estadoActual.modoContrarreloj else false,
                tiempoRestanteSegundos = if (esModerno) estadoActual.tiempoRestanteSegundos else GestorRetosPartida.TIEMPO_INICIAL_CONTRARRELOJ,
                esRetoDiario = if (esModerno) estadoActual.esRetoDiario else false,
                esModoModerno = esModerno
            )
        }
    }
}

