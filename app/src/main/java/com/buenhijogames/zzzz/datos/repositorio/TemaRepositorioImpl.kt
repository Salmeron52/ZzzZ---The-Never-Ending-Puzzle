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
import androidx.datastore.preferences.preferencesDataStore
import com.buenhijogames.zzzz.dominio.modelo.ModoVisual
import com.buenhijogames.zzzz.dominio.repositorio.TemaRepositorio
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
        val SONIDO_HABILITADO = booleanPreferencesKey("sonido_habilitado")
        val VOLUMEN_SONIDO = floatPreferencesKey("volumen_sonido")
        val MUSICA_HABILITADA = booleanPreferencesKey("musica_habilitada")
        val VOLUMEN_MUSICA = floatPreferencesKey("volumen_musica")
        val MELODIA_ID = stringPreferencesKey("melodia_id")
        val ES_MODO_MODERNO = booleanPreferencesKey("es_modo_moderno")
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

    override val esModoModerno: Flow<Boolean> = context.dataStore.data
        .map { preferences ->
            preferences[PreferencesKeys.ES_MODO_MODERNO] ?: true
        }

    override suspend fun establecerModoModerno(esModerno: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.ES_MODO_MODERNO] = esModerno
        }
    }
}
