package com.buenhijogames.zzzz.dominio.caso_uso

import javax.inject.Inject
import javax.inject.Singleton

/**
 * Categoría de celebración al alcanzar un hito.
 */
enum class TipoCelebracion {
    /** Celebración menor: primera vez que aparece 'Z' en una posición (Z, AZ, ZA, AAZ, AZA, ZAA...). */
    MENOR,
    /** Celebración grande escalada: salto de número de letras (AA, AAA, AAAA...) o ZzzZ. */
    GRANDE
}

/**
 * Representa un hito alcanzado que merece celebración visual y sonora.
 *
 * @property nivelIntensidad Escala de magnitud:
 * - En GRANDE: 1 para 2 letras (AA), 2 para 3 letras (AAA), 3 para 4 letras (AAAA), 5 para ZzzZ.
 * - En MENOR: 1..L según la importancia de la posición de la 'Z' (más a la izquierda = mayor).
 */
data class HitoCelebracion(
    val valor: Int,
    val etiqueta: String,
    val tipo: TipoCelebracion,
    val nivelIntensidad: Int,
    val esPrimeraVezHistorica: Boolean,
    val idEvento: Long = System.currentTimeMillis()
)

/**
 * Detecta hitos significativos al fusionar fichas:
 * - GRANDES celebraciones (cada vez mayores): al pasar de 1→2 letras (AA), 2→3 (AAA), 3→4 (AAAA)... y ZzzZ.
 * - Celebraciones MENORES: al conseguir una 'Z' por primera vez en una posición determinada para esa longitud:
 *   - 1 letra: Z
 *   - 2 letras: AZ (#Z), ZA (Z#)
 *   - 3 letras: AAZ (##Z), AZA (#Z#), ZAA (Z##)
 *   - N letras: exactamente una 'Z' y el resto 'A'
 */
@Singleton
class DetectorHitos @Inject constructor(
    private val conversorLetras: ConversorLetras
) {
    companion object {
        const val VALOR_ZZZZ = 475254
    }

    /**
     * Evalúa si el [valorMaximoNuevo] recién alcanzado tras un movimiento merece celebración.
     */
    fun evaluarHito(
        valorMaximoNuevo: Int,
        maxAnteriorPartida: Int,
        maxHistoricoGlobal: Int
    ): HitoCelebracion? {
        if (valorMaximoNuevo <= maxAnteriorPartida || valorMaximoNuevo <= 0) return null

        val etiqueta = conversorLetras.obtenerEtiqueta(valorMaximoNuevo)
        if (etiqueta.isEmpty()) return null

        val esPrimeraVezHistorica = valorMaximoNuevo > maxHistoricoGlobal

        // 1. Celebración legendaria: ZzzZ
        if (valorMaximoNuevo == VALOR_ZZZZ) {
            return HitoCelebracion(
                valor = valorMaximoNuevo,
                etiqueta = etiqueta,
                tipo = TipoCelebracion.GRANDE,
                nivelIntensidad = 5,
                esPrimeraVezHistorica = esPrimeraVezHistorica
            )
        }

        // 2. Gran celebración escalada: salto de número de letras (AA, AAA, AAAA...)
        if (etiqueta.length >= 2 && etiqueta.all { it == 'A' }) {
            val intensidad = (etiqueta.length - 1).coerceAtLeast(1)
            return HitoCelebracion(
                valor = valorMaximoNuevo,
                etiqueta = etiqueta,
                tipo = TipoCelebracion.GRANDE,
                nivelIntensidad = intensidad,
                esPrimeraVezHistorica = esPrimeraVezHistorica
            )
        }

        // 3. Celebración menor: primera vez con 'Z' en una posición determinada (Z, AZ, ZA, AAZ, AZA, ZAA...)
        if (esPrimeraZEnPosicion(etiqueta)) {
            val indiceZ = etiqueta.indexOf('Z')
            // Posición más a la izquierda (índice 0) implica mayor avance que la derecha
            val intensidad = (etiqueta.length - indiceZ).coerceAtLeast(1)
            return HitoCelebracion(
                valor = valorMaximoNuevo,
                etiqueta = etiqueta,
                tipo = TipoCelebracion.MENOR,
                nivelIntensidad = intensidad,
                esPrimeraVezHistorica = esPrimeraVezHistorica
            )
        }

        return null
    }

    /**
     * En Base 26 biyectiva, la primera ficha de longitud L que contiene 'Z' en la posición p
     * está formada exactamente por 'A' en todas las posiciones excepto una única 'Z' en p.
     * Ejemplos: "Z", "AZ", "ZA", "AAZ", "AZA", "ZAA", "AAAZ"...
     */
    private fun esPrimeraZEnPosicion(etiqueta: String): Boolean {
        var contadorZ = 0
        for (c in etiqueta) {
            when (c) {
                'Z' -> contadorZ++
                'A' -> Unit
                else -> return false
            }
            if (contadorZ > 1) return false
        }
        return contadorZ == 1
    }
}
