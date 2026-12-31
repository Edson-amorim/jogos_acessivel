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
            if (campoProprio.size >= limiteZonasMonstro(paraJogador)) {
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
            if (deckProprio.none { it.id in setOf(32, 342) || it.ehToon || it.codigoEfeito == "MAGIA_INDICE_TOON" }) {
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
        "MAGIA_EQUIP_MACHADO", "MAGIA_EQUIP_UNIDOS", "MAGIA_EQUIP_MAGE", "MAGIA_EQUIP_CHIFRE", "MAGIA_EQUIP_ESPADA_TREVAS" -> {
            if (zonasProprias.size >= MAX_ZONAS_MAGIA_ARMADILHA) {
                return ResultadoAcaoYugioh(false, "Suas $MAX_ZONAS_MAGIA_ARMADILHA Zonas de Magia e Armadilha estão cheias para equipar ${carta.nome}.")
            }
            val exigeTrevas = carta.codigoEfeito == "MAGIA_EQUIP_ESPADA_TREVAS"
            if (campoProprio.none { !it.oculto && !it.ehMensagemEspiritualMonstro && podeSerAlvoDeEfeito(it) && (!exigeTrevas || it.cartaBase.ehTrevas) }) {
                val msgRest = if (exigeTrevas) {
                    "Regra oficial: Espada das Trevas da Destruição só pode ser equipada a 1 monstro de Atributo Trevas face para cima no seu campo."
                } else {
                    "Regra oficial: ${carta.nome} exige pelo menos 1 monstro face para cima no seu campo para equipar."
                }
                return ResultadoAcaoYugioh(false, msgRest)
            }
        }
        "MAGIA_LIVRO_LUA" -> {
            if (campoRival.none { !it.oculto && !it.cartaBase.ehLink && podeSerAlvoDeEfeito(it) }) {
                return ResultadoAcaoYugioh(false, "Livro da Lua exige 1 monstro face para cima de $nomeRival (exceto Link) que possa ser alvo.")
            }
        }
        "MAGIA_INVESTIDA" -> {
            if (campoProprio.none { !it.oculto && !it.ehMensagemEspiritualMonstro }) {
                return ResultadoAcaoYugioh(false, "Investida Imprudente exige 1 monstro face para cima no seu campo.")
            }
        }
        "MAGIA_RITUAL_CAOS", "MAGIA_RITUAL_MAGIA_NEGRA" -> {
            val idsAceitos = if (carta.codigoEfeito == "MAGIA_RITUAL_CAOS") setOf(122, 121, 303, 304) else setOf(121, 303)
            val ritualCarta = mao.filter { it.id in idsAceitos }.maxByOrNull { it.atk }
            if (ritualCarta == null) {
                val nomeAlvo = if (carta.codigoEfeito == "MAGIA_RITUAL_CAOS") "Dragão do Caos Máximo, Mago do Caos Negro, Mago do Caos da Magia Negra ou Fortaleza Baleia" else "Mago do Caos Negro ou Mago do Caos da Magia Negra"
                return ResultadoAcaoYugioh(false, "Regra oficial: ${carta.nome} exige $nomeAlvo na sua mão.")
            }
            val ritualIdx = mao.indexOf(ritualCarta)
            val nivelExigido = ritualCarta.nivel.coerceAtLeast(1)
            val monstrosMaoDisp = mao.withIndex().filter { it.index != ritualIdx && it.value.tipo == TipoCartaYugioh.MONSTRO }
            val monstrosCampoDisp = campoProprio.filter { !it.ehMensagemEspiritualMonstro && !it.cartaBase.ehXyz && !it.cartaBase.ehLink }
            val soma = monstrosMaoDisp.sumOf { it.value.nivel } + monstrosCampoDisp.sumOf { it.cartaBase.nivel }
            if (soma < nivelExigido) {
                return ResultadoAcaoYugioh(false, "Regra oficial: ${carta.nome} exige tributar monstros com soma de níveis $nivelExigido ou mais para ${ritualCarta.nome} (disponível: $soma).")
            }
            if (campoProprio.size >= limiteZonasMonstro(paraJogador) && monstrosCampoDisp.isEmpty()) {
                return ResultadoAcaoYugioh(false, "Não há Zona de Monstro livre para concluir a Invocação-Ritual.")
            }
        }
        "MAGIA_SOLIDARIEDADE" -> {
            if (zonasProprias.size >= MAX_ZONAS_MAGIA_ARMADILHA) {
                return ResultadoAcaoYugioh(false, "Suas Zonas de Magia e Armadilha estão ocupadas para ativar Solidariedade.")
            }
        }
        "MAGIA_FISSURA" -> {
            if (campoRival.none { !it.oculto && !it.ehMensagemEspiritualMonstro }) {
                return ResultadoAcaoYugioh(false, "$nomeRival não controla monstros face para cima para destruir com Fissura.")
            }
        }
        "MAGIA_TROCA_CORACAO" -> {
            if (campoProprio.size >= limiteZonasMonstro(paraJogador)) {
                return ResultadoAcaoYugioh(false, "Você precisa de pelo menos 1 Zona de Monstro livre para ativar Troca de Coração.")
            }
            if (campoRival.none { podeSerAlvoDeEfeito(it) }) {
                return ResultadoAcaoYugioh(false, "$nomeRival não controla nenhum monstro elegível para Troca de Coração.")
            }
        }
        "MAGIA_TEMPESTADE_PESADA" -> {
            if (contarAlvosBackrow(true) <= 0 && contarAlvosBackrow(false) <= 0) {
                return ResultadoAcaoYugioh(false, "Não há nenhuma Magia ou Armadilha em campo para destruir com Tempestade Pesada.")
            }
        }
        "MAGIA_CICLONE_COSMICO" -> {
            val lpAtual = if (paraJogador) lpJogador else lpOponente
            if (lpAtual <= 1000) return ResultadoAcaoYugioh(false, "Ciclone Cósmico exige mais de 1000 LP.")
            if (contarAlvosBackrow(doJogador = !paraJogador) <= 0) {
                return ResultadoAcaoYugioh(false, "$nomeRival não controla Magia ou Armadilha para banir com Ciclone Cósmico.")
            }
        }
        "MAGIA_SUPER_POLI" -> {
            if (mao.size < 2) return ResultadoAcaoYugioh(false, "Super Polimerização exige descartar 1 outra carta da mão.")
            val poliTemp = CatalogoYugiohLuna.buscarCartaPorId(65)
            mao.add(poliTemp)
            val temFusao = obterFusoesPossiveis(paraJogador).isNotEmpty()
            mao.remove(poliTemp)
            if (!temFusao) return ResultadoAcaoYugioh(false, "Faltam materiais ou espaço em campo para Super Polimerização.")
        }
        "MAGIA_ENTERRO_PREMATURO" -> {
            val lpAtual = if (paraJogador) lpJogador else lpOponente
            if (lpAtual <= 800) return ResultadoAcaoYugioh(false, "Enterro Prematuro exige mais de 800 LP.")
            if (campoProprio.size >= limiteZonasMonstro(paraJogador)) return ResultadoAcaoYugioh(false, "Não há Zona de Monstro livre.")
            if (zonasProprias.size >= MAX_ZONAS_MAGIA_ARMADILHA) return ResultadoAcaoYugioh(false, "Zonas de Magia/Armadilha cheias.")
            if (cemiterioProprio.none { podeSerRevividoPorRenascimento(it, paraJogador) }) {
                return ResultadoAcaoYugioh(false, "Não há monstro elegível no seu Cemitério para Enterro Prematuro.")
            }
        }
        "MAGIA_SARCOFAGO", "MAGIA_POTE_DUALIDADE" -> {
            val deckP = if (paraJogador) deckJogador else deckOponente
            if (deckP.isEmpty()) return ResultadoAcaoYugioh(false, "Seu Deck está vazio.")
        }
        "MAGIA_PORTAO_MONSTROS" -> {
            if (campoProprio.none { !it.ehMensagemEspiritualMonstro }) {
                return ResultadoAcaoYugioh(false, "Portão de Monstros exige tributar 1 monstro seu em campo.")
            }
            val deckP = if (paraJogador) deckJogador else deckOponente
            if (deckP.none { it.tipo == TipoCartaYugioh.MONSTRO && !it.ehRitual && !it.ehToon && !it.ehEspirito && it.codigoEfeito !in setOf("LAVA_GOLEM", "NECROFEAR", "IRMAS_HARPIA", "DRAGAO_RA") }) {
                return ResultadoAcaoYugioh(false, "Não há monstros invocáveis no seu Deck para Portão de Monstros.")
            }
        }
        "MAGIA_CIRCULO_NEGRO" -> {
            if (zonasProprias.size >= MAX_ZONAS_MAGIA_ARMADILHA) return ResultadoAcaoYugioh(false, "Zonas de Magia/Armadilha cheias.")
        }
        "MAGIA_ATAQUE_MAGIA_NEGRA" -> {
            if (campoProprio.none { !it.oculto && it.cartaBase.id == 1 }) {
                return ResultadoAcaoYugioh(false, "Ataque de Magia Negra exige controlar Mago Negro face para cima.")
            }
            if (contarAlvosBackrow(doJogador = !paraJogador) <= 0) {
                return ResultadoAcaoYugioh(false, "$nomeRival não controla Magias ou Armadilhas para destruir.")
            }
        }
        "MAGIA_CORTINA_NEGRA" -> {
            if (campoProprio.size >= limiteZonasMonstro(paraJogador)) return ResultadoAcaoYugioh(false, "Não há Zona de Monstro livre.")
            val deckP = if (paraJogador) deckJogador else deckOponente
            if (deckP.none { it.id == 1 }) return ResultadoAcaoYugioh(false, "Não há Mago Negro no seu Deck para Cortina de Magia Negra.")
        }
        "MAGIA_MELODIA_DRAGAO" -> {
            if (mao.size < 2) return ResultadoAcaoYugioh(false, "A Melodia do Dragão que Desperta exige descartar 1 outra carta da mão.")
            val deckP = if (paraJogador) deckJogador else deckOponente
            if (deckP.none { it.tipoMonstro == TipoMonstroYugioh.DRAGAO && it.atk >= 3000 }) {
                return ResultadoAcaoYugioh(false, "Não há Dragão com 3000 ou mais de ATK no seu Deck.")
            }
        }
        "MAGIA_FUSAO_MILAGROSA" -> {
            val cemHerois = cemiterioProprio.count { it.tipo == TipoCartaYugioh.MONSTRO && it.ehHeroiElemental }
            val campoHerois = campoProprio.count { !it.ehMensagemEspiritualMonstro && it.cartaBase.ehHeroiElemental }
            val extraP = if (paraJogador) extraDeckJogador else extraDeckOponente
            val temFusaoHeroi = extraP.any { it.ehFusao && it.ehHeroiElemental }
            val precisaLiberarCampo = campoProprio.size >= limiteZonasMonstro(paraJogador)
            val espacoOk = !precisaLiberarCampo || campoHerois >= 1
            if (!temFusaoHeroi || (cemHerois + campoHerois) < 2 || !espacoOk) {
                return ResultadoAcaoYugioh(false, "Fusão Milagrosa exige 2 Heróis Elementais no campo/Cemitério, 1 Fusão Herói Elemental no Deck Adicional e zona livre.")
            }
        }
        "MAGIA_RITUAL_ILUSAO" -> {
            val renIdx = mao.indexOfFirst { it.id == 187 }
            if (renIdx < 0) return ResultadoAcaoYugioh(false, "Ritual da Ilusão Negra exige Renunciado na sua mão.")
            val temTributoMao = mao.withIndex().any { it.index != renIdx && it.value.tipo == TipoCartaYugioh.MONSTRO }
            val temTributoCampo = campoProprio.any { !it.ehMensagemEspiritualMonstro && !it.cartaBase.ehXyz && !it.cartaBase.ehLink }
            if (!temTributoMao && !temTributoCampo) {
                return ResultadoAcaoYugioh(false, "Ritual da Ilusão Negra exige tributar 1 monstro da mão ou campo.")
            }
            if (campoProprio.size >= limiteZonasMonstro(paraJogador) && !temTributoCampo) {
                return ResultadoAcaoYugioh(false, "Não há Zona de Monstro livre para concluir a Invocação-Ritual de Renunciado.")
            }
        }
        "MAGIA_TEMPESTADE_RELAMPAGO" -> {
            val temFaceUp = campoProprio.any { !it.oculto } || zonasProprias.any { !it.oculta } || (if (paraJogador) magiaCampoJogador != null else magiaCampoOponente != null)
            if (temFaceUp) return ResultadoAcaoYugioh(false, "Regra oficial: Tempestade Relâmpago só pode ser ativada se você não controlar cartas face para cima.")
            if (campoRival.none { !it.ehMensagemEspiritualMonstro && it.emAtaque } && contarAlvosBackrow(!paraJogador) <= 0) {
                return ResultadoAcaoYugioh(false, "$nomeRival não controla monstros em Ataque nem Magias/Armadilhas.")
            }
        }
        "MAGIA_ROTA" -> {
            val deckP = if (paraJogador) deckJogador else deckOponente
            if (deckP.none { it.tipo == TipoCartaYugioh.MONSTRO && it.tipoMonstro == TipoMonstroYugioh.GUERREIRO && it.nivel in 1..4 }) {
                return ResultadoAcaoYugioh(false, "Não há monstro Guerreiro de Nível 4 ou menor no seu Deck.")
            }
        }
        "MAGIA_ENTERRO_TOLO" -> {
            val deckP = if (paraJogador) deckJogador else deckOponente
            if (deckP.none { it.tipo == TipoCartaYugioh.MONSTRO }) return ResultadoAcaoYugioh(false, "Não há monstros no seu Deck.")
        }
        "MAGIA_POTE_DESEJOS" -> {
            val deckP = if (paraJogador) deckJogador else deckOponente
            if (deckP.size < 7) return ResultadoAcaoYugioh(false, "Pote dos Desejos exige pelo menos 7 cartas no Deck.")
        }
        "MAGIA_CHAMADO_TUMBA" -> {
            val cemRival = if (paraJogador) cemiterioOponente else cemiterioJogador
            if (cemRival.none { it.tipo == TipoCartaYugioh.MONSTRO }) return ResultadoAcaoYugioh(false, "Não há monstro no Cemitério de $nomeRival para banir.")
        }
        "MAGIA_GOTA_PROIBIDA" -> {
            if (mao.size < 2) return ResultadoAcaoYugioh(false, "Gota Proibida exige enviar 1 outra carta da mão ao Cemitério.")
            if (campoRival.none { !it.oculto && !it.ehMensagemEspiritualMonstro }) return ResultadoAcaoYugioh(false, "$nomeRival não controla monstros face para cima.")
        }
        "MAGIA_FUSAO_OLHOS_VERMELHOS" -> {
            if (invocacaoNormalUsadaNoTurno) {
                return ResultadoAcaoYugioh(false, "Regra oficial: Fusão de Olhos Vermelhos não pode ser ativada no mesmo turno em que você já fez Invocação Normal.")
            }
            val extraP = if (paraJogador) extraDeckJogador else extraDeckOponente
            val deckP = if (paraJogador) deckJogador else deckOponente
            val receitasRedEyes = CatalogoFusoesYugioh.receitas.filter { rec ->
                rec.idMonstroFusao in setOf(258, 279, 183, 66) && extraP.any { it.id == rec.idMonstroFusao }
            }
            if (receitasRedEyes.isEmpty()) {
                return ResultadoAcaoYugioh(false, "Não há Fusão de Olhos Vermelhos no seu Deck Adicional.")
            }
            val poolCartas = (deckP + mao.filter { it.tipo == TipoCartaYugioh.MONSTRO } + campoProprio.filter { !it.ehMensagemEspiritualMonstro }.map { it.cartaBase })
            val algumaViavel = receitasRedEyes.any { rec ->
                val copia = poolCartas.toMutableList()
                val idsOk = rec.idsMateriaisExigidos.all { idMat ->
                    val i = copia.indexOfFirst { it.id == idMat }
                    if (i >= 0) { copia.removeAt(i); true } else false
                }
                val tiposOk = idsOk && rec.tiposMateriaisExigidos.all { tMat ->
                    val i = copia.indexOfFirst { it.tipo == TipoCartaYugioh.MONSTRO && it.tipoMonstro == tMat }
                    if (i >= 0) { copia.removeAt(i); true } else false
                }
                tiposOk
            }
            if (!algumaViavel) {
                return ResultadoAcaoYugioh(false, "Regra oficial: Fusão de Olhos Vermelhos exige os monstros materiais da Fusão na sua mão, campo ou Deck (ex.: Dragão Negro de Olhos Vermelhos + Mago Negro / Rei Caveira / Dragão).")
            }
            val precisaEspaco = campoProprio.size >= limiteZonasMonstro(paraJogador) &&
                campoProprio.none { !it.ehMensagemEspiritualMonstro && (it.cartaBase.id in setOf(8, 1, 4, 184) || it.cartaBase.tipoMonstro == TipoMonstroYugioh.DRAGAO) }
            if (precisaEspaco) return ResultadoAcaoYugioh(false, "Não há Zona de Monstro livre.")
        }
        "MAGIA_FUSAO_INSTANTANEA" -> {
            val lpAtual = if (paraJogador) lpJogador else lpOponente
            val extraP = if (paraJogador) extraDeckJogador else extraDeckOponente
            if (lpAtual <= 1000) return ResultadoAcaoYugioh(false, "Fusão Instantânea exige mais de 1000 LP.")
            if (campoProprio.size >= limiteZonasMonstro(paraJogador)) return ResultadoAcaoYugioh(false, "Não há Zona de Monstro livre.")
            if (extraP.none { it.ehFusao && it.nivel <= 5 }) return ResultadoAcaoYugioh(false, "Não há Monstro de Fusão de Nível 5 ou menor no Deck Adicional.")
        }
    }

    // Remove da mão; cartas contínuas, de campo e equipamento ficam em campo, normais/rápidas/rituais vão ao cemitério
    mao.removeAt(indiceMao)
    ajustarSelecaoMao(paraJogador)

    // Verifica Hand Trap Florescer de Cinzas (Ash Blossom) contra Pote da Ganância / Caridade Graciosa
    if (carta.codigoEfeito in setOf("MAGIA_POTE", "MAGIA_CARIDADE_GRACIOSA")) {
        val maoRival = if (paraJogador) maoOponente else maoJogador
        val cemRival = if (paraJogador) cemiterioOponente else cemiterioJogador
        val ash = maoRival.firstOrNull { it.codigoEfeito == "ASH_BLOSSOM" }
        if (ash != null) {
            maoRival.remove(ash)
            cemRival.add(ash)
            cemiterioProprio.add(carta)
            ajustarSelecaoMao(!paraJogador)
            return ResultadoAcaoYugioh(
                sucesso = true,
                mensagem = "$nomeRival descartou Florescer de Cinzas e Primavera Feliz (Ash Blossom) da mão! O efeito de ${carta.nome} foi anulado!",
                somNegativo = paraJogador,
                somPositivo = !paraJogador
            )
        }
    }

    // Verifica Armadilhas de Resposta (Counter Trap) Suborno Sombrio e Dreno Mágico do oponente (Super Polimerização não pode ser respondida!)
    if (!temJinzoEmCampo() && carta.codigoEfeito != "MAGIA_SUPER_POLI") {
        val zonasRival = if (paraJogador) zonasMagiaArmadilhaOponente else zonasMagiaArmadilhaJogador
        val cemRival = if (paraJogador) cemiterioOponente else cemiterioJogador
        val dreno = zonasRival.firstOrNull {
            it.oculta && it.carta.codigoEfeito == "ARM_DRENO_MAGICO" && it.turnoColocada < turnoNumero
        }
        if (dreno != null) {
            zonasRival.remove(dreno)
            cemRival.add(dreno.carta)
            cemiterioProprio.add(carta)
            recalcularEfeitosContinuos()
            return ResultadoAcaoYugioh(
                sucesso = true,
                mensagem = "$nomeRival ativou a Armadilha de Resposta Dreno Mágico! A Magia ${carta.nome} foi anulada e destruída!",
                somNegativo = paraJogador,
                somPositivo = !paraJogador
            )
        }
        val suborno = zonasRival.firstOrNull {
            it.oculta && it.carta.codigoEfeito == "ARM_SUBORNO_SOMBRIO" && it.turnoColocada < turnoNumero
        }
        if (suborno != null) {
            zonasRival.remove(suborno)
            cemRival.add(suborno.carta)
            cemiterioProprio.add(carta)
            val comprada = comprarCarta(paraJogador)
            val txtCompra = if (paraJogador && comprada != null) " Você comprou ${comprada.nome}." else " O ativador comprou 1 carta."
            recalcularEfeitosContinuos()
            verificarFimDeDuelo()
            return ResultadoAcaoYugioh(
                sucesso = true,
                mensagem = "$nomeRival ativou a Armadilha de Resposta Suborno Sombrio! A Magia ${carta.nome} foi anulada e destruída!$txtCompra",
                somNegativo = paraJogador,
                somPositivo = !paraJogador
            )
        }
        // Regra oficial: Julgamento Solene (Solemn Judgment) também anula ativação de Cartas de Magia pagando metade dos LP!
        val julgamentoMag = zonasRival.firstOrNull {
            it.oculta && it.carta.codigoEfeito == "ARM_JULGAMENTO_SOLENE" && it.turnoColocada < turnoNumero
        }
        if (julgamentoMag != null) {
            val lpRival = if (paraJogador) lpOponente else lpJogador
            if (lpRival >= 2) {
                val custo = lpRival / 2
                if (paraJogador) lpOponente -= custo else lpJogador -= custo
                zonasRival.remove(julgamentoMag)
                cemRival.add(julgamentoMag.carta)
                cemiterioProprio.add(carta)
                recalcularEfeitosContinuos()
                verificarFimDeDuelo()
                return ResultadoAcaoYugioh(
                    sucesso = true,
                    mensagem = "$nomeRival ativou a Armadilha de Resposta Julgamento Solene pagando $custo LP! A Magia ${carta.nome} foi anulada e destruída!",
                    somNegativo = paraJogador,
                    somPositivo = !paraJogador
                )
            }
        }
    }

    val ficaEmCampo = carta.subtipoBackrow in setOf(
        SubtipoMagiaArmadilhaYugioh.CONTINUA,
        SubtipoMagiaArmadilhaYugioh.CAMPO,
        SubtipoMagiaArmadilhaYugioh.EQUIPAMENTO
    )
    if (!ficaEmCampo) {
        cemiterioProprio.add(carta)
    }

    val msg = when (carta.codigoEfeito) {
        "MAGIA_BURACO_NEGRO" -> {
            val protStardust = tentarProtegerComStardust(donoProtegidoEhJogador = !paraJogador, descricaoEfeito = "Buraco Negro")
                ?: tentarProtegerComStardust(donoProtegidoEhJogador = paraJogador, descricaoEfeito = "Buraco Negro")
            if (protStardust != null) {
                "Magia Buraco Negro ativada, mas $protStardust"
            } else {
                aplicarBuracoNegro(ativadoPeloJogador = paraJogador)
                "Magia Buraco Negro ativada! Todos os monstros de ambos os lados foram destruídos!"
            }
        }
        "MAGIA_RAIGEKI" -> {
            val protStardust = tentarProtegerComStardust(donoProtegidoEhJogador = !paraJogador, descricaoEfeito = "Raigeki")
            if (protStardust != null) {
                "Magia Raigeki ativada, mas $protStardust"
            } else {
                val destruidos = aplicarRaigekiTodos(contraOponente = paraJogador)
                val nomes = destruidos.joinToString(", ") { it.cartaBase.nome }
                "Magia Raigeki ativada! Todos os monstros de $nomeRival foram destruídos: $nomes!"
            }
        }
        "MAGIA_RENASCIMENTO" -> {
            val revivido = aplicarRenascimentoDoMonstro(paraJogador = paraJogador, emAtaque = true)
            if (revivido != null) {
                val txtResp = verificarArmadilhasRespostaInvocacao(revivido, paraJogador)
                val txtSlifer = if (campoProprio.contains(revivido)) verificarEfeitoSliferOponenteNaInvocacao(revivido, paraJogador) else ""
                val avisoDeus = if (revivido.destruirNaEndPhase && campoProprio.contains(revivido)) " Por ser um Deus Egípcio Invocado Especialmente, ele irá ao cemitério na Fase Final." else ""
                "Renascimento do Monstro ativado! ${revivido.cartaBase.nome} foi Invocado Especialmente em Ataque (${revivido.atkAtual} ATK)!$avisoDeus$txtResp$txtSlifer"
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
            val precisaMundo = !temMundoToonAtivo(paraJogador) && mao.none { it.id in setOf(32, 342) }
            val buscada = if (precisaMundo) {
                deckProprio.firstOrNull { it.id == 342 }
                    ?: deckProprio.firstOrNull { it.id == 32 }
                    ?: deckProprio.firstOrNull { it.ehToon }
                    ?: deckProprio.firstOrNull { it.codigoEfeito == "MAGIA_INDICE_TOON" }
            } else {
                deckProprio.firstOrNull { it.id == 81 }
                    ?: deckProprio.firstOrNull { it.ehToon }
                    ?: deckProprio.firstOrNull { it.id in setOf(342, 32) }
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
            val txtResp = verificarArmadilhasRespostaInvocacao(soldado, paraJogador)
            val txtSlifer = if (campoProprio.contains(soldado)) verificarEfeitoSliferOponenteNaInvocacao(soldado, paraJogador) else ""
            "Invocação-Ritual! Tributou ${nomesTrib.joinToString(" e ")} (níveis $soma) e invocou Soldado do Lustro Negro (${soldado.atkAtual} ATK)!$txtResp${txtSangan.joinToString("")}$txtSlifer"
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
            val protStardust = tentarProtegerComStardust(donoProtegidoEhJogador = !paraJogador, descricaoEfeito = "Explosão Branca de Destruição")
            campoProprio.filter { !it.oculto && it.cartaBase.id == 13 }.forEach { it.bloqueadoAtacarNesteTurno = true }
            if (protStardust != null) {
                "Explosão Branca de Destruição ativada, mas $protStardust Dragões Brancos não podem atacar neste turno."
            } else {
                val destruidos = aplicarRaigekiTodos(contraOponente = paraJogador)
                val nomes = destruidos.joinToString(", ") { it.cartaBase.nome }
                "Explosão Branca de Destruição ativada! Todos os monstros de $nomeRival foram destruídos: $nomes! Dragões Brancos não podem atacar neste turno."
            }
        }
        "MAGIA_BOLA_FOGO_INFERNAL" -> {
            val dragaoNegro = campoProprio.first { !it.oculto && it.cartaBase.id == 8 }
            dragaoNegro.bloqueadoAtacarNesteTurno = true
            aplicarDanoLp(paraJogador = !paraJogador, dano = 2400)
            val lpDef = if (paraJogador) lpOponente else lpJogador
            "Bola de Fogo Infernal ativada! Causou 2400 de dano direto a $nomeRival (LP: $lpDef)! Dragão Negro de Olhos Vermelhos não pode atacar neste turno."
        }
        "MAGIA_EQUIP_MACHADO", "MAGIA_EQUIP_UNIDOS", "MAGIA_EQUIP_MAGE", "MAGIA_EQUIP_CHIFRE", "MAGIA_EQUIP_ESPADA_TREVAS" -> {
            val exigeTrevas = carta.codigoEfeito == "MAGIA_EQUIP_ESPADA_TREVAS"
            val elegiveis = campoProprio.filter { !it.oculto && !it.ehMensagemEspiritualMonstro && podeSerAlvoDeEfeito(it) && (!exigeTrevas || it.cartaBase.ehTrevas) }
            val alvoEq = elegiveis.maxByOrNull { it.atkAtual } ?: elegiveis.first()
            if (alvoEq.cartaBase.codigoEfeito == "GEARFRIED") {
                cemiterioProprio.add(carta)
                "Magia de Equipamento ${carta.nome} equipada em Gearfried, o Cavaleiro de Ferro, mas o efeito de Gearfried destruiu o Equipamento imediatamente!"
            } else {
                zonasProprias.add(
                    CartaBackrowEmCampoYugioh(
                        carta = carta,
                        oculta = false,
                        turnoColocada = turnoNumero,
                        ehEquipamentoMagia = true,
                        monstroAlvoEquipado = alvoEq
                    )
                )
                recalcularEfeitosContinuos()
                "Magia de Equipamento ${carta.nome} equipada em ${alvoEq.cartaBase.nome}! Novo poder: ${alvoEq.atkAtual} ATK / ${alvoEq.defAtual} DEF!"
            }
        }
        "MAGIA_LIVRO_LUA" -> {
            val alvos = campoRival.filter { !it.oculto && !it.cartaBase.ehLink && podeSerAlvoDeEfeito(it) }
            val alvo = alvos.getOrNull(indiceAlvo.coerceIn(0, alvos.lastIndex)) ?: alvos.first()
            alvo.emAtaque = false
            alvo.oculto = true
            "Magia Rápida Livro da Lua ativada! ${alvo.cartaBase.nome} de $nomeRival foi virado para baixo em Posição de Defesa oculta!"
        }
        "MAGIA_INVESTIDA" -> {
            val alvo = campoProprio.filter { !it.oculto && !it.ehMensagemEspiritualMonstro }.maxByOrNull { it.atkAtual }!!
            alvo.bonusTemporarioAtkFimTurno += 700
            recalcularEfeitosContinuos()
            "Magia Rápida Investida Imprudente ativada! ${alvo.cartaBase.nome} ganhou +700 ATK até o final do turno (${alvo.atkAtual} ATK)!"
        }
        "MAGIA_RITUAL_CAOS", "MAGIA_RITUAL_MAGIA_NEGRA" -> {
            val idsAceitos = if (carta.codigoEfeito == "MAGIA_RITUAL_CAOS") setOf(122, 121, 303, 304) else setOf(121, 303)
            val monstroRitual = mao.filter { it.id in idsAceitos }.maxBy { it.atk }
            val nivelExigido = monstroRitual.nivel.coerceAtLeast(1)
            val monstrosMao = mao.filter { it !== monstroRitual && it.tipo == TipoCartaYugioh.MONSTRO }.sortedBy { it.nivel }
            val monstrosCampo = campoProprio.filter { !it.ehMensagemEspiritualMonstro && !it.cartaBase.ehXyz && !it.cartaBase.ehLink }.sortedBy { it.cartaBase.nivel }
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
                if (soma >= nivelExigido) break
                tribMao.add(c)
                soma += c.nivel
            }
            for (m in monstrosCampo) {
                if (soma >= nivelExigido) break
                if (m !in tribCampo) {
                    tribCampo.add(m)
                    soma += m.cartaBase.nivel
                }
            }
            val nomesTrib = mutableListOf<String>()
            tribMao.forEach { mao.remove(it); cemiterioProprio.add(it); nomesTrib.add(it.nome) }
            tribCampo.forEach {
                campoProprio.remove(it)
                val donoOrig = it.donoOriginalEhJogador ?: paraJogador
                descartarMateriasXyzParaCemiterio(it, donoEhJogador = donoOrig)
                (if (donoOrig) cemiterioJogador else cemiterioOponente).add(it.cartaBase)
                limparEquipamentoNecrofearVinculado(it)
                acionarEfeitoSanganSeAplicavel(it.cartaBase, donoEhJogador = donoOrig)
                acionarEfeitoPedraBrancaSeAplicavel(it.cartaBase, donoEhJogador = donoOrig)
                dispararSaidaDeCampoAbsoluteZero(it, controladorEhJogador = paraJogador)
                nomesTrib.add(it.cartaBase.nome)
            }
            mao.remove(monstroRitual)
            ajustarSelecaoMao(paraJogador)
            val invocadosEsp = if (paraJogador) idsInvocadosEspecialCorretamenteJogador else idsInvocadosEspecialCorretamenteOponente

            val novoRitual = MonstroEmCampoYugioh(
                cartaBase = monstroRitual,
                atkAtual = monstroRitual.atk,
                defAtual = monstroRitual.def,
                emAtaque = true,
                oculto = false,
                invocadoNesteTurno = true,
                mudouPosicaoNesteTurno = true,
                invocadoEspecialmente = true
            )
            campoProprio.add(novoRitual)
            recalcularEfeitosContinuos()
            val txtResp = verificarArmadilhasRespostaInvocacao(novoRitual, paraJogador)
            if (!txtResp.contains("foi anulada")) {
                invocadosEsp.add(monstroRitual.id)
            }
            val txtSlifer = if (campoProprio.contains(novoRitual)) verificarEfeitoSliferOponenteNaInvocacao(novoRitual, paraJogador) else ""
            "Invocação-Ritual! Tributou ${nomesTrib.joinToString(" e ")} (níveis $soma) e invocou ${monstroRitual.nome} (${novoRitual.atkAtual} ATK)!$txtResp$txtSlifer"
        }
        "MAGIA_CAMPO_YAMI" -> {
            if (paraJogador) {
                magiaCampoJogador?.let { cemiterioJogador.add(it) }
                magiaCampoJogador = carta
            } else {
                magiaCampoOponente?.let { cemiterioOponente.add(it) }
                magiaCampoOponente = carta
            }
            "Magia de Campo Yami ativada! Monstros Mago e Demônio ganham +200 ATK e DEF; Fadas perdem 200!"
        }
        "MAGIA_CAMPO_MONTANHA" -> {
            if (paraJogador) {
                magiaCampoJogador?.let { cemiterioJogador.add(it) }
                magiaCampoJogador = carta
            } else {
                magiaCampoOponente?.let { cemiterioOponente.add(it) }
                magiaCampoOponente = carta
            }
            "Magia de Campo Montanha ativada! Monstros Dragão, Besta Alada e Trovão ganham +200 ATK e DEF!"
        }
        "MAGIA_SOLIDARIEDADE" -> {
            zonasProprias.add(CartaBackrowEmCampoYugioh(carta = carta, oculta = false, turnoColocada = turnoNumero))
            "Magia Contínua Solidariedade ativada! Enquanto todos os seus monstros em campo forem do mesmo Tipo, ganham +800 ATK!"
        }
        "MAGIA_FISSURA" -> {
            val alvo = campoRival.filter { !it.oculto && !it.ehMensagemEspiritualMonstro }.minByOrNull { it.atkAtual }!!
            destruirMonstro(alvo, doJogador = !paraJogador, destruidoPeloOponente = true)
            "Magia Fissura ativada! Destruiu ${alvo.cartaBase.nome} (o monstro face para cima de menor ATK de $nomeRival)!"
        }
        "MAGIA_TROCA_CORACAO" -> {
            val alvos = campoRival.filter { podeSerAlvoDeEfeito(it) }
            val alvo = alvos.getOrNull(indiceAlvo.coerceIn(0, alvos.lastIndex)) ?: alvos.first()
            campoRival.remove(alvo)
            if (alvo.donoOriginalEhJogador == null) alvo.donoOriginalEhJogador = !paraJogador
            alvo.retornoAoDonoNaEndPhase = true
            alvo.jaAtacouNesteTurno = false
            alvo.bloqueadoAtacarNesteTurno = false
            campoProprio.add(alvo)
            "Magia Troca de Coração ativada! Você tomou o controle de ${alvo.cartaBase.nome} até o final deste turno!"
        }
        "MAGIA_TEMPESTADE_PESADA" -> {
            destruirTodasBackrows(doJogador = true)
            destruirTodasBackrows(doJogador = false)
            "Tempestade Pesada ativada! Todas as Magias e Armadilhas de ambos os campos foram destruídas!"
        }
        "MAGIA_CICLONE_COSMICO" -> {
            if (paraJogador) lpJogador -= 1000 else lpOponente -= 1000
            val idxAlvo = indiceAlvo.coerceIn(0, (contarAlvosBackrow(!paraJogador) - 1).coerceAtLeast(0))
            val relato = destruirCartaBackrow(doJogador = !paraJogador, indiceUnificado = idxAlvo, banirEmVezDeDestruir = true)
                ?: "Nenhuma carta banida."
            "Ciclone Cósmico ativado pagando 1000 LP! $relato"
        }
        "MAGIA_SUPER_POLI" -> {
            val desc = mao.removeAt(mao.lastIndex)
            cemiterioProprio.add(desc)
            val poliTemp = CatalogoYugiohLuna.buscarCartaPorId(65)
            mao.add(poliTemp)
            val fusoes = obterFusoesPossiveis(paraJogador)
            val resF = if (fusoes.isNotEmpty()) {
                executarFusao(paraJogador, fusoes.first(), emAtaque = true).mensagem
            } else {
                mao.remove(poliTemp)
                "Nenhuma fusão disponível."
            }
            "Super Polimerização ativada (descartou ${desc.nome}, sem resposta possível)! $resF"
        }
        "MAGIA_CARIDADE_GRACIOSA" -> {
            val compradas = mutableListOf<String>()
            repeat(3) {
                if (!dueloEncerrado) comprarCarta(paraJogador)?.let { compradas.add(it.nome) }
            }
            val descartadas = mutableListOf<String>()
            repeat(2) {
                if (mao.isNotEmpty()) {
                    val d = mao.removeAt(mao.lastIndex)
                    cemiterioProprio.add(d)
                    descartadas.add(d.nome)
                }
            }
            ajustarSelecaoMao(paraJogador)
            "Caridade Graciosa ativada! Comprou 3 cartas (${compradas.joinToString(", ")}) e descartou 2 (${descartadas.joinToString(", ")})!"
        }
        "MAGIA_ENTERRO_PREMATURO" -> {
            if (paraJogador) lpJogador -= 800 else lpOponente -= 800
            val melhor = cemiterioProprio.filter { podeSerRevividoPorRenascimento(it, paraJogador) }.maxBy { it.atk }
            cemiterioProprio.remove(melhor)
            val rev = MonstroEmCampoYugioh(
                cartaBase = melhor,
                atkAtual = melhor.atk,
                defAtual = melhor.def,
                emAtaque = true,
                oculto = false,
                invocadoNesteTurno = true,
                mudouPosicaoNesteTurno = true,
                invocadoEspecialmente = true,
                destruirNaEndPhase = melhor.ehDeusEgipcio
            )
            campoProprio.add(rev)
            zonasProprias.add(
                CartaBackrowEmCampoYugioh(
                    carta = carta,
                    oculta = false,
                    turnoColocada = turnoNumero,
                    ehEquipamentoMagia = true,
                    monstroAlvoEquipado = rev
                )
            )
            recalcularEfeitosContinuos()
            val txtResp = verificarArmadilhasRespostaInvocacao(rev, paraJogador)
            val txtSlifer = if (campoProprio.contains(rev)) verificarEfeitoSliferOponenteNaInvocacao(rev, paraJogador) else ""
            "Enterro Prematuro ativado pagando 800 LP! Reviveu ${melhor.nome} (${rev.atkAtual} ATK) equipado em Posição de Ataque!$txtResp$txtSlifer"
        }
        "MAGIA_SARCOFAGO" -> {
            val deckP = if (paraJogador) deckJogador else deckOponente
            val escolhida = deckP.maxBy { if (it.tipo == TipoCartaYugioh.MONSTRO) it.atk else 2200 }
            deckP.remove(escolhida)
            deckP.shuffle(Random(System.nanoTime()))
            mao.add(escolhida)
            "Sarcófago Dourado ativado! Adicionou ${escolhida.nome} do Deck à sua mão!"
        }
        "MAGIA_POTE_DUALIDADE" -> {
            val deckP = if (paraJogador) deckJogador else deckOponente
            val topo = deckP.take(3)
            val escolhida = topo.maxBy { if (it.tipo == TipoCartaYugioh.MONSTRO) it.atk else 2000 }
            deckP.remove(escolhida)
            deckP.shuffle(Random(System.nanoTime()))
            mao.add(escolhida)
            "Pote da Dualidade ativado! Entre as 3 cartas do topo, escolheu ${escolhida.nome} e embaralhou o Deck!"
        }
        "MAGIA_PORTAO_MONSTROS" -> {
            val trib = campoProprio.filter { !it.ehMensagemEspiritualMonstro }.minBy { it.atkAtual }
            campoProprio.remove(trib)
            val donoTrib = trib.donoOriginalEhJogador ?: paraJogador
            descartarMateriasXyzParaCemiterio(trib, donoEhJogador = donoTrib)
            (if (donoTrib) cemiterioJogador else cemiterioOponente).add(trib.cartaBase)
            limparEquipamentoNecrofearVinculado(trib)
            val txtTribSangan = acionarEfeitoSanganSeAplicavel(trib.cartaBase, donoEhJogador = donoTrib) +
                acionarEfeitoPedraBrancaSeAplicavel(trib.cartaBase, donoEhJogador = donoTrib) +
                dispararSaidaDeCampoAbsoluteZero(trib, controladorEhJogador = paraJogador)
            val deckP = if (paraJogador) deckJogador else deckOponente
            val escavado = deckP.first { it.tipo == TipoCartaYugioh.MONSTRO && !it.ehRitual && !it.ehToon && !it.ehEspirito && it.codigoEfeito !in setOf("LAVA_GOLEM", "NECROFEAR", "IRMAS_HARPIA", "DRAGAO_RA") }
            deckP.remove(escavado)
            deckP.shuffle(Random(System.nanoTime()))
            val novoEsc = MonstroEmCampoYugioh(
                cartaBase = escavado,
                atkAtual = escavado.atk,
                defAtual = escavado.def,
                emAtaque = true,
                oculto = false,
                invocadoNesteTurno = true,
                mudouPosicaoNesteTurno = true,
                invocadoEspecialmente = true
            )
            campoProprio.add(novoEsc)
            recalcularEfeitosContinuos()
            val txtResp = verificarArmadilhasRespostaInvocacao(novoEsc, paraJogador)
            val txtSlifer = if (campoProprio.contains(novoEsc)) verificarEfeitoSliferOponenteNaInvocacao(novoEsc, paraJogador) else ""
            "Portão de Monstros ativado! Tributou ${trib.cartaBase.nome} e Invocou Especialmente ${escavado.nome} (${novoEsc.atkAtual} ATK) do Deck!$txtTribSangan$txtResp$txtSlifer"
        }
        "MAGIA_CIRCULO_NEGRO" -> {
            zonasProprias.add(CartaBackrowEmCampoYugioh(carta = carta, oculta = false, turnoColocada = turnoNumero))
            val deckP = if (paraJogador) deckJogador else deckOponente
            val buscado = deckP.firstOrNull { it.id in setOf(1, 2, 95, 225, 237) }
            if (buscado != null) {
                deckP.remove(buscado)
                deckP.shuffle(Random(System.nanoTime()))
                mao.add(buscado)
                "Círculo Mágico Negro ativado! Adicionou ${buscado.nome} do Deck à sua mão!"
            } else {
                "Círculo Mágico Negro ativado em campo!"
            }
        }
        "MAGIA_ATAQUE_MAGIA_NEGRA" -> {
            destruirTodasBackrows(doJogador = !paraJogador)
            "Ataque de Magia Negra ativado com Mago Negro! Todas as Magias e Armadilhas de $nomeRival foram destruídas!"
        }
        "MAGIA_CORTINA_NEGRA" -> {
            if (paraJogador) lpJogador /= 2 else lpOponente /= 2
            val deckP = if (paraJogador) deckJogador else deckOponente
            val mago = deckP.first { it.id == 1 }
            deckP.remove(mago)
            deckP.shuffle(Random(System.nanoTime()))
            val novoMago = MonstroEmCampoYugioh(
                cartaBase = mago,
                atkAtual = mago.atk,
                defAtual = mago.def,
                emAtaque = true,
                oculto = false,
                invocadoNesteTurno = true,
                mudouPosicaoNesteTurno = true,
                invocadoEspecialmente = true
            )
            campoProprio.add(novoMago)
            invocacaoNormalUsadaNoTurno = true
            recalcularEfeitosContinuos()
            val txtResp = verificarArmadilhasRespostaInvocacao(novoMago, paraJogador)
            val txtSlifer = if (campoProprio.contains(novoMago)) verificarEfeitoSliferOponenteNaInvocacao(novoMago, paraJogador) else ""
            "Cortina de Magia Negra ativada pagando metade dos LP! Invocou Especialmente Mago Negro (${novoMago.atkAtual} ATK) do Deck!$txtResp$txtSlifer"
        }
        "MAGIA_MELODIA_DRAGAO" -> {
            val desc = mao.removeAt(mao.lastIndex)
            cemiterioProprio.add(desc)
            val deckP = if (paraJogador) deckJogador else deckOponente
            val dragoes = deckP.filter { it.tipoMonstro == TipoMonstroYugioh.DRAGAO && it.atk >= 3000 }.take(2)
            dragoes.forEach { deckP.remove(it); mao.add(it) }
            deckP.shuffle(Random(System.nanoTime()))
            "A Melodia do Dragão que Desperta ativada (descartou ${desc.nome})! Adicionou ${dragoes.joinToString(" e ") { it.nome }} à mão!"
        }
        "MAGIA_FUSAO_MILAGROSA" -> {
            val extraP = if (paraJogador) extraDeckJogador else extraDeckOponente
            val banP = if (paraJogador) cartasBanidasJogador else cartasBanidasOponente
            val invCorretos = if (paraJogador) idsExtraDeckInvocadosCorretamenteJogador else idsExtraDeckInvocadosCorretamenteOponente
            val fusaoHeroi = extraP.filter { it.ehFusao && it.ehHeroiElemental }.maxBy { it.atk }
            extraP.remove(fusaoHeroi)
            val precisaLiberarCampo = campoProprio.size >= limiteZonasMonstro(paraJogador)
            val matsCampo = if (precisaLiberarCampo) {
                campoProprio.filter { !it.ehMensagemEspiritualMonstro && it.cartaBase.ehHeroiElemental }.take(1)
            } else emptyList()
            val txtSaida = mutableListOf<String>()
            matsCampo.forEach { m ->
                campoProprio.remove(m)
                val donoOrig = m.donoOriginalEhJogador ?: paraJogador
                descartarMateriasXyzParaCemiterio(m, donoEhJogador = donoOrig)
                limparEquipamentoNecrofearVinculado(m)
                (if (donoOrig) cartasBanidasJogador else cartasBanidasOponente).add(m.cartaBase)
                val az = dispararSaidaDeCampoAbsoluteZero(m, controladorEhJogador = paraJogador)
                if (az.isNotBlank()) txtSaida.add(az)
            }
            val faltamCem = 2 - matsCampo.size
            val matsCem = cemiterioProprio.filter { it.tipo == TipoCartaYugioh.MONSTRO && it.ehHeroiElemental }.take(faltamCem)
            matsCem.forEach { cemiterioProprio.remove(it); banP.add(it) }
            val faltamRest = 2 - matsCampo.size - matsCem.size
            if (faltamRest > 0) {
                campoProprio.filter { !it.ehMensagemEspiritualMonstro && it.cartaBase.ehHeroiElemental }.take(faltamRest).forEach { m ->
                    campoProprio.remove(m)
                    val donoOrig = m.donoOriginalEhJogador ?: paraJogador
                    descartarMateriasXyzParaCemiterio(m, donoEhJogador = donoOrig)
                    limparEquipamentoNecrofearVinculado(m)
                    (if (donoOrig) cartasBanidasJogador else cartasBanidasOponente).add(m.cartaBase)
                    val az = dispararSaidaDeCampoAbsoluteZero(m, controladorEhJogador = paraJogador)
                    if (az.isNotBlank()) txtSaida.add(az)
                }
            }
            val novaFusao = MonstroEmCampoYugioh(
                cartaBase = fusaoHeroi,
                atkAtual = fusaoHeroi.atk,
                defAtual = fusaoHeroi.def,
                emAtaque = true,
                oculto = false,
                invocadoNesteTurno = true,
                mudouPosicaoNesteTurno = true,
                invocadoEspecialmente = true
            )
            campoProprio.add(novaFusao)
            recalcularEfeitosContinuos()
            val txtResp = verificarArmadilhasRespostaInvocacao(novaFusao, paraJogador)
            val anulada = txtResp.contains("foi anulada")
            if (!anulada) invCorretos.add(fusaoHeroi.id)
            val txtEntrada = if (!anulada) aplicarEfeitosEntradaFusao(novaFusao, paraJogador) else ""
            val txtSlifer = if (campoProprio.contains(novaFusao)) verificarEfeitoSliferOponenteNaInvocacao(novaFusao, paraJogador) else ""
            "Fusão Milagrosa ativada! Invocou por Fusão ${fusaoHeroi.nome} (${novaFusao.atkAtual} ATK) banindo 2 Heróis Elementais!$txtResp$txtEntrada${txtSaida.joinToString("")}$txtSlifer"
        }
        "MAGIA_CIDADE_HEROIS" -> {
            if (paraJogador) {
                magiaCampoJogador?.let { cemiterioJogador.add(it) }
                magiaCampoJogador = carta
            } else {
                magiaCampoOponente?.let { cemiterioOponente.add(it) }
                magiaCampoOponente = carta
            }
            val heroiCem = if (campoProprio.size < limiteZonasMonstro(paraJogador)) {
                cemiterioProprio.filter { it.ehHeroiElemental && podeSerRevividoPorRenascimento(it, paraJogador) }.maxByOrNull { it.atk }
            } else null
            if (heroiCem != null) {
                cemiterioProprio.remove(heroiCem)
                val revH = MonstroEmCampoYugioh(
                    cartaBase = heroiCem,
                    atkAtual = heroiCem.atk,
                    defAtual = heroiCem.def,
                    emAtaque = true,
                    oculto = false,
                    invocadoNesteTurno = true,
                    mudouPosicaoNesteTurno = true,
                    invocadoEspecialmente = true
                )
                campoProprio.add(revH)
                recalcularEfeitosContinuos()
                val txtResp = verificarArmadilhasRespostaInvocacao(revH, paraJogador)
                val txtSlifer = if (campoProprio.contains(revH)) verificarEfeitoSliferOponenteNaInvocacao(revH, paraJogador) else ""
                "Magia de Campo Arranha-Céu 2 - Cidade dos Heróis ativada! Reviveu ${heroiCem.nome} (${revH.atkAtual} ATK)!$txtResp$txtSlifer"
            } else {
                "Magia de Campo Arranha-Céu 2 - Cidade dos Heróis ativada!"
            }
        }
        "MAGIA_RITUAL_ILUSAO" -> {
            val renunciado = mao.first { it.id == 187 }
            val precisaLiberarCampo = campoProprio.size >= limiteZonasMonstro(paraJogador)
            val tribCampoDisponivel = campoProprio.firstOrNull { !it.ehMensagemEspiritualMonstro && !it.cartaBase.ehXyz && !it.cartaBase.ehLink }
            val tribMao = if (!precisaLiberarCampo) mao.firstOrNull { it !== renunciado && it.tipo == TipoCartaYugioh.MONSTRO } else null
            val txtTribExtra = mutableListOf<String>()
            if (tribMao != null) {
                mao.remove(tribMao)
                cemiterioProprio.add(tribMao)
            } else if (tribCampoDisponivel != null) {
                campoProprio.remove(tribCampoDisponivel)
                val donoOrig = tribCampoDisponivel.donoOriginalEhJogador ?: paraJogador
                descartarMateriasXyzParaCemiterio(tribCampoDisponivel, donoEhJogador = donoOrig)
                (if (donoOrig) cemiterioJogador else cemiterioOponente).add(tribCampoDisponivel.cartaBase)
                limparEquipamentoNecrofearVinculado(tribCampoDisponivel)
                val s = acionarEfeitoSanganSeAplicavel(tribCampoDisponivel.cartaBase, donoEhJogador = donoOrig)
                if (s.isNotBlank()) txtTribExtra.add(s)
                val pb = acionarEfeitoPedraBrancaSeAplicavel(tribCampoDisponivel.cartaBase, donoEhJogador = donoOrig)
                if (pb.isNotBlank()) txtTribExtra.add(pb)
                val az = dispararSaidaDeCampoAbsoluteZero(tribCampoDisponivel, controladorEhJogador = paraJogador)
                if (az.isNotBlank()) txtTribExtra.add(az)
            }
            mao.remove(renunciado)
            ajustarSelecaoMao(paraJogador)
            val invocadosEsp = if (paraJogador) idsInvocadosEspecialCorretamenteJogador else idsInvocadosEspecialCorretamenteOponente

            val novoRen = MonstroEmCampoYugioh(
                cartaBase = renunciado,
                atkAtual = 0,
                defAtual = 0,
                atkBasePersonalizado = 0,
                defBasePersonalizada = 0,
                emAtaque = true,
                oculto = false,
                invocadoNesteTurno = true,
                mudouPosicaoNesteTurno = true,
                invocadoEspecialmente = true
            )
            campoProprio.add(novoRen)
            recalcularEfeitosContinuos()
            val txtResp = verificarArmadilhasRespostaInvocacao(novoRen, paraJogador)
            val anulada = txtResp.contains("foi anulada")
            if (!anulada) {
                invocadosEsp.add(renunciado.id)
            }
            var absTxt = "!"
            if (!anulada && campoProprio.contains(novoRen) && !temDrenarHabilidadesAtivo()) {
                val alvoAbsorvido = campoRival.filter { !it.oculto && podeSerAlvoDeEfeito(it) }.maxByOrNull { it.atkAtual }
                if (alvoAbsorvido != null) {
                    val atkAbs = alvoAbsorvido.atkAtual
                    val defAbs = alvoAbsorvido.defAtual
                    destruirMonstro(alvoAbsorvido, doJogador = !paraJogador, destruidoPeloOponente = true)
                    novoRen.atkBasePersonalizado = atkAbs
                    novoRen.defBasePersonalizada = defAbs
                    recalcularEfeitosContinuos()
                    absTxt = " e absorveu ${alvoAbsorvido.cartaBase.nome} ($atkAbs ATK / $defAbs DEF)!"
                }
            }
            val txtSlifer = if (campoProprio.contains(novoRen)) verificarEfeitoSliferOponenteNaInvocacao(novoRen, paraJogador) else ""
            "Invocação-Ritual de Renunciado concluída$absTxt$txtResp${txtTribExtra.joinToString("")}$txtSlifer"
        }
        "MAGIA_ORICHALCOS", "MAGIA_REINO_TOON", "MAGIA_MUNDO_ZUMBI", "MAGIA_CAMPO_UMI" -> {
            if (paraJogador) {
                magiaCampoJogador?.let { cemiterioJogador.add(it) }
                magiaCampoJogador = carta
            } else {
                magiaCampoOponente?.let { cemiterioOponente.add(it) }
                magiaCampoOponente = carta
            }
            "Magia de Campo ${carta.nome} ativada! ${carta.descricao}"
        }
        "MAGIA_TEMPESTADE_RELAMPAGO" -> {
            val emAtk = campoRival.filter { !it.ehMensagemEspiritualMonstro && it.emAtaque }.toList()
            if (emAtk.isNotEmpty()) {
                val prot = tentarProtegerComStardust(!paraJogador, "Tempestade Relâmpago")
                if (prot != null) {
                    "Tempestade Relâmpago ativada, mas $prot"
                } else {
                    emAtk.forEach { destruirMonstro(it, doJogador = !paraJogador, destruidoPeloOponente = true) }
                    "Tempestade Relâmpago ativada! Destruiu todos os monstros em Ataque de $nomeRival: ${emAtk.joinToString(", ") { it.cartaBase.nome }}!"
                }
            } else {
                destruirTodasBackrows(doJogador = !paraJogador)
                "Tempestade Relâmpago ativada! Destruiu todas as Magias e Armadilhas de $nomeRival!"
            }
        }
        "MAGIA_ROTA" -> {
            val deckP = if (paraJogador) deckJogador else deckOponente
            val guerreiro = deckP.filter { it.tipo == TipoCartaYugioh.MONSTRO && it.tipoMonstro == TipoMonstroYugioh.GUERREIRO && it.nivel in 1..4 }.maxBy { it.atk }
            deckP.remove(guerreiro)
            deckP.shuffle(Random(System.nanoTime()))
            mao.add(guerreiro)
            "Reforço do Exército ativado! Adicionou ${guerreiro.nome} (${guerreiro.atk} ATK) do Deck à sua mão!"
        }
        "MAGIA_ENTERRO_TOLO" -> {
            val deckP = if (paraJogador) deckJogador else deckOponente
            val escolhido = deckP.filter { it.tipo == TipoCartaYugioh.MONSTRO }.maxBy { it.atk }
            deckP.remove(escolhido)
            deckP.shuffle(Random(System.nanoTime()))
            cemiterioProprio.add(escolhido)
            "Enterro Tolo ativado! Enviou ${escolhido.nome} do Deck ao Cemitério!"
        }
        "MAGIA_POTE_DESEJOS" -> {
            val deckP = if (paraJogador) deckJogador else deckOponente
            val banP = if (paraJogador) cartasBanidasJogador else cartasBanidasOponente
            repeat(5) { if (deckP.isNotEmpty()) banP.add(deckP.removeAt(0)) }
            val c1 = comprarCarta(paraJogador)
            val c2 = if (!dueloEncerrado) comprarCarta(paraJogador) else null
            "Pote dos Desejos ativado! Baniu 5 cartas do topo e comprou 2: ${listOfNotNull(c1?.nome, c2?.nome).joinToString(" e ")}!"
        }
        "MAGIA_CHAMADO_TUMBA" -> {
            val cemRival = if (paraJogador) cemiterioOponente else cemiterioJogador
            val banRival = if (paraJogador) cartasBanidasOponente else cartasBanidasJogador
            val alvo = cemRival.filter { it.tipo == TipoCartaYugioh.MONSTRO }.maxBy { it.atk }
            cemRival.remove(alvo)
            banRival.add(alvo)
            "Chamado pela Tumba ativado! Baniu ${alvo.nome} do Cemitério de $nomeRival!"
        }
        "MAGIA_GOTA_PROIBIDA" -> {
            val desc = mao.removeAt(mao.lastIndex)
            cemiterioProprio.add(desc)
            val alvo = campoRival.filter { !it.oculto && !it.ehMensagemEspiritualMonstro }.maxBy { it.atkAtual }
            val reducao = alvo.atkAtual / 2
            alvo.bonusTemporarioAtkFimTurno -= reducao
            recalcularEfeitosContinuos()
            "Gota Proibida ativada (enviou ${desc.nome})! O ATK de ${alvo.cartaBase.nome} caiu pela metade (${alvo.atkAtual} ATK) até o fim do turno!"
        }
        "MAGIA_FUSAO_OLHOS_VERMELHOS" -> {
            val extraP = if (paraJogador) extraDeckJogador else extraDeckOponente
            val deckP = if (paraJogador) deckJogador else deckOponente
            val invCorretos = if (paraJogador) idsExtraDeckInvocadosCorretamenteJogador else idsExtraDeckInvocadosCorretamenteOponente
            val receitasViaveis = CatalogoFusoesYugioh.receitas
                .filter { rec -> rec.idMonstroFusao in setOf(258, 279, 183, 66) && extraP.any { it.id == rec.idMonstroFusao } }
                .filter { rec ->
                    val pool = (deckP + mao.filter { it.tipo == TipoCartaYugioh.MONSTRO } + campoProprio.filter { !it.ehMensagemEspiritualMonstro }.map { it.cartaBase }).toMutableList()
                    rec.idsMateriaisExigidos.all { idM -> val i = pool.indexOfFirst { it.id == idM }; if (i >= 0) { pool.removeAt(i); true } else false } &&
                        rec.tiposMateriaisExigidos.all { tM -> val i = pool.indexOfFirst { it.tipo == TipoCartaYugioh.MONSTRO && it.tipoMonstro == tM }; if (i >= 0) { pool.removeAt(i); true } else false }
                }
            val recEscolhida = receitasViaveis.maxBy { CatalogoYugiohLuna.buscarCartaPorId(it.idMonstroFusao).atk }
            val nomesMats = mutableListOf<String>()
            val precisaLiberarCampo = campoProprio.size >= limiteZonasMonstro(paraJogador)
            var liberouCampo = !precisaLiberarCampo

            fun consumirMaterial(pred: (CartaYugioh) -> Boolean) {
                if (!liberouCampo) {
                    val mCampo = campoProprio.firstOrNull { !it.ehMensagemEspiritualMonstro && pred(it.cartaBase) }
                    if (mCampo != null) {
                        campoProprio.remove(mCampo)
                        val donoOrig = mCampo.donoOriginalEhJogador ?: paraJogador
                        descartarMateriasXyzParaCemiterio(mCampo, donoEhJogador = donoOrig)
                        limparEquipamentoNecrofearVinculado(mCampo)
                        (if (donoOrig) cemiterioJogador else cemiterioOponente).add(mCampo.cartaBase)
                        nomesMats.add(mCampo.cartaBase.nome)
                        liberouCampo = true
                        return
                    }
                }
                val noDeck = deckP.firstOrNull(pred)
                if (noDeck != null) {
                    deckP.remove(noDeck)
                    cemiterioProprio.add(noDeck)
                    nomesMats.add("${noDeck.nome} (Deck)")
                    return
                }
                val naMao = mao.firstOrNull(pred)
                if (naMao != null) {
                    mao.remove(naMao)
                    cemiterioProprio.add(naMao)
                    nomesMats.add("${naMao.nome} (Mão)")
                    return
                }
                val noCampo = campoProprio.first { !it.ehMensagemEspiritualMonstro && pred(it.cartaBase) }
                campoProprio.remove(noCampo)
                val donoOrig = noCampo.donoOriginalEhJogador ?: paraJogador
                descartarMateriasXyzParaCemiterio(noCampo, donoEhJogador = donoOrig)
                limparEquipamentoNecrofearVinculado(noCampo)
                (if (donoOrig) cemiterioJogador else cemiterioOponente).add(noCampo.cartaBase)
                nomesMats.add("${noCampo.cartaBase.nome} (Campo)")
            }

            recEscolhida.idsMateriaisExigidos.forEach { idM -> consumirMaterial { it.id == idM } }
            recEscolhida.tiposMateriaisExigidos.forEach { tM -> consumirMaterial { it.tipo == TipoCartaYugioh.MONSTRO && it.tipoMonstro == tM } }
            deckP.shuffle(Random(System.nanoTime()))
            ajustarSelecaoMao(paraJogador)

            val fusao = extraP.first { it.id == recEscolhida.idMonstroFusao }
            extraP.remove(fusao)
            val novaFusao = MonstroEmCampoYugioh(
                cartaBase = fusao,
                atkAtual = fusao.atk,
                defAtual = fusao.def,
                emAtaque = true,
                oculto = false,
                invocadoNesteTurno = true,
                mudouPosicaoNesteTurno = true,
                invocadoEspecialmente = true
            )
            campoProprio.add(novaFusao)
            invocacaoNormalUsadaNoTurno = true
            recalcularEfeitosContinuos()
            val txtResp = verificarArmadilhasRespostaInvocacao(novaFusao, paraJogador)
            val anulada = txtResp.contains("foi anulada")
            if (!anulada) invCorretos.add(fusao.id)
            val txtEntrada = if (!anulada) aplicarEfeitosEntradaFusao(novaFusao, paraJogador) else ""
            val txtSlifer = if (campoProprio.contains(novaFusao)) verificarEfeitoSliferOponenteNaInvocacao(novaFusao, paraJogador) else ""
            "Fusão de Olhos Vermelhos ativada! Enviou ${nomesMats.joinToString(" + ")} ao Cemitério e Invocou por Fusão ${fusao.nome} (${novaFusao.atkAtual} ATK)!$txtResp$txtEntrada$txtSlifer"
        }
        "MAGIA_FUSAO_INSTANTANEA" -> {
            if (paraJogador) lpJogador -= 1000 else lpOponente -= 1000
            val extraP = if (paraJogador) extraDeckJogador else extraDeckOponente
            val invCorretos = if (paraJogador) idsExtraDeckInvocadosCorretamenteJogador else idsExtraDeckInvocadosCorretamenteOponente
            val fusao = extraP.filter { it.ehFusao && it.nivel <= 5 }.maxBy { it.atk }
            extraP.remove(fusao)
            val novaFusao = MonstroEmCampoYugioh(
                cartaBase = fusao,
                atkAtual = fusao.atk,
                defAtual = fusao.def,
                emAtaque = true,
                oculto = false,
                invocadoNesteTurno = true,
                mudouPosicaoNesteTurno = true,
                invocadoEspecialmente = true,
                bloqueadoAtacarNesteTurno = true,
                destruirNaEndPhase = true
            )
            campoProprio.add(novaFusao)
            recalcularEfeitosContinuos()
            val txtResp = verificarArmadilhasRespostaInvocacao(novaFusao, paraJogador)
            val anulada = txtResp.contains("foi anulada")
            if (!anulada) invCorretos.add(fusao.id)
            val txtEntrada = if (!anulada) aplicarEfeitosEntradaFusao(novaFusao, paraJogador) else ""
            val txtSlifer = if (campoProprio.contains(novaFusao)) verificarEfeitoSliferOponenteNaInvocacao(novaFusao, paraJogador) else ""
            "Fusão Instantânea ativada pagando 1000 LP! Invocou ${fusao.nome} (${novaFusao.atkAtual} ATK, não pode atacar e será destruído na Fase Final)!$txtResp$txtEntrada$txtSlifer"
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
    if (temDrenarHabilidadesAtivo()) {
        return ResultadoAcaoYugioh(false, "Drenar Habilidades está ativo: efeitos de monstros em campo estão anulados.")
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
    if (temDrenarHabilidadesAtivo()) {
        return ResultadoAcaoYugioh(false, "Drenar Habilidades está ativo: efeitos de monstros em campo estão anulados.")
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
    if (temDrenarHabilidadesAtivo()) {
        return ResultadoAcaoYugioh(false, "Drenar Habilidades está ativo: efeitos de monstros em campo estão anulados.")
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
    if (temDrenarHabilidadesAtivo()) {
        return ResultadoAcaoYugioh(false, "Drenar Habilidades está ativo: efeitos de monstros em campo estão anulados.")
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
    if (temDrenarHabilidadesAtivo()) {
        return ResultadoAcaoYugioh(false, "Drenar Habilidades está ativo: efeitos de monstros em campo estão anulados.")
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
    if (temDrenarHabilidadesAtivo()) {
        return ResultadoAcaoYugioh(false, "Drenar Habilidades está ativo: efeitos de monstros em campo estão anulados.")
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

/**
 * Efeito oficial de Plataforma de Suporte Mecânico Pesado (União, ID 114, 1x por turno):
 * Concede +500 ATK e +500 DEF permanentes a 1 monstro do tipo Máquina face para cima no seu campo.
 */
fun PartidaYugiohLuna.usarEfeitoUniaoMech(paraJogador: Boolean): ResultadoAcaoYugioh {
    if (dueloEncerrado) return ResultadoAcaoYugioh(false, "O duelo já foi encerrado.")
    if (paraJogador != vezDoJogador) return ResultadoAcaoYugioh(false, "Aguarde o seu turno.")
    if (faseAtual != FaseTurnoYugioh.FASE_PRINCIPAL) {
        return ResultadoAcaoYugioh(false, "O efeito de Plataforma de Suporte Mecânico Pesado só pode ser ativado na Fase Principal.")
    }
    if (temDrenarHabilidadesAtivo()) {
        return ResultadoAcaoYugioh(false, "Drenar Habilidades está ativo: efeitos de monstros em campo estão anulados.")
    }
    val campoProprio = if (paraJogador) monstrosJogador else monstrosOponente
    val uniao = campoProprio.firstOrNull { !it.oculto && it.cartaBase.codigoEfeito == "UNIAO_MECH" && !it.usouEfeitoNesteTurno }
        ?: return ResultadoAcaoYugioh(false, "Plataforma de Suporte Mecânico Pesado não está disponível para ativar seu efeito neste turno.")
    val alvoMaquina = campoProprio.filter {
        it !== uniao && !it.oculto && !it.ehMensagemEspiritualMonstro && it.cartaBase.tipoMonstro == TipoMonstroYugioh.MAQUINA
    }.maxByOrNull { it.atkAtual }
        ?: return ResultadoAcaoYugioh(false, "Você precisa controlar outro monstro do tipo Máquina face para cima para receber o reforço União.")
    alvoMaquina.modificadorPermanenteAtk += 500
    alvoMaquina.modificadorPermanenteDef += 500
    uniao.usouEfeitoNesteTurno = true
    recalcularEfeitosContinuos()
    return ResultadoAcaoYugioh(
        true,
        "Efeito União de Plataforma de Suporte Mecânico Pesado! ${alvoMaquina.cartaBase.nome} ganhou +500 ATK e +500 DEF permanentes (${alvoMaquina.atkAtual} ATK / ${alvoMaquina.defAtual} DEF)!",
        somPositivo = true
    )
}

/**
 * Efeito oficial de Mago Ciberso (Cyberse Wizard, ID 124, 1x por turno):
 * Escolhe 1 monstro em Posição de Ataque do oponente (exceto Link) e muda-o para Posição de Defesa face para cima.
 */
fun PartidaYugiohLuna.usarEfeitoMagoCiberso(paraJogador: Boolean, indiceAlvo: Int = 0): ResultadoAcaoYugioh {
    if (dueloEncerrado) return ResultadoAcaoYugioh(false, "O duelo já foi encerrado.")
    if (paraJogador != vezDoJogador) return ResultadoAcaoYugioh(false, "Aguarde o seu turno.")
    if (faseAtual != FaseTurnoYugioh.FASE_PRINCIPAL) {
        return ResultadoAcaoYugioh(false, "O efeito de Mago Ciberso só pode ser ativado na Fase Principal.")
    }
    if (temDrenarHabilidadesAtivo()) {
        return ResultadoAcaoYugioh(false, "Drenar Habilidades está ativo: efeitos de monstros em campo estão anulados.")
    }
    val campoProprio = if (paraJogador) monstrosJogador else monstrosOponente
    val campoRival = if (paraJogador) monstrosOponente else monstrosJogador
    val mago = campoProprio.firstOrNull { !it.oculto && it.cartaBase.codigoEfeito == "MAGO_CIBERSO" && !it.usouEfeitoNesteTurno }
        ?: return ResultadoAcaoYugioh(false, "Mago Ciberso não está disponível para ativar seu efeito neste turno.")
    val alvos = campoRival.filter { !it.oculto && it.emAtaque && !it.cartaBase.ehLink && podeSerAlvoDeEfeito(it) }
    if (alvos.isEmpty()) {
        return ResultadoAcaoYugioh(false, "Não há monstro em Posição de Ataque elegível (exceto Link) no campo do oponente para Mago Ciberso.")
    }
    val alvo = alvos.getOrNull(indiceAlvo.coerceIn(0, alvos.lastIndex)) ?: alvos.first()
    alvo.emAtaque = false
    mago.usouEfeitoNesteTurno = true
    return ResultadoAcaoYugioh(
        true,
        "Efeito de Mago Ciberso! ${alvo.cartaBase.nome} do oponente mudou para Posição de Defesa face para cima (${alvo.defAtual} DEF)!",
        somPositivo = true
    )
}
