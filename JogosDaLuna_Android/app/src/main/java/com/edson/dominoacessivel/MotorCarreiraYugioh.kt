package com.edson.dominoacessivel

import kotlin.random.Random

enum class RaridadeCartaLoja(val nomeExibicao: String, val precoCompra: Int) {
    COMUM("Comum", 80),
    RARA("Rara", 180),
    SUPER_RARA("Super Rara", 350),
    LENDARIA("Lendária", 600);

    val precoVenda: Int get() = precoCompra / 2
}

enum class TipoPacoteLojaYugioh(
    val titulo: String,
    val descricao: String,
    val preco: Int,
    val quantidadeCartas: Int
) {
    CLASSICO(
        titulo = "Pacote Clássico do Duelista",
        descricao = "3 cartas sorteadas do catálogo clássico com garantia de pelo menos 1 carta Rara ou superior.",
        preco = 200,
        quantidadeCartas = 3
    ),
    DRAGOES_E_HEROIS(
        titulo = "Pacote Dragões, Fusões e Heróis",
        descricao = "3 cartas focadas em Dragões, Polimerização, Espelho do Dragão, Gaia, Buster Blader, Ritual do Lustro Negro, Heróis Elementais e Máquinas.",
        preco = 280,
        quantidadeCartas = 3
    ),
    SOMBRAS_E_ARMADILHAS(
        titulo = "Pacote Sombras, Ocultismo e Armadilhas",
        descricao = "3 cartas focadas em Bakura (Demônios, Necrofear, Tabuleiro do Destino, Mensagens Espirituais, Santuário Negro), Toons, Harpias e Remoção de Armadilhas.",
        preco = 280,
        quantidadeCartas = 3
    ),
    LENDAS_E_DEUSES(
        titulo = "Pacote Lendas e Deuses Egípcios",
        descricao = "3 cartas de alta raridade com grande chance de Super Raras, Deuses Egípcios, peças do Exodia e Espanador de Penas da Harpia.",
        preco = 450,
        quantidadeCartas = 3
    )
}

data class ResultadoOperacaoLoja(
    val sucesso: Boolean,
    val mensagem: String,
    val cartasRecebidas: List<CartaYugioh> = emptyList()
)

data class FaseTorneioCarreira(
    val numeroFase: Int,
    val nomeOponente: String,
    val nomeDeckOponente: String,
    val ehLuna: Boolean,
    val cartasOponente: List<CartaYugioh>
) {
    fun nomeFaseTexto(): String = when (numeroFase) {
        1 -> "Quartas de Final (Fase 1 de 3)"
        2 -> "Semifinal (Fase 2 de 3)"
        else -> "Grande Final (Fase 3 de 3)"
    }

    fun nomeFaseCurto(): String = when (numeroFase) {
        1 -> "Quartas de Final"
        2 -> "Semifinal"
        else -> "Grande Final"
    }
}

data class ChaveTorneioCarreira(
    val fases: List<FaseTorneioCarreira>,
    var faseAtualIndex: Int = 0
) {
    fun faseAtual(): FaseTorneioCarreira = fases[faseAtualIndex.coerceIn(0, fases.lastIndex)]
    fun temProximaFase(): Boolean = faseAtualIndex < fases.lastIndex
    fun faseDaLuna(): Int = fases.firstOrNull { it.ehLuna }?.numeroFase ?: 3
}

object LojaCartasYugioh {

    const val MOEDAS_INICIAIS_CARREIRA = 300

    /**
     * Deck inicial equilibrado de 20 cartas básicas para começar o Torneio Carreira:
     * monstros de nível 3-4, 1 tributo, magias simples e armadilhas introdutórias.
     */
    val idsDeckInicialCarreira: List<Int> = listOf(
        6, 6,       // 2x Elfo Místico (800/2000)
        7, 7,       // 2x Soldado Gigante de Pedra (1300/2000)
        19, 19,     // 2x Giga Tech Wolf (1200/1400)
        35, 35,     // 2x Saggi, o Palhaço das Trevas (600/1500)
        36, 36,     // 2x Cavaleiro Sem Cabeça (1450/1700)
        17,         // 1x Dama Harpia (1300/1400)
        77,         // 1x Dragão Bebê (1200/700)
        9,          // 1x Espadachim das Chamas (1800/1600, 1 trib)
        87,         // 1x Maldição do Dragão (2000/1500, 1 trib)
        26,         // 1x Hinotama (500 dano)
        27,         // 1x Poção Suprema (+1000 LP)
        69,         // 1x Remover Armadilha
        94,         // 1x Desfazer Magia
        30,         // 1x Buraco Armadilha
        41          // 1x Máscara da Fraqueza
    )

