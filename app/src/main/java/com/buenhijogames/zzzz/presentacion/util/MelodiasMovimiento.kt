package com.buenhijogames.zzzz.presentacion.util

import android.content.Context
import androidx.annotation.StringRes
import com.buenhijogames.zzzz.R
import java.util.Locale
import kotlin.math.pow

/**
 * Nota individual de una melodía reproducible al mover fichas.
 */
data class NotaMelodia(
    val frecuenciaHz: Double,
    val duracionMs: Int = 210
)

enum class CategoriaMelodia {
    CLASICA,
    ASIA,
    MUNDO
}

/**
 * Melodía 100% de dominio público (sin derechos de autor) que avanza nota a nota en cada movimiento.
 */
data class CancionDominioPublico(
    val id: String,
    val titulo: String,
    val origen: String,
    val notas: List<NotaMelodia>,
    val categoriaExplicita: CategoriaMelodia? = null,
    val titulosLocalizados: Map<String, Pair<String, String>> = emptyMap(),
    val anioDominioPublico: Int? = null
) {
    val categoria: CategoriaMelodia
        get() = categoriaExplicita ?: when (origen) {
            "China", "Japan", "Korea", "India" -> CategoriaMelodia.ASIA
            "Russia", "Arabic", "Italy", "Celtic", "Traditional" -> CategoriaMelodia.MUNDO
            else -> CategoriaMelodia.CLASICA
        }

    fun obtenerTituloLocalizado(context: Context): String {
        if (titulosLocalizados.isNotEmpty()) {
            val clave = resolverClaveIdioma(Locale.getDefault())
            return titulosLocalizados[clave]?.first
                ?: titulosLocalizados[clave.substringBefore("-")]?.first
                ?: titulosLocalizados["en"]?.first
                ?: titulo
        }
        return context.getString(tituloRes)
    }

    fun obtenerOrigenLocalizado(context: Context): String {
        if (titulosLocalizados.isNotEmpty()) {
            val clave = resolverClaveIdioma(Locale.getDefault())
            return titulosLocalizados[clave]?.second
                ?: titulosLocalizados[clave.substringBefore("-")]?.second
                ?: titulosLocalizados["en"]?.second
                ?: origen
        }
        return context.getString(origenRes)
    }

    private fun resolverClaveIdioma(locale: Locale): String {
        val lang = locale.language.lowercase(Locale.ROOT)
        val country = locale.country.uppercase(Locale.ROOT)
        if (lang == "zh" && (country == "TW" || country == "HK" || country == "MO")) {
            return "zh-TW"
        }
        return lang
    }

    @get:StringRes
    val tituloRes: Int
        get() = when (id) {
            "variaciones_goldberg" -> R.string.song_variaciones_goldberg
            "bach_cello_1" -> R.string.song_bach_cello_1
            "flauta_magica" -> R.string.song_flauta_magica
            "mozart_k550" -> R.string.song_mozart_k550
            "bach_preludio_do" -> R.string.song_bach_preludio_do
            "bach_toccata" -> R.string.song_bach_toccata
            "serenata_nocturna" -> R.string.song_serenata_nocturna
            "marcha_turca" -> R.string.song_marcha_turca
            "para_elisa" -> R.string.song_para_elisa
            "oda_alegria" -> R.string.song_oda_alegria
            "claro_de_luna" -> R.string.song_claro_de_luna
            "canon_re" -> R.string.song_canon_re
            "primavera" -> R.string.song_primavera
            "verano" -> R.string.song_verano
            "otono" -> R.string.song_otono
            "invierno" -> R.string.song_invierno
            "lago_cisnes" -> R.string.song_lago_cisnes
            "hada_azucar" -> R.string.song_hada_azucar
            "minueto_sol" -> R.string.song_minueto_sol
            "danubio_azul" -> R.string.song_danubio_azul
            "cancion_cuna" -> R.string.song_cancion_cuna
            "nuevo_mundo" -> R.string.song_nuevo_mundo
            "cumpleanos_feliz" -> R.string.song_cumpleanos_feliz
            "mo_li_hua" -> R.string.song_mo_li_hua
            "nubes_luna" -> R.string.song_nubes_luna
            "sakura" -> R.string.song_sakura
            "arirang" -> R.string.song_arirang
            "doraji" -> R.string.song_doraji
            "raga_bhupali" -> R.string.song_raga_bhupali
            "raga_yaman" -> R.string.song_raga_yaman
            "korobeiniki" -> R.string.song_korobeiniki
            "kalinka" -> R.string.song_kalinka
            "lamma_bada" -> R.string.song_lamma_bada
            "tarantella" -> R.string.song_tarantella
            "greensleeves" -> R.string.song_greensleeves
            "estrellita" -> R.string.song_estrellita
            else -> R.string.song_para_elisa
        }

    @get:StringRes
    val origenRes: Int
        get() = when (origen) {
            "Bach" -> R.string.origin_bach
            "Mozart" -> R.string.origin_mozart
            "Beethoven" -> R.string.origin_beethoven
            "Vivaldi" -> R.string.origin_vivaldi
            "Pachelbel" -> R.string.origin_pachelbel
            "Tchaikovsky" -> R.string.origin_tchaikovsky
            "Strauss" -> R.string.origin_strauss
            "Brahms" -> R.string.origin_brahms
            "Dvořák" -> R.string.origin_dvorak
            "China" -> R.string.origin_china
            "Japan" -> R.string.origin_japan
            "Korea" -> R.string.origin_korea
            "India" -> R.string.origin_india
            "Russia" -> R.string.origin_russia
            "Arabic" -> R.string.origin_arabic
            "Italy" -> R.string.origin_italy
            "Celtic" -> R.string.origin_celtic
            else -> R.string.origin_traditional
        }
}

/**
 * Catálogo de 36 melodías extendidas de dominio público de distintas culturas y épocas.
 * Por defecto el modo está desactivado (ID_NINGUNA) para preservar los sonidos actuales.
 */
object MelodiasMovimiento {
    const val ID_NINGUNA = "ninguna"
    const val ID_SECUENCIA = "secuencia"
    const val ID_ALEATORIA = "aleatoria"
    const val ID_DEFECTO = ID_SECUENCIA

    // Frecuencias en temperamento igual (A4 = 440 Hz), desde C3 hasta F6
    private const val C3 = 130.81
    private const val D3 = 146.83
    private const val E3 = 164.81
    private const val F3 = 174.61
    private const val Fs3 = 185.00
    private const val G3 = 196.00
    private const val Gs3 = 207.65
    private const val A3 = 220.00
    private const val Bb3 = 233.08
    private const val B3 = 246.94
    private const val C4 = 261.63
    private const val Cs4 = 277.18
    private const val D4 = 293.66
    private const val Eb4 = 311.13
    private const val E4 = 329.63
    private const val F4 = 349.23
    private const val Fs4 = 369.99
    private const val G4 = 392.00
    private const val Gs4 = 415.30
    private const val A4 = 440.00
    private const val Bb4 = 466.16
    private const val B4 = 493.88
    private const val C5 = 523.25
    private const val Cs5 = 554.37
    private const val D5 = 587.33
    private const val Eb5 = 622.25
    private const val E5 = 659.25
    private const val F5 = 698.46
    private const val Fs5 = 739.99
    private const val G5 = 783.99
    private const val Gs5 = 830.61
    private const val A5 = 880.00
    private const val Bb5 = 932.33
    private const val B5 = 987.77
    private const val C6 = 1046.50
    private const val Cs6 = 1108.73
    private const val D6 = 1174.66
    private const val Eb6 = 1244.51
    private const val E6 = 1318.51
    private const val F6 = 1396.91

    private fun n(freq: Double, dur: Int = 200) = NotaMelodia(freq, dur)

    // Helper para compases de 8 semicorcheas (arpegios de Bach Cello / Preludio Do mayor)
    private fun arp8(a: Double, b: Double, c: Double, d: Double, e: Double, f: Double, g: Double, h: Double, dur: Int = 185) =
        listOf(n(a, dur), n(b, dur), n(c, dur), n(d, dur), n(e, dur), n(f, dur), n(g, dur), n(h, dur))

