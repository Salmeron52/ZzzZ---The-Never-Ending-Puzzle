package com.buenhijogames.zzzz.presentacion.pantalla.componentes

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

/**
 * Paleta para el modo Blanco Puro (espejo del modo OLED/Neón en blanco absoluto).
 * Todo es blanco puro (#FFFFFF) y solo destacan los bordes nítidos y el texto.
 */
object PaletaBlancoPuro {
    val FondoPantalla = Color(0xFFFFFFFF)
    val FondoTablero = Color(0xFFFFFFFF)
    val CeldaVaciaBorde = Color(0xFFE6E6E6)
    val CeldaVaciaFondo = Color(0xFFFAFAFA)
    val ColorTitulo = Color(0xFF111111)
    val ColorNivel = Color(0xFF555555)
    val ColorBordeUI = Color(0xFF1A1A1A)

    fun obtenerColorBorde(valor: Int): Color = when (valor) {
        1 -> Color(0xFF111111)  // Negro tinta
        2 -> Color(0xFF0066CC)  // Azul cobalto
        3 -> Color(0xFF008F5A)  // Esmeralda
        4 -> Color(0xFFD95300)  // Naranja quemado
        5 -> Color(0xFFC2185B)  // Magenta profundo
        6 -> Color(0xFF6A1B9A)  // Púrpura real
        7 -> Color(0xFF00838F)  // Turquesa oscuro
        8 -> Color(0xFFC62828)  // Rojo carmesí
        9 -> Color(0xFF2E7D32)  // Bosque
        10 -> Color(0xFF283593) // Índigo
        else -> {
            val hue = ((valor - 1) * 37f) % 360f
            Color.hsl(hue, 0.85f, 0.36f)
        }
    }
}

/**
 * Paleta para el modo creativo Galaxia (nebulosa cósmica y estrellas).
 */
object PaletaGalaxia {
    fun obtenerGradienteFondoPantalla(esOscuro: Boolean): Brush = Brush.verticalGradient(
        colors = if (esOscuro) {
            listOf(Color(0xFF060514), Color(0xFF130B2E), Color(0xFF080A1F))
        } else {
            listOf(Color(0xFF1A1446), Color(0xFF2D1B69), Color(0xFF1A2456))
        }
    )

    val FondoTablero = Color(0xFF0D0A24).copy(alpha = 0.82f)
    val CeldaVacia = Color(0xFF1F1847).copy(alpha = 0.65f)
    val ColorTitulo = Color(0xFFE0C3FC)
    val ColorNivel = Color(0xFF8EC5FC)
    val ColorTarjeta = Color(0xFF1D1545)
    val ColorTextoTarjeta = Color(0xFFF3E8FF)
    val ColorBoton = Color(0xFF2B1F5C)

    fun obtenerColoresGradienteFicha(valor: Int): List<Color> = when (valor) {
        1 -> listOf(Color(0xFF3A1C71), Color(0xFF5B2C91))
        2 -> listOf(Color(0xFF1E3C72), Color(0xFF2A5298))
        3 -> listOf(Color(0xFF0F4C75), Color(0xFF3282B8))
        4 -> listOf(Color(0xFF6A11CB), Color(0xFF2575FC))
        5 -> listOf(Color(0xFF8E2DE2), Color(0xFF4A00E0))
        6 -> listOf(Color(0xFFB721FF), Color(0xFF21D4FD))
        7 -> listOf(Color(0xFFDA22FF), Color(0xFF9733EE))
        8 -> listOf(Color(0xFFFF0844), Color(0xFFFFB199))
        9 -> listOf(Color(0xFFF7971E), Color(0xFFFFD200))
        10 -> listOf(Color(0xFF00F2FE), Color(0xFF4FACFE))
        else -> {
            val hue1 = ((valor - 1) * 33f) % 360f
            val hue2 = (hue1 + 45f) % 360f
            listOf(Color.hsl(hue1, 0.78f, 0.42f), Color.hsl(hue2, 0.85f, 0.56f))
        }
    }

    fun obtenerColorBordeEstelar(valor: Int): Color = when {
        valor <= 3 -> Color(0xFF9FB8FF).copy(alpha = 0.65f)
        valor <= 7 -> Color(0xFFE0B3FF).copy(alpha = 0.8f)
        else -> Color(0xFFFFE57F).copy(alpha = 0.9f)
    }
}

/**
 * Paleta para el modo creativo Papel / Origami (estética minimalista cálida y botánica).
 */
object PaletaPapel {
    fun obtenerColorFondoPantalla(esOscuro: Boolean): Color =
        if (esOscuro) Color(0xFF1C1917) else Color(0xFFF6F1E7)

    fun obtenerColorFondoTablero(esOscuro: Boolean): Color =
        if (esOscuro) Color(0xFF292524) else Color(0xFFE8DFD1)

