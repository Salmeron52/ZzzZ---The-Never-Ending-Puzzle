package com.buenhijogames.zzzz.presentacion.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.buenhijogames.zzzz.dominio.caso_uso.DetectorHitos
import com.buenhijogames.zzzz.dominio.caso_uso.Direccion
import com.buenhijogames.zzzz.dominio.caso_uso.ReglasJuego
import com.buenhijogames.zzzz.dominio.modelo.NivelDificultad
import com.buenhijogames.zzzz.dominio.repositorio.RepositorioJuego
import com.buenhijogames.zzzz.dominio.repositorio.TemaRepositorio
import com.buenhijogames.zzzz.presentacion.util.GestorSonidos
import dagger.hilt.android.lifecycle.HiltViewModel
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

    init {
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
            temaRepositorio.esModoModerno.collect { esModerno ->
                esModoModernoCache = esModerno
                if (!esModerno) {
                    _estado.update { it.copy(hitoCelebracion = null) }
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
        cargarPartida()
    }

    /**
     * Carga la partida actual o inicia una nueva.
     */
    private fun cargarPartida() {
        viewModelScope.launch {
            runCatching {
                val datosPartida = repositorio.cargarPartida()
                if (datosPartida != null) {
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

                    _estado.update {
                        it.copy(
                            tablero = tablero,
                            puntuacion = puntuacion,
                            record = recordNivel,
                            finDelJuego = reglasJuego.esFinDeJuego(tablero),
                            cargando = false,
                            puedeDeshacer = false,
                            estadoAnterior = null,
                            nivelActual = nivel,
                            tamanoTablero = tablero.size.coerceIn(3, 6),
                            partidaId = datosPartida.partidaId,
                            ultimaPuntuacionGanada = 0L,
                            esNuevoRecord = false
                        )
                    }
                } else {
                    iniciarNuevoJuegoInterno()
                }
            }.onFailure {
                iniciarNuevoJuegoInterno()
            }
        }
    }

    /**
     * Inicia un nuevo juego (uso interno).
     */
    private suspend fun iniciarNuevoJuegoInterno(
        nivel: NivelDificultad = NivelDificultad.NORMAL,
        tamanoTablero: Int = 4
    ) {
        val tamanoSeguro = tamanoTablero.coerceIn(3, 6)
        val tableroNuevo = reglasJuego.inicializarJuego(tamanoSeguro)
        val recordNivel = runCatching {
            temaRepositorio.recordsPorNivel.first()[nivel.id] ?: 0L
        }.getOrDefault(0L)
        runCatching { temaRepositorio.registrarInicioPartida() }
        avanzarSecuenciaSiCorrespondeAlReiniciar()
        _estado.update {
            it.copy(
                tablero = tableroNuevo,
                puntuacion = 0L,
                record = recordNivel,
                finDelJuego = false,
                cargando = false,
                puedeDeshacer = false,
                estadoAnterior = null,
                historialDeshacer = emptyList(),
                partidaId = null,
                nivelActual = nivel,
                tamanoTablero = tamanoSeguro,
                ultimaPuntuacionGanada = 0L,
                esNuevoRecord = false,
                esRetoDiario = false,
                comodinDisponible = true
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
     * Inicia un nuevo juego con el nivel y tamaño de tablero especificados.
     */
    fun iniciarNuevoJuego(
        nivel: NivelDificultad = NivelDificultad.NORMAL,
        tamanoTablero: Int = _estado.value.tamanoTablero
    ) {
        viewModelScope.launch {
            guardarPartidaComoGuardadaInterno()
            iniciarNuevoJuegoInterno(nivel, tamanoTablero)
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

            val nuevaPuntuacion = estadoActual.puntuacion + resultado.puntuacionGanada
            val superoRecord = nuevaPuntuacion > estadoActual.record
            val nuevoRecord = maxOf(estadoActual.record, nuevaPuntuacion)
            val finDelJuego = reglasJuego.esFinDeJuego(tableroConNuevaFicha)

            _estado.update {
                it.copy(
                    tablero = tableroConNuevaFicha,
                    puntuacion = nuevaPuntuacion,
                    record = nuevoRecord,
                    finDelJuego = finDelJuego,
                    puedeDeshacer = nuevoHistorial.isNotEmpty(),
                    estadoAnterior = snapshotAnterior,
                    historialDeshacer = nuevoHistorial,
                    ultimaDireccion = direccion,
                    ultimaPuntuacionGanada = resultado.puntuacionGanada,
                    contadorMovimientos = it.contadorMovimientos + 1L,
                    esNuevoRecord = it.esNuevoRecord || superoRecord,
                    hitoCelebracion = hito ?: it.hitoCelebracion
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
            it.copy(
                melodiasAdivinadas = it.melodiasAdivinadas + 1,
                cancionActualAdivinada = if (esDeLaActual) true else it.cancionActualAdivinada,
                cancionRecienCompletadaId = null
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
            while (historialRecienteMelodias.size > 25) {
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
        val pool = if (noDescubiertas.isNotEmpty() && kotlin.random.Random.nextFloat() < 0.75f) {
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
                com.buenhijogames.zzzz.presentacion.util.MelodiasMovimiento.ID_ALEATORIA -> {
                    cancion = elegirSiguienteAleatoria(excluirId = cancion.id) ?: cancion
                }
            }
        }

        val nota = cancion.notas[indiceNotaMelodia]
        indiceNotaMelodia++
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
                    partidaId = estadoActual.partidaId
                )
                _estado.update { it.copy(partidaId = nuevoId) }
            }
        }
    }

    /**
     * Carga una partida guardada por ID.
     */
    fun cargarPartidaGuardada(id: Long) {
        viewModelScope.launch {
            runCatching {
                // Actualizar fecha para que aparezca primero antes de cargar
                repositorio.actualizarFechaUltimoAcceso(id)
                
                val partida = repositorio.cargarPartidaGuardada(id) ?: return@launch
                
                val maxId = partida.tablero.flatten().filterNotNull().maxOfOrNull { it.id } ?: 0L
                reglasJuego.establecerContadorId(maxId)
                
                // Convertir nivelId a NivelDificultad
                val nivel = NivelDificultad.entries.find { it.id == partida.nivelId } 
                    ?: NivelDificultad.NORMAL
                val recordGuardado = maxOf(
                    partida.record,
                    runCatching { temaRepositorio.recordsPorNivel.first()[nivel.id] ?: 0L }.getOrDefault(0L)
                )
                
                _estado.update {
                    it.copy(
                        tablero = partida.tablero,
                        puntuacion = partida.puntuacion,
                        record = recordGuardado,
                        finDelJuego = reglasJuego.esFinDeJuego(partida.tablero),
                        cargando = false,
                        puedeDeshacer = false,
                        estadoAnterior = null,
                        partidaId = id,
                        nivelActual = nivel,
                        tamanoTablero = partida.tablero.size.coerceIn(3, 6),
                        ultimaPuntuacionGanada = 0L,
                        esNuevoRecord = false
                    )
                }
                guardarPartidaActual()
            }
        }
    }

    /**
     * Guarda la partida actual en la base de datos.
     */
    private fun guardarPartidaActual() {
        viewModelScope.launch {
            runCatching {
                val estadoActual = _estado.value
                repositorio.guardarPartida(
                    tablero = estadoActual.tablero,
                    puntuacion = estadoActual.puntuacion,
                    record = estadoActual.record,
                    nivelId = estadoActual.nivelActual.id,
                    partidaId = estadoActual.partidaId
                )
            }
        }
    }
}

