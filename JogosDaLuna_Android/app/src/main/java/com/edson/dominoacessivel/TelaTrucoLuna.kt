package com.edson.dominoacessivel

import androidx.compose.foundation.layout.Box
import androidx.compose.ui.Alignment
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import kotlin.random.Random

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// --- Lógica e Ações da Partida de Truco Paulista contra a Rede Neural da Luna ---

internal fun MainActivity.iniciarNovaPartidaTruco() {
    jobPartida?.cancel()
    aguardandoJogadaTrucoUsuario = false
    historicoMensagens.clear()

    val novaPartida = PartidaTruco(nomeJogador = nomeUsuario, nomeAdversario = "Luna")
    partidaTrucoAtual = novaPartida
    telaAtual = TelaJogo.PARTIDA_TRUCO
    versaoEstado++

    jobPartida = lifecycleScope.launch {
        anunciarPausado(
            "Truco Paulista iniciado! $nomeUsuario versus Luna (Rede Neural MLP e Monte Carlo). Partida até 12 tentos.",
            interromper = true
        )
        executarNovaMaoTruco()
    }
}

internal suspend fun MainActivity.executarNovaMaoTruco() {
    val partida = partidaTrucoAtual ?: return

    if (partida.pontosJogador >= partida.metaPontos || partida.pontosLuna >= partida.metaPontos) {
        val venceu = partida.pontosJogador >= partida.metaPontos
        if (venceu) {
            val banco = BancoDadosJogosLuna.obterInstancia(this)
            banco.salvarVitoria("TRUCO", nomeUsuario, "TRUCO_PAULISTA", "QUEDA", "Luna")
            vitoriasTrucoJogador = banco.obterTotalVitorias("TRUCO", nomeUsuario)
            audioVoz.tocarVitoria()
            textoResultadoPartida = "Parabéns! Você venceu a Luna no Truco por ${partida.pontosJogador} a ${partida.pontosLuna}! Total acumulado: $vitoriasTrucoJogador vitórias salvas."
        } else {
            audioVoz.tocarDerrota()
            textoResultadoPartida = "A Rede Neural da Luna venceu a partida de Truco por ${partida.pontosLuna} a ${partida.pontosJogador}."
        }
        aguardandoJogadaTrucoUsuario = false
        anunciarPausado(textoResultadoPartida, textoResultadoPartida, interromper = true)
        telaAtual = TelaJogo.FIM_PARTIDA_TRUCO
        audioVoz.falar("Deseja jogar outra partida de Truco contra a Luna ou voltar ao menu?", interromper = false)
        return
    }

    partida.iniciarNovaMao()
    versaoEstado++

    val nomeManilha = NOMES_VALORES_TRUCO[partida.valorManilha] ?: partida.valorManilha
    val viraFala = partida.vira?.falarCarta() ?: ""
    anunciarPausado(
        "Nova mão! Placar: $nomeUsuario ${partida.pontosJogador} a ${partida.pontosLuna} Luna. Vira: $viraFala. Manilha: $nomeManilha.",
        interromper = false
    )

    if (partida.ehMaoDeFerro) {
        anunciarPausado(
            "Mão de Ferro! 11 a 11! Cartas no escuro valendo a partida!",
            interromper = false
        )
    } else if (partida.ehMaoDe11) {
        if (partida.pontosJogador == 11) {
            val descricaoCartas = partida.maoJogador.joinToString(", ") { it.falarCarta(partida.valorManilha) }
            partida.aguardandoDecisaoMao11Usuario = true
            aguardandoJogadaTrucoUsuario = false
            versaoEstado++
            anunciarPausado(
                "Mão de 11 para você! Suas cartas: $descricaoCartas. Deseja jogar valendo 3 tentos ou correr e dar 1 tento para Luna?",
                interromper = false
            )
            return
        } else if (partida.pontosLuna == 11) {
            val lunaAceita = withContext(Dispatchers.Default) {
                redeNeuralTruco.decidirMaoDe11(partida)
            }
            if (lunaAceita) {
                partida.valorMao = 3
                anunciarPausado(
                    "Mão de 11 da Luna! A rede neural analisou as cartas e decidiu jogar valendo 3 tentos!",
                    interromper = false
                )
            } else {
                partida.pontosJogador += 1
                versaoEstado++
                anunciarPausado(
                    "Mão de 11 da Luna! A rede neural calculou baixo retorno e correu. Você ganhou 1 tento!",
                    interromper = false
                )
                executarNovaMaoTruco()
                return
            }
        }
    }

    continuarFluxoQuedaTruco()
}

