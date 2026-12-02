package com.edson.dominoacessivel

import android.view.KeyEvent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

enum class SubTelaYugioh {
    ESCOLHA_DECK,
    PERSONALIZAR_CARTAS,
    BLUETOOTH_SALA,
    ARENA_DUELO,
    FIM_DUELO
}

class EstadoYugiohLuna {
    var subTela by mutableStateOf(SubTelaYugioh.ESCOLHA_DECK)
    var indiceDeckJogador by mutableIntStateOf(0)
    var indiceDeckOponente by mutableIntStateOf(3) // Padrão: enfrentar Luna (Deck 4)
    var vitoriasYugioh by mutableIntStateOf(0)
    var torneiosVencidosYugioh by mutableIntStateOf(0)
    var bancoDados: BancoDadosJogosLuna? = null
    var modoJogo by mutableStateOf(ModoJogoYugioh.DUELO_AVULSO)
    var dadosTorneio by mutableStateOf(DadosTorneioYugioh())
    var versao by mutableIntStateOf(0)

    val idsCartasDeckPersonalizado = mutableStateListOf<Int>().apply {
        addAll(CatalogoYugiohLuna.decksPredefinidos[0].idsCartasPadrao)
    }

    var partidaAtual by mutableStateOf<PartidaYugiohLuna?>(null)
    var ultimaNarracao by mutableStateOf(
        "Bem-vindo ao Yu-Gi-Oh! Duelo Acessível da Luna! Escolha seu Deck para duelar."
    )
    var jobTurnoIa: Job? = null
    var gerenciadorBluetooth by mutableStateOf<GerenciadorBluetoothDuelo?>(null)

    fun abrirTelaBluetooth(context: android.content.Context, audioVoz: GerenciadorAudioVoz) {
        if (gerenciadorBluetooth == null) {
            gerenciadorBluetooth = GerenciadorBluetoothDuelo(context).apply {
                aoReceberComando = { cmd -> processarComandoBluetooth(cmd, audioVoz) }
            }
        }
        gerenciadorBluetooth?.atualizarDispositivosPareados()
        subTela = SubTelaYugioh.BLUETOOTH_SALA
        val msg = "Modo Duelo Bluetooth! Crie uma sala para esperar seu oponente ou conecte ao celular pareado."
        ultimaNarracao = msg
        audioVoz.falar(msg, interromper = true)
        versao++
    }

    fun iniciarDueloBluetooth(nomeOponenteRemoto: String, idDeckRemoto: Int, audioVoz: GerenciadorAudioVoz, nomeJogador: String) {
        modoJogo = ModoJogoYugioh.DUELO_BLUETOOTH
        val decks = CatalogoYugiohLuna.decksPredefinidos
        val deckJogInfo = decks[indiceDeckJogador]
        val deckOpInfo = decks.firstOrNull { it.id == idDeckRemoto } ?: decks[0]

        val cartasJog = idsCartasDeckPersonalizado.map { CatalogoYugiohLuna.buscarCartaPorId(it) }
        val cartasOp = deckOpInfo.idsCartasPadrao.map { CatalogoYugiohLuna.buscarCartaPorId(it) }

        val nova = PartidaYugiohLuna(
            nomeJogador = nomeJogador,
            nomeOponente = nomeOponenteRemoto,
            nomeDeckJogador = deckJogInfo.nomeDeck,
            nomeDeckOponente = deckOpInfo.nomeDeck,
            cartasIniciaisJogador = cartasJog,
            cartasIniciaisOponente = cartasOp
        )
        partidaAtual = nova
        subTela = SubTelaYugioh.ARENA_DUELO
        versao++

        val msg = "📡 Duelo Bluetooth Conectado! $nomeJogador contra $nomeOponenteRemoto! " +
            "Turno 1: Sua vez, $nomeJogador! " + obterTextoMaoAtualizada(nova)
        ultimaNarracao = msg
        audioVoz.tocarConfirmar()
        audioVoz.falar(msg, interromper = true)
    }

    fun processarComandoBluetooth(cmd: String, audioVoz: GerenciadorAudioVoz) {
        val partes = cmd.split(":")
        when (partes.getOrNull(0)) {
            "START" -> {
                val nomeOp = partes.getOrNull(1) ?: "Oponente Bluetooth"
                val deckOpId = partes.getOrNull(2)?.toIntOrNull() ?: 1
                iniciarDueloBluetooth(nomeOp, deckOpId, audioVoz, "Duelista")
            }
            "JOGAR" -> {
                val idCarta = partes.getOrNull(1)?.toIntOrNull() ?: 0
                val atk = partes.getOrNull(2)?.toBooleanStrictOrNull() ?: true
                partidaAtual?.let { p ->
                    val carta = CatalogoYugiohLuna.buscarCartaPorId(idCarta)
                    if (carta.tipo == TipoCartaYugioh.MONSTRO) {
                        if (p.monstrosOponente.size >= 3) {
                            val antigo = p.monstrosOponente.removeAt(0)
                            p.cemiterioOponente.add(antigo.cartaBase)
                        }
                        val novoOp = MonstroEmCampoYugioh(carta, carta.atk, carta.def, atk, !atk)
                        val efeitoTxt = if (atk) p.aplicarEfeitoInvocacao(novoOp, doJogador = false) else ""
                        p.monstrosOponente.add(novoOp)
                        audioVoz.tocarConfirmar()
                        val msg = if (atk) {
                            "${p.nomeOponente} invocou ${carta.nome} em Posição de Ataque (${novoOp.atkAtual} ATK) via Bluetooth!$efeitoTxt"
                        } else {
                            "${p.nomeOponente} colocou um monstro oculto em Posição de Defesa via Bluetooth!"
                        }
                        ultimaNarracao = msg
                        audioVoz.falar(msg, interromper = true)
                        checarVitoriaOuDerrota(p, audioVoz)
                    } else if (carta.tipo == TipoCartaYugioh.ARMADILHA) {
                        p.armadilhaOponente?.let { p.cemiterioOponente.add(it) }
                        p.armadilhaOponente = carta
                        audioVoz.tocarConfirmar()
                        val msg = "${p.nomeOponente} colocou uma Armadilha virada para baixo."
                        ultimaNarracao = msg
                        audioVoz.falar(msg, interromper = true)
                    }
                    versao++
                }
            }
            "ATACAR" -> {
                partidaAtual?.let { p ->
                    val mOp = p.monstrosOponente.firstOrNull { it.emAtaque }
                    if (mOp != null) {
                        val res = p.resolverAtaqueOponente(mOp)
                        if (res.sucesso) {
                            if (res.somPositivo) audioVoz.tocarVitoria()
                            else if (res.somNegativo) audioVoz.tocarDerrota()
                            else audioVoz.tocarConfirmar()
                            ultimaNarracao = res.mensagem
                            audioVoz.falar(res.mensagem, interromper = true)
                        }
                        checarVitoriaOuDerrota(p, audioVoz)
                        versao++
                    }
                }
            }
            "PASSAR" -> {
                partidaAtual?.let { p ->
                    p.turnoNumero++
                    p.vezDoJogador = true
                    p.invocacaoNormalUsadaNoTurno = false
                    p.monstrosJogador.forEach {
                        it.jaAtacouNesteTurno = false
                        it.mudouPosicaoNesteTurno = false
                        it.usouEfeitoNesteTurno = false
                    }
                    val c = p.comprarCarta(paraJogador = true)
                    if (p.checarVitoriaExodia() || p.dueloEncerrado) {
                        checarVitoriaOuDerrota(p, audioVoz)
                        versao++
                        return
                    }
                    val txt = c?.let { "Você comprou ${it.nome}." } ?: ""
                    val msg = "${p.nomeOponente} encerrou a vez. Turno ${p.turnoNumero}: Sua vez! $txt"
                    ultimaNarracao = msg
                    audioVoz.tocarConfirmar()
                    audioVoz.falar(msg, interromper = true)
                    versao++
                }
            }
        }
    }

    fun selecionarDeckBase(indice: Int, audioVoz: GerenciadorAudioVoz, nomeJogador: String) {
        val decks = CatalogoYugiohLuna.decksPredefinidos
        indiceDeckJogador = indice.coerceIn(0, decks.lastIndex)
        idsCartasDeckPersonalizado.clear()
        idsCartasDeckPersonalizado.addAll(decks[indiceDeckJogador].idsCartasPadrao)
        val deck = decks[indiceDeckJogador]
        val msg = "Deck selecionado para $nomeJogador: ${deck.nomeDeck}. ${deck.descricao} Total de ${idsCartasDeckPersonalizado.size} cartas."
        ultimaNarracao = msg
        audioVoz.tocarConfirmar()
        audioVoz.falar(msg, interromper = true)
        versao++
    }

    fun alternarOponente(audioVoz: GerenciadorAudioVoz) {
        val decks = CatalogoYugiohLuna.decksPredefinidos
        indiceDeckOponente = (indiceDeckOponente + 1) % decks.size
        val op = decks[indiceDeckOponente]
        val msg = "Oponente alterado para ${op.personagem} usando ${op.nomeDeck}."
        ultimaNarracao = msg
        audioVoz.tocarNavegar()
        audioVoz.falar(msg, interromper = true)
        versao++
    }

    fun contarCopiasNoDeck(idCarta: Int): Int {
        return idsCartasDeckPersonalizado.count { it == idCarta }
    }

    fun adicionarCartaAoDeck(carta: CartaYugioh, audioVoz: GerenciadorAudioVoz) {
        val copias = contarCopiasNoDeck(carta.id)
        if (copias >= 3) {
            audioVoz.tocarErro()
            val msg = "Limite máximo de 3 cópias de ${carta.nome} atingido."
            ultimaNarracao = msg
            audioVoz.falar(msg, interromper = true)
            return
        }
        if (idsCartasDeckPersonalizado.size >= 30) {
            audioVoz.tocarErro()
            val msg = "Seu Deck já está com o limite máximo de 30 cartas. Remova uma carta antes."
            ultimaNarracao = msg
            audioVoz.falar(msg, interromper = true)
            return
        }
        idsCartasDeckPersonalizado.add(carta.id)
        audioVoz.tocarConfirmar()
        val msg = "Adicionada 1 cópia de ${carta.nome}. Agora você tem ${copias + 1} cópia(s) no Deck (${idsCartasDeckPersonalizado.size} cartas no total)."
        ultimaNarracao = msg
        audioVoz.falar(msg, interromper = true)
        versao++
    }

    fun removerCartaDoDeck(carta: CartaYugioh, audioVoz: GerenciadorAudioVoz) {
        val copias = contarCopiasNoDeck(carta.id)
        if (copias <= 0) {
            audioVoz.tocarErro()
            val msg = "Você não tem cópias de ${carta.nome} no Deck."
            ultimaNarracao = msg
            audioVoz.falar(msg, interromper = true)
            return
        }
        if (idsCartasDeckPersonalizado.size <= 12) {
            audioVoz.tocarErro()
            val msg = "O Deck precisa ter pelo menos 12 cartas para iniciar o duelo."
            ultimaNarracao = msg
            audioVoz.falar(msg, interromper = true)
            return
        }
        idsCartasDeckPersonalizado.remove(carta.id)
        audioVoz.tocarNavegar()
        val msg = "Removida 1 cópia de ${carta.nome}. Restam ${copias - 1} cópia(s) no Deck (${idsCartasDeckPersonalizado.size} cartas no total)."
        ultimaNarracao = msg
        audioVoz.falar(msg, interromper = true)
        versao++
    }

    fun iniciarDuelo(nomeJogador: String, audioVoz: GerenciadorAudioVoz) {
        jobTurnoIa?.cancel()
        modoJogo = ModoJogoYugioh.DUELO_AVULSO
        val decks = CatalogoYugiohLuna.decksPredefinidos
        val deckJogInfo = decks[indiceDeckJogador]
        val deckOpInfo = decks[indiceDeckOponente]

        val cartasJog = idsCartasDeckPersonalizado.map { CatalogoYugiohLuna.buscarCartaPorId(it) }
        val ehLuna = deckOpInfo.personagem.contains("Luna", ignoreCase = true)
        val cartasOp = if (ehLuna) {
            val aprendidas = bancoDados?.obterCartasFavoritasJogador(limite = 4) ?: emptyList()
            CatalogoYugiohLuna.gerarDeckAleatorioLuna(aprendidas)
        } else {
            deckOpInfo.idsCartasPadrao.map { CatalogoYugiohLuna.buscarCartaPorId(it) }
        }

        val nova = PartidaYugiohLuna(
            nomeJogador = nomeJogador,
            nomeOponente = deckOpInfo.personagem,
            nomeDeckJogador = deckJogInfo.nomeDeck,
            nomeDeckOponente = deckOpInfo.nomeDeck,
            cartasIniciaisJogador = cartasJog,
            cartasIniciaisOponente = cartasOp
        )
        partidaAtual = nova
        subTela = SubTelaYugioh.ARENA_DUELO
        versao++

        if (nova.checarVitoriaExodia()) {
            checarVitoriaOuDerrota(nova, audioVoz)
            return
        }

        val msg = "É hora do Duelo! Duelista $nomeJogador (${deckJogInfo.personagem}) contra ${deckOpInfo.personagem}! " +
            "Ambos começam com 4000 Pontos de Vida e 5 cartas na mão. " +
            "Turno 1: Sua vez, $nomeJogador! " + obterTextoMaoAtualizada(nova)
        ultimaNarracao = msg
        audioVoz.tocarConfirmar()
        audioVoz.falar(msg, interromper = true)
    }

