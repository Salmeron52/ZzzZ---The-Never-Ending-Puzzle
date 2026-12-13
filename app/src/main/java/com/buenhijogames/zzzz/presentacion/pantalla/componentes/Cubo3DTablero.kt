package com.buenhijogames.zzzz.presentacion.pantalla.componentes

import android.graphics.Canvas as AndroidCanvas
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.buenhijogames.zzzz.R
import com.buenhijogames.zzzz.dominio.caso_uso.ConversorLetras
import com.buenhijogames.zzzz.dominio.modelo.Ficha
import com.buenhijogames.zzzz.dominio.modelo.ModoVisual
import com.buenhijogames.zzzz.ui.theme.obtenerColorFicha
import com.buenhijogames.zzzz.ui.theme.obtenerColorTextoFicha
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.NumberFormat
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Motivo por el cual la zona de juego se transforma temporalmente en un cubo 3D.
 */
enum class MotivoCubo3D {
    MANUAL,
    HITO,
    MELODIA
}

/**
 * Envuelve el tablero de juego para ejecutar una transición de cara de cubo 3D (90°)
 * cuando cambia el tema visual, el tamaño del tablero o se inicia una partida nueva.
 */
@Composable
fun Cubo3DTransicionTablero(
    claveTransicion: Any,
    habilitado: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val rotacionY = remember { Animatable(0f) }
    val escala = remember { Animatable(1f) }
    var primeraVez by remember { mutableStateOf(true) }

    LaunchedEffect(claveTransicion, habilitado) {
        if (primeraVez) {
            primeraVez = false
            return@LaunchedEffect
        }
        if (!habilitado) {
            rotacionY.snapTo(0f)
            escala.snapTo(1f)
            return@LaunchedEffect
        }
        rotacionY.snapTo(-82f)
        escala.snapTo(0.84f)
        launch {
            rotacionY.animateTo(
                targetValue = 0f,
                animationSpec = spring(
                    dampingRatio = 0.62f,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        }
        launch {
            escala.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing)
            )
        }
    }

    Box(
        modifier = modifier.graphicsLayer {
            this.rotationY = rotacionY.value
            this.scaleX = escala.value
            this.scaleY = escala.value
            cameraDistance = 14f * density
        }
    ) {
        content()
    }
}

/**
 * Controles compactos temáticos para alternar la Vista 3D (perspectiva + física + relieve)
 * y transformar manualmente la zona de juego en el Cubo 3D interactivo.
 */
