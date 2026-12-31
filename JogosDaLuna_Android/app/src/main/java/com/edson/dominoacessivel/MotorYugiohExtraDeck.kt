package com.edson.dominoacessivel

import com.edson.dominoacessivel.PartidaYugiohLuna.Companion.MAX_ZONAS_MAGIA_ARMADILHA
import kotlin.random.Random

/**
 * Extensões oficiais para Invocações do Deck Adicional (Sincro, Xyz, Link),
 * Invocação-Pêndulo e efeitos Virar (Flip) no motor de Yu-Gi-Oh!.
 */

// ============================================================================
// 1. INVOCAÇÃO-SINCRO (1 Regulador + 1 ou mais não-Reguladores = Nível exato)
// ============================================================================

internal fun encontrarCombinacaoSincro(
    campo: List<MonstroEmCampoYugioh>,
    nivelAlvo: Int
): List<MonstroEmCampoYugioh>? {
    val elegiveis = campo.filter { !it.oculto && !it.ehMensagemEspiritualMonstro && !it.cartaBase.ehXyz && !it.cartaBase.ehLink }
    val reguladores = elegiveis.filter { it.cartaBase.ehRegulador }
    val naoReguladores = elegiveis.filter { !it.cartaBase.ehRegulador }
    if (reguladores.isEmpty() || naoReguladores.isEmpty()) return null

    // 1 Regulador + 1 não-Regulador
    for (reg in reguladores) {
        for (naoReg in naoReguladores) {
            if (reg.cartaBase.nivel + naoReg.cartaBase.nivel == nivelAlvo) {
                return listOf(reg, naoReg)
            }
        }
    }
    // 1 Regulador + 2 não-Reguladores
    if (naoReguladores.size >= 2) {
        for (reg in reguladores) {
            for (i in naoReguladores.indices) {
                for (j in (i + 1) until naoReguladores.size) {
                    if (reg.cartaBase.nivel + naoReguladores[i].cartaBase.nivel + naoReguladores[j].cartaBase.nivel == nivelAlvo) {
                        return listOf(reg, naoReguladores[i], naoReguladores[j])
                    }
                }
            }
        }
    }
    return null
}

fun PartidaYugiohLuna.obterSincrosPossiveis(paraJogador: Boolean): List<CartaYugioh> {
    val campo = if (paraJogador) monstrosJogador else monstrosOponente
    val extra = if (paraJogador) extraDeckJogador else extraDeckOponente
    val limZonas = limiteZonasMonstro(paraJogador)
    return extra.filter { c ->
        if (!c.ehSincro) return@filter false
        val mat = encontrarCombinacaoSincro(campo, c.nivel) ?: return@filter false
        (campo.size - mat.size) < limZonas
    }.distinctBy { it.id }
}

