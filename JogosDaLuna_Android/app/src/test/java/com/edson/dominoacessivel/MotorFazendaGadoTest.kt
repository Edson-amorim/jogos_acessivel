package com.edson.dominoacessivel

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertTrue
import org.junit.Test

class MotorFazendaGadoTest {

    @Test
    fun estadoInicialDeveComecarEstruturadoComCaixaPiquetesELoteInicial() {
        val fazenda = EstadoFazendaGado()

        assertEquals(1, fazenda.mesAtual)
        assertEquals(1, fazenda.anoAtual)
        assertTrue("Caixa inicial deve ser positivo", fazenda.dinheiro >= 25_000)
        assertEquals(3, fazenda.piquetes.size)
        assertTrue("Deve iniciar com pelo menos 1 lote de gado", fazenda.lotes.isNotEmpty())
        assertTrue("Cotação inicial da arroba deve refletir o mercado brasileiro", fazenda.precoArroba in 310..410)
    }

    @Test
    fun calculoDeArrobasDeveUsarPesoVivoERendimentoDeCarcacaPor15Kg() {
        val lote = LoteGado(
            id = 1,
            nome = "Lote Teste",
            raca = RacaBovina.ANGUS, // rendimento 54%
            fase = FaseProducao.ENGORDA,
            cabecas = 10,
            pesoMedioKg = 500.0,
            saude = 100,
            vacinadoClostridiose = true,
            vermifugado = true,
            nutricao = NivelNutricao.CONFINAMENTO,
            piqueteId = 1
        )

        // 500 kg * 0.54 = 270 kg de carcaça / 15 = 18.0 arrobas por cabeça
        assertEquals(18.0, lote.arrobasPorCabeca(), 0.01)
        assertEquals(180.0, lote.arrobasTotais(), 0.01)
        assertTrue("Boi de 500 kg deve estar pronto para abate", lote.prontoParaAbate())
    }

    @Test
    fun comprarLoteDeBezerrosDeveDescontarCaixaEAdicionarNaSnapshotStateList() {
        val fazenda = EstadoFazendaGado()
        val dinheiroAntes = fazenda.dinheiro
        val lotesAntes = fazenda.lotes.size

        val (ok, msg) = fazenda.comprarGado(
            raca = RacaBovina.NELORE,
            fase = FaseProducao.CRIA,
            quantidade = 4,
            piqueteId = 2
        )

        assertTrue(msg, ok)
        assertTrue(fazenda.dinheiro < dinheiroAntes)
        assertEquals(lotesAntes + 1, fazenda.lotes.size)
        val novoLote = fazenda.lotes.last()
        assertEquals(4, novoLote.cabecas)
        assertEquals(RacaBovina.NELORE, novoLote.raca)
        assertEquals(2, novoLote.piqueteId)
    }

    @Test
    fun comprarGadoComQuantidadeInvalidaOuSemSaldoDeveFalhar() {
        val fazenda = EstadoFazendaGado()

        val (okZero, _) = fazenda.comprarGado(RacaBovina.NELORE, FaseProducao.CRIA, 0, 1)
        assertFalse(okZero)

        val (okNeg, _) = fazenda.comprarGado(RacaBovina.NELORE, FaseProducao.CRIA, -3, 1)
        assertFalse(okNeg)

        fazenda.dinheiro = 100
        val (okSemSaldo, msg) = fazenda.comprarGado(RacaBovina.ANGUS, FaseProducao.ENGORDA, 5, 1)
        assertFalse(okSemSaldo)
        assertTrue(msg.contains("insuficiente", ignoreCase = true))
    }

