package com.edson.dominoacessivel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.util.Locale
import kotlin.math.roundToInt
import kotlin.random.Random

/**
 * Motor do Simulador de Fazenda de Gado de Corte Acessível — Jogos da Luna.
 *
 * Baseado em indicadores reais da pecuária de corte brasileira (EMBRAPA, SENAR e CEPEA/ESALQ):
 * - Ciclo produtivo completo: Cria, Recria, Engorda (Terminação) e Matrizes.
 * - Raças brasileiras: Nelore, Angus e Cruzamento Industrial F1 (Angus x Nelore).
 * - Arroba comercial de 15 kg de carcaça com rendimento de carcaça de 52% a 54%.
 * - Pastagem rotacionada, estações de Águas e Seca, suplementação proteica e confinamento.
 * - Sanidade real: vacinação contra clostridioses e controle de vermes e carrapatos.
 * - Modo multijogador via Bluetooth: venda de lotes entre fazendas, ajuda e Desafio da Safra.
 */

enum class RacaBovina(
    val nome: String,
    val descricao: String,
    val rendimentoCarcaca: Double,
    val fatorGmd: Double,
    val agioFrigorifico: Double,
    val resistenciaRusticidade: Double,
    val precoBaseBezerro: Int
) {
    NELORE(
        nome = "Nelore",
        descricao = "Raça zebuína rústica, resistente ao calor e parasitas, excelente a pasto.",
        rendimentoCarcaca = 0.52,
        fatorGmd = 1.0,
        agioFrigorifico = 0.0,
        resistenciaRusticidade = 1.0,
        precoBaseBezerro = 3200
    ),
    ANGUS(
        nome = "Angus",
        descricao = "Raça britânica precoce com carne de alto marmoreio e ágio de 15 por cento no frigorífico.",
        rendimentoCarcaca = 0.54,
        fatorGmd = 1.12,
        agioFrigorifico = 0.15,
        resistenciaRusticidade = 0.72,
        precoBaseBezerro = 4100
    ),
    CRUZAMENTO_F1(
        nome = "Cruzamento F1 Angus com Nelore",
        descricao = "Vigor híbrido que une rusticidade e ganho rápido de peso, com ágio de 8 por cento no frigorífico.",
        rendimentoCarcaca = 0.53,
        fatorGmd = 1.18,
        agioFrigorifico = 0.08,
        resistenciaRusticidade = 0.90,
        precoBaseBezerro = 3700
    )
}

enum class FaseProducao(
    val nome: String,
    val pesoInicialKg: Double,
    val multiplicadorPrecoCompra: Double
) {
    CRIA("Cria - Bezerros", 195.0, 1.0),
    RECRIA("Recria - Garrotes", 300.0, 1.38),
    ENGORDA("Engorda - Bois", 395.0, 1.78),
    MATRIZES("Matrizes - Vacas de Cria", 435.0, 1.65)
}

enum class NivelNutricao(
    val nome: String,
    val descricao: String,
    val ganhoMensalBaseKg: Double,
    val custoMensalPorCabeca: Int,
    val consumoRacaoMensalPorCabeca: Int
) {
    PASTO_SAL_MINERAL(
        nome = "Pasto com Sal Mineral",
        descricao = "Custo baixo. Excelente na estação das águas; na seca o ganho diminui.",
        ganhoMensalBaseKg = 22.0,
        custoMensalPorCabeca = 45,
        consumoRacaoMensalPorCabeca = 0
    ),
    SUPLEMENTO_PROTEICO(
        nome = "Suplemento Proteico-Energético",
        descricao = "Mantém bom ganho de peso na seca e evita perda de peso do rebanho.",
        ganhoMensalBaseKg = 31.0,
        custoMensalPorCabeca = 125,
        consumoRacaoMensalPorCabeca = 1
    ),
    CONFINAMENTO(
        nome = "Confinamento Intensivo",
        descricao = "Engorda rápida em cocho com dieta de alto grão. Requer confinamento construído.",
        ganhoMensalBaseKg = 45.0,
        custoMensalPorCabeca = 240,
        consumoRacaoMensalPorCabeca = 2
    )
}

enum class EstacaoAno(val nome: String, val descricao: String) {
    AGUAS(
        nome = "Estação das Águas",
        descricao = "Chuvas regulares e pasto vigoroso. Ótimo ganho no capim, mas atenção a carrapatos."
    ),
    SECA(
        nome = "Estação da Seca",
        descricao = "Capim seco e menor valor nutritivo. Recomenda-se suplemento proteico ou confinamento."
    )
}

enum class TipoCaminhaoBoiadeiro(
    val nome: String,
    val nivelMinimo: Int,
    val preco: Int,
    val capacidadeCabecas: Int,
    val bonusVendaPercentual: Double,
    val descontoCompraPercentual: Double,
    val rendaFreteMensal: Int,
    val descricao: String
) {
    TOCO(
        nome = "Caminhão Boiadeiro Toco",
        nivelMinimo = 2,
        preco = 45_000,
        capacidadeCabecas = 10,
        bonusVendaPercentual = 0.06,
        descontoCompraPercentual = 0.04,
        rendaFreteMensal = 600,
        descricao = "Gaiola para 10 cabeças. Elimina o frete externo (mais 6 por cento na venda), reduz compra em 4 por cento e rende 600 reais por mês."
    ),
    TRUCK(
        nome = "Caminhão Boiadeiro Truck",
        nivelMinimo = 3,
        preco = 95_000,
        capacidadeCabecas = 22,
        bonusVendaPercentual = 0.10,
        descontoCompraPercentual = 0.10,
        rendaFreteMensal = 1_500,
        descricao = "Gaiola para 22 cabeças. Mais 10 por cento de retorno na venda ao frigorífico, 10 por cento de desconto nas compras e 1.500 reais mensais em fretes."
    ),
    CARRETA_DOIS_ANDARES(
        nome = "Carreta Boiadeira 2 Andares",
        nivelMinimo = 4,
        preco = 180_000,
        capacidadeCabecas = 45,
        bonusVendaPercentual = 0.14,
        descontoCompraPercentual = 0.15,
        rendaFreteMensal = 3_500,
        descricao = "Logística pesada para 45 cabeças. Mais 14 por cento na venda, 15 por cento de desconto em compras e 3.500 reais mensais de fretes rurais."
    )
}

enum class PropriedadeRural(
    val nome: String,
    val regiao: String,
    val nivelMinimo: Int,
    val preco: Int,
    val piquetesExtras: Int,
    val capacidadePorPiquete: Int,
    val rendaMensal: Int,
    val liberaConfinamento: Boolean,
    val descricao: String
) {
    FAZENDA_SAO_JOAO(
        nome = "Fazenda São João (Sede Inicial)",
        regiao = "Interior Paulista",
        nivelMinimo = 1,
        preco = 0,
        piquetesExtras = 0,
        capacidadePorPiquete = 20,
        rendaMensal = 0,
        liberaConfinamento = false,
        descricao = "Sua sede inicial com 3 piquetes prontos para iniciar a criação de gado de corte."
    ),
    FAZENDA_BOA_VISTA(
        nome = "Fazenda Boa Vista",
        regiao = "Triângulo Mineiro",
        nivelMinimo = 2,
        preco = 65_000,
        piquetesExtras = 2,
        capacidadePorPiquete = 25,
        rendaMensal = 2_200,
        liberaConfinamento = false,
        descricao = "Adiciona 2 piquetes de Braquiária adubada (mais 50 cabeças de capacidade) e gera 2.200 reais por mês de renda rural."
    ),
    ESTANCIA_PANTANAL(
        nome = "Estância Pantanal",
        regiao = "Mato Grosso do Sul",
        nivelMinimo = 3,
        preco = 130_000,
        piquetesExtras = 2,
        capacidadePorPiquete = 30,
        rendaMensal = 4_800,
        liberaConfinamento = false,
        descricao = "Adiciona 2 piquetes amplos (mais 60 cabeças), rende 4.800 reais por mês e reduz a perda de pasto na Estação da Seca."
    ),
    FAZENDA_IMPERIAL_CERRADO(
        nome = "Fazenda Imperial do Cerrado",
        regiao = "Mato Grosso",
        nivelMinimo = 4,
        preco = 220_000,
        piquetesExtras = 3,
        capacidadePorPiquete = 30,
        rendaMensal = 9_000,
        liberaConfinamento = true,
        descricao = "Grande propriedade de alta tecnologia: adiciona 3 piquetes (mais 90 cabeças), rende 9.000 reais por mês e já vem com confinamento completo."
    )
}

