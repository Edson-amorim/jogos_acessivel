package com.edson.dominoacessivel

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Suíte TDD (Red -> Green -> Refactor) para:
 * 1. Preservação 100% aditiva das 97 cartas existentes e ampliação variada do catálogo.
 * 2. Restauração dos monstros que haviam sido removidos dos 11 decks predefinidos, sem remover nada do que já existe.
 * 3. Cobertura de TODOS os tipos oficiais de cartas do Yu-Gi-Oh! (Monstro Normal, Efeito, Ritual, Fusão, Sincro, Xyz, Pêndulo, Link;
 *    habilidades Virar/Flip, Toon, Espírito, União, Gêmeos, Regulador/Tuner;
 *    Magias Normal, Rápida, Contínua, Equipamento, Campo, Ritual;
 *    Armadilhas Normal, Contínua, Resposta/Counter).
 * 4. Filtro completo por tipo de carta no montador de baralho.
 * 5. Opção dedicada para o jogador montar seu próprio baralho (Deck Principal + Deck Adicional) do zero ou a partir de base.
 * 6. Regras jogáveis das novas mecânicas (Sincro, Xyz, Link, Pêndulo, Virar, Espírito, Equipamento, Resposta).
 */
class MotorBaralhoTiposYugiohTest {

    @Test
    fun catalogoDevePreservarTodasAs97CartasOriginaisEAumentarVariedade() {
        assertTrue(
            "Catálogo ampliado deve conter ao menos 150 cartas variadas (atual: ${CatalogoYugiohLuna.todasAsCartas.size})",
            CatalogoYugiohLuna.todasAsCartas.size >= 150
        )
        // Todos os IDs originais 1..97 devem continuar presentes e sem duplicidade de ID
        val ids = CatalogoYugiohLuna.todasAsCartas.map { it.id }
        assertEquals("Não pode haver IDs duplicados no catálogo", ids.size, ids.toSet().size)
        for (idOriginal in 1..97) {
            assertTrue("Carta original ID $idOriginal foi removida ou perdida!", idOriginal in ids)
        }
    }

    @Test
    fun catalogoDeveCobrirTodosOsTiposESubtiposOficiaisDoYugioh() {
        val todas = CatalogoYugiohLuna.todasAsCartas

        // Todos os 8 tipos principais de Monstro
        for (cat in CategoriaCartaYugioh.entries) {
            val qtd = todas.count { it.categoriaOficial == cat }
            assertTrue(
                "Deve existir ao menos 1 carta da categoria oficial ${cat.nomeExibicao} (encontradas: $qtd)",
                qtd >= 1
            )
        }

        // Todas as habilidades oficiais de Monstro
        assertTrue("Deve haver Monstros Virar (Flip)", todas.any { it.ehVirar })
        assertTrue("Deve haver Monstros Toon", todas.any { it.ehToon })
        assertTrue("Deve haver Monstros Espírito (Spirit)", todas.any { it.ehEspirito })
        assertTrue("Deve haver Monstros União (Union)", todas.any { it.ehUniao })
        assertTrue("Deve haver Monstros Gêmeos (Gemini)", todas.any { it.ehGemeos })
        assertTrue("Deve haver Monstros Reguladores (Tuner)", todas.any { it.ehRegulador })
    }

    @Test
    fun decksPredefinidosDevemPreservarCartasAtuaisERestaurarMonstrosAntigosSemPerdas() {
        fun idsDeck(idDeck: Int): List<Int> =
            CatalogoYugiohLuna.decksPredefinidos.first { it.id == idDeck }.idsCartasPadrao

        // Deck 1 (Yugi): preserva Mago Negro, Gaia, Soldado do Lustro Negro e restaura Gearfried (11) e Dragão Negro (8)
        assertTrue(idsDeck(1).containsAll(listOf(1, 2, 3, 4, 5, 6, 7, 8, 11, 84, 86, 87, 90, 91)))
        // Deck 2 (Kaiba): preserva Dragão Branco, Senhor dos Dragões, Saggi, Soldado do Lustro Negro e restaura Raigeki (22) e Força Espelho (28)
        assertTrue(idsDeck(2).containsAll(listOf(13, 14, 15, 16, 35, 84, 90, 91, 22, 28)))
        // Deck 3 (Joey): preserva Dragão Negro, Mago do Tempo, Dragão Bebê, Jinzo e restaura Giga Tech Wolf (19)
        assertTrue(idsDeck(3).containsAll(listOf(8, 4, 9, 10, 77, 11, 12, 19)))
        // Deck 4 (Luna): preserva tudo e restaura Dama Harpia (17)
        assertTrue(idsDeck(4).containsAll(listOf(1, 2, 3, 5, 6, 7, 10, 77, 86, 87, 13, 17, 84)))
        // Deck 5 (Mai): preserva Harpias e restaura Giga Tech Wolf (19)
        assertTrue(idsDeck(5).containsAll(listOf(17, 18, 11, 6, 7, 19, 84, 79, 80)))
        // Deck 6 (Pegasus): preserva Toons e restaura Soldado Gigante de Pedra (7)
        assertTrue(idsDeck(6).containsAll(listOf(81, 33, 34, 35, 6, 7, 84, 32, 82)))
        // Deck 7 (Bakura): preserva Demônios + Tabuleiro + I-N-A-L + Santuário Negro e restaura Rei Caveira (4) e Elfo Místico (6)
        assertTrue(idsDeck(7).containsAll(listOf(36, 16, 5, 84, 37, 38, 4, 6, 70, 71, 72, 73, 74, 39)))
        // Deck 8 (Marik): preserva Rá, Lava Golem, Dragão Revólver, Sangan e restaura Renascimento (23)
        assertTrue(idsDeck(8).containsAll(listOf(42, 20, 40, 15, 16, 11, 6, 7, 35, 84, 23)))
        // Deck 9 (Jaden): preserva Heróis Elementais e restaura Senhor dos Dragões (14), Vorse Raider (15), Elfo Místico (6) e Espadachim das Chamas (9)
        assertTrue(idsDeck(9).containsAll(listOf(54, 55, 56, 11, 7, 84, 14, 15, 6, 9, 57)))
        // Deck 10 (Exodia): preserva 5 peças + Sangan e restaura Raigeki (22) e Renascimento (23)
        assertTrue(idsDeck(10).containsAll(listOf(60, 61, 62, 63, 64, 84, 5, 6, 7, 22, 23)))
        // Deck 11 (Deuses): preserva 3 Deuses + Soldado do Lustro Negro e restaura Espadachim das Chamas (9) e Mago do Tempo (10)
        assertTrue(idsDeck(11).containsAll(listOf(58, 59, 42, 1, 2, 5, 6, 7, 9, 10, 11, 84, 90, 91)))

        // Todos continuam válidos dentro dos limites oficiais e sem monstros do Extra Deck no Main Deck
        for (deck in CatalogoYugiohLuna.decksPredefinidos) {
            assertTrue(
                "Deck ${deck.nomeDeck} fora dos limites (${deck.idsCartasPadrao.size})",
                deck.idsCartasPadrao.size in PartidaYugiohLuna.MIN_CARTAS_DECK..PartidaYugiohLuna.MAX_CARTAS_DECK
            )
            assertTrue(
                "Deck ${deck.nomeDeck} não pode conter monstros do Deck Adicional no Main Deck",
                deck.idsCartasPadrao.none { CatalogoYugiohLuna.buscarCartaPorId(it).pertenceAoDeckAdicional }
            )
        }
    }

