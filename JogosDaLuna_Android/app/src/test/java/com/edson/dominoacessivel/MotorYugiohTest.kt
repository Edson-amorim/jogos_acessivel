package com.edson.dominoacessivel

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Suíte TDD completa para validar fidelidade às regras oficiais do Yu-Gi-Oh! (Konami / Speed Duel):
 * 1. Mão inicial (4 cartas), Turno 1 sem compra e sem ataque, contagem individual de turnos e fases.
 * 2. Limite de mão de 6 cartas na End Phase (descarte automático do excesso).
 * 3. Proibição de substituir monstro quando as 3 Zonas de Monstro estão cheias.
 * 4. Tributos oficiais por nível (1-4: 0, 5-6: 1, 7+: 2, Deuses Egípcios: 3 e sem Normal Set).
 * 5. Deck Adicional (Extra Deck) separado para Monstros de Fusão e receitas oficiais (3 Dragões Brancos, etc.).
 * 6. Limite de cópias: máximo 3 por carta, 1 por peça do Exodia, 0 para Fusões no Deck Principal.
 * 7. Buraco Armadilha (Trap Hole) ativa na Invocação Normal / Virar (>= 1000 ATK), NÃO na batalha nem em Invocação Especial.
 * 8. Armadilhas não podem ativar no mesmo turno em que foram baixadas; 3 zonas de Magia/Armadilha sem substituição ilegal.
 * 9. Jinzo face para cima anula armadilhas; Jinzo oculto em defesa não anula.
 * 10. Kuriboh descartado da mão anula todo o dano de batalha (não cura LP ao ser invocado).
 * 11. Raigeki destrói TODOS os monstros do oponente; Buraco Negro destrói todos em campo; Renascimento respeita restrições.
 * 12. Espadas da Luz Reveladora dura 3 turnos do oponente e revela todos os monstros ocultos.
 * 13. Efeitos contínuos dinâmicos: Feiticeira Negra (+300 por Mago Negro nos cemitérios), Buster Blader (+500 por Dragão rival), Slifer (1000 x cartas na mão e -2000 ATK em invocações rivais).
 * 14. Deuses Egípcios: Rá (paga LP até 100 para ganhar ATK/DEF, sem Invocação Especial), Obelisco (não-alvo, tributa 2 para limpar campo sem atacar), Slifer/Obelisco revividos vão ao cemitério na End Phase.
 * 15. Cartas clássicas: Limiter Removal (2x ATK em Máquinas e destrói na End Phase), Arranha-Céu (+1000 ATK em Herói Elemental contra ATK maior), Mundo Toon (paga 1000 LP, Toons atacam direto), Controlador de Inimigos (muda posição), Máscara da Fraqueza (-700 ATK até End Phase), Parede de Espelhos (metade do ATK durante combate), Tabuleiro do Destino (F-I-N-A-L simétrico), Hinotama (500 de dano), Lava Golem (tributa 2 do oponente e causa 1000 na Standby Phase), Dragão Cibernético (Invocação Especial), Dragão Revólver (3 moedas), Mago do Tempo (apenas face para cima).
 * 16. Combate com escolha de atacante e alvo, Invocação-Virar (Flip Summon) e Invocação Especial sempre face para cima.
 */
class MotorYugiohTest {

    private fun criarPartidaControlada(
        cartasJogador: List<CartaYugioh> = List(20) { CatalogoYugiohLuna.buscarCartaPorId(11) },
        cartasOponente: List<CartaYugioh> = List(20) { CatalogoYugiohLuna.buscarCartaPorId(15) }
    ): PartidaYugiohLuna {
        return PartidaYugiohLuna(
            nomeJogador = "Edson",
            nomeOponente = "Kaiba",
            nomeDeckJogador = "Deck Teste",
            nomeDeckOponente = "Deck Rival",
            cartasIniciaisJogador = cartasJogador,
            cartasIniciaisOponente = cartasOponente
        )
    }

    // --- 1. ESTRUTURA OFICIAL DO DUELO, TURNOS, FASES E LIMITE DE MÃO ---

