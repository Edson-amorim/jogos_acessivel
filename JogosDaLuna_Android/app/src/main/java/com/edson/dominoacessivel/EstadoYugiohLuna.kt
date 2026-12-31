package com.edson.dominoacessivel

import android.view.KeyEvent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

enum class SubTelaYugioh {
    ESCOLHA_DECK,
    PERSONALIZAR_CARTAS,
    BLUETOOTH_SALA,
    CARREIRA_HUB,
    LOJA_CARTAS,
    DECK_CARREIRA,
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
    var estadoCarreira by mutableStateOf<EstadoCarreiraYugioh?>(null)
    var chaveCarreira by mutableStateOf<ChaveTorneioCarreira?>(null)
    var filtroLojaTipo by mutableStateOf<TipoCartaYugioh?>(null)
    var filtroMontadorAtual by mutableStateOf(FiltroBaralhoYugioh.TODAS)
    var mostrarSubtiposMontador by mutableStateOf(false)
    var filtroDeckCarreira by mutableStateOf(FiltroBaralhoYugioh.TODAS)
    var mostrarSubtiposDeckCarreira by mutableStateOf(false)
    var filtroLojaDetalhado by mutableStateOf(FiltroBaralhoYugioh.TODAS)
    var mostrarSubtiposLoja by mutableStateOf(false)
    var usandoBaralhoProprio by mutableStateOf(false)
    var editandoBaralhoProprio by mutableStateOf(false)
    private var nomeBaralhoProprioCarregado: String? = null
    val construtorBaralhoProprio = ConstrutorBaralhoYugioh.criarVazio("Meu Baralho Próprio")
    var versao by mutableIntStateOf(0)

