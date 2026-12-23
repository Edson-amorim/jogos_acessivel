package com.edson.dominoacessivel

import com.edson.dominoacessivel.PartidaYugiohLuna.Companion.MAX_ZONAS_MAGIA_ARMADILHA
import com.edson.dominoacessivel.PartidaYugiohLuna.Companion.MAX_ZONAS_MONSTRO
import kotlin.random.Random

/**
 * Ativação unificada de todas as Cartas de Magia seguindo as regras oficiais.
 */
fun PartidaYugiohLuna.ativarMagia(paraJogador: Boolean, indiceMao: Int, indiceAlvo: Int = 0): ResultadoAcaoYugioh {
    if (dueloEncerrado) return ResultadoAcaoYugioh(false, "O duelo já foi encerrado.")
    if (paraJogador != vezDoJogador) return ResultadoAcaoYugioh(false, "Aguarde o seu turno.")
    if (faseAtual != FaseTurnoYugioh.FASE_PRINCIPAL) {
        return ResultadoAcaoYugioh(false, "Regra oficial: Cartas de Magia só podem ser ativadas na Fase Principal.")
    }

    val mao = if (paraJogador) maoJogador else maoOponente
    val campoProprio = if (paraJogador) monstrosJogador else monstrosOponente
    val campoRival = if (paraJogador) monstrosOponente else monstrosJogador
    val zonasProprias = if (paraJogador) zonasMagiaArmadilhaJogador else zonasMagiaArmadilhaOponente
    val cemiterioProprio = if (paraJogador) cemiterioJogador else cemiterioOponente
    val nomeRival = if (paraJogador) nomeOponente else nomeJogador

    if (indiceMao !in mao.indices) return ResultadoAcaoYugioh(false, "Carta inválida na mão.")
    val carta = mao[indiceMao]
    if (carta.tipo != TipoCartaYugioh.MAGIA) return ResultadoAcaoYugioh(false, "${carta.nome} não é uma Carta de Magia.")
    if (carta.ehMensagemEspiritual) {
        return ResultadoAcaoYugioh(
            false,
            "Regra oficial: ${carta.nome} não pode ser ativada nem baixada manualmente da mão. Ela só entra em campo pelo efeito de Tabuleiro do Destino."
        )
    }

    if (carta.codigoEfeito == "MAGIA_POLIMERIZACAO") {
        val fusoes = obterFusoesPossiveis(paraJogador)
        if (fusoes.isEmpty()) {
            return ResultadoAcaoYugioh(false, "Polimerização não pode ser ativada pois faltam os monstros materiais exatos ou a Fusão no Deck Adicional.")
        }
        return executarFusao(paraJogador, fusoes.first(), emAtaque = true)
    }

    // Pré-condições antes de gastar a carta
    when (carta.codigoEfeito) {
        "MAGIA_BURACO_NEGRO" -> if (monstrosJogador.isEmpty() && monstrosOponente.isEmpty()) {
            return ResultadoAcaoYugioh(false, "Não há monstros no campo para destruir com Buraco Negro.")
        }
        "MAGIA_RAIGEKI" -> if (campoRival.isEmpty()) {
            return ResultadoAcaoYugioh(false, "$nomeRival não controla monstros para destruir com Raigeki.")
        }
        "MAGIA_RENASCIMENTO" -> {
            if (campoProprio.size >= MAX_ZONAS_MONSTRO) {
                return ResultadoAcaoYugioh(false, "Campo cheio! Você precisa de pelo menos 1 Zona de Monstro livre para ativar Renascimento do Monstro.")
            }
            val temAlvo = cemiterioJogador.any { podeSerRevividoPorRenascimento(it, true) } ||
                cemiterioOponente.any { podeSerRevividoPorRenascimento(it, false) }
            if (!temAlvo) {
                return ResultadoAcaoYugioh(false, "Não há monstros elegíveis nos cemitérios para reviver com Renascimento do Monstro.")
            }
        }
        "MAGIA_ESPADAS" -> if (zonasProprias.size >= MAX_ZONAS_MAGIA_ARMADILHA) {
            return ResultadoAcaoYugioh(false, "Suas $MAX_ZONAS_MAGIA_ARMADILHA Zonas de Magia e Armadilha estão ocupadas! Libere espaço para ativar Espadas da Luz Reveladora.")
        }
        "MAGIA_LIMITER_REMOVAL" -> if (campoProprio.none { !it.oculto && it.cartaBase.tipoMonstro == TipoMonstroYugioh.MAQUINA }) {
            return ResultadoAcaoYugioh(false, "Regra oficial: Limiter Removal exige pelo menos 1 monstro do tipo Máquina face para cima no seu campo.")
        }
        "MAGIA_CONTROLE_KAIBA" -> {
            val alvosValidos = campoRival.filter { !it.oculto && podeSerAlvoDeEfeito(it) }
            if (alvosValidos.isEmpty()) {
                return ResultadoAcaoYugioh(false, "Regra oficial: Controlador de Inimigos exige 1 monstro face para cima de $nomeRival que possa ser escolhido como alvo.")
            }
        }
        "MAGIA_MUNDO_TOON" -> {
            if (zonasProprias.size >= MAX_ZONAS_MAGIA_ARMADILHA) {
                return ResultadoAcaoYugioh(false, "Suas Zonas de Magia e Armadilha estão cheias para ativar Mundo Toon.")
            }
            val lpAtual = if (paraJogador) lpJogador else lpOponente
            if (lpAtual <= 1000) {
                return ResultadoAcaoYugioh(false, "Regra oficial: Mundo Toon exige pagar 1000 LP para ativar e seus LP são insuficientes ($lpAtual LP).")
            }
        }
        "MAGIA_MST" -> {
            if (contarAlvosBackrow(doJogador = !paraJogador) <= 0) {
                return ResultadoAcaoYugioh(false, "$nomeRival não controla nenhuma carta de Magia ou Armadilha para destruir com Tufão Espacial Místico.")
            }
        }
        "MAGIA_ESPANADOR_HARPIA" -> {
            if (contarAlvosBackrow(doJogador = !paraJogador) <= 0) {
                return ResultadoAcaoYugioh(false, "$nomeRival não controla nenhuma carta de Magia ou Armadilha para destruir com Espanador de Penas da Harpia.")
            }
        }
        "MAGIA_REMOVER_ARMADILHA" -> {
            val zonasRival = if (paraJogador) zonasMagiaArmadilhaOponente else zonasMagiaArmadilhaJogador
            if (zonasRival.none { !it.oculta && it.carta.tipo == TipoCartaYugioh.ARMADILHA }) {
                return ResultadoAcaoYugioh(false, "Regra oficial: Remover Armadilha exige 1 carta de Armadilha face para cima no campo de $nomeRival (como Tabuleiro do Destino ou Parede de Espelhos).")
            }
        }
        "MAGIA_FLAUTA_DRAGOES" -> {
            if (!temSenhorDosDragoesEmCampo()) {
                return ResultadoAcaoYugioh(false, "Regra oficial: Flauta de Invocação de Dragões exige Senhor dos Dragões face para cima no campo.")
            }
            if (campoProprio.size >= limiteZonasMonstro(paraJogador)) {
                return ResultadoAcaoYugioh(false, "Não há Zona de Monstro livre para usar Flauta de Invocação de Dragões.")
            }
            if (mao.none { it.tipo == TipoCartaYugioh.MONSTRO && it.tipoMonstro == TipoMonstroYugioh.DRAGAO && !it.ehToon }) {
                return ResultadoAcaoYugioh(false, "Você não tem nenhum monstro do tipo Dragão elegível na mão para invocar com a Flauta.")
            }
        }
        "MAGIA_EGOISTA_ELEGANTE" -> {
            val temDamaHarpia = monstrosJogador.any { !it.oculto && it.cartaBase.id == 17 } ||
                monstrosOponente.any { !it.oculto && it.cartaBase.id == 17 }
            if (!temDamaHarpia) {
                return ResultadoAcaoYugioh(false, "Regra oficial: Egoísta Elegante exige uma Dama Harpia face para cima em campo.")
            }
            if (campoProprio.size >= limiteZonasMonstro(paraJogador)) {
                return ResultadoAcaoYugioh(false, "Não há Zona de Monstro livre para Invocar Especialmente com Egoísta Elegante.")
            }
            val deckProprio = if (paraJogador) deckJogador else deckOponente
            val temAlvo = mao.any { it.id in setOf(17, 18) } || deckProprio.any { it.id in setOf(17, 18) }
            if (!temAlvo) {
                return ResultadoAcaoYugioh(false, "Não há Dama Harpia nem Irmãs de Harpia na sua mão ou no seu Deck.")
            }
        }
        "MAGIA_INDICE_TOON" -> {
            val deckProprio = if (paraJogador) deckJogador else deckOponente
            if (deckProprio.none { it.id == 32 || it.ehToon || it.codigoEfeito == "MAGIA_INDICE_TOON" }) {
                return ResultadoAcaoYugioh(false, "Não há nenhuma carta Toon restante no seu Deck.")
            }
        }
        "MAGIA_INVOCACAO_DUPLA" -> {
            if (limiteInvocacoesNormaisNoTurno >= 2) {
                return ResultadoAcaoYugioh(false, "Você já ativou Invocação Dupla neste turno.")
            }
        }
        "MAGIA_RITUAL_LUSTRO_NEGRO" -> {
            val blsIdx = mao.indexOfFirst { it.id == 90 }
            if (blsIdx < 0) {
                return ResultadoAcaoYugioh(false, "Regra oficial: Ritual do Lustro Negro exige Soldado do Lustro Negro na sua mão.")
            }
            val monstrosMaoDisponiveis = mao.withIndex().filter { it.index != blsIdx && it.value.tipo == TipoCartaYugioh.MONSTRO }
            val monstrosCampoDisponiveis = campoProprio.filter { !it.ehMensagemEspiritualMonstro }
            val somaNiveis = monstrosMaoDisponiveis.sumOf { it.value.nivel } + monstrosCampoDisponiveis.sumOf { it.cartaBase.nivel }
            if (somaNiveis < 8) {
                return ResultadoAcaoYugioh(false, "Regra oficial: Ritual do Lustro Negro exige tributar monstros da mão ou campo com soma de níveis 8 ou mais (disponível: $somaNiveis).")
            }
            if (campoProprio.size >= limiteZonasMonstro(paraJogador) && monstrosCampoDisponiveis.isEmpty()) {
                return ResultadoAcaoYugioh(false, "Não há Zona de Monstro livre para concluir a Invocação-Ritual.")
            }
        }
        "MAGIA_ESPELHO_DRAGAO" -> {
            if (obterFusoesEspelhoDoDragaoPossiveis(paraJogador).isEmpty()) {
                return ResultadoAcaoYugioh(false, "Espelho do Dragão exige materiais no seu campo ou Cemitério para Invocar por Fusão 1 Monstro de Fusão do tipo Dragão do Deck Adicional.")
            }
        }
        "MAGIA_DESFAZER_MAGIA" -> {
            if (contarAlvosBackrow(doJogador = !paraJogador) <= 0) {
                return ResultadoAcaoYugioh(false, "$nomeRival não controla nenhuma carta de Magia ou Armadilha para mirar com Desfazer Magia.")
            }
        }
        "MAGIA_MIL_FACAS" -> {
            if (campoProprio.none { !it.oculto && it.cartaBase.id == 1 }) {
                return ResultadoAcaoYugioh(false, "Regra oficial: Mil Facas exige controlar Mago Negro face para cima no seu campo.")
            }
            if (campoRival.none { podeSerAlvoDeEfeito(it) }) {
                return ResultadoAcaoYugioh(false, "$nomeRival não controla nenhum monstro elegível como alvo para Mil Facas.")
            }
        }
        "MAGIA_EXPLOSAO_BRANCA" -> {
            if (campoProprio.none { !it.oculto && it.cartaBase.id == 13 }) {
                return ResultadoAcaoYugioh(false, "Regra oficial: Explosão Branca de Destruição exige controlar Dragão Branco de Olhos Azuis face para cima no seu campo.")
            }
            if (campoRival.none { !it.ehMensagemEspiritualMonstro }) {
                return ResultadoAcaoYugioh(false, "$nomeRival não controla monstros para destruir com Explosão Branca de Destruição.")
            }
        }
        "MAGIA_BOLA_FOGO_INFERNAL" -> {
            if (campoProprio.none { !it.oculto && it.cartaBase.id == 8 }) {
                return ResultadoAcaoYugioh(false, "Regra oficial: Bola de Fogo Infernal exige controlar Dragão Negro de Olhos Vermelhos face para cima no seu campo.")
            }
        }
    }

    // Remove da mão; cartas contínuas e de campo ficam em campo, normais vão ao cemitério
    mao.removeAt(indiceMao)
    ajustarSelecaoMao(paraJogador)
    val ficaEmCampo = carta.subtipoBackrow == SubtipoMagiaArmadilhaYugioh.CONTINUA || carta.subtipoBackrow == SubtipoMagiaArmadilhaYugioh.CAMPO
    if (!ficaEmCampo) {
        cemiterioProprio.add(carta)
    }

    val msg = when (carta.codigoEfeito) {
        "MAGIA_BURACO_NEGRO" -> {
            aplicarBuracoNegro(ativadoPeloJogador = paraJogador)
            "Magia Buraco Negro ativada! Todos os monstros de ambos os lados foram destruídos!"
        }
        "MAGIA_RAIGEKI" -> {
            val destruidos = aplicarRaigekiTodos(contraOponente = paraJogador)
            val nomes = destruidos.joinToString(", ") { it.cartaBase.nome }
            "Magia Raigeki ativada! Todos os monstros de $nomeRival foram destruídos: $nomes!"
        }
        "MAGIA_RENASCIMENTO" -> {
            val revivido = aplicarRenascimentoDoMonstro(paraJogador = paraJogador, emAtaque = true)
            if (revivido != null) {
                val txtSlifer = verificarEfeitoSliferOponenteNaInvocacao(revivido, paraJogador)
                val avisoDeus = if (revivido.destruirNaEndPhase) " Por ser um Deus Egípcio Invocado Especialmente, ele irá ao cemitério na Fase Final." else ""
                "Renascimento do Monstro ativado! ${revivido.cartaBase.nome} foi Invocado Especialmente em Ataque (${revivido.atkAtual} ATK)!$avisoDeus$txtSlifer"
            } else {
                "Renascimento do Monstro não encontrou alvos elegíveis."
            }
        }
        "MAGIA_POTE" -> {
            val c1 = comprarCarta(paraJogador)
            val c2 = if (!dueloEncerrado) comprarCarta(paraJogador) else null
            if (paraJogador) {
                val nomes = listOfNotNull(c1?.nome, c2?.nome).joinToString(" e ")
                "Pote da Ganância ativado! Você comprou 2 cartas: $nomes."
            } else {
                "$nomeOponente ativou Pote da Ganância e comprou 2 cartas!"
            }
        }
        "MAGIA_ESPADAS" -> {
            val revelados = aplicarEspadasDaLuz(doJogador = paraJogador, cartaEspadas = carta)
            val revTxt = if (revelados.isNotEmpty()) " Monstro(s) oculto(s) revelado(s): ${revelados.joinToString(", ")}!" else ""
            "Espadas da Luz Reveladora ativadas!$revTxt $nomeRival não poderá atacar por 3 turnos!"
        }
        "MAGIA_HINOTAMA" -> {
            if (paraJogador) {
                lpOponente = (lpOponente - 500).coerceAtLeast(0)
                "Hinotama ativada! Causou 500 de dano direto a $nomeOponente (LP: $lpOponente)."
            } else {
                lpJogador = (lpJogador - 500).coerceAtLeast(0)
                "$nomeOponente ativou Hinotama causando 500 de dano direto a você (Seus LP: $lpJogador)."
            }
        }
        "MAGIA_CURA" -> {
            if (paraJogador) {
                lpJogador += 1000
                "Poção Suprema ativada! Você recuperou 1000 Pontos de Vida (Seus LP: $lpJogador)."
            } else {
                lpOponente += 1000
                "$nomeOponente ativou Poção Suprema e recuperou 1000 Pontos de Vida (LP: $lpOponente)."
            }
        }
        "MAGIA_LIMITER_REMOVAL" -> {
            val maquinas = campoProprio.filter { !it.oculto && it.cartaBase.tipoMonstro == TipoMonstroYugioh.MAQUINA }
            maquinas.forEach {
                it.bonusTemporarioAtkFimTurno += it.atkAtual
                it.destruirNaEndPhase = true
            }
            recalcularEfeitosContinuos()
            val nomes = maquinas.joinToString(", ") { "${it.cartaBase.nome} (${it.atkAtual} ATK)" }
            "Limiter Removal ativado! O Ataque de todas as suas Máquinas foi dobrado até a Fase Final: $nomes. Elas serão destruídas ao final do turno!"
        }
        "MAGIA_CONTROLE_KAIBA" -> {
            val alvosValidos = campoRival.filter { !it.oculto && podeSerAlvoDeEfeito(it) }
            val alvo = alvosValidos.getOrNull(indiceAlvo.coerceIn(0, alvosValidos.lastIndex)) ?: alvosValidos.first()
            alvo.emAtaque = !alvo.emAtaque
            val novaPos = if (alvo.emAtaque) "Posição de Ataque (${alvo.atkAtual} ATK)" else "Posição de Defesa face para cima (${alvo.defAtual} DEF)"
            "Controlador de Inimigos ativado! ${alvo.cartaBase.nome} de $nomeRival mudou para $novaPos!"
        }
        "MAGIA_MUNDO_TOON" -> {
            if (paraJogador) lpJogador -= 1000 else lpOponente -= 1000
            zonasProprias.add(CartaBackrowEmCampoYugioh(carta = carta, oculta = false, turnoColocada = turnoNumero))
            val lpRest = if (paraJogador) lpJogador else lpOponente
            "Mundo Toon ativado pagando 1000 LP (LP restantes: $lpRest)! Seus monstros Toon agora podem atacar diretamente se o oponente não controlar monstros Toon!"
        }
        "MAGIA_PESADELO_MARIK" -> {
            if (paraJogador) {
                lpOponente = (lpOponente - 800).coerceAtLeast(0)
                "Pesadelo de Marik ativado! Causou 800 de dano direto a $nomeOponente (LP: $lpOponente)."
            } else {
                lpJogador = (lpJogador - 800).coerceAtLeast(0)
                "$nomeOponente ativou Pesadelo de Marik causando 800 de dano direto a você (Seus LP: $lpJogador)."
            }
        }
        "MAGIA_SKYSCRAPER" -> {
            if (paraJogador) {
                magiaCampoJogador?.let { cemiterioJogador.add(it) }
                magiaCampoJogador = carta
            } else {
                magiaCampoOponente?.let { cemiterioOponente.add(it) }
                magiaCampoOponente = carta
            }
            "Magia de Campo Arranha-Céu ativada! Quando um Herói Elemental atacar um monstro com ATK maior, ganhará 1000 de ATK durante o cálculo de dano!"
        }
        "MAGIA_MST" -> {
            val totalAlvos = contarAlvosBackrow(doJogador = !paraJogador)
            val idxAlvoSeguro = indiceAlvo.coerceIn(0, (totalAlvos - 1).coerceAtLeast(0))
            val relato = destruirCartaBackrow(doJogador = !paraJogador, indiceUnificado = idxAlvoSeguro)
                ?: "Nenhuma carta de Magia ou Armadilha destruída."
            "Tufão Espacial Místico ativado! $relato"
        }
        "MAGIA_ESPANADOR_HARPIA" -> {
            val relatos = destruirTodasBackrows(doJogador = !paraJogador)
            "Espanador de Penas da Harpia ativado! Todas as Magias e Armadilhas de $nomeRival foram destruídas! ${relatos.joinToString(" ")}"
        }
        "MAGIA_REMOVER_ARMADILHA" -> {
            val zonasRival = if (paraJogador) zonasMagiaArmadilhaOponente else zonasMagiaArmadilhaJogador
            val indicesElegiveis = zonasRival.mapIndexedNotNull { idx, z ->
                if (!z.oculta && z.carta.tipo == TipoCartaYugioh.ARMADILHA) idx else null
            }
            val idxEscolhido = if (indiceAlvo in indicesElegiveis) indiceAlvo else indicesElegiveis.first()
            val relato = destruirCartaBackrow(doJogador = !paraJogador, indiceUnificado = idxEscolhido)
                ?: "Nenhuma Armadilha destruída."
            "Remover Armadilha ativada! $relato"
        }
        "MAGIA_SANTUARIO_NEGRO" -> {
            if (paraJogador) {
                magiaCampoJogador?.let { cemiterioJogador.add(it) }
                magiaCampoJogador = carta
            } else {
                magiaCampoOponente?.let { cemiterioOponente.add(it) }
                magiaCampoOponente = carta
            }
            "Magia de Campo Santuário Negro ativada! Mensagens Espirituais podem entrar nas Zonas de Monstro, e ataques rivais enfrentam a moeda do Santuário Negro!"
        }
        "MAGIA_CAMPO_HARPIAS" -> {
            if (paraJogador) {
                magiaCampoJogador?.let { cemiterioJogador.add(it) }
                magiaCampoJogador = carta
            } else {
                magiaCampoOponente?.let { cemiterioOponente.add(it) }
                magiaCampoOponente = carta
            }
            "Magia de Campo Campo de Caça das Harpias ativada! Bestas Aladas ganham +200 ATK e +200 DEF, e invocar Dama Harpia ou Irmãs de Harpia destrói 1 Magia ou Armadilha do oponente!"
        }
        "MAGIA_FLAUTA_DRAGOES" -> {
            val limZonas = limiteZonasMonstro(paraJogador)
            val dragoesMao = mao.filter { it.tipo == TipoCartaYugioh.MONSTRO && it.tipoMonstro == TipoMonstroYugioh.DRAGAO && !it.ehToon }
                .sortedByDescending { it.atk }
                .take((limZonas - campoProprio.size).coerceAtMost(2))
            val nomesInv = mutableListOf<String>()
            val extrasSlifer = mutableListOf<String>()
            for (d in dragoesMao) {
                mao.remove(d)
                val mDrag = MonstroEmCampoYugioh(
                    cartaBase = d,
                    atkAtual = d.atk,
                    defAtual = d.def,
                    emAtaque = true,
                    oculto = false,
                    invocadoNesteTurno = true,
                    mudouPosicaoNesteTurno = true,
                    invocadoEspecialmente = true
                )
                campoProprio.add(mDrag)
                nomesInv.add(d.nome)
                val s = verificarEfeitoSliferOponenteNaInvocacao(mDrag, paraJogador)
                if (s.isNotBlank()) extrasSlifer.add(s)
            }
            ajustarSelecaoMao(paraJogador)
            "Flauta de Invocação de Dragões ativada! Invocou Especialmente da mão: ${nomesInv.joinToString(" e ")}!${extrasSlifer.joinToString("")}"
        }
        "MAGIA_EGOISTA_ELEGANTE" -> {
            val deckProprio = if (paraJogador) deckJogador else deckOponente
            val invocadosEsp = if (paraJogador) idsInvocadosEspecialCorretamenteJogador else idsInvocadosEspecialCorretamenteOponente
            val escolhida = mao.firstOrNull { it.id == 18 }
                ?: deckProprio.firstOrNull { it.id == 18 }
                ?: mao.firstOrNull { it.id == 17 }
                ?: deckProprio.firstOrNull { it.id == 17 }
            if (escolhida != null) {
                val veioDoDeck = !mao.remove(escolhida)
                if (veioDoDeck) {
                    deckProprio.remove(escolhida)
                    deckProprio.shuffle(Random(System.nanoTime()))
                }
                ajustarSelecaoMao(paraJogador)
                invocadosEsp.add(escolhida.id)
                val harpia = MonstroEmCampoYugioh(
                    cartaBase = escolhida,
                    atkAtual = escolhida.atk,
                    defAtual = escolhida.def,
                    emAtaque = true,
                    oculto = false,
                    invocadoNesteTurno = true,
                    mudouPosicaoNesteTurno = true,
                    invocadoEspecialmente = true
                )
                campoProprio.add(harpia)
                recalcularEfeitosContinuos()
                val txtCampoHarpia = verificarCampoDeCacaDasHarpias(harpia, paraJogador)
                val txtSlifer = verificarEfeitoSliferOponenteNaInvocacao(harpia, paraJogador)
                val origem = if (veioDoDeck) "do Deck" else "da mão"
                "Egoísta Elegante ativada! Invocou Especialmente ${escolhida.nome} $origem (${harpia.atkAtual} ATK)!$txtCampoHarpia$txtSlifer"
            } else {
                "Egoísta Elegante não encontrou alvos disponíveis."
            }
        }
        "MAGIA_INDICE_TOON" -> {
            val deckProprio = if (paraJogador) deckJogador else deckOponente
            val precisaMundo = !temMundoToonAtivo(paraJogador) && mao.none { it.id == 32 }
            val buscada = if (precisaMundo) {
                deckProprio.firstOrNull { it.id == 32 }
                    ?: deckProprio.firstOrNull { it.ehToon }
                    ?: deckProprio.firstOrNull { it.codigoEfeito == "MAGIA_INDICE_TOON" }
            } else {
                deckProprio.firstOrNull { it.id == 81 }
                    ?: deckProprio.firstOrNull { it.ehToon }
                    ?: deckProprio.firstOrNull { it.id == 32 }
                    ?: deckProprio.firstOrNull { it.codigoEfeito == "MAGIA_INDICE_TOON" }
            }
            if (buscada != null) {
                deckProprio.remove(buscada)
                deckProprio.shuffle(Random(System.nanoTime()))
                mao.add(buscada)
                if (paraJogador) {
                    "Índice de Conteúdo Toon ativado! Adicionou ${buscada.nome} do Deck à sua mão!"
                } else {
                    "$nomeOponente ativou Índice de Conteúdo Toon e buscou 1 carta Toon do Deck!"
                }
            } else {
                "Índice de Conteúdo Toon não encontrou cartas Toon no Deck."
            }
        }
        "MAGIA_INVOCACAO_DUPLA" -> {
            limiteInvocacoesNormaisNoTurno = 2
            "Invocação Dupla ativada! Você agora pode realizar até 2 Invocações Normais ou Baixar neste turno!"
        }
        "MAGIA_RITUAL_LUSTRO_NEGRO" -> {
            val bls = mao.first { it.id == 90 }
            val monstrosMao = mao.filter { it !== bls && it.tipo == TipoCartaYugioh.MONSTRO }.sortedBy { it.nivel }
            val monstrosCampo = campoProprio.filter { !it.ehMensagemEspiritualMonstro }.sortedBy { it.cartaBase.nivel }
            val precisaLiberarCampo = campoProprio.size >= limiteZonasMonstro(paraJogador)

            val tribCampo = mutableListOf<MonstroEmCampoYugioh>()
            val tribMao = mutableListOf<CartaYugioh>()
            var soma = 0
            if (precisaLiberarCampo && monstrosCampo.isNotEmpty()) {
                val m = monstrosCampo.first()
                tribCampo.add(m)
                soma += m.cartaBase.nivel
            }
            for (c in monstrosMao) {
                if (soma >= 8) break
                tribMao.add(c)
                soma += c.nivel
            }
            for (m in monstrosCampo) {
                if (soma >= 8) break
                if (m !in tribCampo) {
                    tribCampo.add(m)
                    soma += m.cartaBase.nivel
                }
            }
            val nomesTrib = mutableListOf<String>()
            val txtSangan = mutableListOf<String>()
            tribMao.forEach {
                mao.remove(it)
                cemiterioProprio.add(it)
                nomesTrib.add(it.nome)
            }
            tribCampo.forEach {
                campoProprio.remove(it)
                val donoOrig = it.donoOriginalEhJogador ?: paraJogador
                (if (donoOrig) cemiterioJogador else cemiterioOponente).add(it.cartaBase)
                limparEquipamentoNecrofearVinculado(it)
                val s = acionarEfeitoSanganSeAplicavel(it.cartaBase, donoEhJogador = donoOrig)
                if (s.isNotBlank()) txtSangan.add(s)
                nomesTrib.add(it.cartaBase.nome)
            }
            mao.remove(bls)
            ajustarSelecaoMao(paraJogador)
            val invocadosEsp = if (paraJogador) idsInvocadosEspecialCorretamenteJogador else idsInvocadosEspecialCorretamenteOponente
            invocadosEsp.add(bls.id)

            val soldado = MonstroEmCampoYugioh(
                cartaBase = bls,
                atkAtual = bls.atk,
                defAtual = bls.def,
                emAtaque = true,
                oculto = false,
                invocadoNesteTurno = true,
                mudouPosicaoNesteTurno = true,
                invocadoEspecialmente = true
            )
            campoProprio.add(soldado)
            recalcularEfeitosContinuos()
            val txtSlifer = verificarEfeitoSliferOponenteNaInvocacao(soldado, paraJogador)
            "Invocação-Ritual! Tributou ${nomesTrib.joinToString(" e ")} (níveis $soma) e invocou Soldado do Lustro Negro (3000 ATK)!${txtSangan.joinToString("")}$txtSlifer"
        }
        "MAGIA_ESPELHO_DRAGAO" -> {
            val fusoesDragao = obterFusoesEspelhoDoDragaoPossiveis(paraJogador)
            val escolhida = fusoesDragao.first()
            executarFusaoEspelhoDoDragao(paraJogador, escolhida, emAtaque = true)
        }
        "MAGIA_DESFAZER_MAGIA" -> {
            val zonasRival = if (paraJogador) zonasMagiaArmadilhaOponente else zonasMagiaArmadilhaJogador
            val campoMagRival = if (paraJogador) magiaCampoOponente else magiaCampoJogador
            val totalAlvos = contarAlvosBackrow(doJogador = !paraJogador)
            val idxAlvoSeguro = indiceAlvo.coerceIn(0, (totalAlvos - 1).coerceAtLeast(0))
            if (idxAlvoSeguro == zonasRival.size && campoMagRival != null) {
                val relato = destruirCartaBackrow(doJogador = !paraJogador, indiceUnificado = idxAlvoSeguro) ?: ""
                "Desfazer Magia ativada! $relato"
            } else {
                val alvoBack = zonasRival[idxAlvoSeguro]
                if (alvoBack.carta.tipo == TipoCartaYugioh.MAGIA) {
                    val relato = destruirCartaBackrow(doJogador = !paraJogador, indiceUnificado = idxAlvoSeguro) ?: ""
                    "Desfazer Magia ativada! $relato"
                } else {
                    "Desfazer Magia revelou ${alvoBack.carta.nome} de $nomeRival, mas por ser uma Armadilha ela não foi destruída!"
                }
            }
        }
        "MAGIA_MIL_FACAS" -> {
            val alvos = campoRival.filter { podeSerAlvoDeEfeito(it) }
            val alvo = alvos.getOrNull(indiceAlvo.coerceIn(0, alvos.lastIndex)) ?: alvos.first()
            destruirMonstro(alvo, doJogador = !paraJogador, destruidoPeloOponente = true)
            "Mil Facas ativada com Mago Negro! ${alvo.cartaBase.nome} de $nomeRival foi destruído!"
        }
        "MAGIA_EXPLOSAO_BRANCA" -> {
            val destruidos = aplicarRaigekiTodos(contraOponente = paraJogador)
            campoProprio.filter { !it.oculto && it.cartaBase.id == 13 }.forEach { it.bloqueadoAtacarNesteTurno = true }
            val nomes = destruidos.joinToString(", ") { it.cartaBase.nome }
            "Explosão Branca de Destruição ativada! Todos os monstros de $nomeRival foram destruídos: $nomes! Dragões Brancos não podem atacar neste turno."
        }
        "MAGIA_BOLA_FOGO_INFERNAL" -> {
            val dragaoNegro = campoProprio.first { !it.oculto && it.cartaBase.id == 8 }
            dragaoNegro.bloqueadoAtacarNesteTurno = true
            aplicarDanoLp(paraJogador = !paraJogador, dano = 2400)
            val lpDef = if (paraJogador) lpOponente else lpJogador
            "Bola de Fogo Infernal ativada! Causou 2400 de dano direto a $nomeRival (LP: $lpDef)! Dragão Negro de Olhos Vermelhos não pode atacar neste turno."
        }
        else -> "Magia ${carta.nome} ativada!"
    }

    recalcularEfeitosContinuos()
    verificarFimDeDuelo()
    return ResultadoAcaoYugioh(true, msg, somPositivo = true)
}