    @Test
    fun vacinarEVermifugarLoteDeveSubstituirInstanciaParaAtualizarCompose() {
        val fazenda = EstadoFazendaGado()
        val idLote = fazenda.lotes.first().id
        val idx = fazenda.lotes.indexOfFirst { it.id == idLote }
        fazenda.lotes[idx] = fazenda.lotes[idx].copy(
            vacinadoClostridiose = false,
            vermifugado = false,
            saude = 70
        )
        val antes = fazenda.lotes[idx]

        val (okVac, _) = fazenda.vacinarLote(idLote)
        assertTrue(okVac)
        val depoisVac = fazenda.lotes.first { it.id == idLote }
        assertTrue(depoisVac.vacinadoClostridiose)
        assertNotSame(antes, depoisVac)

        val (okVerm, _) = fazenda.vermifugarLote(idLote)
        assertTrue(okVerm)
        val depoisVerm = fazenda.lotes.first { it.id == idLote }
        assertTrue(depoisVerm.vermifugado)
        assertTrue(depoisVerm.saude > 70)
        assertNotSame(depoisVac, depoisVerm)
    }

    @Test
    fun vendaNoFrigorificoDevePagarPorArrobaComAgioDaRacaEAtualizarArrobasVendidas() {
        val fazenda = EstadoFazendaGado()
        fazenda.lotes.clear()
        fazenda.precoArroba = 350
        fazenda.lotes.add(
            LoteGado(
                id = 99,
                nome = "Lote Angus Premium",
                raca = RacaBovina.ANGUS, // rendimento 54%, ágio +15%
                fase = FaseProducao.ENGORDA,
                cabecas = 5,
                pesoMedioKg = 500.0, // 18 @ por cabeça = 90 @ totais
                saude = 100,
                vacinadoClostridiose = true,
                vermifugado = true,
                nutricao = NivelNutricao.CONFINAMENTO,
                piqueteId = 1
            )
        )
        val caixaAntes = fazenda.dinheiro

        val (ok, msg) = fazenda.venderLoteFrigorifico(99)

        assertTrue(msg, ok)
        assertTrue("Lote vendido deve sair da lista", fazenda.lotes.none { it.id == 99 })
        assertEquals(90.0, fazenda.arrobasVendidasTotal, 0.01)
        // 90 @ * R$ 350 * 1.15 (ágio Angus) = R$ 36.225 (ou mais com bônus acabamento)
        assertTrue("Receita deve incluir ágio da raça Angus", fazenda.dinheiro >= caixaAntes + 36_225)
    }

    @Test
    fun vendaNoFrigorificoDeveRecusarLoteAbaixoDoPesoMinimoDeAbate() {
        val fazenda = EstadoFazendaGado()
        fazenda.lotes.clear()
        fazenda.lotes.add(
            LoteGado(
                id = 50,
                nome = "Bezerros Novos",
                raca = RacaBovina.NELORE,
                fase = FaseProducao.CRIA,
                cabecas = 5,
                pesoMedioKg = 200.0,
                saude = 95,
                vacinadoClostridiose = true,
                vermifugado = true,
                nutricao = NivelNutricao.PASTO_SAL_MINERAL,
                piqueteId = 1
            )
        )

        val (ok, msg) = fazenda.venderLoteFrigorifico(50)

        assertFalse(ok)
        assertTrue(msg.contains("450", ignoreCase = true) || msg.contains("peso", ignoreCase = true))
        assertEquals(1, fazenda.lotes.size)
    }

    @Test
    fun avancarMesDeveEngordarLoteSaudavelEDegradarPastoEmUsoEnquantoRecuperaPastoEmDescanso() {
        val fazenda = EstadoFazendaGado()
        fazenda.mesAtual = 1 // Janeiro = Águas
        val loteInicial = fazenda.lotes.first()
        val pesoAntes = loteInicial.pesoMedioKg
        val piqueteUsoAntes = fazenda.piquetes.first { it.id == loteInicial.piqueteId }.qualidadeCapim
        // Coloca piquete 3 parcialmente desgastado e sem gado para testar descanso rotacionado
        val idxP3 = fazenda.piquetes.indexOfFirst { it.id == 3 }
        fazenda.piquetes[idxP3] = fazenda.piquetes[idxP3].copy(qualidadeCapim = 60)

        val relatorio = fazenda.avancarMes(sortearEventoAleatorio = false)

        assertTrue(relatorio.isNotBlank())
        assertEquals(2, fazenda.mesAtual)
        val loteDepois = fazenda.lotes.first { it.id == loteInicial.id }
        assertTrue("Gado saudável nas águas deve ganhar peso", loteDepois.pesoMedioKg > pesoAntes)
        val piqueteUsoDepois = fazenda.piquetes.first { it.id == loteInicial.piqueteId }.qualidadeCapim
        val piqueteDescansoDepois = fazenda.piquetes.first { it.id == 3 }.qualidadeCapim
        assertTrue("Piquete em uso deve consumir capim", piqueteUsoDepois <= piqueteUsoAntes)
        assertTrue("Piquete em descanso deve recuperar capim", piqueteDescansoDepois > 60)
    }

