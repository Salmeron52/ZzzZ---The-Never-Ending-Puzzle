package com.buenhijogames.zzzz.dominio.caso_uso

import javax.inject.Inject
import javax.inject.Singleton

/**
 * Representa un hito alcanzado que merece celebración visual y sonora.
 */
data class HitoCelebracion(
    val valor: Int,
    val etiqueta: String,
    val esPrimeraVezHistorica: Boolean,
    val idEvento: Long = System.currentTimeMillis()
)

/**
 * Detecta hitos significativos al fusionar fichas:
 * - Primera vez histórica en M (mitad del alfabeto, valor 13)
 * - Alcanzar Z (26), AA (27), AB (28), AC (29)... cada nuevo salto desde Z en adelante
 * - Alcanzar ZzzZ (475254)
 */
@Singleton
class DetectorHitos @Inject constructor(
    private val conversorLetras: ConversorLetras
) {
    companion object {
        const val VALOR_M = 13
        const val VALOR_Z = 26
        const val VALOR_ZZZZ = 475254
    }

    /**
     * Evalúa si el [valorMaximoNuevo] recién alcanzado tras un movimiento merece celebración.
     *
     * @param valorMaximoNuevo Valor más alto presente en el tablero tras el movimiento
     * @param maxAnteriorPartida Valor más alto que ya existía en esta partida antes del movimiento
     * @param maxHistoricoGlobal Valor más alto alcanzado históricamente por el jugador
     */
    fun evaluarHito(
        valorMaximoNuevo: Int,
        maxAnteriorPartida: Int,
        maxHistoricoGlobal: Int
    ): HitoCelebracion? {
        if (valorMaximoNuevo <= maxAnteriorPartida) return null

        val esPrimeraVezHistorica = valorMaximoNuevo > maxHistoricoGlobal
        val mereceCelebracion = when {
            valorMaximoNuevo >= VALOR_Z -> true // Z, AA, AB, AC... cada avance desde Z
            valorMaximoNuevo == VALOR_M && esPrimeraVezHistorica -> true // Mitad del alfabeto por primera vez
            else -> false
        }

        if (!mereceCelebracion) return null

        return HitoCelebracion(
            valor = valorMaximoNuevo,
            etiqueta = conversorLetras.obtenerEtiqueta(valorMaximoNuevo),
            esPrimeraVezHistorica = esPrimeraVezHistorica
        )
    }
}
