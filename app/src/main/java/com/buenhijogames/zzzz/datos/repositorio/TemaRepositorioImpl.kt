package com.buenhijogames.zzzz.datos.repositorio

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.buenhijogames.zzzz.dominio.modelo.ModoVisual
import com.buenhijogames.zzzz.dominio.repositorio.EstadisticasJugador
import com.buenhijogames.zzzz.dominio.repositorio.TemaRepositorio
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "ajustes")

class TemaRepositorioImpl @Inject constructor(
    private val context: Context
) : TemaRepositorio {

    private object PreferencesKeys {
        val ES_TEMA_OSCURO = booleanPreferencesKey("es_tema_oscuro")
        val MODO_VISUAL = stringPreferencesKey("modo_visual")
        val FICHA_MAXIMA_HISTORICA = intPreferencesKey("ficha_maxima_historica")
        val PARTIDAS_JUGADAS = intPreferencesKey("partidas_jugadas")
        val TOTAL_FUSIONES = longPreferencesKey("total_fusiones")
        val RACHA_DIAS = intPreferencesKey("racha_dias")
        val ULTIMA_FECHA_JUGADA = stringPreferencesKey("ultima_fecha_jugada")
        val SONIDO_HABILITADO = booleanPreferencesKey("sonido_habilitado")
        val VOLUMEN_SONIDO = floatPreferencesKey("volumen_sonido")
        val MUSICA_HABILITADA = booleanPreferencesKey("musica_habilitada")
        val VOLUMEN_MUSICA = floatPreferencesKey("volumen_musica")
        val MELODIA_ID = stringPreferencesKey("melodia_id")
        val MELODIA_MOVIMIENTO_ID = stringPreferencesKey("melodia_movimiento_id")
        val INDICE_SECUENCIA_MELODIA = intPreferencesKey("indice_secuencia_melodia")
        val ES_MODO_MODERNO = booleanPreferencesKey("es_modo_moderno")
        val TUTORIAL_VISTO = booleanPreferencesKey("tutorial_visto")
        val DESCUBRIMIENTO_MUSICAL_VISTO = booleanPreferencesKey("descubrimiento_musical_visto")
        val MELODIAS_DESCUBIERTAS = stringSetPreferencesKey("melodias_descubiertas")
        val PRIMERA_MELODIA_COMPLETADA = booleanPreferencesKey("primera_melodia_completada")
        val VISTA_3D_ACTIVA = booleanPreferencesKey("vista_3d_activa")
    }

    override val esTemaOscuro: Flow<Boolean> = context.dataStore.data
        .map { preferences ->
            // Por defecto true (modo oscuro)
            preferences[PreferencesKeys.ES_TEMA_OSCURO] ?: true
        }

    override suspend fun establecerTemaOscuro(esOscuro: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.ES_TEMA_OSCURO] = esOscuro
        }
    }
    
    override val modoVisual: Flow<ModoVisual> = context.dataStore.data
        .map { preferences ->
            val modoId = preferences[PreferencesKeys.MODO_VISUAL] ?: ModoVisual.Burbuja.id
            ModoVisual.fromId(modoId)
        }
    
    override suspend fun establecerModoVisual(modo: ModoVisual) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.MODO_VISUAL] = modo.id
        }
    }

    override val recordsPorNivel: Flow<Map<Int, Long>> = context.dataStore.data
        .map { preferences ->
            (1..5).associateWith { nivelId ->
                preferences[longPreferencesKey("record_nivel_$nivelId")] ?: 0L
            }
        }

    override suspend fun actualizarRecordNivel(nivelId: Int, puntuacion: Long) {
        val key = longPreferencesKey("record_nivel_$nivelId")
        context.dataStore.edit { preferences ->
            val actual = preferences[key] ?: 0L
            if (puntuacion > actual) {
                preferences[key] = puntuacion
            }
        }
    }

    override val fichaMaximaHistorica: Flow<Int> = context.dataStore.data
        .map { preferences ->
            preferences[PreferencesKeys.FICHA_MAXIMA_HISTORICA] ?: 1
        }

    override suspend fun actualizarFichaMaximaHistorica(valor: Int) {
        context.dataStore.edit { preferences ->
            val actual = preferences[PreferencesKeys.FICHA_MAXIMA_HISTORICA] ?: 1
            if (valor > actual) {
                preferences[PreferencesKeys.FICHA_MAXIMA_HISTORICA] = valor
            }
        }
    }

    override val estadisticas: Flow<EstadisticasJugador> = context.dataStore.data
        .map { preferences ->
            val mejorPorTamano = (3..6).associateWith { tamano ->
                preferences[intPreferencesKey("mejor_ficha_tamano_$tamano")] ?: 0
            }
            EstadisticasJugador(
                partidasJugadas = preferences[PreferencesKeys.PARTIDAS_JUGADAS] ?: 0,
                totalFusiones = preferences[PreferencesKeys.TOTAL_FUSIONES] ?: 0L,
                rachaDias = preferences[PreferencesKeys.RACHA_DIAS] ?: 0,
                fichaMaximaHistorica = preferences[PreferencesKeys.FICHA_MAXIMA_HISTORICA] ?: 1,
                mejorFichaPorTamano = mejorPorTamano
            )
        }

    override suspend fun registrarInicioPartida() {
        context.dataStore.edit { preferences ->
            val actuales = preferences[PreferencesKeys.PARTIDAS_JUGADAS] ?: 0
            preferences[PreferencesKeys.PARTIDAS_JUGADAS] = actuales + 1

            val hoy = LocalDate.now()
            val ultimaStr = preferences[PreferencesKeys.ULTIMA_FECHA_JUGADA]
            val rachaActual = preferences[PreferencesKeys.RACHA_DIAS] ?: 0
            val nuevaRacha = if (ultimaStr == null) {
                1
            } else {
                val ultima = runCatching { LocalDate.parse(ultimaStr) }.getOrNull()
                val diff = if (ultima != null) ChronoUnit.DAYS.between(ultima, hoy) else 2L
                when (diff) {
                    0L -> rachaActual.coerceAtLeast(1)
                    1L -> rachaActual + 1
                    else -> 1
                }
            }
            preferences[PreferencesKeys.RACHA_DIAS] = nuevaRacha
            preferences[PreferencesKeys.ULTIMA_FECHA_JUGADA] = hoy.toString()
        }
    }

    override suspend fun registrarFusiones(cantidadFusiones: Int, tamanoTablero: Int, fichaMaximaActual: Int) {
        val keyTamano = intPreferencesKey("mejor_ficha_tamano_${tamanoTablero.coerceIn(3, 6)}")
        context.dataStore.edit { preferences ->
            if (cantidadFusiones > 0) {
                val actuales = preferences[PreferencesKeys.TOTAL_FUSIONES] ?: 0L
                preferences[PreferencesKeys.TOTAL_FUSIONES] = actuales + cantidadFusiones.toLong()
            }
            val maxPrevioTamano = preferences[keyTamano] ?: 0
            if (fichaMaximaActual > maxPrevioTamano) {
                preferences[keyTamano] = fichaMaximaActual
            }
            val maxPrevioGlobal = preferences[PreferencesKeys.FICHA_MAXIMA_HISTORICA] ?: 1
            if (fichaMaximaActual > maxPrevioGlobal) {
                preferences[PreferencesKeys.FICHA_MAXIMA_HISTORICA] = fichaMaximaActual
            }
        }
    }

    override val sonidoHabilitado: Flow<Boolean> = context.dataStore.data
        .map { preferences ->
            preferences[PreferencesKeys.SONIDO_HABILITADO] ?: true
        }

    override suspend fun establecerSonidoHabilitado(habilitado: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.SONIDO_HABILITADO] = habilitado
        }
    }

    override val volumenSonido: Flow<Float> = context.dataStore.data
        .map { preferences ->
            (preferences[PreferencesKeys.VOLUMEN_SONIDO] ?: 0.8f).coerceIn(0f, 1f)
        }

    override suspend fun establecerVolumenSonido(volumen: Float) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.VOLUMEN_SONIDO] = volumen.coerceIn(0f, 1f)
        }
    }

    // Por defecto empieza SIN música de fondo (false)
    override val musicaHabilitada: Flow<Boolean> = context.dataStore.data
        .map { preferences ->
            preferences[PreferencesKeys.MUSICA_HABILITADA] ?: false
        }

    override suspend fun establecerMusicaHabilitada(habilitada: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.MUSICA_HABILITADA] = habilitada
        }
    }

    override val volumenMusica: Flow<Float> = context.dataStore.data
        .map { preferences ->
            (preferences[PreferencesKeys.VOLUMEN_MUSICA] ?: 0.5f).coerceIn(0f, 1f)
        }

    override suspend fun establecerVolumenMusica(volumen: Float) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.VOLUMEN_MUSICA] = volumen.coerceIn(0f, 1f)
        }
    }

    override val melodiaId: Flow<String> = context.dataStore.data
        .map { preferences ->
            preferences[PreferencesKeys.MELODIA_ID] ?: "noche_zen"
        }

    override suspend fun establecerMelodiaId(id: String) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.MELODIA_ID] = id
        }
    }

    override val melodiaMovimientoId: Flow<String> = context.dataStore.data
        .map { preferences ->
            preferences[PreferencesKeys.MELODIA_MOVIMIENTO_ID]
                ?: com.buenhijogames.zzzz.presentacion.util.MelodiasMovimiento.ID_DEFECTO
        }

    override suspend fun establecerMelodiaMovimientoId(id: String) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.MELODIA_MOVIMIENTO_ID] = id
        }
    }

    override val indiceSecuenciaMelodia: Flow<Int> = context.dataStore.data
        .map { preferences ->
            (preferences[PreferencesKeys.INDICE_SECUENCIA_MELODIA] ?: 0).coerceAtLeast(0)
        }

    override suspend fun establecerIndiceSecuenciaMelodia(indice: Int) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.INDICE_SECUENCIA_MELODIA] = indice.coerceAtLeast(0)
        }
    }

    override val esModoModerno: Flow<Boolean> = context.dataStore.data
        .map { preferences ->
            preferences[PreferencesKeys.ES_MODO_MODERNO] ?: true
        }

    override suspend fun establecerModoModerno(esModerno: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.ES_MODO_MODERNO] = esModerno
        }
    }

    override val tutorialVisto: Flow<Boolean> = context.dataStore.data
        .map { preferences ->
            preferences[PreferencesKeys.TUTORIAL_VISTO] ?: false
        }

    override suspend fun marcarTutorialVisto() {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.TUTORIAL_VISTO] = true
        }
    }

    override val descubrimientoMusicalVisto: Flow<Boolean> = context.dataStore.data
        .map { preferences ->
            preferences[PreferencesKeys.DESCUBRIMIENTO_MUSICAL_VISTO] ?: false
        }

    override suspend fun marcarDescubrimientoMusicalVisto() {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.DESCUBRIMIENTO_MUSICAL_VISTO] = true
        }
    }

    override val melodiasDescubiertas: Flow<Set<String>> = context.dataStore.data
        .map { preferences ->
            preferences[PreferencesKeys.MELODIAS_DESCUBIERTAS] ?: emptySet()
        }

    override suspend fun registrarMelodiaDescubierta(cancionId: String) {
        if (cancionId.isBlank()) return
        context.dataStore.edit { preferences ->
            val actuales = preferences[PreferencesKeys.MELODIAS_DESCUBIERTAS] ?: emptySet()
            if (cancionId !in actuales) {
                preferences[PreferencesKeys.MELODIAS_DESCUBIERTAS] = actuales + cancionId
            }
        }
    }

    override val primeraMelodiaCompletada: Flow<Boolean> = context.dataStore.data
        .map { preferences ->
            preferences[PreferencesKeys.PRIMERA_MELODIA_COMPLETADA] ?: false
        }

    override suspend fun marcarPrimeraMelodiaCompletada() {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.PRIMERA_MELODIA_COMPLETADA] = true
        }
    }

    override val vista3DActiva: Flow<Boolean> = context.dataStore.data
        .map { preferences ->
            preferences[PreferencesKeys.VISTA_3D_ACTIVA] ?: true
        }

    override suspend fun establecerVista3DActiva(activa: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.VISTA_3D_ACTIVA] = activa
        }
    }
}
