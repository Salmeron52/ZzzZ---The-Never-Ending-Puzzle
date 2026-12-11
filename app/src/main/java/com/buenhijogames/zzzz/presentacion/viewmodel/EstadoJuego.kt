package com.buenhijogames.zzzz.presentacion.viewmodel

import com.buenhijogames.zzzz.dominio.caso_uso.Direccion
import com.buenhijogames.zzzz.dominio.caso_uso.HitoCelebracion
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
 *
 * @property tablero Estado actual del tablero 4x4
 * @property puntuacion Puntuación actual
 * @property record Récord máximo alcanzado
 * @property finDelJuego Indica si el juego ha terminado
 * @property cargando Indica si se está cargando la partida
 * @property puedeDeshacer Indica si se puede deshacer el último movimiento
 * @property estadoAnterior Snapshot del estado antes del último movimiento
 * @property partidaId ID de la partida guardada actual (null si es nueva)
 * @property nivelActual Nivel de dificultad actual
 */
data class EstadoJuego(
    val tablero: List<List<Ficha?>> = emptyList(),
    val puntuacion: Long = 0L,
    val record: Long = 0L,
    val finDelJuego: Boolean = false,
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
    val cancionRecienCompletadaId: String? = null
)