    @Test
    fun confinamentoDeveExigirEstruturaConstruidaEEngordarMaisRapidoQuePasto() {
        val fazenda = EstadoFazendaGado()
        val idLote = fazenda.lotes.first().id

        val (okSemEstrutura, _) = fazenda.alterarNutricaoLote(idLote, NivelNutricao.CONFINAMENTO)
        assertFalse("Não deve permitir confinar sem construir estrutura", okSemEstrutura)

        fazenda.dinheiro = 50_000
        val (okConstruir, _) = fazenda.construirConfinamento()
        assertTrue(okConstruir)
        assertTrue(fazenda.possuiConfinamento)

        val (okComEstrutura, _) = fazenda.alterarNutricaoLote(idLote, NivelNutricao.CONFINAMENTO)
        assertTrue(okComEstrutura)
        assertEquals(NivelNutricao.CONFINAMENTO, fazenda.lotes.first { it.id == idLote }.nutricao)
    }

    @Test
    fun matrizesComTouroAngusDevemProduzirBezerrosCruzamentoIndustrialF1() {
        val fazenda = EstadoFazendaGado()
        fazenda.dinheiro = 80_000
        fazenda.lotes.clear()
        val (okMat, _) = fazenda.comprarGado(RacaBovina.NELORE, FaseProducao.MATRIZES, 6, 1)
        assertTrue(okMat)
        val (okTouro, _) = fazenda.comprarTouroReprodutor(RacaBovina.ANGUS)
        assertTrue(okTouro)
        assertEquals(RacaBovina.ANGUS, fazenda.touroReprodutor)

        // Simula ciclos até ocorrer parição (a cada 3 meses de ciclo acelerado no simulador)
        fazenda.mesesGestacaoAcumulados = 2
        val lotesAntes = fazenda.lotes.size
        fazenda.avancarMes(sortearEventoAleatorio = false)

        val loteBezerros = fazenda.lotes.firstOrNull { it.fase == FaseProducao.CRIA }
        assertTrue("Deve nascer novo lote de bezerros", fazenda.lotes.size > lotesAntes && loteBezerros != null)
        assertEquals(
            "Touro Angus em matrizes Nelore deve gerar bezerros F1 Angus x Nelore",
            RacaBovina.CRUZAMENTO_F1,
            loteBezerros?.raca
        )
    }

    @Test
    fun protocoloBluetoothDeveCriarReceberEAceitarOfertaDeVendaEntreFazendas() {
        val fazendaVendedor = EstadoFazendaGado()
        val fazendaComprador = EstadoFazendaGado()
        fazendaComprador.dinheiro = 60_000

        val loteVenda = fazendaVendedor.lotes.first()
        val precoProposto = 18_000

        val comandoOferta = fazendaVendedor.gerarComandoOfertaBluetooth(
            nomeVendedor = "Edson",
            loteId = loteVenda.id,
            precoTotal = precoProposto
        )
        assertTrue(comandoOferta != null && comandoOferta.startsWith("FAZENDA_OFERTA:"))

        // Comprador recebe a oferta via Bluetooth
        val ofertaRecebida = fazendaComprador.processarComandoBluetooth(comandoOferta!!)
        assertTrue(ofertaRecebida.contains("Edson"))
        assertTrue(fazendaComprador.ofertaRecebidaBt != null)
        assertEquals(precoProposto, fazendaComprador.ofertaRecebidaBt?.precoTotal)

        // Comprador aceita a oferta
        val caixaCompradorAntes = fazendaComprador.dinheiro
        val lotesCompradorAntes = fazendaComprador.lotes.size
        val (okAceite, cmdConfirmacao) = fazendaComprador.aceitarOfertaBluetooth()
        assertTrue(okAceite)
        assertTrue(cmdConfirmacao.startsWith("FAZENDA_OFERTA_ACEITA:"))
        assertEquals(caixaCompradorAntes - precoProposto, fazendaComprador.dinheiro)
        assertEquals(lotesCompradorAntes + 1, fazendaComprador.lotes.size)

        // Vendedor recebe a confirmação e liquida o lote e recebe o dinheiro
        val caixaVendedorAntes = fazendaVendedor.dinheiro
        fazendaVendedor.processarComandoBluetooth(cmdConfirmacao)
        assertEquals(caixaVendedorAntes + precoProposto, fazendaVendedor.dinheiro)
        assertTrue(fazendaVendedor.lotes.none { it.id == loteVenda.id })
    }

