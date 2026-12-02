package com.edson.dominoacessivel

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MotorTrucoTest {

    @Test
    fun baralhoDeTrucoDeveTer40CartasEProximoValorDeManilhaCorreto() {
        assertEquals(40, gerarBaralhoTruco().size)
        assertEquals("5", proximoValorManilha("4"))
        assertEquals("4", proximoValorManilha("3"))
        assertEquals("A", proximoValorManilha("K"))
    }

    @Test
    fun hierarquiaDeManilhasECartaCobertaDeveRespeitarRegraPaulista() {
        val zap = CartaTruco("7", NaipeTruco.PAUS)
        val copeta = CartaTruco("7", NaipeTruco.COPAS)
        val espadilha = CartaTruco("7", NaipeTruco.ESPADAS)
        val picaFumo = CartaTruco("7", NaipeTruco.OUROS)
        val tres = CartaTruco("3", NaipeTruco.PAUS)
        val coberta = CartaTruco("7", NaipeTruco.PAUS, coberta = true)

        assertTrue(forcaCartaTruco(zap, "7") > forcaCartaTruco(copeta, "7"))
        assertTrue(forcaCartaTruco(copeta, "7") > forcaCartaTruco(espadilha, "7"))
        assertTrue(forcaCartaTruco(espadilha, "7") > forcaCartaTruco(picaFumo, "7"))
        assertTrue(forcaCartaTruco(picaFumo, "7") > forcaCartaTruco(tres, "7"))
        assertEquals(-1, forcaCartaTruco(coberta, "7"))
    }

    @Test
    fun vencedorDaMaoComEmpatesDeveSeguirRegraOficialDoTruco() {
        val p = PartidaTruco()

        // Empate na 1ª queda: quem vence a 2ª leva a mão
        p.vencedoresQuedas.addAll(listOf(-1, 0))
        assertEquals(0, p.verificarVencedorDaMao())

        // Vitória na 1ª e empate na 2ª: vencedor da 1ª leva a mão
        p.vencedoresQuedas.clear()
        p.vencedoresQuedas.addAll(listOf(1, -1))
        assertEquals(1, p.verificarVencedorDaMao())

        // 1 a 1 nas duas primeiras: ainda sem vencedor
        p.vencedoresQuedas.clear()
        p.vencedoresQuedas.addAll(listOf(0, 1))
        assertNull(p.verificarVencedorDaMao())

        // 1 a 1 e empate na 3ª: vencedor da 1ª leva a mão
        p.vencedoresQuedas.add(-1)
        assertEquals(0, p.verificarVencedorDaMao())
    }

    @Test
    fun maoDe11EMaoDeFerroDevemValer3PontosEBloquearPedidoDeTruco() {
        val p = PartidaTruco()
        p.pontosJogador = 11
        p.pontosLuna = 5
        p.iniciarNovaMao()

        assertTrue(p.ehMaoDe11)
        assertFalse(p.ehMaoDeFerro)
        assertEquals(3, p.valorMao)
        assertFalse(p.podeJogadorPedirTruco())

        p.pontosLuna = 11
        p.iniciarNovaMao()
        assertTrue(p.ehMaoDeFerro)
        assertEquals(3, p.valorMao)
        assertFalse(p.podeJogadorPedirTruco())
    }
}
