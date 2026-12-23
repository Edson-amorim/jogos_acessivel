package com.edson.dominoacessivel

import androidx.compose.ui.Alignment
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion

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
import kotlin.random.Random

internal fun MainActivity.iniciarNovaPartida() {
    jobPartida?.cancel()
    pedraPendenteEscolhaLado = null
    aguardandoJogadaUsuario = false
    historicoMensagens.clear()

    val novoJogo = JogoDomino(
        modo = modoSelecionado,
        nomeJogador = nomeUsuario,
        nomeParceiro = parceiroSelecionado,
        historicoAdversarios = historicoAdversarios
    )
    if (modoSelecionado != 3) {
        historicoAdversarios.add(novoJogo.advPrincipal)
        if (historicoAdversarios.size > 5) {
            historicoAdversarios.removeAt(0)
        }
    }

    jogoAtual = novoJogo
    telaAtual = TelaJogo.PARTIDA
    versaoEstado++
    audioVoz.tocarEmbaralharDomino()

    jobPartida = lifecycleScope.launch {
        when (modoSelecionado) {
            1 -> anunciarPausado(
                "Partida Individual iniciada! ${novoJogo.nomes[0]} versus ${novoJogo.nomes[1]}.",
                interromper = true
            )
            3 -> anunciarPausado(
                "Desafio Sádico Iniciado! ${novoJogo.nomes[0]} versus Luna (Inferência Bayesiana e Monte Carlo).",
                interromper = true
            )
            4 -> anunciarPausado(
                "Duelo de Dominó via Bluetooth! ${novoJogo.nomes[0]} versus ${novoJogo.nomes[1]}.",
                interromper = true
            )
            else -> {
                anunciarPausado(
                    "Partida em Duplas iniciada! Sua dupla: ${novoJogo.nomes[0]} e ${novoJogo.nomes[2]}.",
                    interromper = true
                )
                anunciarPausado(
                    "Dupla adversária: ${novoJogo.nomes[1]} e ${novoJogo.nomes[3]}.",
                    interromper = false
                )
            }
        }

        val pIni = novoJogo.pedraInicial
        val descIni = if (pIni != null) {
            if (pIni.ehCarroca) " com a carroça de ${pIni.a}." else " com a maior pedra ${pIni.falarJuiz()}."
        } else "."
        anunciarPausado(
            "Quem inicia a partida: ${novoJogo.nomes[novoJogo.jogadorAtual]}$descIni",
            interromper = false
        )

        continuarLoopPartida()
    }
}