    private val idsLendarias = setOf(42, 58, 59, 60, 61, 62, 63, 64, 68, 122, 152, 153, 172, 176, 177, 192, 193, 195, 199, 216, 218, 219, 232, 241, 242, 243, 305, 306, 336, 341, 345, 346, 347)
    private val idsSuperRaras = setOf(
        1, 2, 3, 4, 8, 12, 13, 20, 21, 22, 23, 24, 25,
        28, 29, 31, 32, 33, 34, 37, 39, 40, 45, 46,
        53, 54, 57, 74, 80, 90, 91, 93, 95, 96, 97,
        98, 104, 120, 121, 131, 141, 142, 143, 146, 154, 156, 157,
        163, 167, 171, 173, 174, 175, 178, 182, 187, 188, 191, 194, 196, 197, 198,
        217, 220, 221, 224, 225, 226, 227, 229, 231, 233, 234, 235, 236, 237, 239, 240,
        271, 273, 274, 277, 278, 297, 298, 303, 307, 308, 318, 321, 324, 325, 339,
        342, 343, 348, 349, 350, 351, 352, 353, 355, 356, 358, 359, 360
    )
    private val idsRaras = setOf(
        5, 10, 11, 14, 15, 16, 18, 38, 43, 51, 55, 56,
        65, 67, 69, 76, 79, 81, 82, 84, 85, 86, 87, 94,
        103, 107, 108, 109, 110, 111, 112, 113, 114, 115, 116, 117, 118, 119,
        124, 125, 126, 127, 128, 129, 144, 145, 147, 150, 151, 155, 158, 159,
        162, 166, 168, 169, 170, 184, 200, 201, 202, 215, 222, 223, 228, 230, 238,
        260, 261, 262, 263, 264, 265, 269, 270, 275, 276, 299, 300, 304, 309,
        310, 311, 312, 313, 314, 315, 317, 319, 320, 322, 323, 326, 331, 332, 333, 337, 338, 340, 344, 354, 357
    )

    fun obterRaridade(carta: CartaYugioh): RaridadeCartaLoja = when (carta.id) {
        in idsLendarias -> RaridadeCartaLoja.LENDARIA
        in idsSuperRaras -> RaridadeCartaLoja.SUPER_RARA
        in idsRaras -> RaridadeCartaLoja.RARA
        else -> RaridadeCartaLoja.COMUM
    }

    fun obterPrecoCompra(carta: CartaYugioh): Int = obterRaridade(carta).precoCompra

    fun obterPrecoVenda(carta: CartaYugioh): Int = obterRaridade(carta).precoVenda

    fun cartasVendaveisNaLoja(): List<CartaYugioh> = CatalogoYugiohLuna.cartasDeckPrincipalCatalogo

