package com.buenhijogames.zzzz.presentacion.pantalla.componentes

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

/**
 * Paleta Atardecer (colores cálidos de puesta de sol y cielo crepuscular).
 */
object PaletaAtardecer {
    fun obtenerGradienteFondoPantalla(esOscuro: Boolean): Brush = Brush.verticalGradient(
        colors = if (esOscuro) {
            listOf(Color(0xFF1F102E), Color(0xFF4A1942), Color(0xFF893168))
        } else {
            listOf(Color(0xFFFFE0B2), Color(0xFFFFAB91), Color(0xFFF48FB1))
        }
    )

    fun obtenerColorFondoTablero(esOscuro: Boolean): Color =
        if (esOscuro) Color(0xFF2B133A).copy(alpha = 0.85f) else Color(0xFFFFCCBC).copy(alpha = 0.75f)

    fun obtenerColorCeldaVacia(esOscuro: Boolean): Color =
        if (esOscuro) Color(0xFF3E1C52).copy(alpha = 0.7f) else Color(0xFFFFF3E0).copy(alpha = 0.65f)

    fun obtenerColorTitulo(esOscuro: Boolean): Color =
        if (esOscuro) Color(0xFFFFCC80) else Color(0xFF4A148C)

    fun obtenerColorNivel(esOscuro: Boolean): Color =
        if (esOscuro) Color(0xFFFFAB91) else Color(0xFF880E4F)

    fun obtenerColorTarjeta(esOscuro: Boolean): Color =
        if (esOscuro) Color(0xFF3D194D) else Color(0xFFFFE0B2)

    fun obtenerColoresFicha(valor: Int): List<Color> = when (valor) {
        1 -> listOf(Color(0xFFFFB74D), Color(0xFFFF8A65))
        2 -> listOf(Color(0xFFFF8A65), Color(0xFFFF5252))
        3 -> listOf(Color(0xFFFF7043), Color(0xFFEC407A))
        4 -> listOf(Color(0xFFEC407A), Color(0xFFAB47BC))
        5 -> listOf(Color(0xFFAB47BC), Color(0xFF5C6BC0))
        6 -> listOf(Color(0xFFFFCA28), Color(0xFFFF7043))
        7 -> listOf(Color(0xFFFF5252), Color(0xFFC2185B))
        8 -> listOf(Color(0xFF8E24AA), Color(0xFF3949AB))
        9 -> listOf(Color(0xFFFFD54F), Color(0xFFFF6F00))
        10 -> listOf(Color(0xFFF06292), Color(0xFF6A1B9A))
        else -> {
            val h1 = (15f + (valor - 1) * 23f) % 360f
            val h2 = (h1 + 35f) % 360f
            listOf(Color.hsl(h1, 0.85f, 0.56f), Color.hsl(h2, 0.75f, 0.44f))
        }
    }
}

/**
 * Paleta Océano (profundidades marinas, aguamarina y ondas suaves).
 */
object PaletaOceano {
    fun obtenerGradienteFondoPantalla(esOscuro: Boolean): Brush = Brush.verticalGradient(
        colors = if (esOscuro) {
            listOf(Color(0xFF021B2B), Color(0xFF043452), Color(0xFF021526))
        } else {
            listOf(Color(0xFFE0F7FA), Color(0xFFB2EBF2), Color(0xFF80DEEA))
        }
    )

    fun obtenerColorFondoTablero(esOscuro: Boolean): Color =
        if (esOscuro) Color(0xFF052940).copy(alpha = 0.88f) else Color(0xFF4DD0E1).copy(alpha = 0.35f)

    fun obtenerColorCeldaVacia(esOscuro: Boolean): Color =
        if (esOscuro) Color(0xFF093B5C).copy(alpha = 0.7f) else Color(0xFFE0F7FA).copy(alpha = 0.75f)

    fun obtenerColorTitulo(esOscuro: Boolean): Color =
        if (esOscuro) Color(0xFF80DEEA) else Color(0xFF004D66)

    fun obtenerColorNivel(esOscuro: Boolean): Color =
        if (esOscuro) Color(0xFF4DD0E1) else Color(0xFF006978)

    fun obtenerColorTarjeta(esOscuro: Boolean): Color =
        if (esOscuro) Color(0xFF073B59) else Color(0xFFB2EBF2)

    fun obtenerColorFicha(valor: Int): Color = when (valor) {
        1 -> Color(0xFF26C6DA)
        2 -> Color(0xFF00ACC1)
        3 -> Color(0xFF0097A7)
        4 -> Color(0xFF0288D1)
        5 -> Color(0xFF0277BD)
        6 -> Color(0xFF00897B)
        7 -> Color(0xFF1565C0)
        8 -> Color(0xFF283593)
        9 -> Color(0xFFFF7043) // Coral marino
        10 -> Color(0xFF00BFA5) // Turquesa bioluminiscente
        else -> {
            val h = (175f + (valor - 1) * 19f) % 360f
            Color.hsl(h, 0.72f, 0.42f)
        }
    }
}

/**
 * Paleta Bosque (naturaleza orgánica, musgo, pino y ámbar otoñal).
 */
