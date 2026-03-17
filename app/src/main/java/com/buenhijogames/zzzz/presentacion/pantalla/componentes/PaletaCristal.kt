package com.buenhijogames.zzzz.presentacion.pantalla.componentes

import androidx.annotation.Keep
import androidx.compose.ui.graphics.Color

/**
 * Paleta de colores para el modo visual Cristal (Glassmorphism).
 * Proporciona colores pastel translúcidos y funciones para alpha values
 * que crean el efecto de vidrio esmerilado inspirado en iOS.
 */
@Keep
object PaletaCristal {
    
    // Colores pastel base para cada valor de ficha
    private val coloresPastel = mapOf(
        1 to Color(0xFFB3D9FF),   // Azul pastel
        2 to Color(0xFFFFF4B3),   // Amarillo pastel
        3 to Color(0xFFFFD9B3),   // Melocotón pastel
        4 to Color(0xFFFFB3D9),   // Rosa pastel
        5 to Color(0xFFE6B3FF),   // Lavanda pastel
        6 to Color(0xFFD9B3FF),   // Lila pastel
        7 to Color(0xFFB3C2FF),   // Índigo pastel
        8 to Color(0xFFB3E6FF),   // Celeste pastel
        9 to Color(0xFFB3FFF4),   // Aqua pastel
        10 to Color(0xFFB3FFD9),  // Menta pastel
        11 to Color(0xFFD9FFB3)   // Verde pastel
    )
    
    /**
     * Obtiene el color pastel base para un valor de ficha.
     * Para valores >11, genera colores dinámicamente con HSL.
     */
    fun obtenerColorCristalParaValor(valor: Int): Color {
        return coloresPastel[valor] ?: run {
            // Generación dinámica para valores >11
            val hue = ((valor - 1) * 30f) % 360f
            Color.hsl(hue, saturation = 0.3f, lightness = 0.85f)
        }
    }
    
    /**
     * Obtiene el alpha del fondo según el valor.
     * Valores más altos tienen mayor opacidad para mejor legibilidad.
     */
    fun obtenerAlphaFondo(valor: Int): Float {
        return when {
            valor <= 3 -> 0.15f
            valor <= 7 -> 0.20f
            else -> 0.25f
        }
    }
    
    /**
     * Obtiene el alpha del borde según el valor.
     * Bordes más visibles en valores altos.
     */
    fun obtenerAlphaBorde(valor: Int): Float {
        return when {
            valor <= 3 -> 0.4f
            valor <= 7 -> 0.5f
            else -> 0.6f
        }
    }
    
    /**
     * Obtiene el color del borde brillante según el tema.
     */
    fun obtenerColorBordeCristal(esOscuro: Boolean): Color {
        return if (esOscuro) {
            Color.White
        } else {
            Color(0xFF666666)  // Gris medio
        }
    }
    
    /**
     * Obtiene el color de fondo para celdas vacías.
     */
    fun obtenerColorCeldaVacia(esOscuro: Boolean): Color {
        return if (esOscuro) {
            Color.White.copy(alpha = 0.05f)
        } else {
            Color.Black.copy(alpha = 0.05f)
        }
    }
    
    /**
     * Obtiene el color de borde para celdas vacías.
     */
    fun obtenerColorBordeCeldaVacia(esOscuro: Boolean): Color {
        return if (esOscuro) {
            Color.White.copy(alpha = 0.1f)
        } else {
            Color.Black.copy(alpha = 0.1f)
        }
    }
    
    // Colores para elementos de UI
    
    /**
     * Obtiene el color de fondo de la pantalla.
     */
    fun obtenerColorFondoPantalla(esOscuro: Boolean): Color {
        return if (esOscuro) {
            Color(0xFF0A0A0A).copy(alpha = 0.95f)
        } else {
            Color(0xFFFAFAFA).copy(alpha = 0.95f)
        }
    }
    
    /**
     * Obtiene el color del título "ZzzZ".
     */
    fun obtenerColorTitulo(): Color {
        return Color(0xFF6B9FFF).copy(alpha = 0.9f)  // Azul brillante
    }
    
    /**
     * Obtiene el color del texto del nivel.
     */
    fun obtenerColorNivel(): Color {
        return Color(0xFFFF6B9F).copy(alpha = 0.85f)  // Rosa brillante
    }
    
    /**
     * Obtiene el color de fondo de las tarjetas.
     */
    fun obtenerColorTarjeta(esOscuro: Boolean): Color {
        return if (esOscuro) {
            Color.White.copy(alpha = 0.2f)
        } else {
            Color.Black.copy(alpha = 0.15f)
        }
    }
    
    /**
     * Obtiene el color del borde de las tarjetas.
     */
    fun obtenerColorBordeTarjeta(esOscuro: Boolean): Color {
        return if (esOscuro) {
            Color.White.copy(alpha = 0.5f)
        } else {
            Color.Black.copy(alpha = 0.3f)
        }
    }
    
    // Colores para botones de acción
    
    /**
     * Obtiene el color del botón deshacer.
     */
    fun obtenerColorBotonDeshacer(): Color {
        return Color(0xFFB3D9FF)  // Azul pastel
    }
    
    /**
     * Obtiene el color del botón nuevo juego.
     */
    fun obtenerColorBotonNuevoJuego(): Color {
        return Color(0xFFD9FFB3)  // Verde pastel
    }
    
    /**
     * Obtiene el color del botón partidas guardadas.
     */
    fun obtenerColorBotonPartidasGuardadas(): Color {
        return Color(0xFFE6B3FF)  // Lavanda pastel
    }
    
    /**
     * Obtiene el color del botón menú.
     */
    fun obtenerColorBotonMenu(): Color {
        return Color(0xFFFFD9B3)  // Melocotón pastel
    }
}