data class Piquete(
    val id: Int,
    val nome: String,
    val tipoCapim: String,
    val capacidadeCabecas: Int,
    val qualidadeCapim: Int // 0 a 100
)

data class LoteGado(
    val id: Int,
    val nome: String,
    val raca: RacaBovina,
    val fase: FaseProducao,
    val cabecas: Int,
    val pesoMedioKg: Double,
    val saude: Int, // 0 a 100
    val vacinadoClostridiose: Boolean,
    val vermifugado: Boolean,
    val nutricao: NivelNutricao,
    val piqueteId: Int,
    val mesesSemVacina: Int = 0,
    val mesesSemVermifugo: Int = 0
) {
    fun arrobasPorCabeca(): Double = (pesoMedioKg * raca.rendimentoCarcaca) / 15.0

    fun arrobasTotais(): Double = arrobasPorCabeca() * cabecas

    fun prontoParaAbate(): Boolean = fase != FaseProducao.MATRIZES && pesoMedioKg >= 450.0

    fun classificacaoAcabamento(): String = when {
        fase == FaseProducao.MATRIZES -> "Reprodução ativa"
        pesoMedioKg >= 490.0 && saude >= 85 -> "Boi Precoce Premium (bônus de acabamento)"
        pesoMedioKg >= 450.0 -> "Pronto para abate no frigorífico"
        else -> "Em desenvolvimento"
    }
}

data class OfertaBluetoothFazenda(
    val idOferta: Int,
    val nomeVendedor: String,
    val loteIdVendedor: Int,
    val raca: RacaBovina,
    val fase: FaseProducao,
    val cabecas: Int,
    val pesoMedioKg: Double,
    val precoTotal: Int
)

data class PlacarAmigoBluetooth(
    val nomeFazendeiro: String,
    val mesAtual: Int,
    val anoAtual: Int,
    val arrobasVendidas: Double,
    val patrimonioTotal: Int,
    val totalCabecas: Int,
    val desafioAtivo: Boolean
)

class EstadoFazendaGado {

    companion object {
        const val META_ARROBAS_VITORIA = 250.0
        const val META_PATRIMONIO_VITORIA = 250_000
        const val META_ARROBAS_DESAFIO_BT = 150.0
        const val CUSTO_CONFINAMENTO = 18_000
        const val CUSTO_NOVO_PIQUETE = 14_000
        const val CUSTO_REFORMA_PIQUETE = 2_800
        const val CUSTO_PACOTE_RACAO = 2_400
        const val QTD_PACOTE_RACAO = 20
        const val CUSTO_TOURO_NELORE = 9_500
        const val CUSTO_TOURO_ANGUS = 12_500
        const val PESO_MINIMO_ABATE_KG = 450.0
        const val PRECO_ARROBA_MIN = 310
        const val PRECO_ARROBA_MAX = 410
    }

    var mesAtual by mutableIntStateOf(1) // 1 a 12
    var anoAtual by mutableIntStateOf(1)
    var mesesJogados by mutableIntStateOf(0)
    var dinheiro by mutableIntStateOf(32_000)
    var precoArroba by mutableIntStateOf(350)
    var tendenciaMercado by mutableStateOf("Mercado firme com boa demanda de frigoríficos.")
    var estoqueRacao by mutableIntStateOf(30)

    var possuiConfinamento by mutableStateOf(false)
    var touroReprodutor by mutableStateOf<RacaBovina?>(null)
    var mesesGestacaoAcumulados by mutableIntStateOf(0)

    var arrobasVendidasTotal by mutableDoubleStateOf(0.0)
    var totalVendasFrigorifico by mutableIntStateOf(0)
    var vitoriaFazenda by mutableStateOf(false)
    var derrotaFazenda by mutableStateOf(false)
    var modoContinuoAposVitoria by mutableStateOf(false)
    var exibirTelaVitoria by mutableStateOf(false)

    // Progressão de Nível, Experiência, Frota de Caminhões e Expansão de Fazendas
    var nivelPecuarista by mutableIntStateOf(1)
    var experienciaXp by mutableIntStateOf(0)
    val caminhoesComprados = mutableStateListOf<TipoCaminhaoBoiadeiro>()
    val fazendasConquistadas = mutableStateListOf<PropriedadeRural>()

    // Estado Bluetooth
    var conectadoBluetooth by mutableStateOf(false)
    var nomeAmigoBt by mutableStateOf<String?>(null)
    var desafioSafraAtivo by mutableStateOf(false)
    var placarAmigoBt by mutableStateOf<PlacarAmigoBluetooth?>(null)
    var ofertaRecebidaBt by mutableStateOf<OfertaBluetoothFazenda?>(null)
    var ultimoResultadoDesafioBt by mutableStateOf<String?>(null)

    private var proximoIdLote = 2
    private var proximoIdOfertaBt = 1

    val piquetes = mutableStateListOf<Piquete>()
    val lotes = mutableStateListOf<LoteGado>()
    val historicoEventos = mutableStateListOf<String>()

    init {
        inicializarEstadoPadrao()
    }

    private fun inicializarEstadoPadrao() {
        mesAtual = 1
        anoAtual = 1
        mesesJogados = 0
        dinheiro = 32_000
        precoArroba = 350
        tendenciaMercado = "Mercado firme com boa demanda de frigoríficos."
        estoqueRacao = 30
        possuiConfinamento = false
        touroReprodutor = null
        mesesGestacaoAcumulados = 0
        arrobasVendidasTotal = 0.0
        totalVendasFrigorifico = 0
        vitoriaFazenda = false
        derrotaFazenda = false
        modoContinuoAposVitoria = false
        exibirTelaVitoria = false
        nivelPecuarista = 1
        experienciaXp = 0
        caminhoesComprados.clear()
        fazendasConquistadas.clear()
        fazendasConquistadas.add(PropriedadeRural.FAZENDA_SAO_JOAO)
        desafioSafraAtivo = false
        ofertaRecebidaBt = null
        ultimoResultadoDesafioBt = null
        proximoIdLote = 2
        proximoIdOfertaBt = 1

        piquetes.clear()
        piquetes.add(Piquete(1, "Piquete 1 - Sede", "Capim Braquiária", 20, 88))
        piquetes.add(Piquete(2, "Piquete 2 - Ribeirão", "Capim Mombaça", 20, 92))
        piquetes.add(Piquete(3, "Piquete 3 - Chapada", "Capim Marandu", 20, 95))

        lotes.clear()
        lotes.add(
            LoteGado(
                id = 1,
                nome = "Lote 1 - Garrotes Nelore",
                raca = RacaBovina.NELORE,
                fase = FaseProducao.RECRIA,
                cabecas = 6,
                pesoMedioKg = 310.0,
                saude = 94,
                vacinadoClostridiose = true,
                vermifugado = true,
                nutricao = NivelNutricao.PASTO_SAL_MINERAL,
                piqueteId = 1
            )
        )

        historicoEventos.clear()
        adicionarHistorico("Fazenda iniciada em Janeiro do Ano 1 com 6 garrotes Nelore, 3 piquetes e 32.000 reais em caixa.")
    }

    fun resetar() {
        inicializarEstadoPadrao()
    }