    fun obtenerColorCeldaVacia(esOscuro: Boolean): Color =
        if (esOscuro) Color(0xFF35302D) else Color(0xFFF0E8DA)

    fun obtenerColorTitulo(esOscuro: Boolean): Color =
        if (esOscuro) Color(0xFFF5EFE6) else Color(0xFF2C2621)

    fun obtenerColorNivel(esOscuro: Boolean): Color =
        if (esOscuro) Color(0xFFC69F78) else Color(0xFF7D5A44)

    fun obtenerColorTarjeta(esOscuro: Boolean): Color =
        if (esOscuro) Color(0xFF2F2A27) else Color(0xFFEFE7DA)

    fun obtenerColorFicha(valor: Int, esOscuro: Boolean): Color = when (valor) {
        1 -> if (esOscuro) Color(0xFF3F3A35) else Color(0xFFFFFBF2)
        2 -> if (esOscuro) Color(0xFF4B5E51) else Color(0xFFDDE8D8)
        3 -> if (esOscuro) Color(0xFF6B5344) else Color(0xFFF2DFC4)
        4 -> if (esOscuro) Color(0xFF8C4A3B) else Color(0xFFE9B9A6)
        5 -> if (esOscuro) Color(0xFF425B73) else Color(0xFFC9DCE8)
        6 -> if (esOscuro) Color(0xFF7B6237) else Color(0xFFECD69F)
        7 -> if (esOscuro) Color(0xFF6A4E6E) else Color(0xFFDFCCE2)
        8 -> if (esOscuro) Color(0xFF3B6E68) else Color(0xFFC0E0DA)
        9 -> if (esOscuro) Color(0xFF9C4242) else Color(0xFFE7A9A9)
        10 -> if (esOscuro) Color(0xFF46527A) else Color(0xFFC4CCE6)
        else -> {
            val hue = ((valor - 1) * 31f) % 360f
            Color.hsl(hue, 0.35f, if (esOscuro) 0.38f else 0.78f)
        }
    }

    fun obtenerColorTextoFicha(esOscuro: Boolean): Color =
        if (esOscuro) Color(0xFFF7F2EA) else Color(0xFF2B241E)

    fun obtenerColorPliegue(esOscuro: Boolean): Color =
        if (esOscuro) Color.Black.copy(alpha = 0.28f) else Color(0xFF8C7B6B).copy(alpha = 0.25f)
}

/**
 * Paleta para el modo creativo Terminal / CRT (fósforo verde en oscuro, ámbar en claro).
 */
object PaletaTerminal {
    fun obtenerColorFondoPantalla(esOscuro: Boolean): Color =
        if (esOscuro) Color(0xFF020B05) else Color(0xFF120C03)

    fun obtenerColorFondoTablero(esOscuro: Boolean): Color =
        if (esOscuro) Color(0xFF041409) else Color(0xFF1A1104)

    fun obtenerColorCeldaVacia(esOscuro: Boolean): Color =
        if (esOscuro) Color(0xFF071F0E) else Color(0xFF241807)

    fun obtenerColorPrimario(esOscuro: Boolean): Color =
        if (esOscuro) Color(0xFF00FF66) else Color(0xFFFFB000)

    fun obtenerColorSecundario(esOscuro: Boolean): Color =
        if (esOscuro) Color(0xFF00C853) else Color(0xFFFF8F00)

    fun obtenerColorFicha(valor: Int, esOscuro: Boolean): Color {
        if (esOscuro) {
            return when (valor) {
                1 -> Color(0xFF00D956)
                2 -> Color(0xFF00FF66)
                3 -> Color(0xFF39FF14)
                4 -> Color(0xFF00FFAA)
                5 -> Color(0xFF00E5FF)
                6 -> Color(0xFF76FF03)
                7 -> Color(0xFFEEFF41)
                8 -> Color(0xFFFFD600)
                9 -> Color(0xFFFF9100)
                10 -> Color(0xFFFF3D00)
                else -> {
                    val hue = (120f + (valor - 1) * 24f) % 360f
                    Color.hsl(hue, 1f, 0.55f)
                }
            }
        } else {
            return when (valor) {
                1 -> Color(0xFFD99000)
                2 -> Color(0xFFFFB000)
                3 -> Color(0xFFFFC400)
                4 -> Color(0xFFFFD740)
                5 -> Color(0xFFFF9100)
                6 -> Color(0xFFFF6D00)
                7 -> Color(0xFFFFAB40)
                8 -> Color(0xFFFFE57F)
                9 -> Color(0xFFFF5252)
                10 -> Color(0xFF69F0AE)
                else -> {
                    val hue = (35f + (valor - 1) * 22f) % 360f
                    Color.hsl(hue, 1f, 0.58f)
                }
            }
        }
    }
}
