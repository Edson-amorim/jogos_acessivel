package com.edson.dominoacessivel

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale
import kotlin.math.roundToInt

enum class SubTelaFazenda(val titulo: String) {
    SEDE("Sede da Fazenda"),
    REBANHO("Rebanho e Manejo"),
    PIQUETES("Piquetes e Pastagem"),
    LEILAO_COMPRAS("Leilão e Infraestrutura"),
    CONQUISTAS_EXPANSAO("Nível, Caminhões e Fazendas"),
    BLUETOOTH_FEIRA("Feira e Desafio Bluetooth"),
    RELATORIO_AJUDA("Relatório e Guia Pecuário"),
    FIM_JOGO("Resultado da Fazenda")
}

private data class PaletaFazenda(
    val fundo: Color,
    val cartao: Color,
    val cartaoDestaque: Color,
    val borda: Color,
    val titulo: Color,
    val textoPrincipal: Color,
    val textoSecundario: Color,
    val verdeAcao: Color,
    val azulAcao: Color,
    val ambarAcao: Color,
    val vermelhoAlerta: Color,
    val neutroBotao: Color
)

private fun paletaFazenda(altoContraste: Boolean): PaletaFazenda {
    return if (altoContraste) {
        PaletaFazenda(
            fundo = Color(0xFF000000),
            cartao = Color(0xFF0A0A0A),
            cartaoDestaque = Color(0xFF141414),
            borda = Color(0xFFFFEE00),
            titulo = Color(0xFFFFEE00),
            textoPrincipal = Color(0xFFFFFFFF),
            textoSecundario = Color(0xFFE5E7EB),
            verdeAcao = Color(0xFF14532D),
            azulAcao = Color(0xFF1E3A8A),
            ambarAcao = Color(0xFF78350F),
            vermelhoAlerta = Color(0xFF991B1B),
            neutroBotao = Color(0xFF27272A)
        )
    } else {
        PaletaFazenda(
            fundo = Color(0xFF0B1C14),
            cartao = Color(0xFF132D21),
            cartaoDestaque = Color(0xFF1A3A2B),
            borda = Color(0xFF4ADE80),
            titulo = Color(0xFFFFD54F),
            textoPrincipal = Color(0xFFFFFFFF),
            textoSecundario = Color(0xFFD1FAE5),
            verdeAcao = Color(0xFF166534),
            azulAcao = Color(0xFF0369A1),
            ambarAcao = Color(0xFFB45309),
            vermelhoAlerta = Color(0xFFB91C1C),
            neutroBotao = Color(0xFF334155)
        )
    }
}

private fun formatarArrobas(valor: Double): String =
    String.format(Locale.US, "%.1f", valor).replace(".", ",")

private fun limparSimbolosFazenda(texto: String): String {
    return texto
        .replace(Regex("[\\uD83C-\\uDBFF\\uDC00-\\uDFFF\\u2600-\\u27BF\\uFE0F]"), "")
        .replace(Regex("\\s+"), " ")
        .trim()
}

