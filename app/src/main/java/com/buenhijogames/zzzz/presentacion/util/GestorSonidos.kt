package com.buenhijogames.zzzz.presentacion.util

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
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
    fun reproducirDeslizamiento() {
        reproducirSecuencia(
            listOf(Nota(frecuenciaHz = 260.0, duracionMs = 38, volumen = 0.14))
        )
    }

    /**
     * Tono musical tipo marimba cuya altura sube según el valor de la ficha fusionada.
     */
    fun reproducirFusion(valorMaximoFusionado: Int) {
        val indice = (valorMaximoFusionado - 1).coerceAtLeast(0) % ESCALA_PENTATONICA.size
        val freq = ESCALA_PENTATONICA[indice]
        reproducirSecuencia(
            listOf(Nota(frecuenciaHz = freq, duracionMs = 95, volumen = 0.28, armonico = 0.22))
        )
    }

    /**
     * Destello breve de 2 notas para celebraciones menores (primera Z en posición: Z, AZ, ZA...).
     */
    fun reproducirCelebracionMenor() {
        reproducirSecuencia(
            listOf(
                Nota(783.99, 75, 0.24, armonico = 0.2),  // G5
                Nota(1046.50, 140, 0.26, armonico = 0.22) // C6
            )
        )
    }

    /**
     * Fanfarria ascendente cuya riqueza crece según [nivelIntensidad] (AA < AAA < AAAA < ZzzZ).
     */
    fun reproducirCelebracion(nivelIntensidad: Int = 1) {
        val notas = when {
            nivelIntensidad <= 1 -> listOf(
                Nota(523.25, 85, 0.26, armonico = 0.2),  // C5
                Nota(659.25, 85, 0.28, armonico = 0.2),  // E5
                Nota(783.99, 95, 0.30, armonico = 0.22), // G5
                Nota(1046.50, 200, 0.32, armonico = 0.25) // C6
            )
            nivelIntensidad == 2 -> listOf(
                Nota(523.25, 75, 0.26, armonico = 0.2),  // C5
                Nota(659.25, 75, 0.28, armonico = 0.2),  // E5
                Nota(783.99, 80, 0.30, armonico = 0.22), // G5
                Nota(1046.50, 90, 0.31, armonico = 0.24), // C6
                Nota(1318.51, 240, 0.34, armonico = 0.26) // E6
            )
            else -> listOf(
                Nota(523.25, 70, 0.26, armonico = 0.2),   // C5
                Nota(659.25, 70, 0.28, armonico = 0.2),   // E5
                Nota(783.99, 75, 0.30, armonico = 0.22),  // G5
                Nota(1046.50, 80, 0.32, armonico = 0.24), // C6
                Nota(1318.51, 90, 0.33, armonico = 0.25), // E6
                Nota(1567.98, 280, 0.36, armonico = 0.28) // G6
            )
        }
        reproducirSecuencia(notas)
    }

    /**
     * Tono descendente corto al deshacer un movimiento.
     */
    fun reproducirDeshacer() {
        reproducirSecuencia(
            listOf(
                Nota(587.33, 55, 0.20),
                Nota(440.00, 75, 0.20)
            )
        )
    }

    /**
     * Acorde descendente suave al terminar la partida.
     */
    fun reproducirFinJuego() {
        reproducirSecuencia(
            listOf(
                Nota(392.00, 120, 0.24), // G4
                Nota(329.63, 120, 0.24), // E4
                Nota(261.63, 240, 0.26)  // C4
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
