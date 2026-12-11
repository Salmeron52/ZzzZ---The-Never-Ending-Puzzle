package com.buenhijogames.zzzz.dominio.caso_uso

import com.buenhijogames.zzzz.dominio.modelo.Ficha
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.random.Random

/**
 * Dirección de movimiento en el tablero.
 */
enum class Direccion {
    ARRIBA, ABAJO, IZQUIERDA, DERECHA
}

/**
 * Resultado de un movimiento en el juego.
 *
 * @property tablero El nuevo estado del tablero
 * @property puntuacionGanada Puntos ganados en este movimiento
 * @property huboMovimiento Indica si realmente hubo cambio en el tablero
 */
data class ResultadoMovimiento(
    val tablero: List<List<Ficha?>>,
    val puntuacionGanada: Long,
    val huboMovimiento: Boolean
)

/**
 * Contiene toda la lógica del juego: movimientos, fusiones y generación de fichas.
 */
@Singleton
class ReglasJuego @Inject constructor() {

    companion object {
        const val TAMANO_TABLERO = 4
        val TAMANOS_DISPONIBLES = listOf(3, 4, 5, 6)
        private const val PROBABILIDAD_FICHA_MAYOR = 0.10
    }

    private var contadorId = java.util.concurrent.atomic.AtomicLong(0L)

    /**
     * Genera un ID único para cada ficha nueva.
     */
    private fun generarId(): Long = contadorId.incrementAndGet()

    /**
     * Crea un tablero vacío cuadrado de tamaño [tamano]x[tamano].
     */
    fun crearTableroVacio(tamano: Int = TAMANO_TABLERO): List<List<Ficha?>> {
        val n = tamano.coerceIn(3, 6)
        return List(n) { List(n) { null } }
    }

    /**
     * Inicializa un nuevo juego con dos fichas iniciales.
     */
    fun inicializarJuego(tamano: Int = TAMANO_TABLERO): List<List<Ficha?>> {
        var tablero = crearTableroVacio(tamano)
        tablero = agregarFichaAleatoria(tablero)
        tablero = agregarFichaAleatoria(tablero)
        return tablero
    }

    /**
     * Inicializa el Reto Diario con una semilla determinista basada en la fecha (yyyyMMdd),
     * garantizando exactamente la misma configuración inicial para todos los jugadores ese día.
     */
    fun inicializarRetoDiario(fechaSeed: Long, tamano: Int = TAMANO_TABLERO): List<List<Ficha?>> {
        val n = tamano.coerceIn(3, 6)
        val rng = Random(fechaSeed)
        val posiciones = mutableListOf<Pair<Int, Int>>()
        for (f in 0 until n) {
            for (c in 0 until n) {
                posiciones.add(Pair(f, c))
            }
        }
        val pos1 = posiciones.removeAt(rng.nextInt(posiciones.size))
        val pos2 = posiciones.removeAt(rng.nextInt(posiciones.size))
        val val1 = if (rng.nextDouble() < 0.85) 1 else 2
        val val2 = if (rng.nextDouble() < 0.85) 1 else 2

        return List(n) { f ->
            List(n) { c ->
                when {
                    f == pos1.first && c == pos1.second -> Ficha(id = generarId(), valor = val1, esNueva = true)
                    f == pos2.first && c == pos2.second -> Ficha(id = generarId(), valor = val2, esNueva = true)
                    else -> null
                }
            }
        }
    }

    /**
     * Comodín salvavidas: elimina una instancia de la ficha de menor valor presente en el tablero.
     * Solo se aplica si hay más de 2 fichas en el tablero.
     */
    fun eliminarFichaMenor(tablero: List<List<Ficha?>>): List<List<Ficha?>>? {
        val fichas = mutableListOf<Triple<Int, Int, Ficha>>()
        for (f in tablero.indices) {
            for (c in tablero[f].indices) {
                val ficha = tablero[f][c]
                if (ficha != null) {
                    fichas.add(Triple(f, c, ficha))
                }
            }
        }
        if (fichas.size <= 2) return null
        val objetivo = fichas.minByOrNull { it.third.valor } ?: return null
        return tablero.mapIndexed { f, fila ->
            fila.mapIndexed { c, ficha ->
                if (f == objetivo.first && c == objetivo.second) null else ficha
            }
        }
    }

