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

    val estadisticas: StateFlow<com.buenhijogames.zzzz.dominio.repositorio.EstadisticasJugador> =
        temaRepositorio.estadisticas
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = com.buenhijogames.zzzz.dominio.repositorio.EstadisticasJugador()
            )

    val sonidoHabilitado: StateFlow<Boolean> = temaRepositorio.sonidoHabilitado
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = true
        )

    val volumenSonido: StateFlow<Float> = temaRepositorio.volumenSonido
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0.8f
        )

    val musicaHabilitada: StateFlow<Boolean> = temaRepositorio.musicaHabilitada
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = false
        )

    val volumenMusica: StateFlow<Float> = temaRepositorio.volumenMusica
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0.5f
        )

    val melodiaId: StateFlow<String> = temaRepositorio.melodiaId
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = "noche_zen"
        )

    val melodiaMovimientoId: StateFlow<String> = temaRepositorio.melodiaMovimientoId
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = com.buenhijogames.zzzz.presentacion.util.MelodiasMovimiento.ID_DEFECTO
        )

    val esModoModerno: StateFlow<Boolean> = temaRepositorio.esModoModerno
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = true
        )

    val tutorialVisto: StateFlow<Boolean> = temaRepositorio.tutorialVisto
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = true
        )

    val descubrimientoMusicalVisto: StateFlow<Boolean> = temaRepositorio.descubrimientoMusicalVisto
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = true
        )

    val melodiasDescubiertas: StateFlow<Set<String>> = temaRepositorio.melodiasDescubiertas
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptySet()
        )

    val vista3DActiva: StateFlow<Boolean> = temaRepositorio.vista3DActiva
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

    fun establecerSonidoHabilitado(habilitado: Boolean) {
        viewModelScope.launch {
            temaRepositorio.establecerSonidoHabilitado(habilitado)
        }
    }

    fun establecerVolumenSonido(volumen: Float) {
        viewModelScope.launch {
            temaRepositorio.establecerVolumenSonido(volumen)
        }
    }

    fun establecerMusicaHabilitada(habilitada: Boolean) {
        viewModelScope.launch {
            temaRepositorio.establecerMusicaHabilitada(habilitada)
        }
    }

    fun establecerVolumenMusica(volumen: Float) {
        viewModelScope.launch {
            temaRepositorio.establecerVolumenMusica(volumen)
        }
    }

    fun establecerMelodiaId(id: String) {
        viewModelScope.launch {
            temaRepositorio.establecerMelodiaId(id)
        }
    }

    fun establecerMelodiaMovimientoId(id: String) {
        viewModelScope.launch {
            temaRepositorio.establecerMelodiaMovimientoId(id)
        }
    }

    fun establecerModoModerno(esModerno: Boolean) {
        viewModelScope.launch {
            temaRepositorio.establecerModoModerno(esModerno)
        }
    }

    fun marcarTutorialVisto() {
        viewModelScope.launch {
            temaRepositorio.marcarTutorialVisto()
        }
    }

    fun marcarDescubrimientoMusicalVisto() {
        viewModelScope.launch {
            temaRepositorio.marcarDescubrimientoMusicalVisto()
        }
    }
    
    fun alternarVista3D() {
        viewModelScope.launch {
            temaRepositorio.establecerVista3DActiva(!vista3DActiva.value)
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