    private val cancionesBase: List<CancionDominioPublico> = listOf(
        // 1. Variaciones Goldberg — Aria completa (Compases 1–32, Parte 1 + Parte 2) — J. S. Bach (BWV 988, 1741)
        CancionDominioPublico(
            id = "variaciones_goldberg",
            titulo = "Goldberg Variations (Aria)",
            origen = "Bach",
            notas = listOf(
                // === PARTE 1 (Compases 1–16: Sol mayor → Re mayor) ===
                // c.1–4: tema principal ornamental en Sol mayor
                n(G4, 240), n(G5, 300), n(G5, 220), n(A5, 190), n(Fs5, 260), n(G5, 190), n(A5, 190), n(D5, 260),
                n(E5, 260), n(E5, 200), n(Fs5, 190), n(G5, 260), n(Fs5, 190), n(E5, 190), n(D5, 280),
                // c.5–8: respuesta lírica hacia La menor y Re mayor
                n(D5, 220), n(E5, 220), n(C5, 260), n(B4, 220), n(A4, 240), n(G4, 260),
                n(Fs4, 220), n(G4, 200), n(A4, 240), n(B4, 220), n(C5, 220), n(D5, 260), n(E5, 220), n(Fs5, 280),
                // c.9–12: ascenso expresivo con adornos barrocos
                n(G5, 260), n(Fs5, 200), n(E5, 200), n(D5, 240), n(Cs5, 220), n(D5, 220), n(E5, 240), n(A4, 260),
                n(B4, 220), n(Cs5, 220), n(D5, 240), n(E5, 220), n(Fs5, 240), n(G5, 220), n(E5, 260), n(Cs5, 280),
                // c.13–16: cadencia de la primera parte en Re mayor
                n(D5, 260), n(A5, 240), n(G5, 200), n(Fs5, 220), n(E5, 220), n(D5, 220), n(Cs5, 220), n(B4, 240),
                n(A4, 220), n(G4, 220), n(Fs4, 240), n(E4, 220), n(D4, 260), n(Fs4, 220), n(A4, 240), n(D5, 340),

                // === PARTE 2 (Compases 17–32: Re mayor → Mi menor → Do mayor → Sol mayor) ===
                // c.17–20: arranque en Re mayor hacia Sol y Mi menor
                n(A4, 240), n(D5, 280), n(E5, 220), n(Fs5, 260), n(G5, 200), n(Fs5, 200), n(E5, 240), n(D5, 260),
                n(C5, 260), n(B4, 220), n(A4, 240), n(B4, 220), n(C5, 240), n(D5, 220), n(B4, 280),
                // c.21–24: paso expresivo por Mi menor y Si mayor
                n(E5, 260), n(G5, 240), n(Fs5, 200), n(E5, 220), n(Eb5, 240), n(E5, 220), n(Fs5, 240), n(B4, 260),
                n(C5, 220), n(D5, 200), n(E5, 240), n(Fs5, 220), n(G5, 260), n(Fs5, 200), n(E5, 280),
                // c.25–28: clímax luminoso en Do mayor y descenso cantabile
                n(G5, 260), n(A5, 220), n(B5, 280), n(A5, 200), n(G5, 220), n(Fs5, 220), n(E5, 240), n(D5, 240),
                n(E5, 240), n(C5, 220), n(D5, 220), n(B4, 240), n(C5, 220), n(A4, 240), n(B4, 260),
                // c.29–32: resolución barroca final en Sol mayor
                n(G4, 220), n(A4, 200), n(B4, 220), n(C5, 220), n(D5, 240), n(E5, 220), n(Fs5, 240), n(G5, 260),
                n(E5, 220), n(C5, 220), n(A4, 240), n(D5, 240), n(C5, 200), n(B4, 220), n(A4, 240), n(G4, 380)
            )
        ),

        // 2. Suite para Violonchelo n.º 1 en Sol mayor — Preludio (BWV 1007, Bach) — versión larga completa
        CancionDominioPublico(
            id = "bach_cello_1",
            titulo = "Cello Suite No. 1 (Prelude)",
            origen = "Bach",
            notas = buildList {
                // c.1-2: Sol mayor (G-D-B-A-B-D-B-D x2)
                repeat(2) { addAll(arp8(G3, D4, B4, A4, B4, D4, B4, D4)) }
                // c.3-4: Do mayor sobre Sol (G-E-C-B-C-E-C-E x2)
                repeat(2) { addAll(arp8(G3, E4, C5, B4, C5, E4, C5, E4)) }
                // c.5-6: Re7 sobre Sol (G-F#-C-B-C-F#-C-F# x2)
                repeat(2) { addAll(arp8(G3, Fs4, C5, B4, C5, Fs4, C5, Fs4)) }
                // c.7-8: Sol mayor (G-G-B-A-B-G-B-G x2)
                repeat(2) { addAll(arp8(G3, G4, B4, A4, B4, G4, B4, G4)) }
                // c.9-10: Mi menor sobre Sol (G-E-B-A-B-G-Fs-G)
                addAll(arp8(G3, E4, B4, A4, B4, G4, Fs4, G4))
                addAll(arp8(E4, G4, Fs4, G4, B3, D4, Cs4, B3))
                // c.11-12: La7 / Re mayor (G-Cs-G-Fs-G-Cs-G-Cs)
                addAll(arp8(G3, Cs4, G4, Fs4, G4, Cs4, G4, Cs4))
                addAll(arp8(Fs3, D4, A4, G4, A4, D4, A4, D4))
                // c.13-14: Re mayor descendente a Sol
                addAll(arp8(Fs3, C4, A4, G4, A4, C4, A4, C4))
                addAll(arp8(G3, B3, G4, Fs4, G4, B3, G4, B3))
                // c.15-16: Cadencia final en Sol mayor
                addAll(arp8(A3, C4, Fs4, E4, Fs4, C4, Fs4, C4))
                addAll(arp8(G3, D4, B4, A4, B4, G4, D4, G3))
            }
        ),

        // 3. La Flauta Mágica — Aria de la Reina de la Noche (Der Hölle Rache, Mozart 1791)
        CancionDominioPublico(
            id = "flauta_magica",
            titulo = "Magic Flute (Queen of the Night)",
            origen = "Mozart",
            notas = listOf(
                // Apertura dramática en Re menor
                n(D5, 220), n(F5, 220), n(A5, 240), n(D5, 180), n(F5, 180), n(A5, 240),
                n(Bb5, 240), n(A5, 180), n(G5, 180), n(F5, 180), n(E5, 180), n(F5, 260),
                // Frase icónica en Fa mayor y coloratura staccato famosa
                n(A5, 150), n(A5, 150), n(A5, 150), n(C6, 220), n(Bb5, 160), n(A5, 160), n(G5, 160), n(F5, 200),
                n(C6, 145), n(C6, 145), n(C6, 145), n(C6, 145), n(F6, 240), n(D6, 150), n(Bb5, 150), n(G5, 150),
                n(C6, 145), n(C6, 145), n(C6, 145), n(C6, 145), n(E6, 240), n(C6, 150), n(A5, 150), n(F5, 150),
                // Cascada de staccatos agudos de la Reina de la Noche
                n(F6, 145), n(E6, 145), n(D6, 145), n(C6, 145), n(Bb5, 145), n(A5, 145), n(G5, 145), n(F5, 145),
                n(E5, 145), n(F5, 145), n(G5, 145), n(A5, 145), n(Bb5, 145), n(C6, 145), n(D6, 145), n(E6, 145),
                n(F6, 260), n(D6, 160), n(Bb5, 160), n(C6, 220), n(A5, 200), n(F5, 320)
            )
        ),

        // 4. Sinfonía n.º 40 en Sol menor, K. 550 (Primer movimiento) — W. A. Mozart (1788)
        CancionDominioPublico(
            id = "mozart_k550",
            titulo = "Symphony No. 40 (K. 550)",
            origen = "Mozart",
            notas = listOf(
                // Motivo icónico: Eb-D-D x3 -> Bb
                n(Eb5, 155), n(D5, 155), n(D5, 220), n(Eb5, 155), n(D5, 155), n(D5, 220),
                n(Eb5, 155), n(D5, 155), n(D5, 200), n(Bb5, 280),
                n(Bb5, 165), n(A5, 165), n(G5, 180), n(G5, 165), n(F5, 165), n(Eb5, 180),
                n(Eb5, 165), n(D5, 165), n(C5, 180), n(C5, 260),
                // Respuesta en Do menor: D-C-C x3 -> A
                n(D5, 155), n(C5, 155), n(C5, 220), n(D5, 155), n(C5, 155), n(C5, 220),
                n(D5, 155), n(C5, 155), n(C5, 200), n(A5, 280),
                n(A5, 165), n(G5, 165), n(Fs5, 180), n(Fs5, 165), n(G5, 165), n(A5, 180),
                n(Bb5, 200), n(A5, 180), n(G5, 240), n(Fs5, 260),
                // Desarrollo rápido y retorno triunfal
                n(G5, 170), n(Bb5, 170), n(D6, 220), n(C6, 170), n(Bb5, 170), n(A5, 170), n(G5, 170), n(Fs5, 170),
                n(G5, 200), n(D5, 180), n(Bb4, 180), n(G4, 300)
            )
        ),

        // 5. Preludio n.º 1 en Do mayor (El Clave bien temperado, BWV 846) — J. S. Bach (1722)
        CancionDominioPublico(
            id = "bach_preludio_do",
            titulo = "Prelude in C Major (BWV 846)",
            origen = "Bach",
            notas = buildList {
                // c.1: Do mayor
                repeat(2) { addAll(arp8(C4, E4, G4, C5, E5, G4, C5, E5, 185)) }
                // c.2: Re menor7 / Do
                repeat(2) { addAll(arp8(C4, D4, A4, D5, F5, A4, D5, F5, 185)) }
                // c.3: Sol7 / Si
                repeat(2) { addAll(arp8(B3, D4, G4, D5, F5, G4, D5, F5, 185)) }
                // c.4: Do mayor
                repeat(2) { addAll(arp8(C4, E4, G4, C5, E5, G4, C5, E5, 185)) }
                // c.5: La menor / Do
                repeat(2) { addAll(arp8(C4, E4, A4, E5, A5, A4, E5, A5, 185)) }
                // c.6: Re7 / Do
                repeat(2) { addAll(arp8(C4, D4, Fs4, A4, D5, Fs4, A4, D5, 185)) }
                // c.7: Sol mayor / Si
                repeat(2) { addAll(arp8(B3, D4, G4, D5, G5, G4, D5, G5, 185)) }
                // c.8: Do maj7 / Si
                repeat(2) { addAll(arp8(B3, C4, E4, G4, C5, E4, G4, C5, 185)) }
            }
        ),

        // 6. Toccata y Fuga en Re menor (BWV 565) — J. S. Bach
        CancionDominioPublico(
            id = "bach_toccata",
            titulo = "Toccata & Fugue in D Minor",
            origen = "Bach",
            notas = listOf(
                // Mordente icónico + descenso en Re menor
                n(A5, 150), n(G5, 140), n(A5, 320), n(G5, 150), n(F5, 150), n(E5, 150), n(D5, 150), n(Cs5, 240), n(D5, 320),
                n(A4, 150), n(G4, 140), n(A4, 300), n(E4, 170), n(F4, 170), n(Cs4, 240), n(D4, 320),
                // Acorde disminuido arpegiado ascendente
                n(Cs4, 160), n(E4, 160), n(G4, 160), n(Bb4, 160), n(Cs5, 160), n(E5, 160), n(G5, 260),
                n(F5, 180), n(E5, 180), n(D5, 200), n(Cs5, 200), n(D5, 300),
                // Tema rápido de la fuga
                n(D5, 160), n(A4, 160), n(F5, 160), n(A4, 160), n(E5, 160), n(A4, 160), n(D5, 160), n(Cs5, 160),
                n(D5, 160), n(E5, 160), n(F5, 160), n(G5, 160), n(A5, 240), n(G5, 180), n(F5, 180), n(E5, 200), n(D5, 320)
            )
        ),

        // 7. Pequeña Serenata Nocturna — W. A. Mozart (K. 525, 1787) — Extendida
        CancionDominioPublico(
            id = "serenata_nocturna",
            titulo = "Eine kleine Nachtmusik",
            origen = "Mozart",
            notas = listOf(
                n(G4, 230), n(D4, 155), n(G4, 230), n(D4, 155),
                n(G4, 155), n(D4, 155), n(G4, 155), n(B4, 155), n(D5, 300),
                n(C5, 230), n(A4, 155), n(C5, 230), n(A4, 155),
                n(C5, 155), n(A4, 155), n(Fs4, 155), n(A4, 155), n(D4, 300),
                n(G4, 190), n(G4, 190), n(B4, 170), n(A4, 170), n(G4, 190), n(G4, 170), n(Fs4, 170), n(Fs4, 240),
                n(A4, 170), n(C5, 170), n(Fs4, 170), n(A4, 170), n(G4, 220), n(B4, 220), n(D5, 260),
                // Segundo tema elegante en Sol mayor
                n(D5, 200), n(E5, 170), n(D5, 170), n(C5, 170), n(B4, 200), n(A4, 170), n(G4, 220),
                n(A4, 180), n(B4, 180), n(C5, 180), n(D5, 200), n(E5, 200), n(Fs5, 200), n(G5, 300),
                n(G5, 180), n(Fs5, 180), n(E5, 180), n(D5, 180), n(C5, 180), n(B4, 180), n(A4, 180), n(G4, 320)
            )
        ),

        // 8. Marcha Turca — W. A. Mozart (1783) — Extendida A + B
        CancionDominioPublico(
            id = "marcha_turca",
            titulo = "Rondo Alla Turca",
            origen = "Mozart",
            notas = listOf(
                n(B4, 145), n(A4, 145), n(Gs4, 145), n(A4, 145), n(C5, 240),
                n(D5, 145), n(C5, 145), n(B4, 145), n(C5, 145), n(E5, 240),
                n(F5, 145), n(E5, 145), n(Eb5, 145), n(E5, 145),
                n(B5, 145), n(A5, 145), n(Gs5, 145), n(A5, 145),
                n(B5, 145), n(A5, 145), n(Gs5, 145), n(A5, 145), n(C6, 280),
                n(A5, 200), n(C6, 200), n(B5, 170), n(A5, 170), n(G5, 170), n(A5, 240),
                // Parte B en Do mayor / La mayor triunfal
                n(C5, 170), n(D5, 170), n(E5, 220), n(E5, 170), n(F5, 170), n(E5, 170), n(D5, 170), n(C5, 220),
                n(B4, 170), n(C5, 170), n(D5, 220), n(D5, 170), n(E5, 170), n(D5, 170), n(C5, 170), n(B4, 240),
                n(A4, 180), n(B4, 180), n(Cs5, 180), n(D5, 180), n(E5, 220), n(Cs5, 180), n(A5, 280),
                n(Gs5, 160), n(A5, 160), n(B5, 160), n(A5, 160), n(Gs5, 160), n(Fs5, 160), n(E5, 280)
            )
        ),

        // 9. Para Elisa — L. van Beethoven (1810) — Extendida A + B (Fa mayor) + retorno A
        CancionDominioPublico(
            id = "para_elisa",
            titulo = "Für Elise",
            origen = "Beethoven",
            notas = listOf(
                // Parte A
                n(E5, 175), n(Eb5, 175), n(E5, 175), n(Eb5, 175), n(E5, 175), n(B4, 175), n(D5, 175), n(C5, 175), n(A4, 280),
                n(C4, 175), n(E4, 175), n(A4, 175), n(B4, 280),
                n(E4, 175), n(Gs4, 175), n(B4, 175), n(C5, 280),
                n(E4, 175), n(E5, 175), n(Eb5, 175), n(E5, 175), n(Eb5, 175), n(E5, 175), n(B4, 175), n(D5, 175), n(C5, 175), n(A4, 280),
                // Parte B lírica
                n(B4, 175), n(C5, 175), n(D5, 220), n(E5, 280),
                n(G4, 175), n(F5, 175), n(E5, 175), n(D5, 260),
                n(F4, 175), n(E5, 175), n(D5, 175), n(C5, 260),
                n(E4, 175), n(D5, 175), n(C5, 175), n(B4, 280),
                // Retorno A completo
                n(E5, 175), n(Eb5, 175), n(E5, 175), n(Eb5, 175), n(E5, 175), n(B4, 175), n(D5, 175), n(C5, 175), n(A4, 280),
                n(C4, 175), n(E4, 175), n(A4, 175), n(B4, 260),
                n(E4, 175), n(C5, 175), n(B4, 175), n(A4, 340)
            )
        ),

        // 10. Oda a la Alegría — L. van Beethoven (1824) — Completa A + A' + Puente B + Cierre
        CancionDominioPublico(
            id = "oda_alegria",
            titulo = "Ode to Joy",
            origen = "Beethoven",
            notas = listOf(
                n(E4, 200), n(E4, 200), n(F4, 200), n(G4, 200), n(G4, 200), n(F4, 200), n(E4, 200), n(D4, 200),
                n(C4, 200), n(C4, 200), n(D4, 200), n(E4, 200), n(E4, 250), n(D4, 160), n(D4, 300),
                n(E4, 200), n(E4, 200), n(F4, 200), n(G4, 200), n(G4, 200), n(F4, 200), n(E4, 200), n(D4, 200),
                n(C4, 200), n(C4, 200), n(D4, 200), n(E4, 200), n(D4, 250), n(C4, 160), n(C4, 300),
                // Puente B
                n(D4, 200), n(D4, 200), n(E4, 200), n(C4, 200), n(D4, 200), n(E4, 150), n(F4, 150), n(E4, 200), n(C4, 200),
                n(D4, 200), n(E4, 150), n(F4, 150), n(E4, 200), n(D4, 200), n(C4, 200), n(D4, 200), n(G3, 280),
                // Cierre final
                n(E4, 200), n(E4, 200), n(F4, 200), n(G4, 200), n(G4, 200), n(F4, 200), n(E4, 200), n(D4, 200),
                n(C4, 200), n(C4, 200), n(D4, 200), n(E4, 200), n(D4, 250), n(C4, 160), n(C4, 340)
            )
        ),

        // 11. Claro de Luna — L. van Beethoven (1801) — Extendida
        CancionDominioPublico(
            id = "claro_de_luna",
            titulo = "Moonlight Sonata",
            origen = "Beethoven",
            notas = listOf(
                n(Gs4, 220), n(Cs5, 220), n(E5, 220), n(Gs4, 220), n(Cs5, 220), n(E5, 220),
                n(Gs4, 220), n(Cs5, 220), n(E5, 220), n(Gs4, 220), n(Cs5, 220), n(E5, 220),
                n(A4, 220), n(Cs5, 220), n(E5, 220), n(A4, 220), n(D5, 220), n(Fs5, 220),
                n(Gs4, 220), n(C5, 220), n(Fs5, 220), n(Gs4, 220), n(Cs5, 220), n(E5, 220),
                // Entrada del motivo melódico agudo (G#5)
                n(Gs5, 260), n(Gs5, 180), n(Gs5, 280), n(A5, 260), n(A5, 260),
                n(Gs5, 240), n(Fs5, 220), n(E5, 240), n(D5, 220), n(Cs5, 260),
                n(B4, 220), n(E5, 220), n(Gs5, 220), n(B4, 220), n(E5, 220), n(Gs5, 220),
                n(Gs4, 220), n(Cs5, 220), n(E5, 220), n(Cs5, 340)
            )
        ),

        // 12. Canon en Re — Johann Pachelbel (c. 1680) — Extendida con variaciones
        CancionDominioPublico(
            id = "canon_re",
            titulo = "Canon in D",
            origen = "Pachelbel",
            notas = listOf(
                n(Fs5, 260), n(E5, 260), n(D5, 260), n(Cs5, 260),
                n(B4, 260), n(A4, 260), n(B4, 260), n(Cs5, 260),
                n(D5, 190), n(Fs5, 190), n(A5, 190), n(G5, 190), n(Fs5, 190), n(D5, 190), n(Fs5, 190), n(E5, 190),
                n(D5, 190), n(B4, 190), n(D5, 190), n(A5, 190), n(G5, 190), n(B5, 190), n(A5, 190), n(G5, 240),
                // Variación rápida en semicorcheas
                n(Fs5, 165), n(D5, 165), n(E5, 165), n(Fs5, 165), n(E5, 165), n(Cs5, 165), n(D5, 165), n(E5, 165),
                n(D5, 165), n(B4, 165), n(Cs5, 165), n(D5, 165), n(A4, 165), n(Fs4, 165), n(G4, 165), n(A4, 165),
                n(B4, 165), n(G4, 165), n(A4, 165), n(B4, 165), n(A4, 165), n(Fs4, 165), n(G4, 165), n(A4, 165),
                n(B4, 165), n(Cs5, 165), n(D5, 165), n(E5, 165), n(Fs5, 220), n(E5, 220), n(D5, 340)
            )
        ),

        // 13. La Primavera (Las Cuatro Estaciones) — Antonio Vivaldi (1725) — Extendida
        CancionDominioPublico(
            id = "primavera",
            titulo = "Spring (Four Seasons)",
            origen = "Vivaldi",
            notas = listOf(
                n(E4, 190), n(Gs4, 190), n(Gs4, 190), n(Gs4, 190), n(Fs4, 145), n(E4, 145), n(B4, 280),
                n(B4, 145), n(A4, 145), n(Gs4, 190), n(Gs4, 190), n(Gs4, 190), n(Fs4, 145), n(E4, 145), n(B4, 280),
                n(B4, 145), n(A4, 145), n(Gs4, 190), n(A4, 165), n(B4, 190), n(A4, 190), n(Gs4, 190), n(Fs4, 240),
                // Segunda frase brillante de Primavera
                n(E4, 190), n(B4, 190), n(A4, 165), n(Gs4, 165), n(A4, 190), n(B4, 190), n(Cs5, 220), n(B4, 240),
                n(E4, 190), n(B4, 190), n(A4, 165), n(Gs4, 165), n(A4, 190), n(B4, 190), n(Cs5, 220), n(B4, 240),
                n(Cs5, 175), n(B4, 175), n(A4, 175), n(Gs4, 175), n(Fs4, 190), n(E4, 200), n(Fs4, 190), n(E4, 320)
            )
        ),

        // 14. El Verano (Presto — La Tormenta, Las Cuatro Estaciones) — Antonio Vivaldi (1725)
        CancionDominioPublico(
            id = "verano",
            titulo = "Summer (Four Seasons)",
            origen = "Vivaldi",
            notas = listOf(
                // Ráfagas descendentes de la tormenta en Sol menor
                n(G5, 145), n(Fs5, 145), n(G5, 145), n(D5, 145), n(Bb4, 145), n(G4, 145),
                n(G5, 145), n(Fs5, 145), n(G5, 145), n(D5, 145), n(Bb4, 145), n(G4, 145),
                n(A5, 145), n(G5, 145), n(A5, 145), n(Fs5, 145), n(D5, 145), n(A4, 145),
                n(Bb5, 145), n(A5, 145), n(Bb5, 145), n(G5, 145), n(D5, 145), n(Bb4, 145),
                // Escala tormentosa ascendente y relámpagos
                n(G4, 140), n(A4, 140), n(Bb4, 140), n(C5, 140), n(D5, 140), n(Eb5, 140), n(Fs5, 140), n(G5, 220),
                n(A5, 145), n(G5, 145), n(Fs5, 145), n(E5, 145), n(D5, 145), n(C5, 145), n(Bb4, 145), n(A4, 145),
                n(G4, 150), n(Bb4, 150), n(D5, 150), n(G5, 220), n(Fs5, 160), n(G5, 300)
            )
        ),

        // 15. El Otoño (Allegro — Danza de la Cosecha, Las Cuatro Estaciones) — Antonio Vivaldi (1725)
        CancionDominioPublico(
            id = "otono",
            titulo = "Autumn (Four Seasons)",
            origen = "Vivaldi",
            notas = listOf(
                // Tema festivo en Fa mayor
                n(C5, 200), n(A4, 180), n(C5, 200), n(A4, 180), n(F4, 220), n(C5, 180), n(D5, 200), n(C5, 200),
                n(Bb4, 180), n(A4, 180), n(G4, 220), n(A4, 180), n(Bb4, 200), n(G4, 200), n(A4, 240),
                n(C5, 200), n(A4, 180), n(C5, 200), n(F5, 220), n(E5, 180), n(D5, 180), n(C5, 220),
                n(Bb4, 180), n(C5, 180), n(D5, 180), n(E5, 180), n(F5, 240), n(C5, 200), n(A4, 200), n(F4, 260),
                // Eco alegre campesino
                n(F5, 175), n(E5, 175), n(D5, 175), n(C5, 175), n(D5, 175), n(C5, 175), n(Bb4, 175), n(A4, 175),
                n(G4, 190), n(A4, 190), n(Bb4, 190), n(C5, 190), n(A4, 220), n(G4, 200), n(F4, 320)
            )
        ),

        // 16. El Invierno (Allegro non molto, Las Cuatro Estaciones) — Antonio Vivaldi (1725)
        CancionDominioPublico(
            id = "invierno",
            titulo = "Winter (Four Seasons)",
            origen = "Vivaldi",
            notas = listOf(
                // Tiritar helado en Fa menor + melodía cristalina
                n(C5, 155), n(C5, 155), n(C5, 155), n(C5, 155), n(Db5OrCs5(), 165), n(C5, 165), n(Bb4, 165), n(Ab4OrGs4(), 200),
                n(G4, 155), n(G4, 155), n(G4, 155), n(G4, 155), n(Ab4OrGs4(), 165), n(G4, 165), n(F4, 165), n(E4, 220),
                // Tema del violín solista en el hielo
                n(F5, 160), n(E5, 160), n(F5, 160), n(C5, 160), n(Ab4OrGs4(), 160), n(F4, 160),
                n(G5, 160), n(F5, 160), n(E5, 160), n(C5, 160), n(Bb4, 160), n(G4, 160),
                n(Ab5OrGs5(), 160), n(G5, 160), n(F5, 160), n(Eb5, 160), n(Db5OrCs5(), 160), n(C5, 160),
                n(Bb4, 170), n(C5, 170), n(Db5OrCs5(), 170), n(E5, 170), n(F5, 260), n(C5, 200), n(F4, 320)
            )
        ),

        // 17. El Lago de los Cisnes — P. I. Chaikovski (1876) — Extendida
        CancionDominioPublico(
            id = "lago_cisnes",
            titulo = "Swan Lake",
            origen = "Tchaikovsky",
            notas = listOf(
                n(Fs5, 300), n(B4, 180), n(Cs5, 180), n(D5, 180), n(E5, 180), n(Fs5, 250), n(D5, 180), n(Fs5, 250), n(D5, 180),
                n(Fs5, 250), n(B4, 180), n(D5, 180), n(B4, 180), n(G4, 210), n(D5, 210), n(B4, 300),
                n(E5, 190), n(D5, 190), n(Cs5, 190), n(B4, 260),
                // Segundo fraseo ascendente dramático
                n(Fs5, 280), n(G5, 190), n(A5, 200), n(B5, 260), n(A5, 190), n(G5, 190), n(Fs5, 240),
                n(E5, 190), n(Fs5, 190), n(G5, 220), n(Fs5, 190), n(E5, 190), n(D5, 240),
                n(Cs5, 200), n(D5, 200), n(E5, 200), n(Fs5, 240), n(D5, 220), n(B4, 340)
            )
        ),

        // 18. Danza del Hada de Azúcar — P. I. Chaikovski (1892) — Extendida
        CancionDominioPublico(
            id = "hada_azucar",
            titulo = "Sugar Plum Fairy",
            origen = "Tchaikovsky",
            notas = listOf(
                n(G5, 165), n(E5, 165), n(G5, 210), n(Fs5, 190), n(Eb5, 190), n(E5, 210),
                n(D5, 155), n(D5, 155), n(D5, 210), n(Cs5, 155), n(Cs5, 155), n(Cs5, 210),
                n(C5, 155), n(C5, 155), n(C5, 210), n(B4, 165), n(E5, 165), n(C5, 165), n(E5, 165), n(B4, 280),
                // Cascada cristalina de celesta
                n(G5, 165), n(E5, 165), n(G5, 210), n(Fs5, 190), n(A5, 190), n(G5, 210),
                n(Fs5, 155), n(E5, 155), n(Eb5, 155), n(E5, 155), n(G5, 180), n(B5, 220),
                n(A5, 165), n(G5, 165), n(Fs5, 165), n(E5, 165), n(Eb5, 180), n(E5, 320)
            )
        ),

        // 19. Minueto en Sol — J. S. Bach / C. Petzold (1725) — Partes A y B completas
        CancionDominioPublico(
            id = "minueto_sol",
            titulo = "Minuet in G",
            origen = "Bach",
            notas = listOf(
                // Parte A
                n(D5, 230), n(G4, 165), n(A4, 165), n(B4, 165), n(C5, 165), n(D5, 230), n(G4, 210), n(G4, 210),
                n(E5, 230), n(C5, 165), n(D5, 165), n(E5, 165), n(Fs5, 165), n(G5, 230), n(G4, 210), n(G4, 210),
                n(C5, 230), n(D5, 165), n(C5, 165), n(B4, 165), n(A4, 165), n(B4, 230), n(C5, 165), n(B4, 165), n(A4, 165), n(G4, 230),
                n(Fs4, 200), n(G4, 165), n(A4, 165), n(B4, 165), n(G4, 165), n(A4, 280),
                // Parte B
                n(B5, 230), n(G5, 165), n(A5, 165), n(B5, 165), n(G5, 165), n(A5, 230), n(D5, 165), n(E5, 165), n(Fs5, 165), n(D5, 165),
                n(G5, 230), n(E5, 165), n(Fs5, 165), n(G5, 165), n(D5, 165), n(Cs5, 200), n(B4, 165), n(Cs5, 165), n(A4, 260),
                n(A4, 165), n(B4, 165), n(Cs5, 165), n(D5, 165), n(E5, 165), n(Fs5, 165), n(G5, 220), n(Fs5, 220), n(E5, 220),
                n(D5, 200), n(B4, 180), n(A4, 180), n(G4, 340)
            )
        ),

        // 20. El Danubio Azul — Johann Strauss II (1866) — Extendida
        CancionDominioPublico(
            id = "danubio_azul",
            titulo = "The Blue Danube",
            origen = "Strauss",
            notas = listOf(
                n(D4, 195), n(D4, 195), n(Fs4, 195), n(A4, 195), n(A4, 240), n(A5, 195), n(A5, 195), n(Fs5, 195), n(Fs5, 230),
                n(D4, 195), n(D4, 195), n(Fs4, 195), n(A4, 195), n(A4, 240), n(A5, 195), n(A5, 195), n(G5, 195), n(G5, 230),
                n(E4, 195), n(E4, 195), n(G4, 195), n(B4, 195), n(B4, 240), n(B5, 195), n(B5, 195), n(G5, 195), n(G5, 230),
                n(E4, 195), n(E4, 195), n(G4, 195), n(B4, 195), n(B4, 240), n(B5, 195), n(B5, 195), n(A5, 195), n(Fs5, 260),
                n(D4, 195), n(Fs4, 195), n(A4, 195), n(D5, 240), n(D6, 200), n(D6, 200), n(B5, 200), n(A5, 220),
                n(G5, 195), n(Fs5, 195), n(E5, 195), n(D5, 320)
            )
        ),

        // 21. Canción de Cuna — Johannes Brahms (1868) — Extendida
        CancionDominioPublico(
            id = "cancion_cuna",
            titulo = "Brahms' Lullaby",
            origen = "Brahms",
            notas = listOf(
                n(E4, 190), n(E4, 190), n(G4, 280), n(E4, 190), n(E4, 190), n(G4, 280),
                n(E4, 190), n(G4, 190), n(C5, 230), n(B4, 230), n(A4, 230), n(A4, 210), n(G4, 260),
                n(D4, 190), n(E4, 190), n(F4, 230), n(D4, 210), n(D4, 190), n(E4, 190), n(F4, 260),
                n(D4, 190), n(F4, 190), n(B4, 195), n(A4, 195), n(G4, 210), n(B4, 210), n(C5, 300),
                // Segunda estrofa más dulce en octava superior
                n(C4, 190), n(C4, 190), n(C5, 280), n(A4, 190), n(F4, 190), n(G4, 280),
                n(E4, 190), n(C4, 190), n(F4, 220), n(G4, 220), n(A4, 220), n(G4, 260),
                n(C4, 190), n(C4, 190), n(C5, 280), n(A4, 190), n(F4, 190), n(G4, 260),
                n(E4, 190), n(C4, 190), n(F4, 210), n(E4, 210), n(D4, 210), n(C4, 340)
            )
        ),

        // 22. Sinfonía del Nuevo Mundo (Largo) — Antonín Dvořák (1893) — Extendida
        CancionDominioPublico(
            id = "nuevo_mundo",
            titulo = "New World Symphony",
            origen = "Dvořák",
            notas = listOf(
                n(E4, 250), n(G4, 180), n(G4, 280), n(E4, 250), n(D4, 180), n(C4, 300),
                n(D4, 210), n(E4, 210), n(G4, 210), n(E4, 210), n(D4, 320),
                n(E4, 250), n(G4, 180), n(G4, 280), n(E4, 250), n(D4, 180), n(C4, 300),
                n(D4, 210), n(E4, 210), n(D4, 210), n(C4, 210), n(C4, 320),
                // Sección central lírica
                n(A4, 250), n(C5, 220), n(C5, 260), n(B4, 220), n(G4, 220), n(A4, 280),
                n(A4, 240), n(C5, 220), n(B4, 220), n(G4, 240), n(A4, 300),
                n(E4, 240), n(G4, 180), n(G4, 280), n(E4, 240), n(D4, 180), n(C4, 340)
            )
        ),

        // 23. Cumpleaños Feliz (Dominio Público) — Completa x2 tonalidades
        CancionDominioPublico(
            id = "cumpleanos_feliz",
            titulo = "Happy Birthday",
            origen = "Traditional",
            notas = listOf(
                n(C4, 170), n(C4, 150), n(D4, 230), n(C4, 230), n(F4, 230), n(E4, 320),
                n(C4, 170), n(C4, 150), n(D4, 230), n(C4, 230), n(G4, 230), n(F4, 320),
                n(C4, 170), n(C4, 150), n(C5, 230), n(A4, 230), n(F4, 230), n(E4, 230), n(D4, 300),
                n(Bb4, 170), n(Bb4, 150), n(A4, 230), n(F4, 230), n(G4, 230), n(F4, 340),
                // Repetición festiva en Sol mayor
                n(D4, 170), n(D4, 150), n(E4, 230), n(D4, 230), n(G4, 230), n(Fs4, 320),
                n(D4, 170), n(D4, 150), n(E4, 230), n(D4, 230), n(A4, 230), n(G4, 320),
                n(D4, 170), n(D4, 150), n(D5, 230), n(B4, 230), n(G4, 230), n(Fs4, 230), n(E4, 300),
                n(C5, 170), n(C5, 150), n(B4, 230), n(G4, 230), n(A4, 230), n(G4, 360)
            )
        ),

        // 24. Flor de Jazmín (Mo Li Hua / 茉莉花) — Tradicional China (s. XVIII) — Completa
        CancionDominioPublico(
            id = "mo_li_hua",
            titulo = "Mo Li Hua (茉莉花)",
            origen = "China",
            notas = listOf(
                n(E5, 220), n(E5, 170), n(G5, 170), n(A5, 170), n(C6, 170), n(C6, 170), n(A5, 170), n(G5, 270),
                n(G5, 180), n(A5, 180), n(G5, 280),
                n(E5, 220), n(E5, 170), n(G5, 170), n(A5, 170), n(C6, 170), n(C6, 170), n(A5, 170), n(G5, 270),
                n(G5, 180), n(A5, 180), n(G5, 280),
                n(G5, 210), n(G5, 210), n(G5, 210), n(E5, 175), n(G5, 175), n(A5, 210), n(A5, 210), n(G5, 280),
                n(E5, 195), n(D5, 175), n(E5, 175), n(G5, 195), n(E5, 175), n(D5, 175), n(C5, 300),
                n(D5, 190), n(E5, 190), n(G5, 220), n(E5, 190), n(D5, 190), n(C5, 260),
                n(D5, 190), n(C5, 190), n(A4, 220), n(C5, 200), n(D5, 200), n(C5, 340)
            )
        ),

        // 25. Nubes Persiguiendo la Luna (彩云追月) — Tradicional China — Extendida
        CancionDominioPublico(
            id = "nubes_luna",
            titulo = "Colorful Clouds (彩云追月)",
            origen = "China",
            notas = listOf(
                n(G4, 210), n(C5, 195), n(D5, 195), n(E5, 230), n(G5, 195), n(E5, 195), n(D5, 230),
                n(C5, 195), n(D5, 195), n(E5, 195), n(D5, 195), n(C5, 195), n(A4, 250),
                n(G4, 195), n(A4, 195), n(C5, 210), n(D5, 210), n(E5, 210), n(G5, 230), n(A5, 250),
                n(G5, 195), n(E5, 195), n(D5, 195), n(C5, 280),
                // Desarrollo pentatónico luminoso
                n(E5, 200), n(G5, 200), n(A5, 220), n(C6, 250), n(A5, 200), n(G5, 200), n(E5, 240),
                n(D5, 200), n(E5, 200), n(G5, 220), n(E5, 200), n(D5, 200), n(C5, 260),
                n(A4, 200), n(C5, 200), n(D5, 200), n(E5, 220), n(D5, 200), n(C5, 340)
            )
        ),

        // 26. Sakura Sakura (さくらさくら) — Tradicional Japonesa — Completa
        CancionDominioPublico(
            id = "sakura",
            titulo = "Sakura Sakura (さくら)",
            origen = "Japan",
            notas = listOf(
                n(A4, 230), n(A4, 230), n(B4, 300), n(A4, 230), n(A4, 230), n(B4, 300),
                n(A4, 195), n(B4, 195), n(C5, 195), n(B4, 195), n(A4, 195), n(B4, 175), n(A4, 175), n(F4, 300),
                n(E4, 230), n(C4, 230), n(E4, 230), n(F4, 230), n(E4, 230), n(E4, 175), n(C4, 175), n(B3, 300),
                n(A4, 230), n(B4, 230), n(C5, 230), n(B4, 230), n(A4, 210), n(F4, 210), n(E4, 300),
                // Coda tradicional (Iza ya, iza ya, mi ni yukan)
                n(A4, 230), n(A4, 230), n(B4, 300), n(A4, 230), n(A4, 230), n(B4, 300),
                n(E4, 220), n(F4, 220), n(B4, 195), n(A4, 195), n(F4, 220), n(E4, 340)
            )
        ),

        // 27. Arirang (아리랑) — Tradicional Coreana — Completa
        CancionDominioPublico(
            id = "arirang",
            titulo = "Arirang (아리랑)",
            origen = "Korea",
            notas = listOf(
                n(G4, 230), n(A4, 195), n(G4, 230), n(A4, 195), n(C5, 230), n(D5, 195), n(E5, 250), n(D5, 230),
                n(C5, 195), n(D5, 195), n(C5, 195), n(A4, 195), n(G4, 300),
                n(G4, 230), n(A4, 195), n(C5, 230), n(D5, 195), n(E5, 250), n(G5, 210), n(E5, 210), n(D5, 210),
                n(C5, 210), n(A4, 210), n(G4, 300),
                // Estrofa alta
                n(G5, 230), n(G5, 210), n(G5, 230), n(E5, 210), n(D5, 230), n(C5, 210), n(D5, 260),
                n(E5, 210), n(G5, 210), n(E5, 210), n(D5, 210), n(C5, 230), n(A4, 210), n(G4, 340)
            )
        ),

        // 28. Doraji Taryeong (도라지 타령) — Tradicional Coreana — Extendida
        CancionDominioPublico(
            id = "doraji",
            titulo = "Doraji Taryeong (도라지)",
            origen = "Korea",
            notas = listOf(
                n(A4, 210), n(A4, 210), n(A4, 210), n(C5, 195), n(D5, 230), n(E5, 250),
                n(D5, 195), n(C5, 195), n(A4, 230), n(G4, 230), n(E4, 260),
                n(E4, 195), n(G4, 195), n(A4, 210), n(C5, 210), n(A4, 210), n(G4, 210), n(E4, 280),
                // Segunda parte tradicional
                n(A4, 200), n(C5, 200), n(D5, 200), n(E5, 240), n(G5, 220), n(E5, 200), n(D5, 220),
                n(C5, 200), n(D5, 200), n(C5, 200), n(A4, 220), n(G4, 200), n(E4, 220),
                n(G4, 200), n(A4, 220), n(C5, 200), n(A4, 220), n(G4, 200), n(E4, 340)
            )
        ),

        // 29. Raga Bhupali (राग भूपाली) — Clásica Tradicional India — Extendida (Alap + Gat)
        CancionDominioPublico(
            id = "raga_bhupali",
            titulo = "Raga Bhupali (राग भूपाली)",
            origen = "India",
            notas = listOf(
                n(C4, 220), n(D4, 200), n(E4, 220), n(G4, 220), n(A4, 220), n(C5, 270),
                n(A4, 200), n(G4, 220), n(E4, 200), n(G4, 220), n(A4, 220), n(C5, 250),
                n(D5, 210), n(E5, 250), n(D5, 200), n(C5, 220), n(A4, 200), n(G4, 220),
                n(E4, 220), n(D4, 200), n(E4, 220), n(D4, 200), n(C4, 280),
                // Desarrollo Taan ágil en pentatónica Bhupali
                n(C4, 170), n(D4, 170), n(E4, 170), n(G4, 170), n(E4, 170), n(G4, 170), n(A4, 170), n(C5, 220),
                n(E5, 180), n(D5, 180), n(C5, 180), n(A4, 180), n(G4, 180), n(E4, 180), n(D4, 180), n(C4, 340)
            )
        ),

        // 30. Raga Yaman (राग यमन) — Clásica Tradicional India — Extendida
        CancionDominioPublico(
            id = "raga_yaman",
            titulo = "Raga Yaman (राग यमन)",
            origen = "India",
            notas = listOf(
                n(B3, 210), n(D4, 210), n(E4, 230), n(Fs4, 230), n(G4, 250),
                n(Fs4, 200), n(E4, 210), n(D4, 210), n(E4, 230), n(Fs4, 230), n(A4, 230), n(B4, 250), n(C5, 280),
                n(B4, 210), n(A4, 210), n(G4, 230), n(Fs4, 210), n(E4, 230), n(D4, 210), n(C4, 280),
                // Frase ascendente hacia octava superior (Tar Saptak)
                n(E4, 180), n(Fs4, 180), n(G4, 180), n(A4, 180), n(B4, 180), n(C5, 200), n(D5, 200), n(E5, 240),
                n(D5, 190), n(C5, 190), n(B4, 190), n(A4, 190), n(G4, 190), n(Fs4, 190), n(E4, 190), n(D4, 190), n(C4, 340)
            )
        ),

        // 31. Korobeiniki (Коробейники) — Folclórica Rusa (s. XIX) — Completa A + B
        CancionDominioPublico(
            id = "korobeiniki",
            titulo = "Korobeiniki (Коробейники)",
            origen = "Russia",
            notas = listOf(
                n(E5, 210), n(B4, 155), n(C5, 155), n(D5, 210), n(C5, 155), n(B4, 155),
                n(A4, 210), n(A4, 155), n(C5, 155), n(E5, 210), n(D5, 155), n(C5, 155),
                n(B4, 230), n(C5, 155), n(D5, 210), n(E5, 210),
                n(C5, 210), n(A4, 210), n(A4, 260),
                n(D5, 210), n(F5, 155), n(A5, 210), n(G5, 155), n(F5, 155),
                n(E5, 230), n(C5, 155), n(E5, 210), n(D5, 155), n(C5, 155),
                n(B4, 210), n(B4, 155), n(C5, 155), n(D5, 210), n(E5, 210), n(C5, 210), n(A4, 210), n(A4, 280),
                // Parte B lírica
                n(E5, 260), n(C5, 260), n(D5, 260), n(B4, 260), n(C5, 260), n(A4, 260), n(Gs4, 260), n(B4, 260),
                n(E5, 260), n(C5, 260), n(D5, 260), n(B4, 260), n(C5, 200), n(E5, 200), n(A5, 260), n(Gs5, 340)
            )
        ),

        // 32. Kalinka (Калинка) — Ivan Larionov (1860, Rusia) — Completa
        CancionDominioPublico(
            id = "kalinka",
            titulo = "Kalinka (Калинка)",
            origen = "Russia",
            notas = listOf(
                n(Fs5, 250), n(E5, 175), n(D5, 175), n(E5, 175), n(B4, 230),
                n(D5, 175), n(E5, 175), n(Fs5, 210), n(E5, 175), n(D5, 175), n(Cs5, 230),
                n(Cs5, 175), n(D5, 175), n(E5, 210), n(D5, 175), n(Cs5, 175), n(B4, 260),
                n(Fs5, 165), n(E5, 165), n(D5, 165), n(Cs5, 165), n(B4, 240),
                // Estribillo acelerado
                n(D5, 160), n(E5, 160), n(Fs5, 180), n(Fs5, 160), n(G5, 160), n(Fs5, 160), n(E5, 180),
                n(Cs5, 160), n(D5, 160), n(E5, 180), n(E5, 160), n(Fs5, 160), n(E5, 160), n(D5, 180),
                n(B4, 170), n(D5, 170), n(Fs5, 200), n(E5, 170), n(D5, 170), n(Cs5, 170), n(B4, 320)
            )
        ),

        // 33. Lamma Bada Yatathanna (لما بدا يتثنى) — Clásico Árabe / Andalusí — Extendida
        CancionDominioPublico(
            id = "lamma_bada",
            titulo = "Lamma Bada (لما بدا)",
            origen = "Arabic",
            notas = listOf(
                n(D4, 195), n(E4, 195), n(F4, 210), n(Gs4, 230), n(A4, 250),
                n(Gs4, 195), n(F4, 195), n(E4, 210), n(F4, 195), n(Gs4, 195), n(A4, 250),
                n(Bb4, 210), n(A4, 195), n(Gs4, 210), n(F4, 195), n(E4, 210), n(D4, 280),
                // Respuesta ornamental Hijaz
                n(A4, 200), n(Bb4, 200), n(C5, 220), n(D5, 250), n(C5, 200), n(Bb4, 200), n(A4, 240),
                n(Gs4, 200), n(A4, 200), n(Bb4, 200), n(A4, 200), n(Gs4, 200), n(F4, 200), n(E4, 200), n(D4, 340)
            )
        ),

        // 34. Tarantella Napoletana — Tradicional Italiana — Extendida
        CancionDominioPublico(
            id = "tarantella",
            titulo = "Tarantella Napoletana",
            origen = "Italy",
            notas = listOf(
                n(E5, 155), n(A4, 155), n(E5, 155), n(A4, 155), n(E5, 155), n(F5, 155), n(E5, 155), n(D5, 155),
                n(C5, 175), n(A4, 155), n(B4, 155), n(C5, 155), n(B4, 155), n(A4, 155), n(Gs4, 210),
                n(E5, 155), n(A4, 155), n(E5, 155), n(A4, 155), n(E5, 155), n(F5, 155), n(E5, 155), n(D5, 155),
                n(C5, 175), n(B4, 155), n(A4, 240),
                // Segunda vuelta en Do mayor vibrante
                n(C5, 155), n(D5, 155), n(E5, 175), n(G5, 155), n(F5, 155), n(E5, 155), n(D5, 155), n(C5, 175),
                n(B4, 155), n(C5, 155), n(D5, 175), n(F5, 155), n(E5, 155), n(D5, 155), n(C5, 155), n(B4, 175),
                n(A4, 165), n(C5, 165), n(E5, 180), n(D5, 165), n(C5, 165), n(B4, 165), n(A4, 300)
            )
        ),

        // 35. Greensleeves — Tradicional Inglesa / Celta (s. XVI) — Completa A + B
        CancionDominioPublico(
            id = "greensleeves",
            titulo = "Greensleeves",
            origen = "Celtic",
            notas = listOf(
                n(A4, 195), n(C5, 250), n(D5, 185), n(E5, 230), n(F5, 165), n(E5, 195), n(D5, 250), n(B4, 185),
                n(G4, 230), n(A4, 165), n(B4, 195), n(C5, 250), n(A4, 185), n(A4, 230), n(Gs4, 165), n(A4, 195),
                n(B4, 250), n(Gs4, 195), n(E4, 260),
                n(A4, 195), n(C5, 250), n(D5, 185), n(E5, 230), n(F5, 165), n(E5, 195), n(D5, 250), n(B4, 185),
                n(G4, 230), n(A4, 165), n(B4, 195), n(C5, 220), n(B4, 185), n(A4, 195), n(Gs4, 185), n(Fs4, 185), n(Gs4, 220), n(A4, 280),
                // Estribillo completo
                n(G5, 270), n(G5, 210), n(Fs5, 175), n(E5, 195), n(D5, 250), n(B4, 195), n(G4, 250),
                n(A4, 175), n(B4, 195), n(C5, 230), n(B4, 195), n(A4, 210), n(Gs4, 195), n(A4, 340)
            )
        ),

        // 36. Estrellita (Twinkle, Twinkle Little Star) — Tradicional s. XVIII — Completa
        CancionDominioPublico(
            id = "estrellita",
            titulo = "Twinkle, Twinkle",
            origen = "Traditional",
            notas = listOf(
                n(C4, 200), n(C4, 200), n(G4, 200), n(G4, 200), n(A4, 200), n(A4, 200), n(G4, 280),
                n(F4, 200), n(F4, 200), n(E4, 200), n(E4, 200), n(D4, 200), n(D4, 200), n(C4, 280),
                n(G4, 200), n(G4, 200), n(F4, 200), n(F4, 200), n(E4, 200), n(E4, 200), n(D4, 280),
                n(G4, 200), n(G4, 200), n(F4, 200), n(F4, 200), n(E4, 200), n(E4, 200), n(D4, 280),
                n(C4, 200), n(C4, 200), n(G4, 200), n(G4, 200), n(A4, 200), n(A4, 200), n(G4, 280),
                n(F4, 200), n(F4, 200), n(E4, 200), n(E4, 200), n(D4, 200), n(D4, 200), n(C4, 340)
            )
        )
    )

