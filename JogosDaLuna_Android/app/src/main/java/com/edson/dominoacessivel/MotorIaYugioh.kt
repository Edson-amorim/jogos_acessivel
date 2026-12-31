package com.edson.dominoacessivel

import kotlin.random.Random

data class EtapaAcaoIa(
    val mensagem: String,
    val somPositivo: Boolean = false,
    val somNegativo: Boolean = false,
    val somAplausos: Boolean = false,
    val somBatalha: Boolean = false
)

/**
 * Motor tático inteligente para a Luna e oponentes do Yu-Gi-Oh!, 100% fiel às regras oficiais:
 * - Ordem estratégica de jogadas: Compra -> Remoção de Backrow prioritária -> Limpeza de Campo (antes de invocar) ->
 *   Invocações Especiais/Fusão/Ritual/Normal/Tributo -> Controle de Posição/Ignição -> Combate otimizado.
 * - Avalia bônus dinâmicos no combate (Diabound +600, Arranha-Céu +1000, dano perfurante, Toon direto).
 * - Adota postura defensiva quando em desvantagem e não desperdiça Buraco Negro quando já vence.
 */
object MotorIaYugioh {

    /**
     * Gera um Deck tático adaptativo de 20 cartas para a Luna Inteligente,
     * reagindo às cartas mais usadas pelo jogador e sempre trazendo remoção de backrow e sinergia real.
     */
    fun gerarDeckInteligenteLuna(
        cartasAprendidas: List<Int> = emptyList(),
        rng: Random = Random(System.nanoTime())
    ): List<CartaYugioh> {
        val deck = mutableListOf<CartaYugioh>()

        fun adicionarSeValido(id: Int) {
            if (deck.size >= 20) return
            val c = CatalogoYugiohLuna.todasAsCartas.firstOrNull { it.id == id } ?: return
            if (c.pertenceAoDeckAdicional || c.ehMensagemEspiritual) return
            if (deck.count { it.id == id } < c.limiteCopiasNoDeck) {
                deck.add(c)
            }
        }

        // 1. Núcleo tático obrigatório da Luna Inteligente: remoção de backrow, compra e controle
        adicionarSeValido(67) // Tufão Espacial Místico
        adicionarSeValido(68) // Espanador de Penas da Harpia (Limitada a 1)
        adicionarSeValido(24) // Pote da Ganância
        adicionarSeValido(23) // Renascimento do Monstro
        adicionarSeValido(21) // Buraco Negro
        adicionarSeValido(28) // Força Espelho
        adicionarSeValido(29) // Cilindro Mágico

        // 2. Contra-estratégia baseada no aprendizado do jogador
        val jogadorUsaDragoes = cartasAprendidas.any { CatalogoYugiohLuna.buscarCartaPorId(it).tipoMonstro == TipoMonstroYugioh.DRAGAO }
        val jogadorUsaArmadilhas = cartasAprendidas.any { CatalogoYugiohLuna.buscarCartaPorId(it).tipo == TipoCartaYugioh.ARMADILHA }
        if (jogadorUsaDragoes) {
            adicionarSeValido(3)  // Buster Blader
            adicionarSeValido(45) // Controlador de Inimigos
        }
        if (jogadorUsaArmadilhas) {
            adicionarSeValido(12) // Jinzo
            adicionarSeValido(67) // 2º Tufão Espacial Místico
        }

        // 3. Monstros fortes de nível 4 sem tributo (mínimo 7, alvo 8 para nunca travar a mão!)
        val baseSemTributo = listOf(15, 15, 16, 16, 11, 84, 6, 7, 17, 5, 36).shuffled(rng)
        for (id in baseSemTributo) {
            val atualSemTrib = deck.count { it.tipo == TipoCartaYugioh.MONSTRO && it.tributosNecessarios == 0 }
            if (atualSemTrib >= 8 || deck.size >= 19) break
            adicionarSeValido(id)
        }

        // 4. Chefes e cartas de impacto (Dragão Cibernético, Rei Caveira, Diabound, Raigeki, Espadas, Controlador)
        val poolPoder = listOf(51, 4, 38, 12, 22, 25, 45, 30, 85, 13, 40).shuffled(rng)
        for (id in poolPoder) {
            if (deck.size >= 20) break
            adicionarSeValido(id)
        }

        val fallbackSemTrib = listOf(15, 16, 11, 7, 6)
        var guard = 0
        while (deck.size < 20 && guard < 50) {
            guard++
            adicionarSeValido(fallbackSemTrib.random(rng))
        }
        return deck.take(20).shuffled(rng)
    }

