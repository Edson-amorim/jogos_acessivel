package com.edson.dominoacessivel

import androidx.compose.foundation.layout.fillMaxWidth
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

import android.os.Bundle
import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.lifecycle.lifecycleScope
import com.edson.dominoacessivel.academiapython.motor.MotorJogoPython
import kotlinx.coroutines.Job

enum class TelaJogo {
    INFORMAR_NOME,
    SELECAO_JOGO,
    MENU_PRINCIPAL,
    ESCOLHA_PARCEIRO,
    AJUDA,
    PARTIDA,
    FIM_PARTIDA,
    PARTIDA_TRUCO,
    FIM_PARTIDA_TRUCO,
    ACADEMIA_PYTHON,
    YUGIOH_LUNA,
    BLUETOOTH_SALA,
    GUERRA_CRIME,
    FAZENDA_GADO
}

data class OpcaoMenu(val id: Int, val titulo: String, val fala: String)

class MainActivity : ComponentActivity() {

    internal lateinit var audioVoz: GerenciadorAudioVoz
    internal lateinit var gerenciadorBt: GerenciadorBluetoothDuelo
    internal lateinit var motorJogoPython: MotorJogoPython
    internal val estadoAcademiaPython = EstadoAcademiaPython()
    internal val estadoYugiohLuna = EstadoYugiohLuna()
    internal val estadoGuerraCrime = EstadoGuerraCrime()
    internal val estadoFazendaGado = EstadoFazendaGado()
    internal val motorLuna = MotorLunaBayesMonteCarlo()
    internal val redeNeuralTruco = RedeNeuralTrucoLuna()

    internal var telaAtual by mutableStateOf(TelaJogo.SELECAO_JOGO)
    internal var telaRetornoAposNome by mutableStateOf(TelaJogo.SELECAO_JOGO)
    internal var indiceSelecaoJogo by mutableIntStateOf(0)
    internal var indiceMenu by mutableIntStateOf(0)
    internal var indiceParceiro by mutableIntStateOf(0)

    internal var modoSelecionado by mutableIntStateOf(1)
    internal var nomeUsuario by mutableStateOf("Edson")
    internal var rascunhoNome by mutableStateOf("")
    internal var parceiroSelecionado by mutableStateOf<String?>(null)
    internal var vitoriasJogador by mutableIntStateOf(0)
    internal var vitoriasTrucoJogador by mutableIntStateOf(0)
    internal var vitoriasFazendaJogador by mutableIntStateOf(0)
    internal val nivelAtual = 4
    internal val historicoAdversarios = mutableListOf<String>()

    internal var jogoAtual by mutableStateOf<JogoDomino?>(null)
    internal var partidaTrucoAtual by mutableStateOf<PartidaTruco?>(null)
    internal var versaoEstado by mutableIntStateOf(0)
    internal var aguardandoJogadaUsuario by mutableStateOf(false)
    internal var aguardandoJogadaTrucoUsuario by mutableStateOf(false)
    internal var pedraPendenteEscolhaLado by mutableStateOf<Pedra?>(null)
    internal var ultimaMensagemJuiz by mutableStateOf("Bem-vindo aos Jogos da Luna!")
    internal val historicoMensagens = mutableStateListOf<String>()
    internal var textoResultadoPartida by mutableStateOf("")

    internal var jobPartida: Job? = null

    internal val opcoesSelecaoJogo = listOf(
        OpcaoMenu(
            1,
            "1 - Dominó Acessível (Individual, Duplas e Desafio Luna)",
            "Opção 1: Jogar Dominó Acessível, com modos Individual, Duplas e Desafio contra Luna"
        ),
        OpcaoMenu(
            2,
            "2 - Truco Paulista contra Luna (Rede Neural e Monte Carlo)",
            "Opção 2: Jogar Truco Paulista contra a Rede Neural da Luna"
        ),
        OpcaoMenu(
            3,
            "3 - Academia Python da Luna (Aprenda Programação com Áudio)",
            "Opção 3: Academia Python da Luna. Aprenda programação com 8 módulos, desafios, códigos e jogo da forca com voz"
        ),
        OpcaoMenu(
            4,
            "4 - Yu-Gi-Oh! Duelo Acessível (Escolha de Decks vs Luna)",
            "Opção 4: Jogar Yu-Gi-Oh! Duelo Acessível. Escolha seu Deck de Yugi, Kaiba, Joey ou Luna e duele na arena"
        ),
        OpcaoMenu(
            10,
            "5 - Guerra Estratégica: Rei do Crime (Conquista, Armas e Bluetooth)",
            "Opção 5: Jogar Guerra Estratégica: Rei do Crime. Comece com 10 soldados, 1 helicóptero, 1 tanque e armas. Conquiste cidades para ser o Rei do Crime!"
        ),
        OpcaoMenu(
            11,
            "6 - Fazenda Gado de Corte Acessível (Rebanho, Pasto e Bluetooth)",
            "Opção 6: Simulador de Fazenda de Gado de Corte Acessível. Crie gado Nelore, Angus e Cruzamento F1, gerencie pastagens, vacinação, confinamento, venda por arroba e jogue via Bluetooth!"
        ),
        OpcaoMenu(
            5,
            "7 - Informar / Alterar Nome do Jogador",
            "Opção 7: Informar ou alterar o nome do jogador"
        ),
        OpcaoMenu(
            6,
            "8 - Ajuda e Comandos (Todos os Jogos)",
            "Opção 8: Ajuda e instruções de uso dos jogos"
        ),
        OpcaoMenu(
            8,
            "9 - Jogar via Bluetooth (Dominó, Truco, Python, Yu-Gi-Oh, Guerra e Fazenda)",
            "Opção 9: Duelo via Bluetooth entre 2 celulares pareados. Escolha Dominó, Truco, Python, Yu-Gi-Oh, Guerra do Crime ou Fazenda Gado de Corte!"
        ),
        OpcaoMenu(
            7,
            "0 - Sair do Aplicativo",
            "Opção 0: Sair do aplicativo"
        )
    )