    @Test
    fun filtroDeTiposDeCartasDeveFiltrarCorretamenteTodasAsCategoriasESubtipos() {
        val todas = CatalogoYugiohLuna.todasAsCartas

        val monstrosNormal = FiltroBaralhoYugioh.MONSTRO_NORMAL.aplicar(todas)
        assertTrue(monstrosNormal.isNotEmpty())
        assertTrue(monstrosNormal.all { it.categoriaOficial == CategoriaCartaYugioh.MONSTRO_NORMAL })

        val sincros = FiltroBaralhoYugioh.MONSTRO_SINCRO.aplicar(todas)
        assertTrue(sincros.isNotEmpty())
        assertTrue(sincros.all { it.ehSincro })

        val xyzs = FiltroBaralhoYugioh.MONSTRO_XYZ.aplicar(todas)
        assertTrue(xyzs.isNotEmpty())
        assertTrue(xyzs.all { it.ehXyz })

        val pendulos = FiltroBaralhoYugioh.MONSTRO_PENDULO.aplicar(todas)
        assertTrue(pendulos.isNotEmpty())
        assertTrue(pendulos.all { it.ehPendulo })

        val links = FiltroBaralhoYugioh.MONSTRO_LINK.aplicar(todas)
        assertTrue(links.isNotEmpty())
        assertTrue(links.all { it.ehLink })

        val reguladores = FiltroBaralhoYugioh.HABILIDADE_REGULADOR.aplicar(todas)
        assertTrue(reguladores.isNotEmpty())
        assertTrue(reguladores.all { it.ehRegulador })

        val virar = FiltroBaralhoYugioh.HABILIDADE_VIRAR.aplicar(todas)
        assertTrue(virar.isNotEmpty())
        assertTrue(virar.all { it.ehVirar })

        val magiasEquip = FiltroBaralhoYugioh.MAGIA_EQUIPAMENTO.aplicar(todas)
        assertTrue(magiasEquip.isNotEmpty())
        assertTrue(magiasEquip.all { it.categoriaOficial == CategoriaCartaYugioh.MAGIA_EQUIPAMENTO })

        val magiasRapidas = FiltroBaralhoYugioh.MAGIA_RAPIDA.aplicar(todas)
        assertTrue(magiasRapidas.isNotEmpty())
        assertTrue(magiasRapidas.all { it.categoriaOficial == CategoriaCartaYugioh.MAGIA_RAPIDA })

        val armadilhasResposta = FiltroBaralhoYugioh.ARMADILHA_RESPOSTA.aplicar(todas)
        assertTrue(armadilhasResposta.isNotEmpty())
        assertTrue(armadilhasResposta.all { it.categoriaOficial == CategoriaCartaYugioh.ARMADILHA_RESPOSTA })
    }