fun PartidaYugiohLuna.executarInvocacaoSincro(
    paraJogador: Boolean,
    cartaSincro: CartaYugioh,
    emAtaque: Boolean = true
): ResultadoAcaoYugioh {
    if (dueloEncerrado) return ResultadoAcaoYugioh(false, "O duelo já foi encerrado.")
    if (paraJogador != vezDoJogador) return ResultadoAcaoYugioh(false, "Aguarde o seu turno.")
    if (faseAtual != FaseTurnoYugioh.FASE_PRINCIPAL) {
        return ResultadoAcaoYugioh(false, "Regra oficial: Invocação-Sincro só pode ser feita na Fase Principal.")
    }
    if (!cartaSincro.ehSincro) return ResultadoAcaoYugioh(false, "${cartaSincro.nome} não é um Monstro Sincro.")

    val campo = if (paraJogador) monstrosJogador else monstrosOponente
    val extra = if (paraJogador) extraDeckJogador else extraDeckOponente
    val invCorretos = if (paraJogador) idsExtraDeckInvocadosCorretamenteJogador else idsExtraDeckInvocadosCorretamenteOponente

    val noExtra = extra.firstOrNull { it.id == cartaSincro.id }
        ?: return ResultadoAcaoYugioh(false, "${cartaSincro.nome} não está disponível no Deck Adicional.")
    val materiais = encontrarCombinacaoSincro(campo, noExtra.nivel)
        ?: return ResultadoAcaoYugioh(false, "Faltam 1 monstro Regulador e 1 ou mais não-Reguladores cuja soma dos níveis seja ${noExtra.nivel}.")

    val nomesMat = materiais.map { it.cartaBase.nome }
    val txtSangan = mutableListOf<String>()
    materiais.forEach { m ->
        campo.remove(m)
        val donoOrig = m.donoOriginalEhJogador ?: paraJogador
        descartarMateriasXyzParaCemiterio(m, donoEhJogador = donoOrig)
        (if (donoOrig) cemiterioJogador else cemiterioOponente).add(m.cartaBase)
        limparEquipamentoNecrofearVinculado(m)
        val s = acionarEfeitoSanganSeAplicavel(m.cartaBase, donoEhJogador = donoOrig)
        if (s.isNotBlank()) txtSangan.add(s)
        val pb = acionarEfeitoPedraBrancaSeAplicavel(m.cartaBase, donoEhJogador = donoOrig)
        if (pb.isNotBlank()) txtSangan.add(pb)
        val az = dispararSaidaDeCampoAbsoluteZero(m, controladorEhJogador = paraJogador)
        if (az.isNotBlank()) txtSangan.add(az)
    }

    extra.remove(noExtra)
    val novoSincro = MonstroEmCampoYugioh(
        cartaBase = noExtra,
        atkAtual = noExtra.atk,
        defAtual = noExtra.def,
        emAtaque = emAtaque,
        oculto = false,
        invocadoNesteTurno = true,
        mudouPosicaoNesteTurno = true,
        invocadoEspecialmente = true
    )
    campo.add(novoSincro)
    recalcularEfeitosContinuos()

    val txtResp = verificarArmadilhasRespostaInvocacao(novoSincro, paraJogador)
    val invocacaoAnulada = txtResp.contains("foi anulada")
    if (!invocacaoAnulada) {
        invCorretos.add(noExtra.id)
    }

    var txtExtra = ""
    if (!invocacaoAnulada && campo.contains(novoSincro) && !temDrenarHabilidadesAtivo()) {
        when (noExtra.codigoEfeito) {
            "SINCRO_BLACK_ROSE" -> if (contarAlvosBackrow(doJogador = !paraJogador) > 0) {
                val relatos = destruirTodasBackrows(doJogador = !paraJogador)
                if (relatos.isNotEmpty()) {
                    txtExtra = " Efeito do Dragão da Rosa Negra: destruiu todas as Magias e Armadilhas do oponente!"
                }
            }
            "SINCRO_BARONNE" -> {
                val campoRival = if (paraJogador) monstrosOponente else monstrosJogador
                val alvoM = campoRival.filter { podeSerAlvoDeEfeito(it) }.maxByOrNull { it.atkAtual }
                if (alvoM != null) {
                    val prot = tentarProtegerComStardust(!paraJogador, "o efeito de Baronne de Fleur")
                    txtExtra = if (prot != null) {
                        " $prot"
                    } else {
                        destruirMonstro(alvoM, doJogador = !paraJogador, destruidoPeloOponente = true)
                        " Efeito de Baronne de Fleur: destruiu ${alvoM.cartaBase.nome} do oponente!"
                    }
                } else if (contarAlvosBackrow(doJogador = !paraJogador) > 0) {
                    val relato = destruirCartaBackrow(doJogador = !paraJogador, indiceUnificado = 0)
                    if (relato != null) txtExtra = " Efeito de Baronne de Fleur: $relato"
                }
            }
            "SINCRO_TRISHULA" -> {
                val campoRival = if (paraJogador) monstrosOponente else monstrosJogador
                val alvoM = campoRival.filter { !it.ehMensagemEspiritualMonstro }.maxByOrNull { it.atkAtual }
                if (alvoM != null) {
                    campoRival.remove(alvoM)
                    val donoOrig = alvoM.donoOriginalEhJogador ?: !paraJogador
                    descartarMateriasXyzParaCemiterio(alvoM, donoEhJogador = donoOrig)
                    limparEquipamentoNecrofearVinculado(alvoM)
                    (if (donoOrig) cartasBanidasJogador else cartasBanidasOponente).add(alvoM.cartaBase)
                    val txtAbs = dispararSaidaDeCampoAbsoluteZero(alvoM, controladorEhJogador = !paraJogador)
                    recalcularEfeitosContinuos()
                    txtExtra = " Efeito de Trishula: baniu ${alvoM.cartaBase.nome} do campo do oponente!$txtAbs"
                } else if (contarAlvosBackrow(doJogador = !paraJogador) > 0) {
                    val relato = destruirCartaBackrow(doJogador = !paraJogador, indiceUnificado = 0, banirEmVezDeDestruir = true)
                    if (relato != null) txtExtra = " Efeito de Trishula: $relato"
                }
            }
            "SINCRO_ANCIENT_FAIRY" -> {
                if (paraJogador) lpJogador += 1000 else lpOponente += 1000
                val lpAtual = if (paraJogador) lpJogador else lpOponente
                txtExtra = " Efeito de Dragão Fada Antigo: recuperou 1000 LP (LP: $lpAtual)!"
            }
            "SINCRO_FORMULA" -> {
                val c = comprarCarta(paraJogador)
                txtExtra = if (paraJogador && c != null) {
                    " Efeito de Fórmula Sincron: comprou ${c.nome}!"
                } else {
                    " Efeito de Fórmula Sincron: comprou 1 carta!"
                }
            }
        }
    }
    val txtSlifer = if (campo.contains(novoSincro)) verificarEfeitoSliferOponenteNaInvocacao(novoSincro, paraJogador) else ""
    verificarFimDeDuelo()

    return ResultadoAcaoYugioh(
        sucesso = true,
        mensagem = "Invocação-Sincro! Sintonizou ${nomesMat.joinToString(" + ")} (soma ${noExtra.nivel}) e invocou ${noExtra.nome} (${novoSincro.atkAtual} ATK)!$txtResp$txtExtra${txtSangan.joinToString("")}$txtSlifer",
        somPositivo = txtResp.isBlank(),
        somNegativo = txtResp.isNotBlank(),
        somAplausos = txtResp.isBlank()
    )
}

// ============================================================================
// 2. INVOCAÇÃO-XYZ (2 monstros de mesmo Nível == Classe do Xyz)
// ============================================================================

internal fun encontrarMateriaisXyz(
    campo: List<MonstroEmCampoYugioh>,
    cartaXyz: CartaYugioh
): List<MonstroEmCampoYugioh>? {
    val elegiveis = campo.filter { !it.oculto && !it.ehMensagemEspiritualMonstro && !it.cartaBase.ehXyz && !it.cartaBase.ehLink }
        .sortedBy { it.atkAtual }
    if (cartaXyz.codigoEfeito == "XYZ_ZEUS") {
        // AA-ZEUS: 2 monstros Nível 12, ou 2 monstros de mesmo Nível 8 ou 10
        for (nv in listOf(12, 10, 8)) {
            val par = elegiveis.filter { it.cartaBase.nivel == nv }.take(2)
            if (par.size >= 2) return par
        }
        return null
    }
    if (cartaXyz.classeXyz <= 0) return null
    val mesmoNivel = elegiveis.filter { it.cartaBase.nivel == cartaXyz.classeXyz }.take(2)
    return if (mesmoNivel.size >= 2) mesmoNivel else null
}

fun PartidaYugiohLuna.obterXyzPossiveis(paraJogador: Boolean): List<CartaYugioh> {
    val campo = if (paraJogador) monstrosJogador else monstrosOponente
    val extra = if (paraJogador) extraDeckJogador else extraDeckOponente
    val limZonas = limiteZonasMonstro(paraJogador)

    return extra.filter { c ->
        if (!c.ehXyz || c.classeXyz <= 0) return@filter false
        val mat = encontrarMateriaisXyz(campo, c) ?: return@filter false
        (campo.size - mat.size) < limZonas
    }.distinctBy { it.id }
}

