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

    // Efeito de Diabound Kernel ao declarar ataque (+600 ATK)
    if (!atacante.oculto && atacante.cartaBase.codigoEfeito == "DIABOUND") {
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

    // Verifica Armadilhas de resposta a ataque do defensor (respeitando Jinzo, turnoColocada < turnoNumero e elegibilidade real de cada armadilha)
    val temJinzo = temJinzoEmCampo()
    var metadePorParedeEspelhos = false
    if (temJinzo && zonasDefensor.any { it.carta.tipo == TipoCartaYugioh.ARMADILHA }) {
        prefixos.add("Efeito contínuo de Jinzo ativo: armadilhas anuladas!")
    } else if (!temJinzo) {
        // 1. Armadilhas reativas ocultas elegíveis baixadas em turno anterior (nunca trava em carta inelegível na Zona 1!)
        val temTributoTrevasVirus = campoDefensor.any { !it.ehMensagemEspiritualMonstro && it.cartaBase.ehTrevas && it.atkAtual <= 1000 }
        val armAtivavel = zonasDefensor.firstOrNull { z ->
            z.oculta &&
                z.carta.tipo == TipoCartaYugioh.ARMADILHA &&
                z.turnoColocada < turnoNumero &&
                when (z.carta.codigoEfeito) {
                    "ARM_FORCA_ESPELHO" -> true
                    "ARM_CILINDRO" -> podeSerAlvoDeEfeito(atacante)
                    "ARM_VIRUS_KAIBA" -> temTributoTrevasVirus && atacante.atkAtual >= 1500
                    "ARM_MASCARA_FRAQUEZA" -> podeSerAlvoDeEfeito(atacante)
                    "ARM_PAREDE" -> true
                    else -> false
                }
        }
        if (armAtivavel != null) {
            when (armAtivavel.carta.codigoEfeito) {
                "ARM_FORCA_ESPELHO" -> {
                    zonasDefensor.remove(armAtivavel)
                    cemiterioDefensor.add(armAtivavel.carta)
                    val atacantesEmAtaque = campoAtacante.filter { !it.ehMensagemEspiritualMonstro && it.emAtaque }.toList()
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
            }
        }
        // 2. Parede de Espelhos já face para cima também aplica metade do ATK (mesmo se outra armadilha não-canceladora ativou)
        if (!metadePorParedeEspelhos && zonasDefensor.any { !it.oculta && it.carta.codigoEfeito == "ARM_PAREDE" }) {
            metadePorParedeEspelhos = true
            prefixos.add("Parede de Espelhos ativa de $nomeDefensor cortou o ATK de ${atacante.cartaBase.nome} pela metade durante o cálculo de dano!")
        }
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

    // ATK efetivo apenas durante o cálculo de dano (Parede de Espelhos e Arranha-Céu)
    var atkCalculo = atacante.atkAtual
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

    // Revela monstro oculto antes do cálculo de dano
    val foiRevelado = defensor.oculto
    if (foiRevelado) {
        defensor.oculto = false
        recalcularEfeitosContinuos()
    }

    val resultado = if (defensor.emAtaque) {
        when {
            atkCalculo > defensor.atkAtual -> {
                val dif = atkCalculo - defensor.atkAtual
                val (danoFinal, txtKuriboh) = aplicarDanoBatalhaNoDefensor(dif)
                destruirMonstro(defensor, doJogador = !atacanteEhJogador, destruidoPeloOponente = true)
                val txtNecro = if (defensor.cartaBase.codigoEfeito == "NECROFEAR") {
                    " Necrofear das Trevas foi destruída por carta do oponente e ativará seu efeito de posse na Fase Final!"
                } else ""
                val lpDef = if (atacanteEhJogador) lpOponente else lpJogador
                ResultadoAtaqueYugioh(
                    sucesso = true,
                    mensagem = "$prefixoTxt${atacante.cartaBase.nome} ($atkCalculo ATK) destruiu ${defensor.cartaBase.nome} (${defensor.atkAtual} ATK) causando $danoFinal de dano!$txtKuriboh$txtNecro LP de $nomeDefensor: $lpDef.",
                    somPositivo = atacanteEhJogador,
                    somNegativo = !atacanteEhJogador
                )
            }
            atkCalculo < defensor.atkAtual -> {
                val dif = defensor.atkAtual - atkCalculo
                aplicarDanoLp(paraJogador = atacanteEhJogador, dano = dif)
                destruirMonstro(atacante, doJogador = atacanteEhJogador, destruidoPeloOponente = true)
                val lpAtk = if (atacanteEhJogador) lpJogador else lpOponente
                ResultadoAtaqueYugioh(
                    sucesso = true,
                    mensagem = "$prefixoTxt${atacante.cartaBase.nome} ($atkCalculo ATK) foi superado por ${defensor.cartaBase.nome} (${defensor.atkAtual} ATK), foi destruído e causou $dif de dano de recuo! LP: $lpAtk.",
                    somPositivo = !atacanteEhJogador,
                    somNegativo = atacanteEhJogador
                )
            }
            else -> {
                destruirMonstro(atacante, doJogador = atacanteEhJogador, destruidoPeloOponente = true)
                destruirMonstro(defensor, doJogador = !atacanteEhJogador, destruidoPeloOponente = true)
                ResultadoAtaqueYugioh(
                    sucesso = true,
                    mensagem = "${prefixoTxt}Empate em Ataque ($atkCalculo ATK)! ${atacante.cartaBase.nome} e ${defensor.cartaBase.nome} foram destruídos mutuamente!"
                )
            }
        }
    } else {
        val revTxt = if (foiRevelado) "Monstro oculto revelado: ${defensor.cartaBase.nome} (${defensor.defAtual} DEF). " else ""
        when {
            atkCalculo > defensor.defAtual -> {
                destruirMonstro(defensor, doJogador = !atacanteEhJogador, destruidoPeloOponente = true)
                val txtNecro = if (defensor.cartaBase.codigoEfeito == "NECROFEAR") {
                    " Necrofear das Trevas foi destruída por carta do oponente e ativará seu efeito de posse na Fase Final!"
                } else ""
                val ehPerfurante = atacante.cartaBase.codigoEfeito in setOf("CYBER_END_DRAGON", "BUSTER_DESTRUIDOR_DRAGOES")
                if (ehPerfurante) {
                    val difPerf = atkCalculo - defensor.defAtual
                    val (danoPerf, txtKuriboh) = aplicarDanoBatalhaNoDefensor(difPerf)
                    val lpDef = if (atacanteEhJogador) lpOponente else lpJogador
                    ResultadoAtaqueYugioh(
                        sucesso = true,
                        mensagem = "$prefixoTxt$revTxt${atacante.cartaBase.nome} ($atkCalculo ATK) destruiu ${defensor.cartaBase.nome} em Defesa (${defensor.defAtual} DEF) causando $danoPerf de dano perfurante!$txtKuriboh$txtNecro LP de $nomeDefensor: $lpDef.",
                        somPositivo = atacanteEhJogador,
                        somNegativo = !atacanteEhJogador
                    )
                } else {
                    ResultadoAtaqueYugioh(
                        sucesso = true,
                        mensagem = "$prefixoTxt$revTxt${atacante.cartaBase.nome} ($atkCalculo ATK) destruiu ${defensor.cartaBase.nome} em Defesa (${defensor.defAtual} DEF), sem dano aos LP!$txtNecro",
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
                    mensagem = "$prefixoTxt$revTxt${defensor.cartaBase.nome} (${defensor.defAtual} DEF) resistiu a ${atacante.cartaBase.nome} ($atkCalculo ATK)! Dano de recuo: $dif (LP: $lpAtk).",
                    somPositivo = !atacanteEhJogador,
                    somNegativo = atacanteEhJogador
                )
            }
            else -> {
                ResultadoAtaqueYugioh(
                    sucesso = true,
                    mensagem = "$prefixoTxt${revTxt}Ataque igual à Defesa (${defensor.defAtual} pontos)! Nenhum monstro foi destruído."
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