@Composable
fun TelaFazendaGado(
    estadoFazenda: EstadoFazendaGado,
    audioVoz: GerenciadorAudioVoz,
    gerenciadorBt: GerenciadorBluetoothDuelo,
    nomeJogador: String,
    aoAbrirSalaBluetooth: () -> Unit,
    aoRegistrarVitoria: (String) -> Unit,
    aoVoltarMenu: () -> Unit
) {
    var subTela by remember { mutableStateOf(SubTelaFazenda.SEDE) }
    var altoContraste by remember { mutableStateOf(false) }
    var mensagemFeedback by remember {
        mutableStateOf("Bem-vindo à sua Fazenda de Gado de Corte, $nomeJogador! Gerencie rebanho, pastagens, sanidade e vendas no frigorífico.")
    }

    // Estados de formulário da aba Leilão & Compras
    var racaCompra by remember { mutableStateOf(RacaBovina.NELORE) }
    var faseCompra by remember { mutableStateOf(FaseProducao.CRIA) }
    var qtdCompra by remember { mutableIntStateOf(4) }
    var piqueteDestinoId by remember { mutableIntStateOf(1) }

    // Estado de oferta Bluetooth
    var loteOfertaBtId by remember { mutableIntStateOf(estadoFazenda.lotes.firstOrNull()?.id ?: 1) }
    var ajustePrecoBt by remember { mutableIntStateOf(0) }
    var vitoriaJaRegistrada by remember { mutableStateOf(false) }

    val paleta = paletaFazenda(altoContraste)

    // Listener de eventos Bluetooth específicos da Fazenda
    LaunchedEffect(gerenciadorBt.estado) {
        estadoFazenda.conectadoBluetooth = gerenciadorBt.estado == EstadoBluetoothDuelo.CONECTADO
        estadoFazenda.nomeAmigoBt = gerenciadorBt.nomeDispositivoConectado
        if (estadoFazenda.conectadoBluetooth) {
            gerenciadorBt.enviarComando(estadoFazenda.gerarComandoSyncStatus(nomeJogador))
        }

        gerenciadorBt.aoReceberComando = { cmd ->
            if (cmd.startsWith("FAZENDA_")) {
                val retorno = estadoFazenda.processarComandoBluetooth(cmd)
                if (retorno.isNotBlank()) {
                    mensagemFeedback = retorno
                    when {
                        cmd.startsWith("FAZENDA_OFERTA:") -> audioVoz.tocarSinoLeilao()
                        cmd.startsWith("FAZENDA_OFERTA_ACEITA:") -> audioVoz.tocarMoeda()
                        cmd.startsWith("FAZENDA_AJUDA_RACAO:") -> audioVoz.tocarConfirmar()
                        cmd.startsWith("FAZENDA_DESAFIO_INICIAR:") -> audioVoz.tocarSinoLeilao()
                    }
                    audioVoz.falar(retorno, interromper = true)
                }
            }
        }
    }

    LaunchedEffect(estadoFazenda.exibirTelaVitoria) {
        if (estadoFazenda.exibirTelaVitoria) {
            subTela = SubTelaFazenda.FIM_JOGO
            audioVoz.tocarCampeao()
            if (!vitoriaJaRegistrada) {
                vitoriaJaRegistrada = true
                val modo = if (estadoFazenda.conectadoBluetooth) "BLUETOOTH" else "SOLO"
                aoRegistrarVitoria(modo)
            }
            val msg = "Parabéns, $nomeJogador! Você alcançou o título de Pecuarista Campeão com ${formatarArrobas(estadoFazenda.arrobasVendidasTotal)} arrobas vendidas e patrimônio de ${estadoFazenda.calcularPatrimonioTotal()} reais! Você pode continuar jogando para conquistar todos os caminhões e fazendas."
            mensagemFeedback = msg
            audioVoz.falar(msg, interromper = true)
        }
    }

    LaunchedEffect(estadoFazenda.derrotaFazenda) {
        if (estadoFazenda.derrotaFazenda) {
            subTela = SubTelaFazenda.FIM_JOGO
            audioVoz.tocarDerrota()
            val msg = "A fazenda entrou em falência sem rebanho e com caixa negativo. Você pode iniciar uma nova safra quando desejar."
            mensagemFeedback = msg
            audioVoz.falar(msg, interromper = true)
        }
    }

    val scroll = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(paleta.fundo)
            .padding(16.dp)
            .verticalScroll(scroll),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Cabeçalho acessível
        Text(
            text = "FAZENDA GADO DE CORTE",
            color = paleta.titulo,
            fontSize = 24.sp,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center,
            modifier = Modifier.semantics {
                heading()
                contentDescription = "Fazenda de Gado de Corte Acessível. Tela atual: ${subTela.titulo}"
            }
        )

        val estacao = estadoFazenda.obterEstacaoAtual()
        Text(
            text = "Pecuarista: $nomeJogador | ${estadoFazenda.nomeMesAtual()} / Ano ${estadoFazenda.anoAtual} (${estacao.nome})",
            color = paleta.textoPrincipal,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )

        // Barra rápida de acessibilidade: Ouvir Resumo + Alto Contraste
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .semantics { isTraversalGroup = true },
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = {
                    audioVoz.tocarNavegar()
                    val resumo = estadoFazenda.gerarResumoAcessivel(nomeJogador)
                    mensagemFeedback = resumo
                    audioVoz.falar(resumo, interromper = true)
                },
                colors = ButtonDefaults.buttonColors(containerColor = paleta.azulAcao),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 52.dp)
                    .border(1.5.dp, paleta.borda, RoundedCornerShape(12.dp))
                    .semantics(mergeDescendants = true) {
                        contentDescription = "Ouvir situação completa da fazenda, caixa, arroba, rebanho e alertas"
                        role = Role.Button
                    }
            ) {
                Text(
                    text = "Ouvir Resumo",
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clearAndSetSemantics {}
                )
            }

            Button(
                onClick = {
                    altoContraste = !altoContraste
                    audioVoz.tocarConfirmar()
                    val estadoStr = if (altoContraste) "Modo Alto Contraste ativado" else "Tema Fazenda Padrão ativado"
                    audioVoz.falar(estadoStr, interromper = true)
                },
                colors = ButtonDefaults.buttonColors(containerColor = paleta.neutroBotao),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 52.dp)
                    .border(1.5.dp, paleta.borda, RoundedCornerShape(12.dp))
                    .semantics(mergeDescendants = true) {
                        contentDescription = "Alternar modo visual entre Tema Fazenda e Alto Contraste"
                        stateDescription = if (altoContraste) "Alto contraste ativado" else "Tema fazenda padrão"
                        role = Role.Button
                    }
            ) {
                Text(
                    text = if (altoContraste) "Tema Padrão" else "Alto Contraste",
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clearAndSetSemantics {}
                )
            }
        }

        // Painel de indicadores principais consolidado para leitura limpa
        val resumoIndicadores = "Nível ${estadoFazenda.nivelPecuarista}, ${estadoFazenda.tituloNivelAtual()}, ${estadoFazenda.experienciaXp} de ${estadoFazenda.xpNecessarioProximoNivel()} pontos de experiência. " +
            "${estadoFazenda.fazendasConquistadas.size} fazenda(s) e ${estadoFazenda.caminhoesComprados.size} caminhão(ões). " +
            "Caixa: ${estadoFazenda.dinheiro} reais. " +
            "Patrimônio: ${estadoFazenda.calcularPatrimonioTotal()} reais. " +
            "Arroba do boi gordo: ${estadoFazenda.precoArroba} reais. " +
            "Rebanho: ${estadoFazenda.totalCabecas()} cabeças em ${estadoFazenda.lotes.size} lotes. " +
            "Arrobas vendidas: ${formatarArrobas(estadoFazenda.arrobasVendidasTotal)} de 250. " +
            "Ração em estoque: ${estadoFazenda.estoqueRacao} unidades."

        Card(
            colors = CardDefaults.cardColors(containerColor = paleta.cartao),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(2.dp, paleta.borda, RoundedCornerShape(14.dp))
                .semantics(mergeDescendants = true) {
                    isTraversalGroup = true
                    contentDescription = resumoIndicadores
                }
        ) {
            Column(
                modifier = Modifier
                    .padding(14.dp)
                    .clearAndSetSemantics {},
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Nível ${estadoFazenda.nivelPecuarista}: ${estadoFazenda.tituloNivelAtual()}",
                        color = paleta.titulo,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "XP: ${estadoFazenda.experienciaXp}/${estadoFazenda.xpNecessarioProximoNivel()}",
                        color = paleta.textoSecundario,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                LinearProgressIndicator(
                    progress = { estadoFazenda.progressoNivelFracao() },
                    color = paleta.titulo,
                    trackColor = Color(0xFF1F2937),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Caixa: R$ ${estadoFazenda.dinheiro}",
                        color = paleta.titulo,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "Arroba: R$ ${estadoFazenda.precoArroba}/@",
                        color = paleta.textoPrincipal,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Rebanho: ${estadoFazenda.totalCabecas()} cab. (${estadoFazenda.lotes.size} lotes)",
                        color = paleta.textoPrincipal,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Fazendas: ${estadoFazenda.fazendasConquistadas.size}/4 | Caminhões: ${estadoFazenda.caminhoesComprados.size}/3",
                        color = paleta.textoSecundario,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Text(
                    text = "Patrimônio: R$ ${estadoFazenda.calcularPatrimonioTotal()} | Ração: ${estadoFazenda.estoqueRacao} un. | Vendidas: ${formatarArrobas(estadoFazenda.arrobasVendidasTotal)} @",
                    color = paleta.textoSecundario,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
                if (estadoFazenda.conectadoBluetooth) {
                    Text(
                        text = "Bluetooth conectado com: ${estadoFazenda.nomeAmigoBt ?: "Vizinho"}",
                        color = paleta.titulo,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Caixa de feedback recente
        Card(
            colors = CardDefaults.cardColors(containerColor = paleta.cartaoDestaque),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, paleta.borda.copy(alpha = 0.6f), RoundedCornerShape(10.dp))
        ) {
            Text(
                text = mensagemFeedback,
                color = paleta.titulo,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(12.dp)
            )
        }

        // Conteúdo por subtela
        when (subTela) {
            SubTelaFazenda.SEDE -> {
                // Ilustração visual da fazenda para jogadores videntes e baixa visão
                PainelVisualFazenda(
                    estadoFazenda = estadoFazenda,
                    altoContraste = altoContraste
                )

                // Alertas de manejo do mês
                val alertas = estadoFazenda.contarAlertasManejo()
                if (alertas.isNotEmpty()) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = paleta.ambarAcao),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.5.dp, paleta.titulo, RoundedCornerShape(12.dp))
                            .semantics(mergeDescendants = true) {
                                contentDescription = "Alertas de manejo: ${alertas.joinToString(". ")}"
                            }
                    ) {
                        Column(
                            modifier = Modifier
                                .padding(12.dp)
                                .clearAndSetSemantics {},
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "ALERTAS DE MANEJO",
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            alertas.forEach { alerta ->
                                Text(
                                    text = "- $alerta",
                                    color = Color.White,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }

                Text(
                    text = "ÁREAS DA FAZENDA",
                    color = paleta.titulo,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .align(Alignment.Start)
                        .semantics { heading() }
                )

                BotaoFazendaAcessivel(
                    titulo = "1. Rebanho e Manejo (${estadoFazenda.totalCabecas()} cabeças)",
                    descricao = "Veja seus lotes, peso, arrobas, vacinação, vermifugação, nutrição e venda no frigorífico.",
                    corFundo = paleta.verdeAcao,
                    corBorda = paleta.borda,
                    onClick = {
                        audioVoz.tocarMugidoGado()
                        subTela = SubTelaFazenda.REBANHO
                        audioVoz.falar("Área de Rebanho e Manejo. Você possui ${estadoFazenda.lotes.size} lote(s) e ${estadoFazenda.totalCabecas()} cabeças.", interromper = true)
                    }
                )

                BotaoFazendaAcessivel(
                    titulo = "2. Piquetes e Pastagem Rotacionada (${estadoFazenda.piquetes.size} áreas)",
                    descricao = "Acompanhe a qualidade do capim, descanso rotacionado e reforme pastagens.",
                    corFundo = Color(0xFF15803D),
                    corBorda = paleta.borda,
                    onClick = {
                        audioVoz.tocarNavegar()
                        subTela = SubTelaFazenda.PIQUETES
                        audioVoz.falar("Piquetes e Pastagem. Acompanhe o capim de cada área da fazenda.", interromper = true)
                    }
                )

                BotaoFazendaAcessivel(
                    titulo = "3. Leilão de Gado e Infraestrutura",
                    descricao = "Compre bezerros Nelore, Angus ou F1, vacas matrizes, touro reprodutor, ração, confinamento e novos piquetes.",
                    corFundo = paleta.ambarAcao,
                    corBorda = paleta.borda,
                    onClick = {
                        audioVoz.tocarSinoLeilao()
                        subTela = SubTelaFazenda.LEILAO_COMPRAS
                        audioVoz.falar("Leilão e Infraestrutura. Cotação atual da arroba em ${estadoFazenda.precoArroba} reais. Escolha raça e categoria para comprar.", interromper = true)
                    }
                )

                BotaoFazendaAcessivel(
                    titulo = "4. Caminhões Boiadeiros e Novas Fazendas (Nível ${estadoFazenda.nivelPecuarista})",
                    descricao = "Suba de nível e junte dinheiro para comprar caminhões boiadeiros e conquistar novas fazendas pelo Brasil.",
                    corFundo = Color(0xFF6D28D9),
                    corBorda = paleta.titulo,
                    onClick = {
                        audioVoz.tocarNavegar()
                        subTela = SubTelaFazenda.CONQUISTAS_EXPANSAO
                        audioVoz.falar(
                            "Área de Caminhões Boiadeiros e Expansão de Fazendas. Você está no Nível ${estadoFazenda.nivelPecuarista} (${estadoFazenda.tituloNivelAtual()}) com ${estadoFazenda.experienciaXp} pontos de experiência, ${estadoFazenda.caminhoesComprados.size} caminhão(ões) e ${estadoFazenda.fazendasConquistadas.size} fazenda(s).",
                            interromper = true
                        )
                    }
                )

                BotaoFazendaAcessivel(
                    titulo = if (estadoFazenda.conectadoBluetooth) {
                        "5. Feira e Desafio Bluetooth (Conectado)"
                    } else {
                        "5. Jogar via Bluetooth (Feira e Desafio)"
                    },
                    descricao = "Conecte dois celulares para negociar lotes de gado, enviar ração e disputar o Desafio da Safra.",
                    corFundo = paleta.azulAcao,
                    corBorda = paleta.borda,
                    onClick = {
                        audioVoz.tocarNavegar()
                        loteOfertaBtId = estadoFazenda.lotes.firstOrNull()?.id ?: 1
                        ajustePrecoBt = 0
                        subTela = SubTelaFazenda.BLUETOOTH_FEIRA
                        val msg = if (estadoFazenda.conectadoBluetooth) {
                            "Feira e Desafio Bluetooth conectado com ${estadoFazenda.nomeAmigoBt ?: "amigo"}."
                        } else {
                            "Feira Bluetooth. Você ainda não está conectado. Toque em Abrir Sala Bluetooth para parear com um amigo."
                        }
                        audioVoz.falar(msg, interromper = true)
                    }
                )

                BotaoFazendaAcessivel(
                    titulo = "6. Avançar 1 Mês na Fazenda",
                    descricao = "Atualiza ganho de peso do rebanho, qualidade do pasto, estação do ano, custos, renda das fazendas e cotação da arroba.",
                    corFundo = Color(0xFF0F766E),
                    corBorda = paleta.titulo,
                    onClick = {
                        val relatorio = estadoFazenda.avancarMes(sortearEventoAleatorio = true)
                        mensagemFeedback = relatorio
                        if (estadoFazenda.obterEstacaoAtual() == EstacaoAno.AGUAS) {
                            audioVoz.tocarChuvaPasto()
                        } else {
                            audioVoz.tocarConfirmar()
                        }
                        if (estadoFazenda.conectadoBluetooth) {
                            gerenciadorBt.enviarComando(estadoFazenda.gerarComandoSyncStatus(nomeJogador))
                        }
                        audioVoz.falar(relatorio, interromper = true)
                    }
                )

                BotaoFazendaAcessivel(
                    titulo = "7. Relatório Mensal e Guia Pecuário",
                    descricao = "Ouça o histórico dos últimos meses e aprenda dicas reais de criação de gado de corte.",
                    corFundo = paleta.neutroBotao,
                    corBorda = paleta.borda,
                    onClick = {
                        audioVoz.tocarNavegar()
                        subTela = SubTelaFazenda.RELATORIO_AJUDA
                        audioVoz.falar("Relatório e Guia Pecuário da Fazenda.", interromper = true)
                    }
                )

                Spacer(modifier = Modifier.height(6.dp))

                BotaoFazendaAcessivel(
                    titulo = "Voltar ao Menu dos Jogos da Luna",
                    descricao = "Retorna à tela principal de escolha de jogos.",
                    corFundo = paleta.vermelhoAlerta,
                    corBorda = paleta.borda,
                    onClick = {
                        audioVoz.tocarNavegar()
                        aoVoltarMenu()
                    }
                )
            }

            SubTelaFazenda.REBANHO -> {
                Text(
                    text = "REBANHO E MANEJO DE LOTES",
                    color = paleta.titulo,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.semantics { heading() }
                )

                if (estadoFazenda.lotes.isEmpty()) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = paleta.cartao),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Você não tem nenhum lote no momento. Vá em Leilão e Infraestrutura para comprar novos animais.",
                            color = paleta.textoPrincipal,
                            fontSize = 15.sp,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                } else {
                    estadoFazenda.lotes.forEach { lote ->
                        key(lote.id) {
                            val nomePiquete = estadoFazenda.piquetes.firstOrNull { it.id == lote.piqueteId }?.nome ?: "Piquete 1"
                            val valorEst = estadoFazenda.valorEstimadoLote(lote)
                            val statusVacina = if (lote.vacinadoClostridiose) "Em dia" else "Atrasada"
                            val statusVerm = if (lote.vermifugado) "Em dia" else "Atrasada"
                            val descLote = "${lote.nome}. Raça ${lote.raca.nome}, fase ${lote.fase.nome}. " +
                                "${lote.cabecas} cabeças, peso médio ${lote.pesoMedioKg.roundToInt()} quilos, " +
                                "${formatarArrobas(lote.arrobasPorCabeca())} arrobas por cabeça, total de ${formatarArrobas(lote.arrobasTotais())} arrobas. " +
                                "Valor estimado: $valorEst reais. Saúde: ${lote.saude} por cento. " +
                                "Vacina clostridiose: $statusVacina. Vermífugo: $statusVerm. " +
                                "Nutrição: ${lote.nutricao.nome}. Local: $nomePiquete. ${lote.classificacaoAcabamento()}."

                            Card(
                                colors = CardDefaults.cardColors(containerColor = paleta.cartao),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(
                                        width = if (lote.prontoParaAbate()) 2.5.dp else 1.5.dp,
                                        color = if (lote.prontoParaAbate()) paleta.titulo else paleta.borda,
                                        shape = RoundedCornerShape(14.dp)
                                    )
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    // Bloco informativo agrupado para leitura contínua
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .semantics(mergeDescendants = true) {
                                                contentDescription = descLote
                                            },
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = lote.nome,
                                            color = paleta.titulo,
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            modifier = Modifier.clearAndSetSemantics {}
                                        )
                                        Text(
                                            text = "${lote.cabecas} cab. | ${lote.pesoMedioKg.roundToInt()} kg/cab. (${formatarArrobas(lote.arrobasPorCabeca())} @/cab. | ${formatarArrobas(lote.arrobasTotais())} @ total)",
                                            color = paleta.textoPrincipal,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.clearAndSetSemantics {}
                                        )
                                        Text(
                                            text = "Valor estimado: R$ $valorEst | ${lote.classificacaoAcabamento()}",
                                            color = paleta.textoSecundario,
                                            fontSize = 13.sp,
                                            modifier = Modifier.clearAndSetSemantics {}
                                        )
                                        Text(
                                            text = "Nutrição: ${lote.nutricao.nome} | Local: $nomePiquete",
                                            color = paleta.textoPrincipal,
                                            fontSize = 13.sp,
                                            modifier = Modifier.clearAndSetSemantics {}
                                        )
                                        Text(
                                            text = "Saúde: ${lote.saude}% | Vacina: $statusVacina | Vermífugo: $statusVerm",
                                            color = if (lote.saude < 65 || !lote.vacinadoClostridiose || !lote.vermifugado) {
                                                Color(0xFFFCA5A5)
                                            } else {
                                                paleta.textoSecundario
                                            },
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.clearAndSetSemantics {}
                                        )
                                        LinearProgressIndicator(
                                            progress = { (lote.saude / 100f).coerceIn(0f, 1f) },
                                            color = if (lote.saude >= 75) paleta.borda else paleta.titulo,
                                            trackColor = Color(0xFF1F2937),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(8.dp)
                                                .clearAndSetSemantics {}
                                        )
                                    }

                                    // Ações sanitárias
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        BotaoCompactoAcessivel(
                                            texto = if (lote.vacinadoClostridiose) "Vacina OK" else "Vacinar",
                                            descricao = "Aplicar vacina contra clostridioses no ${lote.nome}",
                                            corFundo = if (lote.vacinadoClostridiose) paleta.neutroBotao else paleta.ambarAcao,
                                            modifier = Modifier.weight(1f),
                                            onClick = {
                                                val (ok, msg) = estadoFazenda.vacinarLote(lote.id)
                                                mensagemFeedback = msg
                                                if (ok) audioVoz.tocarConfirmar() else audioVoz.tocarErro()
                                                audioVoz.falar(msg, interromper = true)
                                            }
                                        )
                                        BotaoCompactoAcessivel(
                                            texto = if (lote.vermifugado) "Vermífugo OK" else "Vermifugar",
                                            descricao = "Aplicar vermífugo e carrapaticida no ${lote.nome}",
                                            corFundo = if (lote.vermifugado) paleta.neutroBotao else paleta.azulAcao,
                                            modifier = Modifier.weight(1f),
                                            onClick = {
                                                val (ok, msg) = estadoFazenda.vermifugarLote(lote.id)
                                                mensagemFeedback = msg
                                                if (ok) audioVoz.tocarConfirmar() else audioVoz.tocarErro()
                                                audioVoz.falar(msg, interromper = true)
                                            }
                                        )
                                    }

                                    // Ações de nutrição e rotação de pasto
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        BotaoCompactoAcessivel(
                                            texto = "Trocar Nutrição",
                                            descricao = "Alternar nutrição de ${lote.nome} entre pasto com sal mineral, suplemento proteico e confinamento",
                                            corFundo = Color(0xFF0F766E),
                                            modifier = Modifier.weight(1f),
                                            onClick = {
                                                val proxima = when (lote.nutricao) {
                                                    NivelNutricao.PASTO_SAL_MINERAL -> NivelNutricao.SUPLEMENTO_PROTEICO
                                                    NivelNutricao.SUPLEMENTO_PROTEICO -> {
                                                        if (estadoFazenda.possuiConfinamento && lote.fase != FaseProducao.MATRIZES) {
                                                            NivelNutricao.CONFINAMENTO
                                                        } else {
                                                            NivelNutricao.PASTO_SAL_MINERAL
                                                        }
                                                    }
                                                    NivelNutricao.CONFINAMENTO -> NivelNutricao.PASTO_SAL_MINERAL
                                                }
                                                val (ok, msg) = estadoFazenda.alterarNutricaoLote(lote.id, proxima)
                                                mensagemFeedback = msg
                                                if (ok) audioVoz.tocarConfirmar() else audioVoz.tocarErro()
                                                audioVoz.falar(msg, interromper = true)
                                            }
                                        )
                                        BotaoCompactoAcessivel(
                                            texto = "Rotacionar Piquete",
                                            descricao = "Mover ${lote.nome} para o próximo piquete em descanso",
                                            corFundo = paleta.verdeAcao,
                                            modifier = Modifier.weight(1f),
                                            onClick = {
                                                val ids = estadoFazenda.piquetes.map { it.id }
                                                val idxAtual = ids.indexOf(lote.piqueteId)
                                                val proxId = ids[(idxAtual + 1) % ids.size]
                                                val (ok, msg) = estadoFazenda.moverLoteParaPiquete(lote.id, proxId)
                                                mensagemFeedback = msg
                                                if (ok) audioVoz.tocarNavegar() else audioVoz.tocarErro()
                                                audioVoz.falar(msg, interromper = true)
                                            }
                                        )
                                    }

                                    // Venda no Frigorífico
                                    BotaoFazendaAcessivel(
                                        titulo = if (lote.prontoParaAbate()) {
                                            "Vender no Frigorífico (R$ $valorEst)"
                                        } else if (lote.fase == FaseProducao.MATRIZES) {
                                            "Vender Matrizes de Descarte"
                                        } else {
                                            "Aguardar 450 kg para Frigorífico (${lote.pesoMedioKg.roundToInt()} kg)"
                                        },
                                        descricao = "Enviar ${lote.nome} para venda ao frigorífico na cotação atual de ${estadoFazenda.precoArroba} reais por arroba.",
                                        corFundo = if (lote.prontoParaAbate()) Color(0xFF15803D) else paleta.neutroBotao,
                                        corBorda = if (lote.prontoParaAbate()) paleta.titulo else paleta.borda,
                                        onClick = {
                                            val (ok, msg) = estadoFazenda.venderLoteFrigorifico(lote.id)
                                            mensagemFeedback = msg
                                            if (ok) {
                                                audioVoz.tocarSinoLeilao()
                                                if (estadoFazenda.conectadoBluetooth) {
                                                    gerenciadorBt.enviarComando(estadoFazenda.gerarComandoSyncStatus(nomeJogador))
                                                }
                                            } else {
                                                audioVoz.tocarErro()
                                            }
                                            audioVoz.falar(msg, interromper = true)
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                BotaoVoltarSede(paleta, audioVoz) { subTela = SubTelaFazenda.SEDE }
            }

            SubTelaFazenda.PIQUETES -> {
                Text(
                    text = "PIQUETES E PASTAGEM ROTACIONADA",
                    color = paleta.titulo,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.semantics { heading() }
                )

                Text(
                    text = "Dica real: deixar um piquete vazio em descanso recupera o capim sem gastar dinheiro e reduz parasitas no rebanho.",
                    color = paleta.textoSecundario,
                    fontSize = 14.sp
                )

                estadoFazenda.piquetes.forEach { piq ->
                    key(piq.id) {
                        val lotacao = estadoFazenda.cabecasNoPiquete(piq.id)
                        val statusUso = if (lotacao == 0) "Em descanso rotacionado (recuperando capim)" else "Em uso com $lotacao de ${piq.capacidadeCabecas} cabeças"
                        val condicaoTexto = when {
                            piq.qualidadeCapim >= 75 -> "Ótima"
                            piq.qualidadeCapim >= 45 -> "Regular"
                            else -> "Baixa - precisa descanso ou reforma"
                        }

                        Card(
                            colors = CardDefaults.cardColors(containerColor = paleta.cartao),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.5.dp, paleta.borda, RoundedCornerShape(14.dp))
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .semantics(mergeDescendants = true) {
                                            contentDescription = "${piq.nome}, ${piq.tipoCapim}. Qualidade do capim: ${piq.qualidadeCapim} por cento, condição $condicaoTexto. $statusUso."
                                        },
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = "${piq.nome} (${piq.tipoCapim})",
                                        color = paleta.titulo,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.clearAndSetSemantics {}
                                    )
                                    Text(
                                        text = "Capim: ${piq.qualidadeCapim}% ($condicaoTexto)",
                                        color = paleta.textoPrincipal,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.clearAndSetSemantics {}
                                    )
                                    Text(
                                        text = statusUso,
                                        color = paleta.textoSecundario,
                                        fontSize = 13.sp,
                                        modifier = Modifier.clearAndSetSemantics {}
                                    )
                                    LinearProgressIndicator(
                                        progress = { (piq.qualidadeCapim / 100f).coerceIn(0f, 1f) },
                                        color = if (piq.qualidadeCapim >= 60) paleta.borda else paleta.titulo,
                                        trackColor = Color(0xFF1F2937),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(10.dp)
                                            .clearAndSetSemantics {}
                                    )
                                }

                                BotaoFazendaAcessivel(
                                    titulo = "Reformar e Adubar Pasto (R$ ${EstadoFazendaGado.CUSTO_REFORMA_PIQUETE})",
                                    descricao = "Restaura a qualidade do capim do ${piq.nome} para 100 por cento.",
                                    corFundo = paleta.verdeAcao,
                                    corBorda = paleta.borda,
                                    onClick = {
                                        val (ok, msg) = estadoFazenda.reformarPiquete(piq.id)
                                        mensagemFeedback = msg
                                        if (ok) audioVoz.tocarChuvaPasto() else audioVoz.tocarErro()
                                        audioVoz.falar(msg, interromper = true)
                                    }
                                )
                            }
                        }
                    }
                }

                BotaoVoltarSede(paleta, audioVoz) { subTela = SubTelaFazenda.SEDE }
            }

            SubTelaFazenda.LEILAO_COMPRAS -> {
                Text(
                    text = "LEILÃO DE GADO E REPOSIÇÃO",
                    color = paleta.titulo,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.semantics { heading() }
                )

                Text(
                    text = "1. Escolha a Raça:",
                    color = paleta.textoPrincipal,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.align(Alignment.Start)
                )
                RacaBovina.entries.forEach { raca ->
                    val sel = racaCompra == raca
                    BotaoSelecaoAcessivel(
                        titulo = "${raca.nome} ${if (sel) "(Selecionada)" else ""}",
                        descricao = "${raca.nome}. ${raca.descricao}",
                        selecionado = sel,
                        paleta = paleta,
                        onClick = {
                            racaCompra = raca
                            audioVoz.tocarNavegar()
                            audioVoz.falar("Raça ${raca.nome} selecionada. ${raca.descricao}", interromper = true)
                        }
                    )
                }

                Text(
                    text = "2. Escolha a Categoria / Fase:",
                    color = paleta.textoPrincipal,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.align(Alignment.Start)
                )
                FaseProducao.entries.forEach { fase ->
                    val sel = faseCompra == fase
                    val precoCab = estadoFazenda.precoCompraPorCabeca(racaCompra, fase)
                    BotaoSelecaoAcessivel(
                        titulo = "${fase.nome} - R$ $precoCab/cab. ${if (sel) "(Selecionada)" else ""}",
                        descricao = "${fase.nome}, peso inicial aproximado de ${fase.pesoInicialKg.roundToInt()} quilos, preço de $precoCab reais por cabeça.",
                        selecionado = sel,
                        paleta = paleta,
                        onClick = {
                            faseCompra = fase
                            audioVoz.tocarNavegar()
                            audioVoz.falar("${fase.nome} selecionada. Preço unitário de $precoCab reais.", interromper = true)
                        }
                    )
                }

                Text(
                    text = "3. Quantidade de Cabeças: $qtdCompra",
                    color = paleta.textoPrincipal,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.align(Alignment.Start)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(2, 4, 6, 10).forEach { qtd ->
                        val sel = qtdCompra == qtd
                        BotaoCompactoAcessivel(
                            texto = "$qtd cab.",
                            descricao = "Selecionar $qtd cabeças para compra",
                            corFundo = if (sel) paleta.ambarAcao else paleta.neutroBotao,
                            selecionado = sel,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                qtdCompra = qtd
                                audioVoz.tocarNavegar()
                                val total = estadoFazenda.precoCompraPorCabeca(racaCompra, faseCompra) * qtd
                                audioVoz.falar("$qtd cabeças selecionadas. Total da compra: $total reais.", interromper = true)
                            }
                        )
                    }
                }

                // Piquete de destino
                val piqueteSel = estadoFazenda.piquetes.firstOrNull { it.id == piqueteDestinoId } ?: estadoFazenda.piquetes.first()
                BotaoCompactoAcessivel(
                    texto = "Destino: ${piqueteSel.nome} (Toque para mudar)",
                    descricao = "Piquete de destino atual: ${piqueteSel.nome}. Toque para alternar piquete.",
                    corFundo = paleta.neutroBotao,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        val ids = estadoFazenda.piquetes.map { it.id }
                        val idx = ids.indexOf(piqueteSel.id)
                        piqueteDestinoId = ids[(idx + 1) % ids.size]
                        val novo = estadoFazenda.piquetes.first { it.id == piqueteDestinoId }
                        audioVoz.tocarNavegar()
                        audioVoz.falar("Destino alterado para ${novo.nome}.", interromper = true)
                    }
                )

                val totalCompra = estadoFazenda.precoCompraPorCabeca(racaCompra, faseCompra) * qtdCompra
                BotaoFazendaAcessivel(
                    titulo = "Confirmar Compra: $qtdCompra ${racaCompra.nome} (R$ $totalCompra)",
                    descricao = "Comprar $qtdCompra cabeças de ${racaCompra.nome} na categoria ${faseCompra.nome} por $totalCompra reais.",
                    corFundo = paleta.verdeAcao,
                    corBorda = paleta.titulo,
                    onClick = {
                        val (ok, msg) = estadoFazenda.comprarGado(racaCompra, faseCompra, qtdCompra, piqueteSel.id)
                        mensagemFeedback = msg
                        if (ok) audioVoz.tocarMugidoGado() else audioVoz.tocarErro()
                        audioVoz.falar(msg, interromper = true)
                    }
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "INFRAESTRUTURA E GENÉTICA",
                    color = paleta.titulo,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.semantics { heading() }
                )

                BotaoFazendaAcessivel(
                    titulo = "Comprar 20 Sacos de Ração e Silagem (R$ ${EstadoFazendaGado.CUSTO_PACOTE_RACAO})",
                    descricao = "Abastece o estoque de ração para suplementação proteica na seca e engorda em confinamento.",
                    corFundo = paleta.azulAcao,
                    corBorda = paleta.borda,
                    onClick = {
                        val (ok, msg) = estadoFazenda.comprarRacaoSilagem()
                        mensagemFeedback = msg
                        if (ok) audioVoz.tocarConfirmar() else audioVoz.tocarErro()
                        audioVoz.falar(msg, interromper = true)
                    }
                )

                BotaoFazendaAcessivel(
                    titulo = if (estadoFazenda.possuiConfinamento) {
                        "Confinamento já Construído"
                    } else {
                        "Construir Confinamento (R$ ${EstadoFazendaGado.CUSTO_CONFINAMENTO})"
                    },
                    descricao = "Habilita engorda intensiva de até 45 quilos por mês em cocho.",
                    corFundo = if (estadoFazenda.possuiConfinamento) paleta.neutroBotao else paleta.ambarAcao,
                    corBorda = paleta.borda,
                    onClick = {
                        val (ok, msg) = estadoFazenda.construirConfinamento()
                        mensagemFeedback = msg
                        if (ok) audioVoz.tocarVitoria() else audioVoz.tocarErro()
                        audioVoz.falar(msg, interromper = true)
                    }
                )

                BotaoFazendaAcessivel(
                    titulo = "Abrir Novo Piquete de Pastagem (R$ ${EstadoFazendaGado.CUSTO_NOVO_PIQUETE})",
                    descricao = "Adiciona uma nova área de capim com capacidade para mais 25 cabeças.",
                    corFundo = paleta.verdeAcao,
                    corBorda = paleta.borda,
                    onClick = {
                        val (ok, msg) = estadoFazenda.comprarNovoPiquete()
                        mensagemFeedback = msg
                        if (ok) audioVoz.tocarChuvaPasto() else audioVoz.tocarErro()
                        audioVoz.falar(msg, interromper = true)
                    }
                )

                BotaoFazendaAcessivel(
                    titulo = "Comprar Touro Nelore PO (R$ ${EstadoFazendaGado.CUSTO_TOURO_NELORE})",
                    descricao = "Com vacas matrizes na fazenda, gera novos bezerros Nelore periodicamente.",
                    corFundo = Color(0xFF4338CA),
                    corBorda = paleta.borda,
                    onClick = {
                        val (ok, msg) = estadoFazenda.comprarTouroReprodutor(RacaBovina.NELORE)
                        mensagemFeedback = msg
                        if (ok) audioVoz.tocarMugidoGado() else audioVoz.tocarErro()
                        audioVoz.falar(msg, interromper = true)
                    }
                )

                BotaoFazendaAcessivel(
                    titulo = "Comprar Touro Angus PO (R$ ${EstadoFazendaGado.CUSTO_TOURO_ANGUS})",
                    descricao = "Em vacas Nelore, produz bezerros de Cruzamento Industrial F1 com ganho rápido e ágio no frigorífico.",
                    corFundo = Color(0xFF6D28D9),
                    corBorda = paleta.borda,
                    onClick = {
                        val (ok, msg) = estadoFazenda.comprarTouroReprodutor(RacaBovina.ANGUS)
                        mensagemFeedback = msg
                        if (ok) audioVoz.tocarMugidoGado() else audioVoz.tocarErro()
                        audioVoz.falar(msg, interromper = true)
                    }
                )

                BotaoVoltarSede(paleta, audioVoz) { subTela = SubTelaFazenda.SEDE }
            }

            SubTelaFazenda.CONQUISTAS_EXPANSAO -> {
                Text(
                    text = "NÍVEL, CAMINHÕES E EXPANSÃO DE FAZENDAS",
                    color = paleta.titulo,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.semantics { heading() }
                )

                // Cartão de Progresso de Nível
                val xpProximo = estadoFazenda.xpNecessarioProximoNivel()
                val textoProgresso = if (estadoFazenda.nivelPecuarista >= 5) {
                    "Nível máximo alcançado: Nível 5, ${estadoFazenda.tituloNivelAtual()}."
                } else {
                    "Nível ${estadoFazenda.nivelPecuarista}, ${estadoFazenda.tituloNivelAtual()}. Experiência: ${estadoFazenda.experienciaXp} de $xpProximo pontos para o Nível ${estadoFazenda.nivelPecuarista + 1}."
                }
                Card(
                    colors = CardDefaults.cardColors(containerColor = paleta.cartao),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(2.dp, paleta.titulo, RoundedCornerShape(14.dp))
                        .semantics(mergeDescendants = true) {
                            contentDescription = "$textoProgresso Renda extra mensal atual de fazendas e caminhões: ${estadoFazenda.rendaMensalExtras()} reais."
                        }
                ) {
                    Column(
                        modifier = Modifier
                            .padding(14.dp)
                            .clearAndSetSemantics {},
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Nível ${estadoFazenda.nivelPecuarista} - ${estadoFazenda.tituloNivelAtual()}",
                            color = paleta.titulo,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = if (estadoFazenda.nivelPecuarista >= 5) {
                                "Experiência: ${estadoFazenda.experienciaXp} XP (Nível Máximo!)"
                            } else {
                                "Experiência: ${estadoFazenda.experienciaXp} / $xpProximo XP para Nível ${estadoFazenda.nivelPecuarista + 1}"
                            },
                            color = paleta.textoPrincipal,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        LinearProgressIndicator(
                            progress = { estadoFazenda.progressoNivelFracao() },
                            color = paleta.titulo,
                            trackColor = Color(0xFF1F2937),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                        )
                        Text(
                            text = "Renda extra mensal (Fazendas + Fretes): R$ ${estadoFazenda.rendaMensalExtras()}/mês",
                            color = paleta.textoSecundario,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Seção Caminhões Boiadeiros
                Text(
                    text = "FROTA DE CAMINHÕES BOIADEIROS",
                    color = paleta.titulo,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier
                        .align(Alignment.Start)
                        .semantics { heading() }
                )

                TipoCaminhaoBoiadeiro.entries.forEach { caminhao ->
                    key(caminhao.name) {
                        val jaPossui = estadoFazenda.caminhoesComprados.contains(caminhao)
                        val nivelOk = estadoFazenda.nivelPecuarista >= caminhao.nivelMinimo
                        val dinheiroOk = estadoFazenda.dinheiro >= caminhao.preco
                        val statusTexto = when {
                            jaPossui -> "Já conquistado na sua frota"
                            !nivelOk -> "Bloqueado - Requer Nível ${caminhao.nivelMinimo}"
                            !dinheiroOk -> "Liberado pelo nível - Faltam R$ ${caminhao.preco - estadoFazenda.dinheiro}"
                            else -> "Disponível para compra agora"
                        }

                        Card(
                            colors = CardDefaults.cardColors(containerColor = paleta.cartao),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(
                                    width = if (jaPossui || (nivelOk && dinheiroOk)) 2.dp else 1.dp,
                                    color = if (jaPossui) paleta.titulo else paleta.borda,
                                    shape = RoundedCornerShape(14.dp)
                                )
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .semantics(mergeDescendants = true) {
                                            contentDescription = "${caminhao.nome}. Requer Nível ${caminhao.nivelMinimo}. Preço: ${caminhao.preco} reais. Status: $statusTexto. ${caminhao.descricao}"
                                        },
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = caminhao.nome,
                                        color = paleta.titulo,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        modifier = Modifier.clearAndSetSemantics {}
                                    )
                                    Text(
                                        text = "Requer Nível ${caminhao.nivelMinimo} | Preço: R$ ${caminhao.preco} | Capacidade: ${caminhao.capacidadeCabecas} cabeças",
                                        color = paleta.textoPrincipal,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.clearAndSetSemantics {}
                                    )
                                    Text(
                                        text = caminhao.descricao,
                                        color = paleta.textoSecundario,
                                        fontSize = 13.sp,
                                        modifier = Modifier.clearAndSetSemantics {}
                                    )
                                    Text(
                                        text = "Status: $statusTexto",
                                        color = if (jaPossui || (nivelOk && dinheiroOk)) paleta.titulo else Color(0xFFFCA5A5),
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.clearAndSetSemantics {}
                                    )
                                }

                                BotaoFazendaAcessivel(
                                    titulo = when {
                                        jaPossui -> "Caminhão Conquistado"
                                        !nivelOk -> "Bloqueado (Suba para o Nível ${caminhao.nivelMinimo})"
                                        else -> "Comprar ${caminhao.nome} (R$ ${caminhao.preco})"
                                    },
                                    descricao = statusTexto,
                                    corFundo = when {
                                        jaPossui -> paleta.neutroBotao
                                        nivelOk && dinheiroOk -> paleta.verdeAcao
                                        !nivelOk -> paleta.neutroBotao
                                        else -> paleta.ambarAcao
                                    },
                                    corBorda = if (nivelOk && dinheiroOk && !jaPossui) paleta.titulo else paleta.borda,
                                    onClick = {
                                        val (ok, msg) = estadoFazenda.comprarCaminhao(caminhao)
                                        mensagemFeedback = msg
                                        if (ok) {
                                            audioVoz.tocarCaminhaoBoiadeiro()
                                            if (estadoFazenda.conectadoBluetooth) {
                                                gerenciadorBt.enviarComando(estadoFazenda.gerarComandoSyncStatus(nomeJogador))
                                            }
                                        } else {
                                            audioVoz.tocarErro()
                                        }
                                        audioVoz.falar(msg, interromper = true)
                                    }
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Seção Compra de Novas Fazendas
                Text(
                    text = "EXPANSÃO DE FAZENDAS PELO BRASIL",
                    color = paleta.titulo,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier
                        .align(Alignment.Start)
                        .semantics { heading() }
                )

                PropriedadeRural.entries.forEach { fazenda ->
                    key(fazenda.name) {
                        val jaPossui = estadoFazenda.fazendasConquistadas.contains(fazenda)
                        val nivelOk = estadoFazenda.nivelPecuarista >= fazenda.nivelMinimo
                        val dinheiroOk = estadoFazenda.dinheiro >= fazenda.preco
                        val statusTexto = when {
                            jaPossui -> "Propriedade já pertence a você"
                            !nivelOk -> "Bloqueada - Requer Nível ${fazenda.nivelMinimo}"
                            !dinheiroOk -> "Liberada pelo nível - Faltam R$ ${fazenda.preco - estadoFazenda.dinheiro}"
                            else -> "Disponível para compra agora"
                        }

                        Card(
                            colors = CardDefaults.cardColors(containerColor = paleta.cartao),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(
                                    width = if (jaPossui || (nivelOk && dinheiroOk)) 2.dp else 1.dp,
                                    color = if (jaPossui) paleta.titulo else paleta.borda,
                                    shape = RoundedCornerShape(14.dp)
                                )
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .semantics(mergeDescendants = true) {
                                            contentDescription = "${fazenda.nome}, região ${fazenda.regiao}. Requer Nível ${fazenda.nivelMinimo}. Preço: ${fazenda.preco} reais. Status: $statusTexto. ${fazenda.descricao}"
                                        },
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = "${fazenda.nome} (${fazenda.regiao})",
                                        color = paleta.titulo,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        modifier = Modifier.clearAndSetSemantics {}
                                    )
                                    if (fazenda.preco > 0) {
                                        Text(
                                            text = "Requer Nível ${fazenda.nivelMinimo} | Preço: R$ ${fazenda.preco} | Renda: R$ ${fazenda.rendaMensal}/mês",
                                            color = paleta.textoPrincipal,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.clearAndSetSemantics {}
                                        )
                                    }
                                    Text(
                                        text = fazenda.descricao,
                                        color = paleta.textoSecundario,
                                        fontSize = 13.sp,
                                        modifier = Modifier.clearAndSetSemantics {}
                                    )
                                    Text(
                                        text = "Status: $statusTexto",
                                        color = if (jaPossui || (nivelOk && dinheiroOk)) paleta.titulo else Color(0xFFFCA5A5),
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.clearAndSetSemantics {}
                                    )
                                }

                                if (fazenda.preco > 0) {
                                    BotaoFazendaAcessivel(
                                        titulo = when {
                                            jaPossui -> "Fazenda Conquistada"
                                            !nivelOk -> "Bloqueada (Suba para o Nível ${fazenda.nivelMinimo})"
                                            else -> "Comprar ${fazenda.nome} (R$ ${fazenda.preco})"
                                        },
                                        descricao = statusTexto,
                                        corFundo = when {
                                            jaPossui -> paleta.neutroBotao
                                            nivelOk && dinheiroOk -> paleta.verdeAcao
                                            !nivelOk -> paleta.neutroBotao
                                            else -> paleta.ambarAcao
                                        },
                                        corBorda = if (nivelOk && dinheiroOk && !jaPossui) paleta.titulo else paleta.borda,
                                        onClick = {
                                            val (ok, msg) = estadoFazenda.comprarFazenda(fazenda)
                                            mensagemFeedback = msg
                                            if (ok) {
                                                audioVoz.tocarVitoria()
                                                if (estadoFazenda.conectadoBluetooth) {
                                                    gerenciadorBt.enviarComando(estadoFazenda.gerarComandoSyncStatus(nomeJogador))
                                                }
                                            } else {
                                                audioVoz.tocarErro()
                                            }
                                            audioVoz.falar(msg, interromper = true)
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                BotaoVoltarSede(paleta, audioVoz) { subTela = SubTelaFazenda.SEDE }
            }

            SubTelaFazenda.BLUETOOTH_FEIRA -> {
                Text(
                    text = "FEIRA E DESAFIO VIA BLUETOOTH",
                    color = paleta.titulo,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.semantics { heading() }
                )

                if (!estadoFazenda.conectadoBluetooth) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = paleta.cartao),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.5.dp, paleta.borda, RoundedCornerShape(14.dp))
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Modo Multijogador Sem Internet",
                                color = paleta.titulo,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Conecte dois celulares pareados via Bluetooth para negociar lotes de gado entre fazendas, enviar ração como parceiro ou disputar o Desafio da Safra de 150 arrobas!",
                                color = paleta.textoPrincipal,
                                fontSize = 14.sp
                            )
                        }
                    }

                    BotaoFazendaAcessivel(
                        titulo = "Abrir Sala Bluetooth para Conectar",
                        descricao = "Abre a sala Bluetooth dos Jogos da Luna com a Fazenda Gado de Corte já selecionada.",
                        corFundo = paleta.azulAcao,
                        corBorda = paleta.titulo,
                        onClick = {
                            audioVoz.tocarConfirmar()
                            aoAbrirSalaBluetooth()
                        }
                    )
                } else {
                    val amigo = estadoFazenda.placarAmigoBt
                    val nomeVizinho = amigo?.nomeFazendeiro ?: estadoFazenda.nomeAmigoBt ?: "Vizinho"

                    // Placar comparativo ao vivo
                    Card(
                        colors = CardDefaults.cardColors(containerColor = paleta.cartao),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(2.dp, paleta.titulo, RoundedCornerShape(14.dp))
                            .semantics(mergeDescendants = true) {
                                contentDescription = if (amigo != null) {
                                    "Placar comparativo. Você: ${formatarArrobas(estadoFazenda.arrobasVendidasTotal)} arrobas e patrimônio de ${estadoFazenda.calcularPatrimonioTotal()} reais. " +
                                        "$nomeVizinho: ${formatarArrobas(amigo.arrobasVendidas)} arrobas, ${amigo.totalCabecas} cabeças e patrimônio de ${amigo.patrimonioTotal} reais."
                                } else {
                                    "Conectado com $nomeVizinho via Bluetooth. Toque em Sincronizar Placar para receber os dados do amigo."
                                }
                            }
                    ) {
                        Column(
                            modifier = Modifier
                                .padding(14.dp)
                                .clearAndSetSemantics {},
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "PLACAR COMPARATIVO DA SAFRA",
                                color = paleta.titulo,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = "Você ($nomeJogador): ${formatarArrobas(estadoFazenda.arrobasVendidasTotal)} @ | R$ ${estadoFazenda.calcularPatrimonioTotal()} | ${estadoFazenda.totalCabecas()} cab.",
                                color = paleta.textoPrincipal,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            if (amigo != null) {
                                Text(
                                    text = "$nomeVizinho: ${formatarArrobas(amigo.arrobasVendidas)} @ | R$ ${amigo.patrimonioTotal} | ${amigo.totalCabecas} cab.",
                                    color = paleta.textoSecundario,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            } else {
                                Text(
                                    text = "Aguardando sincronização do placar de $nomeVizinho...",
                                    color = paleta.textoSecundario,
                                    fontSize = 13.sp
                                )
                            }
                            if (estadoFazenda.desafioSafraAtivo) {
                                Text(
                                    text = estadoFazenda.ultimoResultadoDesafioBt
                                        ?: "Desafio da Safra ativo: quem vender 150 arrobas primeiro vence!",
                                    color = paleta.titulo,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    // Oferta recebida pendente
                    val oferta = estadoFazenda.ofertaRecebidaBt
                    if (oferta != null) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = paleta.ambarAcao),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(2.dp, paleta.titulo, RoundedCornerShape(14.dp))
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "OFERTA DE GADO RECEBIDA DE ${oferta.nomeVendedor.uppercase()}",
                                    color = Color.White,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = "${oferta.cabecas} cabeças de ${oferta.raca.nome} (${oferta.fase.nome}, ${oferta.pesoMedioKg.roundToInt()} kg) por R$ ${oferta.precoTotal}",
                                    color = Color.White,
                                    fontSize = 14.sp
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    BotaoCompactoAcessivel(
                                        texto = "Aceitar Compra",
                                        descricao = "Aceitar e comprar o lote de ${oferta.nomeVendedor} por ${oferta.precoTotal} reais",
                                        corFundo = paleta.verdeAcao,
                                        modifier = Modifier.weight(1f),
                                        onClick = {
                                            val (ok, resposta) = estadoFazenda.aceitarOfertaBluetooth()
                                            if (ok) {
                                                gerenciadorBt.enviarComando(resposta)
                                                gerenciadorBt.enviarComando(estadoFazenda.gerarComandoSyncStatus(nomeJogador))
                                                audioVoz.tocarSinoLeilao()
                                                mensagemFeedback = "Negócio fechado com ${oferta.nomeVendedor}! Lote incorporado à sua fazenda."
                                            } else {
                                                audioVoz.tocarErro()
                                                mensagemFeedback = resposta
                                            }
                                            audioVoz.falar(mensagemFeedback, interromper = true)
                                        }
                                    )
                                    BotaoCompactoAcessivel(
                                        texto = "Recusar",
                                        descricao = "Recusar a oferta recebida de ${oferta.nomeVendedor}",
                                        corFundo = paleta.vermelhoAlerta,
                                        modifier = Modifier.weight(1f),
                                        onClick = {
                                            val cmdRecusa = estadoFazenda.recusarOfertaBluetooth()
                                            if (cmdRecusa != null) gerenciadorBt.enviarComando(cmdRecusa)
                                            audioVoz.tocarPassar()
                                            mensagemFeedback = "Oferta recusada."
                                            audioVoz.falar(mensagemFeedback, interromper = true)
                                        }
                                    )
                                }
                            }
                        }
                    }

                    // Enviar oferta de venda de lote para o amigo
                    if (estadoFazenda.lotes.isNotEmpty()) {
                        val loteSelecionado = estadoFazenda.lotes.firstOrNull { it.id == loteOfertaBtId }
                            ?: estadoFazenda.lotes.first()
                        val precoSugerido = maxOf(2_000, estadoFazenda.valorEstimadoLote(loteSelecionado) + ajustePrecoBt)

                        Card(
                            colors = CardDefaults.cardColors(containerColor = paleta.cartao),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.5.dp, paleta.borda, RoundedCornerShape(14.dp))
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "VENDER LOTE PARA $nomeVizinho",
                                    color = paleta.titulo,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.semantics { heading() }
                                )
                                Text(
                                    text = "Lote: ${loteSelecionado.nome} (${loteSelecionado.cabecas} cab., ${loteSelecionado.pesoMedioKg.roundToInt()} kg) | Preço pedido: R$ $precoSugerido",
                                    color = paleta.textoPrincipal,
                                    fontSize = 14.sp
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    BotaoCompactoAcessivel(
                                        texto = "Trocar Lote",
                                        descricao = "Selecionar outro lote da sua fazenda para oferecer",
                                        corFundo = paleta.neutroBotao,
                                        modifier = Modifier.weight(1f),
                                        onClick = {
                                            val ids = estadoFazenda.lotes.map { it.id }
                                            val idx = ids.indexOf(loteSelecionado.id)
                                            loteOfertaBtId = ids[(idx + 1) % ids.size]
                                            ajustePrecoBt = 0
                                            val novoLote = estadoFazenda.lotes.first { it.id == loteOfertaBtId }
                                            audioVoz.tocarNavegar()
                                            audioVoz.falar("Lote selecionado para oferta: ${novoLote.nome}.", interromper = true)
                                        }
                                    )
                                    BotaoCompactoAcessivel(
                                        texto = "- R$ 1.000",
                                        descricao = "Reduzir preço pedido em mil reais",
                                        corFundo = paleta.neutroBotao,
                                        modifier = Modifier.weight(1f),
                                        onClick = {
                                            ajustePrecoBt -= 1000
                                            audioVoz.tocarNavegar()
                                            val novoPreco = maxOf(2_000, estadoFazenda.valorEstimadoLote(loteSelecionado) + ajustePrecoBt)
                                            audioVoz.falar("Preço ajustado para $novoPreco reais.", interromper = true)
                                        }
                                    )
                                    BotaoCompactoAcessivel(
                                        texto = "+ R$ 1.000",
                                        descricao = "Aumentar preço pedido em mil reais",
                                        corFundo = paleta.neutroBotao,
                                        modifier = Modifier.weight(1f),
                                        onClick = {
                                            ajustePrecoBt += 1000
                                            audioVoz.tocarNavegar()
                                            val novoPreco = maxOf(2_000, estadoFazenda.valorEstimadoLote(loteSelecionado) + ajustePrecoBt)
                                            audioVoz.falar("Preço ajustado para $novoPreco reais.", interromper = true)
                                        }
                                    )
                                }

                                BotaoFazendaAcessivel(
                                    titulo = "Enviar Oferta de Venda (R$ $precoSugerido)",
                                    descricao = "Envia proposta de venda do ${loteSelecionado.nome} para $nomeVizinho via Bluetooth.",
                                    corFundo = paleta.verdeAcao,
                                    corBorda = paleta.titulo,
                                    onClick = {
                                        val cmd = estadoFazenda.gerarComandoOfertaBluetooth(
                                            nomeVendedor = nomeJogador,
                                            loteId = loteSelecionado.id,
                                            precoTotal = precoSugerido
                                        )
                                        if (cmd != null) {
                                            gerenciadorBt.enviarComando(cmd)
                                            audioVoz.tocarSinoLeilao()
                                            mensagemFeedback = "Oferta enviada para $nomeVizinho: ${loteSelecionado.nome} por $precoSugerido reais."
                                        } else {
                                            audioVoz.tocarErro()
                                            mensagemFeedback = "Não foi possível gerar a oferta deste lote."
                                        }
                                        audioVoz.falar(mensagemFeedback, interromper = true)
                                    }
                                )
                            }
                        }
                    }

                    // Ações de parceria e desafio
                    BotaoFazendaAcessivel(
                        titulo = "Iniciar / Atualizar Desafio da Safra (150 @)",
                        descricao = "Convida o amigo conectado para disputar quem vende 150 arrobas primeiro e atualiza o placar.",
                        corFundo = paleta.ambarAcao,
                        corBorda = paleta.borda,
                        onClick = {
                            estadoFazenda.desafioSafraAtivo = true
                            gerenciadorBt.enviarComando("FAZENDA_DESAFIO_INICIAR:$nomeJogador")
                            gerenciadorBt.enviarComando(estadoFazenda.gerarComandoSyncStatus(nomeJogador))
                            audioVoz.tocarSinoLeilao()
                            mensagemFeedback = "Desafio da Safra enviado e placar sincronizado com $nomeVizinho!"
                            audioVoz.falar(mensagemFeedback, interromper = true)
                        }
                    )

                    BotaoFazendaAcessivel(
                        titulo = "Enviar 10 Sacos de Ração para $nomeVizinho",
                        descricao = "Parceria cooperativa: doa 10 unidades do seu estoque de ração para a fazenda do amigo.",
                        corFundo = paleta.azulAcao,
                        corBorda = paleta.borda,
                        onClick = {
                            if (estadoFazenda.estoqueRacao >= 10) {
                                estadoFazenda.estoqueRacao -= 10
                                gerenciadorBt.enviarComando("FAZENDA_AJUDA_RACAO:$nomeJogador:10")
                                gerenciadorBt.enviarComando(estadoFazenda.gerarComandoSyncStatus(nomeJogador))
                                audioVoz.tocarConfirmar()
                                mensagemFeedback = "Você enviou 10 sacos de ração para $nomeVizinho! Estoque atual: ${estadoFazenda.estoqueRacao}."
                            } else {
                                audioVoz.tocarErro()
                                mensagemFeedback = "Estoque insuficiente. Você precisa de pelo menos 10 sacos de ração para doar."
                            }
                            audioVoz.falar(mensagemFeedback, interromper = true)
                        }
                    )
                }

                BotaoVoltarSede(paleta, audioVoz) { subTela = SubTelaFazenda.SEDE }
            }

            SubTelaFazenda.RELATORIO_AJUDA -> {
                Text(
                    text = "GUIA PRÁTICO DA PECUÁRIA DE CORTE",
                    color = paleta.titulo,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.semantics { heading() }
                )

                Card(
                    colors = CardDefaults.cardColors(containerColor = paleta.cartao),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.5.dp, paleta.borda, RoundedCornerShape(14.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Como vencer: alcance 250 arrobas vendidas ao frigorífico ou 250.000 reais de patrimônio total.",
                            color = paleta.titulo,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "1. Estações: nas Águas (Outubro a Março), o capim cresce bem e o pasto com sal mineral tem ótimo custo-benefício. Na Seca (Abril a Setembro), use Suplemento Proteico ou Confinamento para o gado não emagrecer.",
                            color = paleta.textoPrincipal,
                            fontSize = 14.sp
                        )
                        Text(
                            text = "2. Pastejo Rotacionado: mova os lotes para piquetes descansados. Piquetes vazios recuperam o capim naturalmente.",
                            color = paleta.textoPrincipal,
                            fontSize = 14.sp
                        )
                        Text(
                            text = "3. Sanidade: mantenha a vacina contra clostridioses e o vermífugo em dia para evitar quedas de saúde e perdas de cabeças.",
                            color = paleta.textoPrincipal,
                            fontSize = 14.sp
                        )
                        Text(
                            text = "4. Genética e Abate: bois podem ser vendidos no frigorífico a partir de 450 quilos. Acima de 490 quilos com boa saúde ganham bônus de Boi Precoce. Cruzamento F1 (Touro Angus com vacas Nelore) e Angus puro pagam ágio extra por arroba.",
                            color = paleta.textoPrincipal,
                            fontSize = 14.sp
                        )
                        Text(
                            text = "5. Níveis, Caminhões e Fazendas: cuide do rebanho e venda lotes no frigorífico para ganhar experiência e subir de nível. A partir do Nível 2 você desbloqueia caminhões boiadeiros (aumentam o lucro da venda e dão renda de frete) e novas fazendas com mais piquetes e renda mensal.",
                            color = paleta.textoPrincipal,
                            fontSize = 14.sp
                        )
                        Text(
                            text = "6. Bluetooth: jogue com um amigo em outro celular sem internet, negociando lotes de gado e disputando quem vende 150 arrobas primeiro.",
                            color = paleta.textoPrincipal,
                            fontSize = 14.sp
                        )
                    }
                }

                Text(
                    text = "HISTÓRICO RECENTE DA FAZENDA",
                    color = paleta.titulo,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.semantics { heading() }
                )

                estadoFazenda.historicoEventos.take(10).forEach { evento ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = paleta.cartaoDestaque),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = evento,
                            color = paleta.textoPrincipal,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }

                BotaoVoltarSede(paleta, audioVoz) { subTela = SubTelaFazenda.SEDE }
            }

            SubTelaFazenda.FIM_JOGO -> {
                val venceu = estadoFazenda.vitoriaFazenda
                Text(
                    text = if (venceu) "PECUARISTA CAMPEÃO!" else "FIM DA SAFRA",
                    color = if (venceu) paleta.titulo else Color(0xFFFCA5A5),
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.semantics { heading() }
                )

                Card(
                    colors = CardDefaults.cardColors(containerColor = paleta.cartao),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(2.dp, paleta.titulo, RoundedCornerShape(14.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = if (venceu) {
                                "Parabéns, $nomeJogador! Sua gestão de pastagens, sanidade, nutrição e genética transformou a propriedade em referência na pecuária de corte."
                            } else {
                                "A fazenda encerrou as atividades sem caixa e sem rebanho. Ajuste o controle de custos na seca e tente uma nova safra."
                            },
                            color = paleta.textoPrincipal,
                            fontSize = 15.sp
                        )
                        Text(
                            text = "Meses jogados: ${estadoFazenda.mesesJogados} | Nível ${estadoFazenda.nivelPecuarista} | Fazendas: ${estadoFazenda.fazendasConquistadas.size}/4 | Caminhões: ${estadoFazenda.caminhoesComprados.size}/3 | Arrobas vendidas: ${formatarArrobas(estadoFazenda.arrobasVendidasTotal)} @ | Patrimônio final: R$ ${estadoFazenda.calcularPatrimonioTotal()}",
                            color = paleta.titulo,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                if (venceu) {
                    BotaoFazendaAcessivel(
                        titulo = "Continuar Jogando (Expandir Império de Fazendas e Caminhões)",
                        descricao = "Mantém sua fazenda atual ativa para continuar subindo de nível e comprando todos os caminhões e fazendas.",
                        corFundo = paleta.azulAcao,
                        corBorda = paleta.titulo,
                        onClick = {
                            estadoFazenda.ativarModoContinuoAposVitoria()
                            subTela = SubTelaFazenda.CONQUISTAS_EXPANSAO
                            audioVoz.tocarConfirmar()
                            val msg = "Modo Império Pecuário ativado! Continue subindo de nível para conquistar todos os caminhões e fazendas."
                            mensagemFeedback = msg
                            audioVoz.falar(msg, interromper = true)
                        }
                    )
                }

                BotaoFazendaAcessivel(
                    titulo = "Iniciar Nova Fazenda",
                    descricao = "Reinicia a simulação da fazenda de gado de corte do zero.",
                    corFundo = paleta.verdeAcao,
                    corBorda = paleta.titulo,
                    onClick = {
                        estadoFazenda.resetar()
                        vitoriaJaRegistrada = false
                        subTela = SubTelaFazenda.SEDE
                        audioVoz.tocarMugidoGado()
                        val msg = "Nova fazenda iniciada! Você começa em Janeiro com 6 garrotes Nelore e 32.000 reais em caixa."
                        mensagemFeedback = msg
                        audioVoz.falar(msg, interromper = true)
                    }
                )

                BotaoFazendaAcessivel(
                    titulo = "Voltar ao Menu dos Jogos da Luna",
                    descricao = "Retorna à tela principal dos Jogos da Luna.",
                    corFundo = paleta.neutroBotao,
                    corBorda = paleta.borda,
                    onClick = aoVoltarMenu
                )
            }
        }
    }
}

