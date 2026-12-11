package com.buenhijogames.zzzz.presentacion.pantalla.componentes

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

/**
 * Paleta Vitral (vidriera gótica de catedral con líneas de plomo oscuras y luz coloreada).
 */
object PaletaVitral {
    fun obtenerGradienteFondoPantalla(esOscuro: Boolean): Brush = Brush.verticalGradient(
        colors = if (esOscuro) {
            listOf(Color(0xFF0B0A14), Color(0xFF1A142D), Color(0xFF0E1426))
        } else {
            listOf(Color(0xFFF3EFEA), Color(0xFFE7E2F0), Color(0xFFF5F0E6))
        }
    )

    fun obtenerColorFondoTablero(esOscuro: Boolean): Color =
        if (esOscuro) Color(0xFF141122) else Color(0xFFD6CEE0)

    fun obtenerColorCeldaVacia(esOscuro: Boolean): Color =
        if (esOscuro) Color(0xFF211C35) else Color(0xFFECE6F2)

    fun obtenerColorTitulo(esOscuro: Boolean): Color =
        if (esOscuro) Color(0xFFFFD54F) else Color(0xFF3E225C)

    fun obtenerColorNivel(esOscuro: Boolean): Color =
        if (esOscuro) Color(0xFF80DEEA) else Color(0xFF006978)

    fun obtenerColorTarjeta(esOscuro: Boolean): Color =
        if (esOscuro) Color(0xFF1D1830) else Color(0xFFFFFFFF)

    val ColorPlomo = Color(0xFF1A1A22)

    fun obtenerColoresVidrio(valor: Int): List<Color> = when (valor) {
        1 -> listOf(Color(0xFF1E88E5), Color(0xFF0D47A1)) // Azul catedral
        2 -> listOf(Color(0xFFE53935), Color(0xFF8E0000)) // Rojo rubí
        3 -> listOf(Color(0xFFFFB300), Color(0xFFC67100)) // Ámbar solar
        4 -> listOf(Color(0xFF43A047), Color(0xFF1B5E20)) // Verde esmeralda
        5 -> listOf(Color(0xFF8E24AA), Color(0xFF4A148C)) // Púrpura real
        6 -> listOf(Color(0xFF00ACC1), Color(0xFF006064)) // Turquesa vitral
        7 -> listOf(Color(0xFFD81B60), Color(0xFF880E4F)) // Carmesí
        8 -> listOf(Color(0xFFF4511E), Color(0xFFBF360C)) // Naranja fuego
        else -> {
            val h = ((valor - 1) * 43f) % 360f
            listOf(Color.hsl(h, 0.78f, 0.50f), Color.hsl((h + 18f) % 360f, 0.82f, 0.30f))
        }
    }
}

/**
 * Paleta Steampunk (latón, cobre, remaches industriales y planos vintage).
 */
object PaletaSteampunk {
    fun obtenerGradienteFondoPantalla(esOscuro: Boolean): Brush = Brush.verticalGradient(
        colors = if (esOscuro) {
            listOf(Color(0xFF16110C), Color(0xFF241B12), Color(0xFF120E0A))
        } else {
            listOf(Color(0xFFF5ECDC), Color(0xFFEBDCC2), Color(0xFFF2E6D0))
        }
    )

    fun obtenerColorFondoTablero(esOscuro: Boolean): Color =
        if (esOscuro) Color(0xFF281F15) else Color(0xFFD7C2A0)

    fun obtenerColorCeldaVacia(esOscuro: Boolean): Color =
        if (esOscuro) Color(0xFF382C1E) else Color(0xFFEADBC2)

    fun obtenerColorTitulo(esOscuro: Boolean): Color =
        if (esOscuro) Color(0xFFE2B468) else Color(0xFF5D3A1A)

    fun obtenerColorNivel(esOscuro: Boolean): Color =
        if (esOscuro) Color(0xFFC98A4B) else Color(0xFF7B4F24)

    fun obtenerColorTarjeta(esOscuro: Boolean): Color =
        if (esOscuro) Color(0xFF302418) else Color(0xFFF8F0E0)

    val ColorLatonBorde = Color(0xFFD4A259)
    val ColorRemache = Color(0xFF4A3319)

    fun obtenerColoresMetal(valor: Int): List<Color> = when (valor) {
        1 -> listOf(Color(0xFFC99752), Color(0xFF8C5E28)) // Latón pulido
        2 -> listOf(Color(0xFFC86D44), Color(0xFF843B1D)) // Cobre forjado
        3 -> listOf(Color(0xFF7D8C8D), Color(0xFF455152)) // Acero vapor
        4 -> listOf(Color(0xFF4F8A7B), Color(0xFF285549)) // Pátina verdigris
        5 -> listOf(Color(0xFFA64B4B), Color(0xFF662424)) // Hierro rojo
        6 -> listOf(Color(0xFFD9B25F), Color(0xFF946F23)) // Oro engranaje
        7 -> listOf(Color(0xFF5C6F8C), Color(0xFF2E3C52)) // Azul caldera
        else -> {
            val h = (32f + (valor - 1) * 29f) % 360f
            listOf(Color.hsl(h, 0.45f, 0.50f), Color.hsl(h, 0.50f, 0.30f))
        }
    }
}