    // Orden curado empezando por las más reconocibles mundialmente (Para Elisa -> Oda a la Alegría -> ...)
    private val ordenCuradoIds: List<String> = listOf(
        "para_elisa",
        "oda_alegria",
        "serenata_nocturna",
        "canon_re",
        "primavera",
        "bach_cello_1",
        "korobeiniki",
        "variaciones_goldberg",
        "mozart_k550",
        "mo_li_hua",
        "lago_cisnes",
        "sakura",
        "flauta_magica",
        "minueto_sol",
        "arirang",
        "raga_bhupali",
        "verano",
        "marcha_turca",
        "bach_preludio_do",
        "danubio_azul",
        "hada_azucar",
        "otono",
        "bach_toccata",
        "claro_de_luna",
        "invierno",
        "nuevo_mundo",
        "cancion_cuna",
        "nubes_luna",
        "raga_yaman",
        "kalinka",
        "doraji",
        "lamma_bada",
        "tarantella",
        "greensleeves",
        "cumpleanos_feliz",
        "estrellita"
    )

    private val cancionesBaseOrdenadas: List<CancionDominioPublico> by lazy {
        val porId = cancionesBase.associateBy { it.id }
        val ordenadas = ordenCuradoIds.mapNotNull { porId[it] }
        val restantes = cancionesBase.filter { it.id !in ordenCuradoIds }
        ordenadas + restantes
    }