    val idsCartasDeckPersonalizado = mutableStateListOf<Int>().apply {
        addAll(CatalogoYugiohLuna.decksPredefinidos[0].idsCartasPadrao)
    }
    val idsCartasExtraDeckPersonalizado = mutableStateListOf<Int>().apply {
        addAll(CatalogoYugiohLuna.gerarExtraDeckParaDeck(CatalogoYugiohLuna.decksPredefinidos[0].idsCartasPadrao))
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
        val extraJog = idsCartasExtraDeckPersonalizado.map { CatalogoYugiohLuna.buscarCartaPorId(it) }
        val cartasOp = deckOpInfo.idsCartasPadrao.map { CatalogoYugiohLuna.buscarCartaPorId(it) }

        val nova = PartidaYugiohLuna(
            nomeJogador = nomeJogador,
            nomeOponente = nomeOponenteRemoto,
            nomeDeckJogador = obterNomeDeckAtualJogador(nomeJogador),
            nomeDeckOponente = deckOpInfo.nomeDeck,
            cartasIniciaisJogador = cartasJog,
            cartasIniciaisOponente = cartasOp,
            cartasExtraDeckJogador = extraJog
        )
        partidaAtual = nova
        subTela = SubTelaYugioh.ARENA_DUELO
        versao++

        val msg = "Duelo Bluetooth Conectado! $nomeJogador contra $nomeOponenteRemoto! " +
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

    fun garantirBaralhoProprioCarregado(nomeJogador: String) {
        if (nomeBaralhoProprioCarregado == nomeJogador) return
        nomeBaralhoProprioCarregado = nomeJogador
        val salvo = bancoDados?.carregarBaralhoProprioYugioh(nomeJogador)
        if (salvo != null) {
            construtorBaralhoProprio.cartasDeckPrincipal.clear()
            construtorBaralhoProprio.cartasDeckPrincipal.addAll(salvo.first)
            construtorBaralhoProprio.cartasDeckAdicional.clear()
            construtorBaralhoProprio.cartasDeckAdicional.addAll(salvo.second)
        }
    }

    fun obterNomeDeckAtualJogador(nomeJogador: String): String {
        return if (usandoBaralhoProprio) {
            "Meu Baralho Próprio de $nomeJogador"
        } else {
            CatalogoYugiohLuna.decksPredefinidos[indiceDeckJogador].nomeDeck
        }
    }

    fun selecionarBaralhoProprio(nomeJogador: String, audioVoz: GerenciadorAudioVoz) {
        garantirBaralhoProprioCarregado(nomeJogador)
        if (!construtorBaralhoProprio.estaProntoParaDuelar()) {
            abrirMontadorBaralhoProprio(nomeJogador, audioVoz, iniciarDoZero = false)
            return
        }
        usandoBaralhoProprio = true
        idsCartasDeckPersonalizado.clear()
        idsCartasDeckPersonalizado.addAll(construtorBaralhoProprio.cartasDeckPrincipal)
        idsCartasExtraDeckPersonalizado.clear()
        idsCartasExtraDeckPersonalizado.addAll(construtorBaralhoProprio.cartasDeckAdicional)
        val msg = "Selecionado ${construtorBaralhoProprio.resumirComposicao()}"
        ultimaNarracao = msg
        audioVoz.tocarConfirmar()
        audioVoz.falar(msg, interromper = true)
        versao++
    }

    fun abrirMontadorBaralhoProprio(
        nomeJogador: String,
        audioVoz: GerenciadorAudioVoz,
        iniciarDoZero: Boolean = false
    ) {
        garantirBaralhoProprioCarregado(nomeJogador)
        editandoBaralhoProprio = true
        idsCartasDeckPersonalizado.clear()
        idsCartasExtraDeckPersonalizado.clear()
        if (!iniciarDoZero && construtorBaralhoProprio.cartasDeckPrincipal.isNotEmpty()) {
            idsCartasDeckPersonalizado.addAll(construtorBaralhoProprio.cartasDeckPrincipal)
            idsCartasExtraDeckPersonalizado.addAll(construtorBaralhoProprio.cartasDeckAdicional)
        }
        filtroMontadorAtual = FiltroBaralhoYugioh.TODAS
        mostrarSubtiposMontador = false
        subTela = SubTelaYugioh.PERSONALIZAR_CARTAS
        val totalCatalogo = CatalogoYugiohLuna.todasAsCartas.size
        val msg = if (idsCartasDeckPersonalizado.isEmpty()) {
            "Montador de Baralho Próprio aberto do zero! São $totalCatalogo cartas de todos os tipos oficiais do Yu-Gi-Oh! disponíveis. Use os filtros por tipo de carta e adicione entre ${PartidaYugiohLuna.MIN_CARTAS_DECK} e ${PartidaYugiohLuna.MAX_CARTAS_DECK} cartas no Deck Principal e até ${PartidaYugiohLuna.MAX_CARTAS_EXTRA_DECK} no Deck Adicional."
        } else {
            "Montador de Baralho Próprio aberto! Seu baralho atual tem ${idsCartasDeckPersonalizado.size} cartas no Deck Principal e ${idsCartasExtraDeckPersonalizado.size} no Deck Adicional. Use os filtros por tipo para acrescentar ou ajustar cartas entre as $totalCatalogo disponíveis."
        }
        ultimaNarracao = msg
        audioVoz.tocarConfirmar()
        audioVoz.falar(msg, interromper = true)
        versao++
    }

    fun abrirPersonalizadorDeckAtual(audioVoz: GerenciadorAudioVoz) {
        editandoBaralhoProprio = false
        filtroMontadorAtual = FiltroBaralhoYugioh.TODAS
        mostrarSubtiposMontador = false
        subTela = SubTelaYugioh.PERSONALIZAR_CARTAS
        val totalCatalogo = CatalogoYugiohLuna.todasAsCartas.size
        val msg = "Personalizador de Baralho aberto com ${idsCartasDeckPersonalizado.size} cartas no Deck Principal e ${idsCartasExtraDeckPersonalizado.size} no Deck Adicional. Use os filtros por tipo de carta entre todas as $totalCatalogo cartas disponíveis."
        ultimaNarracao = msg
        audioVoz.tocarConfirmar()
        audioVoz.falar(msg, interromper = true)
        versao++
    }

    fun selecionarDeckBase(indice: Int, audioVoz: GerenciadorAudioVoz, nomeJogador: String) {
        val decks = CatalogoYugiohLuna.decksPredefinidos
        usandoBaralhoProprio = false
        indiceDeckJogador = indice.coerceIn(0, decks.lastIndex)
        idsCartasDeckPersonalizado.clear()
        idsCartasDeckPersonalizado.addAll(decks[indiceDeckJogador].idsCartasPadrao)
        idsCartasExtraDeckPersonalizado.clear()
        idsCartasExtraDeckPersonalizado.addAll(CatalogoYugiohLuna.gerarExtraDeckParaDeck(decks[indiceDeckJogador].idsCartasPadrao))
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
        return idsCartasDeckPersonalizado.count { it == idCarta } + idsCartasExtraDeckPersonalizado.count { it == idCarta }
    }

    fun adicionarCartaAoDeck(carta: CartaYugioh, audioVoz: GerenciadorAudioVoz) {
        val temp = ConstrutorBaralhoYugioh.criarComBase("Atual", idsCartasDeckPersonalizado, idsCartasExtraDeckPersonalizado)
        val res = temp.adicionarCarta(carta.id)
        if (!res.sucesso) {
            audioVoz.tocarErro()
            ultimaNarracao = res.mensagem
            audioVoz.falar(res.mensagem, interromper = true)
            return
        }
        idsCartasDeckPersonalizado.clear()
        idsCartasDeckPersonalizado.addAll(temp.cartasDeckPrincipal)
        idsCartasExtraDeckPersonalizado.clear()
        idsCartasExtraDeckPersonalizado.addAll(temp.cartasDeckAdicional)
        audioVoz.tocarConfirmar()
        ultimaNarracao = res.mensagem
        audioVoz.falar(res.mensagem, interromper = true)
        versao++
    }

    fun removerCartaDoDeck(carta: CartaYugioh, audioVoz: GerenciadorAudioVoz) {
        val temp = ConstrutorBaralhoYugioh.criarComBase("Atual", idsCartasDeckPersonalizado, idsCartasExtraDeckPersonalizado)
        val res = temp.removerCarta(carta.id)
        if (!res.sucesso) {
            audioVoz.tocarErro()
            ultimaNarracao = res.mensagem
            audioVoz.falar(res.mensagem, interromper = true)
            return
        }
        idsCartasDeckPersonalizado.clear()
        idsCartasDeckPersonalizado.addAll(temp.cartasDeckPrincipal)
        idsCartasExtraDeckPersonalizado.clear()
        idsCartasExtraDeckPersonalizado.addAll(temp.cartasDeckAdicional)
        audioVoz.tocarNavegar()
        ultimaNarracao = res.mensagem
        audioVoz.falar(res.mensagem, interromper = true)
        versao++
    }

    fun limparBaralhoNoMontador(audioVoz: GerenciadorAudioVoz) {
        idsCartasDeckPersonalizado.clear()
        idsCartasExtraDeckPersonalizado.clear()
        val msg = "Baralho esvaziado para você montar do zero! Adicione pelo menos ${PartidaYugiohLuna.MIN_CARTAS_DECK} cartas no Deck Principal (até ${PartidaYugiohLuna.MAX_CARTAS_DECK}) e até ${PartidaYugiohLuna.MAX_CARTAS_EXTRA_DECK} cartas no Deck Adicional."
        ultimaNarracao = msg
        audioVoz.tocarNavegar()
        audioVoz.falar(msg, interromper = true)
        versao++
    }

    fun concluirMontadorBaralho(nomeJogador: String, audioVoz: GerenciadorAudioVoz): Boolean {
        if (idsCartasDeckPersonalizado.size < PartidaYugiohLuna.MIN_CARTAS_DECK) {
            val faltam = PartidaYugiohLuna.MIN_CARTAS_DECK - idsCartasDeckPersonalizado.size
            val msg = "Seu Deck Principal tem ${idsCartasDeckPersonalizado.size} cartas. Adicione mais $faltam carta(s) para atingir o mínimo de ${PartidaYugiohLuna.MIN_CARTAS_DECK} cartas antes de salvar e duelar."
            audioVoz.tocarErro()
            ultimaNarracao = msg
            audioVoz.falar(msg, interromper = true)
            return false
        }
        construtorBaralhoProprio.cartasDeckPrincipal.clear()
        construtorBaralhoProprio.cartasDeckPrincipal.addAll(idsCartasDeckPersonalizado)
        construtorBaralhoProprio.cartasDeckAdicional.clear()
        construtorBaralhoProprio.cartasDeckAdicional.addAll(idsCartasExtraDeckPersonalizado)
        bancoDados?.salvarBaralhoProprioYugioh(nomeJogador, idsCartasDeckPersonalizado.toList(), idsCartasExtraDeckPersonalizado.toList())
        if (editandoBaralhoProprio) {
            usandoBaralhoProprio = true
        }
        subTela = SubTelaYugioh.ESCOLHA_DECK
        val msg = "Baralho salvo com sucesso! ${construtorBaralhoProprio.resumirComposicao()} Pronto para iniciar o duelo!"
        ultimaNarracao = msg
        audioVoz.tocarAcerto()
        audioVoz.falar(msg, interromper = true)
        versao++
        return true
    }

    fun resumirComposicaoMontador(): String {
        val temp = ConstrutorBaralhoYugioh.criarComBase(
            if (editandoBaralhoProprio) "Meu Baralho Próprio" else "Baralho em Edição",
            idsCartasDeckPersonalizado,
            idsCartasExtraDeckPersonalizado
        )
        return temp.resumirComposicao()
    }

    fun iniciarDuelo(nomeJogador: String, audioVoz: GerenciadorAudioVoz) {
        jobTurnoIa?.cancel()
        modoJogo = ModoJogoYugioh.DUELO_AVULSO
        val decks = CatalogoYugiohLuna.decksPredefinidos
        val deckJogInfo = decks[indiceDeckJogador]
        val deckOpInfo = decks[indiceDeckOponente]

        val cartasJog = idsCartasDeckPersonalizado.map { CatalogoYugiohLuna.buscarCartaPorId(it) }
        val extraJog = idsCartasExtraDeckPersonalizado.map { CatalogoYugiohLuna.buscarCartaPorId(it) }
        val ehLuna = deckOpInfo.personagem.contains("Luna", ignoreCase = true)
        val cartasOp = if (ehLuna) {
            val aprendidas = bancoDados?.obterCartasFavoritasJogador(limite = 6) ?: emptyList()
            MotorIaYugioh.gerarDeckInteligenteLuna(aprendidas)
        } else {
            deckOpInfo.idsCartasPadrao.map { CatalogoYugiohLuna.buscarCartaPorId(it) }
        }

        val nomeDeckJog = obterNomeDeckAtualJogador(nomeJogador)
        val nova = PartidaYugiohLuna(
            nomeJogador = nomeJogador,
            nomeOponente = deckOpInfo.personagem,
            nomeDeckJogador = nomeDeckJog,
            nomeDeckOponente = deckOpInfo.nomeDeck,
            cartasIniciaisJogador = cartasJog,
            cartasIniciaisOponente = cartasOp,
            cartasExtraDeckJogador = extraJog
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

        // Gera o Deck tático inteligente da Luna para a Grande Final, incorporando as táticas aprendidas do duelista
        val aprendidas = bancoDados?.obterCartasFavoritasJogador(limite = 6) ?: emptyList()
        val cartasLuna = MotorIaYugioh.gerarDeckInteligenteLuna(aprendidas)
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
        val extraJog = idsCartasExtraDeckPersonalizado.map { CatalogoYugiohLuna.buscarCartaPorId(it) }
        val cartasOp = opQuartas.idsCartasPadrao.map { CatalogoYugiohLuna.buscarCartaPorId(it) }

        val nova = PartidaYugiohLuna(
            nomeJogador = nomeJogador,
            nomeOponente = opQuartas.personagem,
            nomeDeckJogador = obterNomeDeckAtualJogador(nomeJogador),
            nomeDeckOponente = opQuartas.nomeDeck,
            cartasIniciaisJogador = cartasJog,
            cartasIniciaisOponente = cartasOp,
            cartasExtraDeckJogador = extraJog
        )
        partidaAtual = nova
        subTela = SubTelaYugioh.ARENA_DUELO
        versao++

        if (nova.checarVitoriaExodia()) {
            checarVitoriaOuDerrota(nova, audioVoz)
            return
        }

        val msg = "Bem-vindo ao Grande Torneio da Luna! São 3 fases eliminatórias: Quartas de Final, Semifinal e a Grande Final contra Luna, a Campeã Invicta! " +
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
        val extraJog = idsCartasExtraDeckPersonalizado.map { CatalogoYugiohLuna.buscarCartaPorId(it) }

        if (dadosTorneio.faseAtual == 1) {
            dadosTorneio.faseAtual = 2
            val opSemis = dadosTorneio.oponenteSemifinal ?: todosDecks[1]
            val cartasOp = opSemis.idsCartasPadrao.map { CatalogoYugiohLuna.buscarCartaPorId(it) }

            val nova = PartidaYugiohLuna(
                nomeJogador = nomeJogador,
                nomeOponente = opSemis.personagem,
                nomeDeckJogador = obterNomeDeckAtualJogador(nomeJogador),
                nomeDeckOponente = opSemis.nomeDeck,
                cartasIniciaisJogador = cartasJog,
                cartasIniciaisOponente = cartasOp,
                cartasExtraDeckJogador = extraJog
            )
            partidaAtual = nova
            subTela = SubTelaYugioh.ARENA_DUELO
            versao++

            if (nova.checarVitoriaExodia()) {
                checarVitoriaOuDerrota(nova, audioVoz)
                return
            }

            val msg = "SEMIFINAL DO TORNEIO DA LUNA! Duelista $nomeJogador contra ${opSemis.personagem} (${opSemis.nomeDeck})! " +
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
                nomeDeckJogador = obterNomeDeckAtualJogador(nomeJogador),
                nomeDeckOponente = nomeDeckLuna,
                cartasIniciaisJogador = cartasJog,
                cartasIniciaisOponente = cartasLuna,
                cartasExtraDeckJogador = extraJog
            )
            partidaAtual = nova
            subTela = SubTelaYugioh.ARENA_DUELO
            versao++

            if (nova.checarVitoriaExodia()) {
                checarVitoriaOuDerrota(nova, audioVoz)
                return
            }

            val msg = "GRANDE FINAL DO TORNEIO DA LUNA! Duelista $nomeJogador contra a Pequena LUNA! " +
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

    // ========================================================================
    // NOVA MODALIDADE INDEPENDENTE: TORNEIO CARREIRA COM LOJA DE CARTAS
    // ========================================================================

    fun garantirCarreiraCarregada(nomeJogador: String): EstadoCarreiraYugioh {
        val atual = estadoCarreira
        if (atual != null && atual.nomeJogador == nomeJogador) return atual
        val carregada = bancoDados?.carregarCarreiraYugioh(nomeJogador) ?: EstadoCarreiraYugioh.criarInicial(nomeJogador)
        estadoCarreira = carregada
        return carregada
    }

    fun abrirHubCarreira(nomeJogador: String, audioVoz: GerenciadorAudioVoz) {
        jobTurnoIa?.cancel()
        val carreira = garantirCarreiraCarregada(nomeJogador)
        subTela = SubTelaYugioh.CARREIRA_HUB
        val msg = "Torneio Carreira com Loja de Cartas! Duelista $nomeJogador, você tem ${carreira.moedas} Moedas de Duelo, ${carreira.torneiosCarreiraVencidos} título(s) da Carreira, ${carreira.deckCarreiraIds.size} cartas no Deck Carreira e ${carreira.totalCartasNaColecao()} cartas na coleção. Atenção: neste torneio você pode dar o azar de enfrentar a Luna Inteligente em qualquer rodada!"
        ultimaNarracao = msg
        audioVoz.tocarConfirmar()
        audioVoz.falar(msg, interromper = true)
        versao++
    }

    fun iniciarTorneioCarreira(nomeJogador: String, audioVoz: GerenciadorAudioVoz) {
        jobTurnoIa?.cancel()
        val carreira = garantirCarreiraCarregada(nomeJogador)
        modoJogo = ModoJogoYugioh.TORNEIO_CARREIRA
        val aprendidas = bancoDados?.obterCartasFavoritasJogador(limite = 6) ?: emptyList()
        val chave = GeradorTorneioCarreiraYugioh.gerarChave(aprendidas)
        chaveCarreira = chave

        val fase1 = chave.faseAtual()
        val cartasJog = carreira.deckCarreiraIds.map { CatalogoYugiohLuna.buscarCartaPorId(it) }
        val nova = PartidaYugiohLuna(
            nomeJogador = nomeJogador,
            nomeOponente = fase1.nomeOponente,
            nomeDeckJogador = "Deck Carreira de $nomeJogador",
            nomeDeckOponente = fase1.nomeDeckOponente,
            cartasIniciaisJogador = cartasJog,
            cartasIniciaisOponente = fase1.cartasOponente
        )
        partidaAtual = nova
        subTela = SubTelaYugioh.ARENA_DUELO
        versao++

        if (nova.checarVitoriaExodia()) {
            checarVitoriaOuDerrota(nova, audioVoz)
            return
        }

        val alertaLuna = if (fase1.ehLuna) {
            "Que azar no sorteio! Você já caiu de cara contra a LUNA com Inteligência Avançada logo nas Quartas de Final!"
        } else {
            "Seu primeiro adversário sorteado nas Quartas de Final é ${fase1.nomeOponente} (${fase1.nomeDeckOponente}). Fique atento: a Luna pode surgir nas próximas rodadas!"
        }
        val msg = "Torneio Carreira iniciado! ${fase1.nomeFaseTexto()}. $alertaLuna Turno 1, Fase Principal: Sua vez, $nomeJogador! " + obterTextoMaoAtualizada(nova)
        ultimaNarracao = msg
        audioVoz.tocarConfirmar()
        audioVoz.falar(msg, interromper = true)
    }

    fun avancarFaseTorneioCarreira(nomeJogador: String, audioVoz: GerenciadorAudioVoz) {
        jobTurnoIa?.cancel()
        val chave = chaveCarreira ?: return iniciarTorneioCarreira(nomeJogador, audioVoz)
        if (!chave.temProximaFase()) return iniciarTorneioCarreira(nomeJogador, audioVoz)

        chave.faseAtualIndex++
        val fase = chave.faseAtual()
        val carreira = garantirCarreiraCarregada(nomeJogador)
        val cartasJog = carreira.deckCarreiraIds.map { CatalogoYugiohLuna.buscarCartaPorId(it) }

        val nova = PartidaYugiohLuna(
            nomeJogador = nomeJogador,
            nomeOponente = fase.nomeOponente,
            nomeDeckJogador = "Deck Carreira de $nomeJogador",
            nomeDeckOponente = fase.nomeDeckOponente,
            cartasIniciaisJogador = cartasJog,
            cartasIniciaisOponente = fase.cartasOponente
        )
        partidaAtual = nova
        subTela = SubTelaYugioh.ARENA_DUELO
        versao++

        if (nova.checarVitoriaExodia()) {
            checarVitoriaOuDerrota(nova, audioVoz)
            return
        }

        val avisoOp = if (fase.ehLuna) {
            "Atenção! O sorteio colocou a LUNA com Inteligência Avançada no seu caminho na ${fase.nomeFaseCurto()}!"
        } else {
            "Seu adversário na ${fase.nomeFaseCurto()} é ${fase.nomeOponente} (${fase.nomeDeckOponente})!"
        }
        val msg = "Torneio Carreira — ${fase.nomeFaseTexto()}! $avisoOp Turno 1: Sua vez, $nomeJogador! " + obterTextoMaoAtualizada(nova)
        ultimaNarracao = msg
        audioVoz.tocarConfirmar()
        audioVoz.falar(msg, interromper = true)
    }

    fun comprarCartaAvulsaCarreira(idCarta: Int, nomeJogador: String, audioVoz: GerenciadorAudioVoz) {
        val carreira = garantirCarreiraCarregada(nomeJogador)
        val res = carreira.comprarCartaAvulsa(idCarta)
        if (!res.sucesso) {
            audioVoz.tocarErro()
        } else {
            bancoDados?.salvarCarreiraYugioh(carreira)
            audioVoz.tocarAcerto()
        }
        ultimaNarracao = res.mensagem
        audioVoz.falar(res.mensagem, interromper = true)
        versao++
    }

    fun comprarPacoteCarreira(pacote: TipoPacoteLojaYugioh, nomeJogador: String, audioVoz: GerenciadorAudioVoz) {
        val carreira = garantirCarreiraCarregada(nomeJogador)
        val res = carreira.comprarPacote(pacote)
        if (!res.sucesso) {
            audioVoz.tocarErro()
        } else {
            bancoDados?.salvarCarreiraYugioh(carreira)
            audioVoz.tocarAplausos()
        }
        ultimaNarracao = res.mensagem
        audioVoz.falar(res.mensagem, interromper = true)
        versao++
    }

    fun venderCartaCarreira(idCarta: Int, nomeJogador: String, audioVoz: GerenciadorAudioVoz) {
        val carreira = garantirCarreiraCarregada(nomeJogador)
        val res = carreira.venderCarta(idCarta)
        if (!res.sucesso) {
            audioVoz.tocarErro()
        } else {
            bancoDados?.salvarCarreiraYugioh(carreira)
            audioVoz.tocarConfirmar()
        }
        ultimaNarracao = res.mensagem
        audioVoz.falar(res.mensagem, interromper = true)
        versao++
    }

    fun adicionarCartaDeckCarreira(idCarta: Int, nomeJogador: String, audioVoz: GerenciadorAudioVoz) {
        val carreira = garantirCarreiraCarregada(nomeJogador)
        val res = carreira.adicionarCartaAoDeckCarreira(idCarta)
        if (!res.sucesso) {
            audioVoz.tocarErro()
        } else {
            bancoDados?.salvarCarreiraYugioh(carreira)
            audioVoz.tocarConfirmar()
        }
        ultimaNarracao = res.mensagem
        audioVoz.falar(res.mensagem, interromper = true)
        versao++
    }

    fun removerCartaDeckCarreira(idCarta: Int, nomeJogador: String, audioVoz: GerenciadorAudioVoz) {
        val carreira = garantirCarreiraCarregada(nomeJogador)
        val res = carreira.removerCartaDoDeckCarreira(idCarta)
        if (!res.sucesso) {
            audioVoz.tocarErro()
        } else {
            bancoDados?.salvarCarreiraYugioh(carreira)
            audioVoz.tocarNavegar()
        }
        ultimaNarracao = res.mensagem
        audioVoz.falar(res.mensagem, interromper = true)
        versao++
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
        val alvoParaMagia = if (carta.codigoEfeito in setOf("MAGIA_MST", "MAGIA_REMOVER_ARMADILHA", "MAGIA_DESFAZER_MAGIA", "MAGIA_CICLONE_COSMICO")) {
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
        val elegiveis = p.monstrosJogador.filter { !it.ehMensagemEspiritualMonstro && it.emAtaque && !it.jaAtacouNesteTurno && !it.bloqueadoAtacarNesteTurno }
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
        val atacaveis = p.monstrosOponente.filter { !it.ehMensagemEspiritualMonstro }
        if (atacaveis.size <= 1) return
        p.indiceAlvoAtaqueSelecionado = (p.indiceAlvoAtaqueSelecionado + 1) % atacaveis.size
        val alvo = atacaveis[p.indiceAlvoAtaqueSelecionado]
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

    fun executarSincroJogador(cartaSincro: CartaYugioh, audioVoz: GerenciadorAudioVoz) {
        val p = partidaAtual ?: return
        val res = p.executarInvocacaoSincro(paraJogador = true, cartaSincro = cartaSincro, emAtaque = true)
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

    fun executarXyzJogador(cartaXyz: CartaYugioh, audioVoz: GerenciadorAudioVoz) {
        val p = partidaAtual ?: return
        val res = p.executarInvocacaoXyz(paraJogador = true, cartaXyz = cartaXyz, emAtaque = true)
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

    fun usarEfeitoUniaoMechJogador(audioVoz: GerenciadorAudioVoz) {
        val p = partidaAtual ?: return
        val res = p.usarEfeitoUniaoMech(paraJogador = true)
        if (!res.sucesso) {
            audioVoz.tocarErro()
            ultimaNarracao = res.mensagem
            audioVoz.falar(res.mensagem, interromper = true)
            return
        }
        audioVoz.tocarAcerto()
        ultimaNarracao = res.mensagem
        audioVoz.falar(res.mensagem, interromper = true)
        versao++
    }

    fun usarEfeitoMagoCibersoJogador(audioVoz: GerenciadorAudioVoz) {
        val p = partidaAtual ?: return
        val res = p.usarEfeitoMagoCiberso(paraJogador = true, indiceAlvo = p.indiceAlvoAtaqueSelecionado)
        if (!res.sucesso) {
            audioVoz.tocarErro()
            ultimaNarracao = res.mensagem
            audioVoz.falar(res.mensagem, interromper = true)
            return
        }
        audioVoz.tocarAcerto()
        ultimaNarracao = res.mensagem
        audioVoz.falar(res.mensagem, interromper = true)
        versao++
    }

    fun usarEfeitoXyzJogador(audioVoz: GerenciadorAudioVoz) {
        val p = partidaAtual ?: return
        val res = p.usarEfeitoXyzDesassociar(paraJogador = true, indiceAlvo = p.indiceAlvoAtaqueSelecionado)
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

    fun executarLinkJogador(cartaLink: CartaYugioh, audioVoz: GerenciadorAudioVoz) {
        val p = partidaAtual ?: return
        val res = p.executarInvocacaoLink(paraJogador = true, cartaLink = cartaLink)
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

    fun ativarEscalaPenduloJogador(audioVoz: GerenciadorAudioVoz) {
        val p = partidaAtual ?: return
        if (!p.vezDoJogador || p.dueloEncerrado || p.maoJogador.isEmpty()) return
        val idx = p.indiceCartaMaoSelecionada.coerceIn(0, p.maoJogador.lastIndex)
        val res = p.ativarEscalaPendulo(paraJogador = true, indiceMao = idx)
        if (!res.sucesso) {
            audioVoz.tocarErro()
            ultimaNarracao = res.mensagem
            audioVoz.falar(res.mensagem, interromper = true)
            return
        }
        audioVoz.tocarConfirmar()
        val msg = "${res.mensagem} " + obterTextoMaoAtualizada(p)
        ultimaNarracao = msg
        audioVoz.falar(msg, interromper = true)
        versao++
    }

    fun executarInvocacaoPenduloJogador(audioVoz: GerenciadorAudioVoz) {
        val p = partidaAtual ?: return
        val res = p.executarInvocacaoPendulo(paraJogador = true)
        if (!res.sucesso) {
            audioVoz.tocarErro()
            ultimaNarracao = res.mensagem
            audioVoz.falar(res.mensagem, interromper = true)
            return
        }
        audioVoz.tocarAplausos()
        val msg = "${res.mensagem} " + obterTextoMaoAtualizada(p)
        ultimaNarracao = msg
        audioVoz.falar(msg, interromper = true)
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

                // 2. Motor Tático da IA (Luna e Torneio Carreira usam IA Inteligente completa)
                val usarIaInteligente = ehLuna || modoJogo == ModoJogoYugioh.TORNEIO_CARREIRA
                val etapasIa = MotorIaYugioh.executarTurnoCompletoIa(
                    p = p,
                    modoInteligente = usarIaInteligente
                )
                for (etapa in etapasIa) {
                    anunciarEtapaIa(etapa.mensagem, som = {
                        when {
                            etapa.somAplausos -> audioVoz.tocarAplausos()
                            etapa.somPositivo -> audioVoz.tocarVitoria()
                            etapa.somNegativo -> audioVoz.tocarDerrota()
                            etapa.somBatalha -> audioVoz.tocarBatidaDomino()
                            else -> audioVoz.tocarConfirmar()
                        }
                    })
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
                    val msg = "É CAMPEÃO DO TORNEIO DA LUNA! PARABÉNS, DUELISTA ${p.nomeJogador}! Você venceu a Grande Final contra a doce Luna! $motivo Total no banco: $vitoriasYugioh vitórias e $torneiosVencidosYugioh torneios conquistados!"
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
        } else if (modoJogo == ModoJogoYugioh.TORNEIO_CARREIRA) {
            val carreira = garantirCarreiraCarregada(p.nomeJogador)
            val chave = chaveCarreira
            val fase = chave?.faseAtual()
            val numFase = fase?.numeroFase ?: 1
            val ehLunaRodada = fase?.ehLuna ?: oponenteEhLuna
            val nomeFaseCurto = fase?.nomeFaseCurto() ?: "Fase $numFase"
            val premio = GeradorTorneioCarreiraYugioh.calcularPremioMoedas(
                fase = numFase,
                venceu = venceu,
                oponenteEhLuna = ehLunaRodada
            )
            carreira.moedas += premio

            if (venceu) {
                val tipoVitoria = if (numFase == 3) "CAMPEAO_TORNEIO_CARREIRA" else "FASE_TORNEIO_CARREIRA"
                bancoDados?.salvarVitoria("YUGIOH", p.nomeJogador, modoJogo.name, tipoVitoria, p.nomeOponente)
                bancoDados?.let {
                    vitoriasYugioh = it.obterTotalVitorias("YUGIOH", p.nomeJogador)
                    torneiosVencidosYugioh = it.obterTotalTorneiosYugioh(p.nomeJogador)
                } ?: run {
                    vitoriasYugioh++
                }

                val textoBonusLuna = if (ehLunaRodada) " incluindo o bônus extra por derrotar a Luna Inteligente" else ""
                if (numFase == 3) {
                    carreira.torneiosCarreiraVencidos++
                    bancoDados?.salvarCarreiraYugioh(carreira)
                    audioVoz.tocarCampeao()
                    audioVoz.tocarAplausos()
                    val msg = "Campeão do Torneio Carreira! Parabéns, Duelista ${p.nomeJogador}! Você venceu ${p.nomeOponente} na Grande Final! $motivo Você ganhou $premio Moedas de Duelo$textoBonusLuna e agora tem ${carreira.moedas} Moedas de Duelo e ${carreira.torneiosCarreiraVencidos} título(s) na Carreira. Visite a Loja de Cartas para fortalecer ainda mais o seu Deck!"
                    ultimaNarracao = msg
                    audioVoz.falar(msg, interromper = true)
                    if (ehLunaRodada) {
                        audioVoz.falarComoLuna("Uau, ${p.nomeJogador}! Você venceu até a minha estratégia especial na Grande Final! Parabéns campeão!", interromper = false)
                    }
                } else {
                    bancoDados?.salvarCarreiraYugioh(carreira)
                    audioVoz.tocarConfirmar()
                    val proxFaseNome = if (numFase == 1) "a Semifinal" else "a Grande Final"
                    val msg = "Vitória na $nomeFaseCurto do Torneio Carreira! Você derrotou ${p.nomeOponente}. $motivo Você ganhou $premio Moedas de Duelo$textoBonusLuna! Saldo atual: ${carreira.moedas} Moedas de Duelo. Você avançou para $proxFaseNome!"
                    ultimaNarracao = msg
                    audioVoz.falar(msg, interromper = true)
                    if (ehLunaRodada) {
                        audioVoz.falarComoLuna("Nossa, você conseguiu me vencer na $nomeFaseCurto! Jogou super bem!", interromper = false)
                    }
                }
            } else {
                bancoDados?.salvarCarreiraYugioh(carreira)
                audioVoz.tocarDerrota()
                val msg = "Eliminado do Torneio Carreira na $nomeFaseCurto contra ${p.nomeOponente}. $motivo Você recebeu $premio Moedas de Duelo de participação! Saldo atual: ${carreira.moedas} Moedas de Duelo. Passe na Loja de Cartas para comprar reforços e tentar novamente!"
                ultimaNarracao = msg
                audioVoz.falar(msg, interromper = true)
                if (ehLunaRodada) {
                    audioVoz.falarComoLuna("Ebaaa! Eu dei sorte no sorteio e consegui vencer! Compra cartas novas na loja e vem jogar comigo de novo!", interromper = false)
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
                    KeyEvent.KEYCODE_EQUALS -> { abrirMontadorBaralhoProprio(nomeJogador, audioVoz, iniciarDoZero = false); return true }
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
            SubTelaYugioh.CARREIRA_HUB -> {
                if (keyCode == KeyEvent.KEYCODE_ESCAPE || keyCode == KeyEvent.KEYCODE_BACK) {
                    subTela = SubTelaYugioh.ESCOLHA_DECK
                    audioVoz.falar("Voltando para o menu principal do Yu-Gi-Oh!.", interromper = true)
                    return true
                }
            }
            SubTelaYugioh.LOJA_CARTAS, SubTelaYugioh.DECK_CARREIRA -> {
                if (keyCode == KeyEvent.KEYCODE_ESCAPE || keyCode == KeyEvent.KEYCODE_BACK) {
                    subTela = SubTelaYugioh.CARREIRA_HUB
                    audioVoz.falar("Voltando para o painel do Torneio Carreira.", interromper = true)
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
                        if (modoJogo == ModoJogoYugioh.TORNEIO_CARREIRA) {
                            subTela = SubTelaYugioh.CARREIRA_HUB
                            audioVoz.falar("Saindo da arena e voltando para o painel do Torneio Carreira.", interromper = true)
                        } else {
                            subTela = SubTelaYugioh.ESCOLHA_DECK
                            audioVoz.falar("Saindo da arena e voltando para a seleção de Decks.", interromper = true)
                        }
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
                        } else if (modoJogo == ModoJogoYugioh.TORNEIO_CARREIRA) {
                            val p = partidaAtual
                            val venceu = p?.vencedorDuelo == nomeJogador
                            if (venceu && chaveCarreira?.temProximaFase() == true) {
                                avancarFaseTorneioCarreira(nomeJogador, audioVoz)
                            } else {
                                iniciarTorneioCarreira(nomeJogador, audioVoz)
                            }
                        } else {
                            iniciarDuelo(nomeJogador, audioVoz)
                        }
                        return true
                    }
                    KeyEvent.KEYCODE_N, KeyEvent.KEYCODE_ESCAPE -> {
                        if (modoJogo == ModoJogoYugioh.TORNEIO_CARREIRA) {
                            subTela = SubTelaYugioh.CARREIRA_HUB
                            audioVoz.falar("Voltando para o painel do Torneio Carreira.", interromper = true)
                        } else {
                            subTela = SubTelaYugioh.ESCOLHA_DECK
                            audioVoz.falar("Voltando para a escolha de Deck.", interromper = true)
                        }
                        return true
                    }
                }
            }
        }
        return false
    }
}