    fun obterEstacaoAtual(): EstacaoAno {
        return if (mesAtual in listOf(10, 11, 12, 1, 2, 3)) EstacaoAno.AGUAS else EstacaoAno.SECA
    }

    fun nomeMesAtual(): String = when (mesAtual) {
        1 -> "Janeiro"
        2 -> "Fevereiro"
        3 -> "Março"
        4 -> "Abril"
        5 -> "Maio"
        6 -> "Junho"
        7 -> "Julho"
        8 -> "Agosto"
        9 -> "Setembro"
        10 -> "Outubro"
        11 -> "Novembro"
        else -> "Dezembro"
    }

    fun totalCabecas(): Int = lotes.sumOf { it.cabecas }

    fun cabecasNoPiquete(piqueteId: Int): Int =
        lotes.filter { it.piqueteId == piqueteId && it.nutricao != NivelNutricao.CONFINAMENTO }
            .sumOf { it.cabecas }

    fun tituloNivelAtual(): String = when (nivelPecuarista) {
        1 -> "Pequeno Criador"
        2 -> "Pecuarista em Ascensão"
        3 -> "Produtor Regional"
        4 -> "Barão do Gado"
        else -> "Lenda da Pecuária Brasileira"
    }

    fun xpNecessarioProximoNivel(): Int = when (nivelPecuarista) {
        1 -> 250
        2 -> 650
        3 -> 1_250
        4 -> 2_100
        else -> 2_100
    }

    fun progressoNivelFracao(): Float {
        if (nivelPecuarista >= 5) return 1f
        val baseAnterior = when (nivelPecuarista) {
            1 -> 0
            2 -> 250
            3 -> 650
            4 -> 1_250
            else -> 2_100
        }
        val alvo = xpNecessarioProximoNivel()
        val faixa = (alvo - baseAnterior).coerceAtLeast(1)
        return ((experienciaXp - baseAnterior).toFloat() / faixa).coerceIn(0f, 1f)
    }

    fun ganharExperiencia(pontos: Int): String? {
        if (pontos <= 0) return null
        experienciaXp += pontos
        val nivelAntes = nivelPecuarista
        val novoNivel = when {
            experienciaXp >= 2_100 -> 5
            experienciaXp >= 1_250 -> 4
            experienciaXp >= 650 -> 3
            experienciaXp >= 250 -> 2
            else -> 1
        }
        if (novoNivel > nivelAntes) {
            nivelPecuarista = novoNivel
            val desbloqueios = when (novoNivel) {
                2 -> "Novas conquistas liberadas: Caminhão Boiadeiro Toco e Fazenda Boa Vista!"
                3 -> "Novas conquistas liberadas: Caminhão Boiadeiro Truck e Estância Pantanal!"
                4 -> "Novas conquistas liberadas: Carreta Boiadeira 2 Andares e Fazenda Imperial do Cerrado!"
                else -> "Você alcançou o nível máximo: Lenda da Pecuária Brasileira!"
            }
            val aviso = "Você subiu para o Nível $novoNivel (${tituloNivelAtual()})! $desbloqueios"
            adicionarHistorico(aviso)
            return aviso
        }
        return null
    }

    fun melhorBonusVendaCaminhao(): Double =
        caminhoesComprados.maxOfOrNull { it.bonusVendaPercentual } ?: 0.0

    fun melhorDescontoCompraCaminhao(): Double =
        caminhoesComprados.maxOfOrNull { it.descontoCompraPercentual } ?: 0.0

    fun rendaMensalExtras(): Int {
        val rendaFazendas = fazendasConquistadas.sumOf { it.rendaMensal }
        val rendaFretes = caminhoesComprados.sumOf { it.rendaFreteMensal }
        return rendaFazendas + rendaFretes
    }

    fun precoCompraPorCabeca(raca: RacaBovina, fase: FaseProducao): Int {
        val fatorMercado = precoArroba / 350.0
        val fatorLogistica = 1.0 - melhorDescontoCompraCaminhao()
        return (raca.precoBaseBezerro * fase.multiplicadorPrecoCompra * fatorMercado * fatorLogistica).roundToInt()
    }

    fun valorEstimadoLote(lote: LoteGado): Int {
        val valorBase = lote.arrobasTotais() * precoArroba
        val bonusAcabamento = if (lote.pesoMedioKg >= 490.0 && lote.saude >= 85 && lote.fase != FaseProducao.MATRIZES) 0.05 else 0.0
        val bonusCaminhao = melhorBonusVendaCaminhao()
        val fatorSaude = (0.75 + (lote.saude / 100.0) * 0.25)
        val multiplicador = (1.0 + lote.raca.agioFrigorifico + bonusAcabamento + bonusCaminhao) * fatorSaude
        return (valorBase * multiplicador).roundToInt()
    }

    fun calcularValorRebanho(): Int = lotes.sumOf { valorEstimadoLote(it) }

    fun calcularValorInfraestrutura(): Int {
        val piquetesDasFazendas = fazendasConquistadas.sumOf { it.piquetesExtras }
        val piquetesAvulsos = (piquetes.size - 3 - piquetesDasFazendas).coerceAtLeast(0)
        var total = piquetesAvulsos * CUSTO_NOVO_PIQUETE
        if (possuiConfinamento) total += CUSTO_CONFINAMENTO
        if (touroReprodutor == RacaBovina.NELORE) total += CUSTO_TOURO_NELORE
        if (touroReprodutor == RacaBovina.ANGUS) total += CUSTO_TOURO_ANGUS
        total += caminhoesComprados.sumOf { it.preco }
        total += fazendasConquistadas.sumOf { it.preco }
        total += estoqueRacao * 100
        return total
    }

    fun calcularPatrimonioTotal(): Int = dinheiro + calcularValorRebanho() + calcularValorInfraestrutura()

    fun contarAlertasManejo(): List<String> {
        val alertas = mutableListOf<String>()
        val semVacina = lotes.count { !it.vacinadoClostridiose }
        if (semVacina > 0) alertas.add("$semVacina lote(s) com vacina de clostridiose atrasada")
        val semVermifugo = lotes.count { !it.vermifugado }
        if (semVermifugo > 0) alertas.add("$semVermifugo lote(s) precisando de vermífugo e carrapaticida")
        val pastosBaixos = piquetes.count { it.qualidadeCapim < 45 && cabecasNoPiquete(it.id) > 0 }
        if (pastosBaixos > 0) alertas.add("$pastosBaixos piquete(s) em uso com capim abaixo de 45 por cento")
        val prontos = lotes.count { it.prontoParaAbate() }
        if (prontos > 0) alertas.add("$prontos lote(s) pronto(s) para venda no frigorífico")
        return alertas
    }

    fun comprarGado(
        raca: RacaBovina,
        fase: FaseProducao,
        quantidade: Int,
        piqueteId: Int
    ): Pair<Boolean, String> {
        if (quantidade <= 0) {
            return Pair(false, "Quantidade inválida. Informe pelo menos 1 cabeça para comprar.")
        }
        val piquete = piquetes.firstOrNull { it.id == piqueteId }
            ?: return Pair(false, "Piquete selecionado não encontrado.")
        val precoCabeca = precoCompraPorCabeca(raca, fase)
        val custoTotal = precoCabeca * quantidade
        if (dinheiro < custoTotal) {
            return Pair(
                false,
                "Saldo insuficiente. Comprar $quantidade cabeça(s) de ${raca.nome} (${fase.nome}) custa $custoTotal reais e você tem $dinheiro reais."
            )
        }

        dinheiro -= custoTotal
        val idNovo = proximoIdLote++
        val nomeLote = "Lote $idNovo - ${fase.nome.substringAfter("- ").trim()} ${raca.nome}"
        val novoLote = LoteGado(
            id = idNovo,
            nome = nomeLote,
            raca = raca,
            fase = fase,
            cabecas = quantidade,
            pesoMedioKg = fase.pesoInicialKg,
            saude = 92,
            vacinadoClostridiose = true,
            vermifugado = true,
            nutricao = NivelNutricao.PASTO_SAL_MINERAL,
            piqueteId = piquete.id
        )
        lotes.add(novoLote)
        val avisoNivel = ganharExperiencia(25)
        val extraNivel = if (avisoNivel != null) " $avisoNivel" else ""
        val msg = "Compra realizada: $quantidade cabeça(s) de ${raca.nome} em ${fase.nome}, alocadas no ${piquete.nome}, por $custoTotal reais. Saldo atual: $dinheiro reais.$extraNivel"
        adicionarHistorico(msg)
        return Pair(true, msg)
    }