internal suspend fun MainActivity.continuarLoopPartida() {
    val jogo = jogoAtual ?: return

    while (true) {
        for (idx in 0 until jogo.numJogadores) {
            if (jogo.maos[idx].isNullOrEmpty()) {
                val vencedor = jogo.nomes[idx]
                anunciarPausado("$vencedor bateu!", interromper = false)

                if (jogo.modo == 1 || jogo.modo == 3 || jogo.modo == 4) {
                    if (idx == 0) {
                        audioVoz.tocarBaterMesa()
                        audioVoz.tocarAplausos()
                        audioVoz.tocarVitoria()
                        finalizarPartida(venceu = true, empatou = false, "Você bateu e venceu a partida!")
                    } else {
                        audioVoz.tocarBaterMesa()
                        audioVoz.tocarDerrota()
                        finalizarPartida(venceu = false, empatou = false, "$vencedor venceu a partida.")
                    }
                } else {
                    if (idx == 0 || idx == 2) {
                        audioVoz.tocarBaterMesa()
                        audioVoz.tocarAplausos()
                        audioVoz.tocarVitoria()
                        finalizarPartida(
                            venceu = true,
                            empatou = false,
                            "Sua dupla (${jogo.nomes[0]} e ${jogo.nomes[2]}) venceu!"
                        )
                    } else {
                        audioVoz.tocarBaterMesa()
                        audioVoz.tocarDerrota()
                        finalizarPartida(
                            venceu = false,
                            empatou = false,
                            "A dupla adversária (${jogo.nomes[1]} e ${jogo.nomes[3]}) venceu."
                        )
                    }
                }
                return
            }
        }

        if (jogo.estaBloqueado()) {
            if (jogo.modo == 1 || jogo.modo == 3 || jogo.modo == 4) {
                val pUser = contarPontos(jogo.maos[0] ?: emptyList())
                val pAdv = contarPontos(jogo.maos[1] ?: emptyList())
                anunciarPausado(
                    "Jogo fechado! Seus pontos: $pUser. ${jogo.nomes[1]}: $pAdv pontos.",
                    interromper = false
                )
                when {
                    pUser < pAdv -> {
                        audioVoz.tocarBaterMesa()
                        audioVoz.tocarAplausos()
                        audioVoz.tocarVitoria()
                        finalizarPartida(venceu = true, empatou = false, "Você venceu por menor pontuação ($pUser a $pAdv)!")
                    }
                    pUser > pAdv -> {
                        audioVoz.tocarBaterMesa()
                        audioVoz.tocarDerrota()
                        finalizarPartida(venceu = false, empatou = false, "${jogo.nomes[1]} venceu por menor pontuação ($pAdv a $pUser).")
                    }
                    else -> {
                        audioVoz.tocarBaterMesa()
                        finalizarPartida(venceu = false, empatou = true, "Empate por pontuação ($pUser pontos)!")
                    }
                }
            } else {
                val pSuaDupla = contarPontos(jogo.maos[0] ?: emptyList()) + contarPontos(jogo.maos[2] ?: emptyList())
                val pAdvDupla = contarPontos(jogo.maos[1] ?: emptyList()) + contarPontos(jogo.maos[3] ?: emptyList())
                anunciarPausado(
                    "Jogo fechado! Sua dupla: $pSuaDupla pontos. Dupla adversária: $pAdvDupla pontos.",
                    interromper = false
                )
                when {
                    pSuaDupla < pAdvDupla -> {
                        audioVoz.tocarBaterMesa()
                        audioVoz.tocarAplausos()
                        audioVoz.tocarVitoria()
                        finalizarPartida(venceu = true, empatou = false, "Sua dupla venceu por menor pontuação ($pSuaDupla a $pAdvDupla)!")
                    }
                    pSuaDupla > pAdvDupla -> {
                        audioVoz.tocarBaterMesa()
                        audioVoz.tocarDerrota()
                        finalizarPartida(venceu = false, empatou = false, "A dupla adversária venceu por menor pontuação ($pAdvDupla a $pSuaDupla).")
                    }
                    else -> {
                        audioVoz.tocarBaterMesa()
                        finalizarPartida(venceu = false, empatou = true, "Empate por pontuação ($pSuaDupla pontos)!")
                    }
                }
            }
            return
        }

        val curr = jogo.jogadorAtual
        if (curr == 0) {
            val mao = jogo.maos[0] ?: emptyList()
            if (mao.isNotEmpty()) {
                jogo.indiceSelecionado = jogo.indiceSelecionado.coerceIn(0, mao.lastIndex)
            }
            val pedraAtual = mao.getOrNull(jogo.indiceSelecionado)
            val infoPedra = pedraAtual?.let { ". Pedra selecionada: ${it.falarJuiz()}" } ?: ""
            val msgVez = "Sua vez. Mesa: ${falarPontasJuiz(jogo.tabuleiro)}$infoPedra"
            anunciarPausado(msgVez, msgVez, interromper = false, pausaFixaMs = 1600L)
            aguardandoJogadaUsuario = true
            versaoEstado++
            return
        } else if (jogo.modo == 4) {
            aguardandoJogadaUsuario = false
            val msgVez = "Vez de ${jogo.nomes[1]}. Aguardando jogada via Bluetooth..."
            anunciarPausado(msgVez, msgVez, interromper = false, pausaFixaMs = 1200L)
            versaoEstado++
            return
        } else {
            aguardandoJogadaUsuario = false
            executarTurnoIa(jogo, curr)
            jogo.jogadorAtual = (jogo.jogadorAtual + 1) % jogo.numJogadores
            versaoEstado++
        }
    }
}