    /**
     * Obtiene el valor mínimo presente en el tablero (ignorando celdas vacías).
     *
     * @return El valor mínimo o 1 si el tablero está vacío
     */
    fun obtenerValorMinimo(tablero: List<List<Ficha?>>): Int {
        val valores = tablero.flatten().filterNotNull().map { it.valor }
        return if (valores.isEmpty()) 1 else valores.minOrNull() ?: 1
    }

    /**
     * Agrega una ficha aleatoria en una posición vacía.
     * Las probabilidades dependen del nivel de dificultad.
     */
    fun agregarFichaAleatoria(
        tablero: List<List<Ficha?>>,
        nivelId: Int = 1
    ): List<List<Ficha?>> {
        val tamano = tablero.size
        val posicionesVacias = mutableListOf<Pair<Int, Int>>()
        for (fila in 0 until tamano) {
            for (columna in 0 until tablero[fila].size) {
                if (tablero[fila][columna] == null) {
                    posicionesVacias.add(Pair(fila, columna))
                }
            }
        }

        if (posicionesVacias.isEmpty()) return tablero

        val (fila, columna) = posicionesVacias.random()
        val valorMinimo = obtenerValorMinimo(tablero)
        val valorNuevo = calcularValorNuevoFicha(valorMinimo, nivelId)

        return tablero.mapIndexed { f, filaLista ->
            filaLista.mapIndexed { c, ficha ->
                if (f == fila && c == columna) {
                    Ficha(id = generarId(), valor = valorNuevo, esNueva = true)
                } else {
                    // No limpiamos flags aquí porque acabamos de generarlos en 'mover' y la UI los necesita para animar
                    ficha
                }
            }
        }
    }

    /**
     * Calcula el valor de la nueva ficha según el nivel de dificultad.
     *
     * Nivel 1 (Normal): 90% minVal, 10% minVal+1
     * Nivel 2 (Difícil): 85% minVal, 5% minVal-1, 10% minVal+1
     * Nivel 3 (Experto): 80% minVal, 10% minVal-1, 10% minVal+1
     * Nivel 4 (Maestro): 75% minVal, 15% minVal-1, 10% minVal+1
     * Nivel 5 (Imposible): 70% minVal, 20% minVal-1, 10% minVal+1
     */
    private fun calcularValorNuevoFicha(valorMinimo: Int, nivelId: Int): Int {
        val probabilidad = Random.nextDouble()

        return when (nivelId) {
            1 -> {
                // Nivel Normal: 90% minVal, 10% minVal+1
                if (probabilidad < 0.90) valorMinimo else valorMinimo + 1
            }
            2 -> {
                // Nivel Difícil: 85% minVal, 5% minVal-1, 10% minVal+1
                when {
                    probabilidad < 0.85 -> valorMinimo
                    probabilidad < 0.90 && valorMinimo > 1 -> valorMinimo - 1
                    probabilidad < 0.90 -> valorMinimo
                    else -> valorMinimo + 1
                }
            }
            3 -> {
                // Nivel Experto: 80% minVal, 10% minVal-1, 10% minVal+1
                when {
                    probabilidad < 0.80 -> valorMinimo
                    probabilidad < 0.90 && valorMinimo > 1 -> valorMinimo - 1
                    probabilidad < 0.90 -> valorMinimo
                    else -> valorMinimo + 1
                }
            }
            4 -> {
                // Nivel Maestro: 75% minVal, 15% minVal-1, 10% minVal+1
                when {
                    probabilidad < 0.75 -> valorMinimo
                    probabilidad < 0.90 && valorMinimo > 1 -> valorMinimo - 1
                    probabilidad < 0.90 -> valorMinimo
                    else -> valorMinimo + 1
                }
            }
            5 -> {
                // Nivel Imposible: 70% minVal, 20% minVal-1, 10% minVal+1
                when {
                    probabilidad < 0.70 -> valorMinimo
                    probabilidad < 0.90 && valorMinimo > 1 -> valorMinimo - 1
                    probabilidad < 0.90 -> valorMinimo
                    else -> valorMinimo + 1
                }
            }
            else -> valorMinimo
        }
    }