    /**
     * Executa o turno completo da IA (Fase Principal + Fase de Batalha), retornando a lista ordenada
     * de eventos narráveis para a tela reproduzir passo a passo com TalkBack e áudio.
     */
    fun executarTurnoCompletoIa(
        p: PartidaYugiohLuna,
        modoInteligente: Boolean = true
    ): List<EtapaAcaoIa> {
        val etapas = mutableListOf<EtapaAcaoIa>()
        if (p.dueloEncerrado || p.vezDoJogador) return etapas

        fun registrar(res: ResultadoAcaoYugioh) {
            if (res.sucesso && res.mensagem.isNotBlank()) {
                etapas.add(
                    EtapaAcaoIa(
                        mensagem = res.mensagem,
                        somPositivo = res.somPositivo,
                        somNegativo = res.somNegativo,
                        somAplausos = res.somAplausos
                    )
                )
            }
        }

        // === FASE 1: COMPRA E BUSCA (Pote da Ganância / Índice Toon / Magias de Campo) ===
        executarMagiasPreparacao(p, ::registrar)
        if (p.dueloEncerrado) return etapas

        // === FASE 2: DANO DIRETO LETAL IMEDIATO (Hinotama, Pesadelo de Marik, Bola de Fogo Infernal) ===
        executarBurnInteligente(p, apenasLetal = true, ::registrar)
        if (p.dueloEncerrado) return etapas

        // === FASE 3: REMOÇÃO ESTRATÉGICA DE MAGIAS E ARMADILHAS DO JOGADOR ===
        executarRemocaoBackrowInteligente(p, modoInteligente, ::registrar)
        if (p.dueloEncerrado) return etapas

        // === FASE 4: LIMPEZA DE CAMPO ANTES DE INVOCAR (Buraco Negro, Raigeki, Explosão Branca, Mil Facas, Lava Golem) ===
        executarLimpezaCampoAntesDeInvocar(p, modoInteligente, ::registrar)
        if (p.dueloEncerrado) return etapas

        // === FASE 5: INVOCAÇÕES ESPECIAIS, RITUAL, FUSÃO E NORMAL/TRIBUTO ===
        executarInvocacoesInteligentes(p, modoInteligente, ::registrar)
        if (p.dueloEncerrado) return etapas

        // === FASE 6: RENASCIMENTO DO MONSTRO (após destruir ameaças fortes para roubar o melhor do GY!), ESPADAS E CURA ===
        executarMagiasSuportePosInvocacao(p, modoInteligente, ::registrar)
        if (p.dueloEncerrado) return etapas

        // === FASE 7: HABILIDADES DE IGNIÇÃO E VÍRUS ESMAGADOR ===
        executarEfeitosIgnicaoIa(p, modoInteligente, ::registrar)
        if (p.dueloEncerrado) return etapas

        // === FASE 8: CONTROLADOR DE INIMIGOS (vira monstro de alto ATK / baixa DEF do jogador para Defesa antes da batalha!) ===
        executarControladorDeInimigosInteligente(p, ::registrar)
        if (p.dueloEncerrado) return etapas

        // === FASE 9: AJUSTE DE POSIÇÕES, LIMITER REMOVAL, DANO DIRETO RESTANTE E ARMADILHAS ===
        executarAjustePosicoesEArmadilhas(p, modoInteligente, ::registrar)
        executarBurnInteligente(p, apenasLetal = false, ::registrar)
        if (p.dueloEncerrado) return etapas

        // === FASE 10: FASE DE BATALHA OTIMIZADA ===
        executarFaseDeBatalhaInteligente(p, etapas)

        return etapas
    }

    private fun executarMagiasPreparacao(p: PartidaYugiohLuna, registrar: (ResultadoAcaoYugioh) -> Unit) {
        var guard = 0
        while (guard < 6 && !p.dueloEncerrado) {
            guard++
            val idx = p.maoOponente.indexOfFirst { m ->
                m.tipo == TipoCartaYugioh.MAGIA && when (m.codigoEfeito) {
                    "MAGIA_POTE" -> p.deckOponente.size >= 2
                    "MAGIA_INDICE_TOON" -> p.deckOponente.any { it.id == 32 || it.ehToon }
                    "MAGIA_SKYSCRAPER" -> p.magiaCampoOponente?.codigoEfeito != "MAGIA_SKYSCRAPER"
                    "MAGIA_SANTUARIO_NEGRO" -> p.magiaCampoOponente?.codigoEfeito != "MAGIA_SANTUARIO_NEGRO"
                    "MAGIA_CAMPO_HARPIAS" -> p.magiaCampoOponente?.codigoEfeito != "MAGIA_CAMPO_HARPIAS"
                    "MAGIA_MUNDO_TOON" -> !p.temMundoToonAtivo(false) && p.lpOponente > 1500 && p.zonasMagiaArmadilhaOponente.size < PartidaYugiohLuna.MAX_ZONAS_MAGIA_ARMADILHA
                    else -> false
                }
            }
            if (idx < 0) break
            val res = p.ativarMagia(paraJogador = false, indiceMao = idx)
            if (!res.sucesso) break
            registrar(res)
        }
    }

    private fun escolherMelhorAlvoBackrowJogador(p: PartidaYugiohLuna): Int {
        // Ordem de prioridade tática da Luna:
        // 1. Tabuleiro do Destino ou Mensagem Espiritual face para cima
        // 2. Necrofear equipada controlando um monstro
        // 3. Espadas da Luz Reveladora (desbloqueia ataques!)
        // 4. Mundo Toon (destrói todos os monstros Toon do jogador!)
        // 5. Parede de Espelhos ativa
        // 6. Magia de Campo (Santuário Negro, Arranha-Céu, Campo de Caça)
        // 7. Carta baixada oculta (Zona 0)
        val zonas = p.zonasMagiaArmadilhaJogador
        val prio1 = zonas.indexOfFirst { !it.oculta && (it.carta.codigoEfeito == "ARM_DESTINO_BAKURA" || it.carta.ehMensagemEspiritual) }
        if (prio1 >= 0) return prio1
        val prio2 = zonas.indexOfFirst { it.ehEquipamentoNecrofear }
        if (prio2 >= 0) return prio2
        val prio3 = zonas.indexOfFirst { !it.oculta && it.carta.codigoEfeito == "MAGIA_ESPADAS" }
        if (prio3 >= 0) return prio3
        val prio4 = zonas.indexOfFirst { !it.oculta && it.carta.codigoEfeito == "MAGIA_MUNDO_TOON" }
        if (prio4 >= 0) return prio4
        val prio5 = zonas.indexOfFirst { !it.oculta && it.carta.codigoEfeito == "ARM_PAREDE" }
        if (prio5 >= 0) return prio5
        if (p.magiaCampoJogador != null) return zonas.size
        return 0
    }

