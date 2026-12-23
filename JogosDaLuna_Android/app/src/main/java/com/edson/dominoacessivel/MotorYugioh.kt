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
    val subtipoBackrow: SubtipoMagiaArmadilhaYugioh = SubtipoMagiaArmadilhaYugioh.NORMAL,
    val ehTrevas: Boolean = false,
    val ehRitual: Boolean = false
) {
    val descricao: String get() = descricaoEfeito
    val ehMensagemEspiritual: Boolean get() = id in setOf(70, 71, 72, 73)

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
     * - As 5 peças do Exodia e Espanador de Penas da Harpia são Limitadas a 1 cópia por Deck
     * - Demais cartas: até 3 cópias
     */
    val limiteCopiasNoDeck: Int
        get() = when {
            ehFusao -> 0
            id in setOf(60, 61, 62, 63, 64, 68) -> 1
            else -> 3
        }

    fun falarCompleta(): String {
        return when (tipo) {
            TipoCartaYugioh.MONSTRO -> {
                val tipoTxt = if (tipoMonstro != TipoMonstroYugioh.NENHUM) " Tipo ${tipoMonstro.nomeExibicao}." else ""
                val tribTxt = when {
                    ehFusao -> "Monstro de Fusão de nível $nivel do Deck Adicional."
                    ehRitual -> "Monstro de Ritual de nível $nivel: não pode ser Invocado Normalmente nem Baixado; exige sua Magia de Ritual e tributos cuja soma de níveis seja $nivel ou mais."
                    codigoEfeito == "LAVA_GOLEM" -> "Monstro de Invocação-Especial de nível $nivel: tributa 2 monstros do oponente e entra no campo dele."
                    codigoEfeito == "NECROFEAR" -> "Monstro de Invocação-Especial de nível $nivel: não pode ser Invocado Normalmente nem Baixado; exige banir 3 monstros Demônio do seu Cemitério."
                    codigoEfeito == "IRMAS_HARPIA" -> "Monstro de Invocação-Especial de nível $nivel: não pode ser Invocado Normalmente nem Baixado; entra com a Magia Egoísta Elegante quando Dama Harpia está em campo."
                    ehToon -> "Monstro Toon de Invocação-Especial de nível $nivel: exige Mundo Toon ativo${if (tributosNecessarios > 0) " e $tributosNecessarios tributo(s)" else " (sem tributo)"}. Não ataca no turno em que entra e paga 500 LP para atacar."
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
    var bloqueadoAtacarNesteTurno: Boolean = false,
    var donoOriginalEhJogador: Boolean? = null,
    var ehMensagemEspiritualMonstro: Boolean = false
) {
    fun falarStatus(visivelParaJogador: Boolean): String {
        if (ehMensagemEspiritualMonstro) {
            return "${cartaBase.nome} na Zona de Monstros (Mensagem Espiritual, imune a efeitos e ataques)"
        }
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
    var contadorProgresso: Int = 0,
    var ehEquipamentoNecrofear: Boolean = false,
    var monstroAlvoEquipado: MonstroEmCampoYugioh? = null
) {
    fun falarStatus(visivelParaJogador: Boolean): String {
        if (oculta && !visivelParaJogador) {
            return "Carta baixada oculta"
        }
        val detalhes = when {
            ehEquipamentoNecrofear -> " (Equipada controlando ${monstroAlvoEquipado?.cartaBase?.nome ?: "monstro"})"
            carta.codigoEfeito == "MAGIA_ESPADAS" && !oculta -> " (${turnosRestantes} turno(s) restante(s))"
            carta.codigoEfeito == "ARM_DESTINO_BAKURA" && !oculta -> " (Letras: ${letrasDestino(contadorProgresso)}, $contadorProgresso de 5)"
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
        CartaYugioh(5, "Kuriboh", TipoCartaYugioh.MONSTRO, 1, 300, 200, "KURIBOH", "Efeito rápido da mão: durante o cálculo de dano de um ataque do oponente, descarte esta carta da mão para anular todo o dano de batalha.", TipoMonstroYugioh.DEMONIO, ehTrevas = true),
        CartaYugioh(6, "Elfo Místico", TipoCartaYugioh.MONSTRO, 4, 800, 2000, null, "Elfo delicado com defesa mística poderosa.", TipoMonstroYugioh.MAGO),
        CartaYugioh(7, "Soldado Gigante de Pedra", TipoCartaYugioh.MONSTRO, 3, 1300, 2000, null, "Guerreiro gigante formado de rocha sólida.", TipoMonstroYugioh.ROCHA),
        CartaYugioh(8, "Dragão Negro de Olhos Vermelhos", TipoCartaYugioh.MONSTRO, 7, 2400, 2000, null, "Um dragão feroz com ataque mortal.", TipoMonstroYugioh.DRAGAO),
        CartaYugioh(9, "Espadachim das Chamas", TipoCartaYugioh.MONSTRO, 5, 1800, 1600, null, "Guerreiro manipulador de chamas.", TipoMonstroYugioh.GUERREIRO),
        CartaYugioh(10, "Mago do Tempo", TipoCartaYugioh.MONSTRO, 2, 500, 400, "MAGO_TEMPO", "Uma vez por turno, face para cima: gire a moeda. Se acertar, destrói todos os monstros do oponente. Se errar, destrói seus monstros e você sofre dano igual à metade da soma do ATK deles.", TipoMonstroYugioh.MAGO),
        CartaYugioh(11, "Gearfried, o Cavaleiro de Ferro", TipoCartaYugioh.MONSTRO, 4, 1800, 1600, "GEARFRIED", "Se qualquer Carta de Equipamento for equipada a este monstro, destrói esse Equipamento imediatamente.", TipoMonstroYugioh.GUERREIRO),
        CartaYugioh(12, "Jinzo", TipoCartaYugioh.MONSTRO, 6, 2400, 1500, "JINZO", "Enquanto estiver face para cima, cartas de Armadilha e seus efeitos no campo não podem ser ativados e são anulados.", TipoMonstroYugioh.MAQUINA),

        // Monstros de Kaiba
        CartaYugioh(13, "Dragão Branco de Olhos Azuis", TipoCartaYugioh.MONSTRO, 8, 3000, 2500, null, "Este dragão lendário é uma poderosa máquina de destruição.", TipoMonstroYugioh.DRAGAO),
        CartaYugioh(14, "Senhor dos Dragões", TipoCartaYugioh.MONSTRO, 4, 1200, 1100, "SENHOR_DRAGOES", "Enquanto estiver face para cima, monstros Dragão no campo não podem ser escolhidos como alvo de efeitos de cartas.", TipoMonstroYugioh.MAGO),
        CartaYugioh(15, "Vorse Raider", TipoCartaYugioh.MONSTRO, 4, 1900, 1200, null, "Besta-Guerreira impiedosa de ataque veloz.", TipoMonstroYugioh.BESTA_GUERREIRA),
        CartaYugioh(16, "La Jinn, o Gênio Místico da Lâmpada", TipoCartaYugioh.MONSTRO, 4, 1800, 1000, null, "Um gênio da lâmpada que obedece ao seu mestre.", TipoMonstroYugioh.DEMONIO),

        // Monstros de Mai Valentine e Marik
        CartaYugioh(17, "Dama Harpia", TipoCartaYugioh.MONSTRO, 4, 1300, 1400, null, "Guerreira alada veloz com garras cortantes.", TipoMonstroYugioh.BESTA_ALADA),
        CartaYugioh(18, "Irmãs de Harpia", TipoCartaYugioh.MONSTRO, 6, 1950, 2100, "IRMAS_HARPIA", "Não pode ser Invocada Normalmente nem Baixada. Deve primeiro ser Invocada Especialmente com Egoísta Elegante enquanto Dama Harpia estiver em campo.", TipoMonstroYugioh.BESTA_ALADA),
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
        CartaYugioh(32, "Mundo Toon", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_MUNDO_TOON", "Magia Contínua: pague 1000 LP para ativar. Permite Invocação-Especial de monstros Toon e ataques diretos se o oponente não controlar Toons. Se Mundo Toon for destruído, todos os seus monstros Toon são destruídos.", subtipoBackrow = SubtipoMagiaArmadilhaYugioh.CONTINUA),
        CartaYugioh(33, "Manga Ryu-Ran Toon", TipoCartaYugioh.MONSTRO, 7, 2200, 2600, null, "Não pode ser Invocado Normalmente/Baixado. Invocado Especialmente da mão tributando 2 monstros enquanto você controla Mundo Toon. Não pode atacar no turno em que entra; pague 500 LP para atacar. Destruído se Mundo Toon for destruído.", TipoMonstroYugioh.DRAGAO, ehToon = true),
        CartaYugioh(34, "Crânio Invocado Toon", TipoCartaYugioh.MONSTRO, 6, 2500, 1200, null, "Não pode ser Invocado Normalmente/Baixado. Invocado Especialmente da mão tributando 1 monstro enquanto você controla Mundo Toon. Não pode atacar no turno em que entra; pague 500 LP para atacar. Destruído se Mundo Toon for destruído.", TipoMonstroYugioh.DEMONIO, ehToon = true),
        CartaYugioh(35, "Saggi, o Palhaço das Trevas", TipoCartaYugioh.MONSTRO, 3, 600, 1500, null, "Palhaço sombrio de Atributo Trevas (600 ATK). Ideal como tributo para Vírus Esmagador de Cartas.", TipoMonstroYugioh.MAGO, ehTrevas = true),

        // Monstros de Bakura (Ocultismo e Destino)
        CartaYugioh(36, "Cavaleiro Sem Cabeça", TipoCartaYugioh.MONSTRO, 4, 1450, 1700, null, "Guerreiro rebelde das trevas.", TipoMonstroYugioh.DEMONIO),
        CartaYugioh(37, "Necrofear das Trevas", TipoCartaYugioh.MONSTRO, 8, 2200, 2800, "NECROFEAR", "Não pode ser Invocado Normalmente/Baixado. Invocado Especialmente da mão banindo 3 monstros Demônio do seu Cemitério. Na Fase Final, se foi destruído na Zona de Monstros por uma carta do oponente neste turno: equipa-se a 1 monstro face para cima do oponente e toma o controle dele.", TipoMonstroYugioh.DEMONIO),
        CartaYugioh(38, "Diabound Kernel", TipoCartaYugioh.MONSTRO, 5, 1800, 1200, "DIABOUND", "Quando declara ataque: ganha 600 de ATK. Uma vez por turno: escolha 1 monstro face para cima do oponente; ele perde ATK igual ao ATK atual de Diabound até o fim do turno e Diabound é banido até a próxima Fase de Espera.", TipoMonstroYugioh.DEMONIO),
        CartaYugioh(39, "Tabuleiro do Destino (Destiny Board)", TipoCartaYugioh.ARMADILHA, 0, 0, 0, "ARM_DESTINO_BAKURA", "Armadilha Contínua: ao ser ativada face para cima (a partir do turno seguinte ao que foi baixada), coloca a letra F. Ao final de cada turno do oponente, coloca I, N, A e L em ordem. Ao completar F-I-N-A-L você vence o duelo. Se sair do campo, todas as mensagens vão ao Cemitério.", subtipoBackrow = SubtipoMagiaArmadilhaYugioh.CONTINUA),

        // Monstros e Magias de Marik
        CartaYugioh(40, "Dragão Revólver (Barrel Dragon)", TipoCartaYugioh.MONSTRO, 7, 2600, 2200, "REVOLVER_DRAGON", "Uma vez por turno, face para cima: escolha 1 monstro do oponente e jogue 3 moedas. Se sair 2 ou mais caras, destrói o alvo.", TipoMonstroYugioh.MAQUINA),
        CartaYugioh(41, "Máscara da Fraqueza", TipoCartaYugioh.ARMADILHA, 0, 0, 0, "ARM_MASCARA_FRAQUEZA", "Quando um monstro do oponente ataca: reduz o ATK desse monstro em 700 pontos até o final do turno."),
        CartaYugioh(42, "O Dragão Alado de Rá", TipoCartaYugioh.MONSTRO, 10, 0, 0, "DRAGAO_RA", "Deus Egípcio: exige 3 tributos, não pode ser Baixado nem Invocado Especialmente. Na Invocação Normal, pague LP até ficar com 100 LP para ganhar esse valor em ATK/DEF. Pague 1000 LP na Fase Principal para destruir 1 monstro rival.", TipoMonstroYugioh.BESTA_DIVINA, ehDeusEgipcio = true),
        CartaYugioh(43, "Pesadelo de Marik", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_PESADELO_MARIK", "Causa 800 de dano direto aos Pontos de Vida do oponente."),

        // Monstros e Magias de Kaiba
        CartaYugioh(44, "Dragão Branco Supremo (Fusão)", TipoCartaYugioh.MONSTRO, 12, 4500, 3800, "MONSTRO_FUSAO", "Monstro de Fusão do Deck Adicional: exige Polimerização e 3 Dragões Brancos de Olhos Azuis.", TipoMonstroYugioh.DRAGAO, ehFusao = true),
        CartaYugioh(45, "Controlador de Inimigos (Enemy Controller)", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_CONTROLE_KAIBA", "Escolha 1 monstro face para cima do oponente e mude sua posição de batalha entre Ataque e Defesa."),
        CartaYugioh(46, "Vírus Esmagador de Cartas (Crush Card Virus)", TipoCartaYugioh.ARMADILHA, 0, 0, 0, "ARM_VIRUS_KAIBA", "Tribute 1 monstro de Atributo Trevas com 1000 ou menos de ATK (como Saggi, Sangan ou Kuriboh): destrói todos os monstros com 1500 ou mais de ATK no campo e na mão do oponente."),

        // Monstros de Chazz Princeton e Zane Truesdale (Yu-Gi-Oh! GX)
        CartaYugioh(47, "Ojama Amarelo", TipoCartaYugioh.MONSTRO, 2, 0, 1000, null, "Um dos três irmãos Ojama usados na fusão do Rei Ojama.", TipoMonstroYugioh.BESTA),
        CartaYugioh(48, "Ojama Preto", TipoCartaYugioh.MONSTRO, 2, 0, 1000, null, "Um dos três irmãos Ojama usados na fusão do Rei Ojama.", TipoMonstroYugioh.BESTA),
        CartaYugioh(49, "Ojama Verde", TipoCartaYugioh.MONSTRO, 2, 0, 1000, null, "Um dos três irmãos Ojama usados na fusão do Rei Ojama.", TipoMonstroYugioh.BESTA),
        CartaYugioh(50, "Rei Ojama (Fusão)", TipoCartaYugioh.MONSTRO, 6, 0, 3000, "REI_OJAMA", "Monstro de Fusão do Deck Adicional: exige Polimerização, Ojama Amarelo, Ojama Preto e Ojama Verde. Bloqueia até 2 Zonas de Monstro livres do oponente enquanto face para cima.", TipoMonstroYugioh.BESTA, ehFusao = true),
        CartaYugioh(51, "Dragão Cibernético (Cyber Dragon)", TipoCartaYugioh.MONSTRO, 5, 2100, 1600, "CYBER_DRAGON", "Se apenas o oponente controlar monstros e seu campo estiver vazio, você pode Invocar esta carta por Invocação-Especial da mão sem tributo.", TipoMonstroYugioh.MAQUINA),
        CartaYugioh(52, "Dragão Cibernético Final (Cyber End Dragon)", TipoCartaYugioh.MONSTRO, 10, 4000, 2800, "CYBER_END_DRAGON", "Monstro de Fusão do Deck Adicional: exige Polimerização e 3 Dragões Cibernéticos. Causa dano de batalha perfurante quando ataca um monstro em Posição de Defesa.", TipoMonstroYugioh.MAQUINA, ehFusao = true),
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
        CartaYugioh(66, "Dragão Caveira Negro (Fusão)", TipoCartaYugioh.MONSTRO, 9, 3200, 2500, "MONSTRO_FUSAO", "Monstro de Fusão do Deck Adicional: exige Polimerização, Rei Caveira e Dragão Negro de Olhos Vermelhos.", TipoMonstroYugioh.DRAGAO, ehFusao = true),

        // Cartas Oficiais de Remoção de Magias e Armadilhas
        CartaYugioh(67, "Tufão Espacial Místico (MST)", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_MST", "Escolha 1 carta de Magia ou Armadilha no campo do oponente (face para cima, baixada oculta ou Magia de Campo) e destrua esse alvo."),
        CartaYugioh(68, "Espanador de Penas da Harpia", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_ESPANADOR_HARPIA", "Destrói todas as cartas de Magia e Armadilha que o oponente controla (incluindo Magia de Campo). Limitada a 1 cópia por Deck."),
        CartaYugioh(69, "Remover Armadilha (Remove Trap)", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_REMOVER_ARMADILHA", "Escolha 1 carta de Armadilha face para cima no campo do oponente (como Tabuleiro do Destino ou Parede de Espelhos) e destrua esse alvo."),

        // Cartas Oficiais do Tabuleiro do Destino (Yami Bakura — Mensagens Espirituais reais + Santuário Negro)
        CartaYugioh(70, "Mensagem Espiritual \"I\"", TipoCartaYugioh.MAGIA, 0, 0, 0, "MENSAGEM_ESPIRITUAL_I", "Esta carta só pode ser colocada em campo pelo efeito de Tabuleiro do Destino (1ª mensagem da sequência I-N-A-L). Não pode ser ativada nem baixada da mão.", subtipoBackrow = SubtipoMagiaArmadilhaYugioh.CONTINUA),
        CartaYugioh(71, "Mensagem Espiritual \"N\"", TipoCartaYugioh.MAGIA, 0, 0, 0, "MENSAGEM_ESPIRITUAL_N", "Esta carta só pode ser colocada em campo pelo efeito de Tabuleiro do Destino (2ª mensagem da sequência I-N-A-L). Não pode ser ativada nem baixada da mão.", subtipoBackrow = SubtipoMagiaArmadilhaYugioh.CONTINUA),
        CartaYugioh(72, "Mensagem Espiritual \"A\"", TipoCartaYugioh.MAGIA, 0, 0, 0, "MENSAGEM_ESPIRITUAL_A", "Esta carta só pode ser colocada em campo pelo efeito de Tabuleiro do Destino (3ª mensagem da sequência I-N-A-L). Não pode ser ativada nem baixada da mão.", subtipoBackrow = SubtipoMagiaArmadilhaYugioh.CONTINUA),
        CartaYugioh(73, "Mensagem Espiritual \"L\"", TipoCartaYugioh.MAGIA, 0, 0, 0, "MENSAGEM_ESPIRITUAL_L", "Esta carta só pode ser colocada em campo pelo efeito de Tabuleiro do Destino (4ª mensagem da sequência I-N-A-L). Ao entrar em campo com F-I-N-A, você vence o duelo!", subtipoBackrow = SubtipoMagiaArmadilhaYugioh.CONTINUA),
        CartaYugioh(74, "Santuário Negro (Dark Sanctuary)", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_SANTUARIO_NEGRO", "Magia de Campo: permite colocar Mensagens Espirituais nas Zonas de Monstros (imunes a efeitos e ataques, sem bloquear ataques diretos). Quando um monstro do oponente declara ataque: gire uma moeda; se sair cara, nega o ataque e causa metade do ATK dele como dano ao oponente.", subtipoBackrow = SubtipoMagiaArmadilhaYugioh.CAMPO),

        // Cartas Oficiais Faltantes dos Decks Clássicos (Yugi, Kaiba, Joey, Mai, Pegasus, Jaden, Exodia, Deuses)
        CartaYugioh(75, "Paladino Negro (Fusão)", TipoCartaYugioh.MONSTRO, 8, 2900, 2400, "PALADINO_NEGRO", "Monstro de Fusão do Deck Adicional: exige Polimerização, Mago Negro e Buster Blader. Ganha 500 de ATK para cada monstro Dragão nos campos e nos Cemitérios de ambos os jogadores.", TipoMonstroYugioh.MAGO, ehFusao = true, ehTrevas = true),
        CartaYugioh(76, "Flauta de Invocação de Dragões", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_FLAUTA_DRAGOES", "Enquanto Senhor dos Dragões estiver face para cima em campo: Invoca Especialmente até 2 monstros do tipo Dragão da sua mão (sem tributo)."),
        CartaYugioh(77, "Dragão Bebê (Baby Dragon)", TipoCartaYugioh.MONSTRO, 3, 1200, 700, null, "Pequeno dragão parceiro do Mago do Tempo na fusão do Dragão Milenar.", TipoMonstroYugioh.DRAGAO),
        CartaYugioh(78, "Dragão Milenar (Fusão)", TipoCartaYugioh.MONSTRO, 7, 2400, 2000, "MONSTRO_FUSAO", "Monstro de Fusão do Deck Adicional: exige Polimerização, Mago do Tempo e Dragão Bebê.", TipoMonstroYugioh.DRAGAO, ehFusao = true),
        CartaYugioh(79, "Egoísta Elegante (Elegant Egotist)", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_EGOISTA_ELEGANTE", "Se houver uma Dama Harpia face para cima em campo: Invoca Especialmente 1 Irmãs de Harpia ou 1 Dama Harpia da sua mão ou do seu Deck."),
        CartaYugioh(80, "Campo de Caça das Harpias", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_CAMPO_HARPIAS", "Magia de Campo: todos os monstros Besta Alada ganham +200 ATK e +200 DEF. Quando Dama Harpia ou Irmãs de Harpia é Invocada Normalmente ou Especialmente: destrói 1 carta de Magia ou Armadilha do oponente.", subtipoBackrow = SubtipoMagiaArmadilhaYugioh.CAMPO),
        CartaYugioh(81, "Sereia Toon (Toon Mermaid)", TipoCartaYugioh.MONSTRO, 4, 1400, 1500, null, "Não pode ser Invocada Normalmente/Baixada. Invocada Especialmente da mão sem tributo enquanto você controla Mundo Toon. Não ataca no turno em que entra; pague 500 LP para atacar. Destruída se Mundo Toon for destruído.", TipoMonstroYugioh.MAGO, ehToon = true),
        CartaYugioh(82, "Índice de Conteúdo Toon", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_INDICE_TOON", "Adicione 1 carta Toon (Mundo Toon ou monstro Toon) do seu Deck à sua mão."),
        CartaYugioh(83, "Herói Elemental Trovão Gigante (Fusão)", TipoCartaYugioh.MONSTRO, 6, 2400, 1500, "TROVAO_GIGANTE", "Monstro de Fusão do Deck Adicional: exige Polimerização, Herói Elemental Sparkman e Herói Elemental Clayman. Uma vez por turno: descarte 1 carta para destruir 1 monstro face para cima do oponente com ATK original menor que o ATK atual deste card.", TipoMonstroYugioh.GUERREIRO, ehFusao = true, ehHeroiElemental = true),
        CartaYugioh(84, "Sangan", TipoCartaYugioh.MONSTRO, 3, 1000, 600, "SANGAN", "Atributo Trevas (1000 ATK). Quando enviado do campo ao Cemitério: adicione 1 monstro com 1500 ou menos de ATK do seu Deck à sua mão (1 vez por turno).", TipoMonstroYugioh.DEMONIO, ehTrevas = true),
        CartaYugioh(85, "Invocação Dupla (Double Summon)", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_INVOCACAO_DUPLA", "Você pode realizar até 2 Invocações Normais ou Baixar neste turno em vez de apenas 1."),

        // Três Fusões Clássicas de Matadores/Mestres de Dragões + Ritual do Lustro Negro + Magias Clássicas
        CartaYugioh(86, "Gaia, o Cavaleiro Impetuoso", TipoCartaYugioh.MONSTRO, 7, 2300, 2100, null, "Cavaleiro lendário cuja montaria corre mais rápido que o vento. Material de Gaia, o Matador de Dragões.", TipoMonstroYugioh.GUERREIRO),
        CartaYugioh(87, "Maldição do Dragão", TipoCartaYugioh.MONSTRO, 5, 2000, 1500, null, "Dragão sombrio das trevas. Material de Gaia, o Matador de Dragões e de Buster Blader Destruidor de Dragões.", TipoMonstroYugioh.DRAGAO, ehTrevas = true),
        CartaYugioh(88, "Gaia, o Matador de Dragões (Fusão)", TipoCartaYugioh.MONSTRO, 7, 2600, 2100, "MONSTRO_FUSAO", "Monstro de Fusão do Deck Adicional: exige Polimerização, Gaia o Cavaleiro Impetuoso e Maldição do Dragão.", TipoMonstroYugioh.DRAGAO, ehFusao = true),
        CartaYugioh(89, "Buster Blader, o Espadachim Destruidor de Dragões (Fusão)", TipoCartaYugioh.MONSTRO, 8, 2800, 2500, "BUSTER_DESTRUIDOR_DRAGOES", "Monstro de Fusão do Deck Adicional: exige Polimerização, Buster Blader e 1 monstro Dragão. Não pode atacar diretamente. Ganha +1000 ATK/DEF por cada Dragão no campo ou Cemitério do oponente, muda Dragões rivais para Defesa e causa dano perfurante.", TipoMonstroYugioh.GUERREIRO, ehFusao = true),
        CartaYugioh(90, "Soldado do Lustro Negro (Ritual)", TipoCartaYugioh.MONSTRO, 8, 3000, 2500, "SOLDADO_LUSTRO_NEGRO", "Monstro de Ritual: Invocado com Ritual do Lustro Negro tributando níveis somados >= 8 da mão ou campo. Material de Cavaleiro Mestre dos Dragões.", TipoMonstroYugioh.GUERREIRO, ehRitual = true),
        CartaYugioh(91, "Ritual do Lustro Negro", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_RITUAL_LUSTRO_NEGRO", "Magia de Ritual: tributa monstros da sua mão ou campo cuja soma dos Níveis seja 8 ou mais para Invocar por Invocação-Ritual Soldado do Lustro Negro da sua mão."),
        CartaYugioh(92, "Cavaleiro Mestre dos Dragões (Fusão)", TipoCartaYugioh.MONSTRO, 12, 5000, 5000, "CAVALEIRO_MESTRE_DRAGOES", "Monstro de Fusão do Deck Adicional: exige Polimerização (ou Espelho do Dragão), Soldado do Lustro Negro e Dragão Branco Supremo. Ganha +500 ATK por cada outro monstro Dragão que você controla.", TipoMonstroYugioh.DRAGAO, ehFusao = true),
        CartaYugioh(93, "Espelho do Dragão (Dragon's Mirror)", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_ESPELHO_DRAGAO", "Invoca por Invocação-Fusão 1 Monstro de Fusão do Tipo Dragão do seu Deck Adicional banindo os materiais de Fusão do seu campo ou Cemitério."),
        CartaYugioh(94, "Desfazer Magia (De-Spell)", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_DESFAZER_MAGIA", "Escolha 1 carta de Magia face para cima ou 1 carta baixada oculta no campo do oponente; se for baixada, revela-a e destrói se for uma Magia."),
        CartaYugioh(95, "Mil Facas (Thousand Knives)", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_MIL_FACAS", "Se você controla Mago Negro face para cima: escolha 1 monstro do oponente e destrua esse alvo."),
        CartaYugioh(96, "Explosão Branca de Destruição", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_EXPLOSAO_BRANCA", "Se você controla Dragão Branco de Olhos Azuis face para cima: destrói todos os monstros do oponente. Dragões Brancos que você controla não podem atacar neste turno."),
        CartaYugioh(97, "Bola de Fogo Infernal", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_BOLA_FOGO_INFERNAL", "Se você controla Dragão Negro de Olhos Vermelhos face para cima: causa 2400 de dano direto ao oponente. Esse Dragão Negro não pode atacar neste turno.")
    )

    val cartasDeckPrincipalCatalogo: List<CartaYugioh>
        get() = todasAsCartas.filter { !it.ehFusao }

    val cartasExtraDeckPadrao: List<CartaYugioh>
        get() = todasAsCartas.filter { it.ehFusao }

    // Todos os 11 Decks Predefinidos auditados (20 a 26 cartas válidas no Speed Duel, 0 Fusões no Main Deck, todas as peças de combo presentes!)
    val decksPredefinidos: List<DeckPredefinidoYugioh> = listOf(
        DeckPredefinidoYugioh(
            id = 1,
            nomeDeck = "Deck 1: Yugi Muto (Magia das Trevas)",
            personagem = "Yugi Muto",
            descricao = "Deck oficial completo do Yugi com 2 Magos Negros, Feiticeira Negra, Buster Blader, Gaia o Cavaleiro Impetuoso, Maldição do Dragão (Paladino Negro, Gaia Matador de Dragões e Buster Blader Destruidor de Dragões no Extra Deck), Soldado e Ritual do Lustro Negro, Mil Facas, Espelho do Dragão, Desfazer Magia e Remover Armadilha.",
            idsCartasPadrao = listOf(1, 1, 2, 3, 4, 5, 5, 6, 7, 84, 86, 87, 90, 91, 21, 23, 24, 25, 65, 65, 67, 69, 93, 94, 95, 28)
        ),
        DeckPredefinidoYugioh(
            id = 2,
            nomeDeck = "Deck 2: Seto Kaiba (Poder dos Dragões)",
            personagem = "Seto Kaiba",
            descricao = "Deck oficial do Kaiba com 3 Dragões Brancos, 2 Senhor dos Dragões, 2 Flautas de Invocação de Dragões, Soldado e Ritual do Lustro Negro + Espelho do Dragão (Dragão Branco Supremo e Cavaleiro Mestre dos Dragões no Extra Deck), Explosão Branca de Destruição, Saggi e Vírus Esmagador.",
            idsCartasPadrao = listOf(13, 13, 13, 14, 14, 15, 15, 16, 16, 35, 35, 84, 90, 91, 76, 76, 21, 23, 24, 45, 65, 65, 67, 93, 96, 46)
        ),
        DeckPredefinidoYugioh(
            id = 3,
            nomeDeck = "Deck 3: Joey Wheeler (Guerreiros e Sorte)",
            personagem = "Joey Wheeler",
            descricao = "Deck oficial do Joey com Dragão Negro, Bola de Fogo Infernal, Rei Caveira, Mago do Tempo + Dragão Bebê (Dragão Milenar e Dragão Caveira Negro), Espelho do Dragão, 2 Jinzo, Gearfried, Tufão Espacial Místico e Remover Armadilha.",
            idsCartasPadrao = listOf(8, 8, 4, 9, 10, 10, 77, 77, 11, 11, 12, 12, 21, 23, 24, 26, 65, 65, 67, 69, 93, 97, 28, 29)
        ),
        DeckPredefinidoYugioh(
            id = 4,
            nomeDeck = "Deck 4: Luna (Magia Acessível e Duelo)",
            personagem = "Luna (8 anos)",
            descricao = "Deck variado da Luna com 3 Dragões Brancos, Mago Negro + Feiticeira Negra, Buster Blader, Gaia + Maldição do Dragão, Mago do Tempo + Dragão Bebê, Espelho do Dragão, Sangan, Tufão Espacial Místico e Espanador de Penas da Harpia.",
            idsCartasPadrao = listOf(1, 2, 3, 5, 6, 7, 10, 77, 86, 87, 13, 13, 13, 84, 21, 23, 24, 25, 65, 67, 68, 93, 28, 29, 27)
        ),
        DeckPredefinidoYugioh(
            id = 5,
            nomeDeck = "Deck 5: Mai Valentine (Asas das Harpias)",
            personagem = "Mai Valentine",
            descricao = "Deck oficial da Mai com 3 Damas Harpia, 2 Irmãs de Harpia, 2 Egoísta Elegante, 2 Campo de Caça das Harpias, Espanador de Penas da Harpia e Tufão Espacial Místico.",
            idsCartasPadrao = listOf(17, 17, 17, 18, 18, 11, 11, 6, 7, 84, 79, 79, 80, 80, 21, 23, 24, 67, 68, 28, 29, 31)
        ),
        DeckPredefinidoYugioh(
            id = 6,
            nomeDeck = "Deck 6: Maximillion Pegasus (Reino dos Toons)",
            personagem = "Maximillion Pegasus",
            descricao = "Deck oficial do Pegasus com 3 Mundo Toon, 2 Índice de Conteúdo Toon, 3 Sereias Toon, Crânio Invocado Toon, Manga Ryu-Ran Toon e Tufão Espacial Místico.",
            idsCartasPadrao = listOf(81, 81, 81, 33, 33, 34, 34, 35, 35, 6, 84, 32, 32, 32, 82, 82, 23, 24, 25, 67, 28, 29)
        ),
        DeckPredefinidoYugioh(
            id = 7,
            nomeDeck = "Deck 7: Yami Bakura (Ocultismo do Destino)",
            personagem = "Yami Bakura",
            descricao = "Deck oficial completo de Bakura com 12 monstros Demônio (Cavaleiro Sem Cabeça, La Jinn, Kuriboh, Sangan, Diabound Kernel, Necrofear das Trevas), Tabuleiro do Destino, as 4 cartas reais Mensagem Espiritual I-N-A-L, Santuário Negro e Tufão Espacial Místico.",
            idsCartasPadrao = listOf(36, 36, 36, 16, 16, 5, 5, 84, 37, 37, 38, 38, 70, 71, 72, 73, 74, 74, 24, 25, 67, 39, 39, 28)
        ),
        DeckPredefinidoYugioh(
            id = 8,
            nomeDeck = "Deck 8: Yami Marik (Tormento das Trevas)",
            personagem = "Yami Marik",
            descricao = "Deck oficial de Marik com O Dragão Alado de Rá, Lava Golem, 2 Invocações Duplas, Sangan, Dragão Revólver, Máscara da Fraqueza, Pesadelo de Marik e Tufão Espacial Místico.",
            idsCartasPadrao = listOf(42, 20, 40, 40, 15, 16, 11, 6, 7, 35, 84, 85, 85, 21, 22, 24, 25, 43, 67, 41, 28, 29)
        ),
        DeckPredefinidoYugioh(
            id = 9,
            nomeDeck = "Deck 9: Jaden Yuki (Heróis Elementais - GX)",
            personagem = "Jaden Yuki",
            descricao = "Deck oficial de Heróis Elementais com 3 Sparkman, 3 Clayman, 2 Neos, 2 Arranha-Céu e 2 Polimerizações para Herói Elemental Trovão Gigante no Extra Deck, Invocação Dupla e Tufão Espacial Místico.",
            idsCartasPadrao = listOf(54, 54, 55, 55, 55, 56, 56, 56, 11, 7, 84, 57, 57, 65, 65, 21, 23, 24, 67, 85, 28, 29)
        ),
        DeckPredefinidoYugioh(
            id = 10,
            nomeDeck = "Deck 10: Yugi Muto (O Selo Supremo do Exodia)",
            personagem = "Yugi Muto e Solomon",
            descricao = "Deck oficial do Exodia com 1 cópia de cada uma das 5 peças proibidas, 2 Sangan para buscar peças no Deck, Pote da Ganância, Espadas da Luz e Tufão Espacial Místico.",
            idsCartasPadrao = listOf(60, 61, 62, 63, 64, 84, 84, 5, 5, 6, 7, 24, 24, 25, 25, 21, 67, 28, 29, 30)
        ),
        DeckPredefinidoYugioh(
            id = 11,
            nomeDeck = "Deck 11: Faraó Atem (Os Três Deuses Egípcios)",
            personagem = "Faraó Atem (Yami Yugi)",
            descricao = "Deck divino completo com Slifer, Obelisco e O Dragão Alado de Rá, Soldado e Ritual do Lustro Negro, 2 Sangan, 2 Invocações Duplas, Mil Facas, Desfazer Magia e Tufão Espacial Místico.",
            idsCartasPadrao = listOf(58, 59, 42, 1, 2, 5, 5, 6, 6, 7, 11, 84, 84, 90, 91, 85, 85, 21, 23, 24, 25, 67, 94, 95, 28, 29)
        )
    )

    fun buscarCartaPorId(id: Int): CartaYugioh {
        return todasAsCartas.firstOrNull { it.id == id } ?: todasAsCartas.first()
    }

    /**
     * Gera dinamicamente um Deck válido de 20 cartas para a Luna, respeitando:
     * - Zero Monstros de Fusão no Deck Principal
     * - Máximo de 3 cópias (e 1 para peças de Exodia / Espanador)
     * - Exclui cartas de combo altamente específico sem suporte
     */
    fun gerarDeckAleatorioLuna(cartasAprendidas: List<Int> = emptyList()): List<CartaYugioh> {
        val rng = Random(System.nanoTime())
        val elegiveisMain = todasAsCartas.filter {
            !it.ehFusao &&
                !it.ehRitual &&
                !it.ehMensagemEspiritual &&
                it.id !in setOf(60, 61, 62, 63, 64) &&
                it.codigoEfeito !in setOf(
                    "NECROFEAR", "IRMAS_HARPIA", "MAGIA_MUNDO_TOON",
                    "MAGIA_EGOISTA_ELEGANTE", "MAGIA_FLAUTA_DRAGOES",
                    "MAGIA_INDICE_TOON", "MAGIA_SANTUARIO_NEGRO",
                    "MAGIA_CAMPO_HARPIAS", "ARM_DESTINO_BAKURA", "ARM_VIRUS_KAIBA",
                    "MAGIA_RITUAL_LUSTRO_NEGRO", "MAGIA_ESPELHO_DRAGAO",
                    "MAGIA_MIL_FACAS", "MAGIA_EXPLOSAO_BRANCA", "MAGIA_BOLA_FOGO_INFERNAL"
                ) &&
                !it.ehToon
        }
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
    val descricaoReceita: String,
    val tiposMateriaisExigidos: List<TipoMonstroYugioh> = emptyList()
)

object CatalogoFusoesYugioh {
    val receitas: List<ReceitaFusaoYugioh> = listOf(
        ReceitaFusaoYugioh(
            idMonstroFusao = 92,
            nomeFusao = "Cavaleiro Mestre dos Dragões (Fusão)",
            idsMateriaisExigidos = listOf(90, 44),
            descricaoReceita = "Exige Polimerização (ou Espelho do Dragão), Soldado do Lustro Negro e Dragão Branco Supremo. 5000 ATK / 5000 DEF."
        ),
        ReceitaFusaoYugioh(
            idMonstroFusao = 44,
            nomeFusao = "Dragão Branco Supremo (Fusão)",
            idsMateriaisExigidos = listOf(13, 13, 13),
            descricaoReceita = "Exige Polimerização e 3 Dragões Brancos de Olhos Azuis (na mão ou campo). 4500 ATK / 3800 DEF."
        ),
        ReceitaFusaoYugioh(
            idMonstroFusao = 52,
            nomeFusao = "Dragão Cibernético Final (Cyber End Dragon)",
            idsMateriaisExigidos = listOf(51, 51, 51),
            descricaoReceita = "Exige Polimerização e 3 Dragões Cibernéticos (na mão ou campo). 4000 ATK / 2800 DEF."
        ),
        ReceitaFusaoYugioh(
            idMonstroFusao = 66,
            nomeFusao = "Dragão Caveira Negro (Fusão)",
            idsMateriaisExigidos = listOf(4, 8),
            descricaoReceita = "Exige Polimerização, Rei Caveira e Dragão Negro de Olhos Vermelhos (na mão ou campo). 3200 ATK / 2500 DEF."
        ),
        ReceitaFusaoYugioh(
            idMonstroFusao = 75,
            nomeFusao = "Paladino Negro (Fusão)",
            idsMateriaisExigidos = listOf(1, 3),
            descricaoReceita = "Exige Polimerização, Mago Negro e Buster Blader (na mão ou campo). 2900 ATK / 2400 DEF."
        ),
        ReceitaFusaoYugioh(
            idMonstroFusao = 89,
            nomeFusao = "Buster Blader, o Espadachim Destruidor de Dragões (Fusão)",
            idsMateriaisExigidos = listOf(3),
            tiposMateriaisExigidos = listOf(TipoMonstroYugioh.DRAGAO),
            descricaoReceita = "Exige Polimerização, Buster Blader e 1 monstro do tipo Dragão (na mão ou campo). 2800 ATK / 2500 DEF."
        ),
        ReceitaFusaoYugioh(
            idMonstroFusao = 88,
            nomeFusao = "Gaia, o Matador de Dragões (Fusão)",
            idsMateriaisExigidos = listOf(86, 87),
            descricaoReceita = "Exige Polimerização, Gaia o Cavaleiro Impetuoso e Maldição do Dragão (na mão ou campo). 2600 ATK / 2100 DEF."
        ),
        ReceitaFusaoYugioh(
            idMonstroFusao = 78,
            nomeFusao = "Dragão Milenar (Fusão)",
            idsMateriaisExigidos = listOf(10, 77),
            descricaoReceita = "Exige Polimerização, Mago do Tempo e Dragão Bebê (na mão ou campo). 2400 ATK / 2000 DEF."
        ),
        ReceitaFusaoYugioh(
            idMonstroFusao = 83,
            nomeFusao = "Herói Elemental Trovão Gigante (Fusão)",
            idsMateriaisExigidos = listOf(55, 56),
            descricaoReceita = "Exige Polimerização, Herói Elemental Sparkman e Herói Elemental Clayman (na mão ou campo). 2400 ATK / 1500 DEF."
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
    var invocacoesNormaisUsadasNoTurno: Int by mutableIntStateOf(0)
    var limiteInvocacoesNormaisNoTurno: Int by mutableIntStateOf(1)
    var invocacaoNormalUsadaNoTurno: Boolean
        get() = invocacoesNormaisUsadasNoTurno >= limiteInvocacoesNormaisNoTurno
        set(value) {
            invocacoesNormaisUsadasNoTurno = if (value) limiteInvocacoesNormaisNoTurno else 0
        }
    var usouLavaGolemNoTurno: Boolean by mutableStateOf(false)
    var sanganUsadoNesteTurnoJogador: Boolean = false
    var sanganUsadoNesteTurnoOponente: Boolean = false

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
    val idsInvocadosEspecialCorretamenteJogador: MutableSet<Int> = mutableSetOf()
    val idsInvocadosEspecialCorretamenteOponente: MutableSet<Int> = mutableSetOf()

    val maoJogador: SnapshotStateList<CartaYugioh> = mutableStateListOf()
    val maoOponente: SnapshotStateList<CartaYugioh> = mutableStateListOf()

    val cemiterioJogador: SnapshotStateList<CartaYugioh> = mutableStateListOf()
    val cemiterioOponente: SnapshotStateList<CartaYugioh> = mutableStateListOf()

    val cartasBanidasJogador: SnapshotStateList<CartaYugioh> = mutableStateListOf()
    val cartasBanidasOponente: SnapshotStateList<CartaYugioh> = mutableStateListOf()

    val monstrosBanidosTemporariosJogador: MutableList<MonstroEmCampoYugioh> = mutableListOf()
    val monstrosBanidosTemporariosOponente: MutableList<MonstroEmCampoYugioh> = mutableListOf()

    var necrofearDestruidaPeloOponenteJogador: Boolean = false
    var necrofearDestruidaPeloOponenteOponente: Boolean = false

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
    var indiceAlvoBackrowSelecionado: Int by mutableIntStateOf(0)
    var manterParedeDeEspelhosJogador: Boolean by mutableStateOf(false)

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

    fun limiteZonasMonstro(paraJogador: Boolean): Int {
        val campoRival = if (paraJogador) monstrosOponente else monstrosJogador
        val rivalTemReiOjama = campoRival.any { !it.oculto && it.cartaBase.codigoEfeito == "REI_OJAMA" }
        return if (rivalTemReiOjama) 1 else MAX_ZONAS_MONSTRO
    }

    fun podeSerAlvoDeEfeito(monstro: MonstroEmCampoYugioh): Boolean {
        if (monstro.ehMensagemEspiritualMonstro) return false
        if (!monstro.oculto && monstro.cartaBase.codigoEfeito == "DEUS_OBELISCO") return false
        if (!monstro.oculto && monstro.cartaBase.tipoMonstro == TipoMonstroYugioh.DRAGAO && temSenhorDosDragoesEmCampo()) {
            return false
        }
        return true
    }

    fun contarLetrasDestinoEmCampo(doJogador: Boolean): Int {
        val zonas = if (doJogador) zonasMagiaArmadilhaJogador else zonasMagiaArmadilhaOponente
        val monstros = if (doJogador) monstrosJogador else monstrosOponente
        val temF = zonas.any { !it.oculta && it.carta.codigoEfeito == "ARM_DESTINO_BAKURA" }
        if (!temF) return 0
        val idsMensagens = (zonas.filter { !it.oculta && it.carta.ehMensagemEspiritual }.map { it.carta.id } +
            monstros.filter { it.ehMensagemEspiritualMonstro && it.cartaBase.ehMensagemEspiritual }.map { it.cartaBase.id }).toSet()
        return 1 + idsMensagens.size
    }

    fun obterLetrasDestinoEmCampoTexto(doJogador: Boolean): String {
        val zonas = if (doJogador) zonasMagiaArmadilhaJogador else zonasMagiaArmadilhaOponente
        val monstros = if (doJogador) monstrosJogador else monstrosOponente
        val temF = zonas.any { !it.oculta && it.carta.codigoEfeito == "ARM_DESTINO_BAKURA" }
        if (!temF) return "nenhuma"
        val idsEmCampo = (zonas.filter { !it.oculta && it.carta.ehMensagemEspiritual }.map { it.carta.id } +
            monstros.filter { it.ehMensagemEspiritualMonstro && it.cartaBase.ehMensagemEspiritual }.map { it.cartaBase.id }).toSet()
        val letras = mutableListOf("F")
        if (70 in idsEmCampo) letras.add("I")
        if (71 in idsEmCampo) letras.add("N")
        if (72 in idsEmCampo) letras.add("A")
        if (73 in idsEmCampo) letras.add("L")
        return letras.joinToString("-")
    }

    private fun limparTabuleiroEMensagensEspirituais(doJogador: Boolean): String {
        val zonas = if (doJogador) zonasMagiaArmadilhaJogador else zonasMagiaArmadilhaOponente
        val monstros = if (doJogador) monstrosJogador else monstrosOponente
        val cemiterio = if (doJogador) cemiterioJogador else cemiterioOponente
        val nomeDono = if (doJogador) nomeJogador else nomeOponente

        val backrowDestino = zonas.filter {
            !it.oculta && (it.carta.codigoEfeito == "ARM_DESTINO_BAKURA" || it.carta.ehMensagemEspiritual)
        }.toList()
        val monstrosDestino = monstros.filter { it.ehMensagemEspiritualMonstro }.toList()

        backrowDestino.forEach {
            zonas.remove(it)
            cemiterio.add(it.carta)
        }
        monstrosDestino.forEach {
            monstros.remove(it)
            cemiterio.add(it.cartaBase)
        }
        val totalExtras = backrowDestino.size + monstrosDestino.size
        return if (totalExtras > 0) {
            "Tabuleiro do Destino e todas as Mensagens Espirituais de $nomeDono foram enviados ao Cemitério e o progresso foi zerado!"
        } else {
            "O progresso do Tabuleiro do Destino de $nomeDono foi zerado!"
        }
    }

    private fun acionarEfeitoSanganSeAplicavel(carta: CartaYugioh, donoEhJogador: Boolean): String {
        if (carta.codigoEfeito != "SANGAN") return ""
        val jaUsou = if (donoEhJogador) sanganUsadoNesteTurnoJogador else sanganUsadoNesteTurnoOponente
        if (jaUsou) return ""
        val deck = if (donoEhJogador) deckJogador else deckOponente
        val mao = if (donoEhJogador) maoJogador else maoOponente
        val nomeDono = if (donoEhJogador) nomeJogador else nomeOponente

        val candidatos = deck.filter { it.tipo == TipoCartaYugioh.MONSTRO && !it.ehFusao && it.atk <= 1500 }
        if (candidatos.isEmpty()) return ""
        // Prioriza peças do Exodia se existirem no Deck; senão o monstro com maior ATK <= 1500
        val escolhido = candidatos.firstOrNull { it.id in setOf(60, 61, 62, 63, 64) }
            ?: candidatos.maxByOrNull { it.atk }
            ?: return ""

        deck.remove(escolhido)
        deck.shuffle(Random(System.nanoTime()))
        mao.add(escolhido)
        if (donoEhJogador) sanganUsadoNesteTurnoJogador = true else sanganUsadoNesteTurnoOponente = true
        checarVitoriaExodia()
        return if (donoEhJogador) {
            " Efeito de Sangan: adicionou ${escolhido.nome} (${escolhido.atk} ATK) do Deck à sua mão!"
        } else {
            " Efeito de Sangan: $nomeDono buscou 1 monstro com 1500 ou menos de ATK do Deck para a mão!"
        }
    }

    private fun verificarCampoDeCacaDasHarpias(monstroInvocado: MonstroEmCampoYugioh, invocadoPeloJogador: Boolean): String {
        if (monstroInvocado.oculto) return ""
        if (monstroInvocado.cartaBase.id !in setOf(17, 18)) return ""
        val campoHarpiaAtivo = magiaCampoJogador?.codigoEfeito == "MAGIA_CAMPO_HARPIAS" ||
            magiaCampoOponente?.codigoEfeito == "MAGIA_CAMPO_HARPIAS"
        if (!campoHarpiaAtivo) return ""
        val totalAlvos = contarAlvosBackrow(doJogador = !invocadoPeloJogador)
        if (totalAlvos <= 0) return ""
        val idxAlvo = if (invocadoPeloJogador) {
            indiceAlvoBackrowSelecionado.coerceIn(0, totalAlvos - 1)
        } else {
            0
        }
        val relato = destruirCartaBackrow(doJogador = !invocadoPeloJogador, indiceUnificado = idxAlvo) ?: return ""
        return " Efeito de Campo de Caça das Harpias: $relato"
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
        val campoHarpiaAtivo = magiaCampoJogador?.codigoEfeito == "MAGIA_CAMPO_HARPIAS" ||
            magiaCampoOponente?.codigoEfeito == "MAGIA_CAMPO_HARPIAS"
        val todosDragoesEmJogo = monstrosJogador.count { !it.oculto && it.cartaBase.tipoMonstro == TipoMonstroYugioh.DRAGAO } +
            monstrosOponente.count { !it.oculto && it.cartaBase.tipoMonstro == TipoMonstroYugioh.DRAGAO } +
            cemiterioJogador.count { it.tipoMonstro == TipoMonstroYugioh.DRAGAO } +
            cemiterioOponente.count { it.tipoMonstro == TipoMonstroYugioh.DRAGAO }

        fun recalcularLado(
            monstrosProprios: List<MonstroEmCampoYugioh>,
            maoPropria: List<CartaYugioh>,
            monstrosRivais: List<MonstroEmCampoYugioh>,
            cemiterioRival: List<CartaYugioh>
        ) {
            val magosNosCemiterios = (cemiterioJogador + cemiterioOponente).count { it.id == 1 }
            val dragoesRivais = monstrosRivais.count { !it.oculto && it.cartaBase.tipoMonstro == TipoMonstroYugioh.DRAGAO } +
                cemiterioRival.count { it.tipoMonstro == TipoMonstroYugioh.DRAGAO }

            val temDestruidorDragoes = monstrosProprios.any { !it.oculto && it.cartaBase.codigoEfeito == "BUSTER_DESTRUIDOR_DRAGOES" }
            if (temDestruidorDragoes) {
                monstrosRivais.filter { !it.oculto && !it.ehMensagemEspiritualMonstro && it.cartaBase.tipoMonstro == TipoMonstroYugioh.DRAGAO }
                    .forEach { it.emAtaque = false }
            }

            for (m in monstrosProprios) {
                if (m.oculto || m.ehMensagemEspiritualMonstro) continue
                val bonusHarpia = if (campoHarpiaAtivo && m.cartaBase.tipoMonstro == TipoMonstroYugioh.BESTA_ALADA) 200 else 0
                val outrosDragoesProprios = monstrosProprios.count { it !== m && !it.oculto && it.cartaBase.tipoMonstro == TipoMonstroYugioh.DRAGAO }
                val baseAtk = when (m.cartaBase.codigoEfeito) {
                    "DEUS_SLIFER" -> maoPropria.size * 1000
                    "FEITICEIRA" -> m.atkBasePersonalizado + (magosNosCemiterios * 300)
                    "BUSTER" -> m.atkBasePersonalizado + (dragoesRivais * 500)
                    "BUSTER_DESTRUIDOR_DRAGOES" -> m.atkBasePersonalizado + (dragoesRivais * 1000)
                    "PALADINO_NEGRO" -> m.atkBasePersonalizado + (todosDragoesEmJogo * 500)
                    "CAVALEIRO_MESTRE_DRAGOES" -> m.atkBasePersonalizado + (outrosDragoesProprios * 500)
                    else -> m.atkBasePersonalizado
                }
                val baseDef = when (m.cartaBase.codigoEfeito) {
                    "DEUS_SLIFER" -> maoPropria.size * 1000
                    "BUSTER_DESTRUIDOR_DRAGOES" -> m.defBasePersonalizada + (dragoesRivais * 1000)
                    else -> m.defBasePersonalizada
                }
                m.atkAtual = (baseAtk + bonusHarpia + m.modificadorPermanenteAtk + m.bonusTemporarioAtkFimTurno).coerceAtLeast(0)
                m.defAtual = (baseDef + bonusHarpia).coerceAtLeast(0)
            }
        }

        recalcularLado(monstrosJogador, maoJogador, monstrosOponente, cemiterioOponente)
        recalcularLado(monstrosOponente, maoOponente, monstrosJogador, cemiterioJogador)
    }

    fun destruirMonstro(
        monstro: MonstroEmCampoYugioh,
        doJogador: Boolean,
        destruidoPeloOponente: Boolean = false
    ): Boolean {
        val campo = if (doJogador) monstrosJogador else monstrosOponente
        val removido = campo.remove(monstro)
        if (removido) {
            val donoOriginalEhJog = monstro.donoOriginalEhJogador ?: doJogador
            val cemiterioDono = if (donoOriginalEhJog) cemiterioJogador else cemiterioOponente
            cemiterioDono.add(monstro.cartaBase)

            // Se alguma Necrofear equipada estava controlando este monstro, vai ao cemitério sem reativar efeito de monstro
            limparEquipamentoNecrofearVinculado(monstro)

            // Se era uma Mensagem Espiritual na Zona de Monstros, limpa o Tabuleiro do Destino e todas as outras mensagens!
            if (monstro.ehMensagemEspiritualMonstro) {
                limparTabuleiroEMensagensEspirituais(doJogador = donoOriginalEhJog)
            }

            // Regra oficial da Necrofear das Trevas: se foi destruída na Zona de Monstros por uma carta do oponente
            if (monstro.cartaBase.codigoEfeito == "NECROFEAR" && destruidoPeloOponente) {
                if (donoOriginalEhJog) {
                    necrofearDestruidaPeloOponenteJogador = true
                } else {
                    necrofearDestruidaPeloOponenteOponente = true
                }
            }

            // Regra oficial de Sangan: enviado do campo ao Cemitério busca 1 monstro com <= 1500 ATK
            acionarEfeitoSanganSeAplicavel(monstro.cartaBase, donoEhJogador = donoOriginalEhJog)
            recalcularEfeitosContinuos()
        }
        return removido
    }

    private fun limparEquipamentoNecrofearVinculado(monstroRemovido: MonstroEmCampoYugioh) {
        val eqJog = zonasMagiaArmadilhaJogador.filter { it.ehEquipamentoNecrofear && it.monstroAlvoEquipado === monstroRemovido }
        eqJog.forEach {
            zonasMagiaArmadilhaJogador.remove(it)
            cemiterioJogador.add(it.carta)
        }
        val eqOp = zonasMagiaArmadilhaOponente.filter { it.ehEquipamentoNecrofear && it.monstroAlvoEquipado === monstroRemovido }
        eqOp.forEach {
            zonasMagiaArmadilhaOponente.remove(it)
            cemiterioOponente.add(it.carta)
        }
    }

    /**
     * Lista unificada de alvos de Magia/Armadilha de um duelista (Zonas 1..N + Magia de Campo se houver).
     */
    fun obterAlvosBackrowDescritivos(doJogador: Boolean, visivelParaJogador: Boolean): List<String> {
        val zonas = if (doJogador) zonasMagiaArmadilhaJogador else zonasMagiaArmadilhaOponente
        val campoMag = if (doJogador) magiaCampoJogador else magiaCampoOponente
        val lista = mutableListOf<String>()
        zonas.forEachIndexed { idx, z ->
            lista.add("Zona ${idx + 1}: ${z.falarStatus(visivelParaJogador)}")
        }
        if (campoMag != null) {
            lista.add("Magia de Campo: ${campoMag.nome}")
        }
        return lista
    }

    fun contarAlvosBackrow(doJogador: Boolean): Int {
        val zonas = if (doJogador) zonasMagiaArmadilhaJogador else zonasMagiaArmadilhaOponente
        val campoMag = if (doJogador) magiaCampoJogador else magiaCampoOponente
        return zonas.size + if (campoMag != null) 1 else 0
    }

    /**
     * Destrói 1 carta de Magia ou Armadilha (incluindo Magia de Campo) aplicando todas as consequências oficiais:
     * - Tabuleiro do Destino saindo de campo: envia todos os Tabuleiros/Mensagens Espirituais do dono ao Cemitério e zera progresso.
     * - Mundo Toon destruído: destrói imediatamente todos os monstros Toon do controlador.
     * - Necrofear das Trevas equipada destruída: devolve controle do monstro ao dono original sem reativar Necrofear.
     */
    fun destruirCartaBackrow(doJogador: Boolean, indiceUnificado: Int): String? {
        val zonas = if (doJogador) zonasMagiaArmadilhaJogador else zonasMagiaArmadilhaOponente
        val cemiterio = if (doJogador) cemiterioJogador else cemiterioOponente
        val campoMag = if (doJogador) magiaCampoJogador else magiaCampoOponente
        val nomeDono = if (doJogador) nomeJogador else nomeOponente

        if (indiceUnificado == zonas.size && campoMag != null) {
            if (doJogador) magiaCampoJogador = null else magiaCampoOponente = null
            cemiterio.add(campoMag)
            recalcularEfeitosContinuos()
            return "Magia de Campo ${campoMag.nome} de $nomeDono foi destruída!"
        }
        if (indiceUnificado !in zonas.indices) return null

        val alvo = zonas.removeAt(indiceUnificado)
        cemiterio.add(alvo.carta)
        val extras = mutableListOf<String>()

        // 1. Consequência oficial de Tabuleiro do Destino OU qualquer carta real de Mensagem Espiritual (I, N, A, L) saindo do campo
        if (!alvo.oculta && (alvo.carta.codigoEfeito == "ARM_DESTINO_BAKURA" || alvo.carta.ehMensagemEspiritual)) {
            extras.add(limparTabuleiroEMensagensEspirituais(doJogador = doJogador))
        }

        // 2. Consequência oficial de Mundo Toon destruído
        if (!alvo.oculta && alvo.carta.codigoEfeito == "MAGIA_MUNDO_TOON" && !temMundoToonAtivo(doJogador)) {
            val campoMonstros = if (doJogador) monstrosJogador else monstrosOponente
            val toons = campoMonstros.filter { it.cartaBase.ehToon }.toList()
            if (toons.isNotEmpty()) {
                toons.forEach { destruirMonstro(it, doJogador = doJogador, destruidoPeloOponente = false) }
                extras.add("Sem Mundo Toon, os monstros Toon de $nomeDono foram destruídos: ${toons.joinToString(", ") { it.cartaBase.nome }}!")
            }
        }

        // 3. Consequência oficial de Necrofear das Trevas equipada destruída (devolve controle, NÃO reativa)
        if (alvo.ehEquipamentoNecrofear && alvo.monstroAlvoEquipado != null) {
            val roubado = alvo.monstroAlvoEquipado!!
            val campoAtual = if (doJogador) monstrosJogador else monstrosOponente
            val campoOriginal = if (doJogador) monstrosOponente else monstrosJogador
            if (campoAtual.remove(roubado)) {
                roubado.donoOriginalEhJogador = null
                if (campoOriginal.size < MAX_ZONAS_MONSTRO) {
                    campoOriginal.add(roubado)
                    extras.add("${roubado.cartaBase.nome} retornou imediatamente ao controle do seu dono original!")
                } else {
                    val cemOriginal = if (doJogador) cemiterioOponente else cemiterioJogador
                    cemOriginal.add(roubado.cartaBase)
                    extras.add("Não havia zona livre para ${roubado.cartaBase.nome} retornar, então ele foi enviado ao Cemitério!")
                }
            }
        }

        recalcularEfeitosContinuos()
        val nomeCarta = if (alvo.oculta) "${alvo.carta.nome} (que estava oculta)" else alvo.carta.nome
        val extraTxt = if (extras.isNotEmpty()) " " + extras.joinToString(" ") else ""
        return "$nomeCarta de $nomeDono foi destruída!$extraTxt"
    }

    fun destruirTodasBackrows(doJogador: Boolean): List<String> {
        val relatos = mutableListOf<String>()
        while (contarAlvosBackrow(doJogador) > 0) {
            val msg = destruirCartaBackrow(doJogador, 0)
            if (msg != null) relatos.add(msg) else break
        }
        return relatos
    }

    fun obterProximoMonstroAtacanteJogador(): MonstroEmCampoYugioh? {
        val elegiveis = monstrosJogador.filter { !it.ehMensagemEspiritualMonstro && it.emAtaque && !it.jaAtacouNesteTurno && !it.bloqueadoAtacarNesteTurno }
        if (elegiveis.isEmpty()) return null
        val idx = indiceAtacanteSelecionado.coerceIn(0, elegiveis.lastIndex)
        return elegiveis[idx]
    }

    fun obterProximoMonstroMudarPosicaoJogador(): MonstroEmCampoYugioh? {
        return monstrosJogador.firstOrNull { !it.ehMensagemEspiritualMonstro && !it.invocadoNesteTurno && !it.mudouPosicaoNesteTurno && !it.jaAtacouNesteTurno }
    }

    fun obterAlvoAtaqueOponenteAtual(): MonstroEmCampoYugioh? {
        val atacaveis = monstrosOponente.filter { !it.ehMensagemEspiritualMonstro }
        if (atacaveis.isEmpty()) return null
        val idx = indiceAlvoAtaqueSelecionado.coerceIn(0, atacaveis.lastIndex)
        return atacaveis[idx]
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
        val banidasTxt = if (cartasBanidasJogador.isNotEmpty()) ", Banidas: ${cartasBanidasJogador.size}" else ""

        return "Turno $turnoNumero, ${faseAtual.nomeExibicao}. Pontos de Vida: $nomeJogador $lpJogador contra $lpOponente de $nomeOponente. " +
            "Campo de $nomeOponente (${monstrosOponente.size}/$MAX_ZONAS_MONSTRO monstros): $mOp. Zonas de Magia e Armadilha (${zonasMagiaArmadilhaOponente.size}/$MAX_ZONAS_MAGIA_ARMADILHA): $backOp.$campoOpTxt " +
            "Seu campo (${monstrosJogador.size}/$MAX_ZONAS_MONSTRO monstros): $mJog. Zonas de Magia e Armadilha (${zonasMagiaArmadilhaJogador.size}/$MAX_ZONAS_MAGIA_ARMADILHA): $backJog.$campoJogTxt" +
            "$espadasTxt$espadasOpTxt$exodiaTxt$jinzoTxt " +
            "Mão: ${maoJogador.size} carta(s), Deck Principal: ${deckJogador.size}, Cemitério: ${cemiterioJogador.size}$banidasTxt, Deck Adicional: ${extraDeckJogador.size}."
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
            destruirMonstro(monstroInvocado, doJogador = invocadoPeloJogador, destruidoPeloOponente = true)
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
        destruirMonstro(monstroInvocado, doJogador = invocadoPeloJogador, destruidoPeloOponente = true)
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
        if (carta.ehRitual) {
            return ResultadoAcaoYugioh(false, "Regra oficial: ${carta.nome} é um Monstro de Ritual e não pode ser Invocado Normalmente nem Baixado. Use sua Magia de Ritual.")
        }
        if (carta.codigoEfeito == "LAVA_GOLEM") {
            return ResultadoAcaoYugioh(false, "Regra oficial: Lava Golem não pode ser Invocado Normalmente. Use a Invocação-Especial tributando 2 monstros do oponente.")
        }
        if (carta.codigoEfeito == "NECROFEAR") {
            return ResultadoAcaoYugioh(false, "Regra oficial: Necrofear das Trevas não pode ser Invocada Normalmente nem Baixada. Use a Invocação-Especial banindo 3 monstros Demônio do seu Cemitério.")
        }
        if (carta.codigoEfeito == "IRMAS_HARPIA") {
            return ResultadoAcaoYugioh(false, "Regra oficial: Irmãs de Harpia não pode ser Invocada Normalmente nem Baixada. Use a Magia Egoísta Elegante com Dama Harpia em campo.")
        }
        if (carta.ehToon) {
            return ResultadoAcaoYugioh(false, "Regra oficial: ${carta.nome} é um monstro Toon e não pode ser Invocado Normalmente nem Baixado. Ative Mundo Toon e use a Invocação-Especial Toon.")
        }
        if (carta.ehDeusEgipcio && !emAtaque) {
            return ResultadoAcaoYugioh(false, "Regra oficial dos Deuses Egípcios: ${carta.nome} exige 3 tributos para Invocação Normal e não pode ser Baixado em Posição de Defesa oculta.")
        }

        val tributos = carta.tributosNecessarios
        var txtTributo = ""
        val txtSanganList = mutableListOf<String>()
        if (tributos > 0) {
            val tributaveis = campo.filter { !it.ehMensagemEspiritualMonstro }
            if (tributaveis.size < tributos) {
                return ResultadoAcaoYugioh(
                    false,
                    "Tributo insuficiente! ${carta.nome} (Nível ${carta.nivel}) exige $tributos monstro(s) no seu campo como tributo, mas você tem ${tributaveis.size}."
                )
            }
            val escolhidos: List<MonstroEmCampoYugioh> = if (indicesTributos != null && indicesTributos.size == tributos && indicesTributos.all { it in campo.indices && !campo[it].ehMensagemEspiritualMonstro }) {
                indicesTributos.distinct().map { campo[it] }
            } else {
                // Escolhe os monstros de menor ATK para tributar
                tributaveis.sortedBy { it.atkAtual }.take(tributos)
            }
            if (escolhidos.size < tributos) {
                return ResultadoAcaoYugioh(false, "Selecione $tributos monstros distintos para o tributo.")
            }
            val nomesSacrificados = escolhidos.map { it.cartaBase.nome }
            escolhidos.forEach {
                campo.remove(it)
                val donoOriginalEhJog = it.donoOriginalEhJogador ?: paraJogador
                val cemDono = if (donoOriginalEhJog) cemiterioJogador else cemiterioOponente
                cemDono.add(it.cartaBase)
                limparEquipamentoNecrofearVinculado(it)
                val msgSangan = acionarEfeitoSanganSeAplicavel(it.cartaBase, donoEhJogador = donoOriginalEhJog)
                if (msgSangan.isNotBlank()) txtSanganList.add(msgSangan)
            }
            txtTributo = "Tributo realizado com ${nomesSacrificados.joinToString(" e ")}! "
        } else {
            val limZonas = limiteZonasMonstro(paraJogador)
            if (campo.size >= limZonas) {
                return ResultadoAcaoYugioh(
                    false,
                    "Regra oficial: Suas $limZonas Zona(s) de Monstro disponíveis estão ocupadas! Não é permitido substituir um monstro sem fazer Invocação-Tributo."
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
        invocacoesNormaisUsadasNoTurno++
        recalcularEfeitosContinuos()

        val txtSlifer = if (campo.contains(novoMonstro)) verificarEfeitoSliferOponenteNaInvocacao(novoMonstro, paraJogador) else ""
        val txtTrapHole = if (campo.contains(novoMonstro)) verificarBuracoArmadilhaNaInvocacao(novoMonstro, paraJogador) else ""
        val txtCampoHarpia = if (campo.contains(novoMonstro)) verificarCampoDeCacaDasHarpias(novoMonstro, paraJogador) else ""
        val txtSangan = txtSanganList.joinToString("")

        val modoTxt = if (emAtaque) {
            "invocado em Posição de Ataque (${novoMonstro.atkAtual} ATK)"
        } else {
            "baixado oculto em Posição de Defesa (${novoMonstro.defAtual} DEF)"
        }
        val ator = if (paraJogador) "Você colocou" else "$nomeOponente colocou"
        val msg = if (emAtaque) {
            "$txtTributo${carta.nome} foi $modoTxt!$txtEfeito$txtSangan$txtCampoHarpia$txtSlifer$txtTrapHole"
        } else {
            if (paraJogador) "$txtTributo${carta.nome} foi $modoTxt!$txtSangan" else "$txtTributo$ator um monstro oculto em Posição de Defesa.$txtSangan"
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
        val tributaveisRival = campoRival.filter { !it.ehMensagemEspiritualMonstro }
        if (tributaveisRival.size < 2) {
            return ResultadoAcaoYugioh(false, "Regra oficial: Lava Golem exige tributar 2 monstros no campo do oponente, mas o oponente tem apenas ${tributaveisRival.size}.")
        }

        val carta = mao.removeAt(indiceMao)
        ajustarSelecaoMao(paraJogador)

        val tributados = tributaveisRival.sortedByDescending { it.atkAtual }.take(2)
        val nomesTrib = tributados.map { it.cartaBase.nome }
        tributados.forEach {
            campoRival.remove(it)
            val donoOriginalEhJog = it.donoOriginalEhJogador ?: !paraJogador
            val cemDono = if (donoOriginalEhJog) cemiterioJogador else cemiterioOponente
            cemDono.add(it.cartaBase)
            limparEquipamentoNecrofearVinculado(it)
            acionarEfeitoSanganSeAplicavel(it.cartaBase, donoEhJogador = donoOriginalEhJog)
        }

        val golem = MonstroEmCampoYugioh(
            cartaBase = carta,
            atkAtual = carta.atk,
            defAtual = carta.def,
            emAtaque = emAtaque,
            oculto = false,
            invocadoNesteTurno = true,
            mudouPosicaoNesteTurno = true,
            invocadoEspecialmente = true,
            donoOriginalEhJogador = paraJogador
        )
        campoRival.add(golem)
        invocacaoNormalUsadaNoTurno = true
        usouLavaGolemNoTurno = true
        val invocadosEsp = if (paraJogador) idsInvocadosEspecialCorretamenteJogador else idsInvocadosEspecialCorretamenteOponente
        invocadosEsp.add(carta.id)
        recalcularEfeitosContinuos()
        val txtSlifer = verificarEfeitoSliferOponenteNaInvocacao(golem, invocadoPeloJogador = !paraJogador)

        val nomeAlvo = if (paraJogador) nomeOponente else nomeJogador
        return ResultadoAcaoYugioh(
            sucesso = true,
            mensagem = "Invocação-Especial de Lava Golem! Tributou ${nomesTrib.joinToString(" e ")} do campo de $nomeAlvo e invocou Lava Golem (3000 ATK) no campo de $nomeAlvo! Ele sofrerá 1000 de dano a cada Fase de Espera.$txtSlifer",
            somPositivo = true
        )
    }

    /**
     * Regra oficial de Necrofear das Trevas (Dark Necrofear):
     * Não pode ser Invocada Normalmente/Baixada. Deve primeiro ser Invocada Especialmente da mão
     * banindo 3 monstros do tipo Demônio (Fiend) do seu Cemitério (não gasta Invocação Normal).
     */
    fun invocarEspecialNecrofear(
        paraJogador: Boolean,
        indiceMao: Int,
        emAtaque: Boolean = true
    ): ResultadoAcaoYugioh {
        if (dueloEncerrado) return ResultadoAcaoYugioh(false, "O duelo já foi encerrado.")
        if (paraJogador != vezDoJogador) return ResultadoAcaoYugioh(false, "Aguarde o seu turno.")
        if (faseAtual != FaseTurnoYugioh.FASE_PRINCIPAL) {
            return ResultadoAcaoYugioh(false, "Necrofear das Trevas só pode ser Invocada Especialmente na Fase Principal.")
        }
        val mao = if (paraJogador) maoJogador else maoOponente
        val campo = if (paraJogador) monstrosJogador else monstrosOponente
        val cemiterio = if (paraJogador) cemiterioJogador else cemiterioOponente
        val banidas = if (paraJogador) cartasBanidasJogador else cartasBanidasOponente
        val invocadosEsp = if (paraJogador) idsInvocadosEspecialCorretamenteJogador else idsInvocadosEspecialCorretamenteOponente

        if (indiceMao !in mao.indices || mao[indiceMao].codigoEfeito != "NECROFEAR") {
            return ResultadoAcaoYugioh(false, "Selecione Necrofear das Trevas na mão.")
        }
        if (campo.size >= MAX_ZONAS_MONSTRO) {
            return ResultadoAcaoYugioh(false, "Regra oficial: suas $MAX_ZONAS_MONSTRO Zonas de Monstro estão ocupadas! Libere 1 espaço antes de invocar Necrofear das Trevas.")
        }
        val demoniosCemiterio = cemiterio.filter { it.tipo == TipoCartaYugioh.MONSTRO && it.tipoMonstro == TipoMonstroYugioh.DEMONIO }
        if (demoniosCemiterio.size < 3) {
            return ResultadoAcaoYugioh(
                false,
                "Regra oficial: Necrofear das Trevas exige banir 3 monstros do tipo Demônio do seu Cemitério, mas você tem apenas ${demoniosCemiterio.size}."
            )
        }

        val banidos = demoniosCemiterio.take(3)
        banidos.forEach {
            cemiterio.remove(it)
            banidas.add(it)
        }
        val carta = mao.removeAt(indiceMao)
        ajustarSelecaoMao(paraJogador)
        invocadosEsp.add(carta.id)

        val necro = MonstroEmCampoYugioh(
            cartaBase = carta,
            atkAtual = carta.atk,
            defAtual = carta.def,
            emAtaque = emAtaque,
            oculto = false,
            invocadoNesteTurno = true,
            mudouPosicaoNesteTurno = true,
            invocadoEspecialmente = true
        )
        campo.add(necro)
        recalcularEfeitosContinuos()
        val txtSlifer = verificarEfeitoSliferOponenteNaInvocacao(necro, paraJogador)
        val posTxt = if (emAtaque) "Ataque (${necro.atkAtual} ATK)" else "Defesa face para cima (${necro.defAtual} DEF)"
        return ResultadoAcaoYugioh(
            sucesso = true,
            mensagem = "Invocação-Especial! Banidos 3 Demônios (${banidos.joinToString(", ") { it.nome }}) do Cemitério para invocar Necrofear das Trevas em $posTxt!$txtSlifer",
            somPositivo = true,
            somAplausos = true
        )
    }

    /**
     * Regra oficial de Monstros Toon clássicos (Crânio Invocado Toon / Manga Ryu-Ran Toon):
     * Não podem ser Invocados Normalmente/Baixados. Exigem Mundo Toon face para cima e tributar 1 ou 2 monstros
     * para Invocação-Especial da mão (não consome Invocação Normal; não pode atacar no turno em que entra).
     */
    fun invocarEspecialToon(
        paraJogador: Boolean,
        indiceMao: Int,
        emAtaque: Boolean = true
    ): ResultadoAcaoYugioh {
        if (dueloEncerrado) return ResultadoAcaoYugioh(false, "O duelo já foi encerrado.")
        if (paraJogador != vezDoJogador) return ResultadoAcaoYugioh(false, "Aguarde o seu turno.")
        if (faseAtual != FaseTurnoYugioh.FASE_PRINCIPAL) {
            return ResultadoAcaoYugioh(false, "Monstros Toon só podem ser Invocados Especialmente na Fase Principal.")
        }
        val mao = if (paraJogador) maoJogador else maoOponente
        val campo = if (paraJogador) monstrosJogador else monstrosOponente
        val invocadosEsp = if (paraJogador) idsInvocadosEspecialCorretamenteJogador else idsInvocadosEspecialCorretamenteOponente

        if (indiceMao !in mao.indices || !mao[indiceMao].ehToon) {
            return ResultadoAcaoYugioh(false, "Selecione um monstro Toon na mão.")
        }
        if (!temMundoToonAtivo(paraJogador)) {
            return ResultadoAcaoYugioh(false, "Regra oficial: você precisa controlar Mundo Toon face para cima para Invocar Especialmente ${mao[indiceMao].nome}.")
        }
        val carta = mao[indiceMao]
        val tributos = carta.tributosNecessarios
        val tributaveis = campo.filter { !it.ehMensagemEspiritualMonstro }
        var txtTrib = ""
        if (tributos > 0) {
            if (tributaveis.size < tributos) {
                return ResultadoAcaoYugioh(false, "Tributo insuficiente! ${carta.nome} exige tributar $tributos monstro(s) em campo, mas você tem ${tributaveis.size}.")
            }
            val sacrificados = tributaveis.sortedBy { it.atkAtual }.take(tributos)
            val nomesSac = sacrificados.map { it.cartaBase.nome }
            sacrificados.forEach {
                campo.remove(it)
                val donoOriginalEhJog = it.donoOriginalEhJogador ?: paraJogador
                val cemDono = if (donoOriginalEhJog) cemiterioJogador else cemiterioOponente
                cemDono.add(it.cartaBase)
                limparEquipamentoNecrofearVinculado(it)
                acionarEfeitoSanganSeAplicavel(it.cartaBase, donoEhJogador = donoOriginalEhJog)
            }
            txtTrib = "Tributou ${nomesSac.joinToString(" e ")} e "
        } else {
            val limZonas = limiteZonasMonstro(paraJogador)
            if (campo.size >= limZonas) {
                return ResultadoAcaoYugioh(false, "Regra oficial: suas $limZonas Zona(s) de Monstro estão ocupadas!")
            }
        }

        mao.removeAt(indiceMao)
        ajustarSelecaoMao(paraJogador)
        invocadosEsp.add(carta.id)

        val toon = MonstroEmCampoYugioh(
            cartaBase = carta,
            atkAtual = carta.atk,
            defAtual = carta.def,
            emAtaque = emAtaque,
            oculto = false,
            invocadoNesteTurno = true,
            mudouPosicaoNesteTurno = true,
            invocadoEspecialmente = true
        )
        campo.add(toon)
        recalcularEfeitosContinuos()
        val txtSlifer = verificarEfeitoSliferOponenteNaInvocacao(toon, paraJogador)
        val posTxt = if (emAtaque) "Ataque (${toon.atkAtual} ATK)" else "Defesa face para cima (${toon.defAtual} DEF)"
        return ResultadoAcaoYugioh(
            sucesso = true,
            mensagem = "Invocação-Especial Toon! ${txtTrib}invocou ${carta.nome} em $posTxt! Ele não poderá atacar neste turno.$txtSlifer",
            somPositivo = true
        )
    }

    /**
     * Regra oficial de Vírus Esmagador de Cartas (Crush Card Virus):
     * Requer a armadilha baixada em turno anterior, sem Jinzo, e tributa 1 monstro de Atributo Trevas
     * com 1000 ou menos de ATK (como Saggi, Sangan ou Kuriboh) para destruir TODOS os monstros com
     * 1500 ou mais de ATK no campo e na mão do oponente!
     */
    fun ativarVirusEsmagadorDeCartas(paraJogador: Boolean): ResultadoAcaoYugioh {
        if (dueloEncerrado) return ResultadoAcaoYugioh(false, "O duelo já foi encerrado.")
        if (temJinzoEmCampo()) {
            return ResultadoAcaoYugioh(false, "Efeito contínuo de Jinzo ativo: Vírus Esmagador de Cartas não pode ser ativado.")
        }
        val zonas = if (paraJogador) zonasMagiaArmadilhaJogador else zonasMagiaArmadilhaOponente
        val cemProprio = if (paraJogador) cemiterioJogador else cemiterioOponente
        val campoProprio = if (paraJogador) monstrosJogador else monstrosOponente
        val campoRival = if (paraJogador) monstrosOponente else monstrosJogador
        val maoRival = if (paraJogador) maoOponente else maoJogador
        val cemRival = if (paraJogador) cemiterioOponente else cemiterioJogador

        val virus = zonas.firstOrNull {
            it.oculta && it.carta.codigoEfeito == "ARM_VIRUS_KAIBA" && it.turnoColocada < turnoNumero
        } ?: return ResultadoAcaoYugioh(false, "Não há Vírus Esmagador de Cartas baixado em turno anterior para ativar.")

        val tributoTrevas = campoProprio.firstOrNull {
            !it.ehMensagemEspiritualMonstro && it.cartaBase.ehTrevas && it.atkAtual <= 1000
        } ?: return ResultadoAcaoYugioh(
            false,
            "Regra oficial: Vírus Esmagador de Cartas exige tributar 1 monstro de Atributo Trevas com 1000 ou menos de ATK (como Saggi, Sangan ou Kuriboh)."
        )

        zonas.remove(virus)
        cemProprio.add(virus.carta)

        campoProprio.remove(tributoTrevas)
        val donoTrib = tributoTrevas.donoOriginalEhJogador ?: paraJogador
        (if (donoTrib) cemiterioJogador else cemiterioOponente).add(tributoTrevas.cartaBase)
        limparEquipamentoNecrofearVinculado(tributoTrevas)
        val txtSangan = acionarEfeitoSanganSeAplicavel(tributoTrevas.cartaBase, donoEhJogador = donoTrib)

        val destruidosCampo = campoRival.filter { !it.ehMensagemEspiritualMonstro && !it.oculto && it.atkAtual >= 1500 }.toList()
        destruidosCampo.forEach { destruirMonstro(it, doJogador = !paraJogador, destruidoPeloOponente = true) }

        val destruidosMao = maoRival.filter { it.tipo == TipoCartaYugioh.MONSTRO && it.atk >= 1500 }.toList()
        destruidosMao.forEach {
            maoRival.remove(it)
            cemRival.add(it)
        }
        ajustarSelecaoMao(!paraJogador)
        recalcularEfeitosContinuos()
        verificarFimDeDuelo()

        val nomesCampo = if (destruidosCampo.isEmpty()) "nenhum no campo" else destruidosCampo.joinToString(", ") { it.cartaBase.nome }
        val nomesMao = if (destruidosMao.isEmpty()) "nenhum na mão" else destruidosMao.joinToString(", ") { it.nome }
        return ResultadoAcaoYugioh(
            sucesso = true,
            mensagem = "Vírus Esmagador de Cartas ativado! Tributou ${tributoTrevas.cartaBase.nome}! Destruídos com 1500+ ATK — Campo: $nomesCampo; Mão: $nomesMao.$txtSangan",
            somPositivo = true,
            somAplausos = true
        )
    }

    /**
     * Ativa face para cima uma Armadilha Contínua já baixada em turno anterior (ex.: Tabuleiro do Destino -> letra F).
     */
    fun ativarArmadilhaContinua(paraJogador: Boolean, indiceZona: Int = -1): ResultadoAcaoYugioh {
        if (dueloEncerrado) return ResultadoAcaoYugioh(false, "O duelo já foi encerrado.")
        if (temJinzoEmCampo()) {
            return ResultadoAcaoYugioh(false, "Efeito contínuo de Jinzo ativo: cartas de Armadilha não podem ser ativadas.")
        }
        val zonas = if (paraJogador) zonasMagiaArmadilhaJogador else zonasMagiaArmadilhaOponente
        val alvo = if (indiceZona in zonas.indices) {
            zonas[indiceZona]
        } else {
            zonas.firstOrNull { it.oculta && it.carta.tipo == TipoCartaYugioh.ARMADILHA && it.carta.subtipoBackrow == SubtipoMagiaArmadilhaYugioh.CONTINUA }
        } ?: return ResultadoAcaoYugioh(false, "Não há Armadilha Contínua oculta para ativar.")

        if (!alvo.oculta) {
            return ResultadoAcaoYugioh(false, "${alvo.carta.nome} já está ativa face para cima.")
        }
        if (alvo.turnoColocada >= turnoNumero) {
            return ResultadoAcaoYugioh(false, "Regra oficial: ${alvo.carta.nome} não pode ser ativada no mesmo turno em que foi baixada.")
        }
        if (alvo.carta.codigoEfeito == "ARM_DESTINO_BAKURA") {
            if (zonas.any { !it.oculta && it.carta.codigoEfeito == "ARM_DESTINO_BAKURA" }) {
                return ResultadoAcaoYugioh(false, "Você já controla um Tabuleiro do Destino ativo face para cima em campo.")
            }
            alvo.oculta = false
            alvo.contadorProgresso = 1
            val nomeDono = if (paraJogador) nomeJogador else nomeOponente
            return ResultadoAcaoYugioh(
                sucesso = true,
                mensagem = "Tabuleiro do Destino de $nomeDono foi ativado face para cima com a letra F (1 de 5)! Ao final de cada turno do oponente, colocará I, N, A e L!",
                somPositivo = true
            )
        }
        alvo.oculta = false
        return ResultadoAcaoYugioh(true, "${alvo.carta.nome} foi ativada face para cima!", somPositivo = true)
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
     * Buraco Negro: destrói TODOS os monstros em campo de ambos os jogadores (Mensagens Espirituais no campo de monstros são imunes).
     */
    fun aplicarBuracoNegro(ativadoPeloJogador: Boolean? = null): Boolean {
        val listaJog = monstrosJogador.filter { !it.ehMensagemEspiritualMonstro }.toList()
        val listaOp = monstrosOponente.filter { !it.ehMensagemEspiritualMonstro }.toList()
        if (listaJog.isEmpty() && listaOp.isEmpty()) return false
        listaJog.forEach { destruirMonstro(it, doJogador = true, destruidoPeloOponente = ativadoPeloJogador == false) }
        listaOp.forEach { destruirMonstro(it, doJogador = false, destruidoPeloOponente = ativadoPeloJogador == true) }
        recalcularEfeitosContinuos()
        return true
    }

    /**
     * Raigeki (regra oficial Konami): destrói TODOS os monstros que o oponente controla (Mensagens Espirituais são imunes).
     */
    fun aplicarRaigekiTodos(contraOponente: Boolean): List<MonstroEmCampoYugioh> {
        val campoAlvo = if (contraOponente) monstrosOponente else monstrosJogador
        val lista = campoAlvo.filter { !it.ehMensagemEspiritualMonstro }.toList()
        if (lista.isEmpty()) return emptyList()
        lista.forEach { destruirMonstro(it, doJogador = !contraOponente, destruidoPeloOponente = true) }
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
        if (carta.codigoEfeito in setOf("PALADINO_NEGRO", "TROVAO_GIGANTE", "CYBER_END_DRAGON", "BUSTER_DESTRUIDOR_DRAGOES", "CAVALEIRO_MESTRE_DRAGOES")) return false // "Must be Fusion Summoned"
        if (carta.codigoEfeito in setOf("LAVA_GOLEM", "NECROFEAR", "IRMAS_HARPIA") || carta.ehToon || carta.ehRitual) {
            // Regra oficial: "Must first be Special Summoned..." — só pode reviver se já foi invocado corretamente antes
            val invocadosEsp = if (doCemiterioDoJogador) idsInvocadosEspecialCorretamenteJogador else idsInvocadosEspecialCorretamenteOponente
            if (carta.id !in invocadosEsp) return false
        }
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
        if (carta.ehMensagemEspiritual) {
            return ResultadoAcaoYugioh(
                false,
                "Regra oficial: ${carta.nome} não pode ser ativada nem baixada manualmente da mão. Ela só entra em campo pelo efeito de Tabuleiro do Destino."
            )
        }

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
            "MAGIA_MST" -> {
                if (contarAlvosBackrow(doJogador = !paraJogador) <= 0) {
                    return ResultadoAcaoYugioh(false, "$nomeRival não controla nenhuma carta de Magia ou Armadilha para destruir com Tufão Espacial Místico.")
                }
            }
            "MAGIA_ESPANADOR_HARPIA" -> {
                if (contarAlvosBackrow(doJogador = !paraJogador) <= 0) {
                    return ResultadoAcaoYugioh(false, "$nomeRival não controla nenhuma carta de Magia ou Armadilha para destruir com Espanador de Penas da Harpia.")
                }
            }
            "MAGIA_REMOVER_ARMADILHA" -> {
                val zonasRival = if (paraJogador) zonasMagiaArmadilhaOponente else zonasMagiaArmadilhaJogador
                if (zonasRival.none { !it.oculta && it.carta.tipo == TipoCartaYugioh.ARMADILHA }) {
                    return ResultadoAcaoYugioh(false, "Regra oficial: Remover Armadilha exige 1 carta de Armadilha face para cima no campo de $nomeRival (como Tabuleiro do Destino ou Parede de Espelhos).")
                }
            }
            "MAGIA_FLAUTA_DRAGOES" -> {
                if (!temSenhorDosDragoesEmCampo()) {
                    return ResultadoAcaoYugioh(false, "Regra oficial: Flauta de Invocação de Dragões exige Senhor dos Dragões face para cima no campo.")
                }
                if (campoProprio.size >= limiteZonasMonstro(paraJogador)) {
                    return ResultadoAcaoYugioh(false, "Não há Zona de Monstro livre para usar Flauta de Invocação de Dragões.")
                }
                if (mao.none { it.tipo == TipoCartaYugioh.MONSTRO && it.tipoMonstro == TipoMonstroYugioh.DRAGAO && !it.ehToon }) {
                    return ResultadoAcaoYugioh(false, "Você não tem nenhum monstro do tipo Dragão elegível na mão para invocar com a Flauta.")
                }
            }
            "MAGIA_EGOISTA_ELEGANTE" -> {
                val temDamaHarpia = monstrosJogador.any { !it.oculto && it.cartaBase.id == 17 } ||
                    monstrosOponente.any { !it.oculto && it.cartaBase.id == 17 }
                if (!temDamaHarpia) {
                    return ResultadoAcaoYugioh(false, "Regra oficial: Egoísta Elegante exige uma Dama Harpia face para cima em campo.")
                }
                if (campoProprio.size >= limiteZonasMonstro(paraJogador)) {
                    return ResultadoAcaoYugioh(false, "Não há Zona de Monstro livre para Invocar Especialmente com Egoísta Elegante.")
                }
                val deckProprio = if (paraJogador) deckJogador else deckOponente
                val temAlvo = mao.any { it.id in setOf(17, 18) } || deckProprio.any { it.id in setOf(17, 18) }
                if (!temAlvo) {
                    return ResultadoAcaoYugioh(false, "Não há Dama Harpia nem Irmãs de Harpia na sua mão ou no seu Deck.")
                }
            }
            "MAGIA_INDICE_TOON" -> {
                val deckProprio = if (paraJogador) deckJogador else deckOponente
                if (deckProprio.none { it.id == 32 || it.ehToon || it.codigoEfeito == "MAGIA_INDICE_TOON" }) {
                    return ResultadoAcaoYugioh(false, "Não há nenhuma carta Toon restante no seu Deck.")
                }
            }
            "MAGIA_INVOCACAO_DUPLA" -> {
                if (limiteInvocacoesNormaisNoTurno >= 2) {
                    return ResultadoAcaoYugioh(false, "Você já ativou Invocação Dupla neste turno.")
                }
            }
            "MAGIA_RITUAL_LUSTRO_NEGRO" -> {
                val blsIdx = mao.indexOfFirst { it.id == 90 }
                if (blsIdx < 0) {
                    return ResultadoAcaoYugioh(false, "Regra oficial: Ritual do Lustro Negro exige Soldado do Lustro Negro na sua mão.")
                }
                val monstrosMaoDisponiveis = mao.withIndex().filter { it.index != blsIdx && it.value.tipo == TipoCartaYugioh.MONSTRO }
                val monstrosCampoDisponiveis = campoProprio.filter { !it.ehMensagemEspiritualMonstro }
                val somaNiveis = monstrosMaoDisponiveis.sumOf { it.value.nivel } + monstrosCampoDisponiveis.sumOf { it.cartaBase.nivel }
                if (somaNiveis < 8) {
                    return ResultadoAcaoYugioh(false, "Regra oficial: Ritual do Lustro Negro exige tributar monstros da mão ou campo com soma de níveis 8 ou mais (disponível: $somaNiveis).")
                }
                if (campoProprio.size >= limiteZonasMonstro(paraJogador) && monstrosCampoDisponiveis.isEmpty()) {
                    return ResultadoAcaoYugioh(false, "Não há Zona de Monstro livre para concluir a Invocação-Ritual.")
                }
            }
            "MAGIA_ESPELHO_DRAGAO" -> {
                if (obterFusoesEspelhoDoDragaoPossiveis(paraJogador).isEmpty()) {
                    return ResultadoAcaoYugioh(false, "Espelho do Dragão exige materiais no seu campo ou Cemitério para Invocar por Fusão 1 Monstro de Fusão do tipo Dragão do Deck Adicional.")
                }
            }
            "MAGIA_DESFAZER_MAGIA" -> {
                if (contarAlvosBackrow(doJogador = !paraJogador) <= 0) {
                    return ResultadoAcaoYugioh(false, "$nomeRival não controla nenhuma carta de Magia ou Armadilha para mirar com Desfazer Magia.")
                }
            }
            "MAGIA_MIL_FACAS" -> {
                if (campoProprio.none { !it.oculto && it.cartaBase.id == 1 }) {
                    return ResultadoAcaoYugioh(false, "Regra oficial: Mil Facas exige controlar Mago Negro face para cima no seu campo.")
                }
                if (campoRival.none { podeSerAlvoDeEfeito(it) }) {
                    return ResultadoAcaoYugioh(false, "$nomeRival não controla nenhum monstro elegível como alvo para Mil Facas.")
                }
            }
            "MAGIA_EXPLOSAO_BRANCA" -> {
                if (campoProprio.none { !it.oculto && it.cartaBase.id == 13 }) {
                    return ResultadoAcaoYugioh(false, "Regra oficial: Explosão Branca de Destruição exige controlar Dragão Branco de Olhos Azuis face para cima no seu campo.")
                }
                if (campoRival.none { !it.ehMensagemEspiritualMonstro }) {
                    return ResultadoAcaoYugioh(false, "$nomeRival não controla monstros para destruir com Explosão Branca de Destruição.")
                }
            }
            "MAGIA_BOLA_FOGO_INFERNAL" -> {
                if (campoProprio.none { !it.oculto && it.cartaBase.id == 8 }) {
                    return ResultadoAcaoYugioh(false, "Regra oficial: Bola de Fogo Infernal exige controlar Dragão Negro de Olhos Vermelhos face para cima no seu campo.")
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
                aplicarBuracoNegro(ativadoPeloJogador = paraJogador)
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
            "MAGIA_MST" -> {
                val totalAlvos = contarAlvosBackrow(doJogador = !paraJogador)
                val idxAlvoSeguro = indiceAlvo.coerceIn(0, (totalAlvos - 1).coerceAtLeast(0))
                val relato = destruirCartaBackrow(doJogador = !paraJogador, indiceUnificado = idxAlvoSeguro)
                    ?: "Nenhuma carta de Magia ou Armadilha destruída."
                "Tufão Espacial Místico ativado! $relato"
            }
            "MAGIA_ESPANADOR_HARPIA" -> {
                val relatos = destruirTodasBackrows(doJogador = !paraJogador)
                "Espanador de Penas da Harpia ativado! Todas as Magias e Armadilhas de $nomeRival foram destruídas! ${relatos.joinToString(" ")}"
            }
            "MAGIA_REMOVER_ARMADILHA" -> {
                val zonasRival = if (paraJogador) zonasMagiaArmadilhaOponente else zonasMagiaArmadilhaJogador
                val indicesElegiveis = zonasRival.mapIndexedNotNull { idx, z ->
                    if (!z.oculta && z.carta.tipo == TipoCartaYugioh.ARMADILHA) idx else null
                }
                val idxEscolhido = if (indiceAlvo in indicesElegiveis) indiceAlvo else indicesElegiveis.first()
                val relato = destruirCartaBackrow(doJogador = !paraJogador, indiceUnificado = idxEscolhido)
                    ?: "Nenhuma Armadilha destruída."
                "Remover Armadilha ativada! $relato"
            }
            "MAGIA_SANTUARIO_NEGRO" -> {
                if (paraJogador) {
                    magiaCampoJogador?.let { cemiterioJogador.add(it) }
                    magiaCampoJogador = carta
                } else {
                    magiaCampoOponente?.let { cemiterioOponente.add(it) }
                    magiaCampoOponente = carta
                }
                "Magia de Campo Santuário Negro ativada! Mensagens Espirituais podem entrar nas Zonas de Monstro, e ataques rivais enfrentam a moeda do Santuário Negro!"
            }
            "MAGIA_CAMPO_HARPIAS" -> {
                if (paraJogador) {
                    magiaCampoJogador?.let { cemiterioJogador.add(it) }
                    magiaCampoJogador = carta
                } else {
                    magiaCampoOponente?.let { cemiterioOponente.add(it) }
                    magiaCampoOponente = carta
                }
                "Magia de Campo Campo de Caça das Harpias ativada! Bestas Aladas ganham +200 ATK e +200 DEF, e invocar Dama Harpia ou Irmãs de Harpia destrói 1 Magia ou Armadilha do oponente!"
            }
            "MAGIA_FLAUTA_DRAGOES" -> {
                val limZonas = limiteZonasMonstro(paraJogador)
                val dragoesMao = mao.filter { it.tipo == TipoCartaYugioh.MONSTRO && it.tipoMonstro == TipoMonstroYugioh.DRAGAO && !it.ehToon }
                    .sortedByDescending { it.atk }
                    .take((limZonas - campoProprio.size).coerceAtMost(2))
                val nomesInv = mutableListOf<String>()
                val extrasSlifer = mutableListOf<String>()
                for (d in dragoesMao) {
                    mao.remove(d)
                    val mDrag = MonstroEmCampoYugioh(
                        cartaBase = d,
                        atkAtual = d.atk,
                        defAtual = d.def,
                        emAtaque = true,
                        oculto = false,
                        invocadoNesteTurno = true,
                        mudouPosicaoNesteTurno = true,
                        invocadoEspecialmente = true
                    )
                    campoProprio.add(mDrag)
                    nomesInv.add(d.nome)
                    val s = verificarEfeitoSliferOponenteNaInvocacao(mDrag, paraJogador)
                    if (s.isNotBlank()) extrasSlifer.add(s)
                }
                ajustarSelecaoMao(paraJogador)
                "Flauta de Invocação de Dragões ativada! Invocou Especialmente da mão: ${nomesInv.joinToString(" e ")}!${extrasSlifer.joinToString("")}"
            }
            "MAGIA_EGOISTA_ELEGANTE" -> {
                val deckProprio = if (paraJogador) deckJogador else deckOponente
                val invocadosEsp = if (paraJogador) idsInvocadosEspecialCorretamenteJogador else idsInvocadosEspecialCorretamenteOponente
                val escolhida = mao.firstOrNull { it.id == 18 }
                    ?: deckProprio.firstOrNull { it.id == 18 }
                    ?: mao.firstOrNull { it.id == 17 }
                    ?: deckProprio.firstOrNull { it.id == 17 }
                if (escolhida != null) {
                    val veioDoDeck = !mao.remove(escolhida)
                    if (veioDoDeck) {
                        deckProprio.remove(escolhida)
                        deckProprio.shuffle(Random(System.nanoTime()))
                    }
                    ajustarSelecaoMao(paraJogador)
                    invocadosEsp.add(escolhida.id)
                    val harpia = MonstroEmCampoYugioh(
                        cartaBase = escolhida,
                        atkAtual = escolhida.atk,
                        defAtual = escolhida.def,
                        emAtaque = true,
                        oculto = false,
                        invocadoNesteTurno = true,
                        mudouPosicaoNesteTurno = true,
                        invocadoEspecialmente = true
                    )
                    campoProprio.add(harpia)
                    recalcularEfeitosContinuos()
                    val txtCampoHarpia = verificarCampoDeCacaDasHarpias(harpia, paraJogador)
                    val txtSlifer = verificarEfeitoSliferOponenteNaInvocacao(harpia, paraJogador)
                    val origem = if (veioDoDeck) "do Deck" else "da mão"
                    "Egoísta Elegante ativada! Invocou Especialmente ${escolhida.nome} $origem (${harpia.atkAtual} ATK)!$txtCampoHarpia$txtSlifer"
                } else {
                    "Egoísta Elegante não encontrou alvos disponíveis."
                }
            }
            "MAGIA_INDICE_TOON" -> {
                val deckProprio = if (paraJogador) deckJogador else deckOponente
                val precisaMundo = !temMundoToonAtivo(paraJogador) && mao.none { it.id == 32 }
                val buscada = if (precisaMundo) {
                    deckProprio.firstOrNull { it.id == 32 }
                        ?: deckProprio.firstOrNull { it.ehToon }
                        ?: deckProprio.firstOrNull { it.codigoEfeito == "MAGIA_INDICE_TOON" }
                } else {
                    deckProprio.firstOrNull { it.id == 81 }
                        ?: deckProprio.firstOrNull { it.ehToon }
                        ?: deckProprio.firstOrNull { it.id == 32 }
                        ?: deckProprio.firstOrNull { it.codigoEfeito == "MAGIA_INDICE_TOON" }
                }
                if (buscada != null) {
                    deckProprio.remove(buscada)
                    deckProprio.shuffle(Random(System.nanoTime()))
                    mao.add(buscada)
                    if (paraJogador) {
                        "Índice de Conteúdo Toon ativado! Adicionou ${buscada.nome} do Deck à sua mão!"
                    } else {
                        "$nomeOponente ativou Índice de Conteúdo Toon e buscou 1 carta Toon do Deck!"
                    }
                } else {
                    "Índice de Conteúdo Toon não encontrou cartas Toon no Deck."
                }
            }
            "MAGIA_INVOCACAO_DUPLA" -> {
                limiteInvocacoesNormaisNoTurno = 2
                "Invocação Dupla ativada! Você agora pode realizar até 2 Invocações Normais ou Baixar neste turno!"
            }
            "MAGIA_RITUAL_LUSTRO_NEGRO" -> {
                val bls = mao.first { it.id == 90 }
                val monstrosMao = mao.filter { it !== bls && it.tipo == TipoCartaYugioh.MONSTRO }.sortedBy { it.nivel }
                val monstrosCampo = campoProprio.filter { !it.ehMensagemEspiritualMonstro }.sortedBy { it.cartaBase.nivel }
                val precisaLiberarCampo = campoProprio.size >= limiteZonasMonstro(paraJogador)

                val tribCampo = mutableListOf<MonstroEmCampoYugioh>()
                val tribMao = mutableListOf<CartaYugioh>()
                var soma = 0
                if (precisaLiberarCampo && monstrosCampo.isNotEmpty()) {
                    val m = monstrosCampo.first()
                    tribCampo.add(m)
                    soma += m.cartaBase.nivel
                }
                for (c in monstrosMao) {
                    if (soma >= 8) break
                    tribMao.add(c)
                    soma += c.nivel
                }
                for (m in monstrosCampo) {
                    if (soma >= 8) break
                    if (m !in tribCampo) {
                        tribCampo.add(m)
                        soma += m.cartaBase.nivel
                    }
                }
                val nomesTrib = mutableListOf<String>()
                val txtSangan = mutableListOf<String>()
                tribMao.forEach {
                    mao.remove(it)
                    cemiterioProprio.add(it)
                    nomesTrib.add(it.nome)
                }
                tribCampo.forEach {
                    campoProprio.remove(it)
                    val donoOrig = it.donoOriginalEhJogador ?: paraJogador
                    (if (donoOrig) cemiterioJogador else cemiterioOponente).add(it.cartaBase)
                    limparEquipamentoNecrofearVinculado(it)
                    val s = acionarEfeitoSanganSeAplicavel(it.cartaBase, donoEhJogador = donoOrig)
                    if (s.isNotBlank()) txtSangan.add(s)
                    nomesTrib.add(it.cartaBase.nome)
                }
                mao.remove(bls)
                ajustarSelecaoMao(paraJogador)
                val invocadosEsp = if (paraJogador) idsInvocadosEspecialCorretamenteJogador else idsInvocadosEspecialCorretamenteOponente
                invocadosEsp.add(bls.id)

                val soldado = MonstroEmCampoYugioh(
                    cartaBase = bls,
                    atkAtual = bls.atk,
                    defAtual = bls.def,
                    emAtaque = true,
                    oculto = false,
                    invocadoNesteTurno = true,
                    mudouPosicaoNesteTurno = true,
                    invocadoEspecialmente = true
                )
                campoProprio.add(soldado)
                recalcularEfeitosContinuos()
                val txtSlifer = verificarEfeitoSliferOponenteNaInvocacao(soldado, paraJogador)
                "Invocação-Ritual! Tributou ${nomesTrib.joinToString(" e ")} (níveis $soma) e invocou Soldado do Lustro Negro (3000 ATK)!${txtSangan.joinToString("")}$txtSlifer"
            }
            "MAGIA_ESPELHO_DRAGAO" -> {
                val fusoesDragao = obterFusoesEspelhoDoDragaoPossiveis(paraJogador)
                val escolhida = fusoesDragao.first()
                executarFusaoEspelhoDoDragao(paraJogador, escolhida, emAtaque = true)
            }
            "MAGIA_DESFAZER_MAGIA" -> {
                val zonasRival = if (paraJogador) zonasMagiaArmadilhaOponente else zonasMagiaArmadilhaJogador
                val campoMagRival = if (paraJogador) magiaCampoOponente else magiaCampoJogador
                val totalAlvos = contarAlvosBackrow(doJogador = !paraJogador)
                val idxAlvoSeguro = indiceAlvo.coerceIn(0, (totalAlvos - 1).coerceAtLeast(0))
                if (idxAlvoSeguro == zonasRival.size && campoMagRival != null) {
                    val relato = destruirCartaBackrow(doJogador = !paraJogador, indiceUnificado = idxAlvoSeguro) ?: ""
                    "Desfazer Magia ativada! $relato"
                } else {
                    val alvoBack = zonasRival[idxAlvoSeguro]
                    if (alvoBack.carta.tipo == TipoCartaYugioh.MAGIA) {
                        val relato = destruirCartaBackrow(doJogador = !paraJogador, indiceUnificado = idxAlvoSeguro) ?: ""
                        "Desfazer Magia ativada! $relato"
                    } else {
                        "Desfazer Magia revelou ${alvoBack.carta.nome} de $nomeRival, mas por ser uma Armadilha ela não foi destruída!"
                    }
                }
            }
            "MAGIA_MIL_FACAS" -> {
                val alvos = campoRival.filter { podeSerAlvoDeEfeito(it) }
                val alvo = alvos.getOrNull(indiceAlvo.coerceIn(0, alvos.lastIndex)) ?: alvos.first()
                destruirMonstro(alvo, doJogador = !paraJogador, destruidoPeloOponente = true)
                "Mil Facas ativada com Mago Negro! ${alvo.cartaBase.nome} de $nomeRival foi destruído!"
            }
            "MAGIA_EXPLOSAO_BRANCA" -> {
                val destruidos = aplicarRaigekiTodos(contraOponente = paraJogador)
                campoProprio.filter { !it.oculto && it.cartaBase.id == 13 }.forEach { it.bloqueadoAtacarNesteTurno = true }
                val nomes = destruidos.joinToString(", ") { it.cartaBase.nome }
                "Explosão Branca de Destruição ativada! Todos os monstros de $nomeRival foram destruídos: $nomes! Dragões Brancos não podem atacar neste turno."
            }
            "MAGIA_BOLA_FOGO_INFERNAL" -> {
                val dragaoNegro = campoProprio.first { !it.oculto && it.cartaBase.id == 8 }
                dragaoNegro.bloqueadoAtacarNesteTurno = true
                aplicarDanoLp(paraJogador = !paraJogador, dano = 2400)
                val lpDef = if (paraJogador) lpOponente else lpJogador
                "Bola de Fogo Infernal ativada! Causou 2400 de dano direto a $nomeRival (LP: $lpDef)! Dragão Negro de Olhos Vermelhos não pode atacar neste turno."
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
            val destruidos = campoRival.filter { !it.ehMensagemEspiritualMonstro }.toList()
            destruidos.forEach { destruirMonstro(it, doJogador = !paraJogador, destruidoPeloOponente = true) }
            val nomes = destruidos.joinToString(", ") { it.cartaBase.nome }
            val msg = if (destruidos.isNotEmpty()) {
                "Sucesso na moeda do Mago do Tempo! Todos os monstros do oponente foram destruídos: $nomes!"
            } else {
                "Sucesso na moeda do Mago do Tempo, mas o oponente não tinha monstros em campo."
            }
            return ResultadoAcaoYugioh(true, msg, somAplausos = true, somPositivo = true)
        } else {
            val proprios = campoProprio.filter { !it.ehMensagemEspiritualMonstro }.toList()
            // Regra oficial: metade da soma do ATK dos monstros destruídos que estavam FACE PARA CIMA
            val danoTotal = proprios.filter { !it.oculto }.sumOf { it.atkAtual } / 2
            proprios.forEach { destruirMonstro(it, doJogador = paraJogador, destruidoPeloOponente = false) }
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
            destruirMonstro(alvo, doJogador = !paraJogador, destruidoPeloOponente = true)
            ResultadoAcaoYugioh(true, "Dragão Revólver acertou $caras de 3 moedas e destruiu ${alvo.cartaBase.nome}!", somPositivo = true)
        } else {
            ResultadoAcaoYugioh(true, "Dragão Revólver tirou apenas $caras cara(s) em 3 moedas e o disparo falhou.")
        }
    }

    /**
     * Efeito oficial de Diabound Kernel (1x por turno):
     * Escolhe 1 monstro face para cima do oponente; ele perde ATK igual ao ATK atual de Diabound
     * até o final do turno, e Diabound Kernel é banido até a Fase de Espera (Standby Phase) do próximo turno.
     */
    fun usarEfeitoDiaboundKernel(paraJogador: Boolean, indiceAlvo: Int = 0): ResultadoAcaoYugioh {
        if (dueloEncerrado) return ResultadoAcaoYugioh(false, "O duelo já foi encerrado.")
        if (paraJogador != vezDoJogador) return ResultadoAcaoYugioh(false, "Aguarde o seu turno.")
        if (faseAtual != FaseTurnoYugioh.FASE_PRINCIPAL) {
            return ResultadoAcaoYugioh(false, "O efeito de Diabound Kernel deve ser ativado na Fase Principal.")
        }
        val campoProprio = if (paraJogador) monstrosJogador else monstrosOponente
        val campoRival = if (paraJogador) monstrosOponente else monstrosJogador
        val tempBanidos = if (paraJogador) monstrosBanidosTemporariosJogador else monstrosBanidosTemporariosOponente
        val diabound = campoProprio.firstOrNull { !it.oculto && it.cartaBase.codigoEfeito == "DIABOUND" }
            ?: return ResultadoAcaoYugioh(false, "Diabound Kernel precisa estar face para cima no campo.")
        if (diabound.usouEfeitoNesteTurno) {
            return ResultadoAcaoYugioh(false, "O efeito de Diabound Kernel só pode ser usado uma vez por turno.")
        }
        val alvos = campoRival.filter { !it.oculto && podeSerAlvoDeEfeito(it) }
        if (alvos.isEmpty()) {
            return ResultadoAcaoYugioh(false, "Não há monstros face para cima do oponente elegíveis para o efeito de Diabound Kernel.")
        }
        val alvo = alvos.getOrNull(indiceAlvo.coerceIn(0, alvos.lastIndex)) ?: alvos.first()
        val reducao = diabound.atkAtual
        alvo.bonusTemporarioAtkFimTurno -= reducao
        diabound.usouEfeitoNesteTurno = true
        campoProprio.remove(diabound)
        limparEquipamentoNecrofearVinculado(diabound)
        tempBanidos.add(diabound)
        recalcularEfeitosContinuos()
        return ResultadoAcaoYugioh(
            sucesso = true,
            mensagem = "Efeito de Diabound Kernel ativado! ${alvo.cartaBase.nome} perdeu $reducao de ATK até o final do turno (${alvo.atkAtual} ATK), e Diabound Kernel foi banido até a próxima Fase de Espera!",
            somPositivo = true
        )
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
        val outros = campoProprio.filter { it !== obelisco && !it.ehMensagemEspiritualMonstro }
        if (outros.size < 2) {
            return ResultadoAcaoYugioh(false, "Regra oficial: Obelisco exige tributar 2 outros monstros seus para destruir todos os monstros do oponente.")
        }
        val destruiveisRival = campoRival.filter { !it.ehMensagemEspiritualMonstro }.toList()
        if (destruiveisRival.isEmpty()) {
            return ResultadoAcaoYugioh(false, "O oponente não tem monstros para destruir.")
        }
        val sacrificios = outros.take(2)
        sacrificios.forEach { destruirMonstro(it, doJogador = paraJogador, destruidoPeloOponente = false) }
        destruiveisRival.forEach { destruirMonstro(it, doJogador = !paraJogador, destruidoPeloOponente = true) }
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
        destruirMonstro(alvo, doJogador = !paraJogador, destruidoPeloOponente = true)
        return ResultadoAcaoYugioh(
            true,
            "Chama Fênix de Rá! Pagou 1000 LP e destruiu ${alvo.cartaBase.nome}!",
            somPositivo = true
        )
    }

    /**
     * Efeito oficial de Herói Elemental Trovão Gigante (1x por turno):
     * Descarta 1 carta da mão para destruir 1 monstro face para cima do oponente com ATK original menor que o ATK atual de Trovão Gigante.
     */
    fun usarEfeitoTrovaoGigante(paraJogador: Boolean, indiceAlvo: Int = 0): ResultadoAcaoYugioh {
        if (dueloEncerrado) return ResultadoAcaoYugioh(false, "O duelo já foi encerrado.")
        if (paraJogador != vezDoJogador) return ResultadoAcaoYugioh(false, "Aguarde o seu turno.")
        if (faseAtual != FaseTurnoYugioh.FASE_PRINCIPAL) {
            return ResultadoAcaoYugioh(false, "O efeito de Trovão Gigante só pode ser ativado na Fase Principal.")
        }
        val campoProprio = if (paraJogador) monstrosJogador else monstrosOponente
        val campoRival = if (paraJogador) monstrosOponente else monstrosJogador
        val mao = if (paraJogador) maoJogador else maoOponente
        val cemProprio = if (paraJogador) cemiterioJogador else cemiterioOponente
        val trovao = campoProprio.firstOrNull { !it.oculto && it.cartaBase.codigoEfeito == "TROVAO_GIGANTE" }
            ?: return ResultadoAcaoYugioh(false, "Herói Elemental Trovão Gigante precisa estar face para cima no campo.")
        if (trovao.usouEfeitoNesteTurno) {
            return ResultadoAcaoYugioh(false, "O efeito de Trovão Gigante só pode ser usado uma vez por turno.")
        }
        if (mao.isEmpty()) {
            return ResultadoAcaoYugioh(false, "Trovão Gigante exige descartar 1 carta da sua mão.")
        }
        val alvos = campoRival.filter { !it.oculto && podeSerAlvoDeEfeito(it) && it.cartaBase.atk < trovao.atkAtual }
        if (alvos.isEmpty()) {
            return ResultadoAcaoYugioh(false, "Não há monstros face para cima do oponente com ATK original menor que ${trovao.atkAtual}.")
        }
        val descartada = mao.removeAt(mao.lastIndex)
        cemProprio.add(descartada)
        ajustarSelecaoMao(paraJogador)
        trovao.usouEfeitoNesteTurno = true
        val alvo = alvos.getOrNull(indiceAlvo.coerceIn(0, alvos.lastIndex)) ?: alvos.first()
        destruirMonstro(alvo, doJogador = !paraJogador, destruidoPeloOponente = true)
        return ResultadoAcaoYugioh(
            true,
            "Efeito de Trovão Gigante! Descartou ${descartada.nome} e destruiu ${alvo.cartaBase.nome}!",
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
        ataqueDiretoToon: Boolean = false,
        resultadoMoedaSantuario: Boolean? = null
    ): ResultadoAtaqueYugioh {
        return resolverAtaqueUnificado(
            atacanteEhJogador = true,
            atacante = mJog,
            alvoEspecifico = alvo,
            ataqueDiretoToon = ataqueDiretoToon,
            resultadoMoedaSantuario = resultadoMoedaSantuario
        )
    }

    fun resolverAtaqueOponente(
        mIa: MonstroEmCampoYugioh,
        alvo: MonstroEmCampoYugioh? = null,
        ataqueDiretoToon: Boolean = false,
        resultadoMoedaSantuario: Boolean? = null
    ): ResultadoAtaqueYugioh {
        return resolverAtaqueUnificado(
            atacanteEhJogador = false,
            atacante = mIa,
            alvoEspecifico = alvo,
            ataqueDiretoToon = ataqueDiretoToon,
            resultadoMoedaSantuario = resultadoMoedaSantuario
        )
    }

    private fun resolverAtaqueUnificado(
        atacanteEhJogador: Boolean,
        atacante: MonstroEmCampoYugioh,
        alvoEspecifico: MonstroEmCampoYugioh?,
        ataqueDiretoToon: Boolean,
        resultadoMoedaSantuario: Boolean? = null
    ): ResultadoAtaqueYugioh {
        val campoAtacante = if (atacanteEhJogador) monstrosJogador else monstrosOponente
        val campoDefensor = if (atacanteEhJogador) monstrosOponente else monstrosJogador
        val zonasDefensor = if (atacanteEhJogador) zonasMagiaArmadilhaOponente else zonasMagiaArmadilhaJogador
        val cemiterioDefensor = if (atacanteEhJogador) cemiterioOponente else cemiterioJogador
        val maoDefensor = if (atacanteEhJogador) maoOponente else maoJogador
        val nomeDefensor = if (atacanteEhJogador) nomeOponente else nomeJogador

        if (!campoAtacante.contains(atacante) || atacante.ehMensagemEspiritualMonstro) {
            return ResultadoAtaqueYugioh(false, "Monstro atacante não pode declarar ataque.")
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
        val defensoresAtacaveisPre = campoDefensor.filter { !it.ehMensagemEspiritualMonstro }
        if (atacante.cartaBase.codigoEfeito == "BUSTER_DESTRUIDOR_DRAGOES" && defensoresAtacaveisPre.isEmpty()) {
            return ResultadoAtaqueYugioh(false, "Regra oficial: Buster Blader, o Espadachim Destruidor de Dragões não pode atacar diretamente.")
        }
        // Regras oficiais de Monstros Toon clássicos: enjoo de invocação e custo de 500 LP para atacar
        if (atacante.cartaBase.ehToon) {
            if (atacante.invocadoNesteTurno) {
                return ResultadoAtaqueYugioh(false, "Regra oficial Toon: ${atacante.cartaBase.nome} não pode atacar no turno em que foi invocado.")
            }
            val lpAtacante = if (atacanteEhJogador) lpJogador else lpOponente
            if (lpAtacante < 500) {
                return ResultadoAtaqueYugioh(false, "Regra oficial Toon: você precisa pagar 500 LP para declarar ataque com ${atacante.cartaBase.nome}, mas tem apenas $lpAtacante LP.")
            }
        }

        faseAtual = FaseTurnoYugioh.FASE_BATALHA
        atacante.jaAtacouNesteTurno = true
        val prefixos = mutableListOf<String>()

        if (atacante.cartaBase.ehToon) {
            aplicarDanoLp(paraJogador = atacanteEhJogador, dano = 500)
            prefixos.add("Custo Toon: pagos 500 LP para declarar ataque com ${atacante.cartaBase.nome}.")
        }

        // Efeito de Diabound Kernel ao declarar ataque (+600 ATK)
        if (!atacante.oculto && atacante.cartaBase.codigoEfeito == "DIABOUND") {
            atacante.modificadorPermanenteAtk += 600
            recalcularEfeitosContinuos()
            prefixos.add("Efeito de Diabound Kernel: ganhou 600 de Ataque ao atacar (${atacante.atkAtual} ATK)!")
        }

        // Efeito oficial de Santuário Negro (Dark Sanctuary) do defensor ao declarar ataque:
        // Gira moeda; se sair cara, nega o ataque e causa metade do ATK do atacante como dano ao atacante!
        val campoMagiaDefensor = if (atacanteEhJogador) magiaCampoOponente else magiaCampoJogador
        if (campoMagiaDefensor?.codigoEfeito == "MAGIA_SANTUARIO_NEGRO") {
            val deuCara = resultadoMoedaSantuario ?: Random.nextBoolean()
            if (deuCara) {
                val danoSantuario = atacante.atkAtual / 2
                aplicarDanoLp(paraJogador = atacanteEhJogador, dano = danoSantuario)
                verificarFimDeDuelo()
                val lpAtk = if (atacanteEhJogador) lpJogador else lpOponente
                return ResultadoAtaqueYugioh(
                    sucesso = true,
                    mensagem = "Santuário Negro de $nomeDefensor tirou cara na moeda! O ataque de ${atacante.cartaBase.nome} foi anulado e causou $danoSantuario de dano (LP: $lpAtk)!",
                    somPositivo = !atacanteEhJogador,
                    somNegativo = atacanteEhJogador
                )
            } else {
                prefixos.add("Santuário Negro de $nomeDefensor tirou coroa na moeda e o ataque prosseguiu.")
            }
        }

        // Verifica Armadilhas de resposta a ataque do defensor (respeitando Jinzo, turnoColocada < turnoNumero e elegibilidade real de cada armadilha)
        val temJinzo = temJinzoEmCampo()
        var metadePorParedeEspelhos = false
        if (temJinzo && zonasDefensor.any { it.carta.tipo == TipoCartaYugioh.ARMADILHA }) {
            prefixos.add("Efeito contínuo de Jinzo ativo: armadilhas anuladas!")
        } else if (!temJinzo) {
            // 1. Armadilhas reativas ocultas elegíveis baixadas em turno anterior (nunca trava em carta inelegível na Zona 1!)
            val temTributoTrevasVirus = campoDefensor.any { !it.ehMensagemEspiritualMonstro && it.cartaBase.ehTrevas && it.atkAtual <= 1000 }
            val armAtivavel = zonasDefensor.firstOrNull { z ->
                z.oculta &&
                    z.carta.tipo == TipoCartaYugioh.ARMADILHA &&
                    z.turnoColocada < turnoNumero &&
                    when (z.carta.codigoEfeito) {
                        "ARM_FORCA_ESPELHO" -> true
                        "ARM_CILINDRO" -> podeSerAlvoDeEfeito(atacante)
                        "ARM_VIRUS_KAIBA" -> temTributoTrevasVirus && atacante.atkAtual >= 1500
                        "ARM_MASCARA_FRAQUEZA" -> podeSerAlvoDeEfeito(atacante)
                        "ARM_PAREDE" -> true
                        else -> false
                    }
            }
            if (armAtivavel != null) {
                when (armAtivavel.carta.codigoEfeito) {
                    "ARM_FORCA_ESPELHO" -> {
                        zonasDefensor.remove(armAtivavel)
                        cemiterioDefensor.add(armAtivavel.carta)
                        val atacantesEmAtaque = campoAtacante.filter { !it.ehMensagemEspiritualMonstro && it.emAtaque }.toList()
                        atacantesEmAtaque.forEach { destruirMonstro(it, doJogador = atacanteEhJogador, destruidoPeloOponente = true) }
                        val nomes = atacantesEmAtaque.joinToString(", ") { it.cartaBase.nome }
                        verificarFimDeDuelo()
                        return ResultadoAtaqueYugioh(
                            sucesso = true,
                            mensagem = "$nomeDefensor ativou Força Espelho! Todos os monstros em Ataque foram destruídos: $nomes!",
                            somPositivo = !atacanteEhJogador,
                            somNegativo = atacanteEhJogador
                        )
                    }
                    "ARM_CILINDRO" -> {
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
                    "ARM_VIRUS_KAIBA" -> {
                        val resVirus = ativarVirusEsmagadorDeCartas(paraJogador = !atacanteEhJogador)
                        if (resVirus.sucesso && !campoAtacante.contains(atacante)) {
                            return ResultadoAtaqueYugioh(
                                sucesso = true,
                                mensagem = "$nomeDefensor respondeu com ${resVirus.mensagem}",
                                somPositivo = !atacanteEhJogador,
                                somNegativo = atacanteEhJogador
                            )
                        } else if (resVirus.sucesso) {
                            prefixos.add(resVirus.mensagem)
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
                        prefixos.add("Parede de Espelhos de $nomeDefensor foi ativada e cortou o ATK de ${atacante.cartaBase.nome} pela metade durante o cálculo de dano!")
                    }
                }
            }
            // 2. Parede de Espelhos já face para cima também aplica metade do ATK (mesmo se outra armadilha não-canceladora ativou)
            if (!metadePorParedeEspelhos && zonasDefensor.any { !it.oculta && it.carta.codigoEfeito == "ARM_PAREDE" }) {
                metadePorParedeEspelhos = true
                prefixos.add("Parede de Espelhos ativa de $nomeDefensor cortou o ATK de ${atacante.cartaBase.nome} pela metade durante o cálculo de dano!")
            }
        }

        // Verifica se é ataque direto (campo rival sem monstros atacáveis — Mensagens Espirituais na Zona de Monstros NÃO bloqueiam ataque direto!)
        val defensoresAtacaveis = campoDefensor.filter { !it.ehMensagemEspiritualMonstro }
        val toonsRivaisFaceUp = defensoresAtacaveis.filter { !it.oculto && it.cartaBase.ehToon }
        val podeAtaqueDiretoToon = ataqueDiretoToon &&
            atacante.cartaBase.ehToon &&
            temMundoToonAtivo(doJogador = atacanteEhJogador) &&
            toonsRivaisFaceUp.isEmpty()

        val defensor: MonstroEmCampoYugioh? = if (podeAtaqueDiretoToon || defensoresAtacaveis.isEmpty()) {
            null
        } else if (atacante.cartaBase.ehToon && toonsRivaisFaceUp.isNotEmpty()) {
            // Regra oficial Toon: se o oponente controla um monstro Toon, deve atacar um monstro Toon
            if (alvoEspecifico != null && alvoEspecifico in toonsRivaisFaceUp) alvoEspecifico else toonsRivaisFaceUp.first()
        } else if (alvoEspecifico != null && alvoEspecifico in defensoresAtacaveis) {
            alvoEspecifico
        } else {
            defensoresAtacaveis.firstOrNull()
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
                    destruirMonstro(defensor, doJogador = !atacanteEhJogador, destruidoPeloOponente = true)
                    val txtNecro = if (defensor.cartaBase.codigoEfeito == "NECROFEAR") {
                        " Necrofear das Trevas foi destruída por carta do oponente e ativará seu efeito de posse na Fase Final!"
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
                    destruirMonstro(atacante, doJogador = atacanteEhJogador, destruidoPeloOponente = true)
                    val lpAtk = if (atacanteEhJogador) lpJogador else lpOponente
                    ResultadoAtaqueYugioh(
                        sucesso = true,
                        mensagem = "$prefixoTxt${atacante.cartaBase.nome} ($atkCalculo ATK) foi superado por ${defensor.cartaBase.nome} (${defensor.atkAtual} ATK), foi destruído e causou $dif de dano de recuo! LP: $lpAtk.",
                        somPositivo = !atacanteEhJogador,
                        somNegativo = atacanteEhJogador
                    )
                }
                else -> {
                    destruirMonstro(atacante, doJogador = atacanteEhJogador, destruidoPeloOponente = true)
                    destruirMonstro(defensor, doJogador = !atacanteEhJogador, destruidoPeloOponente = true)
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
                    destruirMonstro(defensor, doJogador = !atacanteEhJogador, destruidoPeloOponente = true)
                    val txtNecro = if (defensor.cartaBase.codigoEfeito == "NECROFEAR") {
                        " Necrofear das Trevas foi destruída por carta do oponente e ativará seu efeito de posse na Fase Final!"
                    } else ""
                    val ehPerfurante = atacante.cartaBase.codigoEfeito in setOf("CYBER_END_DRAGON", "BUSTER_DESTRUIDOR_DRAGOES")
                    if (ehPerfurante) {
                        val difPerf = atkCalculo - defensor.defAtual
                        val (danoPerf, txtKuriboh) = aplicarDanoBatalhaNoDefensor(difPerf)
                        val lpDef = if (atacanteEhJogador) lpOponente else lpJogador
                        ResultadoAtaqueYugioh(
                            sucesso = true,
                            mensagem = "$prefixoTxt$revTxt${atacante.cartaBase.nome} ($atkCalculo ATK) destruiu ${defensor.cartaBase.nome} em Defesa (${defensor.defAtual} DEF) causando $danoPerf de dano perfurante!$txtKuriboh$txtNecro LP de $nomeDefensor: $lpDef.",
                            somPositivo = atacanteEhJogador,
                            somNegativo = !atacanteEhJogador
                        )
                    } else {
                        ResultadoAtaqueYugioh(
                            sucesso = true,
                            mensagem = "$prefixoTxt$revTxt${atacante.cartaBase.nome} ($atkCalculo ATK) destruiu ${defensor.cartaBase.nome} em Defesa (${defensor.defAtual} DEF), sem dano aos LP!$txtNecro",
                            somPositivo = atacanteEhJogador,
                            somNegativo = !atacanteEhJogador
                        )
                    }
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
     * Retorna as receitas de Fusão executáveis no momento com Polimerização:
     * exige Polimerização na mão, a Fusão no Deck Adicional, os materiais exatos (por ID e/ou Tipo)
     * e ao menos 1 zona de monstro livre após o envio dos materiais.
     */
    fun obterFusoesPossiveis(paraJogador: Boolean): List<ReceitaFusaoYugioh> {
        val mao = if (paraJogador) maoJogador else maoOponente
        val campo = if (paraJogador) monstrosJogador else monstrosOponente
        val extra = if (paraJogador) extraDeckJogador else extraDeckOponente

        if (mao.none { it.codigoEfeito == "MAGIA_POLIMERIZACAO" }) return emptyList()

        val cartasCampo = campo.filter { !it.ehMensagemEspiritualMonstro }.map { it.cartaBase }
        val cartasMao = mao.filter { it.tipo == TipoCartaYugioh.MONSTRO }
        val limZonas = limiteZonasMonstro(paraJogador)
        val resultado = mutableListOf<ReceitaFusaoYugioh>()

        for (rec in CatalogoFusoesYugioh.receitas) {
            if (extra.none { it.id == rec.idMonstroFusao }) continue
            val copiaCampo = cartasCampo.toMutableList()
            val copiaMao = cartasMao.toMutableList()
            var usadosDoCampo = 0
            var compativel = true

            for (idMat in rec.idsMateriaisExigidos) {
                val idxC = copiaCampo.indexOfFirst { it.id == idMat }
                if (idxC >= 0) {
                    copiaCampo.removeAt(idxC)
                    usadosDoCampo++
                } else {
                    val idxM = copiaMao.indexOfFirst { it.id == idMat }
                    if (idxM >= 0) {
                        copiaMao.removeAt(idxM)
                    } else {
                        compativel = false
                        break
                    }
                }
            }
            if (compativel) {
                for (tipoMat in rec.tiposMateriaisExigidos) {
                    val idxC = copiaCampo.indexOfFirst { it.tipoMonstro == tipoMat }
                    if (idxC >= 0) {
                        copiaCampo.removeAt(idxC)
                        usadosDoCampo++
                    } else {
                        val idxM = copiaMao.indexOfFirst { it.tipoMonstro == tipoMat }
                        if (idxM >= 0) {
                            copiaMao.removeAt(idxM)
                        } else {
                            compativel = false
                            break
                        }
                    }
                }
            }
            val monstrosAposMateriais = campo.size - usadosDoCampo
            if (compativel && monstrosAposMateriais < limZonas) {
                resultado.add(rec)
            }
        }
        return resultado
    }

    fun obterFusoesPossiveisJogador(): List<ReceitaFusaoYugioh> = obterFusoesPossiveis(paraJogador = true)

    /**
     * Receitas de Fusão do tipo Dragão executáveis com Espelho do Dragão (banindo materiais do campo ou Cemitério).
     */
    fun obterFusoesEspelhoDoDragaoPossiveis(paraJogador: Boolean): List<ReceitaFusaoYugioh> {
        val campo = if (paraJogador) monstrosJogador else monstrosOponente
        val cemiterio = if (paraJogador) cemiterioJogador else cemiterioOponente
        val extra = if (paraJogador) extraDeckJogador else extraDeckOponente
        val limZonas = limiteZonasMonstro(paraJogador)

        val cartasCampo = campo.filter { !it.ehMensagemEspiritualMonstro }.map { it.cartaBase }
        val cartasCem = cemiterio.filter { it.tipo == TipoCartaYugioh.MONSTRO }
        val resultado = mutableListOf<ReceitaFusaoYugioh>()

        for (rec in CatalogoFusoesYugioh.receitas) {
            val fusao = extra.firstOrNull { it.id == rec.idMonstroFusao } ?: continue
            if (fusao.tipoMonstro != TipoMonstroYugioh.DRAGAO) continue
            val copiaCem = cartasCem.toMutableList()
            val copiaCampo = cartasCampo.toMutableList()
            var usadosDoCampo = 0
            var compativel = true

            for (idMat in rec.idsMateriaisExigidos) {
                val idxG = copiaCem.indexOfFirst { it.id == idMat }
                if (idxG >= 0) {
                    copiaCem.removeAt(idxG)
                } else {
                    val idxC = copiaCampo.indexOfFirst { it.id == idMat }
                    if (idxC >= 0) {
                        copiaCampo.removeAt(idxC)
                        usadosDoCampo++
                    } else {
                        compativel = false
                        break
                    }
                }
            }
            if (compativel) {
                for (tipoMat in rec.tiposMateriaisExigidos) {
                    val idxG = copiaCem.indexOfFirst { it.tipoMonstro == tipoMat }
                    if (idxG >= 0) {
                        copiaCem.removeAt(idxG)
                    } else {
                        val idxC = copiaCampo.indexOfFirst { it.tipoMonstro == tipoMat }
                        if (idxC >= 0) {
                            copiaCampo.removeAt(idxC)
                            usadosDoCampo++
                        } else {
                            compativel = false
                            break
                        }
                    }
                }
            }
            if (compativel && (campo.size - usadosDoCampo) < limZonas) {
                resultado.add(rec)
            }
        }
        return resultado
    }

    private fun executarFusaoEspelhoDoDragao(
        paraJogador: Boolean,
        receita: ReceitaFusaoYugioh,
        emAtaque: Boolean = true
    ): String {
        val campo = if (paraJogador) monstrosJogador else monstrosOponente
        val cemiterio = if (paraJogador) cemiterioJogador else cemiterioOponente
        val banidas = if (paraJogador) cartasBanidasJogador else cartasBanidasOponente
        val extra = if (paraJogador) extraDeckJogador else extraDeckOponente
        val invocadosCorretamente = if (paraJogador) idsExtraDeckInvocadosCorretamenteJogador else idsExtraDeckInvocadosCorretamenteOponente

        val nomesBanidos = mutableListOf<String>()
        for (idMat in receita.idsMateriaisExigidos) {
            val noCem = cemiterio.firstOrNull { it.id == idMat }
            if (noCem != null) {
                cemiterio.remove(noCem)
                banidas.add(noCem)
                nomesBanidos.add(noCem.nome)
            } else {
                val emCampo = campo.first { !it.ehMensagemEspiritualMonstro && it.cartaBase.id == idMat }
                campo.remove(emCampo)
                limparEquipamentoNecrofearVinculado(emCampo)
                banidas.add(emCampo.cartaBase)
                nomesBanidos.add(emCampo.cartaBase.nome)
            }
        }
        for (tipoMat in receita.tiposMateriaisExigidos) {
            val noCem = cemiterio.firstOrNull { it.tipo == TipoCartaYugioh.MONSTRO && it.tipoMonstro == tipoMat }
            if (noCem != null) {
                cemiterio.remove(noCem)
                banidas.add(noCem)
                nomesBanidos.add(noCem.nome)
            } else {
                val emCampo = campo.first { !it.ehMensagemEspiritualMonstro && it.cartaBase.tipoMonstro == tipoMat }
                campo.remove(emCampo)
                limparEquipamentoNecrofearVinculado(emCampo)
                banidas.add(emCampo.cartaBase)
                nomesBanidos.add(emCampo.cartaBase.nome)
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
            oculto = false,
            invocadoNesteTurno = true,
            mudouPosicaoNesteTurno = true,
            invocadoEspecialmente = true
        )
        campo.add(monstroFusao)
        recalcularEfeitosContinuos()
        val txtSlifer = verificarEfeitoSliferOponenteNaInvocacao(monstroFusao, paraJogador)
        return "Espelho do Dragão ativado! Baniu ${nomesBanidos.joinToString(" + ")} e Invocou por Fusão ${cartaFusao.nome} (${monstroFusao.atkAtual} ATK)!$txtSlifer"
    }

    /**
     * Invocação-Fusão oficial:
     * - Consome Polimerização + materiais exatos da mão/campo (por ID e/ou Tipo)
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
            val emCampo = campo.firstOrNull { !it.ehMensagemEspiritualMonstro && it.cartaBase.id == idMat }
            if (emCampo != null) {
                campo.remove(emCampo)
                limparEquipamentoNecrofearVinculado(emCampo)
                cemiterio.add(emCampo.cartaBase)
                nomesMateriais.add(emCampo.cartaBase.nome)
            } else {
                val naMao = mao.first { it.id == idMat }
                mao.remove(naMao)
                cemiterio.add(naMao)
                nomesMateriais.add(naMao.nome)
            }
        }
        for (tipoMat in receita.tiposMateriaisExigidos) {
            val emCampo = campo.firstOrNull { !it.ehMensagemEspiritualMonstro && it.cartaBase.tipoMonstro == tipoMat }
            if (emCampo != null) {
                campo.remove(emCampo)
                limparEquipamentoNecrofearVinculado(emCampo)
                cemiterio.add(emCampo.cartaBase)
                nomesMateriais.add(emCampo.cartaBase.nome)
            } else {
                val naMao = mao.first { it.tipo == TipoCartaYugioh.MONSTRO && it.tipoMonstro == tipoMat }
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

        // 4. Tabuleiro do Destino (Destiny Board) JÁ ATIVO face para cima do oponente puxa a próxima carta real de Mensagem Espiritual (I -> N -> A -> L) da mão ou do Deck!
        if (!temJinzoEmCampo()) {
            val donoTabuleiroEhJogador = !vezDoJogador
            val tabuleiroAtivo = zonasInimigas.firstOrNull {
                !it.oculta && it.carta.codigoEfeito == "ARM_DESTINO_BAKURA"
            }
            if (tabuleiroAtivo != null) {
                val maoDono = if (donoTabuleiroEhJogador) maoJogador else maoOponente
                val deckDono = if (donoTabuleiroEhJogador) deckJogador else deckOponente
                val campoMonstrosDono = if (donoTabuleiroEhJogador) monstrosJogador else monstrosOponente
                val campoMagiaDono = if (donoTabuleiroEhJogador) magiaCampoJogador else magiaCampoOponente
                val nomeDono = if (donoTabuleiroEhJogador) nomeJogador else nomeOponente

                val idsJaEmCampo = (zonasInimigas.filter { !it.oculta && it.carta.ehMensagemEspiritual }.map { it.carta.id } +
                    campoMonstrosDono.filter { it.ehMensagemEspiritualMonstro }.map { it.cartaBase.id }).toSet()
                val ordemMensagens = listOf(70 to "I", 71 to "N", 72 to "A", 73 to "L")
                val proxima = ordemMensagens.firstOrNull { (idMsg, _) -> idMsg !in idsJaEmCampo }

                if (proxima != null) {
                    val (idProxima, letraProxima) = proxima
                    val cartaNaMao = maoDono.firstOrNull { it.id == idProxima }
                    val cartaNoDeck = if (cartaNaMao == null) deckDono.firstOrNull { it.id == idProxima } else null
                    val cartaReal = cartaNaMao ?: cartaNoDeck

                    if (cartaReal == null) {
                        eventos.add("Tabuleiro do Destino de $nomeDono não pôde colocar Mensagem Espiritual $letraProxima pois essa carta não está na mão nem no Deck.")
                    } else {
                        val santuarioAtivo = campoMagiaDono?.codigoEfeito == "MAGIA_SANTUARIO_NEGRO"
                        val temZonaBackrow = zonasInimigas.size < MAX_ZONAS_MAGIA_ARMADILHA
                        val temZonaMonstro = campoMonstrosDono.size < limiteZonasMonstro(donoTabuleiroEhJogador)

                        val colocarEmMonstro = (santuarioAtivo && temZonaMonstro) || (!temZonaBackrow && temZonaMonstro)
                        val colocarEmBackrow = !colocarEmMonstro && temZonaBackrow

                        if (!colocarEmMonstro && !colocarEmBackrow) {
                            eventos.add("Tabuleiro do Destino de $nomeDono não pôde colocar Mensagem Espiritual $letraProxima pois todas as zonas do campo estão ocupadas.")
                        } else {
                            if (cartaNaMao != null) {
                                maoDono.remove(cartaNaMao)
                                ajustarSelecaoMao(donoTabuleiroEhJogador)
                            } else if (cartaNoDeck != null) {
                                deckDono.remove(cartaNoDeck)
                                deckDono.shuffle(Random(System.nanoTime()))
                            }

                            val localTexto = if (colocarEmMonstro) {
                                campoMonstrosDono.add(
                                    MonstroEmCampoYugioh(
                                        cartaBase = cartaReal,
                                        atkAtual = 0,
                                        defAtual = 0,
                                        emAtaque = true,
                                        oculto = false,
                                        ehMensagemEspiritualMonstro = true
                                    )
                                )
                                if (santuarioAtivo) "na Zona de Monstros (via Santuário Negro)" else "na Zona de Monstros (regra Speed Duel)"
                            } else {
                                zonasInimigas.add(
                                    CartaBackrowEmCampoYugioh(
                                        carta = cartaReal,
                                        oculta = false,
                                        turnoColocada = turnoNumero
                                    )
                                )
                                "na Zona de Magia e Armadilha"
                            }

                            val totalLetras = contarLetrasDestinoEmCampo(doJogador = donoTabuleiroEhJogador)
                            tabuleiroAtivo.contadorProgresso = totalLetras
                            val letrasTexto = obterLetrasDestinoEmCampoTexto(doJogador = donoTabuleiroEhJogador)
                            val origemTexto = if (cartaNaMao != null) "da mão" else "do Deck"
                            eventos.add("Tabuleiro do Destino de $nomeDono colocou a carta real ${cartaReal.nome} ($origemTexto) $localTexto: $letrasTexto ($totalLetras de 5)!")

                            if (totalLetras >= 5) {
                                dueloEncerrado = true
                                vencedorDuelo = nomeDono
                                motivoFimDuelo = "Vitória pelo Tabuleiro do Destino! $nomeDono reuniu no campo Tabuleiro do Destino e as 4 cartas reais Mensagem Espiritual I, N, A e L (F-I-N-A-L)!"
                                return ResultadoAcaoYugioh(true, eventos.joinToString(" "))
                            }
                        }
                    }
                }
            }
        }

        // 5. Efeito oficial de Necrofear das Trevas na Fase Final (se foi destruída na Zona de Monstros por carta do oponente neste turno)
        for (donoEhJog in listOf(true, false)) {
            val disparou = if (donoEhJog) necrofearDestruidaPeloOponenteJogador else necrofearDestruidaPeloOponenteOponente
            if (!disparou) continue
            if (donoEhJog) necrofearDestruidaPeloOponenteJogador = false else necrofearDestruidaPeloOponenteOponente = false

            val cemDono = if (donoEhJog) cemiterioJogador else cemiterioOponente
            val zonasDono = if (donoEhJog) zonasMagiaArmadilhaJogador else zonasMagiaArmadilhaOponente
            val campoDono = if (donoEhJog) monstrosJogador else monstrosOponente
            val campoRival = if (donoEhJog) monstrosOponente else monstrosJogador
            val nomeDono = if (donoEhJog) nomeJogador else nomeOponente

            val necroNoCem = cemDono.firstOrNull { it.codigoEfeito == "NECROFEAR" } ?: continue
            if (zonasDono.size >= MAX_ZONAS_MAGIA_ARMADILHA || campoDono.size >= MAX_ZONAS_MONSTRO) continue
            val alvos = campoRival.filter { !it.oculto && podeSerAlvoDeEfeito(it) }
            if (alvos.isEmpty()) continue

            val alvo = alvos.filter { it.cartaBase.codigoEfeito != "GEARFRIED" }.maxByOrNull { it.atkAtual } ?: alvos.first()
            if (alvo.cartaBase.codigoEfeito == "GEARFRIED") {
                eventos.add("Fase Final: Necrofear das Trevas de $nomeDono tentou se equipar a Gearfried, o Cavaleiro de Ferro, mas o efeito de Gearfried destruiu o Equipamento imediatamente!")
            } else {
                cemDono.remove(necroNoCem)
                campoRival.remove(alvo)
                if (alvo.donoOriginalEhJogador == null) {
                    alvo.donoOriginalEhJogador = !donoEhJog
                }
                alvo.jaAtacouNesteTurno = false
                alvo.bloqueadoAtacarNesteTurno = false
                campoDono.add(alvo)
                zonasDono.add(
                    CartaBackrowEmCampoYugioh(
                        carta = necroNoCem,
                        oculta = false,
                        turnoColocada = turnoNumero,
                        ehEquipamentoNecrofear = true,
                        monstroAlvoEquipado = alvo
                    )
                )
                eventos.add("Fase Final — Necrofear das Trevas de $nomeDono equipou-se a ${alvo.cartaBase.nome} e tomou o controle desse monstro!")
            }
        }

        // 6. Limite de mão oficial (máximo 6 cartas na End Phase)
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
    fun iniciarProximoTurno(pagarManutencaoParede: Boolean? = null): ResultadoAcaoYugioh {
        if (dueloEncerrado) return ResultadoAcaoYugioh(false, "O duelo já foi encerrado.")

        turnoNumero++
        vezDoJogador = !vezDoJogador
        faseAtual = FaseTurnoYugioh.FASE_PRINCIPAL
        invocacoesNormaisUsadasNoTurno = 0
        limiteInvocacoesNormaisNoTurno = 1
        usouLavaGolemNoTurno = false
        sanganUsadoNesteTurnoJogador = false
        sanganUsadoNesteTurnoOponente = false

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

        // 2. Fase de Espera (Standby Phase): retorno de monstros banidos temporariamente (Diabound Kernel)
        fun retornarBanidosTemporarios(doJogador: Boolean) {
            val listaTemp = if (doJogador) monstrosBanidosTemporariosJogador else monstrosBanidosTemporariosOponente
            val campoDono = if (doJogador) monstrosJogador else monstrosOponente
            val cemDono = if (doJogador) cemiterioJogador else cemiterioOponente
            val nomeDono = if (doJogador) nomeJogador else nomeOponente
            val pendentes = listaTemp.toList()
            listaTemp.clear()
            for (m in pendentes) {
                m.usouEfeitoNesteTurno = false
                m.invocadoNesteTurno = false
                if (campoDono.size < MAX_ZONAS_MONSTRO) {
                    campoDono.add(m)
                    eventos.add("Fase de Espera: ${m.cartaBase.nome} retornou do banimento para o campo de $nomeDono (${m.atkAtual} ATK)!")
                } else {
                    cemDono.add(m.cartaBase)
                    eventos.add("Fase de Espera: não havia zona livre para ${m.cartaBase.nome} retornar, então foi enviado ao Cemitério.")
                }
            }
        }
        retornarBanidosTemporarios(doJogador = true)
        retornarBanidosTemporarios(doJogador = false)

        // 3. Fase de Espera (Standby Phase): Lava Golem (1000 de dano)
        val golemsAtivos = campoAtivo.count { !it.oculto && it.cartaBase.codigoEfeito == "LAVA_GOLEM" }
        if (golemsAtivos > 0) {
            val danoGolem = golemsAtivos * 1000
            aplicarDanoLp(paraJogador = vezDoJogador, dano = danoGolem)
            val alvoTxt = if (vezDoJogador) "Você sofreu" else "$nomeOponente sofreu"
            val lpRest = if (vezDoJogador) lpJogador else lpOponente
            eventos.add("Fase de Espera — Lava Golem: $alvoTxt $danoGolem de dano (LP: $lpRest)!")
        }

        // 4. Fase de Espera: manutenção da Parede de Espelhos (2000 LP) — não se destrói sob Jinzo!
        val zonasAtivas = if (vezDoJogador) zonasMagiaArmadilhaJogador else zonasMagiaArmadilhaOponente
        val cemiterioAtivo = if (vezDoJogador) cemiterioJogador else cemiterioOponente
        val pagarParede = pagarManutencaoParede ?: (if (vezDoJogador) manterParedeDeEspelhosJogador else false)
        val paredesAtivas = zonasAtivas.filter { !it.oculta && it.carta.codigoEfeito == "ARM_PAREDE" }.toList()
        if (!temJinzoEmCampo()) {
            for (parede in paredesAtivas) {
                val lpAtivo = if (vezDoJogador) lpJogador else lpOponente
                if (pagarParede && lpAtivo > 2000) {
                    aplicarDanoLp(paraJogador = vezDoJogador, dano = 2000)
                    eventos.add("Fase de Espera: pagos 2000 LP para manter Parede de Espelhos.")
                } else {
                    zonasAtivas.remove(parede)
                    cemiterioAtivo.add(parede.carta)
                    eventos.add("Fase de Espera: Parede de Espelhos foi destruída por não pagar o custo de 2000 LP.")
                }
            }
        }

        // 5. Fase de Espera do oponente: ativa face para cima um Tabuleiro do Destino baixado em turno anterior (letra F)
        // Assim o jogador ativo vê a Armadilha Contínua durante toda a sua Fase Principal e pode removê-la antes da End Phase!
        if (!temJinzoEmCampo()) {
            val defensorEhJog = !vezDoJogador
            val zonasDef = if (defensorEhJog) zonasMagiaArmadilhaJogador else zonasMagiaArmadilhaOponente
            val jaTemAtivo = zonasDef.any { !it.oculta && it.carta.codigoEfeito == "ARM_DESTINO_BAKURA" }
            if (!jaTemAtivo) {
                val tabOcultoIdx = zonasDef.indexOfFirst {
                    it.oculta && it.carta.codigoEfeito == "ARM_DESTINO_BAKURA" && it.turnoColocada < turnoNumero
                }
                if (tabOcultoIdx >= 0) {
                    val resAtiv = ativarArmadilhaContinua(paraJogador = defensorEhJog, indiceZona = tabOcultoIdx)
                    if (resAtiv.sucesso) {
                        eventos.add(resAtiv.mensagem)
                    }
                }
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