    @Volatile
    private var cancionesExtras: List<CancionDominioPublico> = emptyList()

    val canciones: List<CancionDominioPublico>
        get() = cancionesBaseOrdenadas + cancionesExtras

    /**
     * Carga melodías adicionales desde assets/melodias_extra.txt (formato compacto y escalable a 300+ obras).
     */
    fun cargarExtrasDesdeAssets(context: Context) {
        if (cancionesExtras.isNotEmpty()) return
        runCatching {
            val texto = context.assets.open("melodias_extra.txt").bufferedReader(Charsets.UTF_8).use { it.readText() }
            cancionesExtras = parsearCatalogoTexto(texto)
        }
    }

    /**
     * Parsea el catálogo compacto de melodías (usable tanto en Android como en tests unitarios JVM).
     */
    fun parsearCatalogoTexto(texto: String): List<CancionDominioPublico> {
        val resultado = mutableListOf<CancionDominioPublico>()
        var idActual: String? = null
        var catActual = CategoriaMelodia.CLASICA
        var anioActual: Int? = null
        var notasActuales = emptyList<NotaMelodia>()
        var textosActuales = mutableMapOf<String, Pair<String, String>>()

        fun volcarSiValida() {
            val id = idActual ?: return
            if (notasActuales.isNotEmpty()) {
                val enPar = textosActuales["en"] ?: textosActuales.values.firstOrNull() ?: (id to "")
                resultado.add(
                    CancionDominioPublico(
                        id = id,
                        titulo = enPar.first,
                        origen = enPar.second,
                        notas = notasActuales,
                        categoriaExplicita = catActual,
                        titulosLocalizados = textosActuales.toMap(),
                        anioDominioPublico = anioActual
                    )
                )
            }
        }

        texto.lineSequence().forEach { lineaBruta ->
            val linea = lineaBruta.trim()
            if (linea.isEmpty() || linea.startsWith("#")) return@forEach
            if (linea.startsWith("[") && linea.endsWith("]")) {
                volcarSiValida()
                idActual = linea.substring(1, linea.length - 1).trim()
                catActual = CategoriaMelodia.CLASICA
                anioActual = null
                notasActuales = emptyList()
                textosActuales = mutableMapOf()
            } else if (idActual != null && linea.contains("=")) {
                val idx = linea.indexOf('=')
                val clave = linea.substring(0, idx).trim()
                val valor = linea.substring(idx + 1).trim()
                when (clave) {
                    "cat" -> catActual = runCatching { CategoriaMelodia.valueOf(valor.uppercase(Locale.ROOT)) }
                        .getOrDefault(CategoriaMelodia.CLASICA)
                    "year" -> anioActual = valor.toIntOrNull()
                    "notes" -> notasActuales = parsearNotas(valor)
                    else -> {
                        val partes = valor.split("|", limit = 2)
                        if (partes.size == 2) {
                            textosActuales[clave] = partes[0].trim() to partes[1].trim()
                        }
                    }
                }
            }
        }
        volcarSiValida()
        return resultado
    }

