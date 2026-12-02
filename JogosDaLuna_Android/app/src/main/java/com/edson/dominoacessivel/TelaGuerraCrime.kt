package com.edson.dominoacessivel

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

enum class SubTelaGuerra {
    VISAO_GERAL,
    TRABALHO,
    MERCADO_NEGRO,
    MAPA_GUERRA,
    PLANEJAR_ATAQUE,
    DIPLOMACIA_BLUETOOTH,
    RELATORIO_BATALHA,
    FIM_JOGO
}

@Composable
fun TelaGuerraCrime(
    estadoGuerra: EstadoGuerraCrime,
    audioVoz: GerenciadorAudioVoz,
    gerenciadorBt: GerenciadorBluetoothDuelo,
    nomeJogador: String,
    aoVoltarMenu: () -> Unit
) {
    var subTela by remember { mutableStateOf(SubTelaGuerra.VISAO_GERAL) }
    var cidadeSelecionadaId by remember { mutableIntStateOf(1) }
    var soldadosAtaque by remember { mutableIntStateOf(5) }
    var helicopterosAtaque by remember { mutableIntStateOf(1) }
    var tanquesAtaque by remember { mutableIntStateOf(1) }
    var taticaAtaque by remember { mutableStateOf(TaticaBatalha.ASSALTO_TERRESTRE) }
    var mensagemFeedback by remember { mutableStateOf("Comandante $nomeJogador, suas tropas aguardam ordens no Quartel-General.") }

    val corFundo = Color(0xFF090D16)
    val corCard = Color(0xFF131D2E)
    val corAmarelo = Color(0xFFFFD54F)
    val corAzul = Color(0xFF38BDF8)
    val corVerde = Color(0xFF22C55E)
    val corVermelho = Color(0xFFEF4444)

    // Configurar listener Bluetooth para comandos de Guerra
    LaunchedEffect(gerenciadorBt.estado) {
        estadoGuerra.conectadoBluetooth = gerenciadorBt.estado == EstadoBluetoothDuelo.CONECTADO
        estadoGuerra.nomeParceiroBt = gerenciadorBt.nomeDispositivoConectado ?: "Parceiro"

        gerenciadorBt.aoReceberComando = { cmd ->
            when {
                cmd.startsWith("GUERRA_PROPOR_ALIANCA") -> {
                    estadoGuerra.estadoAliancaBt = EstadoAliancaBluetooth.EM_ALIANCA
                    mensagemFeedback = "🤝 ${estadoGuerra.nomeParceiroBt} firmou uma ALIANÇA MILITAR com você via Bluetooth!"
                    audioVoz.falar(mensagemFeedback)
                    audioVoz.tocarConfirmar()
                }
                cmd.startsWith("GUERRA_TRAICAO") -> {
                    estadoGuerra.estadoAliancaBt = EstadoAliancaBluetooth.EM_GUERRA_TRAICAO
                    mensagemFeedback = "⚔️ TRAIÇÃO! ${estadoGuerra.nomeParceiroBt} ROMPEU a aliança e declarou guerra contra sua facção!"
                    audioVoz.falar(mensagemFeedback)
                    audioVoz.tocarTiro()
                }
                cmd.startsWith("GUERRA_ENVIAR_DINHEIRO:") -> {
                    val valor = cmd.substringAfter("GUERRA_ENVIAR_DINHEIRO:").toIntOrNull() ?: 2000
                    estadoGuerra.dinheiro += valor
                    mensagemFeedback = "💰 Seu aliado ${estadoGuerra.nomeParceiroBt} enviou R$ $valor em suprimentos para sua facção!"
                    audioVoz.falar(mensagemFeedback)
                    audioVoz.tocarMoeda()
                }
                cmd.startsWith("GUERRA_ENVIAR_TROPAS:") -> {
                    val qtd = cmd.substringAfter("GUERRA_ENVIAR_TROPAS:").toIntOrNull() ?: 3
                    estadoGuerra.soldados += qtd
                    estadoGuerra.pistolas += qtd
                    mensagemFeedback = "🎖️ Seu aliado enviou $qtd soldados armados para reforçar suas linhas de frente!"
                    audioVoz.falar(mensagemFeedback)
                    audioVoz.tocarConfirmar()
                }
                cmd.startsWith("GUERRA_CIDADE_TOMADA:") -> {
                    val idCid = cmd.substringAfter("GUERRA_CIDADE_TOMADA:").toIntOrNull() ?: 1
                    val idxCid = estadoGuerra.cidades.indexOfFirst { it.id == idCid }
                    if (idxCid >= 0) {
                        val c = estadoGuerra.cidades[idxCid]
                        estadoGuerra.cidades[idxCid] = c.copy(dominadaPor = "Aliado", soldadosDefesa = 0)
                        mensagemFeedback = "O parceiro ${estadoGuerra.nomeParceiroBt} conquistou ${c.nome} para a nossa aliança!"
                        audioVoz.falar(mensagemFeedback)
                        audioVoz.tocarVitoria()
                        estadoGuerra.verificarCondicaoVitoria()
                    }
                }
            }
        }
    }

    LaunchedEffect(estadoGuerra.vitoriaGuerra) {
        if (estadoGuerra.vitoriaGuerra) {
            subTela = SubTelaGuerra.FIM_JOGO
            audioVoz.tocarCampeao()
            audioVoz.falar("Vitória absoluta! Todas as cidades foram conquistadas! Você se tornou o temido e supremo Rei do Crime!")
        }
    }

    LaunchedEffect(estadoGuerra.derrotaGuerra) {
        if (estadoGuerra.derrotaGuerra) {
            subTela = SubTelaGuerra.FIM_JOGO
            audioVoz.tocarDerrota()
            audioVoz.falar("Derrota! Suas tropas foram exterminadas e seus fundos acabaram. As facções rivais tomaram o controle total.")
        }
    }

    val scroll = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(corFundo)
            .padding(16.dp)
            .verticalScroll(scroll),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Cabeçalho Principal
        Text(
            text = "🎖️ GUERRA: REI DO CRIME",
            color = corAmarelo,
            fontSize = 24.sp,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center,
            modifier = Modifier.semantics {
                heading()
                contentDescription = "Guerra: Rei do Crime"
            }
        )

        Text(
            text = "Comandante: $nomeJogador | Turno: ${estadoGuerra.turnoAtual}",
            color = Color.White,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold
        )

        // Painel de Recursos Rápidos
        Card(
            colors = CardDefaults.cardColors(containerColor = corCard),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(2.dp, corAzul, RoundedCornerShape(12.dp))
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "💰 Dinheiro: R$ ${estadoGuerra.dinheiro} | 🎖️ Soldados: ${estadoGuerra.soldados}",
                    color = corAmarelo,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "🚁 Helicóptero: ${estadoGuerra.helicopteros} | 🛡️ Tanque: ${estadoGuerra.tanques}",
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "🔫 Armas: ${estadoGuerra.pistolas} Pistolas, ${estadoGuerra.fuzis} Fuzis, ${estadoGuerra.rpgs} RPGs, ${estadoGuerra.coletes} Coletes, ${estadoGuerra.drones} Drones",
                    color = Color(0xFFCBD5E1),
                    fontSize = 13.sp
                )
                val procuradoTexto = if (estadoGuerra.estrelasPolicial > 0) "⭐".repeat(estadoGuerra.estrelasPolicial) else "Nenhuma (Ficha Limpa)"
                Text(
                    text = "🚨 Procurado da Polícia: $procuradoTexto",
                    color = if (estadoGuerra.estrelasPolicial >= 3) corVermelho else Color(0xFF94A3B8),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Mensagem de Status e Feedback
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = mensagemFeedback,
                color = Color(0xFFFEF08A),
                fontSize = 14.sp,
                modifier = Modifier.padding(10.dp)
            )
        }

        // Conteúdo conforme a SubTela selecionada
        when (subTela) {
            SubTelaGuerra.VISAO_GERAL -> {
                Text(
                    text = "CENTRAL DE COMANDO TÁTICO",
                    color = corAzul,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )

                BotaoAcessivel(
                    titulo = "💼 1. Trabalhar & Gerar Dinheiro",
                    descricao = "Faça fretes, contrabando no porto, extorsão ou assalto ao carro-forte.",
                    corFundo = corAzul,
                    onClick = {
                        audioVoz.tocarNavegar()
                        subTela = SubTelaGuerra.TRABALHO
                        audioVoz.falar("Menu de Trabalhos e Operações. Escolha uma missão para arrecadar fundos.")
                    }
                )

                BotaoAcessivel(
                    titulo = "🛒 2. Mercado Negro & Armamento",
                    descricao = "Compre fuzis, RPGs, coletes, helicópteros, tanques e recrute tropas.",
                    corFundo = Color(0xFF0284C7),
                    onClick = {
                        audioVoz.tocarNavegar()
                        subTela = SubTelaGuerra.MERCADO_NEGRO
                        audioVoz.falar("Mercado Negro. Compre armamentos e reforços para suas forças.")
                    }
                )

                BotaoAcessivel(
                    titulo = "🗺️ 3. Mapa de Cidades & Invasões",
                    descricao = "Veja o mapa das 4 cidades, espione com drones e ataque com tanques e helicóptero.",
                    corFundo = Color(0xFFB45309),
                    onClick = {
                        audioVoz.tocarNavegar()
                        subTela = SubTelaGuerra.MAPA_GUERRA
                        audioVoz.falar("Mapa de Guerra. Veja as 4 cidades para conquistar.")
                    }
                )

                BotaoAcessivel(
                    titulo = "🤝 4. Diplomacia, Acordos & Bluetooth",
                    descricao = "Suborne policiais, faça pactos e gerencie sua aliança ou traição via Bluetooth.",
                    corFundo = Color(0xFF4338CA),
                    onClick = {
                        audioVoz.tocarNavegar()
                        subTela = SubTelaGuerra.DIPLOMACIA_BLUETOOTH
                        audioVoz.falar("Diplomacia e Alianças. Subornos e conexão com outro jogador.")
                    }
                )

                BotaoAcessivel(
                    titulo = "⏳ 5. Finalizar Turno & Coletar Renda",
                    descricao = "Receba a renda de suas cidades conquistadas e passe a rodada.",
                    corFundo = corVerde,
                    onClick = {
                        audioVoz.tocarConfirmar()
                        val res = estadoGuerra.finalizarTurno()
                        mensagemFeedback = res
                        audioVoz.falar(res)
                    }
                )

                Spacer(modifier = Modifier.height(10.dp))

                BotaoAcessivel(
                    titulo = "🔙 Voltar ao Menu Principal",
                    descricao = "Retorna para o menu de jogos da Luna.",
                    corFundo = Color(0xFF475569),
                    onClick = {
                        audioVoz.tocarNavegar()
                        aoVoltarMenu()
                    }
                )
            }

            SubTelaGuerra.TRABALHO -> {
                Text(
                    text = "💼 TRABALHOS & OPERAÇÕES NO SUBMUNDO",
                    color = corAmarelo,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                TipoTrabalho.entries.forEach { trabalho ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = corCard),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, corAzul, RoundedCornerShape(10.dp))
                            .padding(4.dp)
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(text = trabalho.titulo, color = corAmarelo, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Text(text = trabalho.descricao, color = Color.White, fontSize = 13.sp)
                            Text(
                                text = "Lucro: R$ ${trabalho.ganhoMin} a ${trabalho.ganhoMax} | Risco Polícia: ${trabalho.riscoPolicialPorcento}% | Exige: ${trabalho.soldadosNecessarios} soldados",
                                color = Color(0xFF93C5FD),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )

                            Button(
                                onClick = {
                                    val res = estadoGuerra.executarTrabalho(trabalho)
                                    mensagemFeedback = res
                                    if (res.contains("sucesso")) {
                                        audioVoz.tocarMoeda()
                                    } else {
                                        audioVoz.tocarErro()
                                    }
                                    audioVoz.falar(res)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = corVerde),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .semantics {
                                        contentDescription = "Executar ${trabalho.titulo}. Lucro de ${trabalho.ganhoMin} a ${trabalho.ganhoMax} reais."
                                        role = Role.Button
                                    }
                            ) {
                                Text(text = "Executar Operação", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                BotaoAcessivel(
                    titulo = "🔙 Voltar ao QG",
                    descricao = "Volta à visão geral do quartel-general.",
                    corFundo = Color(0xFF475569),
                    onClick = {
                        subTela = SubTelaGuerra.VISAO_GERAL
                        audioVoz.tocarNavegar()
                        audioVoz.falar("De volta ao Quartel-General.")
                    }
                )
            }

            SubTelaGuerra.MERCADO_NEGRO -> {
                Text(
                    text = "🛒 MERCADO NEGRO DE ARMAS & REFORÇOS",
                    color = corAmarelo,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                ItemMercado.entries.forEach { item ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = corCard),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, corAzul, RoundedCornerShape(10.dp))
                            .padding(4.dp)
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(text = item.titulo, color = corAmarelo, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                Text(text = "R$ ${item.preco}", color = corVerde, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                            }
                            Text(text = item.descricao, color = Color.White, fontSize = 13.sp)

                            Button(
                                onClick = {
                                    val (sucesso, msg) = estadoGuerra.comprarItem(item)
                                    mensagemFeedback = msg
                                    if (sucesso) {
                                        if (item == ItemMercado.HELICOPTERO_ATAQUE) audioVoz.tocarHelicoptero()
                                        else if (item == ItemMercado.TANQUE_GUERRA) audioVoz.tocarExplosao()
                                        else if (item == ItemMercado.FUZIL_ASSAUTO || item == ItemMercado.RPG_BAZUCA) audioVoz.tocarTiro()
                                        else audioVoz.tocarMoeda()
                                    } else {
                                        audioVoz.tocarErro()
                                    }
                                    audioVoz.falar(msg)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .semantics {
                                        contentDescription = "Comprar ${item.titulo} por ${item.preco} reais."
                                        role = Role.Button
                                    }
                            ) {
                                Text(text = "Comprar por R$ ${item.preco}", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                BotaoAcessivel(
                    titulo = "🔙 Voltar ao QG",
                    descricao = "Volta à visão geral do quartel-general.",
                    corFundo = Color(0xFF475569),
                    onClick = {
                        subTela = SubTelaGuerra.VISAO_GERAL
                        audioVoz.tocarNavegar()
                        audioVoz.falar("De volta ao Quartel-General.")
                    }
                )
            }

            SubTelaGuerra.MAPA_GUERRA -> {
                Text(
                    text = "🗺️ MAPA TÁTICO DAS CIDADES",
                    color = corAmarelo,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                estadoGuerra.cidades.forEach { cidade ->
                    val corStatus = when (cidade.dominadaPor) {
                        "Jogador" -> corVerde
                        "Aliado" -> Color(0xFF38BDF8)
                        else -> corVermelho
                    }

                    Card(
                        colors = CardDefaults.cardColors(containerColor = corCard),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(2.dp, corStatus, RoundedCornerShape(10.dp))
                            .padding(4.dp)
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "${cidade.nome} (${cidade.apelido})",
                                color = corAmarelo,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                            Text(
                                text = "Controle: ${cidade.dominadaPor} | Renda: R$ ${cidade.rendaPorTurno}/turno",
                                color = corStatus,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp
                            )
                            Text(text = cidade.descricao, color = Color(0xFFCBD5E1), fontSize = 12.sp)

                            if (cidade.espionada) {
                                Text(
                                    text = "🔍 Defesas Reveladas: ${cidade.soldadosDefesa} Soldados, ${cidade.fuzisDefesa} Fuzis, ${cidade.rpgsDefesa} RPGs, ${cidade.tanquesDefesa} Tanques, ${cidade.helicopterosDefesa} Helicópteros",
                                    color = Color(0xFFFDE047),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            } else {
                                Text(
                                    text = "❓ Defesas Ocultas. Use um Drone de Reconhecimento para espionar.",
                                    color = Color(0xFF94A3B8),
                                    fontSize = 12.sp
                                )
                            }

                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (!cidade.espionada && cidade.dominadaPor != "Jogador") {
                                    Button(
                                        onClick = {
                                            val (sucesso, msg) = estadoGuerra.espionarCidade(cidade.id)
                                            mensagemFeedback = msg
                                            if (sucesso) audioVoz.tocarConfirmar() else audioVoz.tocarErro()
                                            audioVoz.falar(msg)
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF475569)),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(text = "Espionar", fontSize = 13.sp)
                                    }
                                }

                                if (cidade.dominadaPor != "Jogador") {
                                    Button(
                                        onClick = {
                                            cidadeSelecionadaId = cidade.id
                                            soldadosAtaque = minOf(estadoGuerra.soldados, 8)
                                            helicopterosAtaque = estadoGuerra.helicopteros
                                            tanquesAtaque = estadoGuerra.tanques
                                            subTela = SubTelaGuerra.PLANEJAR_ATAQUE
                                            audioVoz.tocarNavegar()
                                            audioVoz.falar("Planejamento militar para atacar ${cidade.nome}. Ajuste soldados, veículos e a tática.")
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = corVermelho),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(text = "Planejar Invasão", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    }
                                }
                            }
                        }
                    }
                }

                BotaoAcessivel(
                    titulo = "🔙 Voltar ao QG",
                    descricao = "Volta à visão geral do quartel-general.",
                    corFundo = Color(0xFF475569),
                    onClick = {
                        subTela = SubTelaGuerra.VISAO_GERAL
                        audioVoz.tocarNavegar()
                        audioVoz.falar("De volta ao Quartel-General.")
                    }
                )
            }

            SubTelaGuerra.PLANEJAR_ATAQUE -> {
                val cidadeAlvo = estadoGuerra.cidades.find { it.id == cidadeSelecionadaId }
                Text(
                    text = "⚔️ PLANEJAR INVASÃO: ${cidadeAlvo?.nome}",
                    color = corVermelho,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                // Controle de Soldados
                Card(colors = CardDefaults.cardColors(containerColor = corCard), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Soldados para o Ataque: $soldadosAtaque (Disponíveis: ${estadoGuerra.soldados})",
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { if (soldadosAtaque > 1) soldadosAtaque -= 1 },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF334155))
                            ) { Text("- 1") }
                            Button(
                                onClick = { if (soldadosAtaque < estadoGuerra.soldados) soldadosAtaque += 1 },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF334155))
                            ) { Text("+ 1") }
                            Button(
                                onClick = { soldadosAtaque = estadoGuerra.soldados },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7))
                            ) { Text("Todos") }
                        }
                    }
                }

                // Controle de Helicópteros
                Card(colors = CardDefaults.cardColors(containerColor = corCard), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Helicópteros: $helicopterosAtaque (Disponíveis: ${estadoGuerra.helicopteros})",
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { if (helicopterosAtaque > 0) helicopterosAtaque -= 1 },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF334155))
                            ) { Text("- 1") }
                            Button(
                                onClick = { if (helicopterosAtaque < estadoGuerra.helicopteros) helicopterosAtaque += 1 },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF334155))
                            ) { Text("+ 1") }
                        }
                    }
                }

                // Controle de Tanques
                Card(colors = CardDefaults.cardColors(containerColor = corCard), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Tanques Blindados: $tanquesAtaque (Disponíveis: ${estadoGuerra.tanques})",
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { if (tanquesAtaque > 0) tanquesAtaque -= 1 },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF334155))
                            ) { Text("- 1") }
                            Button(
                                onClick = { if (tanquesAtaque < estadoGuerra.tanques) tanquesAtaque += 1 },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF334155))
                            ) { Text("+ 1") }
                        }
                    }
                }

                // Escolha da Tática
                Text(text = "Tática de Combate:", color = corAmarelo, fontWeight = FontWeight.Bold)
                TaticaBatalha.entries.forEach { tatica ->
                    val selecionada = taticaAtaque == tatica
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (selecionada) Color(0xFF1E3A8A) else corCard
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                2.dp,
                                if (selecionada) corAmarelo else Color.Transparent,
                                RoundedCornerShape(8.dp)
                            )
                    ) {
                        Button(
                            onClick = {
                                taticaAtaque = tatica
                                audioVoz.tocarNavegar()
                                audioVoz.falar("Tática selecionada: ${tatica.titulo}. ${tatica.descricao}")
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(4.dp)) {
                                Text(text = tatica.titulo, fontWeight = FontWeight.Bold, color = Color.White)
                                Text(text = tatica.descricao, fontSize = 12.sp, color = Color(0xFFE2E8F0))
                            }
                        }
                    }
                }

                // Botão de Iniciar Ataque
                Button(
                    onClick = {
                        audioVoz.tocarHelicoptero()
                        audioVoz.tocarTiro()
                        audioVoz.tocarExplosao()

                        val (venceu, relatorio) = estadoGuerra.realizarAtaque(
                            cidadeId = cidadeSelecionadaId,
                            soldadosEnvio = soldadosAtaque,
                            helicopterosEnvio = helicopterosAtaque,
                            tanquesEnvio = tanquesAtaque,
                            tatica = taticaAtaque
                        )

                        mensagemFeedback = relatorio
                        subTela = SubTelaGuerra.RELATORIO_BATALHA

                        if (venceu) {
                            audioVoz.tocarVitoria()
                            if (gerenciadorBt.estado == EstadoBluetoothDuelo.CONECTADO) {
                                gerenciadorBt.enviarComando("GUERRA_CIDADE_TOMADA:$cidadeSelecionadaId")
                            }
                        } else {
                            audioVoz.tocarDerrota()
                        }
                        audioVoz.falar(relatorio)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = corVermelho),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(55.dp)
                ) {
                    Text(text = "🔥 INICIAR OFENSIVA MILITAR!", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                }

                BotaoAcessivel(
                    titulo = "🔙 Cancelar & Voltar ao Mapa",
                    descricao = "Cancela o ataque e retorna à visão do mapa.",
                    corFundo = Color(0xFF475569),
                    onClick = {
                        subTela = SubTelaGuerra.MAPA_GUERRA
                        audioVoz.tocarNavegar()
                    }
                )
            }

            SubTelaGuerra.RELATORIO_BATALHA -> {
                Text(
                    text = "📄 RELATÓRIO OFICIAL DE COMBATE",
                    color = corAmarelo,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                Card(
                    colors = CardDefaults.cardColors(containerColor = corCard),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(2.dp, corAzul, RoundedCornerShape(12.dp))
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = estadoGuerra.ultimoRelatorioCombate ?: "Nenhuma ação recente registrada.",
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                BotaoAcessivel(
                    titulo = "🗺️ Ver Mapa de Cidades",
                    descricao = "Acessa o mapa tático atualizado com os novos territórios.",
                    corFundo = corAzul,
                    onClick = {
                        subTela = SubTelaGuerra.MAPA_GUERRA
                        audioVoz.tocarNavegar()
                    }
                )

                BotaoAcessivel(
                    titulo = "🔙 Voltar ao QG",
                    descricao = "Retorna à base central do quartel-general.",
                    corFundo = Color(0xFF475569),
                    onClick = {
                        subTela = SubTelaGuerra.VISAO_GERAL
                        audioVoz.tocarNavegar()
                    }
                )
            }

            SubTelaGuerra.DIPLOMACIA_BLUETOOTH -> {
                Text(
                    text = "🤝 DIPLOMACIA, SUBORNOS & BLUETOOTH",
                    color = corAmarelo,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                // Suborno Policial
                Card(colors = CardDefaults.cardColors(containerColor = corCard), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(text = "👮 Subornar Delegado & Autoridades", color = corAmarelo, fontWeight = FontWeight.Bold)
                        Text(
                            text = "Custo: R$ 1.200. Reduz 1 estrela de procurado para evitar batidas policiais.",
                            color = Color.White,
                            fontSize = 13.sp
                        )
                        Button(
                            onClick = {
                                val (sucesso, msg) = estadoGuerra.subornarAutoridades()
                                mensagemFeedback = msg
                                if (sucesso) audioVoz.tocarMoeda() else audioVoz.tocarErro()
                                audioVoz.falar(msg)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(text = "Pagar Suborno (R$ 1.200)", fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // Pacto com Facções Neutras
                Card(colors = CardDefaults.cardColors(containerColor = corCard), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(text = "🕊️ Pacto de Paz com Facções Locais", color = corAmarelo, fontWeight = FontWeight.Bold)
                        Text(
                            text = "Custo: R$ 2.500. Garante 3 turnos sem contra-ataques inimigos nas suas cidades.",
                            color = Color.White,
                            fontSize = 13.sp
                        )
                        Button(
                            onClick = {
                                val (sucesso, msg) = estadoGuerra.comprarPazComFaccao()
                                mensagemFeedback = msg
                                if (sucesso) audioVoz.tocarMoeda() else audioVoz.tocarErro()
                                audioVoz.falar(msg)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF047857)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(text = "Firmar Pacto (R$ 2.500)", fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // Conexão Bluetooth para 2 Jogadores se Unirem
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1B4B)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(2.dp, Color(0xFF818CF8), RoundedCornerShape(10.dp))
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "📡 MULTIPLAYER BLUETOOTH (UNIÃO OU GUERRA)",
                            color = Color(0xFFA5B4FC),
                            fontWeight = FontWeight.Bold
                        )
                        val statusBt = if (gerenciadorBt.estado == EstadoBluetoothDuelo.CONECTADO) {
                            "Conectado com: ${gerenciadorBt.nomeDispositivoConectado} | Aliança: ${estadoGuerra.estadoAliancaBt}"
                        } else {
                            "Desconectado do Bluetooth. Vá na tela Bluetooth do menu principal para parear!"
                        }
                        Text(text = statusBt, color = Color.White, fontSize = 13.sp)

                        if (gerenciadorBt.estado == EstadoBluetoothDuelo.CONECTADO) {
                            Button(
                                onClick = {
                                    gerenciadorBt.enviarComando("GUERRA_PROPOR_ALIANCA")
                                    estadoGuerra.estadoAliancaBt = EstadoAliancaBluetooth.EM_ALIANCA
                                    mensagemFeedback = "Proposta de Aliança Militar enviada para ${gerenciadorBt.nomeDispositivoConectado}!"
                                    audioVoz.tocarConfirmar()
                                    audioVoz.falar(mensagemFeedback)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = corVerde),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(text = "🤝 Firmar Aliança Militar com Parceiro", fontWeight = FontWeight.Bold)
                            }

                            Button(
                                onClick = {
                                    if (estadoGuerra.dinheiro >= 2000) {
                                        estadoGuerra.dinheiro -= 2000
                                        gerenciadorBt.enviarComando("GUERRA_ENVIAR_DINHEIRO:2000")
                                        mensagemFeedback = "Você enviou R$ 2.000 em suprimentos ao seu parceiro!"
                                        audioVoz.tocarMoeda()
                                    } else {
                                        mensagemFeedback = "Saldo insuficiente para enviar suprimentos (mínimo R$ 2.000)."
                                        audioVoz.tocarErro()
                                    }
                                    audioVoz.falar(mensagemFeedback)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(text = "💰 Enviar R$ 2.000 ao Parceiro", fontWeight = FontWeight.Bold)
                            }

                            Button(
                                onClick = {
                                    if (estadoGuerra.soldados > 4) {
                                        estadoGuerra.soldados -= 3
                                        gerenciadorBt.enviarComando("GUERRA_ENVIAR_TROPAS:3")
                                        mensagemFeedback = "Você enviou 3 soldados armados para apoiar o parceiro!"
                                        audioVoz.tocarConfirmar()
                                    } else {
                                        mensagemFeedback = "Você precisa de mais tropas para poder doar reforços."
                                        audioVoz.tocarErro()
                                    }
                                    audioVoz.falar(mensagemFeedback)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0D9488)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(text = "🎖️ Enviar 3 Soldados ao Parceiro", fontWeight = FontWeight.Bold)
                            }

                            Button(
                                onClick = {
                                    gerenciadorBt.enviarComando("GUERRA_TRAICAO")
                                    estadoGuerra.estadoAliancaBt = EstadoAliancaBluetooth.EM_GUERRA_TRAICAO
                                    mensagemFeedback = "⚔️ TRAIÇÃO DECLARADA! Você rompeu o pacto militar e agora disputa o trono do crime diretamente!"
                                    audioVoz.tocarTiro()
                                    audioVoz.falar(mensagemFeedback)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = corVermelho),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(text = "🗡️ Romper Aliança / Golpe de Traição!", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                BotaoAcessivel(
                    titulo = "🔙 Voltar ao QG",
                    descricao = "Volta à visão geral do quartel-general.",
                    corFundo = Color(0xFF475569),
                    onClick = {
                        subTela = SubTelaGuerra.VISAO_GERAL
                        audioVoz.tocarNavegar()
                        audioVoz.falar("De volta ao Quartel-General.")
                    }
                )
            }

            SubTelaGuerra.FIM_JOGO -> {
                val tituloFim = if (estadoGuerra.vitoriaGuerra) "👑 O REI DO CRIME SUPREMO!" else "☠️ DERROTA MILITAR!"
                val corFim = if (estadoGuerra.vitoriaGuerra) corAmarelo else corVermelho

                Text(
                    text = tituloFim,
                    color = corFim,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center
                )

                Card(
                    colors = CardDefaults.cardColors(containerColor = corCard),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(2.dp, corFim, RoundedCornerShape(14.dp))
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = if (estadoGuerra.vitoriaGuerra) {
                                "Parabéns, Comandante $nomeJogador! Você começou com apenas 10 soldados, 1 helicóptero e 1 tanque, realizou trabalhos no submundo, comprou armamentos pesados, articulou acordos diplomáticos e conquistou todas as cidades! Você é oficialmente o REI DO CRIME!"
                            } else {
                                "Suas defesas tombaram e sua facção foi destituída pelas forças rivais. Tente novamente com mais estratégia e planejamento de recursos!"
                            },
                            color = Color.White,
                            fontSize = 15.sp
                        )
                        Text(
                            text = "Turnos Totais: ${estadoGuerra.turnoAtual} | Fortuna Final: R$ ${estadoGuerra.dinheiro}",
                            color = corAmarelo,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                }

                BotaoAcessivel(
                    titulo = "🔄 Jogar Novamente (Nova Guerra)",
                    descricao = "Reinicia a campanha de guerra estratégica do zero.",
                    corFundo = corVerde,
                    onClick = {
                        estadoGuerra.resetar()
                        subTela = SubTelaGuerra.VISAO_GERAL
                        audioVoz.tocarConfirmar()
                        audioVoz.falar("Nova guerra iniciada! Você está no Quartel-General com 10 soldados, 1 helicóptero, 1 tanque e R$ 4.000.")
                    }
                )

                BotaoAcessivel(
                    titulo = "🔙 Sair para o Menu dos Jogos da Luna",
                    descricao = "Retorna para o menu principal.",
                    corFundo = Color(0xFF475569),
                    onClick = {
                        aoVoltarMenu()
                    }
                )
            }
        }
    }
}

/** Remove símbolos/emojis decorativos do início de rótulos para leitura limpa no TalkBack. */
private fun limparEmojisGuerra(texto: String): String {
    return texto
        .replace(Regex("[\\uD83C-\\uDBFF\\uDC00-\\uDFFF\\u2600-\\u27BF\\uFE0F]"), "")
        .replace(Regex("\\s+"), " ")
        .trim()
}

@Composable
private fun BotaoAcessivel(
    titulo: String,
    descricao: String,
    corFundo: Color,
    onClick: () -> Unit
) {
    val tituloLimpo = limparEmojisGuerra(titulo)
    val descricaoLimpa = limparEmojisGuerra(descricao)
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(containerColor = corFundo),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 58.dp)
            .semantics(mergeDescendants = true) {
                contentDescription = "$tituloLimpo. $descricaoLimpa"
                role = Role.Button
            }
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.clearAndSetSemantics {}
        ) {
            Text(text = titulo, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }
    }
}
