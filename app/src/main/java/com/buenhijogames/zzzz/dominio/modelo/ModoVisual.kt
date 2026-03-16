package com.buenhijogames.zzzz.dominio.modelo

import androidx.annotation.Keep
import androidx.annotation.StringRes
import com.buenhijogames.zzzz.R

/**
 * Representa los diferentes modos visuales disponibles en el juego.
 * Sealed interface para garantizar exhaustividad en when expressions.
 * 
 * Cada modo visual define cómo se renderizan las fichas y el tablero:
 * - Clásico: Fichas sólidas con colores (modo por defecto)
 * - Neon: Fichas transparentes con bordes de neón brillantes (optimizado para OLED)
 */
@Keep
sealed interface ModoVisual {
    val id: String
    @get:StringRes
    val nombreRes: Int
    
    /**
     * Modo visual clásico con fichas sólidas de colores.
     * Este es el modo por defecto y preserva la apariencia original del juego.
     */
    @Keep
    data object Clasico : ModoVisual {
        override val id = "clasico"
        override val nombreRes = R.string.visual_mode_classic
    }
    
    /**
     * Modo visual neon con fichas transparentes y bordes brillantes.
     * Optimizado para pantallas OLED con fondo negro puro.
     */
    @Keep
    data object Neon : ModoVisual {
        override val id = "neon"
        override val nombreRes = R.string.visual_mode_neon
    }
    
    companion object {
        /**
         * Deserializa un modo visual desde su identificador.
         * Usa fallback seguro a Clásico si el ID no es reconocido.
         * 
         * @param id Identificador del modo visual
         * @return Modo visual correspondiente o Clásico si no se reconoce
         */
        fun fromId(id: String): ModoVisual = when (id) {
            Clasico.id -> Clasico
            Neon.id -> Neon
            else -> Clasico // Fallback seguro para IDs desconocidos
        }
        
        /**
         * Retorna la lista de todos los modos visuales disponibles.
         * 
         * @return Lista inmutable de todos los modos visuales
         */
        fun valores(): List<ModoVisual> = listOf(Clasico, Neon)
    }
}