    fun iniciarTorneio(nomeJogador: String, audioVoz: GerenciadorAudioVoz) {
        jobTurnoIa?.cancel()
        modoJogo = ModoJogoYugioh.TORNEIO

        // Sorteia 2 oponentes distintos para Quartas e Semifinal
        val todosDecks = CatalogoYugiohLuna.decksPredefinidos
        val rivaisPossiveis = todosDecks.filterIndexed { idx, _ -> idx != 3 && idx != indiceDeckJogador }
        val rivaisSorteados = rivaisPossiveis.shuffled(kotlin.random.Random(System.nanoTime()))
        val opQuartas = rivaisSorteados.getOrElse(0) { todosDecks[0] }
        val opSemis = rivaisSorteados.getOrElse(1) { todosDecks[1] }

        // Gera o Deck dinâmico da Luna para a Grande Final, incorporando as táticas aprendidas do duelista
        val aprendidas = bancoDados?.obterCartasFavoritasJogador(limite = 4) ?: emptyList()
        val cartasLuna = CatalogoYugiohLuna.gerarDeckAleatorioLuna(aprendidas)
        val titulosLuna = listOf(
            "Deck Surpresa Imprevisível da Luna",
            "Deck Caos Mágico da Luna",
            "Deck Lendário Secreto da Luna",
            "Deck Desafio Extremo da Luna",
            "Deck Poder Cósmico da Luna"
        )
        val nomeDeckLuna = titulosLuna.random(kotlin.random.Random(System.nanoTime()))

        dadosTorneio = DadosTorneioYugioh(
            faseAtual = 1,
            oponenteQuartas = opQuartas,
            oponenteSemifinal = opSemis,
            deckLunaFinalCartas = cartasLuna,
            nomeDeckLunaFinal = nomeDeckLuna
        )

        val deckJogInfo = todosDecks[indiceDeckJogador]
        val cartasJog = idsCartasDeckPersonalizado.map { CatalogoYugiohLuna.buscarCartaPorId(it) }
        val cartasOp = opQuartas.idsCartasPadrao.map { CatalogoYugiohLuna.buscarCartaPorId(it) }

        val nova = PartidaYugiohLuna(
            nomeJogador = nomeJogador,
            nomeOponente = opQuartas.personagem,
            nomeDeckJogador = deckJogInfo.nomeDeck,
            nomeDeckOponente = opQuartas.nomeDeck,
            cartasIniciaisJogador = cartasJog,
            cartasIniciaisOponente = cartasOp
        )
        partidaAtual = nova
        subTela = SubTelaYugioh.ARENA_DUELO
        versao++

        if (nova.checarVitoriaExodia()) {
            checarVitoriaOuDerrota(nova, audioVoz)
            return
        }

        val msg = "🏆 Bem-vindo ao Grande Torneio da Luna! São 3 fases eliminatórias: Quartas de Final, Semifinal e a Grande Final contra Luna, a Campeã Invicta! " +
            "Fase 1: Quartas de Final! Seu primeiro oponente sorteado é ${opQuartas.personagem} usando ${opQuartas.nomeDeck}! " +
            "Ambos começam com 4000 Pontos de Vida. Turno 1: Sua vez, $nomeJogador! " + obterTextoMaoAtualizada(nova)
        ultimaNarracao = msg
        audioVoz.tocarConfirmar()
        audioVoz.falar(msg, interromper = true)
    }

    fun avancarFaseTorneio(nomeJogador: String, audioVoz: GerenciadorAudioVoz) {
        jobTurnoIa?.cancel()
        val todosDecks = CatalogoYugiohLuna.decksPredefinidos
        val deckJogInfo = todosDecks[indiceDeckJogador]
        val cartasJog = idsCartasDeckPersonalizado.map { CatalogoYugiohLuna.buscarCartaPorId(it) }

        if (dadosTorneio.faseAtual == 1) {
            dadosTorneio.faseAtual = 2
            val opSemis = dadosTorneio.oponenteSemifinal ?: todosDecks[1]
            val cartasOp = opSemis.idsCartasPadrao.map { CatalogoYugiohLuna.buscarCartaPorId(it) }

            val nova = PartidaYugiohLuna(
                nomeJogador = nomeJogador,
                nomeOponente = opSemis.personagem,
                nomeDeckJogador = deckJogInfo.nomeDeck,
                nomeDeckOponente = opSemis.nomeDeck,
                cartasIniciaisJogador = cartasJog,
                cartasIniciaisOponente = cartasOp
            )
            partidaAtual = nova
            subTela = SubTelaYugioh.ARENA_DUELO
            versao++

            if (nova.checarVitoriaExodia()) {
                checarVitoriaOuDerrota(nova, audioVoz)
                return
            }

            val msg = "⚔️ SEMIFINAL DO TORNEIO DA LUNA! Duelista $nomeJogador contra ${opSemis.personagem} (${opSemis.nomeDeck})! " +
                "Quem vencer avança para a Grande Final contra a Luna! Turno 1: Sua vez, $nomeJogador! " + obterTextoMaoAtualizada(nova)
            ultimaNarracao = msg
            audioVoz.tocarConfirmar()
            audioVoz.falar(msg, interromper = true)
        } else if (dadosTorneio.faseAtual == 2) {
            dadosTorneio.faseAtual = 3
            val cartasLuna = dadosTorneio.deckLunaFinalCartas
            val nomeDeckLuna = dadosTorneio.nomeDeckLunaFinal

            val nova = PartidaYugiohLuna(
                nomeJogador = nomeJogador,
                nomeOponente = "Luna (A Grande Finalista)",
                nomeDeckJogador = deckJogInfo.nomeDeck,
                nomeDeckOponente = nomeDeckLuna,
                cartasIniciaisJogador = cartasJog,
                cartasIniciaisOponente = cartasLuna
            )
            partidaAtual = nova
            subTela = SubTelaYugioh.ARENA_DUELO
            versao++

            if (nova.checarVitoriaExodia()) {
                checarVitoriaOuDerrota(nova, audioVoz)
                return
            }

            val msg = "👑 GRANDE FINAL DO TORNEIO DA LUNA! Duelista $nomeJogador contra a Pequena LUNA! " +
                "A Luna é uma adorável criança prodígio de 8 anos, cheia de imaginação, que montou seu $nomeDeckLuna de forma divertida e aleatória para esta Final! " +
                "O troféu dourado do torneio está em jogo! Turno 1: Sua vez, $nomeJogador! " + obterTextoMaoAtualizada(nova)
            ultimaNarracao = msg
            audioVoz.tocarConfirmar()
            audioVoz.falar(msg, interromper = true)
        }
    }

    fun reiniciarTorneio(nomeJogador: String, audioVoz: GerenciadorAudioVoz) {
        iniciarTorneio(nomeJogador, audioVoz)
    }

    fun obterTextoMaoAtualizada(p: PartidaYugiohLuna): String {
        if (p.maoJogador.isEmpty()) {
            return "Sua mão agora está vazia."
        }
        val cartasTexto = p.maoJogador.mapIndexed { i, c ->
            val sel = if (i == p.indiceCartaMaoSelecionada) " [selecionada]" else ""
            "Carta ${i + 1}$sel: ${c.nome}"
        }.joinToString(", ")
        val cartaAtual = p.maoJogador.getOrNull(p.indiceCartaMaoSelecionada)?.let { " Carta pronta para jogar: ${it.falarCompleta()}" } ?: ""
        return "Sua mão atualizada tem ${p.maoJogador.size} carta(s): $cartasTexto.$cartaAtual"
    }

    fun narrarMaoAtualizada(audioVoz: GerenciadorAudioVoz) {
        val p = partidaAtual ?: return
        val msg = obterTextoMaoAtualizada(p)
        ultimaNarracao = msg
        audioVoz.tocarNavegar()
        audioVoz.falar(msg, interromper = true)
        versao++
    }

    fun navegarMaoAnterior(audioVoz: GerenciadorAudioVoz) {
        val p = partidaAtual ?: return
        if (p.maoJogador.isEmpty()) {
            audioVoz.tocarErro()
            audioVoz.falar("Sua mão está vazia.", interromper = true)
            return
        }
        p.indiceCartaMaoSelecionada = (p.indiceCartaMaoSelecionada - 1 + p.maoJogador.size) % p.maoJogador.size
        val c = p.maoJogador[p.indiceCartaMaoSelecionada]
        audioVoz.tocarNavegar()
        val msg = "Carta ${p.indiceCartaMaoSelecionada + 1} de ${p.maoJogador.size}: ${c.falarCompleta()}"
        ultimaNarracao = msg
        audioVoz.falar(msg, interromper = true)
        versao++
    }

    fun navegarMaoProxima(audioVoz: GerenciadorAudioVoz) {
        val p = partidaAtual ?: return
        if (p.maoJogador.isEmpty()) {
            audioVoz.tocarErro()
            audioVoz.falar("Sua mão está vazia.", interromper = true)
            return
        }
        p.indiceCartaMaoSelecionada = (p.indiceCartaMaoSelecionada + 1) % p.maoJogador.size
        val c = p.maoJogador[p.indiceCartaMaoSelecionada]
        audioVoz.tocarNavegar()
        val msg = "Carta ${p.indiceCartaMaoSelecionada + 1} de ${p.maoJogador.size}: ${c.falarCompleta()}"
        ultimaNarracao = msg
        audioVoz.falar(msg, interromper = true)
        versao++
    }

    fun selecionarCartaMaoDireto(indice: Int, audioVoz: GerenciadorAudioVoz) {
        val p = partidaAtual ?: return
        if (indice !in p.maoJogador.indices) return
        p.indiceCartaMaoSelecionada = indice
        val c = p.maoJogador[indice]
        audioVoz.tocarNavegar()
        val msg = "Selecionada carta ${indice + 1}: ${c.falarCompleta()}"
        ultimaNarracao = msg
        audioVoz.falar(msg, interromper = true)
        versao++
    }

    fun tocarEJogarCartaMao(indice: Int, audioVoz: GerenciadorAudioVoz) {
        val p = partidaAtual ?: return
        if (indice !in p.maoJogador.indices) return
        p.indiceCartaMaoSelecionada = indice
        jogarCartaSelecionada(emAtaque = true, audioVoz = audioVoz)
    }

    fun jogarCartaSelecionada(emAtaque: Boolean, audioVoz: GerenciadorAudioVoz) {
        val p = partidaAtual ?: return
        if (!p.vezDoJogador || p.dueloEncerrado) {
            audioVoz.tocarErro()
            audioVoz.falar("Aguarde a sua vez de jogar.", interromper = true)
            return
        }
        if (p.maoJogador.isEmpty()) {
            audioVoz.tocarErro()
            audioVoz.falar("Você não tem cartas na mão.", interromper = true)
            return
        }
        val idx = p.indiceCartaMaoSelecionada.coerceIn(0, p.maoJogador.lastIndex)
        val carta = p.maoJogador[idx]

        when (carta.tipo) {
            TipoCartaYugioh.MONSTRO -> invocarMonstroJogador(p, idx, carta, emAtaque, audioVoz)
            TipoCartaYugioh.MAGIA -> ativarMagiaJogador(p, idx, carta, audioVoz)
            TipoCartaYugioh.ARMADILHA -> armarArmadilhaJogador(p, idx, carta, audioVoz)
        }
    }

    private fun invocarMonstroJogador(
        p: PartidaYugiohLuna,
        idxMao: Int,
        carta: CartaYugioh,
        emAtaque: Boolean,
        audioVoz: GerenciadorAudioVoz
    ) {
        if (p.invocacaoNormalUsadaNoTurno) {
            audioVoz.tocarErro()
            val msg = "Você já realizou uma Invocação Normal neste turno. Ataque com seu monstro ou passe o turno."
            ultimaNarracao = msg
            audioVoz.falar(msg, interromper = true)
            return
        }

        val tributos = carta.tributosNecessarios
        var txtTributo = ""
        if (tributos > 0) {
            if (p.monstrosJogador.size < tributos) {
                audioVoz.tocarErro()
                val msg = "Tributo insuficiente! ${carta.nome} é de Nível ${carta.nivel} e exige $tributos monstro(s) em campo como Tributo! Seu campo tem apenas ${p.monstrosJogador.size} monstro(s) no momento. Invoque primeiro monstros de nível 1 a 4 para acumular os tributos necessários."
                ultimaNarracao = msg
                audioVoz.falar(msg, interromper = true)
                return
            }
            val sacrificados = mutableListOf<String>()
            repeat(tributos) {
                val sacrificado = p.monstrosJogador.removeAt(0)
                p.cemiterioJogador.add(sacrificado.cartaBase)
                sacrificados.add(sacrificado.cartaBase.nome)
            }
            txtTributo = "Tributo de $tributos monstro(s) realizado com sucesso! Você ofereceu ${sacrificados.joinToString(" e ")} como Tributo na arena! "
        } else if (p.monstrosJogador.size >= 3) {
            // Limite de até 3 monstros no campo (regras oficiais de Speed Duel). Substitui o mais antigo.
            val antigo = p.monstrosJogador.removeAt(0)
            p.cemiterioJogador.add(antigo.cartaBase)
            txtTributo = "${antigo.cartaBase.nome} foi enviado ao cemitério para abrir espaço na arena. "
        }

        p.maoJogador.removeAt(idxMao)
        if (p.maoJogador.isNotEmpty()) {
            p.indiceCartaMaoSelecionada = p.indiceCartaMaoSelecionada.coerceIn(0, p.maoJogador.lastIndex)
        } else {
            p.indiceCartaMaoSelecionada = 0
        }

        val novoMonstro = MonstroEmCampoYugioh(
            cartaBase = carta,
            atkAtual = carta.atk,
            defAtual = carta.def,
            emAtaque = emAtaque,
            oculto = !emAtaque,
            mudouPosicaoNesteTurno = true // Regra oficial: não pode mudar de posição no turno em que foi invocado
        )

        val txtEfeito = if (emAtaque) p.aplicarEfeitoInvocacao(novoMonstro, doJogador = true) else ""
        if (carta.codigoEfeito in setOf("DEUS_SLIFER", "DEUS_OBELISCO", "DRAGAO_RA")) {
            audioVoz.tocarAplausos()
        }

        p.monstrosJogador.add(novoMonstro)
        p.invocacaoNormalUsadaNoTurno = true
        if (modoJogo == ModoJogoYugioh.DUELO_BLUETOOTH) {
            gerenciadorBluetooth?.enviarComando("JOGAR:${carta.id}:$emAtaque")
        }
        audioVoz.tocarConfirmar()

        val tipoAcao = if (carta.tributosNecessarios > 0) "INVOCACAO_TRIBUTO" else "MONSTRO_INVOCADO"
        bancoDados?.registrarJogadaJogador(tipoAcao, carta.id, carta.nome, p.turnoNumero)

        val modoTxt = if (emAtaque) {
            "invocado em Posição de Ataque com ${novoMonstro.atkAtual} pontos"
        } else {
            "colocado oculto em Posição de Defesa com ${novoMonstro.defAtual} pontos"
        }

        val msg = "$txtTributo${carta.nome} foi $modoTxt!$txtEfeito " + obterTextoMaoAtualizada(p)
        ultimaNarracao = msg
        audioVoz.falar(msg, interromper = true)
        checarVitoriaOuDerrota(p, audioVoz)
        versao++
    }

