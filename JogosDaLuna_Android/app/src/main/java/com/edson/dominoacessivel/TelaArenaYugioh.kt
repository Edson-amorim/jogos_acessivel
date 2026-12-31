package com.edson.dominoacessivel

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.CoroutineScope

@Composable
internal fun SecaoArenaDueloYugioh(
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
    } else if (estado.modoJogo == ModoJogoYugioh.TORNEIO_CARREIRA) {
        val faseCarreira = estado.chaveCarreira?.faseAtual()
        if (faseCarreira != null) {
            val premioVitoria = GeradorTorneioCarreiraYugioh.calcularPremioMoedas(
                fase = faseCarreira.numeroFase,
                venceu = true,
                oponenteEhLuna = faseCarreira.ehLuna
            )
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (faseCarreira.ehLuna) Color(0xFF831843) else Color(0xFF0C4A6E)
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        2.dp,
                        if (faseCarreira.ehLuna) Color(0xFFF472B6) else Color(0xFF38BDF8),
                        RoundedCornerShape(10.dp)
                    )
                    .semantics(mergeDescendants = true) {
                        contentDescription = "Torneio Carreira: ${faseCarreira.nomeFaseTexto()}. Oponente: ${faseCarreira.nomeOponente}.${if (faseCarreira.ehLuna) " Atenção: você sorteou a Luna com inteligência avançada nesta rodada!" else ""} Prêmio por vitória: $premioVitoria Moedas de Duelo."
                    }
            ) {
                Text(
                    text = if (faseCarreira.ehLuna)
                        "TORNEIO CARREIRA — ${faseCarreira.nomeFaseCurto().uppercase()}: CONTRA LUNA INTELIGENTE (PRÊMIO: $premioVitoria MD)"
                    else
                        "TORNEIO CARREIRA — ${faseCarreira.nomeFaseCurto().uppercase()} (PRÊMIO: $premioVitoria MD)",
                    color = Color(0xFFFFD54F),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp, horizontal = 10.dp)
                        .clearAndSetSemantics {}
                )
            }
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
        val monstrosEmCampo = p.monstrosJogador.count { !it.ehMensagemEspiritualMonstro }
        val monstrosRivalReais = p.monstrosOponente.count { !it.ehMensagemEspiritualMonstro }
        val demoniosNoCem = p.cemiterioJogador.count { it.tipo == TipoCartaYugioh.MONSTRO && it.tipoMonstro == TipoMonstroYugioh.DEMONIO }
        val statusTributoTxt = when {
            carta.ehMensagemEspiritual -> " [Carta real do Tabuleiro do Destino: entra automaticamente pelo Tabuleiro]"
            carta.tipo != TipoCartaYugioh.MONSTRO -> ""
            carta.ehRitual -> " [Monstro de Ritual: ative sua Magia de Ritual na mão]"
            carta.codigoEfeito == "NECROFEAR" -> if (demoniosNoCem >= 3) " [Invocação-Especial pronta: $demoniosNoCem/3 Demônios no Cemitério]" else " [Exige banir 3 Demônios do Cemitério: $demoniosNoCem/3]"
            carta.codigoEfeito == "IRMAS_HARPIA" -> " [Só entra com Egoísta Elegante e Dama Harpia em campo]"
            carta.codigoEfeito == "LAVA_GOLEM" -> if (monstrosRivalReais >= 2) " [Pronto: tributa 2 do oponente]" else " [Exige 2 monstros do oponente: $monstrosRivalReais/2]"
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
                if (cartaSelecionada.ehPendulo && p.zonasMagiaArmadilhaJogador.count { it.ehEscalaPendulo } < 2 && p.zonasMagiaArmadilhaJogador.size < PartidaYugiohLuna.MAX_ZONAS_MAGIA_ARMADILHA) {
                    Button(
                        onClick = { estado.ativarEscalaPenduloJogador(audioVoz) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F766E), contentColor = Color.White),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .semantics(mergeDescendants = true) {
                                contentDescription = "Ativar ${cartaSelecionada.nome} como Escala Pêndulo ${cartaSelecionada.escalaPendulo} na Zona de Magia"
                                role = Role.Button
                            }
                    ) {
                        Text("ATIVAR ESCALA PÊNDULO ${cartaSelecionada.escalaPendulo}: ${cartaSelecionada.nome}", fontSize = 14.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clearAndSetSemantics {})
                    }
                }
                if (cartaSelecionada.codigoEfeito == "LAVA_GOLEM") {
                    val podeGolem = p.monstrosOponente.count { !it.ehMensagemEspiritualMonstro } >= 2 && !p.invocacaoNormalUsadaNoTurno && p.faseAtual == FaseTurnoYugioh.FASE_PRINCIPAL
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
                    val podeNecro = demoniosCem >= 3 && p.monstrosJogador.size < p.limiteZonasMonstro(true) && p.faseAtual == FaseTurnoYugioh.FASE_PRINCIPAL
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
                        val tributaveisCampoJog = p.monstrosJogador.filter { !it.ehMensagemEspiritualMonstro }
                        val temMonstrosSuficientes = tributaveisCampoJog.size >= tribs
                        if (temMonstrosSuficientes) {
                            val sacrificadosNomes = tributaveisCampoJog.sortedBy { it.atkAtual }.take(tribs).joinToString(" e ") { it.cartaBase.nome }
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
                val ehRemocaoBackrow = cartaSelecionada.codigoEfeito in setOf("MAGIA_MST", "MAGIA_REMOVER_ARMADILHA", "MAGIA_DESFAZER_MAGIA", "MAGIA_CICLONE_COSMICO")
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

    // 3.6. Invocações Sincro, Xyz, Link, Pêndulo e Efeitos Xyz disponíveis
    val naFasePrincipalExtra = p.faseAtual == FaseTurnoYugioh.FASE_PRINCIPAL && p.vezDoJogador
    if (naFasePrincipalExtra) {
        val faixaPendulo = p.obterFaixaEscalaPendulo(paraJogador = true)
        if (faixaPendulo != null && !p.usouInvocacaoPenduloNoTurno) {
            Button(
                onClick = { estado.executarInvocacaoPenduloJogador(audioVoz) },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0D9488), contentColor = Color.White),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .semantics(mergeDescendants = true) {
                        contentDescription = "Realizar Invocação-Pêndulo de monstros da mão de Nível ${faixaPendulo.first} até ${faixaPendulo.second}"
                        role = Role.Button
                    }
            ) {
                Text("INVOCAÇÃO-PÊNDULO (NÍVEIS ${faixaPendulo.first} A ${faixaPendulo.second})", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.clearAndSetSemantics {})
            }
        }

        val sincrosDisp = p.obterSincrosPossiveis(paraJogador = true)
        sincrosDisp.forEach { sincro ->
            Button(
                onClick = { estado.executarSincroJogador(sincro, audioVoz) },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF334155), contentColor = Color.White),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .border(2.dp, Color(0xFFE2E8F0), RoundedCornerShape(12.dp))
                    .semantics(mergeDescendants = true) {
                        contentDescription = "Invocação-Sincro disponível: invocar ${sincro.nome}, Nível ${sincro.nivel}, ${sincro.atk} de Ataque"
                        role = Role.Button
                    }
            ) {
                Text("INVOCAÇÃO-SINCRO: ${sincro.nome} (${sincro.atk} ATK)", fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.clearAndSetSemantics {})
            }
        }

        val xyzDisp = p.obterXyzPossiveis(paraJogador = true)
        xyzDisp.forEach { xyz ->
            Button(
                onClick = { estado.executarXyzJogador(xyz, audioVoz) },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E1B4B), contentColor = Color.White),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .border(2.dp, Color(0xFFFACC15), RoundedCornerShape(12.dp))
                    .semantics(mergeDescendants = true) {
                        contentDescription = "Invocação-Xyz disponível: invocar ${xyz.nome}, Classe ${xyz.classeXyz}, ${xyz.atk} de Ataque"
                        role = Role.Button
                    }
            ) {
                Text("INVOCAÇÃO-XYZ: ${xyz.nome} (CLASSE ${xyz.classeXyz})", fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.clearAndSetSemantics {})
            }
        }

        val linksDisp = p.obterLinksPossiveis(paraJogador = true)
        linksDisp.forEach { link ->
            Button(
                onClick = { estado.executarLinkJogador(link, audioVoz) },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E3A8A), contentColor = Color.White),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .border(2.dp, Color(0xFF38BDF8), RoundedCornerShape(12.dp))
                    .semantics(mergeDescendants = true) {
                        contentDescription = "Invocação-Link disponível: invocar ${link.nome}, Link-${link.valorLink}, ${link.atk} de Ataque"
                        role = Role.Button
                    }
            ) {
                Text("INVOCAÇÃO-LINK: ${link.nome} (LINK-${link.valorLink})", fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.clearAndSetSemantics {})
            }
        }

        val xyzComEfeito = p.monstrosJogador.firstOrNull {
            !it.oculto && it.cartaBase.ehXyz && it.materiasXyz > 0 && !it.usouEfeitoNesteTurno &&
                it.cartaBase.codigoEfeito in setOf(
                    "XYZ_REBELLION", "XYZ_LEVIATHAN", "XYZ_101",
                    "XYZ_ZEUS", "XYZ_CYBER_NOVA", "XYZ_GUSTAV_MAX", "XYZ_CASTEL"
                )
        }
        if (xyzComEfeito != null) {
            Button(
                onClick = { estado.usarEfeitoXyzJogador(audioVoz) },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4C1D95), contentColor = Color.White),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .semantics(mergeDescendants = true) {
                        contentDescription = "Ativar efeito Xyz de ${xyzComEfeito.cartaBase.nome}, desassociando 1 matéria Xyz (${xyzComEfeito.materiasXyz} restante)"
                        role = Role.Button
                    }
            ) {
                Text("EFEITO XYZ: ${xyzComEfeito.cartaBase.nome} (${xyzComEfeito.materiasXyz} MATÉRIA)", fontSize = 14.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clearAndSetSemantics {})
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

    val monstroUniao = p.monstrosJogador.firstOrNull { !it.oculto && it.cartaBase.codigoEfeito == "UNIAO_MECH" }
    if (monstroUniao != null && p.monstrosJogador.any { it !== monstroUniao && !it.oculto && it.cartaBase.tipoMonstro == TipoMonstroYugioh.MAQUINA }) {
        val podeUsar = naFasePrincipal && !monstroUniao.usouEfeitoNesteTurno
        Button(
            onClick = { estado.usarEfeitoUniaoMechJogador(audioVoz) },
            enabled = podeUsar,
            colors = ButtonDefaults.buttonColors(containerColor = if (podeUsar) Color(0xFF0F766E) else Color(0xFF475569), contentColor = Color.White),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .semantics(mergeDescendants = true) {
                    contentDescription = "Ativar efeito União de Plataforma de Suporte Mecânico Pesado: conceder mais 500 de Ataque e 500 de Defesa permanentes a 1 monstro Máquina seu"
                    role = Role.Button
                }
        ) {
            Text("EFEITO UNIÃO (+500 ATK / +500 DEF EM MÁQUINA)", fontSize = 14.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clearAndSetSemantics {})
        }
    }

    val monstroCiberso = p.monstrosJogador.firstOrNull { !it.oculto && it.cartaBase.codigoEfeito == "MAGO_CIBERSO" }
    if (monstroCiberso != null && p.monstrosOponente.any { !it.oculto && it.emAtaque && !it.cartaBase.ehLink && p.podeSerAlvoDeEfeito(it) }) {
        val podeUsar = naFasePrincipal && !monstroCiberso.usouEfeitoNesteTurno
        Button(
            onClick = { estado.usarEfeitoMagoCibersoJogador(audioVoz) },
            enabled = podeUsar,
            colors = ButtonDefaults.buttonColors(containerColor = if (podeUsar) Color(0xFF1D4ED8) else Color(0xFF475569), contentColor = Color.White),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .semantics(mergeDescendants = true) {
                    contentDescription = "Ativar efeito de Mago Ciberso: mudar 1 monstro em Posição de Ataque do oponente para Defesa"
                    role = Role.Button
                }
        ) {
            Text("EFEITO MAGO CIBERSO (VIRAR ALVO PARA DEFESA)", fontSize = 14.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clearAndSetSemantics {})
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

    val atacantesDisponiveis = p.monstrosJogador.filter { !it.ehMensagemEspiritualMonstro && it.emAtaque && !it.jaAtacouNesteTurno && !it.bloqueadoAtacarNesteTurno }
    val alvosOponenteAtacaveis = p.monstrosOponente.filter { !it.ehMensagemEspiritualMonstro }
    val proximoAtacante = p.obterProximoMonstroAtacanteJogador()
    val alvoSelecionado = p.obterAlvoAtaqueOponenteAtual()

    if (atacantesDisponiveis.size > 1 || alvosOponenteAtacaveis.size > 1) {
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
            if (alvosOponenteAtacaveis.size > 1) {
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
                    Text("Trocar Alvo (${p.indiceAlvoAtaqueSelecionado.coerceIn(0, alvosOponenteAtacaveis.lastIndex) + 1}/${alvosOponenteAtacaveis.size})", fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clearAndSetSemantics {})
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
            if (estado.modoJogo == ModoJogoYugioh.TORNEIO_CARREIRA) {
                estado.subTela = SubTelaYugioh.CARREIRA_HUB
                val msg = "Saindo do duelo. Voltando para o painel do Torneio Carreira."
                estado.ultimaNarracao = msg
                audioVoz.falar(msg, interromper = true)
            } else {
                estado.subTela = SubTelaYugioh.ESCOLHA_DECK
                val msg = "Saindo do duelo. Voltando para a seleção de Decks."
                estado.ultimaNarracao = msg
                audioVoz.falar(msg, interromper = true)
            }
        },
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF475569)),
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .semantics(mergeDescendants = true) {
                contentDescription = if (estado.modoJogo == ModoJogoYugioh.TORNEIO_CARREIRA)
                    "Sair da Arena e voltar ao painel do Torneio Carreira"
                else
                    "Trocar de Deck e sair da Arena"
                role = Role.Button
            }
    ) {
        Text(
            text = if (estado.modoJogo == ModoJogoYugioh.TORNEIO_CARREIRA)
                "Sair da Arena / Painel da Carreira"
            else
                "Trocar de Deck / Sair da Arena",
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.clearAndSetSemantics {}
        )
    }
}

