package com.edson.dominoacessivel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlin.random.Random

/**
 * Motor de Estratégia, Conquista e Diplomacia de Guerra
 * Jogo "Rei do Crime: Guerra Estratégica" para Jogos da Luna Acessíveis.
 */

enum class TipoTrabalho(
    val titulo: String,
    val descricao: String,
    val ganhoMin: Int,
    val ganhoMax: Int,
    val riscoPolicialPorcento: Int,
    val soldadosNecessarios: Int = 1
) {
    BICO_SUBMUNDO(
        titulo = "Vigia & Frete Discreto",
        descricao = "Trabalho seguro no submundo. Ganho modesto, risco zero.",
        ganhoMin = 500,
        ganhoMax = 800,
        riscoPolicialPorcento = 0,
        soldadosNecessarios = 1
    ),
    CONTRABANDO_CARGAS(
        titulo = "Contrabando no Porto",
        descricao = "Desvio e frete de cargas valiosas. Risco médio de patrulha policial.",
        ganhoMin = 1500,
        ganhoMax = 2500,
        riscoPolicialPorcento = 20,
        soldadosNecessarios = 2
    ),
    EXTORSAO_PROTECAO(
        titulo = "Cobrança de Segurança & Proteção",
        descricao = "Cobrança de comerciantes e rivais. Lucro alto, perigo de tiroteio com milícia.",
        ganhoMin = 3000,
        ganhoMax = 4500,
        riscoPolicialPorcento = 35,
        soldadosNecessarios = 4
    ),
    ASSALTO_CARRO_FORTE(
        titulo = "Assalto a Carro-Forte Central",
        descricao = "Operação pesada! Requer soldados armados ou veículo de combate. Lucro milionário.",
        ganhoMin = 7000,
        ganhoMax = 11000,
        riscoPolicialPorcento = 50,
        soldadosNecessarios = 6
    )
}

enum class ItemMercado(
    val titulo: String,
    val tipo: String,
    val preco: Int,
    val descricao: String
) {
    RECRUTAR_SOLDADO("Recrutar Soldado", "Tropa", 800, "1 soldado leal para patrulhar ou atacar."),
    COLETE_KEVLAR("Colete Balístico", "Equipamento", 600, "Protege soldados, reduzindo baixas em combates."),
    PISTOLA_9MM("Pistola 9mm", "Arma", 400, "Armamento básico de fogo leve."),
    FUZIL_ASSAUTO("Fuzil de Assalto AR/AK", "Arma", 1500, "Fuzil automático de alto poder de destruição."),
    RPG_BAZUCA("Lança-Roguetes RPG", "Arma Pesada", 3500, "Arma antiblindagem para destruir tanques e helicópteros."),
    DRONE_RECONHECIMENTO("Drone de Espionagem", "Tecnologia", 2000, "Revela tropas e armas secretas das cidades inimigas."),
    HELICOPTERO_ATAQUE("Helicóptero de Ataque", "Veículo Aéreo", 15000, "Ataque aéreo devastador imune a pistolas leves."),
    TANQUE_GUERRA("Tanque Blindado de Combate", "Blindado", 25000, "Canhão pesado terrestre capaz de esmagar defesas.")
}

data class CidadeGuerra(
    val id: Int,
    val nome: String,
    val apelido: String,
    val descricao: String,
    val rendaPorTurno: Int,
    var soldadosDefesa: Int,
    var fuzisDefesa: Int,
    var rpgsDefesa: Int,
    var tanquesDefesa: Int,
    var helicopterosDefesa: Int,
    var dominadaPor: String = "Cartel Rival", // "Jogador", "Aliado", "Cartel Rival"
    var espionada: Boolean = false
) {
    fun estaLivre(): Boolean = soldadosDefesa <= 0 && tanquesDefesa <= 0 && helicopterosDefesa <= 0
}

enum class TaticaBatalha(val titulo: String, val descricao: String) {
    ASSALTO_TERRESTRE("Assalto Blindado & Força Bruta", "Avanço com tanques e infantaria frontal."),
    BOMBARDEIO_AEREO("Ataque Aéreo com Helicóptero", "Bombardeio aéreo focado nas defesas do inimigo."),
    CERCO_EMBOSCADA("Cerco Tático & Emboscada Furtiva", "Foco em snipers, fuzis e cobertura. Minimiza baixas.")
}