internal suspend fun MainActivity.executarTurnoIa(jogo: JogoDomino, idxJogador: Int) {
    val nome = jogo.nomes[idxJogador]
    val mao = jogo.maos[idxJogador] ?: return

    while (!temJogadaValida(mao, jogo.tabuleiro)) {
        if ((jogo.modo == 1 || jogo.modo == 3) && jogo.monte.isNotEmpty()) {
            jogo.pescarDoMonte(idxJogador)
            versaoEstado++
            anunciarPausado(
                "$nome não tinha jogada e comprou uma pedra do monte.",
                interromper = false,
                pausaFixaMs = 1800L
            )
        } else {
            if (jogo.tabuleiro.isNotEmpty()) {
                val (esq, dir) = extremidades(jogo.tabuleiro)
                if (esq != null) jogo.passagensJogadores[idxJogador]?.add(esq)
                if (dir != null) jogo.passagensJogadores[idxJogador]?.add(dir)
            }
            audioVoz.tocarPassar()
            anunciarPausado("$nome passou a vez.", interromper = false, pausaFixaMs = 1800L)
            return
        }
    }

    val validas = pedrasJogaveis(mao, jogo.tabuleiro)
    if (validas.isEmpty()) return

    val (pedraEscolhida, ladoEscolhido) = withContext(Dispatchers.Default) {
        if (jogo.tabuleiro.isEmpty()) {
            val pIni = jogo.pedraInicial ?: (mao.find { it.ehCarroca } ?: mao.maxBy { it.soma })
            pIni to null
        } else if (nome == "Luna" || nivelAtual >= 4) {
            motorLuna.escolherMelhorJogada(jogo, idxJogador, validas)
        } else {
            val carrocas = validas.filter { it.ehCarroca }
            val p = if (carrocas.isNotEmpty()) {
                carrocas.maxBy { it.soma }
            } else {
                validas.maxBy { it.soma }
            }
            p to null
        }
    }

    aplicarJogadaNaMesa(jogo, pedraEscolhida, idxJogador, ladoEscolhido)
}

internal suspend fun MainActivity.aplicarJogadaNaMesa(
    jogo: JogoDomino,
    pedra: Pedra,
    idxJogador: Int,
    ladoForcado: String? = null
) {
    val (esquerda, direita) = extremidades(jogo.tabuleiro)
    val nome = jogo.nomes[idxJogador]

    if (esquerda == null || direita == null) {
        jogo.tabuleiro.add(pedra)
        jogo.removerPedra(pedra, idxJogador)
        audioVoz.tocarPedraDomino()
        versaoEstado++
        if (jogo.modo == 4 && idxJogador == 0) {
            gerenciadorBt.enviarComando("DOM_JOGAR:${pedra.a}:${pedra.b}:CENTRO")
        }
        anunciarPausado(
            "$nome jogou ${pedra.formatar()}",
            "$nome jogou ${pedra.falarJuiz()}",
            interromper = false
        )
        return
    }

    val encaixaEsquerda = pedraEncaixa(pedra, esquerda)
    val encaixaDireita = pedraEncaixa(pedra, direita)

    val lado = when {
        ladoForcado == "ESQUERDA" || ladoForcado == "DIREITA" -> ladoForcado
        encaixaEsquerda && encaixaDireita -> if (Random.nextBoolean()) "ESQUERDA" else "DIREITA"
        encaixaEsquerda -> "ESQUERDA"
        else -> "DIREITA"
    }

    if (lado == "ESQUERDA") {
        jogo.tabuleiro.add(0, orientarParaEsquerda(pedra, esquerda))
    } else {
        jogo.tabuleiro.add(orientarParaDireita(pedra, direita))
    }

    jogo.removerPedra(pedra, idxJogador)
    audioVoz.tocarPedraDomino()
    versaoEstado++
    if (jogo.modo == 4 && idxJogador == 0) {
        gerenciadorBt.enviarComando("DOM_JOGAR:${pedra.a}:${pedra.b}:$lado")
    }

    val ladoTexto = lado.lowercase()
    anunciarPausado(
        "$nome jogou ${pedra.formatar()} na $ladoTexto",
        "$nome jogou ${pedra.falarJuiz()} na $ladoTexto",
        interromper = false,
        pausaFixaMs = 2000L
    )

    if (nome == "Luna" && Random.nextDouble() < 0.8) {
        val provocacao = obterProvocacaoLunaJogada(nomeUsuario)
        anunciarPausado(
            "Luna diz: \"$provocacao\"",
            "Luna diz: $provocacao",
            interromper = false,
            pausaFixaMs = 2400L
        )
    }
}

internal suspend fun MainActivity.finalizarPartida(venceu: Boolean, empatou: Boolean, mensagemFinal: String) {
    aguardandoJogadaUsuario = false
    textoResultadoPartida = mensagemFinal
    anunciarPausado(mensagemFinal, mensagemFinal, interromper = true)

    if (venceu && !empatou) {
        val banco = BancoDadosJogosLuna.obterInstancia(this)
        banco.salvarVitoria("DOMINO", nomeUsuario, "MODO_$modoSelecionado", "PONTOS", parceiroSelecionado ?: "Argentina")
        vitoriasJogador = banco.obterTotalVitorias("DOMINO", nomeUsuario)
        anunciarPausado("Total de vitórias salvas no banco: $vitoriasJogador.", interromper = false)
        anunciarPausado("Preparando a próxima partida...", interromper = false)
        iniciarNovaPartida()
    } else {
        telaAtual = TelaJogo.FIM_PARTIDA
        audioVoz.falar(
            "Deseja jogar novamente nesta mesma modalidade ou voltar ao menu principal?",
            interromper = false
        )
    }
}