    @Test
    fun protocoloBluetoothDeveSincronizarPlacarDoDesafioDaSafra() {
        val fazenda = EstadoFazendaGado()
        val comando = fazenda.gerarComandoSyncStatus("Luna")
        assertTrue(comando.startsWith("FAZENDA_SYNC:"))

        val fazendaAmiga = EstadoFazendaGado()
        fazendaAmiga.processarComandoBluetooth(comando)

        assertEquals("Luna", fazendaAmiga.placarAmigoBt?.nomeFazendeiro)
        assertEquals(fazenda.arrobasVendidasTotal, fazendaAmiga.placarAmigoBt?.arrobasVendidas ?: -1.0, 0.01)
        assertEquals(fazenda.calcularPatrimonioTotal(), fazendaAmiga.placarAmigoBt?.patrimonioTotal)
    }

    @Test
    fun resumoAcessivelDaFazendaDeveSerClaroSemEmojisEComDadosEssenciais() {
        val fazenda = EstadoFazendaGado()
        val resumo = fazenda.gerarResumoAcessivel("Edson")

        assertTrue(resumo.contains("Edson"))
        assertTrue(resumo.contains("arroba", ignoreCase = true))
        assertTrue(resumo.contains("cabeça", ignoreCase = true))
        // Garante ausência de emojis surrogates que poluem o TalkBack
        assertFalse(resumo.contains(Regex("[\\uD83C-\\uDBFF\\uDC00-\\uDFFF\\u2600-\\u27BF]")))
    }

    @Test
    fun atingirMetaDeArrobasOuPatrimonioDeveRegistrarVitoriaDaFazenda() {
        val fazenda = EstadoFazendaGado()
        fazenda.arrobasVendidasTotal = 250.0
        fazenda.verificarCondicaoFimDeJogo()

        assertTrue(fazenda.vitoriaFazenda)
        assertFalse(fazenda.derrotaFazenda)
    }

    @Test
    fun comprarCaminhaoDeveExigirNivelMinimoEDinheiroSuficiente() {
        val fazenda = EstadoFazendaGado()
        fazenda.dinheiro = 200_000 // dinheiro sobrando, mas ainda Nível 1

        val (okNivelBaixo, msgNivel) = fazenda.comprarCaminhao(TipoCaminhaoBoiadeiro.TOCO)
        assertFalse("Não pode comprar caminhão antes de atingir o nível mínimo", okNivelBaixo)
        assertTrue(msgNivel.contains("nível", ignoreCase = true))

        // Sobe para o Nível 2
        fazenda.ganharExperiencia(300)
        assertTrue(fazenda.nivelPecuarista >= 2)

        // Testa dinheiro insuficiente mesmo no nível certo
        fazenda.dinheiro = 1_000
        val (okSemSaldo, msgSaldo) = fazenda.comprarCaminhao(TipoCaminhaoBoiadeiro.TOCO)
        assertFalse(okSemSaldo)
        assertTrue(msgSaldo.contains("insuficiente", ignoreCase = true))

        // Com nível e dinheiro suficientes, compra com sucesso
        fazenda.dinheiro = 60_000
        val (okCompra, msgOk) = fazenda.comprarCaminhao(TipoCaminhaoBoiadeiro.TOCO)
        assertTrue(msgOk, okCompra)
        assertTrue(fazenda.caminhoesComprados.contains(TipoCaminhaoBoiadeiro.TOCO))
        assertEquals(60_000 - TipoCaminhaoBoiadeiro.TOCO.preco, fazenda.dinheiro)

        // Não permite comprar o mesmo caminhão duas vezes
        val (okDuplicado, _) = fazenda.comprarCaminhao(TipoCaminhaoBoiadeiro.TOCO)
        assertFalse(okDuplicado)
    }