/**
 * Efeitos de Ignição oficiais (Fase Principal, monstro face para cima, 1x por turno).
 */
fun PartidaYugiohLuna.usarEfeitoMagoDoTempo(paraJogador: Boolean, resultadoMoeda: Boolean? = null): ResultadoAcaoYugioh {
    if (dueloEncerrado) return ResultadoAcaoYugioh(false, "O duelo já foi encerrado.")
    if (paraJogador != vezDoJogador) return ResultadoAcaoYugioh(false, "Aguarde o seu turno.")
    if (faseAtual != FaseTurnoYugioh.FASE_PRINCIPAL) {
        return ResultadoAcaoYugioh(false, "Regra oficial: o efeito do Mago do Tempo só pode ser ativado na Fase Principal.")
    }
    val campoProprio = if (paraJogador) monstrosJogador else monstrosOponente
    val campoRival = if (paraJogador) monstrosOponente else monstrosJogador
    val mago = campoProprio.firstOrNull { !it.oculto && it.cartaBase.codigoEfeito == "MAGO_TEMPO" }
        ?: return ResultadoAcaoYugioh(false, "Regra oficial: Mago do Tempo precisa estar face para cima no campo para ativar seu efeito.")
    if (mago.usouEfeitoNesteTurno) {
        return ResultadoAcaoYugioh(false, "O efeito do Mago do Tempo só pode ser usado uma vez por turno.")
    }
    mago.usouEfeitoNesteTurno = true

    val acertou = resultadoMoeda ?: Random.nextBoolean()
    if (acertou) {
        val destruidos = campoRival.filter { !it.ehMensagemEspiritualMonstro }.toList()
        destruidos.forEach { destruirMonstro(it, doJogador = !paraJogador, destruidoPeloOponente = true) }
        val nomes = destruidos.joinToString(", ") { it.cartaBase.nome }
        val msg = if (destruidos.isNotEmpty()) {
            "Sucesso na moeda do Mago do Tempo! Todos os monstros do oponente foram destruídos: $nomes!"
        } else {
            "Sucesso na moeda do Mago do Tempo, mas o oponente não tinha monstros em campo."
        }
        return ResultadoAcaoYugioh(true, msg, somAplausos = true, somPositivo = true)
    } else {
        val proprios = campoProprio.filter { !it.ehMensagemEspiritualMonstro }.toList()
        // Regra oficial: metade da soma do ATK dos monstros destruídos que estavam FACE PARA CIMA
        val danoTotal = proprios.filter { !it.oculto }.sumOf { it.atkAtual } / 2
        proprios.forEach { destruirMonstro(it, doJogador = paraJogador, destruidoPeloOponente = false) }
        if (paraJogador) {
            lpJogador = (lpJogador - danoTotal).coerceAtLeast(0)
        } else {
            lpOponente = (lpOponente - danoTotal).coerceAtLeast(0)
        }
        verificarFimDeDuelo()
        val lpRest = if (paraJogador) lpJogador else lpOponente
        return ResultadoAcaoYugioh(
            sucesso = true,
            mensagem = "A moeda do Mago do Tempo falhou! Todos os seus monstros foram destruídos e causaram $danoTotal de dano (LP restantes: $lpRest).",
            somNegativo = true
        )
    }
}