internal suspend fun MainActivity.continuarFluxoQuedaTruco() {
    val partida = partidaTrucoAtual ?: return

    while (true) {
        val cJog = partida.cartaMesaJogador
        val cLuna = partida.cartaMesaLuna

        if (cJog != null && cLuna != null) {
            aguardandoJogadaTrucoUsuario = false
            resolverQuedaTruco(partida, cJog, cLuna)

            val vencedorMao = partida.verificarVencedorDaMao()
            if (vencedorMao != null) {
                finalizarMaoTruco(partida, vencedorMao)
                return
            }

            partida.quedaAtual += 1
            partida.cartaMesaJogador = null
            partida.cartaMesaLuna = null
            partida.jogarProximaCoberta = false
            partida.vezAtual = partida.quemIniciaQueda
            versaoEstado++
            continue
        }

        if (partida.vezAtual == 0) {
            if (partida.maoJogador.isNotEmpty()) {
                partida.indiceCartaSelecionada = partida.indiceCartaSelecionada.coerceIn(0, partida.maoJogador.lastIndex)
            }
            val cartaSel = partida.maoJogador.getOrNull(partida.indiceCartaSelecionada)
            val falaCarta = if (partida.ehMaoDeFerro) {
                "Carta no escuro ${partida.indiceCartaSelecionada + 1} de ${partida.maoJogador.size}"
            } else {
                cartaSel?.falarCarta(partida.valorManilha) ?: "nenhuma"
            }
            val infoMesa = partida.cartaMesaLuna?.let {
                ". Luna jogou ${it.falarCarta(partida.valorManilha)}"
            } ?: ""
            val msg = "Sua vez (${partida.quedaAtual}ª queda)$infoMesa. Carta selecionada: $falaCarta"
            anunciarPausado(msg, msg, interromper = false, pausaFixaMs = 900L)
            aguardandoJogadaTrucoUsuario = true
            versaoEstado++
            return
        } else {
            aguardandoJogadaTrucoUsuario = false
            val pedirTruco = withContext(Dispatchers.Default) {
                redeNeuralTruco.devePedirTrucoAntesDeJogar(partida)
            }
            if (pedirTruco) {
                val (novoValor, nomeGrito) = partida.proximoValorTruco()
                partida.valorProposto = novoValor
                partida.ultimoPediuTruco = 1
                partida.aguardandoRespostaTrucoUsuario = true
                versaoEstado++
                val provocacao = obterProvocacaoLunaTrucoPede(nomeUsuario)
                anunciarPausado(
                    "Luna pediu $nomeGrito (valendo $novoValor tentos)! \"$provocacao\" Escolha: Aceitar, Correr ou Aumentar.",
                    "Luna pediu $nomeGrito valendo $novoValor tentos! $provocacao. Escolha: Aceitar, Correr ou Aumentar.",
                    interromper = true
                )
                return
            }

            executarJogadaCartaLuna(partida)
            if (partida.cartaMesaJogador == null) {
                partida.vezAtual = 0
            }
            versaoEstado++
        }
    }
}

internal suspend fun MainActivity.executarJogadaCartaLuna(partida: PartidaTruco) {
    if (partida.maoLuna.isEmpty()) return
    val (idxEscolhido, jogarCoberta) = withContext(Dispatchers.Default) {
        redeNeuralTruco.escolherCartaParaJogar(partida)
    }
    val idxSeguro = idxEscolhido.coerceIn(0, partida.maoLuna.lastIndex)
    val cartaOriginal = partida.maoLuna.removeAt(idxSeguro)
    val cobertaFinal = jogarCoberta && partida.quedaAtual >= 2
    val cartaJogada = cartaOriginal.copy(coberta = cobertaFinal)
    partida.cartaMesaLuna = cartaJogada
    if (!cobertaFinal) {
        partida.cartasJogadasHistorico.add(cartaOriginal)
    }
    audioVoz.tocarConfirmar()
    versaoEstado++
    anunciarPausado(
        "Luna jogou ${cartaJogada.formatarCurto(partida.valorManilha)} (${cartaJogada.falarCarta(partida.valorManilha)})",
        "Luna jogou ${cartaJogada.falarCarta(partida.valorManilha)}",
        interromper = false
    )
}

internal suspend fun MainActivity.resolverQuedaTruco(
    partida: PartidaTruco,
    cartaJog: CartaTruco,
    cartaLuna: CartaTruco
) {
    val fJog = forcaCartaTruco(cartaJog, partida.valorManilha)
    val fLuna = forcaCartaTruco(cartaLuna, partida.valorManilha)
    val numQueda = partida.quedaAtual

    when {
        fJog > fLuna -> {
            partida.vencedoresQuedas.add(0)
            partida.resumoQuedas.add("${numQueda}ª: $nomeUsuario")
            partida.quemIniciaQueda = 0
            versaoEstado++
            anunciarPausado(
                "Você venceu a ${numQueda}ª queda com ${cartaJog.falarCarta(partida.valorManilha)}!",
                interromper = false
            )
        }
        fLuna > fJog -> {
            partida.vencedoresQuedas.add(1)
            partida.resumoQuedas.add("${numQueda}ª: Luna")
            partida.quemIniciaQueda = 1
            versaoEstado++
            anunciarPausado(
                "Luna venceu a ${numQueda}ª queda com ${cartaLuna.falarCarta(partida.valorManilha)}!",
                interromper = false
            )
            if (Random.nextDouble() < 0.55) {
                val prov = obterProvocacaoLunaTrucoVenceQueda(nomeUsuario)
                anunciarPausado("Luna diz: \"$prov\"", "Luna diz: $prov", interromper = false)
            }
        }
        else -> {
            partida.vencedoresQuedas.add(-1)
            partida.resumoQuedas.add("${numQueda}ª: Empate")
            versaoEstado++
            anunciarPausado(
                "${numQueda}ª queda empatou (amarrou)!",
                interromper = false
            )
        }
    }
}

