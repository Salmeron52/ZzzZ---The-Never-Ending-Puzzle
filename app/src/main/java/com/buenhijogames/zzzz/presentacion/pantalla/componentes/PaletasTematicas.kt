package com.buenhijogames.zzzz.presentacion.pantalla.componentes

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

/**
 * Paleta Fantasía (reino mágico, gemas arcanas, oro élfico y brillos místicos).
 */
object PaletaFantasia {
    fun obtenerGradienteFondoPantalla(esOscuro: Boolean): Brush = Brush.verticalGradient(
        colors = if (esOscuro) {
            listOf(Color(0xFF120826), Color(0xFF241145), Color(0xFF132238))
        } else {
            listOf(Color(0xFFF6EEFF), Color(0xFFE8D8FF), Color(0xFFDCEBFF))
        }
    )

    fun obtenerColorFondoTablero(esOscuro: Boolean): Color =
        if (esOscuro) Color(0xFF1D1038).copy(alpha = 0.88f) else Color(0xFFD8C2FA).copy(alpha = 0.6f)

    fun obtenerColorCeldaVacia(esOscuro: Boolean): Color =
        if (esOscuro) Color(0xFF2D1B52).copy(alpha = 0.7f) else Color(0xFFF3EBFF).copy(alpha = 0.8f)

    fun obtenerColorTitulo(esOscuro: Boolean): Color =
        if (esOscuro) Color(0xFFFFE082) else Color(0xFF4A148C)

    fun obtenerColorNivel(esOscuro: Boolean): Color =
        if (esOscuro) Color(0xFFCE93D8) else Color(0xFF6A1B9A)

    fun obtenerColorTarjeta(esOscuro: Boolean): Color =
        if (esOscuro) Color(0xFF2B1850) else Color(0xFFEDE0FF)

    fun obtenerColoresGema(valor: Int): List<Color> = when (valor) {
        1 -> listOf(Color(0xFF7B2CBF), Color(0xFF5A189A)) // Amatista arcana
        2 -> listOf(Color(0xFF1E88E5), Color(0xFF1565C0)) // Zafiro real
        3 -> listOf(Color(0xFF00BFA5), Color(0xFF00796B)) // Esmeralda élfica
        4 -> listOf(Color(0xFFE53935), Color(0xFFB71C1C)) // Rubí dragón
        5 -> listOf(Color(0xFFFFB300), Color(0xFFE65100)) // Ámbar fénix
        6 -> listOf(Color(0xFFEC407A), Color(0xFF880E4F)) // Rosa hada
        7 -> listOf(Color(0xFF26C6DA), Color(0xFF00838F)) // Cristal hielo
        8 -> listOf(Color(0xFF9C27B0), Color(0xFF4A148C)) // Púrpura astral
        9 -> listOf(Color(0xFF43A047), Color(0xFF1B5E20)) // Jade bosque
        10 -> listOf(Color(0xFFFFD54F), Color(0xFFFF8F00)) // Oro legendario
        else -> {
            val h1 = ((valor - 1) * 35f) % 360f
            val h2 = (h1 + 25f) % 360f
            listOf(Color.hsl(h1, 0.72f, 0.48f), Color.hsl(h2, 0.78f, 0.34f))
        }
    }

    val ColorMarcoOro = Color(0xFFFFE082)
}

/**
 * Paleta Dibujos Animados (estilo cómic / cel-shading pop con contornos negros gruesos y colores vibrantes).
 */
object PaletaDibujos {
    fun obtenerColorFondoPantalla(esOscuro: Boolean): Color =
        if (esOscuro) Color(0xFF1A2238) else Color(0xFFFFF8E1)

    fun obtenerColorFondoTablero(esOscuro: Boolean): Color =
        if (esOscuro) Color(0xFF273459) else Color(0xFFFFECB3)

    fun obtenerColorCeldaVacia(esOscuro: Boolean): Color =
        if (esOscuro) Color(0xFF33436E) else Color(0xFFFFFBF0)

    fun obtenerColorTitulo(esOscuro: Boolean): Color =
        if (esOscuro) Color(0xFFFFD54F) else Color(0xFFFF3D57)

    fun obtenerColorNivel(esOscuro: Boolean): Color =
        if (esOscuro) Color(0xFF4FC3F7) else Color(0xFF1E88E5)

    fun obtenerColorTarjeta(esOscuro: Boolean): Color =
        if (esOscuro) Color(0xFF2B3B66) else Color(0xFFFFFFFF)