@Composable
fun Controles3DCompactos(
    vista3DActiva: Boolean,
    modoVisual: ModoVisual,
    esOscuro: Boolean,
    onAlternarVista3D: () -> Unit,
    onAbrirCubo3D: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = obtenerEstiloVisualApp(modoVisual, esOscuro)
    val forma = RoundedCornerShape(tokens.radioEsquina.coerceAtMost(14.dp))
    val fondoActivo = tokens.colorAcento.copy(alpha = if (esOscuro) 0.24f else 0.16f)
    val fondoInactivo = tokens.colorTarjeta.copy(alpha = if (esOscuro) 0.72f else 0.85f)
    val bordeActivo = tokens.colorAcento.copy(alpha = 0.85f)
    val bordeInactivo = tokens.colorBorde.copy(alpha = 0.45f)

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Chip interruptor 3D / 2D
        Row(
            modifier = Modifier
                .clip(forma)
                .background(if (vista3DActiva) fondoActivo else fondoInactivo)
                .border(1.dp, if (vista3DActiva) bordeActivo else bordeInactivo, forma)
                .clickable(onClick = onAlternarVista3D)
                .padding(horizontal = 9.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = if (vista3DActiva) "3D" else "2D",
                color = if (vista3DActiva) tokens.colorAcento else tokens.colorTextoSecundario,
                fontFamily = tokens.fontFamily,
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.4.sp
            )
        }

        // Botón para transformar el tablero en Cubo 3D en cualquier momento
        Box(
            modifier = Modifier
                .clip(forma)
                .background(fondoInactivo)
                .border(1.dp, bordeInactivo, forma)
                .clickable(onClick = onAbrirCubo3D)
                .padding(horizontal = 8.dp, vertical = 5.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.ViewInAr,
                contentDescription = stringResource(R.string.cube_3d_open_desc),
                tint = tokens.colorAcento,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

/**
 * Overlay espectacular que transforma temporalmente la zona de juego en un Cubo 3D real
 * de 6 caras proyectadas en perspectiva (con el tablero vivo en la cara frontal, mejor ficha,
 * puntuación/récord, melodía descubierta, emblema ZzzZ y tema visual).
 *
 * - Si [autoCerrar] es true (hito o melodía), hace un giro triunfal automático de ~3.3 s y
 *   vuelve al juego suavemente, salvo que el usuario lo toque para girarlo manualmente en 360°.
 */
@Composable
fun Cubo3DEspectaculoOverlay(
    visible: Boolean,
    motivo: MotivoCubo3D,
    autoCerrar: Boolean,
    tablero: List<List<Ficha?>>,
    conversorLetras: ConversorLetras,
    puntuacion: Long,
    record: Long,
    esNuevoRecord: Boolean,
    fichaMaximaEtiqueta: String,
    tamanoTablero: Int,
    tituloMelodiaVisible: String?,
    totalDescubiertas: Int,
    totalCatalogo: Int,
    modoVisual: ModoVisual,
    esOscuro: Boolean,
    onCerrar: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(220)) + scaleIn(initialScale = 0.78f, animationSpec = spring(dampingRatio = 0.7f)),
        exit = fadeOut(tween(220)) + scaleOut(targetScale = 0.82f, animationSpec = tween(220)),
        modifier = modifier.zIndex(35f)
    ) {
        val tokens = obtenerEstiloVisualApp(modoVisual, esOscuro)
        val colorFondoTablero = obtenerColorFondoTablero(modoVisual, esOscuro)
        val numeroFormateado = remember(puntuacion) { NumberFormat.getNumberInstance().format(puntuacion) }
        val recordFormateado = remember(record) { NumberFormat.getNumberInstance().format(record) }

        val etiquetaMotivo = when (motivo) {
            MotivoCubo3D.HITO -> stringResource(R.string.cube_3d_banner_milestone)
            MotivoCubo3D.MELODIA -> stringResource(R.string.cube_3d_banner_melody)
            MotivoCubo3D.MANUAL -> stringResource(R.string.cube_3d_banner_manual)
        }
        val etiquetaPuntos = stringResource(R.string.score_label)
        val etiquetaRecord = stringResource(R.string.high_score_label)
        val etiquetaMejorFicha = stringResource(R.string.best_tile_label)
        val etiquetaMelodiaOculta = stringResource(R.string.cube_3d_mystery_melody)
        val pistaArrastre = stringResource(R.string.cube_3d_drag_hint)
        val textoVolver = stringResource(R.string.cube_3d_close)

        // Rotación libre controlada por arrastre o giro automático
        var rotacionX by remember { mutableFloatStateOf(-18f) }
        var rotacionY by remember { mutableFloatStateOf(-22f) }
        var interactuadoPorUsuario by remember { mutableStateOf(false) }

        // Animación continua de giro suave mientras el usuario no lo esté arrastrando
        LaunchedEffect(visible, motivo) {
            rotacionX = -18f
            rotacionY = -22f
            interactuadoPorUsuario = false
            val tiempoInicio = System.currentTimeMillis()
            val velocidadBase = if (autoCerrar) 2.2f else 0.75f
            while (true) {
                if (!interactuadoPorUsuario) {
                    rotacionY = (rotacionY + velocidadBase) % 360f
                    val t = (System.currentTimeMillis() - tiempoInicio) / 1000f
                    rotacionX = -18f + sin(t * 1.4f) * 9f
                    if (autoCerrar && (System.currentTimeMillis() - tiempoInicio) >= 3400L) {
                        onCerrar()
                        break
                    }
                }
                delay(16L)
            }
        }

        // Pulso orbital sutil para halo y partículas
        val transicionInfinita = rememberInfiniteTransition(label = "haloCubo3D")
        val faseOrbita by transicionInfinita.animateFloat(
            initialValue = 0f,
            targetValue = (2.0 * PI).toFloat(),
            animationSpec = infiniteRepeatable(tween(4200, easing = LinearEasing)),
            label = "faseOrbita3D"
        )

        val backdrop = if (esOscuro) {
            Color(0xD9050811)
        } else {
            Color(0xCC0E1422)
        }

        // Color de texto con contraste garantizado sobre el botón de acento
        val colorTextoBotonVolver = CalculadorContraste.obtenerColorTextoParaGradiente(
            listOf(tokens.colorBotonDestacado)
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(backdrop)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onCerrar
                ),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 420.dp)
                    .padding(horizontal = 20.dp, vertical = 16.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {} // Absorbe clics internos
                    ),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Cabecera luminosa del motivo con fondo sólido de alto contraste
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color(0xE60D1524))
                        .border(1.2.dp, tokens.colorAcento.copy(alpha = 0.85f), RoundedCornerShape(20.dp))
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = etiquetaMotivo,
                        color = Color.White,
                        fontFamily = tokens.fontFamily,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.6.sp
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Escenario del Cubo 3D interactivo
                Box(
                    modifier = Modifier
                        .size(290.dp)
                        .aspectRatio(1f)
                        .pointerInput(Unit) {
                            detectDragGestures { change, dragAmount ->
                                change.consume()
                                interactuadoPorUsuario = true
                                rotacionY = (rotacionY + dragAmount.x * 0.55f) % 360f
                                rotacionX = (rotacionX - dragAmount.y * 0.55f).coerceIn(-75f, 75f)
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val cx = size.width / 2f
                        val cy = size.height / 2f
                        val radioHalo = min(size.width, size.height) * 0.48f

                        // Halo atmosférico detrás del cubo
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    tokens.colorAcento.copy(alpha = 0.34f),
                                    tokens.colorAcento.copy(alpha = 0.08f),
                                    Color.Transparent
                                ),
                                center = androidx.compose.ui.geometry.Offset(cx, cy),
                                radius = radioHalo
                            ),
                            radius = radioHalo,
                            center = androidx.compose.ui.geometry.Offset(cx, cy)
                        )

                        // Partículas orbitales en 3D
                        for (i in 0 until 8) {
                            val ang = faseOrbita + i * (PI.toFloat() / 4f)
                            val px = cx + cos(ang) * radioHalo * 0.86f
                            val py = cy + sin(ang * 1.5f) * radioHalo * 0.36f
                            val alphaPart = (0.35f + 0.45f * ((sin(ang) + 1f) * 0.5f)).coerceIn(0.15f, 0.85f)
                            drawCircle(
                                color = tokens.colorAcento.copy(alpha = alphaPart),
                                radius = 3.2.dp.toPx(),
                                center = androidx.compose.ui.geometry.Offset(px, py)
                            )
                        }

                        // Motor de Cubo 3D en perspectiva con Matrix.setPolyToPoly
                        drawIntoCanvas { canvas ->
                            dibujarCubo3DEnCanvas(
                                canvas = canvas.nativeCanvas,
                                cx = cx,
                                cy = cy,
                                tamanoCubo = min(size.width, size.height) * 0.52f,
                                rotXDeg = rotacionX,
                                rotYDeg = rotacionY,
                                tablero = tablero,
                                conversorLetras = conversorLetras,
                                colorFondoTablero = colorFondoTablero,
                                colorAcento = tokens.colorAcento,
                                colorTarjeta = tokens.colorTarjeta,
                                esOscuro = esOscuro,
                                fichaMaximaEtiqueta = fichaMaximaEtiqueta,
                                tamanoTablero = tamanoTablero,
                                puntuacionTexto = numeroFormateado,
                                recordTexto = recordFormateado,
                                esNuevoRecord = esNuevoRecord,
                                etiquetaPuntos = etiquetaPuntos,
                                etiquetaRecord = etiquetaRecord,
                                etiquetaMejorFicha = etiquetaMejorFicha,
                                tituloMelodia = tituloMelodiaVisible ?: etiquetaMelodiaOculta,
                                progresoMusica = "♪ $totalDescubiertas / $totalCatalogo",
                                nombreModo = modoVisual.id.replaceFirstChar { it.uppercase() }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = pistaArrastre,
                    color = Color.White.copy(alpha = 0.78f),
                    fontFamily = tokens.fontFamily,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Botón limpio de alto contraste para volver al juego
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(24.dp))
                        .background(tokens.colorBotonDestacado)
                        .border(1.2.dp, Color.White.copy(alpha = 0.3f), RoundedCornerShape(24.dp))
                        .clickable(onClick = onCerrar)
                        .padding(horizontal = 22.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = null,
                        tint = colorTextoBotonVolver,
                        modifier = Modifier.size(17.dp)
                    )
                    Text(
                        text = textoVolver,
                        color = colorTextoBotonVolver,
                        fontFamily = tokens.fontFamily,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
    }
}

private data class Punto3D(val x: Float, val y: Float, val z: Float)
private data class Punto2D(val x: Float, val y: Float)

private data class CaraProyectada(
    val indice: Int,
    val puntos: List<Punto2D>,
    val profundidadMedia: Float,
    val intensidadLuz: Float
)

/**
 * Proyecta los 8 vértices de un cubo 3D en perspectiva, aplica back-face culling y Z-sorting,
 * y renderiza cada cara visible usando [Matrix.setPolyToPoly] sobre [AndroidCanvas].
 */
private fun dibujarCubo3DEnCanvas(
    canvas: AndroidCanvas,
    cx: Float,
    cy: Float,
    tamanoCubo: Float,
    rotXDeg: Float,
    rotYDeg: Float,
    tablero: List<List<Ficha?>>,
    conversorLetras: ConversorLetras,
    colorFondoTablero: Color,
    colorAcento: Color,
    colorTarjeta: Color,
    esOscuro: Boolean,
    fichaMaximaEtiqueta: String,
    tamanoTablero: Int,
    puntuacionTexto: String,
    recordTexto: String,
    esNuevoRecord: Boolean,
    etiquetaPuntos: String,
    etiquetaRecord: String,
    etiquetaMejorFicha: String,
    tituloMelodia: String,
    progresoMusica: String,
    nombreModo: String
) {
    val h = tamanoCubo / 2f
    val rx = Math.toRadians(rotXDeg.toDouble()).toFloat()
    val ry = Math.toRadians(rotYDeg.toDouble()).toFloat()
    val cosX = cos(rx)
    val sinX = sin(rx)
    val cosY = cos(ry)
    val sinY = sin(ry)

    // 8 vértices del cubo centrado en el origen
    val verticesBase = arrayOf(
        Punto3D(-h, -h,  h), // 0: frente sup-izq
        Punto3D( h, -h,  h), // 1: frente sup-der
        Punto3D( h,  h,  h), // 2: frente inf-der
        Punto3D(-h,  h,  h), // 3: frente inf-izq
        Punto3D(-h, -h, -h), // 4: atrás sup-izq
        Punto3D( h, -h, -h), // 5: atrás sup-der
        Punto3D( h,  h, -h), // 6: atrás inf-der
        Punto3D(-h,  h, -h)  // 7: atrás inf-izq
    )

    val distanciaCamara = tamanoCubo * 2.9f
    val rotados = verticesBase.map { v ->
        // Rotación alrededor de Y, luego X
        val x1 = v.x * cosY + v.z * sinY
        val z1 = -v.x * sinY + v.z * cosY
        val y2 = v.y * cosX - z1 * sinX
        val z2 = v.y * sinX + z1 * cosX
        Punto3D(x1, y2, z2)
    }

    val proyectados = rotados.map { v ->
        val factor = distanciaCamara / (distanciaCamara - v.z)
        Punto2D(cx + v.x * factor, cy + v.y * factor)
    }

    // 6 caras con orden horario mirando desde fuera (TL, TR, BR, BL)
    val definicionCaras = arrayOf(
        intArrayOf(0, 1, 2, 3), // 0: Frontal (Tablero vivo)
        intArrayOf(1, 5, 6, 2), // 1: Derecha (Mejor Ficha / Hito)
        intArrayOf(5, 4, 7, 6), // 2: Trasera (Puntuación y Récord)
        intArrayOf(4, 0, 3, 7), // 3: Izquierda (Melodía y colección)
        intArrayOf(4, 5, 1, 0), // 4: Superior (Emblema ZzzZ)
        intArrayOf(3, 2, 6, 7)  // 5: Inferior (Tema visual)
    )

    val carasVisibles = mutableListOf<CaraProyectada>()
    definicionCaras.forEachIndexed { idx, vIdx ->
        val p0 = proyectados[vIdx[0]]
        val p1 = proyectados[vIdx[1]]
        val p2 = proyectados[vIdx[2]]
        val p3 = proyectados[vIdx[3]]

        // Producto vectorial 2D (en coordenadas pantalla Y hacia abajo, cara frontal > 0)
        val cross = (p1.x - p0.x) * (p2.y - p0.y) - (p1.y - p0.y) * (p2.x - p0.x)
        if (cross > 0f) {
            val zMedia = (rotados[vIdx[0]].z + rotados[vIdx[1]].z + rotados[vIdx[2]].z + rotados[vIdx[3]].z) / 4f
            // Normal aproximada para iluminación direccional suave
            val intensidad = ((zMedia / h + 1f) * 0.5f).coerceIn(0.25f, 1f)
            carasVisibles.add(
                CaraProyectada(
                    indice = idx,
                    puntos = listOf(p0, p1, p2, p3),
                    profundidadMedia = zMedia,
                    intensidadLuz = intensidad
                )
            )
        }
    }

    // Painter's algorithm: dibujar primero las caras más lejanas
    carasVisibles.sortBy { it.profundidadMedia }

    val ladoLogico = 300f
    val srcCoords = floatArrayOf(
        0f, 0f,
        ladoLogico, 0f,
        ladoLogico, ladoLogico,
        0f, ladoLogico
    )
    val matrix = Matrix()
    val paintBorde = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 3f
        color = colorAcento.copy(alpha = 0.85f).toArgb()
    }
    val paintSombraCara = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }

    carasVisibles.forEach { cara ->
        val dstCoords = floatArrayOf(
            cara.puntos[0].x, cara.puntos[0].y,
            cara.puntos[1].x, cara.puntos[1].y,
            cara.puntos[2].x, cara.puntos[2].y,
            cara.puntos[3].x, cara.puntos[3].y
        )
        if (!matrix.setPolyToPoly(srcCoords, 0, dstCoords, 0, 4)) return@forEach

        canvas.save()
        canvas.concat(matrix)

        when (cara.indice) {
            0 -> dibujarCaraTablero(canvas, ladoLogico, tablero, conversorLetras, colorFondoTablero, colorAcento, esOscuro)
            1 -> dibujarCaraMejorFicha(canvas, ladoLogico, fichaMaximaEtiqueta, tamanoTablero, etiquetaMejorFicha, colorTarjeta, colorAcento, esOscuro)
            2 -> dibujarCaraPuntuacion(canvas, ladoLogico, puntuacionTexto, recordTexto, esNuevoRecord, etiquetaPuntos, etiquetaRecord, colorTarjeta, colorAcento, esOscuro)
            3 -> dibujarCaraMelodia(canvas, ladoLogico, tituloMelodia, progresoMusica, colorTarjeta, colorAcento, esOscuro)
            4 -> dibujarCaraEmblema(canvas, ladoLogico, colorTarjeta, colorAcento, esOscuro)
            else -> dibujarCaraTema(canvas, ladoLogico, nombreModo, colorTarjeta, colorAcento, esOscuro)
        }

        // Sombreado direccional suave según ángulo de la cara respecto a la cámara
        val oscurecimiento = ((1f - cara.intensidadLuz) * 0.42f).coerceIn(0f, 0.42f)
        if (oscurecimiento > 0.01f) {
            paintSombraCara.color = Color.Black.copy(alpha = oscurecimiento).toArgb()
            canvas.drawRect(0f, 0f, ladoLogico, ladoLogico, paintSombraCara)
        }

        canvas.restore()

        // Arista brillante del cubo 3D
        val path = Path().apply {
            moveTo(cara.puntos[0].x, cara.puntos[0].y)
            lineTo(cara.puntos[1].x, cara.puntos[1].y)
            lineTo(cara.puntos[2].x, cara.puntos[2].y)
            lineTo(cara.puntos[3].x, cara.puntos[3].y)
            close()
        }
        canvas.drawPath(path, paintBorde)
    }
}

