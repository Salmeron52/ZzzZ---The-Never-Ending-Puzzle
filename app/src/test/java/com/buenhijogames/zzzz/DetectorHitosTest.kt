package com.buenhijogames.zzzz

import com.buenhijogames.zzzz.dominio.caso_uso.ConversorLetras
import com.buenhijogames.zzzz.dominio.caso_uso.DetectorHitos
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DetectorHitosTest {

    private val detector = DetectorHitos(ConversorLetras())

    @Test
    fun `no celebra si no supera el maximo anterior de la partida`() {
        assertNull(detector.evaluarHito(valorMaximoNuevo = 26, maxAnteriorPartida = 26, maxHistoricoGlobal = 20))
    }

    @Test
    fun `celebra M por primera vez historica pero no en repeticiones`() {
        val hito = detector.evaluarHito(valorMaximoNuevo = 13, maxAnteriorPartida = 12, maxHistoricoGlobal = 12)
        assertNotNull(hito)
        assertEquals("M", hito?.etiqueta)
        assertTrue(hito?.esPrimeraVezHistorica == true)

        val repetido = detector.evaluarHito(valorMaximoNuevo = 13, maxAnteriorPartida = 12, maxHistoricoGlobal = 13)
        assertNull(repetido)
    }

    @Test
    fun `celebra Z, AA y AB al avanzar desde Z en adelante`() {
        val hitoZ = detector.evaluarHito(valorMaximoNuevo = 26, maxAnteriorPartida = 25, maxHistoricoGlobal = 25)
        assertNotNull(hitoZ)
        assertEquals("Z", hitoZ?.etiqueta)
        assertTrue(hitoZ?.esPrimeraVezHistorica == true)

        val hitoAA = detector.evaluarHito(valorMaximoNuevo = 27, maxAnteriorPartida = 26, maxHistoricoGlobal = 26)
        assertNotNull(hitoAA)
        assertEquals("AA", hitoAA?.etiqueta)
        assertTrue(hitoAA?.esPrimeraVezHistorica == true)

        val hitoABRepetido = detector.evaluarHito(valorMaximoNuevo = 28, maxAnteriorPartida = 27, maxHistoricoGlobal = 30)
        assertNotNull(hitoABRepetido)
        assertEquals("AB", hitoABRepetido?.etiqueta)
        assertFalse(hitoABRepetido?.esPrimeraVezHistorica == true)
    }
}