fun PartidaYugiohLuna.usarEfeitoDragaoRevolver(
    paraJogador: Boolean,
    indiceAlvo: Int = 0,
    resultadosMoedas: List<Boolean>? = null
): ResultadoAcaoYugioh {
    if (dueloEncerrado) return ResultadoAcaoYugioh(false, "O duelo já foi encerrado.")
    if (paraJogador != vezDoJogador) return ResultadoAcaoYugioh(false, "Aguarde o seu turno.")
    if (faseAtual != FaseTurnoYugioh.FASE_PRINCIPAL) {
        return ResultadoAcaoYugioh(false, "O efeito do Dragão Revólver só pode ser ativado na Fase Principal.")
    }
    val campoProprio = if (paraJogador) monstrosJogador else monstrosOponente
    val campoRival = if (paraJogador) monstrosOponente else monstrosJogador
    val revolver = campoProprio.firstOrNull { !it.oculto && it.cartaBase.codigoEfeito == "REVOLVER_DRAGON" }
        ?: return ResultadoAcaoYugioh(false, "Dragão Revólver precisa estar face para cima no campo.")
    if (revolver.usouEfeitoNesteTurno) {
        return ResultadoAcaoYugioh(false, "O efeito do Dragão Revólver só pode ser usado uma vez por turno.")
    }
    val alvos = campoRival.filter { podeSerAlvoDeEfeito(it) }
    if (alvos.isEmpty()) {
        return ResultadoAcaoYugioh(false, "Não há monstros elegíveis do oponente para mirar com o Dragão Revólver.")
    }
    revolver.usouEfeitoNesteTurno = true
    val alvo = alvos.getOrNull(indiceAlvo.coerceIn(0, alvos.lastIndex)) ?: alvos.first()
    val moedas = resultadosMoedas ?: List(3) { Random.nextBoolean() }
    val caras = moedas.count { it }
    return if (caras >= 2) {
        destruirMonstro(alvo, doJogador = !paraJogador, destruidoPeloOponente = true)
        ResultadoAcaoYugioh(true, "Dragão Revólver acertou $caras de 3 moedas e destruiu ${alvo.cartaBase.nome}!", somPositivo = true)
    } else {
        ResultadoAcaoYugioh(true, "Dragão Revólver tirou apenas $caras cara(s) em 3 moedas e o disparo falhou.")
    }
}