enum class EstadoAliancaBluetooth {
    NEUTRO,
    EM_ALIANCA,
    EM_GUERRA_TRAICAO
}

class EstadoGuerraCrime {
    var turnoAtual by mutableIntStateOf(1)
    var dinheiro by mutableIntStateOf(4000)
    var soldados by mutableIntStateOf(10)
    var helicopteros by mutableIntStateOf(1)
    var tanques by mutableIntStateOf(1)
    var pistolas by mutableIntStateOf(10)
    var fuzis by mutableIntStateOf(4)
    var rpgs by mutableIntStateOf(1)
    var coletes by mutableIntStateOf(5)
    var drones by mutableIntStateOf(1)

    var estrelasPolicial by mutableIntStateOf(0) // 0 a 5
    var turnosPazRestantes by mutableIntStateOf(0)

    // Status Bluetooth
    var estadoAliancaBt by mutableStateOf(EstadoAliancaBluetooth.NEUTRO)
    var nomeParceiroBt by mutableStateOf<String?>("Parceiro")
    var conectadoBluetooth by mutableStateOf(false)

    // Cidades do jogo
    val cidades = mutableStateListOf<CidadeGuerra>().apply {
        add(
            CidadeGuerra(
                id = 1,
                nome = "Santos & Baixada",
                apelido = "As Docas do Porto",
                descricao = "Controle das rotas marítimas e armazéns aduaneiros.",
                rendaPorTurno = 1800,
                soldadosDefesa = 8,
                fuzisDefesa = 4,
                rpgsDefesa = 0,
                tanquesDefesa = 0,
                helicopterosDefesa = 0,
                dominadaPor = "Cartel Rival"
            )
        )
        add(
            CidadeGuerra(
                id = 2,
                nome = "Campinas & Interior",
                apelido = "Polo Industrial & Logístico",
                descricao = "Controle de rodovias de suprimentos e fábricas.",
                rendaPorTurno = 3200,
                soldadosDefesa = 16,
                fuzisDefesa = 8,
                rpgsDefesa = 2,
                tanquesDefesa = 1,
                helicopterosDefesa = 0,
                dominadaPor = "Cartel Rival"
            )
        )
        add(
            CidadeGuerra(
                id = 3,
                nome = "Rio de Janeiro",
                apelido = "Costa Dourada & Morros",
                descricao = "Rotas aéreas, portuárias e territórios estratégicos.",
                rendaPorTurno = 5500,
                soldadosDefesa = 22,
                fuzisDefesa = 14,
                rpgsDefesa = 3,
                tanquesDefesa = 1,
                helicopterosDefesa = 1,
                dominadaPor = "Cartel Rival"
            )
        )
        add(
            CidadeGuerra(
                id = 4,
                nome = "São Paulo Capital",
                apelido = "O Trono do Rei do Crime",
                descricao = "Coração financeiro, bancos e base principal do Chefão Rival.",
                rendaPorTurno = 12000,
                soldadosDefesa = 35,
                fuzisDefesa = 25,
                rpgsDefesa = 6,
                tanquesDefesa = 2,
                helicopterosDefesa = 2,
                dominadaPor = "Cartel Rival"
            )
        )
    }

    var historicoEventos = mutableStateListOf<String>()
    var ultimoRelatorioCombate by mutableStateOf<String?>(null)
    var vitoriaGuerra by mutableStateOf(false)
    var derrotaGuerra by mutableStateOf(false)

