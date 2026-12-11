package com.buenhijogames.zzzz

import com.buenhijogames.zzzz.presentacion.util.MelodiasMovimiento
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MelodiasMovimientoTest {

    @Test
    fun `todas las melodias tienen ids unicos y notas validas`() {
        val canciones = MelodiasMovimiento.canciones
        assertTrue("Debe haber al menos 25 melodías de dominio público", canciones.size >= 25)

        val ids = canciones.map { it.id }.toSet()
        assertEquals(canciones.size, ids.size)
        assertTrue(!ids.contains(MelodiasMovimiento.ID_NINGUNA))
        assertTrue(!ids.contains(MelodiasMovimiento.ID_ALEATORIA))

        canciones.forEach { cancion ->
            assertTrue("${cancion.id} debe tener al menos 12 notas", cancion.notas.size >= 12)
            assertTrue(cancion.notas.all { it.frecuenciaHz in 100.0..2000.0 && it.duracionMs in 100..500 })
            assertNotNull(MelodiasMovimiento.buscarPorId(cancion.id))
        }
    }
}
