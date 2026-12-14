package com.buenhijogames.zzzz.datos.repositorio

import com.buenhijogames.zzzz.datos.local.Convertidores
import com.buenhijogames.zzzz.datos.local.PartidaDao
import com.buenhijogames.zzzz.datos.local.PartidaEntidad
import com.buenhijogames.zzzz.datos.local.PartidaGuardadaEntidad
import com.buenhijogames.zzzz.dominio.modelo.Ficha
import com.buenhijogames.zzzz.dominio.repositorio.PartidaGuardada
import com.buenhijogames.zzzz.dominio.repositorio.RepositorioJuego
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementación del repositorio usando Room para persistencia.
 */
@Singleton
class RepositorioJuegoImpl @Inject constructor(
    private val partidaDao: PartidaDao
) : RepositorioJuego {

    private val mutex = Mutex()

    // ========== Partida Actual ==========

    private fun slotPorModo(esModoModerno: Boolean): Int = if (esModoModerno) 1 else 2

    override suspend fun guardarPartida(
        tablero: List<List<Ficha?>>,
        puntuacion: Long,
        record: Long,
        nivelId: Int,
        partidaId: Long?,
        modoContrarreloj: Boolean,
        tiempoRestanteSegundos: Int,
        esRetoDiario: Boolean,
        esModoModerno: Boolean
    ) {
        mutex.withLock {
            runCatching {
                val tableroJson = Convertidores.tableroAJson(tablero)
                val contadorFichas = Convertidores.obtenerMaximoId(tablero)
                val entidad = PartidaEntidad(
                    id = slotPorModo(esModoModerno),
                    tableroJson = tableroJson,
                    puntuacion = puntuacion,
                    record = record,
                    contadorFichas = contadorFichas,
                    nivelId = nivelId,
                    partidaId = partidaId,
                    modoContrarreloj = if (esModoModerno) modoContrarreloj else false,
                    tiempoRestanteSegundos = if (esModoModerno) tiempoRestanteSegundos else 90,
                    esRetoDiario = if (esModoModerno) esRetoDiario else false,
                    esModoModerno = esModoModerno
                )
                partidaDao.guardarPartida(entidad)
            }
        }
    }

    override suspend fun cargarPartida(esModoModerno: Boolean): RepositorioJuego.DatosPartidaActual? {
        return runCatching {
            val entidad = partidaDao.obtenerPartida(slotPorModo(esModoModerno)) ?: return null
            val tablero = Convertidores.jsonATablero(entidad.tableroJson)
            RepositorioJuego.DatosPartidaActual(
                tablero = tablero,
                puntuacion = entidad.puntuacion,
                record = entidad.record,
                nivelId = entidad.nivelId,
                partidaId = entidad.partidaId,
                modoContrarreloj = if (esModoModerno) entidad.modoContrarreloj else false,
                tiempoRestanteSegundos = if (esModoModerno) entidad.tiempoRestanteSegundos else 90,
                esRetoDiario = if (esModoModerno) entidad.esRetoDiario else false,
                esModoModerno = esModoModerno
            )
        }.getOrNull()
    }

    override suspend fun eliminarPartida(esModoModerno: Boolean) {
        runCatching {
            partidaDao.eliminarPartida(slotPorModo(esModoModerno))
        }
    }

    // ========== Partidas Guardadas Múltiples ==========

    override suspend fun guardarPartidaComoGuardada(
        tablero: List<List<Ficha?>>,
        puntuacion: Long,
        record: Long,
        nivelId: Int,
        partidaId: Long?,
        modoContrarreloj: Boolean,
        tiempoRestanteSegundos: Int,
        esRetoDiario: Boolean,
        esModoModerno: Boolean
    ): Long {
        return mutex.withLock {
            runCatching {
                val tableroJson = Convertidores.tableroAJson(tablero)
                val contadorFichas = Convertidores.obtenerMaximoId(tablero)
                val fichaMaxima = tablero.flatten().filterNotNull().maxOfOrNull { it.valor } ?: 1
                val ahora = System.currentTimeMillis()

                if (partidaId != null) {
                    // Actualizar partida existente
                    partidaDao.actualizarPartidaGuardada(
                        id = partidaId,
                        tableroJson = tableroJson,
                        puntuacion = puntuacion,
                        record = record,
                        fichaMaxima = fichaMaxima,
                        fechaModificacion = ahora,
                        contadorFichas = contadorFichas,
                        nivelId = nivelId,
                        modoContrarreloj = modoContrarreloj,
                        tiempoRestanteSegundos = tiempoRestanteSegundos,
                        esRetoDiario = esRetoDiario,
                        esModoModerno = esModoModerno
                    )
                    partidaId
                } else {
                    // Crear nueva partida
                    val nombre = generarNombrePartida()
                    val entidad = PartidaGuardadaEntidad(
                        nombre = nombre,
                        tableroJson = tableroJson,
                        puntuacion = puntuacion,
                        record = record,
                        fichaMaxima = fichaMaxima,
                        fechaCreacion = ahora,
                        fechaModificacion = ahora,
                        contadorFichas = contadorFichas,
                        nivelId = nivelId,
                        modoContrarreloj = modoContrarreloj,
                        tiempoRestanteSegundos = tiempoRestanteSegundos,
                        esRetoDiario = esRetoDiario,
                        esModoModerno = esModoModerno
                    )
                    partidaDao.insertarPartidaGuardada(entidad)
                }
            }.getOrElse { 0L }
        }
    }

    override fun obtenerPartidasGuardadas(): Flow<List<PartidaGuardada>> {
        return partidaDao.obtenerTodasLasPartidas().map { lista ->
            lista.map { entidad -> entidadAPartidaGuardada(entidad) }
        }
    }

    override suspend fun cargarPartidaGuardada(id: Long): PartidaGuardada? {
        return runCatching {
            val entidad = partidaDao.obtenerPartidaGuardadaPorId(id) ?: return null
            entidadAPartidaGuardada(entidad)
        }.getOrNull()
    }

    override suspend fun eliminarPartidaGuardada(id: Long) {
        runCatching {
            partidaDao.eliminarPartidaGuardada(id)
        }
    }

    // ========== Helpers ==========

    private fun entidadAPartidaGuardada(entidad: PartidaGuardadaEntidad): PartidaGuardada {
        return PartidaGuardada(
            id = entidad.id,
            nombre = entidad.nombre,
            tablero = Convertidores.jsonATablero(entidad.tableroJson),
            puntuacion = entidad.puntuacion,
            record = entidad.record,
            fichaMaxima = entidad.fichaMaxima,
            fechaCreacion = entidad.fechaCreacion,
            fechaModificacion = entidad.fechaModificacion,
            nivelId = entidad.nivelId,
            modoContrarreloj = entidad.modoContrarreloj,
            tiempoRestanteSegundos = entidad.tiempoRestanteSegundos,
            esRetoDiario = entidad.esRetoDiario,
            esModoModerno = entidad.esModoModerno
        )
    }

    private fun generarNombrePartida(): String {
        val formato = SimpleDateFormat("dd MMM · HH:mm", Locale.getDefault())
        return formato.format(Date())
    }
    
    override suspend fun actualizarFechaUltimoAcceso(id: Long) {
        runCatching {
            partidaDao.actualizarFechaModificacion(id, System.currentTimeMillis())
        }
    }
}