    private fun executarRemocaoBackrowInteligente(
        p: PartidaYugiohLuna,
        modoInteligente: Boolean,
        registrar: (ResultadoAcaoYugioh) -> Unit
    ) {
        var guard = 0
        while (guard < 4 && !p.dueloEncerrado && p.contarAlvosBackrow(doJogador = true) > 0) {
            guard++
            val totalBackrow = p.contarAlvosBackrow(doJogador = true)
            val temAmeacaFaceUp = p.zonasMagiaArmadilhaJogador.any {
                !it.oculta && (it.ehEquipamentoNecrofear || it.carta.ehMensagemEspiritual ||
                    it.carta.codigoEfeito in setOf("ARM_DESTINO_BAKURA", "MAGIA_ESPADAS", "MAGIA_MUNDO_TOON", "ARM_PAREDE"))
            } || p.magiaCampoJogador != null

            // 1. Espanador de Penas da Harpia: usa quando há 2+ cartas OU 1 ameaça crítica face para cima sem MST na mão
            val idxDuster = p.maoOponente.indexOfFirst { it.codigoEfeito == "MAGIA_ESPANADOR_HARPIA" }
            val temMst = p.maoOponente.any { it.codigoEfeito == "MAGIA_MST" }
            if (idxDuster >= 0 && (totalBackrow >= 2 || (temAmeacaFaceUp && !temMst) || !modoInteligente)) {
                val res = p.ativarMagia(paraJogador = false, indiceMao = idxDuster)
                if (res.sucesso) {
                    registrar(res)
                    continue
                }
            }

            // 2. Remover Armadilha: contra Tabuleiro do Destino ou Parede de Espelhos face para cima
            val idxRemTrap = p.maoOponente.indexOfFirst { it.codigoEfeito == "MAGIA_REMOVER_ARMADILHA" }
            if (idxRemTrap >= 0) {
                val alvoTrap = p.zonasMagiaArmadilhaJogador.indexOfFirst {
                    !it.oculta && it.carta.codigoEfeito == "ARM_DESTINO_BAKURA"
                }.takeIf { it >= 0 } ?: p.zonasMagiaArmadilhaJogador.indexOfFirst {
                    !it.oculta && it.carta.tipo == TipoCartaYugioh.ARMADILHA
                }
                if (alvoTrap >= 0) {
                    val res = p.ativarMagia(paraJogador = false, indiceMao = idxRemTrap, indiceAlvo = alvoTrap)
                    if (res.sucesso) {
                        registrar(res)
                        continue
                    }
                }
            }

            // 3. Desfazer Magia: contra Espadas da Luz, Mundo Toon, Mensagens Espirituais ou Magia de Campo
            val idxDeSpell = p.maoOponente.indexOfFirst { it.codigoEfeito == "MAGIA_DESFAZER_MAGIA" }
            if (idxDeSpell >= 0) {
                val alvoMag = p.zonasMagiaArmadilhaJogador.indexOfFirst {
                    !it.oculta && it.carta.tipo == TipoCartaYugioh.MAGIA
                }.takeIf { it >= 0 } ?: if (p.magiaCampoJogador != null) p.zonasMagiaArmadilhaJogador.size else -1
                if (alvoMag >= 0) {
                    val res = p.ativarMagia(paraJogador = false, indiceMao = idxDeSpell, indiceAlvo = alvoMag)
                    if (res.sucesso) {
                        registrar(res)
                        continue
                    }
                }
            }

            // 4. Tufão Espacial Místico: mira exatamente no alvo de maior prioridade!
            val idxMst = p.maoOponente.indexOfFirst { it.codigoEfeito == "MAGIA_MST" }
            if (idxMst >= 0) {
                val alvoPrioritario = escolherMelhorAlvoBackrowJogador(p)
                val res = p.ativarMagia(paraJogador = false, indiceMao = idxMst, indiceAlvo = alvoPrioritario)
                if (res.sucesso) {
                    registrar(res)
                    continue
                }
            }
            break
        }
    }

    private fun calcularMaiorPoderJogador(p: PartidaYugiohLuna): Int {
        return p.monstrosJogador
            .filter { !it.ehMensagemEspiritualMonstro }
            .maxOfOrNull { if (it.oculto) 1500 else maxOf(it.atkAtual, if (!it.emAtaque) it.defAtual else 0) } ?: 0
    }

    private fun calcularMaiorAtkIaDisponivel(p: PartidaYugiohLuna): Int {
        val campoAtk = p.monstrosOponente
            .filter { !it.ehMensagemEspiritualMonstro }
            .maxOfOrNull { it.atkAtual + if (it.cartaBase.codigoEfeito == "DIABOUND") 600 else 0 } ?: 0
        val maoSemTribAtk = p.maoOponente
            .filter { it.tipo == TipoCartaYugioh.MONSTRO && !it.pertenceAoDeckAdicional && !it.ehRitual && !it.ehToon && it.tributosNecessarios == 0 && it.codigoEfeito !in setOf("LAVA_GOLEM", "NECROFEAR", "IRMAS_HARPIA") }
            .maxOfOrNull { it.atk } ?: 0
        return maxOf(campoAtk, maoSemTribAtk)
    }