/**
 * Efeito oficial de Diabound Kernel (1x por turno):
 * Escolhe 1 monstro face para cima do oponente; ele perde ATK igual ao ATK atual de Diabound
 * até o final do turno, e Diabound Kernel é banido até a Fase de Espera (Standby Phase) do próximo turno.
 */
fun PartidaYugiohLuna.usarEfeitoDiaboundKernel(paraJogador: Boolean, indiceAlvo: Int = 0): ResultadoAcaoYugioh {
    if (dueloEncerrado) return ResultadoAcaoYugioh(false, "O duelo já foi encerrado.")
    if (paraJogador != vezDoJogador) return ResultadoAcaoYugioh(false, "Aguarde o seu turno.")
    if (faseAtual != FaseTurnoYugioh.FASE_PRINCIPAL) {
        return ResultadoAcaoYugioh(false, "O efeito de Diabound Kernel deve ser ativado na Fase Principal.")
    }
    val campoProprio = if (paraJogador) monstrosJogador else monstrosOponente
    val campoRival = if (paraJogador) monstrosOponente else monstrosJogador
    val tempBanidos = if (paraJogador) monstrosBanidosTemporariosJogador else monstrosBanidosTemporariosOponente
    val diabound = campoProprio.firstOrNull { !it.oculto && it.cartaBase.codigoEfeito == "DIABOUND" }
        ?: return ResultadoAcaoYugioh(false, "Diabound Kernel precisa estar face para cima no campo.")
    if (diabound.usouEfeitoNesteTurno) {
        return ResultadoAcaoYugioh(false, "O efeito de Diabound Kernel só pode ser usado uma vez por turno.")
    }
    val alvos = campoRival.filter { !it.oculto && podeSerAlvoDeEfeito(it) }
    if (alvos.isEmpty()) {
        return ResultadoAcaoYugioh(false, "Não há monstros face para cima do oponente elegíveis para o efeito de Diabound Kernel.")
    }
    val alvo = alvos.getOrNull(indiceAlvo.coerceIn(0, alvos.lastIndex)) ?: alvos.first()
    val reducao = diabound.atkAtual
    alvo.bonusTemporarioAtkFimTurno -= reducao
    diabound.usouEfeitoNesteTurno = true
    campoProprio.remove(diabound)
    limparEquipamentoNecrofearVinculado(diabound)
    tempBanidos.add(diabound)
    recalcularEfeitosContinuos()
    return ResultadoAcaoYugioh(
        sucesso = true,
        mensagem = "Efeito de Diabound Kernel ativado! ${alvo.cartaBase.nome} perdeu $reducao de ATK até o final do turno (${alvo.atkAtual} ATK), e Diabound Kernel foi banido até a próxima Fase de Espera!",
        somPositivo = true
    )
}

