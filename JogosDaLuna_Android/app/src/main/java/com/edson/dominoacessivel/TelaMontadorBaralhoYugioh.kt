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
import androidx.compose.runtime.key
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

/**
 * Painel acessível de filtros por tipo de carta do Yu-Gi-Oh! (compatível com TalkBack).
 * Reutilizado no Montador de Baralho Próprio, no Deck da Carreira e na Loja de Cartas.
 */
@Composable
fun PainelFiltroTiposCartasYugioh(
    cartasBase: List<CartaYugioh>,
    idsNoBaralho: Collection<Int>,
    filtroAtual: FiltroBaralhoYugioh,
    expandidoSubtipos: Boolean,
    incluirBotaoNoBaralho: Boolean,
    incluirDeckAdicional: Boolean,
    audioVoz: GerenciadorAudioVoz,
    aoSelecionarFiltro: (FiltroBaralhoYugioh) -> Unit,
    aoAlternarExpandirSubtipos: () -> Unit
) {
    val totalFiltrado = filtroAtual.aplicar(cartasBase, idsNoBaralho).size

    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.5.dp, Color(0xFF38BDF8), RoundedCornerShape(12.dp))
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "FILTRO POR TIPO DE CARTA (${filtroAtual.nomeExibicao}: $totalFiltrado carta(s))",
                color = Color(0xFF38BDF8),
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.semantics { heading() }
            )

            // Linha 1 de filtros rápidos
            val linha1 = buildList {
                add(FiltroBaralhoYugioh.TODAS to "Todas")
                if (incluirBotaoNoBaralho) {
                    add(FiltroBaralhoYugioh.SOMENTE_NO_BARALHO to "No Baralho")
                }
                add(FiltroBaralhoYugioh.TODOS_MONSTROS to "Monstros")
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                linha1.forEach { (filtro, rotulo) ->
                    BotaoFiltroCartaAcessivel(
                        filtro = filtro,
                        rotulo = rotulo,
                        ativo = filtroAtual == filtro,
                        qtdCartas = filtro.aplicar(cartasBase, idsNoBaralho).size,
                        audioVoz = audioVoz,
                        onClick = { aoSelecionarFiltro(filtro) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Linha 2 de filtros rápidos
            val linha2 = buildList {
                add(FiltroBaralhoYugioh.TODAS_MAGIAS to "Magias")
                add(FiltroBaralhoYugioh.TODAS_ARMADILHAS to "Armadilhas")
                if (incluirDeckAdicional) {
                    add(FiltroBaralhoYugioh.TODO_DECK_ADICIONAL to "Deck Adicional")
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                linha2.forEach { (filtro, rotulo) ->
                    BotaoFiltroCartaAcessivel(
                        filtro = filtro,
                        rotulo = rotulo,
                        ativo = filtroAtual == filtro,
                        qtdCartas = filtro.aplicar(cartasBase, idsNoBaralho).size,
                        audioVoz = audioVoz,
                        onClick = { aoSelecionarFiltro(filtro) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Botão expansível para escolher entre TODOS os tipos e subtipos oficiais de cartas do Yu-Gi-Oh!
            Button(
                onClick = {
                    aoAlternarExpandirSubtipos()
                    val msg = if (!expandidoSubtipos) {
                        "Lista de filtros específicos aberta. Escolha entre Monstros Normais, Efeito, Ritual, Pêndulo, Fusão, Sincro, Xyz, Link, Virar, Toon, Espírito, União, Gêmeos, Reguladores, todos os 6 tipos de Magia e todos os 3 tipos de Armadilha."
                    } else {
                        "Lista de filtros específicos recolhida. Filtro ativo: ${filtroAtual.nomeExibicao}."
                    }
                    audioVoz.tocarNavegar()
                    audioVoz.falar(msg, interromper = true)
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (expandidoSubtipos) Color(0xFF0369A1) else Color(0xFF1E293B),
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .border(1.dp, Color(0xFF38BDF8), RoundedCornerShape(10.dp))
                    .semantics(mergeDescendants = true) {
                        contentDescription = if (expandidoSubtipos) {
                            "Ocultar tipos específicos de cartas. Filtro atual: ${filtroAtual.nomeExibicao} com $totalFiltrado cartas."
                        } else {
                            "Mostrar todos os tipos específicos de cartas do Yu-Gi-Oh! (Normal, Efeito, Ritual, Fusão, Sincro, Xyz, Pêndulo, Link, Virar, Toon, Espírito, União, Gêmeos, Regulador, Magias e Armadilhas). Filtro atual: ${filtroAtual.nomeExibicao}."
                        }
                        stateDescription = if (expandidoSubtipos) "Expandido" else "Recolhido"
                        role = Role.Button
                    }
            ) {
                Text(
                    text = if (expandidoSubtipos) "Ocultar Tipos Específicos (Atual: ${filtroAtual.nomeExibicao})" else "Escolher Tipo Específico de Carta (Todos os Tipos)",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clearAndSetSemantics {}
                )
            }

            if (expandidoSubtipos) {
                val gruposParaExibir = listOf(
                    GrupoFiltroBaralhoYugioh.MONSTROS to listOf(
                        FiltroBaralhoYugioh.MONSTRO_NORMAL,
                        FiltroBaralhoYugioh.MONSTRO_EFEITO,
                        FiltroBaralhoYugioh.MONSTRO_RITUAL,
                        FiltroBaralhoYugioh.MONSTRO_PENDULO
                    ),
                    GrupoFiltroBaralhoYugioh.DECK_ADICIONAL to if (incluirDeckAdicional) {
                        listOf(
                            FiltroBaralhoYugioh.MONSTRO_FUSAO,
                            FiltroBaralhoYugioh.MONSTRO_SINCRO,
                            FiltroBaralhoYugioh.MONSTRO_XYZ,
                            FiltroBaralhoYugioh.MONSTRO_LINK
                        )
                    } else emptyList(),
                    GrupoFiltroBaralhoYugioh.HABILIDADES to listOf(
                        FiltroBaralhoYugioh.HABILIDADE_VIRAR,
                        FiltroBaralhoYugioh.HABILIDADE_TOON,
                        FiltroBaralhoYugioh.HABILIDADE_ESPIRITO,
                        FiltroBaralhoYugioh.HABILIDADE_UNIAO,
                        FiltroBaralhoYugioh.HABILIDADE_GEMEOS,
                        FiltroBaralhoYugioh.HABILIDADE_REGULADOR,
                        FiltroBaralhoYugioh.DEUSES_EGIPCIOS
                    ),
                    GrupoFiltroBaralhoYugioh.MAGIAS to listOf(
                        FiltroBaralhoYugioh.MAGIA_NORMAL,
                        FiltroBaralhoYugioh.MAGIA_RAPIDA,
                        FiltroBaralhoYugioh.MAGIA_CONTINUA,
                        FiltroBaralhoYugioh.MAGIA_EQUIPAMENTO,
                        FiltroBaralhoYugioh.MAGIA_CAMPO,
                        FiltroBaralhoYugioh.MAGIA_RITUAL
                    ),
                    GrupoFiltroBaralhoYugioh.ARMADILHAS to listOf(
                        FiltroBaralhoYugioh.ARMADILHA_NORMAL,
                        FiltroBaralhoYugioh.ARMADILHA_CONTINUA,
                        FiltroBaralhoYugioh.ARMADILHA_RESPOSTA
                    )
                )

                gruposParaExibir.forEach { (grupo, listaFiltros) ->
                    if (listaFiltros.isNotEmpty()) {
                        Text(
                            text = grupo.nomeExibicao.uppercase(),
                            color = Color(0xFFFFD54F),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .padding(top = 4.dp)
                                .semantics { heading() }
                        )
                        listaFiltros.chunked(2).forEach { par ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                par.forEach { filtro ->
                                    val qtd = filtro.aplicar(cartasBase, idsNoBaralho).size
                                    BotaoFiltroCartaAcessivel(
                                        filtro = filtro,
                                        rotulo = "${filtro.nomeExibicao} ($qtd)",
                                        ativo = filtroAtual == filtro,
                                        qtdCartas = qtd,
                                        audioVoz = audioVoz,
                                        onClick = { aoSelecionarFiltro(filtro) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BotaoFiltroCartaAcessivel(
    filtro: FiltroBaralhoYugioh,
    rotulo: String,
    ativo: Boolean,
    qtdCartas: Int,
    audioVoz: GerenciadorAudioVoz,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = {
            onClick()
            audioVoz.tocarNavegar()
            audioVoz.falar("Filtro selecionado: ${filtro.nomeExibicao}. $qtdCartas carta(s) encontrada(s).", interromper = true)
        },
        colors = ButtonDefaults.buttonColors(
            containerColor = if (ativo) Color(0xFF1D4ED8) else Color(0xFF1E293B),
            contentColor = Color.White
        ),
        shape = RoundedCornerShape(10.dp),
        modifier = modifier
            .height(48.dp)
            .border(
                width = if (ativo) 2.dp else 1.dp,
                color = if (ativo) Color(0xFFFFD54F) else Color(0xFF334155),
                shape = RoundedCornerShape(10.dp)
            )
            .semantics(mergeDescendants = true) {
                contentDescription = "Filtrar por ${filtro.nomeExibicao}. $qtdCartas carta(s) disponível(is)."
                selected = ativo
                if (ativo) stateDescription = "Selecionado"
                role = Role.Button
            }
    ) {
        Text(
            text = rotulo,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 2,
            modifier = Modifier.clearAndSetSemantics {}
        )
    }
}

/**
 * Tela completa e acessível para o jogador montar seu próprio baralho do zero ou personalizar um deck,
 * com suporte a Deck Principal (20 a 60), Deck Adicional (até 15) e filtros por TODOS os tipos de cartas.
 */
@Composable
fun SecaoMontadorBaralhoYugioh(
    estado: EstadoYugiohLuna,
    nomeJogador: String,
    audioVoz: GerenciadorAudioVoz
) {
    val totalMain = estado.idsCartasDeckPersonalizado.size
    val totalExtra = estado.idsCartasExtraDeckPersonalizado.size
    val pronto = totalMain in PartidaYugiohLuna.MIN_CARTAS_DECK..PartidaYugiohLuna.MAX_CARTAS_DECK
    val tituloTela = if (estado.editandoBaralhoProprio) {
        "MONTAR MEU BARALHO PRÓPRIO"
    } else {
        "PERSONALIZAR BARALHO"
    }

    Text(
        text = "$tituloTela — Principal: $totalMain/${PartidaYugiohLuna.MAX_CARTAS_DECK} | Adicional: $totalExtra/${PartidaYugiohLuna.MAX_CARTAS_EXTRA_DECK}",
        color = Color(0xFFFFD54F),
        fontSize = 18.sp,
        fontWeight = FontWeight.ExtraBold,
        modifier = Modifier.semantics { heading() }
    )
    Text(
        text = "Deck Principal: mínimo ${PartidaYugiohLuna.MIN_CARTAS_DECK} e máximo ${PartidaYugiohLuna.MAX_CARTAS_DECK} cartas (até 3 cópias; 1 cópia para cartas Limitadas). Deck Adicional: até ${PartidaYugiohLuna.MAX_CARTAS_EXTRA_DECK} monstros de Fusão, Sincro, Xyz e Link. Total no catálogo: ${CatalogoYugiohLuna.todasAsCartas.size} cartas oficiais.",
        color = Color(0xFFCBD5E1),
        fontSize = 13.sp
    )

    // Botão Salvar e Voltar para Iniciar Duelo
    Button(
        onClick = { estado.concluirMontadorBaralho(nomeJogador, audioVoz) },
        colors = ButtonDefaults.buttonColors(
            containerColor = if (pronto) Color(0xFF15803D) else Color(0xFF475569),
            contentColor = Color.White
        ),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .border(2.dp, if (pronto) Color(0xFF86EFAC) else Color(0xFF94A3B8), RoundedCornerShape(12.dp))
            .semantics(mergeDescendants = true) {
                contentDescription = if (pronto) {
                    "Salvar baralho com $totalMain cartas no Deck Principal e $totalExtra no Deck Adicional e voltar para iniciar o duelo."
                } else {
                    "Baralho incompleto: você tem $totalMain cartas no Deck Principal e precisa de pelo menos ${PartidaYugiohLuna.MIN_CARTAS_DECK} para salvar e duelar."
                }
                role = Role.Button
            }
    ) {
        Text(
            text = if (pronto) "Salvar Baralho e Voltar para Duelar ($totalMain + $totalExtra)" else "Adicione ao menos ${PartidaYugiohLuna.MIN_CARTAS_DECK} cartas (Atual: $totalMain)",
            fontSize = 15.sp,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.clearAndSetSemantics {}
        )
    }

    // Linha de controles rápidos: Ouvir Resumo + Limpar (Montar do Zero) + Voltar sem salvar
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Button(
            onClick = {
                val resumo = estado.resumirComposicaoMontador()
                estado.ultimaNarracao = resumo
                audioVoz.tocarConfirmar()
                audioVoz.falar(resumo, interromper = true)
            },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1D4ED8), contentColor = Color.White),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
                .weight(1f)
                .height(48.dp)
                .semantics(mergeDescendants = true) {
                    contentDescription = "Ouvir resumo completo da composição do baralho"
                    role = Role.Button
                }
        ) {
            Text("Ouvir Resumo", fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clearAndSetSemantics {})
        }

        Button(
            onClick = { estado.limparBaralhoNoMontador(audioVoz) },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF991B1B), contentColor = Color.White),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
                .weight(1f)
                .height(48.dp)
                .semantics(mergeDescendants = true) {
                    contentDescription = "Esvaziar baralho atual para montar um baralho do zero"
                    role = Role.Button
                }
        ) {
            Text("Montar do Zero", fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clearAndSetSemantics {})
        }
    }

    // Painel Completo de Filtros por Tipo de Carta
    val todosIdsAtual = estado.idsCartasDeckPersonalizado + estado.idsCartasExtraDeckPersonalizado
    PainelFiltroTiposCartasYugioh(
        cartasBase = CatalogoYugiohLuna.todasAsCartas,
        idsNoBaralho = todosIdsAtual,
        filtroAtual = estado.filtroMontadorAtual,
        expandidoSubtipos = estado.mostrarSubtiposMontador,
        incluirBotaoNoBaralho = true,
        incluirDeckAdicional = true,
        audioVoz = audioVoz,
        aoSelecionarFiltro = { novoFiltro ->
            estado.filtroMontadorAtual = novoFiltro
            estado.versao++
        },
        aoAlternarExpandirSubtipos = {
            estado.mostrarSubtiposMontador = !estado.mostrarSubtiposMontador
            estado.versao++
        }
    )

    val cartasExibidas = estado.filtroMontadorAtual.aplicar(CatalogoYugiohLuna.todasAsCartas, todosIdsAtual)

    if (cartasExibidas.isEmpty()) {
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "Nenhuma carta encontrada neste filtro. Selecione outro tipo de carta acima.",
                color = Color(0xFFCBD5E1),
                fontSize = 14.sp,
                modifier = Modifier.padding(14.dp)
            )
        }
    } else {
        cartasExibidas.forEach { carta ->
            val copias = estado.contarCopiasNoDeck(carta.id)
            val limite = if (carta.pertenceAoDeckAdicional) carta.limiteCopiasNoDeckAdicional else carta.limiteCopiasNoDeck
            val destinoTxt = if (carta.pertenceAoDeckAdicional) "Deck Adicional" else "Deck Principal"
            val habTxt = carta.obterRotuloHabilidades().let { if (it.isNotBlank()) " | $it" else "" }
            val tipoMonstroTxt = if (carta.tipoMonstro != TipoMonstroYugioh.NENHUM) " | ${carta.tipoMonstro.nomeExibicao}" else ""

            key(carta.id) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            width = if (copias > 0) 2.dp else 1.dp,
                            color = if (copias > 0) Color(0xFFFFD54F) else Color(0xFF334155),
                            shape = RoundedCornerShape(12.dp)
                        )
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "${carta.resumoCurto()} — No $destinoTxt: $copias de $limite",
                            color = if (copias > 0) Color(0xFFFFD54F) else Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${carta.categoriaOficial.nomeExibicao}$tipoMonstroTxt$habTxt",
                            color = Color(0xFF38BDF8),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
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
                                onClick = { estado.adicionarCartaAoDeck(carta, audioVoz) },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF15803D), contentColor = Color.White),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .semantics(mergeDescendants = true) {
                                        contentDescription = "Adicionar 1 cópia de ${carta.nome} ao $destinoTxt. Atualmente $copias de $limite permitida(s). ${carta.falarCompleta()}"
                                        role = Role.Button
                                    }
                            ) {
                                Text("+1 no $destinoTxt", fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clearAndSetSemantics {})
                            }
                            Button(
                                onClick = { estado.removerCartaDoDeck(carta, audioVoz) },
                                enabled = copias > 0,
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF991B1B), contentColor = Color.White),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .semantics(mergeDescendants = true) {
                                        contentDescription = "Remover 1 cópia de ${carta.nome} do $destinoTxt. Atualmente $copias no baralho."
                                        role = Role.Button
                                    }
                            ) {
                                Text("-1 do Baralho", fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clearAndSetSemantics {})
                            }
                        }
                    }
                }
            }
        }
    }
}
