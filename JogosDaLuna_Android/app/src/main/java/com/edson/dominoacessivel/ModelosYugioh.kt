package com.edson.dominoacessivel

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

enum class ModoJogoYugioh {
    DUELO_AVULSO,
    TORNEIO,
    TORNEIO_CARREIRA,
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