    /**
     * Ejecuta un movimiento en la dirección especificada.
     */
    /**
     * Compara si dos fichas son funcionalmente diferentes (ignora flags de animación).
     * Retorna true si hubo un cambio real (movimiento o fusión).
     */
    private fun fichasSonDiferentes(f1: Ficha?, f2: Ficha?): Boolean {
        if (f1 == null && f2 == null) return false
        if (f1 == null || f2 == null) return true
        // Si el ID es el mismo, es la misma ficha (aunque hayan cambiado flags)
        // Si hubo fusión, el ID cambia, así que retornará true
        return f1.id != f2.id || f1.valor != f2.valor
    }

    /**
     * Ejecuta un movimiento en la dirección especificada.
     */
    fun mover(tablero: List<List<Ficha?>>, direccion: Direccion): ResultadoMovimiento {
        val tamano = tablero.size
        val tableroMutable = tablero.map { it.toMutableList() }.toMutableList()
        var puntuacionGanada = 0L
        var huboMovimiento = false

        when (direccion) {
            Direccion.ARRIBA -> {
                for (columna in 0 until tamano) {
                    val lineaContexto = (0 until tamano).map { fila ->
                        tableroMutable[fila][columna]?.let { FichaContexto(it, fila, columna) }
                    }
                    val resultado = procesarLinea(lineaContexto, tamano)
                    for (fila in 0 until tamano) {
                        if (fichasSonDiferentes(tableroMutable[fila][columna], resultado.linea[fila])) {
                            huboMovimiento = true
                        }
                        tableroMutable[fila][columna] = resultado.linea[fila]
                    }
                    puntuacionGanada += resultado.puntuacion
                }
            }
            Direccion.ABAJO -> {
                for (columna in 0 until tamano) {
                    val lineaContexto = (tamano - 1 downTo 0).map { fila ->
                        tableroMutable[fila][columna]?.let { FichaContexto(it, fila, columna) }
                    }
                    val resultado = procesarLinea(lineaContexto, tamano)
                    for ((indice, fila) in (tamano - 1 downTo 0).withIndex()) {
                        if (fichasSonDiferentes(tableroMutable[fila][columna], resultado.linea[indice])) {
                            huboMovimiento = true
                        }
                        tableroMutable[fila][columna] = resultado.linea[indice]
                    }
                    puntuacionGanada += resultado.puntuacion
                }
            }
            Direccion.IZQUIERDA -> {
                for (fila in 0 until tamano) {
                    val lineaContexto = (0 until tamano).map { columna ->
                        tableroMutable[fila][columna]?.let { FichaContexto(it, fila, columna) }
                    }
                    val resultado = procesarLinea(lineaContexto, tamano)
                    for (columna in 0 until tamano) {
                        if (fichasSonDiferentes(tableroMutable[fila][columna], resultado.linea[columna])) {
                            huboMovimiento = true
                        }
                    }
                    tableroMutable[fila] = resultado.linea.toMutableList()
                    puntuacionGanada += resultado.puntuacion
                }
            }
            Direccion.DERECHA -> {
                for (fila in 0 until tamano) {
                    val lineaContexto = (tamano - 1 downTo 0).map { columna ->
                        tableroMutable[fila][columna]?.let { FichaContexto(it, fila, columna) }
                    }
                    val resultado = procesarLinea(lineaContexto, tamano)
                    
                    val lineaInvertida = resultado.linea.reversed()
                    for (columna in 0 until tamano) {
                         if (fichasSonDiferentes(tableroMutable[fila][columna], lineaInvertida[columna])) {
                            huboMovimiento = true
                        }
                    }
                    tableroMutable[fila] = lineaInvertida.toMutableList()
                    puntuacionGanada += resultado.puntuacion
                }
            }
        }

        return ResultadoMovimiento(
            tablero = tableroMutable.map { it.toList() },
            puntuacionGanada = puntuacionGanada,
            huboMovimiento = huboMovimiento
        )
    }