private fun dibujarFondoBaseCara(
    canvas: AndroidCanvas,
    lado: Float,
    colorBase: Color,
    colorAcento: Color,
    esOscuro: Boolean
) {
    // Asegurar caras 100% opacas aunque el tema use tarjetas translúcidas (Burbuja, Cristal...)
    val baseSolida = lerp(
        if (esOscuro) Color(0xFF0F1726) else Color(0xFFF6F8FC),
        colorBase.copy(alpha = 1f),
        colorBase.alpha.coerceIn(0.45f, 1f)
    )
    val fondoFinal = lerp(baseSolida, colorAcento.copy(alpha = 1f), if (esOscuro) 0.14f else 0.08f)
    val paintFondo = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = fondoFinal.toArgb()
    }
    canvas.drawRect(0f, 0f, lado, lado, paintFondo)

    val paintMarco = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 6f
        color = colorAcento.copy(alpha = 0.55f).toArgb()
    }
    canvas.drawRoundRect(RectF(12f, 12f, lado - 12f, lado - 12f), 22f, 22f, paintMarco)
}

private fun dibujarCaraTablero(
    canvas: AndroidCanvas,
    lado: Float,
    tablero: List<List<Ficha?>>,
    conversorLetras: ConversorLetras,
    colorFondoTablero: Color,
    colorAcento: Color,
    esOscuro: Boolean
) {
    val fondoTableroOpaco = lerp(
        if (esOscuro) Color(0xFF0E1420) else Color(0xFFEEF2F8),
        colorFondoTablero.copy(alpha = 1f),
        colorFondoTablero.alpha.coerceIn(0.55f, 1f)
    )
    val paintFondo = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = fondoTableroOpaco.toArgb()
    }
    canvas.drawRect(0f, 0f, lado, lado, paintFondo)

    val grid = tablero.size.coerceIn(3, 6)
    val margen = 16f
    val espacio = 8f
    val celda = (lado - margen * 2f - espacio * (grid - 1)) / grid

    val paintCeldaVacia = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = lerp(colorFondoTablero, if (esOscuro) Color.White else Color.Black, 0.14f).toArgb()
    }
    val paintFicha = Paint(Paint.ANTI_ALIAS_FLAG)
    val paintTexto = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }

    for (r in 0 until grid) {
        val fila = tablero.getOrNull(r) ?: continue
        for (c in 0 until grid) {
            val left = margen + c * (celda + espacio)
            val top = margen + r * (celda + espacio)
            val rect = RectF(left, top, left + celda, top + celda)
            val ficha = fila.getOrNull(c)

            if (ficha == null) {
                canvas.drawRoundRect(rect, 10f, 10f, paintCeldaVacia)
            } else {
                val colorF = lerp(obtenerColorFicha(ficha.valor, esOscuro), colorAcento, 0.18f)
                paintFicha.color = colorF.toArgb()
                canvas.drawRoundRect(rect, 10f, 10f, paintFicha)

                val etiqueta = conversorLetras.obtenerEtiqueta(ficha.valor)
                paintTexto.color = obtenerColorTextoFicha(ficha.valor, esOscuro).toArgb()
                paintTexto.textSize = when {
                    etiqueta.length <= 1 -> celda * 0.54f
                    etiqueta.length == 2 -> celda * 0.42f
                    else -> celda * 0.32f
                }
                val baseline = rect.centerY() - (paintTexto.descent() + paintTexto.ascent()) / 2f
                canvas.drawText(etiqueta, rect.centerX(), baseline, paintTexto)
            }
        }
    }
}