    fun sortearCartasPacote(pacote: TipoPacoteLojaYugioh, rng: Random = Random(System.nanoTime())): List<CartaYugioh> {
        val catalogo = cartasVendaveisNaLoja()
        val poolTematico: List<CartaYugioh> = when (pacote) {
            TipoPacoteLojaYugioh.CLASSICO -> catalogo
            TipoPacoteLojaYugioh.DRAGOES_E_HEROIS -> catalogo.filter {
                it.tipoMonstro in setOf(TipoMonstroYugioh.DRAGAO, TipoMonstroYugioh.GUERREIRO, TipoMonstroYugioh.MAQUINA) ||
                    it.ehHeroiElemental ||
                    it.id in setOf(1, 2, 14, 53, 57, 65, 67, 76, 85, 90, 91, 93, 95, 96, 97)
            }
            TipoPacoteLojaYugioh.SOMBRAS_E_ARMADILHAS -> catalogo.filter {
                it.tipoMonstro in setOf(TipoMonstroYugioh.DEMONIO, TipoMonstroYugioh.BESTA_ALADA) ||
                    it.ehToon ||
                    it.ehMensagemEspiritual ||
                    it.tipo == TipoCartaYugioh.ARMADILHA ||
                    it.id in setOf(32, 67, 68, 69, 74, 79, 80, 82, 94)
            }
            TipoPacoteLojaYugioh.LENDAS_E_DEUSES -> catalogo.filter {
                obterRaridade(it) in setOf(RaridadeCartaLoja.SUPER_RARA, RaridadeCartaLoja.LENDARIA)
            }
        }.ifEmpty { catalogo }

        val rarasOuMais = poolTematico.filter { obterRaridade(it) != RaridadeCartaLoja.COMUM }.ifEmpty { poolTematico }
        val lendariasOuSuper = poolTematico.filter {
            obterRaridade(it) in setOf(RaridadeCartaLoja.SUPER_RARA, RaridadeCartaLoja.LENDARIA)
        }.ifEmpty { rarasOuMais }

        val sorteadas = mutableListOf<CartaYugioh>()
        // Garantia de raridade na 1ª carta do pacote
        val primeira = when (pacote) {
            TipoPacoteLojaYugioh.LENDAS_E_DEUSES -> lendariasOuSuper.random(rng)
            else -> rarasOuMais.random(rng)
        }
        sorteadas.add(primeira)

        repeat(pacote.quantidadeCartas - 1) {
            sorteadas.add(poolTematico.random(rng))
        }
        return sorteadas
    }
}

object GeradorTorneioCarreiraYugioh {

    const val PREMIO_CONSOLACAO_DERROTA = 60

    /**
     * Gera uma chave de 3 fases eliminatórias para o Torneio Carreira.
     * Diferente do Torneio clássico, a Luna Inteligente é sorteada aleatoriamente em QUALQUER
     * uma das 3 fases (Quartas de Final = 1, Semifinal = 2 ou Grande Final = 3)!
     */
    fun gerarChave(
        cartasAprendidas: List<Int> = emptyList(),
        rng: Random = Random(System.nanoTime())
    ): ChaveTorneioCarreira {
        val faseLuna = rng.nextInt(1, 4) // 1, 2 ou 3
        val decksRivaisComuns = CatalogoYugiohLuna.decksPredefinidos
            .filter { !it.personagem.contains("Luna", ignoreCase = true) }
            .shuffled(rng)

        val titulosLuna = listOf(
            "Deck Estratégico Adaptativo da Luna",
            "Deck Mestre Tático da Luna",
            "Deck Surpresa Avançado da Luna",
            "Deck Caçador de Combos da Luna"
        )
        val deckLuna = MotorIaYugioh.gerarDeckInteligenteLuna(cartasAprendidas, rng)
        val nomeDeckLuna = titulosLuna.random(rng)

        var idxRival = 0
        val fases = (1..3).map { numFase ->
            if (numFase == faseLuna) {
                FaseTorneioCarreira(
                    numeroFase = numFase,
                    nomeOponente = "Luna (IA Inteligente)",
                    nomeDeckOponente = nomeDeckLuna,
                    ehLuna = true,
                    cartasOponente = deckLuna
                )
            } else {
                val deckOp = decksRivaisComuns[idxRival++]
                FaseTorneioCarreira(
                    numeroFase = numFase,
                    nomeOponente = deckOp.personagem,
                    nomeDeckOponente = deckOp.nomeDeck,
                    ehLuna = false,
                    cartasOponente = deckOp.idsCartasPadrao.map { CatalogoYugiohLuna.buscarCartaPorId(it) }
                )
            }
        }
        return ChaveTorneioCarreira(fases = fases, faseAtualIndex = 0)
    }

    fun calcularPremioMoedas(fase: Int, venceu: Boolean, oponenteEhLuna: Boolean): Int {
        if (!venceu) return PREMIO_CONSOLACAO_DERROTA
        val base = when (fase) {
            1 -> 150
            2 -> 250
            else -> 500
        }
        val bonusLuna = if (oponenteEhLuna) {
            if (fase >= 3) 150 else 100
        } else 0
        return base + bonusLuna
    }
}

