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

data class CartaYugioh(
    val id: Int,
    val nome: String,
    val tipo: TipoCartaYugioh,
    val nivel: Int,
    val atk: Int,
    val def: Int,
    val codigoEfeito: String? = null,
    val descricaoEfeito: String = ""
) {
    val descricao: String get() = descricaoEfeito
    val tributosNecessarios: Int
        get() = when {
            tipo != TipoCartaYugioh.MONSTRO -> 0
            nivel <= 4 -> 0
            nivel in 5..6 -> 1
            nivel in 7..8 -> 2
            else -> 3
        }

    fun falarCompleta(): String {
        return when (tipo) {
            TipoCartaYugioh.MONSTRO -> {
                val tribTxt = when (tributosNecessarios) {
                    0 -> "Monstro de nível $nivel sem exigência de tributo."
                    1 -> "Monstro de nível $nivel exige 1 tributo na arena."
                    2 -> "Monstro lendário de nível $nivel exige 2 tributos na arena."
                    else -> "Monstro supremo de nível $nivel exige 3 tributos na arena."
                }
                val efTxt = if (descricaoEfeito.isNotBlank()) " Efeito: $descricaoEfeito." else ""
                "$nome. $tribTxt Ataque $atk, Defesa $def.$efTxt"
            }
            TipoCartaYugioh.MAGIA -> "Carta de Magia: $nome. Efeito: $descricaoEfeito"
            TipoCartaYugioh.ARMADILHA -> "Carta de Armadilha: $nome. Efeito: $descricaoEfeito"
        }
    }

    fun resumoCurto(): String {
        return when (tipo) {
            TipoCartaYugioh.MONSTRO -> "$nome ($atk ATK / $def DEF)"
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
    var usouEfeitoNesteTurno: Boolean = false
) {
    fun falarStatus(visivelParaJogador: Boolean): String {
        if (oculto && !visivelParaJogador) {
            return "Monstro oculto virado para baixo em Posição de Defesa"
        }
        val pos = if (emAtaque) "Ataque com $atkAtual pontos" else "Defesa com $defAtual pontos"
        val desc = if (oculto) " (Defesa oculta)" else ""
        return "${cartaBase.nome} em $pos$desc"
    }
}

data class DeckPredefinidoYugioh(
    val id: Int,
    val nomeDeck: String,
    val personagem: String,
    val descricao: String,
    val idsCartasPadrao: List<Int>
)

object CatalogoYugiohLuna {

    val todasAsCartas: List<CartaYugioh> = listOf(
        // Monstros Clássicos de Yugi e Joey
        CartaYugioh(1, "Mago Negro", TipoCartaYugioh.MONSTRO, 7, 2500, 2100, "MAGO_NEGRO", "O mago definitivo em termos de ataque e defesa."),
        CartaYugioh(2, "Feiticeira Negra", TipoCartaYugioh.MONSTRO, 6, 2000, 1700, "FEITICEIRA", "Ganha 300 de ataque se o Mago Negro estiver no cemitério."),
        CartaYugioh(3, "Buster Blader", TipoCartaYugioh.MONSTRO, 7, 2600, 2300, "BUSTER", "O destruidor de espadas e matador de dragões."),
        CartaYugioh(4, "Rei Caveira", TipoCartaYugioh.MONSTRO, 6, 2500, 1200, null, "Monstro com poderes das trevas e ataque devastador."),
        CartaYugioh(5, "Kuriboh", TipoCartaYugioh.MONSTRO, 1, 300, 200, "KURIBOH", "Ao receber ataque direto, anula todo o dano da batalha."),
        CartaYugioh(6, "Elfo Místico", TipoCartaYugioh.MONSTRO, 4, 800, 2000, null, "Defesa élfica ancestral quase impenetrável."),
        CartaYugioh(7, "Soldado Gigante de Pedra", TipoCartaYugioh.MONSTRO, 3, 1300, 2000, null, "Muralha rochosa intransponível."),
        CartaYugioh(8, "Dragão Negro de Olhos Vermelhos", TipoCartaYugioh.MONSTRO, 7, 2400, 2000, null, "Um dragão feroz de olhos escarlates e fogo negro."),
        CartaYugioh(9, "Espadachim das Chamas", TipoCartaYugioh.MONSTRO, 5, 1800, 1600, null, "Mestre das espadas de fogo ardente."),
        CartaYugioh(10, "Mago do Tempo", TipoCartaYugioh.MONSTRO, 2, 500, 400, "MAGO_TEMPO", "Gira a roleta do tempo: se acertar, destrói todos os monstros inimigos!"),
        CartaYugioh(11, "Gearfried, o Cavaleiro de Ferro", TipoCartaYugioh.MONSTRO, 4, 1800, 1600, null, "Guerreiro com couraça de ferro indestrutível."),
        CartaYugioh(12, "Jinzo", TipoCartaYugioh.MONSTRO, 6, 2400, 1500, "JINZO", "Anula completamente todas as armadilhas da arena!"),

        // Monstros de Kaiba
        CartaYugioh(13, "Dragão Branco de Olhos Azuis", TipoCartaYugioh.MONSTRO, 8, 3000, 2500, null, "O lendário dragão supremo de destruição pura!"),
        CartaYugioh(14, "Senhor dos Dragões", TipoCartaYugioh.MONSTRO, 4, 1200, 1100, null, "Controlador supremo das bestas aladas."),
        CartaYugioh(15, "Vorse Raider", TipoCartaYugioh.MONSTRO, 4, 1900, 1200, null, "Besta guerreira impiedosa e veloz."),
        CartaYugioh(16, "La Jinn, o Gênio Místico da Lâmpada", TipoCartaYugioh.MONSTRO, 4, 1800, 1000, null, "Gênio sombrio que ataca das sombras."),

        // Monstros de Mai Valentine e Marik
        CartaYugioh(17, "Dama Harpia", TipoCartaYugioh.MONSTRO, 4, 1300, 1400, null, "Guerreira alada ágil com garras cortantes."),
        CartaYugioh(18, "Irmãs de Harpia", TipoCartaYugioh.MONSTRO, 6, 1950, 2100, null, "Trio de harpies com ataque aéreo conjunto."),
        CartaYugioh(19, "Giga Tech Wolf", TipoCartaYugioh.MONSTRO, 4, 1200, 1400, null, "Lobo cibernético de patrulha."),
        CartaYugioh(20, "Lava Golem", TipoCartaYugioh.MONSTRO, 8, 3000, 2500, "LAVA_GOLEM", "Gigante vulcânico que queima 500 LP do oponente a cada turno!"),

        // Magias Lendárias
        CartaYugioh(21, "Buraco Negro", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_BURACO_NEGRO", "Destrói todos os monstros na arena instantaneamente!"),
        CartaYugioh(22, "Raigeki", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_RAIGEKI", "Destrói o monstro do oponente com um raio devastador!"),
        CartaYugioh(23, "Renascimento do Monstro", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_RENASCIMENTO", "Ressuscita o monstro mais forte de qualquer cemitério para a sua arena!"),
        CartaYugioh(24, "Pote da Ganância", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_POTE", "Compre 2 cartas do seu baralho imediatamente!"),
        CartaYugioh(25, "Espadas da Luz Reveladora", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_ESPADAS", "Revela monstros ocultos e impede o oponente de atacar por 2 turnos!"),
        CartaYugioh(26, "Tributo Torrencial (Magia de Inundação)", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_HINOTAMA", "Lança Chama Final de Hinotama causando 600 de dano direto!"),
        CartaYugioh(27, "Poção Suprema de Cura", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_CURA", "Recupera 1000 Pontos de Vida imediatamente!"),

        // Armadilhas Clássicas
        CartaYugioh(28, "Força Espelho (Mirror Force)", TipoCartaYugioh.ARMADILHA, 0, 0, 0, "ARM_FORCA_ESPELHO", "Quando o oponente ataca, reflete o golpe e destrói o monstro atacante!"),
        CartaYugioh(29, "Cilindro Mágico", TipoCartaYugioh.ARMADILHA, 0, 0, 0, "ARM_CILINDRO", "Bloqueia o ataque inimigo e devolve o valor de ataque como dano direto ao oponente!"),
        CartaYugioh(30, "Buraco Armadilha (Trap Hole)", TipoCartaYugioh.ARMADILHA, 0, 0, 0, "ARM_BURACO", "Destrói o monstro inimigo no momento em que ele ataca!"),
        CartaYugioh(31, "Parede de Espelhos", TipoCartaYugioh.ARMADILHA, 0, 0, 0, "ARM_PAREDE", "Corta o poder de ataque do monstro atacante pela metade!"),

        // Monstros do Pegasus e Toon World
        CartaYugioh(32, "Mundo Toon", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_MUNDO_TOON", "Abre o Mundo Toon, recupera 800 LP e fortalece seus monstros Toon!"),
        CartaYugioh(33, "Manga Ryu-Ran Toon", TipoCartaYugioh.MONSTRO, 7, 2200, 2600, null, "Dragão Toon divertido que salta do livro ilustrado."),
        CartaYugioh(34, "Crânio Invocado Toon", TipoCartaYugioh.MONSTRO, 6, 2500, 1200, null, "Versão Toon animada com raio relâmpago."),
        CartaYugioh(35, "Saggi, o Palhaço das Trevas", TipoCartaYugioh.MONSTRO, 3, 600, 1500, null, "Servo fiel de Kaiba."),

        // Monstros de Bakura (Ocultismo e Destino)
        CartaYugioh(36, "Cavaleiro Sem Cabeça", TipoCartaYugioh.MONSTRO, 4, 1450, 1700, null, "Guerreiro sombrio errante."),
        CartaYugioh(37, "Necrofear das Trevas", TipoCartaYugioh.MONSTRO, 8, 2200, 2800, "NECROFEAR", "Alma maligna que amaldiçoa e reduz em 600 pontos o ataque do adversário."),
        CartaYugioh(38, "Diabound Kernel", TipoCartaYugioh.MONSTRO, 5, 1800, 1200, "DIABOUND", "Espírito ladrão milenar que rouba 500 de poder de combate!"),
        CartaYugioh(39, "Tabuleiro do Destino (Destiny Board)", TipoCartaYugioh.ARMADILHA, 0, 0, 0, "ARM_DESTINO_BAKURA", "Armadilha sombria que sela o ataque inimigo e drena 500 LP!"),

        // Monstros e Magias de Marik (Tormento das Trevas)
        CartaYugioh(40, "Dragão Revólver", TipoCartaYugioh.MONSTRO, 7, 2600, 2200, "REVOLVER_DRAGON", "Dispara canhões de fogo e causa 500 de dano direto imediato!"),
        CartaYugioh(41, "Máscara da Fraqueza", TipoCartaYugioh.ARMADILHA, 0, 0, 0, "ARM_PAREDE", "Reduz o ataque do inimigo pela metade com feitiço sombrio."),
        CartaYugioh(42, "O Dragão Alado de Rá", TipoCartaYugioh.MONSTRO, 10, 4000, 4000, "DRAGAO_RA", "O Deus Egípcio dourado do Sol! Ataque e Defesa colossais de 4000 pontos e restaura 1000 LP!"),
        CartaYugioh(43, "Pesadelo de Marik", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_PESADELO_MARIK", "Invoca sombras do Reino das Trevas e causa 800 de dano direto!"),

        // Monstros e Magias de Kaiba (Dragões e Controle)
        CartaYugioh(44, "Dragão Branco Supremo (Fusão)", TipoCartaYugioh.MONSTRO, 12, 4500, 3800, null, "A fusão suprema dos três Dragões Brancos! Poder colossal incomparável!"),
        CartaYugioh(45, "Controlador de Inimigos (Enemy Controller)", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_CONTROLE_KAIBA", "Comando de joystick que reduz em 600 o ataque do monstro rival!"),
        CartaYugioh(46, "Vírus Esmagador de Cartas (Crush Card Virus)", TipoCartaYugioh.ARMADILHA, 0, 0, 0, "ARM_VIRUS_KAIBA", "Armadilha mortal que aniquila qualquer monstro atacante de 1500+ ATK e queima 500 LP!"),

        // Monstros de Chazz Princeton e Zane Truesdale (Yu-Gi-Oh! GX)
        CartaYugioh(47, "Ojama Amarelo", TipoCartaYugioh.MONSTRO, 2, 0, 1000, null, "Criaturinha bizarra e cômica do Chazz!"),
        CartaYugioh(48, "Ojama Preto", TipoCartaYugioh.MONSTRO, 2, 0, 1000, null, "Irmão Ojama que confunde o adversário com palhaçadas."),
        CartaYugioh(49, "Ojama Verde", TipoCartaYugioh.MONSTRO, 2, 0, 1000, null, "Terceiro irmão Ojama de cueca branca."),
        CartaYugioh(50, "Rei Ojama", TipoCartaYugioh.MONSTRO, 6, 0, 3000, null, "Muralha colossal com 3000 de Defesa pura que bloqueia a arena!"),
        CartaYugioh(51, "Dragão Cibernético (Cyber Dragon)", TipoCartaYugioh.MONSTRO, 5, 2100, 1600, null, "A máquina prateada de duelo de elite de Zane Truesdale!"),
        CartaYugioh(52, "Dragão Cibernético Final (Cyber End Dragon)", TipoCartaYugioh.MONSTRO, 10, 4000, 2800, null, "A fusão tríplice suprema de metal com 4000 de Ataque implacável!"),
        CartaYugioh(53, "Limiter Removal (Remoção de Limitador)", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_CURA", "Injeta energia em máquinas e recupera 1000 Pontos de Vida de apoio."),

        // Monstros de Jaden Yuki (Heróis Elementais - Yu-Gi-Oh! GX)
        CartaYugioh(54, "Herói Elemental Neos", TipoCartaYugioh.MONSTRO, 7, 2500, 2000, "HEROI_NEOS", "O guerreiro cósmico de Neo Space que amplia a força para 2900 de Ataque!"),
        CartaYugioh(55, "Herói Elemental Sparkman", TipoCartaYugioh.MONSTRO, 4, 1600, 1400, null, "Herói guerreiro que dispara eletricidade pura."),
        CartaYugioh(56, "Herói Elemental Clayman", TipoCartaYugioh.MONSTRO, 4, 800, 2000, null, "Herói com couraça de barro sólido e 2000 de Defesa."),
        CartaYugioh(57, "Arranha-Céu (Skyscraper)", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_SKYSCRAPER", "Arena de heróis que amplia o poder do seu monstro em 600 pontos de Ataque e Defesa!"),

        // Deuses Egípcios Adicionais
        CartaYugioh(58, "Slifer, o Dragão Celeste", TipoCartaYugioh.MONSTRO, 10, 4000, 4000, "DEUS_SLIFER", "O lendário Dragão Divino vermelho do Faraó Atem! Poder proporcional às cartas na mão e enfraquece monstros inimigos!"),
        CartaYugioh(59, "Obelisco, o Atormentador", TipoCartaYugioh.MONSTRO, 10, 4000, 4000, "DEUS_OBELISCO", "O Deus Divino da força pura e punho esmagador! 4000 de Ataque e destrói um monstro rival ao ser invocado!"),

        // As Cinco Partes Proibidas do Exodia
        CartaYugioh(60, "Exodia, o Proibido", TipoCartaYugioh.MONSTRO, 3, 1000, 1000, "EXODIA_CABECA", "A cabeça do guardião ancestral selado por correntes mágicas milenares."),
        CartaYugioh(61, "Braço Direito de O Proibido", TipoCartaYugioh.MONSTRO, 1, 200, 300, "EXODIA_PARTE", "O braço direito selado do Proibido."),
        CartaYugioh(62, "Braço Esquerdo de O Proibido", TipoCartaYugioh.MONSTRO, 1, 200, 300, "EXODIA_PARTE", "O braço esquerdo selado do Proibido."),
        CartaYugioh(63, "Perna Direita de O Proibido", TipoCartaYugioh.MONSTRO, 1, 200, 300, "EXODIA_PARTE", "A perna direita selada do Proibido."),
        CartaYugioh(64, "Perna Esquerda de O Proibido", TipoCartaYugioh.MONSTRO, 1, 200, 300, "EXODIA_PARTE", "A perna esquerda selada do Proibido."),

        // Cartas Lendárias de Invocação-Fusão
        CartaYugioh(65, "Polimerização (Polymerization)", TipoCartaYugioh.MAGIA, 0, 0, 0, "MAGIA_POLIMERIZACAO", "Funde 2 monstros da sua mão ou arena para invocar um Monstro de Fusão supremo sem gastar sua Invocação Normal!"),
        CartaYugioh(66, "Dragão Caveira Negro (Fusão)", TipoCartaYugioh.MONSTRO, 9, 3200, 2500, "MONSTRO_FUSAO", "A fusão colossal do Rei Caveira com o Dragão Negro de Olhos Vermelhos! Poder devastador de 3200 de Ataque!")
    )

    val decksPredefinidos: List<DeckPredefinidoYugioh> = listOf(
        DeckPredefinidoYugioh(
            id = 1,
            nomeDeck = "Deck 1: Yugi Muto (Magia das Trevas)",
            personagem = "Yugi Muto",
            descricao = "Deck equilibrado focado no Mago Negro, Feiticeira Negra, Polimerização e magias de controle como Buraco Negro e Espadas da Luz Reveladora.",
            idsCartasPadrao = listOf(1, 2, 4, 5, 6, 7, 11, 21, 22, 23, 24, 25, 27, 28, 29, 30, 31, 65, 4, 8)
        ),
        DeckPredefinidoYugioh(
            id = 2,
            nomeDeck = "Deck 2: Seto Kaiba (Poder dos Dragões)",
            personagem = "Seto Kaiba",
            descricao = "Deck ofensivo devastador com o temido Dragão Branco de Olhos Azuis (3000 ATK), Polimerização para o Dragão Branco Supremo (4500 ATK), Senhor dos Dragões e Vorse Raider.",
            idsCartasPadrao = listOf(13, 13, 14, 15, 15, 16, 16, 21, 22, 23, 24, 28, 29, 30, 31, 15, 16, 13, 65, 44)
        ),
        DeckPredefinidoYugioh(
            id = 3,
            nomeDeck = "Deck 3: Joey Wheeler (Guerreiros e Sorte)",
            personagem = "Joey Wheeler",
            descricao = "Deck veloz e imprevisível com Dragão Negro de Olhos Vermelhos, Jinzo (imune a armadilhas), Mago do Tempo (roleta do tempo), Polimerização e Espadachim das Chamas.",
            idsCartasPadrao = listOf(8, 9, 10, 11, 12, 19, 11, 21, 23, 24, 26, 27, 28, 29, 30, 31, 65, 4, 12, 66)
        ),
        DeckPredefinidoYugioh(
            id = 4,
            nomeDeck = "Deck 4: Luna (Magia Acessível & Duelo)",
            personagem = "Luna (8 anos)",
            descricao = "Deck carinhoso e cheio de surpresas preparado especialmente pela pequena Luna, combinando suas cartas favoritas, fusões e táticas de duelo.",
            idsCartasPadrao = listOf(2, 5, 6, 7, 10, 17, 21, 23, 24, 25, 27, 28, 29, 30, 31, 65, 13, 13, 44, 27)
        ),
        DeckPredefinidoYugioh(
            id = 5,
            nomeDeck = "Deck 5: Mai Valentine (Asas das Harpias)",
            personagem = "Mai Valentine",
            descricao = "Deck ágil focado nas Irmãs de Harpia e controle aéreo com ataques rápidos e armadilhas defensivas como Força Espelho.",
            idsCartasPadrao = listOf(17, 17, 18, 18, 19, 11, 6, 21, 22, 23, 24, 25, 27, 28, 29, 30, 31, 17, 18, 28)
        ),
        DeckPredefinidoYugioh(
            id = 6,
            nomeDeck = "Deck 6: Maximillion Pegasus (Reino dos Toons)",
            personagem = "Maximillion Pegasus",
            descricao = "Deck mágico extravagante focado na magia contínua Mundo Toon, Crânio Invocado Toon e Manga Ryu-Ran Toon.",
            idsCartasPadrao = listOf(32, 32, 33, 34, 35, 35, 6, 7, 21, 23, 24, 25, 27, 28, 29, 30, 31, 33, 34, 32)
        ),
        DeckPredefinidoYugioh(
            id = 7,
            nomeDeck = "Deck 7: Yami Bakura (Ocultismo do Destino)",
            personagem = "Yami Bakura",
            descricao = "Deck sombrio com Necrofear das Trevas, Diabound Kernel, Cavaleiro Sem Cabeça e o temido Tabuleiro do Destino.",
            idsCartasPadrao = listOf(36, 36, 37, 38, 39, 39, 4, 6, 21, 23, 24, 25, 27, 28, 29, 30, 31, 37, 38, 39)
        ),
        DeckPredefinidoYugioh(
            id = 8,
            nomeDeck = "Deck 8: Yami Marik (Tormento das Trevas)",
            personagem = "Yami Marik",
            descricao = "Deck implacável contendo o Deus Egípcio O Dragão Alado de Rá (4000 ATK/DEF), Lava Golem, Dragão Revólver e Pesadelo de Marik.",
            idsCartasPadrao = listOf(42, 20, 40, 41, 43, 43, 15, 16, 21, 22, 23, 24, 25, 27, 28, 29, 30, 31, 40, 42)
        ),
        DeckPredefinidoYugioh(
            id = 9,
            nomeDeck = "Deck 9: Jaden Yuki (Heróis Elementais - Yu-Gi-Oh! GX)",
            personagem = "Jaden Yuki",
            descricao = "Deck heroico da Academia de Duelos liderado pelo lendário Herói do Elemental Neos (2500 ATK), Sparkman, Clayman e a arena Arranha-Céu.",
            idsCartasPadrao = listOf(54, 54, 55, 55, 56, 56, 57, 57, 14, 15, 6, 9, 21, 23, 24, 25, 27, 28, 29, 30)
        ),
        DeckPredefinidoYugioh(
            id = 10,
            nomeDeck = "Deck 10: Yugi Muto (O Selo Supremo do Exodia)",
            personagem = "Yugi Muto & Solomon",
            descricao = "O lendário deck milenar com as 5 partes proibidas do Exodia! Reúna as 5 peças na mão com Pote da Ganância e proteja seus pontos com Espadas da Luz para a vitória instantânea: Exodia, Obliterar!",
            idsCartasPadrao = listOf(60, 61, 62, 63, 64, 24, 24, 25, 25, 7, 7, 5, 6, 28, 29, 30, 31, 23, 22, 21)
        ),
        DeckPredefinidoYugioh(
            id = 11,
            nomeDeck = "Deck 11: Faraó Atem (A Fúria dos Três Deuses Egípcios)",
            personagem = "Faraó Atem (Yami Yugi)",
            descricao = "Deck divino supremo contendo os Três Deuses Egípcios: Slifer o Dragão Celeste, Obelisco o Atormentador e O Dragão Alado de Rá! Exige 3 tributos de monstros na arena para a Invocação Divina!",
            idsCartasPadrao = listOf(58, 59, 42, 1, 2, 5, 5, 6, 6, 9, 10, 21, 22, 23, 24, 25, 27, 28, 29, 30)
        )
    )

    fun buscarCartaPorId(id: Int): CartaYugioh {
        return todasAsCartas.firstOrNull { it.id == id } ?: todasAsCartas.first()
    }

    /**
     * Gera dinamicamente um Deck para a Luna na Grande Final do Torneio ou duelos avançados.
     * Ela aprende e copia as técnicas de quem joga contra ela (inserindo cópias de cartas aprendidas)
     * e combina com seu próprio arsenal tático para ficar mais desafiadora e inteligente.
     */
    fun gerarDeckAleatorioLuna(cartasAprendidas: List<Int> = emptyList()): List<CartaYugioh> {
        val rng = Random(System.nanoTime())
        val semTributo = todasAsCartas.filter { it.tipo == TipoCartaYugioh.MONSTRO && it.tributosNecessarios == 0 }
        val comTributo = todasAsCartas.filter { it.tipo == TipoCartaYugioh.MONSTRO && it.tributosNecessarios > 0 }
        val magias = todasAsCartas.filter { it.tipo == TipoCartaYugioh.MAGIA }
        val armadilhas = todasAsCartas.filter { it.tipo == TipoCartaYugioh.ARMADILHA }

        val cartasDeck = mutableListOf<CartaYugioh>()

        // 1. A Luna copia cartas e técnicas aprendidas do jogador (até 4 cartas)
        for (idCarta in cartasAprendidas.take(4)) {
            val cartaCopiada = todasAsCartas.firstOrNull { it.id == idCarta }
            if (cartaCopiada != null) {
                cartasDeck.add(cartaCopiada)
                // Se for Pote da Ganância ou Espadas da Luz, ela adiciona reforço da técnica
                if (cartaCopiada.id in listOf(24, 25)) {
                    cartasDeck.add(cartaCopiada)
                }
            }
        }

        fun sortearComLimite(listaOrigem: List<CartaYugioh>, qtd: Int) {
            val disponiveis = listaOrigem.toMutableList()
            var inseridas = 0
            var tentativas = 0
            while (inseridas < qtd && tentativas < 200) {
                tentativas++
                val candidata = disponiveis.random(rng)
                val count = cartasDeck.count { it.id == candidata.id }
                if (count < 3) {
                    cartasDeck.add(candidata)
                    inseridas++
                }
            }
        }

        // 2. Complementa com as táticas fortes da própria Luna
        sortearComLimite(semTributo, 7)
        sortearComLimite(comTributo, 5)
        sortearComLimite(magias, 4)
        sortearComLimite(armadilhas, 3)

        // Se faltar alguma para 20 cartas devido a limites, completa com monstros sem tributo
        while (cartasDeck.size < 20) {
            cartasDeck.add(semTributo.random(rng))
        }

        return cartasDeck.shuffled(rng)
    }
}

enum class ModoJogoYugioh {
    DUELO_AVULSO,
    TORNEIO,
    DUELO_BLUETOOTH
}

data class DadosTorneioYugioh(
    var faseAtual: Int = 1, // 1 = Quartas de Final, 2 = Semifinal, 3 = Grande Final contra Luna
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

data class ResultadoAtaqueYugioh(
    val sucesso: Boolean,
    val mensagem: String,
    val somPositivo: Boolean = false,
    val somNegativo: Boolean = false
)

class PartidaYugiohLuna(
    val nomeJogador: String,
    val nomeOponente: String,
    val nomeDeckJogador: String,
    val nomeDeckOponente: String,
    cartasIniciaisJogador: List<CartaYugioh>,
    cartasIniciaisOponente: List<CartaYugioh>
) {
    var lpJogador: Int by mutableIntStateOf(4000)
    var lpOponente: Int by mutableIntStateOf(4000)
    var turnoNumero: Int by mutableIntStateOf(1)
    var vezDoJogador: Boolean by mutableStateOf(true)
    var invocacaoNormalUsadaNoTurno: Boolean by mutableStateOf(false)
    var turnosEspadasLuzJogador: Int by mutableIntStateOf(0) // Impede oponente de atacar se > 0
    var turnosEspadasLuzOponente: Int by mutableIntStateOf(0) // Impede jogador de atacar se > 0
    var dueloEncerrado: Boolean by mutableStateOf(false)
    var vencedorDuelo: String? by mutableStateOf(null)
    var motivoFimDuelo: String? by mutableStateOf(null)

    val deckJogador: MutableList<CartaYugioh> = cartasIniciaisJogador.shuffled(Random(System.nanoTime())).toMutableList()
    val deckOponente: MutableList<CartaYugioh> = cartasIniciaisOponente.shuffled(Random(System.nanoTime() + 7)).toMutableList()

    val maoJogador: SnapshotStateList<CartaYugioh> = mutableStateListOf()
    val maoOponente: SnapshotStateList<CartaYugioh> = mutableStateListOf()

    val cemiterioJogador: SnapshotStateList<CartaYugioh> = mutableStateListOf()
    val cemiterioOponente: SnapshotStateList<CartaYugioh> = mutableStateListOf()

    val monstrosJogador: SnapshotStateList<MonstroEmCampoYugioh> = mutableStateListOf()
    val monstrosOponente: SnapshotStateList<MonstroEmCampoYugioh> = mutableStateListOf()

    // Somente leitura para evitar sobrescrever e apagar múltiplos monstros do campo por engano
    val monstroJogador: MonstroEmCampoYugioh?
        get() = monstrosJogador.firstOrNull()

    val monstroOponente: MonstroEmCampoYugioh?
        get() = monstrosOponente.firstOrNull()

    var armadilhaJogador: CartaYugioh? by mutableStateOf(null)
    var armadilhaOponente: CartaYugioh? by mutableStateOf(null)

    var indiceCartaMaoSelecionada: Int by mutableIntStateOf(0)

    init {
        repeat(5) {
            comprarCarta(paraJogador = true)
            comprarCarta(paraJogador = false)
        }
        checarVitoriaExodia()
    }

    fun checarVitoriaExodia(): Boolean {
        if (dueloEncerrado && motivoFimDuelo?.contains("EXODIA", ignoreCase = true) == true) return true
        val pecasExodia = setOf(60, 61, 62, 63, 64)
        val maoJogIds = maoJogador.map { it.id }.toSet()
        if (pecasExodia.all { it in maoJogIds }) {
            dueloEncerrado = true
            vencedorDuelo = nomeJogador
            motivoFimDuelo = "💥 VITÓRIA SUPREMA POR EXODIA! Você reuniu as cinco peças proibidas na sua mão: Exodia o Proibido, Braço Direito, Braço Esquerdo, Perna Direita e Perna Esquerda! EXODIA, OBLITERAR!"
            return true
        }
        val maoOpIds = maoOponente.map { it.id }.toSet()
        if (pecasExodia.all { it in maoOpIds }) {
            dueloEncerrado = true
            vencedorDuelo = nomeOponente
            motivoFimDuelo = "💥 VITÓRIA DE $nomeOponente POR EXODIA! $nomeOponente reuniu todas as cinco peças proibidas do Exodia na mão! EXODIA, OBLITERAR!"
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
        checarVitoriaExodia()
        return carta
    }

    fun verificarFimDeDuelo(): Boolean {
        if (dueloEncerrado) return true
        if (checarVitoriaExodia()) return true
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

    fun falarResumoCampo(): String {
        val mOp = if (monstrosOponente.isEmpty()) "nenhum monstro" else {
            monstrosOponente.mapIndexed { i, m -> "Monstro ${i + 1}: ${m.falarStatus(visivelParaJogador = false)}" }.joinToString(", ")
        }
        val armOp = if (armadilhaOponente != null) "1 armadilha oculta armada" else "sem armadilhas"
        val mJog = if (monstrosJogador.isEmpty()) "nenhum monstro" else {
            monstrosJogador.mapIndexed { i, m -> "Monstro ${i + 1}: ${m.falarStatus(visivelParaJogador = true)}" }.joinToString(", ")
        }
        val armJog = armadilhaJogador?.let { "Armadilha armada: ${it.nome}" } ?: "sem armadilhas"
        val espadasTxt = if (turnosEspadasLuzJogador > 0) " Espadas da Luz Reveladora ativas impedindo o oponente de atacar por $turnosEspadasLuzJogador turno(s)." else ""
        val espadasOpTxt = if (turnosEspadasLuzOponente > 0) " Espadas da Luz Reveladora de $nomeOponente impedindo você de atacar por $turnosEspadasLuzOponente turno(s)." else ""
        val exodiaContador = contarPecasExodiaNaMao(paraJogador = true)
        val exodiaTxt = if (exodiaContador > 0) " Peças do Exodia na sua mão: $exodiaContador de 5." else ""
        val jinzoTxt = if (temJinzoEmCampo()) " Efeito contínuo de Jinzo ativo: todas as armadilhas estão bloqueadas." else ""
        return "Turno $turnoNumero. Pontos de Vida: $nomeJogador $lpJogador contra $lpOponente de $nomeOponente. " +
            "Campo de $nomeOponente (${monstrosOponente.size}/3 monstros): $mOp, $armOp. " +
            "Seu campo (${monstrosJogador.size}/3 monstros): $mJog, $armJog.$espadasTxt$espadasOpTxt$exodiaTxt$jinzoTxt " +
            "Você tem ${maoJogador.size} carta(s) na mão e ${deckJogador.size} no Deck."
    }

    /**
     * Regra oficial de Yu-Gi-Oh:
     * Enquanto Jinzo estiver face para cima (não oculto) no campo de qualquer jogador,
     * Cards de Armadilha e seus efeitos não podem ser ativados e são anulados.
     */
    fun temJinzoEmCampo(): Boolean {
        return monstrosJogador.any { !it.oculto && it.cartaBase.codigoEfeito == "JINZO" } ||
               monstrosOponente.any { !it.oculto && it.cartaBase.codigoEfeito == "JINZO" }
    }

    /**
     * Remove apenas o monstro especificado do campo e o envia ao respectivo cemitério,
     * preservando os demais monstros presentes na arena.
     */
    fun destruirMonstro(monstro: MonstroEmCampoYugioh, doJogador: Boolean): Boolean {
        val campo = if (doJogador) monstrosJogador else monstrosOponente
        val cemiterio = if (doJogador) cemiterioJogador else cemiterioOponente
        val removido = campo.remove(monstro)
        if (removido) {
            cemiterio.add(monstro.cartaBase)
        }
        return removido
    }

    /**
     * Retorna o próximo monstro do jogador elegível para atacar neste turno.
     */
    fun obterProximoMonstroAtacanteJogador(): MonstroEmCampoYugioh? {
        return monstrosJogador.firstOrNull { it.emAtaque && !it.jaAtacouNesteTurno }
    }

    /**
     * Retorna o próximo monstro do jogador elegível para mudar de posição neste turno.
     */
    fun obterProximoMonstroMudarPosicaoJogador(): MonstroEmCampoYugioh? {
        return monstrosJogador.firstOrNull { !it.mudouPosicaoNesteTurno && !it.jaAtacouNesteTurno }
    }

    /**
     * Aplica o efeito de invocação de um monstro de forma padronizada e testável.
     */
    fun aplicarEfeitoInvocacao(novoMonstro: MonstroEmCampoYugioh, doJogador: Boolean): String {
        val maoPropria = if (doJogador) maoJogador else maoOponente
        val monstrosInimigos = if (doJogador) monstrosOponente else monstrosJogador
        val cemiterioInimigo = if (doJogador) cemiterioOponente else cemiterioJogador
        val nomeInimigo = if (doJogador) nomeOponente else nomeJogador

        fun ganharLp(valor: Int) {
            if (doJogador) lpJogador += valor else lpOponente += valor
        }

        fun causarDanoInimigo(valor: Int) {
            if (doJogador) {
                lpOponente = (lpOponente - valor).coerceAtLeast(0)
            } else {
                lpJogador = (lpJogador - valor).coerceAtLeast(0)
            }
        }

        val lpProprioAtual = { if (doJogador) lpJogador else lpOponente }

        return when (novoMonstro.cartaBase.codigoEfeito) {
            "DEUS_SLIFER" -> {
                val poderMao = maxOf(1000, maoPropria.size * 1000)
                novoMonstro.atkAtual = poderMao
                novoMonstro.defAtual = poderMao
                monstrosInimigos.forEach { it.atkAtual = (it.atkAtual - 1000).coerceAtLeast(0) }
                " O Poder Divino de Slifer, o Dragão Celeste! Canalizou as ${maoPropria.size} cartas na mão para atingir $poderMao de Ataque e enfraqueceu os monstros de $nomeInimigo!"
            }
            "DEUS_OBELISCO" -> {
                novoMonstro.atkAtual = 4000
                novoMonstro.defAtual = 4000
                var destruidoTxt = ""
                val alvo = monstrosInimigos.firstOrNull()
                if (alvo != null) {
                    monstrosInimigos.remove(alvo)
                    cemiterioInimigo.add(alvo.cartaBase)
                    destruidoTxt = " O Punho da Destruição Divina aniquilou ${alvo.cartaBase.nome} de $nomeInimigo!"
                }
                " Obelisco, o Atormentador desce dos céus com 4000 ATK e 4000 DEF colossais!$destruidoTxt"
            }
            "DRAGAO_RA" -> {
                ganharLp(1000)
                " O Poder Divino do Dragão Alado de Rá! Restaurou 1000 Pontos de Vida (Total: ${lpProprioAtual()} LP) com 4000 de Ataque!"
            }
            "FEITICEIRA", "MAGA_NEGRA" -> {
                val magosNoCemiterio = (cemiterioJogador + cemiterioOponente).count { it.id == 1 }
                if (magosNoCemiterio > 0) {
                    val bonus = magosNoCemiterio * 300
                    novoMonstro.atkAtual += bonus
                    " Efeito da Feiticeira Negra ativado: ganhou $bonus de Ataque pelo Mago Negro no cemitério (Total: ${novoMonstro.atkAtual} ATK)!"
                } else {
                    ""
                }
            }
            "KURIBOH" -> {
                ganharLp(500)
                " Efeito do Kuriboh: recuperou 500 Pontos de Vida (Total: ${lpProprioAtual()} LP)!"
            }
            "LAVA_GOLEM" -> {
                causarDanoInimigo(500)
                " Efeito Vulcânico do Lava Golem: chamas causaram 500 de dano direto a $nomeInimigo!"
            }
            "NECROFEAR" -> {
                val alvo = monstrosInimigos.maxByOrNull { it.atkAtual }
                if (alvo != null) {
                    alvo.atkAtual = (alvo.atkAtual - 600).coerceAtLeast(0)
                    " Maldição de Necrofear: reduziu o ataque de ${alvo.cartaBase.nome} em 600 pontos!"
                } else {
                    ""
                }
            }
            "DIABOUND" -> {
                novoMonstro.atkAtual += 500
                " Efeito de Diabound: roubou força e ganhou 500 de Ataque (Total: ${novoMonstro.atkAtual} ATK)!"
            }
            "REVOLVER_DRAGON" -> {
                causarDanoInimigo(500)
                " Canhões do Dragão Revólver dispararam causando 500 de dano direto a $nomeInimigo!"
            }
            "HEROI_NEOS" -> {
                novoMonstro.atkAtual += 400
                " Efeito do Herói Elemental Neos: energia de Neo Space concedeu +400 ATK (Total: ${novoMonstro.atkAtual} ATK)!"
            }
            else -> ""
        }
    }

    /**
     * Buraco Negro: destrói TODOS os monstros em campo de ambos os jogadores e envia todos ao cemitério.
     */
    fun aplicarBuracoNegro(): Boolean {
        if (monstrosJogador.isEmpty() && monstrosOponente.isEmpty()) return false
        monstrosJogador.forEach { cemiterioJogador.add(it.cartaBase) }
        monstrosOponente.forEach { cemiterioOponente.add(it.cartaBase) }
        monstrosJogador.clear()
        monstrosOponente.clear()
        return true
    }

    /**
     * Raigeki: destrói o monstro mais forte do adversário, preservando eventuais outros monstros no campo.
     */
    fun aplicarRaigeki(contraOponente: Boolean): MonstroEmCampoYugioh? {
        val campoAlvo = if (contraOponente) monstrosOponente else monstrosJogador
        val alvo = campoAlvo.maxByOrNull { if (it.emAtaque) it.atkAtual else it.defAtual } ?: return null
        destruirMonstro(alvo, doJogador = !contraOponente)
        return alvo
    }

    /**
     * Renascimento do Monstro: revive o monstro mais forte de qualquer cemitério sem apagar
     * monstros já presentes no campo (substitui o mais antigo apenas se o limite de 3 for atingido).
     */
    fun aplicarRenascimentoDoMonstro(paraJogador: Boolean): MonstroEmCampoYugioh? {
        val todosCemiterio = (cemiterioJogador + cemiterioOponente).filter { it.tipo == TipoCartaYugioh.MONSTRO }
        if (todosCemiterio.isEmpty()) return null
        val melhor = todosCemiterio.maxBy { it.atk }
        if (!cemiterioJogador.remove(melhor)) {
            cemiterioOponente.remove(melhor)
        }
        val campo = if (paraJogador) monstrosJogador else monstrosOponente
        val cemiterioProprio = if (paraJogador) cemiterioJogador else cemiterioOponente
        if (campo.size >= 3) {
            val antigo = campo.removeAt(0)
            cemiterioProprio.add(antigo.cartaBase)
        }
        val revivido = MonstroEmCampoYugioh(
            cartaBase = melhor,
            atkAtual = melhor.atk,
            defAtual = melhor.def,
            emAtaque = true,
            oculto = false,
            mudouPosicaoNesteTurno = true
        )
        campo.add(revivido)
        return revivido
    }

    /**
     * Espadas da Luz Reveladora: impede ataques inimigos por 2 turnos e revela TODOS os monstros ocultos.
     */
    fun aplicarEspadasDaLuz(doJogador: Boolean): List<String> {
        if (doJogador) {
            turnosEspadasLuzJogador = 2
        } else {
            turnosEspadasLuzOponente = 2
        }
        val monstrosAlvo = if (doJogador) monstrosOponente else monstrosJogador
        val revelados = mutableListOf<String>()
        monstrosAlvo.forEach {
            if (it.oculto) {
                it.oculto = false
                revelados.add(it.cartaBase.nome)
            }
        }
        return revelados
    }

    /**
     * Resolve o ataque de um monstro específico do jogador respeitando todas as regras:
     * Jinzo face para cima, armadilhas condicionais (não consome se condição falhar),
     * preservação dos demais monstros do campo e cálculo correto contra ATK e DEF.
     */
    fun resolverAtaqueJogador(mJog: MonstroEmCampoYugioh): ResultadoAtaqueYugioh {
        if (!monstrosJogador.contains(mJog)) {
            return ResultadoAtaqueYugioh(false, "Monstro atacante não está mais no campo.")
        }
        if (!mJog.emAtaque) {
            return ResultadoAtaqueYugioh(false, "${mJog.cartaBase.nome} está em Posição de Defesa. Mude para Ataque antes de atacar.")
        }
        if (turnosEspadasLuzOponente > 0) {
            return ResultadoAtaqueYugioh(false, "Ataque bloqueado! As Espadas da Luz Reveladora de $nomeOponente estão ativas por mais $turnosEspadasLuzOponente turno(s).")
        }
        if (turnoNumero == 1) {
            return ResultadoAtaqueYugioh(false, "Regra oficial de Yu-Gi-Oh: Não é permitido atacar no primeiro turno do duelo! Encerre seu turno para passar a vez.")
        }
        if (mJog.jaAtacouNesteTurno) {
            return ResultadoAtaqueYugioh(false, "${mJog.cartaBase.nome} já atacou neste turno.")
        }

        mJog.jaAtacouNesteTurno = true
        val prefixos = mutableListOf<String>()

        val temJinzo = temJinzoEmCampo()
        if (temJinzo && armadilhaOponente != null) {
            prefixos.add("O efeito contínuo de Jinzo está ativo na arena e anulou a armadilha de $nomeOponente!")
        } else if (!temJinzo) {
            val armOp = armadilhaOponente
            if (armOp != null) {
                when (armOp.codigoEfeito) {
                    "ARM_FORCA_ESPELHO" -> {
                        armadilhaOponente = null
                        cemiterioOponente.add(armOp)
                        val atacantes = monstrosJogador.filter { it.emAtaque }.toList()
                        atacantes.forEach { destruirMonstro(it, doJogador = true) }
                        val nomesDestruidos = atacantes.joinToString(", ") { it.cartaBase.nome }
                        return ResultadoAtaqueYugioh(
                            sucesso = true,
                            mensagem = "$nomeOponente ativou a Armadilha Força Espelho! O ataque foi refletido e destruiu seus monstros em Ataque: $nomesDestruidos!",
                            somNegativo = true
                        )
                    }
                    "ARM_CILINDRO" -> {
                        armadilhaOponente = null
                        cemiterioOponente.add(armOp)
                        val dano = mJog.atkAtual
                        lpJogador = (lpJogador - dano).coerceAtLeast(0)
                        return ResultadoAtaqueYugioh(
                            sucesso = true,
                            mensagem = "$nomeOponente ativou Cilindro Mágico! Seu ataque foi desviado e você sofreu $dano de dano direto! Seus LP: $lpJogador.",
                            somNegativo = true
                        )
                    }
                    "ARM_BURACO" -> {
                        if (mJog.atkAtual >= 1000) {
                            armadilhaOponente = null
                            cemiterioOponente.add(armOp)
                            destruirMonstro(mJog, doJogador = true)
                            return ResultadoAtaqueYugioh(
                                sucesso = true,
                                mensagem = "$nomeOponente ativou Buraco Armadilha! ${mJog.cartaBase.nome} caiu na armadilha e foi destruído!",
                                somNegativo = true
                            )
                        }
                    }
                    "ARM_VIRUS_KAIBA" -> {
                        if (mJog.atkAtual >= 1500) {
                            armadilhaOponente = null
                            cemiterioOponente.add(armOp)
                            destruirMonstro(mJog, doJogador = true)
                            lpJogador = (lpJogador - 500).coerceAtLeast(0)
                            return ResultadoAtaqueYugioh(
                                sucesso = true,
                                mensagem = "$nomeOponente ativou o Vírus Esmagador de Cartas! Seu ${mJog.cartaBase.nome} foi destruído e você sofreu 500 de dano! Seus LP: $lpJogador.",
                                somNegativo = true
                            )
                        }
                    }
                    "ARM_DESTINO_BAKURA" -> {
                        armadilhaOponente = null
                        cemiterioOponente.add(armOp)
                        lpJogador = (lpJogador - 500).coerceAtLeast(0)
                        return ResultadoAtaqueYugioh(
                            sucesso = true,
                            mensagem = "$nomeOponente ativou o Tabuleiro do Destino de Bakura! O ataque foi bloqueado e 500 LP seus foram drenados! Seus LP: $lpJogador.",
                            somNegativo = true
                        )
                    }
                    "ARM_PAREDE" -> {
                        armadilhaOponente = null
                        cemiterioOponente.add(armOp)
                        mJog.atkAtual /= 2
                        prefixos.add("$nomeOponente ativou ${armOp.nome} e reduziu o ataque de ${mJog.cartaBase.nome} pela metade (${mJog.atkAtual} ATK)!")
                    }
                }
            }
        }

        val mOp = monstrosOponente.firstOrNull()
        val prefixoTxt = if (prefixos.isNotEmpty()) prefixos.joinToString(" ") + " " else ""

        if (mOp == null) {
            val dano = mJog.atkAtual
            lpOponente = (lpOponente - dano).coerceAtLeast(0)
            return ResultadoAtaqueYugioh(
                sucesso = true,
                mensagem = "${prefixoTxt}Ataque Direto! ${mJog.cartaBase.nome} atacou $nomeOponente diretamente causando $dano de dano! Pontos de Vida de $nomeOponente: $lpOponente.",
                somPositivo = true
            )
        }

        mOp.oculto = false
        return if (mOp.emAtaque) {
            when {
                mJog.atkAtual > mOp.atkAtual -> {
                    val dif = mJog.atkAtual - mOp.atkAtual
                    lpOponente = (lpOponente - dif).coerceAtLeast(0)
                    destruirMonstro(mOp, doJogador = false)
                    ResultadoAtaqueYugioh(
                        sucesso = true,
                        mensagem = "$prefixoTxt${mJog.cartaBase.nome} (${mJog.atkAtual} ATK) destruiu ${mOp.cartaBase.nome} (${mOp.atkAtual} ATK) e causou $dif de dano a $nomeOponente! LP de $nomeOponente: $lpOponente.",
                        somPositivo = true
                    )
                }
                mJog.atkAtual < mOp.atkAtual -> {
                    val dif = mOp.atkAtual - mJog.atkAtual
                    lpJogador = (lpJogador - dif).coerceAtLeast(0)
                    destruirMonstro(mJog, doJogador = true)
                    ResultadoAtaqueYugioh(
                        sucesso = true,
                        mensagem = "$prefixoTxt${mJog.cartaBase.nome} (${mJog.atkAtual} ATK) foi superado por ${mOp.cartaBase.nome} (${mOp.atkAtual} ATK)! Você perdeu seu monstro e sofreu $dif de dano! Seus LP: $lpJogador.",
                        somNegativo = true
                    )
                }
                else -> {
                    destruirMonstro(mJog, doJogador = true)
                    destruirMonstro(mOp, doJogador = false)
                    ResultadoAtaqueYugioh(
                        sucesso = true,
                        mensagem = "${prefixoTxt}Choque de forças iguais (${mJog.atkAtual} ATK)! Ambos os monstros se destruíram!"
                    )
                }
            }
        } else {
            when {
                mJog.atkAtual > mOp.defAtual -> {
                    destruirMonstro(mOp, doJogador = false)
                    ResultadoAtaqueYugioh(
                        sucesso = true,
                        mensagem = "$prefixoTxt${mJog.cartaBase.nome} (${mJog.atkAtual} ATK) despedaçou a defesa de ${mOp.cartaBase.nome} (${mOp.defAtual} DEF)!",
                        somPositivo = true
                    )
                }
                mJog.atkAtual < mOp.defAtual -> {
                    val dif = mOp.defAtual - mJog.atkAtual
                    lpJogador = (lpJogador - dif).coerceAtLeast(0)
                    ResultadoAtaqueYugioh(
                        sucesso = true,
                        mensagem = "${prefixoTxt}A defesa de ${mOp.cartaBase.nome} (${mOp.defAtual} DEF) era maior que o ataque de ${mJog.cartaBase.nome} (${mJog.atkAtual} ATK)! Você sofreu $dif de recuo! Seus LP: $lpJogador.",
                        somNegativo = true
                    )
                }
                else -> {
                    ResultadoAtaqueYugioh(
                        sucesso = true,
                        mensagem = "${prefixoTxt}Ataque igual à defesa (${mOp.defAtual} pontos)! Nenhum monstro foi destruído."
                    )
                }
            }
        }
    }

    /**
     * Resolve o ataque de um monstro do oponente (IA ou Bluetooth) com todas as regras consistentes.
     */
    fun resolverAtaqueOponente(mIa: MonstroEmCampoYugioh): ResultadoAtaqueYugioh {
        if (!monstrosOponente.contains(mIa) || !mIa.emAtaque) {
            return ResultadoAtaqueYugioh(false, "")
        }

        val prefixos = mutableListOf<String>()
        val temJinzo = temJinzoEmCampo()
        val armJog = if (temJinzo) null else armadilhaJogador

        if (temJinzo && armadilhaJogador != null) {
            prefixos.add("O efeito contínuo de Jinzo bloqueou a ativação da sua armadilha!")
        } else if (armJog != null) {
            when (armJog.codigoEfeito) {
                "ARM_FORCA_ESPELHO" -> {
                    armadilhaJogador = null
                    cemiterioJogador.add(armJog)
                    val atacantes = monstrosOponente.filter { it.emAtaque }.toList()
                    atacantes.forEach { destruirMonstro(it, doJogador = false) }
                    return ResultadoAtaqueYugioh(
                        sucesso = true,
                        mensagem = "${mIa.cartaBase.nome} atacou, mas sua Força Espelho refletiu o ataque e destruiu os monstros em Ataque de $nomeOponente!",
                        somPositivo = true
                    )
                }
                "ARM_CILINDRO" -> {
                    armadilhaJogador = null
                    cemiterioJogador.add(armJog)
                    val dano = mIa.atkAtual
                    lpOponente = (lpOponente - dano).coerceAtLeast(0)
                    return ResultadoAtaqueYugioh(
                        sucesso = true,
                        mensagem = "${mIa.cartaBase.nome} atacou, mas seu Cilindro Mágico devolveu $dano de dano direto a $nomeOponente!",
                        somPositivo = true
                    )
                }
                "ARM_BURACO" -> {
                    if (mIa.atkAtual >= 1000) {
                        armadilhaJogador = null
                        cemiterioJogador.add(armJog)
                        destruirMonstro(mIa, doJogador = false)
                        return ResultadoAtaqueYugioh(
                            sucesso = true,
                            mensagem = "Seu Buraco Armadilha ativou e destruiu ${mIa.cartaBase.nome} de $nomeOponente!",
                            somPositivo = true
                        )
                    }
                }
                "ARM_VIRUS_KAIBA" -> {
                    if (mIa.atkAtual >= 1500) {
                        armadilhaJogador = null
                        cemiterioJogador.add(armJog)
                        destruirMonstro(mIa, doJogador = false)
                        lpOponente = (lpOponente - 500).coerceAtLeast(0)
                        return ResultadoAtaqueYugioh(
                            sucesso = true,
                            mensagem = "Seu Vírus Esmagador de Cartas ativou! ${mIa.cartaBase.nome} de $nomeOponente foi destruído causando 500 de dano!",
                            somPositivo = true
                        )
                    }
                }
                "ARM_DESTINO_BAKURA" -> {
                    armadilhaJogador = null
                    cemiterioJogador.add(armJog)
                    lpOponente = (lpOponente - 500).coerceAtLeast(0)
                    lpJogador += 500
                    destruirMonstro(mIa, doJogador = false)
                    return ResultadoAtaqueYugioh(
                        sucesso = true,
                        mensagem = "Seu Tabuleiro do Destino ativou! O ataque foi selado, ${mIa.cartaBase.nome} foi destruído e 500 LP de $nomeOponente foram drenados para você!",
                        somPositivo = true
                    )
                }
                "ARM_PAREDE" -> {
                    armadilhaJogador = null
                    cemiterioJogador.add(armJog)
                    mIa.atkAtual /= 2
                    prefixos.add("Sua ${armJog.nome} cortou o Ataque de ${mIa.cartaBase.nome} pela metade (${mIa.atkAtual} ATK)!")
                }
            }
        }

        val prefixoTxt = if (prefixos.isNotEmpty()) prefixos.joinToString(" ") + " " else ""
        val mJog = monstrosJogador.firstOrNull()

        if (mJog == null) {
            val dano = mIa.atkAtual
            lpJogador = (lpJogador - dano).coerceAtLeast(0)
            return ResultadoAtaqueYugioh(
                sucesso = true,
                mensagem = "$prefixoTxt${mIa.cartaBase.nome} atacou você diretamente causando $dano de dano! Seus LP: $lpJogador.",
                somNegativo = true
            )
        }

        mJog.oculto = false
        return if (mJog.emAtaque) {
            when {
                mIa.atkAtual > mJog.atkAtual -> {
                    val dif = mIa.atkAtual - mJog.atkAtual
                    lpJogador = (lpJogador - dif).coerceAtLeast(0)
                    destruirMonstro(mJog, doJogador = true)
                    ResultadoAtaqueYugioh(
                        sucesso = true,
                        mensagem = "$prefixoTxt${mIa.cartaBase.nome} (${mIa.atkAtual} ATK) destruiu seu ${mJog.cartaBase.nome} e causou $dif de dano! Seus LP: $lpJogador.",
                        somNegativo = true
                    )
                }
                mIa.atkAtual < mJog.atkAtual -> {
                    val dif = mJog.atkAtual - mIa.atkAtual
                    lpOponente = (lpOponente - dif).coerceAtLeast(0)
                    destruirMonstro(mIa, doJogador = false)
                    ResultadoAtaqueYugioh(
                        sucesso = true,
                        mensagem = "$prefixoTxt${mIa.cartaBase.nome} (${mIa.atkAtual} ATK) bateu de frente com seu ${mJog.cartaBase.nome} (${mJog.atkAtual} ATK) e foi destruído! $nomeOponente sofreu $dif de dano!",
                        somPositivo = true
                    )
                }
                else -> {
                    destruirMonstro(mJog, doJogador = true)
                    destruirMonstro(mIa, doJogador = false)
                    ResultadoAtaqueYugioh(
                        sucesso = true,
                        mensagem = "$prefixoTxt${mIa.cartaBase.nome} empatou em força com seu ${mJog.cartaBase.nome} e ambos foram destruídos!"
                    )
                }
            }
        } else {
            when {
                mIa.atkAtual > mJog.defAtual -> {
                    destruirMonstro(mJog, doJogador = true)
                    ResultadoAtaqueYugioh(
                        sucesso = true,
                        mensagem = "$prefixoTxt${mIa.cartaBase.nome} destruiu seu ${mJog.cartaBase.nome} que estava em Defesa!",
                        somNegativo = true
                    )
                }
                mIa.atkAtual < mJog.defAtual -> {
                    val dif = mJog.defAtual - mIa.atkAtual
                    lpOponente = (lpOponente - dif).coerceAtLeast(0)
                    ResultadoAtaqueYugioh(
                        sucesso = true,
                        mensagem = "$prefixoTxt${mIa.cartaBase.nome} (${mIa.atkAtual} ATK) não venceu a defesa de seu ${mJog.cartaBase.nome} (${mJog.defAtual} DEF)! $nomeOponente sofreu $dif de recuo!",
                        somPositivo = true
                    )
                }
                else -> {
                    ResultadoAtaqueYugioh(
                        sucesso = true,
                        mensagem = "$prefixoTxt${mIa.cartaBase.nome} empatou com a defesa de seu ${mJog.cartaBase.nome}. Nenhum monstro foi destruído."
                    )
                }
            }
        }
    }

    /**
     * Retorna a lista de fusões que o jogador pode invocar no momento com base
     * na presença da carta mágica Polimerização na mão e dos monstros materiais
     * disponíveis na mão e no campo.
     */
    fun obterFusoesPossiveisJogador(): List<ReceitaFusaoYugioh> {
        val temPolimerizacao = maoJogador.any { it.codigoEfeito == "MAGIA_POLIMERIZACAO" }
        if (!temPolimerizacao) return emptyList()

        val idsDisponiveis = (maoJogador.map { it.id } + monstrosJogador.map { it.cartaBase.id }).toMutableList()
        val resultado = mutableListOf<ReceitaFusaoYugioh>()

        for (rec in CatalogoFusoesYugioh.receitas) {
            val copia = idsDisponiveis.toMutableList()
            var compativel = true
            if (rec.idMonstroFusao == 50) {
                // Rei Ojama: quaisquer 2 ojamas (47, 48, 49)
                val ojamas = copia.filter { it in listOf(47, 48, 49) }
                if (ojamas.size < 2) compativel = false
            } else if (rec.idMonstroFusao == 9) {
                // Espadachim das Chamas: Mago do Tempo (10) + outro monstro
                val temMago = copia.remove(10)
                val temOutro = copia.any { id ->
                    val c = CatalogoYugiohLuna.buscarCartaPorId(id)
                    c.tipo == TipoCartaYugioh.MONSTRO && c.id != 10
                }
                if (!temMago || !temOutro) compativel = false
            } else {
                for (idMat in rec.idsMateriaisExigidos) {
                    if (!copia.remove(idMat)) {
                        compativel = false
                        break
                    }
                }
            }
            if (compativel) {
                resultado.add(rec)
            }
        }
        return resultado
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
            idsMateriaisExigidos = listOf(13, 13),
            descricaoReceita = "Exige 2 Dragões Brancos de Olhos Azuis (na mão ou no campo). Ataque: 4500!"
        ),
        ReceitaFusaoYugioh(
            idMonstroFusao = 66,
            nomeFusao = "Dragão Caveira Negro (Fusão)",
            idsMateriaisExigidos = listOf(4, 8),
            descricaoReceita = "Exige Rei Caveira e Dragão Negro de Olhos Vermelhos (na mão ou campo). Ataque: 3200!"
        ),
        ReceitaFusaoYugioh(
            idMonstroFusao = 52,
            nomeFusao = "Dragão Cibernético Final (Cyber End Dragon)",
            idsMateriaisExigidos = listOf(51, 51),
            descricaoReceita = "Exige 2 Dragões Cibernéticos (na mão ou campo). Ataque: 4000!"
        ),
        ReceitaFusaoYugioh(
            idMonstroFusao = 50,
            nomeFusao = "Rei Ojama (Fusão)",
            idsMateriaisExigidos = listOf(47, 48),
            descricaoReceita = "Exige 2 monstros Ojama (Amarelo, Preto ou Verde). Defesa: 3000!"
        ),
        ReceitaFusaoYugioh(
            idMonstroFusao = 9,
            nomeFusao = "Espadachim das Chamas (Fusão)",
            idsMateriaisExigidos = listOf(10),
            descricaoReceita = "Fusão Mágica: Mago do Tempo + 1 monstro na mão/campo. Ataque: 1800!"
        )
    )
}
