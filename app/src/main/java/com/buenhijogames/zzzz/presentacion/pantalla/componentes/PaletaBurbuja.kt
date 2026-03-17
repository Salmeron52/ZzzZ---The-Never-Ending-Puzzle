package com.buenhijogames.zzzz.presentacion.pantalla.componentes

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

/**
 * Paleta de colores para el Modo Visual Burbuja.
 * Contiene colores estilo agua, translúcidos, cyan, lila y verde menta.
 */
object PaletaBurbuja {
    
    // ==========================================
    // COLORES DE FICHAS
    // ==========================================
    
    // Paleta de colores para las burbujas (translúcidos y jabonosos)
    private val coloresBurbujaClaro = listOf(
        Color(0xFFE0FFFF), // Light Cyan (1)
        Color(0xFFB0E0E6), // Powder Blue (2)
        Color(0xFFAFEEEE), // Pale Turquoise (3)
        Color(0xFFE6E6FA), // Lavender (4)
        Color(0xFFFFB6C1), // Light Pink (5)
        Color(0xFF98FB98), // Pale Green (6)
        Color(0xFFF0E68C), // Khaki (7)
        Color(0xFFDDA0DD), // Plum (8)
        Color(0xFF87CEFA), // Light Sky Blue (9)
        Color(0xFFFFDAB9), // Peach Puff (10)
        Color(0xFF00FA9A)  // Medium Spring Green (11)
    )
    
    private val coloresBurbujaOscuro = listOf(
        Color(0xFF00CED1), // Dark Turquoise (1)
        Color(0xFF4169E1), // Royal Blue (2)
        Color(0xFF9370DB), // Medium Purple (3)
        Color(0xFFFF69B4), // Hot Pink (4)
        Color(0xFF20B2AA), // Light Sea Green (5)
        Color(0xFFDC143C), // Crimson (6)
        Color(0xFFFFD700), // Gold (7)
        Color(0xFF8A2BE2), // Blue Violet (8)
        Color(0xFF00BFFF), // Deep Sky Blue (9)
        Color(0xFFFF8C00), // Dark Orange (10)
        Color(0xFF32CD32)  // Lime Green (11)
    )

    fun obtenerColorBurbujaParaValor(valor: Int, esOscuro: Boolean): Color {
        val indice = valor - 1
        val lista = if (esOscuro) coloresBurbujaOscuro else coloresBurbujaClaro
        
        return if (indice in lista.indices) {
            lista[indice]
        } else {
            // Generar colores procedimentales para valores mayores a 11
            val hue = (indice * 30f) % 360f
            val saturation = if (esOscuro) 0.8f else 0.5f
            val lightness = if (esOscuro) 0.5f else 0.8f
            Color.hsl(hue, saturation, lightness)
        }
    }

    // Nivel de transparencia de la burbuja (para el fondo)
    fun obtenerAlphaFondoBurbuja(esOscuro: Boolean): Float = if (esOscuro) 0.35f else 0.4f
    
    // Nivel de transparencia de los reflejos
    fun obtenerAlphaReflejoBurbuja(esOscuro: Boolean): Float = if (esOscuro) 0.5f else 0.7f

    // ==========================================
    // FONDO Y UI GLOBAL
    // ==========================================
    
    fun obtenerColorCeldaVacia(esOscuro: Boolean): Color {
        return if (esOscuro) Color(0xFF051C2C) else Color(0xFFE8F6FA) 
    }
    
    fun obtenerGradianteFondoPantalla(esOscuro: Boolean): Brush {
        return if (esOscuro) {
            Brush.linearGradient(
                colors = listOf(
                    Color(0xFF0B1B3D), // Deep sea blue
                    Color(0xFF133857)  // Ocean depth
                ),
                start = Offset.Zero,
                end = Offset.Infinite
            )
        } else {
            Brush.linearGradient(
                colors = listOf(
                    Color(0xFFD4F0F0), // Pale sky
                    Color(0xFF8CBED6)  // Light sea
                ),
                start = Offset.Zero,
                end = Offset.Infinite
            )
        }
    }
    
    // ==========================================
    // TEXTOS Y TÍTULOS
    // ==========================================

    fun obtenerColorTitulo(esOscuro: Boolean): Color {
        return if (esOscuro) Color(0xFF00FFFF) else Color(0xFF008B8B) // Cyan neón u oscuro
    }

    fun obtenerColorNivel(esOscuro: Boolean): Color {
        return if (esOscuro) Color(0xFFAFEEEE) else Color(0xFF4682B4)
    }

    // ==========================================
    // BOTONES Y TARJETAS
    // ==========================================
    
    fun obtenerColorBotonDeshacer(esOscuro: Boolean): Color = if (esOscuro) Color(0xFF4DD0E1) else Color(0xFF00BCD4)
    fun obtenerColorBotonNuevoJuego(esOscuro: Boolean): Color = if (esOscuro) Color(0xFF81C784) else Color(0xFF4CAF50)
    fun obtenerColorBotonPartidasGuardadas(esOscuro: Boolean): Color = if (esOscuro) Color(0xFFBA68C8) else Color(0xFF9C27B0)
    fun obtenerColorBotonMenu(esOscuro: Boolean): Color = if (esOscuro) Color(0xFFFFB74D) else Color(0xFFFF9800)

    fun obtenerColorTarjeta(esOscuro: Boolean): Color {
        return if (esOscuro) Color(0xFF16324D) else Color(0xFFB3E5FC)
    }
}
