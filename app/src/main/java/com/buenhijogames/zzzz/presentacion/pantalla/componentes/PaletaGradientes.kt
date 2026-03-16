package com.buenhijogames.zzzz.presentacion.pantalla.componentes

import androidx.annotation.Keep
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

/**
 * Paleta de gradientes para el modo visual Gradiente.
 * Cada valor de ficha tiene un gradiente único y visualmente distintivo.
 */
@Keep
object PaletaGradientes {

    /**
     * Obtiene el gradiente correspondiente a un valor de ficha.
     * Para valores 1-11: gradientes predefinidos
     * Para valores >11: gradientes generados dinámicamente con interpolación HSL
     */
    fun obtenerGradienteParaValor(valor: Int): Brush {
        return when (valor) {
            1 -> Brush.linearGradient(
                colors = listOf(
                    Color(0xFFE3F2FD),  // Azul muy claro
                    Color(0xFFBBDEFB)   // Azul claro
                )
            )

            2 -> Brush.linearGradient(
                colors = listOf(
                    Color(0xFFFFF9C4),  // Amarillo claro
                    Color(0xFFFFF59D)   // Amarillo
                )
            )

            3 -> Brush.linearGradient(
                colors = listOf(
                    Color(0xFFFFCCBC),  // Naranja claro
                    Color(0xFFFFAB91)   // Naranja
                )
            )

            4 -> Brush.linearGradient(
                colors = listOf(
                    Color(0xFFFF8A80),  // Rojo claro
                    Color(0xFFFF5252)   // Rojo
                )
            )

            5 -> Brush.linearGradient(
                colors = listOf(
                    Color(0xFFEA80FC),  // Púrpura claro
                    Color(0xFFE040FB)   // Púrpura
                )
            )

            6 -> Brush.linearGradient(
                colors = listOf(
                    Color(0xFFB388FF),  // Violeta claro
                    Color(0xFF7C4DFF)   // Violeta
                )
            )

            7 -> Brush.linearGradient(
                colors = listOf(
                    Color(0xFF8C9EFF),  // Índigo claro
                    Color(0xFF536DFE)   // Índigo
                )
            )

            8 -> Brush.linearGradient(
                colors = listOf(
                    Color(0xFF82B1FF),  // Azul medio claro
                    Color(0xFF448AFF)   // Azul medio
                )
            )

            9 -> Brush.linearGradient(
                colors = listOf(
                    Color(0xFF80D8FF),  // Cyan claro
                    Color(0xFF40C4FF)   // Cyan
                )
            )

            10 -> Brush.linearGradient(
                colors = listOf(
                    Color(0xFF84FFFF),  // Turquesa claro
                    Color(0xFF18FFFF)   // Turquesa
                )
            )

            11 -> Brush.linearGradient(
                colors = listOf(
                    Color(0xFFA7FFEB),  // Verde agua claro
                    Color(0xFF64FFDA)   // Verde agua
                )
            )

            else -> {
                // Para valores mayores a 11, generar gradientes dinámicamente
                // usando interpolación HSL para mantener armonía visual
                val hue1 = ((valor - 1) * 30f) % 360f
                val hue2 = (hue1 + 30f) % 360f

                Brush.linearGradient(
                    colors = listOf(
                        Color.hsl(hue1, 0.7f, 0.75f),
                        Color.hsl(hue2, 0.7f, 0.65f)
                    )
                )
            }
        }
    }
}

/**
 * Obtiene el gradiente para el fondo del tablero.
 * Sutil para no competir visualmente con las fichas.
 */
fun obtenerGradienteTablero(esOscuro: Boolean): Brush {
    return if (esOscuro) {
        Brush.linearGradient(
            colors = listOf(
                Color(0xFF1A1A2E),  // Azul oscuro profundo
                Color(0xFF16213E)   // Azul oscuro
            )
        )
    } else {
        Brush.linearGradient(
            colors = listOf(
                Color(0xFFF5F5F5),  // Gris muy claro
                Color(0xFFE0E0E0)   // Gris claro
            )
        )
    }
}

/**
 * Obtiene el gradiente para el fondo de la pantalla de juego.
 * Diferente al del tablero para crear separación visual.
 */
fun obtenerGradienteFondoPantalla(esOscuro: Boolean): Brush {
    return if (esOscuro) {
        Brush.linearGradient(
            colors = listOf(
                Color(0xFF0F0F1E),  // Casi negro con tinte azul
                Color(0xFF1A1A2E)   // Azul oscuro profundo
            )
        )
    } else {
        Brush.linearGradient(
            colors = listOf(
                Color(0xFFFFFFFF),  // Blanco
                Color(0xFFF5F5F5)   // Gris muy claro
            )
        )
    }
}

/**
 * Obtiene el gradiente para el título "ZzzZ".
 * Vibrante y llamativo.
 */
fun obtenerGradienteTitulo(): Brush {
    return Brush.linearGradient(
        colors = listOf(
            Color(0xFFFF6B6B),  // Rojo coral
            Color(0xFFFFD93D),  // Amarillo dorado
            Color(0xFF6BCF7F)   // Verde menta
        )
    )
}

/**
 * Obtiene el gradiente para el texto del nivel.
 * Complementario al título.
 */
fun obtenerGradienteNivel(): Brush {
    return Brush.linearGradient(
        colors = listOf(
            Color(0xFF4ECDC4),  // Turquesa
            Color(0xFF556FB5)   // Azul índigo
        )
    )
}

/**
 * Obtiene el gradiente para tarjetas de puntuación.
 * Sutil para no competir con el contenido.
 */
fun obtenerGradienteTarjeta(esOscuro: Boolean): Brush {
    return if (esOscuro) {
        Brush.linearGradient(
            colors = listOf(
                Color(0xFF2C2C3E),  // Gris azulado oscuro
                Color(0xFF3A3A4E)   // Gris azulado
            )
        )
    } else {
        Brush.linearGradient(
            colors = listOf(
                Color(0xFFFFFFFF),  // Blanco
                Color(0xFFF0F0F5)   // Gris muy claro con tinte azul
            )
        )
    }
}

/**
 * Obtiene gradientes únicos para cada botón de acción.
 */
fun obtenerGradienteBotonDeshacer(): Brush {
    return Brush.linearGradient(
        colors = listOf(
            Color(0xFF667EEA),  // Azul
            Color(0xFF64B5F6)   // Cyan
        )
    )
}

fun obtenerGradienteBotonNuevoJuego(): Brush {
    return Brush.linearGradient(
        colors = listOf(
            Color(0xFF66BB6A),  // Verde
            Color(0xFF9CCC65)   // Lima
        )
    )
}

fun obtenerGradienteBotonPartidasGuardadas(): Brush {
    return Brush.linearGradient(
        colors = listOf(
            Color(0xFFAB47BC),  // Púrpura
            Color(0xFFEC407A)   // Magenta
        )
    )
}

fun obtenerGradienteBotonMenu(): Brush {
    return Brush.linearGradient(
        colors = listOf(
            Color(0xFFFF7043),  // Naranja
            Color(0xFFFFCA28)   // Amarillo
        )
    )
}

