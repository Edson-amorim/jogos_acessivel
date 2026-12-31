package com.edson.dominoacessivel

import com.edson.dominoacessivel.PartidaYugiohLuna.Companion.MAX_ZONAS_MAGIA_ARMADILHA
import com.edson.dominoacessivel.PartidaYugiohLuna.Companion.MAX_ZONAS_MONSTRO
import kotlin.random.Random

/**
 * Combate unificado seguindo todas as regras oficiais da Konami:
 * - Sem ataque no Turno 1
 * - Entra automaticamente na Fase de Batalha
 * - Armadilhas apenas se baixadas em turno anterior e sem Jinzo
 * - Parede de Espelhos (Contínua, 1/2 ATK só no combate), Máscara da Fraqueza (-700 até End Phase)
 * - Arranha-Céu (+1000 ATK para Herói Elemental apenas no cálculo de dano contra ATK maior)
 * - Ataque direto de monstros Toon com Mundo Toon ativo
 * - Kuriboh descartado da mão anula todo o dano de batalha
 * - Escolha de alvo específico
 */
fun PartidaYugiohLuna.resolverAtaqueJogador(
    mJog: MonstroEmCampoYugioh,
    alvo: MonstroEmCampoYugioh? = null,
    ataqueDiretoToon: Boolean = false,
    resultadoMoedaSantuario: Boolean? = null
): ResultadoAtaqueYugioh {
    return resolverAtaqueUnificado(
        atacanteEhJogador = true,
        atacante = mJog,
        alvoEspecifico = alvo,
        ataqueDiretoToon = ataqueDiretoToon,
        resultadoMoedaSantuario = resultadoMoedaSantuario
    )
}

fun PartidaYugiohLuna.resolverAtaqueOponente(
    mIa: MonstroEmCampoYugioh,
    alvo: MonstroEmCampoYugioh? = null,
    ataqueDiretoToon: Boolean = false,
    resultadoMoedaSantuario: Boolean? = null
): ResultadoAtaqueYugioh {
    return resolverAtaqueUnificado(
        atacanteEhJogador = false,
        atacante = mIa,
        alvoEspecifico = alvo,
        ataqueDiretoToon = ataqueDiretoToon,
        resultadoMoedaSantuario = resultadoMoedaSantuario
    )
}