fun PartidaYugiohLuna.usarEfeitoObelisco(paraJogador: Boolean): ResultadoAcaoYugioh {
    if (dueloEncerrado) return ResultadoAcaoYugioh(false, "O duelo já foi encerrado.")
    if (paraJogador != vezDoJogador) return ResultadoAcaoYugioh(false, "Aguarde o seu turno.")
    if (faseAtual != FaseTurnoYugioh.FASE_PRINCIPAL) {
        return ResultadoAcaoYugioh(false, "O efeito de Obelisco só pode ser ativado na Fase Principal.")
    }
    val campoProprio = if (paraJogador) monstrosJogador else monstrosOponente
    val campoRival = if (paraJogador) monstrosOponente else monstrosJogador
    val obelisco = campoProprio.firstOrNull { !it.oculto && it.cartaBase.codigoEfeito == "DEUS_OBELISCO" }
        ?: return ResultadoAcaoYugioh(false, "Obelisco não está face para cima no campo.")
    if (obelisco.usouEfeitoNesteTurno) {
        return ResultadoAcaoYugioh(false, "Obelisco já usou sua habilidade neste turno.")
    }
    val outros = campoProprio.filter { it !== obelisco && !it.ehMensagemEspiritualMonstro }
    if (outros.size < 2) {
        return ResultadoAcaoYugioh(false, "Regra oficial: Obelisco exige tributar 2 outros monstros seus para destruir todos os monstros do oponente.")
    }
    val destruiveisRival = campoRival.filter { !it.ehMensagemEspiritualMonstro }.toList()
    if (destruiveisRival.isEmpty()) {
        return ResultadoAcaoYugioh(false, "O oponente não tem monstros para destruir.")
    }
    val sacrificios = outros.take(2)
    sacrificios.forEach { destruirMonstro(it, doJogador = paraJogador, destruidoPeloOponente = false) }
    destruiveisRival.forEach { destruirMonstro(it, doJogador = !paraJogador, destruidoPeloOponente = true) }
    obelisco.usouEfeitoNesteTurno = true
    obelisco.bloqueadoAtacarNesteTurno = true
    return ResultadoAcaoYugioh(
        true,
        "Fúria de Obelisco! Tributou ${sacrificios.joinToString(" e ") { it.cartaBase.nome }} e destruiu todos os monstros do oponente! Obelisco não poderá atacar neste turno.",
        somAplausos = true
    )
}