/**
 * Paleta Acuarela (lavados suaves orgánicos sobre papel de algodón claro o nocturno).
 */
object PaletaAcuarela {
    fun obtenerColorFondoPantalla(esOscuro: Boolean): Color =
        if (esOscuro) Color(0xFF191D29) else Color(0xFFFAF6EE)

    fun obtenerColorFondoTablero(esOscuro: Boolean): Color =
        if (esOscuro) Color(0xFF23293A) else Color(0xFFEEE6D8)

    fun obtenerColorCeldaVacia(esOscuro: Boolean): Color =
        if (esOscuro) Color(0xFF2C344A) else Color(0xFFF8F3EA)

    fun obtenerColorTitulo(esOscuro: Boolean): Color =
        if (esOscuro) Color(0xFFF4B6C2) else Color(0xFF4A5D7A)

    fun obtenerColorNivel(esOscuro: Boolean): Color =
        if (esOscuro) Color(0xFFA8DADC) else Color(0xFF6D8A78)

    fun obtenerColorTarjeta(esOscuro: Boolean): Color =
        if (esOscuro) Color(0xFF262D40) else Color(0xFFFFFFFF)

    fun obtenerColoresAcuarela(valor: Int, esOscuro: Boolean): Pair<Color, Color> {
        val base = when (valor) {
            1 -> Color(0xFFF2A6A6) // Rosa pétalo
            2 -> Color(0xFFA8DADC) // Azul cielo agua
            3 -> Color(0xFFB7E4C7) // Verde menta suave
            4 -> Color(0xFFFDE2A7) // Ocre miel
            5 -> Color(0xFFCDB4DB) // Lavanda diluida
            6 -> Color(0xFFFFCBA4) // Melocotón pastel
            7 -> Color(0xFF90CAF9) // Azul cerúleo
            8 -> Color(0xFFF48FB1) // Buganvilla aguada
            else -> {
                val h = ((valor - 1) * 47f) % 360f
                Color.hsl(h, 0.55f, if (esOscuro) 0.52f else 0.76f)
            }
        }
        val secundario = when (valor) {
            1 -> Color(0xFFE57373)
            2 -> Color(0xFF64B5F6)
            3 -> Color(0xFF74C69D)
            4 -> Color(0xFFF6BD60)
            5 -> Color(0xFF9D81B8)
            6 -> Color(0xFFF4A261)
            7 -> Color(0xFF42A5F5)
            8 -> Color(0xFFEC407A)
            else -> base
        }
        return if (esOscuro) Pair(secundario.copy(alpha = 0.85f), base.copy(alpha = 0.65f))
        else Pair(base, secundario.copy(alpha = 0.45f))
    }
}

/**
 * Paleta Alto Contraste (accesible para daltonismo Okabe-Ito + símbolos geométricos por valor).
 */
object PaletaAltoContraste {
    fun obtenerColorFondoPantalla(esOscuro: Boolean): Color =
        if (esOscuro) Color(0xFF000000) else Color(0xFFFFFFFF)

    fun obtenerColorFondoTablero(esOscuro: Boolean): Color =
        if (esOscuro) Color(0xFF1A1A1A) else Color(0xFFE2E2E2)

    fun obtenerColorCeldaVacia(esOscuro: Boolean): Color =
        if (esOscuro) Color(0xFF2B2B2B) else Color(0xFFF5F5F5)

    fun obtenerColorTitulo(esOscuro: Boolean): Color =
        if (esOscuro) Color(0xFFFFFFFF) else Color(0xFF000000)

    fun obtenerColorNivel(esOscuro: Boolean): Color =
        if (esOscuro) Color(0xFFFFE119) else Color(0xFF004488)

    fun obtenerColorTarjeta(esOscuro: Boolean): Color =
        if (esOscuro) Color(0xFF141414) else Color(0xFFFFFFFF)

    fun obtenerColorBorde(esOscuro: Boolean): Color =
        if (esOscuro) Color(0xFFFFFFFF) else Color(0xFF000000)

    // Paleta segura para deuteranopía, protanopía y tritanopía (Okabe-Ito extendida)
    fun obtenerColorFicha(valor: Int): Color = when ((valor - 1) % 8) {
        0 -> Color(0xFF0072B2) // Azul fuerte
        1 -> Color(0xFFE69F00) // Naranja dorado
        2 -> Color(0xFF009E73) // Verde azulado
        3 -> Color(0xFFCC79A7) // Magenta suave
        4 -> Color(0xFFD55E00) // Bermellón
        5 -> Color(0xFF56B4E9) // Celeste claro
        6 -> Color(0xFFF0E442) // Amarillo vivo
        else -> Color(0xFF332288) // Índigo profundo
    }

    fun obtenerColorTextoFicha(valor: Int): Color = when ((valor - 1) % 8) {
        1, 5, 6 -> Color(0xFF000000)
        else -> Color(0xFFFFFFFF)
    }
}
