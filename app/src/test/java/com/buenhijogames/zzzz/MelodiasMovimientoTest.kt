package com.buenhijogames.zzzz

import com.buenhijogames.zzzz.presentacion.util.MelodiasMovimiento
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class MelodiasMovimientoTest {

    @Test
    fun `todas las melodias base tienen ids unicos y notas validas y extendidas`() {
        val canciones = MelodiasMovimiento.canciones
        assertTrue("Debe haber al menos 36 melodías base", canciones.size >= 36)
        assertEquals("para_elisa", canciones.first().id)
        assertEquals(MelodiasMovimiento.ID_SECUENCIA, MelodiasMovimiento.ID_DEFECTO)

        val opcionesQuiz = MelodiasMovimiento.obtenerOpcionesQuiz(canciones.first())
        assertEquals(4, opcionesQuiz.size)
        assertEquals(4, opcionesQuiz.map { it.id }.toSet().size)
        assertTrue(opcionesQuiz.any { it.id == canciones.first().id })

        val ids = canciones.map { it.id }.toSet()
        assertEquals(canciones.size, ids.size)
        assertTrue(!ids.contains(MelodiasMovimiento.ID_NINGUNA))
        assertTrue(!ids.contains(MelodiasMovimiento.ID_SECUENCIA))
        assertTrue(!ids.contains(MelodiasMovimiento.ID_ALEATORIA))

        canciones.forEach { cancion ->
            assertTrue("${cancion.id} debe tener al menos 30 notas", cancion.notas.size >= 30)
            assertTrue(
                "${cancion.id} tiene notas fuera de rango",
                cancion.notas.all { it.frecuenciaHz in 120.0..1500.0 && it.duracionMs in 100..500 }
            )
            assertNotNull(MelodiasMovimiento.buscarPorId(cancion.id))
        }
    }

    @Test
    fun `catalogo assets melodias_extra cumple dominio publico 14 idiomas y calidad musical`() {
        val archivo = listOf(
            File("src/main/assets/melodias_extra.txt"),
            File("app/src/main/assets/melodias_extra.txt")
        ).firstOrNull { it.exists() }
        assertNotNull("Debe existir app/src/main/assets/melodias_extra.txt", archivo)

        val extras = MelodiasMovimiento.parsearCatalogoTexto(archivo!!.readText(Charsets.UTF_8))
        assertTrue("Debe haber al menos 264 melodías extra en assets (total >= 300)", extras.size >= 264)
        assertTrue("El catálogo combinado debe alcanzar al menos 300 obras", MelodiasMovimiento.canciones.size + extras.size >= 300)

        val idsBase = MelodiasMovimiento.canciones.map { it.id }.toSet()
        val idsExtras = extras.map { it.id }.toSet()
        assertEquals("No puede haber IDs duplicados en melodias_extra.txt", extras.size, idsExtras.size)
        assertTrue("No puede haber colisión de IDs con las melodías base", idsExtras.intersect(idsBase).isEmpty())

        val idiomasRequeridos = listOf(
            "en", "es", "fr", "de", "it", "pt", "ru",
            "zh", "zh-TW", "ja", "ko", "hi", "bn", "ar"
        )

        extras.forEach { cancion ->
            assertNotNull("${cancion.id} debe especificar year= de dominio público", cancion.anioDominioPublico)
            assertTrue(
                "${cancion.id} debe ser anterior o igual a 1925 para garantizar Dominio Público mundial",
                cancion.anioDominioPublico!! <= 1925
            )
            assertTrue("${cancion.id} debe tener al menos 36 notas", cancion.notas.size >= 36)
            assertTrue(
                "${cancion.id} tiene notas fuera de rango seguro",
                cancion.notas.all { it.frecuenciaHz in 120.0..1500.0 && it.duracionMs in 100..500 }
            )
            idiomasRequeridos.forEach { lang ->
                val par = cancion.titulosLocalizados[lang]
                assertNotNull("${cancion.id} falta traducción para idioma '$lang'", par)
                assertTrue("${cancion.id} título vacío en '$lang'", par!!.first.isNotBlank())
                assertTrue("${cancion.id} origen vacío en '$lang'", par.second.isNotBlank())
            }
        }
    }
}
