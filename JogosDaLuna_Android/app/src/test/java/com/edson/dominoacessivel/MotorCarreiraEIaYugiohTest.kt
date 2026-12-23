package com.edson.dominoacessivel

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/**
 * Suíte TDD para:
 * 1. Nova modalidade independente: Torneio Carreira com Moedas de Duelo, Loja de Cartas (avulsas + pacotes + venda) e Deck da Coleção.
 * 2. Sorteio imprevisível no Torneio Carreira onde a Luna pode ser enfrentada em qualquer rodada (Quartas, Semifinal ou Final).
 * 3. Nova IA Tática Inteligente da Luna (MotorIaYugioh): priorização de remoção de backrow, Buraco Negro antes de invocar,
 *    Controlador de Inimigos em monstros de baixa DEF, cálculo com Diabound/Arranha-Céu, postura defensiva e deck adaptativo.
 */
class MotorCarreiraEIaYugiohTest {

    // --- 1. ECONOMIA, LOJA DE CARTAS E COLEÇÃO DO MODO CARREIRA ---

    @Test
    fun carreiraDeveIniciarCom300MoedasEDeckInicialValidoDe20CartasNaColecao() {
        val carreira = EstadoCarreiraYugioh.criarInicial("Edson")

        assertEquals(300, carreira.moedas)
        assertEquals(20, carreira.deckCarreiraIds.size)
        assertTrue(carreira.deckCarreiraIds.size in PartidaYugiohLuna.MIN_CARTAS_DECK..PartidaYugiohLuna.MAX_CARTAS_DECK)
        // Toda carta no deck inicial precisa existir em quantidade suficiente na coleção
        val contagemDeck = carreira.deckCarreiraIds.groupingBy { it }.eachCount()
        for ((id, qtd) in contagemDeck) {
            val carta = CatalogoYugiohLuna.buscarCartaPorId(id)
            assertFalse("Deck inicial da Carreira não pode ter Monstro de Fusão", carta.ehFusao)
            assertTrue("Coleção deve possuir pelo menos $qtd cópia(s) da carta $id", (carreira.colecao[id] ?: 0) >= qtd)
        }
    }

    @Test
    fun lojaDevePermitirComprarCartaAvulsaComprarPacoteEVenderSemQuebrarMinimoDe20Cartas() {
        val carreira = EstadoCarreiraYugioh.criarInicial("Edson")
        val cartaRara = CatalogoYugiohLuna.buscarCartaPorId(67) // Tufão Espacial Místico (Rara = 180 MD)
        val precoMst = LojaCartasYugioh.obterPrecoCompra(cartaRara)
        assertEquals(180, precoMst)

        // Compra avulsa com saldo suficiente (300 -> 120)
        val resCompra = carreira.comprarCartaAvulsa(67)
        assertTrue("Compra de MST deve ter sucesso", resCompra.sucesso)
        assertEquals(120, carreira.moedas)
        assertEquals(1, carreira.obterQuantidadeNaColecao(67))

        // Tentar comprar Deus Egípcio (600 MD) sem saldo deve falhar
        val resSemSaldo = carreira.comprarCartaAvulsa(58)
        assertFalse("Não pode comprar carta cara sem moedas suficientes", resSemSaldo.sucesso)
        assertEquals(120, carreira.moedas)

        // Comprar Pacote Clássico (200 MD): dá saldo e testa entrega de 3 cartas válidas
        carreira.moedas = 500
        val resPacote = carreira.comprarPacote(TipoPacoteLojaYugioh.CLASSICO, Random(42))
        assertTrue(resPacote.sucesso)
        assertEquals(300, carreira.moedas)
        assertEquals(3, resPacote.cartasRecebidas.size)
        assertTrue("Pacote nunca entrega Monstros de Fusão no Main Deck", resPacote.cartasRecebidas.none { it.ehFusao })

        // Vender carta devolve 50% do preço (180 / 2 = 90)
        val moedasAntesVenda = carreira.moedas
        val resVenda = carreira.venderCarta(67)
        assertTrue(resVenda.sucesso)
        assertEquals(moedasAntesVenda + 90, carreira.moedas)
        assertEquals(0, carreira.obterQuantidadeNaColecao(67))

        // Não pode vender cartas se isso deixar a coleção com menos de 20 cartas totais
        val carreiraMinima = EstadoCarreiraYugioh.criarInicial("Edson")
        val idPrimeira = carreiraMinima.deckCarreiraIds.first()
        val resVendaBloq = carreiraMinima.venderCarta(idPrimeira)
        assertFalse("Não pode vender carta se a coleção ficar abaixo de 20 cartas jogáveis", resVendaBloq.sucesso)
    }

