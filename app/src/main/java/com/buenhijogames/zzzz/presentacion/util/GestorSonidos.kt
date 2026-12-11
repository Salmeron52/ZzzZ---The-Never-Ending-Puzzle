package com.buenhijogames.zzzz.presentacion.util

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.buenhijogames.zzzz.dominio.modelo.ModoVisual
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Sintetizador procedimental ligero de efectos de sonido (SFX) para ZzzZ.
 * No requiere archivos externos ni permisos, y genera tonos suaves con envolvente sin clics.
 */
@Singleton
class GestorSonidos @Inject constructor() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    companion object {
        private const val SAMPLE_RATE = 22050
        // Escala pentatónica mayor ascendente (Hz) para que cada fusión suene musical y agradable
        private val ESCALA_PENTATONICA = doubleArrayOf(
            523.25, // C5
            587.33, // D5
            659.25, // E5
            783.99, // G5
            880.00, // A5
            1046.50, // C6
            1174.66, // D6
            1318.51, // E6
            1567.98, // G6
            1760.00  // A6
        )
    }

    /**
     * Sonido muy suave y corto al deslizar fichas sin fusión.
     */
    fun reproducirDeslizamiento(volumenEscala: Float = 0.8f) {
        reproducirSecuencia(
            listOf(Nota(frecuenciaHz = 260.0, duracionMs = 38, volumen = 0.14 * volumenEscala))
        )
    }

    /**
     * Tono musical adaptado al [modoVisual] cuya altura sube según el valor de la ficha fusionada.
     */
    fun reproducirFusion(
        valorMaximoFusionado: Int,
        modoVisual: ModoVisual = ModoVisual.Clasico,
        volumenEscala: Float = 0.8f
    ) {
        val indice = (valorMaximoFusionado - 1).coerceAtLeast(0) % ESCALA_PENTATONICA.size
        val freq = ESCALA_PENTATONICA[indice]
        val v = volumenEscala.coerceIn(0f, 1f).toDouble()
        if (v <= 0.01) return

        val notas = when (modoVisual) {
            // Efecto burbuja / gota ascendente
            ModoVisual.Burbuja, ModoVisual.Oceano -> listOf(
                Nota(freq * 0.82, 42, 0.24 * v, armonico = 0.08),
                Nota(freq * 1.12, 65, 0.26 * v, armonico = 0.05)
            )
            // Efecto 8-bit chiptune
            ModoVisual.Retro, ModoVisual.Terminal -> listOf(
                Nota(freq, 75, 0.24 * v, armonico = 0.45)
            )
            // Campanilla mágica brillante
            ModoVisual.Fantasia, ModoVisual.Cristal, ModoVisual.Galaxia, ModoVisual.Vitral -> listOf(
                Nota(freq * 1.25, 110, 0.26 * v, armonico = 0.32)
            )
            // Sonido metálico cálido
            ModoVisual.Steampunk, ModoVisual.Dorado -> listOf(
                Nota(freq * 0.92, 90, 0.26 * v, armonico = 0.38)
            )
            // Pulso holográfico futurista
            ModoVisual.CienciaFiccion, ModoVisual.Neon -> listOf(
                Nota(freq, 45, 0.24 * v, armonico = 0.30),
                Nota(freq * 1.5, 55, 0.20 * v, armonico = 0.20)
            )
            else -> listOf(
                Nota(freq, 95, 0.28 * v, armonico = 0.22)
            )
        }
        reproducirSecuencia(notas)
    }

    /**
     * Reproduce una nota de una melodía real con un instrumento/timbre distinto
     * según el [modoVisual] activo (Burbuja=gota/marimba, Retro=8-bit, Fantasía=celesta, etc.).
     */
    fun reproducirNotaMelodia(
        nota: NotaMelodia,
        esFusion: Boolean,
        modoVisual: ModoVisual,
        volumenEscala: Float = 0.8f
    ) {
        val v = volumenEscala.coerceIn(0f, 1f).toDouble()
        if (v <= 0.01) return

        scope.launch {
            runCatching {
                val duracion = when (modoVisual) {
                    ModoVisual.Fantasia, ModoVisual.Cristal, ModoVisual.Galaxia, ModoVisual.Vitral ->
                        (nota.duracionMs * 1.25).toInt().coerceAtMost(380)
                    ModoVisual.Dibujos, ModoVisual.Caramelo ->
                        (nota.duracionMs * 0.82).toInt().coerceAtLeast(130)
                    else -> nota.duracionMs
                }
                val numMuestras = (SAMPLE_RATE * duracion) / 1000
                if (numMuestras <= 0) return@runCatching

                val pcm = ShortArray(numMuestras)
                val ataqueMuestras = (numMuestras * 0.06).toInt().coerceAtLeast(1)
                val volBase = (if (esFusion) 0.34 else 0.28) * v
                val f0 = nota.frecuenciaHz

                for (i in 0 until numMuestras) {
                    val t = i.toDouble() / SAMPLE_RATE
                    val p = i.toDouble() / numMuestras
                    val envAtaque = if (i < ataqueMuestras) i.toDouble() / ataqueMuestras else 1.0

                    val (muestraCruda, decaimiento) = when (modoVisual) {
                        // Gota de agua / marimba acuática: ligero deslizamiento ascendente inicial
                        ModoVisual.Burbuja, ModoVisual.Oceano -> {
                            val freqInstantanea = f0 * (1.0 - 0.06 * exp(-28.0 * p))
                            val s = sin(2.0 * PI * freqInstantanea * t) +
                                0.14 * sin(2.0 * PI * freqInstantanea * 2.0 * t) * exp(-5.0 * p)
                            s to exp(-3.4 * p)
                        }
                        // Chiptune 8-bit: onda cuadrada suavizada
                        ModoVisual.Retro, ModoVisual.Terminal -> {
                            val base = sin(2.0 * PI * f0 * t)
                            val sq = if (base >= 0.0) 0.72 else -0.72
                            val mix = sq * 0.65 + base * 0.35
                            mix to exp(-4.2 * p)
                        }
                        // Celesta / Arpa cristalina: armónicos 2º y 3º brillantes, cola larga
                        ModoVisual.Fantasia, ModoVisual.Cristal, ModoVisual.Galaxia, ModoVisual.Vitral -> {
                            val s = sin(2.0 * PI * f0 * t) +
                                0.32 * sin(2.0 * PI * f0 * 2.0 * t) * exp(-2.5 * p) +
                                0.16 * sin(2.0 * PI * f0 * 3.0 * t) * exp(-4.5 * p)
                            s * 0.85 to exp(-2.4 * p)
                        }
                        // Sintetizador holográfico futurista: leve vibrato + quinta justa sutil
                        ModoVisual.CienciaFiccion, ModoVisual.Neon -> {
                            val vib = 1.0 + 0.008 * sin(2.0 * PI * 6.5 * t)
                            val s = sin(2.0 * PI * f0 * vib * t) +
                                0.22 * sin(2.0 * PI * f0 * 1.5 * t) * exp(-3.5 * p) +
                                0.18 * sin(2.0 * PI * f0 * 2.0 * t)
                            s * 0.82 to exp(-3.2 * p)
                        }
                        // Caja de música metálica / clavecín: ataque percusivo metálico brillante
                        ModoVisual.Steampunk, ModoVisual.Dorado -> {
                            val s = sin(2.0 * PI * f0 * t) +
                                0.38 * sin(2.0 * PI * f0 * 2.0 * t) * exp(-4.0 * p) +
                                0.24 * sin(2.0 * PI * f0 * 4.0 * t) * exp(-7.5 * p)
                            s * 0.78 to exp(-3.0 * p)
                        }
                        // Kalimba / Flauta cálida orgánica
                        ModoVisual.Papel, ModoVisual.Bosque, ModoVisual.Acuarela -> {
                            val s = sin(2.0 * PI * f0 * t) +
                                0.12 * sin(2.0 * PI * f0 * 3.0 * t) * exp(-6.0 * p)
                            s * 0.95 to exp(-2.9 * p)
                        }
                        // Xilófono pop alegre y saltarín
                        ModoVisual.Dibujos, ModoVisual.Caramelo -> {
                            val s = sin(2.0 * PI * f0 * t) +
                                0.26 * sin(2.0 * PI * f0 * 2.0 * t) * exp(-6.0 * p) +
                                0.14 * sin(2.0 * PI * f0 * 3.0 * t) * exp(-9.0 * p)
                            s * 0.88 to exp(-5.0 * p)
                        }
                        // Piano eléctrico suave
                        else -> {
                            val s = sin(2.0 * PI * f0 * t) +
                                0.24 * sin(2.0 * PI * f0 * 2.0 * t) * exp(-3.2 * p) +
                                0.08 * sin(2.0 * PI * f0 * 3.0 * t) * exp(-5.0 * p)
                            s * 0.88 to exp(-3.4 * p)
                        }
                    }

                    // Brillo extra suave cuando el movimiento produce una fusión
                    val extraFusion = if (esFusion) {
                        0.16 * sin(2.0 * PI * f0 * 2.0 * t) * exp(-4.0 * p)
                    } else {
                        0.0
                    }

                    val muestra = ((muestraCruda + extraFusion) * volBase * envAtaque * decaimiento)
                        .coerceIn(-1.0, 1.0)
                    pcm[i] = (muestra * Short.MAX_VALUE).toInt().toShort()
                }

                val bufferBytes = pcm.size * 2
                val minBuffer = AudioTrack.getMinBufferSize(
                    SAMPLE_RATE,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                ).coerceAtLeast(bufferBytes)

                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(SAMPLE_RATE)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(minBuffer)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                track.write(pcm, 0, pcm.size)
                track.play()
                kotlinx.coroutines.delay(duracion.toLong() + 50L)
                track.stop()
                track.release()
            }
        }
    }

    /**
     * Destello breve de 2 notas para celebraciones menores (primera Z en posición: Z, AZ, ZA...).
     */
    fun reproducirCelebracionMenor(volumenEscala: Float = 0.8f) {
        val v = volumenEscala.coerceIn(0f, 1f).toDouble()
        reproducirSecuencia(
            listOf(
                Nota(783.99, 75, 0.24 * v, armonico = 0.2),  // G5
                Nota(1046.50, 140, 0.26 * v, armonico = 0.22) // C6
            )
        )
    }

    /**
     * Fanfarria ascendente cuya riqueza crece según [nivelIntensidad] (AA < AAA < AAAA < ZzzZ).
     */
    fun reproducirCelebracion(nivelIntensidad: Int = 1, volumenEscala: Float = 0.8f) {
        val v = volumenEscala.coerceIn(0f, 1f).toDouble()
        val notas = when {
            nivelIntensidad <= 1 -> listOf(
                Nota(523.25, 85, 0.26 * v, armonico = 0.2),
                Nota(659.25, 85, 0.28 * v, armonico = 0.2),
                Nota(783.99, 95, 0.30 * v, armonico = 0.22),
                Nota(1046.50, 200, 0.32 * v, armonico = 0.25)
            )
            nivelIntensidad == 2 -> listOf(
                Nota(523.25, 75, 0.26 * v, armonico = 0.2),
                Nota(659.25, 75, 0.28 * v, armonico = 0.2),
                Nota(783.99, 80, 0.30 * v, armonico = 0.22),
                Nota(1046.50, 90, 0.31 * v, armonico = 0.24),
                Nota(1318.51, 240, 0.34 * v, armonico = 0.26)
            )
            else -> listOf(
                Nota(523.25, 70, 0.26 * v, armonico = 0.2),
                Nota(659.25, 70, 0.28 * v, armonico = 0.2),
                Nota(783.99, 75, 0.30 * v, armonico = 0.22),
                Nota(1046.50, 80, 0.32 * v, armonico = 0.24),
                Nota(1318.51, 90, 0.33 * v, armonico = 0.25),
                Nota(1567.98, 280, 0.36 * v, armonico = 0.28)
            )
        }
        reproducirSecuencia(notas)
    }

    /**
     * Tono descendente corto al deshacer un movimiento.
     */
    fun reproducirDeshacer(volumenEscala: Float = 0.8f) {
        val v = volumenEscala.coerceIn(0f, 1f).toDouble()
        reproducirSecuencia(
            listOf(
                Nota(587.33, 55, 0.20 * v),
                Nota(440.00, 75, 0.20 * v)
            )
        )
    }

    /**
     * Acorde descendente suave al terminar la partida.
     */
    fun reproducirFinJuego(volumenEscala: Float = 0.8f) {
        val v = volumenEscala.coerceIn(0f, 1f).toDouble()
        reproducirSecuencia(
            listOf(
                Nota(392.00, 120, 0.24 * v), // G4
                Nota(329.63, 120, 0.24 * v), // E4
                Nota(261.63, 240, 0.26 * v)  // C4
            )
        )
    }

    private data class Nota(
        val frecuenciaHz: Double,
        val duracionMs: Int,
        val volumen: Double,
        val armonico: Double = 0.1
    )

    private fun reproducirSecuencia(notas: List<Nota>) {
        scope.launch {
            runCatching {
                val totalMuestras = notas.sumOf { (SAMPLE_RATE * it.duracionMs) / 1000 }
                if (totalMuestras <= 0) return@runCatching

                val pcm = ShortArray(totalMuestras)
                var offset = 0
                for (nota in notas) {
                    val numMuestras = (SAMPLE_RATE * nota.duracionMs) / 1000
                    val ataqueMuestras = (numMuestras * 0.08).toInt().coerceAtLeast(1)
                    for (i in 0 until numMuestras) {
                        val t = i.toDouble() / SAMPLE_RATE
                        val progreso = i.toDouble() / numMuestras
                        // Envolvente suave (ataque rápido + decaimiento exponencial natural)
                        val envAtaque = if (i < ataqueMuestras) i.toDouble() / ataqueMuestras else 1.0
                        val envDecaimiento = exp(-3.8 * progreso)
                        val envolvente = envAtaque * envDecaimiento

                        val ondaBase = sin(2.0 * PI * nota.frecuenciaHz * t)
                        val ondaArmonico = sin(2.0 * PI * (nota.frecuenciaHz * 2.0) * t) * nota.armonico
                        val muestra = ((ondaBase + ondaArmonico) * nota.volumen * envolvente)
                            .coerceIn(-1.0, 1.0)
                        pcm[offset + i] = (muestra * Short.MAX_VALUE).toInt().toShort()
                    }
                    offset += numMuestras
                }

                val bufferBytes = pcm.size * 2
                val minBuffer = AudioTrack.getMinBufferSize(
                    SAMPLE_RATE,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                ).coerceAtLeast(bufferBytes)

                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(SAMPLE_RATE)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(minBuffer)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                track.write(pcm, 0, pcm.size)
                track.play()
                val duracionTotalMs = notas.sumOf { it.duracionMs }.toLong()
                kotlinx.coroutines.delay(duracionTotalMs + 60L)
                track.stop()
                track.release()
            }
        }
    }
}
