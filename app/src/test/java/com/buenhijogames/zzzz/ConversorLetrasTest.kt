package com.buenhijogames.zzzz

import com.buenhijogames.zzzz.dominio.caso_uso.ConversorLetras
import org.junit.Assert.assertEquals
import org.junit.Test

class ConversorLetrasTest {

    private val conversor = ConversorLetras()

    @Test
    fun `valores menores o iguales a cero devuelven cadena vacia`() {
        assertEquals("", conversor.obtenerEtiqueta(0))
        assertEquals("", conversor.obtenerEtiqueta(-5))
    }

    @Test
    fun `convierte alfabeto basico A hasta Z`() {
        assertEquals("A", conversor.obtenerEtiqueta(1))
        assertEquals("B", conversor.obtenerEtiqueta(2))
        assertEquals("Z", conversor.obtenerEtiqueta(26))
    }

    @Test
    fun `convierte base 26 biyectiva de dos y tres letras`() {
        assertEquals("AA", conversor.obtenerEtiqueta(27))
        assertEquals("AZ", conversor.obtenerEtiqueta(52))
        assertEquals("BA", conversor.obtenerEtiqueta(53))
        assertEquals("ZZ", conversor.obtenerEtiqueta(702))
        assertEquals("AAA", conversor.obtenerEtiqueta(703))
    }

    @Test
    fun `caso especial 475254 devuelve ZzzZ`() {
        assertEquals("ZzzZ", conversor.obtenerEtiqueta(475254))
    }
}