fun PartidaYugiohLuna.executarInvocacaoXyz(
    paraJogador: Boolean,
    cartaXyz: CartaYugioh,
    emAtaque: Boolean = true
): ResultadoAcaoYugioh {
    if (dueloEncerrado) return ResultadoAcaoYugioh(false, "O duelo já foi encerrado.")
    if (paraJogador != vezDoJogador) return ResultadoAcaoYugioh(false, "Aguarde o seu turno.")
    if (faseAtual != FaseTurnoYugioh.FASE_PRINCIPAL) {
        return ResultadoAcaoYugioh(false, "Regra oficial: Invocação-Xyz só pode ser feita na Fase Principal.")
    }
    if (!cartaXyz.ehXyz) return ResultadoAcaoYugioh(false, "${cartaXyz.nome} não é um Monstro Xyz.")

    val campo = if (paraJogador) monstrosJogador else monstrosOponente
    val extra = if (paraJogador) extraDeckJogador else extraDeckOponente
    val invCorretos = if (paraJogador) idsExtraDeckInvocadosCorretamenteJogador else idsExtraDeckInvocadosCorretamenteOponente

    val noExtra = extra.firstOrNull { it.id == cartaXyz.id }
        ?: return ResultadoAcaoYugioh(false, "${cartaXyz.nome} não está disponível no Deck Adicional.")
    val materiais = encontrarMateriaisXyz(campo, noExtra)
        ?: return ResultadoAcaoYugioh(false, "Regra oficial: ${noExtra.nome} (Classe ${noExtra.classeXyz}) exige 2 monstros de Nível ${noExtra.classeXyz} face para cima no campo.")

    val nomesMat = materiais.map { it.cartaBase.nome }
    val cartasSobrep = mutableListOf<CartaYugioh>()
    materiais.forEach { m ->
        campo.remove(m)
        limparEquipamentoNecrofearVinculado(m)
        cartasSobrep.add(m.cartaBase)
    }
    extra.remove(noExtra)

    val novoXyz = MonstroEmCampoYugioh(
        cartaBase = noExtra,
        atkAtual = noExtra.atk,
        defAtual = noExtra.def,
        emAtaque = emAtaque,
        oculto = false,
        invocadoNesteTurno = true,
        mudouPosicaoNesteTurno = true,
        invocadoEspecialmente = true,
        materiasXyz = cartasSobrep.size,
        cartasMateriasXyz = cartasSobrep
    )
    campo.add(novoXyz)
    recalcularEfeitosContinuos()
    val txtResp = verificarArmadilhasRespostaInvocacao(novoXyz, paraJogador)
    if (!txtResp.contains("foi anulada")) {
        invCorretos.add(noExtra.id)
    }
    val txtSlifer = if (campo.contains(novoXyz)) verificarEfeitoSliferOponenteNaInvocacao(novoXyz, paraJogador) else ""
    verificarFimDeDuelo()

    return ResultadoAcaoYugioh(
        sucesso = true,
        mensagem = "Invocação-Xyz! Sobrepôs ${nomesMat.joinToString(" e ")} para invocar ${noExtra.nome} com ${novoXyz.materiasXyz} matérias Xyz (${novoXyz.atkAtual} ATK)!$txtResp$txtSlifer",
        somPositivo = txtResp.isBlank(),
        somNegativo = txtResp.isNotBlank(),
        somAplausos = txtResp.isBlank()
    )
}