    fun comprarCaminhao(caminhao: TipoCaminhaoBoiadeiro): Pair<Boolean, String> {
        if (caminhoesComprados.contains(caminhao)) {
            return Pair(false, "Você já conquistou o ${caminhao.nome}.")
        }
        if (nivelPecuarista < caminhao.nivelMinimo) {
            val xpFalta = maxOf(0, xpMinimoDoNivel(caminhao.nivelMinimo) - experienciaXp)
            return Pair(
                false,
                "${caminhao.nome} bloqueado. Você precisa subir para o Nível ${caminhao.nivelMinimo} para liberar este caminhão. Você está no Nível $nivelPecuarista (faltam $xpFalta pontos de experiência)."
            )
        }
        if (dinheiro < caminhao.preco) {
            return Pair(
                false,
                "Saldo insuficiente para comprar ${caminhao.nome}. Custa ${caminhao.preco} reais e você tem $dinheiro reais."
            )
        }

        dinheiro -= caminhao.preco
        caminhoesComprados.add(caminhao)
        val avisoNivel = ganharExperiencia(120)
        val extraNivel = if (avisoNivel != null) " $avisoNivel" else ""
        val msg = "Conquista alcançada! Você comprou o ${caminhao.nome} por ${caminhao.preco} reais. ${caminhao.descricao}$extraNivel"
        adicionarHistorico(msg)
        verificarCondicaoFimDeJogo()
        return Pair(true, msg)
    }

    fun comprarFazenda(fazenda: PropriedadeRural): Pair<Boolean, String> {
        if (fazendasConquistadas.contains(fazenda)) {
            return Pair(false, "Você já é proprietário da ${fazenda.nome}.")
        }
        if (nivelPecuarista < fazenda.nivelMinimo) {
            val xpFalta = maxOf(0, xpMinimoDoNivel(fazenda.nivelMinimo) - experienciaXp)
            return Pair(
                false,
                "${fazenda.nome} bloqueada. Você precisa alcançar o Nível ${fazenda.nivelMinimo} para comprar esta fazenda. Você está no Nível $nivelPecuarista (faltam $xpFalta pontos de experiência)."
            )
        }
        if (dinheiro < fazenda.preco) {
            return Pair(
                false,
                "Saldo insuficiente para comprar ${fazenda.nome}. Custa ${fazenda.preco} reais e você tem $dinheiro reais."
            )
        }

        dinheiro -= fazenda.preco
        fazendasConquistadas.add(fazenda)
        val nomesCapim = listOf("Capim Braquiária Adubado", "Capim Mombaça", "Capim Zuri")
        for (i in 1..fazenda.piquetesExtras) {
            val novoId = (piquetes.maxOfOrNull { it.id } ?: 0) + 1
            piquetes.add(
                Piquete(
                    id = novoId,
                    nome = "Piquete $novoId - ${fazenda.nome}",
                    tipoCapim = nomesCapim[(novoId - 1) % nomesCapim.size],
                    capacidadeCabecas = fazenda.capacidadePorPiquete,
                    qualidadeCapim = 100
                )
            )
        }
        if (fazenda.liberaConfinamento) {
            possuiConfinamento = true
        }
        val avisoNivel = ganharExperiencia(180)
        val extraNivel = if (avisoNivel != null) " $avisoNivel" else ""
        val msg = "Nova fazenda conquistada! ${fazenda.nome} em ${fazenda.regiao} adquirida por ${fazenda.preco} reais. ${fazenda.descricao}$extraNivel"
        adicionarHistorico(msg)
        verificarCondicaoFimDeJogo()
        return Pair(true, msg)
    }

    private fun xpMinimoDoNivel(nivel: Int): Int = when (nivel) {
        1 -> 0
        2 -> 250
        3 -> 650
        4 -> 1_250
        else -> 2_100
    }

    fun ativarModoContinuoAposVitoria() {
        modoContinuoAposVitoria = true
        exibirTelaVitoria = false
    }

    fun vacinarLote(loteId: Int): Pair<Boolean, String> {
        val idx = lotes.indexOfFirst { it.id == loteId }
        if (idx < 0) return Pair(false, "Lote não encontrado.")
        val lote = lotes[idx]
        if (lote.vacinadoClostridiose) {
            return Pair(false, "${lote.nome} já está com a vacina de clostridioses em dia.")
        }
        val custo = maxOf(150, lote.cabecas * 35)
        if (dinheiro < custo) {
            return Pair(false, "Saldo insuficiente para vacinar ${lote.nome}. O custo é de $custo reais.")
        }
        dinheiro -= custo
        val atualizado = lote.copy(
            vacinadoClostridiose = true,
            mesesSemVacina = 0,
            saude = minOf(100, lote.saude + 10)
        )
        lotes[idx] = atualizado
        val avisoNivel = ganharExperiencia(15)
        val extraNivel = if (avisoNivel != null) " $avisoNivel" else ""
        val msg = "Vacinação contra clostridioses aplicada em ${atualizado.nome} por $custo reais. Saúde agora em ${atualizado.saude} por cento.$extraNivel"
        adicionarHistorico(msg)
        return Pair(true, msg)
    }

    fun vermifugarLote(loteId: Int): Pair<Boolean, String> {
        val idx = lotes.indexOfFirst { it.id == loteId }
        if (idx < 0) return Pair(false, "Lote não encontrado.")
        val lote = lotes[idx]
        if (lote.vermifugado) {
            return Pair(false, "${lote.nome} já está com vermifugação e controle de carrapatos em dia.")
        }
        val custo = maxOf(150, lote.cabecas * 40)
        if (dinheiro < custo) {
            return Pair(false, "Saldo insuficiente para vermifugar ${lote.nome}. O custo é de $custo reais.")
        }
        dinheiro -= custo
        val atualizado = lote.copy(
            vermifugado = true,
            mesesSemVermifugo = 0,
            saude = minOf(100, lote.saude + 12)
        )
        lotes[idx] = atualizado
        val avisoNivel = ganharExperiencia(15)
        val extraNivel = if (avisoNivel != null) " $avisoNivel" else ""
        val msg = "Vermifugação e controle de carrapatos aplicados em ${atualizado.nome} por $custo reais. Saúde agora em ${atualizado.saude} por cento.$extraNivel"
        adicionarHistorico(msg)
        return Pair(true, msg)
    }

    fun alterarNutricaoLote(loteId: Int, novaNutricao: NivelNutricao): Pair<Boolean, String> {
        val idx = lotes.indexOfFirst { it.id == loteId }
        if (idx < 0) return Pair(false, "Lote não encontrado.")
        val lote = lotes[idx]
        if (novaNutricao == NivelNutricao.CONFINAMENTO && !possuiConfinamento) {
            return Pair(false, "Você ainda não construiu a estrutura de Confinamento. Construa na aba Leilão e Compras por $CUSTO_CONFINAMENTO reais.")
        }
        if (novaNutricao == NivelNutricao.CONFINAMENTO && lote.fase == FaseProducao.MATRIZES) {
            return Pair(false, "Vacas matrizes de cria devem permanecer a pasto com sal mineral ou suplemento proteico.")
        }
        val atualizado = lote.copy(nutricao = novaNutricao)
        lotes[idx] = atualizado
        val msg = "Nutrição de ${atualizado.nome} alterada para ${novaNutricao.nome}."
        adicionarHistorico(msg)
        return Pair(true, msg)
    }

