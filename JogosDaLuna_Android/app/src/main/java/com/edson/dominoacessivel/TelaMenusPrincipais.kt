package com.edson.dominoacessivel

import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.ui.Alignment
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.text.style.TextAlign

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Região ativa visível (Live Region oficial do Jetpack Compose) que substitui
 * announceForAccessibility() / TYPE_ANNOUNCEMENT de forma compatível com Android 16+.
 */
@Composable
internal fun MainActivity.BarraAnuncioLiveRegion(audioVoz: GerenciadorAudioVoz) {
    val anuncio by audioVoz.anuncioAtual
    if (anuncio.texto.isBlank()) return
    val sufixoAtualizacao = if (anuncio.id % 2L == 1L) "\u200B" else ""
    val modoRegiao = if (anuncio.urgente) LiveRegionMode.Assertive else LiveRegionMode.Polite

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(CorPainelMesa)
            .border(1.dp, CorDestaque.copy(alpha = 0.6f))
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .semantics {
                liveRegion = modoRegiao
                contentDescription = anuncio.texto + sufixoAtualizacao
            }
    ) {
        Text(
            text = anuncio.texto,
            color = CorTextoClaro,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 2
        )
    }
}

@Composable
internal fun MainActivity.TelaInformarNome() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "IDENTIFICAÇÃO DO JOGADOR",
            color = CorDestaque,
            fontSize = 24.sp,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center
        )

        Text(
            text = "Informe o seu nome para jogar Dominó, Truco Paulista, Academia Python e Yu-Gi-Oh! Duelo Acessível:",
            color = CorTextoClaro,
            fontSize = 16.sp,
            textAlign = TextAlign.Center
        )

        OutlinedTextField(
            value = rascunhoNome,
            onValueChange = { rascunhoNome = it },
            label = { Text("Digite o seu nome de jogador", color = CorDestaque) },
            placeholder = { Text("Ex: Edson", color = Color(0xFF94A3B8)) },
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedBorderColor = CorDestaque,
                unfocusedBorderColor = Color(0xFF64748B),
                cursorColor = CorDestaque
            ),
            modifier = Modifier
                .fillMaxWidth()
                .semantics {
                    contentDescription = "Caixa de edição do nome do jogador. Valor atual: ${rascunhoNome.ifBlank { "vazio" }}. Toque duas vezes para digitar seu nome."
                }
        )

        Button(
            onClick = { salvarNomeJogador(rascunhoNome) },
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF15803D),
                contentColor = Color.White
            ),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .border(2.dp, CorDestaque, RoundedCornerShape(14.dp))
                .semantics(mergeDescendants = true) {
                    val nomeFinal = rascunhoNome.trim().ifEmpty { "Edson" }
                    contentDescription = "Confirmar Nome do Jogador como $nomeFinal e entrar nos Jogos da Luna."
                    role = Role.Button
                }
        ) {
            val nomeFinal = rascunhoNome.trim().ifEmpty { "Edson" }
            Text(
                text = "✅ CONFIRMAR NOME: $nomeFinal",
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }

        Button(
            onClick = { rascunhoNome = "" },
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF475569),
                contentColor = Color.White
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .semantics(mergeDescendants = true) {
                    contentDescription = "Limpar caixa de texto para digitar outro nome"
                    role = Role.Button
                }
        ) {
            Text("Limpar Caixa de Texto", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
internal fun MainActivity.TelaSelecaoJogo() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "JOGOS DA LUNA",
            color = CorDestaque,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )

        Text(
            text = "Jogador: $nomeUsuario  |  Dominó: $vitoriasJogador  |  Truco: $vitoriasTrucoJogador  |  Yu-Gi-Oh!: ${estadoYugiohLuna.vitoriasYugioh}  |  Fazenda: $vitoriasFazendaJogador",
            color = CorTextoClaro,
            fontSize = 15.sp,
            textAlign = TextAlign.Center
        )

        Text(
            text = "Toque duas vezes no jogo para entrar diretamente:",
            color = CorDestaque,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center
        )

        opcoesSelecaoJogo.forEachIndexed { idx, opcao ->
            val corBotao = when (opcao.id) {
                1 -> Color(0xFF1E3A8A) // Azul dominó
                2 -> Color(0xFF15803D) // Verde truco
                3 -> Color(0xFF6D28D9) // Roxo python
                4 -> Color(0xFFB45309) // Dourado escuro Yu-Gi-Oh!
                10 -> Color(0xFF78350F) // Bronze Militar Guerra Rei do Crime
                11 -> Color(0xFF166534) // Verde Campo Fazenda Gado de Corte
                5 -> Color(0xFF0F766E) // Turquesa informar/alterar nome
                6 -> Color(0xFF0369A1) // Azul ajuda
                8 -> Color(0xFF0284C7) // Azul bluetooth
                else -> Color(0xFF991B1B) // Vermelho sair
            }
            Button(
                onClick = {
                    indiceSelecaoJogo = idx
                    confirmarSelecaoJogo(opcao.id)
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = corBotao,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .border(1.5.dp, CorDestaque.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                    .semantics(mergeDescendants = true) {
                        contentDescription = "${opcao.titulo}. Toque duas vezes para entrar diretamente."
                        role = Role.Button
                        onClick(label = "Entrar no jogo ${opcao.titulo}") {
                            indiceSelecaoJogo = idx
                            confirmarSelecaoJogo(opcao.id)
                            true
                        }
                    }
            ) {
                Text(
                    text = opcao.titulo,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
internal fun MainActivity.TelaMenuPrincipal() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "DOMINÓ ACESSÍVEL",
            color = CorDestaque,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )

        Text(
            text = "Jogador: $nomeUsuario | Vitórias: $vitoriasJogador",
            color = CorTextoClaro,
            fontSize = 16.sp
        )

        Text(
            text = "Toque duas vezes na opção para jogar diretamente:",
            color = CorDestaque,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center
        )

        opcoesMenuPrincipal.forEachIndexed { idx, opcao ->
            Button(
                onClick = {
                    indiceMenu = idx
                    confirmarOpcaoMenu(opcao.id)
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (opcao.id == 4) Color(0xFF991B1B) else CorPainelMesa,
                    contentColor = CorTextoClaro
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
                    .border(1.dp, CorDestaque.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                    .semantics(mergeDescendants = true) {
                        contentDescription = "${opcao.fala}. Toque duas vezes para entrar diretamente."
                        role = Role.Button
                        onClick(label = "Entrar na opção ${opcao.titulo}") {
                            indiceMenu = idx
                            confirmarOpcaoMenu(opcao.id)
                            true
                        }
                    }
            ) {
                Text(
                    text = opcao.titulo,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun MainActivity.TelaEscolhaParceiro() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "ESCOLHA SEU PARCEIRO",
            color = CorDestaque,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = "Toque duas vezes no craque para iniciar a partida em duplas:",
            color = CorTextoClaro,
            fontSize = 15.sp,
            textAlign = TextAlign.Center
        )

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            CRAQUES_SELECAO.forEachIndexed { idx, nome ->
                Button(
                    onClick = {
                        indiceParceiro = idx
                        confirmarParceiro(nome)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF15803D),
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .semantics(mergeDescendants = true) {
                            contentDescription = "Jogar com o craque $nome. Toque duas vezes para iniciar a partida."
                            role = Role.Button
                            onClick(label = "Iniciar partida com $nome") {
                                indiceParceiro = idx
                                confirmarParceiro(nome)
                                true
                            }
                        }
                ) {
                    Text("⚽ $nome", fontSize = 17.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Button(
            onClick = {
                telaAtual = TelaJogo.MENU_PRINCIPAL
                anunciarMenuPrincipal()
            },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF991B1B)),
            modifier = Modifier.fillMaxWidth().height(50.dp)
        ) {
            Text("Voltar ao Menu Principal", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
internal fun MainActivity.TelaAjuda() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "AJUDA E COMANDOS",
            color = CorDestaque,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )

        Card(
            colors = CardDefaults.cardColors(containerColor = CorPainelMesa),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("1. Como jogar Dominó Acessível:", color = CorDestaque, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                Text("• Botões ◀ Pedra Anterior / Próxima Pedra ▶: navegam pelas pedras da sua mão falando o valor de cada uma.", color = CorTextoClaro, fontSize = 15.sp)
                Text("• Botão JOGAR PEDRA: joga a pedra selecionada na mesa. Se ela encaixar nos dois lados, o jogo perguntará se prefere Esquerda ou Direita.", color = CorTextoClaro, fontSize = 15.sp)
                Text("• Botão OUVIR PONTAS: lê apenas as duas pontas abertas da mesa (ex: '3 e 5').", color = CorTextoClaro, fontSize = 15.sp)
                Text("• Botão COMPRAR DO MONTE: pesca uma pedra nos modos 1 vs 1 e Desafio Luna quando você não tiver jogada.", color = CorTextoClaro, fontSize = 15.sp)
                Text("• Botão PASSAR A JOGADA: habilitado somente quando não houver pedras no monte.", color = CorTextoClaro, fontSize = 15.sp)
                Spacer(modifier = Modifier.height(6.dp))
                Text("2. Como jogar Truco Paulista contra a Luna (Rede Neural):", color = CorDestaque, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                Text("• Botões ◀ Carta Anterior / Próxima Carta ▶: navegam pelas cartas da sua mão informando o naipe e se é Manilha (Pica-fumo, Espadilha, Copeta ou Zap).", color = CorTextoClaro, fontSize = 15.sp)
                Text("• Botão JOGAR CARTA: desce a carta selecionada na mesa.", color = CorTextoClaro, fontSize = 15.sp)
                Text("• Botão PEDIR TRUCO / SEIS / NOVE / DOZE: desafia a Rede Neural da Luna aumentando o valor da mão.", color = CorTextoClaro, fontSize = 15.sp)
                Text("• Carta Escondida: para jogar virada para baixo (a partir da 2ª queda), dê 2 toques e segure na carta desejada (ou use o botão CARTA COBERTA).", color = CorTextoClaro, fontSize = 15.sp)
                Text("• Botão OUVIR MESA: anuncia o placar, a carta Vira, a Manilha e as cartas jogadas na queda atual.", color = CorTextoClaro, fontSize = 15.sp)
                Spacer(modifier = Modifier.height(6.dp))
                Text("3. Como jogar Fazenda Gado de Corte Acessível:", color = CorDestaque, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                Text("• Gerencie lotes de gado Nelore, Angus e Cruzamento F1 nas fases de Cria, Recria, Engorda e Matrizes.", color = CorTextoClaro, fontSize = 15.sp)
                Text("• Use pastejo rotacionado entre piquetes, vacine contra clostridioses, vermifugue o rebanho e adapte a nutrição entre Águas e Seca.", color = CorTextoClaro, fontSize = 15.sp)
                Text("• Venda lotes prontos a partir de 450 kg no frigorífico pela cotação dinâmica da arroba, ou negocie lotes e dispute o Desafio da Safra via Bluetooth.", color = CorTextoClaro, fontSize = 15.sp)
                Text("• Use o botão Ouvir Resumo (ou tecla R/O) a qualquer momento e alterne para Modo Alto Contraste se desejar.", color = CorTextoClaro, fontSize = 15.sp)
            }
        }

        Button(
            onClick = {
                telaAtual = TelaJogo.SELECAO_JOGO
                anunciarSelecaoJogo()
            },
            colors = ButtonDefaults.buttonColors(containerColor = CorDestaque, contentColor = Color.Black),
            modifier = Modifier.fillMaxWidth().height(56.dp)
        ) {
            Text("VOLTAR À ESCOLHA DE JOGO", fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
    }
}
