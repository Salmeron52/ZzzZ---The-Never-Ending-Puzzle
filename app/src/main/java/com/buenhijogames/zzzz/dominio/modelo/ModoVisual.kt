package com.buenhijogames.zzzz.dominio.modelo

import androidx.annotation.StringRes
import com.buenhijogames.zzzz.R

/**
 * Representa los diferentes modos visuales disponibles en el juego.
 * Sealed interface para garantizar exhaustividad en when expressions.
 * 
 * Cada modo visual define cómo se renderizan las fichas y el tablero:
 * - Clásico: Fichas sólidas con colores (modo por defecto)
 * - Neon: Fichas transparentes con bordes de neón brillantes (optimizado para OLED)
 * - Gradiente: Fichas con gradientes de color suaves y vibrantes
 * - Cristal: Fichas con efecto glassmorphism (semi-transparentes con bordes brillantes)
 */
sealed interface ModoVisual {
    val id: String
    @get:StringRes
    val nombreRes: Int
    
    /**
     * Modo visual clásico con fichas sólidas de colores.
     * Este es el modo por defecto y preserva la apariencia original del juego.
     */
    data object Clasico : ModoVisual {
        override val id = "clasico"
        override val nombreRes = R.string.visual_mode_classic
    }
    
    /**
     * Modo visual neon con fichas transparentes y bordes brillantes.
     * Optimizado para pantallas OLED con fondo negro puro.
     */
    data object Neon : ModoVisual {
        override val id = "neon"
        override val nombreRes = R.string.visual_mode_neon
    }
    
    /**
     * Modo visual gradiente con fichas con gradientes de color.
     * Proporciona una experiencia visual moderna y atractiva.
     */
    data object Gradiente : ModoVisual {
        override val id = "gradiente"
        override val nombreRes = R.string.visual_mode_gradient
    }
    
    /**
     * Modo visual cristal con efecto glassmorphism.
     * Fichas semi-transparentes con bordes brillantes y colores pastel.
     * Inspirado en el diseño moderno de iOS.
     */
    data object Cristal : ModoVisual {
        override val id = "cristal"
        override val nombreRes = R.string.visual_mode_crystal
    }
    
    /**
     * Modo visual caramelo con colores vibrantes y vivos.
     * Fichas sólidas con un toque colorido y brillante.
     */
    data object Caramelo : ModoVisual {
        override val id = "caramelo"
        override val nombreRes = R.string.visual_mode_caramelo
    }
    
    /**
     * Modo visual burbuja con apariencia de pompas de jabón o agua.
     * Fichas circulares, translúcidas y con bordes brillantes.
     */
    data object Burbuja : ModoVisual {
        override val id = "burbuja"
        override val nombreRes = R.string.visual_mode_burbuja
    }
    
    /**
     * Modo visual retro 8-bit con apariencia de videojuego clásico.
     * Fichas cuadradas, colores pixel-art y fuentes monospace.
     */
    data object Retro : ModoVisual {
        override val id = "retro"
        override val nombreRes = R.string.visual_mode_retro
    }

    /**
     * Modo visual blanco puro: equivalente en blanco absoluto al modo OLED/Neón.
     * Fondo totalmente blanco (#FFFFFF) donde solo se muestran bordes nítidos y letras.
     */
    data object BlancoPuro : ModoVisual {
        override val id = "blanco_puro"
        override val nombreRes = R.string.visual_mode_pure_white
    }

    /**
     * Modo visual galaxia con fondo cósmico y fichas con gradientes estelares.
     */
    data object Galaxia : ModoVisual {
        override val id = "galaxia"
        override val nombreRes = R.string.visual_mode_galaxy
    }

    /**
     * Modo visual papel/origami con estética minimalista cálida y paleta botánica.
     */
    data object Papel : ModoVisual {
        override val id = "papel"
        override val nombreRes = R.string.visual_mode_paper
    }

    /**
     * Modo visual terminal CRT con fósforo verde/ámbar y tipografía monoespaciada.
     */
    data object Terminal : ModoVisual {
        override val id = "terminal"
        override val nombreRes = R.string.visual_mode_terminal
    }

    /**
     * Modo visual atardecer con colores cálidos crepusculares.
     */
    data object Atardecer : ModoVisual {
        override val id = "atardecer"
        override val nombreRes = R.string.visual_mode_sunset
    }