// --- Ações do Jogador na Partida ---

internal fun MainActivity.acaoPedraAnterior() {
    val jogo = jogoAtual ?: return
    if (!aguardandoJogadaUsuario) return
    val mao = jogo.maos[0] ?: return
    if (mao.isEmpty()) return

    jogo.indiceSelecionado = (jogo.indiceSelecionado - 1 + mao.size) % mao.size
    audioVoz.tocarNavegar()
    val pedra = mao[jogo.indiceSelecionado]
    versaoEstado++
    anunciarImediato(
        "Selecionada: ${pedra.formatar()} (${pedra.falarJuiz()})",
        "Pedra selecionada: ${pedra.falarJuiz()}",
        interromper = true
    )
}

internal fun MainActivity.acaoProximaPedra() {
    val jogo = jogoAtual ?: return
    if (!aguardandoJogadaUsuario) return
    val mao = jogo.maos[0] ?: return
    if (mao.isEmpty()) return

    jogo.indiceSelecionado = (jogo.indiceSelecionado + 1) % mao.size
    audioVoz.tocarNavegar()
    val pedra = mao[jogo.indiceSelecionado]
    versaoEstado++
    anunciarImediato(
        "Selecionada: ${pedra.formatar()} (${pedra.falarJuiz()})",
        "Pedra selecionada: ${pedra.falarJuiz()}",
        interromper = true
    )
}

internal fun MainActivity.acaoSelecionarPedraDireto(indice: Int) {
    val jogo = jogoAtual ?: return
    if (!aguardandoJogadaUsuario) return
    val mao = jogo.maos[0] ?: return
    if (indice !in mao.indices) return

    jogo.indiceSelecionado = indice
    audioVoz.tocarNavegar()
    val pedra = mao[indice]
    versaoEstado++
    anunciarImediato(
        "Selecionada: ${pedra.formatar()} (${pedra.falarJuiz()})",
        "Pedra selecionada: ${pedra.falarJuiz()}",
        interromper = true
    )
}

internal fun MainActivity.acaoJogarPedraDireto(indice: Int) {
    val jogo = jogoAtual ?: return
    if (!aguardandoJogadaUsuario) {
        audioVoz.tocarErro()
        anunciarImediato("Aguarde a sua vez de jogar.", interromper = true)
        return
    }
    val mao = jogo.maos[0] ?: return
    if (indice !in mao.indices) return

    jogo.indiceSelecionado = indice
    val pedra = mao[indice]
    val (esquerda, direita) = extremidades(jogo.tabuleiro)

    if (esquerda == null || direita == null) {
        // Mesa vazia: joga imediatamente
        executarJogadaConfirmadaUsuario(pedra, null)
        return
    }

    val encaixaEsquerda = pedraEncaixa(pedra, esquerda)
    val encaixaDireita = pedraEncaixa(pedra, direita)

    if (!encaixaEsquerda && !encaixaDireita) {
        audioVoz.tocarErro()
        anunciarImediato(
            "A pedra ${pedra.formatar()} não encaixa na mesa.",
            "A pedra ${pedra.falarJuiz()} não encaixa na mesa. As pontas são $esquerda e $direita.",
            interromper = true
        )
        return
    }

    if (encaixaEsquerda && encaixaDireita && esquerda != direita) {
        // Encaixa em duas pontas diferentes: solicita apenas o lado
        pedraPendenteEscolhaLado = pedra
        anunciarImediato(
            "Em qual lado jogar ${pedra.formatar()}? Toque na Esquerda ($esquerda) ou Direita ($direita).",
            "Em qual lado jogar ${pedra.falarJuiz()}? Toque duas vezes em Esquerda ponta $esquerda ou Direita ponta $direita.",
            interromper = true
        )
        return
    }

    val ladoUnico = if (encaixaEsquerda) "ESQUERDA" else "DIREITA"
    executarJogadaConfirmadaUsuario(pedra, ladoUnico)
}

internal fun MainActivity.acaoOuvirPontas() {
    val jogo = jogoAtual ?: return
    val pontas = falarPontasJuiz(jogo.tabuleiro)
    anunciarImediato("Pontas: $pontas", pontas, interromper = true)
}