fun PartidaYugiohLuna.usarEfeitoXyzDesassociar(paraJogador: Boolean, indiceAlvo: Int = 0): ResultadoAcaoYugioh {
    if (dueloEncerrado) return ResultadoAcaoYugioh(false, "O duelo já foi encerrado.")
    if (paraJogador != vezDoJogador) return ResultadoAcaoYugioh(false, "Aguarde o seu turno.")
    if (faseAtual != FaseTurnoYugioh.FASE_PRINCIPAL) {
        return ResultadoAcaoYugioh(false, "Efeitos de ignição Xyz só podem ser ativados na Fase Principal.")
    }
    if (temDrenarHabilidadesAtivo()) {
        return ResultadoAcaoYugioh(false, "Drenar Habilidades está ativo: efeitos de monstros em campo estão anulados.")
    }
    val campo = if (paraJogador) monstrosJogador else monstrosOponente
    val campoRival = if (paraJogador) monstrosOponente else monstrosJogador
    val cemProprio = if (paraJogador) cemiterioJogador else cemiterioOponente
    val xyz = campo.firstOrNull {
        !it.oculto && it.cartaBase.ehXyz && it.materiasXyz > 0 && !it.usouEfeitoNesteTurno &&
            it.cartaBase.codigoEfeito in setOf(
                "XYZ_REBELLION", "XYZ_LEVIATHAN", "XYZ_101",
                "XYZ_ZEUS", "XYZ_CYBER_NOVA", "XYZ_GUSTAV_MAX", "XYZ_CASTEL"
            )
    } ?: return ResultadoAcaoYugioh(false, "Não há Monstro Xyz com matéria disponível para ativar efeito neste turno.")

    fun desassociar(qtd: Int) {
        repeat(qtd) {
            if (xyz.materiasXyz > 0) xyz.materiasXyz--
            if (xyz.cartasMateriasXyz.isNotEmpty()) {
                cemProprio.add(xyz.cartasMateriasXyz.removeAt(0))
            }
        }
    }

    return when (xyz.cartaBase.codigoEfeito) {
        "XYZ_REBELLION" -> {
            val alvos = campoRival.filter { !it.oculto && podeSerAlvoDeEfeito(it) }
            if (alvos.isEmpty()) {
                return ResultadoAcaoYugioh(false, "Não há monstro face para cima elegível do oponente para Dragão Xyz da Rebelião Negra.")
            }
            val alvo = alvos.getOrNull(indiceAlvo.coerceIn(0, alvos.lastIndex)) ?: alvos.first()
            val metade = alvo.atkAtual / 2
            alvo.modificadorPermanenteAtk -= metade
            xyz.modificadorPermanenteAtk += metade
            desassociar(1)
            xyz.usouEfeitoNesteTurno = true
            recalcularEfeitosContinuos()
            ResultadoAcaoYugioh(
                true,
                "Efeito Xyz de Dragão Xyz da Rebelião Negra! Desassociou 1 matéria (restam ${xyz.materiasXyz}): ${alvo.cartaBase.nome} perdeu $metade de ATK (${alvo.atkAtual} ATK) e Rebelião Negra subiu para ${xyz.atkAtual} ATK!",
                somPositivo = true
            )
        }
        "XYZ_LEVIATHAN" -> {
            desassociar(1)
            xyz.usouEfeitoNesteTurno = true
            xyz.modificadorPermanenteAtk += 500
            recalcularEfeitosContinuos()
            ResultadoAcaoYugioh(
                true,
                "Efeito Xyz de Número 17: Dragão Leviatã! Desassociou 1 matéria (restam ${xyz.materiasXyz}) e ganhou +500 ATK (agora ${xyz.atkAtual} ATK)!",
                somPositivo = true
            )
        }
        "XYZ_101" -> {
            if (xyz.materiasXyz < 2) {
                return ResultadoAcaoYugioh(false, "Número 101: Arca da Honra Silenciosa exige 2 matérias Xyz para ativar seu efeito.")
            }
            val alvos = campoRival.filter { !it.oculto && it.emAtaque && podeSerAlvoDeEfeito(it) }
            if (alvos.isEmpty()) {
                return ResultadoAcaoYugioh(false, "Não há monstro em Posição de Ataque do oponente elegível para Número 101.")
            }
            val alvo = alvos.getOrNull(indiceAlvo.coerceIn(0, alvos.lastIndex)) ?: alvos.first()
            desassociar(2)
            xyz.usouEfeitoNesteTurno = true
            destruirMonstro(alvo, doJogador = !paraJogador, destruidoPeloOponente = true)
            ResultadoAcaoYugioh(
                true,
                "Efeito Xyz de Número 101: Arca da Honra Silenciosa! Desassociou 2 matérias e eliminou ${alvo.cartaBase.nome}!",
                somPositivo = true
            )
        }
        "XYZ_ZEUS" -> {
            if (xyz.materiasXyz < 2) {
                return ResultadoAcaoYugioh(false, "AA-ZEUS exige 2 matérias Xyz para limpar o campo do oponente.")
            }
            val alvosM = campoRival.filter { !it.ehMensagemEspiritualMonstro }.toList()
            val temBack = contarAlvosBackrow(doJogador = !paraJogador) > 0
            if (alvosM.isEmpty() && !temBack) {
                return ResultadoAcaoYugioh(false, "O oponente não controla cartas para enviar ao Cemitério com AA-ZEUS.")
            }
            desassociar(2)
            xyz.usouEfeitoNesteTurno = true
            alvosM.forEach { destruirMonstro(it, doJogador = !paraJogador, destruidoPeloOponente = true) }
            destruirTodasBackrows(doJogador = !paraJogador)
            recalcularEfeitosContinuos()
            verificarFimDeDuelo()
            ResultadoAcaoYugioh(
                true,
                "Efeito Xyz de Arsenal Divino AA-ZEUS! Desassociou 2 matérias e limpou todas as cartas do campo do oponente!",
                somPositivo = true,
                somAplausos = true
            )
        }
        "XYZ_CYBER_NOVA" -> {
            desassociar(1)
            xyz.usouEfeitoNesteTurno = true
            val cyberCem = cemProprio.firstOrNull { it.id == 51 }
            if (cyberCem != null && campo.size < limiteZonasMonstro(paraJogador)) {
                cemProprio.remove(cyberCem)
                val rev = MonstroEmCampoYugioh(
                    cartaBase = cyberCem,
                    atkAtual = cyberCem.atk,
                    defAtual = cyberCem.def,
                    emAtaque = true,
                    oculto = false,
                    invocadoNesteTurno = true,
                    mudouPosicaoNesteTurno = true,
                    invocadoEspecialmente = true
                )
                campo.add(rev)
                recalcularEfeitosContinuos()
                val txtResp = verificarArmadilhasRespostaInvocacao(rev, paraJogador)
                ResultadoAcaoYugioh(
                    true,
                    "Efeito Xyz de Dragão Cibernético Nova! Desassociou 1 matéria (restam ${xyz.materiasXyz}) e reviveu Dragão Cibernético (2100 ATK) do Cemitério!$txtResp",
                    somPositivo = true
                )
            } else {
                xyz.bonusTemporarioAtkFimTurno += 2100
                recalcularEfeitosContinuos()
                ResultadoAcaoYugioh(
                    true,
                    "Efeito Xyz de Dragão Cibernético Nova! Desassociou 1 matéria (restam ${xyz.materiasXyz}) e ganhou +2100 ATK até o final do turno (${xyz.atkAtual} ATK)!",
                    somPositivo = true
                )
            }
        }
        "XYZ_GUSTAV_MAX" -> {
            desassociar(1)
            xyz.usouEfeitoNesteTurno = true
            aplicarDanoLp(paraJogador = !paraJogador, dano = 2000)
            verificarFimDeDuelo()
            val lpRival = if (paraJogador) lpOponente else lpJogador
            ResultadoAcaoYugioh(
                true,
                "Efeito Xyz de Gustav Max! Desassociou 1 matéria (restam ${xyz.materiasXyz}) e causou 2000 de dano direto ao oponente (LP rival: $lpRival)!",
                somPositivo = true,
                somAplausos = true
            )
        }
        "XYZ_CASTEL" -> {
            if (xyz.materiasXyz < 2) {
                return ResultadoAcaoYugioh(false, "Castel, o Mosqueteiro Celeste exige 2 matérias Xyz para devolver 1 carta ao Deck.")
            }
            val alvos = campoRival.filter { !it.oculto && podeSerAlvoDeEfeito(it) }
            if (alvos.isEmpty()) {
                return ResultadoAcaoYugioh(false, "Não há monstro face para cima elegível do oponente para Castel.")
            }
            val alvo = alvos.getOrNull(indiceAlvo.coerceIn(0, alvos.lastIndex)) ?: alvos.first()
            desassociar(2)
            xyz.usouEfeitoNesteTurno = true
            campoRival.remove(alvo)
            val donoOrig = alvo.donoOriginalEhJogador ?: !paraJogador
            descartarMateriasXyzParaCemiterio(alvo, donoEhJogador = donoOrig)
            limparEquipamentoNecrofearVinculado(alvo)
            if (alvo.cartaBase.pertenceAoDeckAdicional) {
                (if (donoOrig) extraDeckJogador else extraDeckOponente).add(alvo.cartaBase)
            } else {
                val deckDono = if (donoOrig) deckJogador else deckOponente
                deckDono.add(alvo.cartaBase)
                deckDono.shuffle(Random(System.nanoTime()))
            }
            val txtAbs = dispararSaidaDeCampoAbsoluteZero(alvo, controladorEhJogador = !paraJogador)
            recalcularEfeitosContinuos()
            ResultadoAcaoYugioh(
                true,
                "Efeito Xyz de Castel, o Mosqueteiro Celeste! Desassociou 2 matérias e embaralhou ${alvo.cartaBase.nome} de volta no Deck!$txtAbs",
                somPositivo = true
            )
        }
        else -> ResultadoAcaoYugioh(false, "Este Monstro Xyz não possui efeito ativo na Fase Principal.")
    }
}