    @Test
    fun montadorDeBaralhoProprioDevePermitirMontarDoZeroAdicionarExtraDeckEValidarLimites() {
        val baralho = ConstrutorBaralhoYugioh.criarVazio("Meu Deck Campeão")
        assertEquals(0, baralho.cartasDeckPrincipal.size)
        assertEquals(0, baralho.cartasDeckAdicional.size)
        assertFalse("Baralho vazio não pode duelar", baralho.estaProntoParaDuelar())

        // Adicionar monstros do Deck Principal respeitando limite de 3 cópias
        assertTrue(baralho.adicionarCarta(1).sucesso) // Mago Negro 1
        assertTrue(baralho.adicionarCarta(1).sucesso) // Mago Negro 2
        assertTrue(baralho.adicionarCarta(1).sucesso) // Mago Negro 3
        assertFalse("Não pode passar de 3 cópias", baralho.adicionarCarta(1).sucesso)

        // Carta Limitada a 1 cópia (Espanador de Penas da Harpia ID 68)
        assertTrue(baralho.adicionarCarta(68).sucesso)
        assertFalse("Carta limitada só permite 1 cópia", baralho.adicionarCarta(68).sucesso)

        // Adicionar monstros do Deck Adicional (Fusão, Sincro, Xyz, Link) vai automaticamente para cartasDeckAdicional!
        val fusaoId = CatalogoYugiohLuna.todasAsCartas.first { it.ehFusao }.id
        val sincroId = CatalogoYugiohLuna.todasAsCartas.first { it.ehSincro }.id
        val xyzId = CatalogoYugiohLuna.todasAsCartas.first { it.ehXyz }.id
        val linkId = CatalogoYugiohLuna.todasAsCartas.first { it.ehLink }.id

        assertTrue(baralho.adicionarCarta(fusaoId).sucesso)
        assertTrue(baralho.adicionarCarta(sincroId).sucesso)
        assertTrue(baralho.adicionarCarta(xyzId).sucesso)
        assertTrue(baralho.adicionarCarta(linkId).sucesso)
        assertEquals(4, baralho.cartasDeckAdicional.size)
        assertEquals(4, baralho.cartasDeckPrincipal.size) // 3 Mago Negro + 1 Espanador

        // Completa até 20 cartas no Deck Principal
        val idsExtras = listOf(6, 6, 6, 7, 7, 7, 11, 11, 11, 15, 15, 15, 16, 16, 21, 24)
        idsExtras.forEach { assertTrue(baralho.adicionarCarta(it).sucesso) }
        assertEquals(20, baralho.cartasDeckPrincipal.size)
        assertTrue("Baralho com 20 cartas deve estar pronto para duelar", baralho.estaProntoParaDuelar())

        // Permite remover livremente durante a montagem (mesmo abaixo de 20)
        assertTrue(baralho.removerCarta(1).sucesso)
        assertEquals(19, baralho.cartasDeckPrincipal.size)
        assertFalse("Com 19 cartas volta a exigir completar até 20", baralho.estaProntoParaDuelar())
    }