internal fun MainActivity.acaoJogarPedraSelecionada() {
    val jogo = jogoAtual ?: return
    if (!aguardandoJogadaUsuario) return
    val mao = jogo.maos[0] ?: return
    if (mao.isEmpty()) {
        audioVoz.tocarErro()
        anunciarImediato("Sem pedras.", interromper = true)
        return
    }

    val idxSeguro = jogo.indiceSelecionado.coerceIn(0, mao.lastIndex)
    jogo.indiceSelecionado = idxSeguro
    val pedra = mao[idxSeguro]
    val (esquerda, direita) = extremidades(jogo.tabuleiro)

    if (esquerda == null || direita == null) {
        val pEsperada = jogo.pedraInicial
        if (pEsperada != null && pedra != pEsperada && Pedra(pedra.b, pedra.a) != pEsperada) {
            audioVoz.tocarErro()
            val nomePedra = if (pEsperada.ehCarroca) "a maior carroça (${pEsperada.formatar()})" else "a maior pedra (${pEsperada.formatar()})"
            val falaPedra = if (pEsperada.ehCarroca) "a carroça de ${pEsperada.a}" else "a maior pedra ${pEsperada.falarJuiz()}"
            anunciarImediato(
                "Regra de início: você deve jogar $nomePedra.",
                "Regra de início: você deve jogar $falaPedra.",
                interromper = true
            )
            return
        }
        executarJogadaConfirmadaUsuario(pedra, null)
        return
    }

    val encaixaEsquerda = pedraEncaixa(pedra, esquerda)
    val encaixaDireita = pedraEncaixa(pedra, direita)

    if (!encaixaEsquerda && !encaixaDireita) {
        audioVoz.tocarErro()
        anunciarImediato(
            "A pedra ${pedra.formatar()} não encaixa.",
            "A pedra ${pedra.falarJuiz()} não encaixa.",
            interromper = true
        )
        return
    }

    if (encaixaEsquerda && encaixaDireita && esquerda != direita) {
        pedraPendenteEscolhaLado = pedra
        anunciarImediato(
            "Escolha o lado para jogar ${pedra.formatar()}: Esquerda ($esquerda), Direita ($direita) ou Cancelar.",
            "Escolha o lado para jogar ${pedra.falarJuiz()}: Esquerda, Direita ou Cancelar.",
            interromper = true
        )
        return
    }

    val ladoUnico = if (encaixaEsquerda) "ESQUERDA" else "DIREITA"
    executarJogadaConfirmadaUsuario(pedra, ladoUnico)
}

internal fun MainActivity.executarJogadaConfirmadaUsuario(pedra: Pedra, ladoForcado: String?) {
    val jogo = jogoAtual ?: return
    pedraPendenteEscolhaLado = null
    aguardandoJogadaUsuario = false

    jobPartida?.cancel()
    jobPartida = lifecycleScope.launch {
        aplicarJogadaNaMesa(jogo, pedra, 0, ladoForcado)
        jogo.jogadorAtual = (jogo.jogadorAtual + 1) % jogo.numJogadores
        versaoEstado++
        continuarLoopPartida()
    }
}

internal fun MainActivity.acaoComprarDoMonte() {
    val jogo = jogoAtual ?: return
    if (!aguardandoJogadaUsuario) return
    val mao = jogo.maos[0] ?: return

    if (temJogadaValida(mao, jogo.tabuleiro)) {
        audioVoz.tocarErro()
        anunciarImediato("Você tem jogada válida na mão.", interromper = true)
        return
    }

    if ((jogo.modo == 1 || jogo.modo == 3 || jogo.modo == 4) && jogo.monte.isNotEmpty()) {
        val pedraComprada = jogo.pescarDoMonte(0) ?: return
        jogo.indiceSelecionado = mao.lastIndex
        versaoEstado++
        audioVoz.tocarEmbaralharDomino()

        jobPartida?.cancel()
        jobPartida = lifecycleScope.launch {
            anunciarPausado(
                "Comprou ${pedraComprada.formatar()} (${pedraComprada.falarJuiz()}) do monte.",
                "Comprou ${pedraComprada.falarJuiz()}. Pedra selecionada: ${pedraComprada.falarJuiz()}",
                interromper = true
            )
            if (temJogadaValida(mao, jogo.tabuleiro)) {
                anunciarPausado("Agora você tem jogada.", interromper = false)
            } else if (jogo.monte.isEmpty()) {
                anunciarPausado(
                    "Ainda sem jogada e o monte acabou. O botão Passar a Jogada foi habilitado.",
                    interromper = false
                )
            } else {
                anunciarPausado(
                    "Ainda sem jogada. Restam ${jogo.monte.size} pedra(s) no monte.",
                    interromper = false
                )
            }
        }
    } else if (jogo.modo == 1 || jogo.modo == 3) {
        audioVoz.tocarErro()
        anunciarImediato("Monte vazio. Use o botão Passar a Jogada.", interromper = true)
    } else {
        audioVoz.tocarErro()
        anunciarImediato("Não há monte neste modo de jogo.", interromper = true)
    }
}