// ============================================================================
// 3. INVOCAÇÃO-LINK (Sem DEF, sempre em Ataque face para cima)
// ============================================================================

internal fun encontrarCombinacaoLinkRating(
    elegiveis: List<MonstroEmCampoYugioh>,
    alvoRating: Int
): List<MonstroEmCampoYugioh>? {
    // 1 monstro só vale para Link-1
    if (alvoRating == 1) {
        return elegiveis.firstOrNull()?.let { listOf(it) }
    }
    // 2 monstros: cada monstro Link pode contar como 1 ou como seu valorLink
    for (i in elegiveis.indices) {
        for (j in (i + 1) until elegiveis.size) {
            val a = elegiveis[i]
            val b = elegiveis[j]
            val optsA = if (a.cartaBase.ehLink && a.cartaBase.valorLink > 1) listOf(1, a.cartaBase.valorLink) else listOf(1)
            val optsB = if (b.cartaBase.ehLink && b.cartaBase.valorLink > 1) listOf(1, b.cartaBase.valorLink) else listOf(1)
            if (optsA.any { va -> optsB.any { vb -> va + vb == alvoRating } }) {
                return listOf(a, b)
            }
        }
    }
    // 3 monstros: soma exata == alvoRating (ex.: 1+1+1 = 3, ou Link-2 + 1 + 1 = 4)
    if (elegiveis.size >= 3) {
        for (i in elegiveis.indices) {
            for (j in (i + 1) until elegiveis.size) {
                for (k in (j + 1) until elegiveis.size) {
                    val a = elegiveis[i]
                    val b = elegiveis[j]
                    val c = elegiveis[k]
                    val oA = if (a.cartaBase.ehLink && a.cartaBase.valorLink > 1) listOf(1, a.cartaBase.valorLink) else listOf(1)
                    val oB = if (b.cartaBase.ehLink && b.cartaBase.valorLink > 1) listOf(1, b.cartaBase.valorLink) else listOf(1)
                    val oC = if (c.cartaBase.ehLink && c.cartaBase.valorLink > 1) listOf(1, c.cartaBase.valorLink) else listOf(1)
                    if (oA.any { va -> oB.any { vb -> oC.any { vc -> va + vb + vc == alvoRating } } }) {
                        return listOf(a, b, c)
                    }
                }
            }
        }
    }
    return null
}

internal fun encontrarMateriaisLink(
    campo: List<MonstroEmCampoYugioh>,
    cartaLink: CartaYugioh
): List<MonstroEmCampoYugioh>? {
    val elegiveis = campo.filter { !it.oculto && !it.ehMensagemEspiritualMonstro }.sortedBy { it.atkAtual }
    return when (cartaLink.codigoEfeito) {
        "LINK_SPIDER" -> {
            // Exige 1 Monstro Normal
            val normal = elegiveis.firstOrNull { it.cartaBase.categoriaOficial == CategoriaCartaYugioh.MONSTRO_NORMAL }
            normal?.let { listOf(it) }
        }
        "LINK_LINKURIBOH" -> {
            // Regra oficial: exige 1 monstro de Nível 1
            val nv1 = elegiveis.firstOrNull { !it.cartaBase.ehXyz && !it.cartaBase.ehLink && it.cartaBase.nivel == 1 }
            nv1?.let { listOf(it) }
        }
        "LINK_PHOENIX" -> {
            // Exige 2 monstros com nomes diferentes
            val distintos = elegiveis.distinctBy { it.cartaBase.id }
            if (distintos.size >= 2) distintos.take(2) else null
        }
        else -> {
            val req = cartaLink.valorLink.coerceAtLeast(1)
            encontrarCombinacaoLinkRating(elegiveis, req)
                ?: if (req >= 4 && elegiveis.size >= 3) {
                    // Adaptação Speed Duel (3 zonas de monstro): permite Link-4 com 3 monstros em campo
                    elegiveis.take(3)
                } else {
                    null
                }
        }
    }
}

fun PartidaYugiohLuna.obterLinksPossiveis(paraJogador: Boolean): List<CartaYugioh> {
    val campo = if (paraJogador) monstrosJogador else monstrosOponente
    val extra = if (paraJogador) extraDeckJogador else extraDeckOponente
    val limZonas = limiteZonasMonstro(paraJogador)
    return extra.filter { c ->
        if (!c.ehLink) return@filter false
        val mat = encontrarMateriaisLink(campo, c) ?: return@filter false
        (campo.size - mat.size) < limZonas
    }.distinctBy { it.id }
}