    private fun ativarMagiaJogador(
        p: PartidaYugiohLuna,
        idxMao: Int,
        carta: CartaYugioh,
        audioVoz: GerenciadorAudioVoz
    ) {
        if (carta.codigoEfeito == "MAGIA_POLIMERIZACAO") {
            val fusoes = p.obterFusoesPossiveisJogador()
            if (fusoes.isEmpty()) {
                audioVoz.tocarErro()
                val msg = "Polimerização ativada, mas você não possui os monstros materiais necessários na mão ou no campo para nenhuma fusão no momento."
                ultimaNarracao = msg
                audioVoz.falar(msg, interromper = true)
                return
            }
            executarFusaoJogador(fusoes.first(), emAtaque = true, audioVoz = audioVoz)
            return
        }

        // Valida pré-condições antes de remover a magia da mão
        when (carta.codigoEfeito) {
            "MAGIA_BURACO_NEGRO" -> if (p.monstrosJogador.isEmpty() && p.monstrosOponente.isEmpty()) {
                audioVoz.tocarErro()
                audioVoz.falar("Não há monstros no campo para destruir com Buraco Negro.", interromper = true)
                return
            }
            "MAGIA_RAIGEKI" -> if (p.monstrosOponente.isEmpty()) {
                audioVoz.tocarErro()
                audioVoz.falar("${p.nomeOponente} não tem monstro em campo para destruir com Raigeki.", interromper = true)
                return
            }
            "MAGIA_RENASCIMENTO" -> {
                val temMonstroCemiterio = (p.cemiterioJogador + p.cemiterioOponente).any { it.tipo == TipoCartaYugioh.MONSTRO }
                if (!temMonstroCemiterio) {
                    audioVoz.tocarErro()
                    audioVoz.falar("Ainda não há monstros nos cemitérios para reviver.", interromper = true)
                    return
                }
            }
            "MAGIA_EQUIP_ATK", "MAGIA_SKYSCRAPER" -> if (p.monstrosJogador.isEmpty()) {
                audioVoz.tocarErro()
                audioVoz.falar("Você precisa ter um monstro no seu campo para ativar ${carta.nome}.", interromper = true)
                return
            }
            "MAGIA_CONTROLE_KAIBA" -> if (p.monstrosOponente.isEmpty()) {
                audioVoz.tocarErro()
                audioVoz.falar("${p.nomeOponente} não tem monstro em campo para controlar.", interromper = true)
                return
            }
        }

        // Remove a carta de magia da mão e envia ao cemitério ANTES de comprar novas cartas (evita índice inválido no Pote da Ganância)
        p.maoJogador.removeAt(idxMao)
        p.cemiterioJogador.add(carta)
        bancoDados?.registrarJogadaJogador("MAGIA_USADA", carta.id, carta.nome, p.turnoNumero)

        var msgEfeito = ""
        when (carta.codigoEfeito) {
            "MAGIA_BURACO_NEGRO" -> {
                p.aplicarBuracoNegro()
                msgEfeito = "Magia Buraco Negro ativada! Todos os monstros da arena foram destruídos!"
            }
            "MAGIA_RAIGEKI" -> {
                val destruido = p.aplicarRaigeki(contraOponente = true)
                msgEfeito = "Magia Raigeki ativada! O relâmpago destruiu ${destruido?.cartaBase?.nome ?: "o monstro"} de ${p.nomeOponente}!"
            }
            "MAGIA_RENASCIMENTO" -> {
                val revivido = p.aplicarRenascimentoDoMonstro(paraJogador = true)
                msgEfeito = if (revivido != null) {
                    "Magia Renascimento do Monstro ativada! Você reviveu ${revivido.cartaBase.nome} com ${revivido.atkAtual} de Ataque!"
                } else {
                    "Renascimento do Monstro não encontrou alvos."
                }
            }
            "MAGIA_POTE" -> {
                val c1 = p.comprarCarta(paraJogador = true)
                val c2 = if (!p.dueloEncerrado) p.comprarCarta(paraJogador = true) else null
                val nomes = listOfNotNull(c1?.nome, c2?.nome).joinToString(" e ")
                msgEfeito = "Pote da Ganância ativado! Você comprou: $nomes."
                bancoDados?.registrarJogadaJogador("COMPRA_RAPIDA", 24, "Pote da Ganância", p.turnoNumero)
            }
            "MAGIA_ESPADAS" -> {
                val revelados = p.aplicarEspadasDaLuz(doJogador = true)
                val revTxt = if (revelados.isNotEmpty()) {
                    " Monstro(s) oculto(s) de ${p.nomeOponente} revelado(s): ${revelados.joinToString(", ")}!"
                } else {
                    ""
                }
                msgEfeito = "Espadas da Luz Reveladora ativadas!$revTxt ${p.nomeOponente} está impedido de atacar por 2 turnos!"
            }
            "MAGIA_HINOTAMA" -> {
                p.lpOponente = (p.lpOponente - 600).coerceAtLeast(0)
                msgEfeito = "Chama Final de Hinotama ativada! Causou 600 de dano direto a ${p.nomeOponente}! LP de ${p.nomeOponente}: ${p.lpOponente}."
            }
            "MAGIA_EQUIP_ATK" -> {
                val mJog = p.monstrosJogador.maxBy { it.atkAtual }
                mJog.atkAtual += 500
                mJog.defAtual += 500
                msgEfeito = "Magia de Equipamento ativada! ${mJog.cartaBase.nome} ganhou 500 pontos e agora tem ${mJog.atkAtual} de Ataque e ${mJog.defAtual} de Defesa!"
            }
            "MAGIA_CURA" -> {
                p.lpJogador += 1000
                msgEfeito = "Poção Suprema da Luna ativada! Você recuperou 1000 Pontos de Vida! Seus LP: ${p.lpJogador}."
            }
            "MAGIA_CONTROLE_KAIBA" -> {
                val mOp = p.monstrosOponente.maxBy { it.atkAtual }
                mOp.atkAtual = (mOp.atkAtual - 600).coerceAtLeast(0)
                msgEfeito = "Controlador de Inimigos de Kaiba ativado! O Ataque de ${mOp.cartaBase.nome} foi reduzido em 600 pontos (Novo ATK: ${mOp.atkAtual})!"
            }
            "MAGIA_MUNDO_TOON" -> {
                p.lpJogador += 800
                p.monstrosJogador.forEach { it.atkAtual += 300 }
                msgEfeito = "Mundo Toon aberto! Você recuperou 800 Pontos de Vida e seus monstros em campo ganharam 300 de Ataque!"
            }
            "MAGIA_PESADELO_MARIK" -> {
                p.lpOponente = (p.lpOponente - 800).coerceAtLeast(0)
                msgEfeito = "Pesadelo de Marik ativado! Chamas das trevas causaram 800 de dano direto a ${p.nomeOponente}! LP de ${p.nomeOponente}: ${p.lpOponente}."
            }
            "MAGIA_SKYSCRAPER" -> {
                p.monstrosJogador.forEach {
                    it.atkAtual += 600
                    it.defAtual += 600
                }
                msgEfeito = "Arranha-Céu da Cidade ativado! Seus monstros em campo receberam 600 de Ataque e Defesa!"
            }
        }

        if (p.maoJogador.isNotEmpty()) {
            p.indiceCartaMaoSelecionada = p.indiceCartaMaoSelecionada.coerceIn(0, p.maoJogador.lastIndex)
        } else {
            p.indiceCartaMaoSelecionada = 0
        }

        if (checarVitoriaOuDerrota(p, audioVoz)) {
            versao++
            return
        }

        audioVoz.tocarAcerto()
        val narracaoMagia = "$msgEfeito " + obterTextoMaoAtualizada(p)
        ultimaNarracao = narracaoMagia
        audioVoz.falar(narracaoMagia, interromper = true)
        versao++
    }

    private fun armarArmadilhaJogador(
        p: PartidaYugiohLuna,
        idxMao: Int,
        carta: CartaYugioh,
        audioVoz: GerenciadorAudioVoz
    ) {
        p.armadilhaJogador?.let { p.cemiterioJogador.add(it) }
        p.armadilhaJogador = carta
        p.maoJogador.removeAt(idxMao)
        bancoDados?.registrarJogadaJogador("ARMADILHA_POSTA", carta.id, carta.nome, p.turnoNumero)
        if (modoJogo == ModoJogoYugioh.DUELO_BLUETOOTH) {
            gerenciadorBluetooth?.enviarComando("JOGAR:${carta.id}:false")
        }
        if (p.maoJogador.isNotEmpty()) {
            p.indiceCartaMaoSelecionada = p.indiceCartaMaoSelecionada.coerceIn(0, p.maoJogador.lastIndex)
        } else {
            p.indiceCartaMaoSelecionada = 0
        }
        audioVoz.tocarConfirmar()
        val msg = "Armadilha ${carta.nome} colocada virada para baixo no seu campo! " + obterTextoMaoAtualizada(p)
        ultimaNarracao = msg
        audioVoz.falar(msg, interromper = true)
        versao++
    }

    fun mudarPosicaoMonstroJogador(audioVoz: GerenciadorAudioVoz) {
        val p = partidaAtual ?: return
        if (!p.vezDoJogador || p.dueloEncerrado) return
        if (p.monstrosJogador.isEmpty()) {
            audioVoz.tocarErro()
            audioVoz.falar("Você não tem monstro em campo para mudar de posição.", interromper = true)
            return
        }
        val m = p.obterProximoMonstroMudarPosicaoJogador()
        if (m == null) {
            audioVoz.tocarErro()
            audioVoz.falar("Regra oficial de Yu-Gi-Oh: Todos os seus monstros em campo foram invocados, já atacaram ou já mudaram de posição neste turno.", interromper = true)
            return
        }
        m.emAtaque = !m.emAtaque
        m.oculto = false
        m.mudouPosicaoNesteTurno = true
        audioVoz.tocarNavegar()
        val novaPos = if (m.emAtaque) "Posição de Ataque (${m.atkAtual} ATK)" else "Posição de Defesa (${m.defAtual} DEF)"
        val msg = "${m.cartaBase.nome} mudou para $novaPos."
        ultimaNarracao = msg
        audioVoz.falar(msg, interromper = true)
        versao++
    }

    fun atacarComMonstroJogador(audioVoz: GerenciadorAudioVoz) {
        val p = partidaAtual ?: return
        if (!p.vezDoJogador || p.dueloEncerrado) return
        if (p.monstrosJogador.isEmpty()) {
            audioVoz.tocarErro()
            audioVoz.falar("Você não tem monstro no seu campo para atacar.", interromper = true)
            return
        }
        if (p.turnosEspadasLuzOponente > 0) {
            audioVoz.tocarErro()
            val msg = "Ataque bloqueado! As Espadas da Luz Reveladora de ${p.nomeOponente} estão ativas por mais ${p.turnosEspadasLuzOponente} turno(s)."
            ultimaNarracao = msg
            audioVoz.falar(msg, interromper = true)
            return
        }
        if (p.turnoNumero == 1) {
            audioVoz.tocarErro()
            val msg = "Regra oficial de Yu-Gi-Oh: Não é permitido atacar no primeiro turno do duelo! Encerre seu turno para passar a vez."
            ultimaNarracao = msg
            audioVoz.falar(msg, interromper = true)
            return
        }

        val mJog = p.obterProximoMonstroAtacanteJogador()
        if (mJog == null) {
            audioVoz.tocarErro()
            val temEmAtaque = p.monstrosJogador.any { it.emAtaque }
            val msg = if (temEmAtaque) {
                "Todos os seus monstros em Posição de Ataque já atacaram neste turno."
            } else {
                "Todos os seus monstros estão em Posição de Defesa. Mude um monstro para Ataque antes de atacar."
            }
            ultimaNarracao = msg
            audioVoz.falar(msg, interromper = true)
            return
        }

        val res = p.resolverAtaqueJogador(mJog)
        if (!res.sucesso) {
            audioVoz.tocarErro()
            ultimaNarracao = res.mensagem
            audioVoz.falar(res.mensagem, interromper = true)
            return
        }

        if (modoJogo == ModoJogoYugioh.DUELO_BLUETOOTH) {
            gerenciadorBluetooth?.enviarComando("ATACAR")
        }

        when {
            res.somPositivo -> audioVoz.tocarVitoria()
            res.somNegativo -> audioVoz.tocarDerrota()
            else -> audioVoz.tocarConfirmar()
        }
        ultimaNarracao = res.mensagem
        audioVoz.falar(res.mensagem, interromper = true)
        checarVitoriaOuDerrota(p, audioVoz)
        versao++
    }

    /**
     * Habilidade Especial do Mago do Tempo (Time Wizard):
     * Gira a roleta do tempo (50% de chance / moeda).
     * Se acertar: destrói todos os monstros de campo do adversário!
     * Se errar: destrói os monstros do jogador e causa dano de 50% do ATK deles aos seus LP!
     */
    fun usarEfeitoMagoDoTempo(audioVoz: GerenciadorAudioVoz) {
        val p = partidaAtual ?: return
        if (!p.vezDoJogador || p.dueloEncerrado) {
            audioVoz.tocarErro()
            audioVoz.falar("Aguarde o seu turno para ativar o Mago do Tempo.", interromper = true)
            return
        }
        val mago = p.monstrosJogador.firstOrNull { it.cartaBase.codigoEfeito == "MAGO_TEMPO" }
        if (mago == null) {
            audioVoz.tocarErro()
            audioVoz.falar("Você precisa ter o Mago do Tempo em campo para usar sua habilidade.", interromper = true)
            return
        }
        if (mago.usouEfeitoNesteTurno) {
            audioVoz.tocarErro()
            audioVoz.falar("A habilidade do Mago do Tempo só pode ser usada uma vez por turno.", interromper = true)
            return
        }
        mago.usouEfeitoNesteTurno = true

        audioVoz.tocarConfirmar()
        val acertou = kotlin.random.Random.nextBoolean()
        if (acertou) {
            val qtd = p.monstrosOponente.size
            val nomes = p.monstrosOponente.map { it.cartaBase.nome }
            p.monstrosOponente.forEach { p.cemiterioOponente.add(it.cartaBase) }
            p.monstrosOponente.clear()
            audioVoz.tocarAplausos()
            val msg = if (qtd > 0) {
                "⏳ SUCESSO NA ROLETA DO TEMPO! O Mago do Tempo girou as engrenagens e avançou milênios! Todos os $qtd monstro(s) de ${p.nomeOponente} (${nomes.joinToString(", ")}) envelheceram, viraram poeira e foram destruídos!"
            } else {
                "⏳ SUCESSO NA ROLETA DO TEMPO! O Mago do Tempo girou a roleta com sucesso, mas ${p.nomeOponente} não tinha monstros em campo."
            }
            ultimaNarracao = msg
            audioVoz.falar(msg, interromper = true)
        } else {
            val monstrosDestruidos = p.monstrosJogador.toList()
            val danoTotal = (monstrosDestruidos.sumOf { it.atkAtual } / 2).coerceAtLeast(250)
            monstrosDestruidos.forEach { p.cemiterioJogador.add(it.cartaBase) }
            p.monstrosJogador.clear()
            p.lpJogador = (p.lpJogador - danoTotal).coerceAtLeast(0)
            audioVoz.tocarDerrota()
            val msg = "💥 A ROLETA DO TEMPO EXPLODIU! A magia temporal deu errado! Seus monstros foram destruídos e a explosão causou $danoTotal de dano aos seus Pontos de Vida! Seus LP: ${p.lpJogador}."
            ultimaNarracao = msg
            audioVoz.falar(msg, interromper = true)
            checarVitoriaOuDerrota(p, audioVoz)
        }
        versao++
    }

