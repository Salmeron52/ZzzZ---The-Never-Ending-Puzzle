package com.buenhijogames.zzzz.presentacion.util

/**
 * Nota individual de una melodía reproducible al mover fichas.
 */
data class NotaMelodia(
    val frecuenciaHz: Double,
    val duracionMs: Int = 210
)

/**
 * Melodía 100% de dominio público (sin derechos de autor) que avanza nota a nota en cada movimiento.
 */
data class CancionDominioPublico(
    val id: String,
    val titulo: String,
    val origen: String,
    val notas: List<NotaMelodia>
)

/**
 * Catálogo de 27 melodías de dominio público de distintas culturas y épocas.
 * Por defecto el modo está desactivado (ID_NINGUNA) para preservar los sonidos actuales.
 */
object MelodiasMovimiento {
    const val ID_NINGUNA = "ninguna"
    const val ID_ALEATORIA = "aleatoria"

    // Frecuencias en temperamento igual (A4 = 440 Hz)
    private const val G3 = 196.00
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

    private fun n(freq: Double, dur: Int = 200) = NotaMelodia(freq, dur)

    val canciones: List<CancionDominioPublico> = listOf(
        // 1. Cumpleaños Feliz (Dominio Público)
        CancionDominioPublico(
            id = "cumpleanos_feliz",
            titulo = "Happy Birthday",
            origen = "Tradicional",
            notas = listOf(
                n(C4, 170), n(C4, 150), n(D4, 240), n(C4, 240), n(F4, 240), n(E4, 340),
                n(C4, 170), n(C4, 150), n(D4, 240), n(C4, 240), n(G4, 240), n(F4, 340),
                n(C4, 170), n(C4, 150), n(C5, 240), n(A4, 240), n(F4, 240), n(E4, 240), n(D4, 320),
                n(Bb4, 170), n(Bb4, 150), n(A4, 240), n(F4, 240), n(G4, 240), n(F4, 360)
            )
        ),
        // 2. Pequeña Serenata Nocturna — W. A. Mozart (1787)
        CancionDominioPublico(
            id = "serenata_nocturna",
            titulo = "Eine kleine Nachtmusik",
            origen = "Mozart",
            notas = listOf(
                n(G4, 240), n(D4, 160), n(G4, 240), n(D4, 160),
                n(G4, 160), n(D4, 160), n(G4, 160), n(B4, 160), n(D5, 320),
                n(C5, 240), n(A4, 160), n(C5, 240), n(A4, 160),
                n(C5, 160), n(A4, 160), n(Fs4, 160), n(A4, 160), n(D4, 320),
                n(G4, 200), n(G4, 200), n(B4, 180), n(A4, 180), n(G4, 200), n(G4, 180), n(Fs4, 180), n(Fs4, 280)
            )
        ),
        // 3. Marcha Turca — W. A. Mozart (1783)
        CancionDominioPublico(
            id = "marcha_turca",
            titulo = "Rondo Alla Turca",
            origen = "Mozart",
            notas = listOf(
                n(B4, 150), n(A4, 150), n(Gs4, 150), n(A4, 150), n(C5, 260),
                n(D5, 150), n(C5, 150), n(B4, 150), n(C5, 150), n(E5, 260),
                n(F5, 150), n(E5, 150), n(Eb5, 150), n(E5, 150),
                n(B5, 150), n(A5, 150), n(Gs5, 150), n(A5, 150),
                n(B5, 150), n(A5, 150), n(Gs5, 150), n(A5, 150), n(C6, 300),
                n(A5, 220), n(C6, 220), n(B5, 180), n(A5, 180), n(G5, 180), n(A5, 260)
            )
        ),
        // 4. Para Elisa — L. van Beethoven (1810)
        CancionDominioPublico(
            id = "para_elisa",
            titulo = "Für Elise",
            origen = "Beethoven",
            notas = listOf(
                n(E5, 180), n(Eb5, 180), n(E5, 180), n(Eb5, 180), n(E5, 180), n(B4, 180), n(D5, 180), n(C5, 180), n(A4, 300),
                n(C4, 180), n(E4, 180), n(A4, 180), n(B4, 300),
                n(E4, 180), n(Gs4, 180), n(B4, 180), n(C5, 300),
                n(E4, 180), n(E5, 180), n(Eb5, 180), n(E5, 180), n(Eb5, 180), n(E5, 180), n(B4, 180), n(D5, 180), n(C5, 180), n(A4, 340)
            )
        ),
        // 5. Oda a la Alegría — L. van Beethoven (1824)
        CancionDominioPublico(
            id = "oda_alegria",
            titulo = "Ode to Joy",
            origen = "Beethoven",
            notas = listOf(
                n(E4, 210), n(E4, 210), n(F4, 210), n(G4, 210), n(G4, 210), n(F4, 210), n(E4, 210), n(D4, 210),
                n(C4, 210), n(C4, 210), n(D4, 210), n(E4, 210), n(E4, 260), n(D4, 160), n(D4, 320),
                n(E4, 210), n(E4, 210), n(F4, 210), n(G4, 210), n(G4, 210), n(F4, 210), n(E4, 210), n(D4, 210),
                n(C4, 210), n(C4, 210), n(D4, 210), n(E4, 210), n(D4, 260), n(C4, 160), n(C4, 340)
            )
        ),
        // 6. Claro de Luna — L. van Beethoven (1801)
        CancionDominioPublico(
            id = "claro_de_luna",
            titulo = "Moonlight Sonata",
            origen = "Beethoven",
            notas = listOf(
                n(Gs4, 230), n(Cs5, 230), n(E5, 230), n(Gs4, 230), n(Cs5, 230), n(E5, 230),
                n(Gs4, 230), n(Cs5, 230), n(E5, 230), n(Gs4, 230), n(Cs5, 230), n(E5, 230),
                n(A4, 230), n(Cs5, 230), n(E5, 230), n(A4, 230), n(D5, 230), n(Fs5, 230),
                n(Gs4, 230), n(C5, 230), n(Fs5, 230), n(Gs4, 230), n(Cs5, 230), n(E5, 320)
            )
        ),
        // 7. Canon en Re — Johann Pachelbel (c. 1680)
        CancionDominioPublico(
            id = "canon_re",
            titulo = "Canon in D",
            origen = "Pachelbel",
            notas = listOf(
                n(Fs5, 280), n(E5, 280), n(D5, 280), n(Cs5, 280),
                n(B4, 280), n(A4, 280), n(B4, 280), n(Cs5, 280),
                n(D5, 200), n(Fs5, 200), n(A5, 200), n(G5, 200), n(Fs5, 200), n(D5, 200), n(Fs5, 200), n(E5, 200),
                n(D5, 200), n(B4, 200), n(D5, 200), n(A5, 200), n(G5, 200), n(B5, 200), n(A5, 200), n(G5, 280)
            )
        ),
        // 8. La Primavera (Las Cuatro Estaciones) — Antonio Vivaldi (1725)
        CancionDominioPublico(
            id = "primavera",
            titulo = "Spring (Four Seasons)",
            origen = "Vivaldi",
            notas = listOf(
                n(E4, 200), n(Gs4, 200), n(Gs4, 200), n(Gs4, 200), n(Fs4, 150), n(E4, 150), n(B4, 320),
                n(B4, 150), n(A4, 150), n(Gs4, 200), n(Gs4, 200), n(Gs4, 200), n(Fs4, 150), n(E4, 150), n(B4, 320),
                n(B4, 150), n(A4, 150), n(Gs4, 200), n(A4, 170), n(B4, 200), n(A4, 200), n(Gs4, 200), n(Fs4, 260)
            )
        ),
        // 9. El Lago de los Cisnes — P. I. Chaikovski (1876)
        CancionDominioPublico(
            id = "lago_cisnes",
            titulo = "Swan Lake",
            origen = "Tchaikovsky",
            notas = listOf(
                n(Fs5, 320), n(B4, 180), n(Cs5, 180), n(D5, 180), n(E5, 180), n(Fs5, 260), n(D5, 180), n(Fs5, 260), n(D5, 180),
                n(Fs5, 260), n(B4, 180), n(D5, 180), n(B4, 180), n(G4, 220), n(D5, 220), n(B4, 320),
                n(E5, 200), n(D5, 200), n(Cs5, 200), n(B4, 300)
            )
        ),
        // 10. Danza del Hada de Azúcar — P. I. Chaikovski (1892)
        CancionDominioPublico(
            id = "hada_azucar",
            titulo = "Sugar Plum Fairy",
            origen = "Tchaikovsky",
            notas = listOf(
                n(G5, 170), n(E5, 170), n(G5, 220), n(Fs5, 200), n(Eb5, 200), n(E5, 220),
                n(D5, 160), n(D5, 160), n(D5, 220), n(Cs5, 160), n(Cs5, 160), n(Cs5, 220),
                n(C5, 160), n(C5, 160), n(C5, 220), n(B4, 170), n(E5, 170), n(C5, 170), n(E5, 170), n(B4, 300)
            )
        ),
        // 11. Minueto en Sol — J. S. Bach / C. Petzold (1725)
        CancionDominioPublico(
            id = "minueto_sol",
            titulo = "Minuet in G",
            origen = "Bach",
            notas = listOf(
                n(D5, 240), n(G4, 170), n(A4, 170), n(B4, 170), n(C5, 170), n(D5, 240), n(G4, 220), n(G4, 220),
                n(E5, 240), n(C5, 170), n(D5, 170), n(E5, 170), n(Fs5, 170), n(G5, 240), n(G4, 220), n(G4, 220),
                n(C5, 240), n(D5, 170), n(C5, 170), n(B4, 170), n(A4, 170), n(B4, 240), n(C5, 170), n(B4, 170), n(A4, 170), n(G4, 280)
            )
        ),
        // 12. El Danubio Azul — Johann Strauss II (1866)
        CancionDominioPublico(
            id = "danubio_azul",
            titulo = "The Blue Danube",
            origen = "Strauss",
            notas = listOf(
                n(D4, 200), n(D4, 200), n(Fs4, 200), n(A4, 200), n(A4, 260), n(A5, 200), n(A5, 200), n(Fs5, 200), n(Fs5, 240),
                n(D4, 200), n(D4, 200), n(Fs4, 200), n(A4, 200), n(A4, 260), n(A5, 200), n(A5, 200), n(G5, 200), n(G5, 240),
                n(E4, 200), n(E4, 200), n(G4, 200), n(B4, 200), n(B4, 260), n(B5, 200), n(B5, 200), n(G5, 200), n(G5, 280)
            )
        ),
        // 13. Canción de Cuna — Johannes Brahms (1868)
        CancionDominioPublico(
            id = "cancion_cuna",
            titulo = "Brahms' Lullaby",
            origen = "Brahms",
            notas = listOf(
                n(E4, 190), n(E4, 190), n(G4, 300), n(E4, 190), n(E4, 190), n(G4, 300),
                n(E4, 190), n(G4, 190), n(C5, 240), n(B4, 240), n(A4, 240), n(A4, 220), n(G4, 280),
                n(D4, 190), n(E4, 190), n(F4, 240), n(D4, 220), n(D4, 190), n(E4, 190), n(F4, 280),
                n(D4, 190), n(F4, 190), n(B4, 200), n(A4, 200), n(G4, 220), n(B4, 220), n(C5, 340)
            )
        ),
        // 14. Sinfonía del Nuevo Mundo (Largo) — Antonín Dvořák (1893)
        CancionDominioPublico(
            id = "nuevo_mundo",
            titulo = "New World Symphony",
            origen = "Dvořák",
            notas = listOf(
                n(E4, 260), n(G4, 180), n(G4, 300), n(E4, 260), n(D4, 180), n(C4, 320),
                n(D4, 220), n(E4, 220), n(G4, 220), n(E4, 220), n(D4, 340),
                n(E4, 260), n(G4, 180), n(G4, 300), n(E4, 260), n(D4, 180), n(C4, 320),
                n(D4, 220), n(E4, 220), n(D4, 220), n(C4, 220), n(C4, 360)
            )
        ),
        // 15. Flor de Jazmín (Mo Li Hua / 茉莉花) — Tradicional China (s. XVIII)
        CancionDominioPublico(
            id = "mo_li_hua",
            titulo = "Mo Li Hua (茉莉花)",
            origen = "China",
            notas = listOf(
                n(E5, 220), n(E5, 170), n(G5, 170), n(A5, 170), n(C6, 170), n(C6, 170), n(A5, 170), n(G5, 280),
                n(G5, 180), n(A5, 180), n(G5, 300),
                n(E5, 220), n(E5, 170), n(G5, 170), n(A5, 170), n(C6, 170), n(C6, 170), n(A5, 170), n(G5, 280),
                n(G5, 180), n(A5, 180), n(G5, 300),
                n(G5, 220), n(G5, 220), n(G5, 220), n(E5, 180), n(G5, 180), n(A5, 220), n(A5, 220), n(G5, 300),
                n(E5, 200), n(D5, 180), n(E5, 180), n(G5, 200), n(E5, 180), n(D5, 180), n(C5, 340)
            )
        ),
        // 16. Nubes Persiguiendo la Luna (彩云追月) — Tradicional China
        CancionDominioPublico(
            id = "nubes_luna",
            titulo = "Colorful Clouds (彩云追月)",
            origen = "China",
            notas = listOf(
                n(G4, 220), n(C5, 200), n(D5, 200), n(E5, 240), n(G5, 200), n(E5, 200), n(D5, 240),
                n(C5, 200), n(D5, 200), n(E5, 200), n(D5, 200), n(C5, 200), n(A4, 260),
                n(G4, 200), n(A4, 200), n(C5, 220), n(D5, 220), n(E5, 220), n(G5, 240), n(A5, 260),
                n(G5, 200), n(E5, 200), n(D5, 200), n(C5, 320)
            )
        ),
        // 17. Sakura Sakura (さくらさくら) — Tradicional Japonesa (Periodo Edo)
        CancionDominioPublico(
            id = "sakura",
            titulo = "Sakura Sakura (さくら)",
            origen = "Japan",
            notas = listOf(
                n(A4, 240), n(A4, 240), n(B4, 320), n(A4, 240), n(A4, 240), n(B4, 320),
                n(A4, 200), n(B4, 200), n(C5, 200), n(B4, 200), n(A4, 200), n(B4, 180), n(A4, 180), n(F4, 320),
                n(E4, 240), n(C4, 240), n(E4, 240), n(F4, 240), n(E4, 240), n(E4, 180), n(C4, 180), n(B3, 320),
                n(A4, 240), n(B4, 240), n(C5, 240), n(B4, 240), n(A4, 220), n(F4, 220), n(E4, 340)
            )
        ),
        // 18. Arirang (아리랑) — Tradicional Coreana
        CancionDominioPublico(
            id = "arirang",
            titulo = "Arirang (아리랑)",
            origen = "Korea",
            notas = listOf(
                n(G4, 240), n(A4, 200), n(G4, 240), n(A4, 200), n(C5, 240), n(D5, 200), n(E5, 260), n(D5, 240),
                n(C5, 200), n(D5, 200), n(C5, 200), n(A4, 200), n(G4, 320),
                n(G4, 240), n(A4, 200), n(C5, 240), n(D5, 200), n(E5, 260), n(G5, 220), n(E5, 220), n(D5, 220),
                n(C5, 220), n(A4, 220), n(G4, 340)
            )
        ),
        // 19. Doraji Taryeong (도라지 타령) — Tradicional Coreana
        CancionDominioPublico(
            id = "doraji",
            titulo = "Doraji Taryeong (도라지)",
            origen = "Korea",
            notas = listOf(
                n(A4, 220), n(A4, 220), n(A4, 220), n(C5, 200), n(D5, 240), n(E5, 260),
                n(D5, 200), n(C5, 200), n(A4, 240), n(G4, 240), n(E4, 280),
                n(E4, 200), n(G4, 200), n(A4, 220), n(C5, 220), n(A4, 220), n(G4, 220), n(E4, 300)
            )
        ),
        // 20. Raga Bhupali (राग भूपाली) — Clásica Tradicional India (Sa Re Ga Pa Dha Sa)
        CancionDominioPublico(
            id = "raga_bhupali",
            titulo = "Raga Bhupali (राग भूपाली)",
            origen = "India",
            notas = listOf(
                n(C4, 230), n(D4, 210), n(E4, 230), n(G4, 230), n(A4, 230), n(C5, 280),
                n(A4, 210), n(G4, 230), n(E4, 210), n(G4, 230), n(A4, 230), n(C5, 260),
                n(D5, 220), n(E5, 260), n(D5, 210), n(C5, 230), n(A4, 210), n(G4, 230),
                n(E4, 230), n(D4, 210), n(E4, 230), n(D4, 210), n(C4, 340)
            )
        ),
        // 21. Raga Yaman (राग यमन) — Clásica Tradicional India (con Ma तीव्र / F#)
        CancionDominioPublico(
            id = "raga_yaman",
            titulo = "Raga Yaman (राग यमन)",
            origen = "India",
            notas = listOf(
                n(B3, 220), n(D4, 220), n(E4, 240), n(Fs4, 240), n(G4, 260),
                n(Fs4, 210), n(E4, 220), n(D4, 220), n(E4, 240), n(Fs4, 240), n(A4, 240), n(B4, 260), n(C5, 300),
                n(B4, 220), n(A4, 220), n(G4, 240), n(Fs4, 220), n(E4, 240), n(D4, 220), n(C4, 340)
            )
        ),
        // 22. Korobeiniki (Коробейники) — Folclórica Rusa (s. XIX)
        CancionDominioPublico(
            id = "korobeiniki",
            titulo = "Korobeiniki (Коробейники)",
            origen = "Russia",
            notas = listOf(
                n(E5, 220), n(B4, 160), n(C5, 160), n(D5, 220), n(C5, 160), n(B4, 160),
                n(A4, 220), n(A4, 160), n(C5, 160), n(E5, 220), n(D5, 160), n(C5, 160),
                n(B4, 240), n(C5, 160), n(D5, 220), n(E5, 220),
                n(C5, 220), n(A4, 220), n(A4, 280),
                n(D5, 220), n(F5, 160), n(A5, 220), n(G5, 160), n(F5, 160),
                n(E5, 240), n(C5, 160), n(E5, 220), n(D5, 160), n(C5, 160),
                n(B4, 220), n(B4, 160), n(C5, 160), n(D5, 220), n(E5, 220), n(C5, 220), n(A4, 220), n(A4, 300)
            )
        ),
        // 23. Kalinka (Калинка) — Ivan Larionov (1860, Rusia)
        CancionDominioPublico(
            id = "kalinka",
            titulo = "Kalinka (Калинка)",
            origen = "Russia",
            notas = listOf(
                n(Fs5, 260), n(E5, 180), n(D5, 180), n(E5, 180), n(B4, 240),
                n(D5, 180), n(E5, 180), n(Fs5, 220), n(E5, 180), n(D5, 180), n(Cs5, 240),
                n(Cs5, 180), n(D5, 180), n(E5, 220), n(D5, 180), n(Cs5, 180), n(B4, 280),
                n(Fs5, 170), n(E5, 170), n(D5, 170), n(Cs5, 170), n(B4, 260)
            )
        ),
        // 24. Lamma Bada Yatathanna (لما بدا يتثنى) — Clásico Árabe / Andalusí
        CancionDominioPublico(
            id = "lamma_bada",
            titulo = "Lamma Bada (لما بدا)",
            origen = "Arabic",
            notas = listOf(
                n(D4, 200), n(E4, 200), n(F4, 220), n(Gs4, 240), n(A4, 260),
                n(Gs4, 200), n(F4, 200), n(E4, 220), n(F4, 200), n(Gs4, 200), n(A4, 260),
                n(Bb4, 220), n(A4, 200), n(Gs4, 220), n(F4, 200), n(E4, 220), n(D4, 320)
            )
        ),
        // 25. Tarantella Napoletana — Tradicional Italiana
        CancionDominioPublico(
            id = "tarantella",
            titulo = "Tarantella Napoletana",
            origen = "Italy",
            notas = listOf(
                n(E5, 160), n(A4, 160), n(E5, 160), n(A4, 160), n(E5, 160), n(F5, 160), n(E5, 160), n(D5, 160),
                n(C5, 180), n(A4, 160), n(B4, 160), n(C5, 160), n(B4, 160), n(A4, 160), n(Gs4, 220),
                n(E5, 160), n(A4, 160), n(E5, 160), n(A4, 160), n(E5, 160), n(F5, 160), n(E5, 160), n(D5, 160),
                n(C5, 180), n(B4, 160), n(A4, 260)
            )
        ),
        // 26. Greensleeves — Tradicional Inglesa / Celta (s. XVI)
        CancionDominioPublico(
            id = "greensleeves",
            titulo = "Greensleeves",
            origen = "Celtic",
            notas = listOf(
                n(A4, 200), n(C5, 260), n(D5, 190), n(E5, 240), n(F5, 170), n(E5, 200), n(D5, 260), n(B4, 190),
                n(G4, 240), n(A4, 170), n(B4, 200), n(C5, 260), n(A4, 190), n(A4, 240), n(Gs4, 170), n(A4, 200),
                n(B4, 260), n(Gs4, 200), n(E4, 280),
                n(G5, 280), n(G5, 220), n(Fs5, 180), n(E5, 200), n(D5, 260), n(B4, 200), n(G4, 260)
            )
        ),
        // 27. Estrellita (Twinkle, Twinkle Little Star) — Tradicional s. XVIII
        CancionDominioPublico(
            id = "estrellita",
            titulo = "Twinkle, Twinkle",
            origen = "Traditional",
            notas = listOf(
                n(C4, 210), n(C4, 210), n(G4, 210), n(G4, 210), n(A4, 210), n(A4, 210), n(G4, 300),
                n(F4, 210), n(F4, 210), n(E4, 210), n(E4, 210), n(D4, 210), n(D4, 210), n(C4, 300),
                n(G4, 210), n(G4, 210), n(F4, 210), n(F4, 210), n(E4, 210), n(E4, 210), n(D4, 300),
                n(G4, 210), n(G4, 210), n(F4, 210), n(F4, 210), n(E4, 210), n(E4, 210), n(D4, 300),
                n(C4, 210), n(C4, 210), n(G4, 210), n(G4, 210), n(A4, 210), n(A4, 210), n(G4, 300),
                n(F4, 210), n(F4, 210), n(E4, 210), n(E4, 210), n(D4, 210), n(D4, 210), n(C4, 340)
            )
        )
    )

    fun buscarPorId(id: String): CancionDominioPublico? = canciones.find { it.id == id }
}
