package com.edson.dominoacessivel

import com.edson.dominoacessivel.PartidaYugiohLuna.Companion.MAX_ZONAS_MAGIA_ARMADILHA
import com.edson.dominoacessivel.PartidaYugiohLuna.Companion.MAX_ZONAS_MONSTRO
import kotlin.random.Random

/**
 * Retorna as receitas de Fusão executáveis no momento com Polimerização:
 * exige Polimerização na mão, a Fusão no Deck Adicional, os materiais exatos (por ID e/ou Tipo)
 * e ao menos 1 zona de monstro livre após o envio dos materiais.
 */
fun PartidaYugiohLuna.obterFusoesPossiveis(paraJogador: Boolean): List<ReceitaFusaoYugioh> {
    val mao = if (paraJogador) maoJogador else maoOponente
    val campo = if (paraJogador) monstrosJogador else monstrosOponente
    val extra = if (paraJogador) extraDeckJogador else extraDeckOponente

    if (mao.none { it.codigoEfeito == "MAGIA_POLIMERIZACAO" }) return emptyList()

    val cartasCampo = campo.filter { !it.ehMensagemEspiritualMonstro }.map { it.cartaBase }
    val cartasMao = mao.filter { it.tipo == TipoCartaYugioh.MONSTRO }
    val limZonas = limiteZonasMonstro(paraJogador)
    val resultado = mutableListOf<ReceitaFusaoYugioh>()

    for (rec in CatalogoFusoesYugioh.receitas) {
        if (extra.none { it.id == rec.idMonstroFusao }) continue
        val copiaCampo = cartasCampo.toMutableList()
        val copiaMao = cartasMao.toMutableList()
        var usadosDoCampo = 0
        var compativel = true

        for (idMat in rec.idsMateriaisExigidos) {
            val idxC = copiaCampo.indexOfFirst { it.id == idMat }
            if (idxC >= 0) {
                copiaCampo.removeAt(idxC)
                usadosDoCampo++
            } else {
                val idxM = copiaMao.indexOfFirst { it.id == idMat }
                if (idxM >= 0) {
                    copiaMao.removeAt(idxM)
                } else {
                    compativel = false
                    break
                }
            }
        }
        if (compativel) {
            for (tipoMat in rec.tiposMateriaisExigidos) {
                val idxC = copiaCampo.indexOfFirst { it.tipoMonstro == tipoMat }
                if (idxC >= 0) {
                    copiaCampo.removeAt(idxC)
                    usadosDoCampo++
                } else {
                    val idxM = copiaMao.indexOfFirst { it.tipoMonstro == tipoMat }
                    if (idxM >= 0) {
                        copiaMao.removeAt(idxM)
                    } else {
                        compativel = false
                        break
                    }
                }
            }
        }
        val monstrosAposMateriais = campo.size - usadosDoCampo
        if (compativel && monstrosAposMateriais < limZonas) {
            resultado.add(rec)
        }
    }
    return resultado
}

fun PartidaYugiohLuna.obterFusoesPossiveisJogador(): List<ReceitaFusaoYugioh> = obterFusoesPossiveis(paraJogador = true)

/**
 * Receitas de Fusão do tipo Dragão executáveis com Espelho do Dragão (banindo materiais do campo ou Cemitério).
 */