    private fun executarLimpezaCampoAntesDeInvocar(
        p: PartidaYugiohLuna,
        modoInteligente: Boolean,
        registrar: (ResultadoAcaoYugioh) -> Unit
    ) {
        val monstrosJogReais = p.monstrosJogador.filter { !it.ehMensagemEspiritualMonstro }
        if (monstrosJogReais.isEmpty()) return

        // 1. Raigeki (sem desvantagem: sempre bom quando jogador tem monstros!)
        val idxRaigeki = p.maoOponente.indexOfFirst { it.codigoEfeito == "MAGIA_RAIGEKI" }
        if (idxRaigeki >= 0) {
            val res = p.ativarMagia(paraJogador = false, indiceMao = idxRaigeki)
            if (res.sucesso) registrar(res)
        }
        if (p.monstrosJogador.none { !it.ehMensagemEspiritualMonstro } || p.dueloEncerrado) return

        // 2. Explosão Branca de Destruição (se IA tem Dragão Branco e jogador tem monstros fortes ou 2+ monstros)
        val idxBurst = p.maoOponente.indexOfFirst { it.codigoEfeito == "MAGIA_EXPLOSAO_BRANCA" }
        if (idxBurst >= 0 && p.monstrosOponente.any { !it.oculto && it.cartaBase.id == 13 } &&
            (p.monstrosJogador.count { !it.ehMensagemEspiritualMonstro } >= 2 || calcularMaiorPoderJogador(p) >= 3000)
        ) {
            val res = p.ativarMagia(paraJogador = false, indiceMao = idxBurst)
            if (res.sucesso) registrar(res)
        }
        if (p.monstrosJogador.none { !it.ehMensagemEspiritualMonstro } || p.dueloEncerrado) return

        // 3. Mil Facas (mira no monstro mais forte elegível do jogador)
        val idxFacas = p.maoOponente.indexOfFirst { it.codigoEfeito == "MAGIA_MIL_FACAS" }
        if (idxFacas >= 0 && p.monstrosOponente.any { !it.oculto && it.cartaBase.id == 1 }) {
            val alvos = p.monstrosJogador.filter { p.podeSerAlvoDeEfeito(it) }
            if (alvos.isNotEmpty()) {
                val melhorIdx = alvos.indices.maxByOrNull { alvos[it].atkAtual } ?: 0
                val res = p.ativarMagia(paraJogador = false, indiceMao = idxFacas, indiceAlvo = melhorIdx)
                if (res.sucesso) registrar(res)
            }
        }
        if (p.monstrosJogador.none { !it.ehMensagemEspiritualMonstro } || p.dueloEncerrado) return

        // 4. Lava Golem (tributa 2 monstros do jogador sem dar alvo — perfeito contra Obelisco ou campo lotado!)
        val idxGolem = p.maoOponente.indexOfFirst { it.codigoEfeito == "LAVA_GOLEM" }
        if (idxGolem >= 0 && p.monstrosJogador.count { !it.ehMensagemEspiritualMonstro } >= 2 && p.invocacoesNormaisUsadasNoTurno == 0) {
            val res = p.invocarEspecialLavaGolem(paraJogador = false, indiceMao = idxGolem, emAtaque = true)
            if (res.sucesso) registrar(res)
        }
        if (p.monstrosJogador.none { !it.ehMensagemEspiritualMonstro } || p.dueloEncerrado) return

        // 5. Buraco Negro ANTES de invocar monstros da IA: só usa se jogador está mais forte no campo!
        val idxHole = p.maoOponente.indexOfFirst { it.codigoEfeito == "MAGIA_BURACO_NEGRO" }
        if (idxHole >= 0) {
            val maiorJog = calcularMaiorPoderJogador(p)
            val maiorCampoIa = p.monstrosOponente.filter { !it.ehMensagemEspiritualMonstro }.maxOfOrNull { it.atkAtual } ?: 0
            val qtdJog = p.monstrosJogador.count { !it.ehMensagemEspiritualMonstro }
            val qtdIa = p.monstrosOponente.count { !it.ehMensagemEspiritualMonstro }
            val valeAPena = if (modoInteligente) {
                (qtdIa == 0 && maiorJog > calcularMaiorAtkIaDisponivel(p)) ||
                    (maiorJog > maiorCampoIa && qtdJog >= qtdIa) ||
                    (qtdJog >= qtdIa + 2)
            } else {
                qtdJog > qtdIa
            }
            if (valeAPena) {
                val res = p.ativarMagia(paraJogador = false, indiceMao = idxHole)
                if (res.sucesso) registrar(res)
            }
        }
    }

