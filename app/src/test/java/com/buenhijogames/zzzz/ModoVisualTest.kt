package com.buenhijogames.zzzz

import com.buenhijogames.zzzz.dominio.modelo.ModoVisual
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ModoVisualTest {

    @Test
    fun `todos los modos visuales tienen ids unicos y deserializan correctamente`() {
        val modos = ModoVisual.valores()
        assertEquals(22, modos.size)

        val idsUnicos = modos.map { it.id }.toSet()
        assertEquals(modos.size, idsUnicos.size)

        modos.forEach { modo ->
            assertEquals(modo, ModoVisual.fromId(modo.id))
        }
    }

    @Test
    fun `fromId desconocido hace fallback seguro a Clasico`() {
        assertEquals(ModoVisual.Clasico, ModoVisual.fromId("modo_inexistente"))
        assertEquals(ModoVisual.Clasico, ModoVisual.fromId(""))
    }

    @Test
    fun `incluye modo BlancoPuro y nuevos modos creativos`() {
        val modos = ModoVisual.valores()
        assertTrue(modos.contains(ModoVisual.BlancoPuro))
        assertTrue(modos.contains(ModoVisual.Galaxia))
        assertTrue(modos.contains(ModoVisual.Papel))
        assertTrue(modos.contains(ModoVisual.Terminal))
        assertTrue(modos.contains(ModoVisual.Atardecer))
        assertTrue(modos.contains(ModoVisual.Oceano))
        assertTrue(modos.contains(ModoVisual.Bosque))
        assertTrue(modos.contains(ModoVisual.Dorado))
        assertTrue(modos.contains(ModoVisual.Fantasia))
        assertTrue(modos.contains(ModoVisual.Dibujos))
        assertTrue(modos.contains(ModoVisual.CienciaFiccion))
        assertTrue(modos.contains(ModoVisual.Vitral))
        assertTrue(modos.contains(ModoVisual.Steampunk))
        assertTrue(modos.contains(ModoVisual.Acuarela))
        assertTrue(modos.contains(ModoVisual.AltoContraste))
    }
}
