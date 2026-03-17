package com.buenhijogames.zzzz.presentacion.pantalla.componentes

import androidx.compose.ui.graphics.Color

/**
 * Paleta de colores para el modo visual Retro 8-Bit.
 * Utiliza colores inspirados en las paletas CGA/EGA de comandos clásicos
 * (cyan, magenta, amarillo, verde fósforo) con fondos oscuros
 * y alto contraste.
 */
object PaletaRetro {
    // Colores base estilo 8-bits
    private val NegroPuro = Color(0xFF000000)
    private val GrisOscuro = Color(0xFF1E1E1E)
    private val GrisClaro = Color(0xFFAAAAAA)
    private val VerdeFosforo = Color(0xFF39FF14) // Classic terminal green
    
    // Paleta de fichas (EGA/CGA vibes)
    private val ColoresRetro = listOf(
        Color(0xFFFF0055), // Rosa chillón
        Color(0xFF00FFFF), // Cyan
        Color(0xFFFFFF00), // Amarillo puro
        Color(0xFF55FF00), // Verde lima
        Color(0xFFFF5500), // Naranja neón
        Color(0xFFFF00FF), // Magenta oscuro
        Color(0xFF5500FF), // Azul púrpura
        Color(0xFF00FF55), // Menta
        Color(0xFFFFD700), // Oro clásico
        Color(0xFFFF3333), // Rojo intenso
        Color(0xFF0055FF), // Azul rey
        Color(0xFFFFFFFF)  // Blanco puro para valores altos
    )

    /**
     * Devuelve el color base vibrante para una ficha basado en su valor.
     */
    fun obtenerColorBase(valor: Int): Color {
        // Mapear el valor (1..N) a un índice de la lista, con repetición segura
        val indice = ((valor - 1) % ColoresRetro.size).coerceAtLeast(0)
        return ColoresRetro[indice]
    }
    
    /**
     * Color para la sombra gruesa (abajo y derecha) del bisel del píxel.
     */
    fun obtenerColorSombra(colorBase: Color): Color {
        // Oscurecer drásticamente para la sombra del bisel
        return Color(
            red = colorBase.red * 0.4f,
            green = colorBase.green * 0.4f,
            blue = colorBase.blue * 0.4f,
            alpha = 1f
        )
    }

    /**
     * Color para la iluminación gruesa (arriba e izquierda) del bisel del píxel.
     */
    fun obtenerColorLuminoso(colorBase: Color): Color {
        // Aclarar para simular el brillo plano de 8 bits
        return Color(
            red = (colorBase.red + 0.6f).coerceAtMost(1f),
            green = (colorBase.green + 0.6f).coerceAtMost(1f),
            blue = (colorBase.blue + 0.6f).coerceAtMost(1f),
            alpha = 1f
        )
    }

    /**
     * Color para la celda vacía interactiva en el tablero.
     */
    fun obtenerColorCeldaVacia(esOscuro: Boolean): Color {
        // Una cuadrícula gris muy oscura, casi negra
        return if (esOscuro) Color(0xFF111111) else Color(0xFF222222)
    }

    /**
     * Color del fondo principal del tablero (la caja que contiene las celdas).
     */
    fun obtenerColorFondoTablero(esOscuro: Boolean): Color {
        return NegroPuro
    }
    
    /**
     * Gradiente o fondo general de la pantalla.
     */
    fun obtenerColorPantalla(esOscuro: Boolean): Color {
        // En modo oscuro, fondo negro puro. En modo claro, gris intermedio retro.
        return if (esOscuro) NegroPuro else GrisOscuro
    }

    /**
     * Color para el texto (ZzzZ, Nivel).
     */
    fun obtenerColorTextoPrincipal(esOscuro: Boolean): Color {
        return VerdeFosforo
    }

    /**
     * Color para las tarjetas de puntuación.
     */
    fun obtenerColorTarjeta(esOscuro: Boolean): Color {
        // Tarjeta sin opacidad, negra o gris muy oscura
        return if (esOscuro) Color(0xFF0F0F0F) else Color(0xFF2C2C2C)
    }
    
    /**
     * Color para el borde de las tarjetas de puntuación.
     */
    fun obtenerColorBordeTarjeta(esOscuro: Boolean): Color {
        return VerdeFosforo
    }
    
    /**
     * Color de botones (Undo, Reset, etc).
     */
    fun obtenerColorBotonBase(esOscuro: Boolean): Color {
        return GrisOscuro
    }
    
    fun obtenerColorBotonContenido(esOscuro: Boolean): Color {
        return VerdeFosforo
    }
}
