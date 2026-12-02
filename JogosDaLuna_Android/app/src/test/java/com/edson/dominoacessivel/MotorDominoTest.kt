package com.edson.dominoacessivel

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MotorDominoTest {

    @Test
    fun gerarPedrasDeveRetornar28PedrasUnicas() {
        val pedras = gerarPedras()
        assertEquals(28, pedras.size)
        assertEquals(28, pedras.toSet().size)
    }

    @Test
    fun orientacaoEExtremidadesDevemConectarCorretamente() {
        val p1 = Pedra(3, 5)
        val p2 = orientarParaDireita(Pedra(6, 5), valorDireito = 5)
        assertEquals(Pedra(5, 6), p2)

        val p0 = orientarParaEsquerda(Pedra(3, 1), valorEsquerdo = 3)
        assertEquals(Pedra(1, 3), p0)

        val tabuleiro = listOf(p0, p1, p2)
        assertEquals(1 to 6, extremidades(tabuleiro))
        assertEquals("1 e 6", falarPontasJuiz(tabuleiro))
    }

    @Test
    fun pedrasJogaveisEContagemDePontosDevemFuncionarCorretamente() {
        val tabuleiro = listOf(Pedra(2, 5))
        val mao = listOf(Pedra(0, 1), Pedra(5, 6), Pedra(2, 2))

        val jogaveis = pedrasJogaveis(mao, tabuleiro)
        assertEquals(2, jogaveis.size)
        assertTrue(temJogadaValida(mao, tabuleiro))
        assertEquals(1 + 11 + 4, contarPontos(mao))
        assertFalse(temJogadaValida(listOf(Pedra(0, 1), Pedra(3, 4)), tabuleiro))
    }

    @Test
    fun pedraCarrocaDeveSerAnunciadaComoCarroca() {
        assertTrue(Pedra(6, 6).ehCarroca)
        assertEquals("carroça de 6", Pedra(6, 6).falarJuiz())
        assertEquals("2 e 5", Pedra(2, 5).falarJuiz())
    }
}
