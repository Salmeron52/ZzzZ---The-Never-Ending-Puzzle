package com.buenhijogames.zzzz.dominio.repositorio

import com.buenhijogames.zzzz.dominio.modelo.ModoVisual
import kotlinx.coroutines.flow.Flow

/**
 * Estadísticas acumuladas del jugador.
 */
data class EstadisticasJugador(
    val partidasJugadas: Int = 0,
    val totalFusiones: Long = 0L,
    val rachaDias: Int = 0,
    val fichaMaximaHistorica: Int = 1,
    val mejorFichaPorTamano: Map<Int, Int> = emptyMap()
)

interface TemaRepositorio {
    val esTemaOscuro: Flow<Boolean>
    suspend fun establecerTemaOscuro(esOscuro: Boolean)
    
    // Gestión de modo visual
    val modoVisual: Flow<ModoVisual>
    suspend fun establecerModoVisual(modo: ModoVisual)

    // Récords independientes por nivel de dificultad (1..5)
    val recordsPorNivel: Flow<Map<Int, Long>>
    suspend fun actualizarRecordNivel(nivelId: Int, puntuacion: Long)

    // Ficha máxima alcanzada históricamente para celebrar hitos por primera vez
    val fichaMaximaHistorica: Flow<Int>
    suspend fun actualizarFichaMaximaHistorica(valor: Int)

    // Estadísticas del jugador y colección
    val estadisticas: Flow<EstadisticasJugador>
    suspend fun registrarInicioPartida()
    suspend fun registrarFusiones(cantidadFusiones: Int, tamanoTablero: Int, fichaMaximaActual: Int)

    // Preferencia de efectos de sonido y música de fondo
    val sonidoHabilitado: Flow<Boolean>
    suspend fun establecerSonidoHabilitado(habilitado: Boolean)

    val volumenSonido: Flow<Float>
    suspend fun establecerVolumenSonido(volumen: Float)

    val musicaHabilitada: Flow<Boolean>
    suspend fun establecerMusicaHabilitada(habilitada: Boolean)

    val volumenMusica: Flow<Float>
    suspend fun establecerVolumenMusica(volumen: Float)

    val melodiaId: Flow<String>
    suspend fun establecerMelodiaId(id: String)

    // Melodía opcional que avanza nota a nota en cada movimiento ("secuencia" por defecto)
    val melodiaMovimientoId: Flow<String>
    suspend fun establecerMelodiaMovimientoId(id: String)

    // Índice actual de la canción en modo Secuencia para no reiniciar siempre en la misma al reabrir
    val indiceSecuenciaMelodia: Flow<Int>
    suspend fun establecerIndiceSecuenciaMelodia(indice: Int)

    // Modo de experiencia: true = Modo Moderno (por defecto), false = Modo Tradicional
    val esModoModerno: Flow<Boolean>
    suspend fun establecerModoModerno(esModerno: Boolean)

    // Tutorial interactivo inicial (se muestra una sola vez)
    val tutorialVisto: Flow<Boolean>
    suspend fun marcarTutorialVisto()

    // Tarjeta de descubrimiento del juego musical (se muestra una sola vez tras 8 movimientos)
    val descubrimientoMusicalVisto: Flow<Boolean>
    suspend fun marcarDescubrimientoMusicalVisto()

    // Colección persistente de IDs de melodías adivinadas por el jugador (sobre 400+)
    val melodiasDescubiertas: Flow<Set<String>>
    suspend fun registrarMelodiaDescubierta(cancionId: String)

    // Indica si el usuario ya escuchó/completó Para Elisa en su primera sesión (después pasa a aleatorio)
    val primeraMelodiaCompletada: Flow<Boolean>
    suspend fun marcarPrimeraMelodiaCompletada()

    // Perspectiva 3D, física al deslizar, relieve de fichas y cubo 3D temporal (solo Modo Moderno)
    val vista3DActiva: Flow<Boolean>
    suspend fun establecerVista3DActiva(activa: Boolean)
}