    val ColorContornoComic = Color(0xFF141414)

    fun obtenerColorFicha(valor: Int): Color = when (valor) {
        1 -> Color(0xFFFFD54F) // Amarillo cómic
        2 -> Color(0xFF4FC3F7) // Azul cielo pop
        3 -> Color(0xFFFF7043) // Naranja mandarina
        4 -> Color(0xFF81C784) // Verde manzana
        5 -> Color(0xFFF06292) // Rosa chicle
        6 -> Color(0xFFBA68C8) // Lila pop
        7 -> Color(0xFF4DD0E1) // Turquesa vivo
        8 -> Color(0xFFFF5252) // Rojo superhéroe
        9 -> Color(0xFFAED581) // Lima brillante
        10 -> Color(0xFFFFB74D) // Dorado cartoon
        else -> {
            val h = ((valor - 1) * 41f) % 360f
            Color.hsl(h, 0.88f, 0.62f)
        }
    }
}

/**
 * Paleta Ciencia Ficción (Puente Espacial HUD en oscuro, Laboratorio Futurista blanco en claro).
 */
object PaletaCienciaFiccion {
    fun obtenerGradienteFondoPantalla(esOscuro: Boolean): Brush = Brush.verticalGradient(
        colors = if (esOscuro) {
            listOf(Color(0xFF030B17), Color(0xFF091D34), Color(0xFF040D1A))
        } else {
            listOf(Color(0xFFEDF5FC), Color(0xFFDCEBF8), Color(0xFFEAF3FB))
        }
    )

    val FondoTablero = Color(0xFF07172B).copy(alpha = 0.9f)
    val CeldaVacia = Color(0xFF0E2744).copy(alpha = 0.65f)
    val ColorTitulo = Color(0xFF00E5FF)
    val ColorNivel = Color(0xFF64B5F6)
    val ColorTarjeta = Color(0xFF0A203A)
    val ColorTextoTarjeta = Color(0xFFE0F7FA)

    fun obtenerFondoTablero(esOscuro: Boolean): Color =
        if (esOscuro) Color(0xFF07172B).copy(alpha = 0.9f) else Color(0xFFCDE1F3).copy(alpha = 0.85f)

    fun obtenerCeldaVacia(esOscuro: Boolean): Color =
        if (esOscuro) Color(0xFF0E2744).copy(alpha = 0.65f) else Color(0xFFE8F2FB)

    fun obtenerColorTitulo(esOscuro: Boolean): Color =
        if (esOscuro) Color(0xFF00E5FF) else Color(0xFF005B96)

    fun obtenerColorNivel(esOscuro: Boolean): Color =
        if (esOscuro) Color(0xFF64B5F6) else Color(0xFF0277BD)

    fun obtenerColorTarjeta(esOscuro: Boolean): Color =
        if (esOscuro) Color(0xFF0A203A) else Color(0xFFDCECF9)

    fun obtenerColorTextoTarjeta(esOscuro: Boolean): Color =
        if (esOscuro) Color(0xFFE0F7FA) else Color(0xFF062C4A)

    fun obtenerColorEnergia(valor: Int, esOscuro: Boolean = true): Color = if (esOscuro) {
        when (valor) {
            1 -> Color(0xFF00E5FF)
            2 -> Color(0xFF2979FF)
            3 -> Color(0xFF00E676)
            4 -> Color(0xFFFF9100)
            5 -> Color(0xFFD500F9)
            6 -> Color(0xFFFF1744)
            7 -> Color(0xFF1DE9B6)
            8 -> Color(0xFFFFEA00)
            9 -> Color(0xFF651FFF)
            10 -> Color(0xFFFF4081)
            else -> {
                val h = (185f + (valor - 1) * 33f) % 360f
                Color.hsl(h, 0.95f, 0.56f)
            }
        }
    } else {
        when (valor) {
            1 -> Color(0xFF0077B6)
            2 -> Color(0xFF1565C0)
            3 -> Color(0xFF00796B)
            4 -> Color(0xFFD84315)
            5 -> Color(0xFF6A1B9A)
            6 -> Color(0xFFC62828)
            7 -> Color(0xFF00838F)
            8 -> Color(0xFFE65100)
            9 -> Color(0xFF283593)
            10 -> Color(0xFFAD1457)
            else -> {
                val h = (195f + (valor - 1) * 33f) % 360f
                Color.hsl(h, 0.85f, 0.36f)
            }
        }
    }
}