class EstadoCarreiraYugioh(
    val nomeJogador: String,
    var moedas: Int,
    var torneiosCarreiraVencidos: Int,
    val colecao: MutableMap<Int, Int>,
    val deckCarreiraIds: MutableList<Int>
) {
    companion object {
        fun criarInicial(nomeJogador: String): EstadoCarreiraYugioh {
            val deck = LojaCartasYugioh.idsDeckInicialCarreira.toMutableList()
            val col = mutableMapOf<Int, Int>()
            deck.forEach { id -> col[id] = (col[id] ?: 0) + 1 }
            return EstadoCarreiraYugioh(
                nomeJogador = nomeJogador,
                moedas = LojaCartasYugioh.MOEDAS_INICIAIS_CARREIRA,
                torneiosCarreiraVencidos = 0,
                colecao = col,
                deckCarreiraIds = deck
            )
        }
    }

    fun obterQuantidadeNaColecao(idCarta: Int): Int = colecao[idCarta] ?: 0

    fun obterQuantidadeNoDeck(idCarta: Int): Int = deckCarreiraIds.count { it == idCarta }

    fun totalCartasNaColecao(): Int = colecao.values.sum()

    fun comprarCartaAvulsa(idCarta: Int): ResultadoOperacaoLoja {
        val carta = CatalogoYugiohLuna.todasAsCartas.firstOrNull { it.id == idCarta }
            ?: return ResultadoOperacaoLoja(false, "Carta não encontrada no catálogo.")
        if (carta.pertenceAoDeckAdicional) {
            return ResultadoOperacaoLoja(false, "${carta.nome} pertence ao Deck Adicional (${carta.categoriaOficial.nomeExibicao}) e já está liberado automaticamente quando você possuir os materiais.")
        }
        val preco = LojaCartasYugioh.obterPrecoCompra(carta)
        if (moedas < preco) {
            return ResultadoOperacaoLoja(
                false,
                "Moedas insuficientes! ${carta.nome} custa $preco Moedas de Duelo e você tem $moedas."
            )
        }
        moedas -= preco
        colecao[idCarta] = (colecao[idCarta] ?: 0) + 1
        return ResultadoOperacaoLoja(
            sucesso = true,
            mensagem = "Você comprou ${carta.nome} por $preco Moedas de Duelo! Agora você possui ${colecao[idCarta]} cópia(s) na coleção. Saldo: $moedas Moedas.",
            cartasRecebidas = listOf(carta)
        )
    }

    fun comprarPacote(
        pacote: TipoPacoteLojaYugioh,
        rng: Random = Random(System.nanoTime())
    ): ResultadoOperacaoLoja {
        if (moedas < pacote.preco) {
            return ResultadoOperacaoLoja(
                false,
                "Moedas insuficientes! ${pacote.titulo} custa ${pacote.preco} Moedas de Duelo e você tem $moedas."
            )
        }
        moedas -= pacote.preco
        val cartas = LojaCartasYugioh.sortearCartasPacote(pacote, rng)
        cartas.forEach { c ->
            colecao[c.id] = (colecao[c.id] ?: 0) + 1
        }
        val listaTxt = cartas.joinToString(", ") { "${it.nome} (${LojaCartasYugioh.obterRaridade(it).nomeExibicao})" }
        return ResultadoOperacaoLoja(
            sucesso = true,
            mensagem = "Pacote aberto: ${pacote.titulo}! Você recebeu ${cartas.size} cartas: $listaTxt. Saldo restante: $moedas Moedas de Duelo.",
            cartasRecebidas = cartas
        )
    }

    fun venderCarta(idCarta: Int): ResultadoOperacaoLoja {
        val carta = CatalogoYugiohLuna.todasAsCartas.firstOrNull { it.id == idCarta }
            ?: return ResultadoOperacaoLoja(false, "Carta não encontrada.")
        val qtdAtual = obterQuantidadeNaColecao(idCarta)
        if (qtdAtual <= 0) {
            return ResultadoOperacaoLoja(false, "Você não possui nenhuma cópia de ${carta.nome} na coleção para vender.")
        }
        if (totalCartasNaColecao() <= PartidaYugiohLuna.MIN_CARTAS_DECK) {
            return ResultadoOperacaoLoja(
                false,
                "Não é possível vender esta carta porque sua coleção precisa ter no mínimo ${PartidaYugiohLuna.MIN_CARTAS_DECK} cartas para formar um Deck válido."
            )
        }
        val qtdNoDeck = obterQuantidadeNoDeck(idCarta)
        if (qtdNoDeck >= qtdAtual && deckCarreiraIds.size <= PartidaYugiohLuna.MIN_CARTAS_DECK) {
            return ResultadoOperacaoLoja(
                false,
                "${carta.nome} está em uso no seu Deck Carreira (mínimo de 20 cartas). Substitua ou remova uma carta do Deck antes de vender."
            )
        }

        val novaQtd = qtdAtual - 1
        if (novaQtd <= 0) colecao.remove(idCarta) else colecao[idCarta] = novaQtd
        if (qtdNoDeck > novaQtd) {
            deckCarreiraIds.remove(idCarta)
        }
        val valorVenda = LojaCartasYugioh.obterPrecoVenda(carta)
        moedas += valorVenda
        return ResultadoOperacaoLoja(
            sucesso = true,
            mensagem = "Você vendeu 1 cópia de ${carta.nome} por $valorVenda Moedas de Duelo! Restam $novaQtd cópia(s) na coleção. Saldo: $moedas Moedas."
        )
    }

    fun adicionarCartaAoDeckCarreira(idCarta: Int): ResultadoOperacaoLoja {
        val carta = CatalogoYugiohLuna.todasAsCartas.firstOrNull { it.id == idCarta }
            ?: return ResultadoOperacaoLoja(false, "Carta inválida.")
        if (carta.pertenceAoDeckAdicional || carta.limiteCopiasNoDeck == 0) {
            return ResultadoOperacaoLoja(false, "${carta.nome} fica automaticamente no Deck Adicional.")
        }
        val naColecao = obterQuantidadeNaColecao(idCarta)
        val noDeck = obterQuantidadeNoDeck(idCarta)
        if (naColecao <= 0) {
            return ResultadoOperacaoLoja(false, "Você ainda não possui ${carta.nome} na coleção. Compre na Loja de Cartas primeiro!")
        }
        if (noDeck >= naColecao) {
            return ResultadoOperacaoLoja(false, "Você já colocou todas as $naColecao cópia(s) que possui de ${carta.nome} no seu Deck Carreira.")
        }
        if (noDeck >= carta.limiteCopiasNoDeck) {
            return ResultadoOperacaoLoja(false, "Regra oficial: limite máximo de ${carta.limiteCopiasNoDeck} cópia(s) de ${carta.nome} no Deck atingido.")
        }
        if (deckCarreiraIds.size >= PartidaYugiohLuna.MAX_CARTAS_DECK) {
            return ResultadoOperacaoLoja(false, "Seu Deck Carreira já atingiu o limite máximo de ${PartidaYugiohLuna.MAX_CARTAS_DECK} cartas.")
        }
        deckCarreiraIds.add(idCarta)
        return ResultadoOperacaoLoja(
            sucesso = true,
            mensagem = "Adicionada 1 cópia de ${carta.nome} ao Deck Carreira (${noDeck + 1} de $naColecao na coleção; total no Deck: ${deckCarreiraIds.size} cartas)."
        )
    }

    fun removerCartaDoDeckCarreira(idCarta: Int): ResultadoOperacaoLoja {
        val carta = CatalogoYugiohLuna.todasAsCartas.firstOrNull { it.id == idCarta }
            ?: return ResultadoOperacaoLoja(false, "Carta inválida.")
        val noDeck = obterQuantidadeNoDeck(idCarta)
        if (noDeck <= 0) {
            return ResultadoOperacaoLoja(false, "${carta.nome} não está no seu Deck Carreira.")
        }
        if (deckCarreiraIds.size <= PartidaYugiohLuna.MIN_CARTAS_DECK) {
            return ResultadoOperacaoLoja(false, "O Deck Carreira precisa ter no mínimo ${PartidaYugiohLuna.MIN_CARTAS_DECK} cartas.")
        }
        deckCarreiraIds.remove(idCarta)
        return ResultadoOperacaoLoja(
            sucesso = true,
            mensagem = "Removida 1 cópia de ${carta.nome} do Deck Carreira (total no Deck: ${deckCarreiraIds.size} cartas)."
        )
    }
}