    @Test
    fun comprarNovaFazendaDeveExigirNivelEDinheiroEExpandirPiquetesERendaMensal() {
        val fazenda = EstadoFazendaGado()
        fazenda.dinheiro = 100_000
        val piquetesAntes = fazenda.piquetes.size

        // Ainda no Nível 1 -> bloqueada
        val (okBloqueada, msgBloq) = fazenda.comprarFazenda(PropriedadeRural.FAZENDA_BOA_VISTA)
        assertFalse(okBloqueada)
        assertTrue(msgBloq.contains("nível", ignoreCase = true))

        // Sobe para o Nível 2 e compra
        fazenda.ganharExperiencia(300)
        val (okCompra, msgOk) = fazenda.comprarFazenda(PropriedadeRural.FAZENDA_BOA_VISTA)
        assertTrue(msgOk, okCompra)
        assertTrue(fazenda.fazendasConquistadas.contains(PropriedadeRural.FAZENDA_BOA_VISTA))
        assertEquals(piquetesAntes + PropriedadeRural.FAZENDA_BOA_VISTA.piquetesExtras, fazenda.piquetes.size)
        assertEquals(100_000 - PropriedadeRural.FAZENDA_BOA_VISTA.preco, fazenda.dinheiro)
    }

    @Test
    fun caminhaoBoiadeiroDeveAumentarRetornoNaVendaAoFrigorifico() {
        val fazendaSemCaminhao = EstadoFazendaGado()
        val fazendaComCaminhao = EstadoFazendaGado()
        fazendaComCaminhao.ganharExperiencia(300)
        fazendaComCaminhao.dinheiro = 100_000
        fazendaComCaminhao.comprarCaminhao(TipoCaminhaoBoiadeiro.TOCO)

        val loteTeste = LoteGado(
            id = 77,
            nome = "Boi Nelore Teste",
            raca = RacaBovina.NELORE,
            fase = FaseProducao.ENGORDA,
            cabecas = 5,
            pesoMedioKg = 500.0,
            saude = 100,
            vacinadoClostridiose = true,
            vermifugado = true,
            nutricao = NivelNutricao.PASTO_SAL_MINERAL,
            piqueteId = 1
        )

        val valorSem = fazendaSemCaminhao.valorEstimadoLote(loteTeste)
        val valorCom = fazendaComCaminhao.valorEstimadoLote(loteTeste)
        assertTrue("Possuir caminhão boiadeiro deve aumentar o retorno líquido da venda", valorCom > valorSem)
    }

    @Test
    fun subirDeNivelDeveOcorrerAutomaticamenteAoVenderGadoEGanharExperiencia() {
        val fazenda = EstadoFazendaGado()
        assertEquals(1, fazenda.nivelPecuarista)

        fazenda.lotes.clear()
        fazenda.lotes.add(
            LoteGado(
                id = 88,
                nome = "Lote Pronto",
                raca = RacaBovina.NELORE,
                fase = FaseProducao.ENGORDA,
                cabecas = 6,
                pesoMedioKg = 500.0,
                saude = 100,
                vacinadoClostridiose = true,
                vermifugado = true,
                nutricao = NivelNutricao.PASTO_SAL_MINERAL,
                piqueteId = 1
            )
        )

        val (ok, _) = fazenda.venderLoteFrigorifico(88)
        assertTrue(ok)
        assertTrue("Venda de lote deve conceder experiência", fazenda.experienciaXp > 0)
        assertTrue("Venda grande deve permitir subir de nível", fazenda.nivelPecuarista >= 2)
    }

