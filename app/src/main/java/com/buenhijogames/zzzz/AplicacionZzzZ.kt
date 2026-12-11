package com.buenhijogames.zzzz

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * Clase Application principal para inicializar Hilt.
 */
@HiltAndroidApp
class AplicacionZzzZ : Application() {
    override fun onCreate() {
        super.onCreate()
        com.buenhijogames.zzzz.presentacion.util.MelodiasMovimiento.cargarExtrasDesdeAssets(this)
    }
}
