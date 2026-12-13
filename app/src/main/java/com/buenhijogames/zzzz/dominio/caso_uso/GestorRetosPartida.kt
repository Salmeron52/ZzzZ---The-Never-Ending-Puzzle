package com.buenhijogames.zzzz.dominio.caso_uso

import com.buenhijogames.zzzz.dominio.modelo.Ficha
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.roundToLong
import kotlin.random.Random

/**
 * Casilla dorada temporal ("Nota de Oro") que aparece sobre el tablero.
 * Si el jugador consigue fusionar una ficha exactamente en esa posición antes de que
 * expiren [turnosRestantes], obtiene puntos x3, tiempo extra en contrarreloj y progreso de comodín.
 */
data class CasillaDorada(
    val fila: Int,
    val columna: Int,
    val turnosRestantes: Int,
    val turnosMaximos: Int = 5
)

enum class TipoMiniReto {
    DOBLE_FUSION,
    COMBO_TRES,
    CAPTURAR_NOTA_DORADA,
    ALCANZAR_LETRA,
    FUSIONES_ACUMULADAS
}

/**
 * Mini-reto relámpago activo durante la partida (solo en Modo Moderno).
 */
data class MiniReto(
    val id: Int,
    val tipo: TipoMiniReto,
    val objetivo: Int,
    val progreso: Int = 0,
    val bonusPuntos: Long = 35L,
    val bonusSegundos: Int = 10
)

/**
 * Resultado de evaluar los retos, combos, nota dorada y bonos de tiempo en un turno.
 */
data class ResultadoRetosTurno(
    val puntosTotalesTurno: Long,
    val rachaCombo: Int,
    val casillaDoradaSiguiente: CasillaDorada?,
    val capturoNotaDorada: Boolean,
    val notasDoradasParaComodin: Int,
    val recargoComodin: Boolean,
    val miniRetoSiguiente: MiniReto,
    val completoMiniReto: Boolean,
    val segundosGanados: Int,
    val turnosHastaProximaDorada: Int
)

/**
 * Motor puro de retos dinámicos en partida:
 * - Casilla / Nota Dorada temporal (x3 puntos + recarga de comodín cada 3 capturas)
 * - Racha de combos encadenados (x2, x3, x4...)
 * - Mini-retos relámpago rotativos
 * - Bonos de tiempo para el Modo Contrarreloj
 */
@Singleton
class GestorRetosPartida @Inject constructor() {

    companion object {
        const val TIEMPO_INICIAL_CONTRARRELOJ = 90
        const val TIEMPO_MAXIMO_CONTRARRELOJ = 180
        const val TURNOS_VIDA_NOTA_DORADA = 5
        const val COOLDOWN_NOTA_DORADA = 7
        const val NOTAS_PARA_RECARGAR_COMODIN = 3

        const val BONUS_SEGUNDOS_FUSION_SIMPLE = 1
        const val BONUS_SEGUNDOS_FUSION_MULTIPLE = 3
        const val BONUS_SEGUNDOS_NOTA_DORADA = 8
        const val BONUS_SEGUNDOS_MINI_RETO = 10
        const val BONUS_SEGUNDOS_HITO_O_MELODIA = 15
    }

    fun crearMiniRetoInicial(fichaMaximaActual: Int = 2): MiniReto {
        return MiniReto(
            id = 1,
            tipo = TipoMiniReto.FUSIONES_ACUMULADAS,
            objetivo = 5,
            progreso = 0,
            bonusPuntos = 25L,
            bonusSegundos = BONUS_SEGUNDOS_MINI_RETO
        )
    }