    @Test
    fun invocacaoSincroXyzELinkDevemFuncionarComRegrasOficiaisNaArena() {
        val deckBase = List(20) { CatalogoYugiohLuna.buscarCartaPorId(11) }
        val p = PartidaYugiohLuna(
            nomeJogador = "Edson",
            nomeOponente = "Kaiba",
            nomeDeckJogador = "Meu Baralho",
            nomeDeckOponente = "Deck Rival",
            cartasIniciaisJogador = deckBase,
            cartasIniciaisOponente = deckBase
        )

        // 1. Invocação-Sincro: Dragão Detrito (Regulador Nv 4, ID 116) + Gearfried (Não-Regulador Nv 4, ID 11) -> Dragão Poeira Estelar (Sincro Nv 8, ID 132)
        p.monstrosJogador.add(MonstroEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(116), 1000, 2000))
        p.monstrosJogador.add(MonstroEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(11), 1800, 1600))
        val sincrosDisp = p.obterSincrosPossiveis(paraJogador = true)
        val stardust = sincrosDisp.firstOrNull { it.id == 132 }
        assertNotNull("Dragão Poeira Estelar (Nv 8) deve estar disponível com Regulador Nv 4 + Não-Regulador Nv 4", stardust)
        val resSincro = p.executarInvocacaoSincro(paraJogador = true, cartaSincro = stardust!!)
        assertTrue(resSincro.sucesso)
        assertTrue(p.monstrosJogador.any { it.cartaBase.id == 132 })

        // 2. Invocação-Xyz: 2 monstros Nível 4 -> Número 39: Utopia (Classe 4, ID 135)
        p.monstrosJogador.clear()
        p.monstrosJogador.add(MonstroEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(11), 1800, 1600))
        p.monstrosJogador.add(MonstroEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(15), 1900, 1200))
        val xyzDisp = p.obterXyzPossiveis(paraJogador = true)
        val utopia = xyzDisp.firstOrNull { it.id == 135 }
        assertNotNull("Número 39: Utopia (Classe 4) deve estar disponível com 2 monstros Nível 4", utopia)
        val resXyz = p.executarInvocacaoXyz(paraJogador = true, cartaXyz = utopia!!)
        assertTrue(resXyz.sucesso)
        val utopiaCampo = p.monstrosJogador.firstOrNull { it.cartaBase.id == 135 }
        assertNotNull(utopiaCampo)
        assertEquals("Xyz deve entrar com 2 matérias acopladas", 2, utopiaCampo!!.materiasXyz)

        // 3. Invocação-Link: 2 monstros em campo -> Cavaleiro Pesadelo Fênix (Link-2, ID 140), que não pode mudar para Defesa!
        p.monstrosJogador.clear()
        p.monstrosJogador.add(MonstroEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(11), 1800, 1600))
        p.monstrosJogador.add(MonstroEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(15), 1900, 1200))
        val linksDisp = p.obterLinksPossiveis(paraJogador = true)
        val phoenix = linksDisp.firstOrNull { it.id == 140 }
        assertNotNull("Cavaleiro Pesadelo Fênix (Link-2) deve estar disponível com 2 monstros de nomes diferentes", phoenix)
        val resLink = p.executarInvocacaoLink(paraJogador = true, cartaLink = phoenix!!)
        assertTrue(resLink.sucesso)
        val phoenixCampo = p.monstrosJogador.first { it.cartaBase.id == 140 }
        phoenixCampo.invocadoNesteTurno = false
        phoenixCampo.mudouPosicaoNesteTurno = false
        val resPos = p.mudarPosicaoMonstro(paraJogador = true, monstro = phoenixCampo)
        assertFalse("Monstro Link não possui DEF e nunca pode ir para Posição de Defesa", resPos.sucesso)
    }

    @Test
    fun efeitosDeVirarEspiritoEquipamentoPenduloEArmadilhaRespostaDevemFuncionar() {
        val deckBase = List(20) { CatalogoYugiohLuna.buscarCartaPorId(11) }
        val p = PartidaYugiohLuna(
            nomeJogador = "Edson",
            nomeOponente = "Kaiba",
            nomeDeckJogador = "Meu Baralho",
            nomeDeckOponente = "Deck Rival",
            cartasIniciaisJogador = deckBase,
            cartasIniciaisOponente = deckBase
        )
        p.turnoNumero = 3

        // 1. Efeito Virar (Man-Eater Bug ID 107) destrói 1 monstro do oponente ao virar face para cima
        val bug = MonstroEmCampoYugioh(
            cartaBase = CatalogoYugiohLuna.buscarCartaPorId(107),
            atkAtual = 450,
            defAtual = 600,
            emAtaque = false,
            oculto = true,
            invocadoNesteTurno = false
        )
        p.monstrosJogador.add(bug)
        p.monstrosOponente.add(MonstroEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(13), 3000, 2500))
        val resFlip = p.mudarPosicaoMonstro(paraJogador = true, monstro = bug)
        assertTrue(resFlip.sucesso)
        assertTrue("Efeito Virar do Inseto Devorador de Homens deve destruir monstro rival", p.monstrosOponente.isEmpty())

        // 2. Magia de Equipamento (Machado do Desespero ID 141) dá +1000 ATK ao monstro em campo (Vorse Raider 1900 -> 2900)
        p.monstrosJogador.clear()
        val vorse = MonstroEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(15), 1900, 1200)
        p.monstrosJogador.add(vorse)
        p.maoJogador.clear()
        p.maoJogador.add(CatalogoYugiohLuna.buscarCartaPorId(141))
        val resEquip = p.ativarMagia(paraJogador = true, indiceMao = 0)
        assertTrue(resEquip.sucesso)
        assertEquals("Machado do Desespero deve conceder +1000 ATK", 2900, vorse.atkAtual)

        // 3. Monstro Espírito (Susa, o Soldado ID 111) retorna à mão na Fase Final
        p.monstrosJogador.clear()
        val susa = MonstroEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(111), 2000, 1600)
        p.monstrosJogador.add(susa)
        p.encerrarTurnoAtual()
        assertTrue("Monstro Espírito deve retornar do campo para a mão na Fase Final", p.monstrosJogador.none { it.cartaBase.id == 111 })
        assertTrue("Monstro Espírito deve estar na mão após a Fase Final", p.maoJogador.any { it.id == 111 })

        // 4. Armadilha de Resposta Suborno Sombrio (ID 154) anula Magia do oponente e faz ele comprar 1 carta
        p.vezDoJogador = true
        p.faseAtual = FaseTurnoYugioh.FASE_PRINCIPAL
        p.turnoNumero = 5
        p.zonasMagiaArmadilhaOponente.add(
            CartaBackrowEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(154), oculta = true, turnoColocada = 2)
        )
        p.maoJogador.clear()
        p.maoJogador.add(CatalogoYugiohLuna.buscarCartaPorId(26)) // Hinotama (500 dano)
        val lpOpAntes = p.lpOponente
        val maoJogAntes = p.maoJogador.size
        val resMagAnulada = p.ativarMagia(paraJogador = true, indiceMao = 0)
        assertTrue(resMagAnulada.sucesso)
        assertEquals("Suborno Sombrio deve anular o dano de Hinotama", lpOpAntes, p.lpOponente)
        assertEquals("Suborno Sombrio faz o jogador que ativou a magia comprar 1 carta (gastou 1, comprou 1)", maoJogAntes, p.maoJogador.size)
    }

    @Test
    fun invocacaoPenduloDeveAtivarDuasEscalasEInvocarMonstrosDaMaoDentroDaFaixa() {
        val deckBase = List(20) { CatalogoYugiohLuna.buscarCartaPorId(15) }
        val p = PartidaYugiohLuna(
            nomeJogador = "Edson",
            nomeOponente = "Kaiba",
            nomeDeckJogador = "Meu Baralho Pêndulo",
            nomeDeckOponente = "Deck Rival",
            cartasIniciaisJogador = deckBase,
            cartasIniciaisOponente = deckBase
        )
        p.maoJogador.clear()
        p.maoJogador.add(CatalogoYugiohLuna.buscarCartaPorId(118)) // Escala 1
        p.maoJogador.add(CatalogoYugiohLuna.buscarCartaPorId(119)) // Escala 8
        p.maoJogador.add(CatalogoYugiohLuna.buscarCartaPorId(1))   // Mago Negro (Nível 7 -> entre 2 e 7!)
        p.maoJogador.add(CatalogoYugiohLuna.buscarCartaPorId(120)) // Odd-Eyes (Nível 7 -> entre 2 e 7!)

        assertTrue(p.ativarEscalaPendulo(paraJogador = true, indiceMao = 0).sucesso)
        assertTrue(p.ativarEscalaPendulo(paraJogador = true, indiceMao = 0).sucesso)
        assertEquals(2 to 7, p.obterFaixaEscalaPendulo(paraJogador = true))

        val resPendulo = p.executarInvocacaoPendulo(paraJogador = true)
        assertTrue("Invocação-Pêndulo deve invocar os monstros Nível 7 da mão", resPendulo.sucesso)
        assertEquals(2, p.monstrosJogador.size)
        assertTrue(p.monstrosJogador.any { it.cartaBase.id == 1 })
        assertTrue(p.monstrosJogador.any { it.cartaBase.id == 120 })
        assertFalse("Só pode realizar 1 Invocação-Pêndulo por turno", p.executarInvocacaoPendulo(paraJogador = true).sucesso)
    }

    @Test
    fun catalogoExpandidoDevePreservarTodasAs159CartasAnterioresEAdicionarNovasCartasOficiais() {
        val todas = CatalogoYugiohLuna.todasAsCartas
        assertTrue(
            "Catálogo expandido deve conter ao menos 240 cartas oficiais (atual: ${todas.size})",
            todas.size >= 240
        )
        val ids = todas.map { it.id }
        assertEquals("Não pode haver IDs duplicados no catálogo expandido", ids.size, ids.toSet().size)
        for (idExistente in 1..159) {
            assertTrue("Carta existente ID $idExistente foi removida!", idExistente in ids)
        }

        // Verifica cartas icônicas recém-adicionadas buscadas na internet
        assertEquals("Herói Elemental Homem-Chama Alado (Fusão)", CatalogoYugiohLuna.buscarCartaPorId(164).nome)
        assertEquals("Dragão Vermelho Arquidemônio (Sincro)", CatalogoYugiohLuna.buscarCartaPorId(203).nome)
        assertEquals("Codificar Transmissor de Acesso (Accesscode Talker)", CatalogoYugiohLuna.buscarCartaPorId(211).nome)
        assertEquals("Tempestade Pesada (Heavy Storm)", CatalogoYugiohLuna.buscarCartaPorId(216).nome)
        assertEquals("Anel da Destruição (Ring of Destruction)", CatalogoYugiohLuna.buscarCartaPorId(231).nome)
        assertEquals("Golpe Solene (Solemn Strike)", CatalogoYugiohLuna.buscarCartaPorId(232).nome)
    }

    @Test
    fun novasMagiasArmadilhasEMonstrosLendariosDevemFuncionarNoMotor() {
        val deckBase = List(20) { CatalogoYugiohLuna.buscarCartaPorId(15) }
        val p = PartidaYugiohLuna(
            nomeJogador = "Edson",
            nomeOponente = "Kaiba",
            nomeDeckJogador = "Deck Expandido",
            nomeDeckOponente = "Deck Rival",
            cartasIniciaisJogador = deckBase,
            cartasIniciaisOponente = deckBase
        )
        p.turnoNumero = 3

        // 1. Tempestade Pesada (ID 216) destrói TODAS as Magias e Armadilhas de ambos os lados
        p.zonasMagiaArmadilhaJogador.add(CartaBackrowEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(28), oculta = true, turnoColocada = 1))
        p.zonasMagiaArmadilhaOponente.add(CartaBackrowEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(29), oculta = true, turnoColocada = 1))
        p.maoJogador.clear()
        p.maoJogador.add(CatalogoYugiohLuna.buscarCartaPorId(216))
        assertTrue(p.ativarMagia(paraJogador = true, indiceMao = 0).sucesso)
        assertTrue(p.zonasMagiaArmadilhaJogador.isEmpty())
        assertTrue(p.zonasMagiaArmadilhaOponente.isEmpty())

        // 2. Caridade Graciosa (ID 219): compra 3 cartas e descarta 2 (saldo líquido: -1 magia +3 -2 = mesmo tamanho de antes +0)
        p.maoJogador.clear()
        p.maoJogador.add(CatalogoYugiohLuna.buscarCartaPorId(219))
        p.maoJogador.add(CatalogoYugiohLuna.buscarCartaPorId(15))
        val resCaridade = p.ativarMagia(paraJogador = true, indiceMao = 0)
        assertTrue(resCaridade.sucesso)
        assertEquals("Com 1 carta restante + 3 compradas - 2 descartadas, mão deve ficar com 2 cartas", 2, p.maoJogador.size)

        // 3. Escudo Drenante (ID 239): nega ataque e cura LP igual ao ATK do atacante!
        p.zonasMagiaArmadilhaOponente.add(CartaBackrowEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(239), oculta = true, turnoColocada = 1))
        val atkJog = MonstroEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(15), 1900, 1200, emAtaque = true)
        p.monstrosJogador.add(atkJog)
        val lpOpAntes = p.lpOponente
        val resAtk = p.resolverAtaqueJogador(atkJog)
        assertTrue(resAtk.sucesso)
        assertEquals("Escudo Drenante deve curar LP do defensor igual ao ATK do atacante", lpOpAntes + 1900, p.lpOponente)

        // 4. O Exódia Lendário Encarnado (ID 192): ATK = 1000 x peças do Exodia no Cemitério
        p.monstrosJogador.clear()
        p.cemiterioJogador.clear()
        p.cemiterioJogador.add(CatalogoYugiohLuna.buscarCartaPorId(61))
        p.cemiterioJogador.add(CatalogoYugiohLuna.buscarCartaPorId(62))
        p.cemiterioJogador.add(CatalogoYugiohLuna.buscarCartaPorId(63))
        val exodiaInc = MonstroEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(192), 0, 0)
        p.monstrosJogador.add(exodiaInc)
        p.recalcularEfeitosContinuos()
        assertEquals("O Exódia Encarnado com 3 peças no Cemitério deve ter 3000 ATK", 3000, exodiaInc.atkAtual)
    }

    @Test
    fun catalogo360DevePreservarTodasAs240CartasAnterioresEIncluirMais120Oficiais() {
        val todas = CatalogoYugiohLuna.todasAsCartas
        assertTrue(
            "Catálogo deve conter ao menos 360 cartas oficiais (atual: ${todas.size})",
            todas.size >= 360
        )
        val ids = todas.map { it.id }
        assertEquals("Não pode haver IDs duplicados no catálogo de 360 cartas", ids.size, ids.toSet().size)
        for (idAntigo in 1..240) {
            assertTrue("Carta anterior ID $idAntigo foi perdida!", idAntigo in ids)
        }

        // Verifica grandes destaques das novas 120 cartas (IDs 241..360)
        assertEquals("Uria, Senhor das Chamas Cortantes", CatalogoYugiohLuna.buscarCartaPorId(241).nome)
        assertEquals("Odin, Pai dos Aesir (Sincro)", CatalogoYugiohLuna.buscarCartaPorId(245).nome)
        assertEquals("Baronne de Fleur (Sincro)", CatalogoYugiohLuna.buscarCartaPorId(248).nome)
        assertEquals("Dragão Negro de Olhos Vermelhos Dragoon (Fusão)", CatalogoYugiohLuna.buscarCartaPorId(258).nome)
        assertEquals("Arsenal Divino AA-ZEUS - Trovão Celeste (Xyz)", CatalogoYugiohLuna.buscarCartaPorId(280).nome)
        assertEquals("Nibiru, o Ser Primitivo", CatalogoYugiohLuna.buscarCartaPorId(305).nome)
        assertEquals("O Selo de Orichalcos", CatalogoYugiohLuna.buscarCartaPorId(341).nome)
        assertEquals("Tempestade Relâmpago (Lightning Storm)", CatalogoYugiohLuna.buscarCartaPorId(345).nome)
    }

    @Test
    fun efeitosDeSeloDeOrichalcosReinoToonTempestadeRelampagoEUriaDevemFuncionar() {
        val deckBase = List(25) { CatalogoYugiohLuna.buscarCartaPorId(11) }
        val p = PartidaYugiohLuna(
            nomeJogador = "Edson",
            nomeOponente = "Kaiba",
            nomeDeckJogador = "Deck 360",
            nomeDeckOponente = "Deck Rival",
            cartasIniciaisJogador = deckBase,
            cartasIniciaisOponente = deckBase
        )
        p.turnoNumero = 3

        // 1. O Selo de Orichalcos (ID 341): +500 ATK para todos os seus monstros
        val mJog = MonstroEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(15), 1900, 1200)
        p.monstrosJogador.add(mJog)
        p.maoJogador.clear()
        p.maoJogador.add(CatalogoYugiohLuna.buscarCartaPorId(341))
        assertTrue(p.ativarMagia(paraJogador = true, indiceMao = 0).sucesso)
        assertEquals("O Selo de Orichalcos deve dar +500 ATK", 2400, mJog.atkAtual)

        // 2. Reino Toon (ID 342): conta como Mundo Toon ativo!
        p.maoJogador.add(CatalogoYugiohLuna.buscarCartaPorId(342))
        assertTrue(p.ativarMagia(paraJogador = true, indiceMao = 0).sucesso)
        assertTrue("Reino Toon deve contar como Mundo Toon ativo", p.temMundoToonAtivo(doJogador = true))

        // 3. Tempestade Relâmpago (ID 345): sem cartas face para cima no seu campo destrói todos os monstros em Ataque do oponente
        p.monstrosJogador.clear()
        p.magiaCampoJogador = null
        p.zonasMagiaArmadilhaJogador.clear()
        p.monstrosOponente.add(MonstroEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(13), 3000, 2500, emAtaque = true))
        p.maoJogador.add(CatalogoYugiohLuna.buscarCartaPorId(345))
        assertTrue(p.ativarMagia(paraJogador = true, indiceMao = 0).sucesso)
        assertTrue("Tempestade Relâmpago deve destruir monstros em Ataque do oponente", p.monstrosOponente.isEmpty())

        // 4. Uria (ID 241): +1000 ATK por Armadilha no seu Cemitério
        p.cemiterioJogador.clear()
        p.cemiterioJogador.add(CatalogoYugiohLuna.buscarCartaPorId(28))
        p.cemiterioJogador.add(CatalogoYugiohLuna.buscarCartaPorId(29))
        p.cemiterioJogador.add(CatalogoYugiohLuna.buscarCartaPorId(30))
        val uria = MonstroEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(241), 0, 0)
        p.monstrosJogador.add(uria)
        p.recalcularEfeitosContinuos()
        assertEquals("Uria com 3 Armadilhas no Cemitério deve ter 3000 ATK", 3000, uria.atkAtual)
    }

    @Test
    fun regrasOficiaisDeCombateZeroAtkIndestrutivelImuneEArmadilhasDevemFuncionar() {
        val deckBase = List(25) { CatalogoYugiohLuna.buscarCartaPorId(11) }
        val p = PartidaYugiohLuna(
            nomeJogador = "Edson",
            nomeOponente = "Kaiba",
            nomeDeckJogador = "Deck Regras",
            nomeDeckOponente = "Deck Rival",
            cartasIniciaisJogador = deckBase,
            cartasIniciaisOponente = deckBase
        )
        p.turnoNumero = 3

        // 1. Regra oficial Konami: 0 ATK vs 0 ATK em Ataque NÃO destrói nenhum dos dois!
        val ojamaA = MonstroEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(47), 0, 1000, emAtaque = true)
        val ojamaB = MonstroEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(48), 0, 1000, emAtaque = true)
        p.monstrosJogador.add(ojamaA)
        p.monstrosOponente.add(ojamaB)
        assertTrue(p.resolverAtaqueJogador(ojamaA, alvo = ojamaB).sucesso)
        assertEquals("0 ATK vs 0 ATK não pode destruir o atacante", 1, p.monstrosJogador.size)
        assertEquals("0 ATK vs 0 ATK não pode destruir o defensor", 1, p.monstrosOponente.size)

        // 2. Indestrutível em batalha (Borrelsword ID 293) não morre nem quando ataca monstro mais forte!
        p.monstrosJogador.clear()
        p.monstrosOponente.clear()
        val borrel = MonstroEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(293), 3000, 0, emAtaque = true)
        val supremo = MonstroEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(44), 4500, 3800, emAtaque = true)
        p.monstrosJogador.add(borrel)
        p.monstrosOponente.add(supremo)
        assertTrue(p.resolverAtaqueJogador(borrel, alvo = supremo).sucesso)
        assertTrue("Borrelsword não pode ser destruído em batalha mesmo perdendo o combate", p.monstrosJogador.contains(borrel))

        // 3. Dragão Tirano de Olhos Azuis (ID 272) é imune a Armadilhas (ignora Força Espelho!)
        p.monstrosJogador.clear()
        p.monstrosOponente.clear()
        val tirano = MonstroEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(272), 3400, 2900, emAtaque = true)
        p.monstrosJogador.add(tirano)
        p.zonasMagiaArmadilhaOponente.add(CartaBackrowEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(28), oculta = true, turnoColocada = 1))
        val lpOpAntes = p.lpOponente
        assertTrue(p.resolverAtaqueJogador(tirano).sucesso)
        assertTrue("Tirano de Olhos Azuis deve continuar em campo imune à Força Espelho", p.monstrosJogador.contains(tirano))
        assertEquals("Tirano deve causar 3400 de dano direto", lpOpAntes - 3400, p.lpOponente)

        // 4. Hamon (ID 242) causa 1000 de dano extra ao destruir monstro em Posição de Defesa!
        p.monstrosJogador.clear()
        p.monstrosOponente.clear()
        p.zonasMagiaArmadilhaOponente.clear()
        p.lpOponente = 4000
        val hamon = MonstroEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(242), 4000, 4000, emAtaque = true)
        val elfoDef = MonstroEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(6), 800, 2000, emAtaque = false, oculto = false)
        p.monstrosJogador.add(hamon)
        p.monstrosOponente.add(elfoDef)
        assertTrue(p.resolverAtaqueJogador(hamon, alvo = elfoDef).sucesso)
        assertEquals("Hamon deve causar 1000 de dano extra ao destruir monstro em Defesa", 3000, p.lpOponente)
    }

    @Test
    fun regrasOficiaisDeBackrowVinculadoGolpeSoleneSkillDrainEStardustDevemFuncionar() {
        val deckBase = List(25) { CatalogoYugiohLuna.buscarCartaPorId(15) }
        val p = PartidaYugiohLuna(
            nomeJogador = "Edson",
            nomeOponente = "Kaiba",
            nomeDeckJogador = "Deck Regras 2",
            nomeDeckOponente = "Deck Rival",
            cartasIniciaisJogador = deckBase,
            cartasIniciaisOponente = deckBase
        )
        p.turnoNumero = 3

        // 1. Ciclone Cósmico (ID 217) banindo Reino Toon (ID 342) deve destruir monstros Toon do oponente!
        p.magiaCampoOponente = CatalogoYugiohLuna.buscarCartaPorId(342)
        p.monstrosOponente.add(MonstroEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(81), 1400, 1500))
        p.maoJogador.clear()
        p.maoJogador.add(CatalogoYugiohLuna.buscarCartaPorId(217))
        assertTrue(p.ativarMagia(paraJogador = true, indiceMao = 0).sucesso)
        assertTrue("Banir Reino Toon deve destruir monstros Toon do controlador", p.monstrosOponente.isEmpty())

        // 2. Destruir Chamado dos Assombrados (ID 156) deve destruir o monstro revivido vinculado!
        val revivido = MonstroEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(13), 3000, 2500)
        p.monstrosOponente.add(revivido)
        p.zonasMagiaArmadilhaOponente.add(
            CartaBackrowEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(156), oculta = false, turnoColocada = 1, monstroAlvoEquipado = revivido)
        )
        p.destruirCartaBackrow(doJogador = false, indiceUnificado = 0)
        assertTrue("Destruir Chamado dos Assombrados deve destruir o monstro revivido vinculado", p.monstrosOponente.isEmpty())

        // 3. Golpe Solene (ID 232): NÃO anula Invocação-Normal, mas ANULA Invocação-Especial!
        p.zonasMagiaArmadilhaOponente.clear()
        p.zonasMagiaArmadilhaOponente.add(CartaBackrowEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(232), oculta = true, turnoColocada = 1))
        p.maoJogador.clear()
        p.maoJogador.add(CatalogoYugiohLuna.buscarCartaPorId(15)) // Vorse Raider Normal
        p.invocacaoNormalUsadaNoTurno = false
        assertTrue(p.invocarMonstroNormalOuBaixar(paraJogador = true, indiceMao = 0, emAtaque = true).sucesso)
        assertEquals("Golpe Solene não pode anular Invocação-Normal", 1, p.monstrosJogador.size)
        assertEquals("Golpe Solene deve continuar baixado após Invocação-Normal", 1, p.zonasMagiaArmadilhaOponente.size)

        // Agora Invocação-Especial de Dragão Cibernético é anulada por Golpe Solene!
        p.monstrosJogador.clear()
        p.monstrosOponente.add(MonstroEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(15), 1900, 1200))
        p.maoJogador.add(CatalogoYugiohLuna.buscarCartaPorId(51)) // Cyber Dragon
        assertTrue(p.invocarEspecialDragaoCibernetico(paraJogador = true, indiceMao = 0).sucesso)
        assertTrue("Golpe Solene deve anular e destruir a Invocação-Especial", p.monstrosJogador.isEmpty())
        assertEquals("Golpe Solene deve cobrar 1500 LP", 2500, p.lpOponente)

        // 4. Dragão Poeira Estelar (ID 132) protege contra Raigeki e retorna na Fase de Espera!
        p.monstrosOponente.clear()
        p.monstrosOponente.add(MonstroEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(132), 2500, 2000))
        p.monstrosOponente.add(MonstroEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(13), 3000, 2500))
        p.maoJogador.clear()
        p.maoJogador.add(CatalogoYugiohLuna.buscarCartaPorId(22)) // Raigeki
        assertTrue(p.ativarMagia(paraJogador = true, indiceMao = 0).sucesso)
        assertTrue("Stardust deve proteger o Dragão Branco contra Raigeki", p.monstrosOponente.any { it.cartaBase.id == 13 })
        assertTrue("Stardust sai temporariamente de campo para negar", p.monstrosBanidosTemporariosOponente.any { it.cartaBase.id == 132 })

        // 5. Drenar Habilidades (ID 358) cobra 1000 LP e anula efeitos contínuos (Slifer vai a 0 ATK!)
        p.monstrosJogador.clear()
        p.zonasMagiaArmadilhaJogador.clear()
        p.lpJogador = 4000
        p.maoJogador.add(CatalogoYugiohLuna.buscarCartaPorId(15))
        p.maoJogador.add(CatalogoYugiohLuna.buscarCartaPorId(15))
        val slifer = MonstroEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(58), 0, 0)
        p.monstrosJogador.add(slifer)
        p.recalcularEfeitosContinuos()
        assertEquals(2000, slifer.atkAtual)
        p.zonasMagiaArmadilhaJogador.add(CartaBackrowEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(358), oculta = true, turnoColocada = 1))
        assertTrue(p.ativarArmadilhaContinua(paraJogador = true).sucesso)
        assertEquals("Drenar Habilidades deve cobrar 1000 LP", 3000, p.lpJogador)
        assertEquals("Com Drenar Habilidades ativo, Slifer deve ficar com 0 ATK", 0, slifer.atkAtual)
    }

    @Test
    fun regrasOficiaisDeExtraDeckEquipamentoTrevasRituaisEExtraDeckSobMedida() {
        val deckBase = List(25) { CatalogoYugiohLuna.buscarCartaPorId(15) }
        val p = PartidaYugiohLuna(
            nomeJogador = "Edson",
            nomeOponente = "Kaiba",
            nomeDeckJogador = "Deck Extra",
            nomeDeckOponente = "Deck Rival",
            cartasIniciaisJogador = deckBase,
            cartasIniciaisOponente = deckBase
        )
        p.turnoNumero = 3

        // 1. Espada das Trevas da Destruição (ID 354) só equipa em monstros de Atributo Trevas!
        p.monstrosJogador.add(MonstroEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(6), 800, 2000)) // Elfo Místico (Luz, não-Trevas)
        p.maoJogador.clear()
        p.maoJogador.add(CatalogoYugiohLuna.buscarCartaPorId(354))
        assertFalse("Espada das Trevas não pode equipar em monstro que não é Trevas", p.ativarMagia(paraJogador = true, indiceMao = 0).sucesso)
        p.monstrosJogador.add(MonstroEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(15), 1900, 1200)) // Vorse Raider (Trevas)
        assertTrue("Espada das Trevas deve equipar em monstro Trevas", p.ativarMagia(paraJogador = true, indiceMao = 0).sucesso)
        assertEquals(2300, p.monstrosJogador.last().atkAtual)
        assertEquals(1000, p.monstrosJogador.last().defAtual)

        // 2. Linkuriboh (ID 290) exige Nível 1; Borrelsword (ID 293, Link-4) aceita Link-2 + Link-2!
        p.monstrosJogador.clear()
        p.monstrosJogador.add(MonstroEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(15), 1900, 1200)) // Nível 4
        assertFalse("Linkuriboh não pode ser invocado com monstro Nível 4", p.obterLinksPossiveis(true).any { it.id == 290 })
        p.monstrosJogador.add(MonstroEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(5), 300, 200)) // Kuriboh Nível 1
        assertTrue("Linkuriboh deve ficar disponível com monstro Nível 1", p.obterLinksPossiveis(true).any { it.id == 290 })

        p.monstrosJogador.clear()
        p.monstrosJogador.add(MonstroEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(140), 1900, 0)) // Link-2
        p.monstrosJogador.add(MonstroEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(291), 800, 0))  // Link-2
        assertTrue("Borrelsword (Link-4) deve ficar disponível com 2 monstros Link-2 (2+2=4)", p.obterLinksPossiveis(true).any { it.id == 293 })

        // 3. Xyz: matérias reais vão ao Cemitério ao desassociar (Gustav Max causa 2000 de dano direto!)
        p.monstrosJogador.clear()
        p.cemiterioJogador.clear()
        p.monstrosJogador.add(MonstroEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(182), 2800, 2400)) // Nível 10
        p.monstrosJogador.add(MonstroEmCampoYugioh(CatalogoYugiohLuna.buscarCartaPorId(193), 4000, 0))    // Nível 10
        val gustav = p.obterXyzPossiveis(true).firstOrNull { it.id == 285 }
        assertNotNull("Gustav Max (Classe 10) deve estar disponível com 2 monstros Nível 10", gustav)
        assertTrue(p.executarInvocacaoXyz(true, gustav!!).sucesso)
        val lpOpAntes = p.lpOponente
        assertTrue(p.usarEfeitoXyzDesassociar(true).sucesso)
        assertEquals("Gustav Max deve causar 2000 de dano direto", lpOpAntes - 2000, p.lpOponente)
        assertEquals("Matéria Xyz desassociada deve ir ao Cemitério", 1, p.cemiterioJogador.size)

        // 4. Extra Deck sob medida para cada Deck Predefinido respeita máximo de 15 e inclui suas fusões!
        for (deck in CatalogoYugiohLuna.decksPredefinidos) {
            val extraDeck = CatalogoYugiohLuna.gerarExtraDeckParaDeck(deck.idsCartasPadrao)
            assertTrue("Extra Deck gerado para ${deck.nomeDeck} deve ter até 15 cartas", extraDeck.size <= PartidaYugiohLuna.MAX_CARTAS_EXTRA_DECK)
        }
        val extraJaden = CatalogoYugiohLuna.gerarExtraDeckParaDeck(CatalogoYugiohLuna.decksPredefinidos.first { it.id == 9 }.idsCartasPadrao)
        assertTrue("Extra Deck do Jaden (Deck 9) deve conter Herói Elemental Trovão Gigante (83)", 83 in extraJaden)
        val extraKaiba = CatalogoYugiohLuna.gerarExtraDeckParaDeck(CatalogoYugiohLuna.decksPredefinidos.first { it.id == 2 }.idsCartasPadrao)
        assertTrue("Extra Deck do Kaiba (Deck 2) deve conter Dragão Branco Supremo (44)", 44 in extraKaiba)
    }
}
