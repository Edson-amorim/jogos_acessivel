package com.edson.dominoacessivel

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun SecaoHubCarreiraYugioh(
    estado: EstadoYugiohLuna,
    nomeJogador: String,
    audioVoz: GerenciadorAudioVoz
) {
    val carreira = estado.garantirCarreiraCarregada(nomeJogador)

    Text(
        text = "TORNEIO CARREIRA COM LOJA DE CARTAS",
        color = Color(0xFFFFD54F),
        fontSize = 19.sp,
        fontWeight = FontWeight.ExtraBold,
        modifier = Modifier.semantics { heading() }
    )

    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(2.dp, Color(0xFF38BDF8), RoundedCornerShape(12.dp))
            .semantics(mergeDescendants = true) {
                contentDescription = "Perfil do Torneio Carreira de $nomeJogador. Saldo: ${carreira.moedas} Moedas de Duelo. Títulos de Torneio Carreira: ${carreira.torneiosCarreiraVencidos}. Deck Carreira atual: ${carreira.deckCarreiraIds.size} cartas. Total na coleção: ${carreira.totalCartasNaColecao()} cartas. Atenção: neste torneio a Luna com inteligência avançada pode ser sorteada contra você em qualquer rodada."
            }
    ) {
        Column(
            modifier = Modifier
                .padding(14.dp)
                .clearAndSetSemantics {},
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "Saldo: ${carreira.moedas} Moedas de Duelo",
                color = Color(0xFFFFD54F),
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = "Títulos Carreira: ${carreira.torneiosCarreiraVencidos} | Deck Carreira: ${carreira.deckCarreiraIds.size} cartas | Coleção: ${carreira.totalCartasNaColecao()} cartas",
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "Premiação por vitória: 150 MD nas Quartas, 250 MD na Semifinal, 500 MD na Final (com bônus extra ao derrotar a Luna Inteligente) e 60 MD de participação em derrota. A Luna pode aparecer em qualquer fase do torneio!",
                color = Color(0xFFCBD5E1),
                fontSize = 13.sp
            )
        }
    }

    Button(
        onClick = { estado.iniciarTorneioCarreira(nomeJogador, audioVoz) },
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF15803D), contentColor = Color.White),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
            .border(2.dp, Color(0xFF86EFAC), RoundedCornerShape(14.dp))
            .semantics(mergeDescendants = true) {
                contentDescription = "Iniciar Novo Torneio Carreira usando seu Deck Carreira de ${carreira.deckCarreiraIds.size} cartas. São 3 rodadas eliminatórias com premiação em Moedas de Duelo e a Luna Inteligente pode aparecer em qualquer rodada."
                role = Role.Button
            }
    ) {
        Text(
            text = "INICIAR TORNEIO CARREIRA (3 RODADAS)",
            fontSize = 16.sp,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.clearAndSetSemantics {}
        )
    }

    Button(
        onClick = {
            estado.subTela = SubTelaYugioh.LOJA_CARTAS
            val msg = "Loja de Cartas aberta! Você tem ${carreira.moedas} Moedas de Duelo. Escolha entre abrir Pacotes Surpresa temáticos ou comprar e vender cartas individuais."
            estado.ultimaNarracao = msg
            audioVoz.tocarConfirmar()
            audioVoz.falar(msg, interromper = true)
            estado.versao++
        },
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFB45309), contentColor = Color.White),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(60.dp)
            .border(2.dp, Color(0xFFFFD54F), RoundedCornerShape(14.dp))
            .semantics(mergeDescendants = true) {
                contentDescription = "Abrir Loja de Cartas. Saldo atual: ${carreira.moedas} Moedas de Duelo. Compre pacotes surpresa, cartas avulsas ou venda cartas repetidas."
                role = Role.Button
            }
    ) {
        Text(
            text = "LOJA DE CARTAS (SALDO: ${carreira.moedas} MOEDAS)",
            fontSize = 16.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color(0xFFFFD54F),
            modifier = Modifier.clearAndSetSemantics {}
        )
    }

    Button(
        onClick = {
            estado.subTela = SubTelaYugioh.DECK_CARREIRA
            val msg = "Montar Deck da Carreira. Seu Deck tem ${carreira.deckCarreiraIds.size} cartas (mínimo 20, máximo 30). Você pode usar apenas as cartas que já possui na sua coleção."
            estado.ultimaNarracao = msg
            audioVoz.tocarNavegar()
            audioVoz.falar(msg, interromper = true)
            estado.versao++
        },
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0369A1), contentColor = Color.White),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(58.dp)
            .semantics(mergeDescendants = true) {
                contentDescription = "Montar Deck da Carreira. Atualmente com ${carreira.deckCarreiraIds.size} cartas escolhidas da sua coleção de ${carreira.totalCartasNaColecao()} cartas."
                role = Role.Button
            }
    ) {
        Text(
            text = "MONTAR DECK DA CARREIRA (${carreira.deckCarreiraIds.size} CARTAS)",
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.clearAndSetSemantics {}
        )
    }

    Button(
        onClick = {
            estado.subTela = SubTelaYugioh.ESCOLHA_DECK
            val msg = "Voltando para o menu principal do Yu-Gi-Oh!."
            estado.ultimaNarracao = msg
            audioVoz.falar(msg, interromper = true)
            estado.versao++
        },
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF475569), contentColor = Color.White),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .semantics(mergeDescendants = true) {
                contentDescription = "Voltar ao menu principal do Yu-Gi-Oh!"
                role = Role.Button
            }
    ) {
        Text("Voltar ao Menu do Yu-Gi-Oh!", fontSize = 15.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clearAndSetSemantics {})
    }
}

