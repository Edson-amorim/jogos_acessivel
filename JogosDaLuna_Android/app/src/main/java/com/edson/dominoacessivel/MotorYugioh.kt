package com.edson.dominoacessivel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import kotlin.random.Random

enum class TipoCartaYugioh {
    MONSTRO,
    MAGIA,
    ARMADILHA
}

enum class TipoMonstroYugioh(val nomeExibicao: String) {
    NENHUM(""),
    MAGO("Mago"),
    DRAGAO("Dragão"),
    GUERREIRO("Guerreiro"),
    DEMONIO("Demônio"),
    MAQUINA("Máquina"),
    BESTA_ALADA("Besta Alada"),
    ROCHA("Rocha"),
    BESTA("Besta"),
    BESTA_GUERREIRA("Besta-Guerreira"),
    BESTA_DIVINA("Besta Divina")
}

enum class FaseTurnoYugioh(val nomeExibicao: String) {
    FASE_PRINCIPAL("Fase Principal"),
    FASE_BATALHA("Fase de Batalha"),
    FASE_FINAL("Fase Final")
}

enum class SubtipoMagiaArmadilhaYugioh {
    NORMAL,
    CONTINUA,
    CAMPO
}

data class CartaYugioh(
    val id: Int,
    val nome: String,
    val tipo: TipoCartaYugioh,
    val nivel: Int,
    val atk: Int,
    val def: Int,
    val codigoEfeito: String? = null,
    val descricaoEfeito: String = "",
    val tipoMonstro: TipoMonstroYugioh = TipoMonstroYugioh.NENHUM,
    val ehFusao: Boolean = false,
    val ehToon: Boolean = false,
    val ehHeroiElemental: Boolean = false,
    val ehDeusEgipcio: Boolean = false,
    val subtipoBackrow: SubtipoMagiaArmadilhaYugioh = SubtipoMagiaArmadilhaYugioh.NORMAL
) {
    val descricao: String get() = descricaoEfeito

    /**
     * Regra oficial Konami:
     * - Níveis 1 a 4: 0 tributos
     * - Níveis 5 a 6: 1 tributo
     * - Níveis 7 ou superior: 2 tributos
     * - Três Deuses Egípcios (texto específico da carta): 3 tributos (e não podem ser Baixados)
     * - Monstros de Fusão: Invocação-Fusão do Deck Adicional (0 tributos de Invocação Normal)
     */
    val tributosNecessarios: Int
        get() = when {
            tipo != TipoCartaYugioh.MONSTRO -> 0
            ehFusao -> 0
            ehDeusEgipcio -> 3
            nivel <= 4 -> 0
            nivel in 5..6 -> 1
            else -> 2
        }

    /**
     * Limite oficial Konami no Deck Principal:
     * - Monstros de Fusão pertencem ao Deck Adicional (Extra Deck): 0 no Deck Principal
     * - As 5 peças do Exodia são Limitadas a 1 cópia por Deck
     * - Demais cartas: até 3 cópias
     */
    val limiteCopiasNoDeck: Int
        get() = when {
            ehFusao -> 0
            id in setOf(60, 61, 62, 63, 64) -> 1
            else -> 3
        }

    fun falarCompleta(): String {
        return when (tipo) {
            TipoCartaYugioh.MONSTRO -> {
                val tipoTxt = if (tipoMonstro != TipoMonstroYugioh.NENHUM) " Tipo ${tipoMonstro.nomeExibicao}." else ""
                val tribTxt = when {
                    ehFusao -> "Monstro de Fusão de nível $nivel do Deck Adicional."
                    codigoEfeito == "LAVA_GOLEM" -> "Monstro de Invocação-Especial de nível $nivel: tributa 2 monstros do oponente e entra no campo dele."
                    ehDeusEgipcio -> "Deus Egípcio de nível $nivel: exige 3 tributos na arena e não pode ser baixado em defesa oculta."
                    tributosNecessarios == 0 -> "Monstro de nível $nivel sem exigência de tributo."
                    tributosNecessarios == 1 -> "Monstro de nível $nivel: exige 1 tributo na arena."
                    else -> "Monstro de nível $nivel: exige 2 tributos na arena."
                }
                val statsTxt = when (codigoEfeito) {
                    "DEUS_SLIFER" -> "Ataque e Defesa iguais a 1000 vezes as cartas na sua mão."
                    "DRAGAO_RA" -> "Ataque e Defesa iguais aos Pontos de Vida pagos até restarem 100 LP."
                    else -> "Ataque $atk, Defesa $def."
                }
                val efTxt = if (descricaoEfeito.isNotBlank()) " Efeito: $descricaoEfeito" else ""
                "$nome.$tipoTxt $tribTxt $statsTxt$efTxt"
            }
            TipoCartaYugioh.MAGIA -> {
                val sub = when (subtipoBackrow) {
                    SubtipoMagiaArmadilhaYugioh.CAMPO -> "Magia de Campo"
                    SubtipoMagiaArmadilhaYugioh.CONTINUA -> "Magia Contínua"
                    SubtipoMagiaArmadilhaYugioh.NORMAL -> "Carta de Magia"
                }
                "$sub: $nome. Efeito: $descricaoEfeito"
            }
            TipoCartaYugioh.ARMADILHA -> {
                val sub = if (subtipoBackrow == SubtipoMagiaArmadilhaYugioh.CONTINUA) "Armadilha Contínua" else "Carta de Armadilha"
                "$sub: $nome. Efeito: $descricaoEfeito"
            }
        }
    }

    fun resumoCurto(): String {
        return when (tipo) {
            TipoCartaYugioh.MONSTRO -> when (codigoEfeito) {
                "DEUS_SLIFER", "DRAGAO_RA" -> "$nome (? ATK / ? DEF)"
                else -> "$nome ($atk ATK / $def DEF)"
            }
            TipoCartaYugioh.MAGIA -> "Magia: $nome"
            TipoCartaYugioh.ARMADILHA -> "Armadilha: $nome"
        }
    }
}

data class MonstroEmCampoYugioh(
    val cartaBase: CartaYugioh,
    var atkAtual: Int,
    var defAtual: Int,
    var emAtaque: Boolean = true,
    var oculto: Boolean = false,
    var jaAtacouNesteTurno: Boolean = false,
    var mudouPosicaoNesteTurno: Boolean = false,
    var usouEfeitoNesteTurno: Boolean = false,
    var invocadoNesteTurno: Boolean = false,
    var invocadoEspecialmente: Boolean = false,
    var atkBasePersonalizado: Int = cartaBase.atk,
    var defBasePersonalizada: Int = cartaBase.def,
    var modificadorPermanenteAtk: Int = 0,
    var bonusTemporarioAtkFimTurno: Int = 0,
    var destruirNaEndPhase: Boolean = false,
    var bloqueadoAtacarNesteTurno: Boolean = false
) {
    fun falarStatus(visivelParaJogador: Boolean): String {
        if (oculto && !visivelParaJogador) {
            return "Monstro oculto virado para baixo em Posição de Defesa"
        }
        val pos = if (emAtaque) "Ataque com $atkAtual pontos" else "Defesa com $defAtual pontos"
        val desc = if (oculto) " (Defesa oculta)" else if (!emAtaque) " (Defesa revelada)" else ""
        return "${cartaBase.nome} em $pos$desc"
    }
}

data class CartaBackrowEmCampoYugioh(
    val carta: CartaYugioh,
    var oculta: Boolean = true,
    val turnoColocada: Int = 1,
    var turnosRestantes: Int = 0,
    var contadorProgresso: Int = 0
) {
    fun falarStatus(visivelParaJogador: Boolean): String {
        if (oculta && !visivelParaJogador) {
            return "Carta baixada oculta"
        }
        val detalhes = when {
            carta.codigoEfeito == "MAGIA_ESPADAS" && !oculta -> " (${turnosRestantes} turno(s) restante(s))"
            carta.codigoEfeito == "ARM_DESTINO_BAKURA" && !oculta -> " (Mensagens: ${letrasDestino(contadorProgresso)})"
            oculta -> " (Baixada oculta)"
            else -> " (Ativa face para cima)"
        }
        return "${carta.nome}$detalhes"
    }

    companion object {
        fun letrasDestino(progresso: Int): String {
            val letras = listOf("F", "I", "N", "A", "L")
            return if (progresso <= 0) "nenhuma" else letras.take(progresso.coerceAtMost(5)).joinToString("-")
        }
    }
}

data class DeckPredefinidoYugioh(
    val id: Int,
    val nomeDeck: String,
    val personagem: String,
    val descricao: String,
    val idsCartasPadrao: List<Int>
)

data class ResultadoAcaoYugioh(
    val sucesso: Boolean,
    val mensagem: String,
    val somPositivo: Boolean = false,
    val somNegativo: Boolean = false,
    val somAplausos: Boolean = false
)

data class ResultadoAtaqueYugioh(
    val sucesso: Boolean,
    val mensagem: String,
    val somPositivo: Boolean = false,
    val somNegativo: Boolean = false
)

object CatalogoYugiohLuna {

