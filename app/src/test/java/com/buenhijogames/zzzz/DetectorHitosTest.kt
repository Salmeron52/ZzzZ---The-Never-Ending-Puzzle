package com.buenhijogames.zzzz

import com.buenhijogames.zzzz.dominio.caso_uso.ConversorLetras
import com.buenhijogames.zzzz.dominio.caso_uso.DetectorHitos
import com.buenhijogames.zzzz.dominio.caso_uso.TipoCelebracion
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DetectorHitosTest {

    private val conversor = ConversorLetras()
    private val detector = DetectorHitos(conversor)

    private fun valorDe(etiqueta: String): Int {
        var total = 0
        for (c in etiqueta) {
            total = total * 26 + (c - 'A' + 1)
        }
        return total
    }

    @Test
    fun `no celebra letras intermedias ni repetidas`() {
        assertNull(detector.evaluarHito(valorDe("M"), valorDe("L"), 1))
        assertNull(detector.evaluarHito(valorDe("AB"), valorDe("AA"), 1))
        assertNull(detector.evaluarHito(valorDe("BZ"), valorDe("BY"), 1))
        assertNull(detector.evaluarHito(valorDe("ZZ"), valorDe("ZY"), 1))
        assertNull(detector.evaluarHito(valorDe("ABZ"), valorDe("ABY"), 1))
        assertNull(detector.evaluarHito(valorDe("Z"), valorDe("Z"), 1))
    }

    @Test
    fun `grandes celebraciones escalan al pasar de 1 a 2, 2 a 3 y 3 a 4 letras`() {
        val aa = detector.evaluarHito(valorDe("AA"), valorDe("Z"), 1)
        val aaa = detector.evaluarHito(valorDe("AAA"), valorDe("ZZ"), 1)
        val aaaa = detector.evaluarHito(valorDe("AAAA"), valorDe("ZZZ"), 1)

        assertNotNull(aa)
        assertNotNull(aaa)
        assertNotNull(aaaa)

        assertEquals(TipoCelebracion.GRANDE, aa?.tipo)
        assertEquals(TipoCelebracion.GRANDE, aaa?.tipo)
        assertEquals(TipoCelebracion.GRANDE, aaaa?.tipo)

        assertTrue(aa!!.nivelIntensidad < aaa!!.nivelIntensidad)
        assertTrue(aaa.nivelIntensidad < aaaa!!.nivelIntensidad)
    }

    @Test
    fun `celebraciones menores solo al conseguir Z por primera vez en cada posicion`() {
        // 1 letra: Z
        val z = detector.evaluarHito(valorDe("Z"), valorDe("Y"), 1)
        assertEquals(TipoCelebracion.MENOR, z?.tipo)
        assertEquals("Z", z?.etiqueta)

        // 2 letras: #Z (AZ) y Z# (ZA)
        val az = detector.evaluarHito(valorDe("AZ"), valorDe("AY"), 1)
        val za = detector.evaluarHito(valorDe("ZA"), valorDe("YZ"), 1)
        assertEquals(TipoCelebracion.MENOR, az?.tipo)
        assertEquals("AZ", az?.etiqueta)
        assertEquals(TipoCelebracion.MENOR, za?.tipo)
        assertEquals("ZA", za?.etiqueta)

        // 3 letras: ##Z (AAZ), #Z# (AZA), Z## (ZAA)
        val aaz = detector.evaluarHito(valorDe("AAZ"), valorDe("AAY"), 1)
        val aza = detector.evaluarHito(valorDe("AZA"), valorDe("AYZ"), 1)
        val zaa = detector.evaluarHito(valorDe("ZAA"), valorDe("YZZ"), 1)
        assertEquals(TipoCelebracion.MENOR, aaz?.tipo)
        assertEquals(TipoCelebracion.MENOR, aza?.tipo)
        assertEquals(TipoCelebracion.MENOR, zaa?.tipo)
    }

    @Test
    fun `ZzzZ dispara celebracion grande maxima`() {
        val zzzz = detector.evaluarHito(DetectorHitos.VALOR_ZZZZ, DetectorHitos.VALOR_ZZZZ - 1, 1)
        assertNotNull(zzzz)
        assertEquals(TipoCelebracion.GRANDE, zzzz?.tipo)
        assertEquals("ZzzZ", zzzz?.etiqueta)
        assertEquals(5, zzzz?.nivelIntensidad)
    }
}
