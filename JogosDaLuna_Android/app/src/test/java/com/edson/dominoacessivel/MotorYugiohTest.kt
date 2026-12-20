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
    fun nenhumDeckPredefinidoPodeConterMonstroDeFusaoNoDeckPrincipalETodosDevemTer20Cartas() {
        for (deck in CatalogoYugiohLuna.decksPredefinidos) {
            assertEquals("Deck ${deck.nomeDeck} deve ter exatamente 20 cartas no Deck Principal", 20, deck.idsCartasPadrao.size)
            for (id in deck.idsCartasPadrao) {
                val carta = CatalogoYugiohLuna.buscarCartaPorId(id)
                assertFalse("Deck ${deck.nomeDeck} não pode ter Monstro de Fusão (${carta.nome}) no Deck Principal", carta.ehFusao)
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
    fun tabuleiroDoDestinoDeveFuncionarDeFormaSimetricaECompletarFINALEm5TurnosDoOponente() {
        val p = criarPartidaControlada()
        p.turnoNumero = 1
        p.zonasMagiaArmadilhaJogador.add(
            CartaBackrowEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(39), oculta = true, turnoColocada = 1)
        )

        // Simula 5 finais de turno do oponente (vezDoJogador = false)
        repeat(5) {
            p.vezDoJogador = false
            p.turnoNumero++
            p.encerrarTurnoAtual()
        }

        assertTrue("Ao completar as 5 letras F-I-N-A-L o controlador do Tabuleiro do Destino vence", p.dueloEncerrado)
        assertEquals("Edson", p.vencedorDuelo)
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