    /**
     * Mecânica Oficial de Invocação-Fusão (Polimerização):
     * Consome os monstros materiais da mão e/ou campo do jogador e invoca
     * o Monstro de Fusão correspondente na arena como Invocação-Especial (sem gastar a normal).
     */
    fun executarFusaoJogador(receita: ReceitaFusaoYugioh, emAtaque: Boolean, audioVoz: GerenciadorAudioVoz) {
        val p = partidaAtual ?: return
        if (!p.vezDoJogador || p.dueloEncerrado) {
            audioVoz.tocarErro()
            audioVoz.falar("Aguarde seu turno para realizar a Invocação-Fusão.", interromper = true)
            return
        }

        val materiaisRemovidos = mutableListOf<String>()

        // Remove a carta mágica Polimerização da mão se estiver presente
        val poli = p.maoJogador.firstOrNull { it.codigoEfeito == "MAGIA_POLIMERIZACAO" }
        if (poli != null) {
            p.maoJogador.remove(poli)
            p.cemiterioJogador.add(poli)
        }

        if (receita.idMonstroFusao == 50) {
            // Rei Ojama: 2 ojamas quaisquer (47, 48, 49)
            repeat(2) {
                val emCampo = p.monstrosJogador.firstOrNull { it.cartaBase.id in listOf(47, 48, 49) }
                if (emCampo != null) {
                    p.monstrosJogador.remove(emCampo)
                    p.cemiterioJogador.add(emCampo.cartaBase)
                    materiaisRemovidos.add(emCampo.cartaBase.nome)
                } else {
                    val naMao = p.maoJogador.firstOrNull { it.id in listOf(47, 48, 49) }
                    if (naMao != null) {
                        p.maoJogador.remove(naMao)
                        p.cemiterioJogador.add(naMao)
                        materiaisRemovidos.add(naMao.nome)
                    }
                }
            }
        } else if (receita.idMonstroFusao == 9) {
            // Espadachim das Chamas: Mago do Tempo (10) + outro monstro
            val magoCampo = p.monstrosJogador.firstOrNull { it.cartaBase.id == 10 }
            if (magoCampo != null) {
                p.monstrosJogador.remove(magoCampo)
                p.cemiterioJogador.add(magoCampo.cartaBase)
                materiaisRemovidos.add(magoCampo.cartaBase.nome)
            } else {
                val magoMao = p.maoJogador.firstOrNull { it.id == 10 }
                if (magoMao != null) {
                    p.maoJogador.remove(magoMao)
                    p.cemiterioJogador.add(magoMao)
                    materiaisRemovidos.add(magoMao.nome)
                }
            }
            val outroCampo = p.monstrosJogador.firstOrNull()
            if (outroCampo != null) {
                p.monstrosJogador.remove(outroCampo)
                p.cemiterioJogador.add(outroCampo.cartaBase)
                materiaisRemovidos.add(outroCampo.cartaBase.nome)
            } else {
                val outroMao = p.maoJogador.firstOrNull { it.tipo == TipoCartaYugioh.MONSTRO && it.id != 10 }
                if (outroMao != null) {
                    p.maoJogador.remove(outroMao)
                    p.cemiterioJogador.add(outroMao)
                    materiaisRemovidos.add(outroMao.nome)
                }
            }
        } else {
            for (idMat in receita.idsMateriaisExigidos) {
                val emCampo = p.monstrosJogador.firstOrNull { it.cartaBase.id == idMat }
                if (emCampo != null) {
                    p.monstrosJogador.remove(emCampo)
                    p.cemiterioJogador.add(emCampo.cartaBase)
                    materiaisRemovidos.add(emCampo.cartaBase.nome)
                } else {
                    val naMao = p.maoJogador.firstOrNull { it.id == idMat }
                    if (naMao != null) {
                        p.maoJogador.remove(naMao)
                        p.cemiterioJogador.add(naMao)
                        materiaisRemovidos.add(naMao.nome)
                    }
                }
            }
        }

        if (p.monstrosJogador.size >= 3) {
            val antigo = p.monstrosJogador.removeAt(0)
            p.cemiterioJogador.add(antigo.cartaBase)
        }

        val cartaFusao = CatalogoYugiohLuna.buscarCartaPorId(receita.idMonstroFusao)
        val monstroFusao = MonstroEmCampoYugioh(
            cartaBase = cartaFusao,
            atkAtual = cartaFusao.atk,
            defAtual = cartaFusao.def,
            emAtaque = emAtaque,
            oculto = !emAtaque,
            mudouPosicaoNesteTurno = true
        )
        p.monstrosJogador.add(monstroFusao)
        if (p.maoJogador.isNotEmpty()) {
            p.indiceCartaMaoSelecionada = p.indiceCartaMaoSelecionada.coerceIn(0, p.maoJogador.lastIndex)
        } else {
            p.indiceCartaMaoSelecionada = 0
        }
        if (modoJogo == ModoJogoYugioh.DUELO_BLUETOOTH) {
            gerenciadorBluetooth?.enviarComando("JOGAR:${cartaFusao.id}:$emAtaque")
        }
        audioVoz.tocarCampeao()
        audioVoz.tocarAplausos()

        val posTxt = if (emAtaque) "Posição de Ataque com ${monstroFusao.atkAtual} pontos" else "Posição de Defesa com ${monstroFusao.defAtual} pontos"
        val msg = "INVOCAÇÃO-FUSÃO LENDÁRIA! Você fundiu ${materiaisRemovidos.joinToString(" e ")} e invocou ${cartaFusao.nome} em $posTxt na arena!"
        ultimaNarracao = msg
        audioVoz.falar(msg, interromper = true)
        versao++
    }

    fun encerrarTurnoJogador(scope: CoroutineScope, audioVoz: GerenciadorAudioVoz) {
        val p = partidaAtual ?: return
        if (p.checarVitoriaExodia() || p.dueloEncerrado) {
            checarVitoriaOuDerrota(p, audioVoz)
            return
        }
        if (!p.vezDoJogador) return

        if (p.turnosEspadasLuzOponente > 0) {
            p.turnosEspadasLuzOponente--
        }

        // Bloqueia ações na tela durante o turno do adversário para evitar conflitos de foco no leitor de tela
        p.vezDoJogador = false
        versao++

        if (modoJogo == ModoJogoYugioh.DUELO_BLUETOOTH) {
            gerenciadorBluetooth?.enviarComando("PASSAR")
            val msgBt = "Você encerrou seu turno. Aguardando a jogada de ${p.nomeOponente} via Bluetooth..."
            ultimaNarracao = msgBt
            audioVoz.tocarConfirmar()
            audioVoz.falar(msgBt, interromper = true)
            versao++
            return
        }

        jobTurnoIa?.cancel()
        jobTurnoIa = scope.launch {
            suspend fun anunciarEtapaIa(msg: String, som: (() -> Unit)? = null) {
                if (msg.isBlank()) return
                ultimaNarracao = msg
                som?.invoke()
                versao++
                val ehLuna = p.nomeOponente.contains("Luna", ignoreCase = true)
                if (ehLuna) {
                    audioVoz.falarComoLuna(msg, interromper = false)
                } else {
                    audioVoz.falar(msg, interromper = false)
                }
                val espera = maxOf(1400L, audioVoz.duracaoEstimadaMs(msg))
                delay(espera)
            }

            try {
                val ehLuna = p.nomeOponente.contains("Luna", ignoreCase = true)

                // 1. Início do turno do computador
                val msgInicio = if (ehLuna) {
                    "Luna (8 anos): É a minha vez! Puxei uma cartinha super legal!"
                } else {
                    "Você encerrou seu turno. Vez de ${p.nomeOponente}!"
                }
                anunciarEtapaIa(msgInicio)

                p.comprarCarta(paraJogador = false)
                if (p.checarVitoriaExodia() || p.dueloEncerrado) {
                    if (checarVitoriaOuDerrota(p, audioVoz)) {
                        versao++
                        return@launch
                    }
                }

                // 2. IA usa magia se tiver na mão
                val magiaIa = p.maoOponente.firstOrNull { it.tipo == TipoCartaYugioh.MAGIA }
                if (magiaIa != null) {
                    var msgMagia: String? = null
                    when (magiaIa.codigoEfeito) {
                        "MAGIA_RAIGEKI" -> if (p.monstrosJogador.isNotEmpty()) {
                            val mJ = p.monstrosJogador.first()
                            p.maoOponente.remove(magiaIa)
                            p.cemiterioOponente.add(magiaIa)
                            p.cemiterioJogador.add(mJ.cartaBase)
                            p.monstrosJogador.remove(mJ)
                            msgMagia = "${p.nomeOponente} ativou Raigeki e destruiu seu ${mJ.cartaBase.nome}!"
                        }
                        "MAGIA_HINOTAMA" -> {
                            p.maoOponente.remove(magiaIa)
                            p.cemiterioOponente.add(magiaIa)
                            p.lpJogador = (p.lpJogador - 600).coerceAtLeast(0)
                            msgMagia = "${p.nomeOponente} lançou Chama Final de Hinotama causando 600 de dano a você!"
                        }
                        "MAGIA_CURA" -> if (p.lpOponente <= 3000) {
                            p.maoOponente.remove(magiaIa)
                            p.cemiterioOponente.add(magiaIa)
                            p.lpOponente += 1000
                            msgMagia = "${p.nomeOponente} usou Poção Suprema e recuperou 1000 Pontos de Vida!"
                        }
                        "MAGIA_POTE" -> {
                            p.maoOponente.remove(magiaIa)
                            p.cemiterioOponente.add(magiaIa)
                            p.comprarCarta(paraJogador = false)
                            p.comprarCarta(paraJogador = false)
                            msgMagia = "${p.nomeOponente} ativou Pote da Ganância e comprou 2 cartas!"
                        }
                        "MAGIA_ESPADAS" -> {
                            p.maoOponente.remove(magiaIa)
                            p.cemiterioOponente.add(magiaIa)
                            p.turnosEspadasLuzOponente = 2
                            msgMagia = "${p.nomeOponente} ativou Espadas da Luz Reveladora e impediu você de atacar por 2 turnos!"
                        }
                        "MAGIA_CONTROLE_KAIBA" -> if (p.monstrosJogador.isNotEmpty()) {
                            p.maoOponente.remove(magiaIa)
                            p.cemiterioOponente.add(magiaIa)
                            val mJ = p.monstrosJogador.first()
                            mJ.atkAtual = (mJ.atkAtual - 600).coerceAtLeast(0)
                            msgMagia = "${p.nomeOponente} usou Controlador de Inimigos e reduziu o ataque de seu ${mJ.cartaBase.nome} em 600 pontos!"
                        }
                        "MAGIA_MUNDO_TOON" -> {
                            p.maoOponente.remove(magiaIa)
                            p.cemiterioOponente.add(magiaIa)
                            p.lpOponente += 800
                            p.monstrosOponente.forEach { it.atkAtual += 300 }
                            msgMagia = "${p.nomeOponente} abriu o Mundo Toon, recuperou 800 Pontos de Vida e fortaleceu o ataque!"
                        }
                        "MAGIA_PESADELO_MARIK" -> {
                            p.maoOponente.remove(magiaIa)
                            p.cemiterioOponente.add(magiaIa)
                            p.lpJogador = (p.lpJogador - 800).coerceAtLeast(0)
                            msgMagia = "${p.nomeOponente} ativou Pesadelo de Marik causando 800 de dano direto a você!"
                        }
                        "MAGIA_SKYSCRAPER" -> if (p.monstrosOponente.isNotEmpty()) {
                            p.maoOponente.remove(magiaIa)
                            p.cemiterioOponente.add(magiaIa)
                            p.monstrosOponente.forEach {
                                it.atkAtual += 600
                                it.defAtual += 600
                            }
                            msgMagia = "${p.nomeOponente} ativou a arena Arranha-Céu aumentando o poder de seus monstros em 600 pontos!"
                        }
                    }

                    if (msgMagia != null) {
                        anunciarEtapaIa(msgMagia, som = { audioVoz.tocarConfirmar() })
                        if (checarVitoriaOuDerrota(p, audioVoz)) {
                            versao++
                            return@launch
                        }
                    }
                }

                if (checarVitoriaOuDerrota(p, audioVoz)) {
                    versao++
                    return@launch
                }

                // 3. IA arma armadilha se não tiver
                if (p.armadilhaOponente == null) {
                    val armIa = p.maoOponente.firstOrNull { it.tipo == TipoCartaYugioh.ARMADILHA }
                    if (armIa != null) {
                        p.maoOponente.remove(armIa)
                        p.armadilhaOponente = armIa
                        val msgArm = "${p.nomeOponente} colocou uma carta de Armadilha virada para baixo."
                        anunciarEtapaIa(msgArm, som = { audioVoz.tocarConfirmar() })
                    }
                }

                // 4. IA invoca monstro
                val monstrosMaoIa = p.maoOponente.filter { it.tipo == TipoCartaYugioh.MONSTRO }
                val monstroForteTributo = monstrosMaoIa.filter { it.tributosNecessarios in 1..3 && p.monstrosOponente.size >= it.tributosNecessarios }.maxByOrNull { it.atk }
                val monstroSemTributo = monstrosMaoIa.filter { it.tributosNecessarios == 0 }.maxByOrNull { it.atk }

                var msgInvocacao: String? = null
                if (monstroForteTributo != null) {
                    val tribs = monstroForteTributo.tributosNecessarios
                    val sacrificados = mutableListOf<String>()
                    repeat(tribs) {
                        if (p.monstrosOponente.isNotEmpty()) {
                            val m = p.monstrosOponente.removeAt(0)
                            p.cemiterioOponente.add(m.cartaBase)
                            sacrificados.add(m.cartaBase.nome)
                        }
                    }
                    p.maoOponente.remove(monstroForteTributo)
                    val mInvocado = MonstroEmCampoYugioh(
                        cartaBase = monstroForteTributo,
                        atkAtual = monstroForteTributo.atk,
                        defAtual = monstroForteTributo.def,
                        emAtaque = true,
                        oculto = false
                    )
                    val efeitoIa = p.aplicarEfeitoInvocacao(mInvocado, doJogador = false)
                    p.monstrosOponente.add(mInvocado)
                    msgInvocacao = if (ehLuna) {
                        "Luna: Sacrifiquei ${sacrificados.joinToString(" e ")} e chamei o grandioso ${monstroForteTributo.nome} com ${mInvocado.atkAtual} de Ataque!$efeitoIa"
                    } else {
                        "${p.nomeOponente} ofereceu ${sacrificados.joinToString(" e ")} como Tributo e invocou ${monstroForteTributo.nome} com ${mInvocado.atkAtual} de Ataque!$efeitoIa"
                    }
                } else if (monstroSemTributo != null && p.monstrosOponente.size < 3) {
                    p.maoOponente.remove(monstroSemTributo)
                    val mJogForte = p.monstrosJogador.maxByOrNull { if (it.emAtaque) it.atkAtual else it.defAtual }
                    val atkMaiorQueJogador = mJogForte == null || !mJogForte.emAtaque || monstroSemTributo.atk >= mJogForte.atkAtual
                    val mInvocado = MonstroEmCampoYugioh(
                        cartaBase = monstroSemTributo,
                        atkAtual = monstroSemTributo.atk,
                        defAtual = monstroSemTributo.def,
                        emAtaque = atkMaiorQueJogador,
                        oculto = !atkMaiorQueJogador
                    )
                    val efeitoIa = if (atkMaiorQueJogador) p.aplicarEfeitoInvocacao(mInvocado, doJogador = false) else ""
                    p.monstrosOponente.add(mInvocado)
                    msgInvocacao = if (ehLuna) {
                        if (atkMaiorQueJogador) {
                            "Luna: Olha só que lindo! Chamei o meu amiguinho ${monstroSemTributo.nome} em Ataque!$efeitoIa"
                        } else {
                            "Luna: Botei uma cartinha escondida virada pra baixo em Defesa!"
                        }
                    } else if (atkMaiorQueJogador) {
                        "${p.nomeOponente} invocou ${monstroSemTributo.nome} em Ataque (${mInvocado.atkAtual} ATK)!$efeitoIa"
                    } else {
                        "${p.nomeOponente} colocou um monstro oculto em Posição de Defesa."
                    }
                }

                if (msgInvocacao != null) {
                    anunciarEtapaIa(msgInvocacao, som = { audioVoz.tocarConfirmar() })
                    if (checarVitoriaOuDerrota(p, audioVoz)) {
                        versao++
                        return@launch
                    }
                }

                // 5. Fase de Batalha da IA (todos os monstros em Ataque atacam usando as regras oficiais do motor)
                if (p.turnosEspadasLuzJogador > 0) {
                    p.turnosEspadasLuzJogador--
                    anunciarEtapaIa(
                        "As Espadas da Luz Reveladora impediram ${p.nomeOponente} de atacar neste turno!",
                        som = { audioVoz.tocarConfirmar() }
                    )
                } else {
                    val atacantesIa = p.monstrosOponente.filter { it.emAtaque }.toList()
                    for (mIa in atacantesIa) {
                        if (!p.monstrosOponente.contains(mIa) || p.dueloEncerrado) break
                        val resBatalha = p.resolverAtaqueOponente(mIa)
                        if (resBatalha.sucesso && resBatalha.mensagem.isNotBlank()) {
                            anunciarEtapaIa(resBatalha.mensagem, som = {
                                when {
                                    resBatalha.somPositivo -> audioVoz.tocarVitoria()
                                    resBatalha.somNegativo -> audioVoz.tocarDerrota()
                                    else -> audioVoz.tocarBatidaDomino()
                                }
                            })
                            if (checarVitoriaOuDerrota(p, audioVoz)) {
                                versao++
                                return@launch
                            }
                        }
                    }
                }

                if (checarVitoriaOuDerrota(p, audioVoz)) {
                    versao++
                    return@launch
                }

                // 6. Passa a vez de volta para o Jogador com anúncio claro
                p.turnoNumero++
                p.vezDoJogador = true
                p.invocacaoNormalUsadaNoTurno = false
                p.monstrosJogador.forEach {
                    it.jaAtacouNesteTurno = false
                    it.mudouPosicaoNesteTurno = false
                    it.usouEfeitoNesteTurno = false
                }

                val comprada = p.comprarCarta(paraJogador = true)
                if (p.checarVitoriaExodia() || p.dueloEncerrado) {
                    if (checarVitoriaOuDerrota(p, audioVoz)) {
                        versao++
                        return@launch
                    }
                }

                val txtCompra = comprada?.let { "Você comprou: ${it.nome} (${it.resumoCurto()})." } ?: "Seu Deck acabou!"
                val msgVezJogador = "Turno ${p.turnoNumero}: Sua vez, ${p.nomeJogador}! $txtCompra " + obterTextoMaoAtualizada(p)
                ultimaNarracao = msgVezJogador
                audioVoz.tocarConfirmar()
                versao++
                audioVoz.falar(msgVezJogador, interromper = false)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                p.vezDoJogador = true
                val msgRecuperacao = "Turno ${p.turnoNumero}: Sua vez, ${p.nomeJogador}! " + obterTextoMaoAtualizada(p)
                ultimaNarracao = msgRecuperacao
                versao++
                audioVoz.falar(msgRecuperacao, interromper = false)
            }
        }
    }

