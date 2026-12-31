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
    BESTA_DIVINA("Besta Divina"),
    // Demais tipos oficiais Konami (aditivos)
    ZUMBI("Zumbi"),
    FADA("Fada"),
    INSETO("Inseto"),
    DINOSSAURO("Dinossauro"),
    REPTIL("Réptil"),
    SERPENTE_MARINHA("Serpente Marinha"),
    AQUA("Aqua"),
    PEIXE("Peixe"),
    PIRO("Piro"),
    TROVAO("Trovão"),
    PLANTA("Planta"),
    PSIQUICO("Psíquico"),
    WYRM("Wyrm"),
    CIBERSO("Ciberso"),
    ILUSAO("Ilusão")
}

enum class FaseTurnoYugioh(val nomeExibicao: String) {
    FASE_PRINCIPAL("Fase Principal"),
    FASE_BATALHA("Fase de Batalha"),
    FASE_FINAL("Fase Final")
}

enum class SubtipoMagiaArmadilhaYugioh(val nomeExibicao: String) {
    NORMAL("Normal"),
    CONTINUA("Contínua"),
    CAMPO("de Campo"),
    RAPIDA("Rápida"),
    EQUIPAMENTO("de Equipamento"),
    RITUAL("de Ritual"),
    RESPOSTA("de Resposta")
}

/**
 * Todos os 17 tipos oficiais de cartas do Yu-Gi-Oh! (Konami TCG/OCG):
 * 8 tipos de Monstro + 6 tipos de Magia + 3 tipos de Armadilha.
 */
enum class CategoriaCartaYugioh(val nomeExibicao: String, val tipoPrincipal: TipoCartaYugioh) {
    MONSTRO_NORMAL("Monstro Normal", TipoCartaYugioh.MONSTRO),
    MONSTRO_EFEITO("Monstro de Efeito", TipoCartaYugioh.MONSTRO),
    MONSTRO_RITUAL("Monstro de Ritual", TipoCartaYugioh.MONSTRO),
    MONSTRO_FUSAO("Monstro de Fusão", TipoCartaYugioh.MONSTRO),
    MONSTRO_SINCRO("Monstro Sincro", TipoCartaYugioh.MONSTRO),
    MONSTRO_XYZ("Monstro Xyz", TipoCartaYugioh.MONSTRO),
    MONSTRO_PENDULO("Monstro Pêndulo", TipoCartaYugioh.MONSTRO),
    MONSTRO_LINK("Monstro Link", TipoCartaYugioh.MONSTRO),
    MAGIA_NORMAL("Magia Normal", TipoCartaYugioh.MAGIA),
    MAGIA_RAPIDA("Magia Rápida", TipoCartaYugioh.MAGIA),
    MAGIA_CONTINUA("Magia Contínua", TipoCartaYugioh.MAGIA),
    MAGIA_EQUIPAMENTO("Magia de Equipamento", TipoCartaYugioh.MAGIA),
    MAGIA_CAMPO("Magia de Campo", TipoCartaYugioh.MAGIA),
    MAGIA_RITUAL("Magia de Ritual", TipoCartaYugioh.MAGIA),
    ARMADILHA_NORMAL("Armadilha Normal", TipoCartaYugioh.ARMADILHA),
    ARMADILHA_CONTINUA("Armadilha Contínua", TipoCartaYugioh.ARMADILHA),
    ARMADILHA_RESPOSTA("Armadilha de Resposta", TipoCartaYugioh.ARMADILHA)
}

enum class GrupoFiltroBaralhoYugioh(val nomeExibicao: String) {
    GERAL("Geral"),
    MONSTROS("Monstros"),
    DECK_ADICIONAL("Deck Adicional"),
    HABILIDADES("Habilidades de Monstro"),
    MAGIAS("Magias"),
    ARMADILHAS("Armadilhas")
}

/**
 * Filtros completos para o montador de baralho, Deck Carreira e Loja de Cartas.
 */