    fun resetar() {
        turnoAtual = 1
        dinheiro = 4000
        soldados = 10
        helicopteros = 1
        tanques = 1
        pistolas = 10
        fuzis = 4
        rpgs = 1
        coletes = 5
        drones = 1
        estrelasPolicial = 0
        turnosPazRestantes = 0
        estadoAliancaBt = EstadoAliancaBluetooth.NEUTRO
        vitoriaGuerra = false
        derrotaGuerra = false
        historicoEventos.clear()
        ultimoRelatorioCombate = null

        cidades.clear()
        cidades.add(
            CidadeGuerra(1, "Santos & Baixada", "As Docas do Porto", "Controle marítimo.", 1800, 8, 4, 0, 0, 0)
        )
        cidades.add(
            CidadeGuerra(2, "Campinas & Interior", "Polo Industrial & Logístico", "Controle rodoviário.", 3200, 16, 8, 2, 1, 0)
        )
        cidades.add(
            CidadeGuerra(3, "Rio de Janeiro", "Costa Dourada & Morros", "Rotas aéreas e morros.", 5500, 22, 14, 3, 1, 1)
        )
        cidades.add(
            CidadeGuerra(4, "São Paulo Capital", "O Trono do Rei do Crime", "Base do Chefão Rival.", 12000, 35, 25, 6, 2, 2)
        )
    }

    /**
     * Executa um trabalho no submundo para gerar dinheiro.
     */
    fun executarTrabalho(trabalho: TipoTrabalho): String {
        if (soldados < trabalho.soldadosNecessarios) {
            return "Tropas insuficientes! Você precisa de pelo menos ${trabalho.soldadosNecessarios} soldados para esta operação."
        }

        val ganho = Random.nextInt(trabalho.ganhoMin, trabalho.ganhoMax + 1)
        dinheiro += ganho

        val sorteioPolicial = Random.nextInt(100)
        var msgRisco = ""

        if (sorteioPolicial < trabalho.riscoPolicialPorcento) {
            estrelasPolicial = minOf(5, estrelasPolicial + 1)
            msgRisco = " Atenção! A polícia rastreou pistas da operação! Nível de procurado subiu para $estrelasPolicial estrelas!"
            
            // Perda de soldados em caso de confronto no assalto ou extorsão
            if (trabalho == TipoTrabalho.EXTORSAO_PROTECAO || trabalho == TipoTrabalho.ASSALTO_CARRO_FORTE) {
                if (soldados > 1 && Random.nextBoolean()) {
                    soldados -= 1
                    msgRisco += " 1 soldado foi ferido ou capturado pela polícia durante a fuga!"
                }
            }
        }

        val resultado = "Trabalho realizado com sucesso: ${trabalho.titulo}! Você lucrou R$ $ganho.$msgRisco"
        adicionarHistorico(resultado)
        return resultado
    }

    /**
     * Compra item do mercado negro.
     */
    fun comprarItem(item: ItemMercado): Pair<Boolean, String> {
        if (dinheiro < item.preco) {
            return Pair(false, "Saldo insuficiente! Você tem R$ $dinheiro, mas ${item.titulo} custa R$ ${item.preco}.")
        }

        dinheiro -= item.preco
        when (item) {
            ItemMercado.RECRUTAR_SOLDADO -> {
                soldados += 1
                pistolas += 1
            }
            ItemMercado.COLETE_KEVLAR -> coletes += 1
            ItemMercado.PISTOLA_9MM -> pistolas += 1
            ItemMercado.FUZIL_ASSAUTO -> fuzis += 1
            ItemMercado.RPG_BAZUCA -> rpgs += 1
            ItemMercado.DRONE_RECONHECIMENTO -> drones += 1
            ItemMercado.HELICOPTERO_ATAQUE -> helicopteros += 1
            ItemMercado.TANQUE_GUERRA -> tanques += 1
        }

        val msg = "Compra efetuada: ${item.titulo} por R$ ${item.preco}. Seu saldo atual é R$ $dinheiro."
        adicionarHistorico(msg)
        return Pair(true, msg)
    }

    /**
     * Suborna as autoridades para reduzir estrelas de procurado.
     */
    fun subornarAutoridades(): Pair<Boolean, String> {
        val custoSuborno = 1200
        if (estrelasPolicial <= 0) {
            return Pair(false, "Você não tem procurados ativos na polícia no momento.")
        }
        if (dinheiro < custoSuborno) {
            return Pair(false, "Dinheiro insuficiente! Subornar o delegado custa R$ $custoSuborno.")
        }

        dinheiro -= custoSuborno
        estrelasPolicial = maxOf(0, estrelasPolicial - 1)
        val msg = "Suborno aceito pelo delegado! Nível de procurado reduzido para $estrelasPolicial estrelas."
        adicionarHistorico(msg)
        return Pair(true, msg)
    }