internal suspend fun MainActivity.finalizarMaoTruco(partida: PartidaTruco, vencedorMao: Int) {
    val tentos = partida.valorMao
    when (vencedorMao) {
        0 -> {
            partida.pontosJogador = (partida.pontosJogador + tentos).coerceAtMost(partida.metaPontos)
            redeNeuralTruco.atualizarPesosFimDeMao(-tentos.toDouble())
            audioVoz.tocarVitoria()
            versaoEstado++
            anunciarPausado(
                "Você venceu a mão e ganhou $tentos tento(s)! Placar: $nomeUsuario ${partida.pontosJogador} a ${partida.pontosLuna} Luna.",
                interromper = false
            )
        }
        1 -> {
            partida.pontosLuna = (partida.pontosLuna + tentos).coerceAtMost(partida.metaPontos)
            redeNeuralTruco.atualizarPesosFimDeMao(tentos.toDouble())
            audioVoz.tocarDerrota()
            versaoEstado++
            anunciarPausado(
                "Luna venceu a mão e ganhou $tentos tento(s)! Placar: Luna ${partida.pontosLuna} a ${partida.pontosJogador} $nomeUsuario.",
                interromper = false
            )
        }
        else -> {
            versaoEstado++
            anunciarPausado(
                "As três quedas empataram! Ninguém marcou ponto nesta mão.",
                interromper = false
            )
        }
    }
    executarNovaMaoTruco()
}

internal fun MainActivity.acaoCartaAnteriorTruco() {
    val partida = partidaTrucoAtual ?: return
    if (!aguardandoJogadaTrucoUsuario) return
    val mao = partida.maoJogador
    if (mao.isEmpty()) return

    partida.indiceCartaSelecionada = (partida.indiceCartaSelecionada - 1 + mao.size) % mao.size
    audioVoz.tocarNavegar()
    val carta = mao[partida.indiceCartaSelecionada]
    versaoEstado++
    val fala = if (partida.ehMaoDeFerro) {
        "Carta no escuro ${partida.indiceCartaSelecionada + 1} de ${mao.size}"
    } else {
        carta.falarCarta(partida.valorManilha)
    }
    anunciarImediato(
        "Selecionada: $fala",
        "Carta selecionada: $fala",
        interromper = true
    )
}

internal fun MainActivity.acaoProximaCartaTruco() {
    val partida = partidaTrucoAtual ?: return
    if (!aguardandoJogadaTrucoUsuario) return
    val mao = partida.maoJogador
    if (mao.isEmpty()) return

    partida.indiceCartaSelecionada = (partida.indiceCartaSelecionada + 1) % mao.size
    audioVoz.tocarNavegar()
    val carta = mao[partida.indiceCartaSelecionada]
    versaoEstado++
    val fala = if (partida.ehMaoDeFerro) {
        "Carta no escuro ${partida.indiceCartaSelecionada + 1} de ${mao.size}"
    } else {
        carta.falarCarta(partida.valorManilha)
    }
    anunciarImediato(
        "Selecionada: $fala",
        "Carta selecionada: $fala",
        interromper = true
    )
}

internal fun MainActivity.acaoSelecionarCartaDiretoTruco(indice: Int) {
    val partida = partidaTrucoAtual ?: return
    if (!aguardandoJogadaTrucoUsuario) return
    val mao = partida.maoJogador
    if (indice !in mao.indices) return

    partida.indiceCartaSelecionada = indice
    audioVoz.tocarNavegar()
    val carta = mao[indice]
    versaoEstado++
    val fala = if (partida.ehMaoDeFerro) {
        "Carta no escuro ${indice + 1} de ${mao.size}"
    } else {
        carta.falarCarta(partida.valorManilha)
    }
    anunciarImediato(
        "Selecionada: $fala",
        "Carta selecionada: $fala",
        interromper = true
    )
}

internal fun MainActivity.acaoJogarCartaDiretoTruco(indice: Int) {
    val partida = partidaTrucoAtual ?: return
    if (!aguardandoJogadaTrucoUsuario) {
        audioVoz.tocarErro()
        anunciarImediato("Aguarde a sua vez de jogar.", interromper = true)
        return
    }
    val mao = partida.maoJogador
    if (indice !in mao.indices) return

    partida.indiceCartaSelecionada = indice
    acaoJogarCartaSelecionadaTruco()
}