    @Test
    fun continuarModoImperioAposVitoriaDevePermitirSeguirExpandindoFazendasECaminhoes() {
        val fazenda = EstadoFazendaGado()
        fazenda.arrobasVendidasTotal = 260.0
        fazenda.verificarCondicaoFimDeJogo()
        assertTrue(fazenda.vitoriaFazenda)

        fazenda.ativarModoContinuoAposVitoria()
        assertFalse("Após continuar no modo império, tela de vitória não deve bloquear o jogo", fazenda.exibirTelaVitoria)
        fazenda.avancarMes(sortearEventoAleatorio = false)
        assertFalse(fazenda.exibirTelaVitoria)
    }

    @Test
    fun balanceamentoCaminhaoTocoDeveSerAcessivelAposPrimeiraVendaSemZerarCaixa() {
        val fazenda = EstadoFazendaGado()
        val idLoteInicial = fazenda.lotes.first().id

        // Jogador realista compra 4 bezerros de reposição no início
        val (okCompraGado, msgCompra) = fazenda.comprarGado(RacaBovina.NELORE, FaseProducao.CRIA, 4, 2)
        assertTrue(msgCompra, okCompraGado)

        // Avança os meses manejando o lote inicial até ficar pronto para abate (usando suplemento na seca)
        var meses = 0
        while (meses < 12) {
            val lote = fazenda.lotes.first { it.id == idLoteInicial }
            if (lote.prontoParaAbate()) break
            if (fazenda.obterEstacaoAtual() == EstacaoAno.SECA && lote.nutricao == NivelNutricao.PASTO_SAL_MINERAL) {
                fazenda.alterarNutricaoLote(idLoteInicial, NivelNutricao.SUPLEMENTO_PROTEICO)
            }
            if (!lote.vacinadoClostridiose) fazenda.vacinarLote(idLoteInicial)
            if (!lote.vermifugado) fazenda.vermifugarLote(idLoteInicial)
            fazenda.avancarMes(sortearEventoAleatorio = false)
            meses++
        }

        val lotePronto = fazenda.lotes.first { it.id == idLoteInicial }
        assertTrue("Lote inicial deve atingir peso de abate dentro do primeiro ano", lotePronto.prontoParaAbate())

        val (okVenda, msgVenda) = fazenda.venderLoteFrigorifico(idLoteInicial)
        assertTrue(msgVenda, okVenda)
        assertTrue("Primeira venda deve elevar o jogador ao Nível 2", fazenda.nivelPecuarista >= 2)

        // Após a primeira venda, o jogador deve conseguir comprar o Caminhão Toco e manter capital de giro
        val (okCaminhao, msgCaminhao) = fazenda.comprarCaminhao(TipoCaminhaoBoiadeiro.TOCO)
        assertTrue("Jogador deve conseguir comprar o Toco após a primeira venda: $msgCaminhao", okCaminhao)
        assertTrue(
            "Após comprar o Toco, ainda deve restar capital de giro (>= 10.000 reais). Saldo: ${fazenda.dinheiro}",
            fazenda.dinheiro >= 10_000
        )
    }

    @Test
    fun balanceamentoEscadaDeCaminhoesDeveTerPrecosProgressivosERetornoAtrativo() {
        val toco = TipoCaminhaoBoiadeiro.TOCO
        val truck = TipoCaminhaoBoiadeiro.TRUCK
        val carreta = TipoCaminhaoBoiadeiro.CARRETA_DOIS_ANDARES

        assertTrue("Preço do Toco deve ser acessível (<= 20.000)", toco.preco <= 20_000)
        assertTrue("Preço do Truck deve ser equilibrado (<= 45.000)", truck.preco <= 45_000)
        assertTrue("Preço da Carreta deve ser alcançável (<= 90.000)", carreta.preco <= 90_000)
        assertTrue(toco.preco < truck.preco && truck.preco < carreta.preco)

        // Retorno apenas pelos fretes mensais não deve passar de 24 meses
        TipoCaminhaoBoiadeiro.entries.forEach { caminhao ->
            val mesesRetornoFrete = caminhao.preco.toDouble() / caminhao.rendaFreteMensal.toDouble()
            assertTrue(
                "${caminhao.nome} deve ter retorno de frete em até 24 meses (atual: $mesesRetornoFrete)",
                mesesRetornoFrete <= 24.0
            )
        }
    }

