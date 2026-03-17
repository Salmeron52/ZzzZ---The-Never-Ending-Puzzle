package com.buenhijogames.zzzz.presentacion.pantalla.componentes

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

/**
 * Paleta de colores para el Modo Visual Caramelo.
 * Contiene colores vibrantes y dulces (rosa chicle, menta, limón, etc.)
 */
object PaletaCaramelo {
    
    // ==========================================
    // COLORES DE FICHAS
    // ==========================================
    
    // Paleta de colores base para los valores de las fichas
    private val coloresBases = listOf(
        Color(0xFFFFB3BA), // Rosa pastel (2)
        Color(0xFFFFDFBA), // Melocotón (4)
        Color(0xFFFFFFBA), // Amarillo suave (8)
        Color(0xFFBAFFC9), // Verde menta (16)
        Color(0xFFBAE1FF), // Azul cielo (32)
        Color(0xFFD0BAFF), // Lila cristal (64)
        Color(0xFFFFB3E6), // Rosa chicle (128)
        Color(0xFFFFCCB3), // Naranja suave (256)
        Color(0xFFE6FFB3), // Lima (512)
        Color(0xFFB3FFF0), // Cyan pastel (1024)
        Color(0xFFB3C6FF)  // Azul pervinca (2048)
    )
    
    private val coloresOscuros = listOf(
        Color(0xFFFF6B84), // Rosa frambuesa (2)
        Color(0xFFFFAD6B), // Naranja quemado (4)
        Color(0xFFFFE066), // Oro dulce (8)
        Color(0xFF6BFF8E), // Verde esmeralda (16)
        Color(0xFF6BB5FF), // Azul brillante (32)
        Color(0xFFA66BFF), // Violeta vibrante (64)
        Color(0xFFFF6BCB), // Magenta dulce (128)
        Color(0xFFFF9466), // Miel (256)
        Color(0xFFC4FF66), // Limón ácido (512)
        Color(0xFF66FFD9), // Turquesa (1024)
        Color(0xFF668CFF)  // Azul índigo (2048)
    )

    fun obtenerColorCarameloParaValor(valor: Int, esOscuro: Boolean): Color {
        // En ZzzZ los valores son 1, 2, 3, 4, etc.
        val indice = valor - 1
        val lista = if (esOscuro) coloresOscuros else coloresBases
        
        return if (indice in lista.indices) {
            lista[indice]
        } else {
            // Para valores altos, generar colores en base al índice ciclando por los matices
            val hue = (indice * 45f) % 360f
            val saturation = if (esOscuro) 0.8f else 0.6f
            val lightness = if (esOscuro) 0.6f else 0.85f
            Color.hsl(hue, saturation, lightness)
        }
    }
    
    fun obtenerColorCeldaVacia(esOscuro: Boolean): Color {
        return if (esOscuro) Color(0xFF2D1B2E) else Color(0xFFFFF0F5) // Púrpura muy oscuro o Lavender blush
    }
    
    fun obtenerGradianteFondoPantalla(esOscuro: Boolean): Brush {
        return if (esOscuro) {
            Brush.linearGradient(
                colors = listOf(
                    Color(0xFF2A0845), // Púrpura profundo
                    Color(0xFF6441A5)  // Púrpura vibrante
                ),
                start = Offset.Zero,
                end = Offset.Infinite
            )
        } else {
            Brush.linearGradient(
                colors = listOf(
                    Color(0xFFFFEBF0), // Rosa muy suave
                    Color(0xFFE8F4F8)  // Azul muy suave
                ),
                start = Offset.Zero,
                end = Offset.Infinite
            )
        }
    }
    
    // ==========================================
    // TEXTOS Y TÍTULOS
    // ==========================================

    fun obtenerGradienteTitulo(): Brush {
        return Brush.linearGradient(
            colors = listOf(
                Color(0xFFFF6B84), // Frambuesa
                Color(0xFFFFAD6B), // Naranja
                Color(0xFFFFE066)  // Oro
            )
        )
    }

    fun obtenerGradienteNivel(): Brush {
        return Brush.linearGradient(
            colors = listOf(
                Color(0xFF6BB5FF), // Azul
                Color(0xFFA66BFF)  // Violeta
            )
        )
    }

    // ==========================================
    // BOTONES Y TARJETAS
    // ==========================================
    
    fun obtenerColorBotonDeshacer(esOscuro: Boolean): Color = if (esOscuro) Color(0xFFE91E63) else Color(0xFFFF80AB)
    fun obtenerColorBotonNuevoJuego(esOscuro: Boolean): Color = if (esOscuro) Color(0xFF9C27B0) else Color(0xFFEA80FC)
    fun obtenerColorBotonPartidasGuardadas(esOscuro: Boolean): Color = if (esOscuro) Color(0xFF00BCD4) else Color(0xFF84FFFF)
    fun obtenerColorBotonMenu(esOscuro: Boolean): Color = if (esOscuro) Color(0xFFFF9800) else Color(0xFFFFD180)

    fun obtenerBotonModoColor(esOscuro: Boolean): Color = if (esOscuro) Color(0xFFCDDC39) else Color(0xFFF4FF81)

    // ==========================================
    // UTILIDADES
    // ==========================================
}