internal fun MainActivity.acaoJogarCartaEscondidaDiretoTruco(indice: Int) {
    val partida = partidaTrucoAtual ?: return
    if (!aguardandoJogadaTrucoUsuario) {
        audioVoz.tocarErro()
        anunciarImediato("Aguarde a sua vez de jogar.", interromper = true)
        return
    }
    val mao = partida.maoJogador
    if (indice !in mao.indices) return

    if (partida.quedaAtual < 2) {
        audioVoz.tocarErro()
        anunciarImediato("Na primeira queda não é permitido jogar carta escondida.", interromper = true)
        return
    }

    partida.indiceCartaSelecionada = indice
    partida.jogarProximaCoberta = true
    acaoJogarCartaSelecionadaTruco()
}

internal fun MainActivity.acaoAlternarCartaCobertaTruco() {
    val partida = partidaTrucoAtual ?: return
    if (!aguardandoJogadaTrucoUsuario) return
    if (partida.quedaAtual < 2) {
        audioVoz.tocarErro()
        anunciarImediato("Na primeira queda não é permitido jogar carta coberta.", interromper = true)
        return
    }
    partida.jogarProximaCoberta = !partida.jogarProximaCoberta
    versaoEstado++
    val estado = if (partida.jogarProximaCoberta) "ATIVADO (a carta será jogada virada para baixo)" else "DESATIVADO (a carta será jogada aberta)"
    anunciarImediato("Modo carta coberta: $estado", interromper = true)
}

internal fun MainActivity.acaoJogarCartaSelecionadaTruco() {
    val partida = partidaTrucoAtual ?: return
    if (!aguardandoJogadaTrucoUsuario) return
    val mao = partida.maoJogador
    if (mao.isEmpty()) return

    val idxSeguro = partida.indiceCartaSelecionada.coerceIn(0, mao.lastIndex)
    val cartaOriginal = mao.removeAt(idxSeguro)
    val cobertaFinal = partida.jogarProximaCoberta && partida.quedaAtual >= 2
    val cartaJogada = cartaOriginal.copy(coberta = cobertaFinal)
    partida.jogarProximaCoberta = false
    partida.cartaMesaJogador = cartaJogada
    if (!cobertaFinal) {
        partida.cartasJogadasHistorico.add(cartaOriginal)
    }
    if (mao.isNotEmpty()) {
        partida.indiceCartaSelecionada = partida.indiceCartaSelecionada.coerceIn(0, mao.lastIndex)
    } else {
        partida.indiceCartaSelecionada = 0
    }

    aguardandoJogadaTrucoUsuario = false
    audioVoz.tocarConfirmar()
    versaoEstado++

    jobPartida?.cancel()
    jobPartida = lifecycleScope.launch {
        anunciarPausado(
            "Você jogou ${cartaJogada.formatarCurto(partida.valorManilha)} (${cartaJogada.falarCarta(partida.valorManilha)})",
            "Você jogou ${cartaJogada.falarCarta(partida.valorManilha)}",
            interromper = true
        )
        if (partida.cartaMesaLuna == null) {
            partida.vezAtual = 1
        }
        continuarFluxoQuedaTruco()
    }
}

internal fun MainActivity.acaoPedirTrucoUsuario() {
    val partida = partidaTrucoAtual ?: return
    if (!aguardandoJogadaTrucoUsuario || !partida.podeJogadorPedirTruco()) {
        audioVoz.tocarErro()
        anunciarImediato("Não é possível pedir truco neste momento.", interromper = true)
        return
    }

    aguardandoJogadaTrucoUsuario = false
    val (valorAlvo, nomeGrito) = partida.proximoValorTruco()
    partida.valorProposto = valorAlvo
    partida.ultimoPediuTruco = 0
    redeNeuralTruco.taxaBlefeEstimadaJogador = (redeNeuralTruco.taxaBlefeEstimadaJogador * 0.85 + 0.15 * 0.45).coerceIn(0.1, 0.7)
    versaoEstado++

    jobPartida?.cancel()
    jobPartida = lifecycleScope.launch {
        anunciarPausado(
            "Você pediu $nomeGrito (valendo $valorAlvo tentos)!",
            "Você pediu $nomeGrito valendo $valorAlvo tentos!",
            interromper = true
        )
        val decisaoLuna = withContext(Dispatchers.Default) {
            redeNeuralTruco.decidirRespostaTruco(partida)
        }
        when (decisaoLuna) {
            DecisaoApostaLuna.CORRER -> {
                val frase = PROVOCACOES_LUNA_TRUCO_CORRE.random()
                anunciarPausado("Luna correu! \"$frase\"", "Luna correu! $frase", interromper = false)
                finalizarMaoTruco(partida, vencedorMao = 0)
            }
            DecisaoApostaLuna.ACEITAR -> {
                partida.valorMao = valorAlvo
                partida.valorProposto = 0
                versaoEstado++
                val frase = PROVOCACOES_LUNA_TRUCO_ACEITA.random()
                anunciarPausado(
                    "Luna aceitou! A mão agora vale ${partida.valorMao} tentos! \"$frase\"",
                    "Luna aceitou! A mão agora vale ${partida.valorMao} tentos! $frase",
                    interromper = false
                )
                aguardandoJogadaTrucoUsuario = true
                versaoEstado++
            }
            DecisaoApostaLuna.AUMENTAR -> {
                partida.valorMao = valorAlvo
                val (novoRebate, nomeRebate) = partida.proximoValorRebate()
                partida.valorProposto = novoRebate
                partida.ultimoPediuTruco = 1
                partida.aguardandoRespostaTrucoUsuario = true
                versaoEstado++
                val frase = obterProvocacaoLunaTrucoPede(nomeUsuario)
                anunciarPausado(
                    "Luna rebateu pedindo $nomeRebate (valendo $novoRebate tentos)! \"$frase\" Escolha: Aceitar, Correr ou Aumentar.",
                    "Luna rebateu pedindo $nomeRebate valendo $novoRebate tentos! $frase. Escolha: Aceitar, Correr ou Aumentar.",
                    interromper = false
                )
            }
        }
    }
}

