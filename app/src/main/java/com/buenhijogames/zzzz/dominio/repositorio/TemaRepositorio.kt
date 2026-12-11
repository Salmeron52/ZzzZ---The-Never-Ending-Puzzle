package com.buenhijogames.zzzz.dominio.repositorio

import com.buenhijogames.zzzz.dominio.modelo.ModoVisual
import kotlinx.coroutines.flow.Flow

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

    // Modo de experiencia: true = Modo Moderno (por defecto), false = Modo Tradicional
    val esModoModerno: Flow<Boolean>
    suspend fun establecerModoModerno(esModerno: Boolean)
}