    fun moverLoteParaPiquete(loteId: Int, novoPiqueteId: Int): Pair<Boolean, String> {
        val idx = lotes.indexOfFirst { it.id == loteId }
        if (idx < 0) return Pair(false, "Lote não encontrado.")
        val piquete = piquetes.firstOrNull { it.id == novoPiqueteId }
            ?: return Pair(false, "Piquete de destino não encontrado.")
        val lote = lotes[idx]
        if (lote.piqueteId == novoPiqueteId) {
            return Pair(false, "${lote.nome} já está no ${piquete.nome}.")
        }
        val atualizado = lote.copy(piqueteId = novoPiqueteId)
        lotes[idx] = atualizado
        val msg = "Pastejo rotacionado: ${atualizado.nome} movido para ${piquete.nome} com capim em ${piquete.qualidadeCapim} por cento."
        adicionarHistorico(msg)
        return Pair(true, msg)
    }

    fun reformarPiquete(piqueteId: Int): Pair<Boolean, String> {
        val idx = piquetes.indexOfFirst { it.id == piqueteId }
        if (idx < 0) return Pair(false, "Piquete não encontrado.")
        val piquete = piquetes[idx]
        if (piquete.qualidadeCapim >= 95) {
            return Pair(false, "${piquete.nome} já está com pastagem excelente (${piquete.qualidadeCapim} por cento).")
        }
        if (dinheiro < CUSTO_REFORMA_PIQUETE) {
            return Pair(false, "Saldo insuficiente para adubar e reformar ${piquete.nome}. Custa $CUSTO_REFORMA_PIQUETE reais.")
        }
        dinheiro -= CUSTO_REFORMA_PIQUETE
        piquetes[idx] = piquete.copy(qualidadeCapim = 100)
        val avisoNivel = ganharExperiencia(20)
        val extraNivel = if (avisoNivel != null) " $avisoNivel" else ""
        val msg = "${piquete.nome} reformado e adubado com sucesso! Qualidade do capim restaurada para 100 por cento.$extraNivel"
        adicionarHistorico(msg)
        return Pair(true, msg)
    }

    fun construirConfinamento(): Pair<Boolean, String> {
        if (possuiConfinamento) {
            return Pair(false, "A fazenda já possui área de confinamento instalada.")
        }
        if (dinheiro < CUSTO_CONFINAMENTO) {
            return Pair(false, "Saldo insuficiente. Construir o confinamento custa $CUSTO_CONFINAMENTO reais.")
        }
        dinheiro -= CUSTO_CONFINAMENTO
        possuiConfinamento = true
        val avisoNivel = ganharExperiencia(90)
        val extraNivel = if (avisoNivel != null) " $avisoNivel" else ""
        val msg = "Estrutura de confinamento construída por $CUSTO_CONFINAMENTO reais! Agora você pode colocar lotes em engorda intensiva.$extraNivel"
        adicionarHistorico(msg)
        return Pair(true, msg)
    }

    fun comprarNovoPiquete(): Pair<Boolean, String> {
        val limitePiquetes = 6 + fazendasConquistadas.sumOf { it.piquetesExtras }
        if (piquetes.size >= limitePiquetes) {
            return Pair(false, "Limite atual de $limitePiquetes piquetes atingido. Conquiste novas fazendas ao subir de nível para expandir ainda mais.")
        }
        if (dinheiro < CUSTO_NOVO_PIQUETE) {
            return Pair(false, "Saldo insuficiente. Abrir novo piquete custa $CUSTO_NOVO_PIQUETE reais.")
        }
        dinheiro -= CUSTO_NOVO_PIQUETE
        val novoId = (piquetes.maxOfOrNull { it.id } ?: 0) + 1
        val nomesCapim = listOf("Capim Mombaça", "Capim Zuri", "Capim Tanzânia")
        val nomeCapim = nomesCapim[(novoId - 1) % nomesCapim.size]
        val novoPiquete = Piquete(
            id = novoId,
            nome = "Piquete $novoId - Nova Área",
            tipoCapim = nomeCapim,
            capacidadeCabecas = 25,
            qualidadeCapim = 100
        )
        piquetes.add(novoPiquete)
        val msg = "${novoPiquete.nome} com $nomeCapim aberto por $CUSTO_NOVO_PIQUETE reais! Capacidade para 25 cabeças."
        adicionarHistorico(msg)
        return Pair(true, msg)
    }

    fun comprarTouroReprodutor(raca: RacaBovina): Pair<Boolean, String> {
        if (raca == RacaBovina.CRUZAMENTO_F1) {
            return Pair(false, "Para reprodução de elite, escolha Touro Nelore PO ou Touro Angus PO.")
        }
        val custo = if (raca == RacaBovina.ANGUS) CUSTO_TOURO_ANGUS else CUSTO_TOURO_NELORE
        if (dinheiro < custo) {
            return Pair(false, "Saldo insuficiente. Touro ${raca.nome} PO custa $custo reais.")
        }
        dinheiro -= custo
        touroReprodutor = raca
        val detalhe = if (raca == RacaBovina.ANGUS) {
            "Touro Angus PO em vacas Nelore produzirá bezerros de Cruzamento Industrial F1."
        } else {
            "Touro Nelore PO garante bezerros Nelore rústicos e adaptados."
        }
        val msg = "Touro Reprodutor ${raca.nome} PO adquirido por $custo reais! $detalhe"
        adicionarHistorico(msg)
        return Pair(true, msg)
    }

    fun comprarRacaoSilagem(): Pair<Boolean, String> {
        if (dinheiro < CUSTO_PACOTE_RACAO) {
            return Pair(false, "Saldo insuficiente. 20 sacos de ração e silagem custam $CUSTO_PACOTE_RACAO reais.")
        }
        dinheiro -= CUSTO_PACOTE_RACAO
        estoqueRacao += QTD_PACOTE_RACAO
        val msg = "Estoque reforçado com mais $QTD_PACOTE_RACAO unidades de ração e silagem por $CUSTO_PACOTE_RACAO reais. Estoque atual: $estoqueRacao unidades."
        adicionarHistorico(msg)
        return Pair(true, msg)
    }

    fun venderLoteFrigorifico(loteId: Int): Pair<Boolean, String> {
        val idx = lotes.indexOfFirst { it.id == loteId }
        if (idx < 0) return Pair(false, "Lote não encontrado para venda.")
        val lote = lotes[idx]
        if (lote.fase == FaseProducao.MATRIZES) {
            // Venda de vacas de descarte é permitida com aviso de valor comercial
            val valorDescarte = (valorEstimadoLote(lote) * 0.90).roundToInt()
            val arrobas = lote.arrobasTotais()
            dinheiro += valorDescarte
            arrobasVendidasTotal += arrobas
            totalVendasFrigorifico += 1
            lotes.removeAt(idx)
            val msg = "Matrizes de descarte vendidas ao frigorífico: ${lote.cabecas} cabeças (${formatarDecimal(arrobas)} arrobas) por $valorDescarte reais."
            adicionarHistorico(msg)
            verificarCondicaoFimDeJogo()
            return Pair(true, msg)
        }

        if (lote.pesoMedioKg < PESO_MINIMO_ABATE_KG) {
            return Pair(
                false,
                "${lote.nome} ainda está com peso médio de ${lote.pesoMedioKg.roundToInt()} quilos. O peso mínimo de abate no frigorífico é de 450 quilos."
            )
        }

        val arrobasTotais = lote.arrobasTotais()
        val valorVenda = valorEstimadoLote(lote)
        dinheiro += valorVenda
        arrobasVendidasTotal += arrobasTotais
        totalVendasFrigorifico += 1
        lotes.removeAt(idx)

        val xpGanho = 80 + (arrobasTotais * 2.0).roundToInt()
        val avisoNivel = ganharExperiencia(xpGanho)
        val extraNivel = if (avisoNivel != null) " $avisoNivel" else ""

        val detalheBonus = if (lote.raca.agioFrigorifico > 0.0) {
            " com ágio de ${(lote.raca.agioFrigorifico * 100).roundToInt()} por cento da raça ${lote.raca.nome}"
        } else ""
        val detalheCaminhao = if (melhorBonusVendaCaminhao() > 0.0) {
            " e bônus de frete próprio de ${(melhorBonusVendaCaminhao() * 100).roundToInt()} por cento"
        } else ""

        val msg = "Venda fechada no frigorífico! ${lote.nome} (${lote.cabecas} cabeças, ${formatarDecimal(arrobasTotais)} arrobas$detalheBonus$detalheCaminhao) rendeu $valorVenda reais e $xpGanho pontos de experiência. Caixa atual: $dinheiro reais.$extraNivel"
        adicionarHistorico(msg)
        verificarCondicaoFimDeJogo()
        return Pair(true, msg)
    }