fun PartidaYugiohLuna.obterFusoesEspelhoDoDragaoPossiveis(paraJogador: Boolean): List<ReceitaFusaoYugioh> {
    val campo = if (paraJogador) monstrosJogador else monstrosOponente
    val cemiterio = if (paraJogador) cemiterioJogador else cemiterioOponente
    val extra = if (paraJogador) extraDeckJogador else extraDeckOponente
    val limZonas = limiteZonasMonstro(paraJogador)

    val cartasCampo = campo.filter { !it.ehMensagemEspiritualMonstro }.map { it.cartaBase }
    val cartasCem = cemiterio.filter { it.tipo == TipoCartaYugioh.MONSTRO }
    val resultado = mutableListOf<ReceitaFusaoYugioh>()

    for (rec in CatalogoFusoesYugioh.receitas) {
        val fusao = extra.firstOrNull { it.id == rec.idMonstroFusao } ?: continue
        if (fusao.tipoMonstro != TipoMonstroYugioh.DRAGAO) continue
        val copiaCem = cartasCem.toMutableList()
        val copiaCampo = cartasCampo.toMutableList()
        var usadosDoCampo = 0
        var compativel = true

        for (idMat in rec.idsMateriaisExigidos) {
            val idxG = copiaCem.indexOfFirst { it.id == idMat }
            if (idxG >= 0) {
                copiaCem.removeAt(idxG)
            } else {
                val idxC = copiaCampo.indexOfFirst { it.id == idMat }
                if (idxC >= 0) {
                    copiaCampo.removeAt(idxC)
                    usadosDoCampo++
                } else {
                    compativel = false
                    break
                }
            }
        }
        if (compativel) {
            for (tipoMat in rec.tiposMateriaisExigidos) {
                val idxG = copiaCem.indexOfFirst { it.tipoMonstro == tipoMat }
                if (idxG >= 0) {
                    copiaCem.removeAt(idxG)
                } else {
                    val idxC = copiaCampo.indexOfFirst { it.tipoMonstro == tipoMat }
                    if (idxC >= 0) {
                        copiaCampo.removeAt(idxC)
                        usadosDoCampo++
                    } else {
                        compativel = false
                        break
                    }
                }
            }
        }
        if (compativel && (campo.size - usadosDoCampo) < limZonas) {
            resultado.add(rec)
        }
    }
    return resultado
}

internal fun PartidaYugiohLuna.aplicarEfeitosEntradaFusao(
    monstroFusao: MonstroEmCampoYugioh,
    paraJogador: Boolean
): String {
    if (temDrenarHabilidadesAtivo()) return ""
    val campo = if (paraJogador) monstrosJogador else monstrosOponente
    if (!campo.contains(monstroFusao)) return ""
    val campoRival = if (paraJogador) monstrosOponente else monstrosJogador

    return when (monstroFusao.cartaBase.codigoEfeito) {
        "OS_MAGOS_NEGROS" -> {
            val c = comprarCarta(paraJogador)
            if (paraJogador && c != null) " Efeito de Os Magos Negros: comprou ${c.nome}!" else " Efeito de Os Magos Negros: comprou 1 carta!"
        }
        "COMETA_METEORO" -> {
            aplicarDanoLp(paraJogador = !paraJogador, dano = 1200)
            val lpRival = if (paraJogador) lpOponente else lpJogador
            " Efeito de Dragão Negro Cometa Meteoro: causou 1200 de dano direto (LP rival: $lpRival)!"
        }
        "THOUSAND_EYES" -> {
            val alvo = campoRival.filter { !it.oculto && podeSerAlvoDeEfeito(it) }.maxByOrNull { it.atkAtual } ?: return ""
            val atkAbs = alvo.atkAtual
            val defAbs = alvo.defAtual
            destruirMonstro(alvo, doJogador = !paraJogador, destruidoPeloOponente = true)
            monstroFusao.atkBasePersonalizado = atkAbs
            monstroFusao.defBasePersonalizada = defAbs
            recalcularEfeitosContinuos()
            " Efeito de Mil-Olhos Restritos: absorveu ${alvo.cartaBase.nome} ($atkAbs ATK / $defAbs DEF)!"
        }
        "SUPREME_KING_ZARC" -> {
            val prot = tentarProtegerComStardust(!paraJogador, "o efeito de Rei Supremo Z-ARC")
            if (prot != null) return " $prot"
            val monstrosRival = campoRival.filter { !it.ehMensagemEspiritualMonstro }.toList()
            monstrosRival.forEach { destruirMonstro(it, doJogador = !paraJogador, destruidoPeloOponente = true) }
            destruirTodasBackrows(doJogador = !paraJogador)
            recalcularEfeitosContinuos()
            " Efeito de Rei Supremo Z-ARC: destruiu todas as cartas do campo do oponente!"
        }
        "CHIMERATECH_RAMPAGE" -> {
            var destruidas = 0
            repeat(2) {
                if (contarAlvosBackrow(doJogador = !paraJogador) > 0) {
                    if (destruirCartaBackrow(doJogador = !paraJogador, indiceUnificado = 0) != null) destruidas++
                }
            }
            if (destruidas > 0) " Efeito de Dragão Chimeratech Rampage: destruiu $destruidas Magia(s)/Armadilha(s) do oponente!" else ""
        }
        else -> ""
    }
}

