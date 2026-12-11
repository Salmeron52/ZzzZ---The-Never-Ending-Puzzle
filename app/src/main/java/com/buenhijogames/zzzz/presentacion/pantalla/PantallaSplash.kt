package com.buenhijogames.zzzz.presentacion.pantalla

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.buenhijogames.zzzz.R
import com.buenhijogames.zzzz.presentacion.viewmodel.SplashViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random

// Colores premium para el splash
private val GoldLight = Color(0xFFFFD700)
private val CyanBright = Color(0xFF00FFFF)
private val MagentaBright = Color(0xFFFF00FF)
private val PurpleDeep = Color(0xFF9B59B6)
private val BlueElectric = Color(0xFF3498DB)

// Clase para representar una partícula/estrella
private data class Particle(
    val x: Float,
    val startY: Float,
    val size: Float,
    val speed: Float,
    val alpha: Float,
    val twinkleSpeed: Float
)

// Genera partículas aleatorias
private fun generateParticles(count: Int): List<Particle> {
    return List(count) {
        Particle(
            x = Random.nextFloat(),
            startY = Random.nextFloat(),
            size = Random.nextFloat() * 3f + 1f,
            speed = Random.nextFloat() * 0.15f + 0.05f,
            alpha = Random.nextFloat() * 0.6f + 0.2f,
            twinkleSpeed = Random.nextFloat() * 2f + 1f
        )
    }
}