    /**
     * Avança 1 mês na simulação da fazenda: atualiza pasto, ganho de peso, sanidade,
     * nascimentos, custos mensais, cotação da arroba e eventos sazonais.
     */
    fun avancarMes(sortearEventoAleatorio: Boolean = true): String {
        val estacao = obterEstacaoAtual()
        val notas = mutableListOf<String>()
        var custoMensalTotal = 350 // manutenção básica de cercas, energia e água
        var consumoRacaoTotal = 0

        // 1. Atualizar piquetes (uso vs descanso rotacionado)
        for (i in piquetes.indices) {
            val piq = piquetes[i]
            val cabecasNoPiq = cabecasNoPiquete(piq.id)
            val novaQualidade = if (cabecasNoPiq == 0) {
                val recuperacao = if (estacao == EstacaoAno.AGUAS) 18 else 8
                minOf(100, piq.qualidadeCapim + recuperacao)
            } else {
                val taxaLotacao = cabecasNoPiq.toDouble() / piq.capacidadeCabecas.coerceAtLeast(1)
                val desgasteSeca = if (fazendasConquistadas.contains(PropriedadeRural.ESTANCIA_PANTANAL)) 11.0 else 15.0
                val desgasteBase = if (estacao == EstacaoAno.AGUAS) 7.0 else desgasteSeca
                val desgaste = (desgasteBase * taxaLotacao.coerceAtLeast(0.4)).roundToInt()
                maxOf(10, piq.qualidadeCapim - desgaste)
            }
            piquetes[i] = piq.copy(qualidadeCapim = novaQualidade)
        }

        // 2. Evoluir cada lote (nutrição, GMD, fase e sanidade)
        var cabecasPerdidasMes = 0
        val lotesAtualizados = mutableListOf<LoteGado>()
        for (lote in lotes) {
            val piquete = piquetes.firstOrNull { it.id == lote.piqueteId }
            val qualPasto = piquete?.qualidadeCapim ?: 70
            val cabNoPiquete = cabecasNoPiquete(lote.piqueteId)
            val superlotado = lote.nutricao != NivelNutricao.CONFINAMENTO &&
                piquete != null && cabNoPiquete > piquete.capacidadeCabecas

            custoMensalTotal += lote.nutricao.custoMensalPorCabeca * lote.cabecas
            val racaoNecessaria = lote.nutricao.consumoRacaoMensalPorCabeca * lote.cabecas
            val teveRacaoSuficiente = if (racaoNecessaria <= estoqueRacao) {
                estoqueRacao -= racaoNecessaria
                consumoRacaoTotal += racaoNecessaria
                true
            } else {
                val faltante = racaoNecessaria - estoqueRacao
                estoqueRacao = 0
                custoMensalTotal += faltante * 160 // compra emergencial mais cara
                false
            }

            var ganhoKg = if (lote.fase == FaseProducao.MATRIZES) {
                if (lote.pesoMedioKg < 460.0) 8.0 else 2.0
            } else {
                lote.nutricao.ganhoMensalBaseKg * lote.raca.fatorGmd
            }

            // Impacto da estação e pastagem
            if (lote.nutricao != NivelNutricao.CONFINAMENTO) {
                if (estacao == EstacaoAno.SECA && lote.nutricao == NivelNutricao.PASTO_SAL_MINERAL) {
                    ganhoKg *= 0.25
                    if (qualPasto < 40) ganhoKg = -8.0 // efeito sanfona
                } else if (estacao == EstacaoAno.SECA) {
                    ganhoKg *= 0.85
                }
                if (qualPasto < 45) ganhoKg *= 0.65
                if (superlotado) ganhoKg *= 0.70
            } else if (!teveRacaoSuficiente) {
                ganhoKg *= 0.80
            }

            // Impacto sanitário
            val novosMesesVac = lote.mesesSemVacina + 1
            val novosMesesVerm = lote.mesesSemVermifugo + 1
            val vacinaEmDia = lote.vacinadoClostridiose && novosMesesVac < 6
            val vermEmDia = lote.vermifugado && novosMesesVerm < 4

            var variacaoSaude = 0
            if (!vacinaEmDia) variacaoSaude -= 10
            if (!vermEmDia) variacaoSaude -= if (estacao == EstacaoAno.AGUAS) 12 else 7
            if (qualPasto < 35 && lote.nutricao != NivelNutricao.CONFINAMENTO) variacaoSaude -= 8
            if (vacinaEmDia && vermEmDia && qualPasto >= 60) variacaoSaude += 4

            // Raças menos rústicas sentem mais quando falta controle sanitário
            if (variacaoSaude < 0) {
                variacaoSaude = (variacaoSaude / lote.raca.resistenciaRusticidade).roundToInt()
            }

            val novaSaude = (lote.saude + variacaoSaude).coerceIn(15, 100)
            if (novaSaude < 60) {
                ganhoKg *= 0.50
            }

            var novasCabecas = lote.cabecas
            if (sortearEventoAleatorio && !vacinaEmDia && novaSaude < 55 && Random.nextInt(100) < 25) {
                novasCabecas -= 1
                cabecasPerdidasMes += 1
            }

            if (novasCabecas > 0) {
                val novoPeso = (lote.pesoMedioKg + ganhoKg).coerceIn(160.0, 620.0)
                val novaFase = when {
                    lote.fase == FaseProducao.MATRIZES -> FaseProducao.MATRIZES
                    novoPeso >= 380.0 -> FaseProducao.ENGORDA
                    novoPeso >= 240.0 -> FaseProducao.RECRIA
                    else -> FaseProducao.CRIA
                }
                lotesAtualizados.add(
                    lote.copy(
                        cabecas = novasCabecas,
                        pesoMedioKg = novoPeso,
                        fase = novaFase,
                        saude = novaSaude,
                        vacinadoClostridiose = vacinaEmDia,
                        vermifugado = vermEmDia,
                        mesesSemVacina = novosMesesVac,
                        mesesSemVermifugo = novosMesesVerm
                    )
                )
            }
        }
        lotes.clear()
        lotes.addAll(lotesAtualizados)

        if (cabecasPerdidasMes > 0) {
            notas.add("Alerta sanitário: $cabecasPerdidasMes cabeça(s) perdida(s) por falta de vacinação contra clostridioses.")
        }

        // 3. Reprodução de Matrizes (ciclo de cria acelerado a cada 3 meses de jogo)
        val totalMatrizes = lotes.filter { it.fase == FaseProducao.MATRIZES && it.saude >= 65 }.sumOf { it.cabecas }
        if (totalMatrizes > 0 && touroReprodutor != null) {
            mesesGestacaoAcumulados += 1
            if (mesesGestacaoAcumulados >= 3) {
                mesesGestacaoAcumulados = 0
                val nascidos = maxOf(1, (totalMatrizes * 0.75).roundToInt())
                val matrizRef = lotes.first { it.fase == FaseProducao.MATRIZES }
                val racaBezerro = when {
                    touroReprodutor == RacaBovina.ANGUS && matrizRef.raca == RacaBovina.NELORE -> RacaBovina.CRUZAMENTO_F1
                    touroReprodutor == RacaBovina.NELORE && matrizRef.raca == RacaBovina.ANGUS -> RacaBovina.CRUZAMENTO_F1
                    else -> touroReprodutor!!
                }
                val idNovo = proximoIdLote++
                val piqueteMelhor = piquetes.maxByOrNull { it.qualidadeCapim }?.id ?: 1
                lotes.add(
                    LoteGado(
                        id = idNovo,
                        nome = "Lote $idNovo - Bezerros ${racaBezerro.nome} (Cria própria)",
                        raca = racaBezerro,
                        fase = FaseProducao.CRIA,
                        cabecas = nascidos,
                        pesoMedioKg = 190.0,
                        saude = 95,
                        vacinadoClostridiose = false, // bezerro recém-desmamado precisa vacinar!
                        vermifugado = true,
                        nutricao = NivelNutricao.PASTO_SAL_MINERAL,
                        piqueteId = piqueteMelhor
                    )
                )
                notas.add("Nascimento na fazenda! Nasceram $nascidos bezerro(s) ${racaBezerro.nome}. Lembre-se de vacinar o novo lote.")
            }
        }

        // 4. Descontar custos mensais e creditar renda das fazendas/caminhões
        val rendaExtrasMes = rendaMensalExtras()
        dinheiro = dinheiro - custoMensalTotal + rendaExtrasMes
        if (rendaExtrasMes > 0) {
            notas.add("Renda extra de fazendas e fretes de caminhões: mais $rendaExtrasMes reais.")
        }
        val avisoNivelMes = ganharExperiencia(if (totalCabecas() > 0) 30 else 10)
        if (avisoNivelMes != null) {
            notas.add(avisoNivelMes)
        }

        // 5. Avançar calendário
        mesesJogados += 1
        mesAtual += 1
        if (mesAtual > 12) {
            mesAtual = 1
            anoAtual += 1
        }

        // 6. Atualizar cotação da arroba conforme estação e mercado
        val novaEstacao = obterEstacaoAtual()
        val variacaoMercado = if (sortearEventoAleatorio) {
            val vies = if (novaEstacao == EstacaoAno.SECA) 6 else -2
            Random.nextInt(-14, 16) + vies
        } else {
            if (novaEstacao == EstacaoAno.SECA) 5 else 0
        }
        val precoAnterior = precoArroba
        precoArroba = (precoArroba + variacaoMercado).coerceIn(PRECO_ARROBA_MIN, PRECO_ARROBA_MAX)
        tendenciaMercado = when {
            precoArroba > precoAnterior + 5 -> "Alta firme: exportações e entressafra valorizaram a arroba para $precoArroba reais."
            precoArroba < precoAnterior - 5 -> "Leve queda: oferta de boi de pasto recuou a arroba para $precoArroba reais."
            else -> "Mercado estável com arroba cotada em $precoArroba reais."
        }

        // 7. Evento sazonal aleatório
        if (sortearEventoAleatorio) {
            val sorteio = Random.nextInt(100)
            when {
                sorteio < 15 && novaEstacao == EstacaoAno.AGUAS -> {
                    for (i in piquetes.indices) {
                        piquetes[i] = piquetes[i].copy(qualidadeCapim = minOf(100, piquetes[i].qualidadeCapim + 8))
                    }
                    notas.add("Boas chuvas fortaleceram todos os piquetes da fazenda.")
                }
                sorteio in 15..26 && novaEstacao == EstacaoAno.SECA -> {
                    for (i in piquetes.indices) {
                        piquetes[i] = piquetes[i].copy(qualidadeCapim = maxOf(10, piquetes[i].qualidadeCapim - 8))
                    }
                    notas.add("Seca forte reduziu a umidade das pastagens. Redobre a atenção na suplementação.")
                }
                sorteio in 27..35 -> {
                    precoArroba = minOf(PRECO_ARROBA_MAX, precoArroba + 12)
                    tendenciaMercado = "Exportação aquecida elevou a arroba para $precoArroba reais!"
                    notas.add("Frigorífico exportador anunciou bônus de compra na sua região.")
                }
            }
        }

        verificarCondicaoFimDeJogo()

        val resumoMes = buildString {
            append("${nomeMesAtual()} do Ano $anoAtual (${novaEstacao.nome}). ")
            append("Custos do mês: $custoMensalTotal reais. ")
            if (consumoRacaoTotal > 0) append("Ração usada: $consumoRacaoTotal unidades. ")
            append("Arroba do boi gordo em $precoArroba reais. ")
            append("Rebanho atual: ${totalCabecas()} cabeças. ")
            if (notas.isNotEmpty()) append(notas.joinToString(" "))
        }.trim()

        adicionarHistorico(resumoMes)
        return resumoMes
    }