enum class FiltroBaralhoYugioh(
    val nomeExibicao: String,
    val grupo: GrupoFiltroBaralhoYugioh
) {
    TODAS("Todas as Cartas", GrupoFiltroBaralhoYugioh.GERAL),
    SOMENTE_NO_BARALHO("No Meu Baralho", GrupoFiltroBaralhoYugioh.GERAL),
    TODOS_MONSTROS("Todos os Monstros", GrupoFiltroBaralhoYugioh.MONSTROS),
    MONSTRO_NORMAL("Monstros Normais", GrupoFiltroBaralhoYugioh.MONSTROS),
    MONSTRO_EFEITO("Monstros de Efeito", GrupoFiltroBaralhoYugioh.MONSTROS),
    MONSTRO_RITUAL("Monstros de Ritual", GrupoFiltroBaralhoYugioh.MONSTROS),
    MONSTRO_PENDULO("Monstros Pêndulo", GrupoFiltroBaralhoYugioh.MONSTROS),
    TODO_DECK_ADICIONAL("Todo o Deck Adicional", GrupoFiltroBaralhoYugioh.DECK_ADICIONAL),
    MONSTRO_FUSAO("Monstros de Fusão", GrupoFiltroBaralhoYugioh.DECK_ADICIONAL),
    MONSTRO_SINCRO("Monstros Sincro", GrupoFiltroBaralhoYugioh.DECK_ADICIONAL),
    MONSTRO_XYZ("Monstros Xyz", GrupoFiltroBaralhoYugioh.DECK_ADICIONAL),
    MONSTRO_LINK("Monstros Link", GrupoFiltroBaralhoYugioh.DECK_ADICIONAL),
    HABILIDADE_VIRAR("Monstros Virar (Flip)", GrupoFiltroBaralhoYugioh.HABILIDADES),
    HABILIDADE_TOON("Monstros Toon", GrupoFiltroBaralhoYugioh.HABILIDADES),
    HABILIDADE_ESPIRITO("Monstros Espírito (Spirit)", GrupoFiltroBaralhoYugioh.HABILIDADES),
    HABILIDADE_UNIAO("Monstros União (Union)", GrupoFiltroBaralhoYugioh.HABILIDADES),
    HABILIDADE_GEMEOS("Monstros Gêmeos (Gemini)", GrupoFiltroBaralhoYugioh.HABILIDADES),
    HABILIDADE_REGULADOR("Monstros Reguladores (Tuner)", GrupoFiltroBaralhoYugioh.HABILIDADES),
    DEUSES_EGIPCIOS("Deuses Egípcios", GrupoFiltroBaralhoYugioh.HABILIDADES),
    TODAS_MAGIAS("Todas as Magias", GrupoFiltroBaralhoYugioh.MAGIAS),
    MAGIA_NORMAL("Magias Normais", GrupoFiltroBaralhoYugioh.MAGIAS),
    MAGIA_RAPIDA("Magias Rápidas", GrupoFiltroBaralhoYugioh.MAGIAS),
    MAGIA_CONTINUA("Magias Contínuas", GrupoFiltroBaralhoYugioh.MAGIAS),
    MAGIA_EQUIPAMENTO("Magias de Equipamento", GrupoFiltroBaralhoYugioh.MAGIAS),
    MAGIA_CAMPO("Magias de Campo", GrupoFiltroBaralhoYugioh.MAGIAS),
    MAGIA_RITUAL("Magias de Ritual", GrupoFiltroBaralhoYugioh.MAGIAS),
    TODAS_ARMADILHAS("Todas as Armadilhas", GrupoFiltroBaralhoYugioh.ARMADILHAS),
    ARMADILHA_NORMAL("Armadilhas Normais", GrupoFiltroBaralhoYugioh.ARMADILHAS),
    ARMADILHA_CONTINUA("Armadilhas Contínuas", GrupoFiltroBaralhoYugioh.ARMADILHAS),
    ARMADILHA_RESPOSTA("Armadilhas de Resposta", GrupoFiltroBaralhoYugioh.ARMADILHAS);

    fun aplicar(cartas: List<CartaYugioh>, idsNoBaralho: Collection<Int> = emptyList()): List<CartaYugioh> {
        val conjuntoBaralho = idsNoBaralho.toSet()
        return when (this) {
            TODAS -> cartas
            SOMENTE_NO_BARALHO -> cartas.filter { it.id in conjuntoBaralho }
            TODOS_MONSTROS -> cartas.filter { it.tipo == TipoCartaYugioh.MONSTRO }
            MONSTRO_NORMAL -> cartas.filter { it.categoriaOficial == CategoriaCartaYugioh.MONSTRO_NORMAL }
            MONSTRO_EFEITO -> cartas.filter { it.categoriaOficial == CategoriaCartaYugioh.MONSTRO_EFEITO }
            MONSTRO_RITUAL -> cartas.filter { it.categoriaOficial == CategoriaCartaYugioh.MONSTRO_RITUAL }
            MONSTRO_PENDULO -> cartas.filter { it.categoriaOficial == CategoriaCartaYugioh.MONSTRO_PENDULO }
            TODO_DECK_ADICIONAL -> cartas.filter { it.pertenceAoDeckAdicional }
            MONSTRO_FUSAO -> cartas.filter { it.categoriaOficial == CategoriaCartaYugioh.MONSTRO_FUSAO }
            MONSTRO_SINCRO -> cartas.filter { it.categoriaOficial == CategoriaCartaYugioh.MONSTRO_SINCRO }
            MONSTRO_XYZ -> cartas.filter { it.categoriaOficial == CategoriaCartaYugioh.MONSTRO_XYZ }
            MONSTRO_LINK -> cartas.filter { it.categoriaOficial == CategoriaCartaYugioh.MONSTRO_LINK }
            HABILIDADE_VIRAR -> cartas.filter { it.ehVirar }
            HABILIDADE_TOON -> cartas.filter { it.ehToon }
            HABILIDADE_ESPIRITO -> cartas.filter { it.ehEspirito }
            HABILIDADE_UNIAO -> cartas.filter { it.ehUniao }
            HABILIDADE_GEMEOS -> cartas.filter { it.ehGemeos }
            HABILIDADE_REGULADOR -> cartas.filter { it.ehRegulador }
            DEUSES_EGIPCIOS -> cartas.filter { it.ehDeusEgipcio }
            TODAS_MAGIAS -> cartas.filter { it.tipo == TipoCartaYugioh.MAGIA }
            MAGIA_NORMAL -> cartas.filter { it.categoriaOficial == CategoriaCartaYugioh.MAGIA_NORMAL }
            MAGIA_RAPIDA -> cartas.filter { it.categoriaOficial == CategoriaCartaYugioh.MAGIA_RAPIDA }
            MAGIA_CONTINUA -> cartas.filter { it.categoriaOficial == CategoriaCartaYugioh.MAGIA_CONTINUA }
            MAGIA_EQUIPAMENTO -> cartas.filter { it.categoriaOficial == CategoriaCartaYugioh.MAGIA_EQUIPAMENTO }
            MAGIA_CAMPO -> cartas.filter { it.categoriaOficial == CategoriaCartaYugioh.MAGIA_CAMPO }
            MAGIA_RITUAL -> cartas.filter { it.categoriaOficial == CategoriaCartaYugioh.MAGIA_RITUAL }
            TODAS_ARMADILHAS -> cartas.filter { it.tipo == TipoCartaYugioh.ARMADILHA }
            ARMADILHA_NORMAL -> cartas.filter { it.categoriaOficial == CategoriaCartaYugioh.ARMADILHA_NORMAL }
            ARMADILHA_CONTINUA -> cartas.filter { it.categoriaOficial == CategoriaCartaYugioh.ARMADILHA_CONTINUA }
            ARMADILHA_RESPOSTA -> cartas.filter { it.categoriaOficial == CategoriaCartaYugioh.ARMADILHA_RESPOSTA }
        }
    }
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
    val ehRitual: Boolean = false,
    // Novos tipos e habilidades oficiais (aditivos, mantendo 100% compatibilidade com cartas existentes)
    val ehSincro: Boolean = false,
    val ehXyz: Boolean = false,
    val ehPendulo: Boolean = false,
    val ehLink: Boolean = false,
    val ehRegulador: Boolean = false,
    val ehVirar: Boolean = false,
    val ehEspirito: Boolean = false,
    val ehUniao: Boolean = false,
    val ehGemeos: Boolean = false,
    val escalaPendulo: Int = 0,
    val classeXyz: Int = 0,
    val valorLink: Int = 0,
    val ehMonstroEfeitoExplicito: Boolean = false
) {
    val descricao: String get() = descricaoEfeito
    val ehMensagemEspiritual: Boolean get() = id in setOf(70, 71, 72, 73)
    val pertenceAoDeckAdicional: Boolean get() = ehFusao || ehSincro || ehXyz || ehLink

    val categoriaOficial: CategoriaCartaYugioh
        get() = when (tipo) {
            TipoCartaYugioh.MONSTRO -> when {
                ehLink -> CategoriaCartaYugioh.MONSTRO_LINK
                ehXyz -> CategoriaCartaYugioh.MONSTRO_XYZ
                ehSincro -> CategoriaCartaYugioh.MONSTRO_SINCRO
                ehFusao -> CategoriaCartaYugioh.MONSTRO_FUSAO
                ehRitual -> CategoriaCartaYugioh.MONSTRO_RITUAL
                ehPendulo -> CategoriaCartaYugioh.MONSTRO_PENDULO
                (codigoEfeito != null && codigoEfeito !in setOf("MAGO_NEGRO", "EXODIA_PARTE")) ||
                    ehToon || ehVirar || ehEspirito || ehUniao || ehGemeos || ehDeusEgipcio || ehMonstroEfeitoExplicito ->
                    CategoriaCartaYugioh.MONSTRO_EFEITO
                else -> CategoriaCartaYugioh.MONSTRO_NORMAL
            }
            TipoCartaYugioh.MAGIA -> when (subtipoBackrow) {
                SubtipoMagiaArmadilhaYugioh.CAMPO -> CategoriaCartaYugioh.MAGIA_CAMPO
                SubtipoMagiaArmadilhaYugioh.CONTINUA -> CategoriaCartaYugioh.MAGIA_CONTINUA
                SubtipoMagiaArmadilhaYugioh.RAPIDA -> CategoriaCartaYugioh.MAGIA_RAPIDA
                SubtipoMagiaArmadilhaYugioh.EQUIPAMENTO -> CategoriaCartaYugioh.MAGIA_EQUIPAMENTO
                SubtipoMagiaArmadilhaYugioh.RITUAL -> CategoriaCartaYugioh.MAGIA_RITUAL
                else -> CategoriaCartaYugioh.MAGIA_NORMAL
            }
            TipoCartaYugioh.ARMADILHA -> when (subtipoBackrow) {
                SubtipoMagiaArmadilhaYugioh.CONTINUA -> CategoriaCartaYugioh.ARMADILHA_CONTINUA
                SubtipoMagiaArmadilhaYugioh.RESPOSTA -> CategoriaCartaYugioh.ARMADILHA_RESPOSTA
                else -> CategoriaCartaYugioh.ARMADILHA_NORMAL
            }
        }

    fun obterRotuloHabilidades(): String {
        val tags = mutableListOf<String>()
        if (ehRegulador) tags.add("Regulador")
        if (ehVirar) tags.add("Virar")
        if (ehToon) tags.add("Toon")
        if (ehEspirito) tags.add("Espírito")
        if (ehUniao) tags.add("União")
        if (ehGemeos) tags.add("Gêmeos")
        if (ehPendulo && escalaPendulo > 0) tags.add("Escala Pêndulo $escalaPendulo")
        return tags.joinToString(", ")
    }

    /**
     * Regra oficial Konami:
     * - Níveis 1 a 4: 0 tributos
     * - Níveis 5 a 6: 1 tributo
     * - Níveis 7 ou superior: 2 tributos
     * - Três Deuses Egípcios (texto específico da carta): 3 tributos (e não podem ser Baixados)
     * - Monstros do Deck Adicional (Fusão, Sincro, Xyz, Link): 0 tributos de Invocação Normal
     */
    val tributosNecessarios: Int
        get() = when {
            tipo != TipoCartaYugioh.MONSTRO -> 0
            pertenceAoDeckAdicional -> 0
            ehDeusEgipcio -> 3
            nivel <= 4 -> 0
            nivel in 5..6 -> 1
            else -> 2
        }

    /**
     * Limite oficial Konami no Deck Principal:
     * - Monstros de Fusão, Sincro, Xyz e Link pertencem ao Deck Adicional (Extra Deck): 0 no Deck Principal
     * - As 5 peças do Exodia, Espanador de Penas da Harpia e Troca de Coração são Limitadas a 1 cópia por Deck
     * - Demais cartas: até 3 cópias
     */
    val limiteCopiasNoDeck: Int
        get() = when {
            pertenceAoDeckAdicional -> 0
            id in setOf(60, 61, 62, 63, 64, 68, 152, 219, 346, 347) -> 1
            else -> 3
        }

    val limiteCopiasNoDeckAdicional: Int
        get() = if (pertenceAoDeckAdicional) 3 else 0

    fun falarCompleta(): String {
        return when (tipo) {
            TipoCartaYugioh.MONSTRO -> {
                val catTxt = "${categoriaOficial.nomeExibicao}."
                val tipoTxt = if (tipoMonstro != TipoMonstroYugioh.NENHUM) " Tipo ${tipoMonstro.nomeExibicao}." else ""
                val habTxt = obterRotuloHabilidades().let { if (it.isNotBlank()) " Habilidades: $it." else "" }
                val tribTxt = when {
                    ehFusao -> "Monstro de Fusão de nível $nivel do Deck Adicional."
                    ehSincro -> "Monstro Sincro de nível $nivel do Deck Adicional: exige 1 Regulador e 1 ou mais não-Reguladores cuja soma de níveis seja $nivel."
                    ehXyz -> "Monstro Xyz de Classe $classeXyz do Deck Adicional: exige 2 monstros de nível $classeXyz no campo."
                    ehLink -> "Monstro Link-$valorLink do Deck Adicional: exige $valorLink monstro(s) no campo; não possui Defesa e nunca muda para Posição de Defesa."
                    ehRitual -> "Monstro de Ritual de nível $nivel: não pode ser Invocado Normalmente nem Baixado; exige sua Magia de Ritual e tributos cuja soma de níveis seja $nivel ou mais."
                    ehPendulo -> "Monstro Pêndulo de nível $nivel e Escala $escalaPendulo: pode ser ativado como Escala Pêndulo ou invocado como monstro."
                    codigoEfeito == "LAVA_GOLEM" -> "Monstro de Invocação-Especial de nível $nivel: tributa 2 monstros do oponente e entra no campo dele."
                    codigoEfeito == "NECROFEAR" -> "Monstro de Invocação-Especial de nível $nivel: não pode ser Invocado Normalmente nem Baixado; exige banir 3 monstros Demônio do seu Cemitério."
                    codigoEfeito == "IRMAS_HARPIA" -> "Monstro de Invocação-Especial de nível $nivel: não pode ser Invocado Normalmente nem Baixado; entra com a Magia Egoísta Elegante quando Dama Harpia está em campo."
                    ehToon -> "Monstro Toon de Invocação-Especial de nível $nivel: exige Mundo Toon ativo${if (tributosNecessarios > 0) " e $tributosNecessarios tributo(s)" else " (sem tributo)"}. Não ataca no turno em que entra e paga 500 LP para atacar."
                    ehDeusEgipcio -> "Deus Egípcio de nível $nivel: exige 3 tributos na arena e não pode ser baixado em defesa oculta."
                    tributosNecessarios == 0 -> "Nível $nivel sem exigência de tributo."
                    tributosNecessarios == 1 -> "Nível $nivel: exige 1 tributo na arena."
                    else -> "Nível $nivel: exige 2 tributos na arena."
                }
                val statsTxt = when {
                    codigoEfeito == "DEUS_SLIFER" -> "Ataque e Defesa iguais a 1000 vezes as cartas na sua mão."
                    codigoEfeito == "DRAGAO_RA" -> "Ataque e Defesa iguais aos Pontos de Vida pagos até restarem 100 LP."
                    ehLink -> "Ataque $atk, Link-$valorLink (sem Defesa)."
                    else -> "Ataque $atk, Defesa $def."
                }
                val efTxt = if (descricaoEfeito.isNotBlank()) " Efeito: $descricaoEfeito" else ""
                "$nome. $catTxt$tipoTxt$habTxt $tribTxt $statsTxt$efTxt"
            }
            TipoCartaYugioh.MAGIA -> {
                "${categoriaOficial.nomeExibicao}: $nome. Efeito: $descricaoEfeito"
            }
            TipoCartaYugioh.ARMADILHA -> {
                "${categoriaOficial.nomeExibicao}: $nome. Efeito: $descricaoEfeito"
            }
        }
    }

    fun resumoCurto(): String {
        return when (tipo) {
            TipoCartaYugioh.MONSTRO -> when {
                codigoEfeito in setOf("DEUS_SLIFER", "DRAGAO_RA") -> "$nome [${categoriaOficial.nomeExibicao}] (? ATK / ? DEF)"
                ehLink -> "$nome [Link-$valorLink] ($atk ATK)"
                ehXyz -> "$nome [Xyz Classe $classeXyz] ($atk ATK / $def DEF)"
                ehSincro -> "$nome [Sincro Nv.$nivel] ($atk ATK / $def DEF)"
                ehPendulo -> "$nome [Pêndulo Esc.$escalaPendulo] ($atk ATK / $def DEF)"
                else -> "$nome ($atk ATK / $def DEF)"
            }
            TipoCartaYugioh.MAGIA -> "${categoriaOficial.nomeExibicao}: $nome"
            TipoCartaYugioh.ARMADILHA -> "${categoriaOficial.nomeExibicao}: $nome"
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
    var modificadorPermanenteDef: Int = 0,
    var bonusTemporarioAtkFimTurno: Int = 0,
    var destruirNaEndPhase: Boolean = false,
    var bloqueadoAtacarNesteTurno: Boolean = false,
    var donoOriginalEhJogador: Boolean? = null,
    var ehMensagemEspiritualMonstro: Boolean = false,
    var materiasXyz: Int = 0,
    val cartasMateriasXyz: MutableList<CartaYugioh> = mutableListOf(),
    var retornoAoDonoNaEndPhase: Boolean = false
) {
    fun falarStatus(visivelParaJogador: Boolean): String {
        if (ehMensagemEspiritualMonstro) {
            return "${cartaBase.nome} na Zona de Monstros (Mensagem Espiritual, imune a efeitos e ataques)"
        }
        if (oculto && !visivelParaJogador) {
            return "Monstro oculto virado para baixo em Posição de Defesa"
        }
        val pos = if (cartaBase.ehLink) {
            "Ataque Link-${cartaBase.valorLink} com $atkAtual pontos"
        } else if (emAtaque) {
            "Ataque com $atkAtual pontos"
        } else {
            "Defesa com $defAtual pontos"
        }
        val xyzTxt = if (cartaBase.ehXyz) " ($materiasXyz matéria(s) Xyz)" else ""
        val desc = if (oculto) " (Defesa oculta)" else if (!emAtaque) " (Defesa revelada)" else ""
        return "${cartaBase.nome} em $pos$xyzTxt$desc"
    }
}

data class CartaBackrowEmCampoYugioh(
    val carta: CartaYugioh,
    var oculta: Boolean = true,
    val turnoColocada: Int = 1,
    var turnosRestantes: Int = 0,
    var contadorProgresso: Int = 0,
    var ehEquipamentoNecrofear: Boolean = false,
    var monstroAlvoEquipado: MonstroEmCampoYugioh? = null,
    var ehEquipamentoMagia: Boolean = false,
    var ehEscalaPendulo: Boolean = false
) {
    fun falarStatus(visivelParaJogador: Boolean): String {
        if (oculta && !visivelParaJogador) {
            return "Carta baixada oculta"
        }
        val detalhes = when {
            ehEquipamentoNecrofear -> " (Equipada controlando ${monstroAlvoEquipado?.cartaBase?.nome ?: "monstro"})"
            ehEquipamentoMagia -> " (Equipada em ${monstroAlvoEquipado?.cartaBase?.nome ?: "monstro"})"
            ehEscalaPendulo -> " (Escala Pêndulo ${carta.escalaPendulo})"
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

/**
 * Construtor dedicado para o jogador montar seu próprio baralho (Deck Principal + Deck Adicional)
 * começando do zero ou a partir de uma base, sem restrição durante a montagem e validando ao duelar.
 */
class ConstrutorBaralhoYugioh(
    var nomeBaralho: String = "Meu Baralho Próprio",
    val cartasDeckPrincipal: MutableList<Int> = mutableListOf(),
    val cartasDeckAdicional: MutableList<Int> = mutableListOf()
) {
    companion object {
        fun criarVazio(nome: String = "Meu Baralho Próprio"): ConstrutorBaralhoYugioh {
            return ConstrutorBaralhoYugioh(nomeBaralho = nome)
        }

        fun criarComBase(
            nome: String,
            idsPrincipal: List<Int>,
            idsExtra: List<Int> = emptyList()
        ): ConstrutorBaralhoYugioh {
            return ConstrutorBaralhoYugioh(
                nomeBaralho = nome,
                cartasDeckPrincipal = idsPrincipal.toMutableList(),
                cartasDeckAdicional = idsExtra.toMutableList()
            )
        }
    }

    fun contarCopias(idCarta: Int): Int {
        return cartasDeckPrincipal.count { it == idCarta } + cartasDeckAdicional.count { it == idCarta }
    }

    fun todosIdsNoBaralho(): List<Int> = cartasDeckPrincipal + cartasDeckAdicional

    fun estaProntoParaDuelar(): Boolean {
        return cartasDeckPrincipal.size in PartidaYugiohLuna.MIN_CARTAS_DECK..PartidaYugiohLuna.MAX_CARTAS_DECK &&
            cartasDeckAdicional.size <= PartidaYugiohLuna.MAX_CARTAS_EXTRA_DECK
    }

    fun adicionarCarta(idCarta: Int): ResultadoOperacaoLoja {
        val carta = CatalogoYugiohLuna.todasAsCartas.firstOrNull { it.id == idCarta }
            ?: return ResultadoOperacaoLoja(false, "Carta não encontrada no catálogo.")

        if (carta.pertenceAoDeckAdicional) {
            val copias = cartasDeckAdicional.count { it == idCarta }
            val limite = carta.limiteCopiasNoDeckAdicional
            if (copias >= limite) {
                return ResultadoOperacaoLoja(false, "Limite máximo de $limite cópias de ${carta.nome} no Deck Adicional atingido.")
            }
            if (cartasDeckAdicional.size >= PartidaYugiohLuna.MAX_CARTAS_EXTRA_DECK) {
                return ResultadoOperacaoLoja(false, "Seu Deck Adicional já atingiu o limite máximo de ${PartidaYugiohLuna.MAX_CARTAS_EXTRA_DECK} cartas.")
            }
            cartasDeckAdicional.add(idCarta)
            return ResultadoOperacaoLoja(
                sucesso = true,
                mensagem = "Adicionada 1 cópia de ${carta.nome} ao Deck Adicional (${copias + 1} de $limite; total no Deck Adicional: ${cartasDeckAdicional.size} de ${PartidaYugiohLuna.MAX_CARTAS_EXTRA_DECK})."
            )
        }

        val copias = cartasDeckPrincipal.count { it == idCarta }
        val limite = carta.limiteCopiasNoDeck
        if (copias >= limite) {
            val msgLimite = if (limite == 1) {
                "Regra oficial: ${carta.nome} é Limitada a 1 cópia por baralho."
            } else {
                "Regra oficial: limite máximo de $limite cópias de ${carta.nome} atingido."
            }
            return ResultadoOperacaoLoja(false, msgLimite)
        }
        if (cartasDeckPrincipal.size >= PartidaYugiohLuna.MAX_CARTAS_DECK) {
            return ResultadoOperacaoLoja(false, "Seu Deck Principal atingiu o limite máximo de ${PartidaYugiohLuna.MAX_CARTAS_DECK} cartas.")
        }
        cartasDeckPrincipal.add(idCarta)
        return ResultadoOperacaoLoja(
            sucesso = true,
            mensagem = "Adicionada 1 cópia de ${carta.nome} ao Deck Principal (${copias + 1} de $limite; total: ${cartasDeckPrincipal.size} cartas)."
        )
    }

    fun removerCarta(idCarta: Int): ResultadoOperacaoLoja {
        val carta = CatalogoYugiohLuna.todasAsCartas.firstOrNull { it.id == idCarta }
            ?: return ResultadoOperacaoLoja(false, "Carta não encontrada no catálogo.")
        val listaAlvo = if (carta.pertenceAoDeckAdicional) cartasDeckAdicional else cartasDeckPrincipal
        val nomeLista = if (carta.pertenceAoDeckAdicional) "Deck Adicional" else "Deck Principal"
        if (!listaAlvo.remove(idCarta)) {
            return ResultadoOperacaoLoja(false, "Você não possui cópias de ${carta.nome} no $nomeLista.")
        }
        val restantes = listaAlvo.count { it == idCarta }
        return ResultadoOperacaoLoja(
            sucesso = true,
            mensagem = "Removida 1 cópia de ${carta.nome} do $nomeLista. Restam $restantes cópia(s) (total no $nomeLista: ${listaAlvo.size} cartas)."
        )
    }

    fun limparBaralho() {
        cartasDeckPrincipal.clear()
        cartasDeckAdicional.clear()
    }

    fun carregarDeDeckPredefinido(deck: DeckPredefinidoYugioh) {
        cartasDeckPrincipal.clear()
        cartasDeckPrincipal.addAll(deck.idsCartasPadrao)
        if (cartasDeckAdicional.isEmpty()) {
            cartasDeckAdicional.addAll(CatalogoYugiohLuna.gerarExtraDeckParaDeck(deck.idsCartasPadrao))
        }
    }

    fun resumirComposicao(): String {
        val cartasMain = cartasDeckPrincipal.map { CatalogoYugiohLuna.buscarCartaPorId(it) }
        val monstros = cartasMain.count { it.tipo == TipoCartaYugioh.MONSTRO }
        val magias = cartasMain.count { it.tipo == TipoCartaYugioh.MAGIA }
        val armadilhas = cartasMain.count { it.tipo == TipoCartaYugioh.ARMADILHA }
        val status = if (estaProntoParaDuelar()) {
            "Pronto para duelar."
        } else {
            val faltam = (PartidaYugiohLuna.MIN_CARTAS_DECK - cartasDeckPrincipal.size).coerceAtLeast(0)
            "Faltam $faltam carta(s) para atingir o mínimo de ${PartidaYugiohLuna.MIN_CARTAS_DECK} no Deck Principal."
        }
        return "$nomeBaralho: ${cartasDeckPrincipal.size} cartas no Deck Principal ($monstros Monstros, $magias Magias e $armadilhas Armadilhas) e ${cartasDeckAdicional.size} cartas no Deck Adicional. $status"
    }
}
