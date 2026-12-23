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
                        if (p.monstrosOponente.size < PartidaYugiohLuna.MAX_ZONAS_MONSTRO) {
                            val novoOp = MonstroEmCampoYugioh(
                                cartaBase = carta,
                                atkAtual = carta.atk,
                                defAtual = carta.def,
                                emAtaque = atk,
                                oculto = !atk,
                                invocadoNesteTurno = true,
                                mudouPosicaoNesteTurno = true
                            )
                            p.monstrosOponente.add(novoOp)
                            p.recalcularEfeitosContinuos()
                            audioVoz.tocarConfirmar()
                            val msg = if (atk) {
                                "${p.nomeOponente} invocou ${carta.nome} em Posição de Ataque (${novoOp.atkAtual} ATK) via Bluetooth!"
                            } else {
                                "${p.nomeOponente} baixou um monstro oculto em Posição de Defesa via Bluetooth!"
                            }
                            ultimaNarracao = msg
                            audioVoz.falar(msg, interromper = true)
                            checarVitoriaOuDerrota(p, audioVoz)
                        }
                    } else if (carta.tipo == TipoCartaYugioh.MAGIA) {
                        val alvoIdx = partes.getOrNull(3)?.toIntOrNull() ?: 0
                        p.maoOponente.add(0, carta)
                        val resMag = p.ativarMagia(paraJogador = false, indiceMao = 0, indiceAlvo = alvoIdx)
                        if (!resMag.sucesso && p.maoOponente.firstOrNull()?.id == carta.id) {
                            p.maoOponente.removeAt(0)
                        }
                        audioVoz.tocarConfirmar()
                        ultimaNarracao = resMag.mensagem
                        audioVoz.falar(resMag.mensagem, interromper = true)
                        checarVitoriaOuDerrota(p, audioVoz)
                    } else if (carta.tipo == TipoCartaYugioh.ARMADILHA) {
                        if (p.zonasMagiaArmadilhaOponente.size < PartidaYugiohLuna.MAX_ZONAS_MAGIA_ARMADILHA) {
                            p.zonasMagiaArmadilhaOponente.add(
                                CartaBackrowEmCampoYugioh(carta = carta, oculta = true, turnoColocada = p.turnoNumero)
                            )
                            audioVoz.tocarConfirmar()
                            val msg = "${p.nomeOponente} baixou uma Armadilha virada para baixo."
                            ultimaNarracao = msg
                            audioVoz.falar(msg, interromper = true)
                        }
                    }
                    versao++
                }
            }
            "ATIVAR_TRAP" -> {
                partidaAtual?.let { p ->
                    val res = p.ativarArmadilhaContinua(paraJogador = false)
                    if (res.sucesso) {
                        audioVoz.tocarConfirmar()
                        ultimaNarracao = res.mensagem
                        audioVoz.falar(res.mensagem, interromper = true)
                    }
                    versao++
                }
            }
            "ATACAR" -> {
                partidaAtual?.let { p ->
                    val mOp = p.monstrosOponente.firstOrNull { it.emAtaque && !it.jaAtacouNesteTurno }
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
                    val resFim = p.encerrarTurnoAtual()
                    if (p.dueloEncerrado) {
                        checarVitoriaOuDerrota(p, audioVoz)
                        versao++
                        return
                    }
                    val resProx = p.iniciarProximoTurno()
                    if (p.checarVitoriaExodia() || p.dueloEncerrado) {
                        checarVitoriaOuDerrota(p, audioVoz)
                        versao++
                        return
                    }
                    val extras = listOf(resFim.mensagem, resProx.mensagem).filter { it.isNotBlank() }.joinToString(" ")
                    val msg = "${p.nomeOponente} encerrou o turno. Turno ${p.turnoNumero} (${p.faseAtual.nomeExibicao}): Sua vez! $extras"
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
        if (carta.ehFusao || carta.limiteCopiasNoDeck == 0) {
            audioVoz.tocarErro()
            val msg = "Regra oficial: ${carta.nome} é um Monstro de Fusão e pertence automaticamente ao Deck Adicional, nunca ao Deck Principal."
            ultimaNarracao = msg
            audioVoz.falar(msg, interromper = true)
            return
        }
        val copias = contarCopiasNoDeck(carta.id)
        val limite = carta.limiteCopiasNoDeck
        if (copias >= limite) {
            audioVoz.tocarErro()
            val msg = if (limite == 1) {
                "Regra oficial: ${carta.nome} é uma carta Limitada a no máximo 1 cópia por Deck."
            } else {
                "Regra oficial: limite máximo de $limite cópias de ${carta.nome} atingido."
            }
            ultimaNarracao = msg
            audioVoz.falar(msg, interromper = true)
            return
        }
        if (idsCartasDeckPersonalizado.size >= PartidaYugiohLuna.MAX_CARTAS_DECK) {
            audioVoz.tocarErro()
            val msg = "Regra oficial: seu Deck Principal já atingiu o limite máximo de ${PartidaYugiohLuna.MAX_CARTAS_DECK} cartas. Remova uma carta antes."
            ultimaNarracao = msg
            audioVoz.falar(msg, interromper = true)
            return
        }
        idsCartasDeckPersonalizado.add(carta.id)
        audioVoz.tocarConfirmar()
        val msg = "Adicionada 1 cópia de ${carta.nome}. Agora você tem ${copias + 1} de $limite cópia(s) permitida(s) (${idsCartasDeckPersonalizado.size} cartas no Deck Principal)."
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
        if (idsCartasDeckPersonalizado.size <= PartidaYugiohLuna.MIN_CARTAS_DECK) {
            audioVoz.tocarErro()
            val msg = "Regra oficial Speed Duel: o Deck Principal precisa ter no mínimo ${PartidaYugiohLuna.MIN_CARTAS_DECK} cartas para iniciar o duelo."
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
            "Regras oficiais Speed Duel: ambos começam com 4000 Pontos de Vida e 4 cartas na mão. No Turno 1 você não compra carta e não há Fase de Batalha. " +
            "Turno 1, Fase Principal: Sua vez, $nomeJogador! " + obterTextoMaoAtualizada(nova)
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
        val res = p.invocarMonstroNormalOuBaixar(paraJogador = true, indiceMao = idxMao, emAtaque = emAtaque)
        if (!res.sucesso) {
            audioVoz.tocarErro()
            ultimaNarracao = res.mensagem
            audioVoz.falar(res.mensagem, interromper = true)
            versao++
            return
        }

        if (modoJogo == ModoJogoYugioh.DUELO_BLUETOOTH) {
            gerenciadorBluetooth?.enviarComando("JOGAR:${carta.id}:$emAtaque")
        }
        if (res.somAplausos) audioVoz.tocarAplausos()
        if (res.somNegativo) audioVoz.tocarDerrota() else audioVoz.tocarConfirmar()

        val tipoAcao = if (carta.tributosNecessarios > 0) "INVOCACAO_TRIBUTO" else "MONSTRO_INVOCADO"
        bancoDados?.registrarJogadaJogador(tipoAcao, carta.id, carta.nome, p.turnoNumero)

        val msg = "${res.mensagem} " + obterTextoMaoAtualizada(p)
        ultimaNarracao = msg
        audioVoz.falar(msg, interromper = true)
        checarVitoriaOuDerrota(p, audioVoz)
        versao++
    }

    fun invocarEspecialCartaSelecionada(emAtaque: Boolean, audioVoz: GerenciadorAudioVoz) {
        val p = partidaAtual ?: return
        if (!p.vezDoJogador || p.dueloEncerrado || p.maoJogador.isEmpty()) return
        val idx = p.indiceCartaMaoSelecionada.coerceIn(0, p.maoJogador.lastIndex)
        val carta = p.maoJogador[idx]
        val res = when {
            carta.codigoEfeito == "CYBER_DRAGON" -> p.invocarEspecialDragaoCibernetico(paraJogador = true, indiceMao = idx, emAtaque = emAtaque)
            carta.codigoEfeito == "LAVA_GOLEM" -> p.invocarEspecialLavaGolem(paraJogador = true, indiceMao = idx, emAtaque = emAtaque)
            carta.codigoEfeito == "NECROFEAR" -> p.invocarEspecialNecrofear(paraJogador = true, indiceMao = idx, emAtaque = emAtaque)
            carta.ehToon -> p.invocarEspecialToon(paraJogador = true, indiceMao = idx, emAtaque = emAtaque)
            else -> ResultadoAcaoYugioh(false, "${carta.nome} não possui condição de Invocação-Especial da mão.")
        }
        if (!res.sucesso) {
            audioVoz.tocarErro()
            ultimaNarracao = res.mensagem
            audioVoz.falar(res.mensagem, interromper = true)
            versao++
            return
        }
        if (res.somAplausos) audioVoz.tocarAplausos()
        audioVoz.tocarAcerto()
        bancoDados?.registrarJogadaJogador("INVOCACAO_ESPECIAL", carta.id, carta.nome, p.turnoNumero)
        val msg = "${res.mensagem} " + obterTextoMaoAtualizada(p)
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
        val alvoParaMagia = if (carta.codigoEfeito in setOf("MAGIA_MST", "MAGIA_REMOVER_ARMADILHA", "MAGIA_DESFAZER_MAGIA")) {
            p.indiceAlvoBackrowSelecionado
        } else {
            p.indiceAlvoAtaqueSelecionado
        }
        val res = p.ativarMagia(paraJogador = true, indiceMao = idxMao, indiceAlvo = alvoParaMagia)
        if (!res.sucesso) {
            audioVoz.tocarErro()
            ultimaNarracao = res.mensagem
            audioVoz.falar(res.mensagem, interromper = true)
            versao++
            return
        }
        bancoDados?.registrarJogadaJogador("MAGIA_USADA", carta.id, carta.nome, p.turnoNumero)
        if (modoJogo == ModoJogoYugioh.DUELO_BLUETOOTH) {
            gerenciadorBluetooth?.enviarComando("JOGAR:${carta.id}:true:$alvoParaMagia")
        }
        if (carta.id == 24) {
            bancoDados?.registrarJogadaJogador("COMPRA_RAPIDA", 24, "Pote da Ganância", p.turnoNumero)
        }
        if (checarVitoriaOuDerrota(p, audioVoz)) {
            versao++
            return
        }
        if (res.somAplausos) audioVoz.tocarAplausos()
        audioVoz.tocarAcerto()
        val narracaoMagia = "${res.mensagem} " + obterTextoMaoAtualizada(p)
        ultimaNarracao = narracaoMagia
        audioVoz.falar(narracaoMagia, interromper = true)
        versao++
    }

    fun ativarArmadilhaContinuaJogador(audioVoz: GerenciadorAudioVoz) {
        val p = partidaAtual ?: return
        if (!p.vezDoJogador || p.dueloEncerrado) return
        val res = p.ativarArmadilhaContinua(paraJogador = true)
        if (!res.sucesso) {
            audioVoz.tocarErro()
            ultimaNarracao = res.mensagem
            audioVoz.falar(res.mensagem, interromper = true)
            versao++
            return
        }
        if (modoJogo == ModoJogoYugioh.DUELO_BLUETOOTH) {
            gerenciadorBluetooth?.enviarComando("ATIVAR_TRAP")
        }
        audioVoz.tocarAcerto()
        ultimaNarracao = res.mensagem
        audioVoz.falar(res.mensagem, interromper = true)
        checarVitoriaOuDerrota(p, audioVoz)
        versao++
    }

    fun alternarAlvoBackrowOponente(audioVoz: GerenciadorAudioVoz) {
        val p = partidaAtual ?: return
        val alvos = p.obterAlvosBackrowDescritivos(doJogador = false, visivelParaJogador = false)
        if (alvos.size <= 1) return
        p.indiceAlvoBackrowSelecionado = (p.indiceAlvoBackrowSelecionado + 1) % alvos.size
        val desc = alvos[p.indiceAlvoBackrowSelecionado]
        val msg = "Alvo de Magia ou Armadilha selecionado (${p.indiceAlvoBackrowSelecionado + 1} de ${alvos.size}): $desc."
        ultimaNarracao = msg
        audioVoz.tocarNavegar()
        audioVoz.falar(msg, interromper = true)
        versao++
    }

    fun alternarManutencaoParedeEspelhos(audioVoz: GerenciadorAudioVoz) {
        val p = partidaAtual ?: return
        p.manterParedeDeEspelhosJogador = !p.manterParedeDeEspelhosJogador
        val msg = if (p.manterParedeDeEspelhosJogador) {
            "Parede de Espelhos configurada para pagar 2000 LP na sua próxima Fase de Espera e continuar ativa."
        } else {
            "Parede de Espelhos configurada para não pagar 2000 LP e se destruir na sua próxima Fase de Espera."
        }
        ultimaNarracao = msg
        audioVoz.tocarConfirmar()
        audioVoz.falar(msg, interromper = true)
        versao++
    }

    fun usarEfeitoDiaboundKernel(audioVoz: GerenciadorAudioVoz) {
        val p = partidaAtual ?: return
        val res = p.usarEfeitoDiaboundKernel(paraJogador = true, indiceAlvo = p.indiceAlvoAtaqueSelecionado)
        if (!res.sucesso) {
            audioVoz.tocarErro()
            ultimaNarracao = res.mensagem
            audioVoz.falar(res.mensagem, interromper = true)
            return
        }
        audioVoz.tocarAcerto()
        ultimaNarracao = res.mensagem
        audioVoz.falar(res.mensagem, interromper = true)
        checarVitoriaOuDerrota(p, audioVoz)
        versao++
    }

    fun usarEfeitoTrovaoGigante(audioVoz: GerenciadorAudioVoz) {
        val p = partidaAtual ?: return
        val res = p.usarEfeitoTrovaoGigante(paraJogador = true, indiceAlvo = p.indiceAlvoAtaqueSelecionado)
        if (!res.sucesso) {
            audioVoz.tocarErro()
            ultimaNarracao = res.mensagem
            audioVoz.falar(res.mensagem, interromper = true)
            return
        }
        audioVoz.tocarVitoria()
        ultimaNarracao = res.mensagem
        audioVoz.falar(res.mensagem, interromper = true)
        checarVitoriaOuDerrota(p, audioVoz)
        versao++
    }

    fun ativarVirusEsmagadorJogador(audioVoz: GerenciadorAudioVoz) {
        val p = partidaAtual ?: return
        if (!p.vezDoJogador || p.dueloEncerrado) return
        val res = p.ativarVirusEsmagadorDeCartas(paraJogador = true)
        if (!res.sucesso) {
            audioVoz.tocarErro()
            ultimaNarracao = res.mensagem
            audioVoz.falar(res.mensagem, interromper = true)
            return
        }
        audioVoz.tocarAplausos()
        ultimaNarracao = res.mensagem
        audioVoz.falar(res.mensagem, interromper = true)
        checarVitoriaOuDerrota(p, audioVoz)
        versao++
    }

    private fun armarArmadilhaJogador(
        p: PartidaYugiohLuna,
        idxMao: Int,
        carta: CartaYugioh,
        audioVoz: GerenciadorAudioVoz
    ) {
        val res = p.baixarArmadilha(paraJogador = true, indiceMao = idxMao)
        if (!res.sucesso) {
            audioVoz.tocarErro()
            ultimaNarracao = res.mensagem
            audioVoz.falar(res.mensagem, interromper = true)
            versao++
            return
        }
        bancoDados?.registrarJogadaJogador("ARMADILHA_POSTA", carta.id, carta.nome, p.turnoNumero)
        if (modoJogo == ModoJogoYugioh.DUELO_BLUETOOTH) {
            gerenciadorBluetooth?.enviarComando("JOGAR:${carta.id}:false")
        }
        audioVoz.tocarConfirmar()
        val msg = "${res.mensagem} " + obterTextoMaoAtualizada(p)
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
            val msg = "Regra oficial de Yu-Gi-Oh!: Todos os seus monstros em campo foram invocados, já atacaram ou já mudaram de posição neste turno."
            ultimaNarracao = msg
            audioVoz.falar(msg, interromper = true)
            return
        }
        val res = p.mudarPosicaoMonstro(paraJogador = true, monstro = m)
        if (!res.sucesso) {
            audioVoz.tocarErro()
            ultimaNarracao = res.mensagem
            audioVoz.falar(res.mensagem, interromper = true)
            return
        }
        if (res.somNegativo) audioVoz.tocarDerrota() else audioVoz.tocarNavegar()
        ultimaNarracao = res.mensagem
        audioVoz.falar(res.mensagem, interromper = true)
        checarVitoriaOuDerrota(p, audioVoz)
        versao++
    }

    fun alternarAtacanteJogador(audioVoz: GerenciadorAudioVoz) {
        val p = partidaAtual ?: return
        val elegiveis = p.monstrosJogador.filter { it.emAtaque && !it.jaAtacouNesteTurno && !it.bloqueadoAtacarNesteTurno }
        if (elegiveis.size <= 1) return
        p.indiceAtacanteSelecionado = (p.indiceAtacanteSelecionado + 1) % elegiveis.size
        val escolhido = elegiveis[p.indiceAtacanteSelecionado]
        val msg = "Atacante selecionado: ${escolhido.cartaBase.nome} com ${escolhido.atkAtual} de Ataque."
        ultimaNarracao = msg
        audioVoz.tocarNavegar()
        audioVoz.falar(msg, interromper = true)
        versao++
    }

    fun alternarAlvoAtaqueOponente(audioVoz: GerenciadorAudioVoz) {
        val p = partidaAtual ?: return
        if (p.monstrosOponente.size <= 1) return
        p.indiceAlvoAtaqueSelecionado = (p.indiceAlvoAtaqueSelecionado + 1) % p.monstrosOponente.size
        val alvo = p.monstrosOponente[p.indiceAlvoAtaqueSelecionado]
        val msg = "Alvo de ataque selecionado: Monstro ${p.indiceAlvoAtaqueSelecionado + 1} de ${p.nomeOponente}, ${alvo.falarStatus(visivelParaJogador = false)}."
        ultimaNarracao = msg
        audioVoz.tocarNavegar()
        audioVoz.falar(msg, interromper = true)
        versao++
    }

    fun atacarComMonstroJogador(audioVoz: GerenciadorAudioVoz, ataqueDiretoToon: Boolean = false) {
        val p = partidaAtual ?: return
        if (!p.vezDoJogador || p.dueloEncerrado) return
        if (p.monstrosJogador.isEmpty()) {
            audioVoz.tocarErro()
            audioVoz.falar("Você não tem monstro no seu campo para atacar.", interromper = true)
            return
        }
        val mJog = p.obterProximoMonstroAtacanteJogador()
        if (mJog == null) {
            audioVoz.tocarErro()
            val temEmAtaque = p.monstrosJogador.any { it.emAtaque }
            val msg = if (temEmAtaque) {
                "Todos os seus monstros em Posição de Ataque já atacaram ou estão impedidos de atacar neste turno."
            } else {
                "Todos os seus monstros estão em Posição de Defesa. Mude um monstro para Ataque antes de atacar."
            }
            ultimaNarracao = msg
            audioVoz.falar(msg, interromper = true)
            return
        }

        val alvo = p.obterAlvoAtaqueOponenteAtual()
        val res = p.resolverAtaqueJogador(mJog, alvo = alvo, ataqueDiretoToon = ataqueDiretoToon)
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

    fun usarEfeitoMagoDoTempo(audioVoz: GerenciadorAudioVoz) {
        val p = partidaAtual ?: return
        val res = p.usarEfeitoMagoDoTempo(paraJogador = true)
        if (!res.sucesso) {
            audioVoz.tocarErro()
            ultimaNarracao = res.mensagem
            audioVoz.falar(res.mensagem, interromper = true)
            return
        }
        if (res.somAplausos) audioVoz.tocarAplausos()
        if (res.somNegativo) audioVoz.tocarDerrota() else audioVoz.tocarConfirmar()
        ultimaNarracao = res.mensagem
        audioVoz.falar(res.mensagem, interromper = true)
        checarVitoriaOuDerrota(p, audioVoz)
        versao++
    }

    fun usarEfeitoDragaoRevolver(audioVoz: GerenciadorAudioVoz) {
        val p = partidaAtual ?: return
        val res = p.usarEfeitoDragaoRevolver(paraJogador = true, indiceAlvo = p.indiceAlvoAtaqueSelecionado)
        if (!res.sucesso) {
            audioVoz.tocarErro()
            ultimaNarracao = res.mensagem
            audioVoz.falar(res.mensagem, interromper = true)
            return
        }
        if (res.somPositivo) audioVoz.tocarVitoria() else audioVoz.tocarConfirmar()
        ultimaNarracao = res.mensagem
        audioVoz.falar(res.mensagem, interromper = true)
        checarVitoriaOuDerrota(p, audioVoz)
        versao++
    }

    fun usarEfeitoObelisco(audioVoz: GerenciadorAudioVoz) {
        val p = partidaAtual ?: return
        val res = p.usarEfeitoObelisco(paraJogador = true)
        if (!res.sucesso) {
            audioVoz.tocarErro()
            ultimaNarracao = res.mensagem
            audioVoz.falar(res.mensagem, interromper = true)
            return
        }
        audioVoz.tocarAplausos()
        ultimaNarracao = res.mensagem
        audioVoz.falar(res.mensagem, interromper = true)
        checarVitoriaOuDerrota(p, audioVoz)
        versao++
    }

    fun usarEfeitoRaDestruir(audioVoz: GerenciadorAudioVoz) {
        val p = partidaAtual ?: return
        val res = p.usarEfeitoRaDestruir(paraJogador = true, indiceAlvo = p.indiceAlvoAtaqueSelecionado)
        if (!res.sucesso) {
            audioVoz.tocarErro()
            ultimaNarracao = res.mensagem
            audioVoz.falar(res.mensagem, interromper = true)
            return
        }
        audioVoz.tocarVitoria()
        ultimaNarracao = res.mensagem
        audioVoz.falar(res.mensagem, interromper = true)
        checarVitoriaOuDerrota(p, audioVoz)
        versao++
    }

    fun executarFusaoJogador(receita: ReceitaFusaoYugioh, emAtaque: Boolean, audioVoz: GerenciadorAudioVoz) {
        val p = partidaAtual ?: return
        val res = p.executarFusao(paraJogador = true, receita = receita, emAtaque = emAtaque)
        if (!res.sucesso) {
            audioVoz.tocarErro()
            ultimaNarracao = res.mensagem
            audioVoz.falar(res.mensagem, interromper = true)
            return
        }
        if (modoJogo == ModoJogoYugioh.DUELO_BLUETOOTH) {
            gerenciadorBluetooth?.enviarComando("JOGAR:${receita.idMonstroFusao}:$emAtaque")
        }
        audioVoz.tocarCampeao()
        audioVoz.tocarAplausos()
        ultimaNarracao = res.mensagem
        audioVoz.falar(res.mensagem, interromper = true)
        checarVitoriaOuDerrota(p, audioVoz)
        versao++
    }

    fun encerrarTurnoJogador(scope: CoroutineScope, audioVoz: GerenciadorAudioVoz) {
        val p = partidaAtual ?: return
        if (p.checarVitoriaExodia() || p.dueloEncerrado) {
            checarVitoriaOuDerrota(p, audioVoz)
            return
        }
        if (!p.vezDoJogador) return

        // Fase Final do Jogador (End Phase oficial)
        val resFimJog = p.encerrarTurnoAtual()
        if (checarVitoriaOuDerrota(p, audioVoz)) {
            versao++
            return
        }

        if (modoJogo == ModoJogoYugioh.DUELO_BLUETOOTH) {
            p.vezDoJogador = false
            gerenciadorBluetooth?.enviarComando("PASSAR")
            val extraFim = if (resFimJog.mensagem.isNotBlank()) " ${resFimJog.mensagem}" else ""
            val msgBt = "Você encerrou seu turno.$extraFim Aguardando a jogada de ${p.nomeOponente} via Bluetooth..."
            ultimaNarracao = msgBt
            audioVoz.tocarConfirmar()
            audioVoz.falar(msgBt, interromper = true)
            versao++
            return
        }

        // Inicia o próximo turno oficial (Turno do Oponente: Draw Phase + Standby Phase)
        val resInicioOp = p.iniciarProximoTurno(pagarManutencaoParede = false)
        versao++
        if (checarVitoriaOuDerrota(p, audioVoz)) {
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

                // 1. Início do turno da IA (anuncia eventos de End Phase do jogador + Draw/Standby da IA)
                val resumoTransicao = listOf(resFimJog.mensagem, resInicioOp.mensagem)
                    .filter { it.isNotBlank() }
                    .joinToString(" ")
                val msgInicio = if (ehLuna) {
                    "Turno ${p.turnoNumero}. Luna (8 anos): É a minha vez! $resumoTransicao"
                } else {
                    "Turno ${p.turnoNumero}: Vez de ${p.nomeOponente}! $resumoTransicao"
                }
                anunciarEtapaIa(msgInicio)

                if (checarVitoriaOuDerrota(p, audioVoz)) {
                    versao++
                    return@launch
                }

                // 2. IA usa Magias na Fase Principal usando exatamente as regras oficiais do motor
                var tentativasMagia = 0
                while (tentativasMagia < 4 && !p.dueloEncerrado) {
                    tentativasMagia++
                    val idxMagia = p.maoOponente.indexOfFirst { m ->
                        if (m.tipo != TipoCartaYugioh.MAGIA) return@indexOfFirst false
                        when (m.codigoEfeito) {
                            "MAGIA_POTE", "MAGIA_HINOTAMA", "MAGIA_PESADELO_MARIK", "MAGIA_SKYSCRAPER" -> true
                            "MAGIA_CURA" -> p.lpOponente <= 3000
                            "MAGIA_RAIGEKI" -> p.monstrosJogador.isNotEmpty()
                            "MAGIA_BURACO_NEGRO" -> p.monstrosJogador.size > p.monstrosOponente.size
                            "MAGIA_ESPADAS" -> p.monstrosJogador.isNotEmpty() && p.obterTurnosEspadasAtivas(doJogador = false) == 0 && p.zonasMagiaArmadilhaOponente.size < PartidaYugiohLuna.MAX_ZONAS_MAGIA_ARMADILHA
                            "MAGIA_RENASCIMENTO" -> p.monstrosOponente.size < PartidaYugiohLuna.MAX_ZONAS_MONSTRO
                            "MAGIA_CONTROLE_KAIBA" -> p.monstrosJogador.any { !it.oculto && it.emAtaque && p.podeSerAlvoDeEfeito(it) }
                            "MAGIA_MUNDO_TOON" -> !p.temMundoToonAtivo(doJogador = false) && p.lpOponente > 1500 && p.zonasMagiaArmadilhaOponente.size < PartidaYugiohLuna.MAX_ZONAS_MAGIA_ARMADILHA
                            "MAGIA_LIMITER_REMOVAL" -> p.monstrosOponente.any { !it.oculto && it.emAtaque && it.cartaBase.tipoMonstro == TipoMonstroYugioh.MAQUINA }
                            "MAGIA_POLIMERIZACAO" -> p.obterFusoesPossiveis(paraJogador = false).isNotEmpty()
                            "MAGIA_MST" -> p.contarAlvosBackrow(doJogador = true) > 0
                            "MAGIA_ESPANADOR_HARPIA" -> p.contarAlvosBackrow(doJogador = true) > 0
                            "MAGIA_REMOVER_ARMADILHA" -> p.zonasMagiaArmadilhaJogador.any { !it.oculta && it.carta.tipo == TipoCartaYugioh.ARMADILHA }
                            "MAGIA_SANTUARIO_NEGRO" -> p.magiaCampoOponente?.codigoEfeito != "MAGIA_SANTUARIO_NEGRO"
                            "MAGIA_CAMPO_HARPIAS" -> p.magiaCampoOponente?.codigoEfeito != "MAGIA_CAMPO_HARPIAS"
                            "MAGIA_FLAUTA_DRAGOES" -> p.temSenhorDosDragoesEmCampo() && p.monstrosOponente.size < p.limiteZonasMonstro(false) && p.maoOponente.any { it.tipo == TipoCartaYugioh.MONSTRO && it.tipoMonstro == TipoMonstroYugioh.DRAGAO && !it.ehToon }
                            "MAGIA_EGOISTA_ELEGANTE" -> (p.monstrosOponente.any { !it.oculto && it.cartaBase.id == 17 } || p.monstrosJogador.any { !it.oculto && it.cartaBase.id == 17 }) && p.monstrosOponente.size < p.limiteZonasMonstro(false)
                            "MAGIA_INDICE_TOON" -> p.deckOponente.any { it.id == 32 || it.ehToon }
                            "MAGIA_INVOCACAO_DUPLA" -> p.limiteInvocacoesNormaisNoTurno < 2 && p.maoOponente.count { it.tipo == TipoCartaYugioh.MONSTRO && !it.ehFusao && !it.ehRitual && it.tributosNecessarios == 0 && !it.ehToon && it.codigoEfeito !in setOf("NECROFEAR", "LAVA_GOLEM", "IRMAS_HARPIA") } >= 2
                            "MAGIA_RITUAL_LUSTRO_NEGRO" -> p.maoOponente.any { it.id == 90 }
                            "MAGIA_ESPELHO_DRAGAO" -> p.obterFusoesEspelhoDoDragaoPossiveis(paraJogador = false).isNotEmpty()
                            "MAGIA_DESFAZER_MAGIA" -> p.zonasMagiaArmadilhaJogador.any { !it.oculta && it.carta.tipo == TipoCartaYugioh.MAGIA } || p.magiaCampoJogador != null
                            "MAGIA_MIL_FACAS" -> p.monstrosOponente.any { !it.oculto && it.cartaBase.id == 1 } && p.monstrosJogador.any { p.podeSerAlvoDeEfeito(it) }
                            "MAGIA_EXPLOSAO_BRANCA" -> p.monstrosOponente.any { !it.oculto && it.cartaBase.id == 13 } && p.monstrosJogador.any { !it.ehMensagemEspiritualMonstro }
                            "MAGIA_BOLA_FOGO_INFERNAL" -> p.monstrosOponente.any { !it.oculto && it.cartaBase.id == 8 }
                            else -> false
                        }
                    }
                    if (idxMagia < 0) break
                    val magiaEscolhida = p.maoOponente[idxMagia]
                    val alvoIa = when (magiaEscolhida.codigoEfeito) {
                        "MAGIA_MST" -> {
                            // IA prioriza destruir Tabuleiro do Destino, Mensagens Espirituais reais, Espadas da Luz, Mundo Toon, Necrofear equipada ou Parede de Espelhos
                            val idxPrioritario = p.zonasMagiaArmadilhaJogador.indexOfFirst {
                                !it.oculta && (it.ehEquipamentoNecrofear || it.carta.ehMensagemEspiritual || it.carta.codigoEfeito in setOf("ARM_DESTINO_BAKURA", "MAGIA_ESPADAS", "MAGIA_MUNDO_TOON", "ARM_PAREDE"))
                            }
                            if (idxPrioritario >= 0) idxPrioritario else 0
                        }
                        "MAGIA_REMOVER_ARMADILHA" -> {
                            val idxPrioritario = p.zonasMagiaArmadilhaJogador.indexOfFirst {
                                !it.oculta && it.carta.codigoEfeito == "ARM_DESTINO_BAKURA"
                            }
                            if (idxPrioritario >= 0) idxPrioritario else 0
                        }
                        else -> 0
                    }
                    val resMag = p.ativarMagia(paraJogador = false, indiceMao = idxMagia, indiceAlvo = alvoIa)
                    if (!resMag.sucesso) break
                    anunciarEtapaIa(resMag.mensagem, som = { audioVoz.tocarConfirmar() })
                    if (checarVitoriaOuDerrota(p, audioVoz)) {
                        versao++
                        return@launch
                    }
                }

                // 3. IA realiza Invocações-Especiais da mão (Dragão Cibernético, Necrofear das Trevas, Monstros Toon)
                val idxCyber = p.maoOponente.indexOfFirst { it.codigoEfeito == "CYBER_DRAGON" }
                if (idxCyber >= 0 && p.monstrosOponente.isEmpty() && p.monstrosJogador.isNotEmpty()) {
                    val resCyber = p.invocarEspecialDragaoCibernetico(paraJogador = false, indiceMao = idxCyber, emAtaque = true)
                    if (resCyber.sucesso) {
                        anunciarEtapaIa(resCyber.mensagem, som = { audioVoz.tocarConfirmar() })
                    }
                }
                val idxNecro = p.maoOponente.indexOfFirst { it.codigoEfeito == "NECROFEAR" }
                if (idxNecro >= 0 && p.monstrosOponente.size < PartidaYugiohLuna.MAX_ZONAS_MONSTRO &&
                    p.cemiterioOponente.count { it.tipo == TipoCartaYugioh.MONSTRO && it.tipoMonstro == TipoMonstroYugioh.DEMONIO } >= 3
                ) {
                    val resNecro = p.invocarEspecialNecrofear(paraJogador = false, indiceMao = idxNecro, emAtaque = true)
                    if (resNecro.sucesso) {
                        anunciarEtapaIa(resNecro.mensagem, som = { audioVoz.tocarAplausos() })
                    }
                }
                if (p.temMundoToonAtivo(doJogador = false)) {
                    val idxToon = p.maoOponente.indexOfFirst {
                        it.ehToon && (
                            (it.tributosNecessarios == 0 && p.monstrosOponente.size < p.limiteZonasMonstro(false)) ||
                                (it.tributosNecessarios > 0 && p.monstrosOponente.count { m -> !m.ehMensagemEspiritualMonstro } >= it.tributosNecessarios)
                            )
                    }
                    if (idxToon >= 0) {
                        val resToon = p.invocarEspecialToon(paraJogador = false, indiceMao = idxToon, emAtaque = true)
                        if (resToon.sucesso) {
                            anunciarEtapaIa(resToon.mensagem, som = { audioVoz.tocarConfirmar() })
                        }
                    }
                }

                // 4. IA arma Armadilha se houver zona livre (até 3)
                if (p.zonasMagiaArmadilhaOponente.size < PartidaYugiohLuna.MAX_ZONAS_MAGIA_ARMADILHA) {
                    val idxArm = p.maoOponente.indexOfFirst { it.tipo == TipoCartaYugioh.ARMADILHA }
                    if (idxArm >= 0) {
                        val resArm = p.baixarArmadilha(paraJogador = false, indiceMao = idxArm)
                        if (resArm.sucesso) {
                            anunciarEtapaIa(resArm.mensagem, som = { audioVoz.tocarConfirmar() })
                        }
                    }
                }

                // 5. IA faz Invocação Normal / Tributo (respeitando Invocação Dupla e Lava Golem)
                var tentativasInv = 0
                while (!p.invocacaoNormalUsadaNoTurno && tentativasInv < 2 && !p.dueloEncerrado) {
                    tentativasInv++
                    val idxGolem = p.maoOponente.indexOfFirst { it.codigoEfeito == "LAVA_GOLEM" }
                    if (idxGolem >= 0 && p.monstrosJogador.count { !it.ehMensagemEspiritualMonstro } >= 2 && p.invocacoesNormaisUsadasNoTurno == 0) {
                        val resGolem = p.invocarEspecialLavaGolem(paraJogador = false, indiceMao = idxGolem, emAtaque = true)
                        if (resGolem.sucesso) {
                            anunciarEtapaIa(resGolem.mensagem, som = { audioVoz.tocarConfirmar() })
                        }
                        break
                    }
                    val monstrosMao = p.maoOponente.withIndex().filter {
                        it.value.tipo == TipoCartaYugioh.MONSTRO &&
                            !it.value.ehFusao &&
                            !it.value.ehRitual &&
                            it.value.codigoEfeito !in setOf("LAVA_GOLEM", "NECROFEAR", "IRMAS_HARPIA") &&
                            !it.value.ehToon
                    }
                    val tributaveisIa = p.monstrosOponente.filter { !it.ehMensagemEspiritualMonstro }
                    val maiorAtkAtualCampoIa = tributaveisIa.maxOfOrNull { it.atkAtual } ?: 0
                    val candidatoTributo = monstrosMao
                        .filter { it.value.tributosNecessarios in 1..3 && tributaveisIa.size >= it.value.tributosNecessarios }
                        .filter { it.value.ehDeusEgipcio || it.value.atk > maiorAtkAtualCampoIa }
                        .maxByOrNull { if (it.value.ehDeusEgipcio) 5000 else it.value.atk }
                    val candidatoSemTributo = monstrosMao
                        .filter { it.value.tributosNecessarios == 0 }
                        .maxByOrNull { it.value.atk }

                    val escolha = candidatoTributo ?: if (p.monstrosOponente.size < p.limiteZonasMonstro(false)) candidatoSemTributo else null
                    if (escolha == null) break
                    val maiorAtkJog = p.monstrosJogador.filter { !it.oculto && !it.ehMensagemEspiritualMonstro }.maxOfOrNull { if (it.emAtaque) it.atkAtual else it.defAtual } ?: 0
                    val emAtaque = escolha.value.ehDeusEgipcio || maiorAtkJog == 0 || escolha.value.atk >= maiorAtkJog || escolha.value.atk >= escolha.value.def
                    val resInv = p.invocarMonstroNormalOuBaixar(paraJogador = false, indiceMao = escolha.index, emAtaque = emAtaque)
                    if (resInv.sucesso) {
                        anunciarEtapaIa(resInv.mensagem, som = {
                            if (resInv.somNegativo) audioVoz.tocarVitoria() else audioVoz.tocarConfirmar()
                        })
                        if (checarVitoriaOuDerrota(p, audioVoz)) {
                            versao++
                            return@launch
                        }
                    } else break
                }

                // 6. IA usa habilidades de ignição (Dragão Revólver / Trovão Gigante / Diabound Kernel / Mago do Tempo / Vírus Esmagador)
                if (p.monstrosOponente.any { !it.oculto && it.cartaBase.codigoEfeito == "TROVAO_GIGANTE" } && p.maoOponente.isNotEmpty()) {
                    val resTrov = p.usarEfeitoTrovaoGigante(paraJogador = false)
                    if (resTrov.sucesso) {
                        anunciarEtapaIa(resTrov.mensagem, som = { audioVoz.tocarConfirmar() })
                    }
                }
                if (p.zonasMagiaArmadilhaOponente.any { it.oculta && it.carta.codigoEfeito == "ARM_VIRUS_KAIBA" && it.turnoColocada < p.turnoNumero } &&
                    p.monstrosJogador.any { !it.ehMensagemEspiritualMonstro && !it.oculto && it.atkAtual >= 1500 }
                ) {
                    val resVir = p.ativarVirusEsmagadorDeCartas(paraJogador = false)
                    if (resVir.sucesso) {
                        anunciarEtapaIa(resVir.mensagem, som = { audioVoz.tocarConfirmar() })
                    }
                }
                if (p.monstrosOponente.any { !it.oculto && it.cartaBase.codigoEfeito == "REVOLVER_DRAGON" } && p.monstrosJogador.isNotEmpty()) {
                    val resRev = p.usarEfeitoDragaoRevolver(paraJogador = false)
                    if (resRev.sucesso) {
                        anunciarEtapaIa(resRev.mensagem, som = { audioVoz.tocarConfirmar() })
                    }
                }
                val diaboundIa = p.monstrosOponente.firstOrNull { !it.oculto && !it.usouEfeitoNesteTurno && it.cartaBase.codigoEfeito == "DIABOUND" }
                val maiorJogFaceUp = p.monstrosJogador.filter { !it.oculto && p.podeSerAlvoDeEfeito(it) }.maxByOrNull { it.atkAtual }
                if (diaboundIa != null && maiorJogFaceUp != null && maiorJogFaceUp.atkAtual > diaboundIa.atkAtual + 600 && p.monstrosOponente.size >= 2) {
                    val resDiab = p.usarEfeitoDiaboundKernel(paraJogador = false)
                    if (resDiab.sucesso) {
                        anunciarEtapaIa(resDiab.mensagem, som = { audioVoz.tocarConfirmar() })
                    }
                }
                if (p.monstrosOponente.any { !it.oculto && it.cartaBase.codigoEfeito == "MAGO_TEMPO" } && p.monstrosJogador.size > p.monstrosOponente.size) {
                    val resTempo = p.usarEfeitoMagoDoTempo(paraJogador = false)
                    if (resTempo.sucesso) {
                        anunciarEtapaIa(resTempo.mensagem, som = { audioVoz.tocarConfirmar() })
                        if (checarVitoriaOuDerrota(p, audioVoz)) {
                            versao++
                            return@launch
                        }
                    }
                }

                // 7. IA muda defensores fortes para Ataque quando vantajoso
                val maiorAmeacaJog = p.monstrosJogador.filter { !it.oculto }.maxOfOrNull { it.atkAtual } ?: 0
                for (mDef in p.monstrosOponente.filter { !it.emAtaque && !it.invocadoNesteTurno && !it.mudouPosicaoNesteTurno }.toList()) {
                    if (mDef.atkAtual > maiorAmeacaJog && mDef.atkAtual >= 1200) {
                        val resPos = p.mudarPosicaoMonstro(paraJogador = false, monstro = mDef)
                        if (resPos.sucesso) {
                            anunciarEtapaIa(resPos.mensagem, som = { audioVoz.tocarNavegar() })
                        }
                    }
                }

                // 8. Fase de Batalha da IA (escolhe alvos inteligentes e respeita Espadas da Luz e regras oficiais)
                if (p.obterTurnosEspadasAtivas(doJogador = true) > 0) {
                    anunciarEtapaIa(
                        "Suas Espadas da Luz Reveladora impediram ${p.nomeOponente} de atacar neste turno!",
                        som = { audioVoz.tocarConfirmar() }
                    )
                } else {
                    val atacantesIa = p.monstrosOponente.filter { !it.ehMensagemEspiritualMonstro && it.emAtaque && !it.jaAtacouNesteTurno && !it.bloqueadoAtacarNesteTurno }.toList()
                    for (mIa in atacantesIa) {
                        if (!p.monstrosOponente.contains(mIa) || p.dueloEncerrado) break

                        val defensoresJog = p.monstrosJogador.filter { !it.ehMensagemEspiritualMonstro }
                        val podeToonDireto = mIa.cartaBase.ehToon &&
                            p.temMundoToonAtivo(doJogador = false) &&
                            defensoresJog.none { !it.oculto && it.cartaBase.ehToon }

                        val alvoEscolhido: MonstroEmCampoYugioh? = if (defensoresJog.isEmpty() || podeToonDireto) {
                            null
                        } else {
                            // Escolhe o alvo mais vantajoso que consegue destruir sem se suicidar
                            val emAtaqueVencivel = defensoresJog.filter { it.emAtaque && mIa.atkAtual > it.atkAtual }.maxByOrNull { it.atkAtual }
                            val emDefesaVencivel = defensoresJog.filter { !it.emAtaque && (!it.oculto && mIa.atkAtual > it.defAtual || it.oculto) }.firstOrNull()
                            emAtaqueVencivel ?: emDefesaVencivel
                        }

                        if (defensoresJog.isEmpty() && mIa.cartaBase.codigoEfeito == "BUSTER_DESTRUIDOR_DRAGOES") {
                            continue // Buster Blader Destruidor de Dragões não pode atacar diretamente
                        }
                        if (defensoresJog.isNotEmpty() && !podeToonDireto && alvoEscolhido == null) {
                            continue // IA evita ataque suicida contra monstro visivelmente mais forte
                        }

                        val resBatalha = p.resolverAtaqueOponente(mIa, alvo = alvoEscolhido, ataqueDiretoToon = podeToonDireto)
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

                // 9. End Phase da IA -> Inicia Turno do Jogador (Draw + Standby Phase)
                val resFimIa = p.encerrarTurnoAtual()
                if (checarVitoriaOuDerrota(p, audioVoz)) {
                    versao++
                    return@launch
                }

                val resInicioJog = p.iniciarProximoTurno()
                if (checarVitoriaOuDerrota(p, audioVoz)) {
                    versao++
                    return@launch
                }

                val resumoVolta = listOf(resFimIa.mensagem, resInicioJog.mensagem).filter { it.isNotBlank() }.joinToString(" ")
                val msgVezJogador = "Turno ${p.turnoNumero}, ${p.faseAtual.nomeExibicao}: Sua vez, ${p.nomeJogador}! $resumoVolta " + obterTextoMaoAtualizada(p)
                ultimaNarracao = msgVezJogador
                audioVoz.tocarConfirmar()
                versao++
                audioVoz.falar(msgVezJogador, interromper = false)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                p.vezDoJogador = true
                p.faseAtual = FaseTurnoYugioh.FASE_PRINCIPAL
                val msgRecuperacao = "Turno ${p.turnoNumero}, ${p.faseAtual.nomeExibicao}: Sua vez, ${p.nomeJogador}! " + obterTextoMaoAtualizada(p)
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
                    KeyEvent.KEYCODE_MINUS -> { selecionarDeckBase(10, audioVoz, nomeJogador); return true }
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
        Text("👤 Alterar Nome do Duelista (Atual: $nomeJogador)", fontSize = 16.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clearAndSetSemantics {})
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
                    .padding(vertical = 6.dp)
                    .clearAndSetSemantics {},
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
            fontWeight = FontWeight.Bold,
            modifier = Modifier.clearAndSetSemantics {}
        )
    }

    // Botão para Personalizar Cartas Individuais do Deck
    Button(
        onClick = {
            estado.subTela = SubTelaYugioh.PERSONALIZAR_CARTAS
            val totalCatalogo = CatalogoYugiohLuna.cartasDeckPrincipalCatalogo.size
            val totalFusoes = CatalogoYugiohLuna.cartasExtraDeckPadrao.size
            val msg = "Personalizador de Cartas do ${deckAtual.nomeDeck}. Seu Deck Principal tem ${estado.idsCartasDeckPersonalizado.size} cartas (mínimo 20, máximo 30). São $totalCatalogo cartas disponíveis para o Deck Principal; os $totalFusoes Monstros de Fusão ficam automaticamente no Deck Adicional."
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
            fontWeight = FontWeight.Bold,
            modifier = Modifier.clearAndSetSemantics {}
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
            color = Color(0xFFFFD54F),
            modifier = Modifier.clearAndSetSemantics {}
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
            fontWeight = FontWeight.Bold,
            modifier = Modifier.clearAndSetSemantics {}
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
            color = Color.White,
            modifier = Modifier.clearAndSetSemantics {}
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
        text = "PERSONALIZAR DECK PRINCIPAL (${estado.idsCartasDeckPersonalizado.size} de ${PartidaYugiohLuna.MIN_CARTAS_DECK} a ${PartidaYugiohLuna.MAX_CARTAS_DECK} cartas)",
        color = Color(0xFFFFD54F),
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.semantics { heading() }
    )
    Text(
        text = "Regras oficiais Speed Duel: Deck Principal de 20 a 30 cartas, máximo 3 cópias (1 cópia para cada peça do Exodia e Espanador de Penas da Harpia). Os ${CatalogoYugiohLuna.cartasExtraDeckPadrao.size} Monstros de Fusão ficam automaticamente no Deck Adicional.",
        color = Color(0xFFCBD5E1),
        fontSize = 13.sp
    )

    Button(
        onClick = {
            estado.subTela = SubTelaYugioh.ESCOLHA_DECK
            val msg = "Deck salvo com ${estado.idsCartasDeckPersonalizado.size} cartas no Deck Principal. Pronto para iniciar o duelo!"
            estado.ultimaNarracao = msg
            audioVoz.falar(msg, interromper = true)
        },
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF15803D), contentColor = Color.White),
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
            .semantics(mergeDescendants = true) {
                contentDescription = "Concluir personalização e voltar para iniciar o duelo"
                role = Role.Button
            }
    ) {
        Text("Concluir e Voltar para Iniciar Duelo", fontSize = 16.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clearAndSetSemantics {})
    }

    CatalogoYugiohLuna.cartasDeckPrincipalCatalogo.forEach { carta ->
        val copias = estado.contarCopiasNoDeck(carta.id)
        val limite = carta.limiteCopiasNoDeck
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
                    text = "${carta.resumoCurto()} — No Deck: $copias de $limite cópia(s)",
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
                            .height(48.dp)
                            .semantics(mergeDescendants = true) {
                                contentDescription = "Adicionar 1 cópia de ${carta.nome}. Atualmente $copias de $limite permitida(s). ${carta.falarCompleta()}"
                                role = Role.Button
                            }
                    ) {
                        Text("+1 no Deck", fontWeight = FontWeight.Bold, modifier = Modifier.clearAndSetSemantics {})
                    }
                    Button(
                        onClick = { estado.removerCartaDoDeck(carta, audioVoz) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF991B1B)),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .semantics(mergeDescendants = true) {
                                contentDescription = "Remover 1 cópia de ${carta.nome}. Atualmente $copias no Deck."
                                role = Role.Button
                            }
                    ) {
                        Text("-1 do Deck", fontWeight = FontWeight.Bold, modifier = Modifier.clearAndSetSemantics {})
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
    61 to R.drawable.carta_61, 62 to R.drawable.carta_62, 63 to R.drawable.carta_63, 64 to R.drawable.carta_64,
    65 to R.drawable.carta_24, 66 to R.drawable.carta_8, 67 to R.drawable.carta_22, 68 to R.drawable.carta_17, 69 to R.drawable.carta_30,
    70 to R.drawable.carta_39, 71 to R.drawable.carta_39, 72 to R.drawable.carta_39, 73 to R.drawable.carta_39, 74 to R.drawable.carta_39,
    75 to R.drawable.carta_1, 76 to R.drawable.carta_14, 77 to R.drawable.carta_8, 78 to R.drawable.carta_10,
    79 to R.drawable.carta_17, 80 to R.drawable.carta_18, 81 to R.drawable.carta_32, 82 to R.drawable.carta_32,
    83 to R.drawable.carta_55, 84 to R.drawable.carta_5, 85 to R.drawable.carta_24,
    86 to R.drawable.carta_11, 87 to R.drawable.carta_8, 88 to R.drawable.carta_13, 89 to R.drawable.carta_3,
    90 to R.drawable.carta_3, 91 to R.drawable.carta_23, 92 to R.drawable.carta_44, 93 to R.drawable.carta_14,
    94 to R.drawable.carta_21, 95 to R.drawable.carta_1, 96 to R.drawable.carta_13, 97 to R.drawable.carta_8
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
            val textoBackOp = if (p.zonasMagiaArmadilhaOponente.isEmpty()) "Nenhuma" else p.zonasMagiaArmadilhaOponente.joinToString(", ") { it.falarStatus(false) }
            val textoBackJog = if (p.zonasMagiaArmadilhaJogador.isEmpty()) "Nenhuma" else p.zonasMagiaArmadilhaJogador.joinToString(", ") { it.falarStatus(true) }
            Text(
                text = "Campo de ${p.nomeOponente} (${p.monstrosOponente.size}/3): $textoCampoOp | Magias/Armadilhas (${p.zonasMagiaArmadilhaOponente.size}/3): $textoBackOp${p.magiaCampoOponente?.let { " | Campo: ${it.nome}" } ?: ""}",
                color = Color(0xFFFCA5A5),
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.clearAndSetSemantics {}
            )
            Text(
                text = "Seu Campo (${p.monstrosJogador.size}/3): $textoCampoJog | Magias/Armadilhas (${p.zonasMagiaArmadilhaJogador.size}/3): $textoBackJog${p.magiaCampoJogador?.let { " | Campo: ${it.nome}" } ?: ""}",
                color = Color(0xFF86EFAC),
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.clearAndSetSemantics {}
            )
            Text(
                text = "Turno ${p.turnoNumero} — ${p.faseAtual.nomeExibicao} | Deck: ${p.deckJogador.size} | Cemitério: ${p.cemiterioJogador.size} | Deck Adicional: ${p.extraDeckJogador.size}",
                color = Color(0xFFCBD5E1),
                fontSize = 13.sp,
                modifier = Modifier.clearAndSetSemantics {}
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
        val demoniosNoCem = p.cemiterioJogador.count { it.tipo == TipoCartaYugioh.MONSTRO && it.tipoMonstro == TipoMonstroYugioh.DEMONIO }
        val statusTributoTxt = when {
            carta.ehMensagemEspiritual -> " [Carta real do Tabuleiro do Destino: entra automaticamente pelo Tabuleiro]"
            carta.tipo != TipoCartaYugioh.MONSTRO -> ""
            carta.ehRitual -> " [Monstro de Ritual: ative Ritual do Lustro Negro na mão]"
            carta.codigoEfeito == "NECROFEAR" -> if (demoniosNoCem >= 3) " [Invocação-Especial pronta: $demoniosNoCem/3 Demônios no Cemitério]" else " [Exige banir 3 Demônios do Cemitério: $demoniosNoCem/3]"
            carta.codigoEfeito == "IRMAS_HARPIA" -> " [Só entra com Egoísta Elegante e Dama Harpia em campo]"
            carta.codigoEfeito == "LAVA_GOLEM" -> if (p.monstrosOponente.size >= 2) " [Pronto: tributa 2 do oponente]" else " [Exige 2 monstros do oponente: ${p.monstrosOponente.size}/2]"
            carta.ehToon -> if (p.temMundoToonAtivo(true) && (tributosExigidos == 0 || monstrosEmCampo >= tributosExigidos)) " [Invocação-Especial Toon pronta]" else " [Exige Mundo Toon ativo${if (tributosExigidos > 0) " e $tributosExigidos tributo(s)" else ""}]"
            tributosExigidos > 0 && monstrosEmCampo >= tributosExigidos -> " [Tributo pronto: $monstrosEmCampo/$tributosExigidos]"
            tributosExigidos > 0 -> " [Exige $tributosExigidos Tributos - Campo tem $monstrosEmCampo]"
            else -> ""
        }
        val exodiaTag = if (carta.id in setOf(60, 61, 62, 63, 64)) " [Exodia: ${p.contarPecasExodiaNaMao(true)}/5]" else ""
        val acaoToqueTxt = when (carta.tipo) {
            TipoCartaYugioh.MAGIA -> if (carta.ehMensagemEspiritual) "Não pode ser jogada manualmente; mantenha na mão ou Deck para o Tabuleiro do Destino puxar." else "Toque para selecionar. Ative no botão abaixo."
            TipoCartaYugioh.ARMADILHA -> "Toque para selecionar. Arme virada para baixo no botão abaixo."
            TipoCartaYugioh.MONSTRO -> when {
                carta.codigoEfeito == "NECROFEAR" -> "Toque para selecionar. Invocação-Especial banindo 3 monstros Demônio do Cemitério."
                carta.codigoEfeito == "IRMAS_HARPIA" -> "Toque para selecionar. Só pode ser Invocada Especialmente com a Magia Egoísta Elegante."
                carta.codigoEfeito == "LAVA_GOLEM" -> "Toque para selecionar. Invocação-Especial tributando 2 monstros do oponente."
                carta.ehToon -> "Toque para selecionar. Invocação-Especial Toon com Mundo Toon ativo."
                tributosExigidos > 0 -> if (monstrosEmCampo >= tributosExigidos) "Toque para selecionar. Use os botões abaixo para Sacrificar e invocar em Modo de Ataque ou Modo de Defesa."
                else "Exige $tributosExigidos Tributos. Não pode ser jogada pois você tem apenas $monstrosEmCampo monstro(s) em campo."
                else -> "Toque para selecionar. Use os botões abaixo para Invocar em Modo de Ataque ou Modo de Defesa."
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
                if (cartaSelecionada.codigoEfeito == "LAVA_GOLEM") {
                    val podeGolem = p.monstrosOponente.size >= 2 && !p.invocacaoNormalUsadaNoTurno && p.faseAtual == FaseTurnoYugioh.FASE_PRINCIPAL
                    Button(
                        onClick = { estado.invocarEspecialCartaSelecionada(emAtaque = true, audioVoz = audioVoz) },
                        enabled = podeGolem,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFB91C1C), contentColor = Color.White),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(58.dp)
                            .semantics(mergeDescendants = true) {
                                contentDescription = if (podeGolem) {
                                    "Invocação-Especial de Lava Golem: tributar 2 monstros de ${p.nomeOponente} e invocar Lava Golem no campo rival"
                                } else {
                                    "Lava Golem bloqueado: exige 2 monstros no campo de ${p.nomeOponente} e não ter feito Invocação Normal neste turno"
                                }
                                role = Role.Button
                            }
                    ) {
                        Text("Invocar Lava Golem (Tributa 2 do Oponente)", fontSize = 15.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clearAndSetSemantics {})
                    }
                } else if (cartaSelecionada.codigoEfeito == "NECROFEAR") {
                    val demoniosCem = p.cemiterioJogador.count { it.tipo == TipoCartaYugioh.MONSTRO && it.tipoMonstro == TipoMonstroYugioh.DEMONIO }
                    val podeNecro = demoniosCem >= 3 && p.monstrosJogador.size < PartidaYugiohLuna.MAX_ZONAS_MONSTRO && p.faseAtual == FaseTurnoYugioh.FASE_PRINCIPAL
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { estado.invocarEspecialCartaSelecionada(emAtaque = true, audioVoz = audioVoz) },
                            enabled = podeNecro,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7E22CE), contentColor = Color.White),
                            modifier = Modifier
                                .weight(1f)
                                .height(58.dp)
                                .semantics(mergeDescendants = true) {
                                    contentDescription = if (podeNecro) {
                                        "Invocação-Especial de Necrofear das Trevas em Posição de Ataque com 2200 ATK banindo 3 Demônios do Cemitério ($demoniosCem disponíveis)"
                                    } else {
                                        "Necrofear das Trevas bloqueada: exige banir 3 Demônios do Cemitério (você tem $demoniosCem de 3) e zona livre"
                                    }
                                    role = Role.Button
                                }
                        ) {
                            Text("Invocar Necrofear ATK ($demoniosCem/3 Dem.)", fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clearAndSetSemantics {})
                        }
                        Button(
                            onClick = { estado.invocarEspecialCartaSelecionada(emAtaque = false, audioVoz = audioVoz) },
                            enabled = podeNecro,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0369A1), contentColor = Color.White),
                            modifier = Modifier
                                .weight(1f)
                                .height(58.dp)
                                .semantics(mergeDescendants = true) {
                                    contentDescription = if (podeNecro) {
                                        "Invocação-Especial de Necrofear das Trevas em Posição de Defesa face para cima com 2800 DEF banindo 3 Demônios do Cemitério"
                                    } else {
                                        "Necrofear das Trevas em Defesa bloqueada: exige 3 Demônios no Cemitério ($demoniosCem de 3)"
                                    }
                                    role = Role.Button
                                }
                        ) {
                            Text("Invocar Necrofear DEF (2800)", fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clearAndSetSemantics {})
                        }
                    }
                } else if (cartaSelecionada.ehToon) {
                    val mundoAtivo = p.temMundoToonAtivo(doJogador = true)
                    val tribsToon = cartaSelecionada.tributosNecessarios
                    val tributaveisJog = p.monstrosJogador.count { !it.ehMensagemEspiritualMonstro }
                    val podeToon = mundoAtivo && p.faseAtual == FaseTurnoYugioh.FASE_PRINCIPAL && (
                        (tribsToon == 0 && p.monstrosJogador.size < p.limiteZonasMonstro(true)) ||
                            (tribsToon > 0 && tributaveisJog >= tribsToon)
                        )
                    Button(
                        onClick = { estado.invocarEspecialCartaSelecionada(emAtaque = true, audioVoz = audioVoz) },
                        enabled = podeToon,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDB2777), contentColor = Color.White),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(58.dp)
                            .semantics(mergeDescendants = true) {
                                contentDescription = if (podeToon) {
                                    "Invocação-Especial Toon: invocar ${cartaSelecionada.nome} em Ataque (${cartaSelecionada.atk} ATK) com Mundo Toon ativo"
                                } else {
                                    "Invocação Toon bloqueada: ${cartaSelecionada.nome} exige Mundo Toon ativo${if (tribsToon > 0) " e $tribsToon tributo(s) em campo" else " e zona livre"}"
                                }
                                role = Role.Button
                            }
                    ) {
                        Text(
                            text = if (podeToon) "Invocação-Especial Toon: ${cartaSelecionada.nome}" else "Toon Bloqueado (Exige Mundo Toon${if (tribsToon > 0) " + $tribsToon trib." else ""})",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.clearAndSetSemantics {}
                        )
                    }
                } else {
                    if (cartaSelecionada.codigoEfeito == "CYBER_DRAGON" && p.monstrosJogador.isEmpty() && p.monstrosOponente.isNotEmpty() && p.faseAtual == FaseTurnoYugioh.FASE_PRINCIPAL) {
                        Button(
                            onClick = { estado.invocarEspecialCartaSelecionada(emAtaque = true, audioVoz = audioVoz) },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0E7490), contentColor = Color.White),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .semantics(mergeDescendants = true) {
                                    contentDescription = "Invocação-Especial de Dragão Cibernético em Posição de Ataque com 2100 pontos sem tributo e sem gastar Invocação Normal"
                                    role = Role.Button
                                }
                        ) {
                            Text("Invocação-Especial: Dragão Cibernético (2100 ATK)", fontSize = 15.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clearAndSetSemantics {})
                        }
                    }

                    val tribs = cartaSelecionada.tributosNecessarios
                    if (tribs > 0) {
                        val temMonstrosSuficientes = p.monstrosJogador.size >= tribs
                        if (temMonstrosSuficientes) {
                            val sacrificadosNomes = p.monstrosJogador.sortedBy { it.atkAtual }.take(tribs).joinToString(" e ") { it.cartaBase.nome }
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
                                        text = if (cartaSelecionada.ehDeusEgipcio) "INVOCAÇÃO DIVINA (3 TRIBUTOS — APENAS EM ATAQUE):" else "INVOCAÇÃO POR TRIBUTO ($tribs TRIBUTOS):",
                                        color = Color(0xFFFCD34D),
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Text(
                                        text = "Sacrificar $sacrificadosNomes para invocar ${cartaSelecionada.nome}!",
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
                                                    contentDescription = "Invocar por Tributo: sacrificar $sacrificadosNomes para invocar ${cartaSelecionada.nome} em Posição de Ataque"
                                                    role = Role.Button
                                                }
                                        ) {
                                            Text("Sacrificar p/ ATK", fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clearAndSetSemantics {})
                                        }
                                        if (!cartaSelecionada.ehDeusEgipcio) {
                                            Button(
                                                onClick = { estado.jogarCartaSelecionada(emAtaque = false, audioVoz = audioVoz) },
                                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7)),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(58.dp)
                                                    .semantics(mergeDescendants = true) {
                                                        contentDescription = "Baixar por Tributo: sacrificar $sacrificadosNomes para baixar ${cartaSelecionada.nome} oculto em Posição de Defesa com ${cartaSelecionada.def} de Defesa"
                                                        role = Role.Button
                                                    }
                                            ) {
                                                Text("Baixar p/ DEF (${cartaSelecionada.def})", fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clearAndSetSemantics {})
                                            }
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
                                        contentDescription = "Opção de Tributo Bloqueada: ${cartaSelecionada.nome} é de Nível ${cartaSelecionada.nivel} e exige $tribs monstro(s) em campo como Tributo, mas seu campo tem apenas ${p.monstrosJogador.size}."
                                        role = Role.Button
                                        onClick(label = "Ouvir aviso de tributo") {
                                            audioVoz.falar("Opção de Tributo Bloqueada: ${cartaSelecionada.nome} exige $tribs monstros no campo como Tributo, mas você tem apenas ${p.monstrosJogador.size}.", interromper = true)
                                            true
                                        }
                                    }
                            ) {
                                Column(modifier = Modifier.padding(10.dp).clearAndSetSemantics {}) {
                                    Text("OPÇÃO DE TRIBUTO BLOQUEADA", color = Color(0xFFFCA5A5), fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                    Text("${cartaSelecionada.nome} (Nível ${cartaSelecionada.nivel}) exige $tribs monstro(s) como Tributo, mas seu campo tem apenas ${p.monstrosJogador.size}.", color = Color.White, fontSize = 13.sp)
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
                                Text("Invocar em ATK (${cartaSelecionada.atk})", fontSize = 14.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clearAndSetSemantics {})
                            }
                            Button(
                                onClick = { estado.jogarCartaSelecionada(emAtaque = false, audioVoz = audioVoz) },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0369A1)),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(58.dp)
                                    .semantics(mergeDescendants = true) {
                                        contentDescription = "Baixar ${cartaSelecionada.nome} oculto em Posição de Defesa com ${cartaSelecionada.def} pontos"
                                        role = Role.Button
                                    }
                            ) {
                                Text("Baixar em DEF (${cartaSelecionada.def})", fontSize = 14.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clearAndSetSemantics {})
                            }
                        }
                    }
                }
            }
            TipoCartaYugioh.MAGIA -> {
                val ehRemocaoBackrow = cartaSelecionada.codigoEfeito in setOf("MAGIA_MST", "MAGIA_REMOVER_ARMADILHA", "MAGIA_DESFAZER_MAGIA")
                val alvosBackrowOp = p.obterAlvosBackrowDescritivos(doJogador = false, visivelParaJogador = false)
                val alvoBackrowAtual = if (alvosBackrowOp.isNotEmpty()) {
                    alvosBackrowOp[p.indiceAlvoBackrowSelecionado.coerceIn(0, alvosBackrowOp.lastIndex)]
                } else {
                    "nenhuma magia ou armadilha do oponente"
                }
                if (ehRemocaoBackrow && alvosBackrowOp.size > 1) {
                    Button(
                        onClick = { estado.alternarAlvoBackrowOponente(audioVoz) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0E7490), contentColor = Color.White),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .semantics(mergeDescendants = true) {
                                contentDescription = "Trocar alvo de Magia ou Armadilha do oponente. Alvo atual: $alvoBackrowAtual"
                                role = Role.Button
                            }
                    ) {
                        Text("Trocar Alvo Magia/Armadilha: $alvoBackrowAtual", fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clearAndSetSemantics {})
                    }
                }
                Button(
                    onClick = { estado.jogarCartaSelecionada(emAtaque = true, audioVoz = audioVoz) },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF047857)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp)
                        .semantics(mergeDescendants = true) {
                            val alvoInfo = if (ehRemocaoBackrow) " Alvo selecionado: $alvoBackrowAtual." else ""
                            contentDescription = "Ativar Carta de Magia ${cartaSelecionada.nome}.$alvoInfo ${cartaSelecionada.descricao}"
                            role = Role.Button
                        }
                ) {
                    Text("ATIVAR MAGIA: ${cartaSelecionada.nome}", fontSize = 16.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clearAndSetSemantics {})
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
                    Text("ARMAR ARMADILHA: ${cartaSelecionada.nome}", fontSize = 16.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clearAndSetSemantics {})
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

    // Efeitos de Ignição (Fase Principal, monstro face para cima)
    val naFasePrincipal = p.faseAtual == FaseTurnoYugioh.FASE_PRINCIPAL && p.vezDoJogador
    val monstroMagoTempo = p.monstrosJogador.firstOrNull { !it.oculto && it.cartaBase.codigoEfeito == "MAGO_TEMPO" }
    if (monstroMagoTempo != null) {
        val podeUsar = naFasePrincipal && !monstroMagoTempo.usouEfeitoNesteTurno
        Button(
            onClick = { estado.usarEfeitoMagoDoTempo(audioVoz) },
            enabled = podeUsar,
            colors = ButtonDefaults.buttonColors(
                containerColor = if (podeUsar) Color(0xFF7C3AED) else Color(0xFF475569),
                contentColor = Color.White
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp)
                .semantics(mergeDescendants = true) {
                    contentDescription = if (!podeUsar) {
                        "Efeito do Mago do Tempo indisponível no momento (só na Fase Principal, 1 vez por turno)."
                    } else {
                        "Ativar Efeito do Mago do Tempo: gire a moeda. Se acertar, destrói todos os monstros do oponente; se errar, destrói seus monstros e causa metade do ATK deles de dano."
                    }
                    role = Role.Button
                }
        ) {
            Text(
                text = if (!podeUsar) "MAGO DO TEMPO (INDISPONÍVEL NESTE MOMENTO)" else "ATIVAR MOEDA DO MAGO DO TEMPO",
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.clearAndSetSemantics {}
            )
        }
    }

    val monstroRevolver = p.monstrosJogador.firstOrNull { !it.oculto && it.cartaBase.codigoEfeito == "REVOLVER_DRAGON" }
    if (monstroRevolver != null && p.monstrosOponente.isNotEmpty()) {
        val podeUsar = naFasePrincipal && !monstroRevolver.usouEfeitoNesteTurno
        Button(
            onClick = { estado.usarEfeitoDragaoRevolver(audioVoz) },
            enabled = podeUsar,
            colors = ButtonDefaults.buttonColors(containerColor = if (podeUsar) Color(0xFF9333EA) else Color(0xFF475569), contentColor = Color.White),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .semantics(mergeDescendants = true) {
                    contentDescription = "Ativar efeito do Dragão Revólver: jogue 3 moedas para tentar destruir o monstro alvo do oponente"
                    role = Role.Button
                }
        ) {
            Text("ATIVAR DRAGÃO REVÓLVER (3 MOEDAS)", fontSize = 15.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clearAndSetSemantics {})
        }
    }

    val monstroObelisco = p.monstrosJogador.firstOrNull { !it.oculto && it.cartaBase.codigoEfeito == "DEUS_OBELISCO" }
    if (monstroObelisco != null && p.monstrosJogador.size >= 3 && p.monstrosOponente.isNotEmpty()) {
        val podeUsar = naFasePrincipal && !monstroObelisco.usouEfeitoNesteTurno
        Button(
            onClick = { estado.usarEfeitoObelisco(audioVoz) },
            enabled = podeUsar,
            colors = ButtonDefaults.buttonColors(containerColor = if (podeUsar) Color(0xFF1D4ED8) else Color(0xFF475569), contentColor = Color.White),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .semantics(mergeDescendants = true) {
                    contentDescription = "Ativar efeito de Obelisco: tributar 2 outros monstros seus para destruir todos os monstros do oponente. Obelisco não poderá atacar neste turno."
                    role = Role.Button
                }
        ) {
            Text("FÚRIA DE OBELISCO (TRIBUTAR 2)", fontSize = 15.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clearAndSetSemantics {})
        }
    }

    val monstroRa = p.monstrosJogador.firstOrNull { !it.oculto && it.cartaBase.codigoEfeito == "DRAGAO_RA" }
    if (monstroRa != null && p.lpJogador > 1000 && p.monstrosOponente.isNotEmpty()) {
        Button(
            onClick = { estado.usarEfeitoRaDestruir(audioVoz) },
            enabled = naFasePrincipal,
            colors = ButtonDefaults.buttonColors(containerColor = if (naFasePrincipal) Color(0xFFB45309) else Color(0xFF475569), contentColor = Color.White),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .semantics(mergeDescendants = true) {
                    contentDescription = "Ativar efeito do Dragão Alado de Rá: pagar 1000 Pontos de Vida para destruir o monstro alvo do oponente"
                    role = Role.Button
                }
        ) {
            Text("CHAMA FÊNIX DE RÁ (PAGAR 1000 LP)", fontSize = 15.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clearAndSetSemantics {})
        }
    }

    val monstroDiabound = p.monstrosJogador.firstOrNull { !it.oculto && it.cartaBase.codigoEfeito == "DIABOUND" }
    if (monstroDiabound != null && p.monstrosOponente.any { !it.oculto && p.podeSerAlvoDeEfeito(it) }) {
        val podeUsar = naFasePrincipal && !monstroDiabound.usouEfeitoNesteTurno
        Button(
            onClick = { estado.usarEfeitoDiaboundKernel(audioVoz) },
            enabled = podeUsar,
            colors = ButtonDefaults.buttonColors(containerColor = if (podeUsar) Color(0xFF6B21A8) else Color(0xFF475569), contentColor = Color.White),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .semantics(mergeDescendants = true) {
                    contentDescription = "Ativar efeito de Diabound Kernel: reduzir o ATK do monstro alvo em ${monstroDiabound.atkAtual} até o final do turno e banir Diabound até a próxima Fase de Espera"
                    role = Role.Button
                }
        ) {
            Text("EFEITO DIABOUND KERNEL (-${monstroDiabound.atkAtual} ATK E BANIR)", fontSize = 14.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clearAndSetSemantics {})
        }
    }

    val monstroTrovao = p.monstrosJogador.firstOrNull { !it.oculto && it.cartaBase.codigoEfeito == "TROVAO_GIGANTE" }
    if (monstroTrovao != null && p.maoJogador.isNotEmpty() && p.monstrosOponente.any { !it.oculto && p.podeSerAlvoDeEfeito(it) && it.cartaBase.atk < monstroTrovao.atkAtual }) {
        val podeUsar = naFasePrincipal && !monstroTrovao.usouEfeitoNesteTurno
        Button(
            onClick = { estado.usarEfeitoTrovaoGigante(audioVoz) },
            enabled = podeUsar,
            colors = ButtonDefaults.buttonColors(containerColor = if (podeUsar) Color(0xFF0369A1) else Color(0xFF475569), contentColor = Color.White),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .semantics(mergeDescendants = true) {
                    contentDescription = "Ativar efeito de Herói Elemental Trovão Gigante: descartar 1 carta da mão para destruir 1 monstro face para cima do oponente com ATK original menor que ${monstroTrovao.atkAtual}"
                    role = Role.Button
                }
        ) {
            Text("EFEITO TROVÃO GIGANTE (DESCARTAR 1 E DESTRUIR)", fontSize = 14.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clearAndSetSemantics {})
        }
    }

    // Ativação manual oficial de Vírus Esmagador de Cartas (tributando 1 monstro Trevas com <= 1000 ATK)
    val temVirusPronto = p.zonasMagiaArmadilhaJogador.any { it.oculta && it.carta.codigoEfeito == "ARM_VIRUS_KAIBA" && it.turnoColocada < p.turnoNumero }
    val temTributoVirus = p.monstrosJogador.any { !it.ehMensagemEspiritualMonstro && it.cartaBase.ehTrevas && it.atkAtual <= 1000 }
    if (temVirusPronto && p.vezDoJogador) {
        val podeAtivarVirus = temTributoVirus && !p.temJinzoEmCampo()
        Button(
            onClick = { estado.ativarVirusEsmagadorJogador(audioVoz) },
            enabled = podeAtivarVirus,
            colors = ButtonDefaults.buttonColors(containerColor = if (podeAtivarVirus) Color(0xFF991B1B) else Color(0xFF475569), contentColor = Color.White),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .semantics(mergeDescendants = true) {
                    contentDescription = if (podeAtivarVirus) {
                        "Ativar Vírus Esmagador de Cartas: tributar 1 monstro Trevas com 1000 ou menos de ATK para destruir todos os monstros com 1500 ou mais de ATK no campo e na mão do oponente"
                    } else {
                        "Vírus Esmagador de Cartas bloqueado: exige 1 monstro de Atributo Trevas com 1000 ou menos de ATK no seu campo e nenhum Jinzo ativo"
                    }
                    role = Role.Button
                }
        ) {
            Text("ATIVAR VÍRUS ESMAGADOR DE CARTAS", fontSize = 14.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clearAndSetSemantics {})
        }
    }

    // Ativação manual de Armadilha Contínua baixada em turno anterior (ex.: Tabuleiro do Destino -> Letra F)
    val armContinuaOculta = p.zonasMagiaArmadilhaJogador.firstOrNull {
        it.oculta &&
            it.carta.tipo == TipoCartaYugioh.ARMADILHA &&
            it.carta.subtipoBackrow == SubtipoMagiaArmadilhaYugioh.CONTINUA &&
            it.turnoColocada < p.turnoNumero
    }
    if (armContinuaOculta != null && p.vezDoJogador) {
        val podeAtivar = !p.temJinzoEmCampo() &&
            !(armContinuaOculta.carta.codigoEfeito == "ARM_DESTINO_BAKURA" && p.zonasMagiaArmadilhaJogador.any { !it.oculta && it.carta.codigoEfeito == "ARM_DESTINO_BAKURA" })
        Button(
            onClick = { estado.ativarArmadilhaContinuaJogador(audioVoz) },
            enabled = podeAtivar,
            colors = ButtonDefaults.buttonColors(containerColor = if (podeAtivar) Color(0xFF7E22CE) else Color(0xFF475569), contentColor = Color.White),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .semantics(mergeDescendants = true) {
                    contentDescription = if (podeAtivar) {
                        "Ativar Armadilha Contínua ${armContinuaOculta.carta.nome} face para cima no campo"
                    } else {
                        "Não é possível ativar ${armContinuaOculta.carta.nome} no momento (Jinzo ativo ou outro Tabuleiro do Destino já aberto)"
                    }
                    role = Role.Button
                }
        ) {
            Text("ATIVAR ARMADILHA CONTÍNUA: ${armContinuaOculta.carta.nome.uppercase()}", fontSize = 14.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clearAndSetSemantics {})
        }
    }

    // Controle acessível da manutenção da Parede de Espelhos (2000 LP na Standby Phase)
    if (p.zonasMagiaArmadilhaJogador.any { !it.oculta && it.carta.codigoEfeito == "ARM_PAREDE" }) {
        Button(
            onClick = { estado.alternarManutencaoParedeEspelhos(audioVoz) },
            colors = ButtonDefaults.buttonColors(
                containerColor = if (p.manterParedeDeEspelhosJogador) Color(0xFF047857) else Color(0xFF475569),
                contentColor = Color.White
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .semantics(mergeDescendants = true) {
                    contentDescription = if (p.manterParedeDeEspelhosJogador) {
                        "Parede de Espelhos: pagar 2000 LP na próxima Fase de Espera para manter ativa. Toque duas vezes para alterar."
                    } else {
                        "Parede de Espelhos: não pagar 2000 LP e destruir na próxima Fase de Espera. Toque duas vezes para manter pagando 2000 LP."
                    }
                    role = Role.Button
                }
        ) {
            Text(
                text = if (p.manterParedeDeEspelhosJogador) "PAREDE DE ESPELHOS: MANTER (-2000 LP)" else "PAREDE DE ESPELHOS: DESTRUIR NA STANDBY",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clearAndSetSemantics {}
            )
        }
    }

    // 4. Botões de Combate e Turno
    Text(
        text = "AÇÕES DE CAMPO E TURNO (${p.faseAtual.nomeExibicao.uppercase()}):",
        color = Color(0xFFFFD54F),
        fontSize = 17.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.semantics { heading() }
    )

    val atacantesDisponiveis = p.monstrosJogador.filter { it.emAtaque && !it.jaAtacouNesteTurno && !it.bloqueadoAtacarNesteTurno }
    val proximoAtacante = p.obterProximoMonstroAtacanteJogador()
    val alvoSelecionado = p.obterAlvoAtaqueOponenteAtual()

    if (atacantesDisponiveis.size > 1 || p.monstrosOponente.size > 1) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (atacantesDisponiveis.size > 1) {
                Button(
                    onClick = { estado.alternarAtacanteJogador(audioVoz) },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0369A1), contentColor = Color.White),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .semantics(mergeDescendants = true) {
                            contentDescription = "Trocar monstro atacante. Atual: ${proximoAtacante?.cartaBase?.nome ?: "nenhum"}"
                            role = Role.Button
                        }
                ) {
                    Text("Trocar Atacante", fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clearAndSetSemantics {})
                }
            }
            if (p.monstrosOponente.size > 1) {
                Button(
                    onClick = { estado.alternarAlvoAtaqueOponente(audioVoz) },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6D28D9), contentColor = Color.White),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .semantics(mergeDescendants = true) {
                            contentDescription = "Trocar alvo do ataque. Alvo atual: ${alvoSelecionado?.falarStatus(false) ?: "nenhum"}"
                            role = Role.Button
                        }
                ) {
                    Text("Trocar Alvo (${p.indiceAlvoAtaqueSelecionado.coerceIn(0, p.monstrosOponente.lastIndex) + 1}/${p.monstrosOponente.size})", fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clearAndSetSemantics {})
                }
            }
        }
    }

    Button(
        onClick = { estado.atacarComMonstroJogador(audioVoz, ataqueDiretoToon = false) },
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFB91C1C), contentColor = Color.White),
        modifier = Modifier
            .fillMaxWidth()
            .height(58.dp)
            .semantics(mergeDescendants = true) {
                contentDescription = when {
                    p.turnoNumero == 1 -> "Atacar Bloqueado: No Turno 1 do duelo não há Fase de Batalha pelas regras oficiais de Yu-Gi-Oh."
                    proximoAtacante != null && alvoSelecionado != null -> "Atacar com ${proximoAtacante.cartaBase.nome} (${proximoAtacante.atkAtual} ATK) contra ${alvoSelecionado.falarStatus(false)}"
                    proximoAtacante != null -> "Ataque Direto com ${proximoAtacante.cartaBase.nome} (${proximoAtacante.atkAtual} ATK)"
                    p.monstrosJogador.isNotEmpty() -> "Atacar com Monstro (Nenhum monstro em Posição de Ataque disponível para atacar neste turno)"
                    else -> "Atacar com Monstro (Você ainda não tem monstro no campo)"
                }
                role = Role.Button
            }
    ) {
        val txtAtk = when {
            proximoAtacante != null && alvoSelecionado != null -> {
                val alvoNome = if (alvoSelecionado.oculto) "Monstro Oculto" else alvoSelecionado.cartaBase.nome
                "ATACAR: ${proximoAtacante.cartaBase.nome.uppercase()} -> $alvoNome"
            }
            proximoAtacante != null -> "ATAQUE DIRETO: ${proximoAtacante.cartaBase.nome.uppercase()} (${proximoAtacante.atkAtual} ATK)"
            else -> "ATACAR COM MONSTRO"
        }
        Text(txtAtk, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.clearAndSetSemantics {})
    }

    // Botão de Ataque Direto Toon oficial quando Mundo Toon está ativo e oponente tem monstro não-Toon
    val podeAtaqueDiretoToon = proximoAtacante != null &&
        p.turnoNumero > 1 &&
        proximoAtacante.cartaBase.ehToon &&
        p.temMundoToonAtivo(doJogador = true) &&
        p.monstrosOponente.isNotEmpty() &&
        p.monstrosOponente.none { !it.oculto && it.cartaBase.ehToon }
    if (podeAtaqueDiretoToon) {
        Button(
            onClick = { estado.atacarComMonstroJogador(audioVoz, ataqueDiretoToon = true) },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDB2777), contentColor = Color.White),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .semantics(mergeDescendants = true) {
                    contentDescription = "Ataque Direto Toon com ${proximoAtacante!!.cartaBase.nome} (${proximoAtacante.atkAtual} de dano direto graças a Mundo Toon)"
                    role = Role.Button
                }
        ) {
            Text("ATAQUE DIRETO TOON (${proximoAtacante!!.atkAtual} ATK)", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.clearAndSetSemantics {})
        }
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