@Composable
fun SecaoLojaCartasYugioh(
    estado: EstadoYugiohLuna,
    nomeJogador: String,
    audioVoz: GerenciadorAudioVoz
) {
    val carreira = estado.garantirCarreiraCarregada(nomeJogador)

    Text(
        text = "LOJA DE CARTAS — SALDO: ${carreira.moedas} MOEDAS DE DUELO",
        color = Color(0xFFFFD54F),
        fontSize = 18.sp,
        fontWeight = FontWeight.ExtraBold,
        modifier = Modifier.semantics { heading() }
    )

    Button(
        onClick = {
            estado.subTela = SubTelaYugioh.CARREIRA_HUB
            val msg = "Voltando ao painel do Torneio Carreira. Saldo: ${carreira.moedas} Moedas de Duelo."
            estado.ultimaNarracao = msg
            audioVoz.falar(msg, interromper = true)
            estado.versao++
        },
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF475569), contentColor = Color.White),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .semantics(mergeDescendants = true) {
                contentDescription = "Voltar ao painel do Torneio Carreira"
                role = Role.Button
            }
    ) {
        Text("Voltar ao Painel da Carreira", fontSize = 15.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clearAndSetSemantics {})
    }

    Text(
        text = "1. PACOTES SURPRESA (3 CARTAS POR PACOTE)",
        color = Color(0xFF38BDF8),
        fontSize = 16.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.semantics { heading() }
    )

    TipoPacoteLojaYugioh.entries.forEach { pacote ->
        val podeComprar = carreira.moedas >= pacote.preco
        Button(
            onClick = { estado.comprarPacoteCarreira(pacote, nomeJogador, audioVoz) },
            colors = ButtonDefaults.buttonColors(
                containerColor = if (podeComprar) Color(0xFF6D28D9) else Color(0xFF334155),
                contentColor = Color.White
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.5.dp, if (podeComprar) Color(0xFFFFD54F) else Color(0xFF64748B), RoundedCornerShape(12.dp))
                .semantics(mergeDescendants = true) {
                    contentDescription = "Comprar ${pacote.titulo} por ${pacote.preco} Moedas de Duelo. ${pacote.descricao} ${if (podeComprar) "Saldo disponível." else "Moedas insuficientes."}"
                    role = Role.Button
                }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp)
                    .clearAndSetSemantics {}
            ) {
                Text(
                    text = "${pacote.titulo} — ${pacote.preco} Moedas",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFFFFD54F)
                )
                Text(
                    text = pacote.descricao,
                    fontSize = 13.sp,
                    color = Color(0xFFE2E8F0)
                )
            }
        }
    }

    Text(
        text = "2. CARTAS AVULSAS (COMPRAR OU VENDER)",
        color = Color(0xFF38BDF8),
        fontSize = 16.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.semantics { heading() }
    )

    val filtros = listOf(
        null to "Todas",
        TipoCartaYugioh.MONSTRO to "Monstros",
        TipoCartaYugioh.MAGIA to "Magias",
        TipoCartaYugioh.ARMADILHA to "Armadilhas"
    )
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        filtros.forEach { (tipo, rotulo) ->
            val ativo = estado.filtroLojaTipo == tipo
            Button(
                onClick = {
                    estado.filtroLojaTipo = tipo
                    audioVoz.tocarNavegar()
                    audioVoz.falar("Filtro da loja alterado para: $rotulo.", interromper = true)
                    estado.versao++
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (ativo) Color(0xFF1D4ED8) else Color(0xFF1E293B),
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .semantics(mergeDescendants = true) {
                        contentDescription = "Filtrar loja por $rotulo"
                        selected = ativo
                        if (ativo) stateDescription = "Selecionado"
                        role = Role.Button
                    }
            ) {
                Text(rotulo, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clearAndSetSemantics {})
            }
        }
    }

    val listaFiltrada = LojaCartasYugioh.cartasVendaveisNaLoja().filter {
        estado.filtroLojaTipo == null || it.tipo == estado.filtroLojaTipo
    }

    listaFiltrada.forEach { carta ->
        val raridade = LojaCartasYugioh.obterRaridade(carta)
        val precoCompra = raridade.precoCompra
        val precoVenda = raridade.precoVenda
        val naColecao = carreira.obterQuantidadeNaColecao(carta.id)

        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, if (naColecao > 0) Color(0xFF38BDF8) else Color(0xFF334155), RoundedCornerShape(12.dp))
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "${carta.resumoCurto()} — ${raridade.nomeExibicao} ($precoCompra MD)",
                    color = Color(0xFFFFD54F),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Na sua coleção: $naColecao cópia(s). ${carta.descricao}",
                    color = Color(0xFFCBD5E1),
                    fontSize = 13.sp
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { estado.comprarCartaAvulsaCarreira(carta.id, nomeJogador, audioVoz) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (carreira.moedas >= precoCompra) Color(0xFF15803D) else Color(0xFF475569),
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .semantics(mergeDescendants = true) {
                                contentDescription = "Comprar ${carta.nome} (${raridade.nomeExibicao}) por $precoCompra Moedas de Duelo. Você possui $naColecao na coleção. ${carta.falarCompleta()}"
                                role = Role.Button
                            }
                    ) {
                        Text("Comprar ($precoCompra MD)", fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clearAndSetSemantics {})
                    }
                    Button(
                        onClick = { estado.venderCartaCarreira(carta.id, nomeJogador, audioVoz) },
                        enabled = naColecao > 0,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF991B1B), contentColor = Color.White),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .semantics(mergeDescendants = true) {
                                contentDescription = "Vender 1 cópia de ${carta.nome} por $precoVenda Moedas de Duelo. Você possui $naColecao na coleção."
                                role = Role.Button
                            }
                    ) {
                        Text("Vender (+$precoVenda MD)", fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clearAndSetSemantics {})
                    }
                }
            }
        }
    }
}