    /**
     * Faz acordo de paz com facção neutra local (3 turnos sem ser atacado).
     */
    fun comprarPazComFaccao(): Pair<Boolean, String> {
        val custoPaz = 2500
        if (dinheiro < custoPaz) {
            return Pair(false, "Dinheiro insuficiente! O pacto de proteção custa R$ $custoPaz.")
        }
        dinheiro -= custoPaz
        turnosPazRestantes += 3
        val msg = "Acordo de paz firmado com as facções locais! Você está protegido contra contra-ataques por 3 turnos."
        adicionarHistorico(msg)
        return Pair(true, msg)
    }

    /**
     * Usa um drone para espionar uma cidade antes de atacar.
     */
    fun espionarCidade(cidadeId: Int): Pair<Boolean, String> {
        val idxCidade = cidades.indexOfFirst { it.id == cidadeId }
        if (idxCidade < 0) return Pair(false, "Cidade não encontrada.")
        val cidade = cidades[idxCidade]
        if (drones <= 0) {
            return Pair(false, "Você não possui Drones de Espionagem! Compre um no Mercado Negro.")
        }
        drones -= 1
        val atualizada = cidade.copy(espionada = true)
        cidades[idxCidade] = atualizada
        val info = "Espionagem concluída em ${atualizada.nome}! Defesas detectadas: ${atualizada.soldadosDefesa} Soldados, ${atualizada.fuzisDefesa} Fuzis, ${atualizada.rpgsDefesa} RPGs, ${atualizada.tanquesDefesa} Tanques e ${atualizada.helicopterosDefesa} Helicópteros."
        adicionarHistorico(info)
        return Pair(true, info)
    }