    @Test
    fun deckCarreiraSoDevePermitirUsarCartasCompradasNaColecaoERespeitarLimitesOficiais() {
        val carreira = EstadoCarreiraYugioh.criarInicial("Edson")

        // Jogador ainda não possui Dragão Branco (ID 13) na coleção -> bloqueado!
        val resSemCarta = carreira.adicionarCartaAoDeckCarreira(13)
        assertFalse("Não pode colocar no Deck Carreira carta que não possui na coleção", resSemCarta.sucesso)

        // Compra 1 Dragão Branco e consegue adicionar 1 cópia, mas não 2 cópias
        carreira.moedas = 1000
        assertTrue(carreira.comprarCartaAvulsa(13).sucesso)
        assertTrue(carreira.adicionarCartaAoDeckCarreira(13).sucesso)
        assertEquals(21, carreira.deckCarreiraIds.size)
        assertFalse("Não pode colocar 2ª cópia no deck possuindo apenas 1 na coleção", carreira.adicionarCartaAoDeckCarreira(13).sucesso)
    }

    // --- 2. SORTEIO DO TORNEIO CARREIRA (LUNA EM QUALQUER FASE) E PREMIAÇÃO ---

    @Test
    fun torneioCarreiraDeveSortearLunaEmQualquerRodadaEPremiarVitoriasEDerrotas() {
        val fasesOndeLunaApareceu = mutableSetOf<Int>()
        for (seed in 1..60) {
            val chave = GeradorTorneioCarreiraYugioh.gerarChave(
                cartasAprendidas = listOf(24, 13),
                rng = Random(seed)
            )
            assertEquals(3, chave.fases.size)
            val fasesLuna = chave.fases.filter { it.ehLuna }
            assertEquals("Cada Torneio Carreira deve conter a Luna em 1 rodada surpresa", 1, fasesLuna.size)
            fasesOndeLunaApareceu.add(fasesLuna.first().numeroFase)
            // Os outros 2 adversários devem ser distintos
            val nomes = chave.fases.map { it.nomeOponente }.toSet()
            assertEquals(3, nomes.size)
        }
        assertEquals("A Luna deve poder aparecer nas Quartas (1), Semifinal (2) e Final (3)", setOf(1, 2, 3), fasesOndeLunaApareceu)

        // Testa premiação (vitória normal, vitória com bônus Luna e consolação por derrota)
        assertEquals(150, GeradorTorneioCarreiraYugioh.calcularPremioMoedas(fase = 1, venceu = true, oponenteEhLuna = false))
        assertEquals(250, GeradorTorneioCarreiraYugioh.calcularPremioMoedas(fase = 1, venceu = true, oponenteEhLuna = true))
        assertEquals(500, GeradorTorneioCarreiraYugioh.calcularPremioMoedas(fase = 3, venceu = true, oponenteEhLuna = false))
        assertEquals(650, GeradorTorneioCarreiraYugioh.calcularPremioMoedas(fase = 3, venceu = true, oponenteEhLuna = true))
        assertEquals(60, GeradorTorneioCarreiraYugioh.calcularPremioMoedas(fase = 1, venceu = false, oponenteEhLuna = true))
    }

    // --- 3. IA INTELIGENTE DA LUNA (MotorIaYugioh) ---

    private fun criarPartidaIa(): PartidaYugiohLuna {
        return PartidaYugiohLuna(
            nomeJogador = "Edson",
            nomeOponente = "Luna (8 anos)",
            nomeDeckJogador = "Deck Teste",
            nomeDeckOponente = "Deck Inteligente da Luna",
            cartasIniciaisJogador = List(20) { CatalogoYugiohLuna.buscarCartaPorId(11) },
            cartasIniciaisOponente = List(20) { CatalogoYugiohLuna.buscarCartaPorId(15) }
        )
    }

