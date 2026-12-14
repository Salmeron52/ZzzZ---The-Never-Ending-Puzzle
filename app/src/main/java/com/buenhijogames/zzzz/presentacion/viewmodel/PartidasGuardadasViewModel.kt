package com.buenhijogames.zzzz.presentacion.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.buenhijogames.zzzz.dominio.repositorio.PartidaGuardada
import com.buenhijogames.zzzz.dominio.repositorio.RepositorioJuego
import com.buenhijogames.zzzz.dominio.repositorio.TemaRepositorio
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel para la pantalla de partidas guardadas.
 * Separa estrictamente las partidas del Modo Tradicional y las del Modo Moderno.
 */
@HiltViewModel
class PartidasGuardadasViewModel @Inject constructor(
    private val repositorio: RepositorioJuego,
    temaRepositorio: TemaRepositorio
) : ViewModel() {

    /**
     * Lista de partidas guardadas filtrada estrictamente por el modo activo (Tradicional o Moderno).
     */
    val partidas: StateFlow<List<PartidaGuardada>> = combine(
        repositorio.obtenerPartidasGuardadas(),
        temaRepositorio.esModoModerno
    ) { todas, esModerno ->
        todas.filter { it.esModoModerno == esModerno }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    /**
     * Elimina una partida guardada.
     */
    fun eliminarPartida(id: Long) {
        viewModelScope.launch {
            runCatching {
                repositorio.eliminarPartidaGuardada(id)
            }
        }
    }
}