    /**
     * Batalha Tática para conquistar uma cidade.
     */
    fun realizarAtaque(
        cidadeId: Int,
        soldadosEnvio: Int,
        helicopterosEnvio: Int,
        tanquesEnvio: Int,
        tatica: TaticaBatalha
    ): Pair<Boolean, String> {
        val idxCidade = cidades.indexOfFirst { it.id == cidadeId }
        if (idxCidade < 0) return Pair(false, "Cidade não encontrada.")
        val cidade = cidades[idxCidade]

        if (cidade.dominadaPor == "Jogador") {
            return Pair(false, "Esta cidade já está sob seu controle!")
        }

        if (soldadosEnvio < 0 || helicopterosEnvio < 0 || tanquesEnvio < 0) {
            return Pair(false, "Quantidade inválida de unidades para o ataque!")
        }

        if (soldadosEnvio > soldados || helicopterosEnvio > helicopteros || tanquesEnvio > tanques) {
            return Pair(false, "Tropas selecionadas excedem seu efetivo militar disponível!")
        }

        if (soldadosEnvio <= 0 && helicopterosEnvio <= 0 && tanquesEnvio <= 0) {
            return Pair(false, "Selecione pelo menos uma unidade militar para avançar na batalha!")
        }

        // Cálculo de Poder de Fogo do Jogador
        var poderAtaque = 0
        // Cada soldado causa dano base + fuzis
        val fuzisAlocados = minOf(soldadosEnvio, fuzis)
        poderAtaque += (soldadosEnvio * 10) + (fuzisAlocados * 15)
        
        // Bônus de coletes reduz baixas
        val coletesAlocados = minOf(soldadosEnvio, coletes)

        // Helicópteros: 60 de ataque cada
        poderAtaque += helicopterosEnvio * 60

        // Tanques: 90 de ataque cada
        poderAtaque += tanquesEnvio * 90

        // Modificador da tática
        when (tatica) {
            TaticaBatalha.ASSALTO_TERRESTRE -> {
                poderAtaque += tanquesEnvio * 30
            }
            TaticaBatalha.BOMBARDEIO_AEREO -> {
                poderAtaque += helicopterosEnvio * 35
            }
            TaticaBatalha.CERCO_EMBOSCADA -> {
                poderAtaque += fuzisAlocados * 10
            }
        }

        // Bônus se cidade foi espionada
        if (cidade.espionada) {
            poderAtaque = (poderAtaque * 1.2).toInt()
        }

        // Poder de Defesa do Inimigo
        var poderDefesa = (cidade.soldadosDefesa * 10) + (cidade.fuzisDefesa * 15) + (cidade.tanquesDefesa * 90) + (cidade.helicopterosDefesa * 60)
        if (tatica == TaticaBatalha.ASSALTO_TERRESTRE && cidade.rpgsDefesa > 0) {
            poderDefesa += cidade.rpgsDefesa * 25 // RPG é fatal contra assalto de tanques
        }

        // Rolar sorte/fator tático
        val variacaoAtaque = Random.nextInt(85, 120)
        val variacaoDefesa = Random.nextInt(85, 115)
        val ataqueFinal = (poderAtaque * variacaoAtaque) / 100
        val defesaFinal = (poderDefesa * variacaoDefesa) / 100

        // Calcular Baixas do Jogador
        var perdasSoldados = maxOf(0, (defesaFinal / 25) - (coletesAlocados / 3))
        if (tatica == TaticaBatalha.CERCO_EMBOSCADA) {
            perdasSoldados = (perdasSoldados * 0.6).toInt()
        }
        perdasSoldados = minOf(soldadosEnvio, perdasSoldados)

        var perdasHelicopteros = 0
        if (helicopterosEnvio > 0 && cidade.rpgsDefesa > 0 && Random.nextInt(100) < 30) {
            perdasHelicopteros = 1
        }

        var perdasTanques = 0
        if (tanquesEnvio > 0 && (cidade.rpgsDefesa > 0 || cidade.tanquesDefesa > 0) && Random.nextInt(100) < 25) {
            perdasTanques = 1
        }

        // Aplicar baixas ao jogador
        soldados -= perdasSoldados
        helicopteros -= perdasHelicopteros
        tanques -= perdasTanques
        if (coletesAlocados > 0) {
            coletes = maxOf(0, coletes - (perdasSoldados / 2))
        }

        // Calcular Baixas do Inimigo
        var perdasInimigoSoldados = (ataqueFinal / 18)
        perdasInimigoSoldados = minOf(cidade.soldadosDefesa, perdasInimigoSoldados)
        var novosSoldadosDef = cidade.soldadosDefesa - perdasInimigoSoldados
        var novosTanquesDef = cidade.tanquesDefesa
        var novosHelisDef = cidade.helicopterosDefesa

        if (novosTanquesDef > 0 && (tanquesEnvio > 0 || rpgs > 0) && Random.nextInt(100) < 50) {
            novosTanquesDef -= 1
        }
        if (novosHelisDef > 0 && (helicopterosEnvio > 0 || rpgs > 0) && Random.nextInt(100) < 50) {
            novosHelisDef -= 1
        }

        // Verificar Conquista
        val conquistou = ataqueFinal > defesaFinal && novosSoldadosDef <= 2
        var mensagemRelatorio = ""

        if (conquistou) {
            cidades[idxCidade] = cidade.copy(
                dominadaPor = "Jogador",
                soldadosDefesa = 0,
                tanquesDefesa = 0,
                helicopterosDefesa = 0
            )
            val saque = Random.nextInt(3000, 7000)
            dinheiro += saque
            mensagemRelatorio = "VITÓRIA DEVASTADORA! ${cidade.nome} foi CONQUISTADA por suas forças! Você saqueou os cofres da cidade e faturou R$ $saque! Baixas sofridas: $perdasSoldados soldados" +
                    (if (perdasHelicopteros > 0) ", $perdasHelicopteros helicóptero" else "") +
                    (if (perdasTanques > 0) ", $perdasTanques tanque" else "") + "."
        } else {
            cidades[idxCidade] = cidade.copy(
                soldadosDefesa = novosSoldadosDef,
                tanquesDefesa = novosTanquesDef,
                helicopterosDefesa = novosHelisDef
            )
            mensagemRelatorio = "COMBATE INTENSO! As defesas de ${cidade.nome} resistiram ao avanço! O inimigo perdeu $perdasInimigoSoldados soldados. Suas forças sofreram $perdasSoldados baixas" +
                    (if (perdasHelicopteros > 0) " e perdeu 1 helicóptero" else "") +
                    (if (perdasTanques > 0) " e perdeu 1 tanque" else "") + ". Reorganize seu exército para um novo ataque!"
        }

        ultimoRelatorioCombate = mensagemRelatorio
        adicionarHistorico(mensagemRelatorio)
        verificarCondicaoVitoria()

        return Pair(conquistou, mensagemRelatorio)
    }

