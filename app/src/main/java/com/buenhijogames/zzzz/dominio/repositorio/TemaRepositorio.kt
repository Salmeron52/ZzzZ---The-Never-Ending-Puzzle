package com.buenhijogames.zzzz.dominio.repositorio

import com.buenhijogames.zzzz.dominio.modelo.ModoVisual
import kotlinx.coroutines.flow.Flow

interface TemaRepositorio {
    val esTemaOscuro: Flow<Boolean>
    suspend fun establecerTemaOscuro(esOscuro: Boolean)
    
    // Gestión de modo visual
    val modoVisual: Flow<ModoVisual>
    suspend fun establecerModoVisual(modo: ModoVisual)
}