    /**
     * Modo visual océano con profundidades aguamarina y ondas suaves.
     */
    data object Oceano : ModoVisual {
        override val id = "oceano"
        override val nombreRes = R.string.visual_mode_ocean
    }

    /**
     * Modo visual bosque con paleta botánica orgánica relajante.
     */
    data object Bosque : ModoVisual {
        override val id = "bosque"
        override val nombreRes = R.string.visual_mode_forest
    }

    /**
     * Modo visual dorado Art Déco con marcos de oro sobre ónix.
     */
    data object Dorado : ModoVisual {
        override val id = "dorado"
        override val nombreRes = R.string.visual_mode_gold
    }

    /**
     * Modo visual fantasía con gemas arcanas, marco dorado élfico y destellos mágicos.
     */
    data object Fantasia : ModoVisual {
        override val id = "fantasia"
        override val nombreRes = R.string.visual_mode_fantasy
    }

    /**
     * Modo visual dibujos animados estilo cómic/cel-shading con contornos gruesos y colores pop.
     */
    data object Dibujos : ModoVisual {
        override val id = "dibujos"
        override val nombreRes = R.string.visual_mode_cartoon
    }

    /**
     * Modo visual ciencia ficción estilo HUD holográfico con paneles biselados.
     */
    data object CienciaFiccion : ModoVisual {
        override val id = "ciencia_ficcion"
        override val nombreRes = R.string.visual_mode_scifi
    }

    /**
     * Modo visual vitral estilo vidriera gótica con contornos de plomo y luz coloreada.
     */
    data object Vitral : ModoVisual {
        override val id = "vitral"
        override val nombreRes = R.string.visual_mode_stained_glass
    }

    /**
     * Modo visual steampunk con placas de latón/cobre y remaches en las esquinas.
     */
    data object Steampunk : ModoVisual {
        override val id = "steampunk"
        override val nombreRes = R.string.visual_mode_steampunk
    }

    /**
     * Modo visual acuarela con manchas suaves sobre papel artístico.
     */
    data object Acuarela : ModoVisual {
        override val id = "acuarela"
        override val nombreRes = R.string.visual_mode_watercolor
    }

    /**
     * Modo visual alto contraste accesible para daltonismo con símbolos geométricos.
     */
    data object AltoContraste : ModoVisual {
        override val id = "alto_contraste"
        override val nombreRes = R.string.visual_mode_high_contrast
    }
    
    companion object {
        /**
         * Deserializa un modo visual desde su identificador.
         * Usa fallback seguro a Clásico si el ID no es reconocido.
         * 
         * @param id Identificador del modo visual
         * @return Modo visual correspondiente o Clásico si no se reconoce
         */
        fun fromId(id: String): ModoVisual = when (id) {
            Clasico.id -> Clasico
            Neon.id -> Neon
            BlancoPuro.id -> BlancoPuro
            Gradiente.id -> Gradiente
            Cristal.id -> Cristal
            Caramelo.id -> Caramelo
            Burbuja.id -> Burbuja
            Retro.id -> Retro
            Galaxia.id -> Galaxia
            Papel.id -> Papel
            Terminal.id -> Terminal
            Atardecer.id -> Atardecer
            Oceano.id -> Oceano
            Bosque.id -> Bosque
            Dorado.id -> Dorado
            Fantasia.id -> Fantasia
            Dibujos.id -> Dibujos
            CienciaFiccion.id -> CienciaFiccion
            Vitral.id -> Vitral
            Steampunk.id -> Steampunk
            Acuarela.id -> Acuarela
            AltoContraste.id -> AltoContraste
            else -> Clasico // Fallback seguro para IDs desconocidos
        }
        
        /**
         * Retorna la lista de todos los modos visuales disponibles.
         * 
         * @return Lista inmutable de todos los modos visuales
         */
        fun valores(): List<ModoVisual> = listOf(
            Clasico,
            Neon,
            BlancoPuro,
            Gradiente,
            Cristal,
            Caramelo,
            Burbuja,
            Retro,
            Galaxia,
            Papel,
            Terminal,
            Atardecer,
            Oceano,
            Bosque,
            Dorado,
            Fantasia,
            Dibujos,
            CienciaFiccion,
            Vitral,
            Steampunk,
            Acuarela,
            AltoContraste
        )
    }
}