fun PartidaYugiohLuna.usarEfeitoRaDestruir(paraJogador: Boolean, indiceAlvo: Int = 0): ResultadoAcaoYugioh {
    if (dueloEncerrado) return ResultadoAcaoYugioh(false, "O duelo já foi encerrado.")
    if (paraJogador != vezDoJogador) return ResultadoAcaoYugioh(false, "Aguarde o seu turno.")
    if (faseAtual != FaseTurnoYugioh.FASE_PRINCIPAL) {
        return ResultadoAcaoYugioh(false, "O efeito de destruição de Rá só pode ser ativado na Fase Principal.")
    }
    val campoProprio = if (paraJogador) monstrosJogador else monstrosOponente
    val campoRival = if (paraJogador) monstrosOponente else monstrosJogador
    val ra = campoProprio.firstOrNull { !it.oculto && it.cartaBase.codigoEfeito == "DRAGAO_RA" }
        ?: return ResultadoAcaoYugioh(false, "O Dragão Alado de Rá não está face para cima no campo.")
    val lpAtual = if (paraJogador) lpJogador else lpOponente
    if (lpAtual <= 1000) {
        return ResultadoAcaoYugioh(false, "É necessário ter mais de 1000 LP para pagar o custo do efeito de Rá.")
    }
    val alvos = campoRival.filter { podeSerAlvoDeEfeito(it) }
    if (alvos.isEmpty()) {
        return ResultadoAcaoYugioh(false, "Não há monstros elegíveis do oponente para destruir com Rá.")
    }
    if (paraJogador) lpJogador -= 1000 else lpOponente -= 1000
    val alvo = alvos.getOrNull(indiceAlvo.coerceIn(0, alvos.lastIndex)) ?: alvos.first()
    destruirMonstro(alvo, doJogador = !paraJogador, destruidoPeloOponente = true)
    return ResultadoAcaoYugioh(
        true,
        "Chama Fênix de Rá! Pagou 1000 LP e destruiu ${alvo.cartaBase.nome}!",
        somPositivo = true
    )
}

