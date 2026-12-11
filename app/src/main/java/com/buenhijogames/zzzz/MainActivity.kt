package com.buenhijogames.zzzz

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.buenhijogames.zzzz.presentacion.navegacion.NavegacionApp
import com.buenhijogames.zzzz.ui.theme.ZzzzTheme
import dagger.hilt.android.AndroidEntryPoint

/**
 * Activity principal del juego ZzzZ.
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val temaViewModel = androidx.hilt.navigation.compose.hiltViewModel<com.buenhijogames.zzzz.presentacion.viewmodel.TemaViewModel>()
            val esOscuro by temaViewModel.esTemaOscuro.collectAsState()

            DisposableEffect(esOscuro) {
                enableEdgeToEdge(
                    statusBarStyle = if (esOscuro) {
                        SystemBarStyle.dark(Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                    },
                    navigationBarStyle = if (esOscuro) {
                        SystemBarStyle.dark(Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                    }
                )
                onDispose {}
            }

            ZzzzTheme(darkTheme = esOscuro) {
                NavegacionApp()
            }
        }
    }
}