fun PartidaYugiohLuna.executarInvocacaoLink(
    paraJogador: Boolean,
    cartaLink: CartaYugioh
): ResultadoAcaoYugioh {
    if (dueloEncerrado) return ResultadoAcaoYugioh(false, "O duelo já foi encerrado.")
    if (paraJogador != vezDoJogador) return ResultadoAcaoYugioh(false, "Aguarde o seu turno.")
    if (faseAtual != FaseTurnoYugioh.FASE_PRINCIPAL) {
        return ResultadoAcaoYugioh(false, "Regra oficial: Invocação-Link só pode ser feita na Fase Principal.")
    }
    if (!cartaLink.ehLink) return ResultadoAcaoYugioh(false, "${cartaLink.nome} não é um Monstro Link.")

    val campo = if (paraJogador) monstrosJogador else monstrosOponente
    val extra = if (paraJogador) extraDeckJogador else extraDeckOponente
    val invCorretos = if (paraJogador) idsExtraDeckInvocadosCorretamenteJogador else idsExtraDeckInvocadosCorretamenteOponente

    val noExtra = extra.firstOrNull { it.id == cartaLink.id }
        ?: return ResultadoAcaoYugioh(false, "${cartaLink.nome} não está disponível no Deck Adicional.")
    val materiais = encontrarMateriaisLink(campo, noExtra)
        ?: return ResultadoAcaoYugioh(false, "Faltam monstros materiais elegíveis em campo para Invocar-Link ${noExtra.nome} (Link-${noExtra.valorLink}).")

    val nomesMat = materiais.map { it.cartaBase.nome }
    val txtSangan = mutableListOf<String>()
    materiais.forEach { m ->
        campo.remove(m)
        val donoOrig = m.donoOriginalEhJogador ?: paraJogador
        descartarMateriasXyzParaCemiterio(m, donoEhJogador = donoOrig)
        (if (donoOrig) cemiterioJogador else cemiterioOponente).add(m.cartaBase)
        limparEquipamentoNecrofearVinculado(m)
        val s = acionarEfeitoSanganSeAplicavel(m.cartaBase, donoEhJogador = donoOrig)
        if (s.isNotBlank()) txtSangan.add(s)
        val pb = acionarEfeitoPedraBrancaSeAplicavel(m.cartaBase, donoEhJogador = donoOrig)
        if (pb.isNotBlank()) txtSangan.add(pb)
        val az = dispararSaidaDeCampoAbsoluteZero(m, controladorEhJogador = paraJogador)
        if (az.isNotBlank()) txtSangan.add(az)
    }

    extra.remove(noExtra)
    val novoLink = MonstroEmCampoYugioh(
        cartaBase = noExtra,
        atkAtual = noExtra.atk,
        defAtual = 0,
        emAtaque = true, // Regra oficial: Monstros Link SEMPRE ficam em Ataque face para cima!
        oculto = false,
        invocadoNesteTurno = true,
        mudouPosicaoNesteTurno = true,
        invocadoEspecialmente = true
    )
    campo.add(novoLink)
    recalcularEfeitosContinuos()

    val txtResp = verificarArmadilhasRespostaInvocacao(novoLink, paraJogador)
    val invocacaoAnulada = txtResp.contains("foi anulada")
    if (!invocacaoAnulada) {
        invCorretos.add(noExtra.id)
    }

    var txtExtra = ""
    if (!invocacaoAnulada && campo.contains(novoLink) && !temDrenarHabilidadesAtivo()) {
        when (noExtra.codigoEfeito) {
            "LINK_PHOENIX" -> if (contarAlvosBackrow(doJogador = !paraJogador) > 0) {
                val idxAlvo = if (paraJogador) indiceAlvoBackrowSelecionado.coerceIn(0, contarAlvosBackrow(false) - 1) else 0
                val relato = destruirCartaBackrow(doJogador = !paraJogador, indiceUnificado = idxAlvo)
                if (relato != null) {
                    txtExtra = " Efeito de Cavaleiro Pesadelo Fênix: $relato"
                }
            }
            "LINK_ACCESSCODE" -> {
                novoLink.modificadorPermanenteAtk += 2000
                recalcularEfeitosContinuos()
                txtExtra = " Efeito de Accesscode Talker: ganhou +2000 ATK (${novoLink.atkAtual} ATK)!"
            }
            "LINK_FIREWALL" -> {
                val campoRival = if (paraJogador) monstrosOponente else monstrosJogador
                val alvo = campoRival.filter { podeSerAlvoDeEfeito(it) }.maxByOrNull { it.atkAtual }
                if (alvo != null) {
                    campoRival.remove(alvo)
                    val donoOrig = alvo.donoOriginalEhJogador ?: !paraJogador
                    descartarMateriasXyzParaCemiterio(alvo, donoEhJogador = donoOrig)
                    limparEquipamentoNecrofearVinculado(alvo)
                    if (alvo.cartaBase.pertenceAoDeckAdicional) {
                        (if (donoOrig) extraDeckJogador else extraDeckOponente).add(alvo.cartaBase)
                    } else {
                        (if (donoOrig) maoJogador else maoOponente).add(alvo.cartaBase)
                    }
                    val txtAbs = dispararSaidaDeCampoAbsoluteZero(alvo, controladorEhJogador = !paraJogador)
                    txtExtra = " Efeito de Firewall Dragon: devolveu ${alvo.cartaBase.nome} à mão do dono!$txtAbs"
                }
            }
            "LINK_SPIDER" -> {
                val maoP = if (paraJogador) maoJogador else maoOponente
                if (campo.size < limiteZonasMonstro(paraJogador)) {
                    val normalNv4 = maoP.filter {
                        it.categoriaOficial == CategoriaCartaYugioh.MONSTRO_NORMAL && it.nivel in 1..4
                    }.maxByOrNull { it.atk }
                    if (normalNv4 != null) {
                        maoP.remove(normalNv4)
                        ajustarSelecaoMao(paraJogador)
                        campo.add(
                            MonstroEmCampoYugioh(
                                cartaBase = normalNv4,
                                atkAtual = normalNv4.atk,
                                defAtual = normalNv4.def,
                                emAtaque = true,
                                oculto = false,
                                invocadoNesteTurno = true,
                                mudouPosicaoNesteTurno = true,
                                invocadoEspecialmente = true
                            )
                        )
                        recalcularEfeitosContinuos()
                        txtExtra = " Efeito de Aranha Link: Invocou Especialmente ${normalNv4.nome} (${normalNv4.atk} ATK) da mão!"
                    }
                }
            }
            "LINK_UNICORN" -> {
                val campoRival = if (paraJogador) monstrosOponente else monstrosJogador
                val alvo = campoRival.filter { podeSerAlvoDeEfeito(it) }.maxByOrNull { it.atkAtual }
                if (alvo != null) {
                    campoRival.remove(alvo)
                    val donoOrig = alvo.donoOriginalEhJogador ?: !paraJogador
                    descartarMateriasXyzParaCemiterio(alvo, donoEhJogador = donoOrig)
                    limparEquipamentoNecrofearVinculado(alvo)
                    if (alvo.cartaBase.pertenceAoDeckAdicional) {
                        (if (donoOrig) extraDeckJogador else extraDeckOponente).add(alvo.cartaBase)
                    } else {
                        val deckDono = if (donoOrig) deckJogador else deckOponente
                        deckDono.add(alvo.cartaBase)
                        deckDono.shuffle(Random(System.nanoTime()))
                    }
                    val txtAbs = dispararSaidaDeCampoAbsoluteZero(alvo, controladorEhJogador = !paraJogador)
                    recalcularEfeitosContinuos()
                    txtExtra = " Efeito de Cavaleiro Pesadelo Unicórnio: embaralhou ${alvo.cartaBase.nome} de volta no Deck!$txtAbs"
                }
            }
            "LINK_SELENE" -> {
                val cemP = if (paraJogador) cemiterioJogador else cemiterioOponente
                if (campo.size < limiteZonasMonstro(paraJogador)) {
                    val magoCem = cemP.filter {
                        it.tipo == TipoCartaYugioh.MONSTRO && it.tipoMonstro == TipoMonstroYugioh.MAGO && podeSerRevividoPorRenascimento(it, paraJogador)
                    }.maxByOrNull { it.atk }
                    if (magoCem != null) {
                        cemP.remove(magoCem)
                        campo.add(
                            MonstroEmCampoYugioh(
                                cartaBase = magoCem,
                                atkAtual = magoCem.atk,
                                defAtual = magoCem.def,
                                emAtaque = true,
                                oculto = false,
                                invocadoNesteTurno = true,
                                mudouPosicaoNesteTurno = true,
                                invocadoEspecialmente = true
                            )
                        )
                        recalcularEfeitosContinuos()
                        txtExtra = " Efeito de Selene: reviveu ${magoCem.nome} (${magoCem.atk} ATK) do Cemitério!"
                    }
                }
            }
            "LINK_SP" -> {
                val campoRival = if (paraJogador) monstrosOponente else monstrosJogador
                val alvoM = campoRival.filter { podeSerAlvoDeEfeito(it) }.maxByOrNull { it.atkAtual }
                if (alvoM != null) {
                    campoRival.remove(alvoM)
                    val donoOrig = alvoM.donoOriginalEhJogador ?: !paraJogador
                    descartarMateriasXyzParaCemiterio(alvoM, donoEhJogador = donoOrig)
                    limparEquipamentoNecrofearVinculado(alvoM)
                    (if (donoOrig) cartasBanidasJogador else cartasBanidasOponente).add(alvoM.cartaBase)
                    val txtAbs = dispararSaidaDeCampoAbsoluteZero(alvoM, controladorEhJogador = !paraJogador)
                    recalcularEfeitosContinuos()
                    txtExtra = " Efeito de S:P Pequeno Cavaleiro: baniu ${alvoM.cartaBase.nome} do campo do oponente!$txtAbs"
                } else if (contarAlvosBackrow(doJogador = !paraJogador) > 0) {
                    val relato = destruirCartaBackrow(doJogador = !paraJogador, indiceUnificado = 0, banirEmVezDeDestruir = true)
                    if (relato != null) txtExtra = " Efeito de S:P Pequeno Cavaleiro: $relato"
                }
            }
        }
    }
    val txtSlifer = if (campo.contains(novoLink)) verificarEfeitoSliferOponenteNaInvocacao(novoLink, paraJogador) else ""
    verificarFimDeDuelo()

    return ResultadoAcaoYugioh(
        sucesso = true,
        mensagem = "Invocação-Link! Enviou ${nomesMat.joinToString(" + ")} ao Cemitério e invocou ${noExtra.nome} (Link-${noExtra.valorLink}, ${novoLink.atkAtual} ATK)!$txtResp$txtExtra${txtSangan.joinToString("")}$txtSlifer",
        somPositivo = txtResp.isBlank(),
        somNegativo = txtResp.isNotBlank(),
        somAplausos = txtResp.isBlank()
    )
}