internal fun PartidaYugiohLuna.executarFusaoEspelhoDoDragao(
    paraJogador: Boolean,
    receita: ReceitaFusaoYugioh,
    emAtaque: Boolean = true
): String {
    val campo = if (paraJogador) monstrosJogador else monstrosOponente
    val cemiterio = if (paraJogador) cemiterioJogador else cemiterioOponente
    val banidas = if (paraJogador) cartasBanidasJogador else cartasBanidasOponente
    val extra = if (paraJogador) extraDeckJogador else extraDeckOponente
    val invocadosCorretamente = if (paraJogador) idsExtraDeckInvocadosCorretamenteJogador else idsExtraDeckInvocadosCorretamenteOponente

    val nomesBanidos = mutableListOf<String>()
    val txtSaida = mutableListOf<String>()
    for (idMat in receita.idsMateriaisExigidos) {
        val noCem = cemiterio.firstOrNull { it.id == idMat }
        if (noCem != null) {
            cemiterio.remove(noCem)
            banidas.add(noCem)
            nomesBanidos.add(noCem.nome)
        } else {
            val emCampo = campo.first { !it.ehMensagemEspiritualMonstro && it.cartaBase.id == idMat }
            campo.remove(emCampo)
            val donoOrig = emCampo.donoOriginalEhJogador ?: paraJogador
            descartarMateriasXyzParaCemiterio(emCampo, donoEhJogador = donoOrig)
            limparEquipamentoNecrofearVinculado(emCampo)
            (if (donoOrig) cartasBanidasJogador else cartasBanidasOponente).add(emCampo.cartaBase)
            val az = dispararSaidaDeCampoAbsoluteZero(emCampo, controladorEhJogador = paraJogador)
            if (az.isNotBlank()) txtSaida.add(az)
            nomesBanidos.add(emCampo.cartaBase.nome)
        }
    }
    for (tipoMat in receita.tiposMateriaisExigidos) {
        val noCem = cemiterio.firstOrNull { it.tipo == TipoCartaYugioh.MONSTRO && it.tipoMonstro == tipoMat }
        if (noCem != null) {
            cemiterio.remove(noCem)
            banidas.add(noCem)
            nomesBanidos.add(noCem.nome)
        } else {
            val emCampo = campo.first { !it.ehMensagemEspiritualMonstro && it.cartaBase.tipoMonstro == tipoMat }
            campo.remove(emCampo)
            val donoOrig = emCampo.donoOriginalEhJogador ?: paraJogador
            descartarMateriasXyzParaCemiterio(emCampo, donoEhJogador = donoOrig)
            limparEquipamentoNecrofearVinculado(emCampo)
            (if (donoOrig) cartasBanidasJogador else cartasBanidasOponente).add(emCampo.cartaBase)
            val az = dispararSaidaDeCampoAbsoluteZero(emCampo, controladorEhJogador = paraJogador)
            if (az.isNotBlank()) txtSaida.add(az)
            nomesBanidos.add(emCampo.cartaBase.nome)
        }
    }

    val cartaFusao = extra.first { it.id == receita.idMonstroFusao }
    extra.remove(cartaFusao)
    val monstroFusao = MonstroEmCampoYugioh(
        cartaBase = cartaFusao,
        atkAtual = cartaFusao.atk,
        defAtual = cartaFusao.def,
        emAtaque = emAtaque,
        oculto = false,
        invocadoNesteTurno = true,
        mudouPosicaoNesteTurno = true,
        invocadoEspecialmente = true
    )
    campo.add(monstroFusao)
    recalcularEfeitosContinuos()
    val txtResp = verificarArmadilhasRespostaInvocacao(monstroFusao, paraJogador)
    val anulada = txtResp.contains("foi anulada")
    if (!anulada) {
        invocadosCorretamente.add(cartaFusao.id)
    }
    val txtEntrada = if (!anulada) aplicarEfeitosEntradaFusao(monstroFusao, paraJogador) else ""
    val txtSlifer = if (campo.contains(monstroFusao)) verificarEfeitoSliferOponenteNaInvocacao(monstroFusao, paraJogador) else ""
    verificarFimDeDuelo()
    return "Espelho do Dragão ativado! Baniu ${nomesBanidos.joinToString(" + ")} e Invocou por Fusão ${cartaFusao.nome} (${monstroFusao.atkAtual} ATK)!$txtResp$txtEntrada${txtSaida.joinToString("")}$txtSlifer"
}