    fun verificarCondicaoFimDeJogo() {
        if (arrobasVendidasTotal >= META_ARROBAS_VITORIA || calcularPatrimonioTotal() >= META_PATRIMONIO_VITORIA) {
            vitoriaFazenda = true
            derrotaFazenda = false
            if (!modoContinuoAposVitoria) {
                exibirTelaVitoria = true
            }
        } else if (dinheiro < -15_000 && totalCabecas() == 0) {
            derrotaFazenda = true
            vitoriaFazenda = false
            exibirTelaVitoria = false
        }

        if (desafioSafraAtivo && arrobasVendidasTotal >= META_ARROBAS_DESAFIO_BT) {
            ultimoResultadoDesafioBt = "Você venceu o Desafio da Safra Bluetooth ao superar 150 arrobas vendidas!"
        }
    }

    // =========================================================================
    // PROTOCOLO MULTIJOGADOR BLUETOOTH (COMÉRCIO, AJUDA E DESAFIO DA SAFRA)
    // =========================================================================

    fun gerarComandoSyncStatus(nomeFazendeiro: String): String {
        val nomeSeguro = nomeFazendeiro.replace(":", " ").trim().ifEmpty { "Fazendeiro" }
        val arrobasStr = String.format(Locale.US, "%.1f", arrobasVendidasTotal)
        val patrimonio = calcularPatrimonioTotal()
        return "FAZENDA_SYNC:$nomeSeguro:$mesAtual:$anoAtual:$arrobasStr:$patrimonio:${totalCabecas()}:$desafioSafraAtivo"
    }

    fun gerarComandoOfertaBluetooth(
        nomeVendedor: String,
        loteId: Int,
        precoTotal: Int
    ): String? {
        if (precoTotal <= 0) return null
        val lote = lotes.firstOrNull { it.id == loteId } ?: return null
        val nomeSeguro = nomeVendedor.replace(":", " ").trim().ifEmpty { "Vizinho" }
        val idOferta = proximoIdOfertaBt++
        val pesoStr = String.format(Locale.US, "%.1f", lote.pesoMedioKg)
        return "FAZENDA_OFERTA:$idOferta:$nomeSeguro:${lote.id}:${lote.raca.name}:${lote.fase.name}:${lote.cabecas}:$pesoStr:$precoTotal"
    }