    private fun executarInvocacoesInteligentes(
        p: PartidaYugiohLuna,
        modoInteligente: Boolean,
        registrar: (ResultadoAcaoYugioh) -> Unit
    ) {
        // 1. Dragão Cibernético (Invocação-Especial grátis antes da Invocação Normal!)
        val idxCyber = p.maoOponente.indexOfFirst { it.codigoEfeito == "CYBER_DRAGON" }
        if (idxCyber >= 0 && p.monstrosOponente.isEmpty() && p.monstrosJogador.isNotEmpty()) {
            val res = p.invocarEspecialDragaoCibernetico(paraJogador = false, indiceMao = idxCyber, emAtaque = true)
            if (res.sucesso) registrar(res)
        }

        // 2. Necrofear das Trevas (banindo 3 Demônios do Cemitério)
        val idxNecro = p.maoOponente.indexOfFirst { it.codigoEfeito == "NECROFEAR" }
        if (idxNecro >= 0 && p.monstrosOponente.size < p.limiteZonasMonstro(false) &&
            p.cemiterioOponente.count { it.tipo == TipoCartaYugioh.MONSTRO && it.tipoMonstro == TipoMonstroYugioh.DEMONIO } >= 3
        ) {
            val maiorJog = calcularMaiorPoderJogador(p)
            val emAtk = maiorJog <= 2200 || p.monstrosJogador.none { !it.ehMensagemEspiritualMonstro }
            val res = p.invocarEspecialNecrofear(paraJogador = false, indiceMao = idxNecro, emAtaque = emAtk)
            if (res.sucesso) registrar(res)
        }

        // 3. Ritual do Lustro Negro
        val idxRitual = p.maoOponente.indexOfFirst { it.codigoEfeito == "MAGIA_RITUAL_LUSTRO_NEGRO" }
        if (idxRitual >= 0 && p.maoOponente.any { it.id == 90 }) {
            val res = p.ativarMagia(paraJogador = false, indiceMao = idxRitual)
            if (res.sucesso) registrar(res)
        }

        // 4. Espelho do Dragão e Polimerização (Invocações-Fusão)
        val idxEspelho = p.maoOponente.indexOfFirst { it.codigoEfeito == "MAGIA_ESPELHO_DRAGAO" }
        if (idxEspelho >= 0 && p.obterFusoesEspelhoDoDragaoPossiveis(paraJogador = false).isNotEmpty()) {
            val res = p.ativarMagia(paraJogador = false, indiceMao = idxEspelho)
            if (res.sucesso) registrar(res)
        }
        val idxPoli = p.maoOponente.indexOfFirst { it.codigoEfeito == "MAGIA_POLIMERIZACAO" }
        if (idxPoli >= 0 && p.obterFusoesPossiveis(paraJogador = false).isNotEmpty()) {
            val res = p.ativarMagia(paraJogador = false, indiceMao = idxPoli)
            if (res.sucesso) registrar(res)
        }

        // 5. Monstros Toon (Sereia Toon sem tributo e Toons de tributo quando Mundo Toon ativo)
        if (p.temMundoToonAtivo(doJogador = false)) {
            var guardToon = 0
            while (guardToon < 2 && !p.dueloEncerrado) {
                guardToon++
                val idxToon = p.maoOponente.indexOfFirst {
                    it.ehToon && (
                        (it.tributosNecessarios == 0 && p.monstrosOponente.size < p.limiteZonasMonstro(false)) ||
                            (it.tributosNecessarios > 0 && p.monstrosOponente.count { m -> !m.ehMensagemEspiritualMonstro } >= it.tributosNecessarios)
                        )
                }
                if (idxToon < 0) break
                val res = p.invocarEspecialToon(paraJogador = false, indiceMao = idxToon, emAtaque = true)
                if (!res.sucesso) break
                registrar(res)
            }
        }

        // 6. Flauta de Invocação de Dragões e Egoísta Elegante
        val idxFlauta = p.maoOponente.indexOfFirst { it.codigoEfeito == "MAGIA_FLAUTA_DRAGOES" }
        if (idxFlauta >= 0 && p.temSenhorDosDragoesEmCampo()) {
            val res = p.ativarMagia(paraJogador = false, indiceMao = idxFlauta)
            if (res.sucesso) registrar(res)
        }
        val idxEgoista = p.maoOponente.indexOfFirst { it.codigoEfeito == "MAGIA_EGOISTA_ELEGANTE" }
        if (idxEgoista >= 0) {
            val res = p.ativarMagia(paraJogador = false, indiceMao = idxEgoista)
            if (res.sucesso) registrar(res)
        }

        // 7. Invocação Dupla (ativa se tem 2+ monstros invocáveis ou tributo pronto após 1ª invocação)
        val idxDupla = p.maoOponente.indexOfFirst { it.codigoEfeito == "MAGIA_INVOCACAO_DUPLA" }
        if (idxDupla >= 0 && p.limiteInvocacoesNormaisNoTurno < 2) {
            val invocaveisMao = p.maoOponente.count {
                it.tipo == TipoCartaYugioh.MONSTRO && !it.pertenceAoDeckAdicional && !it.ehRitual && !it.ehToon &&
                    it.codigoEfeito !in setOf("NECROFEAR", "LAVA_GOLEM", "IRMAS_HARPIA") &&
                    it.tributosNecessarios <= 1
            }
            if (invocaveisMao >= 2) {
                val res = p.ativarMagia(paraJogador = false, indiceMao = idxDupla)
                if (res.sucesso) registrar(res)
            }
        }

        // 8. Invocação Normal / Tributo (com postura inteligente Ataque vs Defesa Oculta!)
        var tentativas = 0
        while (!p.invocacaoNormalUsadaNoTurno && tentativas < 2 && !p.dueloEncerrado) {
            tentativas++
            val monstrosMao = p.maoOponente.withIndex().filter {
                it.value.tipo == TipoCartaYugioh.MONSTRO &&
                    !it.value.pertenceAoDeckAdicional &&
                    !it.value.ehRitual &&
                    !it.value.ehToon &&
                    it.value.codigoEfeito !in setOf("LAVA_GOLEM", "NECROFEAR", "IRMAS_HARPIA")
            }
            val tributaveisIa = p.monstrosOponente.filter { !it.ehMensagemEspiritualMonstro }
            val menorAtkTributo = tributaveisIa.minOfOrNull { it.atkAtual } ?: 0
            val jogadorTemArmadilhas = p.zonasMagiaArmadilhaJogador.any { it.oculta || it.carta.tipo == TipoCartaYugioh.ARMADILHA }

            val candidatoTributo = monstrosMao
                .filter { it.value.tributosNecessarios in 1..3 && tributaveisIa.size >= it.value.tributosNecessarios }
                .filter {
                    it.value.ehDeusEgipcio ||
                        (it.value.codigoEfeito == "JINZO" && jogadorTemArmadilhas && it.value.atk >= menorAtkTributo) ||
                        it.value.atk > menorAtkTributo
                }
                .maxByOrNull {
                    when {
                        it.value.ehDeusEgipcio -> 5000
                        it.value.codigoEfeito == "JINZO" && jogadorTemArmadilhas -> 3500
                        else -> it.value.atk
                    }
                }

            val maiorAmeacaJog = p.monstrosJogador.filter { !it.oculto && !it.ehMensagemEspiritualMonstro }.maxOfOrNull { it.atkAtual } ?: 0
            val temControladorNaMao = p.maoOponente.any { it.codigoEfeito == "MAGIA_CONTROLE_KAIBA" } &&
                p.monstrosJogador.any { !it.oculto && it.emAtaque && p.podeSerAlvoDeEfeito(it) && it.defAtual < 1900 }

            val candidatosSemTrib = monstrosMao.filter { it.value.tributosNecessarios == 0 }
            val candidatoSemTributo = if (modoInteligente && maiorAmeacaJog > 0 && !temControladorNaMao) {
                // Se algum nível 4 bate ou empata com a ameaça rival, invoca o mais forte em ATK; senão prioriza alta DEF!
                val atacanteCapaz = candidatosSemTrib.filter { it.value.atk >= maiorAmeacaJog }.maxByOrNull { it.value.atk }
                atacanteCapaz ?: candidatosSemTrib.maxByOrNull { maxOf(it.value.def, it.value.atk) }
            } else {
                candidatosSemTrib.maxByOrNull { it.value.atk }
            }

            val escolha = candidatoTributo ?: if (p.monstrosOponente.size < p.limiteZonasMonstro(false)) candidatoSemTributo else null
            if (escolha == null) break

            val cartaEscolhida = escolha.value
            val atkEfetivo = cartaEscolhida.atk + if (cartaEscolhida.codigoEfeito == "DIABOUND") 600 else 0
            val emAtaque = when {
                cartaEscolhida.ehDeusEgipcio -> true
                maiorAmeacaJog == 0 -> cartaEscolhida.atk >= cartaEscolhida.def || cartaEscolhida.atk >= 1200
                atkEfetivo >= maiorAmeacaJog -> true
                temControladorNaMao && cartaEscolhida.atk >= 1500 -> true
                modoInteligente && cartaEscolhida.def >= cartaEscolhida.atk -> false // Postura defensiva inteligente!
                else -> cartaEscolhida.atk >= cartaEscolhida.def
            }

            val res = p.invocarMonstroNormalOuBaixar(paraJogador = false, indiceMao = escolha.index, emAtaque = emAtaque)
            if (res.sucesso) {
                registrar(res)
            } else break
        }

        // 9. Se invocou Senhor dos Dragões ou Dama Harpia na Invocação Normal, agora tenta Flauta / Egoísta Elegante!
        if (p.maoOponente.any { it.codigoEfeito == "MAGIA_FLAUTA_DRAGOES" } && p.temSenhorDosDragoesEmCampo()) {
            val idxF = p.maoOponente.indexOfFirst { it.codigoEfeito == "MAGIA_FLAUTA_DRAGOES" }
            if (idxF >= 0) {
                val res = p.ativarMagia(paraJogador = false, indiceMao = idxF)
                if (res.sucesso) registrar(res)
            }
        }
        if (p.maoOponente.any { it.codigoEfeito == "MAGIA_EGOISTA_ELEGANTE" }) {
            val idxE = p.maoOponente.indexOfFirst { it.codigoEfeito == "MAGIA_EGOISTA_ELEGANTE" }
            if (idxE >= 0) {
                val res = p.ativarMagia(paraJogador = false, indiceMao = idxE)
                if (res.sucesso) registrar(res)
            }
        }
    }