    /**
     * Convierte notación compacta "E5:180 Eb5:180 C#4:220" en lista de [NotaMelodia] con frecuencia exacta (A4=440Hz).
     */
    fun parsearNotas(cadena: String): List<NotaMelodia> {
        return cadena.split(Regex("\\s+")).mapNotNull { token ->
            if (token.isBlank()) return@mapNotNull null
            val partes = token.split(":")
            val notaStr = partes[0].trim()
            val dur = partes.getOrNull(1)?.toIntOrNull()?.coerceIn(100, 500) ?: 200
            val freq = notaAFrecuenciaHz(notaStr) ?: return@mapNotNull null
            NotaMelodia(freq, dur)
        }
    }

    /**
     * Convierte un nombre de nota científica (p.ej. "A4", "Eb5", "Fs4", "C#5") a Hz (temperamento igual A4=440Hz).
     */
    fun notaAFrecuenciaHz(nota: String): Double? {
        val m = Regex("^([A-Ga-g])([#sb]?)([2-7])$").matchEntire(nota) ?: return null
        val letra = m.groupValues[1].uppercase(Locale.ROOT)
        val alteracion = m.groupValues[2]
        val octava = m.groupValues[3].toInt()
        val semitonoBase = when (letra) {
            "C" -> 0
            "D" -> 2
            "E" -> 4
            "F" -> 5
            "G" -> 7
            "A" -> 9
            "B" -> 11
            else -> return null
        }
        val offset = when (alteracion) {
            "#", "s" -> 1
            "b" -> -1
            else -> 0
        }
        val midi = (octava + 1) * 12 + semitonoBase + offset
        return 440.0 * 2.0.pow((midi - 69) / 12.0)
    }

    // Alias enharmónicos para lectura musical clara en Fa menor (Invierno)
    private fun Db5OrCs5() = Cs5
    private fun Ab4OrGs4() = Gs4
    private fun Ab5OrGs5() = Gs5

    fun buscarPorId(id: String): CancionDominioPublico? = canciones.find { it.id == id }

    /**
     * Genera 4 opciones barajadas para el mini-quiz "¿Qué melodía suena?":
     * la canción real actual + 3 distractores distintos.
     */
    fun obtenerOpcionesQuiz(cancionActual: CancionDominioPublico): List<CancionDominioPublico> {
        val distractores = canciones
            .filter { it.id != cancionActual.id }
            .shuffled()
            .take(3)
        return (distractores + cancionActual).shuffled()
    }
}