internal fun PartidaYugiohLuna.resolverAtaqueUnificado(
    atacanteEhJogador: Boolean,
    atacante: MonstroEmCampoYugioh,
    alvoEspecifico: MonstroEmCampoYugioh?,
    ataqueDiretoToon: Boolean,
    resultadoMoedaSantuario: Boolean? = null
): ResultadoAtaqueYugioh {
    val campoAtacante = if (atacanteEhJogador) monstrosJogador else monstrosOponente
    val campoDefensor = if (atacanteEhJogador) monstrosOponente else monstrosJogador
    val zonasDefensor = if (atacanteEhJogador) zonasMagiaArmadilhaOponente else zonasMagiaArmadilhaJogador
    val cemiterioDefensor = if (atacanteEhJogador) cemiterioOponente else cemiterioJogador
    val maoDefensor = if (atacanteEhJogador) maoOponente else maoJogador
    val nomeDefensor = if (atacanteEhJogador) nomeOponente else nomeJogador

    if (!campoAtacante.contains(atacante) || atacante.ehMensagemEspiritualMonstro) {
        return ResultadoAtaqueYugioh(false, "Monstro atacante não pode declarar ataque.")
    }
    if (!atacante.emAtaque) {
        return ResultadoAtaqueYugioh(false, "${atacante.cartaBase.nome} está em Posição de Defesa. Mude para Ataque antes de atacar.")
    }
    if (atacante.bloqueadoAtacarNesteTurno) {
        return ResultadoAtaqueYugioh(false, "${atacante.cartaBase.nome} não pode atacar neste turno devido ao seu efeito.")
    }
    if (obterTurnosEspadasAtivas(doJogador = !atacanteEhJogador) > 0) {
        return ResultadoAtaqueYugioh(false, "Ataque bloqueado pelas Espadas da Luz Reveladora!")
    }
    if (turnoNumero == 1) {
        return ResultadoAtaqueYugioh(false, "Regra oficial de Yu-Gi-Oh!: Não é permitido atacar no Turno 1 do duelo! Encerre seu turno.")
    }
    if (atacante.jaAtacouNesteTurno) {
        return ResultadoAtaqueYugioh(false, "${atacante.cartaBase.nome} já atacou neste turno.")
    }
    val defensoresAtacaveisPre = campoDefensor.filter { !it.ehMensagemEspiritualMonstro }
    if (atacante.cartaBase.codigoEfeito == "BUSTER_DESTRUIDOR_DRAGOES" && defensoresAtacaveisPre.isEmpty()) {
        return ResultadoAtaqueYugioh(false, "Regra oficial: Buster Blader, o Espadachim Destruidor de Dragões não pode atacar diretamente.")
    }
    // Regras oficiais de Monstros Toon clássicos: enjoo de invocação e custo de 500 LP para atacar
    if (atacante.cartaBase.ehToon) {
        if (atacante.invocadoNesteTurno) {
            return ResultadoAtaqueYugioh(false, "Regra oficial Toon: ${atacante.cartaBase.nome} não pode atacar no turno em que foi invocado.")
        }
        val lpAtacante = if (atacanteEhJogador) lpJogador else lpOponente
        if (lpAtacante < 500) {
            return ResultadoAtaqueYugioh(false, "Regra oficial Toon: você precisa pagar 500 LP para declarar ataque com ${atacante.cartaBase.nome}, mas tem apenas $lpAtacante LP.")
        }
    }

    faseAtual = FaseTurnoYugioh.FASE_BATALHA
    atacante.jaAtacouNesteTurno = true
    val prefixos = mutableListOf<String>()

    if (atacante.cartaBase.ehToon) {
        aplicarDanoLp(paraJogador = atacanteEhJogador, dano = 500)
        prefixos.add("Custo Toon: pagos 500 LP para declarar ataque com ${atacante.cartaBase.nome}.")
    }

    val drenado = temDrenarHabilidadesAtivo()

    // Efeito de Diabound Kernel ao declarar ataque (+600 ATK)
    if (!drenado && !atacante.oculto && atacante.cartaBase.codigoEfeito == "DIABOUND") {
        atacante.modificadorPermanenteAtk += 600
        recalcularEfeitosContinuos()
        prefixos.add("Efeito de Diabound Kernel: ganhou 600 de Ataque ao atacar (${atacante.atkAtual} ATK)!")
    }

    // Efeito oficial de Santuário Negro (Dark Sanctuary) do defensor ao declarar ataque:
    // Gira moeda; se sair cara, nega o ataque e causa metade do ATK do atacante como dano ao atacante!
    val campoMagiaDefensor = if (atacanteEhJogador) magiaCampoOponente else magiaCampoJogador
    if (campoMagiaDefensor?.codigoEfeito == "MAGIA_SANTUARIO_NEGRO") {
        val deuCara = resultadoMoedaSantuario ?: Random.nextBoolean()
        if (deuCara) {
            val danoSantuario = atacante.atkAtual / 2
            aplicarDanoLp(paraJogador = atacanteEhJogador, dano = danoSantuario)
            verificarFimDeDuelo()
            val lpAtk = if (atacanteEhJogador) lpJogador else lpOponente
            return ResultadoAtaqueYugioh(
                sucesso = true,
                mensagem = "Santuário Negro de $nomeDefensor tirou cara na moeda! O ataque de ${atacante.cartaBase.nome} foi anulado e causou $danoSantuario de dano (LP: $lpAtk)!",
                somPositivo = !atacanteEhJogador,
                somNegativo = atacanteEhJogador
            )
        } else {
            prefixos.add("Santuário Negro de $nomeDefensor tirou coroa na moeda e o ataque prosseguiu.")
        }
    }

    // Verifica Armadilhas de resposta a ataque do defensor (respeitando Jinzo, Decreto Real, Golem de Mecanismo Antigo, Dragão Tirano de Olhos Azuis, turnoColocada < turnoNumero)
    val temJinzo = temJinzoEmCampo()
    val bloqueioMecanismoAntigo = !drenado && atacante.cartaBase.codigoEfeito == "ANCIENT_GEAR_GOLEM"
    val imuneArmadilhas = !drenado && atacante.cartaBase.codigoEfeito == "BLUE_EYES_TYRANT"
    var metadePorParedeEspelhos = false
    if (imuneArmadilhas && zonasDefensor.any { it.carta.tipo == TipoCartaYugioh.ARMADILHA }) {
        prefixos.add("Efeito de Dragão Tirano de Olhos Azuis: imune a cartas de Armadilha durante este ataque!")
    } else if (bloqueioMecanismoAntigo && zonasDefensor.any { it.carta.tipo == TipoCartaYugioh.ARMADILHA }) {
        prefixos.add("Efeito de Golem de Mecanismo Antigo: o oponente não pode ativar Armadilhas durante este ataque!")
    } else if (temJinzo && zonasDefensor.any { it.carta.tipo == TipoCartaYugioh.ARMADILHA }) {
        prefixos.add("${obterMotivoBloqueioArmadilhas()} ativo: armadilhas anuladas!")
    } else if (!temJinzo) {
        // 1. Armadilhas reativas ocultas elegíveis baixadas em turno anterior (nunca trava em carta inelegível na Zona 1!)
        val temTributoTrevasVirus = campoDefensor.any { !it.ehMensagemEspiritualMonstro && it.cartaBase.ehTrevas && it.atkAtual <= 1000 }
        val ehAtaqueDiretoPrevio = campoDefensor.none { !it.ehMensagemEspiritualMonstro }
        val temAtacanteNaoLink = campoAtacante.any { !it.ehMensagemEspiritualMonstro && it.emAtaque && !it.cartaBase.ehLink }
        val armAtivavel = zonasDefensor.firstOrNull { z ->
            z.oculta &&
                z.carta.tipo == TipoCartaYugioh.ARMADILHA &&
                z.turnoColocada < turnoNumero &&
                when (z.carta.codigoEfeito) {
                    "ARM_FORCA_ESPELHO" -> true
                    "ARM_FORCA_FLAMEJANTE" -> true
                    "ARM_FORCA_AFOGADORA" -> ehAtaqueDiretoPrevio
                    "ARM_CILINDRO" -> podeSerAlvoDeEfeito(atacante)
                    "ARM_ESCUDO_DRENANTE" -> podeSerAlvoDeEfeito(atacante)
                    "ARM_ANEL_DESTRUICAO" -> podeSerAlvoDeEfeito(atacante)
                    "ARM_PRISAO_DIMENSIONAL" -> podeSerAlvoDeEfeito(atacante)
                    "ARM_VIRUS_KAIBA" -> temTributoTrevasVirus && atacante.atkAtual >= 1500
                    "ARM_MASCARA_FRAQUEZA" -> podeSerAlvoDeEfeito(atacante)
                    "ARM_PAREDE" -> true
                    "ARM_SAKURETSU" -> podeSerAlvoDeEfeito(atacante)
                    "ARM_EVACUACAO" -> podeSerAlvoDeEfeito(atacante)
                    "ARM_IMPERMANENCIA" -> podeSerAlvoDeEfeito(atacante)
                    "ARM_FORCA_TREMULA" -> temAtacanteNaoLink
                    "ARM_EVENLY_MATCHED" -> campoAtacante.size > campoDefensor.size
                    else -> false
                }
        }
        if (armAtivavel != null) {
            // Verifica se o atacante possui a Armadilha de Resposta Sete Ferramentas do Bandido pronta (paga 1000 LP para anular!)
            val zonasAtacante = if (atacanteEhJogador) zonasMagiaArmadilhaJogador else zonasMagiaArmadilhaOponente
            val cemAtacante = if (atacanteEhJogador) cemiterioJogador else cemiterioOponente
            val lpAtkAtual = if (atacanteEhJogador) lpJogador else lpOponente
            val seteFerramentas = zonasAtacante.firstOrNull {
                it.oculta && it.carta.codigoEfeito == "ARM_SETE_FERRAMENTAS" && it.turnoColocada < turnoNumero
            }
            if (seteFerramentas != null && lpAtkAtual > 1000) {
                aplicarDanoLp(paraJogador = atacanteEhJogador, dano = 1000)
                zonasAtacante.remove(seteFerramentas)
                cemAtacante.add(seteFerramentas.carta)
                zonasDefensor.remove(armAtivavel)
                cemiterioDefensor.add(armAtivavel.carta)
                prefixos.add("Armadilha de Resposta Sete Ferramentas do Bandido ativada (pagando 1000 LP)! Anulou e destruiu ${armAtivavel.carta.nome} de $nomeDefensor!")
            } else when (armAtivavel.carta.codigoEfeito) {
                "ARM_FORCA_ESPELHO" -> {
                    zonasDefensor.remove(armAtivavel)
                    cemiterioDefensor.add(armAtivavel.carta)
                    val protStardust = tentarProtegerComStardust(donoProtegidoEhJogador = atacanteEhJogador, descricaoEfeito = "Força Espelho de $nomeDefensor")
                    if (protStardust != null) {
                        prefixos.add(protStardust)
                    } else {
                        val atacantesEmAtaque = campoAtacante.filter { !it.ehMensagemEspiritualMonstro && it.emAtaque && it.cartaBase.codigoEfeito != "BLUE_EYES_TYRANT" }.toList()
                        atacantesEmAtaque.forEach { destruirMonstro(it, doJogador = atacanteEhJogador, destruidoPeloOponente = true) }
                        val nomes = atacantesEmAtaque.joinToString(", ") { it.cartaBase.nome }
                        verificarFimDeDuelo()
                        return ResultadoAtaqueYugioh(
                            sucesso = true,
                            mensagem = "$nomeDefensor ativou Força Espelho! Todos os monstros em Ataque foram destruídos: $nomes!",
                            somPositivo = !atacanteEhJogador,
                            somNegativo = atacanteEhJogador
                        )
                    }
                }
                "ARM_CILINDRO" -> {
                    zonasDefensor.remove(armAtivavel)
                    cemiterioDefensor.add(armAtivavel.carta)
                    val dano = atacante.atkAtual
                    aplicarDanoLp(paraJogador = atacanteEhJogador, dano = dano)
                    verificarFimDeDuelo()
                    return ResultadoAtaqueYugioh(
                        sucesso = true,
                        mensagem = "$nomeDefensor ativou Cilindro Mágico! O ataque de ${atacante.cartaBase.nome} foi anulado e causou $dano de dano de volta!",
                        somPositivo = !atacanteEhJogador,
                        somNegativo = atacanteEhJogador
                    )
                }
                "ARM_VIRUS_KAIBA" -> {
                    val resVirus = ativarVirusEsmagadorDeCartas(paraJogador = !atacanteEhJogador)
                    if (resVirus.sucesso && !campoAtacante.contains(atacante)) {
                        return ResultadoAtaqueYugioh(
                            sucesso = true,
                            mensagem = "$nomeDefensor respondeu com ${resVirus.mensagem}",
                            somPositivo = !atacanteEhJogador,
                            somNegativo = atacanteEhJogador
                        )
                    } else if (resVirus.sucesso) {
                        prefixos.add(resVirus.mensagem)
                    }
                }
                "ARM_MASCARA_FRAQUEZA" -> {
                    zonasDefensor.remove(armAtivavel)
                    cemiterioDefensor.add(armAtivavel.carta)
                    atacante.bonusTemporarioAtkFimTurno -= 700
                    recalcularEfeitosContinuos()
                    prefixos.add("$nomeDefensor ativou Máscara da Fraqueza! ${atacante.cartaBase.nome} perdeu 700 ATK até o final do turno (${atacante.atkAtual} ATK)!")
                }
                "ARM_PAREDE" -> {
                    armAtivavel.oculta = false
                    metadePorParedeEspelhos = true
                    prefixos.add("Parede de Espelhos de $nomeDefensor foi ativada e cortou o ATK de ${atacante.cartaBase.nome} pela metade durante o cálculo de dano!")
                }
                "ARM_SAKURETSU" -> {
                    zonasDefensor.remove(armAtivavel)
                    cemiterioDefensor.add(armAtivavel.carta)
                    val protStardust = tentarProtegerComStardust(donoProtegidoEhJogador = atacanteEhJogador, descricaoEfeito = "Armadura Sakuretsu de $nomeDefensor")
                    if (protStardust != null) {
                        prefixos.add(protStardust)
                    } else {
                        destruirMonstro(atacante, doJogador = atacanteEhJogador, destruidoPeloOponente = true)
                        verificarFimDeDuelo()
                        return ResultadoAtaqueYugioh(
                            sucesso = true,
                            mensagem = "$nomeDefensor ativou Armadura Sakuretsu! ${atacante.cartaBase.nome} foi destruído ao atacar!",
                            somPositivo = !atacanteEhJogador,
                            somNegativo = atacanteEhJogador
                        )
                    }
                }
                "ARM_EVACUACAO" -> {
                    zonasDefensor.remove(armAtivavel)
                    cemiterioDefensor.add(armAtivavel.carta)
                    campoAtacante.remove(atacante)
                    val donoOrig = atacante.donoOriginalEhJogador ?: atacanteEhJogador
                    descartarMateriasXyzParaCemiterio(atacante, donoEhJogador = donoOrig)
                    limparEquipamentoNecrofearVinculado(atacante)
                    if (atacante.cartaBase.pertenceAoDeckAdicional) {
                        (if (donoOrig) extraDeckJogador else extraDeckOponente).add(atacante.cartaBase)
                    } else {
                        (if (donoOrig) maoJogador else maoOponente).add(atacante.cartaBase)
                    }
                    val txtAbs = dispararSaidaDeCampoAbsoluteZero(atacante, controladorEhJogador = atacanteEhJogador)
                    recalcularEfeitosContinuos()
                    return ResultadoAtaqueYugioh(
                        sucesso = true,
                        mensagem = "$nomeDefensor ativou Dispositivo de Evacuação Obrigatória! ${atacante.cartaBase.nome} foi devolvido à mão do dono!$txtAbs",
                        somPositivo = !atacanteEhJogador,
                        somNegativo = atacanteEhJogador
                    )
                }
                "ARM_ESCUDO_DRENANTE" -> {
                    zonasDefensor.remove(armAtivavel)
                    cemiterioDefensor.add(armAtivavel.carta)
                    val cura = atacante.atkAtual
                    if (atacanteEhJogador) lpOponente += cura else lpJogador += cura
                    return ResultadoAtaqueYugioh(
                        sucesso = true,
                        mensagem = "$nomeDefensor ativou Escudo Drenante! O ataque de ${atacante.cartaBase.nome} foi anulado e $nomeDefensor recuperou $cura LP!",
                        somPositivo = !atacanteEhJogador,
                        somNegativo = atacanteEhJogador
                    )
                }
                "ARM_ANEL_DESTRUICAO" -> {
                    zonasDefensor.remove(armAtivavel)
                    cemiterioDefensor.add(armAtivavel.carta)
                    val protStardust = tentarProtegerComStardust(donoProtegidoEhJogador = atacanteEhJogador, descricaoEfeito = "Anel da Destruição de $nomeDefensor")
                    if (protStardust != null) {
                        prefixos.add(protStardust)
                    } else {
                        val danoAnel = atacante.atkAtual
                        destruirMonstro(atacante, doJogador = atacanteEhJogador, destruidoPeloOponente = true)
                        aplicarDanoLp(paraJogador = true, dano = danoAnel)
                        aplicarDanoLp(paraJogador = false, dano = danoAnel)
                        verificarFimDeDuelo()
                        return ResultadoAtaqueYugioh(
                            sucesso = true,
                            mensagem = "$nomeDefensor ativou Anel da Destruição! ${atacante.cartaBase.nome} explodiu causando $danoAnel de dano a ambos os duelistas!",
                            somPositivo = !atacanteEhJogador,
                            somNegativo = atacanteEhJogador
                        )
                    }
                }
                "ARM_PRISAO_DIMENSIONAL" -> {
                    zonasDefensor.remove(armAtivavel)
                    cemiterioDefensor.add(armAtivavel.carta)
                    campoAtacante.remove(atacante)
                    val donoOrig = atacante.donoOriginalEhJogador ?: atacanteEhJogador
                    descartarMateriasXyzParaCemiterio(atacante, donoEhJogador = donoOrig)
                    limparEquipamentoNecrofearVinculado(atacante)
                    (if (donoOrig) cartasBanidasJogador else cartasBanidasOponente).add(atacante.cartaBase)
                    val txtAbs = dispararSaidaDeCampoAbsoluteZero(atacante, controladorEhJogador = atacanteEhJogador)
                    recalcularEfeitosContinuos()
                    return ResultadoAtaqueYugioh(
                        sucesso = true,
                        mensagem = "$nomeDefensor ativou Prisão Dimensional! ${atacante.cartaBase.nome} foi BANIDO diretamente!$txtAbs",
                        somPositivo = !atacanteEhJogador,
                        somNegativo = atacanteEhJogador
                    )
                }
                "ARM_FORCA_AFOGADORA" -> {
                    zonasDefensor.remove(armAtivavel)
                    cemiterioDefensor.add(armAtivavel.carta)
                    val emAtk = campoAtacante.filter { !it.ehMensagemEspiritualMonstro && it.emAtaque && it.cartaBase.codigoEfeito != "BLUE_EYES_TYRANT" }.toList()
                    var embaralhouJog = false
                    var embaralhouOp = false
                    emAtk.forEach {
                        campoAtacante.remove(it)
                        val donoOrig = it.donoOriginalEhJogador ?: atacanteEhJogador
                        descartarMateriasXyzParaCemiterio(it, donoEhJogador = donoOrig)
                        limparEquipamentoNecrofearVinculado(it)
                        if (it.cartaBase.pertenceAoDeckAdicional) {
                            (if (donoOrig) extraDeckJogador else extraDeckOponente).add(it.cartaBase)
                        } else {
                            (if (donoOrig) deckJogador else deckOponente).add(it.cartaBase)
                            if (donoOrig) embaralhouJog = true else embaralhouOp = true
                        }
                        dispararSaidaDeCampoAbsoluteZero(it, controladorEhJogador = atacanteEhJogador)
                    }
                    if (embaralhouJog) deckJogador.shuffle(Random(System.nanoTime()))
                    if (embaralhouOp) deckOponente.shuffle(Random(System.nanoTime() + 3))
                    recalcularEfeitosContinuos()
                    return ResultadoAtaqueYugioh(
                        sucesso = true,
                        mensagem = "$nomeDefensor ativou Força Espelho Afogadora! Todos os monstros em Ataque foram embaralhados de volta no Deck!",
                        somPositivo = !atacanteEhJogador,
                        somNegativo = atacanteEhJogador
                    )
                }
                "ARM_FORCA_FLAMEJANTE" -> {
                    zonasDefensor.remove(armAtivavel)
                    cemiterioDefensor.add(armAtivavel.carta)
                    val protStardust = tentarProtegerComStardust(donoProtegidoEhJogador = atacanteEhJogador, descricaoEfeito = "Força Espelho Flamejante de $nomeDefensor")
                    if (protStardust != null) {
                        prefixos.add(protStardust)
                    } else {
                        val emAtk = campoAtacante.filter { !it.ehMensagemEspiritualMonstro && it.emAtaque && it.cartaBase.codigoEfeito != "BLUE_EYES_TYRANT" }.toList()
                        val danoTotal = emAtk.sumOf { it.atkAtual } / 2
                        emAtk.forEach { destruirMonstro(it, doJogador = atacanteEhJogador, destruidoPeloOponente = true) }
                        aplicarDanoLp(paraJogador = true, dano = danoTotal)
                        aplicarDanoLp(paraJogador = false, dano = danoTotal)
                        verificarFimDeDuelo()
                        return ResultadoAtaqueYugioh(
                            sucesso = true,
                            mensagem = "$nomeDefensor ativou Força Espelho Flamejante! Destruiu os atacantes e causou $danoTotal de dano a ambos os duelistas!",
                            somPositivo = !atacanteEhJogador,
                            somNegativo = atacanteEhJogador
                        )
                    }
                }
                "ARM_IMPERMANENCIA" -> {
                    zonasDefensor.remove(armAtivavel)
                    cemiterioDefensor.add(armAtivavel.carta)
                    atacante.bonusTemporarioAtkFimTurno -= 1000
                    recalcularEfeitosContinuos()
                    prefixos.add("$nomeDefensor ativou Impermanência Infinita! ${atacante.cartaBase.nome} perdeu 1000 ATK até o fim do turno (${atacante.atkAtual} ATK)!")
                }
                "ARM_FORCA_TREMULA" -> {
                    zonasDefensor.remove(armAtivavel)
                    cemiterioDefensor.add(armAtivavel.carta)
                    val emAtk = campoAtacante.filter { !it.ehMensagemEspiritualMonstro && it.emAtaque && !it.cartaBase.ehLink && it.cartaBase.codigoEfeito != "BLUE_EYES_TYRANT" }
                    emAtk.forEach { it.emAtaque = false; it.oculto = true }
                    return ResultadoAtaqueYugioh(
                        sucesso = true,
                        mensagem = "$nomeDefensor ativou Força Espelho Trêmula! Todos os monstros em Ataque foram virados para Defesa oculta!",
                        somPositivo = !atacanteEhJogador,
                        somNegativo = atacanteEhJogador
                    )
                }
                "ARM_EVENLY_MATCHED" -> {
                    zonasDefensor.remove(armAtivavel)
                    cemiterioDefensor.add(armAtivavel.carta)
                    val excesso = (campoAtacante.size - campoDefensor.size).coerceAtLeast(1)
                    val banidos = campoAtacante.filter { !it.ehMensagemEspiritualMonstro }.sortedByDescending { it.atkAtual }.take(excesso)
                    banidos.forEach {
                        campoAtacante.remove(it)
                        val donoOrig = it.donoOriginalEhJogador ?: atacanteEhJogador
                        descartarMateriasXyzParaCemiterio(it, donoEhJogador = donoOrig)
                        limparEquipamentoNecrofearVinculado(it)
                        (if (donoOrig) cartasBanidasJogador else cartasBanidasOponente).add(it.cartaBase)
                        dispararSaidaDeCampoAbsoluteZero(it, controladorEhJogador = atacanteEhJogador)
                    }
                    recalcularEfeitosContinuos()
                    return ResultadoAtaqueYugioh(
                        sucesso = true,
                        mensagem = "$nomeDefensor ativou Igualmente Equilibrado! Baniu ${banidos.joinToString(", ") { it.cartaBase.nome }}!",
                        somPositivo = !atacanteEhJogador,
                        somNegativo = atacanteEhJogador
                    )
                }
            }
        }
        // 2. Parede de Espelhos já face para cima também aplica metade do ATK (se o atacante não for imune a Armadilhas)
        if (!metadePorParedeEspelhos && !imuneArmadilhas && zonasDefensor.any { !it.oculta && it.carta.codigoEfeito == "ARM_PAREDE" }) {
            metadePorParedeEspelhos = true
            prefixos.add("Parede de Espelhos ativa de $nomeDefensor cortou o ATK de ${atacante.cartaBase.nome} pela metade durante o cálculo de dano!")
        }
    }

    // Se Stardust protegeu mas o próprio atacante era o Stardust (saiu de campo para negar a armadilha), encerra o ataque
    if (!campoAtacante.contains(atacante)) {
        verificarFimDeDuelo()
        return ResultadoAtaqueYugioh(
            sucesso = true,
            mensagem = prefixos.joinToString(" "),
            somPositivo = atacanteEhJogador
        )
    }

    // Verifica se é ataque direto (campo rival sem monstros atacáveis — Mensagens Espirituais na Zona de Monstros NÃO bloqueiam ataque direto!)
    val defensoresAtacaveis = campoDefensor.filter { !it.ehMensagemEspiritualMonstro }
    val toonsRivaisFaceUp = defensoresAtacaveis.filter { !it.oculto && it.cartaBase.ehToon }
    val podeAtaqueDiretoToon = ataqueDiretoToon &&
        atacante.cartaBase.ehToon &&
        temMundoToonAtivo(doJogador = atacanteEhJogador) &&
        toonsRivaisFaceUp.isEmpty()

    val defensor: MonstroEmCampoYugioh? = if (podeAtaqueDiretoToon || defensoresAtacaveis.isEmpty()) {
        null
    } else if (atacante.cartaBase.ehToon && toonsRivaisFaceUp.isNotEmpty()) {
        // Regra oficial Toon: se o oponente controla um monstro Toon, deve atacar um monstro Toon
        if (alvoEspecifico != null && alvoEspecifico in toonsRivaisFaceUp) alvoEspecifico else toonsRivaisFaceUp.first()
    } else if (alvoEspecifico != null && alvoEspecifico in defensoresAtacaveis) {
        alvoEspecifico
    } else {
        defensoresAtacaveis.firstOrNull()
    }

    // ATK efetivo apenas durante o cálculo de dano (Parede de Espelhos, Tigre Topázio, Metalmorph e Arranha-Céu)
    var atkCalculo = atacante.atkAtual
    if (!drenado && atacante.cartaBase.codigoEfeito == "CRYSTAL_TIGER") {
        atkCalculo += 400
        prefixos.add("Efeito de Besta Cristalina Tigre Topázio: ganhou +400 ATK durante o ataque ($atkCalculo ATK)!")
    }
    if (!temJinzo && defensor != null && (zonasMagiaArmadilhaJogador + zonasMagiaArmadilhaOponente).any {
            !it.oculta && it.carta.codigoEfeito == "ARM_METALMORPH" && it.monstroAlvoEquipado === atacante
        }
    ) {
        val bonusMetal = defensor.atkAtual / 2
        if (bonusMetal > 0) {
            atkCalculo += bonusMetal
            prefixos.add("Metalmorph somou +$bonusMetal ATK (metade do ATK do alvo) durante o ataque ($atkCalculo ATK)!")
        }
    }
    if (metadePorParedeEspelhos) {
        atkCalculo /= 2
    }

    val campoMagiaAtacante = if (atacanteEhJogador) magiaCampoJogador else magiaCampoOponente
    if (defensor != null &&
        atacante.cartaBase.ehHeroiElemental &&
        campoMagiaAtacante?.codigoEfeito == "MAGIA_SKYSCRAPER" &&
        defensor.emAtaque &&
        atkCalculo < defensor.atkAtual
    ) {
        atkCalculo += 1000
        prefixos.add("Arranha-Céu ativado! ${atacante.cartaBase.nome} ganhou 1000 de ATK durante o cálculo de dano ($atkCalculo ATK)!")
    }

    val prefixoTxt = if (prefixos.isNotEmpty()) prefixos.joinToString(" ") + " " else ""

    // Função auxiliar para checar Kuriboh na mão do defensor (anula dano de batalha)
    fun aplicarDanoBatalhaNoDefensor(danoBruto: Int): Pair<Int, String> {
        if (danoBruto <= 0) return 0 to ""
        val kuriboh = maoDefensor.firstOrNull { it.codigoEfeito == "KURIBOH" }
        if (kuriboh != null) {
            maoDefensor.remove(kuriboh)
            cemiterioDefensor.add(kuriboh)
            ajustarSelecaoMao(!atacanteEhJogador)
            recalcularEfeitosContinuos()
            return 0 to " Efeito rápido de Kuriboh! $nomeDefensor descartou Kuriboh da mão e anulou todos os $danoBruto pontos de dano de batalha!"
        }
        aplicarDanoLp(paraJogador = !atacanteEhJogador, dano = danoBruto)
        return danoBruto to ""
    }

    // Efeito de Número 39: Utopia (Xyz) do defensor: desassocia 1 matéria Xyz para negar ataque perigoso
    val utopiaDefensor = if (!drenado) {
        campoDefensor.firstOrNull { !it.oculto && it.cartaBase.codigoEfeito == "XYZ_UTOPIA" && it.materiasXyz > 0 }
    } else null
    if (utopiaDefensor != null && (defensor == null || (defensor === utopiaDefensor && atkCalculo >= utopiaDefensor.atkAtual))) {
        utopiaDefensor.materiasXyz--
        if (utopiaDefensor.cartasMateriasXyz.isNotEmpty()) {
            cemiterioDefensor.add(utopiaDefensor.cartasMateriasXyz.removeAt(0))
        }
        return ResultadoAtaqueYugioh(
            sucesso = true,
            mensagem = "Efeito Xyz de Número 39: Utopia! $nomeDefensor desassociou 1 matéria Xyz (restam ${utopiaDefensor.materiasXyz}) e anulou o ataque de ${atacante.cartaBase.nome}!",
            somPositivo = !atacanteEhJogador,
            somNegativo = atacanteEhJogador
        )
    }

    if (defensor == null) {
        val (danoFinal, txtKuriboh) = aplicarDanoBatalhaNoDefensor(atkCalculo)
        verificarFimDeDuelo()
        val lpDef = if (atacanteEhJogador) lpOponente else lpJogador
        val tipoAtk = if (podeAtaqueDiretoToon) "Ataque Direto Toon" else "Ataque Direto"
        return ResultadoAtaqueYugioh(
            sucesso = true,
            mensagem = "${prefixoTxt}$tipoAtk! ${atacante.cartaBase.nome} atacou $nomeDefensor diretamente causando $danoFinal de dano!$txtKuriboh LP de $nomeDefensor: $lpDef.",
            somPositivo = atacanteEhJogador && danoFinal > 0,
            somNegativo = !atacanteEhJogador && danoFinal > 0
        )
    }

    // Revela monstro oculto antes do cálculo de dano e dispara efeito Virar (Flip)
    val foiRevelado = defensor.oculto
    var txtVirarCombate = ""
    if (foiRevelado) {
        defensor.oculto = false
        recalcularEfeitosContinuos()
        if (!drenado) {
            txtVirarCombate = acionarEfeitoVirar(defensor, donoEhJogador = !atacanteEhJogador)
        }
    }

    fun ehIndestrutivelEmBatalha(m: MonstroEmCampoYugioh): Boolean {
        if (drenado || m.oculto) return false
        return m.cartaBase.codigoEfeito in setOf("BLUE_EYES_TWIN", "ARMITYLE_CAOS", "LINK_BORRELSWORD")
    }

    // Efeito de Mago do Pesadelo (Ilusão): -500 ATK no defensor durante combate
    val atkDefensorCalculo = if (!drenado && atacante.cartaBase.codigoEfeito == "MAGO_ILUSAO") {
        (defensor.atkAtual - 500).coerceAtLeast(0)
    } else {
        defensor.atkAtual
    }

    val resultado = if (defensor.emAtaque) {
        when {
            atkCalculo > atkDefensorCalculo -> {
                val difBruta = atkCalculo - atkDefensorCalculo
                val dif = if (!drenado && atacante.cartaBase.codigoEfeito == "ODD_EYES_PENDULUM") difBruta * 2 else difBruta
                val (danoFinal, txtKuriboh) = aplicarDanoBatalhaNoDefensor(dif)
                val txtRosa = if (!drenado && atacante.cartaBase.codigoEfeito == "REGULADOR_ROSA" && danoFinal > 0) {
                    aplicarDanoLp(paraJogador = !atacanteEhJogador, dano = 300)
                    " Rosa causou 300 de dano extra!"
                } else ""
                val defensorDestruido = !ehIndestrutivelEmBatalha(defensor)
                if (defensorDestruido) {
                    destruirMonstro(defensor, doJogador = !atacanteEhJogador, destruidoPeloOponente = true, porBatalha = true)
                }
                val txtFlameWingman = if (defensorDestruido && !drenado && atacante.cartaBase.codigoEfeito in setOf("HERO_FLAME_WINGMAN", "HERO_SHINING_FLARE") && defensor.cartaBase.atk > 0) {
                    aplicarDanoLp(paraJogador = !atacanteEhJogador, dano = defensor.cartaBase.atk)
                    " Efeito de ${atacante.cartaBase.nome}: causou ${defensor.cartaBase.atk} de dano extra pelo ATK original de ${defensor.cartaBase.nome}!"
                } else ""
                val txtHamon = if (defensorDestruido && !drenado && atacante.cartaBase.codigoEfeito == "HAMON_SAGRADA") {
                    aplicarDanoLp(paraJogador = !atacanteEhJogador, dano = 1000)
                    " Efeito de Hamon: causou 1000 de dano extra ao destruir um monstro em batalha!"
                } else ""
                val txtNecro = if (defensorDestruido && defensor.cartaBase.codigoEfeito == "NECROFEAR") {
                    " Necrofear das Trevas foi destruída por carta do oponente e ativará seu efeito de posse na Fase Final!"
                } else ""
                val lpDef = if (atacanteEhJogador) lpOponente else lpJogador
                val acaoDef = if (defensorDestruido) "destruiu ${defensor.cartaBase.nome} ($atkDefensorCalculo ATK)" else "superou ${defensor.cartaBase.nome} ($atkDefensorCalculo ATK), que não pode ser destruído em batalha,"
                ResultadoAtaqueYugioh(
                    sucesso = true,
                    mensagem = "$prefixoTxt${atacante.cartaBase.nome} ($atkCalculo ATK) $acaoDef causando $danoFinal de dano!$txtRosa$txtFlameWingman$txtHamon$txtKuriboh$txtVirarCombate$txtNecro LP de $nomeDefensor: $lpDef.",
                    somPositivo = atacanteEhJogador,
                    somNegativo = !atacanteEhJogador
                )
            }
            atkCalculo < atkDefensorCalculo -> {
                val dif = atkDefensorCalculo - atkCalculo
                aplicarDanoLp(paraJogador = atacanteEhJogador, dano = dif)
                val atkDestruido = !ehIndestrutivelEmBatalha(atacante)
                if (atkDestruido) {
                    destruirMonstro(atacante, doJogador = atacanteEhJogador, destruidoPeloOponente = true, porBatalha = true)
                }
                val lpAtk = if (atacanteEhJogador) lpJogador else lpOponente
                val destTxt = if (atkDestruido) "foi destruído" else "resistiu sem ser destruído em batalha"
                ResultadoAtaqueYugioh(
                    sucesso = true,
                    mensagem = "$prefixoTxt${atacante.cartaBase.nome} ($atkCalculo ATK) foi superado por ${defensor.cartaBase.nome} ($atkDefensorCalculo ATK), $destTxt e causou $dif de dano de recuo!$txtVirarCombate LP: $lpAtk.",
                    somPositivo = !atacanteEhJogador,
                    somNegativo = atacanteEhJogador
                )
            }
            else -> {
                // Regra oficial Konami: 0 ATK vs 0 ATK em Posição de Ataque NÃO destrói nenhum dos dois monstros!
                if (atkCalculo == 0 && atkDefensorCalculo == 0) {
                    ResultadoAtaqueYugioh(
                        sucesso = true,
                        mensagem = "${prefixoTxt}Empate com 0 ATK! Pela regra oficial de Yu-Gi-Oh!, monstros com 0 de Ataque não se destroem em batalha!$txtVirarCombate"
                    )
                } else {
                    val atkDestruido = !ehIndestrutivelEmBatalha(atacante)
                    val defDestruido = !ehIndestrutivelEmBatalha(defensor)
                    if (atkDestruido) destruirMonstro(atacante, doJogador = atacanteEhJogador, destruidoPeloOponente = true, porBatalha = true)
                    if (defDestruido) destruirMonstro(defensor, doJogador = !atacanteEhJogador, destruidoPeloOponente = true, porBatalha = true)
                    val msgEmpate = when {
                        atkDestruido && defDestruido -> "${atacante.cartaBase.nome} e ${defensor.cartaBase.nome} foram destruídos mutuamente!"
                        atkDestruido -> "${atacante.cartaBase.nome} foi destruído, mas ${defensor.cartaBase.nome} não pode ser destruído em batalha!"
                        defDestruido -> "${defensor.cartaBase.nome} foi destruído, mas ${atacante.cartaBase.nome} não pode ser destruído em batalha!"
                        else -> "Nenhum dos dois foi destruído em batalha!"
                    }
                    ResultadoAtaqueYugioh(
                        sucesso = true,
                        mensagem = "${prefixoTxt}Empate em Ataque ($atkCalculo ATK)! $msgEmpate$txtVirarCombate"
                    )
                }
            }
        }
    } else {
        val revTxt = if (foiRevelado) "Monstro oculto revelado: ${defensor.cartaBase.nome} (${defensor.defAtual} DEF). " else ""
        val txtRedDragon = if (!drenado && atacante.cartaBase.codigoEfeito == "SINCRO_RED_DRAGON") {
            val outrosDef = campoDefensor.filter { !it.ehMensagemEspiritualMonstro && !it.emAtaque && it !== defensor }.toList()
            val incluirProprio = atkCalculo <= defensor.defAtual && campoDefensor.contains(defensor)
            val todosAlvosDef = if (incluirProprio) outrosDef + defensor else outrosDef
            todosAlvosDef.forEach { destruirMonstro(it, doJogador = !atacanteEhJogador, destruidoPeloOponente = true) }
            if (todosAlvosDef.isNotEmpty()) " Efeito de Dragão Vermelho Arquidemônio: destruiu todos os monstros em Defesa do oponente!" else ""
        } else ""
        when {
            atkCalculo > defensor.defAtual -> {
                val defensorDestruido = !ehIndestrutivelEmBatalha(defensor)
                if (defensorDestruido) {
                    destruirMonstro(defensor, doJogador = !atacanteEhJogador, destruidoPeloOponente = true, porBatalha = true)
                }
                val txtNecro = if (defensorDestruido && defensor.cartaBase.codigoEfeito == "NECROFEAR") {
                    " Necrofear das Trevas foi destruída por carta do oponente e ativará seu efeito de posse na Fase Final!"
                } else ""
                val txtFlameWingman = if (defensorDestruido && !drenado && atacante.cartaBase.codigoEfeito in setOf("HERO_FLAME_WINGMAN", "HERO_SHINING_FLARE") && defensor.cartaBase.atk > 0) {
                    aplicarDanoLp(paraJogador = !atacanteEhJogador, dano = defensor.cartaBase.atk)
                    " Efeito de ${atacante.cartaBase.nome}: causou ${defensor.cartaBase.atk} de dano extra pelo ATK original de ${defensor.cartaBase.nome}!"
                } else ""
                val txtHamon = if (defensorDestruido && !drenado && atacante.cartaBase.codigoEfeito == "HAMON_SAGRADA") {
                    aplicarDanoLp(paraJogador = !atacanteEhJogador, dano = 1000)
                    " Efeito de Hamon: causou 1000 de dano extra ao destruir um monstro em batalha!"
                } else ""
                val ehPerfurante = !drenado && atacante.cartaBase.codigoEfeito in setOf("CYBER_END_DRAGON", "BUSTER_DESTRUIDOR_DRAGOES", "CAOS_MAXIMO", "ANCIENT_GEAR_GOLEM")
                val verboDef = if (defensorDestruido) "destruiu" else "superou (sem destruir em batalha)"
                if (ehPerfurante) {
                    val difBase = atkCalculo - defensor.defAtual
                    val difPerf = if (atacante.cartaBase.codigoEfeito == "CAOS_MAXIMO") difBase * 2 else difBase
                    val (danoPerf, txtKuriboh) = aplicarDanoBatalhaNoDefensor(difPerf)
                    val lpDef = if (atacanteEhJogador) lpOponente else lpJogador
                    ResultadoAtaqueYugioh(
                        sucesso = true,
                        mensagem = "$prefixoTxt$revTxt${atacante.cartaBase.nome} ($atkCalculo ATK) $verboDef ${defensor.cartaBase.nome} em Defesa (${defensor.defAtual} DEF) causando $danoPerf de dano perfurante!$txtFlameWingman$txtHamon$txtRedDragon$txtKuriboh$txtVirarCombate$txtNecro LP de $nomeDefensor: $lpDef.",
                        somPositivo = atacanteEhJogador,
                        somNegativo = !atacanteEhJogador
                    )
                } else {
                    ResultadoAtaqueYugioh(
                        sucesso = true,
                        mensagem = "$prefixoTxt$revTxt${atacante.cartaBase.nome} ($atkCalculo ATK) $verboDef ${defensor.cartaBase.nome} em Defesa (${defensor.defAtual} DEF), sem dano de batalha aos LP!$txtFlameWingman$txtHamon$txtRedDragon$txtVirarCombate$txtNecro",
                        somPositivo = atacanteEhJogador,
                        somNegativo = !atacanteEhJogador
                    )
                }
            }
            atkCalculo < defensor.defAtual -> {
                val dif = defensor.defAtual - atkCalculo
                aplicarDanoLp(paraJogador = atacanteEhJogador, dano = dif)
                val lpAtk = if (atacanteEhJogador) lpJogador else lpOponente
                ResultadoAtaqueYugioh(
                    sucesso = true,
                    mensagem = "$prefixoTxt$revTxt${defensor.cartaBase.nome} (${defensor.defAtual} DEF) resistiu a ${atacante.cartaBase.nome} ($atkCalculo ATK)! Dano de recuo: $dif!$txtRedDragon$txtVirarCombate (LP: $lpAtk).",
                    somPositivo = !atacanteEhJogador,
                    somNegativo = atacanteEhJogador
                )
            }
            else -> {
                ResultadoAtaqueYugioh(
                    sucesso = true,
                    mensagem = "$prefixoTxt${revTxt}Ataque igual à Defesa (${defensor.defAtual} pontos)! Nenhum monstro foi destruído em batalha.$txtRedDragon$txtVirarCombate"
                )
            }
        }
    }

    verificarFimDeDuelo()
    return resultado
}

internal fun PartidaYugiohLuna.aplicarDanoLp(paraJogador: Boolean, dano: Int) {
    if (dano <= 0) return
    if (paraJogador) {
        lpJogador = (lpJogador - dano).coerceAtLeast(0)
    } else {
        lpOponente = (lpOponente - dano).coerceAtLeast(0)
    }
}