    private fun executarMagiasSuportePosInvocacao(
        p: PartidaYugiohLuna,
        modoInteligente: Boolean,
        registrar: (ResultadoAcaoYugioh) -> Unit
    ) {
        // Renascimento do Monstro (agora após destruir ameaças fortes para roubar o monstro mais forte de qualquer GY!)
        val idxReborn = p.maoOponente.indexOfFirst { it.codigoEfeito == "MAGIA_RENASCIMENTO" }
        if (idxReborn >= 0 && p.monstrosOponente.size < p.limiteZonasMonstro(false)) {
            val res = p.ativarMagia(paraJogador = false, indiceMao = idxReborn)
            if (res.sucesso) registrar(res)
        }

        // Poção Suprema (cura quando LP <= 3000)
        val idxCura = p.maoOponente.indexOfFirst { it.codigoEfeito == "MAGIA_CURA" }
        if (idxCura >= 0 && p.lpOponente <= 3000) {
            val res = p.ativarMagia(paraJogador = false, indiceMao = idxCura)
            if (res.sucesso) registrar(res)
        }

        // Espadas da Luz Reveladora: só ativa se jogador tem monstros mais fortes (ou ocultos) e IA ainda não tem Espadas ativas
        val idxEspadas = p.maoOponente.indexOfFirst { it.codigoEfeito == "MAGIA_ESPADAS" }
        if (idxEspadas >= 0 && p.obterTurnosEspadasAtivas(doJogador = false) == 0 &&
            p.zonasMagiaArmadilhaOponente.size < PartidaYugiohLuna.MAX_ZONAS_MAGIA_ARMADILHA
        ) {
            val maiorJog = calcularMaiorPoderJogador(p)
            val maiorIa = p.monstrosOponente.filter { !it.ehMensagemEspiritualMonstro }.maxOfOrNull { it.atkAtual } ?: 0
            if (p.monstrosJogador.any { !it.ehMensagemEspiritualMonstro } && (!modoInteligente || maiorJog > maiorIa || p.lpOponente <= 2000)) {
                val res = p.ativarMagia(paraJogador = false, indiceMao = idxEspadas)
                if (res.sucesso) registrar(res)
            }
        }
    }

    private fun executarEfeitosIgnicaoIa(
        p: PartidaYugiohLuna,
        modoInteligente: Boolean,
        registrar: (ResultadoAcaoYugioh) -> Unit
    ) {
        // 1. Chama Fênix de Rá (se LP > 1500 e jogador tem ameaça)
        if (p.monstrosOponente.any { !it.oculto && it.cartaBase.codigoEfeito == "DRAGAO_RA" } && p.lpOponente > 1500) {
            val alvos = p.monstrosJogador.filter { p.podeSerAlvoDeEfeito(it) }
            if (alvos.isNotEmpty()) {
                val idxAlvo = alvos.indices.maxByOrNull { alvos[it].atkAtual } ?: 0
                val res = p.usarEfeitoRaDestruir(paraJogador = false, indiceAlvo = idxAlvo)
                if (res.sucesso) registrar(res)
            }
        }

        // 2. Dragão Revólver (mira no monstro mais forte do jogador!)
        if (p.monstrosOponente.any { !it.oculto && it.cartaBase.codigoEfeito == "REVOLVER_DRAGON" }) {
            val alvos = p.monstrosJogador.filter { p.podeSerAlvoDeEfeito(it) }
            if (alvos.isNotEmpty()) {
                val idxAlvo = alvos.indices.maxByOrNull { alvos[it].atkAtual } ?: 0
                val res = p.usarEfeitoDragaoRevolver(paraJogador = false, indiceAlvo = idxAlvo)
                if (res.sucesso) registrar(res)
            }
        }

        // 3. Herói Elemental Trovão Gigante
        val trovao = p.monstrosOponente.firstOrNull { !it.oculto && !it.usouEfeitoNesteTurno && it.cartaBase.codigoEfeito == "TROVAO_GIGANTE" }
        if (trovao != null && p.maoOponente.isNotEmpty()) {
            val alvos = p.monstrosJogador.filter { !it.oculto && p.podeSerAlvoDeEfeito(it) && it.cartaBase.atk < trovao.atkAtual }
            if (alvos.isNotEmpty()) {
                val idxAlvo = alvos.indices.maxByOrNull { alvos[it].atkAtual } ?: 0
                val res = p.usarEfeitoTrovaoGigante(paraJogador = false, indiceAlvo = idxAlvo)
                if (res.sucesso) registrar(res)
            }
        }

        // 4. Diabound Kernel (usa efeito de reduzir ATK + banir se rival é mais forte que Diabound+600 e IA tem outro atacante!)
        val diabound = p.monstrosOponente.firstOrNull { !it.oculto && !it.usouEfeitoNesteTurno && it.cartaBase.codigoEfeito == "DIABOUND" }
        if (diabound != null && p.monstrosOponente.count { !it.ehMensagemEspiritualMonstro } >= 2) {
            val alvos = p.monstrosJogador.filter { !it.oculto && p.podeSerAlvoDeEfeito(it) }
            val idxForte = alvos.indices.maxByOrNull { alvos[it].atkAtual }
            if (idxForte != null && alvos[idxForte].atkAtual > diabound.atkAtual + 600) {
                val res = p.usarEfeitoDiaboundKernel(paraJogador = false, indiceAlvo = idxForte)
                if (res.sucesso) registrar(res)
            }
        }

        // 5. Mago do Tempo: só arrisca se estiver perdendo claramente no campo!
        if (p.monstrosOponente.any { !it.oculto && !it.usouEfeitoNesteTurno && it.cartaBase.codigoEfeito == "MAGO_TEMPO" }) {
            val maiorJog = calcularMaiorPoderJogador(p)
            val maiorIa = p.monstrosOponente.filter { !it.ehMensagemEspiritualMonstro }.maxOfOrNull { it.atkAtual } ?: 0
            val qtdJog = p.monstrosJogador.count { !it.ehMensagemEspiritualMonstro }
            val qtdIa = p.monstrosOponente.count { !it.ehMensagemEspiritualMonstro }
            if (qtdJog > 0 && (!modoInteligente || maiorJog > maiorIa || qtdJog > qtdIa)) {
                val res = p.usarEfeitoMagoDoTempo(paraJogador = false)
                if (res.sucesso) registrar(res)
            }
        }

        // 6. Vírus Esmagador de Cartas (se baixado em turno anterior, tem tributo Trevas <= 1000 e jogador tem ameaça >= 1500)
        if (p.zonasMagiaArmadilhaOponente.any { it.oculta && it.carta.codigoEfeito == "ARM_VIRUS_KAIBA" && it.turnoColocada < p.turnoNumero } &&
            p.monstrosJogador.any { !it.ehMensagemEspiritualMonstro && !it.oculto && it.atkAtual >= 1500 }
        ) {
            val res = p.ativarVirusEsmagadorDeCartas(paraJogador = false)
            if (res.sucesso) registrar(res)
        }
    }