    val todasAsCartas: List<CartaYugioh> = listOf(
        // Monstros Clássicos de Yugi e Joey
        CartaYugioh(1, "Mago Negro", TipoCartaYugioh.MONSTRO, 7, 2500, 2100, "MAGO_NEGRO", "O mago definitivo em termos de ataque e defesa.", TipoMonstroYugioh.MAGO),
        CartaYugioh(2, "Feiticeira Negra", TipoCartaYugioh.MONSTRO, 6, 2000, 1700, "FEITICEIRA", "Ganha 300 de Ataque para cada Mago Negro nos cemitérios de ambos os jogadores.", TipoMonstroYugioh.MAGO),
        CartaYugioh(3, "Buster Blader", TipoCartaYugioh.MONSTRO, 7, 2600, 2300, "BUSTER", "Ganha 500 de Ataque para cada monstro Dragão no campo ou no cemitério do oponente.", TipoMonstroYugioh.GUERREIRO),
        CartaYugioh(4, "Rei Caveira", TipoCartaYugioh.MONSTRO, 6, 2500, 1200, null, "Um demônio que usa poderes sombrios para confundir os inimigos.", TipoMonstroYugioh.DEMONIO),
        CartaYugioh(5, "Kuriboh", TipoCartaYugioh.MONSTRO, 1, 300, 200, "KURIBOH", "Efeito rápido da mão: durante o cálculo de dano de um ataque do oponente, descarte esta carta da mão para anular todo o dano de batalha.", TipoMonstroYugioh.DEMONIO),
        CartaYugioh(6, "Elfo Místico", TipoCartaYugioh.MONSTRO, 4, 800, 2000, null, "Elfo delicado com defesa mística poderosa.", TipoMonstroYugioh.MAGO),
        CartaYugioh(7, "Soldado Gigante de Pedra", TipoCartaYugioh.MONSTRO, 3, 1300, 2000, null, "Guerreiro gigante formado de rocha sólida.", TipoMonstroYugioh.ROCHA),
        CartaYugioh(8, "Dragão Negro de Olhos Vermelhos", TipoCartaYugioh.MONSTRO, 7, 2400, 2000, null, "Um dragão feroz com ataque mortal.", TipoMonstroYugioh.DRAGAO),
        CartaYugioh(9, "Espadachim das Chamas", TipoCartaYugioh.MONSTRO, 5, 1800, 1600, null, "Guerreiro manipulador de chamas.", TipoMonstroYugioh.GUERREIRO),
        CartaYugioh(10, "Mago do Tempo", TipoCartaYugioh.MONSTRO, 2, 500, 400, "MAGO_TEMPO", "Uma vez por turno, face para cima: gire a moeda. Se acertar, destrói todos os monstros do oponente. Se errar, destrói seus monstros e você sofre dano igual à metade da soma do ATK deles.", TipoMonstroYugioh.MAGO),
        CartaYugioh(11, "Gearfried, o Cavaleiro de Ferro", TipoCartaYugioh.MONSTRO, 4, 1800, 1600, null, "Guerreiro protegido por uma armadura de ferro impenetrável.", TipoMonstroYugioh.GUERREIRO),
        CartaYugioh(12, "Jinzo", TipoCartaYugioh.MONSTRO, 6, 2400, 1500, "JINZO", "Enquanto estiver face para cima, cartas de Armadilha e seus efeitos no campo não podem ser ativados e são anulados.", TipoMonstroYugioh.MAQUINA),

        // Monstros de Kaiba
        CartaYugioh(13, "Dragão Branco de Olhos Azuis", TipoCartaYugioh.MONSTRO, 8, 3000, 2500, null, "Este dragão lendário é uma poderosa máquina de destruição.", TipoMonstroYugioh.DRAGAO),
        CartaYugioh(14, "Senhor dos Dragões", TipoCartaYugioh.MONSTRO, 4, 1200, 1100, "SENHOR_DRAGOES", "Enquanto estiver face para cima, monstros Dragão no campo não podem ser escolhidos como alvo de efeitos de cartas.", TipoMonstroYugioh.MAGO),
        CartaYugioh(15, "Vorse Raider", TipoCartaYugioh.MONSTRO, 4, 1900, 1200, null, "Besta-Guerreira impiedosa de ataque veloz.", TipoMonstroYugioh.BESTA_GUERREIRA),
        CartaYugioh(16, "La Jinn, o Gênio Místico da Lâmpada", TipoCartaYugioh.MONSTRO, 4, 1800, 1000, null, "Um gênio da lâmpada que obedece ao seu mestre.", TipoMonstroYugioh.DEMONIO),

        // Monstros de Mai Valentine e Marik
        CartaYugioh(17, "Dama Harpia", TipoCartaYugioh.MONSTRO, 4, 1300, 1400, null, "Guerreira alada veloz com garras cortantes.", TipoMonstroYugioh.BESTA_ALADA),
        CartaYugioh(18, "Irmãs de Harpia", TipoCartaYugioh.MONSTRO, 6, 1950, 2100, null, "Trio de harpias de ataque aéreo coordenado.", TipoMonstroYugioh.BESTA_ALADA),
        CartaYugioh(19, "Giga Tech Wolf", TipoCartaYugioh.MONSTRO, 4, 1200, 1400, null, "Lobo cibernético de patrulha.", TipoMonstroYugioh.MAQUINA),
        CartaYugioh(20, "Lava Golem", TipoCartaYugioh.MONSTRO, 8, 3000, 2500, "LAVA_GOLEM", "Não pode ser Invocado Normalmente. Invocado Especialmente no campo do oponente tributando 2 monstros dele (impede Invocação Normal no turno). Causa 1000 de dano ao controlador a cada Fase de Espera.", TipoMonstroYugioh.DEMONIO),

        // Magias Clássicas
        CartaYugioh(21, "Buraco Negro", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_BURACO_NEGRO", "Destrói todos os monstros no campo de ambos os jogadores."),
        CartaYugioh(22, "Raigeki", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_RAIGEKI", "Destrói todos os monstros que o oponente controla."),
        CartaYugioh(23, "Renascimento do Monstro", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_RENASCIMENTO", "Invoca Especialmente face para cima 1 monstro de qualquer cemitério para o seu campo (exige zona livre; respeita restrições de invocação)."),
        CartaYugioh(24, "Pote da Ganância", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_POTE", "Compre 2 cartas do seu Deck."),
        CartaYugioh(25, "Espadas da Luz Reveladora", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_ESPADAS", "Vira face para cima todos os monstros ocultos do oponente. Permanece em campo e impede o oponente de atacar por 3 turnos dele.", subtipoBackrow = SubtipoMagiaArmadilhaYugioh.CONTINUA),
        CartaYugioh(26, "Hinotama (Chama Final)", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_HINOTAMA", "Causa 500 de dano direto aos Pontos de Vida do oponente."),
        CartaYugioh(27, "Poção Suprema (Dian Keto)", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_CURA", "Recupera 1000 Pontos de Vida."),

        // Armadilhas Clássicas
        CartaYugioh(28, "Força Espelho (Mirror Force)", TipoCartaYugioh.ARMADILHA, 0, 0, 0, "ARM_FORCA_ESPELHO", "Quando um monstro do oponente declara ataque: destrói todos os monstros em Posição de Ataque do oponente."),
        CartaYugioh(29, "Cilindro Mágico", TipoCartaYugioh.ARMADILHA, 0, 0, 0, "ARM_CILINDRO", "Quando um monstro do oponente declara ataque: nega o ataque e causa dano ao oponente igual ao ATK do atacante."),
        CartaYugioh(30, "Buraco Armadilha (Trap Hole)", TipoCartaYugioh.ARMADILHA, 0, 0, 0, "ARM_BURACO", "Quando o oponente Invoca por Invocação-Normal ou Invocação-Virar um monstro com 1000 ou mais de ATK: destrói esse monstro."),
        CartaYugioh(31, "Parede de Espelhos (Mirror Wall)", TipoCartaYugioh.ARMADILHA, 0, 0, 0, "ARM_PAREDE", "Armadilha Contínua: reduz pela metade o ATK de cada monstro atacante do oponente durante o cálculo de dano. Pague 2000 LP na sua Fase de Espera ou destrua esta carta.", subtipoBackrow = SubtipoMagiaArmadilhaYugioh.CONTINUA),

        // Monstros do Pegasus e Mundo Toon
        CartaYugioh(32, "Mundo Toon", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_MUNDO_TOON", "Magia Contínua: pague 1000 LP para ativar. Enquanto estiver em campo, seus monstros Toon podem atacar diretamente se o oponente não controlar monstros Toon.", subtipoBackrow = SubtipoMagiaArmadilhaYugioh.CONTINUA),
        CartaYugioh(33, "Manga Ryu-Ran Toon", TipoCartaYugioh.MONSTRO, 7, 2200, 2600, null, "Monstro Toon: pode atacar diretamente enquanto Mundo Toon estiver ativo e o oponente não controlar monstros Toon.", TipoMonstroYugioh.DRAGAO, ehToon = true),
        CartaYugioh(34, "Crânio Invocado Toon", TipoCartaYugioh.MONSTRO, 6, 2500, 1200, null, "Monstro Toon: pode atacar diretamente enquanto Mundo Toon estiver ativo e o oponente não controlar monstros Toon.", TipoMonstroYugioh.DEMONIO, ehToon = true),
        CartaYugioh(35, "Saggi, o Palhaço das Trevas", TipoCartaYugioh.MONSTRO, 3, 600, 1500, null, "Palhaço sombrio que surge das trevas.", TipoMonstroYugioh.MAGO),

        // Monstros de Bakura (Ocultismo e Destino)
        CartaYugioh(36, "Cavaleiro Sem Cabeça", TipoCartaYugioh.MONSTRO, 4, 1450, 1700, null, "Guerreiro rebelde das trevas.", TipoMonstroYugioh.DEMONIO),
        CartaYugioh(37, "Necrofear das Trevas", TipoCartaYugioh.MONSTRO, 8, 2200, 2800, "NECROFEAR", "Espírito maligno que, ao ser destruído em batalha por um monstro do oponente, reduz em 600 o ATK do monstro atacante.", TipoMonstroYugioh.DEMONIO),
        CartaYugioh(38, "Diabound Kernel", TipoCartaYugioh.MONSTRO, 5, 1800, 1200, "DIABOUND", "Quando este card declara um ataque: ganha 600 de ATK.", TipoMonstroYugioh.DEMONIO),
        CartaYugioh(39, "Tabuleiro do Destino (Destiny Board)", TipoCartaYugioh.ARMADILHA, 0, 0, 0, "ARM_DESTINO_BAKURA", "Armadilha Contínua: ao final de cada turno do oponente, escreve a próxima letra de F-I-N-A-L. Ao completar as 5 letras, você vence o duelo!", subtipoBackrow = SubtipoMagiaArmadilhaYugioh.CONTINUA),

        // Monstros e Magias de Marik
        CartaYugioh(40, "Dragão Revólver (Barrel Dragon)", TipoCartaYugioh.MONSTRO, 7, 2600, 2200, "REVOLVER_DRAGON", "Uma vez por turno, face para cima: escolha 1 monstro do oponente e jogue 3 moedas. Se sair 2 ou mais caras, destrói o alvo.", TipoMonstroYugioh.MAQUINA),
        CartaYugioh(41, "Máscara da Fraqueza", TipoCartaYugioh.ARMADILHA, 0, 0, 0, "ARM_MASCARA_FRAQUEZA", "Quando um monstro do oponente ataca: reduz o ATK desse monstro em 700 pontos até o final do turno."),
        CartaYugioh(42, "O Dragão Alado de Rá", TipoCartaYugioh.MONSTRO, 10, 0, 0, "DRAGAO_RA", "Deus Egípcio: exige 3 tributos, não pode ser Baixado nem Invocado Especialmente. Na Invocação Normal, pague LP até ficar com 100 LP para ganhar esse valor em ATK/DEF. Pague 1000 LP na Fase Principal para destruir 1 monstro rival.", TipoMonstroYugioh.BESTA_DIVINA, ehDeusEgipcio = true),
        CartaYugioh(43, "Pesadelo de Marik", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_PESADELO_MARIK", "Causa 800 de dano direto aos Pontos de Vida do oponente."),

        // Monstros e Magias de Kaiba
        CartaYugioh(44, "Dragão Branco Supremo (Fusão)", TipoCartaYugioh.MONSTRO, 12, 4500, 3800, "MONSTRO_FUSAO", "Monstro de Fusão do Deck Adicional: exige Polimerização e 3 Dragões Brancos de Olhos Azuis.", TipoMonstroYugioh.DRAGAO, ehFusao = true),
        CartaYugioh(45, "Controlador de Inimigos (Enemy Controller)", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_CONTROLE_KAIBA", "Escolha 1 monstro face para cima do oponente e mude sua posição de batalha entre Ataque e Defesa."),
        CartaYugioh(46, "Vírus Esmagador de Cartas (Crush Card Virus)", TipoCartaYugioh.ARMADILHA, 0, 0, 0, "ARM_VIRUS_KAIBA", "Quando um monstro do oponente com 1500 ou mais de ATK ataca: destrói todos os monstros do oponente em campo com 1500 ou mais de ATK."),

        // Monstros de Chazz Princeton e Zane Truesdale (Yu-Gi-Oh! GX)
        CartaYugioh(47, "Ojama Amarelo", TipoCartaYugioh.MONSTRO, 2, 0, 1000, null, "Um dos três irmãos Ojama usados na fusão do Rei Ojama.", TipoMonstroYugioh.BESTA),
        CartaYugioh(48, "Ojama Preto", TipoCartaYugioh.MONSTRO, 2, 0, 1000, null, "Um dos três irmãos Ojama usados na fusão do Rei Ojama.", TipoMonstroYugioh.BESTA),
        CartaYugioh(49, "Ojama Verde", TipoCartaYugioh.MONSTRO, 2, 0, 1000, null, "Um dos três irmãos Ojama usados na fusão do Rei Ojama.", TipoMonstroYugioh.BESTA),
        CartaYugioh(50, "Rei Ojama (Fusão)", TipoCartaYugioh.MONSTRO, 6, 0, 3000, "MONSTRO_FUSAO", "Monstro de Fusão do Deck Adicional: exige Polimerização, Ojama Amarelo, Ojama Preto e Ojama Verde.", TipoMonstroYugioh.BESTA, ehFusao = true),
        CartaYugioh(51, "Dragão Cibernético (Cyber Dragon)", TipoCartaYugioh.MONSTRO, 5, 2100, 1600, "CYBER_DRAGON", "Se apenas o oponente controlar monstros e seu campo estiver vazio, você pode Invocar esta carta por Invocação-Especial da mão sem tributo.", TipoMonstroYugioh.MAQUINA),
        CartaYugioh(52, "Dragão Cibernético Final (Cyber End Dragon)", TipoCartaYugioh.MONSTRO, 10, 4000, 2800, "MONSTRO_FUSAO", "Monstro de Fusão do Deck Adicional: exige Polimerização e 3 Dragões Cibernéticos.", TipoMonstroYugioh.MAQUINA, ehFusao = true),
        CartaYugioh(53, "Limiter Removal (Remoção de Limitador)", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_LIMITER_REMOVAL", "Dobra o ATK de todos os monstros do tipo Máquina que você controla até o final do turno. Na Fase Final, destrói esses monstros."),

        // Monstros de Jaden Yuki (Heróis Elementais - Yu-Gi-Oh! GX)
        CartaYugioh(54, "Herói Elemental Neos", TipoCartaYugioh.MONSTRO, 7, 2500, 2000, null, "Herói Elemental vindo do Neo Space.", TipoMonstroYugioh.GUERREIRO, ehHeroiElemental = true),
        CartaYugioh(55, "Herói Elemental Sparkman", TipoCartaYugioh.MONSTRO, 4, 1600, 1400, null, "Herói Elemental que manipula eletricidade.", TipoMonstroYugioh.GUERREIRO, ehHeroiElemental = true),
        CartaYugioh(56, "Herói Elemental Clayman", TipoCartaYugioh.MONSTRO, 4, 800, 2000, null, "Herói Elemental com corpo de argila de alta defesa.", TipoMonstroYugioh.GUERREIRO, ehHeroiElemental = true),
        CartaYugioh(57, "Arranha-Céu (Skyscraper)", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_SKYSCRAPER", "Magia de Campo: quando um Herói Elemental seu ataca um monstro com ATK maior que o dele, o Herói ganha 1000 de ATK apenas durante o cálculo de dano.", subtipoBackrow = SubtipoMagiaArmadilhaYugioh.CAMPO),

        // Deuses Egípcios Adicionais
        CartaYugioh(58, "Slifer, o Dragão Celeste", TipoCartaYugioh.MONSTRO, 10, 0, 0, "DEUS_SLIFER", "Deus Egípcio: exige 3 tributos e não pode ser Baixado. ATK e DEF iguais a 1000 por carta na mão. Monstros que o oponente invoca em Ataque perdem 2000 ATK e são destruídos se chegarem a 0.", TipoMonstroYugioh.BESTA_DIVINA, ehDeusEgipcio = true),
        CartaYugioh(59, "Obelisco, o Atormentador", TipoCartaYugioh.MONSTRO, 10, 4000, 4000, "DEUS_OBELISCO", "Deus Egípcio: exige 3 tributos, não pode ser Baixado nem ser alvo de efeitos. Na Fase Principal, pode tributar 2 outros monstros seus para destruir todos os monstros do oponente (não pode atacar nesse turno).", TipoMonstroYugioh.BESTA_DIVINA, ehDeusEgipcio = true),

        // As Cinco Partes Proibidas do Exodia (Limitadas a 1 cópia por Deck)
        CartaYugioh(60, "Exodia, o Proibido", TipoCartaYugioh.MONSTRO, 3, 1000, 1000, "EXODIA_CABECA", "Se você tiver as 5 partes de Exodia na sua mão simultaneamente, você vence o duelo imediatamente. Limitada a 1 cópia.", TipoMonstroYugioh.MAGO),
        CartaYugioh(61, "Braço Direito de O Proibido", TipoCartaYugioh.MONSTRO, 1, 200, 300, "EXODIA_PARTE", "Uma das 5 partes seladas de Exodia. Limitada a 1 cópia.", TipoMonstroYugioh.MAGO),
        CartaYugioh(62, "Braço Esquerdo de O Proibido", TipoCartaYugioh.MONSTRO, 1, 200, 300, "EXODIA_PARTE", "Uma das 5 partes seladas de Exodia. Limitada a 1 cópia.", TipoMonstroYugioh.MAGO),
        CartaYugioh(63, "Perna Direita de O Proibido", TipoCartaYugioh.MONSTRO, 1, 200, 300, "EXODIA_PARTE", "Uma das 5 partes seladas de Exodia. Limitada a 1 cópia.", TipoMonstroYugioh.MAGO),
        CartaYugioh(64, "Perna Esquerda de O Proibido", TipoCartaYugioh.MONSTRO, 1, 200, 300, "EXODIA_PARTE", "Uma das 5 partes seladas de Exodia. Limitada a 1 cópia.", TipoMonstroYugioh.MAGO),

        // Cartas de Invocação-Fusão
        CartaYugioh(65, "Polimerização (Polymerization)", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_POLIMERIZACAO", "Envia monstros materiais da sua mão ou campo ao cemitério para Invocar por Invocação-Fusão um monstro do seu Deck Adicional sem gastar Invocação Normal."),
        CartaYugioh(66, "Dragão Caveira Negro (Fusão)", TipoCartaYugioh.MONSTRO, 9, 3200, 2500, "MONSTRO_FUSAO", "Monstro de Fusão do Deck Adicional: exige Polimerização, Rei Caveira e Dragão Negro de Olhos Vermelhos.", TipoMonstroYugioh.DRAGAO, ehFusao = true)
    )

    val cartasDeckPrincipalCatalogo: List<CartaYugioh>
        get() = todasAsCartas.filter { !it.ehFusao }

    val cartasExtraDeckPadrao: List<CartaYugioh>
        get() = todasAsCartas.filter { it.ehFusao }

    // Todos os 11 Decks Predefinidos têm exatamente 20 cartas válidas no Deck Principal (zero Fusões no Main Deck!)
    val decksPredefinidos: List<DeckPredefinidoYugioh> = listOf(
        DeckPredefinidoYugioh(
            id = 1,
            nomeDeck = "Deck 1: Yugi Muto (Magia das Trevas)",
            personagem = "Yugi Muto",
            descricao = "Deck equilibrado com Mago Negro, Feiticeira Negra, Buster Blader, Kuriboh, Polimerização (para Dragão Caveira Negro no Deck Adicional) e magias clássicas.",
            idsCartasPadrao = listOf(1, 2, 3, 4, 5, 6, 7, 11, 21, 22, 23, 24, 25, 27, 28, 29, 30, 31, 65, 8)
        ),
        DeckPredefinidoYugioh(
            id = 2,
            nomeDeck = "Deck 2: Seto Kaiba (Poder dos Dragões)",
            personagem = "Seto Kaiba",
            descricao = "Deck ofensivo com 3 Dragões Brancos de Olhos Azuis, Polimerização para o Dragão Branco Supremo no Deck Adicional, Senhor dos Dragões, Controlador de Inimigos e Vorse Raider.",
            idsCartasPadrao = listOf(13, 13, 13, 14, 15, 15, 16, 16, 21, 22, 23, 24, 28, 29, 30, 31, 45, 46, 15, 65)
        ),
        DeckPredefinidoYugioh(
            id = 3,
            nomeDeck = "Deck 3: Joey Wheeler (Guerreiros e Sorte)",
            personagem = "Joey Wheeler",
            descricao = "Deck veloz com Dragão Negro de Olhos Vermelhos, Rei Caveira, Polimerização (Dragão Caveira Negro no Deck Adicional), Jinzo e Mago do Tempo.",
            idsCartasPadrao = listOf(8, 8, 9, 10, 11, 12, 19, 11, 21, 23, 24, 26, 27, 28, 29, 30, 31, 65, 4, 12)
        ),
        DeckPredefinidoYugioh(
            id = 4,
            nomeDeck = "Deck 4: Luna (Magia Acessível e Duelo)",
            personagem = "Luna (8 anos)",
            descricao = "Deck variado preparado pela Luna, com 3 Dragões Brancos e Polimerização para o Dragão Branco Supremo no Deck Adicional, Feiticeira Negra, Kuriboh e Mago do Tempo.",
            idsCartasPadrao = listOf(2, 5, 6, 7, 10, 17, 21, 23, 24, 25, 27, 28, 29, 30, 31, 65, 13, 13, 13, 27)
        ),
        DeckPredefinidoYugioh(
            id = 5,
            nomeDeck = "Deck 5: Mai Valentine (Asas das Harpias)",
            personagem = "Mai Valentine",
            descricao = "Deck ágil focado em Dama Harpia, Irmãs de Harpia e armadilhas defensivas clássicas.",
            idsCartasPadrao = listOf(17, 17, 18, 18, 19, 11, 6, 21, 22, 23, 24, 25, 27, 28, 29, 30, 31, 17, 18, 28)
        ),
        DeckPredefinidoYugioh(
            id = 6,
            nomeDeck = "Deck 6: Maximillion Pegasus (Reino dos Toons)",
            personagem = "Maximillion Pegasus",
            descricao = "Deck focado na Magia Contínua Mundo Toon, Crânio Invocado Toon e Manga Ryu-Ran Toon para ataques diretos.",
            idsCartasPadrao = listOf(32, 32, 33, 34, 35, 35, 6, 7, 21, 23, 24, 25, 27, 28, 29, 30, 31, 33, 34, 32)
        ),
        DeckPredefinidoYugioh(
            id = 7,
            nomeDeck = "Deck 7: Yami Bakura (Ocultismo do Destino)",
            personagem = "Yami Bakura",
            descricao = "Deck sombrio com Necrofear das Trevas, Diabound Kernel, Cavaleiro Sem Cabeça e a Armadilha Contínua Tabuleiro do Destino.",
            idsCartasPadrao = listOf(36, 36, 37, 38, 39, 39, 4, 6, 21, 23, 24, 25, 27, 28, 29, 30, 31, 37, 38, 39)
        ),
        DeckPredefinidoYugioh(
            id = 8,
            nomeDeck = "Deck 8: Yami Marik (Tormento das Trevas)",
            personagem = "Yami Marik",
            descricao = "Deck com O Dragão Alado de Rá, Lava Golem, Dragão Revólver, Máscara da Fraqueza e Pesadelo de Marik.",
            idsCartasPadrao = listOf(42, 20, 40, 41, 43, 43, 15, 16, 21, 22, 23, 24, 25, 27, 28, 29, 30, 31, 40, 11)
        ),
        DeckPredefinidoYugioh(
            id = 9,
            nomeDeck = "Deck 9: Jaden Yuki (Heróis Elementais - GX)",
            personagem = "Jaden Yuki",
            descricao = "Deck da Academia de Duelos liderado por Herói Elemental Neos, Sparkman, Clayman e a Magia de Campo Arranha-Céu.",
            idsCartasPadrao = listOf(54, 54, 55, 55, 56, 56, 57, 57, 14, 15, 6, 9, 21, 23, 24, 25, 27, 28, 29, 30)
        ),
        DeckPredefinidoYugioh(
            id = 10,
            nomeDeck = "Deck 10: Yugi Muto (O Selo Supremo do Exodia)",
            personagem = "Yugi Muto e Solomon",
            descricao = "Deck com 1 cópia de cada uma das 5 partes proibidas de Exodia, Pote da Ganância e defesas fortes.",
            idsCartasPadrao = listOf(60, 61, 62, 63, 64, 24, 24, 25, 25, 7, 7, 5, 6, 28, 29, 30, 31, 23, 22, 21)
        ),
        DeckPredefinidoYugioh(
            id = 11,
            nomeDeck = "Deck 11: Faraó Atem (Os Três Deuses Egípcios)",
            personagem = "Faraó Atem (Yami Yugi)",
            descricao = "Deck divino contendo Slifer o Dragão Celeste, Obelisco o Atormentador e O Dragão Alado de Rá, exigindo 3 tributos.",
            idsCartasPadrao = listOf(58, 59, 42, 1, 2, 5, 5, 6, 6, 11, 10, 21, 22, 23, 24, 25, 27, 28, 29, 30)
        )
    )

    fun buscarCartaPorId(id: Int): CartaYugioh {
        return todasAsCartas.firstOrNull { it.id == id } ?: todasAsCartas.first()
    }

    /**
     * Gera dinamicamente um Deck válido de 20 cartas para a Luna, respeitando:
     * - Zero Monstros de Fusão no Deck Principal
     * - Máximo de 3 cópias (e 1 para peças de Exodia)
     */
    fun gerarDeckAleatorioLuna(cartasAprendidas: List<Int> = emptyList()): List<CartaYugioh> {
        val rng = Random(System.nanoTime())
        val elegiveisMain = todasAsCartas.filter { !it.ehFusao && it.id !in setOf(60, 61, 62, 63, 64) }
        val semTributo = elegiveisMain.filter { it.tipo == TipoCartaYugioh.MONSTRO && it.tributosNecessarios == 0 && it.codigoEfeito != "LAVA_GOLEM" }
        val comTributo = elegiveisMain.filter { it.tipo == TipoCartaYugioh.MONSTRO && it.tributosNecessarios in 1..2 && it.codigoEfeito != "LAVA_GOLEM" }
        val magias = elegiveisMain.filter { it.tipo == TipoCartaYugioh.MAGIA && it.codigoEfeito != "MAGIA_POLIMERIZACAO" }
        val armadilhas = elegiveisMain.filter { it.tipo == TipoCartaYugioh.ARMADILHA }

        val cartasDeck = mutableListOf<CartaYugioh>()

        fun podeAdicionar(c: CartaYugioh): Boolean {
            if (c.ehFusao || c.limiteCopiasNoDeck <= 0) return false
            return cartasDeck.count { it.id == c.id } < c.limiteCopiasNoDeck
        }

        for (idCarta in cartasAprendidas.take(4)) {
            val cartaCopiada = todasAsCartas.firstOrNull { it.id == idCarta }
            if (cartaCopiada != null && podeAdicionar(cartaCopiada)) {
                cartasDeck.add(cartaCopiada)
                if (cartaCopiada.id in listOf(24, 25) && podeAdicionar(cartaCopiada)) {
                    cartasDeck.add(cartaCopiada)
                }
            }
        }

        fun sortearComLimite(listaOrigem: List<CartaYugioh>, qtd: Int) {
            var inseridas = 0
            var tentativas = 0
            while (inseridas < qtd && tentativas < 250 && cartasDeck.size < 20) {
                tentativas++
                val candidata = listaOrigem.random(rng)
                if (podeAdicionar(candidata)) {
                    cartasDeck.add(candidata)
                    inseridas++
                }
            }
        }

        sortearComLimite(semTributo, 7)
        sortearComLimite(comTributo, 5)
        sortearComLimite(magias, 5)
        sortearComLimite(armadilhas, 3)

        while (cartasDeck.size < 20) {
            val cand = semTributo.random(rng)
            if (podeAdicionar(cand)) {
                cartasDeck.add(cand)
            }
        }

        return cartasDeck.take(20).shuffled(rng)
    }
}

enum class ModoJogoYugioh {
    DUELO_AVULSO,
    TORNEIO,
    DUELO_BLUETOOTH
}

data class DadosTorneioYugioh(
    var faseAtual: Int = 1,
    var oponenteQuartas: DeckPredefinidoYugioh? = null,
    var oponenteSemifinal: DeckPredefinidoYugioh? = null,
    var deckLunaFinalCartas: List<CartaYugioh> = emptyList(),
    var nomeDeckLunaFinal: String = "Deck Surpresa da Luna"
) {
    fun nomeFase(): String = when (faseAtual) {
        1 -> "Quartas de Final (Fase 1 de 3)"
        2 -> "Semifinal (Fase 2 de 3)"
        else -> "Grande Final contra Luna (Fase 3 de 3)"
    }

    fun nomeFaseCurto(): String = when (faseAtual) {
        1 -> "Quartas de Final"
        2 -> "Semifinal"
        else -> "Grande Final"
    }
}

data class ReceitaFusaoYugioh(
    val idMonstroFusao: Int,
    val nomeFusao: String,
    val idsMateriaisExigidos: List<Int>,
    val descricaoReceita: String
)

object CatalogoFusoesYugioh {
    val receitas: List<ReceitaFusaoYugioh> = listOf(
        ReceitaFusaoYugioh(
            idMonstroFusao = 44,
            nomeFusao = "Dragão Branco Supremo (Fusão)",
            idsMateriaisExigidos = listOf(13, 13, 13),
            descricaoReceita = "Exige Polimerização e 3 Dragões Brancos de Olhos Azuis (na mão ou campo). 4500 ATK / 3800 DEF."
        ),
        ReceitaFusaoYugioh(
            idMonstroFusao = 66,
            nomeFusao = "Dragão Caveira Negro (Fusão)",
            idsMateriaisExigidos = listOf(4, 8),
            descricaoReceita = "Exige Polimerização, Rei Caveira e Dragão Negro de Olhos Vermelhos (na mão ou campo). 3200 ATK / 2500 DEF."
        ),
        ReceitaFusaoYugioh(
            idMonstroFusao = 52,
            nomeFusao = "Dragão Cibernético Final (Cyber End Dragon)",
            idsMateriaisExigidos = listOf(51, 51, 51),
            descricaoReceita = "Exige Polimerização e 3 Dragões Cibernéticos (na mão ou campo). 4000 ATK / 2800 DEF."
        ),
        ReceitaFusaoYugioh(
            idMonstroFusao = 50,
            nomeFusao = "Rei Ojama (Fusão)",
            idsMateriaisExigidos = listOf(47, 48, 49),
            descricaoReceita = "Exige Polimerização, Ojama Amarelo, Ojama Preto e Ojama Verde (na mão ou campo). 0 ATK / 3000 DEF."
        )
    )
}

class PartidaYugiohLuna(
    val nomeJogador: String,
    val nomeOponente: String,
    val nomeDeckJogador: String,
    val nomeDeckOponente: String,
    cartasIniciaisJogador: List<CartaYugioh>,
    cartasIniciaisOponente: List<CartaYugioh>
) {
    companion object {
        const val LP_INICIAL = 4000
        const val MAO_INICIAL_SPEED_DUEL = 4
        const val LIMITE_MAO_END_PHASE = 6
        const val MAX_ZONAS_MONSTRO = 3
        const val MAX_ZONAS_MAGIA_ARMADILHA = 3
        const val MIN_CARTAS_DECK = 20
        const val MAX_CARTAS_DECK = 30
    }

    var lpJogador: Int by mutableIntStateOf(LP_INICIAL)
    var lpOponente: Int by mutableIntStateOf(LP_INICIAL)
    var turnoNumero: Int by mutableIntStateOf(1)
    var vezDoJogador: Boolean by mutableStateOf(true)
    var faseAtual: FaseTurnoYugioh by mutableStateOf(FaseTurnoYugioh.FASE_PRINCIPAL)
    var invocacaoNormalUsadaNoTurno: Boolean by mutableStateOf(false)
    var usouLavaGolemNoTurno: Boolean by mutableStateOf(false)

    var dueloEncerrado: Boolean by mutableStateOf(false)
    var vencedorDuelo: String? by mutableStateOf(null)
    var motivoFimDuelo: String? by mutableStateOf(null)

    // Filtra por segurança qualquer carta de Fusão para o Deck Adicional (Extra Deck)
    val deckJogador: MutableList<CartaYugioh> = cartasIniciaisJogador
        .filter { !it.ehFusao }
        .shuffled(Random(System.nanoTime()))
        .toMutableList()
    val deckOponente: MutableList<CartaYugioh> = cartasIniciaisOponente
        .filter { !it.ehFusao }
        .shuffled(Random(System.nanoTime() + 7))
        .toMutableList()

    val extraDeckJogador: SnapshotStateList<CartaYugioh> = mutableStateListOf<CartaYugioh>().apply {
        addAll(CatalogoYugiohLuna.cartasExtraDeckPadrao)
    }
    val extraDeckOponente: SnapshotStateList<CartaYugioh> = mutableStateListOf<CartaYugioh>().apply {
        addAll(CatalogoYugiohLuna.cartasExtraDeckPadrao)
    }

    val idsExtraDeckInvocadosCorretamenteJogador: MutableSet<Int> = mutableSetOf()
    val idsExtraDeckInvocadosCorretamenteOponente: MutableSet<Int> = mutableSetOf()

    val maoJogador: SnapshotStateList<CartaYugioh> = mutableStateListOf()
    val maoOponente: SnapshotStateList<CartaYugioh> = mutableStateListOf()

    val cemiterioJogador: SnapshotStateList<CartaYugioh> = mutableStateListOf()
    val cemiterioOponente: SnapshotStateList<CartaYugioh> = mutableStateListOf()

    val monstrosJogador: SnapshotStateList<MonstroEmCampoYugioh> = mutableStateListOf()
    val monstrosOponente: SnapshotStateList<MonstroEmCampoYugioh> = mutableStateListOf()

    val zonasMagiaArmadilhaJogador: SnapshotStateList<CartaBackrowEmCampoYugioh> = mutableStateListOf()
    val zonasMagiaArmadilhaOponente: SnapshotStateList<CartaBackrowEmCampoYugioh> = mutableStateListOf()

    var magiaCampoJogador: CartaYugioh? by mutableStateOf(null)
    var magiaCampoOponente: CartaYugioh? by mutableStateOf(null)

    // Propriedades de leitura rápida para compatibilidade e narração
    val monstroJogador: MonstroEmCampoYugioh? get() = monstrosJogador.firstOrNull()
    val monstroOponente: MonstroEmCampoYugioh? get() = monstrosOponente.firstOrNull()

    val armadilhaJogador: CartaYugioh?
        get() = zonasMagiaArmadilhaJogador.firstOrNull { it.carta.tipo == TipoCartaYugioh.ARMADILHA }?.carta

    val armadilhaOponente: CartaYugioh?
        get() = zonasMagiaArmadilhaOponente.firstOrNull { it.carta.tipo == TipoCartaYugioh.ARMADILHA }?.carta

    var indiceCartaMaoSelecionada: Int by mutableIntStateOf(0)
    var indiceAlvoAtaqueSelecionado: Int by mutableIntStateOf(0)
    var indiceAtacanteSelecionado: Int by mutableIntStateOf(0)

    init {
        // Regra oficial Speed Duel: 4 cartas iniciais na mão para cada duelista; 1º jogador não compra no Turno 1
        repeat(MAO_INICIAL_SPEED_DUEL) {
            if (deckJogador.isNotEmpty()) maoJogador.add(deckJogador.removeAt(0))
            if (deckOponente.isNotEmpty()) maoOponente.add(deckOponente.removeAt(0))
        }
        checarVitoriaExodia()
    }

    fun obterTurnosEspadasAtivas(doJogador: Boolean): Int {
        val zonas = if (doJogador) zonasMagiaArmadilhaJogador else zonasMagiaArmadilhaOponente
        return zonas.filter { !it.oculta && it.carta.codigoEfeito == "MAGIA_ESPADAS" }
            .maxOfOrNull { it.turnosRestantes } ?: 0
    }

    fun temMundoToonAtivo(doJogador: Boolean): Boolean {
        val zonas = if (doJogador) zonasMagiaArmadilhaJogador else zonasMagiaArmadilhaOponente
        return zonas.any { !it.oculta && it.carta.codigoEfeito == "MAGIA_MUNDO_TOON" }
    }

    fun temSenhorDosDragoesEmCampo(): Boolean {
        return monstrosJogador.any { !it.oculto && it.cartaBase.codigoEfeito == "SENHOR_DRAGOES" } ||
            monstrosOponente.any { !it.oculto && it.cartaBase.codigoEfeito == "SENHOR_DRAGOES" }
    }

    fun podeSerAlvoDeEfeito(monstro: MonstroEmCampoYugioh): Boolean {
        if (!monstro.oculto && monstro.cartaBase.codigoEfeito == "DEUS_OBELISCO") return false
        if (!monstro.oculto && monstro.cartaBase.tipoMonstro == TipoMonstroYugioh.DRAGAO && temSenhorDosDragoesEmCampo()) {
            return false
        }
        return true
    }

    fun checarVitoriaExodia(): Boolean {
        if (dueloEncerrado && motivoFimDuelo?.contains("EXODIA", ignoreCase = true) == true) return true
        val pecasExodia = setOf(60, 61, 62, 63, 64)
        val jogTem = pecasExodia.all { id -> maoJogador.any { it.id == id } }
        val opTem = pecasExodia.all { id -> maoOponente.any { it.id == id } }
        if (jogTem && opTem) {
            dueloEncerrado = true
            vencedorDuelo = null
            motivoFimDuelo = "EMPATE POR EXODIA! Ambos os duelistas reuniram as cinco peças proibidas simultaneamente!"
            return true
        }
        if (jogTem) {
            dueloEncerrado = true
            vencedorDuelo = nomeJogador
            motivoFimDuelo = "VITÓRIA SUPREMA POR EXODIA! Você reuniu as cinco peças proibidas na sua mão: Exodia o Proibido, Braço Direito, Braço Esquerdo, Perna Direita e Perna Esquerda! EXODIA, OBLITERAR!"
            return true
        }
        if (opTem) {
            dueloEncerrado = true
            vencedorDuelo = nomeOponente
            motivoFimDuelo = "VITÓRIA DE $nomeOponente POR EXODIA! $nomeOponente reuniu todas as cinco peças proibidas do Exodia na mão! EXODIA, OBLITERAR!"
            return true
        }
        return false
    }

    fun contarPecasExodiaNaMao(paraJogador: Boolean): Int {
        val pecasExodia = setOf(60, 61, 62, 63, 64)
        val mao = if (paraJogador) maoJogador else maoOponente
        val ids = mao.map { it.id }.toSet()
        return pecasExodia.count { it in ids }
    }

    fun comprarCarta(paraJogador: Boolean): CartaYugioh? {
        val baralho = if (paraJogador) deckJogador else deckOponente
        val mao = if (paraJogador) maoJogador else maoOponente
        if (baralho.isEmpty()) {
            dueloEncerrado = true
            vencedorDuelo = if (paraJogador) nomeOponente else nomeJogador
            motivoFimDuelo = if (paraJogador) {
                "Derrota por Deck Out: Suas cartas acabaram e você não pôde comprar!"
            } else {
                "Vitória por Deck Out: As cartas do Deck de $nomeOponente acabaram!"
            }
            return null
        }
        val carta = baralho.removeAt(0)
        mao.add(carta)
        recalcularEfeitosContinuos()
        checarVitoriaExodia()
        return carta
    }

    fun verificarFimDeDuelo(): Boolean {
        if (dueloEncerrado) return true
        if (checarVitoriaExodia()) return true
        if (lpOponente <= 0 && lpJogador <= 0) {
            lpJogador = 0
            lpOponente = 0
            dueloEncerrado = true
            vencedorDuelo = null
            motivoFimDuelo = "Empate! Ambos os duelistas chegaram a 0 Pontos de Vida simultaneamente!"
            return true
        }
        if (lpOponente <= 0) {
            lpOponente = 0
            dueloEncerrado = true
            vencedorDuelo = nomeJogador
            motivoFimDuelo = "Você zerou os Pontos de Vida de $nomeOponente!"
            return true
        }
        if (lpJogador <= 0) {
            lpJogador = 0
            dueloEncerrado = true
            vencedorDuelo = nomeOponente
            motivoFimDuelo = "$nomeOponente zerou seus Pontos de Vida!"
            return true
        }
        return false
    }

    /**
     * Regra oficial de Yu-Gi-Oh!:
     * Enquanto Jinzo estiver face para cima no campo de qualquer duelista,
     * Armadilhas e seus efeitos no campo não podem ser ativados e são anulados.
     */
    fun temJinzoEmCampo(): Boolean {
        return monstrosJogador.any { !it.oculto && it.cartaBase.codigoEfeito == "JINZO" } ||
            monstrosOponente.any { !it.oculto && it.cartaBase.codigoEfeito == "JINZO" }
    }

    /**
     * Recalcula dinamicamente todos os efeitos contínuos de ATK/DEF em campo
     * (Slifer, Feiticeira Negra, Buster Blader), preservando modificadores
     * permanentes e bônus temporários até o final do turno.
     */
    fun recalcularEfeitosContinuos() {
        fun recalcularLado(
            monstrosProprios: List<MonstroEmCampoYugioh>,
            maoPropria: List<CartaYugioh>,
            monstrosRivais: List<MonstroEmCampoYugioh>,
            cemiterioRival: List<CartaYugioh>
        ) {
            val magosNosCemiterios = (cemiterioJogador + cemiterioOponente).count { it.id == 1 }
            val dragoesRivais = monstrosRivais.count { !it.oculto && it.cartaBase.tipoMonstro == TipoMonstroYugioh.DRAGAO } +
                cemiterioRival.count { it.tipoMonstro == TipoMonstroYugioh.DRAGAO }

            for (m in monstrosProprios) {
                if (m.oculto) continue
                val baseAtk = when (m.cartaBase.codigoEfeito) {
                    "DEUS_SLIFER" -> maoPropria.size * 1000
                    "FEITICEIRA" -> m.atkBasePersonalizado + (magosNosCemiterios * 300)
                    "BUSTER" -> m.atkBasePersonalizado + (dragoesRivais * 500)
                    else -> m.atkBasePersonalizado
                }
                val baseDef = when (m.cartaBase.codigoEfeito) {
                    "DEUS_SLIFER" -> maoPropria.size * 1000
                    else -> m.defBasePersonalizada
                }
                m.atkAtual = (baseAtk + m.modificadorPermanenteAtk + m.bonusTemporarioAtkFimTurno).coerceAtLeast(0)
                m.defAtual = baseDef.coerceAtLeast(0)
            }
        }

        recalcularLado(monstrosJogador, maoJogador, monstrosOponente, cemiterioOponente)
        recalcularLado(monstrosOponente, maoOponente, monstrosJogador, cemiterioJogador)
    }

    fun destruirMonstro(monstro: MonstroEmCampoYugioh, doJogador: Boolean): Boolean {
        val campo = if (doJogador) monstrosJogador else monstrosOponente
        val cemiterio = if (doJogador) cemiterioJogador else cemiterioOponente
        val removido = campo.remove(monstro)
        if (removido) {
            cemiterio.add(monstro.cartaBase)
            recalcularEfeitosContinuos()
        }
        return removido
    }

    fun obterProximoMonstroAtacanteJogador(): MonstroEmCampoYugioh? {
        val elegiveis = monstrosJogador.filter { it.emAtaque && !it.jaAtacouNesteTurno && !it.bloqueadoAtacarNesteTurno }
        if (elegiveis.isEmpty()) return null
        val idx = indiceAtacanteSelecionado.coerceIn(0, elegiveis.lastIndex)
        return elegiveis[idx]
    }

    fun obterProximoMonstroMudarPosicaoJogador(): MonstroEmCampoYugioh? {
        return monstrosJogador.firstOrNull { !it.invocadoNesteTurno && !it.mudouPosicaoNesteTurno && !it.jaAtacouNesteTurno }
    }

    fun obterAlvoAtaqueOponenteAtual(): MonstroEmCampoYugioh? {
        if (monstrosOponente.isEmpty()) return null
        val idx = indiceAlvoAtaqueSelecionado.coerceIn(0, monstrosOponente.lastIndex)
        return monstrosOponente[idx]
    }

    fun falarResumoCampo(): String {
        val mOp = if (monstrosOponente.isEmpty()) "nenhum monstro" else {
            monstrosOponente.mapIndexed { i, m -> "Monstro ${i + 1}: ${m.falarStatus(visivelParaJogador = false)}" }.joinToString(", ")
        }
        val backOp = if (zonasMagiaArmadilhaOponente.isEmpty()) "sem magias ou armadilhas" else {
            zonasMagiaArmadilhaOponente.mapIndexed { i, b -> "Zona ${i + 1}: ${b.falarStatus(visivelParaJogador = false)}" }.joinToString(", ")
        }
        val campoOpTxt = magiaCampoOponente?.let { " Magia de Campo de $nomeOponente: ${it.nome}." } ?: ""

        val mJog = if (monstrosJogador.isEmpty()) "nenhum monstro" else {
            monstrosJogador.mapIndexed { i, m -> "Monstro ${i + 1}: ${m.falarStatus(visivelParaJogador = true)}" }.joinToString(", ")
        }
        val backJog = if (zonasMagiaArmadilhaJogador.isEmpty()) "sem magias ou armadilhas" else {
            zonasMagiaArmadilhaJogador.mapIndexed { i, b -> "Zona ${i + 1}: ${b.falarStatus(visivelParaJogador = true)}" }.joinToString(", ")
        }
        val campoJogTxt = magiaCampoJogador?.let { " Sua Magia de Campo: ${it.nome}." } ?: ""

        val espadasJog = obterTurnosEspadasAtivas(doJogador = true)
        val espadasOp = obterTurnosEspadasAtivas(doJogador = false)
        val espadasTxt = if (espadasJog > 0) " Suas Espadas da Luz Reveladora impedem $nomeOponente de atacar por $espadasJog turno(s)." else ""
        val espadasOpTxt = if (espadasOp > 0) " Espadas da Luz Reveladora de $nomeOponente impedem você de atacar por $espadasOp turno(s)." else ""
        val exodiaContador = contarPecasExodiaNaMao(paraJogador = true)
        val exodiaTxt = if (exodiaContador > 0) " Peças do Exodia na sua mão: $exodiaContador de 5." else ""
        val jinzoTxt = if (temJinzoEmCampo()) " Efeito contínuo de Jinzo ativo: armadilhas anuladas." else ""

        return "Turno $turnoNumero, ${faseAtual.nomeExibicao}. Pontos de Vida: $nomeJogador $lpJogador contra $lpOponente de $nomeOponente. " +
            "Campo de $nomeOponente (${monstrosOponente.size}/$MAX_ZONAS_MONSTRO monstros): $mOp. Zonas de Magia e Armadilha (${zonasMagiaArmadilhaOponente.size}/$MAX_ZONAS_MAGIA_ARMADILHA): $backOp.$campoOpTxt " +
            "Seu campo (${monstrosJogador.size}/$MAX_ZONAS_MONSTRO monstros): $mJog. Zonas de Magia e Armadilha (${zonasMagiaArmadilhaJogador.size}/$MAX_ZONAS_MAGIA_ARMADILHA): $backJog.$campoJogTxt" +
            "$espadasTxt$espadasOpTxt$exodiaTxt$jinzoTxt " +
            "Mão: ${maoJogador.size} carta(s), Deck Principal: ${deckJogador.size}, Cemitério: ${cemiterioJogador.size}, Deck Adicional: ${extraDeckJogador.size}."
    }

    /**
     * Aplica o efeito contínuo do Slifer do oponente quando um monstro é invocado em Posição de Ataque:
     * reduz 2000 ATK e destrói o monstro se o ATK chegar a 0 por causa desse efeito.
     */
    private fun verificarEfeitoSliferOponenteNaInvocacao(
        monstroInvocado: MonstroEmCampoYugioh,
        invocadoPeloJogador: Boolean
    ): String {
        if (!monstroInvocado.emAtaque || monstroInvocado.oculto) return ""
        if (monstroInvocado.cartaBase.ehDeusEgipcio && !monstroInvocado.invocadoEspecialmente) return ""
        val campoRival = if (invocadoPeloJogador) monstrosOponente else monstrosJogador
        val temSliferRival = campoRival.any { !it.oculto && it.cartaBase.codigoEfeito == "DEUS_SLIFER" }
        if (!temSliferRival) return ""

        monstroInvocado.modificadorPermanenteAtk -= 2000
        recalcularEfeitosContinuos()
        return if (monstroInvocado.atkAtual <= 0) {
            destruirMonstro(monstroInvocado, doJogador = invocadoPeloJogador)
            " Efeito de Slifer, o Dragão Celeste: ${monstroInvocado.cartaBase.nome} perdeu 2000 de Ataque, chegou a 0 e foi destruído!"
        } else {
            " Efeito de Slifer, o Dragão Celeste: ${monstroInvocado.cartaBase.nome} perdeu 2000 de Ataque e ficou com ${monstroInvocado.atkAtual} ATK!"
        }
    }

    /**
     * Regra oficial do Buraco Armadilha (Trap Hole):
     * Ativa na Invocação-Normal ou Invocação-Virar (Flip Summon) de um monstro com 1000+ ATK.
     * Não ativa em Invocação-Especial, nem no mesmo turno em que foi baixada, nem sob Jinzo,
     * nem na Invocação Normal dos Deuses Egípcios, nem contra Dragão protegido por Senhor dos Dragões.
     */
    private fun verificarBuracoArmadilhaNaInvocacao(
        monstroInvocado: MonstroEmCampoYugioh,
        invocadoPeloJogador: Boolean
    ): String {
        if (monstroInvocado.oculto || monstroInvocado.invocadoEspecialmente) return ""
        if (monstroInvocado.cartaBase.ehDeusEgipcio) return ""
        if (temJinzoEmCampo()) return ""
        if (monstroInvocado.atkAtual < 1000) return ""
        if (!podeSerAlvoDeEfeito(monstroInvocado)) return ""

        val zonasDefensor = if (invocadoPeloJogador) zonasMagiaArmadilhaOponente else zonasMagiaArmadilhaJogador
        val cemiterioDefensor = if (invocadoPeloJogador) cemiterioOponente else cemiterioJogador
        val nomeDefensor = if (invocadoPeloJogador) nomeOponente else nomeJogador

        val trapHole = zonasDefensor.firstOrNull {
            it.oculta && it.carta.codigoEfeito == "ARM_BURACO" && it.turnoColocada < turnoNumero
        } ?: return ""

        zonasDefensor.remove(trapHole)
        cemiterioDefensor.add(trapHole.carta)
        destruirMonstro(monstroInvocado, doJogador = invocadoPeloJogador)
        return " $nomeDefensor ativou Buraco Armadilha! ${monstroInvocado.cartaBase.nome} (${monstroInvocado.atkAtual} ATK) foi destruído no momento da invocação!"
    }

    /**
     * Regra oficial de Invocação Normal (Ataque face para cima) ou Baixar / Normal Set (Defesa oculta).
     */
    fun invocarMonstroNormalOuBaixar(
        paraJogador: Boolean,
        indiceMao: Int,
        emAtaque: Boolean,
        indicesTributos: List<Int>? = null
    ): ResultadoAcaoYugioh {
        if (dueloEncerrado) return ResultadoAcaoYugioh(false, "O duelo já foi encerrado.")
        if (paraJogador != vezDoJogador) return ResultadoAcaoYugioh(false, "Aguarde o seu turno.")
        if (faseAtual != FaseTurnoYugioh.FASE_PRINCIPAL) {
            return ResultadoAcaoYugioh(false, "Regra oficial: Invocação Normal ou Baixar só é permitida na Fase Principal, antes da Fase de Batalha.")
        }
        if (invocacaoNormalUsadaNoTurno || usouLavaGolemNoTurno) {
            return ResultadoAcaoYugioh(false, "Regra oficial: Você só pode realizar 1 Invocação Normal ou Baixar por turno.")
        }

        val mao = if (paraJogador) maoJogador else maoOponente
        val campo = if (paraJogador) monstrosJogador else monstrosOponente
        val cemiterio = if (paraJogador) cemiterioJogador else cemiterioOponente

        if (indiceMao !in mao.indices) return ResultadoAcaoYugioh(false, "Carta inválida na mão.")
        val carta = mao[indiceMao]
        if (carta.tipo != TipoCartaYugioh.MONSTRO) {
            return ResultadoAcaoYugioh(false, "${carta.nome} não é uma carta de monstro.")
        }
        if (carta.ehFusao) {
            return ResultadoAcaoYugioh(false, "Regra oficial: ${carta.nome} é um Monstro de Fusão do Deck Adicional e só pode entrar por Invocação-Fusão.")
        }
        if (carta.codigoEfeito == "LAVA_GOLEM") {
            return ResultadoAcaoYugioh(false, "Regra oficial: Lava Golem não pode ser Invocado Normalmente. Use a Invocação-Especial tributando 2 monstros do oponente.")
        }
        if (carta.ehDeusEgipcio && !emAtaque) {
            return ResultadoAcaoYugioh(false, "Regra oficial dos Deuses Egípcios: ${carta.nome} exige 3 tributos para Invocação Normal e não pode ser Baixado em Posição de Defesa oculta.")
        }

        val tributos = carta.tributosNecessarios
        var txtTributo = ""
        if (tributos > 0) {
            if (campo.size < tributos) {
                return ResultadoAcaoYugioh(
                    false,
                    "Tributo insuficiente! ${carta.nome} (Nível ${carta.nivel}) exige $tributos monstro(s) no seu campo como tributo, mas você tem ${campo.size}."
                )
            }
            val escolhidos: List<MonstroEmCampoYugioh> = if (indicesTributos != null && indicesTributos.size == tributos && indicesTributos.all { it in campo.indices }) {
                indicesTributos.distinct().map { campo[it] }
            } else {
                // Escolhe os monstros de menor ATK para tributar
                campo.sortedBy { it.atkAtual }.take(tributos)
            }
            if (escolhidos.size < tributos) {
                return ResultadoAcaoYugioh(false, "Selecione $tributos monstros distintos para o tributo.")
            }
            val nomesSacrificados = escolhidos.map { it.cartaBase.nome }
            escolhidos.forEach {
                campo.remove(it)
                cemiterio.add(it.cartaBase)
            }
            txtTributo = "Tributo realizado com ${nomesSacrificados.joinToString(" e ")}! "
        } else {
            if (campo.size >= MAX_ZONAS_MONSTRO) {
                return ResultadoAcaoYugioh(
                    false,
                    "Regra oficial: Suas $MAX_ZONAS_MONSTRO Zonas de Monstro estão ocupadas! Não é permitido substituir um monstro sem fazer Invocação-Tributo."
                )
            }
        }

        mao.removeAt(indiceMao)
        ajustarSelecaoMao(paraJogador)

        val novoMonstro = MonstroEmCampoYugioh(
            cartaBase = carta,
            atkAtual = carta.atk,
            defAtual = carta.def,
            emAtaque = emAtaque,
            oculto = !emAtaque,
            invocadoNesteTurno = true,
            mudouPosicaoNesteTurno = true,
            invocadoEspecialmente = false
        )

        var txtEfeito = ""
        var somAplausos = carta.ehDeusEgipcio
        if (emAtaque && carta.codigoEfeito == "DRAGAO_RA") {
            val lpAtual = if (paraJogador) lpJogador else lpOponente
            if (lpAtual > 100) {
                val pago = lpAtual - 100
                if (paraJogador) lpJogador = 100 else lpOponente = 100
                novoMonstro.atkBasePersonalizado = pago
                novoMonstro.defBasePersonalizada = pago
                novoMonstro.atkAtual = pago
                novoMonstro.defAtual = pago
                txtEfeito = " Poder Divino de Rá: pagou $pago LP (restam 100 LP) e o Dragão Alado de Rá atingiu $pago de Ataque e Defesa!"
            } else {
                txtEfeito = " O Dragão Alado de Rá entrou em campo sem LP excedentes para converter (0 ATK / 0 DEF)."
            }
        }

        campo.add(novoMonstro)
        invocacaoNormalUsadaNoTurno = true
        recalcularEfeitosContinuos()

        val txtSlifer = if (campo.contains(novoMonstro)) verificarEfeitoSliferOponenteNaInvocacao(novoMonstro, paraJogador) else ""
        val txtTrapHole = if (campo.contains(novoMonstro)) verificarBuracoArmadilhaNaInvocacao(novoMonstro, paraJogador) else ""

        val modoTxt = if (emAtaque) {
            "invocado em Posição de Ataque (${novoMonstro.atkAtual} ATK)"
        } else {
            "baixado oculto em Posição de Defesa (${novoMonstro.defAtual} DEF)"
        }
        val ator = if (paraJogador) "Você colocou" else "$nomeOponente colocou"
        val msg = if (emAtaque) {
            "$txtTributo${carta.nome} foi $modoTxt!$txtEfeito$txtSlifer$txtTrapHole"
        } else {
            if (paraJogador) "$txtTributo${carta.nome} foi $modoTxt!" else "$txtTributo$ator um monstro oculto em Posição de Defesa."
        }
        verificarFimDeDuelo()
        return ResultadoAcaoYugioh(
            sucesso = true,
            mensagem = msg,
            somNegativo = txtTrapHole.isNotBlank() || txtSlifer.contains("destruído"),
            somAplausos = somAplausos
        )
    }

    /**
     * Regra oficial de Dragão Cibernético (Cyber Dragon):
     * Se apenas o oponente controla monstro(s) e seu campo está vazio, pode Invocar Especialmente da mão.
     */
    fun invocarEspecialDragaoCibernetico(
        paraJogador: Boolean,
        indiceMao: Int,
        emAtaque: Boolean = true
    ): ResultadoAcaoYugioh {
        if (dueloEncerrado) return ResultadoAcaoYugioh(false, "O duelo já foi encerrado.")
        if (paraJogador != vezDoJogador) return ResultadoAcaoYugioh(false, "Aguarde o seu turno.")
        if (faseAtual != FaseTurnoYugioh.FASE_PRINCIPAL) {
            return ResultadoAcaoYugioh(false, "Invocação-Especial do Dragão Cibernético só pode ser feita na Fase Principal.")
        }
        val mao = if (paraJogador) maoJogador else maoOponente
        val campoProprio = if (paraJogador) monstrosJogador else monstrosOponente
        val campoRival = if (paraJogador) monstrosOponente else monstrosJogador

        if (indiceMao !in mao.indices || mao[indiceMao].codigoEfeito != "CYBER_DRAGON") {
            return ResultadoAcaoYugioh(false, "Selecione o Dragão Cibernético na mão.")
        }
        if (campoProprio.isNotEmpty() || campoRival.isEmpty()) {
            return ResultadoAcaoYugioh(false, "Regra oficial: Dragão Cibernético só pode ser Invocado Especialmente se apenas o oponente controlar monstros.")
        }

        val carta = mao.removeAt(indiceMao)
        ajustarSelecaoMao(paraJogador)
        val cyber = MonstroEmCampoYugioh(
            cartaBase = carta,
            atkAtual = carta.atk,
            defAtual = carta.def,
            emAtaque = emAtaque,
            oculto = false, // Invocação-Especial é SEMPRE face para cima!
            invocadoNesteTurno = true,
            mudouPosicaoNesteTurno = true,
            invocadoEspecialmente = true
        )
        campoProprio.add(cyber)
        recalcularEfeitosContinuos()
        val txtSlifer = verificarEfeitoSliferOponenteNaInvocacao(cyber, paraJogador)
        val posTxt = if (emAtaque) "Ataque (${cyber.atkAtual} ATK)" else "Defesa face para cima (${cyber.defAtual} DEF)"
        return ResultadoAcaoYugioh(
            sucesso = true,
            mensagem = "Invocação-Especial! Dragão Cibernético entrou em $posTxt sem gastar sua Invocação Normal!$txtSlifer",
            somPositivo = true
        )
    }

    /**
     * Regra oficial de Lava Golem:
     * Tributa 2 monstros do oponente e entra por Invocação-Especial face para cima no campo do oponente.
     * Impede o invocador de realizar Invocação Normal/Baixar neste turno.
     */
    fun invocarEspecialLavaGolem(
        paraJogador: Boolean,
        indiceMao: Int,
        emAtaque: Boolean = true
    ): ResultadoAcaoYugioh {
        if (dueloEncerrado) return ResultadoAcaoYugioh(false, "O duelo já foi encerrado.")
        if (paraJogador != vezDoJogador) return ResultadoAcaoYugioh(false, "Aguarde o seu turno.")
        if (faseAtual != FaseTurnoYugioh.FASE_PRINCIPAL) {
            return ResultadoAcaoYugioh(false, "Lava Golem só pode ser Invocado Especialmente na Fase Principal.")
        }
        if (invocacaoNormalUsadaNoTurno || usouLavaGolemNoTurno) {
            return ResultadoAcaoYugioh(false, "Regra oficial do Lava Golem: você não pode fazer Invocação Normal ou Baixar no turno em que invoca Lava Golem.")
        }
        val mao = if (paraJogador) maoJogador else maoOponente
        val campoRival = if (paraJogador) monstrosOponente else monstrosJogador
        val cemiterioRival = if (paraJogador) cemiterioOponente else cemiterioJogador

        if (indiceMao !in mao.indices || mao[indiceMao].codigoEfeito != "LAVA_GOLEM") {
            return ResultadoAcaoYugioh(false, "Selecione Lava Golem na mão.")
        }
        if (campoRival.size < 2) {
            return ResultadoAcaoYugioh(false, "Regra oficial: Lava Golem exige tributar 2 monstros no campo do oponente, mas o oponente tem apenas ${campoRival.size}.")
        }

        val carta = mao.removeAt(indiceMao)
        ajustarSelecaoMao(paraJogador)

        val tributados = campoRival.sortedByDescending { it.atkAtual }.take(2)
        val nomesTrib = tributados.map { it.cartaBase.nome }
        tributados.forEach {
            campoRival.remove(it)
            cemiterioRival.add(it.cartaBase)
        }

        val golem = MonstroEmCampoYugioh(
            cartaBase = carta,
            atkAtual = carta.atk,
            defAtual = carta.def,
            emAtaque = emAtaque,
            oculto = false,
            invocadoNesteTurno = true,
            mudouPosicaoNesteTurno = true,
            invocadoEspecialmente = true
        )
        campoRival.add(golem)
        invocacaoNormalUsadaNoTurno = true
        usouLavaGolemNoTurno = true
        recalcularEfeitosContinuos()

        val nomeAlvo = if (paraJogador) nomeOponente else nomeJogador
        return ResultadoAcaoYugioh(
            sucesso = true,
            mensagem = "Invocação-Especial de Lava Golem! Tributou ${nomesTrib.joinToString(" e ")} do campo de $nomeAlvo e invocou Lava Golem (3000 ATK) no campo de $nomeAlvo! Ele sofrerá 1000 de dano a cada Fase de Espera.",
            somPositivo = true
        )
    }

    /**
     * Regra oficial de Baixar Armadilha em uma das 3 Zonas de Magia e Armadilha.
     * Nunca substitui carta existente e registra turnoColocada para impedir ativação no mesmo turno.
     */
    fun baixarArmadilha(paraJogador: Boolean, indiceMao: Int): ResultadoAcaoYugioh {
        if (dueloEncerrado) return ResultadoAcaoYugioh(false, "O duelo já foi encerrado.")
        if (paraJogador != vezDoJogador) return ResultadoAcaoYugioh(false, "Aguarde o seu turno.")
        if (faseAtual != FaseTurnoYugioh.FASE_PRINCIPAL) {
            return ResultadoAcaoYugioh(false, "Regra oficial: só é permitido baixar Armadilhas na Fase Principal.")
        }
        val mao = if (paraJogador) maoJogador else maoOponente
        val zonas = if (paraJogador) zonasMagiaArmadilhaJogador else zonasMagiaArmadilhaOponente
        if (indiceMao !in mao.indices) return ResultadoAcaoYugioh(false, "Carta inválida.")
        val carta = mao[indiceMao]
        if (carta.tipo != TipoCartaYugioh.ARMADILHA) {
            return ResultadoAcaoYugioh(false, "${carta.nome} não é uma carta de Armadilha.")
        }
        if (zonas.size >= MAX_ZONAS_MAGIA_ARMADILHA) {
            return ResultadoAcaoYugioh(
                false,
                "Regra oficial: todas as $MAX_ZONAS_MAGIA_ARMADILHA Zonas de Magia e Armadilha estão ocupadas! Não é permitido substituir uma carta já baixada."
            )
        }

        mao.removeAt(indiceMao)
        ajustarSelecaoMao(paraJogador)
        zonas.add(CartaBackrowEmCampoYugioh(carta = carta, oculta = true, turnoColocada = turnoNumero))
        recalcularEfeitosContinuos()
        val msg = if (paraJogador) {
            "Armadilha ${carta.nome} baixada virada para baixo na Zona ${zonas.size} de $MAX_ZONAS_MAGIA_ARMADILHA. Ela poderá ser ativada a partir do próximo turno."
        } else {
            "$nomeOponente baixou uma carta de Armadilha virada para baixo."
        }
        return ResultadoAcaoYugioh(true, msg)
    }

    /**
     * Regra oficial de Mudança Manual de Posição e Invocação-Virar (Flip Summon).
     */
    fun mudarPosicaoMonstro(paraJogador: Boolean, monstro: MonstroEmCampoYugioh): ResultadoAcaoYugioh {
        if (dueloEncerrado) return ResultadoAcaoYugioh(false, "O duelo já foi encerrado.")
        if (paraJogador != vezDoJogador) return ResultadoAcaoYugioh(false, "Aguarde o seu turno.")
        if (faseAtual != FaseTurnoYugioh.FASE_PRINCIPAL) {
            return ResultadoAcaoYugioh(false, "Regra oficial: mudança de posição só é permitida na Fase Principal, antes de atacar.")
        }
        val campo = if (paraJogador) monstrosJogador else monstrosOponente
        if (!campo.contains(monstro)) return ResultadoAcaoYugioh(false, "Monstro não está em campo.")
        if (monstro.invocadoNesteTurno || monstro.mudouPosicaoNesteTurno || monstro.jaAtacouNesteTurno) {
            return ResultadoAcaoYugioh(false, "Regra oficial: ${monstro.cartaBase.nome} não pode mudar de posição neste turno (foi invocado, já atacou ou já mudou de posição).")
        }

        val eraOculto = monstro.oculto
        if (eraOculto) {
            // Invocação-Virar (Flip Summon): defesa oculta -> ataque face para cima
            monstro.emAtaque = true
            monstro.oculto = false
            monstro.mudouPosicaoNesteTurno = true
            recalcularEfeitosContinuos()
            val txtTrap = verificarBuracoArmadilhaNaInvocacao(monstro, paraJogador)
            return ResultadoAcaoYugioh(
                sucesso = true,
                mensagem = "Invocação-Virar! ${monstro.cartaBase.nome} foi virado face para cima em Posição de Ataque (${monstro.atkAtual} ATK)!$txtTrap",
                somNegativo = txtTrap.isNotBlank()
            )
        } else {
            monstro.emAtaque = !monstro.emAtaque
            monstro.oculto = false
            monstro.mudouPosicaoNesteTurno = true
            val novaPos = if (monstro.emAtaque) "Posição de Ataque (${monstro.atkAtual} ATK)" else "Posição de Defesa face para cima (${monstro.defAtual} DEF)"
            return ResultadoAcaoYugioh(true, "${monstro.cartaBase.nome} mudou para $novaPos.")
        }
    }

    /**
     * Buraco Negro: destrói TODOS os monstros em campo de ambos os jogadores.
     */
    fun aplicarBuracoNegro(): Boolean {
        if (monstrosJogador.isEmpty() && monstrosOponente.isEmpty()) return false
        monstrosJogador.forEach { cemiterioJogador.add(it.cartaBase) }
        monstrosOponente.forEach { cemiterioOponente.add(it.cartaBase) }
        monstrosJogador.clear()
        monstrosOponente.clear()
        recalcularEfeitosContinuos()
        return true
    }

    /**
     * Raigeki (regra oficial Konami): destrói TODOS os monstros que o oponente controla.
     */
    fun aplicarRaigekiTodos(contraOponente: Boolean): List<MonstroEmCampoYugioh> {
        val campoAlvo = if (contraOponente) monstrosOponente else monstrosJogador
        if (campoAlvo.isEmpty()) return emptyList()
        val lista = campoAlvo.toList()
        lista.forEach { destruirMonstro(it, doJogador = !contraOponente) }
        return lista
    }

    /**
     * Compatibilidade legada: delega para a regra oficial de Raigeki (todos os monstros do oponente).
     */
    fun aplicarRaigeki(contraOponente: Boolean): MonstroEmCampoYugioh? {
        return aplicarRaigekiTodos(contraOponente).firstOrNull()
    }

    /**
     * Renascimento do Monstro (Monster Reborn - regra oficial):
     * - Exige zona de monstro livre (< 3 monstros no campo)
     * - Não pode reviver O Dragão Alado de Rá, Lava Golem, nem Monstros de Fusão que não foram devidamente invocados por Fusão
     * - Invoca Especialmente face para cima; se for Slifer ou Obelisco, vai ao cemitério na End Phase!
     */
    fun aplicarRenascimentoDoMonstro(paraJogador: Boolean, emAtaque: Boolean = true): MonstroEmCampoYugioh? {
        val campo = if (paraJogador) monstrosJogador else monstrosOponente
        if (campo.size >= MAX_ZONAS_MONSTRO) return null

        val elegiveisJog = cemiterioJogador.filter { podeSerRevividoPorRenascimento(it, doCemiterioDoJogador = true) }
        val elegiveisOp = cemiterioOponente.filter { podeSerRevividoPorRenascimento(it, doCemiterioDoJogador = false) }
        val todos = elegiveisJog + elegiveisOp
        if (todos.isEmpty()) return null

        val melhor = todos.maxBy { it.atk }
        if (!cemiterioJogador.remove(melhor)) {
            cemiterioOponente.remove(melhor)
        }

        val revivido = MonstroEmCampoYugioh(
            cartaBase = melhor,
            atkAtual = melhor.atk,
            defAtual = melhor.def,
            emAtaque = emAtaque,
            oculto = false, // Invocação-Especial é SEMPRE face para cima!
            invocadoNesteTurno = true,
            mudouPosicaoNesteTurno = true,
            invocadoEspecialmente = true,
            destruirNaEndPhase = melhor.ehDeusEgipcio
        )
        campo.add(revivido)
        recalcularEfeitosContinuos()
        return revivido
    }

    private fun podeSerRevividoPorRenascimento(carta: CartaYugioh, doCemiterioDoJogador: Boolean): Boolean {
        if (carta.tipo != TipoCartaYugioh.MONSTRO) return false
        if (carta.codigoEfeito == "DRAGAO_RA") return false // "Cannot be Special Summoned"
        if (carta.codigoEfeito == "LAVA_GOLEM") return false // "Must first be Special Summoned..."
        if (carta.ehFusao) {
            val invocados = if (doCemiterioDoJogador) idsExtraDeckInvocadosCorretamenteJogador else idsExtraDeckInvocadosCorretamenteOponente
            if (carta.id !in invocados) return false
        }
        return true
    }

    /**
     * Espadas da Luz Reveladora (regra oficial):
     * - Ocupa 1 Zona de Magia/Armadilha por 3 turnos do oponente
     * - Vira face para cima TODOS os monstros ocultos do oponente
     */
    fun aplicarEspadasDaLuz(doJogador: Boolean, cartaEspadas: CartaYugioh = CatalogoYugiohLuna.buscarCartaPorId(25)): List<String> {
        val zonas = if (doJogador) zonasMagiaArmadilhaJogador else zonasMagiaArmadilhaOponente
        if (zonas.size < MAX_ZONAS_MAGIA_ARMADILHA) {
            zonas.add(
                CartaBackrowEmCampoYugioh(
                    carta = cartaEspadas,
                    oculta = false,
                    turnoColocada = turnoNumero,
                    turnosRestantes = 3
                )
            )
        }
        val monstrosAlvo = if (doJogador) monstrosOponente else monstrosJogador
        val revelados = mutableListOf<String>()
        monstrosAlvo.forEach {
            if (it.oculto) {
                it.oculto = false
                revelados.add(it.cartaBase.nome)
            }
        }
        recalcularEfeitosContinuos()
        return revelados
    }

    /**
     * Ativação unificada de todas as Cartas de Magia seguindo as regras oficiais.
     */
    fun ativarMagia(paraJogador: Boolean, indiceMao: Int, indiceAlvo: Int = 0): ResultadoAcaoYugioh {
        if (dueloEncerrado) return ResultadoAcaoYugioh(false, "O duelo já foi encerrado.")
        if (paraJogador != vezDoJogador) return ResultadoAcaoYugioh(false, "Aguarde o seu turno.")
        if (faseAtual != FaseTurnoYugioh.FASE_PRINCIPAL) {
            return ResultadoAcaoYugioh(false, "Regra oficial: Cartas de Magia só podem ser ativadas na Fase Principal.")
        }

        val mao = if (paraJogador) maoJogador else maoOponente
        val campoProprio = if (paraJogador) monstrosJogador else monstrosOponente
        val campoRival = if (paraJogador) monstrosOponente else monstrosJogador
        val zonasProprias = if (paraJogador) zonasMagiaArmadilhaJogador else zonasMagiaArmadilhaOponente
        val cemiterioProprio = if (paraJogador) cemiterioJogador else cemiterioOponente
        val nomeRival = if (paraJogador) nomeOponente else nomeJogador

        if (indiceMao !in mao.indices) return ResultadoAcaoYugioh(false, "Carta inválida na mão.")
        val carta = mao[indiceMao]
        if (carta.tipo != TipoCartaYugioh.MAGIA) return ResultadoAcaoYugioh(false, "${carta.nome} não é uma Carta de Magia.")

        if (carta.codigoEfeito == "MAGIA_POLIMERIZACAO") {
            val fusoes = obterFusoesPossiveis(paraJogador)
            if (fusoes.isEmpty()) {
                return ResultadoAcaoYugioh(false, "Polimerização não pode ser ativada pois faltam os monstros materiais exatos ou a Fusão no Deck Adicional.")
            }
            return executarFusao(paraJogador, fusoes.first(), emAtaque = true)
        }

        // Pré-condições antes de gastar a carta
        when (carta.codigoEfeito) {
            "MAGIA_BURACO_NEGRO" -> if (monstrosJogador.isEmpty() && monstrosOponente.isEmpty()) {
                return ResultadoAcaoYugioh(false, "Não há monstros no campo para destruir com Buraco Negro.")
            }
            "MAGIA_RAIGEKI" -> if (campoRival.isEmpty()) {
                return ResultadoAcaoYugioh(false, "$nomeRival não controla monstros para destruir com Raigeki.")
            }
            "MAGIA_RENASCIMENTO" -> {
                if (campoProprio.size >= MAX_ZONAS_MONSTRO) {
                    return ResultadoAcaoYugioh(false, "Campo cheio! Você precisa de pelo menos 1 Zona de Monstro livre para ativar Renascimento do Monstro.")
                }
                val temAlvo = cemiterioJogador.any { podeSerRevividoPorRenascimento(it, true) } ||
                    cemiterioOponente.any { podeSerRevividoPorRenascimento(it, false) }
                if (!temAlvo) {
                    return ResultadoAcaoYugioh(false, "Não há monstros elegíveis nos cemitérios para reviver com Renascimento do Monstro.")
                }
            }
            "MAGIA_ESPADAS" -> if (zonasProprias.size >= MAX_ZONAS_MAGIA_ARMADILHA) {
                return ResultadoAcaoYugioh(false, "Suas $MAX_ZONAS_MAGIA_ARMADILHA Zonas de Magia e Armadilha estão ocupadas! Libere espaço para ativar Espadas da Luz Reveladora.")
            }
            "MAGIA_LIMITER_REMOVAL" -> if (campoProprio.none { !it.oculto && it.cartaBase.tipoMonstro == TipoMonstroYugioh.MAQUINA }) {
                return ResultadoAcaoYugioh(false, "Regra oficial: Limiter Removal exige pelo menos 1 monstro do tipo Máquina face para cima no seu campo.")
            }
            "MAGIA_CONTROLE_KAIBA" -> {
                val alvosValidos = campoRival.filter { !it.oculto && podeSerAlvoDeEfeito(it) }
                if (alvosValidos.isEmpty()) {
                    return ResultadoAcaoYugioh(false, "Regra oficial: Controlador de Inimigos exige 1 monstro face para cima de $nomeRival que possa ser escolhido como alvo.")
                }
            }
            "MAGIA_MUNDO_TOON" -> {
                if (zonasProprias.size >= MAX_ZONAS_MAGIA_ARMADILHA) {
                    return ResultadoAcaoYugioh(false, "Suas Zonas de Magia e Armadilha estão cheias para ativar Mundo Toon.")
                }
                val lpAtual = if (paraJogador) lpJogador else lpOponente
                if (lpAtual <= 1000) {
                    return ResultadoAcaoYugioh(false, "Regra oficial: Mundo Toon exige pagar 1000 LP para ativar e seus LP são insuficientes ($lpAtual LP).")
                }
            }
        }

        // Remove da mão; cartas contínuas e de campo ficam em campo, normais vão ao cemitério
        mao.removeAt(indiceMao)
        ajustarSelecaoMao(paraJogador)
        val ficaEmCampo = carta.subtipoBackrow == SubtipoMagiaArmadilhaYugioh.CONTINUA || carta.subtipoBackrow == SubtipoMagiaArmadilhaYugioh.CAMPO
        if (!ficaEmCampo) {
            cemiterioProprio.add(carta)
        }

        val msg = when (carta.codigoEfeito) {
            "MAGIA_BURACO_NEGRO" -> {
                aplicarBuracoNegro()
                "Magia Buraco Negro ativada! Todos os monstros de ambos os lados foram destruídos!"
            }
            "MAGIA_RAIGEKI" -> {
                val destruidos = aplicarRaigekiTodos(contraOponente = paraJogador)
                val nomes = destruidos.joinToString(", ") { it.cartaBase.nome }
                "Magia Raigeki ativada! Todos os monstros de $nomeRival foram destruídos: $nomes!"
            }
            "MAGIA_RENASCIMENTO" -> {
                val revivido = aplicarRenascimentoDoMonstro(paraJogador = paraJogador, emAtaque = true)
                if (revivido != null) {
                    val txtSlifer = verificarEfeitoSliferOponenteNaInvocacao(revivido, paraJogador)
                    val avisoDeus = if (revivido.destruirNaEndPhase) " Por ser um Deus Egípcio Invocado Especialmente, ele irá ao cemitério na Fase Final." else ""
                    "Renascimento do Monstro ativado! ${revivido.cartaBase.nome} foi Invocado Especialmente em Ataque (${revivido.atkAtual} ATK)!$avisoDeus$txtSlifer"
                } else {
                    "Renascimento do Monstro não encontrou alvos elegíveis."
                }
            }
            "MAGIA_POTE" -> {
                val c1 = comprarCarta(paraJogador)
                val c2 = if (!dueloEncerrado) comprarCarta(paraJogador) else null
                if (paraJogador) {
                    val nomes = listOfNotNull(c1?.nome, c2?.nome).joinToString(" e ")
                    "Pote da Ganância ativado! Você comprou 2 cartas: $nomes."
                } else {
                    "$nomeOponente ativou Pote da Ganância e comprou 2 cartas!"
                }
            }
            "MAGIA_ESPADAS" -> {
                val revelados = aplicarEspadasDaLuz(doJogador = paraJogador, cartaEspadas = carta)
                val revTxt = if (revelados.isNotEmpty()) " Monstro(s) oculto(s) revelado(s): ${revelados.joinToString(", ")}!" else ""
                "Espadas da Luz Reveladora ativadas!$revTxt $nomeRival não poderá atacar por 3 turnos!"
            }
            "MAGIA_HINOTAMA" -> {
                if (paraJogador) {
                    lpOponente = (lpOponente - 500).coerceAtLeast(0)
                    "Hinotama ativada! Causou 500 de dano direto a $nomeOponente (LP: $lpOponente)."
                } else {
                    lpJogador = (lpJogador - 500).coerceAtLeast(0)
                    "$nomeOponente ativou Hinotama causando 500 de dano direto a você (Seus LP: $lpJogador)."
                }
            }
            "MAGIA_CURA" -> {
                if (paraJogador) {
                    lpJogador += 1000
                    "Poção Suprema ativada! Você recuperou 1000 Pontos de Vida (Seus LP: $lpJogador)."
                } else {
                    lpOponente += 1000
                    "$nomeOponente ativou Poção Suprema e recuperou 1000 Pontos de Vida (LP: $lpOponente)."
                }
            }
            "MAGIA_LIMITER_REMOVAL" -> {
                val maquinas = campoProprio.filter { !it.oculto && it.cartaBase.tipoMonstro == TipoMonstroYugioh.MAQUINA }
                maquinas.forEach {
                    it.bonusTemporarioAtkFimTurno += it.atkAtual
                    it.destruirNaEndPhase = true
                }
                recalcularEfeitosContinuos()
                val nomes = maquinas.joinToString(", ") { "${it.cartaBase.nome} (${it.atkAtual} ATK)" }
                "Limiter Removal ativado! O Ataque de todas as suas Máquinas foi dobrado até a Fase Final: $nomes. Elas serão destruídas ao final do turno!"
            }
            "MAGIA_CONTROLE_KAIBA" -> {
                val alvosValidos = campoRival.filter { !it.oculto && podeSerAlvoDeEfeito(it) }
                val alvo = alvosValidos.getOrNull(indiceAlvo.coerceIn(0, alvosValidos.lastIndex)) ?: alvosValidos.first()
                alvo.emAtaque = !alvo.emAtaque
                val novaPos = if (alvo.emAtaque) "Posição de Ataque (${alvo.atkAtual} ATK)" else "Posição de Defesa face para cima (${alvo.defAtual} DEF)"
                "Controlador de Inimigos ativado! ${alvo.cartaBase.nome} de $nomeRival mudou para $novaPos!"
            }
            "MAGIA_MUNDO_TOON" -> {
                if (paraJogador) lpJogador -= 1000 else lpOponente -= 1000
                zonasProprias.add(CartaBackrowEmCampoYugioh(carta = carta, oculta = false, turnoColocada = turnoNumero))
                val lpRest = if (paraJogador) lpJogador else lpOponente
                "Mundo Toon ativado pagando 1000 LP (LP restantes: $lpRest)! Seus monstros Toon agora podem atacar diretamente se o oponente não controlar monstros Toon!"
            }
            "MAGIA_PESADELO_MARIK" -> {
                if (paraJogador) {
                    lpOponente = (lpOponente - 800).coerceAtLeast(0)
                    "Pesadelo de Marik ativado! Causou 800 de dano direto a $nomeOponente (LP: $lpOponente)."
                } else {
                    lpJogador = (lpJogador - 800).coerceAtLeast(0)
                    "$nomeOponente ativou Pesadelo de Marik causando 800 de dano direto a você (Seus LP: $lpJogador)."
                }
            }
            "MAGIA_SKYSCRAPER" -> {
                if (paraJogador) {
                    magiaCampoJogador?.let { cemiterioJogador.add(it) }
                    magiaCampoJogador = carta
                } else {
                    magiaCampoOponente?.let { cemiterioOponente.add(it) }
                    magiaCampoOponente = carta
                }
                "Magia de Campo Arranha-Céu ativada! Quando um Herói Elemental atacar um monstro com ATK maior, ganhará 1000 de ATK durante o cálculo de dano!"
            }
            else -> "Magia ${carta.nome} ativada!"
        }

        recalcularEfeitosContinuos()
        verificarFimDeDuelo()
        return ResultadoAcaoYugioh(true, msg, somPositivo = true)
    }

    /**
     * Efeitos de Ignição oficiais (Fase Principal, monstro face para cima, 1x por turno).
     */
    fun usarEfeitoMagoDoTempo(paraJogador: Boolean, resultadoMoeda: Boolean? = null): ResultadoAcaoYugioh {
        if (dueloEncerrado) return ResultadoAcaoYugioh(false, "O duelo já foi encerrado.")
        if (paraJogador != vezDoJogador) return ResultadoAcaoYugioh(false, "Aguarde o seu turno.")
        if (faseAtual != FaseTurnoYugioh.FASE_PRINCIPAL) {
            return ResultadoAcaoYugioh(false, "Regra oficial: o efeito do Mago do Tempo só pode ser ativado na Fase Principal.")
        }
        val campoProprio = if (paraJogador) monstrosJogador else monstrosOponente
        val campoRival = if (paraJogador) monstrosOponente else monstrosJogador
        val mago = campoProprio.firstOrNull { !it.oculto && it.cartaBase.codigoEfeito == "MAGO_TEMPO" }
            ?: return ResultadoAcaoYugioh(false, "Regra oficial: Mago do Tempo precisa estar face para cima no campo para ativar seu efeito.")
        if (mago.usouEfeitoNesteTurno) {
            return ResultadoAcaoYugioh(false, "O efeito do Mago do Tempo só pode ser usado uma vez por turno.")
        }
        mago.usouEfeitoNesteTurno = true

        val acertou = resultadoMoeda ?: Random.nextBoolean()
        if (acertou) {
            val destruidos = campoRival.toList()
            destruidos.forEach { destruirMonstro(it, doJogador = !paraJogador) }
            val nomes = destruidos.joinToString(", ") { it.cartaBase.nome }
            val msg = if (destruidos.isNotEmpty()) {
                "Sucesso na moeda do Mago do Tempo! Todos os monstros do oponente foram destruídos: $nomes!"
            } else {
                "Sucesso na moeda do Mago do Tempo, mas o oponente não tinha monstros em campo."
            }
            return ResultadoAcaoYugioh(true, msg, somAplausos = true, somPositivo = true)
        } else {
            val proprios = campoProprio.toList()
            // Regra oficial: metade da soma do ATK dos monstros destruídos que estavam FACE PARA CIMA
            val danoTotal = proprios.filter { !it.oculto }.sumOf { it.atkAtual } / 2
            proprios.forEach { destruirMonstro(it, doJogador = paraJogador) }
            if (paraJogador) {
                lpJogador = (lpJogador - danoTotal).coerceAtLeast(0)
            } else {
                lpOponente = (lpOponente - danoTotal).coerceAtLeast(0)
            }
            verificarFimDeDuelo()
            val lpRest = if (paraJogador) lpJogador else lpOponente
            return ResultadoAcaoYugioh(
                sucesso = true,
                mensagem = "A moeda do Mago do Tempo falhou! Todos os seus monstros foram destruídos e causaram $danoTotal de dano (LP restantes: $lpRest).",
                somNegativo = true
            )
        }
    }

    fun usarEfeitoDragaoRevolver(
        paraJogador: Boolean,
        indiceAlvo: Int = 0,
        resultadosMoedas: List<Boolean>? = null
    ): ResultadoAcaoYugioh {
        if (dueloEncerrado) return ResultadoAcaoYugioh(false, "O duelo já foi encerrado.")
        if (paraJogador != vezDoJogador) return ResultadoAcaoYugioh(false, "Aguarde o seu turno.")
        if (faseAtual != FaseTurnoYugioh.FASE_PRINCIPAL) {
            return ResultadoAcaoYugioh(false, "O efeito do Dragão Revólver só pode ser ativado na Fase Principal.")
        }
        val campoProprio = if (paraJogador) monstrosJogador else monstrosOponente
        val campoRival = if (paraJogador) monstrosOponente else monstrosJogador
        val revolver = campoProprio.firstOrNull { !it.oculto && it.cartaBase.codigoEfeito == "REVOLVER_DRAGON" }
            ?: return ResultadoAcaoYugioh(false, "Dragão Revólver precisa estar face para cima no campo.")
        if (revolver.usouEfeitoNesteTurno) {
            return ResultadoAcaoYugioh(false, "O efeito do Dragão Revólver só pode ser usado uma vez por turno.")
        }
        val alvos = campoRival.filter { podeSerAlvoDeEfeito(it) }
        if (alvos.isEmpty()) {
            return ResultadoAcaoYugioh(false, "Não há monstros elegíveis do oponente para mirar com o Dragão Revólver.")
        }
        revolver.usouEfeitoNesteTurno = true
        val alvo = alvos.getOrNull(indiceAlvo.coerceIn(0, alvos.lastIndex)) ?: alvos.first()
        val moedas = resultadosMoedas ?: List(3) { Random.nextBoolean() }
        val caras = moedas.count { it }
        return if (caras >= 2) {
            destruirMonstro(alvo, doJogador = !paraJogador)
            ResultadoAcaoYugioh(true, "Dragão Revólver acertou $caras de 3 moedas e destruiu ${alvo.cartaBase.nome}!", somPositivo = true)
        } else {
            ResultadoAcaoYugioh(true, "Dragão Revólver tirou apenas $caras cara(s) em 3 moedas e o disparo falhou.")
        }
    }

    fun usarEfeitoObelisco(paraJogador: Boolean): ResultadoAcaoYugioh {
        if (dueloEncerrado) return ResultadoAcaoYugioh(false, "O duelo já foi encerrado.")
        if (paraJogador != vezDoJogador) return ResultadoAcaoYugioh(false, "Aguarde o seu turno.")
        if (faseAtual != FaseTurnoYugioh.FASE_PRINCIPAL) {
            return ResultadoAcaoYugioh(false, "O efeito de Obelisco só pode ser ativado na Fase Principal.")
        }
        val campoProprio = if (paraJogador) monstrosJogador else monstrosOponente
        val campoRival = if (paraJogador) monstrosOponente else monstrosJogador
        val obelisco = campoProprio.firstOrNull { !it.oculto && it.cartaBase.codigoEfeito == "DEUS_OBELISCO" }
            ?: return ResultadoAcaoYugioh(false, "Obelisco não está face para cima no campo.")
        if (obelisco.usouEfeitoNesteTurno) {
            return ResultadoAcaoYugioh(false, "Obelisco já usou sua habilidade neste turno.")
        }
        val outros = campoProprio.filter { it !== obelisco }
        if (outros.size < 2) {
            return ResultadoAcaoYugioh(false, "Regra oficial: Obelisco exige tributar 2 outros monstros seus para destruir todos os monstros do oponente.")
        }
        if (campoRival.isEmpty()) {
            return ResultadoAcaoYugioh(false, "O oponente não tem monstros para destruir.")
        }
        val sacrificios = outros.take(2)
        sacrificios.forEach { destruirMonstro(it, doJogador = paraJogador) }
        val destruidos = campoRival.toList()
        destruidos.forEach { destruirMonstro(it, doJogador = !paraJogador) }
        obelisco.usouEfeitoNesteTurno = true
        obelisco.bloqueadoAtacarNesteTurno = true
        return ResultadoAcaoYugioh(
            true,
            "Fúria de Obelisco! Tributou ${sacrificios.joinToString(" e ") { it.cartaBase.nome }} e destruiu todos os monstros do oponente! Obelisco não poderá atacar neste turno.",
            somAplausos = true
        )
    }

    fun usarEfeitoRaDestruir(paraJogador: Boolean, indiceAlvo: Int = 0): ResultadoAcaoYugioh {
        if (dueloEncerrado) return ResultadoAcaoYugioh(false, "O duelo já foi encerrado.")
        if (paraJogador != vezDoJogador) return ResultadoAcaoYugioh(false, "Aguarde o seu turno.")
        if (faseAtual != FaseTurnoYugioh.FASE_PRINCIPAL) {
            return ResultadoAcaoYugioh(false, "O efeito de destruição de Rá só pode ser ativado na Fase Principal.")
        }
        val campoProprio = if (paraJogador) monstrosJogador else monstrosOponente
        val campoRival = if (paraJogador) monstrosOponente else monstrosJogador
        val ra = campoProprio.firstOrNull { !it.oculto && it.cartaBase.codigoEfeito == "DRAGAO_RA" }
            ?: return ResultadoAcaoYugioh(false, "O Dragão Alado de Rá não está face para cima no campo.")
        val lpAtual = if (paraJogador) lpJogador else lpOponente
        if (lpAtual <= 1000) {
            return ResultadoAcaoYugioh(false, "É necessário ter mais de 1000 LP para pagar o custo do efeito de Rá.")
        }
        val alvos = campoRival.filter { podeSerAlvoDeEfeito(it) }
        if (alvos.isEmpty()) {
            return ResultadoAcaoYugioh(false, "Não há monstros elegíveis do oponente para destruir com Rá.")
        }
        if (paraJogador) lpJogador -= 1000 else lpOponente -= 1000
        val alvo = alvos.getOrNull(indiceAlvo.coerceIn(0, alvos.lastIndex)) ?: alvos.first()
        destruirMonstro(alvo, doJogador = !paraJogador)
        return ResultadoAcaoYugioh(
            true,
            "Chama Fênix de Rá! Pagou 1000 LP e destruiu ${alvo.cartaBase.nome}!",
            somPositivo = true
        )
    }

    /**
     * Combate unificado seguindo todas as regras oficiais da Konami:
     * - Sem ataque no Turno 1
     * - Entra automaticamente na Fase de Batalha
     * - Armadilhas apenas se baixadas em turno anterior e sem Jinzo
     * - Parede de Espelhos (Contínua, 1/2 ATK só no combate), Máscara da Fraqueza (-700 até End Phase)
     * - Arranha-Céu (+1000 ATK para Herói Elemental apenas no cálculo de dano contra ATK maior)
     * - Ataque direto de monstros Toon com Mundo Toon ativo
     * - Kuriboh descartado da mão anula todo o dano de batalha
     * - Escolha de alvo específico
     */
    fun resolverAtaqueJogador(
        mJog: MonstroEmCampoYugioh,
        alvo: MonstroEmCampoYugioh? = null,
        ataqueDiretoToon: Boolean = false
    ): ResultadoAtaqueYugioh {
        return resolverAtaqueUnificado(atacanteEhJogador = true, atacante = mJog, alvoEspecifico = alvo, ataqueDiretoToon = ataqueDiretoToon)
    }

    fun resolverAtaqueOponente(
        mIa: MonstroEmCampoYugioh,
        alvo: MonstroEmCampoYugioh? = null,
        ataqueDiretoToon: Boolean = false
    ): ResultadoAtaqueYugioh {
        return resolverAtaqueUnificado(atacanteEhJogador = false, atacante = mIa, alvoEspecifico = alvo, ataqueDiretoToon = ataqueDiretoToon)
    }

    private fun resolverAtaqueUnificado(
        atacanteEhJogador: Boolean,
        atacante: MonstroEmCampoYugioh,
        alvoEspecifico: MonstroEmCampoYugioh?,
        ataqueDiretoToon: Boolean
    ): ResultadoAtaqueYugioh {
        val campoAtacante = if (atacanteEhJogador) monstrosJogador else monstrosOponente
        val campoDefensor = if (atacanteEhJogador) monstrosOponente else monstrosJogador
        val zonasDefensor = if (atacanteEhJogador) zonasMagiaArmadilhaOponente else zonasMagiaArmadilhaJogador
        val cemiterioDefensor = if (atacanteEhJogador) cemiterioOponente else cemiterioJogador
        val maoDefensor = if (atacanteEhJogador) maoOponente else maoJogador
        val nomeDefensor = if (atacanteEhJogador) nomeOponente else nomeJogador

        if (!campoAtacante.contains(atacante)) {
            return ResultadoAtaqueYugioh(false, "Monstro atacante não está mais no campo.")
        }
        if (!atacante.emAtaque) {
            return ResultadoAtaqueYugioh(false, "${atacante.cartaBase.nome} está em Posição de Defesa. Mude para Ataque antes de atacar.")
        }
        if (atacante.bloqueadoAtacarNesteTurno) {
            return ResultadoAtaqueYugioh(false, "${atacante.cartaBase.nome} não pode atacar neste turno devido ao seu efeito.")
        }
        if (obterTurnosEspadasAtivas(doJogador = !atacanteEhJogador) > 0) {
            return ResultadoAtaqueYugioh(false, "Ataque bloqueado pelas Espadas da Luz Reveladora!")
        }
        if (turnoNumero == 1) {
            return ResultadoAtaqueYugioh(false, "Regra oficial de Yu-Gi-Oh!: Não é permitido atacar no Turno 1 do duelo! Encerre seu turno.")
        }
        if (atacante.jaAtacouNesteTurno) {
            return ResultadoAtaqueYugioh(false, "${atacante.cartaBase.nome} já atacou neste turno.")
        }

        faseAtual = FaseTurnoYugioh.FASE_BATALHA
        atacante.jaAtacouNesteTurno = true
        val prefixos = mutableListOf<String>()

        // Efeito de Diabound Kernel ao declarar ataque (+600 ATK)
        if (!atacante.oculto && atacante.cartaBase.codigoEfeito == "DIABOUND") {
            atacante.modificadorPermanenteAtk += 600
            recalcularEfeitosContinuos()
            prefixos.add("Efeito de Diabound Kernel: ganhou 600 de Ataque ao atacar (${atacante.atkAtual} ATK)!")
        }

        // Verifica Armadilhas de resposta a ataque do defensor (respeitando Jinzo e turnoColocada < turnoNumero)
        val temJinzo = temJinzoEmCampo()
        var metadePorParedeEspelhos = false
        if (temJinzo && zonasDefensor.any { it.carta.tipo == TipoCartaYugioh.ARMADILHA }) {
            prefixos.add("Efeito contínuo de Jinzo ativo: armadilhas anuladas!")
        } else if (!temJinzo) {
            // 1. Armadilhas reativas baixadas em turno anterior
            val armAtivavel = zonasDefensor.firstOrNull { z ->
                z.carta.tipo == TipoCartaYugioh.ARMADILHA &&
                    (z.turnoColocada < turnoNumero) &&
                    (
                        (z.oculta && z.carta.codigoEfeito in setOf("ARM_FORCA_ESPELHO", "ARM_CILINDRO", "ARM_VIRUS_KAIBA", "ARM_MASCARA_FRAQUEZA", "ARM_PAREDE")) ||
                            (!z.oculta && z.carta.codigoEfeito == "ARM_PAREDE")
                        )
            }
            if (armAtivavel != null) {
                when (armAtivavel.carta.codigoEfeito) {
                    "ARM_FORCA_ESPELHO" -> {
                        zonasDefensor.remove(armAtivavel)
                        cemiterioDefensor.add(armAtivavel.carta)
                        val atacantesEmAtaque = campoAtacante.filter { it.emAtaque }.toList()
                        atacantesEmAtaque.forEach { destruirMonstro(it, doJogador = atacanteEhJogador) }
                        val nomes = atacantesEmAtaque.joinToString(", ") { it.cartaBase.nome }
                        return ResultadoAtaqueYugioh(
                            sucesso = true,
                            mensagem = "$nomeDefensor ativou Força Espelho! Todos os monstros em Ataque foram destruídos: $nomes!",
                            somPositivo = !atacanteEhJogador,
                            somNegativo = atacanteEhJogador
                        )
                    }
                    "ARM_CILINDRO" -> {
                        if (podeSerAlvoDeEfeito(atacante)) {
                            zonasDefensor.remove(armAtivavel)
                            cemiterioDefensor.add(armAtivavel.carta)
                            val dano = atacante.atkAtual
                            aplicarDanoLp(paraJogador = atacanteEhJogador, dano = dano)
                            verificarFimDeDuelo()
                            return ResultadoAtaqueYugioh(
                                sucesso = true,
                                mensagem = "$nomeDefensor ativou Cilindro Mágico! O ataque de ${atacante.cartaBase.nome} foi anulado e causou $dano de dano de volta!",
                                somPositivo = !atacanteEhJogador,
                                somNegativo = atacanteEhJogador
                            )
                        }
                    }
                    "ARM_VIRUS_KAIBA" -> {
                        if (atacante.atkAtual >= 1500) {
                            zonasDefensor.remove(armAtivavel)
                            cemiterioDefensor.add(armAtivavel.carta)
                            val destruidos = campoAtacante.filter { !it.oculto && it.atkAtual >= 1500 }.toList()
                            destruidos.forEach { destruirMonstro(it, doJogador = atacanteEhJogador) }
                            val nomes = destruidos.joinToString(", ") { it.cartaBase.nome }
                            return ResultadoAtaqueYugioh(
                                sucesso = true,
                                mensagem = "$nomeDefensor ativou Vírus Esmagador de Cartas! Todos os monstros com 1500 ou mais de ATK foram destruídos: $nomes!",
                                somPositivo = !atacanteEhJogador,
                                somNegativo = atacanteEhJogador
                            )
                        }
                    }
                    "ARM_MASCARA_FRAQUEZA" -> {
                        zonasDefensor.remove(armAtivavel)
                        cemiterioDefensor.add(armAtivavel.carta)
                        atacante.bonusTemporarioAtkFimTurno -= 700
                        recalcularEfeitosContinuos()
                        prefixos.add("$nomeDefensor ativou Máscara da Fraqueza! ${atacante.cartaBase.nome} perdeu 700 ATK até o final do turno (${atacante.atkAtual} ATK)!")
                    }
                    "ARM_PAREDE" -> {
                        armAtivavel.oculta = false
                        metadePorParedeEspelhos = true
                        prefixos.add("Parede de Espelhos de $nomeDefensor cortou o ATK de ${atacante.cartaBase.nome} pela metade durante o cálculo de dano!")
                    }
                }
            }
        }

        // Verifica se é ataque direto (campo rival vazio OU Toon com Mundo Toon e rival sem Toon face para cima)
        val podeAtaqueDiretoToon = ataqueDiretoToon &&
            atacante.cartaBase.ehToon &&
            temMundoToonAtivo(doJogador = atacanteEhJogador) &&
            campoDefensor.none { !it.oculto && it.cartaBase.ehToon }

        val defensor: MonstroEmCampoYugioh? = if (podeAtaqueDiretoToon) {
            null
        } else if (alvoEspecifico != null && campoDefensor.contains(alvoEspecifico)) {
            alvoEspecifico
        } else {
            campoDefensor.firstOrNull()
        }

        // ATK efetivo apenas durante o cálculo de dano (Parede de Espelhos e Arranha-Céu)
        var atkCalculo = atacante.atkAtual
        if (metadePorParedeEspelhos) {
            atkCalculo /= 2
        }

        val campoMagiaAtacante = if (atacanteEhJogador) magiaCampoJogador else magiaCampoOponente
        if (defensor != null &&
            atacante.cartaBase.ehHeroiElemental &&
            campoMagiaAtacante?.codigoEfeito == "MAGIA_SKYSCRAPER" &&
            defensor.emAtaque &&
            atkCalculo < defensor.atkAtual
        ) {
            atkCalculo += 1000
            prefixos.add("Arranha-Céu ativado! ${atacante.cartaBase.nome} ganhou 1000 de ATK durante o cálculo de dano ($atkCalculo ATK)!")
        }

        val prefixoTxt = if (prefixos.isNotEmpty()) prefixos.joinToString(" ") + " " else ""

        // Função auxiliar para checar Kuriboh na mão do defensor (anula dano de batalha)
        fun aplicarDanoBatalhaNoDefensor(danoBruto: Int): Pair<Int, String> {
            if (danoBruto <= 0) return 0 to ""
            val kuriboh = maoDefensor.firstOrNull { it.codigoEfeito == "KURIBOH" }
            if (kuriboh != null) {
                maoDefensor.remove(kuriboh)
                cemiterioDefensor.add(kuriboh)
                ajustarSelecaoMao(!atacanteEhJogador)
                recalcularEfeitosContinuos()
                return 0 to " Efeito rápido de Kuriboh! $nomeDefensor descartou Kuriboh da mão e anulou todos os $danoBruto pontos de dano de batalha!"
            }
            aplicarDanoLp(paraJogador = !atacanteEhJogador, dano = danoBruto)
            return danoBruto to ""
        }

        if (defensor == null) {
            val (danoFinal, txtKuriboh) = aplicarDanoBatalhaNoDefensor(atkCalculo)
            verificarFimDeDuelo()
            val lpDef = if (atacanteEhJogador) lpOponente else lpJogador
            val tipoAtk = if (podeAtaqueDiretoToon) "Ataque Direto Toon" else "Ataque Direto"
            return ResultadoAtaqueYugioh(
                sucesso = true,
                mensagem = "${prefixoTxt}$tipoAtk! ${atacante.cartaBase.nome} atacou $nomeDefensor diretamente causando $danoFinal de dano!$txtKuriboh LP de $nomeDefensor: $lpDef.",
                somPositivo = atacanteEhJogador && danoFinal > 0,
                somNegativo = !atacanteEhJogador && danoFinal > 0
            )
        }

        // Revela monstro oculto antes do cálculo de dano
        val foiRevelado = defensor.oculto
        if (foiRevelado) {
            defensor.oculto = false
            recalcularEfeitosContinuos()
        }

        val resultado = if (defensor.emAtaque) {
            when {
                atkCalculo > defensor.atkAtual -> {
                    val dif = atkCalculo - defensor.atkAtual
                    val (danoFinal, txtKuriboh) = aplicarDanoBatalhaNoDefensor(dif)
                    destruirMonstro(defensor, doJogador = !atacanteEhJogador)
                    // Efeito de Necrofear das Trevas quando destruída em batalha
                    val txtNecro = if (defensor.cartaBase.codigoEfeito == "NECROFEAR" && campoAtacante.contains(atacante)) {
                        atacante.modificadorPermanenteAtk -= 600
                        recalcularEfeitosContinuos()
                        " Maldição de Necrofear: ${atacante.cartaBase.nome} perdeu 600 ATK (${atacante.atkAtual} ATK)!"
                    } else ""
                    val lpDef = if (atacanteEhJogador) lpOponente else lpJogador
                    ResultadoAtaqueYugioh(
                        sucesso = true,
                        mensagem = "$prefixoTxt${atacante.cartaBase.nome} ($atkCalculo ATK) destruiu ${defensor.cartaBase.nome} (${defensor.atkAtual} ATK) causando $danoFinal de dano!$txtKuriboh$txtNecro LP de $nomeDefensor: $lpDef.",
                        somPositivo = atacanteEhJogador,
                        somNegativo = !atacanteEhJogador
                    )
                }
                atkCalculo < defensor.atkAtual -> {
                    val dif = defensor.atkAtual - atkCalculo
                    aplicarDanoLp(paraJogador = atacanteEhJogador, dano = dif)
                    destruirMonstro(atacante, doJogador = atacanteEhJogador)
                    val lpAtk = if (atacanteEhJogador) lpJogador else lpOponente
                    ResultadoAtaqueYugioh(
                        sucesso = true,
                        mensagem = "$prefixoTxt${atacante.cartaBase.nome} ($atkCalculo ATK) foi superado por ${defensor.cartaBase.nome} (${defensor.atkAtual} ATK), foi destruído e causou $dif de dano de recuo! LP: $lpAtk.",
                        somPositivo = !atacanteEhJogador,
                        somNegativo = atacanteEhJogador
                    )
                }
                else -> {
                    destruirMonstro(atacante, doJogador = atacanteEhJogador)
                    destruirMonstro(defensor, doJogador = !atacanteEhJogador)
                    ResultadoAtaqueYugioh(
                        sucesso = true,
                        mensagem = "${prefixoTxt}Empate em Ataque ($atkCalculo ATK)! ${atacante.cartaBase.nome} e ${defensor.cartaBase.nome} foram destruídos mutuamente!"
                    )
                }
            }
        } else {
            val revTxt = if (foiRevelado) "Monstro oculto revelado: ${defensor.cartaBase.nome} (${defensor.defAtual} DEF). " else ""
            when {
                atkCalculo > defensor.defAtual -> {
                    destruirMonstro(defensor, doJogador = !atacanteEhJogador)
                    ResultadoAtaqueYugioh(
                        sucesso = true,
                        mensagem = "$prefixoTxt$revTxt${atacante.cartaBase.nome} ($atkCalculo ATK) destruiu ${defensor.cartaBase.nome} em Defesa (${defensor.defAtual} DEF), sem dano aos LP!",
                        somPositivo = atacanteEhJogador,
                        somNegativo = !atacanteEhJogador
                    )
                }
                atkCalculo < defensor.defAtual -> {
                    val dif = defensor.defAtual - atkCalculo
                    aplicarDanoLp(paraJogador = atacanteEhJogador, dano = dif)
                    val lpAtk = if (atacanteEhJogador) lpJogador else lpOponente
                    ResultadoAtaqueYugioh(
                        sucesso = true,
                        mensagem = "$prefixoTxt$revTxt${defensor.cartaBase.nome} (${defensor.defAtual} DEF) resistiu a ${atacante.cartaBase.nome} ($atkCalculo ATK)! Dano de recuo: $dif (LP: $lpAtk).",
                        somPositivo = !atacanteEhJogador,
                        somNegativo = atacanteEhJogador
                    )
                }
                else -> {
                    ResultadoAtaqueYugioh(
                        sucesso = true,
                        mensagem = "$prefixoTxt${revTxt}Ataque igual à Defesa (${defensor.defAtual} pontos)! Nenhum monstro foi destruído."
                    )
                }
            }
        }

        verificarFimDeDuelo()
        return resultado
    }

    private fun aplicarDanoLp(paraJogador: Boolean, dano: Int) {
        if (dano <= 0) return
        if (paraJogador) {
            lpJogador = (lpJogador - dano).coerceAtLeast(0)
        } else {
            lpOponente = (lpOponente - dano).coerceAtLeast(0)
        }
    }

    /**
     * Retorna as receitas de Fusão executáveis no momento:
     * exige Polimerização na mão, a Fusão no Deck Adicional, os materiais exatos
     * e ao menos 1 zona de monstro livre após o envio dos materiais.
     */
    fun obterFusoesPossiveis(paraJogador: Boolean): List<ReceitaFusaoYugioh> {
        val mao = if (paraJogador) maoJogador else maoOponente
        val campo = if (paraJogador) monstrosJogador else monstrosOponente
        val extra = if (paraJogador) extraDeckJogador else extraDeckOponente

        if (mao.none { it.codigoEfeito == "MAGIA_POLIMERIZACAO" }) return emptyList()

        val idsMao = mao.map { it.id }
        val idsCampo = campo.map { it.cartaBase.id }
        val resultado = mutableListOf<ReceitaFusaoYugioh>()

        for (rec in CatalogoFusoesYugioh.receitas) {
            if (extra.none { it.id == rec.idMonstroFusao }) continue
            val copiaCampo = idsCampo.toMutableList()
            val copiaMao = idsMao.toMutableList()
            var usadosDoCampo = 0
            var compativel = true
            for (idMat in rec.idsMateriaisExigidos) {
                if (copiaCampo.remove(idMat)) {
                    usadosDoCampo++
                } else if (!copiaMao.remove(idMat)) {
                    compativel = false
                    break
                }
            }
            // Regra de campo cheio: após remover os materiais do campo, precisa sobrar pelo menos 1 zona livre
            val monstrosAposMateriais = campo.size - usadosDoCampo
            if (compativel && monstrosAposMateriais < MAX_ZONAS_MONSTRO) {
                resultado.add(rec)
            }
        }
        return resultado
    }

    fun obterFusoesPossiveisJogador(): List<ReceitaFusaoYugioh> = obterFusoesPossiveis(paraJogador = true)

    /**
     * Invocação-Fusão oficial:
     * - Consome Polimerização + materiais exatos da mão/campo
     * - Retira a Fusão do Deck Adicional (Extra Deck)
     * - Entra SEMPRE face para cima (Ataque ou Defesa face para cima)
     * - Não consome a Invocação Normal do turno
     */
    fun executarFusao(
        paraJogador: Boolean,
        receita: ReceitaFusaoYugioh,
        emAtaque: Boolean
    ): ResultadoAcaoYugioh {
        if (dueloEncerrado) return ResultadoAcaoYugioh(false, "O duelo já foi encerrado.")
        if (paraJogador != vezDoJogador) return ResultadoAcaoYugioh(false, "Aguarde o seu turno.")
        if (faseAtual != FaseTurnoYugioh.FASE_PRINCIPAL) {
            return ResultadoAcaoYugioh(false, "Regra oficial: Invocação-Fusão só pode ser feita na Fase Principal.")
        }

        val disponiveis = obterFusoesPossiveis(paraJogador)
        if (disponiveis.none { it.idMonstroFusao == receita.idMonstroFusao }) {
            return ResultadoAcaoYugioh(false, "Não há materiais suficientes, Polimerização ou espaço no campo para fundir ${receita.nomeFusao}.")
        }

        val mao = if (paraJogador) maoJogador else maoOponente
        val campo = if (paraJogador) monstrosJogador else monstrosOponente
        val cemiterio = if (paraJogador) cemiterioJogador else cemiterioOponente
        val extra = if (paraJogador) extraDeckJogador else extraDeckOponente
        val invocadosCorretamente = if (paraJogador) idsExtraDeckInvocadosCorretamenteJogador else idsExtraDeckInvocadosCorretamenteOponente

        val poli = mao.first { it.codigoEfeito == "MAGIA_POLIMERIZACAO" }
        mao.remove(poli)
        cemiterio.add(poli)

        val nomesMateriais = mutableListOf<String>()
        for (idMat in receita.idsMateriaisExigidos) {
            val emCampo = campo.firstOrNull { it.cartaBase.id == idMat }
            if (emCampo != null) {
                campo.remove(emCampo)
                cemiterio.add(emCampo.cartaBase)
                nomesMateriais.add(emCampo.cartaBase.nome)
            } else {
                val naMao = mao.first { it.id == idMat }
                mao.remove(naMao)
                cemiterio.add(naMao)
                nomesMateriais.add(naMao.nome)
            }
        }

        val cartaFusao = extra.first { it.id == receita.idMonstroFusao }
        extra.remove(cartaFusao)
        invocadosCorretamente.add(cartaFusao.id)

        val monstroFusao = MonstroEmCampoYugioh(
            cartaBase = cartaFusao,
            atkAtual = cartaFusao.atk,
            defAtual = cartaFusao.def,
            emAtaque = emAtaque,
            oculto = false, // Invocação-Especial / Fusão é SEMPRE face para cima!
            invocadoNesteTurno = true,
            mudouPosicaoNesteTurno = true,
            invocadoEspecialmente = true
        )
        campo.add(monstroFusao)
        ajustarSelecaoMao(paraJogador)
        recalcularEfeitosContinuos()
        val txtSlifer = verificarEfeitoSliferOponenteNaInvocacao(monstroFusao, paraJogador)

        val posTxt = if (emAtaque) "Ataque (${monstroFusao.atkAtual} ATK)" else "Defesa face para cima (${monstroFusao.defAtual} DEF)"
        return ResultadoAcaoYugioh(
            sucesso = true,
            mensagem = "Invocação-Fusão do Deck Adicional! Fundiu ${nomesMateriais.joinToString(" + ")} e invocou ${cartaFusao.nome} em $posTxt!$txtSlifer",
            somAplausos = true,
            somPositivo = true
        )
    }

    /**
     * Fase Final (End Phase) oficial do duelista ativo:
     * 1. Expira modificadores temporários de ATK até o final do turno
     * 2. Destrói/envia ao cemitério monstros marcados (Limiter Removal e Deuses Egípcios invocados especialmente)
     * 3. Decrementa Espadas da Luz Reveladora do oponente (3 turnos do oponente)
     * 4. Avança Tabuleiro do Destino do oponente (F-I-N-A-L simétrico)
     * 5. Aplica Limite de Mão de 6 cartas (descarta o excedente ao cemitério)
     */
    fun encerrarTurnoAtual(): ResultadoAcaoYugioh {
        if (dueloEncerrado) return ResultadoAcaoYugioh(false, "O duelo já foi encerrado.")
        faseAtual = FaseTurnoYugioh.FASE_FINAL
        val eventos = mutableListOf<String>()

        // 1. Limpa bônus temporários de fim de turno de todos os monstros
        (monstrosJogador + monstrosOponente).forEach { it.bonusTemporarioAtkFimTurno = 0 }

        // 2. Monstros que devem deixar o campo na End Phase (Limiter Removal / Deuses Egípcios Invocados Especialmente)
        val campoAtivo = if (vezDoJogador) monstrosJogador else monstrosOponente
        val aDestruir = campoAtivo.filter { it.destruirNaEndPhase }.toList()
        if (aDestruir.isNotEmpty()) {
            aDestruir.forEach { destruirMonstro(it, doJogador = vezDoJogador) }
            eventos.add("Fase Final: ${aDestruir.joinToString(", ") { it.cartaBase.nome }} foi enviado ao cemitério.")
        }

        // 3. Decrementa Espadas da Luz Reveladora do oponente (conta os turnos do jogador que estava bloqueado)
        val zonasInimigas = if (vezDoJogador) zonasMagiaArmadilhaOponente else zonasMagiaArmadilhaJogador
        val cemiterioInimigo = if (vezDoJogador) cemiterioOponente else cemiterioJogador
        val espadasParaRemover = mutableListOf<CartaBackrowEmCampoYugioh>()
        zonasInimigas.filter { !it.oculta && it.carta.codigoEfeito == "MAGIA_ESPADAS" }.forEach { esp ->
            esp.turnosRestantes--
            if (esp.turnosRestantes <= 0) {
                espadasParaRemover.add(esp)
            }
        }
        espadasParaRemover.forEach {
            zonasInimigas.remove(it)
            cemiterioInimigo.add(it.carta)
            eventos.add("Espadas da Luz Reveladora completaram 3 turnos e foram destruídas.")
        }

        // 4. Tabuleiro do Destino (Destiny Board) do oponente avança 1 letra ao final do turno do adversário
        if (!temJinzoEmCampo()) {
            val donoTabuleiroEhJogador = !vezDoJogador
            val tabuleiros = zonasInimigas.filter {
                it.carta.codigoEfeito == "ARM_DESTINO_BAKURA" && it.turnoColocada < turnoNumero
            }
            for (tab in tabuleiros) {
                tab.oculta = false
                tab.contadorProgresso++
                val letras = CartaBackrowEmCampoYugioh.letrasDestino(tab.contadorProgresso)
                val nomeDono = if (donoTabuleiroEhJogador) nomeJogador else nomeOponente
                eventos.add("Tabuleiro do Destino de $nomeDono avançou: $letras (${tab.contadorProgresso} de 5)!")
                if (tab.contadorProgresso >= 5) {
                    dueloEncerrado = true
                    vencedorDuelo = nomeDono
                    motivoFimDuelo = "Vitória pelo Tabuleiro do Destino! $nomeDono completou as 5 letras F-I-N-A-L!"
                    return ResultadoAcaoYugioh(true, eventos.joinToString(" "))
                }
            }
        }

        // 5. Limite de mão oficial (máximo 6 cartas na End Phase)
        val maoAtiva = if (vezDoJogador) maoJogador else maoOponente
        val cemiterioAtivo = if (vezDoJogador) cemiterioJogador else cemiterioOponente
        if (maoAtiva.size > LIMITE_MAO_END_PHASE) {
            val descartadas = mutableListOf<String>()
            while (maoAtiva.size > LIMITE_MAO_END_PHASE) {
                val c = maoAtiva.removeAt(maoAtiva.lastIndex)
                cemiterioAtivo.add(c)
                descartadas.add(c.nome)
            }
            ajustarSelecaoMao(vezDoJogador)
            eventos.add("Limite oficial de 6 cartas na mão: descartadas ${descartadas.joinToString(", ")}.")
        }

        recalcularEfeitosContinuos()
        verificarFimDeDuelo()
        return ResultadoAcaoYugioh(true, eventos.joinToString(" "))
    }

    /**
     * Inicia o próximo turno individual (Incrementa turno, alterna jogador, Fase de Compra e Fase de Espera).
     */
    fun iniciarProximoTurno(pagarManutencaoParede: Boolean = false): ResultadoAcaoYugioh {
        if (dueloEncerrado) return ResultadoAcaoYugioh(false, "O duelo já foi encerrado.")

        turnoNumero++
        vezDoJogador = !vezDoJogador
        faseAtual = FaseTurnoYugioh.FASE_PRINCIPAL
        invocacaoNormalUsadaNoTurno = false
        usouLavaGolemNoTurno = false

        val campoAtivo = if (vezDoJogador) monstrosJogador else monstrosOponente
        campoAtivo.forEach {
            it.jaAtacouNesteTurno = false
            it.mudouPosicaoNesteTurno = false
            it.usouEfeitoNesteTurno = false
            it.invocadoNesteTurno = false
            it.bloqueadoAtacarNesteTurno = false
        }

        val eventos = mutableListOf<String>()

        // 1. Fase de Compra (Draw Phase)
        val comprada = comprarCarta(paraJogador = vezDoJogador)
        if (dueloEncerrado) {
            return ResultadoAcaoYugioh(true, motivoFimDuelo ?: "Duelo encerrado.")
        }
        if (vezDoJogador && comprada != null) {
            eventos.add("Você comprou ${comprada.nome} (${comprada.resumoCurto()}).")
        } else if (!vezDoJogador && comprada != null) {
            eventos.add("$nomeOponente comprou 1 carta.")
        }

        // 2. Fase de Espera (Standby Phase): Lava Golem (1000 de dano) e manutenção da Parede de Espelhos (2000 LP)
        val golemsAtivos = campoAtivo.count { !it.oculto && it.cartaBase.codigoEfeito == "LAVA_GOLEM" }
        if (golemsAtivos > 0) {
            val danoGolem = golemsAtivos * 1000
            aplicarDanoLp(paraJogador = vezDoJogador, dano = danoGolem)
            val alvoTxt = if (vezDoJogador) "Você sofreu" else "$nomeOponente sofreu"
            val lpRest = if (vezDoJogador) lpJogador else lpOponente
            eventos.add("Fase de Espera — Lava Golem: $alvoTxt $danoGolem de dano (LP: $lpRest)!")
        }

        val zonasAtivas = if (vezDoJogador) zonasMagiaArmadilhaJogador else zonasMagiaArmadilhaOponente
        val cemiterioAtivo = if (vezDoJogador) cemiterioJogador else cemiterioOponente
        val paredesAtivas = zonasAtivas.filter { !it.oculta && it.carta.codigoEfeito == "ARM_PAREDE" }.toList()
        for (parede in paredesAtivas) {
            val lpAtivo = if (vezDoJogador) lpJogador else lpOponente
            if (pagarManutencaoParede && lpAtivo > 2000) {
                aplicarDanoLp(paraJogador = vezDoJogador, dano = 2000)
                eventos.add("Fase de Espera: pagos 2000 LP para manter Parede de Espelhos.")
            } else {
                zonasAtivas.remove(parede)
                cemiterioAtivo.add(parede.carta)
                eventos.add("Fase de Espera: Parede de Espelhos foi destruída por não pagar o custo de 2000 LP.")
            }
        }

        recalcularEfeitosContinuos()
        verificarFimDeDuelo()
        return ResultadoAcaoYugioh(true, eventos.joinToString(" "))
    }

    private fun ajustarSelecaoMao(paraJogador: Boolean) {
        if (!paraJogador) return
        indiceCartaMaoSelecionada = if (maoJogador.isEmpty()) 0 else indiceCartaMaoSelecionada.coerceIn(0, maoJogador.lastIndex)
    }
}