@Composable
fun PantallaSplash(
    onNavegar: (String) -> Unit,
    viewModel: SplashViewModel = hiltViewModel()
) {
    // Único estado para disparar todas las animaciones a la vez (sobrevive rotaciones/plegado)
    var animationTrigger by rememberSaveable { mutableStateOf(false) }
    
    // Partículas del fondo
    val particles = remember { generateParticles(50) }
    
    // Destino precalculado
    var destino by remember { mutableStateOf<String?>(null) }
    
    val scope = rememberCoroutineScope()
    
    // Animación infinita para el gradiente del título
    val infiniteTransition = rememberInfiniteTransition(label = "gradient")
    val gradientOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "gradientShift"
    )
    
    // Animación de brillo pulsante
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.5f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow"
    )
    
    // Animación de escala pulsante para el botón
    val buttonScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "buttonPulse"
    )
    
    // Animación para el movimiento de partículas
    val particleProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(20000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "particles"
    )
    
    // Animación para el parpadeo de las estrellas
    val twinkle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "twinkle"
    )
    
    var navegacionDisparada by rememberSaveable { mutableStateOf(false) }

    fun navegarAhora() {
        val dest = destino ?: return
        if (!navegacionDisparada) {
            navegacionDisparada = true
            onNavegar(dest)
        }
    }

    LaunchedEffect(Unit) {
        delay(100)
        animationTrigger = true
        destino = viewModel.determinarDestino()
        // Auto-avance suave para no bloquear al jugador recurrente
        delay(2500)
        navegarAhora()
    }

    // --- ANIMACIONES ESCALONADAS ---
    val alphaStudio by animateFloatAsState(
        targetValue = if (animationTrigger) 1f else 0f,
        animationSpec = tween(durationMillis = 800, easing = LinearEasing),
        label = "alphaStudio"
    )
    val transYStudio by animateFloatAsState(
        targetValue = if (animationTrigger) 0f else -60f,
        animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing),
        label = "transStudio"
    )

    val alphaPresents by animateFloatAsState(
        targetValue = if (animationTrigger) 1f else 0f,
        animationSpec = tween(durationMillis = 800, delayMillis = 400, easing = LinearEasing),
        label = "alphaPresents"
    )

    val alphaTitle by animateFloatAsState(
        targetValue = if (animationTrigger) 1f else 0f,
        animationSpec = tween(durationMillis = 1000, delayMillis = 900, easing = LinearEasing),
        label = "alphaTitle"
    )
    val scaleTitleAnim by animateFloatAsState(
        targetValue = if (animationTrigger) 1f else 0.7f,
        animationSpec = tween(durationMillis = 1000, delayMillis = 900, easing = FastOutSlowInEasing),
        label = "scaleTitle"
    )

    val alphaLogo by animateFloatAsState(
        targetValue = if (animationTrigger) 1f else 0f,
        animationSpec = tween(durationMillis = 1200, delayMillis = 1300, easing = LinearEasing),
        label = "alphaLogo"
    )
    val scaleLogoAnim by animateFloatAsState(
        targetValue = if (animationTrigger) 1f else 0.85f,
        animationSpec = tween(durationMillis = 1200, delayMillis = 1300, easing = FastOutSlowInEasing),
        label = "scaleLogo"
    )

    val alphaButton by animateFloatAsState(
        targetValue = if (animationTrigger) 1f else 0f,
        animationSpec = tween(durationMillis = 800, delayMillis = 1900, easing = LinearEasing),
        label = "alphaButton"
    )
    val scaleButtonStart by animateFloatAsState(
        targetValue = if (animationTrigger) 1f else 0.5f,
        animationSpec = tween(durationMillis = 600, delayMillis = 1900, easing = FastOutSlowInEasing),
        label = "scaleButtonStart"
    )

    // Colores animados para el título
    val animatedColors = listOf(
        CyanBright,
        BlueElectric,
        PurpleDeep,
        MagentaBright,
        CyanBright
    )

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                enabled = destino != null
            ) {
                navegarAhora()
            }
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF1a1a2e),
                        Color(0xFF16213e),
                        Color(0xFF0f0f23),
                        Color.Black
                    ),
                    radius = 1200f
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        val isLandscape = maxWidth > maxHeight

        // Capa de partículas estelares
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height
            
            particles.forEach { particle ->
                val rawY = particle.startY - (particleProgress * particle.speed * 5f)
                val y = ((rawY % 1f) + 1f) % 1f
                val individualTwinkle = kotlin.math.sin(
                    (twinkle * particle.twinkleSpeed * Math.PI * 2).toFloat()
                ) * 0.3f + 0.7f
                val finalAlpha = particle.alpha * individualTwinkle
                
                drawCircle(
                    color = Color.White.copy(alpha = finalAlpha),
                    radius = particle.size,
                    center = Offset(x = particle.x * width, y = y * height)
                )
            }
        }

        if (isLandscape) {
            // ═══════════════════════════════════════════════════════════
            // DISEÑO LANDSCAPE - Logo grande izquierda, textos derecha
            // ═══════════════════════════════════════════════════════════
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                // Logo grande a la izquierda
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .graphicsLayer {
                            alpha = alphaLogo
                            scaleX = scaleLogoAnim
                            scaleY = scaleLogoAnim
                        }
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize(0.8f)
                            .alpha(glowAlpha * 0.15f)
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(CyanBright, Color.Transparent)
                                )
                            )
                    )
                    Image(
                        painter = painterResource(id = R.drawable.splash_logo),
                        contentDescription = "Logo",
                        contentScale = androidx.compose.ui.layout.ContentScale.Fit,
                        modifier = Modifier.fillMaxSize(0.9f)
                    )
                }

                Spacer(modifier = Modifier.width(32.dp))

                // Textos y botón a la derecha
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    // buenhijoGames
                    Text(
                        text = "buenhijoGames",
                        modifier = Modifier.graphicsLayer {
                            alpha = alphaStudio
                            translationY = transYStudio
                        },
                        style = TextStyle(
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Light,
                            letterSpacing = 5.sp,
                            color = Color.White.copy(alpha = 0.7f),
                            shadow = Shadow(
                                color = CyanBright.copy(alpha = 0.3f),
                                offset = Offset(0f, 0f),
                                blurRadius = 10f
                            )
                        ),
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    // presenta
                    Text(
                        text = stringResource(R.string.splash_presents_action),
                        modifier = Modifier.graphicsLayer {
                            alpha = alphaPresents
                        },
                        style = TextStyle(
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Normal,
                            letterSpacing = 3.sp,
                            color = GoldLight.copy(alpha = 0.6f)
                        ),
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Título principal
                    Text(
                        text = stringResource(R.string.splash_title_main),
                        modifier = Modifier.graphicsLayer {
                            alpha = alphaTitle
                            scaleX = scaleTitleAnim
                            scaleY = scaleTitleAnim
                        },
                        style = TextStyle(
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.sp,
                            brush = Brush.linearGradient(
                                colors = animatedColors,
                                start = Offset(gradientOffset * 500f, 0f),
                                end = Offset(gradientOffset * 500f + 400f, 100f)
                            ),
                            shadow = Shadow(
                                color = CyanBright.copy(alpha = glowAlpha * 0.6f),
                                offset = Offset(0f, 0f),
                                blurRadius = 20f
                            )
                        ),
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(32.dp))

                    // Botón
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .graphicsLayer {
                                alpha = alphaButton
                                scaleX = scaleButtonStart * buttonScale
                                scaleY = scaleButtonStart * buttonScale
                            }
                            .size(64.dp)
                            .background(
                                brush = Brush.linearGradient(
                                    colors = listOf(
                                        CyanBright.copy(alpha = 0.3f),
                                        PurpleDeep.copy(alpha = 0.3f)
                                    )
                                ),
                                shape = CircleShape
                            )
                            .border(
                                width = 2.dp,
                                brush = Brush.linearGradient(
                                    colors = listOf(
                                        CyanBright.copy(alpha = glowAlpha),
                                        MagentaBright.copy(alpha = glowAlpha)
                                    )
                                ),
                                shape = CircleShape
                            )
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                enabled = destino != null
                            ) {
                                destino?.let { dest ->
                                    scope.launch { onNavegar(dest) }
                                }
                            }
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = stringResource(R.string.play_button),
                            tint = Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            }
        } else {
            // ═══════════════════════════════════════════════════════════
            // DISEÑO PORTRAIT - Diseño vertical original
            // ═══════════════════════════════════════════════════════════
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp)
            ) {
                Spacer(modifier = Modifier.weight(0.12f))

                // buenhijoGames
                Text(
                    text = "buenhijoGames",
                    modifier = Modifier.graphicsLayer {
                        alpha = alphaStudio
                        translationY = transYStudio
                    },
                    style = TextStyle(
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Light,
                        letterSpacing = 6.sp,
                        color = Color.White.copy(alpha = 0.7f),
                        shadow = Shadow(
                            color = CyanBright.copy(alpha = 0.3f),
                            offset = Offset(0f, 0f),
                            blurRadius = 10f
                        )
                    ),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(8.dp))

                // presenta
                Text(
                    text = stringResource(R.string.splash_presents_action),
                    modifier = Modifier.graphicsLayer {
                        alpha = alphaPresents
                    },
                    style = TextStyle(
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Normal,
                        letterSpacing = 4.sp,
                        color = GoldLight.copy(alpha = 0.6f)
                    ),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Título principal
                Text(
                    text = stringResource(R.string.splash_title_main),
                    modifier = Modifier.graphicsLayer {
                        alpha = alphaTitle
                        scaleX = scaleTitleAnim
                        scaleY = scaleTitleAnim
                    },
                    style = TextStyle(
                        fontSize = 38.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 2.sp,
                        brush = Brush.linearGradient(
                            colors = animatedColors,
                            start = Offset(gradientOffset * 500f, 0f),
                            end = Offset(gradientOffset * 500f + 400f, 100f)
                        ),
                        shadow = Shadow(
                            color = CyanBright.copy(alpha = glowAlpha * 0.6f),
                            offset = Offset(0f, 0f),
                            blurRadius = 20f
                        )
                    ),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(32.dp))

                // Logo
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .weight(0.45f)
                        .fillMaxWidth()
                        .graphicsLayer {
                            alpha = alphaLogo
                            scaleX = scaleLogoAnim
                            scaleY = scaleLogoAnim
                        }
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize(0.7f)
                            .alpha(glowAlpha * 0.15f)
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(CyanBright, Color.Transparent)
                                )
                            )
                    )
                    Image(
                        painter = painterResource(id = R.drawable.splash_logo),
                        contentDescription = "Logo",
                        contentScale = androidx.compose.ui.layout.ContentScale.Fit,
                        modifier = Modifier.fillMaxSize(0.85f)
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Botón
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .graphicsLayer {
                            alpha = alphaButton
                            scaleX = scaleButtonStart * buttonScale
                            scaleY = scaleButtonStart * buttonScale
                        }
                        .size(72.dp)
                        .background(
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    CyanBright.copy(alpha = 0.3f),
                                    PurpleDeep.copy(alpha = 0.3f)
                                )
                            ),
                            shape = CircleShape
                        )
                        .border(
                            width = 2.dp,
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    CyanBright.copy(alpha = glowAlpha),
                                    MagentaBright.copy(alpha = glowAlpha)
                                )
                            ),
                            shape = CircleShape
                        )
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            enabled = destino != null
                        ) {
                            destino?.let { dest ->
                                scope.launch { onNavegar(dest) }
                            }
                        }
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = stringResource(R.string.play_button),
                        tint = Color.White,
                        modifier = Modifier.size(32.dp)
                    )
                }

                Spacer(modifier = Modifier.weight(0.08f))
            }
        }
    }
}