    private fun executarControladorDeInimigosInteligente(
        p: PartidaYugiohLuna,
        registrar: (ResultadoAcaoYugioh) -> Unit
    ) {
        val idxCtrl = p.maoOponente.indexOfFirst { it.codigoEfeito == "MAGIA_CONTROLE_KAIBA" }
        if (idxCtrl < 0) return
        val maiorAtkIa = p.monstrosOponente
            .filter { !it.ehMensagemEspiritualMonstro && it.emAtaque && !it.bloqueadoAtacarNesteTurno }
            .maxOfOrNull { it.atkAtual } ?: 0
        if (maiorAtkIa <= 0) return

        val alvosValidos = p.monstrosJogador.filter { !it.oculto && p.podeSerAlvoDeEfeito(it) }
        // Procura um monstro em Ataque que a IA NÃO consegue destruir em ATK, mas CONSEGUE destruir virando para DEF!
        val idxMelhor = alvosValidos.indexOfFirst {
            it.emAtaque && it.atkAtual >= maiorAtkIa && it.defAtual < maiorAtkIa
        }
        if (idxMelhor >= 0) {
            val res = p.ativarMagia(paraJogador = false, indiceMao = idxCtrl, indiceAlvo = idxMelhor)
            if (res.sucesso) registrar(res)
        }
    }

    private fun executarAjustePosicoesEArmadilhas(
        p: PartidaYugiohLuna,
        modoInteligente: Boolean,
        registrar: (ResultadoAcaoYugioh) -> Unit
    ) {
        // 1. Muda defensores para Ataque se superarem a ameaça rival (ou campo rival vazio)
        val maiorAmeacaJog = p.monstrosJogador.filter { !it.oculto && !it.ehMensagemEspiritualMonstro }.maxOfOrNull { it.atkAtual } ?: 0
        for (mDef in p.monstrosOponente.filter { !it.ehMensagemEspiritualMonstro && !it.emAtaque && !it.invocadoNesteTurno && !it.mudouPosicaoNesteTurno }.toList()) {
            val atkPotencial = mDef.atkAtual + if (mDef.cartaBase.codigoEfeito == "DIABOUND") 600 else 0
            if (atkPotencial > maiorAmeacaJog && atkPotencial >= 1200) {
                val res = p.mudarPosicaoMonstro(paraJogador = false, monstro = mDef)
                if (res.sucesso) registrar(res)
            }
        }

        // 2. Limiter Removal (apenas APÓS invocar Máquinas e se pode atacar neste turno!)
        val idxLim = p.maoOponente.indexOfFirst { it.codigoEfeito == "MAGIA_LIMITER_REMOVAL" }
        if (idxLim >= 0 && p.obterTurnosEspadasAtivas(doJogador = true) == 0 && p.turnoNumero > 1) {
            val maquinasAtk = p.monstrosOponente.filter {
                !it.oculto && !it.ehMensagemEspiritualMonstro && it.emAtaque && !it.bloqueadoAtacarNesteTurno &&
                    it.cartaBase.tipoMonstro == TipoMonstroYugioh.MAQUINA
            }
            if (maquinasAtk.isNotEmpty()) {
                val danoDobrado = maquinasAtk.sumOf { it.atkAtual * 2 }
                val maiorJog = calcularMaiorPoderJogador(p)
                if (!modoInteligente || danoDobrado >= p.lpJogador || maquinasAtk.any { it.atkAtual <= maiorJog && it.atkAtual * 2 > maiorJog }) {
                    val res = p.ativarMagia(paraJogador = false, indiceMao = idxLim)
                    if (res.sucesso) registrar(res)
                }
            }
        }

        // 3. Baixa Armadilhas (até 2 por turno se houver zona livre, priorizando Tabuleiro do Destino, Força Espelho e Cilindro)
        var armBaixadas = 0
        while (armBaixadas < 2 && p.zonasMagiaArmadilhaOponente.size < PartidaYugiohLuna.MAX_ZONAS_MAGIA_ARMADILHA) {
            val prioridade = listOf("ARM_DESTINO_BAKURA", "ARM_FORCA_ESPELHO", "ARM_CILINDRO", "ARM_BURACO", "ARM_PAREDE", "ARM_MASCARA_FRAQUEZA", "ARM_VIRUS_KAIBA")
            val idxArm = prioridade.firstNotNullOfOrNull { cod ->
                p.maoOponente.indexOfFirst { it.tipo == TipoCartaYugioh.ARMADILHA && it.codigoEfeito == cod }.takeIf { it >= 0 }
            } ?: p.maoOponente.indexOfFirst { it.tipo == TipoCartaYugioh.ARMADILHA }
            if (idxArm < 0) break
            val res = p.baixarArmadilha(paraJogador = false, indiceMao = idxArm)
            if (!res.sucesso) break
            registrar(res)
            armBaixadas++
        }
    }