internal fun MainActivity.acaoResponderTrucoUsuario(decisao: DecisaoApostaLuna) {
    val partida = partidaTrucoAtual ?: return
    if (!partida.aguardandoRespostaTrucoUsuario) return

    partida.aguardandoRespostaTrucoUsuario = false
    versaoEstado++

    jobPartida?.cancel()
    jobPartida = lifecycleScope.launch {
        when (decisao) {
            DecisaoApostaLuna.CORRER -> {
                audioVoz.tocarPassar()
                anunciarPausado(
                    "Você correu! Luna ganha ${partida.valorMao} tento(s).",
                    interromper = true
                )
                finalizarMaoTruco(partida, vencedorMao = 1)
            }
            DecisaoApostaLuna.ACEITAR -> {
                partida.valorMao = partida.valorProposto
                partida.valorProposto = 0
                versaoEstado++
                anunciarPausado(
                    "Você aceitou! A mão agora vale ${partida.valorMao} tentos!",
                    interromper = true
                )
                if (partida.vezAtual == 1 && partida.cartaMesaLuna == null) {
                    executarJogadaCartaLuna(partida)
                    if (partida.cartaMesaJogador == null) {
                        partida.vezAtual = 0
                    }
                }
                continuarFluxoQuedaTruco()
            }
            DecisaoApostaLuna.AUMENTAR -> {
                partida.valorMao = partida.valorProposto
                val (novoValor, nomeGrito) = partida.proximoValorRebate()
                partida.valorProposto = novoValor
                partida.ultimoPediuTruco = 0
                versaoEstado++
                anunciarPausado(
                    "Você aumentou pedindo $nomeGrito (valendo $novoValor tentos)!",
                    interromper = true
                )
                val respostaLuna = withContext(Dispatchers.Default) {
                    redeNeuralTruco.decidirRespostaTruco(partida)
                }
                if (respostaLuna == DecisaoApostaLuna.CORRER) {
                    val frase = PROVOCACOES_LUNA_TRUCO_CORRE.random()
                    anunciarPausado("Luna correu do seu $nomeGrito! \"$frase\"", interromper = false)
                    finalizarMaoTruco(partida, vencedorMao = 0)
                } else {
                    partida.valorMao = novoValor
                    partida.valorProposto = 0
                    versaoEstado++
                    val frase = PROVOCACOES_LUNA_TRUCO_ACEITA.random()
                    anunciarPausado(
                        "Luna aceitou $nomeGrito! A mão agora vale ${partida.valorMao} tentos! \"$frase\"",
                        interromper = false
                    )
                    if (partida.vezAtual == 1 && partida.cartaMesaLuna == null) {
                        executarJogadaCartaLuna(partida)
                        if (partida.cartaMesaJogador == null) {
                            partida.vezAtual = 0
                        }
                    }
                    continuarFluxoQuedaTruco()
                }
            }
        }
    }
}

internal fun MainActivity.acaoResponderMao11Usuario(aceitar: Boolean) {
    val partida = partidaTrucoAtual ?: return
    if (!partida.aguardandoDecisaoMao11Usuario) return

    partida.aguardandoDecisaoMao11Usuario = false
    versaoEstado++

    jobPartida?.cancel()
    jobPartida = lifecycleScope.launch {
        if (aceitar) {
            partida.valorMao = 3
            anunciarPausado("Você aceitou a Mão de 11! Mão valendo 3 tentos!", interromper = true)
            continuarFluxoQuedaTruco()
        } else {
            partida.pontosLuna += 1
            versaoEstado++
            anunciarPausado("Você correu da Mão de 11. Luna ganhou 1 tento.", interromper = true)
            executarNovaMaoTruco()
        }
    }
}