/**
 * Painel visual estilizado da fazenda para jogadores videntes e com baixa visão.
 * O Canvas é decorativo (ignorado pelo TalkBack), enquanto o rótulo textual e o painel
 * principal garantem equivalência total de informação.
 */
@Composable
private fun PainelVisualFazenda(
    estadoFazenda: EstadoFazendaGado,
    altoContraste: Boolean
) {
    val estacao = estadoFazenda.obterEstacaoAtual()
    val mediaPasto = if (estadoFazenda.piquetes.isNotEmpty()) {
        estadoFazenda.piquetes.map { it.qualidadeCapim }.average().roundToInt()
    } else 80
    val cabecas = estadoFazenda.totalCabecas()
    val borda = if (altoContraste) Color(0xFFFFEE00) else Color(0xFF4ADE80)

    val corCeu = when {
        altoContraste -> Color(0xFF0A0A0A)
        estacao == EstacaoAno.AGUAS -> Color(0xFF1E3A5F)
        else -> Color(0xFF451A03)
    }
    val corPasto = when {
        altoContraste -> Color(0xFF14532D)
        mediaPasto >= 70 -> Color(0xFF166534)
        mediaPasto >= 45 -> Color(0xFF4D7C0F)
        else -> Color(0xFF78350F)
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = corCeu),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.5.dp, borda, RoundedCornerShape(14.dp))
            .semantics(mergeDescendants = true) {
                contentDescription = "Cenário da fazenda: Nível ${estadoFazenda.nivelPecuarista}, ${estadoFazenda.fazendasConquistadas.size} fazenda(s), ${estadoFazenda.caminhoesComprados.size} caminhão(ões), ${estacao.nome}, pastagem média em $mediaPasto por cento, $cabecas cabeças no campo${if (estadoFazenda.possuiConfinamento) " e confinamento construído" else ""}."
            }
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(116.dp)
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .clearAndSetSemantics {}
            ) {
                val w = size.width
                val h = size.height

                // Sol ou nuvem de chuva conforme estação
                if (estacao == EstacaoAno.AGUAS) {
                    drawCircle(
                        color = Color(0xFF93C5FD),
                        radius = 22f,
                        center = Offset(w * 0.82f, h * 0.26f)
                    )
                    drawCircle(
                        color = Color(0xFFBFDBFE),
                        radius = 16f,
                        center = Offset(w * 0.77f, h * 0.28f)
                    )
                    // Linhas sutis de chuva
                    for (i in 0..4) {
                        val x = w * (0.72f + i * 0.04f)
                        drawLine(
                            color = Color(0xFF60A5FA),
                            start = Offset(x, h * 0.40f),
                            end = Offset(x - 6f, h * 0.54f),
                            strokeWidth = 3f
                        )
                    }
                } else {
                    drawCircle(
                        color = Color(0xFFFBBF24),
                        radius = 24f,
                        center = Offset(w * 0.84f, h * 0.28f)
                    )
                }

                // Colina do pasto
                val pathPasto = Path().apply {
                    moveTo(0f, h * 0.62f)
                    quadraticTo(w * 0.35f, h * 0.45f, w * 0.70f, h * 0.60f)
                    quadraticTo(w * 0.88f, h * 0.68f, w, h * 0.56f)
                    lineTo(w, h)
                    lineTo(0f, h)
                    close()
                }
                drawPath(path = pathPasto, color = corPasto)

                // Cerca de madeira estilizada
                val yCerca = h * 0.68f
                drawLine(
                    color = Color(0xFFD97706),
                    start = Offset(0f, yCerca),
                    end = Offset(w, yCerca),
                    strokeWidth = 3f
                )
                for (i in 0..8) {
                    val xPoste = w * (i / 8f)
                    drawLine(
                        color = Color(0xFFB45309),
                        start = Offset(xPoste, yCerca - 8f),
                        end = Offset(xPoste, yCerca + 14f),
                        strokeWidth = 4f
                    )
                }

                // Galpão de confinamento (se construído)
                if (estadoFazenda.possuiConfinamento) {
                    drawRoundRect(
                        color = Color(0xFF991B1B),
                        topLeft = Offset(w * 0.06f, h * 0.36f),
                        size = Size(68f, 40f),
                        cornerRadius = CornerRadius(6f, 6f)
                    )
                    val telhado = Path().apply {
                        moveTo(w * 0.04f, h * 0.38f)
                        lineTo(w * 0.06f + 34f, h * 0.22f)
                        lineTo(w * 0.06f + 78f, h * 0.38f)
                        close()
                    }
                    drawPath(telhado, color = Color(0xFFE2E8F0))
                }

                // Caminhão boiadeiro estilizado na fazenda (quando o jogador já conquistou pelo menos 1)
                if (estadoFazenda.caminhoesComprados.isNotEmpty()) {
                    val tx = w * 0.56f
                    val ty = h * 0.42f
                    // Gaiola boiadeira de madeira
                    drawRoundRect(
                        color = Color(0xFFB45309),
                        topLeft = Offset(tx, ty),
                        size = Size(54f, 24f),
                        cornerRadius = CornerRadius(4f, 4f)
                    )
                    // Cabine do caminhão
                    drawRoundRect(
                        color = Color(0xFFDC2626),
                        topLeft = Offset(tx + 54f, ty + 6f),
                        size = Size(22f, 18f),
                        cornerRadius = CornerRadius(4f, 4f)
                    )
                    // Janela da cabine
                    drawRoundRect(
                        color = Color(0xFFBAE6FD),
                        topLeft = Offset(tx + 62f, ty + 9f),
                        size = Size(10f, 7f),
                        cornerRadius = CornerRadius(2f, 2f)
                    )
                    // Rodas
                    drawCircle(color = Color(0xFF111827), radius = 6f, center = Offset(tx + 14f, ty + 26f))
                    drawCircle(color = Color(0xFF111827), radius = 6f, center = Offset(tx + 40f, ty + 26f))
                    drawCircle(color = Color(0xFF111827), radius = 6f, center = Offset(tx + 66f, ty + 26f))
                }

                // Silhuetas estilizadas do gado (até 10 representações)
                val qtdDesenho = cabecas.coerceIn(0, 10)
                for (i in 0 until qtdDesenho) {
                    val bx = w * (0.24f + i * 0.072f)
                    val by = h * (0.76f + if (i % 2 == 0) 0.02f else 0.08f)
                    val corBoi = if (i % 3 == 0) Color(0xFFF8FAFC) else Color(0xFF1F2937)
                    drawRoundRect(
                        color = corBoi,
                        topLeft = Offset(bx, by),
                        size = Size(22f, 12f),
                        cornerRadius = CornerRadius(4f, 4f)
                    )
                    drawCircle(
                        color = corBoi,
                        radius = 4.5f,
                        center = Offset(bx + 24f, by + 3f)
                    )
                }
            }

            // Legenda visual clara no canto superior esquerdo
            Column(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(10.dp)
                    .clearAndSetSemantics {}
            ) {
                Text(
                    text = "${estacao.nome} | Pasto médio: $mediaPasto%",
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = estadoFazenda.tendenciaMercado,
                    color = Color(0xFFFEF08A),
                    fontSize = 12.sp,
                    maxLines = 2
                )
            }
        }
    }
}