    @Test
    fun dueloDeveIniciarCom4000LpE4CartasNaMaoSemAtacarNoTurno1() {
        val p = criarPartidaControlada()
        assertEquals(4000, p.lpJogador)
        assertEquals(4000, p.lpOponente)
        assertEquals(4, p.maoJogador.size)
        assertEquals(4, p.maoOponente.size)
        assertEquals(1, p.turnoNumero)
        assertEquals(FaseTurnoYugioh.FASE_PRINCIPAL, p.faseAtual)

        val m = MonstroEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(11), 1800, 1600, emAtaque = true)
        p.monstrosJogador.add(m)
        val resAtaque = p.resolverAtaqueJogador(m)
        assertFalse("No Turno 1 não é permitido atacar", resAtaque.sucesso)
    }

    @Test
    fun contagemDeTurnosDeveIncrementarACadaTurnoIndividualEFaseDeBatalhaBloqueiaAcoesDaFasePrincipal() {
        val p = criarPartidaControlada()
        assertEquals(1, p.turnoNumero)
        assertTrue(p.vezDoJogador)

        // Encerra Turno 1 do jogador -> inicia Turno 2 do oponente
        p.encerrarTurnoAtual()
        p.iniciarProximoTurno()
        assertEquals(2, p.turnoNumero)
        assertFalse(p.vezDoJogador)
        assertEquals(5, p.maoOponente.size) // Oponente compra 1 carta no Turno 2

        // Encerra Turno 2 do oponente -> inicia Turno 3 do jogador
        p.encerrarTurnoAtual()
        p.iniciarProximoTurno()
        assertEquals(3, p.turnoNumero)
        assertTrue(p.vezDoJogador)

        val atacante = MonstroEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(11), 1800, 1600, emAtaque = true, invocadoNesteTurno = false)
        p.monstrosJogador.add(atacante)

        val resAtk = p.resolverAtaqueJogador(atacante)
        assertTrue(resAtk.sucesso)
        assertEquals(FaseTurnoYugioh.FASE_BATALHA, p.faseAtual)

        // Na Fase de Batalha (Speed Duel sem Main Phase 2), não pode invocar monstro nem ativar magia normal
        val resInvocar = p.invocarMonstroNormalOuBaixar(paraJogador = true, indiceMao = 0, emAtaque = true)
        assertFalse("Não pode fazer Invocação Normal durante a Fase de Batalha", resInvocar.sucesso)
    }

    @Test
    fun endPhaseDeveAplicarLimiteMaximoDe6CartasNaMao() {
        val p = criarPartidaControlada()
        // Coloca 8 cartas na mão do jogador
        repeat(4) { p.maoJogador.add(CatalogoYugiohLuna.buscarCartaPorId(11)) }
        assertEquals(8, p.maoJogador.size)

        val res = p.encerrarTurnoAtual()

        assertTrue(res.sucesso)
        assertEquals("Na Fase Final a mão deve ser reduzida para o máximo oficial de 6 cartas", 6, p.maoJogador.size)
        assertEquals(2, p.cemiterioJogador.size)
    }

    // --- 2. REGRAS OFICIAIS DE DECK, EXTRA DECK E LIMITES DE CÓPIAS ---

    @Test
    fun nenhumDeckPredefinidoPodeConterMonstroDeFusaoNoDeckPrincipalETodosDevemTerEntre20E30Cartas() {
        for (deck in CatalogoYugiohLuna.decksPredefinidos) {
            assertTrue(
                "Deck ${deck.nomeDeck} deve ter entre 20 e 30 cartas válidas no Speed Duel (atual: ${deck.idsCartasPadrao.size})",
                deck.idsCartasPadrao.size in PartidaYugiohLuna.MIN_CARTAS_DECK..PartidaYugiohLuna.MAX_CARTAS_DECK
            )
            val contagemPorId = deck.idsCartasPadrao.groupingBy { it }.eachCount()
            for ((id, qtd) in contagemPorId) {
                val carta = CatalogoYugiohLuna.buscarCartaPorId(id)
                assertFalse("Deck ${deck.nomeDeck} não pode ter Monstro de Fusão (${carta.nome}) no Deck Principal", carta.ehFusao)
                assertTrue(
                    "Deck ${deck.nomeDeck} excedeu limite de cópias de ${carta.nome} ($qtd > ${carta.limiteCopiasNoDeck})",
                    qtd <= carta.limiteCopiasNoDeck
                )
            }
        }
        val deckLuna = CatalogoYugiohLuna.gerarDeckAleatorioLuna(listOf(44, 66, 13))
        assertEquals(20, deckLuna.size)
        assertTrue("Deck aleatório da Luna não pode conter Monstros de Fusão no Deck Principal", deckLuna.none { it.ehFusao })
    }

    @Test
    fun partesDoExodiaDevemSerLimitadasA1CopiaEFusoesA0NoDeckPrincipal() {
        val cabecaExodia = CatalogoYugiohLuna.buscarCartaPorId(60)
        val bracoDireito = CatalogoYugiohLuna.buscarCartaPorId(61)
        val dragaoSupremo = CatalogoYugiohLuna.buscarCartaPorId(44)
        val magoNegro = CatalogoYugiohLuna.buscarCartaPorId(1)

        assertEquals(1, cabecaExodia.limiteCopiasNoDeck)
        assertEquals(1, bracoDireito.limiteCopiasNoDeck)
        assertEquals(0, dragaoSupremo.limiteCopiasNoDeck)
        assertEquals(3, magoNegro.limiteCopiasNoDeck)
    }

    // --- 3. CAMPO CHEIO, TRIBUTOS E DEUSES EGÍPCIOS ---

    @Test
    fun campoCheioCom3MonstrosDeveBloquearNovaInvocacaoSemTributoERenascimento() {
        val p = criarPartidaControlada()
        repeat(3) {
            p.monstrosJogador.add(MonstroEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(11), 1800, 1600))
        }
        p.maoJogador.clear()
        p.maoJogador.add(CatalogoYugiohLuna.buscarCartaPorId(15)) // Nível 4, 0 tributos
        p.maoJogador.add(CatalogoYugiohLuna.buscarCartaPorId(23)) // Renascimento do Monstro
        p.cemiterioJogador.add(CatalogoYugiohLuna.buscarCartaPorId(13))

        val resInv = p.invocarMonstroNormalOuBaixar(paraJogador = true, indiceMao = 0, emAtaque = true)
        assertFalse("Com 3 monstros no campo não pode substituir monstro para invocar nível 4", resInv.sucesso)
        assertEquals(3, p.monstrosJogador.size)
        assertEquals(1, p.cemiterioJogador.size) // Nenhum monstro foi descartado do campo

        val resRev = p.ativarMagia(paraJogador = true, indiceMao = 1)
        assertFalse("Renascimento do Monstro exige zona de monstro livre", resRev.sucesso)
        assertEquals(3, p.monstrosJogador.size)
    }

    @Test
    fun tributosOficiaisDevemSer0ParaNivel1a4_1Para5a6_2Para7MaisE3ApenasParaDeusesEgipcios() {
        assertEquals(0, CatalogoYugiohLuna.buscarCartaPorId(11).tributosNecessarios) // Nv 4
        assertEquals(1, CatalogoYugiohLuna.buscarCartaPorId(4).tributosNecessarios)  // Nv 6
        assertEquals(2, CatalogoYugiohLuna.buscarCartaPorId(1).tributosNecessarios)  // Nv 7
        assertEquals(2, CatalogoYugiohLuna.buscarCartaPorId(13).tributosNecessarios) // Nv 8
        assertEquals(3, CatalogoYugiohLuna.buscarCartaPorId(58).tributosNecessarios) // Slifer
        assertEquals(3, CatalogoYugiohLuna.buscarCartaPorId(59).tributosNecessarios) // Obelisco
        assertEquals(3, CatalogoYugiohLuna.buscarCartaPorId(42).tributosNecessarios) // Dragão Alado de Rá

        // Um monstro hipotético nível 10 comum (não Deus Egípcio) exige 2 tributos pela regra oficial
        val monstroNv10Comum = CartaYugioh(999, "Titã Teste", TipoCartaYugioh.MONSTRO, 10, 3000, 3000)
        assertEquals(2, monstroNv10Comum.tributosNecessarios)
    }

    @Test
    fun deusesEgipciosNaoPodemSerBaixadosEmDefesaOcultaERaPagaLpAte100ENaoPodeSerRevivido() {
        val p = criarPartidaControlada()
        repeat(3) {
            p.monstrosJogador.add(MonstroEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(11), 1800, 1600))
        }
        p.maoJogador.clear()
        p.maoJogador.add(CatalogoYugiohLuna.buscarCartaPorId(42)) // Dragão Alado de Rá

        val resSet = p.invocarMonstroNormalOuBaixar(paraJogador = true, indiceMao = 0, emAtaque = false)
        assertFalse("Deus Egípcio não pode ser baixado (Normal Set) em Posição de Defesa oculta", resSet.sucesso)

        val resNormal = p.invocarMonstroNormalOuBaixar(paraJogador = true, indiceMao = 0, emAtaque = true)
        assertTrue("Dragão Alado de Rá deve ser invocado com 3 tributos", resNormal.sucesso)
        assertEquals(100, p.lpJogador)
        assertEquals(3900, p.monstrosJogador.first().atkAtual)
        assertEquals(3900, p.monstrosJogador.first().defAtual)

        // Envia Rá ao cemitério e tenta reviver com Renascimento do Monstro (proibido pela regra oficial)
        p.destruirMonstro(p.monstrosJogador.first(), doJogador = true)
        p.cemiterioJogador.clear()
        p.cemiterioJogador.add(CatalogoYugiohLuna.buscarCartaPorId(42))
        val revivido = p.aplicarRenascimentoDoMonstro(paraJogador = true)
        assertNull("O Dragão Alado de Rá não pode ser Invocado por Invocação-Especial", revivido)
    }

    @Test
    fun sliferDeveAtualizarAtkDinamicamenteComMaoEEnfraquecerMonstrosInvocadosPeloOponente() {
        val p = criarPartidaControlada()
        val slifer = MonstroEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(58), 0, 0, emAtaque = true, oculto = false)
        p.monstrosJogador.add(slifer)

        p.maoJogador.clear()
        p.recalcularEfeitosContinuos()
        assertEquals("Com 0 cartas na mão, Slifer tem 0 ATK", 0, slifer.atkAtual)

        p.maoJogador.add(CatalogoYugiohLuna.buscarCartaPorId(11))
        p.maoJogador.add(CatalogoYugiohLuna.buscarCartaPorId(15))
        p.recalcularEfeitosContinuos()
        assertEquals("Com 2 cartas na mão, Slifer tem 2000 ATK", 2000, slifer.atkAtual)

        // Oponente invoca Vorse Raider (1900 ATK) em Ataque -> perde 2000 ATK -> chega a 0 e é destruído!
        p.vezDoJogador = false
        p.maoOponente.clear()
        p.maoOponente.add(CatalogoYugiohLuna.buscarCartaPorId(15)) // 1900 ATK
        val resOp = p.invocarMonstroNormalOuBaixar(paraJogador = false, indiceMao = 0, emAtaque = true)
        assertTrue(resOp.sucesso)
        assertTrue("Monstro com <= 2000 ATK invocado em Ataque deve ser destruído pelo efeito de Slifer", p.monstrosOponente.isEmpty())
        assertTrue(p.cemiterioOponente.any { it.id == 15 })
    }

    @Test
    fun obeliscoRevividoPorRenascimentoDeveIrAoCemiterioNaEndPhase() {
        val p = criarPartidaControlada()
        p.cemiterioJogador.add(CatalogoYugiohLuna.buscarCartaPorId(59)) // Obelisco
        val revivido = p.aplicarRenascimentoDoMonstro(paraJogador = true)
        assertNotNull(revivido)
        assertTrue(revivido!!.invocadoEspecialmente)
        assertTrue(revivido.destruirNaEndPhase)

        p.encerrarTurnoAtual()
        assertTrue("Deus Egípcio invocado especialmente deve ser enviado ao cemitério na End Phase", p.monstrosJogador.isEmpty())
        assertTrue(p.cemiterioJogador.any { it.id == 59 })
    }

    // --- 4. ARMADILHAS OFICIAIS (BURACO ARMADILHA, MESMO TURNO, 3 ZONAS, JINZO, TABULEIRO DO DESTINO) ---

    @Test
    fun buracoArmadilhaDeveAtivarNaInvocacaoNormalOuVirarENaoNaBatalhaNemNoMesmoTurno() {
        val p = criarPartidaControlada()
        p.turnoNumero = 2
        val trapHole = CatalogoYugiohLuna.buscarCartaPorId(30) // ARM_BURACO

        // Armadilha baixada no Turno 1 pelo oponente (já pode ativar no Turno 2)
        p.zonasMagiaArmadilhaOponente.add(CartaBackrowEmCampoYugioh(trapHole, oculta = true, turnoColocada = 1))

        // Invocar Kuriboh (300 ATK) NÃO ativa Buraco Armadilha
        p.maoJogador.clear()
        p.maoJogador.add(CatalogoYugiohLuna.buscarCartaPorId(5))
        p.invocarMonstroNormalOuBaixar(paraJogador = true, indiceMao = 0, emAtaque = true)
        assertEquals(1, p.monstrosJogador.size)
        assertEquals("Buraco Armadilha não deve ser gasto contra ATK < 1000", 1, p.zonasMagiaArmadilhaOponente.size)

        // Novo turno: Invocar Vorse Raider (1900 ATK) ATIVA Buraco Armadilha na Invocação!
        p.invocacaoNormalUsadaNoTurno = false
        p.maoJogador.add(CatalogoYugiohLuna.buscarCartaPorId(15))
        val res = p.invocarMonstroNormalOuBaixar(paraJogador = true, indiceMao = 0, emAtaque = true)
        assertTrue(res.sucesso)
        assertTrue("Vorse Raider deve ter sido destruído por Buraco Armadilha na invocação", p.monstrosJogador.none { it.cartaBase.id == 15 })
        assertTrue(p.cemiterioJogador.any { it.id == 15 })
        assertTrue("Buraco Armadilha deve ir para o cemitério após ativar", p.zonasMagiaArmadilhaOponente.isEmpty())
    }

    @Test
    fun armadilhaNaoPodeAtivarNoMesmoTurnoEmQueFoiBaixadaE3ZonasNaoSubstituemExistentes() {
        val p = criarPartidaControlada()
        p.turnoNumero = 3
        p.maoJogador.clear()
        repeat(4) { p.maoJogador.add(CatalogoYugiohLuna.buscarCartaPorId(28)) }

        assertTrue(p.baixarArmadilha(paraJogador = true, indiceMao = 0).sucesso)
        assertTrue(p.baixarArmadilha(paraJogador = true, indiceMao = 0).sucesso)
        assertTrue(p.baixarArmadilha(paraJogador = true, indiceMao = 0).sucesso)
        assertEquals(3, p.zonasMagiaArmadilhaJogador.size)

        val quarta = p.baixarArmadilha(paraJogador = true, indiceMao = 0)
        assertFalse("Com 3 Zonas de Magia/Armadilha ocupadas, não pode baixar a 4ª carta nem substituir", quarta.sucesso)
        assertEquals(3, p.zonasMagiaArmadilhaJogador.size)
        assertEquals(0, p.cemiterioJogador.size)

        // Simula ataque no MESMO turno (turnoNumero == turnoColocada): armadilha não pode ativar!
        val atacanteOp = MonstroEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(15), 1900, 1200, emAtaque = true)
        p.monstrosOponente.add(atacanteOp)
        p.resolverAtaqueOponente(atacanteOp)
        assertEquals("Armadilha baixada no mesmo turno não pode ativar", 3, p.zonasMagiaArmadilhaJogador.size)
        assertEquals(1, p.monstrosOponente.size)
    }

    @Test
    fun jinzoOcultoEmDefesaNaoAnulaArmadilhasMasFaceParaCimaAnula() {
        val p = criarPartidaControlada()
        val jinzoOculto = MonstroEmCampoYugioh(
            cartaBase = CatalogoYugiohLuna.buscarCartaPorId(12),
            atkAtual = 2400,
            defAtual = 1500,
            emAtaque = false,
            oculto = true
        )
        p.monstrosJogador.add(jinzoOculto)

        assertFalse("Jinzo virado para baixo não deve ativar efeito contínuo", p.temJinzoEmCampo())
        jinzoOculto.oculto = false
        assertTrue("Jinzo face para cima deve anular armadilhas", p.temJinzoEmCampo())
    }

    @Test
    fun forcaEspelhoDestroiApenasMonstrosEmAtaquePreservandoDefensores() {
        val p = criarPartidaControlada()
        p.turnoNumero = 3
        val defensor = MonstroEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(6), 800, 2000, emAtaque = false)
        val atacante = MonstroEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(15), 1900, 1200, emAtaque = true)
        p.monstrosJogador.addAll(listOf(defensor, atacante))
        p.zonasMagiaArmadilhaOponente.add(CartaBackrowEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(28), oculta = true, turnoColocada = 2))

        p.resolverAtaqueJogador(atacante)

        assertTrue(p.zonasMagiaArmadilhaOponente.isEmpty())
        assertEquals(1, p.monstrosJogador.size)
        assertEquals("Elfo Místico", p.monstrosJogador.first().cartaBase.nome)
    }

    @Test
    fun tabuleiroDoDestinoDeveUsarAs4CartasReaisDeMensagemEspiritualECompletarFINALEm4TurnosDoOponente() {
        val cartasJog = listOf(
            CatalogoYugiohLuna.buscarCartaPorId(70), // Mensagem Espiritual I
            CatalogoYugiohLuna.buscarCartaPorId(71), // Mensagem Espiritual N
            CatalogoYugiohLuna.buscarCartaPorId(72), // Mensagem Espiritual A
            CatalogoYugiohLuna.buscarCartaPorId(73)  // Mensagem Espiritual L
        ) + List(16) { CatalogoYugiohLuna.buscarCartaPorId(36) }
        val p = criarPartidaControlada(cartasJogador = cartasJog)
        // Garante que as 4 cartas reais de Mensagem Espiritual estão no Deck ou na mão (não duplicadas)
        p.maoJogador.clear()
        p.deckJogador.clear()
        p.maoJogador.add(CatalogoYugiohLuna.buscarCartaPorId(39)) // Tabuleiro do Destino
        p.maoJogador.add(CatalogoYugiohLuna.buscarCartaPorId(70)) // Mensagem Espiritual I na mão
        p.deckJogador.add(CatalogoYugiohLuna.buscarCartaPorId(71)) // N no Deck
        p.deckJogador.add(CatalogoYugiohLuna.buscarCartaPorId(72)) // A no Deck
        p.deckJogador.add(CatalogoYugiohLuna.buscarCartaPorId(73)) // L no Deck
        repeat(10) { p.deckJogador.add(CatalogoYugiohLuna.buscarCartaPorId(36)) }

        // Regra oficial: Mensagem Espiritual NÃO pode ser ativada manualmente da mão!
        val tentarAtivarManual = p.ativarMagia(paraJogador = true, indiceMao = 1)
        assertFalse("Mensagem Espiritual não pode ser ativada manualmente da mão", tentarAtivarManual.sucesso)

        // Baixa Tabuleiro do Destino no Turno 1
        assertTrue(p.baixarArmadilha(paraJogador = true, indiceMao = 0).sucesso)

        // Não pode ativar no mesmo turno em que foi baixado
        assertFalse(p.ativarArmadilhaContinua(paraJogador = true, indiceZona = 0).sucesso)

        // Turno 2 (Oponente): ativa face para cima na Standby Phase (letra F)
        p.encerrarTurnoAtual()
        p.iniciarProximoTurno()
        val tab = p.zonasMagiaArmadilhaJogador.first()
        assertFalse(tab.oculta)
        assertEquals(1, p.contarLetrasDestinoEmCampo(doJogador = true))

        // Fim do 1º turno do oponente -> puxa carta real "I" da mão e coloca no campo!
        p.encerrarTurnoAtual()
        assertEquals(2, p.contarLetrasDestinoEmCampo(doJogador = true))
        assertTrue("Mensagem Espiritual I deve ter saído da mão para o campo", p.maoJogador.none { it.id == 70 })
        assertTrue("Mensagem Espiritual I deve estar em campo como carta real", p.zonasMagiaArmadilhaJogador.any { it.carta.id == 70 })
        assertFalse(p.dueloEncerrado)

        // Mais 3 finais de turno do oponente -> puxa N, A e L do Deck (usando Zona de Monstros ao lotar 3 Zonas M/A) -> VITÓRIA!
        repeat(3) {
            p.vezDoJogador = false
            p.turnoNumero += 2
            p.encerrarTurnoAtual()
        }

        assertTrue("Ao ter Tabuleiro do Destino + as 4 cartas reais I, N, A e L em campo, vence imediatamente", p.dueloEncerrado)
        assertEquals("Edson", p.vencedorDuelo)
        assertEquals(5, p.contarLetrasDestinoEmCampo(doJogador = true))
    }

    @Test
    fun destruirUmaUnicaMensagemEspiritualDeveEnviarTabuleiroETodasAsOutrasMensagensAoCemiterio() {
        val p = criarPartidaControlada()
        p.turnoNumero = 3
        p.vezDoJogador = true

        // Oponente tem Tabuleiro do Destino (Zona 0) + Mensagem Espiritual I (Zona 1) + Mensagem Espiritual N (Zona 2)
        p.zonasMagiaArmadilhaOponente.add(CartaBackrowEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(39), oculta = false, turnoColocada = 1, contadorProgresso = 3))
        p.zonasMagiaArmadilhaOponente.add(CartaBackrowEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(70), oculta = false, turnoColocada = 2))
        p.zonasMagiaArmadilhaOponente.add(CartaBackrowEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(71), oculta = false, turnoColocada = 2))

        // Jogador destrói APENAS a Mensagem Espiritual I (Zona 1) com Tufão Espacial Místico
        p.maoJogador.clear()
        p.maoJogador.add(CatalogoYugiohLuna.buscarCartaPorId(67)) // MST
        val res = p.ativarMagia(paraJogador = true, indiceMao = 0, indiceAlvo = 1)
        assertTrue(res.sucesso)
        assertTrue("Destruir 1 Mensagem Espiritual deve enviar Tabuleiro e TODAS as mensagens ao Cemitério", p.zonasMagiaArmadilhaOponente.isEmpty())
        assertTrue(p.cemiterioOponente.any { it.id == 39 })
        assertTrue(p.cemiterioOponente.any { it.id == 70 })
        assertTrue(p.cemiterioOponente.any { it.id == 71 })
    }

    @Test
    fun tabuleiroDoDestinoNaoAvancaSeProximaLetraNaoEstiverNaMaoNemNoDeck() {
        val p = criarPartidaControlada()
        p.maoJogador.clear()
        p.deckJogador.clear()
        p.cemiterioJogador.add(CatalogoYugiohLuna.buscarCartaPorId(70)) // I está no cemitério!
        p.zonasMagiaArmadilhaJogador.add(CartaBackrowEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(39), oculta = false, turnoColocada = 1, contadorProgresso = 1))

        p.vezDoJogador = false
        p.turnoNumero = 2
        p.encerrarTurnoAtual()

        assertEquals("Sem a carta real Mensagem Espiritual I na mão ou no Deck, Tabuleiro do Destino não pode avançar", 1, p.contarLetrasDestinoEmCampo(doJogador = true))
    }

    @Test
    fun santuarioNegroDeveNegarAtaqueNaMoedaECausarMetadeDoAtkDeDano() {
        val p = criarPartidaControlada()
        p.turnoNumero = 3
        p.magiaCampoJogador = CatalogoYugiohLuna.buscarCartaPorId(74) // Santuário Negro
        val atacanteOp = MonstroEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(13), 3000, 2500, emAtaque = true)
        p.monstrosOponente.add(atacanteOp)

        val res = p.resolverAtaqueOponente(atacanteOp, resultadoMoedaSantuario = true)
        assertTrue(res.sucesso)
        assertEquals("Santuário Negro deve anular o ataque (LP jogador intacto)", 4000, p.lpJogador)
        assertEquals("Santuário Negro deve causar metade do ATK do atacante (1500) ao oponente", 2500, p.lpOponente)
    }

    @Test
    fun auditoriaDeTodosOs11DecksDeveGarantirCartasDeComboObrigatoriasESemCartasInuteis() {
        val decks = CatalogoYugiohLuna.decksPredefinidos
        assertEquals(11, decks.size)

        // Deck 1 (Yugi): 2x Mago Negro + Buster Blader + Polimerização (Paladino Negro no Extra Deck)
        val d1 = decks.first { it.id == 1 }.idsCartasPadrao
        assertTrue(d1.count { it == 1 } >= 2)
        assertTrue(3 in d1 && 65 in d1)

        // Deck 2 (Kaiba): Senhor dos Dragões + Flauta de Invocação de Dragões + Saggi/Sangan para Vírus Esmagador
        val d2 = decks.first { it.id == 2 }.idsCartasPadrao
        assertTrue(14 in d2 && 76 in d2 && 46 in d2 && (35 in d2 || 84 in d2))

        // Deck 3 (Joey): Mago do Tempo + Dragão Bebê + Polimerização (Dragão Milenar)
        val d3 = decks.first { it.id == 3 }.idsCartasPadrao
        assertTrue(10 in d3 && 77 in d3 && 65 in d3)

        // Deck 5 (Mai): Dama Harpia + Irmãs de Harpia + Egoísta Elegante + Campo de Caça das Harpias
        val d5 = decks.first { it.id == 5 }.idsCartasPadrao
        assertTrue(17 in d5 && 18 in d5 && 79 in d5 && 80 in d5)

        // Deck 6 (Pegasus): Mundo Toon + Sereia Toon + Índice de Conteúdo Toon
        val d6 = decks.first { it.id == 6 }.idsCartasPadrao
        assertTrue(32 in d6 && 81 in d6 && 82 in d6)

        // Deck 7 (Bakura): Tabuleiro do Destino + 4 cartas reais I, N, A, L + Santuário Negro + Necrofear + Diabound
        val d7 = decks.first { it.id == 7 }.idsCartasPadrao
        assertTrue(39 in d7 && 70 in d7 && 71 in d7 && 72 in d7 && 73 in d7 && 74 in d7 && 37 in d7 && 38 in d7)

        // Deck 9 (Jaden): Sparkman + Clayman + Polimerização (Trovão Gigante) preservando todos os monstros antigos (regra aditiva)
        val d9 = decks.first { it.id == 9 }.idsCartasPadrao
        assertTrue(55 in d9 && 56 in d9 && 65 in d9)

        // Deck 10 (Exodia): 5 peças + Sangan (buscador)
        val d10 = decks.first { it.id == 10 }.idsCartasPadrao
        assertTrue(listOf(60, 61, 62, 63, 64, 84).all { it in d10 })

        // Deck 11 (Deuses Egípcios): 3 Deuses + Invocação Dupla
        val d11 = decks.first { it.id == 11 }.idsCartasPadrao
        assertTrue(listOf(58, 59, 42, 85).all { it in d11 })
    }

    @Test
    fun egoistaEleganteCampoDeCacaDasHarpiasEFlautaDosDragoesDevemSeguirRegrasOficiais() {
        val p = criarPartidaControlada()
        p.turnoNumero = 3
        p.maoJogador.clear()
        p.deckJogador.clear()
        p.maoJogador.add(CatalogoYugiohLuna.buscarCartaPorId(18)) // Irmãs de Harpia
        p.maoJogador.add(CatalogoYugiohLuna.buscarCartaPorId(79)) // Egoísta Elegante
        p.maoJogador.add(CatalogoYugiohLuna.buscarCartaPorId(80)) // Campo de Caça das Harpias

        // Irmãs de Harpia não pode ser Invocada Normalmente
        p.monstrosJogador.add(MonstroEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(17), 1300, 1400)) // Dama Harpia
        assertFalse("Irmãs de Harpia não pode ser Invocada Normalmente", p.invocarMonstroNormalOuBaixar(true, 0, true).sucesso)

        // Ativa Campo de Caça das Harpias (+200 ATK/DEF para Bestas Aladas)
        assertTrue(p.ativarMagia(true, 2).sucesso)
        assertEquals("Dama Harpia deve ganhar +200 ATK com Campo de Caça das Harpias", 1500, p.monstrosJogador.first().atkAtual)

        // Coloca uma armadilha no campo do oponente para testar a destruição do Campo de Caça
        p.zonasMagiaArmadilhaOponente.add(CartaBackrowEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(28), oculta = true, turnoColocada = 1))

        // Ativa Egoísta Elegante -> Invoca Especialmente Irmãs de Harpia da mão -> Campo de Caça destrói a armadilha rival!
        assertTrue(p.ativarMagia(true, 1).sucesso)
        assertEquals(2, p.monstrosJogador.size)
        assertEquals(2150, p.monstrosJogador.last().atkAtual) // 1950 + 200
        assertTrue("Campo de Caça das Harpias deve destruir 1 Magia/Armadilha do oponente ao invocar Irmãs de Harpia", p.zonasMagiaArmadilhaOponente.isEmpty())

        // Flauta de Invocação de Dragões: exige Senhor dos Dragões e invoca até 2 Dragões da mão
        val p2 = criarPartidaControlada()
        p2.maoJogador.clear()
        p2.maoJogador.add(CatalogoYugiohLuna.buscarCartaPorId(76)) // Flauta
        p2.maoJogador.add(CatalogoYugiohLuna.buscarCartaPorId(13)) // Dragão Branco 1
        p2.maoJogador.add(CatalogoYugiohLuna.buscarCartaPorId(13)) // Dragão Branco 2
        assertFalse("Flauta exige Senhor dos Dragões em campo", p2.ativarMagia(true, 0).sucesso)

        p2.monstrosJogador.add(MonstroEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(14), 1200, 1100)) // Senhor dos Dragões
        assertTrue(p2.ativarMagia(true, 0).sucesso)
        assertEquals("Flauta deve invocar até 2 Dragões da mão", 3, p2.monstrosJogador.size)
    }

    @Test
    fun virusEsmagadorSanganInvocacaoDuplaDanoPerfuranteEPaladinoNegroDevemFuncionarOficialmente() {
        // 1. Sangan enviado ao cemitério (por tributo ou destruição) busca 1 monstro com <= 1500 ATK do Deck!
        val p = criarPartidaControlada()
        p.deckJogador.clear()
        p.deckJogador.add(CatalogoYugiohLuna.buscarCartaPorId(60)) // Exodia (1000 ATK <= 1500)
        p.maoJogador.clear()
        val sangan = MonstroEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(84), 1000, 600)
        p.monstrosJogador.add(sangan)
        p.destruirMonstro(sangan, doJogador = true, destruidoPeloOponente = true)
        assertTrue("Sangan deve buscar Exodia (<= 1500 ATK) do Deck para a mão ao ir ao cemitério", p.maoJogador.any { it.id == 60 })

        // 2. Invocação Dupla permite 2 Invocações Normais no mesmo turno
        val p2 = criarPartidaControlada()
        p2.maoJogador.clear()
        p2.maoJogador.add(CatalogoYugiohLuna.buscarCartaPorId(85)) // Invocação Dupla
        p2.maoJogador.add(CatalogoYugiohLuna.buscarCartaPorId(11))
        p2.maoJogador.add(CatalogoYugiohLuna.buscarCartaPorId(15))
        assertTrue(p2.ativarMagia(true, 0).sucesso)
        assertTrue(p2.invocarMonstroNormalOuBaixar(true, 0, true).sucesso)
        assertTrue("Com Invocação Dupla, segunda Invocação Normal no turno deve ser permitida", p2.invocarMonstroNormalOuBaixar(true, 0, true).sucesso)

        // 3. Vírus Esmagador de Cartas oficial: tributa 1 Trevas <= 1000 ATK e destrói >= 1500 ATK no campo E na mão rival
        val p3 = criarPartidaControlada()
        p3.turnoNumero = 3
        p3.monstrosJogador.add(MonstroEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(35), 600, 1500)) // Saggi (Trevas, 600 ATK)
        p3.zonasMagiaArmadilhaJogador.add(CartaBackrowEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(46), oculta = true, turnoColocada = 1))
        p3.monstrosOponente.add(MonstroEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(13), 3000, 2500))
        p3.maoOponente.clear()
        p3.maoOponente.add(CatalogoYugiohLuna.buscarCartaPorId(15)) // Vorse Raider 1900 ATK na mão
        p3.maoOponente.add(CatalogoYugiohLuna.buscarCartaPorId(6))  // Elfo Místico 800 ATK na mão
        val resVirus = p3.ativarVirusEsmagadorDeCartas(paraJogador = true)
        assertTrue(resVirus.sucesso)
        assertTrue("Saggi deve ter sido tributado pelo Vírus Esmagador", p3.monstrosJogador.isEmpty())
        assertTrue("Dragão Branco (3000 ATK) no campo rival deve ser destruído", p3.monstrosOponente.isEmpty())
        assertEquals("Apenas Elfo Místico (800 ATK) sobrevive na mão rival", 1, p3.maoOponente.size)
        assertEquals(6, p3.maoOponente.first().id)

        // 4. Dragão Cibernético Final causa Dano Perfurante contra monstro em Defesa
        val p4 = criarPartidaControlada()
        p4.turnoNumero = 3
        val cyberEnd = MonstroEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(52), 4000, 2800, emAtaque = true)
        val elfoDef = MonstroEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(6), 800, 2000, emAtaque = false)
        p4.monstrosJogador.add(cyberEnd)
        p4.monstrosOponente.add(elfoDef)
        val resPerf = p4.resolverAtaqueJogador(cyberEnd, alvo = elfoDef)
        assertTrue(resPerf.sucesso)
        assertEquals("Dano perfurante de 4000 - 2000 = 2000 LP", 2000, p4.lpOponente)

        // 5. Paladino Negro ganha +500 por cada Dragão em ambos os campos e cemitérios
        val p5 = criarPartidaControlada()
        val paladino = MonstroEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(75), 2900, 2400, emAtaque = true)
        p5.monstrosJogador.add(paladino)
        p5.cemiterioJogador.add(CatalogoYugiohLuna.buscarCartaPorId(8)) // Dragão Negro
        p5.cemiterioOponente.add(CatalogoYugiohLuna.buscarCartaPorId(13)) // Dragão Branco
        p5.recalcularEfeitosContinuos()
        assertEquals("Paladino Negro deve ganhar +1000 ATK pelos 2 Dragões nos cemitérios (2900+1000=3900)", 3900, paladino.atkAtual)
    }

    @Test
    fun gaiaMatadorDeDragoesEBusterBladerDestruidorDeDragoesDevemSeguirRegrasOficiais() {
        // 1. Gaia, o Matador de Dragões (ID 88) = Gaia (86) + Maldição do Dragão (87) + Polimerização (65)
        val p1 = criarPartidaControlada()
        p1.maoJogador.clear()
        p1.maoJogador.add(CatalogoYugiohLuna.buscarCartaPorId(86)) // Gaia, o Cavaleiro Impetuoso
        p1.maoJogador.add(CatalogoYugiohLuna.buscarCartaPorId(87)) // Maldição do Dragão
        p1.maoJogador.add(CatalogoYugiohLuna.buscarCartaPorId(65)) // Polimerização

        val fusoesGaia = p1.obterFusoesPossiveisJogador()
        assertTrue("Gaia, o Matador de Dragões deve estar disponível com Gaia + Maldição do Dragão", fusoesGaia.any { it.idMonstroFusao == 88 })
        val resGaia = p1.executarFusao(true, fusoesGaia.first { it.idMonstroFusao == 88 }, emAtaque = true)
        assertTrue(resGaia.sucesso)
        assertEquals(88, p1.monstrosJogador.first().cartaBase.id)
        assertEquals(2600, p1.monstrosJogador.first().atkAtual)

        // 2. Buster Blader, o Espadachim Destruidor de Dragões (ID 89) = Buster Blader (3) + qualquer 1 Dragão (ex.: Maldição do Dragão 87)
        val p2 = criarPartidaControlada()
        p2.turnoNumero = 3
        p2.maoJogador.clear()
        p2.maoJogador.add(CatalogoYugiohLuna.buscarCartaPorId(3))  // Buster Blader
        p2.maoJogador.add(CatalogoYugiohLuna.buscarCartaPorId(87)) // Maldição do Dragão (Tipo Dragão)
        p2.maoJogador.add(CatalogoYugiohLuna.buscarCartaPorId(65)) // Polimerização

        val fusoesBuster = p2.obterFusoesPossiveisJogador()
        assertTrue("Buster Blader Destruidor de Dragões deve aceitar Buster Blader + qualquer Dragão", fusoesBuster.any { it.idMonstroFusao == 89 })
        val resBuster = p2.executarFusao(true, fusoesBuster.first { it.idMonstroFusao == 89 }, emAtaque = true)
        assertTrue(resBuster.sucesso)
        val destruidor = p2.monstrosJogador.first()
        assertEquals(89, destruidor.cartaBase.id)

        // Não pode atacar diretamente!
        val resDireto = p2.resolverAtaqueJogador(destruidor)
        assertFalse("Buster Blader Destruidor de Dragões não pode atacar diretamente", resDireto.sucesso)

        // Coloca 1 Dragão Branco em Ataque no campo rival -> deve mudar para Defesa e dar +1000 ATK/DEF (2800+1000=3800) e causar dano perfurante (3800 - 2500 = 1300)!
        val dragaoOp = MonstroEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(13), 3000, 2500, emAtaque = true, oculto = false)
        p2.monstrosOponente.add(dragaoOp)
        p2.recalcularEfeitosContinuos()
        assertFalse("Dragão rival deve ser forçado à Posição de Defesa pelo efeito de Buster Blader Destruidor de Dragões", dragaoOp.emAtaque)
        assertEquals("Ganha +1000 ATK por Dragão rival (2800 + 1000 = 3800)", 3800, destruidor.atkAtual)
        assertEquals("Ganha +1000 DEF por Dragão rival (2500 + 1000 = 3500)", 3500, destruidor.defAtual)

        val resPerf = p2.resolverAtaqueJogador(destruidor, alvo = dragaoOp)
        assertTrue(resPerf.sucesso)
        assertEquals("Dano perfurante contra Dragão Branco em Defesa (3800 - 2500 = 1300 -> 2700 LP)", 2700, p2.lpOponente)
    }

    @Test
    fun ritualDoLustroNegroCavaleiroMestreDosDragoesEEspelhoDoDragaoDevemSeguirRegrasOficiais() {
        val p = criarPartidaControlada()
        p.maoJogador.clear()
        p.maoJogador.add(CatalogoYugiohLuna.buscarCartaPorId(90)) // Soldado do Lustro Negro (Ritual Nv 8)
        p.maoJogador.add(CatalogoYugiohLuna.buscarCartaPorId(91)) // Ritual do Lustro Negro
        p.maoJogador.add(CatalogoYugiohLuna.buscarCartaPorId(13)) // Dragão Branco (Nv 8 -> tributo suficiente para soma >= 8)

        // Soldado do Lustro Negro não pode ser Invocado Normalmente
        assertFalse("Monstro de Ritual não pode ser Invocado Normalmente", p.invocarMonstroNormalOuBaixar(true, 0, true).sucesso)

        // Ativa Ritual do Lustro Negro -> tributa Dragão Branco (Nv 8) da mão e invoca Soldado do Lustro Negro (3000 ATK)!
        val resRitual = p.ativarMagia(true, 1)
        assertTrue("Ritual do Lustro Negro deve invocar Soldado do Lustro Negro", resRitual.sucesso)
        assertEquals(1, p.monstrosJogador.size)
        assertEquals(90, p.monstrosJogador.first().cartaBase.id)
        assertEquals(3000, p.monstrosJogador.first().atkAtual)
        assertFalse("Invocação-Ritual não consome Invocação Normal", p.invocacaoNormalUsadaNoTurno)

        // Agora testa Espelho do Dragão (ID 93): bane 3 Dragões Brancos do cemitério para fundir Dragão Branco Supremo!
        p.cemiterioJogador.clear()
        repeat(3) { p.cemiterioJogador.add(CatalogoYugiohLuna.buscarCartaPorId(13)) }
        p.maoJogador.clear()
        p.maoJogador.add(CatalogoYugiohLuna.buscarCartaPorId(93)) // Espelho do Dragão
        val resEspelho = p.ativarMagia(true, 0)
        assertTrue("Espelho do Dragão deve fundir Dragão Branco Supremo banindo 3 Dragões Brancos do cemitério", resEspelho.sucesso)
        assertTrue(p.monstrosJogador.any { it.cartaBase.id == 44 })
        assertEquals(3, p.cartasBanidasJogador.count { it.id == 13 })

        // Agora tem Soldado do Lustro Negro (90) e Dragão Branco Supremo (44) no campo -> funde Cavaleiro Mestre dos Dragões (ID 92)!
        p.maoJogador.add(CatalogoYugiohLuna.buscarCartaPorId(65)) // Polimerização
        val fusoesMestre = p.obterFusoesPossiveisJogador()
        assertTrue("Cavaleiro Mestre dos Dragões deve estar disponível", fusoesMestre.any { it.idMonstroFusao == 92 })
        val resMestre = p.executarFusao(true, fusoesMestre.first { it.idMonstroFusao == 92 }, emAtaque = true)
        assertTrue(resMestre.sucesso)
        val mestre = p.monstrosJogador.first { it.cartaBase.id == 92 }
        assertEquals(5000, mestre.atkAtual)

        // Com mais 1 Dragão no seu campo, Cavaleiro Mestre dos Dragões ganha +500 ATK (5500 ATK)!
        p.monstrosJogador.add(MonstroEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(77), 1200, 700, emAtaque = true, oculto = false))
        p.recalcularEfeitosContinuos()
        assertEquals("Cavaleiro Mestre dos Dragões ganha +500 ATK por cada outro Dragão que você controla", 5500, mestre.atkAtual)
    }

    @Test
    fun desfazerMagiaMilFacasExplosaoBrancaEBolaDeFogoInfernalDevemSeguirRegrasOficiais() {
        // 1. Desfazer Magia (ID 94): destrói Magia face para cima ou oculta, mas NÃO destrói Armadilha oculta (apenas revela)
        val p1 = criarPartidaControlada()
        p1.zonasMagiaArmadilhaOponente.add(CartaBackrowEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(28), oculta = true, turnoColocada = 1)) // Armadilha
        p1.zonasMagiaArmadilhaOponente.add(CartaBackrowEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(25), oculta = false, turnoColocada = 1, turnosRestantes = 3)) // Magia
        p1.maoJogador.clear()
        p1.maoJogador.add(CatalogoYugiohLuna.buscarCartaPorId(94))
        p1.maoJogador.add(CatalogoYugiohLuna.buscarCartaPorId(94))

        assertTrue(p1.ativarMagia(true, 0, indiceAlvo = 0).sucesso)
        assertEquals("Desfazer Magia não destrói Armadilha", 2, p1.zonasMagiaArmadilhaOponente.size)
        assertTrue(p1.ativarMagia(true, 0, indiceAlvo = 1).sucesso)
        assertEquals("Desfazer Magia destrói Espadas da Luz Reveladora", 1, p1.zonasMagiaArmadilhaOponente.size)

        // 2. Mil Facas (ID 95): exige Mago Negro em campo e destrói 1 monstro rival
        val p2 = criarPartidaControlada()
        p2.maoJogador.clear()
        p2.maoJogador.add(CatalogoYugiohLuna.buscarCartaPorId(95))
        p2.monstrosOponente.add(MonstroEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(13), 3000, 2500))
        assertFalse("Mil Facas exige Mago Negro em campo", p2.ativarMagia(true, 0).sucesso)
        p2.monstrosJogador.add(MonstroEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(1), 2500, 2100))
        assertTrue(p2.ativarMagia(true, 0).sucesso)
        assertTrue(p2.monstrosOponente.isEmpty())

        // 3. Explosão Branca de Destruição (ID 96): exige Dragão Branco, destrói campo rival e bloqueia ataque de Dragão Branco no turno
        val p3 = criarPartidaControlada()
        p3.turnoNumero = 3
        val dragaoBranco = MonstroEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(13), 3000, 2500)
        p3.monstrosJogador.add(dragaoBranco)
        p3.monstrosOponente.add(MonstroEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(15), 1900, 1200))
        p3.maoJogador.clear()
        p3.maoJogador.add(CatalogoYugiohLuna.buscarCartaPorId(96))
        assertTrue(p3.ativarMagia(true, 0).sucesso)
        assertTrue(p3.monstrosOponente.isEmpty())
        assertTrue("Dragão Branco não pode atacar no turno de Explosão Branca", dragaoBranco.bloqueadoAtacarNesteTurno)

        // 4. Bola de Fogo Infernal (ID 97): exige Dragão Negro, causa 2400 de dano e bloqueia ataque dele no turno
        val p4 = criarPartidaControlada()
        p4.turnoNumero = 3
        val dragaoNegro = MonstroEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(8), 2400, 2000)
        p4.monstrosJogador.add(dragaoNegro)
        p4.maoJogador.clear()
        p4.maoJogador.add(CatalogoYugiohLuna.buscarCartaPorId(97))
        assertTrue(p4.ativarMagia(true, 0).sucesso)
        assertEquals(1600, p4.lpOponente)
        assertTrue("Dragão Negro não pode atacar no turno de Bola de Fogo Infernal", dragaoNegro.bloqueadoAtacarNesteTurno)

        // 5. Verifica peças nos Decks 1 e 2
        val d1 = CatalogoYugiohLuna.decksPredefinidos.first { it.id == 1 }.idsCartasPadrao
        assertTrue("Deck 1 do Yugi deve ter Gaia (86), Maldição do Dragão (87), Buster Blader (3), Soldado do Lustro Negro (90) e Ritual (91)", listOf(3, 86, 87, 90, 91).all { it in d1 })
        val d2 = CatalogoYugiohLuna.decksPredefinidos.first { it.id == 2 }.idsCartasPadrao
        assertTrue("Deck 2 do Kaiba deve ter 3 Dragões Brancos (13), Soldado do Lustro Negro (90), Ritual (91) e Espelho do Dragão (93)", d2.count { it == 13 } == 3 && listOf(90, 91, 93, 96).all { it in d2 })
    }

    @Test
    fun destruirTabuleiroDoDestinoComRemocaoDeArmadilhaDeveEnviarTodasAsPecasAoCemiterioEZerarProgresso() {
        val p = criarPartidaControlada()
        p.turnoNumero = 3
        p.vezDoJogador = true

        // Oponente tem Tabuleiro do Destino ativo face para cima em F-I-N (progresso 3)
        val tabOp = CartaBackrowEmCampoYugioh(
            carta = CatalogoYugiohLuna.buscarCartaPorId(39),
            oculta = false,
            turnoColocada = 1,
            contadorProgresso = 3
        )
        p.zonasMagiaArmadilhaOponente.add(tabOp)

        // Jogador usa Remover Armadilha (ID 69) para destruir a armadilha face para cima
        p.maoJogador.clear()
        p.maoJogador.add(CatalogoYugiohLuna.buscarCartaPorId(69)) // Remover Armadilha
        val resRem = p.ativarMagia(paraJogador = true, indiceMao = 0)
        assertTrue("Remover Armadilha deve destruir Tabuleiro do Destino face para cima", resRem.sucesso)
        assertTrue("Tabuleiro do Destino deve sair do campo do oponente", p.zonasMagiaArmadilhaOponente.isEmpty())
        assertTrue("Tabuleiro do Destino deve ir para o cemitério", p.cemiterioOponente.any { it.id == 39 })

        // Encerrar turno do jogador NÃO deve mais avançar Tabuleiro do Destino
        p.encerrarTurnoAtual()
        assertFalse(p.dueloEncerrado)
    }

    @Test
    fun tufaoEspacialMisticoEEspanadorDePenasDaHarpiaDevemDestruirMagiasEArmadilhasDoOponente() {
        val p = criarPartidaControlada()
        p.turnoNumero = 3
        p.vezDoJogador = true

        // Oponente tem 1 Armadilha oculta (Zona 0), 1 Espadas da Luz ativa (Zona 1) e Magia de Campo Arranha-Céu
        p.zonasMagiaArmadilhaOponente.add(CartaBackrowEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(28), oculta = true, turnoColocada = 2))
        p.zonasMagiaArmadilhaOponente.add(CartaBackrowEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(25), oculta = false, turnoColocada = 2, turnosRestantes = 3))
        p.magiaCampoOponente = CatalogoYugiohLuna.buscarCartaPorId(57)

        // Jogador escolhe destruir especificamente a Zona 1 (Espadas da Luz Reveladora) com Tufão Espacial Místico (ID 67)
        p.maoJogador.clear()
        p.maoJogador.add(CatalogoYugiohLuna.buscarCartaPorId(67)) // Tufão Espacial Místico
        p.maoJogador.add(CatalogoYugiohLuna.buscarCartaPorId(68)) // Espanador de Penas da Harpia
        p.indiceAlvoBackrowSelecionado = 1

        val resMst = p.ativarMagia(paraJogador = true, indiceMao = 0, indiceAlvo = 1)
        assertTrue("Tufão Espacial Místico deve destruir a carta alvo", resMst.sucesso)
        assertEquals("Espadas da Luz deve ter sido destruída e liberado ataques", 0, p.obterTurnosEspadasAtivas(doJogador = false))
        assertEquals(1, p.zonasMagiaArmadilhaOponente.size)

        // Agora ativa Espanador de Penas da Harpia (ID 68, Limitada a 1 cópia): destrói tudo que restou + Magia de Campo!
        assertEquals("Espanador de Penas da Harpia deve ser Limitada a 1 cópia", 1, CatalogoYugiohLuna.buscarCartaPorId(68).limiteCopiasNoDeck)
        val resDuster = p.ativarMagia(paraJogador = true, indiceMao = 0)
        assertTrue(resDuster.sucesso)
        assertTrue("Espanador deve limpar todas as Zonas de Magia e Armadilha do oponente", p.zonasMagiaArmadilhaOponente.isEmpty())
        assertNull("Espanador também deve destruir a Magia de Campo do oponente", p.magiaCampoOponente)
    }

    @Test
    fun removerArmadilhaNaoPodeDestruirArmadilhaOcultaOuMagia() {
        val p = criarPartidaControlada()
        p.turnoNumero = 3
        p.zonasMagiaArmadilhaOponente.add(CartaBackrowEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(28), oculta = true, turnoColocada = 2))
        p.zonasMagiaArmadilhaOponente.add(CartaBackrowEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(25), oculta = false, turnoColocada = 2, turnosRestantes = 3))
        p.maoJogador.clear()
        p.maoJogador.add(CatalogoYugiohLuna.buscarCartaPorId(69)) // Remover Armadilha

        val res = p.ativarMagia(paraJogador = true, indiceMao = 0)
        assertFalse("Remover Armadilha só pode mirar em Armadilha face para cima", res.sucesso)
        assertEquals(2, p.zonasMagiaArmadilhaOponente.size)
    }

    @Test
    fun necrofearDasTrevasDeveExigirBanir3DemoniosParaInvocacaoEspecialETomarControleAoSerDestruidaPeloOponente() {
        val p = criarPartidaControlada()
        p.turnoNumero = 3
        p.maoJogador.clear()
        p.maoJogador.add(CatalogoYugiohLuna.buscarCartaPorId(37)) // Necrofear das Trevas

        // Não pode ser Invocada Normalmente nem Baixada
        repeat(2) { p.monstrosJogador.add(MonstroEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(36), 1450, 1700)) }
        assertFalse("Necrofear não pode ser Invocada Normalmente", p.invocarMonstroNormalOuBaixar(true, 0, true).sucesso)
        assertFalse("Necrofear não pode ser Baixada", p.invocarMonstroNormalOuBaixar(true, 0, false).sucesso)

        // Sem 3 Demônios no cemitério, Invocação-Especial falha
        p.cemiterioJogador.add(CatalogoYugiohLuna.buscarCartaPorId(36))
        p.cemiterioJogador.add(CatalogoYugiohLuna.buscarCartaPorId(5))
        assertFalse("Exige 3 Demônios no cemitério para invocar Necrofear", p.invocarEspecialNecrofear(true, 0, true).sucesso)

        // Com 3 Demônios no cemitério, Invocação-Especial funciona e bane os 3 Demônios!
        p.monstrosJogador.clear()
        p.cemiterioJogador.add(CatalogoYugiohLuna.buscarCartaPorId(16)) // La Jinn (Demônio)
        val resNecro = p.invocarEspecialNecrofear(true, 0, true)
        assertTrue("Necrofear deve entrar por Invocação-Especial banindo 3 Demônios", resNecro.sucesso)
        assertEquals(3, p.cartasBanidasJogador.size)
        assertEquals(0, p.cemiterioJogador.size)
        assertFalse("Invocação-Especial da Necrofear não consome Invocação Normal", p.invocacaoNormalUsadaNoTurno)

        // Oponente destrói Necrofear (ex.: por Raigeki) -> na End Phase, Necrofear equipa-se ao monstro do oponente e toma o controle!
        val dragaoOp = MonstroEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(13), 3000, 2500, emAtaque = true, oculto = false)
        p.monstrosOponente.add(dragaoOp)
        p.vezDoJogador = false
        p.maoOponente.clear()
        p.maoOponente.add(CatalogoYugiohLuna.buscarCartaPorId(22)) // Raigeki
        assertTrue(p.ativarMagia(paraJogador = false, indiceMao = 0).sucesso)
        assertTrue(p.monstrosJogador.isEmpty())

        // Na End Phase do turno em que Necrofear foi destruída por carta do oponente, ela equipa-se e rouba o Dragão Branco!
        p.encerrarTurnoAtual()
        assertEquals("Jogador deve ter tomado o controle do Dragão Branco do oponente", 1, p.monstrosJogador.size)
        assertEquals(13, p.monstrosJogador.first().cartaBase.id)
        assertTrue("Oponente perde o controle do Dragão Branco", p.monstrosOponente.isEmpty())
        assertTrue("Necrofear deve ficar equipada na Zona de Magia e Armadilha do jogador", p.zonasMagiaArmadilhaJogador.any { it.carta.id == 37 && !it.oculta })

        // Se o oponente destruir a Necrofear equipada com Tufão Espacial Místico, o Dragão Branco volta para o oponente e Necrofear NÃO reativa!
        p.vezDoJogador = false
        p.faseAtual = FaseTurnoYugioh.FASE_PRINCIPAL
        p.maoOponente.clear()
        p.maoOponente.add(CatalogoYugiohLuna.buscarCartaPorId(67)) // Tufão Espacial Místico
        assertTrue(p.ativarMagia(paraJogador = false, indiceMao = 0, indiceAlvo = 0).sucesso)
        assertTrue("Zona de Magia/Armadilha do jogador fica vazia", p.zonasMagiaArmadilhaJogador.isEmpty())
        assertEquals("Controle do Dragão Branco deve retornar imediatamente ao oponente", 1, p.monstrosOponente.size)
        assertTrue("Monstro deixa o campo do jogador ao perder o equipamento Necrofear", p.monstrosJogador.isEmpty())

        // Encerrar turno NÃO deve reativar Necrofear (pois foi destruída como Equipamento, não como Monstro!)
        p.encerrarTurnoAtual()
        assertTrue("Necrofear destruída na Zona de Magia/Armadilha não pode reativar efeito", p.monstrosJogador.isEmpty())
    }

    @Test
    fun diaboundKernelDeveReduzirAtkRivalEBanirAteAProximaStandbyPhase() {
        val p = criarPartidaControlada()
        p.turnoNumero = 3
        val diabound = MonstroEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(38), 1800, 1200, emAtaque = true, oculto = false)
        val dragaoOp = MonstroEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(13), 3000, 2500, emAtaque = true, oculto = false)
        p.monstrosJogador.add(diabound)
        p.monstrosOponente.add(dragaoOp)

        val res = p.usarEfeitoDiaboundKernel(paraJogador = true, indiceAlvo = 0)
        assertTrue("Diabound Kernel deve ativar seu efeito de reduzir ATK e se banir", res.sucesso)
        assertEquals("Dragão Branco deve perder 1800 ATK até o final do turno (3000 - 1800 = 1200)", 1200, dragaoOp.atkAtual)
        assertTrue("Diabound Kernel deve sair do campo temporariamente banido", p.monstrosJogador.isEmpty())

        // Encerra o turno -> redução de ATK do oponente expira na End Phase
        p.encerrarTurnoAtual()
        assertEquals("Redução de ATK de Diabound Kernel dura até o final do turno", 3000, dragaoOp.atkAtual)

        // Na Standby Phase do próximo turno, Diabound Kernel retorna automaticamente ao campo do dono!
        p.iniciarProximoTurno()
        assertEquals("Diabound Kernel deve retornar ao campo na Standby Phase do próximo turno", 1, p.monstrosJogador.size)
        assertEquals(38, p.monstrosJogador.first().cartaBase.id)
    }

    @Test
    fun deckDeBakuraEMarikDevemTerMonstrosSemTributoSuficientesERemocaoDeMagiaArmadilha() {
        val deckBakura = CatalogoYugiohLuna.decksPredefinidos.first { it.id == 7 }
        val cartasBakura = deckBakura.idsCartasPadrao.map { CatalogoYugiohLuna.buscarCartaPorId(it) }
        val semTributoBakura = cartasBakura.count { it.tipo == TipoCartaYugioh.MONSTRO && it.tributosNecessarios == 0 && it.codigoEfeito != "NECROFEAR" }
        val demoniosBakura = cartasBakura.count { it.tipoMonstro == TipoMonstroYugioh.DEMONIO }
        assertTrue("Deck de Bakura deve ter pelo menos 6 monstros sem tributo para não travar a mão (atual: $semTributoBakura)", semTributoBakura >= 6)
        assertTrue("Deck de Bakura deve ter pelo menos 9 monstros Demônio para viabilizar Necrofear (atual: $demoniosBakura)", demoniosBakura >= 9)
        assertTrue("Deck de Bakura deve conter remoção de Magia/Armadilha", cartasBakura.any { it.codigoEfeito in setOf("MAGIA_MST", "MAGIA_ESPANADOR_HARPIA", "MAGIA_REMOVER_ARMADILHA") })

        val deckMarik = CatalogoYugiohLuna.decksPredefinidos.first { it.id == 8 }
        val cartasMarik = deckMarik.idsCartasPadrao.map { CatalogoYugiohLuna.buscarCartaPorId(it) }
        val semTributoMarik = cartasMarik.count { it.tipo == TipoCartaYugioh.MONSTRO && it.tributosNecessarios == 0 && it.codigoEfeito != "LAVA_GOLEM" }
        assertTrue("Deck de Marik deve ter pelo menos 6 monstros sem tributo para conseguir os 3 tributos de Rá (atual: $semTributoMarik)", semTributoMarik >= 6)
    }

    @Test
    fun destruirMundoToonDeveDestruirMonstrosToonEMonstrosToonDevemRespeitarEnjooDeInvocacaoECustoDe500Lp() {
        val p = criarPartidaControlada()
        p.turnoNumero = 3
        p.maoJogador.clear()
        p.maoJogador.add(CatalogoYugiohLuna.buscarCartaPorId(32)) // Mundo Toon
        p.maoJogador.add(CatalogoYugiohLuna.buscarCartaPorId(34)) // Crânio Invocado Toon (exige Mundo Toon + 1 tributo)
        p.monstrosJogador.add(MonstroEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(35), 600, 1500))

        // Não pode ser invocado normalmente
        assertFalse("Monstro Toon não pode ser Invocado Normalmente", p.invocarMonstroNormalOuBaixar(true, 1, true).sucesso)

        // Sem Mundo Toon, Invocação-Especial Toon falha
        assertFalse("Monstro Toon exige Mundo Toon ativo para ser invocado", p.invocarEspecialToon(true, 1, true).sucesso)

        // Ativa Mundo Toon (paga 1000 LP -> 3000 LP) e invoca Crânio Invocado Toon por Invocação-Especial
        assertTrue(p.ativarMagia(true, 0).sucesso)
        assertEquals(3000, p.lpJogador)
        val resToon = p.invocarEspecialToon(true, 0, true)
        assertTrue("Com Mundo Toon e 1 tributo, Crânio Invocado Toon deve entrar por Invocação-Especial", resToon.sucesso)

        // Enjoo de invocação: não pode atacar no turno em que foi invocado
        val cranio = p.monstrosJogador.first()
        assertFalse("Monstro Toon clássico não pode atacar no turno em que foi invocado", p.resolverAtaqueJogador(cranio, ataqueDiretoToon = true).sucesso)

        // No próximo turno do jogador, pode atacar pagando 500 LP!
        cranio.invocadoNesteTurno = false
        val resAtk = p.resolverAtaqueJogador(cranio, ataqueDiretoToon = true)
        assertTrue(resAtk.sucesso)
        assertEquals("Ataque de monstro Toon deve custar 500 LP (3000 - 500 = 2500)", 2500, p.lpJogador)
        assertEquals(1500, p.lpOponente)

        // Se o oponente destruir Mundo Toon com Tufão Espacial Místico, o monstro Toon é destruído imediatamente!
        p.vezDoJogador = false
        p.faseAtual = FaseTurnoYugioh.FASE_PRINCIPAL
        p.maoOponente.clear()
        p.maoOponente.add(CatalogoYugiohLuna.buscarCartaPorId(67)) // MST
        assertTrue(p.ativarMagia(false, 0, indiceAlvo = 0).sucesso)
        assertTrue("Destruir Mundo Toon deve destruir imediatamente os monstros Toon do controlador", p.monstrosJogador.isEmpty())
    }

    @Test
    fun armadilhaInelegivelNaZona1NaoDeveBloquearForcaEspelhoNaZona2EMascaraDaFraquezaRespeitaObelisco() {
        val p = criarPartidaControlada()
        p.turnoNumero = 3

        // Zona 0 do oponente tem Cilindro Mágico (não pode mirar em Obelisco) e Zona 1 tem Força Espelho (não mira -> funciona em Obelisco!)
        p.zonasMagiaArmadilhaOponente.add(CartaBackrowEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(29), oculta = true, turnoColocada = 1))
        p.zonasMagiaArmadilhaOponente.add(CartaBackrowEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(28), oculta = true, turnoColocada = 1))

        val obelisco = MonstroEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(59), 4000, 4000, emAtaque = true, oculto = false)
        p.monstrosJogador.add(obelisco)

        val res = p.resolverAtaqueJogador(obelisco)
        assertTrue(res.sucesso)
        assertTrue("Força Espelho na Zona 2 deve ativar mesmo quando Cilindro Mágico na Zona 1 não pode mirar em Obelisco", p.monstrosJogador.isEmpty())
        assertEquals("Cilindro Mágico deve permanecer intacto na Zona 1", 1, p.zonasMagiaArmadilhaOponente.size)
        assertEquals(29, p.zonasMagiaArmadilhaOponente.first().carta.id)

        // Máscara da Fraqueza também NÃO pode mirar em Obelisco
        val p2 = criarPartidaControlada()
        p2.turnoNumero = 3
        p2.zonasMagiaArmadilhaOponente.add(CartaBackrowEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(41), oculta = true, turnoColocada = 1))
        val obelisco2 = MonstroEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(59), 4000, 4000, emAtaque = true, oculto = false)
        p2.monstrosJogador.add(obelisco2)
        p2.resolverAtaqueJogador(obelisco2)
        assertEquals("Máscara da Fraqueza não pode ativar mirando em Obelisco", 1, p2.zonasMagiaArmadilhaOponente.size)
        assertEquals(4000, obelisco2.atkAtual)
    }

    @Test
    fun paredeDeEspelhosSobJinzoNaoSeAutodestróiEPodeSerMantidaQuandoJogadorOptaPorPagar2000Lp() {
        val p = criarPartidaControlada()
        p.turnoNumero = 2
        p.vezDoJogador = false
        p.zonasMagiaArmadilhaJogador.add(CartaBackrowEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(31), oculta = false, turnoColocada = 1))
        p.monstrosOponente.add(MonstroEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(12), 2400, 1500, emAtaque = true, oculto = false)) // Jinzo

        // Standby Phase do jogador sob Jinzo: Parede de Espelhos está anulada e não se destrói nem cobra LP
        p.iniciarProximoTurno(pagarManutencaoParede = false)
        assertEquals("Sob Jinzo, Parede de Espelhos não se autodestrói na Standby Phase", 1, p.zonasMagiaArmadilhaJogador.size)
        assertEquals(4000, p.lpJogador)

        // Remove Jinzo e jogador marca opção de pagar 2000 LP para manter Parede de Espelhos
        p.monstrosOponente.clear()
        p.vezDoJogador = false
        p.manterParedeDeEspelhosJogador = true
        p.iniciarProximoTurno()
        assertEquals("Ao optar por manter Parede de Espelhos, paga 2000 LP e ela permanece", 1, p.zonasMagiaArmadilhaJogador.size)
        assertEquals(2000, p.lpJogador)
    }

    // --- 5. KURIBOH, MAGIAS OFICIAIS E EFEITOS CONTÍNUOS ---

    @Test
    fun kuribohNaMaoDeveSerDescartadoParaAnularTodoODanoDeBatalha() {
        val p = criarPartidaControlada()
        p.turnoNumero = 2
        p.maoJogador.clear()
        p.maoJogador.add(CatalogoYugiohLuna.buscarCartaPorId(5)) // Kuriboh na mão

        val dragaoOp = MonstroEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(13), 3000, 2500, emAtaque = true)
        p.monstrosOponente.add(dragaoOp)

        val res = p.resolverAtaqueOponente(dragaoOp)
        assertTrue(res.sucesso)
        assertEquals("Kuriboh descartado da mão deve anular todo o dano de batalha", 4000, p.lpJogador)
        assertTrue("Kuriboh deve sair da mão", p.maoJogador.isEmpty())
        assertTrue("Kuriboh deve ir para o cemitério", p.cemiterioJogador.any { it.id == 5 })
    }

    @Test
    fun raigekiDeveDestruirTodosOsMonstrosDoOponente() {
        val p = criarPartidaControlada()
        p.monstrosOponente.add(MonstroEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(13), 3000, 2500))
        p.monstrosOponente.add(MonstroEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(15), 1900, 1200))
        p.monstrosOponente.add(MonstroEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(6), 800, 2000, emAtaque = false))

        val destruidos = p.aplicarRaigekiTodos(contraOponente = true)

        assertEquals(3, destruidos.size)
        assertTrue("Raigeki deve destruir TODOS os monstros do oponente", p.monstrosOponente.isEmpty())
        assertEquals(3, p.cemiterioOponente.size)
    }

    @Test
    fun espadasDaLuzReveladoraDeveDurar3TurnosDoOponenteERevelarTodosOsOcultos() {
        val p = criarPartidaControlada()
        val oculto1 = MonstroEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(6), 800, 2000, emAtaque = false, oculto = true)
        val oculto2 = MonstroEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(7), 1300, 2000, emAtaque = false, oculto = true)
        p.monstrosOponente.addAll(listOf(oculto1, oculto2))
        p.maoJogador.clear()
        p.maoJogador.add(CatalogoYugiohLuna.buscarCartaPorId(25)) // Espadas da Luz Reveladora

        val res = p.ativarMagia(paraJogador = true, indiceMao = 0)
        assertTrue(res.sucesso)
        assertFalse(oculto1.oculto)
        assertFalse(oculto2.oculto)
        assertEquals(3, p.obterTurnosEspadasAtivas(doJogador = true))
    }

    @Test
    fun hinotamaDeveCausar500DeDanoELimiterRemovalDeveDobrarAtkDeMaquinasEDestruirNaEndPhase() {
        val p = criarPartidaControlada()
        p.maoJogador.clear()
        p.maoJogador.add(CatalogoYugiohLuna.buscarCartaPorId(26)) // Hinotama
        p.maoJogador.add(CatalogoYugiohLuna.buscarCartaPorId(53)) // Limiter Removal

        val resHino = p.ativarMagia(paraJogador = true, indiceMao = 0)
        assertTrue(resHino.sucesso)
        assertEquals(3500, p.lpOponente)

        val cyber = MonstroEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(51), 2100, 1600, emAtaque = true, oculto = false)
        val elfo = MonstroEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(6), 800, 2000, emAtaque = true, oculto = false)
        p.monstrosJogador.addAll(listOf(cyber, elfo))

        val resLim = p.ativarMagia(paraJogador = true, indiceMao = 0)
        assertTrue(resLim.sucesso)
        assertEquals("Limiter Removal deve dobrar ATK de Máquinas", 4200, cyber.atkAtual)
        assertEquals("Monstro não-Máquina não recebe bônus de Limiter Removal", 800, elfo.atkAtual)

        p.encerrarTurnoAtual()
        assertFalse("Máquina afetada por Limiter Removal deve ser destruída na End Phase", p.monstrosJogador.contains(cyber))
        assertTrue("Monstro não-Máquina permanece em campo", p.monstrosJogador.contains(elfo))
    }

    @Test
    fun feiticeiraNegraEBusterBladerDevemRecalcularAtkDinamicamente() {
        val p = criarPartidaControlada()
        val feiticeira = MonstroEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(2), 2000, 1700, emAtaque = true)
        val buster = MonstroEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(3), 2600, 2300, emAtaque = true)
        p.monstrosJogador.addAll(listOf(feiticeira, buster))

        p.recalcularEfeitosContinuos()
        assertEquals(2000, feiticeira.atkAtual)
        assertEquals(2600, buster.atkAtual)

        // Adiciona 1 Mago Negro ao cemitério do oponente e 2 Dragões (1 no campo e 1 no cemitério do oponente)
        p.cemiterioOponente.add(CatalogoYugiohLuna.buscarCartaPorId(1))  // Mago Negro
        p.cemiterioOponente.add(CatalogoYugiohLuna.buscarCartaPorId(13)) // Dragão Branco no GY
        p.monstrosOponente.add(MonstroEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(8), 2400, 2000, oculto = false)) // Dragão Negro em campo

        p.recalcularEfeitosContinuos()
        assertEquals("Feiticeira Negra ganha +300 por Mago Negro em qualquer cemitério", 2300, feiticeira.atkAtual)
        assertEquals("Buster Blader ganha +500 por cada Dragão no campo/cemitério do oponente", 3600, buster.atkAtual)
    }

    @Test
    fun arranhaCeuDeveDarMais1000AtkParaHeroiElementalApenasDuranteCalculoDeDanoContraAtkMaior() {
        val p = criarPartidaControlada()
        p.turnoNumero = 3
        p.magiaCampoJogador = CatalogoYugiohLuna.buscarCartaPorId(57) // Arranha-Céu

        val sparkman = MonstroEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(55), 1600, 1400, emAtaque = true)
        val vorse = MonstroEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(15), 1900, 1200, emAtaque = true)
        p.monstrosJogador.add(sparkman)
        p.monstrosOponente.add(vorse)

        val res = p.resolverAtaqueJogador(sparkman, alvo = vorse)
        assertTrue(res.sucesso)
        assertTrue("Sparkman (1600+1000=2600) deve destruir Vorse Raider (1900)", p.monstrosOponente.isEmpty())
        assertEquals("Diferença de dano deve ser 2600 - 1900 = 700", 3300, p.lpOponente)
        assertEquals("Bônus de Arranha-Céu vale só no cálculo de dano; ATK volta a 1600", 1600, sparkman.atkAtual)
    }

    @Test
    fun mundoToonDeveCustar1000LpEPermitirAtaqueDiretoDeMonstroToon() {
        val p = criarPartidaControlada()
        p.turnoNumero = 3
        p.maoJogador.clear()
        p.maoJogador.add(CatalogoYugiohLuna.buscarCartaPorId(32)) // Mundo Toon

        val resToon = p.ativarMagia(paraJogador = true, indiceMao = 0)
        assertTrue(resToon.sucesso)
        assertEquals(3000, p.lpJogador)

        val cranioToon = MonstroEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(34), 2500, 1200, emAtaque = true)
        val defensorOp = MonstroEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(13), 3000, 2500, emAtaque = true)
        p.monstrosJogador.add(cranioToon)
        p.monstrosOponente.add(defensorOp)

        val resAtk = p.resolverAtaqueJogador(cranioToon, ataqueDiretoToon = true)
        assertTrue(resAtk.sucesso)
        assertEquals("Monstro Toon com Mundo Toon deve causar ataque direto mesmo com monstro rival não-Toon", 1500, p.lpOponente)
        assertEquals(1, p.monstrosOponente.size)
    }

    // --- 6. FUSÕES OFICIAIS, INVOCAÇÃO ESPECIAL, LAVA GOLEM E COMBATE COM ESCOLHA DE ALVO ---

    @Test
    fun fusaoDragaoBrancoSupremoExigePolimerizacaoE3DragoesBrancosEEntraFaceParaCima() {
        val p = criarPartidaControlada()
        p.maoJogador.clear()
        p.maoJogador.add(CatalogoYugiohLuna.buscarCartaPorId(13))
        p.maoJogador.add(CatalogoYugiohLuna.buscarCartaPorId(13))
        p.maoJogador.add(CatalogoYugiohLuna.buscarCartaPorId(65)) // Polimerização

        assertTrue(
            "Com apenas 2 Dragões Brancos não pode invocar Dragão Branco Supremo (exige 3)",
            p.obterFusoesPossiveisJogador().none { it.idMonstroFusao == 44 }
        )

        p.maoJogador.add(CatalogoYugiohLuna.buscarCartaPorId(13)) // 3º Dragão Branco
        val fusoes = p.obterFusoesPossiveisJogador()
        assertTrue(fusoes.any { it.idMonstroFusao == 44 })

        val res = p.executarFusao(paraJogador = true, receita = fusoes.first { it.idMonstroFusao == 44 }, emAtaque = false)
        assertTrue(res.sucesso)
        assertEquals(1, p.monstrosJogador.size)
        assertFalse("Invocação-Especial em Defesa é sempre face para cima (nunca oculta)", p.monstrosJogador.first().oculto)
        assertFalse("Invocação-Fusão não deve gastar a Invocação Normal do turno", p.invocacaoNormalUsadaNoTurno)
    }

    @Test
    fun dragaoCiberneticoELavaGolemDevemSeguirRegrasOficiaisDeInvocacaoEspecial() {
        val p = criarPartidaControlada()
        p.monstrosOponente.add(MonstroEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(15), 1900, 1200))
        p.maoJogador.clear()
        p.maoJogador.add(CatalogoYugiohLuna.buscarCartaPorId(51)) // Dragão Cibernético

        val resCyber = p.invocarEspecialDragaoCibernetico(paraJogador = true, indiceMao = 0, emAtaque = true)
        assertTrue("Dragão Cibernético entra por Invocação Especial quando só o oponente tem monstros", resCyber.sucesso)
        assertFalse(p.invocacaoNormalUsadaNoTurno)

        // Lava Golem: exige 2 monstros no campo do oponente e tributa os 2 do oponente
        p.monstrosOponente.add(MonstroEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(16), 1800, 1000))
        p.maoJogador.add(CatalogoYugiohLuna.buscarCartaPorId(20)) // Lava Golem
        val resGolem = p.invocarEspecialLavaGolem(paraJogador = true, indiceMao = 0)
        assertTrue(resGolem.sucesso)
        assertEquals(1, p.monstrosOponente.size)
        assertEquals(20, p.monstrosOponente.first().cartaBase.id)
        assertTrue("Após invocar Lava Golem não pode fazer Invocação Normal no turno", p.invocacaoNormalUsadaNoTurno)

        // Na Standby Phase do oponente (controlador do Lava Golem), ele sofre 1000 de dano!
        p.encerrarTurnoAtual()
        p.iniciarProximoTurno()
        assertEquals(3000, p.lpOponente)
    }

    @Test
    fun jogadorDevePoderEscolherAlvoEspecificoNaBatalhaEMagoDoTempoOcultoNaoPodeAtivarEfeito() {
        val p = criarPartidaControlada()
        p.turnoNumero = 3
        val atacante = MonstroEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(15), 1900, 1200, emAtaque = true)
        p.monstrosJogador.add(atacante)

        val opForte = MonstroEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(13), 3000, 2500, emAtaque = true)
        val opFraco = MonstroEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(17), 1300, 1400, emAtaque = true)
        p.monstrosOponente.addAll(listOf(opForte, opFraco))

        // Ataca especificamente o 2º monstro (Dama Harpia) em vez do 1º (Dragão Branco)
        val res = p.resolverAtaqueJogador(atacante, alvo = opFraco)
        assertTrue(res.sucesso)
        assertEquals(1, p.monstrosOponente.size)
        assertEquals("Dragão Branco de Olhos Azuis", p.monstrosOponente.first().cartaBase.nome)
        assertEquals(3400, p.lpOponente)

        // Mago do Tempo oculto em defesa não pode ativar efeito
        val p2 = criarPartidaControlada()
        val magoOculto = MonstroEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(10), 500, 400, emAtaque = false, oculto = true)
        p2.monstrosJogador.add(magoOculto)
        val resMago = p2.usarEfeitoMagoDoTempo(paraJogador = true, resultadoMoeda = true)
        assertFalse("Monstro virado para baixo não pode ativar efeito de ignição", resMago.sucesso)
    }
}