// ============================================================================
// 4. ESCALAS PÊNDULO E INVOCAÇÃO-PÊNDULO
// ============================================================================

fun PartidaYugiohLuna.ativarEscalaPendulo(paraJogador: Boolean, indiceMao: Int): ResultadoAcaoYugioh {
    if (dueloEncerrado) return ResultadoAcaoYugioh(false, "O duelo já foi encerrado.")
    if (paraJogador != vezDoJogador) return ResultadoAcaoYugioh(false, "Aguarde o seu turno.")
    if (faseAtual != FaseTurnoYugioh.FASE_PRINCIPAL) {
        return ResultadoAcaoYugioh(false, "Escalas Pêndulo só podem ser ativadas na Fase Principal.")
    }
    val mao = if (paraJogador) maoJogador else maoOponente
    val zonas = if (paraJogador) zonasMagiaArmadilhaJogador else zonasMagiaArmadilhaOponente
    if (indiceMao !in mao.indices) return ResultadoAcaoYugioh(false, "Carta inválida na mão.")
    val carta = mao[indiceMao]
    if (!carta.ehPendulo) return ResultadoAcaoYugioh(false, "${carta.nome} não é um Monstro Pêndulo.")
    val escalasAtuais = zonas.count { it.ehEscalaPendulo }
    if (escalasAtuais >= 2) {
        return ResultadoAcaoYugioh(false, "Você já possui 2 Escalas Pêndulo ativas em campo.")
    }
    if (zonas.size >= MAX_ZONAS_MAGIA_ARMADILHA) {
        return ResultadoAcaoYugioh(false, "Suas Zonas de Magia e Armadilha estão ocupadas para ativar uma Escala Pêndulo.")
    }
    mao.removeAt(indiceMao)
    ajustarSelecaoMao(paraJogador)
    zonas.add(
        CartaBackrowEmCampoYugioh(
            carta = carta,
            oculta = false,
            turnoColocada = turnoNumero,
            ehEscalaPendulo = true
        )
    )
    val faixa = obterFaixaEscalaPendulo(paraJogador)
    val txtFaixa = if (faixa != null) {
        " Agora você pode fazer Invocação-Pêndulo de monstros de Nível ${faixa.first} até ${faixa.second}!"
    } else {
        " Ative mais 1 Monstro Pêndulo para completar as 2 Escalas."
    }
    return ResultadoAcaoYugioh(true, "${carta.nome} ativado como Escala Pêndulo ${carta.escalaPendulo}!$txtFaixa", somPositivo = true)
}

fun PartidaYugiohLuna.obterFaixaEscalaPendulo(paraJogador: Boolean): Pair<Int, Int>? {
    val zonas = if (paraJogador) zonasMagiaArmadilhaJogador else zonasMagiaArmadilhaOponente
    val escalas = zonas.filter { it.ehEscalaPendulo && !it.oculta }.map { it.carta.escalaPendulo }
    if (escalas.size < 2) return null
    val menor = escalas.min()
    val maior = escalas.max()
    if (maior - menor < 2) return null
    return (menor + 1) to (maior - 1)
}