object PaletaBosque {
    fun obtenerColorFondoPantalla(esOscuro: Boolean): Color =
        if (esOscuro) Color(0xFF0E1A12) else Color(0xFFEFF5EC)

    fun obtenerColorFondoTablero(esOscuro: Boolean): Color =
        if (esOscuro) Color(0xFF16291D) else Color(0xFFD6E4D1)

    fun obtenerColorCeldaVacia(esOscuro: Boolean): Color =
        if (esOscuro) Color(0xFF203A29) else Color(0xFFE5EFE1)

    fun obtenerColorTitulo(esOscuro: Boolean): Color =
        if (esOscuro) Color(0xFFA5D6A7) else Color(0xFF1B4332)

    fun obtenerColorNivel(esOscuro: Boolean): Color =
        if (esOscuro) Color(0xFF81C784) else Color(0xFF2D6A4F)

    fun obtenerColorTarjeta(esOscuro: Boolean): Color =
        if (esOscuro) Color(0xFF1B3324) else Color(0xFFD8E8D4)

    fun obtenerColorFicha(valor: Int, esOscuro: Boolean): Color = when (valor) {
        1 -> if (esOscuro) Color(0xFF2D5A3F) else Color(0xFF95D5B2)
        2 -> if (esOscuro) Color(0xFF2E7D32) else Color(0xFF74C69D)
        3 -> if (esOscuro) Color(0xFF388E3C) else Color(0xFF52B788)
        4 -> if (esOscuro) Color(0xFF558B2F) else Color(0xFF40916C)
        5 -> if (esOscuro) Color(0xFF6D4C41) else Color(0xFFB08968)
        6 -> if (esOscuro) Color(0xFF8D6E63) else Color(0xFFDDA15E)
        7 -> if (esOscuro) Color(0xFFBF6C2A) else Color(0xFFBC6C25)
        8 -> if (esOscuro) Color(0xFF2E6F64) else Color(0xFF2A9D8F)
        9 -> if (esOscuro) Color(0xFF9E3B33) else Color(0xFFE76F51)
        10 -> if (esOscuro) Color(0xFF3A5A40) else Color(0xFF1B4332)
        else -> {
            val h = (95f + (valor - 1) * 27f) % 360f
            Color.hsl(h, 0.45f, if (esOscuro) 0.36f else 0.54f)
        }
    }
}

/**
 * Paleta Dorado / Art Déco (Ónix y Oro en oscuro, Mármol Marfil y Oro en claro).
 */
object PaletaDorado {
    val FondoPantalla = Color(0xFF0E0D0B)
    val FondoTablero = Color(0xFF181612)
    val CeldaVacia = Color(0xFF24201A)
    val OroClaro = Color(0xFFFFE082)
    val OroMedio = Color(0xFFD4AF37)
    val OroOscuro = Color(0xFF996515)
    val ColorTarjeta = Color(0xFF1F1B14)

    fun obtenerFondoPantalla(esOscuro: Boolean): Color =
        if (esOscuro) Color(0xFF0E0D0B) else Color(0xFFFAF6EE)

    fun obtenerFondoTablero(esOscuro: Boolean): Color =
        if (esOscuro) Color(0xFF181612) else Color(0xFFEDE4D3)

    fun obtenerCeldaVacia(esOscuro: Boolean): Color =
        if (esOscuro) Color(0xFF24201A) else Color(0xFFF6F0E4)

    fun obtenerColorTarjeta(esOscuro: Boolean): Color =
        if (esOscuro) Color(0xFF1F1B14) else Color(0xFFF4ECDC)

    fun obtenerColorTitulo(esOscuro: Boolean): Color =
        if (esOscuro) Color(0xFFFFE082) else Color(0xFF7A5600)

    fun obtenerColorNivel(esOscuro: Boolean): Color =
        if (esOscuro) Color(0xFFD4AF37) else Color(0xFF9C720B)

    fun obtenerColorAcento(valor: Int, esOscuro: Boolean = true): Color = if (esOscuro) {
        when (valor) {
            1 -> Color(0xFFC5A059)
            2 -> Color(0xFFD4AF37)
            3 -> Color(0xFFE6C25A)
            4 -> Color(0xFFFFD54F)
            5 -> Color(0xFFFFB300)
            6 -> Color(0xFFF57C00)
            7 -> Color(0xFFFFE082)
            8 -> Color(0xFFE0B0FF)
            9 -> Color(0xFF80CBC4)
            10 -> Color(0xFFFF5252)
            else -> {
                val h = (42f + (valor - 1) * 29f) % 360f
                Color.hsl(h, 0.78f, 0.62f)
            }
        }
    } else {
        when (valor) {
            1 -> Color(0xFF7D5A12)
            2 -> Color(0xFF8C6200)
            3 -> Color(0xFF9E6B00)
            4 -> Color(0xFFB36800)
            5 -> Color(0xFF8D4004)
            6 -> Color(0xFF6A1B9A)
            7 -> Color(0xFF00695C)
            8 -> Color(0xFF1565C0)
            9 -> Color(0xFFAD1457)
            10 -> Color(0xFFB71C1C)
            else -> {
                val h = (38f + (valor - 1) * 29f) % 360f
                Color.hsl(h, 0.72f, 0.34f)
            }
        }
    }
}