/**
 * Efeito oficial de Herói Elemental Trovão Gigante (1x por turno):
 * Descarta 1 carta da mão para destruir 1 monstro face para cima do oponente com ATK original menor que o ATK atual de Trovão Gigante.
 */
fun PartidaYugiohLuna.usarEfeitoTrovaoGigante(paraJogador: Boolean, indiceAlvo: Int = 0): ResultadoAcaoYugioh {
    if (dueloEncerrado) return ResultadoAcaoYugioh(false, "O duelo já foi encerrado.")
    if (paraJogador != vezDoJogador) return ResultadoAcaoYugioh(false, "Aguarde o seu turno.")
    if (faseAtual != FaseTurnoYugioh.FASE_PRINCIPAL) {
        return ResultadoAcaoYugioh(false, "O efeito de Trovão Gigante só pode ser ativado na Fase Principal.")
    }
    val campoProprio = if (paraJogador) monstrosJogador else monstrosOponente
    val campoRival = if (paraJogador) monstrosOponente else monstrosJogador
    val mao = if (paraJogador) maoJogador else maoOponente
    val cemProprio = if (paraJogador) cemiterioJogador else cemiterioOponente
    val trovao = campoProprio.firstOrNull { !it.oculto && it.cartaBase.codigoEfeito == "TROVAO_GIGANTE" }
        ?: return ResultadoAcaoYugioh(false, "Herói Elemental Trovão Gigante precisa estar face para cima no campo.")
    if (trovao.usouEfeitoNesteTurno) {
        return ResultadoAcaoYugioh(false, "O efeito de Trovão Gigante só pode ser usado uma vez por turno.")
    }
    if (mao.isEmpty()) {
        return ResultadoAcaoYugioh(false, "Trovão Gigante exige descartar 1 carta da sua mão.")
    }
    val alvos = campoRival.filter { !it.oculto && podeSerAlvoDeEfeito(it) && it.cartaBase.atk < trovao.atkAtual }
    if (alvos.isEmpty()) {
        return ResultadoAcaoYugioh(false, "Não há monstros face para cima do oponente com ATK original menor que ${trovao.atkAtual}.")
    }
    val descartada = mao.removeAt(mao.lastIndex)
    cemProprio.add(descartada)
    ajustarSelecaoMao(paraJogador)
    trovao.usouEfeitoNesteTurno = true
    val alvo = alvos.getOrNull(indiceAlvo.coerceIn(0, alvos.lastIndex)) ?: alvos.first()
    destruirMonstro(alvo, doJogador = !paraJogador, destruidoPeloOponente = true)
    return ResultadoAcaoYugioh(
        true,
        "Efeito de Trovão Gigante! Descartou ${descartada.nome} e destruiu ${alvo.cartaBase.nome}!",
        somPositivo = true
    )
}