    fun aceitarOfertaBluetooth(): Pair<Boolean, String> {
        val oferta = ofertaRecebidaBt
            ?: return Pair(false, "Não há nenhuma oferta de gado pendente via Bluetooth.")
        if (dinheiro < oferta.precoTotal) {
            return Pair(false, "Saldo insuficiente para aceitar a oferta de ${oferta.nomeVendedor}. Valor: ${oferta.precoTotal} reais.")
        }
        dinheiro -= oferta.precoTotal
        val idNovo = proximoIdLote++
        val piqueteMelhor = piquetes.maxByOrNull { it.qualidadeCapim }?.id ?: 1
        lotes.add(
            LoteGado(
                id = idNovo,
                nome = "Lote $idNovo - ${oferta.raca.nome} (Feira Bluetooth)",
                raca = oferta.raca,
                fase = oferta.fase,
                cabecas = oferta.cabecas,
                pesoMedioKg = oferta.pesoMedioKg,
                saude = 92,
                vacinadoClostridiose = true,
                vermifugado = true,
                nutricao = NivelNutricao.PASTO_SAL_MINERAL,
                piqueteId = piqueteMelhor
            )
        )
        ofertaRecebidaBt = null
        val cmdConfirmacao = "FAZENDA_OFERTA_ACEITA:${oferta.idOferta}:${oferta.loteIdVendedor}:${oferta.precoTotal}"
        adicionarHistorico("Negócio fechado via Bluetooth! Comprou ${oferta.cabecas} cabeças de ${oferta.raca.nome} de ${oferta.nomeVendedor} por ${oferta.precoTotal} reais.")
        return Pair(true, cmdConfirmacao)
    }

    fun recusarOfertaBluetooth(): String? {
        val oferta = ofertaRecebidaBt ?: return null
        ofertaRecebidaBt = null
        adicionarHistorico("Você recusou a oferta Bluetooth de ${oferta.nomeVendedor}.")
        return "FAZENDA_OFERTA_RECUSADA:${oferta.idOferta}"
    }

    fun processarComandoBluetooth(cmd: String): String {
        return when {
            cmd.startsWith("FAZENDA_SYNC:") -> {
                val p = cmd.removePrefix("FAZENDA_SYNC:").split(":")
                if (p.size >= 7) {
                    val nome = p[0]
                    val mes = p[1].toIntOrNull() ?: 1
                    val ano = p[2].toIntOrNull() ?: 1
                    val arr = p[3].toDoubleOrNull() ?: 0.0
                    val pat = p[4].toIntOrNull() ?: 0
                    val cab = p[5].toIntOrNull() ?: 0
                    val desafio = p[6].toBooleanStrictOrNull() ?: false
                    placarAmigoBt = PlacarAmigoBluetooth(nome, mes, ano, arr, pat, cab, desafio)
                    if (desafio) desafioSafraAtivo = true
                    if (desafio && arr >= META_ARROBAS_DESAFIO_BT && arrobasVendidasTotal < META_ARROBAS_DESAFIO_BT) {
                        ultimoResultadoDesafioBt = "$nome venceu o Desafio da Safra Bluetooth com ${formatarDecimal(arr)} arrobas!"
                    }
                    "Placar de $nome atualizado: ${formatarDecimal(arr)} arrobas vendidas, $cab cabeças e patrimônio de $pat reais."
                } else ""
            }
            cmd.startsWith("FAZENDA_OFERTA:") -> {
                val p = cmd.removePrefix("FAZENDA_OFERTA:").split(":")
                if (p.size >= 8) {
                    val idOferta = p[0].toIntOrNull() ?: 1
                    val nomeVend = p[1]
                    val loteIdVend = p[2].toIntOrNull() ?: 1
                    val raca = runCatching { RacaBovina.valueOf(p[3]) }.getOrDefault(RacaBovina.NELORE)
                    val fase = runCatching { FaseProducao.valueOf(p[4]) }.getOrDefault(FaseProducao.RECRIA)
                    val cabecas = p[5].toIntOrNull() ?: 1
                    val peso = p[6].toDoubleOrNull() ?: 300.0
                    val preco = p[7].toIntOrNull() ?: 10_000
                    ofertaRecebidaBt = OfertaBluetoothFazenda(
                        idOferta = idOferta,
                        nomeVendedor = nomeVend,
                        loteIdVendedor = loteIdVend,
                        raca = raca,
                        fase = fase,
                        cabecas = cabecas,
                        pesoMedioKg = peso,
                        precoTotal = preco
                    )
                    val msg = "Nova oferta via Bluetooth de $nomeVend: $cabecas cabeças de ${raca.nome} (${peso.roundToInt()} quilos) por $preco reais."
                    adicionarHistorico(msg)
                    msg
                } else ""
            }
            cmd.startsWith("FAZENDA_OFERTA_ACEITA:") -> {
                val p = cmd.removePrefix("FAZENDA_OFERTA_ACEITA:").split(":")
                if (p.size >= 3) {
                    val loteIdVend = p[1].toIntOrNull() ?: -1
                    val preco = p[2].toIntOrNull() ?: 0
                    val idx = lotes.indexOfFirst { it.id == loteIdVend }
                    if (idx >= 0) {
                        val vendido = lotes.removeAt(idx)
                        dinheiro += preco
                        val msg = "Venda Bluetooth confirmada! ${vendido.nome} foi entregue ao amigo por $preco reais. Caixa atual: $dinheiro reais."
                        adicionarHistorico(msg)
                        verificarCondicaoFimDeJogo()
                        msg
                    } else {
                        "Confirmação de venda recebida, mas o lote já não estava disponível."
                    }
                } else ""
            }
            cmd.startsWith("FAZENDA_OFERTA_RECUSADA:") -> {
                val msg = "O fazendeiro amigo recusou a oferta de venda do lote."
                adicionarHistorico(msg)
                msg
            }
            cmd.startsWith("FAZENDA_AJUDA_RACAO:") -> {
                val p = cmd.removePrefix("FAZENDA_AJUDA_RACAO:").split(":")
                val nome = p.getOrNull(0) ?: "Amigo"
                val qtd = p.getOrNull(1)?.toIntOrNull() ?: 10
                estoqueRacao += qtd
                val msg = "Parceria rural! $nome enviou $qtd unidades de ração e silagem para sua fazenda via Bluetooth."
                adicionarHistorico(msg)
                msg
            }
            cmd.startsWith("FAZENDA_DESAFIO_INICIAR:") -> {
                val nome = cmd.removePrefix("FAZENDA_DESAFIO_INICIAR:").ifBlank { "Amigo" }
                desafioSafraAtivo = true
                ultimoResultadoDesafioBt = null
                val msg = "$nome iniciou o Desafio da Safra Bluetooth! Quem vender 150 arrobas primeiro conquista o troféu da feira."
                adicionarHistorico(msg)
                msg
            }
            else -> ""
        }
    }

    /**
     * Gera um resumo completo em português limpo e sem emojis para leitura fluida no TalkBack.
     */
    fun gerarResumoAcessivel(nomeFazendeiro: String): String {
        val estacao = obterEstacaoAtual()
        val alertas = contarAlertasManejo()
        val textoAlertas = if (alertas.isEmpty()) {
            "Nenhum alerta urgente de manejo."
        } else {
            "Alertas: ${alertas.joinToString("; ")}."
        }
        return "Fazenda de Gado de Corte de $nomeFazendeiro. " +
            "Nível $nivelPecuarista, ${tituloNivelAtual()}, com $experienciaXp pontos de experiência. " +
            "${fazendasConquistadas.size} fazenda(s) e ${caminhoesComprados.size} caminhão(ões) boiadeiro(s). " +
            "${nomeMesAtual()} do Ano $anoAtual, ${estacao.nome}. " +
            "Caixa: $dinheiro reais. Patrimônio total: ${calcularPatrimonioTotal()} reais. " +
            "Cotação da arroba do boi gordo: $precoArroba reais. " +
            "Rebanho: ${totalCabecas()} cabeças em ${lotes.size} lote(s). " +
            "Arrobas vendidas até agora: ${formatarDecimal(arrobasVendidasTotal)} de 250. " +
            "Estoque de ração: $estoqueRacao unidades. $textoAlertas"
    }

    private fun formatarDecimal(valor: Double): String = String.format(Locale.US, "%.1f", valor).replace(".", ",")

    private fun adicionarHistorico(msg: String) {
        historicoEventos.add(0, "Mês $mesAtual/Ano $anoAtual: $msg")
        if (historicoEventos.size > 20) {
            historicoEventos.removeAt(historicoEventos.lastIndex)
        }
    }
}
