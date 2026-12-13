package com.buenhijogames.zzzz.presentacion.viewmodel

import com.buenhijogames.zzzz.dominio.caso_uso.CasillaDorada
import com.buenhijogames.zzzz.dominio.caso_uso.Direccion
import com.buenhijogames.zzzz.dominio.caso_uso.GestorRetosPartida
import com.buenhijogames.zzzz.dominio.caso_uso.HitoCelebracion
import com.buenhijogames.zzzz.dominio.caso_uso.MiniReto
import com.buenhijogames.zzzz.dominio.modelo.Ficha
import com.buenhijogames.zzzz.dominio.modelo.NivelDificultad

/**
 * Snapshot del estado para poder deshacer.
 */
data class SnapshotEstado(
    val tablero: List<List<Ficha?>>,
    val puntuacion: Long
)

/**
 * Estado de la UI del juego.
 */
data class EstadoJuego(
    val tablero: List<List<Ficha?>> = emptyList(),
    val puntuacion: Long = 0L,
    val record: Long = 0L,
    val finDelJuego: Boolean = false,
    val finPorTiempo: Boolean = false,
    val cargando: Boolean = true,
    val puedeDeshacer: Boolean = false,
    val estadoAnterior: SnapshotEstado? = null,
    val historialDeshacer: List<SnapshotEstado> = emptyList(),
    val partidaId: Long? = null,
    val nivelActual: NivelDificultad = NivelDificultad.NORMAL,
    val tamanoTablero: Int = 4,
    val ultimaDireccion: Direccion? = null,  // Dirección del último movimiento para sincronizar animaciones
    val ultimaPuntuacionGanada: Long = 0L,
    val contadorMovimientos: Long = 0L,
    val esNuevoRecord: Boolean = false,
    val hitoCelebracion: HitoCelebracion? = null,
    val esRetoDiario: Boolean = false,
    val comodinDisponible: Boolean = true,
    val cancionActualId: String? = com.buenhijogames.zzzz.presentacion.util.MelodiasMovimiento.canciones.firstOrNull()?.id,
    val melodiasAdivinadas: Int = 0,
    val indiceNotaMelodiaActual: Int = 0,
    val totalNotasMelodiaActual: Int = com.buenhijogames.zzzz.presentacion.util.MelodiasMovimiento.canciones.firstOrNull()?.notas?.size ?: 0,
    val pulsoNotaMusical: Long = 0L,
    val ultimaNotaFueFusion: Boolean = false,
    val ultimaNotaFrecuenciaHz: Double = 0.0,
    val ultimaNotaDuracionMs: Int = 0,
    val cancionActualAdivinada: Boolean = false,
    val cancionRecienCompletadaId: String? = null,
    // Retos dinámicos (Nota Dorada, Combos, Mini-Retos) y Modo Contrarreloj
    val modoContrarreloj: Boolean = false,
    val tiempoRestanteSegundos: Int = GestorRetosPartida.TIEMPO_INICIAL_CONTRARRELOJ,
    val ultimoBonusSegundos: Int = 0,
    val pulsoBonusTiempo: Long = 0L,
    val rachaCombo: Int = 0,
    val casillaDorada: CasillaDorada? = null,
    val notasDoradasParaComodin: Int = 0,
    val pulsoCapturaDorada: Long = 0L,
    val miniRetoActual: MiniReto? = null,
    val pulsoRetoCompletado: Long = 0L
)