fun PartidaYugiohLuna.executarInvocacaoPendulo(paraJogador: Boolean): ResultadoAcaoYugioh {
    if (dueloEncerrado) return ResultadoAcaoYugioh(false, "O duelo já foi encerrado.")
    if (paraJogador != vezDoJogador) return ResultadoAcaoYugioh(false, "Aguarde o seu turno.")
    if (faseAtual != FaseTurnoYugioh.FASE_PRINCIPAL) {
        return ResultadoAcaoYugioh(false, "Invocação-Pêndulo só pode ser feita na Fase Principal.")
    }
    if (usouInvocacaoPenduloNoTurno) {
        return ResultadoAcaoYugioh(false, "Regra oficial: você só pode realizar 1 Invocação-Pêndulo por turno.")
    }
    val faixa = obterFaixaEscalaPendulo(paraJogador)
        ?: return ResultadoAcaoYugioh(false, "Você precisa de 2 Escalas Pêndulo ativas com níveis entre elas (exemplo: Escala 1 e Escala 8).")
    val mao = if (paraJogador) maoJogador else maoOponente
    val campo = if (paraJogador) monstrosJogador else monstrosOponente
    val limZonas = limiteZonasMonstro(paraJogador)
    val espaco = limZonas - campo.size
    if (espaco <= 0) {
        return ResultadoAcaoYugioh(false, "Não há Zona de Monstro livre para Invocação-Pêndulo.")
    }
    val elegiveis = mao.filter { c ->
        c.tipo == TipoCartaYugioh.MONSTRO &&
            !c.pertenceAoDeckAdicional &&
            !c.ehRitual &&
            !c.ehEspirito &&
            !c.ehToon &&
            !c.ehDeusEgipcio &&
            c.codigoEfeito !in setOf("LAVA_GOLEM", "NECROFEAR", "IRMAS_HARPIA") &&
            c.nivel in faixa.first..faixa.second
    }.sortedByDescending { it.atk }.take(espaco)

    if (elegiveis.isEmpty()) {
        return ResultadoAcaoYugioh(false, "Não há monstros elegíveis na sua mão com Nível entre ${faixa.first} e ${faixa.second}.")
    }

    val nomesInv = mutableListOf<String>()
    val extrasSlifer = mutableListOf<String>()
    for (c in elegiveis) {
        mao.remove(c)
        val m = MonstroEmCampoYugioh(
            cartaBase = c,
            atkAtual = c.atk,
            defAtual = c.def,
            emAtaque = true,
            oculto = false,
            invocadoNesteTurno = true,
            mudouPosicaoNesteTurno = true,
            invocadoEspecialmente = true
        )
        campo.add(m)
        nomesInv.add(c.nome)
        val r = verificarArmadilhasRespostaInvocacao(m, paraJogador)
        if (r.isNotBlank()) extrasSlifer.add(r)
        val s = if (campo.contains(m)) verificarEfeitoSliferOponenteNaInvocacao(m, paraJogador) else ""
        if (s.isNotBlank()) extrasSlifer.add(s)
    }
    usouInvocacaoPenduloNoTurno = true
    ajustarSelecaoMao(paraJogador)
    recalcularEfeitosContinuos()
    verificarFimDeDuelo()

    return ResultadoAcaoYugioh(
        sucesso = true,
        mensagem = "Invocação-Pêndulo (Níveis ${faixa.first} a ${faixa.second})! Invocou Especialmente: ${nomesInv.joinToString(", ")}!${extrasSlifer.joinToString("")}",
        somPositivo = true,
        somAplausos = true
    )
}

// ============================================================================
// 5. EFEITOS VIRAR (FLIP) — Man-Eater Bug, Mago da Fé, Soldado Pinguim
// ============================================================================

internal fun PartidaYugiohLuna.acionarEfeitoVirar(
    monstro: MonstroEmCampoYugioh,
    donoEhJogador: Boolean
): String {
    if (!monstro.cartaBase.ehVirar) return ""
    val campoRival = if (donoEhJogador) monstrosOponente else monstrosJogador
    val maoRival = if (donoEhJogador) maoOponente else maoJogador
    val maoDono = if (donoEhJogador) maoJogador else maoOponente
    val cemDono = if (donoEhJogador) cemiterioJogador else cemiterioOponente

    return when (monstro.cartaBase.codigoEfeito) {
        "VIRAR_MAN_EATER" -> {
            val alvo = campoRival.filter { podeSerAlvoDeEfeito(it) }.maxByOrNull { it.atkAtual } ?: return ""
            destruirMonstro(alvo, doJogador = !donoEhJogador, destruidoPeloOponente = true)
            " Efeito VIRAR de Inseto Devorador de Homens: destruiu ${alvo.cartaBase.nome}!"
        }
        "VIRAR_MAGO_FE" -> {
            val magia = cemDono.lastOrNull { it.tipo == TipoCartaYugioh.MAGIA && !it.ehMensagemEspiritual } ?: return ""
            cemDono.remove(magia)
            maoDono.add(magia)
            recalcularEfeitosContinuos()
            " Efeito VIRAR de Mago da Fé: recuperou ${magia.nome} do Cemitério para a mão!"
        }
        "VIRAR_PINGUIM" -> {
            val alvo = campoRival.filter { podeSerAlvoDeEfeito(it) }.maxByOrNull { it.atkAtual } ?: return ""
            campoRival.remove(alvo)
            val donoOrig = alvo.donoOriginalEhJogador ?: !donoEhJogador
            descartarMateriasXyzParaCemiterio(alvo, donoEhJogador = donoOrig)
            limparEquipamentoNecrofearVinculado(alvo)
            if (alvo.cartaBase.pertenceAoDeckAdicional) {
                (if (donoOrig) extraDeckJogador else extraDeckOponente).add(alvo.cartaBase)
            } else {
                (if (donoOrig) maoJogador else maoOponente).add(alvo.cartaBase)
            }
            val txtAbs = dispararSaidaDeCampoAbsoluteZero(alvo, controladorEhJogador = !donoEhJogador)
            recalcularEfeitosContinuos()
            " Efeito VIRAR de Soldado Pinguim: devolveu ${alvo.cartaBase.nome} para a mão do dono!$txtAbs"
        }
        else -> ""
    }
}