internal fun MainActivity.acaoPassarVez() {
    val jogo = jogoAtual ?: return
    if (!aguardandoJogadaUsuario) return
    val mao = jogo.maos[0] ?: return

    if (jogo.monte.isNotEmpty()) {
        audioVoz.tocarErro()
        anunciarImediato("Ainda há pedras no monte. Compre do monte antes de passar a jogada.", interromper = true)
        return
    }

    if (temJogadaValida(mao, jogo.tabuleiro)) {
        audioVoz.tocarErro()
        anunciarImediato("Você tem jogada válida na mão.", interromper = true)
        return
    }

    if (jogo.tabuleiro.isNotEmpty()) {
        val (esq, dir) = extremidades(jogo.tabuleiro)
        if (esq != null) jogo.passagensJogadores[0]?.add(esq)
        if (dir != null) jogo.passagensJogadores[0]?.add(dir)
    }

    aguardandoJogadaUsuario = false
    audioVoz.tocarPassar()
    if (jogo.modo == 4) {
        gerenciadorBt.enviarComando("DOM_PASSAR")
    }

    jobPartida?.cancel()
    jobPartida = lifecycleScope.launch {
        anunciarPausado("Você passou a jogada.", interromper = true)
        if (jogo.advPrincipal == "Luna") {
            val provocacao = obterProvocacaoLunaPassa(nomeUsuario)
            anunciarPausado(
                "Luna diz: \"$provocacao\"",
                "Luna diz: $provocacao",
                interromper = false
            )
        }
        jogo.jogadorAtual = (jogo.jogadorAtual + 1) % jogo.numJogadores
        versaoEstado++
        continuarLoopPartida()
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun MainActivity.TelaPartida() {
    val tick = versaoEstado
    if (tick < 0) return
    val jogo = jogoAtual ?: return
    val maoJogador = jogo.maos[0] ?: emptyList()
    val indiceSeguro = if (maoJogador.isEmpty()) 0 else jogo.indiceSelecionado.coerceIn(0, maoJogador.lastIndex)
    val pedraSelecionada = maoJogador.getOrNull(indiceSeguro)
    val falaPedraSelecionada = pedraSelecionada?.falarJuiz() ?: "nenhuma pedra selecionada"
    val pendenteLado = pedraPendenteEscolhaLado
    val qtdMonte = jogo.monte.size
    val monteVazio = jogo.monte.isEmpty()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Cabeçalho e Status da Partida
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Vez de: ${jogo.nomes[jogo.jogadorAtual]}",
                    color = CorDestaque,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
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

            // Placar de pedras dos outros jogadores e monte
            Card(
                colors = CardDefaults.cardColors(containerColor = CorPainelMesa),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    val infoOutros = (1 until jogo.numJogadores).joinToString("  |  ") { i ->
                        "${jogo.nomes[i]}: ${jogo.maos[i]?.size ?: 0} pç"
                    }
                    Text(text = infoOutros, color = CorTextoClaro, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    if (jogo.modo == 1 || jogo.modo == 3) {
                        Text(
                            text = "Monte: ${jogo.monte.size} pedra(s)  |  Vitórias: $vitoriasJogador",
                            color = CorTextoClaro,
                            fontSize = 13.sp
                        )
                    } else {
                        Text(
                            text = "Vitórias: $vitoriasJogador",
                            color = CorTextoClaro,
                            fontSize = 13.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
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

            // Mesa (Tabuleiro Visual)
            Card(
                colors = CardDefaults.cardColors(containerColor = CorPainelMesa),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Text(
                        text = "Mesa (${falarPontasJuiz(jogo.tabuleiro)}):",
                        color = CorTextoClaro,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    if (jogo.tabuleiro.isEmpty()) {
                        Text("(Mesa vazia — primeira jogada)", color = CorTextoClaro, fontSize = 14.sp)
                    } else {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            jogo.tabuleiro.forEachIndexed { idxMesa, pedraMesa ->
                                key(idxMesa, pedraMesa.a, pedraMesa.b) {
                                    PecaDominoVisual(pedra = pedraMesa, destaque = false, ladoDp = 32.dp)
                                }
                            }
                        }
                    }
                }
            }

            // Mão do Jogador
            Card(
                colors = CardDefaults.cardColors(containerColor = CorPainelMesa),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    val maoCard = jogo.maos[0] ?: emptyList()
                    val idxCard = if (maoCard.isEmpty()) 0 else jogo.indiceSelecionado.coerceIn(0, maoCard.lastIndex)
                    val pedraCard = maoCard.getOrNull(idxCard)
                    val txtSelecionada = pedraCard?.let { "${it.formatar()} (${it.falarJuiz()})" } ?: "Nenhuma"
                    val falaSelecionadaCard = pedraCard?.falarJuiz() ?: "nenhuma pedra selecionada"
                    Text(
                        text = "Sua mão (${maoCard.size}) — Selecionada: $txtSelecionada",
                        color = CorTextoClaro,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.semantics {
                            contentDescription = "Sua mão com ${maoCard.size} pedras. Pedra selecionada: $falaSelecionadaCard"
                            stateDescription = "Pedra selecionada: $falaSelecionadaCard"
                            liveRegion = LiveRegionMode.Polite
                        }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        maoCard.forEachIndexed { idx, pedraMao ->
                            val estaSelecionada = (idx == idxCard)
                            // Chave estável (sem 'estaSelecionada') para o TalkBack manter o foco
                            key(idx, pedraMao.a, pedraMao.b) {
                                PecaDominoVisual(
                                    pedra = pedraMao,
                                    destaque = estaSelecionada,
                                    ladoDp = 36.dp,
                                    posicaoNaMao = idx + 1,
                                    totalNaMao = maoCard.size,
                                    aoClicar = { acaoJogarPedraDireto(idx) }
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Painel de Controles Acessíveis Grandes na Parte Inferior
        if (pendenteLado != null) {
            val (esq, dir) = extremidades(jogo.tabuleiro)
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
                        text = "Em qual lado jogar ${pendenteLado.formatar()} (${pendenteLado.falarJuiz()})?",
                        color = CorDestaque,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { executarJogadaConfirmadaUsuario(pendenteLado, "ESQUERDA") },
                            colors = ButtonDefaults.buttonColors(containerColor = CorDestaque, contentColor = Color.Black),
                            modifier = Modifier
                                .weight(1f)
                                .height(56.dp)
                                .semantics(mergeDescendants = true) {
                                    contentDescription = "Jogar ${pendenteLado.falarJuiz()} na esquerda, ponta $esq"
                                    role = Role.Button
                                }
                        ) {
                            Text("◀ ESQUERDA ($esq)", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = { executarJogadaConfirmadaUsuario(pendenteLado, "DIREITA") },
                            colors = ButtonDefaults.buttonColors(containerColor = CorDestaque, contentColor = Color.Black),
                            modifier = Modifier
                                .weight(1f)
                                .height(56.dp)
                                .semantics(mergeDescendants = true) {
                                    contentDescription = "Jogar ${pendenteLado.falarJuiz()} na direita, ponta $dir"
                                    role = Role.Button
                                }
                        ) {
                            Text("DIREITA ($dir) ▶", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Button(
                        onClick = {
                            pedraPendenteEscolhaLado = null
                            anunciarImediato("Cancelado.", interromper = true)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .semantics(mergeDescendants = true) {
                                contentDescription = "Cancelar escolha de lado"
                                role = Role.Button
                            }
                    ) {
                        Text("Cancelar", fontSize = 16.sp)
                    }
                }
            }
        } else {
            val podeComprarMonte = aguardandoJogadaUsuario && !monteVazio
            val podePassarJogada = aguardandoJogadaUsuario && monteVazio
            val pontasAtuais = falarPontasJuiz(jogo.tabuleiro)

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { acaoPedraAnterior() },
                        enabled = aguardandoJogadaUsuario && maoJogador.isNotEmpty(),
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp)
                            .semantics(mergeDescendants = true) {
                                contentDescription = "Pedra anterior. Pedra selecionada: $falaPedraSelecionada"
                                stateDescription = "Pedra selecionada: $falaPedraSelecionada"
                                role = Role.Button
                                if (aguardandoJogadaUsuario && maoJogador.isNotEmpty()) {
                                    onClick(label = "Selecionar pedra anterior") {
                                        acaoPedraAnterior()
                                        true
                                    }
                                }
                            }
                    ) {
                        Text("◀ Pedra Anterior", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = { acaoProximaPedra() },
                        enabled = aguardandoJogadaUsuario && maoJogador.isNotEmpty(),
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp)
                            .semantics(mergeDescendants = true) {
                                contentDescription = "Próxima pedra. Pedra selecionada: $falaPedraSelecionada"
                                stateDescription = "Pedra selecionada: $falaPedraSelecionada"
                                role = Role.Button
                                if (aguardandoJogadaUsuario && maoJogador.isNotEmpty()) {
                                    onClick(label = "Selecionar próxima pedra") {
                                        acaoProximaPedra()
                                        true
                                    }
                                }
                            }
                    ) {
                        Text("Próxima Pedra ▶", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Button(
                    onClick = { acaoJogarPedraSelecionada() },
                    enabled = aguardandoJogadaUsuario && pedraSelecionada != null,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CorDestaque,
                        contentColor = Color.Black
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .semantics(mergeDescendants = true) {
                            contentDescription = if (pedraSelecionada != null) {
                                "Jogar pedra selecionada: $falaPedraSelecionada"
                            } else {
                                "Jogar pedra: nenhuma pedra selecionada"
                            }
                            stateDescription = "Pedra selecionada: $falaPedraSelecionada"
                            role = Role.Button
                            if (aguardandoJogadaUsuario && pedraSelecionada != null) {
                                onClick(label = "Jogar pedra $falaPedraSelecionada") {
                                    acaoJogarPedraSelecionada()
                                    true
                                }
                            }
                        }
                ) {
                    val labelPedra = pedraSelecionada?.let { "${it.formatar()} (${it.falarJuiz()})" } ?: ""
                    Text(
                        text = "JOGAR PEDRA $labelPedra",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { acaoOuvirPontas() },
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .semantics(mergeDescendants = true) {
                                contentDescription = "Ouvir pontas da mesa. Pontas atuais: $pontasAtuais"
                                stateDescription = "Mesa: $pontasAtuais"
                                role = Role.Button
                                onClick(label = "Ouvir pontas da mesa") {
                                    acaoOuvirPontas()
                                    true
                                }
                            }
                    ) {
                        Text("Ouvir Pontas", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    }
                    if (jogo.modo == 1 || jogo.modo == 3) {
                        Button(
                            onClick = { acaoComprarDoMonte() },
                            enabled = podeComprarMonte,
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp)
                                .semantics(mergeDescendants = true) {
                                    contentDescription = if (!monteVazio) {
                                        "Comprar pedra do monte. Restam $qtdMonte pedras no monte"
                                    } else {
                                        "Comprar pedra do monte. Monte vazio, botão desabilitado"
                                    }
                                    stateDescription = when {
                                        !aguardandoJogadaUsuario -> "Desabilitado, aguardando sua vez"
                                        !monteVazio -> "Habilitado, $qtdMonte pedras no monte"
                                        else -> "Desabilitado, monte vazio"
                                    }
                                    role = Role.Button
                                    if (podeComprarMonte) {
                                        onClick(label = "Comprar pedra do monte") {
                                            acaoComprarDoMonte()
                                            true
                                        }
                                    }
                                }
                        ) {
                            Text("Comprar ($qtdMonte)", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }

                Button(
                    onClick = { acaoPassarVez() },
                    enabled = podePassarJogada,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .semantics(mergeDescendants = true) {
                            contentDescription = if (monteVazio) {
                                "Passar a jogada. Botão habilitado, não há pedras no monte"
                            } else {
                                "Passar a jogada. Botão desabilitado porque ainda há $qtdMonte pedras no monte"
                            }
                            stateDescription = when {
                                !aguardandoJogadaUsuario -> "Desabilitado, aguardando sua vez"
                                !monteVazio -> "Desabilitado, há $qtdMonte pedras no monte"
                                else -> "Habilitado, sem pedras no monte"
                            }
                            role = Role.Button
                            if (podePassarJogada) {
                                onClick(label = "Passar a jogada") {
                                    acaoPassarVez()
                                    true
                                }
                            }
                        }
                ) {
                    val textoPassar = if (monteVazio) {
                        "Passar a Jogada"
                    } else {
                        "Passar a Jogada (Monte: $qtdMonte)"
                    }
                    Text(textoPassar, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
internal fun MainActivity.TelaFimPartida() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "FIM DA PARTIDA",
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
            onClick = { iniciarNovaPartida() },
            colors = ButtonDefaults.buttonColors(containerColor = CorDestaque, contentColor = Color.Black),
            modifier = Modifier.fillMaxWidth().height(60.dp)
        ) {
            Text("JOGAR NOVAMENTE", fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(14.dp))

        Button(
            onClick = {
                telaAtual = TelaJogo.SELECAO_JOGO
                anunciarSelecaoJogo()
            },
            modifier = Modifier.fillMaxWidth().height(56.dp)
        ) {
            Text("VOLTAR À ESCOLHA DE JOGO", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
    }
}