    /**
     * Avança o turno: coleta renda das cidades, processa eventos mundiais e batidas policiais.
     */
    fun finalizarTurno(): String {
        turnoAtual += 1
        var rendaTotal = 0
        val cidadesDominadas = cidades.filter { it.dominadaPor == "Jogador" }
        for (c in cidadesDominadas) {
            rendaTotal += c.rendaPorTurno
        }
        dinheiro += rendaTotal

        if (turnosPazRestantes > 0) {
            turnosPazRestantes -= 1
        }

        val eventosDoTurno = mutableListOf<String>()
        eventosDoTurno.add("Turno $turnoAtual iniciado! Renda arrecadada de seus territórios: R$ $rendaTotal.")

        // Risco de Batida Policial se tiver muitas estrelas
        if (estrelasPolicial >= 3 && turnosPazRestantes <= 0) {
            val chanceBatida = estrelasPolicial * 15
            if (Random.nextInt(100) < chanceBatida) {
                val perdaDinheiro = minOf(dinheiro, Random.nextInt(1000, 3000))
                dinheiro -= perdaDinheiro
                estrelasPolicial = maxOf(1, estrelasPolicial - 2)
                eventosDoTurno.add("🚨 OPERAÇÃO POLICIAL! A Tropa de Choque e a Polícia Federal invadiram depósitos clandestinos! Você perdeu R$ $perdaDinheiro em apreensões!")
            }
        }

        // Chance de Contra-ataque de Cartel Rival em cidades desprotegidas
        if (turnosPazRestantes <= 0 && cidadesDominadas.isNotEmpty() && Random.nextInt(100) < 25) {
            val cidadeAlvo = cidadesDominadas.random()
            if (soldados > 2) {
                soldados -= 1
                eventosDoTurno.add("⚠️ TENTATIVA DE INVASÃO! Uma milícia rival tentou retomar ${cidadeAlvo.nome}, mas seus soldados repeliram a invasão com 1 baixa!")
            } else {
                val idxAlvo = cidades.indexOfFirst { it.id == cidadeAlvo.id }
                if (idxAlvo >= 0) {
                    cidades[idxAlvo] = cidadeAlvo.copy(
                        dominadaPor = "Cartel Rival",
                        soldadosDefesa = 10,
                        fuzisDefesa = 5
                    )
                }
                eventosDoTurno.add("ALERTA MÁXIMO! O Cartel Rival recuperou ${cidadeAlvo.nome} devido à falta de guarnições!")
            }
        }

        val resumo = eventosDoTurno.joinToString("\n")
        adicionarHistorico(resumo)
        verificarCondicaoVitoria()
        return resumo
    }

    fun verificarCondicaoVitoria() {
        val totalDominadas = cidades.count { it.dominadaPor == "Jogador" || (conectadoBluetooth && it.dominadaPor == "Aliado" && estadoAliancaBt == EstadoAliancaBluetooth.EM_ALIANCA) }
        if (totalDominadas >= cidades.size) {
            vitoriaGuerra = true
        }

        if (soldados <= 0 && dinheiro < 800 && cidades.none { it.dominadaPor == "Jogador" }) {
            derrotaGuerra = true
        }
    }

    private fun adicionarHistorico(texto: String) {
        historicoEventos.add(0, texto)
        if (historicoEventos.size > 25) {
            historicoEventos.removeAt(historicoEventos.lastIndex)
        }
    }
}
