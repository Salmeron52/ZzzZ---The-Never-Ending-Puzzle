package com.buenhijogames.zzzz.datos.repositorio

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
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
