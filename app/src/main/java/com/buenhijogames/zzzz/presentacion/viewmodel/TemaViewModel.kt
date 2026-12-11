package com.buenhijogames.zzzz.presentacion.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.buenhijogames.zzzz.dominio.modelo.ModoVisual
import com.buenhijogames.zzzz.dominio.repositorio.TemaRepositorio
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TemaViewModel @Inject constructor(
    private val temaRepositorio: TemaRepositorio
) : ViewModel() {

    val esTemaOscuro: StateFlow<Boolean> = temaRepositorio.esTemaOscuro
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = true // Defecto oscuro mientras carga
        )
    
    val modoVisual: StateFlow<ModoVisual> = temaRepositorio.modoVisual
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = ModoVisual.Burbuja // Defecto burbuja en primer inicio
        )

    val recordsPorNivel: StateFlow<Map<Int, Long>> = temaRepositorio.recordsPorNivel
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyMap()
        )

    val sonidoHabilitado: StateFlow<Boolean> = temaRepositorio.sonidoHabilitado
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = true
        )

    val esModoModerno: StateFlow<Boolean> = temaRepositorio.esModoModerno
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = true
        )

    fun cambiarTema() {
        viewModelScope.launch {
            val actual = esTemaOscuro.value
            temaRepositorio.establecerTemaOscuro(!actual)
        }
    }

    fun alternarSonido() {
        viewModelScope.launch {
            temaRepositorio.establecerSonidoHabilitado(!sonidoHabilitado.value)
        }
    }

    fun establecerModoModerno(esModerno: Boolean) {
        viewModelScope.launch {
            temaRepositorio.establecerModoModerno(esModerno)
        }
    }
    
    fun cambiarModoVisual(modo: ModoVisual) {
        viewModelScope.launch {
            temaRepositorio.establecerModoVisual(modo)
        }
    }
    
    fun alternarModoVisual() {
        viewModelScope.launch {
            val modos = ModoVisual.valores()
            val indiceActual = modos.indexOf(modoVisual.value)
            val nuevoModo = modos[(indiceActual + 1) % modos.size]
            temaRepositorio.establecerModoVisual(nuevoModo)
        }
    }
}