private fun dibujarCaraMejorFicha(
    canvas: AndroidCanvas,
    lado: Float,
    fichaMaximaEtiqueta: String,
    tamanoTablero: Int,
    etiquetaMejorFicha: String,
    colorTarjeta: Color,
    colorAcento: Color,
    esOscuro: Boolean
) {
    dibujarFondoBaseCara(canvas, lado, colorTarjeta, colorAcento, esOscuro)
    val colorTexto = if (esOscuro) Color.White else Color(0xFF141824)

    val paintEtiqueta = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = colorTexto.copy(alpha = 0.72f).toArgb()
        textAlign = Paint.Align.CENTER
        textSize = 24f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    canvas.drawText(etiquetaMejorFicha.uppercase(), lado / 2f, 64f, paintEtiqueta)

    val paintCirculo = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = colorAcento.copy(alpha = 0.22f).toArgb()
    }
    canvas.drawCircle(lado / 2f, lado / 2f + 4f, 76f, paintCirculo)

    val paintLetra = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = colorAcento.toArgb()
        textAlign = Paint.Align.CENTER
        textSize = when {
            fichaMaximaEtiqueta.length <= 1 -> 92f
            fichaMaximaEtiqueta.length == 2 -> 72f
            else -> 52f
        }
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    val baseline = (lado / 2f + 4f) - (paintLetra.descent() + paintLetra.ascent()) / 2f
    canvas.drawText(fichaMaximaEtiqueta, lado / 2f, baseline, paintLetra)

    val paintSub = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = colorTexto.copy(alpha = 0.8f).toArgb()
        textAlign = Paint.Align.CENTER
        textSize = 22f
    }
    canvas.drawText("${tamanoTablero}×${tamanoTablero}", lado / 2f, lado - 36f, paintSub)
}