    internal val opcoesMenuPrincipal = listOf(
        OpcaoMenu(1, "1 - Modo Individual vs Argentina (1 vs 1)", "Opção 1: Jogar Modo Individual versus Argentina, 1 contra 1"),
        OpcaoMenu(2, "2 - Modo Duplas com Seleção Brasileira (2 vs 2)", "Opção 2: Jogar Modo Duplas, 2 contra 2"),
        OpcaoMenu(3, "3 - Desafio com Luna (IA Bayes e Monte Carlo)", "Opção 3: Jogar Modo Desafio com Luna, Inteligência Bayesiana e Monte Carlo"),
        OpcaoMenu(7, "4 - Duelo de Dominó via Bluetooth (2 Celulares)", "Opção 4: Jogar Dominó via Bluetooth contra um amigo em outro celular"),
        OpcaoMenu(5, "5 - Ajuda e Comandos", "Opção 5: Ajuda e instruções de uso"),
        OpcaoMenu(6, "6 - Voltar à Escolha de Jogo (Dominó / Truco)", "Opção 6: Voltar ao menu de escolha de jogo"),
        OpcaoMenu(4, "7 - Sair do Jogo", "Opção 7: Sair do jogo")
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val prefs = getSharedPreferences("jogos_da_luna_prefs", MODE_PRIVATE)
        val nomeSalvo = prefs.getString("nome_jogador", null)
        if (!nomeSalvo.isNullOrBlank()) {
            nomeUsuario = nomeSalvo
            rascunhoNome = nomeSalvo
            telaAtual = TelaJogo.SELECAO_JOGO
        } else {
            nomeUsuario = "Edson"
            rascunhoNome = ""
            telaAtual = TelaJogo.INFORMAR_NOME
        }

        motorJogoPython = MotorJogoPython(this)
        gerenciadorBt = GerenciadorBluetoothDuelo(this).apply {
            aoReceberComando = { cmd -> processarComandoBluetoothUniversal(cmd) }
        }

        val banco = BancoDadosJogosLuna.obterInstancia(this)
        estadoYugiohLuna.bancoDados = banco
        estadoYugiohLuna.vitoriasYugioh = banco.obterTotalVitorias("YUGIOH", nomeUsuario)
        estadoYugiohLuna.torneiosVencidosYugioh = banco.obterTotalTorneiosYugioh(nomeUsuario)
        vitoriasJogador = banco.obterTotalVitorias("DOMINO", nomeUsuario)
        vitoriasTrucoJogador = banco.obterTotalVitorias("TRUCO", nomeUsuario)
        vitoriasFazendaJogador = banco.obterTotalVitorias("FAZENDA_GADO", nomeUsuario)
        audioVoz = GerenciadorAudioVoz(this) {
            if (telaAtual == TelaJogo.INFORMAR_NOME) {
                audioVoz.falar(
                    "Bem-vindo aos Jogos da Luna! Informe o seu nome de jogador na caixa de texto e toque em Confirmar Nome para começar.",
                    interromper = true
                )
            } else {
                anunciarSelecaoJogo()
            }
        }

        setContent {
            MaterialTheme {
                val tituloPainelAtual = when (telaAtual) {
                    TelaJogo.INFORMAR_NOME -> "Informar Nome do Jogador"
                    TelaJogo.SELECAO_JOGO -> "Seleção de Jogos da Luna"
                    TelaJogo.MENU_PRINCIPAL -> "Dominó Acessível - Menu Principal"
                    TelaJogo.ESCOLHA_PARCEIRO -> "Dominó Acessível - Escolha de Parceiro"
                    TelaJogo.AJUDA -> "Ajuda e Comandos Acessíveis"
                    TelaJogo.PARTIDA -> "Partida de Dominó Acessível"
                    TelaJogo.FIM_PARTIDA -> "Resultado da Partida de Dominó"
                    TelaJogo.PARTIDA_TRUCO -> "Partida de Truco Paulista"
                    TelaJogo.FIM_PARTIDA_TRUCO -> "Resultado da Partida de Truco"
                    TelaJogo.ACADEMIA_PYTHON -> "Academia Python da Luna"
                    TelaJogo.YUGIOH_LUNA -> "Yu-Gi-Oh! Duelo Acessível"
                    TelaJogo.BLUETOOTH_SALA -> "Sala Multijogador Bluetooth"
                    TelaJogo.GUERRA_CRIME -> "Guerra Estratégica: Rei do Crime"
                    TelaJogo.FAZENDA_GADO -> "Fazenda de Gado de Corte Acessível"
                }

                Surface(
                    modifier = Modifier
                        .fillMaxSize()
                        .semantics { paneTitle = tituloPainelAtual },
                    color = CorFundoMesa
                ) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        BarraAnuncioLiveRegion(audioVoz = audioVoz)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                        ) {
                            val tick = versaoEstado
                            if (tick >= 0) {
                                when (telaAtual) {
                                    TelaJogo.INFORMAR_NOME -> TelaInformarNome()
                                    TelaJogo.SELECAO_JOGO -> TelaSelecaoJogo()
                                    TelaJogo.MENU_PRINCIPAL -> TelaMenuPrincipal()
                                    TelaJogo.ESCOLHA_PARCEIRO -> TelaEscolhaParceiro()
                                    TelaJogo.AJUDA -> TelaAjuda()
                                    TelaJogo.PARTIDA -> TelaPartida()
                                    TelaJogo.FIM_PARTIDA -> TelaFimPartida()
                                    TelaJogo.PARTIDA_TRUCO -> TelaPartidaTruco()
                                    TelaJogo.FIM_PARTIDA_TRUCO -> TelaFimPartidaTruco()
                                    TelaJogo.ACADEMIA_PYTHON -> TelaAcademiaPython(
                                        estado = estadoAcademiaPython,
                                        motorJogo = motorJogoPython,
                                        audioVoz = audioVoz,
                                        nomeJogador = nomeUsuario,
                                        aoVoltarParaJogosDaLuna = {
                                            telaAtual = TelaJogo.SELECAO_JOGO
                                            anunciarSelecaoJogo()
                                        }
                                    )
                                    TelaJogo.YUGIOH_LUNA -> TelaYugiohLuna(
                                        estado = estadoYugiohLuna,
                                        nomeJogador = nomeUsuario,
                                        audioVoz = audioVoz,
                                        scope = lifecycleScope,
                                        aoAbrirTelaNome = {
                                            abrirTelaInformarNome(TelaJogo.YUGIOH_LUNA)
                                        },
                                        aoVoltarParaJogosDaLuna = {
                                            estadoYugiohLuna.jobTurnoIa?.cancel()
                                            telaAtual = TelaJogo.SELECAO_JOGO
                                            anunciarSelecaoJogo()
                                        }
                                    )
                                    TelaJogo.BLUETOOTH_SALA -> TelaBluetoothUniversal(
                                        gerenciadorBt = gerenciadorBt,
                                        nomeJogador = nomeUsuario,
                                        audioVoz = audioVoz,
                                        aoIniciarJogoBluetooth = { jogo ->
                                            iniciarJogoPorBluetooth(jogo)
                                        },
                                        aoVoltar = {
                                            telaAtual = TelaJogo.SELECAO_JOGO
                                            anunciarSelecaoJogo()
                                        }
                                    )
                                    TelaJogo.GUERRA_CRIME -> TelaGuerraCrime(
                                        estadoGuerra = estadoGuerraCrime,
                                        audioVoz = audioVoz,
                                        gerenciadorBt = gerenciadorBt,
                                        nomeJogador = nomeUsuario,
                                        aoVoltarMenu = {
                                            gerenciadorBt.aoReceberComando = { cmd -> processarComandoBluetoothUniversal(cmd) }
                                            telaAtual = TelaJogo.SELECAO_JOGO
                                            anunciarSelecaoJogo()
                                        }
                                    )
                                    TelaJogo.FAZENDA_GADO -> TelaFazendaGado(
                                        estadoFazenda = estadoFazendaGado,
                                        audioVoz = audioVoz,
                                        gerenciadorBt = gerenciadorBt,
                                        nomeJogador = nomeUsuario,
                                        aoAbrirSalaBluetooth = {
                                            gerenciadorBt.aoReceberComando = { cmd -> processarComandoBluetoothUniversal(cmd) }
                                            abrirTelaBluetoothUniversal(JogoBluetooth.FAZENDA_GADO)
                                        },
                                        aoRegistrarVitoria = { modo ->
                                            val bancoAtual = BancoDadosJogosLuna.obterInstancia(this@MainActivity)
                                            bancoAtual.salvarVitoria(
                                                jogo = "FAZENDA_GADO",
                                                nomeJogador = nomeUsuario,
                                                modoJogo = modo,
                                                tipoVitoria = "PECUARISTA_CAMPEAO",
                                                oponente = estadoFazendaGado.nomeAmigoBt ?: "MERCADO"
                                            )
                                            vitoriasFazendaJogador = bancoAtual.obterTotalVitorias("FAZENDA_GADO", nomeUsuario)
                                        },
                                        aoVoltarMenu = {
                                            gerenciadorBt.aoReceberComando = { cmd -> processarComandoBluetoothUniversal(cmd) }
                                            telaAtual = TelaJogo.SELECAO_JOGO
                                            anunciarSelecaoJogo()
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }


    internal fun abrirTelaInformarNome(retorno: TelaJogo) {
        telaRetornoAposNome = retorno
        rascunhoNome = nomeUsuario
        telaAtual = TelaJogo.INFORMAR_NOME
        audioVoz.tocarNavegar()
        audioVoz.falar(
            "Informar nome do jogador. Nome atual: $nomeUsuario. Digite o seu nome na caixa de texto e toque em Confirmar Nome.",
            interromper = true
        )
    }

    internal fun salvarNomeJogador(novoNome: String) {
        val limpo = novoNome.trim().ifEmpty { "Edson" }
        nomeUsuario = limpo
        rascunhoNome = limpo
        getSharedPreferences("jogos_da_luna_prefs", MODE_PRIVATE)
            .edit()
            .putString("nome_jogador", limpo)
            .apply()

        val banco = BancoDadosJogosLuna.obterInstancia(this)
        estadoYugiohLuna.vitoriasYugioh = banco.obterTotalVitorias("YUGIOH", limpo)
        estadoYugiohLuna.torneiosVencidosYugioh = banco.obterTotalTorneiosYugioh(limpo)
        vitoriasJogador = banco.obterTotalVitorias("DOMINO", limpo)
        vitoriasTrucoJogador = banco.obterTotalVitorias("TRUCO", limpo)
        vitoriasFazendaJogador = banco.obterTotalVitorias("FAZENDA_GADO", limpo)
        audioVoz.tocarConfirmar()
        telaAtual = telaRetornoAposNome
        if (telaAtual == TelaJogo.YUGIOH_LUNA) {
            val msg = "Nome do Duelista confirmado: $nomeUsuario! Escolha seu Deck para iniciar o duelo."
            estadoYugiohLuna.ultimaNarracao = msg
            audioVoz.falar(msg, interromper = true)
        } else {
            audioVoz.falar(
                "Olá, $nomeUsuario! Nome confirmado nos Jogos da Luna. Escolha o jogo: Dominó, Truco Paulista, Academia Python ou Yu-Gi-Oh! Duelo Acessível.",
                interromper = true
            )
        }
    }

    override fun onDestroy() {
        jobPartida?.cancel()
        estadoYugiohLuna.jobTurnoIa?.cancel()
        audioVoz.liberar()
        super.onDestroy()
    }

    internal fun registrarMensagem(msg: String) {
        ultimaMensagemJuiz = msg
        historicoMensagens.add(0, msg)
        if (historicoMensagens.size > 6) {
            historicoMensagens.removeAt(historicoMensagens.lastIndex)
        }
        versaoEstado++
    }

    internal suspend fun anunciarPausado(
        textoVisual: String,
        textoFalado: String = textoVisual,
        interromper: Boolean = false,
        pausaFixaMs: Long? = null
    ) {
        registrarMensagem(textoVisual)
        audioVoz.falar(textoFalado, interromper = interromper)
        val espera = pausaFixaMs ?: audioVoz.duracaoEstimadaMs(textoFalado)
        delay(espera)
    }

    internal fun anunciarImediato(textoVisual: String, textoFalado: String = textoVisual, interromper: Boolean = true) {
        registrarMensagem(textoVisual)
        audioVoz.falar(textoFalado, interromper = interromper)
    }

    internal fun anunciarSelecaoJogo() {
        val op = opcoesSelecaoJogo[indiceSelecaoJogo]
        audioVoz.falar(
            "Jogos da Luna. Jogador: $nomeUsuario. Escolha o jogo: Dominó, Truco Paulista, Academia Python, Yu-Gi-Oh!, Guerra Estratégica ou Fazenda Gado de Corte Acessível. ${op.fala}",
            interromper = true
        )
    }

    internal fun navegarSelecaoJogoAnterior() {
        indiceSelecaoJogo = (indiceSelecaoJogo - 1 + opcoesSelecaoJogo.size) % opcoesSelecaoJogo.size
        audioVoz.tocarNavegar()
        audioVoz.falar(opcoesSelecaoJogo[indiceSelecaoJogo].fala, interromper = true)
    }

    internal fun navegarSelecaoJogoProximo() {
        indiceSelecaoJogo = (indiceSelecaoJogo + 1) % opcoesSelecaoJogo.size
        audioVoz.tocarNavegar()
        audioVoz.falar(opcoesSelecaoJogo[indiceSelecaoJogo].fala, interromper = true)
    }

    internal fun confirmarSelecaoJogo(idOpcao: Int = opcoesSelecaoJogo[indiceSelecaoJogo].id) {
        when (idOpcao) {
            1 -> {
                indiceMenu = 0
                telaAtual = TelaJogo.MENU_PRINCIPAL
                anunciarMenuPrincipal()
            }
            2 -> {
                iniciarNovaPartidaTruco()
            }
            3 -> {
                telaAtual = TelaJogo.ACADEMIA_PYTHON
                estadoAcademiaPython.telaAtual = SubTelaAcademia.MENU_PRINCIPAL
                estadoAcademiaPython.anunciarMenuPrincipal(audioVoz, motorJogoPython)
            }
            4 -> {
                telaAtual = TelaJogo.YUGIOH_LUNA
                estadoYugiohLuna.subTela = SubTelaYugioh.ESCOLHA_DECK
                val deckSel = CatalogoYugiohLuna.decksPredefinidos[estadoYugiohLuna.indiceDeckJogador]
                val msg = "Yu-Gi-Oh! Duelo Acessível da Luna! Bem-vindo, Duelista $nomeUsuario! Deck atual selecionado: ${deckSel.nomeDeck}. Toque em um dos 9 Decks lendários para escolher ou em Iniciar Duelo Agora."
                estadoYugiohLuna.ultimaNarracao = msg
                audioVoz.falar(msg, interromper = true)
            }
            5 -> {
                abrirTelaInformarNome(TelaJogo.SELECAO_JOGO)
            }
            6 -> {
                telaAtual = TelaJogo.AJUDA
                audioVoz.falar(
                    "Ajuda dos Jogos da Luna para $nomeUsuario. Opção 1: Dominó Acessível. " +
                        "Opção 2: Truco Paulista contra a Rede Neural da Luna. " +
                        "Opção 3: Academia Python da Luna. " +
                        "Opção 4: Yu-Gi-Oh! Duelo Acessível, com escolha de 9 Decks clássicos da franquia, personalização de cartas, opção de tributo acessível e cartas jogadas com um toque.",
                    interromper = true
                )
            }
            7 -> {
                audioVoz.falar("Saindo do aplicativo.", interromper = true)
                finish()
            }
            8 -> {
                abrirTelaBluetoothUniversal()
            }
            10 -> {
                telaAtual = TelaJogo.GUERRA_CRIME
                audioVoz.tocarHelicoptero()
                audioVoz.falar(
                    "Guerra Estratégica: Rei do Crime! Bem-vindo, Comandante $nomeUsuario. Você começa no Quartel-General com 10 soldados, 1 helicóptero, 1 tanque e armas. Conquiste as cidades para ser o Rei do Crime!",
                    interromper = true
                )
            }
            11 -> {
                telaAtual = TelaJogo.FAZENDA_GADO
                audioVoz.tocarMugidoGado()
                audioVoz.falar(
                    estadoFazendaGado.gerarResumoAcessivel(nomeUsuario),
                    interromper = true
                )
            }
        }
    }

    fun abrirTelaBluetoothUniversal(jogo: JogoBluetooth = JogoBluetooth.DOMINO) {
        gerenciadorBt.jogoSelecionado = jogo
        gerenciadorBt.atualizarDispositivosPareados()
        telaAtual = TelaJogo.BLUETOOTH_SALA
        val msg = "Sala de Duelos via Bluetooth! Jogo selecionado: ${jogo.titulo}. Crie uma sala ou conecte a um celular pareado."
        audioVoz.falar(msg, interromper = true)
    }

    internal fun iniciarJogoPorBluetooth(jogo: JogoBluetooth) {
        when (jogo) {
            JogoBluetooth.DOMINO -> {
                modoSelecionado = 4
                val amigo = gerenciadorBt.nomeDispositivoConectado ?: "Amigo Bluetooth"
                parceiroSelecionado = amigo
                if (gerenciadorBt.souHost) {
                    val novoJogo = JogoDomino(
                        modo = 4,
                        nomeJogador = nomeUsuario,
                        nomeParceiro = amigo
                    )
                    jogoAtual = novoJogo
                    telaAtual = TelaJogo.PARTIDA
                    audioVoz.tocarEmbaralharDomino()
                    val pedrasCliente = novoJogo.maos[1]?.joinToString(";") { "${it.a},${it.b}" } ?: ""
                    val pIni = novoJogo.pedraInicial
                    val pIniStr = if (pIni != null) "${pIni.a},${pIni.b}" else "-1,-1"
                    gerenciadorBt.enviarComando("DOM_START:${novoJogo.jogadorAtual}:$pIniStr:$nomeUsuario:$pedrasCliente")
                    jobPartida = lifecycleScope.launch {
                        anunciarPausado("Duelo de Dominó via Bluetooth iniciado contra $amigo!", interromper = true)
                        continuarLoopPartida()
                    }
                } else {
                    audioVoz.tocarEmbaralharDomino()
                    audioVoz.falar("Aguardando o celular do amigo iniciar as pedras do dominó...", interromper = true)
                }
            }
            JogoBluetooth.TRUCO -> {
                val amigo = gerenciadorBt.nomeDispositivoConectado ?: "Amigo Bluetooth"
                if (gerenciadorBt.souHost) {
                    val novaPartida = PartidaTruco(nomeJogador = nomeUsuario, nomeAdversario = amigo)
                    novaPartida.iniciarNovaMao()
                    partidaTrucoAtual = novaPartida
                    telaAtual = TelaJogo.PARTIDA_TRUCO
                    versaoEstado++
                    val maosAmigo = novaPartida.maoLuna.joinToString(";") { "${it.valor},${it.naipe.name}" }
                    val vira = novaPartida.vira
                    val viraStr = if (vira != null) "${vira.valor},${vira.naipe.name}" else "4,OUROS"
                    gerenciadorBt.enviarComando("TRU_START:$viraStr:$nomeUsuario:$maosAmigo:${novaPartida.quemIniciaMao}")
                    jobPartida = lifecycleScope.launch {
                        anunciarPausado("Truco Paulista via Bluetooth iniciado contra $amigo!", interromper = true)
                        executarNovaMaoTruco()
                    }
                } else {
                    audioVoz.falar("Aguardando o amigo distribuir as cartas de Truco...", interromper = true)
                }
            }
            JogoBluetooth.PYTHON -> {
                telaAtual = TelaJogo.ACADEMIA_PYTHON
                estadoAcademiaPython.telaAtual = SubTelaAcademia.QUIZ_MODULO
                audioVoz.falar("Duelo da Academia Python via Bluetooth iniciado!", interromper = true)
            }
            JogoBluetooth.YUGIOH -> {
                telaAtual = TelaJogo.YUGIOH_LUNA
                estadoYugiohLuna.abrirTelaBluetooth(this, audioVoz)
            }
            JogoBluetooth.GUERRA_CRIME -> {
                telaAtual = TelaJogo.GUERRA_CRIME
                audioVoz.tocarHelicoptero()
                audioVoz.falar("Modo Guerra Estratégica: Rei do Crime iniciado via Bluetooth! Una forças em aliança militar ou traia seu parceiro para tomar o poder supremo!", interromper = true)
            }
            JogoBluetooth.FAZENDA_GADO -> {
                estadoFazendaGado.conectadoBluetooth = true
                estadoFazendaGado.nomeAmigoBt = gerenciadorBt.nomeDispositivoConectado ?: "Vizinho"
                telaAtual = TelaJogo.FAZENDA_GADO
                audioVoz.tocarMugidoGado()
                gerenciadorBt.enviarComando(estadoFazendaGado.gerarComandoSyncStatus(nomeUsuario))
                audioVoz.falar("Fazenda Gado de Corte via Bluetooth iniciada com ${estadoFazendaGado.nomeAmigoBt}! Negocie lotes na Feira Bluetooth ou dispute o Desafio da Safra de 150 arrobas.", interromper = true)
            }
        }
    }

    internal fun processarComandoBluetoothUniversal(cmd: String) {
        when {
            cmd.startsWith("SELECIONAR_JOGO:") -> {
                val nomeJogo = cmd.removePrefix("SELECIONAR_JOGO:")
                try {
                    val j = JogoBluetooth.valueOf(nomeJogo)
                    gerenciadorBt.jogoSelecionado = j
                    audioVoz.falar("O amigo selecionou o jogo ${j.titulo}.", interromper = true)
                } catch (_: Exception) {}
            }
            cmd.startsWith("INICIAR_PARTIDA:") -> {
                val nomeJogo = cmd.removePrefix("INICIAR_PARTIDA:")
                try {
                    val j = JogoBluetooth.valueOf(nomeJogo)
                    gerenciadorBt.jogoSelecionado = j
                    iniciarJogoPorBluetooth(j)
                } catch (_: Exception) {}
            }
            cmd.startsWith("FAZENDA_") -> {
                val retorno = estadoFazendaGado.processarComandoBluetooth(cmd)
                if (retorno.isNotBlank()) {
                    audioVoz.falar(retorno, interromper = true)
                }
            }
            cmd.startsWith("DOM_START:") -> {
                val partes = cmd.removePrefix("DOM_START:").split(":")
                val quemInicia = partes.getOrNull(0)?.toIntOrNull() ?: 0
                val pIniStr = partes.getOrNull(1) ?: "-1,-1"
                val nomeHost = partes.getOrNull(2) ?: "Amigo Bluetooth"
                val pedrasStr = partes.getOrNull(3) ?: ""

                val pedrasCliente = pedrasStr.split(";").mapNotNull { par ->
                    val ab = par.split(",")
                    if (ab.size == 2) {
                        val a = ab[0].toIntOrNull()
                        val b = ab[1].toIntOrNull()
                        if (a != null && b != null) Pedra(a, b) else null
                    } else null
                }

                modoSelecionado = 4
                parceiroSelecionado = nomeHost
                val novoJogo = JogoDomino(
                    modo = 4,
                    nomeJogador = nomeUsuario,
                    nomeParceiro = nomeHost
                )
                novoJogo.maos[0]?.clear()
                novoJogo.maos[0]?.addAll(pedrasCliente)
                novoJogo.jogadorAtual = if (quemInicia == 1) 0 else 1
                val pIniParts = pIniStr.split(",")
                val pA = pIniParts.getOrNull(0)?.toIntOrNull() ?: -1
                val pB = pIniParts.getOrNull(1)?.toIntOrNull() ?: -1
                if (pA >= 0 && pB >= 0) {
                    novoJogo.pedraInicial = Pedra(pA, pB)
                }

                jogoAtual = novoJogo
                telaAtual = TelaJogo.PARTIDA
                versaoEstado++
                audioVoz.tocarEmbaralharDomino()
                jobPartida = lifecycleScope.launch {
                    anunciarPausado("Duelo de Dominó via Bluetooth iniciado contra $nomeHost!", interromper = true)
                    continuarLoopPartida()
                }
            }
            cmd.startsWith("DOM_JOGAR:") -> {
                val partes = cmd.removePrefix("DOM_JOGAR:").split(":")
                val a = partes.getOrNull(0)?.toIntOrNull() ?: return
                val b = partes.getOrNull(1)?.toIntOrNull() ?: return
                val lado = partes.getOrNull(2) ?: "ESQUERDA"
                val jogo = jogoAtual ?: return
                val pedra = Pedra(a, b)
                val maoAdv = jogo.maos[1]
                if (maoAdv != null && !maoAdv.contains(pedra)) {
                    maoAdv.add(pedra)
                }
                jobPartida?.cancel()
                jobPartida = lifecycleScope.launch {
                    aplicarJogadaNaMesa(jogo, pedra, 1, lado)
                    jogo.jogadorAtual = 0
                    versaoEstado++
                    continuarLoopPartida()
                }
            }
            cmd.startsWith("DOM_PASSAR") -> {
                val jogo = jogoAtual ?: return
                jobPartida?.cancel()
                jobPartida = lifecycleScope.launch {
                    audioVoz.tocarPassar()
                    anunciarPausado("${jogo.nomes[1]} passou a vez.", interromper = false)
                    jogo.jogadorAtual = 0
                    versaoEstado++
                    continuarLoopPartida()
                }
            }
            cmd.startsWith("DOM_COMPRA:") -> {
                val partes = cmd.removePrefix("DOM_COMPRA:").split(":")
                val a = partes.getOrNull(0)?.toIntOrNull() ?: return
                val b = partes.getOrNull(1)?.toIntOrNull() ?: return
                val jogo = jogoAtual ?: return
                val p = Pedra(a, b)
                jogo.maos[0]?.add(p)
                audioVoz.tocarEmbaralharDomino()
                versaoEstado++
                anunciarImediato("Você comprou do monte a pedra [${p.a}|${p.b}].", interromper = true)
            }
            cmd.startsWith("TRU_START:") -> {
                val partes = cmd.removePrefix("TRU_START:").split(":")
                val viraStr = partes.getOrNull(0) ?: "4,OUROS"
                val nomeHost = partes.getOrNull(1) ?: "Amigo Bluetooth"
                val cartasStr = partes.getOrNull(2) ?: ""
                val novaPartida = PartidaTruco(nomeJogador = nomeUsuario, nomeAdversario = nomeHost)
                novaPartida.iniciarNovaMao()
                val vParts = viraStr.split(",")
                val naipeVira = try { NaipeTruco.valueOf(vParts.getOrElse(1) { "OUROS" }) } catch (_: Exception) { NaipeTruco.OUROS }
                novaPartida.vira = CartaTruco(vParts.getOrElse(0) { "4" }, naipeVira)
                novaPartida.valorManilha = proximoValorManilha(novaPartida.vira?.valor ?: "4")

                novaPartida.maoJogador.clear()
                cartasStr.split(";").forEach { c ->
                    val cp = c.split(",")
                    if (cp.size == 2) {
                        val n = try { NaipeTruco.valueOf(cp[1]) } catch (_: Exception) { NaipeTruco.OUROS }
                        novaPartida.maoJogador.add(CartaTruco(cp[0], n))
                    }
                }
                partidaTrucoAtual = novaPartida
                telaAtual = TelaJogo.PARTIDA_TRUCO
                versaoEstado++
                audioVoz.falar("Truco Paulista via Bluetooth iniciado contra $nomeHost!", interromper = true)
            }
            cmd.startsWith("TRU_JOGAR:") -> {
                val partes = cmd.removePrefix("TRU_JOGAR:").split(":")
                val valC = partes.getOrNull(0) ?: "4"
                val naipeC = try { NaipeTruco.valueOf(partes.getOrElse(1) { "OUROS" }) } catch (_: Exception) { NaipeTruco.OUROS }
                val coberta = partes.getOrNull(2)?.toBoolean() ?: false
                val partida = partidaTrucoAtual ?: return
                partida.cartaMesaLuna = CartaTruco(valC, naipeC, coberta)
                audioVoz.tocarConfirmar()
                versaoEstado++
                anunciarImediato("${partida.nomeAdversario} jogou ${partida.cartaMesaLuna?.falarCarta(partida.valorManilha)}", interromper = false)
            }
            cmd.startsWith("TRU_PEDIR:") -> {
                val valor = cmd.removePrefix("TRU_PEDIR:").toIntOrNull() ?: 3
                val partida = partidaTrucoAtual ?: return
                partida.valorProposto = valor
                partida.aguardandoRespostaTrucoUsuario = true
                audioVoz.tocarAplausos()
                anunciarImediato("${partida.nomeAdversario} GRITOU TRUCO valendo $valor tentos! Pressione S para aceitar, N para correr ou T para retrucar.", interromper = true)
            }
            cmd.startsWith("TRU_RESP:") -> {
                val resp = cmd.removePrefix("TRU_RESP:")
                val partida = partidaTrucoAtual ?: return
                anunciarImediato("${partida.nomeAdversario} respondeu ao truco: $resp!", interromper = true)
            }
            cmd.startsWith("YUG_") -> {
                estadoYugiohLuna.processarComandoBluetooth(cmd, audioVoz)
            }
        }
    }

    internal fun anunciarMenuPrincipal() {
        val op = opcoesMenuPrincipal[indiceMenu]
        audioVoz.falar(
            "Menu do Dominó Acessível. Toque em uma opção ou use os botões Anterior, Próxima e Confirmar. ${op.fala}",
            interromper = true
        )
    }

    internal fun navegarMenuAnterior() {
        indiceMenu = (indiceMenu - 1 + opcoesMenuPrincipal.size) % opcoesMenuPrincipal.size
        audioVoz.tocarNavegar()
        audioVoz.falar(opcoesMenuPrincipal[indiceMenu].fala, interromper = true)
    }

    internal fun navegarMenuProximo() {
        indiceMenu = (indiceMenu + 1) % opcoesMenuPrincipal.size
        audioVoz.tocarNavegar()
        audioVoz.falar(opcoesMenuPrincipal[indiceMenu].fala, interromper = true)
    }

    internal fun confirmarOpcaoMenu(idOpcao: Int = opcoesMenuPrincipal[indiceMenu].id) {
        when (idOpcao) {
            1 -> {
                modoSelecionado = 1
                parceiroSelecionado = null
                iniciarNovaPartida()
            }
            2 -> {
                modoSelecionado = 2
                indiceParceiro = 0
                telaAtual = TelaJogo.ESCOLHA_PARCEIRO
                val nome = CRAQUES_SELECAO[indiceParceiro]
                audioVoz.falar(
                    "Modo Duplas selecionado. Escolha seu parceiro da Seleção Brasileira. $nome",
                    interromper = true
                )
            }
            3 -> {
                modoSelecionado = 3
                parceiroSelecionado = null
                iniciarNovaPartida()
            }
            7 -> {
                abrirTelaBluetoothUniversal(JogoBluetooth.DOMINO)
            }
            5 -> {
                telaAtual = TelaJogo.AJUDA
                audioVoz.falar(
                    "Ajuda. Na partida de Dominó, use os botões Pedra Anterior e Próxima Pedra para navegar pela sua mão. " +
                        "No Truco, use Carta Anterior, Próxima Carta, Jogar Carta e Pedir Truco.",
                    interromper = true
                )
            }
            6 -> {
                telaAtual = TelaJogo.SELECAO_JOGO
                anunciarSelecaoJogo()
            }
            4 -> {
                audioVoz.falar("Saindo do jogo.", interromper = true)
                finish()
            }
        }
    }

    internal fun navegarParceiroAnterior() {
        indiceParceiro = (indiceParceiro - 1 + CRAQUES_SELECAO.size) % CRAQUES_SELECAO.size
        audioVoz.tocarNavegar()
        audioVoz.falar(CRAQUES_SELECAO[indiceParceiro], interromper = true)
    }

    internal fun navegarParceiroProximo() {
        indiceParceiro = (indiceParceiro + 1) % CRAQUES_SELECAO.size
        audioVoz.tocarNavegar()
        audioVoz.falar(CRAQUES_SELECAO[indiceParceiro], interromper = true)
    }

    internal fun confirmarParceiro(nome: String = CRAQUES_SELECAO[indiceParceiro]) {
        parceiroSelecionado = nome
        iniciarNovaPartida()
    }


    // --- Suporte a Teclado Físico / Bluetooth (igual ao PC) ---

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        when (telaAtual) {
            TelaJogo.INFORMAR_NOME -> {
                if (keyCode == KeyEvent.KEYCODE_ESCAPE) {
                    salvarNomeJogador(rascunhoNome)
                    return true
                }
            }
            TelaJogo.SELECAO_JOGO -> {
                when (keyCode) {
                    KeyEvent.KEYCODE_DPAD_LEFT -> { navegarSelecaoJogoAnterior(); return true }
                    KeyEvent.KEYCODE_DPAD_RIGHT -> { navegarSelecaoJogoProximo(); return true }
                    KeyEvent.KEYCODE_SPACE, KeyEvent.KEYCODE_ENTER -> { confirmarSelecaoJogo(); return true }
                    KeyEvent.KEYCODE_1 -> { confirmarSelecaoJogo(1); return true }
                    KeyEvent.KEYCODE_2 -> { confirmarSelecaoJogo(2); return true }
                    KeyEvent.KEYCODE_3 -> { confirmarSelecaoJogo(3); return true }
                    KeyEvent.KEYCODE_4 -> { confirmarSelecaoJogo(4); return true }
                    KeyEvent.KEYCODE_5 -> { confirmarSelecaoJogo(10); return true }
                    KeyEvent.KEYCODE_6 -> { confirmarSelecaoJogo(11); return true }
                    KeyEvent.KEYCODE_7 -> { confirmarSelecaoJogo(5); return true }
                    KeyEvent.KEYCODE_8 -> { confirmarSelecaoJogo(6); return true }
                    KeyEvent.KEYCODE_9 -> { confirmarSelecaoJogo(8); return true }
                    KeyEvent.KEYCODE_0 -> { confirmarSelecaoJogo(7); return true }
                }
            }
            TelaJogo.GUERRA_CRIME -> {
                if (keyCode == KeyEvent.KEYCODE_ESCAPE || keyCode == KeyEvent.KEYCODE_BACK) {
                    gerenciadorBt.aoReceberComando = { cmd -> processarComandoBluetoothUniversal(cmd) }
                    telaAtual = TelaJogo.SELECAO_JOGO
                    anunciarSelecaoJogo()
                    return true
                }
            }
            TelaJogo.FAZENDA_GADO -> {
                when (keyCode) {
                    KeyEvent.KEYCODE_ESCAPE, KeyEvent.KEYCODE_BACK -> {
                        gerenciadorBt.aoReceberComando = { cmd -> processarComandoBluetoothUniversal(cmd) }
                        telaAtual = TelaJogo.SELECAO_JOGO
                        anunciarSelecaoJogo()
                        return true
                    }
                    KeyEvent.KEYCODE_R, KeyEvent.KEYCODE_O -> {
                        audioVoz.tocarNavegar()
                        audioVoz.falar(estadoFazendaGado.gerarResumoAcessivel(nomeUsuario), interromper = true)
                        return true
                    }
                }
            }
            TelaJogo.YUGIOH_LUNA -> {
                if (estadoYugiohLuna.tratarTecla(
                    keyCode = keyCode,
                    scope = lifecycleScope,
                    audioVoz = audioVoz,
                    nomeJogador = nomeUsuario,
                    aoVoltarMenuLuna = {
                        estadoYugiohLuna.jobTurnoIa?.cancel()
                        telaAtual = TelaJogo.SELECAO_JOGO
                        anunciarSelecaoJogo()
                    }
                )) {
                    return true
                }
            }
            TelaJogo.ACADEMIA_PYTHON -> {
                if (estadoAcademiaPython.tratarTecla(
                    keyCode = keyCode,
                    audioVoz = audioVoz,
                    motorJogo = motorJogoPython,
                    aoSairParaMenuPrincipal = {
                        telaAtual = TelaJogo.SELECAO_JOGO
                        anunciarSelecaoJogo()
                    }
                )) {
                    return true
                }
            }
            TelaJogo.MENU_PRINCIPAL -> {
                when (keyCode) {
                    KeyEvent.KEYCODE_DPAD_LEFT -> { navegarMenuAnterior(); return true }
                    KeyEvent.KEYCODE_DPAD_RIGHT -> { navegarMenuProximo(); return true }
                    KeyEvent.KEYCODE_SPACE, KeyEvent.KEYCODE_ENTER -> { confirmarOpcaoMenu(); return true }
                    KeyEvent.KEYCODE_1 -> { confirmarOpcaoMenu(1); return true }
                    KeyEvent.KEYCODE_2 -> { confirmarOpcaoMenu(2); return true }
                    KeyEvent.KEYCODE_3 -> { confirmarOpcaoMenu(3); return true }
                    KeyEvent.KEYCODE_4 -> { confirmarOpcaoMenu(4); return true }
                    KeyEvent.KEYCODE_5 -> { confirmarOpcaoMenu(5); return true }
                    KeyEvent.KEYCODE_6, KeyEvent.KEYCODE_ESCAPE -> { confirmarOpcaoMenu(6); return true }
                }
            }
            TelaJogo.ESCOLHA_PARCEIRO -> {
                when (keyCode) {
                    KeyEvent.KEYCODE_DPAD_LEFT -> { navegarParceiroAnterior(); return true }
                    KeyEvent.KEYCODE_DPAD_RIGHT -> { navegarParceiroProximo(); return true }
                    KeyEvent.KEYCODE_SPACE, KeyEvent.KEYCODE_ENTER -> { confirmarParceiro(); return true }
                    KeyEvent.KEYCODE_ESCAPE -> {
                        telaAtual = TelaJogo.MENU_PRINCIPAL
                        anunciarMenuPrincipal()
                        return true
                    }
                }
            }
            TelaJogo.AJUDA -> {
                if (keyCode == KeyEvent.KEYCODE_ESCAPE || keyCode == KeyEvent.KEYCODE_SPACE || keyCode == KeyEvent.KEYCODE_ENTER) {
                    telaAtual = TelaJogo.SELECAO_JOGO
                    anunciarSelecaoJogo()
                    return true
                }
            }
            TelaJogo.PARTIDA -> {
                val pendente = pedraPendenteEscolhaLado
                if (pendente != null) {
                    when (keyCode) {
                        KeyEvent.KEYCODE_DPAD_LEFT -> { executarJogadaConfirmadaUsuario(pendente, "ESQUERDA"); return true }
                        KeyEvent.KEYCODE_DPAD_RIGHT -> { executarJogadaConfirmadaUsuario(pendente, "DIREITA"); return true }
                        KeyEvent.KEYCODE_ESCAPE -> {
                            pedraPendenteEscolhaLado = null
                            anunciarImediato("Cancelado.", interromper = true)
                            return true
                        }
                    }
                    return super.onKeyDown(keyCode, event)
                }

                when (keyCode) {
                    KeyEvent.KEYCODE_DPAD_LEFT -> { acaoPedraAnterior(); return true }
                    KeyEvent.KEYCODE_DPAD_RIGHT -> { acaoProximaPedra(); return true }
                    KeyEvent.KEYCODE_SPACE -> { acaoJogarPedraSelecionada(); return true }
                    KeyEvent.KEYCODE_ENTER, KeyEvent.KEYCODE_T, KeyEvent.KEYCODE_J -> { acaoOuvirPontas(); return true }
                    KeyEvent.KEYCODE_TAB, KeyEvent.KEYCODE_C -> { acaoComprarDoMonte(); return true }
                    KeyEvent.KEYCODE_DEL -> { acaoPassarVez(); return true }
                    KeyEvent.KEYCODE_ESCAPE -> {
                        jobPartida?.cancel()
                        telaAtual = TelaJogo.MENU_PRINCIPAL
                        anunciarMenuPrincipal()
                        return true
                    }
                }
            }
            TelaJogo.FIM_PARTIDA -> {
                when (keyCode) {
                    KeyEvent.KEYCODE_S -> { iniciarNovaPartida(); return true }
                    KeyEvent.KEYCODE_N, KeyEvent.KEYCODE_ESCAPE -> {
                        telaAtual = TelaJogo.MENU_PRINCIPAL
                        anunciarMenuPrincipal()
                        return true
                    }
                }
            }
            TelaJogo.PARTIDA_TRUCO -> {
                val partida = partidaTrucoAtual
                if (partida?.aguardandoDecisaoMao11Usuario == true) {
                    when (keyCode) {
                        KeyEvent.KEYCODE_S, KeyEvent.KEYCODE_SPACE, KeyEvent.KEYCODE_ENTER -> { acaoResponderMao11Usuario(true); return true }
                        KeyEvent.KEYCODE_N, KeyEvent.KEYCODE_DEL -> { acaoResponderMao11Usuario(false); return true }
                    }
                    return super.onKeyDown(keyCode, event)
                }
                if (partida?.aguardandoRespostaTrucoUsuario == true) {
                    when (keyCode) {
                        KeyEvent.KEYCODE_S, KeyEvent.KEYCODE_SPACE, KeyEvent.KEYCODE_ENTER -> { acaoResponderTrucoUsuario(DecisaoApostaLuna.ACEITAR); return true }
                        KeyEvent.KEYCODE_N, KeyEvent.KEYCODE_DEL -> { acaoResponderTrucoUsuario(DecisaoApostaLuna.CORRER); return true }
                        KeyEvent.KEYCODE_T -> {
                            if (partida.valorProposto < 12) {
                                acaoResponderTrucoUsuario(DecisaoApostaLuna.AUMENTAR)
                                return true
                            }
                        }
                    }
                    return super.onKeyDown(keyCode, event)
                }
                when (keyCode) {
                    KeyEvent.KEYCODE_DPAD_LEFT -> { acaoCartaAnteriorTruco(); return true }
                    KeyEvent.KEYCODE_DPAD_RIGHT -> { acaoProximaCartaTruco(); return true }
                    KeyEvent.KEYCODE_SPACE -> { acaoJogarCartaSelecionadaTruco(); return true }
                    KeyEvent.KEYCODE_T -> { acaoPedirTrucoUsuario(); return true }
                    KeyEvent.KEYCODE_C -> { acaoAlternarCartaCobertaTruco(); return true }
                    KeyEvent.KEYCODE_ENTER, KeyEvent.KEYCODE_J -> { acaoOuvirMesaTruco(); return true }
                    KeyEvent.KEYCODE_ESCAPE -> {
                        jobPartida?.cancel()
                        telaAtual = TelaJogo.SELECAO_JOGO
                        anunciarSelecaoJogo()
                        return true
                    }
                }
            }
            TelaJogo.FIM_PARTIDA_TRUCO -> {
                when (keyCode) {
                    KeyEvent.KEYCODE_S -> { iniciarNovaPartidaTruco(); return true }
                    KeyEvent.KEYCODE_N, KeyEvent.KEYCODE_ESCAPE -> {
                        telaAtual = TelaJogo.SELECAO_JOGO
                        anunciarSelecaoJogo()
                        return true
                    }
                }
            }
            TelaJogo.BLUETOOTH_SALA -> {
                if (keyCode == KeyEvent.KEYCODE_ESCAPE || keyCode == KeyEvent.KEYCODE_BACK) {
                    telaAtual = TelaJogo.SELECAO_JOGO
                    anunciarSelecaoJogo()
                    return true
                }
            }
        }
        return super.onKeyDown(keyCode, event)
    }

}