internal fun MainActivity.acaoOuvirMesaTruco() {
    val partida = partidaTrucoAtual ?: return
    val nomeManilha = NOMES_VALORES_TRUCO[partida.valorManilha] ?: partida.valorManilha
    val viraTxt = partida.vira?.falarCarta() ?: "nenhuma"
    val cLunaTxt = partida.cartaMesaLuna?.falarCarta(partida.valorManilha) ?: "ainda não jogou"
    val cJogTxt = partida.cartaMesaJogador?.falarCarta(partida.valorManilha) ?: "ainda não jogou"
    val resumo = "Placar: Você ${partida.pontosJogador}, Luna ${partida.pontosLuna}. " +
        "${partida.quedaAtual}ª queda, mão valendo ${partida.valorMao} tento(s). " +
        "Vira: $viraTxt, Manilha: $nomeManilha. " +
        "Na mesa: Luna $cLunaTxt; Você $cJogTxt."
    anunciarImediato(resumo, resumo, interromper = true)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun MainActivity.TelaPartidaTruco() {
    val tick = versaoEstado
    if (tick < 0) return
    val partida = partidaTrucoAtual ?: return
    val maoJog = partida.maoJogador
    val idxSeguro = if (maoJog.isEmpty()) 0 else partida.indiceCartaSelecionada.coerceIn(0, maoJog.lastIndex)
    val cartaSel = maoJog.getOrNull(idxSeguro)
    val falaCartaSel = when {
        cartaSel == null -> "nenhuma carta selecionada"
        partida.ehMaoDeFerro -> "Carta no escuro ${idxSeguro + 1} de ${maoJog.size}"
        else -> cartaSel.falarCarta(partida.valorManilha)
    }
    val nomeManilha = NOMES_VALORES_TRUCO[partida.valorManilha] ?: partida.valorManilha

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Topo: Título + Botão Voltar à Escolha de Jogo
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "TRUCO: $nomeUsuario ${partida.pontosJogador} x ${partida.pontosLuna} Luna",
                    color = CorDestaque,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.semantics {
                        contentDescription = "Placar do Truco: $nomeUsuario ${partida.pontosJogador} tentos, Luna ${partida.pontosLuna} tentos"
                    }
                )
                Button(
                    onClick = {
                        jobPartida?.cancel()
                        telaAtual = TelaJogo.SELECAO_JOGO
                        anunciarSelecaoJogo()
                    },
                    modifier = Modifier.semantics(mergeDescendants = true) {
                        contentDescription = "Voltar ao menu de escolha de jogo"
                        role = Role.Button
                    }
                ) {
                    Text("Jogos", fontSize = 14.sp)
                }
            }

            // Painel de Status da Mão, Vira, Manilha e Juiz
            Card(
                colors = CardDefaults.cardColors(containerColor = CorPainelMesa),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    val viraTxt = partida.vira?.let { "${it.formatarCurto()} (${it.falarCarta()})" } ?: "-"
                    val quedasTxt = if (partida.resumoQuedas.isEmpty()) {
                        "Nenhuma queda concluída"
                    } else {
                        partida.resumoQuedas.joinToString(" | ")
                    }
                    Text(
                        text = "${partida.quedaAtual}ª Queda  |  Mão vale: ${partida.valorMao} tento(s)  |  Manilha: $nomeManilha (${partida.valorManilha})",
                        color = CorTextoClaro,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Vira: $viraTxt  |  Quedas: $quedasTxt",
                        color = CorTextoClaro,
                        fontSize = 13.sp
                    )
                    Text(
                        text = "Juiz: $ultimaMensagemJuiz",
                        color = CorDestaque,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.semantics {
                            liveRegion = LiveRegionMode.Polite
                        }
                    )
                }
            }

            // Mesa de Truco (Vira, Carta da Luna e Sua Carta)
            Card(
                colors = CardDefaults.cardColors(containerColor = CorPainelMesa),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Text(
                        text = "Mesa da ${partida.quedaAtual}ª Queda:",
                        color = CorTextoClaro,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        partida.vira?.let { cartaVira ->
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Vira", color = CorDestaque, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                CartaTrucoVisual(
                                    carta = cartaVira,
                                    rotuloContexto = "Carta Vira na mesa"
                                )
                            }
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Luna", color = CorTextoClaro, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            val cLuna = partida.cartaMesaLuna
                            if (cLuna != null) {
                                CartaTrucoVisual(
                                    carta = cLuna,
                                    valorManilha = partida.valorManilha,
                                    rotuloContexto = "Carta jogada por Luna"
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .border(1.dp, CorTextoClaro, RoundedCornerShape(10.dp))
                                        .padding(horizontal = 14.dp, vertical = 34.dp)
                                        .semantics {
                                            contentDescription = "Luna ainda não jogou carta nesta queda"
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("Aguardando", color = CorTextoClaro, fontSize = 11.sp)
                                }
                            }
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(nomeUsuario, color = CorTextoClaro, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            val cJog = partida.cartaMesaJogador
                            if (cJog != null) {
                                CartaTrucoVisual(
                                    carta = cJog,
                                    valorManilha = partida.valorManilha,
                                    rotuloContexto = "Carta jogada por você"
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .border(1.dp, CorTextoClaro, RoundedCornerShape(10.dp))
                                        .padding(horizontal = 14.dp, vertical = 34.dp)
                                        .semantics {
                                            contentDescription = "Você ainda não jogou carta nesta queda"
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("Sua jogada", color = CorTextoClaro, fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
            }

            // Mão do Jogador no Truco
            Card(
                colors = CardDefaults.cardColors(containerColor = CorPainelMesa),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    val txtSel = when {
                        cartaSel == null -> "Nenhuma"
                        partida.ehMaoDeFerro -> "Carta no escuro ${idxSeguro + 1}"
                        else -> "${cartaSel.formatarCurto(partida.valorManilha)} (${cartaSel.falarCarta(partida.valorManilha)})"
                    }
                    Text(
                        text = "Suas Cartas (${maoJog.size}) — Selecionada: $txtSel",
                        color = CorTextoClaro,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.semantics {
                            contentDescription = "Sua mão com ${maoJog.size} cartas. Carta selecionada: $falaCartaSel"
                            stateDescription = "Carta selecionada: $falaCartaSel"
                            liveRegion = LiveRegionMode.Polite
                        }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        maoJog.forEachIndexed { idx, carta ->
                            val selecionada = (idx == idxSeguro)
                            // Chave estável (sem 'selecionada') para o TalkBack manter o foco
                            key(idx, carta.valor, carta.naipe.name) {
                                CartaTrucoVisual(
                                    carta = carta,
                                    valorManilha = partida.valorManilha,
                                    destaque = selecionada,
                                    ocultarFace = partida.ehMaoDeFerro,
                                    posicaoNaMao = idx + 1,
                                    totalNaMao = maoJog.size,
                                    aoClicar = { acaoJogarCartaDiretoTruco(idx) },
                                    aoSegurar = { acaoJogarCartaEscondidaDiretoTruco(idx) }
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Painel Inferior de Decisão (Mão de 11, Resposta a Truco da Luna ou Controles de Jogada)
        when {
            partida.aguardandoDecisaoMao11Usuario -> {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1A472A)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(2.dp, CorDestaque, RoundedCornerShape(12.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "MÃO DE 11! Jogar valendo 3 tentos ou correr?",
                            color = CorDestaque,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = { acaoResponderMao11Usuario(true) },
                                colors = ButtonDefaults.buttonColors(containerColor = CorDestaque, contentColor = Color.Black),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(56.dp)
                                    .semantics(mergeDescendants = true) {
                                        contentDescription = "Aceitar Mão de 11 e jogar valendo 3 tentos"
                                        role = Role.Button
                                    }
                            ) {
                                Text("JOGAR (VALE 3)", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            }
                            Button(
                                onClick = { acaoResponderMao11Usuario(false) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(56.dp)
                                    .semantics(mergeDescendants = true) {
                                        contentDescription = "Correr da Mão de 11 e dar 1 tento para Luna"
                                        role = Role.Button
                                    }
                            ) {
                                Text("CORRER (-1)", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
            partida.aguardandoRespostaTrucoUsuario -> {
                val valorProp = partida.valorProposto
                val (valorRebate, nomeRebate) = partida.proximoValorRebate()
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF4A1C1C)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(2.dp, CorDestaque, RoundedCornerShape(12.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "LUNA PEDIU ${valorProp} TENTOS! Sua resposta:",
                            color = CorDestaque,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { acaoResponderTrucoUsuario(DecisaoApostaLuna.ACEITAR) },
                                colors = ButtonDefaults.buttonColors(containerColor = CorDestaque, contentColor = Color.Black),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(54.dp)
                                    .semantics(mergeDescendants = true) {
                                        contentDescription = "Aceitar pedido da Luna valendo $valorProp tentos"
                                        role = Role.Button
                                    }
                            ) {
                                Text("ACEITAR ($valorProp)", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            }
                            Button(
                                onClick = { acaoResponderTrucoUsuario(DecisaoApostaLuna.CORRER) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(54.dp)
                                    .semantics(mergeDescendants = true) {
                                        contentDescription = "Correr e entregar ${partida.valorMao} tento(s) para Luna"
                                        role = Role.Button
                                    }
                            ) {
                                Text("CORRER", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        if (valorProp < 12) {
                            Button(
                                onClick = { acaoResponderTrucoUsuario(DecisaoApostaLuna.AUMENTAR) },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD84315), contentColor = Color.White),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .semantics(mergeDescendants = true) {
                                        contentDescription = "Aumentar aposta pedindo $nomeRebate, valendo $valorRebate tentos"
                                        role = Role.Button
                                    }
                            ) {
                                Text("PEDIR $nomeRebate! (VALE $valorRebate)", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
            else -> {
                val (proxValorTruco, proxNomeTruco) = partida.proximoValorTruco()
                val podePedirTruco = aguardandoJogadaTrucoUsuario && partida.podeJogadorPedirTruco()
                val podeCoberta = aguardandoJogadaTrucoUsuario && partida.quedaAtual >= 2

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { acaoCartaAnteriorTruco() },
                            enabled = aguardandoJogadaTrucoUsuario && maoJog.isNotEmpty(),
                            modifier = Modifier
                                .weight(1f)
                                .height(54.dp)
                                .semantics(mergeDescendants = true) {
                                    contentDescription = "Carta anterior. Carta selecionada: $falaCartaSel"
                                    stateDescription = "Carta selecionada: $falaCartaSel"
                                    role = Role.Button
                                    if (aguardandoJogadaTrucoUsuario && maoJog.isNotEmpty()) {
                                        onClick(label = "Selecionar carta anterior") {
                                            acaoCartaAnteriorTruco()
                                            true
                                        }
                                    }
                                }
                        ) {
                            Text("◀ Carta Anterior", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = { acaoProximaCartaTruco() },
                            enabled = aguardandoJogadaTrucoUsuario && maoJog.isNotEmpty(),
                            modifier = Modifier
                                .weight(1f)
                                .height(54.dp)
                                .semantics(mergeDescendants = true) {
                                    contentDescription = "Próxima carta. Carta selecionada: $falaCartaSel"
                                    stateDescription = "Carta selecionada: $falaCartaSel"
                                    role = Role.Button
                                    if (aguardandoJogadaTrucoUsuario && maoJog.isNotEmpty()) {
                                        onClick(label = "Selecionar próxima carta") {
                                            acaoProximaCartaTruco()
                                            true
                                        }
                                    }
                                }
                        ) {
                            Text("Próxima Carta ▶", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    val modoCobertaTxt = if (partida.jogarProximaCoberta) " [COBERTA]" else ""
                    Button(
                        onClick = { acaoJogarCartaSelecionadaTruco() },
                        enabled = aguardandoJogadaTrucoUsuario && cartaSel != null,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CorDestaque,
                            contentColor = Color.Black
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .semantics(mergeDescendants = true) {
                                contentDescription = if (cartaSel != null) {
                                    "Jogar carta selecionada: $falaCartaSel$modoCobertaTxt"
                                } else {
                                    "Jogar carta: nenhuma carta selecionada"
                                }
                                stateDescription = "Carta selecionada: $falaCartaSel"
                                role = Role.Button
                                if (aguardandoJogadaTrucoUsuario && cartaSel != null) {
                                    onClick(label = "Jogar carta $falaCartaSel") {
                                        acaoJogarCartaSelecionadaTruco()
                                        true
                                    }
                                }
                            }
                    ) {
                        val labelCarta = when {
                            cartaSel == null -> ""
                            partida.ehMaoDeFerro -> "NO ESCURO"
                            else -> "${cartaSel.formatarCurto(partida.valorManilha)} (${cartaSel.falarCarta(partida.valorManilha)})"
                        }
                        Text(
                            text = "JOGAR CARTA $labelCarta$modoCobertaTxt",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { acaoPedirTrucoUsuario() },
                            enabled = podePedirTruco,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFD84315),
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp)
                                .semantics(mergeDescendants = true) {
                                    contentDescription = if (podePedirTruco) {
                                        "Pedir $proxNomeTruco, aumentando a mão para $proxValorTruco tentos"
                                    } else {
                                        "Pedir $proxNomeTruco desabilitado neste momento"
                                    }
                                    stateDescription = if (podePedirTruco) "Habilitado" else "Desabilitado"
                                    role = Role.Button
                                }
                        ) {
                            Text("PEDIR $proxNomeTruco ($proxValorTruco)", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = { acaoAlternarCartaCobertaTruco() },
                            enabled = podeCoberta,
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp)
                                .semantics(mergeDescendants = true) {
                                    val statusCob = if (partida.jogarProximaCoberta) "ativada" else "desativada"
                                    contentDescription = if (podeCoberta) {
                                        "Alternar carta coberta. Atualmente $statusCob"
                                    } else {
                                        "Carta coberta desabilitada na primeira queda"
                                    }
                                    stateDescription = if (partida.jogarProximaCoberta) "Carta coberta ativada" else "Carta aberta normal"
                                    role = Role.Button
                                }
                        ) {
                            val txtCob = if (partida.jogarProximaCoberta) "Coberta: SIM" else "Coberta: NÃO"
                            Text(txtCob, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }

                    Button(
                        onClick = { acaoOuvirMesaTruco() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .semantics(mergeDescendants = true) {
                                contentDescription = "Ouvir resumo da mesa, placar, vira, manilha e cartas jogadas"
                                role = Role.Button
                            }
                    ) {
                        Text("Ouvir Mesa, Vira e Placar", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

@Composable
internal fun MainActivity.TelaFimPartidaTruco() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "FIM DO TRUCO",
            color = CorDestaque,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = textoResultadoPartida,
            color = CorTextoClaro,
            fontSize = 20.sp,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = { iniciarNovaPartidaTruco() },
            colors = ButtonDefaults.buttonColors(containerColor = CorDestaque, contentColor = Color.Black),
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
                .semantics(mergeDescendants = true) {
                    contentDescription = "Jogar Truco novamente contra a Rede Neural da Luna"
                    role = Role.Button
                }
        ) {
            Text("JOGAR TRUCO NOVAMENTE", fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(14.dp))

        Button(
            onClick = {
                telaAtual = TelaJogo.SELECAO_JOGO
                anunciarSelecaoJogo()
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .semantics(mergeDescendants = true) {
                    contentDescription = "Voltar ao menu de escolha de jogo"
                    role = Role.Button
                }
        ) {
            Text("VOLTAR À ESCOLHA DE JOGO", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
    }
}