    private fun checarVitoriaOuDerrota(p: PartidaYugiohLuna, audioVoz: GerenciadorAudioVoz): Boolean {
        if (!p.verificarFimDeDuelo()) return false
        subTela = SubTelaYugioh.FIM_DUELO
        val motivo = p.motivoFimDuelo ?: ""
        val venceu = p.vencedorDuelo == p.nomeJogador
        val porExodia = motivo.contains("EXODIA", ignoreCase = true)
        val oponenteEhLuna = p.nomeOponente.contains("Luna", ignoreCase = true)

        if (porExodia) {
            audioVoz.tocarAplausos()
        }

        if (modoJogo == ModoJogoYugioh.TORNEIO) {
            if (venceu) {
                val tipoVitoria = if (dadosTorneio.faseAtual == 3) "CAMPEAO_TORNEIO" else "FASE_TORNEIO"
                bancoDados?.salvarVitoria("YUGIOH", p.nomeJogador, modoJogo.name, tipoVitoria, p.nomeOponente)
                bancoDados?.let {
                    vitoriasYugioh = it.obterTotalVitorias("YUGIOH", p.nomeJogador)
                    torneiosVencidosYugioh = it.obterTotalTorneiosYugioh(p.nomeJogador)
                } ?: run {
                    vitoriasYugioh++
                    if (dadosTorneio.faseAtual == 3) torneiosVencidosYugioh++
                }

                if (dadosTorneio.faseAtual == 1) {
                    audioVoz.tocarConfirmar()
                    val msg = "Vitória nas Quartas de Final do Torneio! Parabéns, Duelista ${p.nomeJogador}! Você derrotou ${p.nomeOponente}! $motivo Total: $vitoriasYugioh vitórias salvas. Você avançou para a SEMIFINAL!"
                    ultimaNarracao = msg
                    audioVoz.falar(msg, interromper = true)
                } else if (dadosTorneio.faseAtual == 2) {
                    audioVoz.tocarConfirmar()
                    val msg = "Vitória na Semifinal do Torneio! Sensacional, Duelista ${p.nomeJogador}! Você venceu ${p.nomeOponente}! $motivo Total: $vitoriasYugioh vitórias salvas. Você é o grande finalista e enfrentará a pequena LUNA!"
                    ultimaNarracao = msg
                    audioVoz.falar(msg, interromper = true)
                } else {
                    audioVoz.tocarCampeao()
                    audioVoz.tocarAplausos()
                    val msg = "🏆 É CAMPEÃO DO TORNEIO DA LUNA! PARABÉNS, DUELISTA ${p.nomeJogador}! Você venceu a Grande Final contra a doce Luna! $motivo Total no banco: $vitoriasYugioh vitórias e $torneiosVencidosYugioh torneios conquistados!"
                    ultimaNarracao = msg
                    audioVoz.falar(msg, interromper = true)
                    if (oponenteEhLuna) {
                        audioVoz.falarComoLuna("Parabéns ${p.nomeJogador}! Você jogou muito bem e é o grande campeão! Foi demais brincar com você!", interromper = false)
                    }
                }
            } else {
                audioVoz.tocarDerrota()
                val msg = "Fim do Torneio! ${p.nomeOponente} venceu a partida na ${dadosTorneio.nomeFaseCurto()}. $motivo Você foi eliminado do Torneio da Luna. Tente novamente!"
                ultimaNarracao = msg
                audioVoz.falar(msg, interromper = true)
                if (oponenteEhLuna) {
                    audioVoz.falarComoLuna("Ebaaa! Eu ganhei! Brincar de Yu-Gi-Oh com você é muito divertido!", interromper = false)
                }
            }
        } else {
            if (venceu) {
                val tipoVitoria = when {
                    porExodia -> "EXODIA"
                    motivo.contains("Deck Out", ignoreCase = true) -> "DECK_OUT"
                    else -> "LP_ZERO"
                }
                bancoDados?.salvarVitoria("YUGIOH", p.nomeJogador, modoJogo.name, tipoVitoria, p.nomeOponente)
                bancoDados?.let {
                    vitoriasYugioh = it.obterTotalVitorias("YUGIOH", p.nomeJogador)
                    torneiosVencidosYugioh = it.obterTotalTorneiosYugioh(p.nomeJogador)
                } ?: run {
                    vitoriasYugioh++
                }

                audioVoz.tocarCampeao()
                audioVoz.tocarAplausos()
                val msg = "Vitória no Duelo! Parabéns, Duelista ${p.nomeJogador}! $motivo Seu total acumulado é de $vitoriasYugioh vitórias salvas no banco."
                ultimaNarracao = msg
                audioVoz.falar(msg, interromper = true)
                if (oponenteEhLuna) {
                    audioVoz.falarComoLuna("Puxa vida, você joga muito bem! Foi super divertido brincar com você!", interromper = false)
                }
            } else {
                audioVoz.tocarDerrota()
                val msg = "Fim do Duelo! ${p.nomeOponente} venceu esta partida. $motivo Prepare seu Deck para a revanche, ${p.nomeJogador}!"
                ultimaNarracao = msg
                audioVoz.falar(msg, interromper = true)
                if (oponenteEhLuna) {
                    audioVoz.falarComoLuna("Ebaaa! Eu venci! Vamos jogar outra vez?", interromper = false)
                }
            }
        }
        return true
    }

    fun tratarTecla(
        keyCode: Int,
        scope: CoroutineScope,
        audioVoz: GerenciadorAudioVoz,
        nomeJogador: String,
        aoVoltarMenuLuna: () -> Unit
    ): Boolean {
        when (subTela) {
            SubTelaYugioh.ESCOLHA_DECK -> {
                when (keyCode) {
                    KeyEvent.KEYCODE_1 -> { selecionarDeckBase(0, audioVoz, nomeJogador); return true }
                    KeyEvent.KEYCODE_2 -> { selecionarDeckBase(1, audioVoz, nomeJogador); return true }
                    KeyEvent.KEYCODE_3 -> { selecionarDeckBase(2, audioVoz, nomeJogador); return true }
                    KeyEvent.KEYCODE_4 -> { selecionarDeckBase(3, audioVoz, nomeJogador); return true }
                    KeyEvent.KEYCODE_5 -> { selecionarDeckBase(4, audioVoz, nomeJogador); return true }
                    KeyEvent.KEYCODE_6 -> { selecionarDeckBase(5, audioVoz, nomeJogador); return true }
                    KeyEvent.KEYCODE_7 -> { selecionarDeckBase(6, audioVoz, nomeJogador); return true }
                    KeyEvent.KEYCODE_8 -> { selecionarDeckBase(7, audioVoz, nomeJogador); return true }
                    KeyEvent.KEYCODE_9 -> { selecionarDeckBase(8, audioVoz, nomeJogador); return true }
                    KeyEvent.KEYCODE_0 -> { selecionarDeckBase(9, audioVoz, nomeJogador); return true }
                    KeyEvent.KEYCODE_SPACE, KeyEvent.KEYCODE_ENTER -> { iniciarDuelo(nomeJogador, audioVoz); return true }
                    KeyEvent.KEYCODE_ESCAPE, KeyEvent.KEYCODE_BACK -> { aoVoltarMenuLuna(); return true }
                }
            }
            SubTelaYugioh.PERSONALIZAR_CARTAS -> {
                if (keyCode == KeyEvent.KEYCODE_ESCAPE || keyCode == KeyEvent.KEYCODE_BACK) {
                    subTela = SubTelaYugioh.ESCOLHA_DECK
                    audioVoz.falar("Voltando para a escolha de Deck.", interromper = true)
                    return true
                }
            }
            SubTelaYugioh.BLUETOOTH_SALA -> {
                if (keyCode == KeyEvent.KEYCODE_ESCAPE || keyCode == KeyEvent.KEYCODE_BACK) {
                    subTela = SubTelaYugioh.ESCOLHA_DECK
                    audioVoz.falar("Voltando para a escolha de Deck.", interromper = true)
                    return true
                }
            }
            SubTelaYugioh.ARENA_DUELO -> {
                when (keyCode) {
                    KeyEvent.KEYCODE_DPAD_LEFT -> { navegarMaoAnterior(audioVoz); return true }
                    KeyEvent.KEYCODE_DPAD_RIGHT -> { navegarMaoProxima(audioVoz); return true }
                    KeyEvent.KEYCODE_SPACE -> { jogarCartaSelecionada(emAtaque = true, audioVoz = audioVoz); return true }
                    KeyEvent.KEYCODE_D -> { jogarCartaSelecionada(emAtaque = false, audioVoz = audioVoz); return true }
                    KeyEvent.KEYCODE_A -> { atacarComMonstroJogador(audioVoz); return true }
                    KeyEvent.KEYCODE_P -> { mudarPosicaoMonstroJogador(audioVoz); return true }
                    KeyEvent.KEYCODE_M, KeyEvent.KEYCODE_H -> { narrarMaoAtualizada(audioVoz); return true }
                    KeyEvent.KEYCODE_E, KeyEvent.KEYCODE_DEL -> { encerrarTurnoJogador(scope, audioVoz); return true }
                    KeyEvent.KEYCODE_ENTER, KeyEvent.KEYCODE_R -> {
                        partidaAtual?.let {
                            val r = it.falarResumoCampo()
                            ultimaNarracao = r
                            audioVoz.falar(r, interromper = true)
                        }
                        return true
                    }
                    KeyEvent.KEYCODE_ESCAPE -> {
                        jobTurnoIa?.cancel()
                        subTela = SubTelaYugioh.ESCOLHA_DECK
                        audioVoz.falar("Saindo da arena e voltando para a seleção de Decks.", interromper = true)
                        return true
                    }
                }
            }
            SubTelaYugioh.FIM_DUELO -> {
                when (keyCode) {
                    KeyEvent.KEYCODE_S, KeyEvent.KEYCODE_SPACE, KeyEvent.KEYCODE_ENTER -> {
                        if (modoJogo == ModoJogoYugioh.TORNEIO) {
                            val p = partidaAtual
                            val venceu = p?.vencedorDuelo == nomeJogador
                            if (venceu && dadosTorneio.faseAtual < 3) {
                                avancarFaseTorneio(nomeJogador, audioVoz)
                            } else {
                                reiniciarTorneio(nomeJogador, audioVoz)
                            }
                        } else {
                            iniciarDuelo(nomeJogador, audioVoz)
                        }
                        return true
                    }
                    KeyEvent.KEYCODE_N, KeyEvent.KEYCODE_ESCAPE -> {
                        subTela = SubTelaYugioh.ESCOLHA_DECK
                        audioVoz.falar("Voltando para a escolha de Deck.", interromper = true)
                        return true
                    }
                }
            }
        }
        return false
    }
}