private fun dibujarCaraPuntuacion(
    canvas: AndroidCanvas,
    lado: Float,
    puntuacionTexto: String,
    recordTexto: String,
    esNuevoRecord: Boolean,
    etiquetaPuntos: String,
    etiquetaRecord: String,
    colorTarjeta: Color,
    colorAcento: Color,
    esOscuro: Boolean
) {
    dibujarFondoBaseCara(canvas, lado, colorTarjeta, colorAcento, esOscuro)
    val colorTexto = if (esOscuro) Color.White else Color(0xFF141824)

    val paintLab = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = colorTexto.copy(alpha = 0.7f).toArgb()
        textAlign = Paint.Align.CENTER
        textSize = 22f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    val paintVal = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = colorAcento.toArgb()
        textAlign = Paint.Align.CENTER
        textSize = 46f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }

    canvas.drawText(etiquetaPuntos.uppercase(), lado / 2f, 74f, paintLab)
    canvas.drawText(puntuacionTexto, lado / 2f, 128f, paintVal)

    paintLab.color = if (esNuevoRecord) Color(0xFFFFD54F).toArgb() else colorTexto.copy(alpha = 0.7f).toArgb()
    canvas.drawText(
        if (esNuevoRecord) "★ ${etiquetaRecord.uppercase()} ★" else etiquetaRecord.uppercase(),
        lado / 2f,
        196f,
        paintLab
    )
    paintVal.color = colorTexto.toArgb()
    paintVal.textSize = 36f
    canvas.drawText(recordTexto, lado / 2f, 244f, paintVal)
}

