package com.buenhijogames.zzzz

import com.buenhijogames.zzzz.dominio.caso_uso.Direccion
import com.buenhijogames.zzzz.dominio.caso_uso.ReglasJuego
import com.buenhijogames.zzzz.dominio.modelo.Ficha
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ReglasJuegoTest {

    private val reglas = ReglasJuego()

    @Test
    fun `inicializarJuego crea tablero 4x4 con exactamente 2 fichas`() {
        val tablero = reglas.inicializarJuego()
        assertEquals(4, tablero.size)
        assertTrue(tablero.all { it.size == 4 })
        val fichas = tablero.flatten().filterNotNull()
        assertEquals(2, fichas.size)
    }

    @Test
    fun `mover izquierda fusiona pares iguales una sola vez por turno`() {
        val fila = listOf(
            Ficha(id = 1, valor = 1),
            Ficha(id = 2, valor = 1),
            Ficha(id = 3, valor = 1),
            Ficha(id = 4, valor = 1)
        )
        val tablero = listOf(
            fila,
            listOf(null, null, null, null),
            listOf(null, null, null, null),
            listOf(null, null, null, null)
        )

        val resultado = reglas.mover(tablero, Direccion.IZQUIERDA)
        assertTrue(resultado.huboMovimiento)
        assertEquals(2, resultado.tablero[0][0]?.valor)
        assertEquals(2, resultado.tablero[0][1]?.valor)
        assertNull(resultado.tablero[0][2])
        assertNull(resultado.tablero[0][3])
        assertEquals(4L, resultado.puntuacionGanada)
    }

    @Test
    fun `mover derecha desplaza y fusiona en el extremo derecho`() {
        val tablero = listOf(
            listOf(Ficha(1, 2), null, Ficha(2, 2), null),
            listOf(null, null, null, null),
            listOf(null, null, null, null),
            listOf(null, null, null, null)
        )

        val resultado = reglas.mover(tablero, Direccion.DERECHA)
        assertTrue(resultado.huboMovimiento)
        assertNull(resultado.tablero[0][0])
        assertNull(resultado.tablero[0][1])
        assertNull(resultado.tablero[0][2])
        assertEquals(3, resultado.tablero[0][3]?.valor)
        assertEquals(3L, resultado.puntuacionGanada)
    }

    @Test
    fun `esFinDeJuego detecta tablero bloqueado y tablero jugable`() {
        val tableroBloqueado = listOf(
            listOf(Ficha(1, 1), Ficha(2, 2), Ficha(3, 3), Ficha(4, 4)),
            listOf(Ficha(5, 5), Ficha(6, 6), Ficha(7, 7), Ficha(8, 8)),
            listOf(Ficha(9, 9), Ficha(10, 10), Ficha(11, 11), Ficha(12, 12)),
            listOf(Ficha(13, 13), Ficha(14, 14), Ficha(15, 15), Ficha(16, 16))
        )
        assertTrue(reglas.esFinDeJuego(tableroBloqueado))

        val tableroConFusionVertical = listOf(
            listOf(Ficha(1, 1), Ficha(2, 2), Ficha(3, 3), Ficha(4, 4)),
            listOf(Ficha(5, 1), Ficha(6, 6), Ficha(7, 7), Ficha(8, 8)),
            listOf(Ficha(9, 9), Ficha(10, 10), Ficha(11, 11), Ficha(12, 12)),
            listOf(Ficha(13, 13), Ficha(14, 14), Ficha(15, 15), Ficha(16, 16))
        )
        assertFalse(reglas.esFinDeJuego(tableroConFusionVertical))
    }

    @Test
    fun `obtenerValorMinimo retorna minimo presente o 1 si esta vacio`() {
        assertEquals(1, reglas.obtenerValorMinimo(reglas.crearTableroVacio()))
        val tablero = listOf(
            listOf(Ficha(1, 5), null, Ficha(2, 3), null),
            listOf(null, null, null, null),
            listOf(null, null, null, null),
            listOf(null, null, null, null)
        )
        assertEquals(3, reglas.obtenerValorMinimo(tablero))
    }

    @Test
    fun `soporta tableros 3x3, 5x5 y 6x6 correctamente`() {
        listOf(3, 5, 6).forEach { tamano ->
            val tablero = reglas.inicializarJuego(tamano)
            assertEquals(tamano, tablero.size)
            assertTrue(tablero.all { it.size == tamano })
            assertEquals(2, tablero.flatten().filterNotNull().size)
            assertFalse(reglas.esFinDeJuego(tablero))
        }

        val tablero3x3 = listOf(
            listOf(Ficha(1, 2), Ficha(2, 2), null),
            listOf(null, null, null),
            listOf(null, null, null)
        )
        val res = reglas.mover(tablero3x3, Direccion.DERECHA)
        assertTrue(res.huboMovimiento)
        assertEquals(3, res.tablero[0][2]?.valor)
    }

    @Test
    fun `inicializarRetoDiario es determinista para la misma fecha`() {
        val t1 = reglas.inicializarRetoDiario(20261211L, 4)
        val t2 = reglas.inicializarRetoDiario(20261211L, 4)
        assertEquals(4, t1.size)
        assertEquals(2, t1.flatten().filterNotNull().size)
        for (f in 0 until 4) {
            for (c in 0 until 4) {
                assertEquals(t1[f][c]?.valor, t2[f][c]?.valor)
            }
        }
    }

    @Test
    fun `eliminarFichaMenor elimina la ficha de menor valor solo si hay mas de 2 fichas`() {
        val tableroDos = listOf(
            listOf(Ficha(1, 1), Ficha(2, 3), null),
            listOf(null, null, null),
            listOf(null, null, null)
        )
        assertNull(reglas.eliminarFichaMenor(tableroDos))

        val tableroTres = listOf(
            listOf(Ficha(1, 4), Ficha(2, 1), Ficha(3, 2)),
            listOf(null, null, null),
            listOf(null, null, null)
        )
        val resultado = reglas.eliminarFichaMenor(tableroTres)
        assertTrue(resultado != null)
        assertNull(resultado!![0][1])
        assertEquals(2, resultado.flatten().filterNotNull().size)
    }
}
