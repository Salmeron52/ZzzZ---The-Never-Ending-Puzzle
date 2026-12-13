package com.buenhijogames.zzzz.presentacion.util

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import androidx.annotation.StringRes
import com.buenhijogames.zzzz.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Melodías ambientales relajantes disponibles.
 */
enum class MelodiaRelajante(
    val id: String,
    @StringRes val nombreRes: Int,
    val notasHz: DoubleArray,
    val duracionNotaMs: Int,
    val armonico: Double
) {
    NOCHE_ZEN(
        id = "noche_zen",
        nombreRes = R.string.melody_zen_night,
        notasHz = doubleArrayOf(261.63, 329.63, 392.00, 440.00, 392.00, 329.63, 293.66, 392.00),
        duracionNotaMs = 950,
        armonico = 0.16
    ),
    BRISA_MARINA(
        id = "brisa_marina",
        nombreRes = R.string.melody_sea_breeze,
        notasHz = doubleArrayOf(220.00, 261.63, 329.63, 392.00, 329.63, 261.63, 246.94, 329.63),
        duracionNotaMs = 1150,
        armonico = 0.12
    ),
    LLUVIA_ESTRELLAS(
        id = "lluvia_estrellas",
        nombreRes = R.string.melody_starlight,
        notasHz = doubleArrayOf(523.25, 659.25, 783.99, 659.25, 587.33, 783.99, 880.00, 659.25),
        duracionNotaMs = 820,
        armonico = 0.24
    ),
    BOSQUE_SERENO(
        id = "bosque_sereno",
        nombreRes = R.string.melody_serene_forest,
        notasHz = doubleArrayOf(174.61, 220.00, 261.63, 349.23, 329.63, 261.63, 220.00, 293.66),
        duracionNotaMs = 1200,
        armonico = 0.14
    );

    companion object {
        fun fromId(id: String): MelodiaRelajante = entries.find { it.id == id } ?: NOCHE_ZEN
    }
}

/**
 * Motor ligero de música ambiental relajante en streaming (0 KB en APK, sin archivos externos).
 * Permite cambiar volumen y melodía en tiempo real y pausar limpiamente en segundo plano.
 */
@Singleton
class GestorMusica @Inject constructor() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var jobReproduccion: Job? = null

    @Volatile
    private var volumenActual: Float = 0.5f

    @Volatile
    private var melodiaActual: MelodiaRelajante = MelodiaRelajante.NOCHE_ZEN

    @Volatile
    private var activaPorUsuario: Boolean = false

    @Volatile
    private var appEnPrimerPlano: Boolean = true

    companion object {
        private const val SAMPLE_RATE = 22050
    }

    fun actualizarConfiguracion(
        habilitada: Boolean,
        volumen: Float,
        melodia: MelodiaRelajante
    ) {
        activaPorUsuario = habilitada
        volumenActual = volumen.coerceIn(0f, 1f)
        melodiaActual = melodia
        sincronizarEstado()
    }

    fun onAppPrimerPlano() {
        appEnPrimerPlano = true
        sincronizarEstado()
    }

    fun onAppSegundoPlano() {
        appEnPrimerPlano = false
        detenerInterno()
    }

    private fun sincronizarEstado() {
        val debeSonar = activaPorUsuario && appEnPrimerPlano && volumenActual > 0.01f
        if (debeSonar) {
            if (jobReproduccion?.isActive != true) {
                iniciarStreaming()
            }
        } else {
            detenerInterno()
        }
    }

    private fun iniciarStreaming() {
        detenerInterno()
        jobReproduccion = scope.launch {
            var track: AudioTrack? = null
            runCatching {
                val minBuffer = AudioTrack.getMinBufferSize(
                    SAMPLE_RATE,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                ).coerceAtLeast(4096)

                track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(SAMPLE_RATE)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(minBuffer * 2)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()

                track?.play()
                var indiceNota = 0

                while (isActive && activaPorUsuario && appEnPrimerPlano) {
                    val melodia = melodiaActual
                    val total = melodia.notasHz.size
                    val ciclo = indiceNota / total
                    val posEnCiclo = indiceNota % total
                    // Variación orgánica por ciclo para evitar bucles monótonos:
                    // ciclo%4 == 0: base | 1: inversión arpegiada | 2: quinta suave | 3: octava aérea
                    val notaIdx = when (ciclo % 4) {
                        1 -> total - 1 - posEnCiclo
                        else -> posEnCiclo
                    }
                    val factorArmonico = when (ciclo % 4) {
                        2 -> if (posEnCiclo % 2 == 0) 1.0 else 1.5
                        3 -> if (posEnCiclo % 3 == 0) 2.0 else 1.0
                        else -> 1.0
                    }
                    val freq = melodia.notasHz[notaIdx] * factorArmonico
                    val freqPad = melodia.notasHz[posEnCiclo] * 0.5 // Quinta/octava grave muy suave de colchón ambiental
                    val numMuestras = (SAMPLE_RATE * melodia.duracionNotaMs) / 1000
                    val pcm = ShortArray(numMuestras)
                    val ataque = (numMuestras * 0.18).toInt().coerceAtLeast(1)
                    val vol = volumenActual.toDouble() * 0.22 // Volumen máximo cómodo de fondo

                    for (i in 0 until numMuestras) {
                        val t = i.toDouble() / SAMPLE_RATE
                        val progreso = i.toDouble() / numMuestras
                        val envAtaque = if (i < ataque) i.toDouble() / ataque else 1.0
                        val envCola = exp(-2.4 * progreso)
                        val env = envAtaque * envCola

                        val principal = sin(2.0 * PI * freq * t)
                        val armonico = sin(2.0 * PI * (freq * 2.0) * t) * melodia.armonico
                        val colchon = sin(2.0 * PI * freqPad * t) * 0.25 * (1.0 - progreso * 0.4)
                        val muestra = ((principal + armonico + colchon) * vol * env).coerceIn(-1.0, 1.0)
                        pcm[i] = (muestra * Short.MAX_VALUE).toInt().toShort()
                    }

                    track?.write(pcm, 0, pcm.size)
                    indiceNota++
                }
            }
            runCatching {
                track?.stop()
                track?.release()
            }
        }
    }

    private fun detenerInterno() {
        jobReproduccion?.cancel()
        jobReproduccion = null
    }
}