    private fun executarBurnInteligente(
        p: PartidaYugiohLuna,
        apenasLetal: Boolean,
        registrar: (ResultadoAcaoYugioh) -> Unit
    ) {
        var guard = 0
        while (guard < 4 && !p.dueloEncerrado) {
            guard++
            val idxBurn = p.maoOponente.indexOfFirst { m ->
                when (m.codigoEfeito) {
                    "MAGIA_BOLA_FOGO_INFERNAL" -> p.monstrosOponente.any { !it.oculto && it.cartaBase.id == 8 } &&
                        (!apenasLetal || p.lpJogador <= 2400)
                    "MAGIA_PESADELO_MARIK" -> !apenasLetal || p.lpJogador <= 800
                    "MAGIA_HINOTAMA" -> !apenasLetal || p.lpJogador <= 500
                    else -> false
                }
            }
            if (idxBurn < 0) break
            val res = p.ativarMagia(paraJogador = false, indiceMao = idxBurn)
            if (!res.sucesso) break
            registrar(res)
        }
    }

    private fun calcularAtkEfetivoCombateIa(
        p: PartidaYugiohLuna,
        atacante: MonstroEmCampoYugioh,
        defensor: MonstroEmCampoYugioh?
    ): Int {
        var atk = atacante.atkAtual
        if (!atacante.oculto && atacante.cartaBase.codigoEfeito == "DIABOUND") {
            atk += 600
        }
        if (defensor != null &&
            atacante.cartaBase.ehHeroiElemental &&
            p.magiaCampoOponente?.codigoEfeito == "MAGIA_SKYSCRAPER" &&
            defensor.emAtaque &&
            atk < defensor.atkAtual
        ) {
            atk += 1000
        }
        return atk
    }

    private fun executarFaseDeBatalhaInteligente(
        p: PartidaYugiohLuna,
        etapas: MutableList<EtapaAcaoIa>
    ) {
        if (p.turnoNumero <= 1 || p.dueloEncerrado) return
        if (p.obterTurnosEspadasAtivas(doJogador = true) > 0) {
            etapas.add(
                EtapaAcaoIa(
                    mensagem = "Suas Espadas da Luz Reveladora impediram ${p.nomeOponente} de atacar neste turno!",
                    somPositivo = true
                )
            )
            return
        }

        // Ordena atacantes do menor ATK para o maior ATK (para limpar defensores fracos primeiro e deixar o maior para ataque direto!)
        val atacantesIa = p.monstrosOponente
            .filter { !it.ehMensagemEspiritualMonstro && it.emAtaque && !it.jaAtacouNesteTurno && !it.bloqueadoAtacarNesteTurno }
            .sortedBy { it.atkAtual }
            .toList()

        for (mIa in atacantesIa) {
            if (!p.monstrosOponente.contains(mIa) || p.dueloEncerrado) break
            if (mIa.cartaBase.ehToon && (mIa.invocadoNesteTurno || p.lpOponente < 500)) continue

            val defensoresJog = p.monstrosJogador.filter { !it.ehMensagemEspiritualMonstro }
            if (defensoresJog.isEmpty() && mIa.cartaBase.codigoEfeito == "BUSTER_DESTRUIDOR_DRAGOES") continue

            val podeToonDireto = mIa.cartaBase.ehToon &&
                p.temMundoToonAtivo(doJogador = false) &&
                defensoresJog.none { !it.oculto && it.cartaBase.ehToon }

            val alvoEscolhido: MonstroEmCampoYugioh? = if (defensoresJog.isEmpty() || podeToonDireto) {
                null
            } else {
                val ehPerfurante = mIa.cartaBase.codigoEfeito in setOf("CYBER_END_DRAGON", "BUSTER_DESTRUIDOR_DRAGOES", "CAOS_MAXIMO", "ANCIENT_GEAR_GOLEM")
                val emAtaqueVencivel = defensoresJog
                    .filter { it.emAtaque && calcularAtkEfetivoCombateIa(p, mIa, it) > it.atkAtual }
                    .maxByOrNull { it.atkAtual }
                val emDefesaVencivel = defensoresJog
                    .filter { !it.emAtaque && ((!it.oculto && calcularAtkEfetivoCombateIa(p, mIa, it) > it.defAtual) || it.oculto) }
                    .minByOrNull { if (it.oculto) 1500 else it.defAtual }

                if (ehPerfurante && emDefesaVencivel != null && !emDefesaVencivel.oculto &&
                    (emAtaqueVencivel == null || (mIa.atkAtual - emDefesaVencivel.defAtual) > (mIa.atkAtual - emAtaqueVencivel.atkAtual))
                ) {
                    emDefesaVencivel
                } else {
                    emAtaqueVencivel ?: emDefesaVencivel
                }
            }

            if (defensoresJog.isNotEmpty() && !podeToonDireto && alvoEscolhido == null) {
                continue
            }

            val resBatalha = p.resolverAtaqueOponente(mIa, alvo = alvoEscolhido, ataqueDiretoToon = podeToonDireto)
            if (resBatalha.sucesso && resBatalha.mensagem.isNotBlank()) {
                etapas.add(
                    EtapaAcaoIa(
                        mensagem = resBatalha.mensagem,
                        somPositivo = resBatalha.somPositivo,
                        somNegativo = resBatalha.somNegativo,
                        somBatalha = true
                    )
                )
            }
        }
    }
}