    @Test
    fun deckInteligenteDaLunaDeveTer20CartasValidasRemocaoDeBackrowEContraEstrategia() {
        // Simula jogador usando muitos Dragões e Armadilhas
        val deckLuna = MotorIaYugioh.gerarDeckInteligenteLuna(
            cartasAprendidas = listOf(13, 28, 29, 39),
            rng = Random(7)
        )
        assertEquals(20, deckLuna.size)
        assertTrue(deckLuna.none { it.ehFusao || it.ehMensagemEspiritual })
        assertTrue("Deck inteligente da Luna deve conter remoção de Magia/Armadilha", deckLuna.any { it.codigoEfeito in setOf("MAGIA_MST", "MAGIA_ESPANADOR_HARPIA") })
        val semTributo = deckLuna.count { it.tipo == TipoCartaYugioh.MONSTRO && it.tributosNecessarios == 0 && it.codigoEfeito !in setOf("LAVA_GOLEM", "NECROFEAR", "IRMAS_HARPIA") }
        assertTrue("Deck inteligente da Luna deve ter pelo menos 7 monstros sem tributo (atual: $semTributo)", semTributo >= 7)
    }

    @Test
    fun iaInteligenteDeveUsarBuracoNegroAntesDeInvocarEControladorDeInimigosContraBaixaDefesa() {
        // Caso 1: Jogador tem Dragão Branco (3000 ATK), Luna tem Buraco Negro + Vorse Raider (1900 ATK)
        // A IA inteligente deve usar Buraco Negro PRIMEIRO e DEPOIS invocar Vorse Raider para atacar direto!
        val p1 = criarPartidaIa()
        p1.turnoNumero = 2
        p1.vezDoJogador = false
        p1.monstrosJogador.add(MonstroEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(13), 3000, 2500, emAtaque = true))
        p1.maoOponente.clear()
        p1.maoOponente.add(CatalogoYugiohLuna.buscarCartaPorId(15)) // Vorse Raider
        p1.maoOponente.add(CatalogoYugiohLuna.buscarCartaPorId(21)) // Buraco Negro

        val acoes1 = MotorIaYugioh.executarTurnoCompletoIa(p1, modoInteligente = true)
        assertTrue(acoes1.isNotEmpty())
        assertTrue("Dragão Branco do jogador deve ter sido destruído por Buraco Negro", p1.monstrosJogador.isEmpty())
        assertEquals("Vorse Raider da Luna deve estar em campo (invocado APÓS Buraco Negro)", 1, p1.monstrosOponente.size)
        assertEquals("Luna deve ter atacado diretamente causando 1900 de dano (4000 - 1900 = 2100)", 2100, p1.lpJogador)

