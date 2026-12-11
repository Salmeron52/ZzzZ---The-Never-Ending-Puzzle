package com.buenhijogames.zzzz.presentacion.pantalla

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Store
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.buenhijogames.zzzz.BuildConfig
import com.buenhijogames.zzzz.R
import com.buenhijogames.zzzz.presentacion.util.AccionesExternas
import kotlinx.coroutines.launch

/**
 * Pantalla de información y ayuda con diseño premium.
 * Muestra contacto, valoración, instrucciones, objetivo y créditos.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaAyuda(
    onVolver: () -> Unit,
    temaViewModel: com.buenhijogames.zzzz.presentacion.viewmodel.TemaViewModel = androidx.hilt.navigation.compose.hiltViewModel()
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val esOscuro by temaViewModel.esTemaOscuro.collectAsState()
    val modoVisual by temaViewModel.modoVisual.collectAsState()
    val tokens = com.buenhijogames.zzzz.presentacion.pantalla.componentes.obtenerEstiloVisualApp(modoVisual, esOscuro)
    val mensajeEmailCopiado = stringResource(R.string.contact_email_copied, AccionesExternas.EMAIL_DESARROLLADOR)
    val asuntoCorreo = stringResource(R.string.contact_email_subject, BuildConfig.VERSION_NAME)

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.info_title),
                        fontWeight = FontWeight.Bold,
                        fontFamily = tokens.fontFamily
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.back_desc),
                            tint = tokens.colorTextoPrincipal
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = tokens.colorTarjeta,
                    titleContentColor = tokens.colorTextoPrincipal
                )
            )
        }
    ) { paddingValues ->
        com.buenhijogames.zzzz.presentacion.pantalla.componentes.FondoTematicoPantalla(
            modoVisual = modoVisual,
            esOscuro = esOscuro,
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            BoxWithConstraints(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.TopCenter
            ) {
                val esPantallaAncha = maxWidth >= 680.dp

                if (esPantallaAncha) {
                    // Diseño adaptativo de 2 columnas para tablets, plegables desplegados y landscape
                    Row(
                        modifier = Modifier
                            .widthIn(max = 960.dp)
                            .fillMaxSize()
                            .verticalScroll(scrollState)
                            .padding(24.dp),
                        horizontalArrangement = Arrangement.spacedBy(24.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            TarjetaContactoYValoracion(
                                onValorar = { AccionesExternas.abrirValoracionApp(context) },
                                onBuscarActualizaciones = { AccionesExternas.buscarActualizaciones(context) },
                                onContactar = {
                                    AccionesExternas.contactarDesarrollador(
                                        context = context,
                                        asunto = asuntoCorreo,
                                        onEmailCopiado = {
                                            scope.launch {
                                                snackbarHostState.showSnackbar(mensajeEmailCopiado)
                                            }
                                        }
                                    )
                                },
                                onAbrirSitio = {
                                    AccionesExternas.abrirUrl(context, AccionesExternas.URL_DESARROLLADOR)
                                }
                            )

                            Spacer(modifier = Modifier.height(24.dp))

                            // Ficha ZzzZ estilizada con el modo visual activo
                            com.buenhijogames.zzzz.presentacion.pantalla.componentes.RenderizadorFicha(
                                ficha = com.buenhijogames.zzzz.dominio.modelo.Ficha(id = 999L, valor = 475254),
                                etiqueta = "ZzzZ",
                                modoVisual = modoVisual,
                                esOscuro = esOscuro,
                                tamanoFuente = 30.sp,
                                modifier = Modifier.size(132.dp)
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            Text(
                                text = "${stringResource(R.string.version)} ${BuildConfig.VERSION_NAME}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                            )
                        }

                        Column(
                            modifier = Modifier.weight(1.2f),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                )
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text(
                                        text = stringResource(R.string.how_to_play_title),
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = stringResource(R.string.how_to_play_content),
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(20.dp))

                            Text(
                                text = stringResource(R.string.goal_title),
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = stringResource(R.string.goal_desc),
                                textAlign = TextAlign.Center,
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .widthIn(max = 560.dp)
                            .fillMaxSize()
                            .verticalScroll(scrollState)
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Tarjeta de soporte, valoración y contacto con el desarrollador
                        TarjetaContactoYValoracion(
                            onValorar = { AccionesExternas.abrirValoracionApp(context) },
                            onBuscarActualizaciones = { AccionesExternas.buscarActualizaciones(context) },
                            onContactar = {
                                AccionesExternas.contactarDesarrollador(
                                    context = context,
                                    asunto = asuntoCorreo,
                                    onEmailCopiado = {
                                        scope.launch {
                                            snackbarHostState.showSnackbar(mensajeEmailCopiado)
                                        }
                                    }
                                )
                            },
                            onAbrirSitio = {
                                AccionesExternas.abrirUrl(context, AccionesExternas.URL_DESARROLLADOR)
                            }
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        // Sección Cómo Jugar
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.how_to_play_title),
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = stringResource(R.string.how_to_play_content),
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        // Sección Objetivo
                        Text(
                            text = stringResource(R.string.goal_title),
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = stringResource(R.string.goal_desc),
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.bodyLarge
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        // Ficha Gigante ZzzZ estilizada con el modo visual activo
                        com.buenhijogames.zzzz.presentacion.pantalla.componentes.RenderizadorFicha(
                            ficha = com.buenhijogames.zzzz.dominio.modelo.Ficha(id = 999L, valor = 475254),
                            etiqueta = "ZzzZ",
                            modoVisual = modoVisual,
                            esOscuro = esOscuro,
                            tamanoFuente = 32.sp,
                            modifier = Modifier.size(144.dp)
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        // Versión automática
                        Text(
                            text = "${stringResource(R.string.version)} ${BuildConfig.VERSION_NAME}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                        )

                        Spacer(modifier = Modifier.height(24.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun TarjetaContactoYValoracion(
    onValorar: () -> Unit,
    onBuscarActualizaciones: () -> Unit,
    onContactar: () -> Unit,
    onAbrirSitio: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "${stringResource(R.string.developed_by)} buenhijoGames",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            // Botón Valorar App en Google Play
            Button(
                onClick = onValorar,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.rate_app_button),
                    fontWeight = FontWeight.Bold
                )
            }

            // Botón Contactar Desarrollador
            FilledTonalButton(
                onClick = onContactar,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Email,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.contact_developer_button),
                    fontWeight = FontWeight.SemiBold
                )
            }

            // Botón Buscar actualizaciones
            OutlinedButton(
                onClick = onBuscarActualizaciones,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.SystemUpdate,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.check_updates_button),
                    fontWeight = FontWeight.Medium
                )
            }

            // Botón Sitio del Desarrollador
            OutlinedButton(
                onClick = onAbrirSitio,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Store,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = stringResource(R.string.developer_site))
            }

            Text(
                text = AccionesExternas.EMAIL_DESARROLLADOR,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f)
            )
        }
    }
}
