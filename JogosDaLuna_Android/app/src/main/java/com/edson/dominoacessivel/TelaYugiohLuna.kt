package com.edson.dominoacessivel

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.CoroutineScope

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
            SubTelaYugioh.CARREIRA_HUB -> SecaoHubCarreiraYugioh(
                estado = estado,
                nomeJogador = nomeJogador,
                audioVoz = audioVoz
            )
            SubTelaYugioh.LOJA_CARTAS -> SecaoLojaCartasYugioh(
                estado = estado,
                nomeJogador = nomeJogador,
                audioVoz = audioVoz
            )
            SubTelaYugioh.DECK_CARREIRA -> SecaoDeckCarreiraYugioh(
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

    // Novo Modo Independente: TORNEIO CARREIRA COM LOJA DE CARTAS
    Button(
        onClick = { estado.abrirHubCarreira(nomeJogador, audioVoz) },
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7C2D12), contentColor = Color.White),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(66.dp)
            .border(2.5.dp, Color(0xFF38BDF8), RoundedCornerShape(14.dp))
            .semantics(mergeDescendants = true) {
                contentDescription = "Abrir Torneio Carreira com Loja de Cartas. Modalidade independente onde você ganha Moedas de Duelo, compra cartas avulsas e pacotes surpresa na loja, monta seu próprio Deck da coleção e pode enfrentar a Luna Inteligente em qualquer rodada do torneio."
                role = Role.Button
            }
    ) {
        Text(
            text = "TORNEIO CARREIRA COM LOJA DE CARTAS",
            fontSize = 16.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color(0xFFBAE6FD),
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
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.semantics {
                    heading()
                    contentDescription = "Duelo via Bluetooth para 2 celulares"
                }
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
                    .semantics(mergeDescendants = true) {
                        contentDescription = "Criar Sala Bluetooth e aguardar outro celular conectar"
                        role = Role.Button
                    }
            ) {
                Text("📡 CRIAR SALA BLUETOOTH (Esperar Celular)", fontSize = 15.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clearAndSetSemantics {})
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
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .semantics(mergeDescendants = true) {
                        contentDescription = "Atualizar lista de aparelhos pareados por Bluetooth"
                        role = Role.Button
                    }
            ) {
                Text("🔄 Atualizar Aparelhos Pareados", fontSize = 15.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clearAndSetSemantics {})
            }

            Text(
                text = "APARELHOS PAREADOS (Toque para Conectar):",
                color = Color(0xFFFFD54F),
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.semantics { heading() }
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
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .semantics(mergeDescendants = true) {
                                contentDescription = "Conectar ao celular $nomeDev para iniciar o duelo Bluetooth"
                                role = Role.Button
                            }
                    ) {
                        Text("📲 Conectar a $nomeDev", fontSize = 14.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clearAndSetSemantics {})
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
                textAlign = TextAlign.Center,
                modifier = Modifier.semantics {
                    heading()
                    contentDescription = if (venceu) "Vitória do duelista $nomeJogador" else "Fim do duelo"
                }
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
                            Text("➡️ AVANÇAR PARA $proxNome!", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFFFFD54F), modifier = Modifier.clearAndSetSemantics {})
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
                            Text("🏆 JOGAR NOVO TORNEIO DA LUNA", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.clearAndSetSemantics {})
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
                        Text("🔄 TENTAR O TORNEIO NOVAMENTE", fontSize = 16.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clearAndSetSemantics {})
                    }
                }
                Button(
                    onClick = {
                        estado.subTela = SubTelaYugioh.ESCOLHA_DECK
                        audioVoz.falar("Voltando para a escolha de Deck.", interromper = true)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF334155)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .semantics(mergeDescendants = true) {
                            contentDescription = "Voltar ao menu de decks"
                            role = Role.Button
                        }
                ) {
                    Text("🃏 VOLTAR AO MENU DE DECKS", fontSize = 15.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clearAndSetSemantics {})
                }
            } else if (estado.modoJogo == ModoJogoYugioh.TORNEIO_CARREIRA) {
                val carreira = estado.garantirCarreiraCarregada(nomeJogador)
                val chave = estado.chaveCarreira
                val proxFase = if (venceu && chave != null && chave.temProximaFase()) {
                    chave.fases[chave.faseAtualIndex + 1]
                } else {
                    null
                }
                if (proxFase != null) {
                    Button(
                        onClick = { estado.avancarFaseTorneioCarreira(nomeJogador, audioVoz) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFB45309)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(60.dp)
                            .border(2.dp, Color(0xFFFFD54F), RoundedCornerShape(12.dp))
                            .semantics(mergeDescendants = true) {
                                contentDescription = "Avançar para ${proxFase.nomeFaseCurto()} do Torneio Carreira contra ${proxFase.nomeOponente}."
                                role = Role.Button
                            }
                    ) {
                        Text(
                            text = "AVANÇAR PARA ${proxFase.nomeFaseCurto().uppercase()}",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFFFFD54F),
                            modifier = Modifier.clearAndSetSemantics {}
                        )
                    }
                } else {
                    Button(
                        onClick = { estado.iniciarTorneioCarreira(nomeJogador, audioVoz) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (venceu) Color(0xFF15803D) else Color(0xFFB91C1C)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(58.dp)
                            .semantics(mergeDescendants = true) {
                                contentDescription = "Iniciar um novo Torneio Carreira desde as Quartas de Final."
                                role = Role.Button
                            }
                    ) {
                        Text(
                            text = if (venceu) "JOGAR NOVO TORNEIO CARREIRA" else "TENTAR NOVO TORNEIO CARREIRA",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.clearAndSetSemantics {}
                        )
                    }
                }
                Button(
                    onClick = {
                        estado.subTela = SubTelaYugioh.LOJA_CARTAS
                        val msg = "Loja de Cartas aberta. Seu saldo atual é de ${carreira.moedas} Moedas de Duelo."
                        estado.ultimaNarracao = msg
                        audioVoz.tocarConfirmar()
                        audioVoz.falar(msg, interromper = true)
                        estado.versao++
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFB45309)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .semantics(mergeDescendants = true) {
                            contentDescription = "Abrir Loja de Cartas. Saldo atual: ${carreira.moedas} Moedas de Duelo."
                            role = Role.Button
                        }
                ) {
                    Text(
                        text = "ABRIR LOJA DE CARTAS (${carreira.moedas} MD)",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.clearAndSetSemantics {}
                    )
                }
                Button(
                    onClick = { estado.abrirHubCarreira(nomeJogador, audioVoz) },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF334155)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .semantics(mergeDescendants = true) {
                            contentDescription = "Voltar ao Painel do Torneio Carreira"
                            role = Role.Button
                        }
                ) {
                    Text(
                        text = "VOLTAR AO PAINEL DA CARREIRA",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.clearAndSetSemantics {}
                    )
                }
            } else {
                Button(
                    onClick = { estado.iniciarDuelo(nomeJogador, audioVoz) },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF15803D)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp)
                        .semantics(mergeDescendants = true) {
                            contentDescription = "Jogar revanche com este deck"
                            role = Role.Button
                        }
                ) {
                    Text("🔥 JOGAR REVANCHE COM ESTE DECK", fontSize = 16.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clearAndSetSemantics {})
                }
                Button(
                    onClick = {
                        estado.subTela = SubTelaYugioh.ESCOLHA_DECK
                        audioVoz.falar("Escolha seu Deck para o próximo duelo.", interromper = true)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1D4ED8)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .semantics(mergeDescendants = true) {
                            contentDescription = "Escolher outro deck"
                            role = Role.Button
                        }
                ) {
                    Text("🃏 ESCOLHER OUTRO DECK", fontSize = 16.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clearAndSetSemantics {})
                }
            }
        }
    }
}