    @Test
    fun balanceamentoCompraEEngordaDeGadoDeveDarLucroLiquidoEmTodasAsFases() {
        val fazenda = EstadoFazendaGado()
        fazenda.precoArroba = 350

        val fasesEngorda = listOf(
            Triple(FaseProducao.CRIA, 10, 950),
            Triple(FaseProducao.RECRIA, 6, 650),
            Triple(FaseProducao.ENGORDA, 3, 900)
        )

        for (raca in RacaBovina.entries) {
            for ((fase, _, custoManejoEstimado) in fasesEngorda) {
                val precoCompra = fazenda.precoCompraPorCabeca(raca, fase)
                val boiPronto = LoteGado(
                    id = 500,
                    nome = "Teste Margem",
                    raca = raca,
                    fase = FaseProducao.ENGORDA,
                    cabecas = 1,
                    pesoMedioKg = 495.0,
                    saude = 100,
                    vacinadoClostridiose = true,
                    vermifugado = true,
                    nutricao = NivelNutricao.SUPLEMENTO_PROTEICO,
                    piqueteId = 1
                )
                val valorVenda = fazenda.valorEstimadoLote(boiPronto)
                val lucroLiquido = valorVenda - precoCompra - custoManejoEstimado
                assertTrue(
                    "Raça ${raca.nome} em ${fase.nome} deve gerar lucro líquido >= 800 reais (atual: $lucroLiquido; compra=$precoCompra, venda=$valorVenda)",
                    lucroLiquido >= 800
                )
            }
        }
    }

    @Test
    fun balanceamentoRacaoETouroReprodutorDevemTerCustosAcessiveis() {
        assertTrue(
            "Pacote de 20 sacos de ração deve custar no máximo 1.400 reais (atual: ${EstadoFazendaGado.CUSTO_PACOTE_RACAO})",
            EstadoFazendaGado.CUSTO_PACOTE_RACAO <= 1_400
        )
        assertTrue(
            "Touro Nelore PO deve custar no máximo 5.500 reais (atual: ${EstadoFazendaGado.CUSTO_TOURO_NELORE})",
            EstadoFazendaGado.CUSTO_TOURO_NELORE <= 5_500
        )
        assertTrue(
            "Touro Angus PO deve custar no máximo 7.000 reais (atual: ${EstadoFazendaGado.CUSTO_TOURO_ANGUS})",
            EstadoFazendaGado.CUSTO_TOURO_ANGUS <= 7_000
        )
        assertTrue(EstadoFazendaGado.CUSTO_TOURO_NELORE < EstadoFazendaGado.CUSTO_TOURO_ANGUS)
        assertTrue(NivelNutricao.SUPLEMENTO_PROTEICO.custoMensalPorCabeca <= 95)
        assertTrue(NivelNutricao.CONFINAMENTO.custoMensalPorCabeca <= 180)

        val fazenda = EstadoFazendaGado()
        val patrimonioAntes = fazenda.calcularPatrimonioTotal()
        val caixaInicial = fazenda.dinheiro

        val (okRacao, msgRacao) = fazenda.comprarRacaoSilagem()
        assertTrue(msgRacao, okRacao)
        assertTrue(
            "Comprar ração não deve inflar o patrimônio artificialmente",
            fazenda.calcularPatrimonioTotal() <= patrimonioAntes
        )

        val (okTouro, msgTouro) = fazenda.comprarTouroReprodutor(RacaBovina.NELORE)
        assertTrue(msgTouro, okTouro)
        val gastoTotal = caixaInicial - fazenda.dinheiro
        assertTrue(
            "Comprar um pacote de ração e um Touro Nelore PO juntos deve custar no máximo 25% do caixa inicial (gasto: $gastoTotal)",
            gastoTotal <= (caixaInicial * 0.25).toInt()
        )
    }
}