    fun generarSiguienteMiniReto(
        anterior: MiniReto?,
        fichaMaximaActual: Int,
        random: Random = Random.Default
    ): MiniReto {
        val nuevoId = (anterior?.id ?: 0) + 1
        val tiposCandidatos = TipoMiniReto.entries.filter { it != anterior?.tipo }
        val elegido = tiposCandidatos[random.nextInt(tiposCandidatos.size)]

        return when (elegido) {
            TipoMiniReto.DOBLE_FUSION -> MiniReto(
                id = nuevoId,
                tipo = elegido,
                objetivo = 2,
                bonusPuntos = 35L,
                bonusSegundos = BONUS_SEGUNDOS_MINI_RETO
            )
            TipoMiniReto.COMBO_TRES -> MiniReto(
                id = nuevoId,
                tipo = elegido,
                objetivo = 3,
                bonusPuntos = 40L,
                bonusSegundos = BONUS_SEGUNDOS_MINI_RETO
            )
            TipoMiniReto.CAPTURAR_NOTA_DORADA -> MiniReto(
                id = nuevoId,
                tipo = elegido,
                objetivo = 1,
                bonusPuntos = 50L,
                bonusSegundos = BONUS_SEGUNDOS_MINI_RETO
            )
            TipoMiniReto.ALCANZAR_LETRA -> {
                val objetivoLetra = (fichaMaximaActual + 2).coerceAtLeast(4)
                MiniReto(
                    id = nuevoId,
                    tipo = elegido,
                    objetivo = objetivoLetra,
                    progreso = fichaMaximaActual,
                    bonusPuntos = 45L,
                    bonusSegundos = BONUS_SEGUNDOS_MINI_RETO
                )
            }
            TipoMiniReto.FUSIONES_ACUMULADAS -> MiniReto(
                id = nuevoId,
                tipo = elegido,
                objetivo = 6,
                bonusPuntos = 30L,
                bonusSegundos = BONUS_SEGUNDOS_MINI_RETO
            )
        }
    }