private fun dibujarCaraMelodia(
    canvas: AndroidCanvas,
    lado: Float,
    tituloMelodia: String,
    progresoMusica: String,
    colorTarjeta: Color,
    colorAcento: Color,
    esOscuro: Boolean
) {
    dibujarFondoBaseCara(canvas, lado, colorTarjeta, colorAcento, esOscuro)
    val colorTexto = if (esOscuro) Color.White else Color(0xFF141824)

    val paintNota = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = colorAcento.toArgb()
        textAlign = Paint.Align.CENTER
        textSize = 68f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    canvas.drawText("♫", lado / 2f, 108f, paintNota)

    val paintTitulo = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = colorTexto.toArgb()
        textAlign = Paint.Align.CENTER
        textSize = 23f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    val recortado = if (tituloMelodia.length > 22) tituloMelodia.take(20) + "…" else tituloMelodia
    canvas.drawText(recortado, lado / 2f, 176f, paintTitulo)

    val paintProg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = colorAcento.toArgb()
        textAlign = Paint.Align.CENTER
        textSize = 24f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    canvas.drawText(progresoMusica, lado / 2f, 236f, paintProg)
}

private fun dibujarCaraEmblema(
    canvas: AndroidCanvas,
    lado: Float,
    colorTarjeta: Color,
    colorAcento: Color,
    esOscuro: Boolean
) {
    dibujarFondoBaseCara(canvas, lado, colorTarjeta, colorAcento, esOscuro)
    val paintLogo = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = colorAcento.toArgb()
        textAlign = Paint.Align.CENTER
        textSize = 84f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    val baseline = (lado / 2f) - (paintLogo.descent() + paintLogo.ascent()) / 2f
    canvas.drawText("ZzzZ", lado / 2f, baseline, paintLogo)
}

private fun dibujarCaraTema(
    canvas: AndroidCanvas,
    lado: Float,
    nombreModo: String,
    colorTarjeta: Color,
    colorAcento: Color,
    esOscuro: Boolean
) {
    dibujarFondoBaseCara(canvas, lado, colorTarjeta, colorAcento, esOscuro)
    val colorTexto = if (esOscuro) Color.White else Color(0xFF141824)
    val paintIcono = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = colorAcento.toArgb()
        textAlign = Paint.Align.CENTER
        textSize = 56f
    }
    canvas.drawText("◆", lado / 2f, 134f, paintIcono)

    val paintNombre = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = colorTexto.toArgb()
        textAlign = Paint.Align.CENTER
        textSize = 28f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    canvas.drawText(nombreModo, lado / 2f, 206f, paintNombre)
}