@Composable
private fun BotaoFazendaAcessivel(
    titulo: String,
    descricao: String,
    corFundo: Color,
    corBorda: Color,
    onClick: () -> Unit
) {
    val tituloLimpo = limparSimbolosFazenda(titulo)
    val descLimpa = limparSimbolosFazenda(descricao)
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(containerColor = corFundo, contentColor = Color.White),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 58.dp)
            .border(1.5.dp, corBorda.copy(alpha = 0.75f), RoundedCornerShape(12.dp))
            .semantics(mergeDescendants = true) {
                contentDescription = "$tituloLimpo. $descLimpa"
                role = Role.Button
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp)
                .clearAndSetSemantics {},
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                text = titulo,
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = descricao,
                color = Color(0xFFE2E8F0),
                fontSize = 12.sp
            )
        }
    }
}

@Composable
private fun BotaoCompactoAcessivel(
    texto: String,
    descricao: String,
    corFundo: Color,
    modifier: Modifier = Modifier,
    selecionado: Boolean = false,
    onClick: () -> Unit
) {
    val descLimpa = limparSimbolosFazenda(descricao)
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(containerColor = corFundo, contentColor = Color.White),
        shape = RoundedCornerShape(10.dp),
        modifier = modifier
            .defaultMinSize(minHeight = 50.dp)
            .semantics(mergeDescendants = true) {
                contentDescription = descLimpa
                role = Role.Button
                selected = selecionado
                if (selecionado) stateDescription = "Selecionado"
            }
    ) {
        Text(
            text = texto,
            color = Color.White,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier.clearAndSetSemantics {}
        )
    }
}

