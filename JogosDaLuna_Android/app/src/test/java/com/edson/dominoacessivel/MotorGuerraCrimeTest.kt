package com.edson.dominoacessivel

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertTrue
import org.junit.Test

class MotorGuerraCrimeTest {

    @Test
    fun compraNoMercadoNegroDeveDescontarSaldoEAdicionarItem() {
        val estado = EstadoGuerraCrime()
        val saldoInicial = estado.dinheiro
        val (ok, _) = estado.comprarItem(ItemMercado.RECRUTAR_SOLDADO)

        assertTrue(ok)
        assertEquals(saldoInicial - ItemMercado.RECRUTAR_SOLDADO.preco, estado.dinheiro)
        assertEquals(11, estado.soldados)
        assertEquals(11, estado.pistolas)
    }

    @Test
    fun espionarCidadeDeveSubstituirInstanciaNaListaParaDispararRecomposicaoCompose() {
        val estado = EstadoGuerraCrime()
        val instanciaAntes = estado.cidades.first { it.id == 1 }
        assertFalse(instanciaAntes.espionada)

        val (ok, _) = estado.espionarCidade(1)
        val instanciaDepois = estado.cidades.first { it.id == 1 }

        assertTrue(ok)
        assertTrue(instanciaDepois.espionada)
        assertEquals(0, estado.drones)
        assertNotSame(
            "Para atualizar a UI do Jetpack Compose, espionarCidade deve substituir o elemento na SnapshotStateList",
            instanciaAntes,
            instanciaDepois
        )
    }

    @Test
    fun realizarAtaqueNaoDeveAceitarQuantidadesNegativas() {
        val estado = EstadoGuerraCrime()
        val (ok, msg) = estado.realizarAtaque(
            cidadeId = 1,
            soldadosEnvio = -2,
            helicopterosEnvio = 0,
            tanquesEnvio = 1,
            tatica = TaticaBatalha.ASSALTO_TERRESTRE
        )

        assertFalse(ok)
        assertTrue(msg.contains("inválid", ignoreCase = true) || msg.contains("negativ", ignoreCase = true))
    }

    @Test
    fun conquistarTodasCidadesDeveMarcarVitoriaEGerarRendaNoTurno() {
        val estado = EstadoGuerraCrime()
        for (i in estado.cidades.indices) {
            estado.cidades[i] = estado.cidades[i].copy(dominadaPor = "Jogador", soldadosDefesa = 0)
        }
        estado.verificarCondicaoVitoria()
        assertTrue(estado.vitoriaGuerra)

        val dinheiroAntes = estado.dinheiro
        estado.turnosPazRestantes = 2 // evita contra-ataque/batida aleatória
        estado.finalizarTurno()
        assertEquals(dinheiroAntes + 1800 + 3200 + 5500 + 12000, estado.dinheiro)
    }
}