@Composable
fun SecaoDeckCarreiraYugioh(
    estado: EstadoYugiohLuna,
    nomeJogador: String,
    audioVoz: GerenciadorAudioVoz
) {
    val carreira = estado.garantirCarreiraCarregada(nomeJogador)

    Text(
        text = "MONTAR DECK DA CARREIRA (${carreira.deckCarreiraIds.size} de 20 a 30 cartas)",
        color = Color(0xFFFFD54F),
        fontSize = 18.sp,
        fontWeight = FontWeight.ExtraBold,
        modifier = Modifier.semantics { heading() }
    )
    Text(
        text = "Apenas cartas presentes na sua coleção podem entrar neste Deck. Os ${CatalogoYugiohLuna.cartasExtraDeckPadrao.size} Monstros de Fusão ficam automaticamente no Deck Adicional.",
        color = Color(0xFFCBD5E1),
        fontSize = 13.sp
    )

    Button(
        onClick = {
            estado.subTela = SubTelaYugioh.CARREIRA_HUB
            val msg = "Deck Carreira salvo com ${carreira.deckCarreiraIds.size} cartas! Voltando ao painel do Torneio Carreira."
            estado.ultimaNarracao = msg
            audioVoz.tocarConfirmar()
            audioVoz.falar(msg, interromper = true)
            estado.versao++
        },
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF15803D), contentColor = Color.White),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
            .semantics(mergeDescendants = true) {
                contentDescription = "Salvar Deck Carreira e voltar ao painel da Carreira"
                role = Role.Button
            }
    ) {
        Text("Concluir e Voltar à Carreira", fontSize = 16.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clearAndSetSemantics {})
    }

    val cartasPossuidas = LojaCartasYugioh.cartasVendaveisNaLoja().filter {
        carreira.obterQuantidadeNaColecao(it.id) > 0
    }

    cartasPossuidas.forEach { carta ->
        val naColecao = carreira.obterQuantidadeNaColecao(carta.id)
        val noDeck = carreira.obterQuantidadeNoDeck(carta.id)
        val limitePermitido = minOf(naColecao, carta.limiteCopiasNoDeck)

        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.5.dp, if (noDeck > 0) Color(0xFFFFD54F) else Color(0xFF334155), RoundedCornerShape(12.dp))
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "${carta.resumoCurto()} — No Deck: $noDeck de $limitePermitido (Coleção: $naColecao)",
                    color = if (noDeck > 0) Color(0xFFFFD54F) else Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = carta.descricao,
                    color = Color(0xFFCBD5E1),
                    fontSize = 13.sp
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { estado.adicionarCartaDeckCarreira(carta.id, nomeJogador, audioVoz) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF15803D), contentColor = Color.White),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .semantics(mergeDescendants = true) {
                                contentDescription = "Colocar 1 cópia de ${carta.nome} no Deck Carreira. Atualmente $noDeck no Deck de $limitePermitido permitida(s). ${carta.falarCompleta()}"
                                role = Role.Button
                            }
                    ) {
                        Text("+1 no Deck", fontWeight = FontWeight.Bold, modifier = Modifier.clearAndSetSemantics {})
                    }
                    Button(
                        onClick = { estado.removerCartaDeckCarreira(carta.id, nomeJogador, audioVoz) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF991B1B), contentColor = Color.White),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .semantics(mergeDescendants = true) {
                                contentDescription = "Remover 1 cópia de ${carta.nome} do Deck Carreira. Atualmente $noDeck no Deck."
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