@Composable
fun TelaYugiohLuna(
    estado: EstadoYugiohLuna,
    nomeJogador: String,
    audioVoz: GerenciadorAudioVoz,
    scope: CoroutineScope,
    aoAbrirTelaNome: () -> Unit,
    aoVoltarParaJogosDaLuna: () -> Unit
) {
    val tick = estado.versao
    if (tick < 0) return

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0B1021))
            .padding(14.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Cabeçalho com Nome do Duelista e vitórias
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF17213A)),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(2.dp, Color(0xFFFFD54F), RoundedCornerShape(14.dp))
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = "🐉 YU-GI-OH! DUELO ACESSÍVEL DA LUNA",
                    color = Color(0xFFFFD54F),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.semantics {
                        heading()
                        contentDescription = "Yu-Gi-Oh! Duelo Acessível da Luna"
                    }
                )
                Text(
                    text = "Duelista: $nomeJogador  |  Vitórias: ${estado.vitoriasYugioh}  |  🏆 Torneios: ${estado.torneiosVencidosYugioh}",
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.semantics {
                        contentDescription = "Duelista: $nomeJogador. Vitórias: ${estado.vitoriasYugioh}. Torneios vencidos: ${estado.torneiosVencidosYugioh}."
                    }
                )
            }
        }

        // Painel do Locutor / Juiz da Arena
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .semantics(mergeDescendants = true) {
                    contentDescription = "Narrador do Duelo: ${estado.ultimaNarracao}. Toque duas vezes para ouvir novamente."
                    role = Role.Button
                    onClick(label = "Ouvir narração novamente") {
                        audioVoz.falar(estado.ultimaNarracao, interromper = true)
                        true
                    }
                }
        ) {
            Text(
                text = "🔊 ${estado.ultimaNarracao}",
                color = Color(0xFFFEF08A),
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier
                    .padding(12.dp)
                    .clearAndSetSemantics {}
            )
        }

        when (estado.subTela) {
            SubTelaYugioh.ESCOLHA_DECK -> SecaoEscolhaDeckYugioh(
                estado = estado,
                nomeJogador = nomeJogador,
                audioVoz = audioVoz,
                aoAbrirTelaNome = aoAbrirTelaNome,
                aoVoltarParaJogosDaLuna = aoVoltarParaJogosDaLuna
            )
            SubTelaYugioh.PERSONALIZAR_CARTAS -> SecaoPersonalizarDeckYugioh(
                estado = estado,
                audioVoz = audioVoz
            )
            SubTelaYugioh.BLUETOOTH_SALA -> SecaoBluetoothYugioh(
                estado = estado,
                nomeJogador = nomeJogador,
                audioVoz = audioVoz
            )
            SubTelaYugioh.ARENA_DUELO -> SecaoArenaDueloYugioh(
                estado = estado,
                audioVoz = audioVoz,
                scope = scope
            )
            SubTelaYugioh.FIM_DUELO -> SecaoFimDueloYugioh(
                estado = estado,
                nomeJogador = nomeJogador,
                audioVoz = audioVoz
            )
        }
    }
}