@Composable
private fun BotaoSelecaoAcessivel(
    titulo: String,
    descricao: String,
    selecionado: Boolean,
    paleta: PaletaFazenda,
    onClick: () -> Unit
) {
    val corFundo = if (selecionado) paleta.ambarAcao else paleta.cartao
    val corBorda = if (selecionado) paleta.titulo else paleta.borda.copy(alpha = 0.5f)
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(containerColor = corFundo, contentColor = Color.White),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 54.dp)
            .border(if (selecionado) 2.5.dp else 1.dp, corBorda, RoundedCornerShape(12.dp))
            .semantics(mergeDescendants = true) {
                contentDescription = limparSimbolosFazenda(descricao)
                role = Role.Button
                selected = selecionado
                stateDescription = if (selecionado) "Selecionado" else "Não selecionado"
            }
    ) {
        Text(
            text = titulo,
            color = Color.White,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .fillMaxWidth()
                .clearAndSetSemantics {}
        )
    }
}

@Composable
private fun BotaoVoltarSede(
    paleta: PaletaFazenda,
    audioVoz: GerenciadorAudioVoz,
    aoVoltarSede: () -> Unit
) {
    Spacer(modifier = Modifier.height(6.dp))
    BotaoFazendaAcessivel(
        titulo = "Voltar para a Sede da Fazenda",
        descricao = "Retorna à tela principal da sua fazenda.",
        corFundo = paleta.neutroBotao,
        corBorda = paleta.borda,
        onClick = {
            audioVoz.tocarNavegar()
            aoVoltarSede()
            audioVoz.falar("De volta à Sede da Fazenda.", interromper = true)
        }
    )
}
