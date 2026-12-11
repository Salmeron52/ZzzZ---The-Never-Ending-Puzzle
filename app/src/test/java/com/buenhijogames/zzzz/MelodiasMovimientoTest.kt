package com.buenhijogames.zzzz

import com.buenhijogames.zzzz.presentacion.util.MelodiasMovimiento
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MelodiasMovimientoTest {

    @Test
    fun `todas las melodias tienen ids unicos y notas validas y extendidas`() {
        val canciones = MelodiasMovimiento.canciones
        assertTrue("Debe haber al menos 36 melodías de dominio público", canciones.size >= 36)
        assertEquals("para_elisa", canciones.first().id)
        assertEquals(MelodiasMovimiento.ID_SECUENCIA, MelodiasMovimiento.ID_DEFECTO)

        val opcionesQuiz = MelodiasMovimiento.obtenerOpcionesQuiz(canciones.first())
        assertEquals(4, opcionesQuiz.size)
        assertEquals(4, opcionesQuiz.map { it.id }.toSet().size)
        assertTrue(opcionesQuiz.any { it.id == canciones.first().id })

        val ids = canciones.map { it.id }.toSet()
        assertEquals(canciones.size, ids.size)
        assertTrue(!ids.contains(MelodiasMovimiento.ID_NINGUNA))
        assertTrue(!ids.contains(MelodiasMovimiento.ID_ALEATORIA))

        // Verificar obras solicitadas específicamente
        listOf(
            "variaciones_goldberg",
            "bach_cello_1",
            "flauta_magica",
            "mozart_k550",
            "bach_preludio_do",
            "bach_toccata",
            "primavera",
            "verano",
            "otono",
            "invierno"
        ).forEach { idRequerido ->
            assertNotNull("Falta melodía $idRequerido", MelodiasMovimiento.buscarPorId(idRequerido))
        }

        canciones.forEach { cancion ->
            assertTrue("${cancion.id} debe tener al menos 30 notas", cancion.notas.size >= 30)
            assertTrue(
                "${cancion.id} tiene notas fuera de rango",
                cancion.notas.all { it.frecuenciaHz in 120.0..1500.0 && it.duracionMs in 100..500 }
            )
            assertNotNull(MelodiasMovimiento.buscarPorId(cancion.id))
        }
    }
}