@Composable
private fun SecaoEscolhaDeckYugioh(
    estado: EstadoYugiohLuna,
    nomeJogador: String,
    audioVoz: GerenciadorAudioVoz,
    aoAbrirTelaNome: () -> Unit,
    aoVoltarParaJogosDaLuna: () -> Unit
) {
    val decks = CatalogoYugiohLuna.decksPredefinidos
    val deckAtual = decks[estado.indiceDeckJogador]
    val oponenteAtual = decks[estado.indiceDeckOponente]

    Button(
        onClick = aoAbrirTelaNome,
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F766E), contentColor = Color.White),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
            .semantics(mergeDescendants = true) {
                contentDescription = "Alterar nome do Duelista. Nome atual: $nomeJogador. Toque duas vezes para digitar seu nome."
                role = Role.Button
            }
    ) {
        Text("👤 Alterar Nome do Duelista (Atual: $nomeJogador)", fontSize = 16.sp, fontWeight = FontWeight.Bold)
    }

    Text(
        text = "1. ESCOLHA O SEU DECK:",
        color = Color(0xFFFFD54F),
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.semantics { heading() }
    )

    decks.forEachIndexed { idx, deck ->
        val selecionado = idx == estado.indiceDeckJogador
        val corBotao = if (selecionado) Color(0xFF1D4ED8) else Color(0xFF1E293B)
        val prefixo = if (selecionado) "✅ [SELECIONADO] " else ""
        Button(
            onClick = { estado.selecionarDeckBase(idx, audioVoz, nomeJogador) },
            colors = ButtonDefaults.buttonColors(containerColor = corBotao, contentColor = Color.White),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    width = if (selecionado) 2.5.dp else 1.dp,
                    color = if (selecionado) Color(0xFFFFD54F) else Color(0xFF475569),
                    shape = RoundedCornerShape(12.dp)
                )
                .semantics(mergeDescendants = true) {
                    contentDescription = "${if (selecionado) "Selecionado: " else ""}${deck.nomeDeck}. ${deck.descricao}"
                    stateDescription = if (selecionado) "Deck selecionado" else "Toque duas vezes para escolher este Deck"
                    role = Role.Button
                }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                horizontalAlignment = Alignment.Start
            ) {
                Text(
                    text = "$prefixo${deck.nomeDeck}",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (selecionado) Color(0xFFFFD54F) else Color.White
                )
                Text(
                    text = deck.descricao,
                    fontSize = 13.sp,
                    color = Color(0xFFCBD5E1)
                )
            }
        }
    }

    // Botão para escolher o Oponente
    Button(
        onClick = { estado.alternarOponente(audioVoz) },
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6D28D9), contentColor = Color.White),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(58.dp)
            .semantics(mergeDescendants = true) {
                contentDescription = "Oponente atual: ${oponenteAtual.personagem} (${oponenteAtual.nomeDeck}). Toque duas vezes para trocar de oponente."
                role = Role.Button
            }
    ) {
        Text(
            text = "⚔️ Oponente: ${oponenteAtual.personagem} (Toque p/ trocar)",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )
    }

    // Botão para Personalizar Cartas Individuais do Deck
    Button(
        onClick = {
            estado.subTela = SubTelaYugioh.PERSONALIZAR_CARTAS
            val totalCatalogo = CatalogoYugiohLuna.todasAsCartas.size
            val msg = "Personalizador de Cartas do ${deckAtual.nomeDeck}. Seu Deck tem ${estado.idsCartasDeckPersonalizado.size} cartas. Toque em qualquer uma das $totalCatalogo cartas para adicionar ou remover cópias."
            estado.ultimaNarracao = msg
            audioVoz.falar(msg, interromper = true)
        },
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0369A1), contentColor = Color.White),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .semantics(mergeDescendants = true) {
                contentDescription = "Personalizar Cartas do Deck (${estado.idsCartasDeckPersonalizado.size} cartas). Adicione ou remova monstros, magias e armadilhas."
                role = Role.Button
            }
    ) {
        Text(
            text = "🃏 Personalizar Cartas do Deck (${estado.idsCartasDeckPersonalizado.size} cartas)",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )
    }

    // Botão de Destaque: INICIAR TORNEIO DA LUNA!
    Button(
        onClick = { estado.iniciarTorneio(nomeJogador, audioVoz) },
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFB45309), contentColor = Color.White),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(68.dp)
            .border(2.5.dp, Color(0xFFFFD54F), RoundedCornerShape(14.dp))
            .semantics(mergeDescendants = true) {
                contentDescription = "Iniciar Torneio da Luna! Disputa em 3 fases eliminatórias: Quartas de Final e Semifinal contra adversários sorteados aleatoriamente, e a Grande Final contra Luna usando um Deck montado aleatoriamente como ela quiser!"
                role = Role.Button
            }
    ) {
        Text(
            text = "🏆 INICIAR TORNEIO DA LUNA (Final c/ Luna!)",
            fontSize = 17.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color(0xFFFFD54F)
        )
    }

    // Botão Secundário: DUELO RÁPIDO AVULSO
    Button(
        onClick = { estado.iniciarDuelo(nomeJogador, audioVoz) },
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF15803D), contentColor = Color.White),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(58.dp)
            .border(1.5.dp, Color(0xFF86EFAC), RoundedCornerShape(14.dp))
            .semantics(mergeDescendants = true) {
                contentDescription = "Iniciar Duelo Rápido Avulso como $nomeJogador usando ${deckAtual.nomeDeck} contra ${oponenteAtual.personagem}."
                role = Role.Button
            }
    ) {
        Text(
            text = "⚔️ INICIAR DUELO RÁPIDO AVULSO",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )
    }

    // Botão DUELO BLUETOOTH (2 CELULARES)
    val contextBt = LocalContext.current
    Button(
        onClick = { estado.abrirTelaBluetooth(contextBt, audioVoz) },
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7), contentColor = Color.White),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(58.dp)
            .border(2.dp, Color(0xFF38BDF8), RoundedCornerShape(14.dp))
            .semantics(mergeDescendants = true) {
                contentDescription = "Duelar por Bluetooth com 2 Celulares. Crie uma sala ou conecte a outro celular pareado."
                role = Role.Button
            }
    ) {
        Text(
            text = "📡 DUELAR POR BLUETOOTH (2 CELULARES)",
            fontSize = 16.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White
        )
    }

    Button(
        onClick = aoVoltarParaJogosDaLuna,
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF991B1B), contentColor = Color.White),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .semantics(mergeDescendants = true) {
                contentDescription = "Voltar ao menu principal dos Jogos da Luna"
                role = Role.Button
            }
    ) {
        Text("Voltar aos Jogos da Luna", fontSize = 16.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun SecaoPersonalizarDeckYugioh(
    estado: EstadoYugiohLuna,
    audioVoz: GerenciadorAudioVoz
) {
    Text(
        text = "PERSONALIZAR CARTAS DO DECK (${estado.idsCartasDeckPersonalizado.size} cartas)",
        color = Color(0xFFFFD54F),
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold
    )

    Button(
        onClick = {
            estado.subTela = SubTelaYugioh.ESCOLHA_DECK
            val msg = "Deck salvo com ${estado.idsCartasDeckPersonalizado.size} cartas. Pronto para iniciar o duelo!"
            estado.ultimaNarracao = msg
            audioVoz.falar(msg, interromper = true)
        },
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF15803D), contentColor = Color.White),
        modifier = Modifier.fillMaxWidth().height(54.dp)
    ) {
        Text("✅ Concluir e Voltar para Iniciar Duelo", fontSize = 16.sp, fontWeight = FontWeight.Bold)
    }

    CatalogoYugiohLuna.todasAsCartas.forEach { carta ->
        val copias = estado.contarCopiasNoDeck(carta.id)
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    width = if (copias > 0) 1.5.dp else 1.dp,
                    color = if (copias > 0) Color(0xFFFFD54F) else Color(0xFF334155),
                    shape = RoundedCornerShape(12.dp)
                )
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "${carta.resumoCurto()}  —  No Deck: $copias cópia(s)",
                    color = if (copias > 0) Color(0xFFFFD54F) else Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = carta.descricao,
                    color = Color(0xFFCBD5E1),
                    fontSize = 14.sp
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { estado.adicionarCartaAoDeck(carta, audioVoz) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF15803D)),
                        modifier = Modifier
                            .weight(1f)
                            .semantics(mergeDescendants = true) {
                                contentDescription = "Adicionar 1 cópia de ${carta.nome}. Atualmente $copias no Deck. ${carta.falarCompleta()}"
                                role = Role.Button
                            }
                    ) {
                        Text("+1 no Deck", fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = { estado.removerCartaDoDeck(carta, audioVoz) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF991B1B)),
                        modifier = Modifier
                            .weight(1f)
                            .semantics(mergeDescendants = true) {
                                contentDescription = "Remover 1 cópia de ${carta.nome}. Atualmente $copias no Deck."
                                role = Role.Button
                            }
                    ) {
                        Text("-1 do Deck", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

private val MAPA_IMAGENS_CARTAS_YUGIOH: Map<Int, Int> = mapOf(
    1 to R.drawable.carta_1, 2 to R.drawable.carta_2, 3 to R.drawable.carta_3, 4 to R.drawable.carta_4,
    5 to R.drawable.carta_5, 6 to R.drawable.carta_6, 7 to R.drawable.carta_7, 8 to R.drawable.carta_8,
    9 to R.drawable.carta_9, 10 to R.drawable.carta_10, 11 to R.drawable.carta_11, 12 to R.drawable.carta_12,
    13 to R.drawable.carta_13, 14 to R.drawable.carta_14, 15 to R.drawable.carta_15, 16 to R.drawable.carta_16,
    17 to R.drawable.carta_17, 18 to R.drawable.carta_18, 19 to R.drawable.carta_19, 20 to R.drawable.carta_20,
    21 to R.drawable.carta_21, 22 to R.drawable.carta_22, 23 to R.drawable.carta_23, 24 to R.drawable.carta_24,
    25 to R.drawable.carta_25, 26 to R.drawable.carta_26, 27 to R.drawable.carta_27, 28 to R.drawable.carta_28,
    29 to R.drawable.carta_29, 30 to R.drawable.carta_30, 31 to R.drawable.carta_31, 32 to R.drawable.carta_32,
    33 to R.drawable.carta_33, 34 to R.drawable.carta_34, 35 to R.drawable.carta_35, 36 to R.drawable.carta_36,
    37 to R.drawable.carta_37, 38 to R.drawable.carta_38, 39 to R.drawable.carta_39, 40 to R.drawable.carta_40,
    41 to R.drawable.carta_41, 42 to R.drawable.carta_42, 43 to R.drawable.carta_43, 44 to R.drawable.carta_44,
    45 to R.drawable.carta_45, 46 to R.drawable.carta_46, 47 to R.drawable.carta_47, 48 to R.drawable.carta_48,
    49 to R.drawable.carta_49, 50 to R.drawable.carta_50, 51 to R.drawable.carta_51, 52 to R.drawable.carta_52,
    53 to R.drawable.carta_53, 54 to R.drawable.carta_54, 55 to R.drawable.carta_55, 56 to R.drawable.carta_56,
    57 to R.drawable.carta_57, 58 to R.drawable.carta_58, 59 to R.drawable.carta_59, 60 to R.drawable.carta_60,
    61 to R.drawable.carta_61, 62 to R.drawable.carta_62, 63 to R.drawable.carta_63, 64 to R.drawable.carta_64
)

/**
 * Mapeamento direto de recursos drawable (substitui Resources.getIdentifier,
 * desencorajado pelo Android Lint e inseguro com isShrinkResources = true).
 */
fun obterIdRecursoCarta(idCarta: Int): Int {
    return MAPA_IMAGENS_CARTAS_YUGIOH[idCarta] ?: R.drawable.carta_1
}

@Composable
fun CardMonstroVisual(
    carta: CartaYugioh,
    emCampo: Boolean = false,
    emAtaque: Boolean = true,
    oculto: Boolean = false,
    visivelParaJogador: Boolean = true,
    atkExibido: Int = carta.atk,
    defExibido: Int = carta.def,
    modifier: Modifier = Modifier
) {
    val esconderInformacoes = oculto && !visivelParaJogador
    val context = LocalContext.current
    val corBorda = when {
        esconderInformacoes -> Color(0xFF94A3B8)
        carta.tipo == TipoCartaYugioh.MONSTRO -> if (carta.nivel >= 10) Color(0xFFFFD700) else Color(0xFFF59E0B)
        carta.tipo == TipoCartaYugioh.MAGIA -> Color(0xFF10B981)
        else -> Color(0xFFA855F7)
    }
    val corFundo = when {
        esconderInformacoes -> Color(0xFF1E1B4B)
        carta.tipo == TipoCartaYugioh.MONSTRO -> Color(0xFF1E293B)
        carta.tipo == TipoCartaYugioh.MAGIA -> Color(0xFF064E3B)
        else -> Color(0xFF4A044E)
    }

    val descricaoCard = if (esconderInformacoes) {
        "Monstro oculto virado para baixo em Posição de Defesa"
    } else if (carta.tipo == TipoCartaYugioh.MONSTRO) {
        val pos = if (emAtaque) "em Posição de Ataque" else if (oculto) "oculto em Posição de Defesa" else "em Posição de Defesa"
        "${carta.nome}, $pos, Ataque $atkExibido, Defesa $defExibido"
    } else {
        carta.nome
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = corFundo),
        shape = RoundedCornerShape(10.dp),
        modifier = modifier
            .border(2.dp, corBorda, RoundedCornerShape(10.dp))
            .padding(2.dp)
            .semantics(mergeDescendants = true) {
                contentDescription = descricaoCard
            }
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .padding(4.dp)
                .clearAndSetSemantics {}
        ) {
            if (esconderInformacoes) {
                Column(
                    modifier = Modifier
                        .size(if (emCampo) 115.dp else 56.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF312E81))
                        .border(1.5.dp, Color(0xFF94A3B8), RoundedCornerShape(8.dp)),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "CARTA\nOCULTA",
                        color = Color(0xFFE2E8F0),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center
                    )
                }
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = "Defesa Oculta",
                    color = Color(0xFFCBD5E1),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
            } else {
                Image(
                    painter = painterResource(id = obterIdRecursoCarta(carta.id)),
                    contentDescription = null,
                    modifier = Modifier
                        .size(if (emCampo) 115.dp else 56.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .border(1.5.dp, Color(0xFFFFD54F), RoundedCornerShape(8.dp)),
                    contentScale = ContentScale.Crop
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = carta.nome,
                    color = Color.White,
                    fontSize = if (emCampo) 12.sp else 10.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
                if (carta.tipo == TipoCartaYugioh.MONSTRO) {
                    Text(
                        text = "★".repeat(carta.nivel.coerceIn(1, 10)),
                        color = Color(0xFFFFD54F),
                        fontSize = 9.sp
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(text = "⚔️$atkExibido", color = Color(0xFFFCA5A5), fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                        Text(text = "🛡️$defExibido", color = Color(0xFF93C5FD), fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }
    }
}

@Composable
private fun SecaoBluetoothYugioh(
    estado: EstadoYugiohLuna,
    nomeJogador: String,
    audioVoz: GerenciadorAudioVoz
) {
    val bt = estado.gerenciadorBluetooth

    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(2.dp, Color(0xFF38BDF8), RoundedCornerShape(14.dp))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "📡 DUELO VIA BLUETOOTH (2 CELULARES)",
                color = Color(0xFF38BDF8),
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = "Status: ${bt?.mensagemStatus ?: "Bluetooth pronto"}",
                color = Color(0xFFFEF08A),
                fontSize = 14.sp
            )

            // Botão Criar Sala (Servidor)
            Button(
                onClick = {
                    bt?.iniciarServidor {
                        audioVoz.tocarConfirmar()
                        audioVoz.falar("Duelista conectado via Bluetooth! Iniciando o duelo!", interromper = true)
                    }
                    val msg = "Aguardando outro duelista se conectar à sua sala Bluetooth..."
                    audioVoz.falar(msg, interromper = true)
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1D4ED8)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp)
            ) {
                Text("📡 CRIAR SALA BLUETOOTH (Esperar Celular)", fontSize = 15.sp, fontWeight = FontWeight.Bold)
            }

            // Botão Atualizar Aparelhos
            Button(
                onClick = {
                    bt?.atualizarDispositivosPareados()
                    val msg = "Dispositivos pareados atualizados: ${bt?.dispositivosPareados?.size ?: 0} encontrados."
                    audioVoz.falar(msg, interromper = true)
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                Text("🔄 Atualizar Aparelhos Pareados", fontSize = 15.sp, fontWeight = FontWeight.Bold)
            }

            Text(
                text = "APARELHOS PAREADOS (Toque para Conectar):",
                color = Color(0xFFFFD54F),
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )

            val pareados = bt?.dispositivosPareados ?: emptyList()
            if (pareados.isEmpty()) {
                Text(
                    text = "Nenhum celular pareado encontrado. Pareie os dois celulares nas Configurações de Bluetooth do Android antes de duelar.",
                    color = Color(0xFF94A3B8),
                    fontSize = 13.sp
                )
            } else {
                pareados.forEach { dev ->
                    val nomeDev = try { dev.name ?: "Celular Pareado" } catch (_: Exception) { "Celular" }
                    Button(
                        onClick = {
                            bt?.conectarADispositivo(dev) {
                                bt.enviarComando("START:$nomeJogador:${estado.indiceDeckJogador + 1}")
                                audioVoz.tocarConfirmar()
                                audioVoz.falar("Conectado ao duelo com $nomeDev!", interromper = true)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF334155)),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth().height(52.dp)
                    ) {
                        Text("📲 Conectar a $nomeDev", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Button(
                onClick = {
                    estado.subTela = SubTelaYugioh.ESCOLHA_DECK
                    audioVoz.falar("Voltando para a seleção de Decks.", interromper = true)
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF475569)),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Text("Voltar", fontSize = 15.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun SecaoArenaDueloYugioh(
    estado: EstadoYugiohLuna,
    audioVoz: GerenciadorAudioVoz,
    scope: CoroutineScope
) {
    val tick = estado.versao
    val p = estado.partidaAtual ?: return
    val idxSeguro = if (p.maoJogador.isEmpty()) -1 else p.indiceCartaMaoSelecionada.coerceIn(0, p.maoJogador.lastIndex)
    val cartaSelecionada = if (idxSeguro >= 0) p.maoJogador[idxSeguro] else null
    val falaCartaSel = cartaSelecionada?.falarCompleta() ?: "Nenhuma carta na mão"
    val falaCartaCurta = cartaSelecionada?.let { "${it.nome} (${it.resumoCurto()})" } ?: "Nenhuma" 

    // 0. Banner da Fase do Torneio (se ativo)
    if (estado.modoJogo == ModoJogoYugioh.TORNEIO) {
        val finalissima = estado.dadosTorneio.faseAtual == 3
        Card(
            colors = CardDefaults.cardColors(containerColor = if (finalissima) Color(0xFF831843) else Color(0xFF1E1B4B)),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(2.dp, if (finalissima) Color(0xFFF472B6) else Color(0xFFFFD54F), RoundedCornerShape(10.dp))
                .semantics(mergeDescendants = true) {
                    contentDescription = "Fase do Torneio: ${estado.dadosTorneio.nomeFase()}"
                }
        ) {
            Text(
                text = if (finalissima)
                    "👑 GRANDE FINAL: CONTRA LUNA (DECK SURPRESA ALEATÓRIO)"
                else
                    "🏆 TORNEIO DA LUNA: ${estado.dadosTorneio.nomeFaseCurto().uppercase()}",
                color = Color(0xFFFFD54F),
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp, horizontal = 10.dp)
            )
        }
    }

    // 1. Placar de Pontos de Vida e Resumo da Arena (Toque para ouvir)
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF172554)),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.5.dp, Color(0xFF38BDF8), RoundedCornerShape(12.dp))
            .semantics(mergeDescendants = true) {
                contentDescription = p.falarResumoCampo() + " Toque duas vezes para ouvir o resumo completo da arena."
                role = Role.Button
                onClick(label = "Ouvir resumo completo da arena") {
                    val r = p.falarResumoCampo()
                    estado.ultimaNarracao = r
                    audioVoz.falar(r, interromper = true)
                    true
                }
            }
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = "❤️ ${p.nomeJogador}: ${p.lpJogador} LP   ⚡   ${p.nomeOponente}: ${p.lpOponente} LP",
                color = Color(0xFFFFD54F),
                fontSize = 17.sp,
                fontWeight = FontWeight.ExtraBold
            )
            val textoCampoOp = if (p.monstrosOponente.isEmpty()) "Vazio" else p.monstrosOponente.joinToString(" | ") { it.falarStatus(false) }
            val textoCampoJog = if (p.monstrosJogador.isEmpty()) "Vazio" else p.monstrosJogador.joinToString(" | ") { it.falarStatus(true) }
            Text(
                text = "🛡️ Campo de ${p.nomeOponente}: $textoCampoOp | Armadilha: ${if (p.armadilhaOponente != null) "1 Oculta" else "Nenhuma"}",
                color = Color(0xFFFCA5A5),
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "⚔️ Seu Campo (${p.nomeJogador}): $textoCampoJog | Armadilha: ${p.armadilhaJogador?.nome ?: "Nenhuma"}",
                color = Color(0xFF86EFAC),
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "Turno ${p.turnoNumero} (Toque aqui p/ ouvir o estado completo da arena)",
                color = Color(0xFFCBD5E1),
                fontSize = 13.sp
            )

            // Ilustrações dos Monstros do Oponente em Campo
            if (p.monstrosOponente.isNotEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Monstro(s) de ${p.nomeOponente} na Arena:",
                    color = Color(0xFFFCA5A5),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    p.monstrosOponente.forEach { m ->
                        CardMonstroVisual(
                            carta = m.cartaBase,
                            emCampo = true,
                            emAtaque = m.emAtaque,
                            oculto = m.oculto,
                            visivelParaJogador = false,
                            atkExibido = m.atkAtual,
                            defExibido = m.defAtual,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Ilustrações dos Seus Monstros em Campo
            if (p.monstrosJogador.isNotEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Seus Monstro(s) na Arena:",
                    color = Color(0xFF86EFAC),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    p.monstrosJogador.forEach { m ->
                        CardMonstroVisual(
                            carta = m.cartaBase,
                            emCampo = true,
                            emAtaque = m.emAtaque,
                            oculto = m.oculto,
                            visivelParaJogador = true,
                            atkExibido = m.atkAtual,
                            defExibido = m.defAtual,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }

    // 2. Painel Interativo da Mão para Leitores de Tela (TalkBack)
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.5.dp, Color(0xFFFFD54F), RoundedCornerShape(12.dp))
            .semantics(mergeDescendants = true) {
                contentDescription = estado.obterTextoMaoAtualizada(p) + " Toque duas vezes para ouvir toda a sua mão atualizada."
                stateDescription = "Carta selecionada: $falaCartaCurta"
                role = Role.Button
                onClick(label = "Ouvir mão atualizada") {
                    estado.narrarMaoAtualizada(audioVoz)
                    true
                }
            }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "🃏 SUA MÃO ATUALIZADA (${p.maoJogador.size} cartas):",
                    color = Color(0xFFFFD54F),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = if (p.maoJogador.isNotEmpty()) {
                        p.maoJogador.mapIndexed { idx, c ->
                            val s = if (idx == p.indiceCartaMaoSelecionada) "👉 " else ""
                            "$s${c.nome}"
                        }.joinToString("  •  ")
                    } else {
                        "Sua mão está vazia"
                    },
                    color = Color(0xFFE2E8F0),
                    fontSize = 13.sp,
                    maxLines = 2
                )
            }
            Button(
                onClick = { estado.narrarMaoAtualizada(audioVoz) },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1D4ED8)),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.padding(start = 6.dp)
            ) {
                Text("🔊 Ouvir Mão", fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
        }
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Button(
            onClick = { estado.navegarMaoAnterior(audioVoz) },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E3A8A)),
            modifier = Modifier
                .weight(1f)
                .height(52.dp)
                .semantics(mergeDescendants = true) {
                    contentDescription = "Carta anterior. Carta selecionada: $falaCartaSel"
                    stateDescription = "Carta selecionada: $falaCartaCurta"
                    role = Role.Button
                }
        ) {
            Text("◀ Carta Anterior", fontSize = 15.sp, fontWeight = FontWeight.Bold)
        }
        Button(
            onClick = { estado.navegarMaoProxima(audioVoz) },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E3A8A)),
            modifier = Modifier
                .weight(1f)
                .height(52.dp)
                .semantics(mergeDescendants = true) {
                    contentDescription = "Próxima carta. Carta selecionada: $falaCartaSel"
                    stateDescription = "Carta selecionada: $falaCartaCurta"
                    role = Role.Button
                }
        ) {
            Text("Próxima Carta ▶", fontSize = 15.sp, fontWeight = FontWeight.Bold)
        }
    }

    // Lista de botões para cada carta da mão (acesso direto e toque imediato para jogar)
    p.maoJogador.forEachIndexed { idx, carta ->
        val sel = idx == idxSeguro
        val tributosExigidos = carta.tributosNecessarios
        val monstrosEmCampo = p.monstrosJogador.size
        val statusTributoTxt = when {
            carta.tipo != TipoCartaYugioh.MONSTRO -> ""
            tributosExigidos > 0 && monstrosEmCampo >= tributosExigidos -> " 👑 [Tributo pronto: $monstrosEmCampo/$tributosExigidos]"
            tributosExigidos > 0 -> " 🔒 [Exige $tributosExigidos Tributos - Campo tem $monstrosEmCampo]"
            else -> ""
        }
        val exodiaTag = if (carta.id in setOf(60, 61, 62, 63, 64)) " 🧩 [Exodia: ${p.contarPecasExodiaNaMao(true)}/5]" else ""
        val acaoToqueTxt = when (carta.tipo) {
            TipoCartaYugioh.MAGIA -> "Toque para selecionar. Ative no botão abaixo."
            TipoCartaYugioh.ARMADILHA -> "Toque para selecionar. Arme virada para baixo no botão abaixo."
            TipoCartaYugioh.MONSTRO -> if (tributosExigidos > 0) {
                if (monstrosEmCampo >= tributosExigidos) "Toque para selecionar. Use os botões abaixo para Sacrificar e invocar em Modo de Ataque ou Modo de Defesa."
                else "Exige $tributosExigidos Tributos. Não pode ser jogada pois você tem apenas $monstrosEmCampo monstro(s) em campo."
            } else {
                "Toque para selecionar. Use os botões abaixo para Invocar em Modo de Ataque ou Modo de Defesa."
            }
        }

        // Mantém chave estável (sem 'sel') para o TalkBack não perder o foco ao selecionar uma carta
        key(carta.id, idx) {
            Button(
                onClick = { estado.selecionarCartaMaoDireto(idx, audioVoz) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (sel) Color(0xFF1D4ED8) else Color(0xFF1E293B),
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        width = if (sel) 2.dp else 1.dp,
                        color = if (sel) Color(0xFFFFD54F) else Color(0xFF475569),
                        shape = RoundedCornerShape(10.dp)
                    )
                    .semantics(mergeDescendants = true) {
                        val statusLimpo = statusTributoTxt.replace("👑 ", "").replace("🔒 ", "")
                        val exodiaLimpo = exodiaTag.replace("🧩 ", "")
                        contentDescription = "Carta ${idx + 1} de ${p.maoJogador.size}: ${carta.falarCompleta()}.$statusLimpo$exodiaLimpo $acaoToqueTxt"
                        if (sel) stateDescription = "Selecionada"
                        selected = sel
                        role = Role.Button
                    }
            ) {
                val contextCard = LocalContext.current
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clearAndSetSemantics {},
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Image(
                        painter = painterResource(id = obterIdRecursoCarta(carta.id)),
                        contentDescription = null,
                        modifier = Modifier
                            .size(54.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .border(1.5.dp, Color(0xFFFFD54F), RoundedCornerShape(8.dp)),
                        contentScale = ContentScale.Crop
                    )
                    Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.Start) {
                        Text(
                            text = "${if (sel) "👉 " else ""}${carta.resumoCurto()}$statusTributoTxt$exodiaTag",
                            fontSize = 15.sp,
                            fontWeight = if (sel) FontWeight.ExtraBold else FontWeight.Medium,
                            color = if (sel) Color(0xFFFFD54F) else Color.White
                        )
                        Text(
                            text = if (sel) "👉 Selecionada (escolha ação abaixo)" else "🎯 Toque para selecionar",
                            fontSize = 12.sp,
                            color = Color(0xFF93C5FD),
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }

    // 3. Botões de Ação para a Carta Selecionada (com Opção de Tributo Acessível)
    if (cartaSelecionada != null) {
        // Exibição visual destacada da Carta Selecionada
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.Center
        ) {
            CardMonstroVisual(
                carta = cartaSelecionada,
                emCampo = true,
                emAtaque = true,
                modifier = Modifier.width(200.dp)
            )
        }

        when (cartaSelecionada.tipo) {
            TipoCartaYugioh.MONSTRO -> {
                val tribs = cartaSelecionada.tributosNecessarios
                if (tribs > 0) {
                    val temMonstrosSuficientes = p.monstrosJogador.size >= tribs
                    if (temMonstrosSuficientes) {
                        val sacrificadosNomes = p.monstrosJogador.take(tribs).joinToString(" e ") { it.cartaBase.nome }
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF451A03)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(2.dp, Color(0xFFF59E0B), RoundedCornerShape(12.dp))
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = if (tribs == 3) "⚡ INVOCACÃO DIVINA (3 TRIBUTOS):" else "👑 OPÇÃO DE TRIBUTO ACESSÍVEL ($tribs TRIBUTOS):",
                                    color = Color(0xFFFCD34D),
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = "Sacrificar $sacrificadosNomes para invocar ${cartaSelecionada.nome} (${cartaSelecionada.atk} ATK)!",
                                    color = Color.White,
                                    fontSize = 13.sp
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(
                                        onClick = { estado.jogarCartaSelecionada(emAtaque = true, audioVoz = audioVoz) },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD97706)),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(58.dp)
                                            .semantics(mergeDescendants = true) {
                                                contentDescription = "Invocar por Tributo: Sacrificar $sacrificadosNomes para invocar ${cartaSelecionada.nome} em Posição de Ataque com ${cartaSelecionada.atk} de Ataque"
                                                role = Role.Button
                                            }
                                    ) {
                                        Text("👑 Sacrificar p/ ATK (${cartaSelecionada.atk})", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                    }
                                    Button(
                                        onClick = { estado.jogarCartaSelecionada(emAtaque = false, audioVoz = audioVoz) },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7)),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(58.dp)
                                            .semantics(mergeDescendants = true) {
                                                contentDescription = "Invocar por Tributo: Sacrificar $sacrificadosNomes para colocar ${cartaSelecionada.nome} em Posição de Defesa com ${cartaSelecionada.def} de Defesa"
                                                role = Role.Button
                                            }
                                    ) {
                                        Text("🛡️ Sacrificar p/ DEF (${cartaSelecionada.def})", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    } else {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF450A0A)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.5.dp, Color(0xFFEF4444), RoundedCornerShape(12.dp))
                                .semantics(mergeDescendants = true) {
                                    contentDescription = "Opção de Tributo Bloqueada: ${cartaSelecionada.nome} é de Nível ${cartaSelecionada.nivel} e exige $tribs monstros em campo como Tributo, mas seu campo tem apenas ${p.monstrosJogador.size}. Invoque primeiro monstros de nível 1 a 4."
                                    role = Role.Button
                                    onClick(label = "Ouvir aviso de tributo") {
                                        audioVoz.falar("Opção de Tributo Bloqueada: ${cartaSelecionada.nome} exige $tribs monstros no campo como Tributo, mas você tem apenas ${p.monstrosJogador.size}.", interromper = true)
                                        true
                                    }
                                }
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text("🔒 OPÇÃO DE TRIBUTO BLOQUEADA", color = Color(0xFFFCA5A5), fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                Text("${cartaSelecionada.nome} (Nível ${cartaSelecionada.nivel}) exige $tribs monstro(s) como Tributo, mas seu campo tem apenas ${p.monstrosJogador.size}. Invoque antes monstros nível 1 a 4 para ter tributos suficientes.", color = Color.White, fontSize = 13.sp)
                            }
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { estado.jogarCartaSelecionada(emAtaque = true, audioVoz = audioVoz) },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF15803D)),
                            modifier = Modifier
                                .weight(1f)
                                .height(58.dp)
                                .semantics(mergeDescendants = true) {
                                    contentDescription = "Invocar ${cartaSelecionada.nome} em Posição de Ataque com ${cartaSelecionada.atk} pontos"
                                    role = Role.Button
                                }
                        ) {
                            Text("🗡️ Invocar em ATK (${cartaSelecionada.atk})", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = { estado.jogarCartaSelecionada(emAtaque = false, audioVoz = audioVoz) },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0369A1)),
                            modifier = Modifier
                                .weight(1f)
                                .height(58.dp)
                                .semantics(mergeDescendants = true) {
                                    contentDescription = "Colocar ${cartaSelecionada.nome} em Posição de Defesa com ${cartaSelecionada.def} pontos"
                                    role = Role.Button
                                }
                        ) {
                            Text("🛡️ Colocar em DEF (${cartaSelecionada.def})", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            TipoCartaYugioh.MAGIA -> {
                Button(
                    onClick = { estado.jogarCartaSelecionada(emAtaque = true, audioVoz = audioVoz) },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF047857)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp)
                        .semantics(mergeDescendants = true) {
                            contentDescription = "Ativar Carta de Magia ${cartaSelecionada.nome}. ${cartaSelecionada.descricao}"
                            role = Role.Button
                        }
                ) {
                    Text("✨ ATIVAR MAGIA: ${cartaSelecionada.nome}", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }
            TipoCartaYugioh.ARMADILHA -> {
                Button(
                    onClick = { estado.jogarCartaSelecionada(emAtaque = false, audioVoz = audioVoz) },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7E22CE)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp)
                        .semantics(mergeDescendants = true) {
                            contentDescription = "Armar Carta de Armadilha ${cartaSelecionada.nome} virada para baixo. ${cartaSelecionada.descricao}"
                            role = Role.Button
                        }
                ) {
                    Text("🪤 ARMAR ARMADILHA: ${cartaSelecionada.nome}", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    // 3.5. Fusões Disponíveis e Habilidades Especiais de Campo
    val fusoesDisponiveis = p.obterFusoesPossiveisJogador()
    if (fusoesDisponiveis.isNotEmpty()) {
        fusoesDisponiveis.forEach { receita ->
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF312E81)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(2.dp, Color(0xFF818CF8), RoundedCornerShape(12.dp))
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "⚡ INVOCACÃO-FUSÃO DISPONÍVEL:",
                        color = Color(0xFFA5B4FC),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "Fundir monstros para invocar ${receita.nomeFusao}!",
                        color = Color.White,
                        fontSize = 13.sp
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { estado.executarFusaoJogador(receita, emAtaque = true, audioVoz = audioVoz) },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4F46E5)),
                            modifier = Modifier
                                .weight(1f)
                                .height(54.dp)
                                .semantics(mergeDescendants = true) {
                                    contentDescription = "Invocar por Fusão: Fundir materiais para invocar ${receita.nomeFusao} em Posição de Ataque"
                                    role = Role.Button
                                }
                        ) {
                            Text("⚡ Fusão em ATK", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = { estado.executarFusaoJogador(receita, emAtaque = false, audioVoz = audioVoz) },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7)),
                            modifier = Modifier
                                .weight(1f)
                                .height(54.dp)
                                .semantics(mergeDescendants = true) {
                                    contentDescription = "Invocar por Fusão: Fundir materiais para invocar ${receita.nomeFusao} em Posição de Defesa"
                                    role = Role.Button
                                }
                        ) {
                            Text("🛡️ Fusão em DEF", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    val monstroMagoTempo = p.monstrosJogador.firstOrNull { it.cartaBase.codigoEfeito == "MAGO_TEMPO" }
    if (monstroMagoTempo != null) {
        val jaUsou = monstroMagoTempo.usouEfeitoNesteTurno
        Button(
            onClick = { estado.usarEfeitoMagoDoTempo(audioVoz) },
            enabled = !jaUsou,
            colors = ButtonDefaults.buttonColors(
                containerColor = if (!jaUsou) Color(0xFF7C3AED) else Color(0xFF475569),
                contentColor = Color.White
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp)
                .semantics(mergeDescendants = true) {
                    contentDescription = if (jaUsou) {
                        "Efeito do Mago do Tempo já foi usado neste turno."
                    } else {
                        "Ativar Efeito do Mago do Tempo: Gire a Roleta do Tempo! 50% de chance de acertar e destruir todos os monstros do oponente, ou errar e destruir seus próprios monstros sofrendo dano."
                    }
                    role = Role.Button
                }
        ) {
            Text(
                text = if (jaUsou) "⏳ MAGO DO TEMPO (JÁ USADO NESTE TURNO)" else "⏳ ATIVAR ROLETA DO MAGO DO TEMPO",
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }

    // 4. Botões de Combate e Turno
    Text(
        text = "AÇÕES DE CAMPO E TURNO:",
        color = Color(0xFFFFD54F),
        fontSize = 17.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.semantics { heading() }
    )

    val proximoAtacante = p.obterProximoMonstroAtacanteJogador()
    Button(
        onClick = { estado.atacarComMonstroJogador(audioVoz) },
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFB91C1C), contentColor = Color.White),
        modifier = Modifier
            .fillMaxWidth()
            .height(58.dp)
            .semantics(mergeDescendants = true) {
                contentDescription = when {
                    p.turnoNumero == 1 -> "Atacar Bloqueado: No primeiro turno do duelo não é permitido atacar pelas regras oficiais de Yu-Gi-Oh."
                    proximoAtacante != null -> "Atacar com seu monstro ${proximoAtacante.cartaBase.nome} (${proximoAtacante.atkAtual} de Ataque)"
                    p.monstrosJogador.isNotEmpty() -> "Atacar com Monstro (Nenhum monstro em Posição de Ataque disponível para atacar neste turno)"
                    else -> "Atacar com Monstro (Você ainda não tem monstro no campo)"
                }
                role = Role.Button
            }
    ) {
        val txtAtk = if (proximoAtacante != null) {
            "⚔️ ATACAR COM ${proximoAtacante.cartaBase.nome.uppercase()} (${proximoAtacante.atkAtual} ATK)"
        } else {
            "⚔️ ATACAR COM MONSTRO"
        }
        Text(txtAtk, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.clearAndSetSemantics {})
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Button(
            onClick = { estado.mudarPosicaoMonstroJogador(audioVoz) },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4338CA)),
            modifier = Modifier
                .weight(1f)
                .height(54.dp)
                .semantics(mergeDescendants = true) {
                    contentDescription = "Mudar posição do seu monstro entre Ataque e Defesa"
                    role = Role.Button
                }
        ) {
            Text("🔄 Mudar ATK/DEF", fontSize = 14.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clearAndSetSemantics {})
        }
        Button(
            onClick = { estado.encerrarTurnoJogador(scope, audioVoz) },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD97706)),
            modifier = Modifier
                .weight(1f)
                .height(54.dp)
                .semantics(mergeDescendants = true) {
                    contentDescription = "Passar Turno e encerrar sua vez"
                    role = Role.Button
                }
        ) {
            Text("⏭️ PASSAR TURNO", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.clearAndSetSemantics {})
        }
    }

    Button(
        onClick = {
            estado.jobTurnoIa?.cancel()
            estado.subTela = SubTelaYugioh.ESCOLHA_DECK
            val msg = "Saindo do duelo. Voltando para a seleção de Decks."
            estado.ultimaNarracao = msg
            audioVoz.falar(msg, interromper = true)
        },
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF475569)),
        modifier = Modifier.fillMaxWidth().height(48.dp)
    ) {
        Text("Trocar de Deck / Sair da Arena", fontSize = 15.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun SecaoFimDueloYugioh(
    estado: EstadoYugiohLuna,
    nomeJogador: String,
    audioVoz: GerenciadorAudioVoz
) {
    val p = estado.partidaAtual
    val venceu = p?.vencedorDuelo == nomeJogador

    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = if (venceu) "🏆 VITÓRIA DO DUELISTA $nomeJogador!" else "⚡ FIM DO DUELO",
                color = Color(0xFFFFD54F),
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center
            )
            Text(
                text = estado.ultimaNarracao,
                color = Color.White,
                fontSize = 16.sp,
                textAlign = TextAlign.Center
            )
            if (estado.modoJogo == ModoJogoYugioh.TORNEIO) {
                if (venceu) {
                    if (estado.dadosTorneio.faseAtual < 3) {
                        val proxNome = if (estado.dadosTorneio.faseAtual == 1) "A SEMIFINAL" else "A GRANDE FINAL CONTRA LUNA"
                        Button(
                            onClick = { estado.avancarFaseTorneio(nomeJogador, audioVoz) },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFB45309)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(60.dp)
                                .border(2.dp, Color(0xFFFFD54F), RoundedCornerShape(12.dp))
                                .semantics(mergeDescendants = true) {
                                    contentDescription = "Avançar para $proxNome do Torneio da Luna."
                                    role = Role.Button
                                }
                        ) {
                            Text("➡️ AVANÇAR PARA $proxNome!", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFFFFD54F))
                        }
                    } else {
                        Button(
                            onClick = { estado.reiniciarTorneio(nomeJogador, audioVoz) },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF15803D)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(60.dp)
                                .border(2.dp, Color(0xFFFFD54F), RoundedCornerShape(12.dp))
                                .semantics(mergeDescendants = true) {
                                    contentDescription = "Jogar novo Torneio da Luna para defender o título!"
                                    role = Role.Button
                                }
                        ) {
                            Text("🏆 JOGAR NOVO TORNEIO DA LUNA", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                        }
                    }
                } else {
                    Button(
                        onClick = { estado.reiniciarTorneio(nomeJogador, audioVoz) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFB91C1C)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(58.dp)
                            .semantics(mergeDescendants = true) {
                                contentDescription = "Tentar o Torneio da Luna novamente desde o início."
                                role = Role.Button
                            }
                    ) {
                        Text("🔄 TENTAR O TORNEIO NOVAMENTE", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Button(
                    onClick = {
                        estado.subTela = SubTelaYugioh.ESCOLHA_DECK
                        audioVoz.falar("Voltando para a escolha de Deck.", interromper = true)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF334155)),
                    modifier = Modifier.fillMaxWidth().height(52.dp)
                ) {
                    Text("🃏 VOLTAR AO MENU DE DECKS", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                }
            } else {
                Button(
                    onClick = { estado.iniciarDuelo(nomeJogador, audioVoz) },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF15803D)),
                    modifier = Modifier.fillMaxWidth().height(58.dp)
                ) {
                    Text("🔥 JOGAR REVANCHE COM ESTE DECK", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
                Button(
                    onClick = {
                        estado.subTela = SubTelaYugioh.ESCOLHA_DECK
                        audioVoz.falar("Escolha seu Deck para o próximo duelo.", interromper = true)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1D4ED8)),
                    modifier = Modifier.fillMaxWidth().height(54.dp)
                ) {
                    Text("🃏 ESCOLHER OUTRO DECK", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