        // Caso 2: Jogador tem Rei Caveira (2500 ATK / 1200 DEF) em Ataque; Luna tem Controlador de Inimigos + Vorse Raider (1900 ATK)
        // A IA inteligente vira Rei Caveira para Defesa (1200 DEF) e o destrói com Vorse Raider (1900 > 1200)!
        val p2 = criarPartidaIa()
        p2.turnoNumero = 2
        p2.vezDoJogador = false
        p2.monstrosJogador.add(MonstroEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(4), 2500, 1200, emAtaque = true))
        p2.maoOponente.clear()
        p2.maoOponente.add(CatalogoYugiohLuna.buscarCartaPorId(45)) // Controlador de Inimigos
        p2.maoOponente.add(CatalogoYugiohLuna.buscarCartaPorId(15)) // Vorse Raider (1900 ATK)

        MotorIaYugioh.executarTurnoCompletoIa(p2, modoInteligente = true)
        assertTrue("IA inteligente deve virar Rei Caveira para Defesa (1200 DEF) e destruí-lo com Vorse Raider (1900 ATK)", p2.monstrosJogador.isEmpty())
        assertEquals(1, p2.monstrosOponente.size)
    }

    @Test
    fun iaInteligenteDevePriorizarDestruirTabuleiroDoDestinoEUsarPosturaDefensivaQuandoMaisFraca() {
        // Caso 1: Jogador tem Armadilha oculta na Zona 0 e Tabuleiro do Destino na Zona 1 -> Luna usa MST na Zona 1!
        val p1 = criarPartidaIa()
        p1.turnoNumero = 4
        p1.vezDoJogador = false
        p1.zonasMagiaArmadilhaJogador.add(CartaBackrowEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(28), oculta = true, turnoColocada = 1))
        p1.zonasMagiaArmadilhaJogador.add(CartaBackrowEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(39), oculta = false, turnoColocada = 1, contadorProgresso = 2))
        p1.maoOponente.clear()
        p1.maoOponente.add(CatalogoYugiohLuna.buscarCartaPorId(67)) // Tufão Espacial Místico

        MotorIaYugioh.executarTurnoCompletoIa(p1, modoInteligente = true)
        assertTrue("IA inteligente deve destruir especificamente Tabuleiro do Destino (Zona 1)", p1.zonasMagiaArmadilhaJogador.none { it.carta.id == 39 })
        assertEquals("Armadilha oculta da Zona 0 permanece", 1, p1.zonasMagiaArmadilhaJogador.size)

        // Caso 2: Jogador tem Dragão Branco (3000 ATK), Luna só tem Elfo Místico (800 ATK / 2000 DEF) -> baixa em Defesa oculta!
        val p2 = criarPartidaIa()
        p2.turnoNumero = 2
        p2.vezDoJogador = false
        p2.monstrosJogador.add(MonstroEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(13), 3000, 2500, emAtaque = true))
        p2.maoOponente.clear()
        p2.maoOponente.add(CatalogoYugiohLuna.buscarCartaPorId(6)) // Elfo Místico (800/2000)

        MotorIaYugioh.executarTurnoCompletoIa(p2, modoInteligente = true)
        assertEquals(1, p2.monstrosOponente.size)
        assertFalse("IA inteligente deve baixar Elfo Místico em Posição de Defesa oculta diante de Dragão Branco", p2.monstrosOponente.first().emAtaque)
        assertTrue(p2.monstrosOponente.first().oculto)
    }

    @Test
    fun iaInteligenteDeveCalcularBonusDeDiaboundKernelENaoDesperdicarBuracoNegroQuandoEstaVencendo() {
        // Caso 1: Luna tem Diabound Kernel (1800 ATK, ganha +600 ao atacar = 2400) contra Dragão Negro (2400) ou monstro de 2100 ATK -> ataca e vence!
        val p1 = criarPartidaIa()
        p1.turnoNumero = 4
        p1.vezDoJogador = false
        p1.monstrosJogador.add(MonstroEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(51), 2100, 1600, emAtaque = true)) // Dragão Cibernético 2100
        p1.monstrosOponente.add(MonstroEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(38), 1800, 1200, emAtaque = true)) // Diabound Kernel 1800 (+600 = 2400)
        p1.maoOponente.clear()

        MotorIaYugioh.executarTurnoCompletoIa(p1, modoInteligente = true)
        assertTrue("IA deve saber que Diabound Kernel (1800+600=2400) destrói monstro de 2100 ATK", p1.monstrosJogador.isEmpty())

        // Caso 2: Luna já tem Dragão Branco (3000) contra Elfo (800) e tem Buraco Negro na mão -> NÃO gasta Buraco Negro!
        val p2 = criarPartidaIa()
        p2.turnoNumero = 4
        p2.vezDoJogador = false
        p2.monstrosOponente.add(MonstroEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(13), 3000, 2500, emAtaque = true))
        p2.monstrosJogador.add(MonstroEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(6), 800, 2000, emAtaque = true))
        p2.maoOponente.clear()
        p2.maoOponente.add(CatalogoYugiohLuna.buscarCartaPorId(21)) // Buraco Negro

        MotorIaYugioh.executarTurnoCompletoIa(p2, modoInteligente = true)
        assertTrue("IA não deve desperdiçar Buraco Negro quando já vence no combate", p2.maoOponente.any { it.id == 21 })
        assertTrue("Dragão Branco deve ter destruído Elfo Místico em batalha", p2.monstrosJogador.isEmpty())
    }
}
