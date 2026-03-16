package com.buenhijogames.zzzz.presentacion.pantalla.componentes

import androidx.annotation.Keep
import androidx.compose.ui.graphics.Color

/**
 * Utilidad para calcular colores de texto con contraste óptimo sobre gradientes.
 * Implementa el algoritmo de luminosidad relativa según WCAG 2.0.
 */
@Keep
object CalculadorContraste {
    
    /**
     * Calcula el color de texto óptimo (blanco o negro) para un gradiente.
     * Usa la luminosidad promedio de los colores del gradiente.
     * 
     * @param colores Lista de colores que componen el gradiente
     * @return Color.White si el fondo es oscuro, Color.Black si es claro
     */
    fun obtenerColorTextoParaGradiente(colores: List<Color>): Color {
        if (colores.isEmpty()) return Color.White
        val luminosidadPromedio = colores.map { calcularLuminosidad(it) }.average()
        return if (luminosidadPromedio < 0.5f) Color.White else Color.Black
    }
    
    /**
     * Calcula la luminosidad relativa de un color según WCAG 2.0.
     * Fórmula: L = 0.2126 * R + 0.7152 * G + 0.0722 * B
     * donde R, G, B son valores linealizados (gamma-corrected).
     * 
     * @param color Color a analizar
     * @return Luminosidad en el rango [0, 1]
     */
    private fun calcularLuminosidad(color: Color): Float {
        val r = linealizarComponente(color.red)
        val g = linealizarComponente(color.green)
        val b = linealizarComponente(color.blue)
        
        return 0.2126f * r + 0.7152f * g + 0.0722f * b
    }
    
    /**
     * Linealiza un componente de color (gamma correction).
     * Convierte de sRGB a espacio lineal.
     */
    private fun linealizarComponente(componente: Float): Float {
        return if (componente <= 0.03928f) {
            componente / 12.92f
        } else {
            Math.pow(((componente + 0.055) / 1.055).toDouble(), 2.4).toFloat()
        }
    }
    
    /**
     * Obtiene el color de texto para un valor de ficha específico.
     * Extrae los colores del gradiente y calcula el contraste.
     */
    fun obtenerColorTextoParaValor(valor: Int): Color {
        // Extraer colores del gradiente
        val colores = when (valor) {
            1 -> listOf(Color(0xFFE3F2FD), Color(0xFFBBDEFB))
            2 -> listOf(Color(0xFFFFF9C4), Color(0xFFFFF59D))
            3 -> listOf(Color(0xFFFFCCBC), Color(0xFFFFAB91))
            4 -> listOf(Color(0xFFFF8A80), Color(0xFFFF5252))
            5 -> listOf(Color(0xFFEA80FC), Color(0xFFE040FB))
            6 -> listOf(Color(0xFFB388FF), Color(0xFF7C4DFF))
            7 -> listOf(Color(0xFF8C9EFF), Color(0xFF536DFE))
            8 -> listOf(Color(0xFF82B1FF), Color(0xFF448AFF))
            9 -> listOf(Color(0xFF80D8FF), Color(0xFF40C4FF))
            10 -> listOf(Color(0xFF84FFFF), Color(0xFF18FFFF))
            11 -> listOf(Color(0xFFA7FFEB), Color(0xFF64FFDA))
            else -> {
                val hue1 = ((valor - 1) * 30f) % 360f
                val hue2 = (hue1 + 30f) % 360f
                listOf(
                    Color.hsl(hue1, 0.7f, 0.75f),
                    Color.hsl(hue2, 0.7f, 0.65f)
                )
            }
        }
        
        return obtenerColorTextoParaGradiente(colores)
    }
}