    /**
     * Evalúa un turno ya resuelto por [ReglasJuego.mover].
     */
    fun evaluarTurno(
        tableroPostMovimiento: List<List<Ficha?>>,
        puntosBaseGanados: Long,
        cantidadFusiones: Int,
        fichaMaximaActual: Int,
        huboHito: Boolean,
        rachaComboAnterior: Int,
        casillaDoradaActual: CasillaDorada?,
        turnosHastaProximaDorada: Int,
        notasDoradasParaComodinActual: Int,
        miniRetoActual: MiniReto?,
        esContrarreloj: Boolean,
        random: Random = Random.Default
    ): ResultadoRetosTurno {
        val retoBase = miniRetoActual ?: crearMiniRetoInicial(fichaMaximaActual)

        // 1. Racha de combos
        val nuevaRacha = if (cantidadFusiones > 0) rachaComboAnterior + 1 else 0
        val factorCombo = if (nuevaRacha <= 1) {
            1.0
        } else {
            1.0 + ((nuevaRacha - 1).coerceAtMost(5) * 0.25)
        }

        // 2. Comprobar captura o avance de la Casilla / Nota Dorada
        val capturoDorada = casillaDoradaActual != null &&
            tableroPostMovimiento
                .getOrNull(casillaDoradaActual.fila)
                ?.getOrNull(casillaDoradaActual.columna)
                ?.fusionada == true

        var siguienteDorada: CasillaDorada? = casillaDoradaActual
        var nuevoCooldown = turnosHastaProximaDorada

        if (capturoDorada) {
            siguienteDorada = null
            nuevoCooldown = COOLDOWN_NOTA_DORADA
        } else if (casillaDoradaActual != null) {
            val restantes = casillaDoradaActual.turnosRestantes - 1
            if (restantes <= 0) {
                siguienteDorada = null
                nuevoCooldown = COOLDOWN_NOTA_DORADA
            } else {
                siguienteDorada = casillaDoradaActual.copy(turnosRestantes = restantes)
            }
        } else {
            val bajarCooldown = if (retoBase.tipo == TipoMiniReto.CAPTURAR_NOTA_DORADA) 2 else 1
            nuevoCooldown = (turnosHastaProximaDorada - bajarCooldown).coerceAtLeast(0)
            if (nuevoCooldown == 0) {
                siguienteDorada = generarCasillaDorada(tableroPostMovimiento, random)
                nuevoCooldown = COOLDOWN_NOTA_DORADA
            }
        }

        // Progreso hacia recarga de comodín (cada 3 Notas Doradas)
        var notasAcumuladas = notasDoradasParaComodinActual
        var recargoComodin = false
        if (capturoDorada) {
            notasAcumuladas += 1
            if (notasAcumuladas >= NOTAS_PARA_RECARGAR_COMODIN) {
                notasAcumuladas = 0
                recargoComodin = true
            }
        }

        // 3. Puntuación con multiplicadores (Nota Dorada x3 + Combo)
        var puntosTurno = if (puntosBaseGanados > 0L) {
            (puntosBaseGanados * factorCombo).roundToLong().coerceAtLeast(puntosBaseGanados)
        } else {
            0L
        }
        if (capturoDorada) {
            val baseDorada = maxOf(puntosBaseGanados, 6L)
            puntosTurno += baseDorada * 2L // Con los puntos base = efecto x3
        }

        // 4. Evaluar progreso del Mini-Reto activo
        val progresoActualizado = when (retoBase.tipo) {
            TipoMiniReto.DOBLE_FUSION -> if (cantidadFusiones >= retoBase.objetivo) retoBase.objetivo else 0
            TipoMiniReto.COMBO_TRES -> nuevaRacha.coerceAtMost(retoBase.objetivo)
            TipoMiniReto.CAPTURAR_NOTA_DORADA -> if (capturoDorada) 1 else retoBase.progreso
            TipoMiniReto.ALCANZAR_LETRA -> fichaMaximaActual.coerceAtMost(retoBase.objetivo)
            TipoMiniReto.FUSIONES_ACUMULADAS -> (retoBase.progreso + cantidadFusiones).coerceAtMost(retoBase.objetivo)
        }
        val completoReto = progresoActualizado >= retoBase.objetivo
        val siguienteReto = if (completoReto) {
            puntosTurno += retoBase.bonusPuntos
            generarSiguienteMiniReto(retoBase, fichaMaximaActual, random)
        } else {
            retoBase.copy(progreso = progresoActualizado)
        }

        // 5. Segundos ganados en Modo Contrarreloj
        var segundosGanados = 0
        if (esContrarreloj) {
            if (cantidadFusiones >= 2) {
                segundosGanados += BONUS_SEGUNDOS_FUSION_MULTIPLE
            } else if (cantidadFusiones == 1) {
                segundosGanados += BONUS_SEGUNDOS_FUSION_SIMPLE
            }
            if (capturoDorada) {
                segundosGanados += BONUS_SEGUNDOS_NOTA_DORADA
            }
            if (completoReto) {
                segundosGanados += retoBase.bonusSegundos
            }
            if (huboHito) {
                segundosGanados += BONUS_SEGUNDOS_HITO_O_MELODIA
            }
        }

        return ResultadoRetosTurno(
            puntosTotalesTurno = puntosTurno,
            rachaCombo = nuevaRacha,
            casillaDoradaSiguiente = siguienteDorada,
            capturoNotaDorada = capturoDorada,
            notasDoradasParaComodin = notasAcumuladas,
            recargoComodin = recargoComodin,
            miniRetoSiguiente = siguienteReto,
            completoMiniReto = completoReto,
            segundosGanados = segundosGanados,
            turnosHastaProximaDorada = nuevoCooldown
        )
    }

    /**
     * Elige una casilla alcanzable para la Nota Dorada: prioriza posiciones ocupadas o
     * adyacentes a fichas existentes para que el jugador pueda planificar la fusión encima.
     */
    fun generarCasillaDorada(
        tablero: List<List<Ficha?>>,
        random: Random = Random.Default
    ): CasillaDorada? {
        val n = tablero.size
        if (n <= 0) return null
        val ocupadas = mutableListOf<Pair<Int, Int>>()
        val todas = mutableListOf<Pair<Int, Int>>()
        for (r in 0 until n) {
            for (c in 0 until n) {
                todas.add(r to c)
                if (tablero[r][c] != null) {
                    ocupadas.add(r to c)
                }
            }
        }
        val pool = if (ocupadas.isNotEmpty()) ocupadas else todas
        if (pool.isEmpty()) return null
        val (fila, col) = pool[random.nextInt(pool.size)]
        return CasillaDorada(
            fila = fila,
            columna = col,
            turnosRestantes = TURNOS_VIDA_NOTA_DORADA,
            turnosMaximos = TURNOS_VIDA_NOTA_DORADA
        )
    }
}