/**
 * Invocação-Fusão oficial:
 * - Consome Polimerização + materiais exatos da mão/campo (por ID e/ou Tipo)
 * - Retira a Fusão do Deck Adicional (Extra Deck)
 * - Entra SEMPRE face para cima (Ataque ou Defesa face para cima)
 * - Não consome a Invocação Normal do turno
 */
fun PartidaYugiohLuna.executarFusao(
    paraJogador: Boolean,
    receita: ReceitaFusaoYugioh,
    emAtaque: Boolean
): ResultadoAcaoYugioh {
    if (dueloEncerrado) return ResultadoAcaoYugioh(false, "O duelo já foi encerrado.")
    if (paraJogador != vezDoJogador) return ResultadoAcaoYugioh(false, "Aguarde o seu turno.")
    if (faseAtual != FaseTurnoYugioh.FASE_PRINCIPAL) {
        return ResultadoAcaoYugioh(false, "Regra oficial: Invocação-Fusão só pode ser feita na Fase Principal.")
    }

    val disponiveis = obterFusoesPossiveis(paraJogador)
    if (disponiveis.none { it.idMonstroFusao == receita.idMonstroFusao }) {
        return ResultadoAcaoYugioh(false, "Não há materiais suficientes, Polimerização ou espaço no campo para fundir ${receita.nomeFusao}.")
    }

    val mao = if (paraJogador) maoJogador else maoOponente
    val campo = if (paraJogador) monstrosJogador else monstrosOponente
    val cemiterio = if (paraJogador) cemiterioJogador else cemiterioOponente
    val extra = if (paraJogador) extraDeckJogador else extraDeckOponente
    val invocadosCorretamente = if (paraJogador) idsExtraDeckInvocadosCorretamenteJogador else idsExtraDeckInvocadosCorretamenteOponente

    val poli = mao.first { it.codigoEfeito == "MAGIA_POLIMERIZACAO" }
    mao.remove(poli)
    cemiterio.add(poli)

    val nomesMateriais = mutableListOf<String>()
    val txtSaida = mutableListOf<String>()
    for (idMat in receita.idsMateriaisExigidos) {
        val emCampo = campo.firstOrNull { !it.ehMensagemEspiritualMonstro && it.cartaBase.id == idMat }
        if (emCampo != null) {
            campo.remove(emCampo)
            val donoOrig = emCampo.donoOriginalEhJogador ?: paraJogador
            descartarMateriasXyzParaCemiterio(emCampo, donoEhJogador = donoOrig)
            limparEquipamentoNecrofearVinculado(emCampo)
            (if (donoOrig) cemiterioJogador else cemiterioOponente).add(emCampo.cartaBase)
            val s = acionarEfeitoSanganSeAplicavel(emCampo.cartaBase, donoEhJogador = donoOrig)
            if (s.isNotBlank()) txtSaida.add(s)
            val pb = acionarEfeitoPedraBrancaSeAplicavel(emCampo.cartaBase, donoEhJogador = donoOrig)
            if (pb.isNotBlank()) txtSaida.add(pb)
            val az = dispararSaidaDeCampoAbsoluteZero(emCampo, controladorEhJogador = paraJogador)
            if (az.isNotBlank()) txtSaida.add(az)
            nomesMateriais.add(emCampo.cartaBase.nome)
        } else {
            val naMao = mao.first { it.id == idMat }
            mao.remove(naMao)
            cemiterio.add(naMao)
            nomesMateriais.add(naMao.nome)
        }
    }
    for (tipoMat in receita.tiposMateriaisExigidos) {
        val emCampo = campo.firstOrNull { !it.ehMensagemEspiritualMonstro && it.cartaBase.tipoMonstro == tipoMat }
        if (emCampo != null) {
            campo.remove(emCampo)
            val donoOrig = emCampo.donoOriginalEhJogador ?: paraJogador
            descartarMateriasXyzParaCemiterio(emCampo, donoEhJogador = donoOrig)
            limparEquipamentoNecrofearVinculado(emCampo)
            (if (donoOrig) cemiterioJogador else cemiterioOponente).add(emCampo.cartaBase)
            val s = acionarEfeitoSanganSeAplicavel(emCampo.cartaBase, donoEhJogador = donoOrig)
            if (s.isNotBlank()) txtSaida.add(s)
            val pb = acionarEfeitoPedraBrancaSeAplicavel(emCampo.cartaBase, donoEhJogador = donoOrig)
            if (pb.isNotBlank()) txtSaida.add(pb)
            val az = dispararSaidaDeCampoAbsoluteZero(emCampo, controladorEhJogador = paraJogador)
            if (az.isNotBlank()) txtSaida.add(az)
            nomesMateriais.add(emCampo.cartaBase.nome)
        } else {
            val naMao = mao.first { it.tipo == TipoCartaYugioh.MONSTRO && it.tipoMonstro == tipoMat }
            mao.remove(naMao)
            cemiterio.add(naMao)
            nomesMateriais.add(naMao.nome)
        }
    }

    val cartaFusao = extra.first { it.id == receita.idMonstroFusao }
    extra.remove(cartaFusao)

    val monstroFusao = MonstroEmCampoYugioh(
        cartaBase = cartaFusao,
        atkAtual = cartaFusao.atk,
        defAtual = cartaFusao.def,
        emAtaque = emAtaque,
        oculto = false, // Invocação-Especial / Fusão é SEMPRE face para cima!
        invocadoNesteTurno = true,
        mudouPosicaoNesteTurno = true,
        invocadoEspecialmente = true
    )
    campo.add(monstroFusao)
    ajustarSelecaoMao(paraJogador)
    recalcularEfeitosContinuos()
    val txtResp = verificarArmadilhasRespostaInvocacao(monstroFusao, paraJogador)
    val anulada = txtResp.contains("foi anulada")
    if (!anulada) {
        invocadosCorretamente.add(cartaFusao.id)
    }
    val txtEntrada = if (!anulada) aplicarEfeitosEntradaFusao(monstroFusao, paraJogador) else ""
    val txtSlifer = if (campo.contains(monstroFusao)) verificarEfeitoSliferOponenteNaInvocacao(monstroFusao, paraJogador) else ""
    verificarFimDeDuelo()

    val posTxt = if (emAtaque) "Ataque (${monstroFusao.atkAtual} ATK)" else "Defesa face para cima (${monstroFusao.defAtual} DEF)"
    return ResultadoAcaoYugioh(
        sucesso = true,
        mensagem = "Invocação-Fusão do Deck Adicional! Fundiu ${nomesMateriais.joinToString(" + ")} e invocou ${cartaFusao.nome} em $posTxt!$txtResp$txtEntrada${txtSaida.joinToString("")}$txtSlifer",
        somAplausos = txtResp.isBlank(),
        somPositivo = txtResp.isBlank(),
        somNegativo = txtResp.isNotBlank()
    )
}