    /**
     * Procesa una línea (fila o columna) para mover y fusionar fichas.
     */
    /**
     * Procesa una línea (fila o columna) para mover y fusionar fichas.
     */
    private data class ResultadoLinea(val linea: List<Ficha?>, val puntuacion: Long)
    
    // Wrapper para mantener el contexto de la posición original
    private data class FichaContexto(val ficha: Ficha, val fila: Int, val col: Int)

    private fun procesarLinea(lineaConContexto: List<FichaContexto?>, tamano: Int): ResultadoLinea {
        // Filtrar las fichas no nulas
        val fichas = lineaConContexto.filterNotNull().toMutableList()
        val resultado = mutableListOf<Ficha?>()
        var puntuacion = 0L
        var i = 0

        while (i < fichas.size) {
            val actual = fichas[i]
            
            if (i + 1 < fichas.size && actual.ficha.valor == fichas[i + 1].ficha.valor) {
                val siguiente = fichas[i + 1]
                // Fusionar las dos fichas
                val nuevoValor = actual.ficha.valor + 1
                
                // Guardamos los orígenes exactos
                val origenes = listOf(
                    com.buenhijogames.zzzz.dominio.modelo.OrigenFicha(actual.ficha.id, actual.fila, actual.col),
                    com.buenhijogames.zzzz.dominio.modelo.OrigenFicha(siguiente.ficha.id, siguiente.fila, siguiente.col)
                )

                resultado.add(Ficha(
                    id = generarId(), 
                    valor = nuevoValor, 
                    fusionada = true,
                    origenesFusion = origenes
                ))
                puntuacion += nuevoValor.toLong()
                i += 2
            } else {
                // Mover ficha sin fusionar.
                // IMPORTANTE: Guardamos el origen también para animar el desplazamiento simple.
                val origenSimple = listOf(
                    com.buenhijogames.zzzz.dominio.modelo.OrigenFicha(actual.ficha.id, actual.fila, actual.col)
                )
                resultado.add(actual.ficha.copy(esNueva = false, fusionada = false, origenesFusion = origenSimple))
                i++
            }
        }

        // Rellenar con nulos hasta completar el tamaño
        while (resultado.size < tamano) {
            resultado.add(null)
        }

        return ResultadoLinea(resultado, puntuacion)
    }

    /**
     * Verifica si el juego ha terminado (no hay movimientos posibles).
     */
    fun esFinDeJuego(tablero: List<List<Ficha?>>): Boolean {
        val tamano = tablero.size
        // Si hay celdas vacías, el juego continúa
        if (tablero.any { fila -> fila.any { it == null } }) {
            return false
        }

        // Verificar si hay fusiones posibles en filas
        for (fila in 0 until tamano) {
            for (columna in 0 until tamano - 1) {
                if (tablero[fila][columna]?.valor == tablero[fila][columna + 1]?.valor) {
                    return false
                }
            }
        }

        // Verificar si hay fusiones posibles en columnas
        for (columna in 0 until tamano) {
            for (fila in 0 until tamano - 1) {
                if (tablero[fila][columna]?.valor == tablero[fila + 1][columna]?.valor) {
                    return false
                }
            }
        }

        return true
    }

    /**
     * Reinicia el contador de IDs (usar al cargar partida guardada).
     */
    fun establecerContadorId(nuevoContador: Long) {
        contadorId.set(nuevoContador)
    }
}
