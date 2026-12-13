package com.buenhijogames.zzzz

import com.buenhijogames.zzzz.dominio.caso_uso.CasillaDorada
import com.buenhijogames.zzzz.dominio.caso_uso.GestorRetosPartida
import com.buenhijogames.zzzz.dominio.caso_uso.MiniReto
import com.buenhijogames.zzzz.dominio.caso_uso.TipoMiniReto
import com.buenhijogames.zzzz.dominio.modelo.Ficha
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class GestorRetosPartidaTest {

    private val gestor = GestorRetosPartida()

    private fun tableroConFusionEn(fila: Int, col: Int, tamano: Int = 4): List<List<Ficha?>> {
        return List(tamano) { r ->
            List(tamano) { c ->
                if (r == fila && c == col) {
                    Ficha(id = 1L, valor = 3, fusionada = true)
                } else {
                    null
                }
            }
        }
    }

    @Test
    fun capturarNotaDoradaMultiplicaPuntosYAnadeTiempoEnContrarreloj() {
        val tablero = tableroConFusionEn(1, 2)
        val dorada = CasillaDorada(fila = 1, columna = 2, turnosRestantes = 3)
        val reto = MiniReto(id = 1, tipo = TipoMiniReto.ALCANZAR_LETRA, objetivo = 10, progreso = 3)

        val res = gestor.evaluarTurno(
            tableroPostMovimiento = tablero,
            puntosBaseGanados = 10L,
            cantidadFusiones = 1,
            fichaMaximaActual = 3,
            huboHito = false,
            rachaComboAnterior = 0,
            casillaDoradaActual = dorada,
            turnosHastaProximaDorada = 7,
            notasDoradasParaComodinActual = 2,
            miniRetoActual = reto,
            esContrarreloj = true,
            random = Random(42)
        )

        assertTrue(res.capturoNotaDorada)
        assertNull(res.casillaDoradaSiguiente)
        assertEquals(30L, res.puntosTotalesTurno) // 10 base + 20 extra = x3
        assertTrue(res.recargoComodin) // 2 + 1 = 3 -> recarga comodín
        assertEquals(0, res.notasDoradasParaComodin)
        assertEquals(
            GestorRetosPartida.BONUS_SEGUNDOS_FUSION_SIMPLE + GestorRetosPartida.BONUS_SEGUNDOS_NOTA_DORADA,
            res.segundosGanados
        )
    }

    @Test
    fun rachaCombosSubeConFusionesYSeReiniciaSinFusion() {
        val tablero = tableroConFusionEn(0, 0)
        val reto = MiniReto(id = 1, tipo = TipoMiniReto.COMBO_TRES, objetivo = 3, progreso = 2, bonusPuntos = 40L)

        val resCombo = gestor.evaluarTurno(
            tableroPostMovimiento = tablero,
            puntosBaseGanados = 8L,
            cantidadFusiones = 1,
            fichaMaximaActual = 3,
            huboHito = false,
            rachaComboAnterior = 2,
            casillaDoradaActual = null,
            turnosHastaProximaDorada = 5,
            notasDoradasParaComodinActual = 0,
            miniRetoActual = reto,
            esContrarreloj = true,
            random = Random(7)
        )

        assertEquals(3, resCombo.rachaCombo)
        assertTrue(resCombo.completoMiniReto)
        assertNotEquals(TipoMiniReto.COMBO_TRES, resCombo.miniRetoSiguiente.tipo)
        assertEquals(
            GestorRetosPartida.BONUS_SEGUNDOS_FUSION_SIMPLE + GestorRetosPartida.BONUS_SEGUNDOS_MINI_RETO,
            resCombo.segundosGanados
        )

        // Turno sin fusión reinicia la racha y no suma segundos
        val resSinFusion = gestor.evaluarTurno(
            tableroPostMovimiento = List(4) { List(4) { null } },
            puntosBaseGanados = 0L,
            cantidadFusiones = 0,
            fichaMaximaActual = 3,
            huboHito = false,
            rachaComboAnterior = 3,
            casillaDoradaActual = null,
            turnosHastaProximaDorada = 5,
            notasDoradasParaComodinActual = 0,
            miniRetoActual = resCombo.miniRetoSiguiente,
            esContrarreloj = true,
            random = Random(7)
        )

        assertEquals(0, resSinFusion.rachaCombo)
        assertFalse(resSinFusion.completoMiniReto)
        assertEquals(0, resSinFusion.segundosGanados)
    }

    @Test
    fun modoNormalNoOtorgaSegundosDeContrarreloj() {
        val tablero = tableroConFusionEn(2, 2)
        val reto = MiniReto(id = 1, tipo = TipoMiniReto.DOBLE_FUSION, objetivo = 2, bonusPuntos = 35L)

        val res = gestor.evaluarTurno(
            tableroPostMovimiento = tablero,
            puntosBaseGanados = 12L,
            cantidadFusiones = 2,
            fichaMaximaActual = 4,
            huboHito = true,
            rachaComboAnterior = 1,
            casillaDoradaActual = null,
            turnosHastaProximaDorada = 4,
            notasDoradasParaComodinActual = 0,
            miniRetoActual = reto,
            esContrarreloj = false,
            random = Random(12)
        )

        assertTrue(res.completoMiniReto)
        assertEquals(0, res.segundosGanados)
        assertTrue(res.puntosTotalesTurno >= 12L + 35L)
    }
}
